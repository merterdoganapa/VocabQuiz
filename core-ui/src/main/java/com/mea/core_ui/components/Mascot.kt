package com.mea.core_ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

enum class MascotMood { Idle, Happy, Sad, Sleepy, Cheer }

private val Body = Color(0xFFFFC53D)
private val BodyDark = Color(0xFFF0A81C)
private val Beak = Color(0xFFFF7A29)
private val Ink = Color(0xFF2B2140)

/**
 * "Lexi", the app's little bird. Always moving a little: it bobs, blinks at random, its pupils drift,
 * and its face and wings follow [mood] (happy squint, droopy brows, sleepy eyes with floating Zs, cheering jumps).
 */
@Composable
fun Mascot(mood: MascotMood, modifier: Modifier = Modifier, size: Dp = 96.dp) {
    val transition = rememberInfiniteTransition(label = "mascot")
    val phase by transition.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart),
        label = "mascotPhase",
    )
    val blink = remember { Animatable(0f) }
    LaunchedEffect(mood) {
        if (mood == MascotMood.Idle || mood == MascotMood.Sad) {
            while (true) {
                delay(Random.nextLong(2200, 4800))
                blink.animateTo(1f, tween(90))
                blink.animateTo(0f, tween(120))
            }
        }
    }
    Canvas(modifier.size(size).popOnChange(mood)) {
        val u = this.size.minDimension / 100f
        val wave = sin(phase * 2f * PI.toFloat())
        val hop = if (mood == MascotMood.Cheer) -abs(sin(phase * 4f * PI.toFloat())) * 9f else wave * 2f
        // Ground shadow shrinks as the bird lifts.
        drawOval(Color.Black.copy(alpha = 0.12f), Offset(26f * u, 90f * u), Size(48f * u * (1f + hop / 60f), 7f * u))
        drawBird(u, hop, phase, mood, blink.value)
    }
}

private fun DrawScope.drawBird(u: Float, hop: Float, phase: Float, mood: MascotMood, blink: Float) {
    val dy = hop * u
    fun o(x: Float, y: Float) = Offset(x * u, y * u + dy)
    val cycle = phase * 2f * PI.toFloat()
    val excited = mood == MascotMood.Happy || mood == MascotMood.Cheer
    val flap = if (excited) sin(cycle * 4f) * 22f else sin(cycle) * 4f

    // Wings, behind the body.
    rotate(-flap - 8f, o(18f, 56f)) { drawOval(BodyDark, o(6f, 44f), Size(20f * u, 36f * u)) }
    rotate(flap + 8f, o(82f, 56f)) { drawOval(BodyDark, o(74f, 44f), Size(20f * u, 36f * u)) }
    // Feet.
    drawRoundRect(Beak, o(33f, 84f), Size(12f * u, 6f * u), androidx.compose.ui.geometry.CornerRadius(3f * u))
    drawRoundRect(Beak, o(55f, 84f), Size(12f * u, 6f * u), androidx.compose.ui.geometry.CornerRadius(3f * u))
    // Body and belly.
    drawOval(Body, o(14f, 20f), Size(72f * u, 68f * u))
    drawOval(Color.White.copy(alpha = 0.4f), o(30f, 50f), Size(40f * u, 34f * u))
    // Tuft.
    rotate(-18f, o(42f, 20f)) { drawOval(BodyDark, o(38f, 8f), Size(7f * u, 16f * u)) }
    drawOval(BodyDark, o(46.5f, 5f), Size(7f * u, 18f * u))
    rotate(18f, o(58f, 20f)) { drawOval(BodyDark, o(55f, 8f), Size(7f * u, 16f * u)) }

    val look = sin(cycle * 0.5f) * 2.4f
    val eyeY = 44f
    val eyes = listOf(37f, 63f)
    when (mood) {
        MascotMood.Happy, MascotMood.Cheer -> eyes.forEach { x ->
            drawArc(Ink, 200f, 140f, false, o(x - 8f, eyeY - 6f), Size(16f * u, 16f * u), style = Stroke(3.6f * u, cap = StrokeCap.Round))
        }
        MascotMood.Sleepy -> eyes.forEach { x ->
            drawArc(Ink, 20f, 140f, false, o(x - 8f, eyeY - 10f), Size(16f * u, 16f * u), style = Stroke(3.4f * u, cap = StrokeCap.Round))
        }
        else -> eyes.forEach { x ->
            val h = 22f * (1f - blink * 0.92f)
            drawOval(Color.White, o(x - 11f, eyeY - h / 2f), Size(22f * u, h * u))
            if (blink < 0.6f) {
                val py = if (mood == MascotMood.Sad) 3f else 0f
                drawCircle(Ink, 5.6f * u * (1f - blink), o(x + look, eyeY + py))
                drawCircle(Color.White, 1.6f * u, o(x + look + 1.8f, eyeY + py - 2f))
            }
        }
    }
    if (mood == MascotMood.Sad) {
        // Worried brows slanting up toward the middle.
        drawLine(Ink, o(27f, 35f), o(44f, 30f), 3f * u, StrokeCap.Round)
        drawLine(Ink, o(73f, 35f), o(56f, 30f), 3f * u, StrokeCap.Round)
    }
    if (excited) {
        drawCircle(Color(0xFFFF8FA3).copy(alpha = 0.55f), 5f * u, o(27f, 57f))
        drawCircle(Color(0xFFFF8FA3).copy(alpha = 0.55f), 5f * u, o(73f, 57f))
    }
    // Beak.
    val beak = Path().apply {
        moveTo(43f * u, 54f * u + dy)
        lineTo(57f * u, 54f * u + dy)
        lineTo(50f * u, (if (mood == MascotMood.Sad) 60f else 64f) * u + dy)
        close()
    }
    drawPath(beak, Beak)

    if (mood == MascotMood.Sleepy) {
        // Little Zs drifting up and away.
        for (k in 0..1) {
            val t = (phase + k * 0.5f) % 1f
            val zx = 74f + t * 12f
            val zy = 28f - t * 22f
            val a = (1f - t).coerceIn(0f, 1f)
            val s = (4f + k * 2f) * u
            val p = Path().apply {
                moveTo(zx * u, zy * u + dy); lineTo(zx * u + s, zy * u + dy)
                lineTo(zx * u, zy * u + dy + s); lineTo(zx * u + s, zy * u + dy + s)
            }
            drawPath(p, Ink.copy(alpha = a), style = Stroke(1.8f * u, cap = StrokeCap.Round))
        }
    }
}

/** The bird reacting to a finished game: cheering for a strong score, worried-but-friendly for a weak one. */
@Composable
fun ResultMascot(ratio: Float, modifier: Modifier = Modifier) {
    val mood = when {
        ratio >= 0.8f -> MascotMood.Cheer
        ratio >= 0.5f -> MascotMood.Happy
        else -> MascotMood.Sad
    }
    Mascot(mood, modifier, size = 96.dp)
}
