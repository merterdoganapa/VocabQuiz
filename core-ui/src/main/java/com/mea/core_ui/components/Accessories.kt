package com.mea.core_ui.components

import androidx.annotation.StringRes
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
import com.mea.core_data.R as CoreR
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
        Accessory.Tie -> {
            drawPath(poly(45f to neck - 3f, 55f to neck - 3f, 53f to neck + 3f, 47f to neck + 3f), BlueShade)
            rotate(sway, o(50f, neck)) {
                drawPath(poly(47f to neck + 3f, 53f to neck + 3f, 57f to neck + 15f, 50f to neck + 21f, 43f to neck + 15f), Blue)
                drawLine(Color.White.copy(alpha = 0.5f), o(46f, neck + 12f), o(54f, neck + 9f), 2f * u, StrokeCap.Round)
            }
        }
        Accessory.FlowerLei -> {
            listOf(24f to -3f, 33f to 1f, 42f to 3.5f, 50f to 4.5f, 58f to 3.5f, 67f to 1f, 76f to -3f).forEachIndexed { i, (x, y) ->
                drawCircle(listOf(Pink, Gold, Color.White, Teal)[i % 4], 5.5f * u, o(x, neck + y))
                drawCircle(GoldShade, 1.8f * u, o(x, neck + y))
            }
        }
        Accessory.GoldChain -> {
            listOf(27f to -4f, 33f to 0f, 39f to 3f, 45f to 5f, 55f to 5f, 61f to 3f, 67f to 0f, 73f to -4f).forEach { (x, y) ->
                drawCircle(Gold, 3.4f * u, o(x, neck + y), style = Stroke(2f * u))
            }
            drawCircle(Gold, 7f * u, o(50f, neck + 9f))
            drawCircle(GoldShade, 7f * u, o(50f, neck + 9f), style = Stroke(1.6f * u))
            drawRoundRect(Color.White.copy(alpha = 0.8f), o(48.5f, neck + 5f), s(3f, 8f), corner(1.5f))
        }
        Accessory.Beanie -> rotate(sway, o(50f, hat)) {
            drawArc(Teal, 180f, 180f, true, o(30f, hat - 17f), s(40f, 38f))
            drawRoundRect(Color(0xFF0D7F72), o(29f, hat - 2f), s(42f, 8f), corner(4f))
            listOf(37f, 45f, 53f, 61f).forEach { drawLine(Teal, o(it, hat), o(it, hat + 4f), 2f * u, StrokeCap.Round) }
            drawCircle(Color.White, 5.5f * u, o(50f, hat - 19f))
        }
        Accessory.FlowerCrown -> rotate(sway, o(50f, hat)) {
            drawArc(Color(0xFF3E9B4F), 200f, 140f, false, o(26f, hat - 3f), s(48f, 18f), style = Stroke(4f * u, cap = StrokeCap.Round))
            listOf(29f to 3f, 39f to -2f, 50f to -4f, 61f to -2f, 71f to 3f).forEachIndexed { i, (x, y) ->
                val petal = listOf(Pink, Color.White, Gold)[i % 3]
                listOf(0f to -3.6f, 3.4f to -1.1f, 2.1f to 2.9f, -2.1f to 2.9f, -3.4f to -1.1f).forEach { (px, py) ->
                    drawCircle(petal, 2.8f * u, o(x + px, hat + y + py))
                }
                drawCircle(GoldShade, 2.2f * u, o(x, hat + y))
            }
        }
        Accessory.CowboyHat -> rotate(sway - 3f, o(50f, hat)) {
            val brown = Color(0xFFB0763A)
            drawPath(poly(36f to hat, 38f to hat - 20f, 46f to hat - 16f, 50f to hat - 19f, 54f to hat - 16f, 62f to hat - 20f, 64f to hat), brown)
            drawRoundRect(Color(0xFF6E4520), o(36f, hat - 6f), s(28f, 5f), corner(1f))
            val brim = Path().apply {
                moveTo(17f * u, (hat - 6f) * u + dy)
                quadraticTo(30f * u, (hat + 3f) * u + dy, 50f * u, (hat - 1f) * u + dy)
                quadraticTo(70f * u, (hat + 3f) * u + dy, 83f * u, (hat - 6f) * u + dy)
                quadraticTo(78f * u, (hat + 13f) * u + dy, 50f * u, (hat + 10f) * u + dy)
                quadraticTo(22f * u, (hat + 13f) * u + dy, 17f * u, (hat - 6f) * u + dy)
                close()
            }
            drawPath(brim, brown)
        }
        Accessory.PirateHat -> rotate(sway, o(50f, hat)) {
            val crownPath = Path().apply {
                moveTo(20f * u, (hat + 3f) * u + dy)
                quadraticTo(28f * u, (hat - 26f) * u + dy, 50f * u, (hat - 20f) * u + dy)
                quadraticTo(72f * u, (hat - 26f) * u + dy, 80f * u, (hat + 3f) * u + dy)
                quadraticTo(50f * u, (hat - 6f) * u + dy, 20f * u, (hat + 3f) * u + dy)
                close()
            }
            drawPath(crownPath, Dark)
            drawPath(crownPath, Gold, style = Stroke(1.8f * u))
            drawCircle(Color.White, 5f * u, o(50f, hat - 12f))
            drawRoundRect(Color.White, o(47f, hat - 9f), s(6f, 4f), corner(1f))
            listOf(48f, 52f).forEach { drawCircle(Dark, 1.3f * u, o(it, hat - 12f)) }
        }
        Accessory.HeartGlasses -> {
            listOf(36f, 64f).forEach { x ->
                val heart = Path().apply {
                    moveTo(x * u, (eye + 12f) * u + dy)
                    cubicTo((x - 20f) * u, (eye - 1f) * u + dy, (x - 10f) * u, (eye - 15f) * u + dy, x * u, (eye - 5f) * u + dy)
                    cubicTo((x + 10f) * u, (eye - 15f) * u + dy, (x + 20f) * u, (eye - 1f) * u + dy, x * u, (eye + 12f) * u + dy)
                    close()
                }
                drawPath(heart, Red.copy(alpha = 0.9f))
                drawCircle(Color.White.copy(alpha = 0.7f), 2.4f * u, o(x - 5f, eye - 4f))
            }
            drawLine(RedShade, o(46f, eye - 3f), o(54f, eye - 3f), 2.6f * u, StrokeCap.Round)
        }
        Accessory.Monocle -> {
            drawCircle(Color.White.copy(alpha = 0.22f), 12f * u, o(63f, eye))
            drawCircle(Gold, 12.5f * u, o(63f, eye), style = Stroke(2.8f * u))
            val cord = Path().apply {
                moveTo(72f * u, (eye + 9f) * u + dy)
                quadraticTo(82f * u, (eye + 20f) * u + dy, (74f + sway * 0.5f) * u, (eye + 32f) * u + dy)
            }
            drawPath(cord, GoldShade, style = Stroke(1.6f * u, cap = StrokeCap.Round))
        }
        Accessory.NeonVisor -> {
            drawRoundRect(Teal.copy(alpha = 0.35f), o(17f, eye - 11f), s(66f, 21f), corner(10f))
            drawRoundRect(Dark, o(21f, eye - 8f), s(58f, 15f), corner(7f))
            drawLine(Color(0xFF5CF2E3), o(27f, eye - 1f), o(73f, eye - 1f), 3.5f * u, StrokeCap.Round)
            drawLine(Pink, o(31f, eye + 3f), o(52f, eye + 3f), 1.6f * u, StrokeCap.Round)
        }
        Accessory.Halo -> {
            val float = sway * 0.8f
            drawOval(Gold.copy(alpha = 0.3f), o(29f, hat - 25f + float), s(42f, 15f), style = Stroke(8f * u))
            drawOval(Gold, o(31f, hat - 24f + float), s(38f, 13f), style = Stroke(4.5f * u))
        }
        Accessory.WizardHat -> rotate(sway, o(50f, hat)) {
            drawPath(poly(33f to hat + 2f, 67f to hat + 2f, 56f to hat - 22f, 68f to hat - 30f, 49f to hat - 31f), Color(0xFF5B46C9))
            drawRoundRect(Color(0xFF43329E), o(23f, hat - 1f), s(54f, 7f), corner(3.5f))
            listOf(46f to hat - 9f, 55f to hat - 17f, 50f to hat - 25f).forEachIndexed { i, (x, y) ->
                val r = if (i == 0) 3.2f else 2.2f
                drawPath(poly(x to y - r, x + r * 0.35f to y - r * 0.35f, x + r to y, x + r * 0.35f to y + r * 0.35f,
                    x to y + r, x - r * 0.35f to y + r * 0.35f, x - r to y, x - r * 0.35f to y - r * 0.35f), Gold)
            }
        }
        Accessory.DiamondCrown -> rotate(sway, o(50f, hat)) {
            val ice = Color(0xFFBDEBFF)
            drawPath(poly(30f to hat + 4f, 27f to hat - 14f, 38f to hat - 8f, 43f to hat - 21f, 50f to hat - 10f, 57f to hat - 21f, 62f to hat - 8f, 73f to hat - 14f, 70f to hat + 4f), ice)
            drawRoundRect(Blue, o(30f, hat - 1f), s(40f, 5.5f), corner(2f))
            drawPath(poly(50f to hat - 9f, 55f to hat - 4f, 50f to hat + 1f, 45f to hat - 4f), Color.White)
            listOf(27f to hat - 14f, 43f to hat - 21f, 57f to hat - 21f, 73f to hat - 14f).forEach { (x, y) ->
                drawCircle(Color.White, 3f * u, o(x, y))
                drawCircle(Blue, 3f * u, o(x, y), style = Stroke(1.2f * u))
            }
        }
        Accessory.Backpack -> {
            drawArc(BlueShade, 180f, 180f, false, o(39f, 14f), s(22f, 18f), style = Stroke(4f * u, cap = StrokeCap.Round))
            drawRoundRect(Color(0xFFF2894A), o(5f, 38f), s(90f, 46f), corner(16f))
            listOf(7f, 83f).forEach { drawRoundRect(Color(0xFFD06A2E), o(it, 58f), s(10f, 20f), corner(4f)) }
        }
        Accessory.AngelWings -> {
            listOf(1f, -1f).forEach { side ->
                // One feathered wing, mirrored for the other side.
                fun x(v: Float) = (50f + (v - 50f) * side) * u
                fun y(v: Float) = v * u + dy
                rotate(sway * 3f * side, o(50f - 22f * side, 58f)) {
                    val wing = Path().apply {
                        moveTo(x(28f), y(50f))
                        quadraticTo(x(16f), y(20f), x(-6f), y(24f))
                        quadraticTo(x(-4f), y(36f), x(4f), y(40f))
                        quadraticTo(x(-4f), y(46f), x(0f), y(52f))
                        quadraticTo(x(6f), y(56f), x(10f), y(55f))
                        quadraticTo(x(6f), y(64f), x(12f), y(68f))
                        quadraticTo(x(22f), y(72f), x(30f), y(66f))
                        close()
                    }
                    drawPath(wing, Color(0xFFE6EEFF))
                    drawPath(wing, Color(0xFF8FA6DB), style = Stroke(2.2f * u))
                    listOf(40f to 4f, 52f to 10f).forEach { (row, from) ->
                        drawLine(Color(0xFF8FA6DB), Offset(x(from), y(row)), Offset(x(20f), y(row + 3f)), 1.6f * u, StrokeCap.Round)
                    }
                }
            }
        }
    }
}

