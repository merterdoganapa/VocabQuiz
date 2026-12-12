package com.mea.core_ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.runtime.staticCompositionLocalOf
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

private val Ink = Color(0xFF2B2140)
private val Blush = Color(0xFFFF8FA3)
private val Cream = Color(0xFFFFF4E6)

/** The creatures the learner can pick from. [wire] is what gets saved on the device. */
enum class MascotKind(val wire: String, val body: Color, val shade: Color, val accent: Color) {
    Bird("bird", Color(0xFFFFC53D), Color(0xFFF0A81C), Color(0xFFFF7A29)),
    Cat("cat", Color(0xFFA9A3C9), Color(0xFF8A83AF), Color(0xFFFF8FA3)),
    Fox("fox", Color(0xFFFF8A3D), Color(0xFFE06A20), Color(0xFF2B2140)),
    Frog("frog", Color(0xFF6BCB55), Color(0xFF4FAE3B), Color(0xFF2F7D2A)),
    Panda("panda", Color(0xFFF4F4F8), Color(0xFF35324A), Color(0xFF2B2140)),
    Robot("robot", Color(0xFF8FB4FF), Color(0xFF5C83D6), Color(0xFF5CF2E3));

    companion object {
        fun fromWire(value: String?): MascotKind = entries.firstOrNull { it.wire == value } ?: Bird
    }
}

/** The learner's mascot; provided once at the app root so every [Mascot] follows the choice. */
val LocalMascot = staticCompositionLocalOf { MascotKind.Bird }

/** The name the learner gave the mascot; never blank. */
val LocalMascotName = staticCompositionLocalOf { "Lexi" }

/**
 * The app's companion. Always moving a little: it bobs, blinks at random, its pupils drift,
 * and its face and limbs follow [mood] (happy squint, droopy brows, sleepy eyes with floating Zs, cheering jumps).
 */
@Composable
fun Mascot(mood: MascotMood, modifier: Modifier = Modifier, size: Dp = 96.dp, kind: MascotKind = LocalMascot.current) {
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
    Canvas(modifier.size(size).popOnChange(mood to kind)) {
        val u = this.size.minDimension / 100f
        val wave = sin(phase * 2f * PI.toFloat())
        val hop = if (mood == MascotMood.Cheer) -abs(sin(phase * 4f * PI.toFloat())) * 9f else wave * 2f
        // Ground shadow shrinks as the creature lifts.
        drawOval(Color.Black.copy(alpha = 0.12f), Offset(26f * u, 90f * u), Size(48f * u * (1f + hop / 60f), 7f * u))
        drawCreature(kind, u, hop, phase, mood, blink.value)
    }
}

