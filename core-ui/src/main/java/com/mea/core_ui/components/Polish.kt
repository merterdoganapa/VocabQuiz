package com.mea.core_ui.components

import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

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
import androidx.compose.foundation.layout.fillMaxSize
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

/** Three dots that bounce one after another: the app's loading indicator (replaces the stock spinner). */
@Composable
fun LexiconLoading(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    dotSize: Dp = 14.dp,
    mascot: Boolean = false,
) {
    if (mascot) {
        // Full-screen loading: the bird waits above the dots.
        androidx.compose.foundation.layout.Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Mascot(MascotMood.Idle, size = 84.dp)
            LexiconLoading(color = color, dotSize = dotSize)
        }
        return
    }
    val transition = rememberInfiniteTransition(label = "loading")
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(dotSize * 0.7f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) { i ->
            val t by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = keyframes {
                        durationMillis = 1100
                        0f at 0 + i * 140 using FastOutSlowInEasing
                        1f at 280 + i * 140 using FastOutSlowInEasing
                        0f at 560 + i * 140 using FastOutSlowInEasing
                        0f at 1100
                    },
                ),
                label = "dot$i",
            )
            Box(
                Modifier
                    .size(dotSize)
                    .graphicsLayer {
                        translationY = -t * dotSize.toPx() * 1.1f
                        val s = 1f + 0.25f * t
                        scaleX = s; scaleY = s
                    }
                    .background(color.copy(alpha = 0.55f + 0.45f * t), CircleShape),
            )
        }
    }
}

/** Centred [LexiconLoading] filling its parent. */
@Composable
fun LoadingState(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LexiconLoading(color = color) }
}

/**
 * Slides in from below while fading, [index] x 55 ms after the screen appears. It plays once per item: when the item is
 * scrolled back into view later it simply shows.
 */
fun Modifier.staggeredEntrance(index: Int, key: Any = Unit): Modifier = composed {
    var played by rememberSaveable(key) { mutableStateOf(false) }
    val progress = remember { Animatable(if (played) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!played) {
            delay((index * 55L).coerceAtMost(420L))
            progress.animateTo(1f, tween(560, easing = Motion.Arrive))
            played = true
        }
    }
    graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 36.dp.toPx()
        scaleX = 0.94f + 0.06f * progress.value
        scaleY = scaleX
    }
}

/** A very slow grow-and-shrink that draws the eye to the main action. */
fun Modifier.breathe(amount: Float = 0.025f): Modifier = composed {
    val s by rememberInfiniteTransition(label = "breathe").animateFloat(
        1f, 1f + amount,
        infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breatheScale",
    )
    graphicsLayer { scaleX = s; scaleY = s }
}

/** A small flicker for flame icons: a quick pulse and slight tilt. */
fun Modifier.flicker(): Modifier = composed {
    val t by rememberInfiniteTransition(label = "flicker").animateFloat(
        0f, 1f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "flickerT",
    )
    graphicsLayer {
        val s = 1f + 0.12f * t
        scaleX = s; scaleY = s
        rotationZ = (t - 0.5f) * 8f
    }
}

/** A number that counts up to [value] when it first shows or changes. */
@Composable
fun AnimatedCounter(
    value: Int,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleMedium,
    color: Color = MaterialTheme.colorScheme.onSurface,
    format: (Int) -> String = { it.toString() },
) {
    val shown by animateIntAsState(value, tween(900, easing = FastOutSlowInEasing), label = "counter")
    androidx.compose.material3.Text(format(shown), modifier, style = style, color = color)
}


/**
 * A short burst of sparks and an expanding ring around the element when [active] turns true.
 * Drawn over the content without clipping, so it spills past the edges.
 */
fun Modifier.sparkleWhen(active: Boolean, color: Color, particles: Int = 14): Modifier = composed {
    val progress = remember { Animatable(1f) }
    LaunchedEffect(active) {
        if (active) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
        }
    }
    drawWithContent {
        drawContent()
        val p = progress.value
        if (p < 1f) {
            val center = Offset(size.width * 0.92f, size.height / 2f)
            val fade = (1f - p * p).coerceIn(0f, 1f)
            drawCircle(color.copy(alpha = 0.7f * fade), radius = 14.dp.toPx() + 90.dp.toPx() * p, center = center, style = Stroke(3.dp.toPx() * fade))
            for (i in 0 until particles) {
                val angle = (i * 360f / particles + (i % 3) * 9f) * (Math.PI / 180.0)
                val dist = (26.dp.toPx() + (46 + (i % 4) * 14).dp.toPx() * p)
                val pos = Offset(center.x + (Math.cos(angle) * dist).toFloat(), center.y + (Math.sin(angle) * dist).toFloat())
                drawCircle(color.copy(alpha = fade), radius = (4f + (i % 3) * 1.5f).dp.toPx() * (1f - p * 0.5f), center = pos)
            }
        }
    }
}


/** Each item jumps once, [index] * 60 ms apart, when [active] turns true: a wave along a row of letters. */
fun Modifier.hopWhen(active: Boolean, index: Int): Modifier = composed {
    val lift = remember { Animatable(0f) }
    LaunchedEffect(active) {
        if (active) {
            delay(index * 60L)
            lift.animateTo(-14f, tween(140, easing = FastOutSlowInEasing))
            lift.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
        }
    }
    graphicsLayer { translationY = lift.value.dp.toPx() }
}

/** Grows from small with a bounce whenever [key] changes (a letter dropping into a slot, a combo going up). */
fun Modifier.popOnChange(key: Any?): Modifier = composed {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(key) {
        scale.snapTo(0.6f)
        scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
    }
    graphicsLayer { scaleX = scale.value; scaleY = scale.value }
}

/** A quick heartbeat pulse for urgent numbers, only while [active]. */
fun Modifier.pulseWhen(active: Boolean): Modifier = composed {
    val s by rememberInfiniteTransition(label = "pulse").animateFloat(
        1f, if (active) 1.25f else 1f,
        infiniteRepeatable(tween(450, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulseScale",
    )
    graphicsLayer { scaleX = s; scaleY = s }
}

/** Sinks a little while [source] is pressed and springs back: for controls that are not a [TactileBox]. */
fun Modifier.pressScale(source: androidx.compose.foundation.interaction.InteractionSource): Modifier = composed {
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "pressScale")
    graphicsLayer { scaleX = scale; scaleY = scale }
}
