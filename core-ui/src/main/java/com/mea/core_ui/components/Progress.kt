package com.mea.core_ui.components

import kotlin.math.roundToInt
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Rounded, animated progress bar for flashcard and quiz sessions. [progress] is 0f..1f. */
@Composable
fun LexiconProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.secondary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    height: androidx.compose.ui.unit.Dp = 12.dp,
    animationSpec: androidx.compose.animation.core.AnimationSpec<Float> = tween(800, easing = FastOutSlowInEasing),
) {
    // Starts empty and grows to the value, so bars fill in when a screen appears and glide on every later change.
    var target by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(progress) { target = progress.coerceIn(0f, 1f) }
    val animated by animateFloatAsState(target, animationSpec, label = "progress")
    val shine by rememberInfiniteTransition(label = "shine").animateFloat(
        -0.5f, 2.5f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "shineX",
    )
    val shape = RoundedCornerShape(50)
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(trackColor),
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .layout { measurable, constraints ->
                    val filled = (constraints.maxWidth * animated).roundToInt()
                    val width = if (animated > 0f) filled.coerceAtLeast(constraints.maxHeight).coerceAtMost(constraints.maxWidth) else 0
                    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                    layout(width, placeable.height) { placeable.place(0, 0) }
                }
                .clip(shape)
                .background(color)
                .drawWithContent {
                    // Gloss along the top, plus a highlight that sweeps across now and then.
                    drawRoundRect(
                        Color.White.copy(alpha = 0.25f),
                        topLeft = Offset(size.height * 0.4f, size.height * 0.18f),
                        size = Size((size.width - size.height * 0.8f).coerceAtLeast(0f), size.height * 0.22f),
                        cornerRadius = CornerRadius(size.height),
                    )
                    val x = size.width * shine
                    drawRect(
                        Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.35f), Color.Transparent), x - size.height * 3, x + size.height * 3),
                    )
                },
        )
    }
}