private fun DrawScope.drawCreature(kind: MascotKind, u: Float, hop: Float, phase: Float, mood: MascotMood, blink: Float) {
    val dy = hop * u
    fun o(x: Float, y: Float) = Offset(x * u, y * u + dy)
    fun s(w: Float, h: Float) = Size(w * u, h * u)
    fun corner(r: Float) = CornerRadius(r * u)
    fun shape(color: Color, vararg points: Pair<Float, Float>) {
        val path = Path().apply {
            points.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(x * u, y * u + dy) else lineTo(x * u, y * u + dy) }
            close()
        }
        drawPath(path, color)
    }
    val cycle = phase * 2f * PI.toFloat()
    val excited = mood == MascotMood.Happy || mood == MascotMood.Cheer
    val flap = if (excited) sin(cycle * 4f) * 22f else sin(cycle) * 4f
    fun limbs(color: Color) {
        rotate(-flap - 8f, o(18f, 56f)) { drawOval(color, o(6f, 44f), s(20f, 36f)) }
        rotate(flap + 8f, o(82f, 56f)) { drawOval(color, o(74f, 44f), s(20f, 36f)) }
    }
    fun feet(color: Color, width: Float = 14f) {
        drawRoundRect(color, o(39f - width / 2f, 83f), s(width, 8f), corner(4f))
        drawRoundRect(color, o(61f - width / 2f, 83f), s(width, 8f), corner(4f))
    }

    // Everything behind the face: ears, tail, limbs, body.
    when (kind) {
        MascotKind.Bird -> {
            limbs(kind.shade)
            feet(kind.accent, 12f)
            drawOval(kind.body, o(14f, 20f), s(72f, 68f))
            drawOval(Color.White.copy(alpha = 0.4f), o(30f, 50f), s(40f, 34f))
            rotate(-18f, o(42f, 20f)) { drawOval(kind.shade, o(38f, 8f), s(7f, 16f)) }
            drawOval(kind.shade, o(46.5f, 5f), s(7f, 18f))
            rotate(18f, o(58f, 20f)) { drawOval(kind.shade, o(55f, 8f), s(7f, 16f)) }
        }
        MascotKind.Cat -> {
            rotate(flap * 0.8f, o(78f, 76f)) {
                val tail = Path().apply {
                    moveTo(76f * u, 78f * u + dy)
                    cubicTo(100f * u, 80f * u + dy, 98f * u, 60f * u + dy, 92f * u, 48f * u + dy)
                }
                drawPath(tail, kind.shade, style = Stroke(9f * u, cap = StrokeCap.Round))
            }
            shape(kind.body, 17f to 46f, 18f to 7f, 46f to 25f)
            shape(kind.body, 83f to 46f, 82f to 7f, 54f to 25f)
            shape(kind.accent, 22f to 32f, 22f to 15f, 36f to 25f)
            shape(kind.accent, 78f to 32f, 78f to 15f, 64f to 25f)
            drawOval(kind.body, o(14f, 20f), s(72f, 68f))
            drawOval(Cream.copy(alpha = 0.7f), o(32f, 56f), s(36f, 28f))
            feet(kind.shade)
        }
        MascotKind.Fox -> {
            rotate(flap * 0.8f, o(76f, 74f)) {
                drawOval(kind.shade, o(70f, 54f), s(28f, 36f))
                drawOval(Cream, o(78f, 54f), s(18f, 16f))
            }
            shape(kind.body, 15f to 48f, 16f to 4f, 47f to 27f)
            shape(kind.body, 85f to 48f, 84f to 4f, 53f to 27f)
            shape(Ink, 17f to 18f, 16f to 4f, 27f to 12f)
            shape(Ink, 83f to 18f, 84f to 4f, 73f to 12f)
            drawOval(kind.body, o(14f, 20f), s(72f, 68f))
            drawOval(Cream, o(17f, 50f), s(36f, 28f))
            drawOval(Cream, o(47f, 50f), s(36f, 28f))
            drawOval(Cream, o(32f, 56f), s(36f, 30f))
            feet(Ink)
        }
        MascotKind.Frog -> {
            limbs(kind.shade)
            feet(kind.accent, 20f)
            drawCircle(kind.body, 15f * u, o(34f, 29f))
            drawCircle(kind.body, 15f * u, o(66f, 29f))
            drawOval(kind.body, o(12f, 30f), s(76f, 58f))
            drawOval(Color(0xFFE6F7C8), o(28f, 58f), s(44f, 28f))
        }
        MascotKind.Panda -> {
            drawCircle(kind.shade, 13f * u, o(24f, 26f))
            drawCircle(kind.shade, 13f * u, o(76f, 26f))
            limbs(kind.shade)
            feet(kind.shade, 17f)
            drawOval(kind.body, o(14f, 20f), s(72f, 68f))
            rotate(28f, o(36f, 45f)) { drawOval(kind.shade, o(24f, 33f), s(23f, 27f)) }
            rotate(-28f, o(64f, 45f)) { drawOval(kind.shade, o(53f, 33f), s(23f, 27f)) }
        }
        MascotKind.Robot -> {
            drawLine(kind.shade, o(50f, 22f), o(50f, 9f), 3f * u, StrokeCap.Round)
            // The antenna light blinks twice per cycle.
            drawCircle(kind.accent.copy(alpha = 0.55f + 0.45f * abs(sin(cycle))), 5.5f * u, o(50f, 8f))
            limbs(kind.shade)
            feet(kind.shade, 16f)
            drawRoundRect(kind.shade, o(9f, 40f), s(10f, 22f), corner(5f))
            drawRoundRect(kind.shade, o(81f, 40f), s(10f, 22f), corner(5f))
            drawRoundRect(kind.body, o(14f, 20f), s(72f, 66f), corner(22f))
            drawRoundRect(Ink, o(21f, 29f), s(58f, 43f), corner(14f))
        }
    }

    // The face. On dark backgrounds (panda patches, robot screen) the closed-eye lines must be light.
    val line = when (kind) {
        MascotKind.Panda -> Color.White
        MascotKind.Robot -> kind.accent
        else -> Ink
    }
    val look = sin(cycle * 0.5f) * 2.4f
    val eyeY = if (kind == MascotKind.Frog) 30f else 44f
    val eyes = listOf(37f, 63f)
    val eyeW = if (kind == MascotKind.Panda || kind == MascotKind.Robot) 17f else 22f
    when (mood) {
        MascotMood.Happy, MascotMood.Cheer -> eyes.forEach { x ->
            drawArc(line, 200f, 140f, false, o(x - 8f, eyeY - 6f), s(16f, 16f), style = Stroke(3.6f * u, cap = StrokeCap.Round))
        }
        MascotMood.Sleepy -> eyes.forEach { x ->
            drawArc(line, 20f, 140f, false, o(x - 8f, eyeY - 10f), s(16f, 16f), style = Stroke(3.4f * u, cap = StrokeCap.Round))
        }
        else -> eyes.forEach { x ->
            val h = eyeW * (1f - blink * 0.92f)
            drawOval(Color.White, o(x - eyeW / 2f, eyeY - h / 2f), s(eyeW, h))
            if (blink < 0.6f) {
                val py = if (mood == MascotMood.Sad) 3f else 0f
                drawCircle(Ink, eyeW * 0.255f * u * (1f - blink), o(x + look, eyeY + py))
                drawCircle(Color.White, 1.6f * u, o(x + look + 1.8f, eyeY + py - 2f))
            }
        }
    }
    if (mood == MascotMood.Sad) {
        // Worried brows slanting up toward the middle.
        val brow = if (kind == MascotKind.Robot) kind.accent else Ink
        drawLine(brow, o(27f, eyeY - 9f), o(43f, eyeY - 14f), 3f * u, StrokeCap.Round)
        drawLine(brow, o(73f, eyeY - 9f), o(57f, eyeY - 14f), 3f * u, StrokeCap.Round)
    }
    if (excited) {
        val y = if (kind == MascotKind.Robot) 58f else 57f
        drawCircle(Blush.copy(alpha = 0.55f), 5f * u, o(27f, y))
        drawCircle(Blush.copy(alpha = 0.55f), 5f * u, o(73f, y))
    }

    fun mouth(color: Color, y: Float, width: Float) {
        val stroke = Stroke(2.6f * u, cap = StrokeCap.Round)
        when {
            mood == MascotMood.Sad -> drawArc(color, 200f, 140f, false, o(50f - width / 2f, y), s(width, width * 0.7f), style = stroke)
            excited -> drawArc(color, 0f, 180f, true, o(50f - width / 2f, y - width * 0.3f), s(width, width * 0.75f))
            mood == MascotMood.Sleepy -> drawCircle(color, 2.6f * u, o(50f, y + 2f))
            else -> drawArc(color, 20f, 140f, false, o(50f - width / 2f, y - width * 0.45f), s(width, width * 0.7f), style = stroke)
        }
    }
    when (kind) {
        MascotKind.Bird -> shape(kind.accent, 43f to 54f, 57f to 54f, 50f to if (mood == MascotMood.Sad) 60f else 64f)
        MascotKind.Cat -> {
            shape(kind.accent, 46f to 55f, 54f to 55f, 50f to 60f)
            mouth(Ink, 63f, 14f)
            listOf(58f, 64f).forEach { y ->
                drawLine(Ink.copy(alpha = 0.55f), o(17f, y - 2f), o(32f, y), 1.4f * u, StrokeCap.Round)
                drawLine(Ink.copy(alpha = 0.55f), o(83f, y - 2f), o(68f, y), 1.4f * u, StrokeCap.Round)
            }
        }
        MascotKind.Fox -> {
            drawOval(Ink, o(45f, 55f), s(10f, 7f))
            mouth(Ink, 66f, 13f)
        }
        MascotKind.Frog -> {
            drawCircle(kind.accent, 1.6f * u, o(46f, 50f))
            drawCircle(kind.accent, 1.6f * u, o(54f, 50f))
            mouth(kind.accent, 56f, 32f)
        }
        MascotKind.Panda -> {
            drawOval(Ink, o(45f, 58f), s(10f, 7f))
            mouth(Ink, 69f, 13f)
        }
        MascotKind.Robot -> mouth(kind.accent, 60f, 18f)
    }

    if (mood == MascotMood.Sleepy) {
        // Little Zs drifting up and away.
        for (k in 0..1) {
            val t = (phase + k * 0.5f) % 1f
            val zx = 74f + t * 12f
            val zy = 28f - t * 22f
            val a = (1f - t).coerceIn(0f, 1f)
            val z = (4f + k * 2f) * u
            val path = Path().apply {
                moveTo(zx * u, zy * u + dy); lineTo(zx * u + z, zy * u + dy)
                lineTo(zx * u, zy * u + dy + z); lineTo(zx * u + z, zy * u + dy + z)
            }
            drawPath(path, Ink.copy(alpha = a), style = Stroke(1.8f * u, cap = StrokeCap.Round))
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
