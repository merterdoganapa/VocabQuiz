package com.mea.core_ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mea.core_ui.theme.Spacing

/**
 * The app's popup: a rounded tactile card that springs into place, with the bird peeking over its top edge.
 * Pass [mood] = null for dense content (such as a time picker) where the bird would be in the way.
 * [buttons] are laid out full width below the content.
 */
@Composable
fun LexiconDialog(
    title: String,
    onDismiss: () -> Unit,
    message: String? = null,
    mood: MascotMood? = MascotMood.Happy,
    buttons: @Composable ColumnScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val scale = remember { Animatable(0.82f) }
        val alpha = remember { Animatable(0f) }
        LaunchedEffect(Unit) { alpha.animateTo(1f, tween(180)) }
        LaunchedEffect(Unit) { scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)) }
        val scheme = MaterialTheme.colorScheme
        val shape = MaterialTheme.shapes.extraLarge
        Box(
            Modifier
                .padding(horizontal = Spacing.lg)
                .widthIn(max = 420.dp)
                .graphicsLayer { scaleX = scale.value; scaleY = scale.value; this.alpha = alpha.value },
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                Modifier
                    .padding(top = if (mood != null) 56.dp else 0.dp)
                    .fillMaxWidth()
                    .background(scheme.outlineVariant, shape)
                    .padding(bottom = 6.dp)
                    .background(scheme.surface, shape)
                    .border(2.dp, scheme.outlineVariant, shape)
                    .verticalScroll(rememberScrollState())
                    .padding(start = Spacing.md, end = Spacing.md, bottom = Spacing.md, top = if (mood != null) 44.dp else Spacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                Text(title, style = MaterialTheme.typography.headlineSmall, color = scheme.onSurface, textAlign = TextAlign.Center)
                if (message != null) {
                    Text(message, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
                content()
                buttons()
            }
            if (mood != null) Mascot(mood, size = 96.dp)
        }
    }
}
