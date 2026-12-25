package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirebaseAiMeaningRepository
import com.example.data.MeaningRepository
import com.example.model.ChatMessage
import com.example.model.InputKind
import com.example.model.MeaningExplanation
import com.example.model.MeaningUiState
import com.example.model.MessageSender
import com.example.model.StarterPrompt
import com.example.model.classifyInput
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "MeaningViewModel"

class MeaningViewModel(
  private val repository: MeaningRepository = FirebaseAiMeaningRepository(),
) : ViewModel() {

  private val _uiState = MutableStateFlow(MeaningUiState())
  val uiState: StateFlow<MeaningUiState> = _uiState.asStateFlow()

  private var nextMessageId = 1L

  fun onInputChanged(value: String) {
    _uiState.update { it.copy(inputText = value) }
  }

  fun clearInput() {
    _uiState.update { it.copy(inputText = "") }
  }

  fun sendStarter(starter: StarterPrompt) {
    submitText(starter.query)
  }

  fun sendCurrentInput() {
    val current = _uiState.value.inputText.trim()
    if (current.isEmpty()) return
    _uiState.update { it.copy(inputText = "") }
    submitText(current)
  }

  fun retryQuery(query: String, errorMessageId: Long) {
    if (_uiState.value.isLoading) return
    _uiState.update { state ->
      state.copy(messages = state.messages.filterNot { it.id == errorMessageId })
    }
    requestExplanation(query)
  }

  fun clearConversation() {
    _uiState.update { it.copy(messages = emptyList(), inputText = "", isLoading = false) }
  }

  fun formatExplanationForCopy(explanation: MeaningExplanation): String =
    when (explanation) {
      is MeaningExplanation.WordExplanation ->
        buildString {
          appendLine("${explanation.word} (${explanation.partOfSpeech})")
          appendLine("Pronunciation: ${explanation.pronunciation}")
          appendLine("Simple English: ${explanation.simpleEnglish}")
          appendLine("Hindi: ${explanation.hindiMeaning}")
          appendLine("Hinglish: ${explanation.hinglishMeaning}")
          if (explanation.examples.isNotEmpty()) {
            appendLine("Examples:")
            explanation.examples.forEachIndexed { index, example ->
              appendLine("${index + 1}. ${example.english} — ${example.hinglish}")
            }
          }
        }.trim()
      is MeaningExplanation.SentenceExplanation ->
        buildString {
          appendLine("Sentence: ${explanation.originalText}")
          appendLine("Hindi: ${explanation.hindiMeaning}")
          appendLine("Hinglish: ${explanation.hinglishMeaning}")
          if (explanation.difficultWords.isNotEmpty()) {
            appendLine("Difficult Words:")
            explanation.difficultWords.forEach { word ->
              appendLine("• ${word.word}: ${word.hinglish} (${word.hindi}) — ${word.simpleEnglish}")
            }
          }
        }.trim()
    }

  private fun submitText(rawText: String) {
    val trimmed = rawText.trim()
    if (trimmed.isEmpty() || _uiState.value.isLoading) return

    val userMessage =
      ChatMessage(
        id = nextMessageId++,
        sender = MessageSender.USER,
        text = trimmed,
        inputKind = classifyInput(trimmed),
      )

    _uiState.update { it.copy(messages = it.messages + userMessage) }
    requestExplanation(trimmed)
  }

  private fun requestExplanation(trimmed: String) {
    _uiState.update { it.copy(isLoading = true) }

    viewModelScope.launch {
      try {
        val result = repository.explain(trimmed)
        val assistantMessage =
          ChatMessage(
            id = nextMessageId++,
            sender = MessageSender.ASSISTANT,
            text = trimmed,
            inputKind =
              when (result) {
                is MeaningExplanation.WordExplanation -> InputKind.WORD
                is MeaningExplanation.SentenceExplanation -> InputKind.SENTENCE
              },
            explanation = result,
          )
        _uiState.update { it.copy(messages = it.messages + assistantMessage, isLoading = false) }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "AI explanation timed out after fallback attempt", e)
        appendError(trimmed, "The request timed out. Please check your connection and try again.")
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Firebase AI explanation failed", e)
        appendError(trimmed, e.localizedMessage ?: "Could not prepare explanation. Please try again.")
      }
    }
  }

  private fun appendError(originalText: String, message: String) {
    val errorMessage =
      ChatMessage(
        id = nextMessageId++,
        sender = MessageSender.ASSISTANT,
        text = originalText,
        errorMessage = message,
      )
    _uiState.update { it.copy(messages = it.messages + errorMessage, isLoading = false) }
  }
}
