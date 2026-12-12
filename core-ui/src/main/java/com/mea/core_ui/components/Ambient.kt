package com.mea.core_ui.components

import androidx.compose.ui.draw.drawWithContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.mea.core_ui.theme.LexiconTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Three soft colour blobs drifting slowly behind a screen, so no page ever sits completely still.
 * [accent] tints the first blob with the activity's colour.
 */
fun Modifier.ambientBackground(accent: Color? = null): Modifier = composed {
    val t by rememberInfiniteTransition(label = "ambient").animateFloat(
        0f, (2 * PI).toFloat(),
        infiniteRepeatable(tween(18_000, easing = LinearEasing), RepeatMode.Restart),
        label = "ambientT",
    )
    val first = accent ?: MaterialTheme.colorScheme.primary
    val second = LexiconTheme.colors.accentQuiz
    val third = LexiconTheme.colors.accentMatch
    drawBehind {
        fun blob(color: Color, x: Float, y: Float, radius: Float, alpha: Float) {
            val center = Offset(size.width * x, size.height * y)
            drawCircle(Brush.radialGradient(listOf(color.copy(alpha = alpha), Color.Transparent), center, radius), radius, center)
        }
        blob(first, 0.15f + 0.12f * cos(t), 0.10f + 0.05f * sin(t), size.width * 0.85f, 0.16f)
        blob(second, 0.95f + 0.08f * sin(t), 0.45f + 0.08f * cos(t), size.width * 0.70f, 0.09f)
        blob(third, 0.20f + 0.10f * sin(t * 2), 0.90f + 0.04f * cos(t), size.width * 0.80f, 0.10f)
    }
}

/** Endless gentle float up and down; [phase] (0..1) keeps neighbours out of step. */
fun Modifier.floatY(amplitude: Float = 6f, periodMs: Int = 2600, phase: Float = 0f): Modifier = composed {
    val t by rememberInfiniteTransition(label = "floatY").animateFloat(
        0f, (2 * PI).toFloat(),
        infiniteRepeatable(tween(periodMs, easing = LinearEasing), RepeatMode.Restart),
        label = "floatT",
    )
    graphicsLayer { translationY = amplitude.dp.toPx() * sin(t + phase * 2 * PI.toFloat()) }
}

private class Piece(val x: Float, val delay: Float, val speed: Float, val drift: Float, val spin: Float, val color: Int, val size: Float)

/** One shower of confetti drawn over the element when [active]: for a result worth celebrating. */
fun Modifier.confettiRain(active: Boolean, count: Int = 90): Modifier = composed {
    val lexicon = LexiconTheme.colors
    val colors = listOf(lexicon.accentQuiz, lexicon.accentMatch, lexicon.accentSpeed, lexicon.accentSpell, lexicon.streak, lexicon.success)
    val pieces = remember {
        List(count) {
            Piece(
                x = Random.nextFloat(),
                delay = Random.nextFloat() * 0.35f,
                speed = 0.8f + Random.nextFloat() * 0.7f,
                drift = Random.nextFloat() * 2f - 1f,
                spin = Random.nextFloat() * 1080f - 540f,
                color = Random.nextInt(6),
                size = 6f + Random.nextFloat() * 6f,
            )
        }
    }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(active) { if (active) progress.animateTo(1f, tween(3200, easing = LinearEasing)) }
    drawWithContent {
        drawContent()
        val p = progress.value
        if (!active || p <= 0f || p >= 1f) return@drawWithContent
        pieces.forEach { piece ->
            val local = (p - piece.delay) * piece.speed * 1.9f
            if (local <= 0f || local >= 1.15f) return@forEach
            val x = size.width * piece.x + piece.drift * 60.dp.toPx() * sin(local * 6f)
            val y = -20.dp.toPx() + local * size.height
            val w = piece.size.dp.toPx()
            rotate(piece.spin * local, Offset(x, y)) {
                drawRect(colors[piece.color], Offset(x - w / 2, y - w / 4), Size(w, w / 2), alpha = (1.15f - local).coerceIn(0f, 1f))
            }
        }
    }
}
