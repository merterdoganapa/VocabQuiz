package com.mea.core_ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import com.mea.core_data.avatar.Accessory
import com.mea.core_data.avatar.AccessorySlot

/** What the mascot has on; provided once at the app root so every [Mascot] is dressed the same. */
val LocalOutfit = staticCompositionLocalOf<Map<AccessorySlot, Accessory>> { emptyMap() }

/** Where things sit on a creature, in its 100 x 100 drawing units. */
internal data class Anchors(val hatY: Float, val eyeY: Float, val neckY: Float = 79f)

internal fun anchorsOf(kind: MascotKind) = when (kind) {
    MascotKind.Frog -> Anchors(hatY = 19f, eyeY = 30f)
    MascotKind.Rabbit -> Anchors(hatY = 32f, eyeY = 49f)
    MascotKind.Dragon -> Anchors(hatY = 23f, eyeY = 42f)
    else -> Anchors(hatY = 25f, eyeY = 44f)
}

private val Dark = Color(0xFF2B2140)
private val Red = Color(0xFFE5484D)
private val RedShade = Color(0xFFBF343A)
private val Gold = Color(0xFFFFC53D)
private val GoldShade = Color(0xFFE09B0B)
private val Blue = Color(0xFF4F7DF3)
private val BlueShade = Color(0xFF3358C4)
private val Teal = Color(0xFF12A594)
private val Pink = Color(0xFFF76AA5)

