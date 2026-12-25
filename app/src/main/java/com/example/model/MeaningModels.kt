package com.example.model

enum class InputKind {
  WORD,
  SENTENCE,
}

enum class MessageSender {
  USER,
  ASSISTANT,
}

data class ExampleSentence(
  val english: String,
  val hinglish: String,
)

data class DifficultWord(
  val word: String,
  val simpleEnglish: String,
  val hindi: String,
  val hinglish: String,
)

sealed interface MeaningExplanation {

  data class WordExplanation(
    val word: String,
    val partOfSpeech: String,
    val simpleEnglish: String,
    val hindiMeaning: String,
    val hinglishMeaning: String,
    val pronunciation: String,
    val examples: List<ExampleSentence>,
  ) : MeaningExplanation

  data class SentenceExplanation(
    val originalText: String,
    val hindiMeaning: String,
    val hinglishMeaning: String,
    val difficultWords: List<DifficultWord>,
  ) : MeaningExplanation
}

data class ChatMessage(
  val id: Long,
  val sender: MessageSender,
  val text: String,
  val inputKind: InputKind? = null,
  val explanation: MeaningExplanation? = null,
  val errorMessage: String? = null,
  val timestampMs: Long = System.currentTimeMillis(),
)

data class StarterPrompt(
  val label: String,
  val query: String,
  val kind: InputKind,
)

data class MeaningUiState(
  val inputText: String = "",
  val messages: List<ChatMessage> = emptyList(),
  val isLoading: Boolean = false,
  val starterPrompts: List<StarterPrompt> = defaultStarters(),
)

private fun defaultStarters(): List<StarterPrompt> =
  listOf(
    StarterPrompt(label = "Resilient", query = "Resilient", kind = InputKind.WORD),
    StarterPrompt(label = "Curious", query = "Curious", kind = InputKind.WORD),
    StarterPrompt(label = "Gratitude", query = "Gratitude", kind = InputKind.WORD),
    StarterPrompt(
      label = "Example sentence",
      query = "She was nervous before the interview, yet she spoke confidently.",
      kind = InputKind.SENTENCE,
    ),
  )

fun classifyInput(raw: String): InputKind {
  val cleaned = raw.trim()
  if (cleaned.isEmpty()) return InputKind.WORD
  val words = cleaned.split(Regex("\\s+")).filter { it.isNotBlank() }
  val hasSentencePunctuation = cleaned.any { it == '.' || it == '?' || it == '!' || it == ',' }
  return if (words.size <= 2 && !hasSentencePunctuation && cleaned.length <= 28) {
    InputKind.WORD
  } else {
    InputKind.SENTENCE
  }
}