/** The item's name. */
@StringRes
fun accessoryName(item: Accessory): Int = when (item) {
    Accessory.BowTie -> CoreR.string.item_bow_tie
    Accessory.RoundGlasses -> CoreR.string.item_round_glasses
    Accessory.PartyHat -> CoreR.string.item_party_hat
    Accessory.Scarf -> CoreR.string.item_scarf
    Accessory.Sunglasses -> CoreR.string.item_sunglasses
    Accessory.Cap -> CoreR.string.item_cap
    Accessory.Headphones -> CoreR.string.item_headphones
    Accessory.StarGlasses -> CoreR.string.item_star_glasses
    Accessory.TopHat -> CoreR.string.item_top_hat
    Accessory.GraduationCap -> CoreR.string.item_graduation_cap
    Accessory.Cape -> CoreR.string.item_cape
    Accessory.Crown -> CoreR.string.item_crown
    Accessory.Tie -> CoreR.string.item_tie
    Accessory.Beanie -> CoreR.string.item_beanie
    Accessory.FlowerLei -> CoreR.string.item_flower_lei
    Accessory.HeartGlasses -> CoreR.string.item_heart_glasses
    Accessory.FlowerCrown -> CoreR.string.item_flower_crown
    Accessory.Monocle -> CoreR.string.item_monocle
    Accessory.Backpack -> CoreR.string.item_backpack
    Accessory.CowboyHat -> CoreR.string.item_cowboy_hat
    Accessory.PirateHat -> CoreR.string.item_pirate_hat
    Accessory.NeonVisor -> CoreR.string.item_neon_visor
    Accessory.GoldChain -> CoreR.string.item_gold_chain
    Accessory.Halo -> CoreR.string.item_halo
    Accessory.WizardHat -> CoreR.string.item_wizard_hat
    Accessory.AngelWings -> CoreR.string.item_angel_wings
    Accessory.DiamondCrown -> CoreR.string.item_diamond_crown
}

/** The accessory on its own, centred and as large as fits, for the wardrobe shelves. */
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
        Accessory.Tie -> Triple(50f, 88f, 34f)
        Accessory.FlowerLei -> Triple(50f, 80f, 66f)
        Accessory.GoldChain -> Triple(50f, 84f, 58f)
        Accessory.Beanie -> Triple(50f, 11f, 52f)
        Accessory.FlowerCrown -> Triple(50f, 24f, 58f)
        Accessory.CowboyHat -> Triple(50f, 18f, 72f)
        Accessory.PirateHat -> Triple(50f, 15f, 66f)
        Accessory.HeartGlasses -> Triple(50f, 43f, 64f)
        Accessory.Monocle -> Triple(66f, 56f, 48f)
        Accessory.NeonVisor -> Triple(50f, 44f, 72f)
        Accessory.Halo -> Triple(50f, 7f, 52f)
        Accessory.WizardHat -> Triple(50f, 9f, 58f)
        Accessory.DiamondCrown -> Triple(50f, 13f, 52f)
        Accessory.Backpack -> Triple(50f, 49f, 100f)
        Accessory.AngelWings -> Triple(50f, 48f, 108f)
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