/** Draws one accessory in the creature's coordinates; [dy] is its current bob, [sway] a small swing. */
internal fun DrawScope.drawAccessory(item: Accessory, at: Anchors, u: Float, dy: Float, sway: Float) {
    fun o(x: Float, y: Float) = Offset(x * u, y * u + dy)
    fun s(w: Float, h: Float) = Size(w * u, h * u)
    fun corner(r: Float) = CornerRadius(r * u)
    fun poly(vararg points: Pair<Float, Float>) = Path().apply {
        points.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(x * u, y * u + dy) else lineTo(x * u, y * u + dy) }
        close()
    }
    val hat = at.hatY
    val eye = at.eyeY
    val neck = at.neckY
    when (item) {
        Accessory.PartyHat -> rotate(sway, o(50f, hat)) {
            drawPath(poly(37f to hat + 2f, 63f to hat + 2f, 50f to hat - 27f), Pink)
            drawPath(poly(42.5f to hat - 10f, 57.5f to hat - 10f, 55f to hat - 16f, 45f to hat - 16f), Gold)
            drawRoundRect(Blue, o(36f, hat - 1f), s(28f, 5f), corner(2.5f))
            drawCircle(Gold, 4.5f * u, o(50f, hat - 28f))
        }
        Accessory.Cap -> rotate(sway, o(50f, hat)) {
            drawArc(Blue, 180f, 180f, true, o(31f, hat - 15f), s(38f, 34f))
            drawRoundRect(BlueShade, o(31f, hat), s(38f, 5f), corner(2.5f))
            drawRoundRect(BlueShade, o(56f, hat + 0.5f), s(27f, 5.5f), corner(2.75f))
            drawCircle(Color.White, 2.6f * u, o(50f, hat - 15f))
        }
        Accessory.TopHat -> rotate(sway - 4f, o(50f, hat)) {
            drawRoundRect(Dark, o(35f, hat - 27f), s(30f, 28f), corner(3f))
            drawRoundRect(Red, o(35f, hat - 8f), s(30f, 6f), corner(1f))
            drawRoundRect(Dark, o(25f, hat - 1f), s(50f, 6f), corner(3f))
            drawRoundRect(Color.White.copy(alpha = 0.18f), o(40f, hat - 23f), s(4f, 13f), corner(2f))
        }
        Accessory.Crown -> rotate(sway, o(50f, hat)) {
            drawPath(poly(32f to hat + 4f, 29f to hat - 16f, 40f to hat - 7f, 50f to hat - 21f, 60f to hat - 7f, 71f to hat - 16f, 68f to hat + 4f), Gold)
            drawRoundRect(GoldShade, o(32f, hat - 1f), s(36f, 5.5f), corner(2f))
            drawCircle(Red, 2.6f * u, o(50f, hat - 6f))
            listOf(29f to hat - 16f, 50f to hat - 21f, 71f to hat - 16f).forEach { (x, y) -> drawCircle(Gold, 3f * u, o(x, y)) }
            listOf(41f, 59f).forEach { drawCircle(Teal, 1.8f * u, o(it, hat + 1.8f)) }
        }
        Accessory.GraduationCap -> rotate(sway, o(50f, hat)) {
            drawRoundRect(Dark, o(35f, hat - 6f), s(30f, 11f), corner(4f))
            drawPath(poly(50f to hat - 20f, 80f to hat - 10f, 50f to hat, 20f to hat - 10f), Dark)
            drawLine(Gold, o(50f, hat - 10f), o(73f, hat - 8f), 2f * u, StrokeCap.Round)
            drawLine(Gold, o(73f, hat - 8f), o(74f, hat + 9f + sway * 0.3f), 2f * u, StrokeCap.Round)
            drawCircle(Gold, 3.2f * u, o(74f, hat + 10f + sway * 0.3f))
            drawCircle(Gold, 2.2f * u, o(50f, hat - 10f))
        }
        Accessory.Headphones -> {
            val cup = maxOf(eye + 4f, 48f)
            val band = Path().apply {
                moveTo(16f * u, cup * u + dy)
                cubicTo(14f * u, (hat - 16f) * u + dy, 86f * u, (hat - 16f) * u + dy, 84f * u, cup * u + dy)
            }
            drawPath(band, Dark, style = Stroke(5f * u, cap = StrokeCap.Round))
            listOf(8f, 79f).forEach { x ->
                drawRoundRect(Red, o(x, cup - 10f), s(13f, 22f), corner(6f))
                drawRoundRect(RedShade, o(x + 4f, cup - 6f), s(5f, 14f), corner(2.5f))
            }
        }
        Accessory.RoundGlasses -> {
            val frame = Stroke(2.4f * u, cap = StrokeCap.Round)
            listOf(37f, 63f).forEach { x ->
                drawCircle(Color.White.copy(alpha = 0.18f), 11.5f * u, o(x, eye))
                drawCircle(GoldShade, 12f * u, o(x, eye), style = frame)
            }
            drawArc(GoldShade, 200f, 140f, false, o(45f, eye - 3f), s(10f, 7f), style = frame)
            drawLine(GoldShade, o(25f, eye - 1f), o(17f, eye - 4f), 2.4f * u, StrokeCap.Round)
            drawLine(GoldShade, o(75f, eye - 1f), o(83f, eye - 4f), 2.4f * u, StrokeCap.Round)
        }
        Accessory.Sunglasses -> {
            listOf(24f, 52f).forEach { x ->
                drawRoundRect(Dark, o(x, eye - 9f), s(24f, 17f), corner(7f))
                drawLine(Color.White.copy(alpha = 0.55f), o(x + 5f, eye + 2f), o(x + 11f, eye - 5f), 2.2f * u, StrokeCap.Round)
            }
            drawLine(Dark, o(46f, eye - 5f), o(54f, eye - 5f), 3f * u, StrokeCap.Round)
            drawLine(Dark, o(25f, eye - 4f), o(17f, eye - 6f), 3f * u, StrokeCap.Round)
            drawLine(Dark, o(75f, eye - 4f), o(83f, eye - 6f), 3f * u, StrokeCap.Round)
        }
        Accessory.StarGlasses -> {
            listOf(36f, 64f).forEach { x ->
                val points = Array(10) { i ->
                    val angle = Math.toRadians(-90.0 + i * 36.0)
                    val r = if (i % 2 == 0) 14.5f else 7.5f
                    x + r * kotlin.math.cos(angle).toFloat() to eye + r * kotlin.math.sin(angle).toFloat()
                }
                drawPath(poly(*points), Pink)
                drawCircle(Dark.copy(alpha = 0.85f), 5.5f * u, o(x, eye + 0.5f))
                drawCircle(Color.White, 1.7f * u, o(x + 2f, eye - 1.5f))
            }
            drawLine(Pink, o(45f, eye - 1f), o(55f, eye - 1f), 2.6f * u, StrokeCap.Round)
        }
        Accessory.BowTie -> {
            drawPath(poly(50f to neck + 1f, 36f to neck - 6f, 36f to neck + 8f), Red)
            drawPath(poly(50f to neck + 1f, 64f to neck - 6f, 64f to neck + 8f), Red)
            drawRoundRect(RedShade, o(45.5f, neck - 3.5f), s(9f, 9f), corner(3f))
        }
        Accessory.Scarf -> {
            rotate(sway * 1.5f, o(63f, neck)) {
                drawRoundRect(RedShade, o(59f, neck - 1f), s(11f, 19f), corner(4f))
                drawRoundRect(Color.White.copy(alpha = 0.7f), o(59f, neck + 11f), s(11f, 2.5f), corner(1f))
            }
            drawRoundRect(Red, o(22f, neck - 5f), s(56f, 11f), corner(5.5f))
            listOf(34f, 50f, 66f).forEach { x ->
                drawLine(Color.White.copy(alpha = 0.7f), o(x, neck - 4f), o(x - 4f, neck + 5f), 2.5f * u, StrokeCap.Round)
            }
        }
        Accessory.Cape -> {
            val flutter = sway * 0.8f
            val cape = Path().apply {
                moveTo(26f * u, 46f * u + dy)
                quadraticTo(8f * u, 66f * u + dy, (-1f - flutter) * u, 90f * u + dy)
                quadraticTo(18f * u, 84f * u + dy, 30f * u, 93f * u + dy)
                quadraticTo(50f * u, 85f * u + dy, 70f * u, 93f * u + dy)
                quadraticTo(82f * u, 84f * u + dy, (101f - flutter) * u, 90f * u + dy)
                quadraticTo(92f * u, 66f * u + dy, 74f * u, 46f * u + dy)
                close()
            }
            drawPath(cape, Red)
            drawPath(cape, RedShade, style = Stroke(2.5f * u))
        }
    }
}

