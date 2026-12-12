package com.mea.core_ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.mea.core_ui.R

/** Plays the sound for a judged answer. Silent where nothing provides it, as in previews and tests. */
fun interface AnswerSounds {
    fun play(correct: Boolean)
}

val LocalAnswerSounds = staticCompositionLocalOf { AnswerSounds {} }

/** The two sounds, loaded once; [enabled] is asked at each play so the setting applies at once. */
@Composable
fun rememberAnswerSounds(enabled: Boolean): AnswerSounds {
    val context = LocalContext.current.applicationContext
    val on = rememberUpdatedState(enabled)
    val player = remember(context) { AnswerPlayer(context) }
    DisposableEffect(player) { onDispose { player.release() } }
    return remember(player) { AnswerSounds { correct -> if (on.value) player.play(correct) } }
}

private class AnswerPlayer(context: Context) {
    // Follows the media volume, like the word pronunciations.
    private val pool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
    private val right = pool.load(context, R.raw.answer_right, 1)
    private val wrong = pool.load(context, R.raw.answer_wrong, 1)

    fun play(correct: Boolean) {
        pool.play(if (correct) right else wrong, 0.8f, 0.8f, 1, 0, 1f)
    }

    fun release() = pool.release()
}

/** Sounds [verdict] each time it turns into an answer; null means nothing has been judged. */
@Composable
fun AnswerSound(verdict: Boolean?) {
    val sounds = LocalAnswerSounds.current
    LaunchedEffect(verdict) { if (verdict != null) sounds.play(verdict) }
}
