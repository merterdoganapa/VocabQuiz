package com.mea.core_ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.composed
import androidx.compose.ui.unit.dp

/** A soft moving highlight, used by skeleton placeholders instead of a lone spinner. */
fun Modifier.shimmer(base: Color, highlight: Color): Modifier = composed {
    val x by rememberInfiniteTransition(label = "shimmer").animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmerX",
    )
    drawWithContent {
        drawContent()
        val w = size.width
        drawRect(
            Brush.linearGradient(
                colors = listOf(base, highlight, base),
                start = Offset(w * (x - 0.3f), 0f),
                end = Offset(w * x, size.height),
            ),
            size = Size(w, size.height),
        )
    }
}

/** A rounded placeholder block that shimmers while real content loads. */
@Composable
fun SkeletonBlock(modifier: Modifier = Modifier, height: Dp = 80.dp, shape: Shape = RoundedCornerShape(24.dp)) {
    val base = MaterialTheme.colorScheme.surfaceVariant
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .shimmer(base, MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
    )
}

/** Circular progress with [content] (a number or icon) in the middle. */
@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    strokeWidth: Dp = 9.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    content: @Composable () -> Unit = {},
) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(700), label = "ring")
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val stroke = Stroke(strokeWidth.toPx(), cap = StrokeCap.Round)
            val inset = strokeWidth.toPx() / 2
            val arc = Size(this.size.width - inset * 2, this.size.height - inset * 2)
            drawArc(trackColor, 0f, 360f, false, topLeft = Offset(inset, inset), size = arc, style = stroke)
            if (animated > 0f) drawArc(color, -90f, 360f * animated, false, topLeft = Offset(inset, inset), size = arc, style = stroke)
        }
        content()
    }
}

/** Wiggles sideways each time [trigger] turns true: the "no" of a wrong answer. */
fun Modifier.shakeWhen(trigger: Boolean): Modifier = composed {
    val offset = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger) {
            for (target in listOf(-14f, 12f, -9f, 6f, 0f)) offset.animateTo(target, tween(50))
        }
    }
    graphicsLayer { translationX = offset.value * density }
}

/** A short springy grow-and-settle each time [trigger] turns true: the "yes" of a right answer. */
fun Modifier.popWhen(trigger: Boolean): Modifier = composed {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(trigger) {
        if (trigger) {
            scale.animateTo(1.08f, tween(90))
            scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
        }
    }
    graphicsLayer { scaleX = scale.value; scaleY = scale.value }
}
