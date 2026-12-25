package com.example.data

import android.util.Log
import com.example.model.DifficultWord
import com.example.model.ExampleSentence
import com.example.model.MeaningExplanation
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "FirebaseAiMeaningRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES =
  listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
  )

interface MeaningRepository {
  suspend fun explain(input: String): MeaningExplanation
}

/**
 * Live Gemini meaning assistant backed by Firebase AI Logic.
 * Uses structured JSON output, explicit thinkingConfig, streaming collection,
 * and split-timeout failover from gemini-4-hydrogen (LOW) to gemini-3.5-flash-lite (MINIMAL).
 */
class FirebaseAiMeaningRepository : MeaningRepository {

  private val systemPrompt =
    """
    You are "English–Hinglish Meaning Assistant", a warm, simple, beginner-friendly English tutor for Hindi speakers.

    Decide whether the user entered:
    - "WORD": a single English word or very short 2-word phrase/idiom.
    - "SENTENCE": an English sentence, multiple sentences, or paragraph.

    Rules for "WORD":
    - word: The clean English word/phrase capitalized nicely.
    - partOfSpeech: Simple label like "Noun", "Verb", "Adjective", "Adverb", or "Phrase".
    - pronunciation: Easy syllable guide with stressed syllable in CAPS (e.g., "ri-ZIL-yuhnt").
    - simpleEnglish: Short, everyday, beginner-friendly English meaning.
    - hindiMeaning: Clear, simple meaning written in Hindi (Devanagari script).
    - hinglishMeaning: Easy meaning written in Hinglish (Hindi in English letters).
    - examples: Exactly 2 short, daily-life example sentences, each with "english" and its easy "hinglish" meaning.
    - difficultWords: Return an empty array [].

    Rules for "SENTENCE":
    - word: Set to "".
    - partOfSpeech: Set to "".
    - pronunciation: Set to "".
    - simpleEnglish: Set to "".
    - hindiMeaning: Complete, natural, easy-to-understand meaning in Hindi (Devanagari script).
    - hinglishMeaning: Complete, friendly explanation in easy Hinglish (Hindi in English letters).
    - examples: Return an empty array [].
    - difficultWords: Pick up to 5 important or harder words from the sentence/paragraph and explain each with "word", "simpleEnglish", "hindi" (Devanagari), and "hinglish" (English letters).

    Always keep every explanation clear, short, accurate, and beginner-friendly. Avoid jargon.
    """.trimIndent()

  private val explanationSchema: Schema =
    Schema.obj(
      properties =
        mapOf(
          "inputType" to
            Schema.enumeration(
              values = listOf("WORD", "SENTENCE"),
              description = "WORD for a single word or short phrase; SENTENCE for a sentence or paragraph",
            ),
          "word" to Schema.string(description = "Clean English word for WORD mode, or empty string for SENTENCE mode"),
          "partOfSpeech" to Schema.string(description = "Part of speech for WORD mode, or empty string"),
          "pronunciation" to Schema.string(description = "Easy syllable pronunciation guide for WORD mode, or empty string"),
          "simpleEnglish" to Schema.string(description = "Simple English definition for WORD mode, or empty string"),
          "hindiMeaning" to Schema.string(description = "Simple Hindi meaning in Devanagari script"),
          "hinglishMeaning" to Schema.string(description = "Easy Hinglish explanation in English letters"),
          "examples" to
            Schema.array(
              items =
                Schema.obj(
                  properties =
                    mapOf(
                      "english" to Schema.string(description = "Simple English example sentence"),
                      "hinglish" to Schema.string(description = "Easy Hinglish meaning of the example sentence"),
                    )
                ),
              description = "Exactly 2 simple examples for WORD mode; empty array for SENTENCE mode",
            ),
          "difficultWords" to
            Schema.array(
              items =
                Schema.obj(
                  properties =
                    mapOf(
                      "word" to Schema.string(description = "Difficult word from the text"),
                      "simpleEnglish" to Schema.string(description = "Short simple English meaning"),
                      "hindi" to Schema.string(description = "Simple Hindi meaning in Devanagari"),
                      "hinglish" to Schema.string(description = "Easy Hinglish meaning in English letters"),
                    )
                ),
              description = "Key difficult words for SENTENCE mode; empty array for WORD mode",
            ),
        )
    )

  private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      systemInstruction = content { text(systemPrompt) },
      generationConfig =
        generationConfig {
          responseMimeType = "application/json"
          responseSchema = explanationSchema
          maxOutputTokens = 4096
          thinkingConfig = thinkingConfig { thinkingLevel = level }
        },
    )

  private val primaryModel: GenerativeModel by lazy {
    // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW keeps latency low safely.
    createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
  }

  private val fallbackModel: GenerativeModel by lazy {
    createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
  }

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) {
        throw e
      }
      Log.w(TAG, "Primary model hit transient error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  override suspend fun explain(input: String): MeaningExplanation {
    val trimmed = input.trim()
    val prompt = "Explain this English input for a beginner Hindi speaker:\n$trimmed"

    val jsonString =
      runWithFallback { model ->
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
          val delta = chunk.text
          if (!delta.isNullOrEmpty()) {
            buffer.append(delta)
          }
        }
        buffer.toString()
      }

    if (jsonString.isBlank()) {
      throw IllegalStateException("The AI returned an empty response. Please try again.")
    }

    return parseExplanation(rawInput = trimmed, jsonString = jsonString)
  }

  private fun parseExplanation(rawInput: String, jsonString: String): MeaningExplanation {
    val json = JSONObject(jsonString)
    val inputType = json.optString("inputType", "WORD").uppercase()

    return if (inputType == "SENTENCE") {
      val difficultArray = json.optJSONArray("difficultWords") ?: JSONArray()
      val difficultWords =
        (0 until difficultArray.length()).mapNotNull { index ->
          val obj = difficultArray.optJSONObject(index) ?: return@mapNotNull null
          val word = obj.optString("word").trim()
          if (word.isEmpty()) return@mapNotNull null
          DifficultWord(
            word = word,
            simpleEnglish = obj.optString("simpleEnglish").trim(),
            hindi = obj.optString("hindi").trim(),
            hinglish = obj.optString("hinglish").trim(),
          )
        }

      MeaningExplanation.SentenceExplanation(
        originalText = rawInput,
        hindiMeaning = json.optString("hindiMeaning").trim(),
        hinglishMeaning = json.optString("hinglishMeaning").trim(),
        difficultWords = difficultWords,
      )
    } else {
      val examplesArray = json.optJSONArray("examples") ?: JSONArray()
      val examples =
        (0 until examplesArray.length()).mapNotNull { index ->
          val obj = examplesArray.optJSONObject(index) ?: return@mapNotNull null
          val english = obj.optString("english").trim()
          val hinglish = obj.optString("hinglish").trim()
          if (english.isEmpty()) return@mapNotNull null
          ExampleSentence(english = english, hinglish = hinglish)
        }

      val word = json.optString("word").trim().ifEmpty { rawInput }
      MeaningExplanation.WordExplanation(
        word = word,
        partOfSpeech = json.optString("partOfSpeech").trim().ifEmpty { "Word" },
        simpleEnglish = json.optString("simpleEnglish").trim(),
        hindiMeaning = json.optString("hindiMeaning").trim(),
        hinglishMeaning = json.optString("hinglishMeaning").trim(),
        pronunciation = json.optString("pronunciation").trim().ifEmpty { word.lowercase() },
        examples = examples,
      )
    }
  }
}
