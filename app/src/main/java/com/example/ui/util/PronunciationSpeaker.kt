package com.example.ui.util

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

class PronunciationSpeaker(context: Context) {
  private var isReady = false
  private var tts: TextToSpeech? = null

  init {
    tts =
      TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
          val engine = tts
          val langResult = engine?.setLanguage(Locale.US)
          isReady =
            langResult != TextToSpeech.LANG_MISSING_DATA &&
              langResult != TextToSpeech.LANG_NOT_SUPPORTED
          engine?.setSpeechRate(0.88f)
        }
      }
  }

  fun speak(text: String): Boolean {
    val engine = tts ?: return false
    if (!isReady) return false
    val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "pronunciation_${text.hashCode()}")
    return result == TextToSpeech.SUCCESS
  }

  fun release() {
    tts?.stop()
    tts?.shutdown()
    tts = null
    isReady = false
  }
}

@Composable
fun rememberPronunciationSpeaker(): PronunciationSpeaker {
  val context = LocalContext.current
  val speaker = remember(context) { PronunciationSpeaker(context) }
  DisposableEffect(speaker) {
    onDispose { speaker.release() }
  }
  return speaker
}
