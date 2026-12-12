package com.mea.core_ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale

/** A flame whose outer and inner tongues sway apart. Grey and still when [lit] is false. */
@Composable
fun FlamePicture(modifier: Modifier = Modifier, lit: Boolean = true) {
    val wave by rememberInfiniteTransition(label = "flame").animateFloat(
        0f, 1f, infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "flameWave",
    )
    Canvas(modifier) {
        val u = size.minDimension / 32f
        val t = if (lit) wave else 0.5f
        flame(u, sway = (t - 0.5f) * 3f, stretch = 1f + 0.07f * t, color = if (lit) Color(0xFFF97316) else Color(0xFFB8BCC8))
        scale(0.55f, pivot = Offset(16f * u, 29f * u)) {
            flame(u, sway = (0.5f - t) * 4f, stretch = 1.08f - 0.08f * t, color = if (lit) Color(0xFFFFD23F) else Color(0xFFD9DCE4))
        }
    }
}

private fun DrawScope.flame(u: Float, sway: Float, stretch: Float, color: Color) {
    fun y(v: Float) = (29f - (29f - v) * stretch) * u
    val path = Path().apply {
        moveTo((16f + sway) * u, y(2f))
        cubicTo((19f + sway) * u, y(9f), 27f * u, y(12f), 27f * u, y(19.5f))
        cubicTo(27f * u, y(25.5f), 22f * u, y(29f), 16f * u, y(29f))
        cubicTo(10f * u, y(29f), 5f * u, y(25.5f), 5f * u, y(19.5f))
        cubicTo(5f * u, y(15f), 8f * u, y(12.5f), 9.5f * u, y(9.5f))
        cubicTo(11f * u, y(13f), 12.5f * u, y(13.5f), 13f * u, y(12f))
        cubicTo(13.5f * u, y(8f), (14.5f + sway) * u, y(5f), (16f + sway) * u, y(2f))
        close()
    }
    drawPath(path, color)
}

/** A cut gem that a glint sweeps across every few seconds. */
@Composable
fun GemPicture(modifier: Modifier = Modifier) {
    val sweep by rememberInfiniteTransition(label = "gem").animateFloat(
        0f, 1f, infiniteRepeatable(tween(2800, easing = LinearEasing)), label = "gemSweep",
    )
    Canvas(modifier) {
        val u = size.minDimension / 32f
        val body = Path().apply {
            moveTo(8f * u, 4f * u); lineTo(24f * u, 4f * u); lineTo(30f * u, 12f * u)
            lineTo(16f * u, 29f * u); lineTo(2f * u, 12f * u); close()
        }
        drawPath(body, Color(0xFF6366F1))
        val top = Path().apply {
            moveTo(8f * u, 4f * u); lineTo(24f * u, 4f * u); lineTo(30f * u, 12f * u); lineTo(2f * u, 12f * u); close()
        }
        drawPath(top, Color(0xFF8B8EF8))
        val face = Path().apply { moveTo(10f * u, 12f * u); lineTo(22f * u, 12f * u); lineTo(16f * u, 29f * u); close() }
        drawPath(face, Color(0xFFA5B4FC))
        // The glint crosses in the first third of each turn, then waits.
        val x = (-12f + sweep * 3f * 48f) * u
        if (sweep < 0.34f) clipPath(body) {
            drawLine(Color.White.copy(alpha = 0.75f), Offset(x, 0f), Offset(x - 12f * u, 32f * u), 4f * u, StrokeCap.Round)
        }
    }
}
