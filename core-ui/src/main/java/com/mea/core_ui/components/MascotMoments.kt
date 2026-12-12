package com.mea.core_ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.stringResource
import com.mea.core_data.R as CoreR
import kotlinx.coroutines.delay

/** The first time a learner opens an activity, the mascot explains how it works. */
@Composable
fun MascotGuide(key: String, title: Int, message: Int, ready: Boolean = true) {
    val host = LocalMascotHost.current
    val heading = stringResource(title)
    val body = stringResource(message)
    val ok = stringResource(CoreR.string.mascot_got_it)
    LaunchedEffect(ready) {
        if (!ready) return@LaunchedEffect
        delay(500)
        host.showOnce("guide_$key", MascotMessage("guide_$key", heading, body, MascotMood.Happy, MascotAction(ok)))
    }
}

/**
 * What the mascot says once a session's result is on screen: a save problem first, otherwise praise for a strong
 * run or a nudge to review after a weak one. A middling result gets no interruption.
 */
@Composable
fun MascotSessionMoment(
    ratio: Float,
    savedOffline: Boolean,
    progressSaved: Boolean,
    xpGained: Int,
    onReview: (() -> Unit)? = null,
) {
    val host = LocalMascotHost.current
    val name = LocalMascotName.current
    val ok = MascotAction(stringResource(CoreR.string.mascot_ok))
    val message = when {
        savedOffline -> MascotMessage(
            "session_offline", stringResource(CoreR.string.mascot_offline_title),
            stringResource(CoreR.string.mascot_offline_text), MascotMood.Idle, ok,
        )
        !progressSaved -> MascotMessage(
            "session_unsaved", stringResource(CoreR.string.mascot_unsaved_title),
            stringResource(CoreR.string.mascot_unsaved_text), MascotMood.Sad, ok,
        )
        ratio >= 0.8f -> MascotMessage(
            "session_great", stringResource(CoreR.string.mascot_great_title),
            if (xpGained > 0) stringResource(CoreR.string.mascot_great_xp, name, xpGained)
            else stringResource(CoreR.string.mascot_great_text, name),
            MascotMood.Cheer, ok,
        )
        ratio < 0.5f -> MascotMessage(
            "session_weak", stringResource(CoreR.string.mascot_weak_title),
            stringResource(CoreR.string.mascot_weak_text), MascotMood.Sad,
            primary = if (onReview != null) MascotAction(stringResource(CoreR.string.mascot_review_now), onReview) else ok,
            secondary = if (onReview != null) MascotAction(stringResource(CoreR.string.mascot_later)) else null,
        )
        else -> return
    }
    // Late enough for the score ring to finish filling.
    LaunchedEffect(Unit) {
        delay(1600)
        host.show(message)
    }
}
