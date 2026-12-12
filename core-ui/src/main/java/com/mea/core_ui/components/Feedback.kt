package com.mea.core_ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/** Full-screen scrim with a spinner. Swallows touches while visible. */
@Composable
fun LoadingOverlay(visible: Boolean, modifier: Modifier = Modifier) {
    if (!visible) return
    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f))
            .clickable(enabled = true, onClick = {}),
        contentAlignment = Alignment.Center,
    ) {
        LexiconLoading(color = MaterialTheme.colorScheme.secondary)
    }
}

/** Centered message with an optional retry action, for empty and error states. */
@Composable
fun MessageState(
    message: String,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    androidx.compose.foundation.layout.Column(
        modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(
            16.dp,
            Alignment.CenterVertically,
        ),
    ) {
        // The bird carries every empty and error page; [icon] is kept for callers but no longer drawn.
        Mascot(
            if (icon == null && actionText != null) MascotMood.Sad else MascotMood.Sleepy,
            Modifier.staggeredEntrance(0, "msg-bird"),
            size = 120.dp,
        )
        androidx.compose.material3.Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        if (actionText != null && onAction != null) {
            LexiconOutlinedButton(text = actionText, onClick = onAction)
        }
    }
}