/** The accessory on its own, centred and as large as fits, for the shop shelves. */
@Composable
fun AccessoryIcon(item: Accessory, modifier: Modifier = Modifier) {
    val at = anchorsOf(MascotKind.Fox)
    // Centre of the drawing and the width of the square around it, in creature units.
    val (cx, cy, span) = when (item) {
        Accessory.PartyHat -> Triple(50f, 9f, 46f)
        Accessory.Cap -> Triple(57f, 20f, 58f)
        Accessory.TopHat -> Triple(50f, 14f, 56f)
        Accessory.Crown -> Triple(50f, 15f, 50f)
        Accessory.GraduationCap -> Triple(50f, 22f, 66f)
        Accessory.Headphones -> Triple(50f, 36f, 86f)
        Accessory.RoundGlasses, Accessory.Sunglasses -> Triple(50f, 43f, 72f)
        Accessory.StarGlasses -> Triple(50f, 43f, 62f)
        Accessory.BowTie -> Triple(50f, 80f, 36f)
        Accessory.Scarf -> Triple(50f, 85f, 62f)
        Accessory.Cape -> Triple(50f, 70f, 108f)
    }
    Canvas(modifier) {
        val u = size.minDimension / span
        translate(size.width / 2f - cx * u, size.height / 2f - cy * u) {
            drawAccessory(item, at, u, 0f, 0f)
            // On the mascot the collar is hidden behind its head; alone it is what makes this read as a cape.
            if (item == Accessory.Cape) {
                drawArc(RedShade, 0f, 180f, false, Offset(26f * u, 36f * u), Size(48f * u, 22f * u), style = Stroke(6f * u, cap = StrokeCap.Round))
                listOf(27f, 73f).forEach { drawCircle(Gold, 5.5f * u, Offset(it * u, 47f * u)) }
            }
        }
    }
}
