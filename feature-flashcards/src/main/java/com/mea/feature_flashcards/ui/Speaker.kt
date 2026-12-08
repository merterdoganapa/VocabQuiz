package com.mea.feature_flashcards.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/** Thin wrapper over [TextToSpeech] whose lifecycle follows the composition. */
class Speaker(context: Context) {
    private var ready = false
    private var tts: TextToSpeech? = TextToSpeech(context) { status ->
        ready = status == TextToSpeech.SUCCESS
    }

    fun speak(text: String, locale: Locale) {
        if (!ready || text.isBlank()) return
        tts?.apply {
            language = locale
            speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ready = false
    }
}

@Composable
fun rememberSpeaker(): Speaker {
    val context = LocalContext.current
    val speaker = remember { Speaker(context.applicationContext) }
    DisposableEffect(speaker) { onDispose { speaker.release() } }
    return speaker
}
