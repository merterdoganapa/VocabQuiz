package com.mea.core_ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Two-button confirmation, used before abandoning a quiz or flashcard session. Staying ([dismissText])
 * is the prominent button, so an accidental tap does not throw the session away.
 */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    LexiconDialog(
        title = title,
        message = message,
        mood = MascotMood.Sad,
        onDismiss = onDismiss,
        buttons = {
            LexiconButton(dismissText, onClick = onDismiss, modifier = Modifier.fillMaxWidth())
            LexiconOutlinedButton(confirmText, onClick = onConfirm, modifier = Modifier.fillMaxWidth())
        },
    )
}
