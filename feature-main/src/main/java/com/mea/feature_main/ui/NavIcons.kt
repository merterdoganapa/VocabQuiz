package com.mea.feature_main.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope

/** The tab bar's own coloured pictures. Drawn on a 32 x 32 grid so they stay sharp at any size. */
internal enum class NavIcon { Home, Wardrobe, Stats, Profile }

@Composable
internal fun NavPicture(icon: NavIcon, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val u = size.minDimension / 32f
        when (icon) {
            NavIcon.Home -> home(u)
            NavIcon.Wardrobe -> wardrobe(u)
            NavIcon.Stats -> stats(u)
            NavIcon.Profile -> profile(u)
        }
    }
}

private fun DrawScope.block(color: Color, x: Float, y: Float, w: Float, h: Float, r: Float, u: Float) =
    drawRoundRect(color, Offset(x * u, y * u), Size(w * u, h * u), CornerRadius(r * u))

private fun shape(u: Float, vararg points: Pair<Float, Float>) = Path().apply {
    moveTo(points[0].first * u, points[0].second * u)
    points.drop(1).forEach { lineTo(it.first * u, it.second * u) }
    close()
}

private fun DrawScope.home(u: Float) {
    // Chimney, walls, roof, door.
    block(Color(0xFFC2412D), 22f, 5f, 4f, 9f, 1f, u)
    block(Color(0xFFFFC94D), 6f, 13f, 20f, 16f, 3f, u)
    drawPath(shape(u, 2f to 15f, 16f to 2.5f, 30f to 15f, 27f to 17.5f, 16f to 8f, 5f to 17.5f), Color(0xFFF4604B))
    drawPath(shape(u, 5f to 17.5f, 16f to 8f, 27f to 17.5f), Color(0xFFF4604B))
    block(Color(0xFF9A5B2E), 12.5f, 20f, 7f, 9f, 2.5f, u)
    drawCircle(Color(0xFFFFE08A), 0.9f * u, Offset(17.6f * u, 25f * u))
}

private fun DrawScope.wardrobe(u: Float) {
    // A shirt with a bow tie.
    drawPath(
        shape(u, 10f to 4f, 22f to 4f, 31f to 10f, 27.5f to 16f, 24.5f to 14.5f, 24.5f to 29f, 7.5f to 29f, 7.5f to 14.5f, 4.5f to 16f, 1f to 10f),
        Color(0xFF8B5CF6),
    )
    drawPath(shape(u, 11.5f to 4f, 20.5f to 4f, 16f to 10f), Color(0xFFEDE4FF))
    drawPath(shape(u, 10f to 10f, 16f to 13f, 10f to 16f), Color(0xFFF4604B))
    drawPath(shape(u, 22f to 10f, 16f to 13f, 22f to 16f), Color(0xFFF4604B))
    drawCircle(Color(0xFFC2412D), 1.8f * u, Offset(16f * u, 13f * u))
}

private fun DrawScope.stats(u: Float) {
    block(Color(0xFF38BDF8), 3f, 17f, 7.5f, 12f, 2.5f, u)
    block(Color(0xFF22C55E), 12.25f, 4f, 7.5f, 25f, 2.5f, u)
    block(Color(0xFFF59E0B), 21.5f, 11f, 7.5f, 18f, 2.5f, u)
    for ((x, y) in listOf(5f to 19.5f, 14.25f to 6.5f, 23.5f to 13.5f)) {
        drawLine(Color.White.copy(alpha = 0.55f), Offset(x * u, y * u), Offset(x * u, (y + 4f) * u), 1.6f * u, StrokeCap.Round)
    }
}

private fun DrawScope.profile(u: Float) {
    drawCircle(Color(0xFF14B8A6), 14.5f * u, Offset(16f * u, 16f * u))
    drawArc(Color(0xFFCCFBF1), 180f, 180f, true, Offset(7f * u, 20f * u), Size(18f * u, 15f * u))
    drawCircle(Color(0xFFFFD7B0), 7f * u, Offset(16f * u, 13f * u))
    drawArc(Color(0xFF5B3A29), 180f, 180f, true, Offset(9f * u, 5.5f * u), Size(14f * u, 11f * u))
    drawCircle(Color(0xFF2B2140), 1.1f * u, Offset(13.4f * u, 13.8f * u))
    drawCircle(Color(0xFF2B2140), 1.1f * u, Offset(18.6f * u, 13.8f * u))
}
