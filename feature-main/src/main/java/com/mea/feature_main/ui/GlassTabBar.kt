package com.mea.feature_main.ui

import kotlin.math.abs
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild

/** Height of the floating bar plus its gap to the screen edge; scrolling screens pad their content by this. */
val GlassTabBarInset: Dp = 104.dp

data class GlassTab(val route: String, val label: String, val icon: ImageVector)

/**
 * Floating "liquid glass" tab bar: a rounded capsule that blurs whatever scrolls behind it, with a bright
 * rim, a soft shadow and a glassy pill under the selected tab.
 */
@Composable
fun GlassTabBar(
    tabs: List<GlassTab>,
    selectedRoute: String?,
    hazeState: HazeState,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.background.luminance() < 0.5f
    val shape = RoundedCornerShape(36.dp)

    // iOS-style liquid glass: heavy blur of what scrolls behind, a light tint, a diagonal specular sheen,
    // a thin dark outer edge (so the capsule reads on light screens) and a bright inner rim that is
    // strongest at the top-left and bottom-right corners, like light catching a curved glass edge.
    val tint = if (dark) Color(0xFF20242F).copy(alpha = 0.40f) else Color.White.copy(alpha = 0.42f)
    val sheen = Brush.linearGradient(
        0f to Color.White.copy(alpha = if (dark) 0.20f else 0.60f),
        0.45f to Color.White.copy(alpha = 0.04f),
        0.55f to Color.White.copy(alpha = 0.04f),
        1f to Color.White.copy(alpha = if (dark) 0.14f else 0.38f),
    )
    val rim = Brush.linearGradient(
        0f to Color.White.copy(alpha = if (dark) 0.75f else 1f),
        0.3f to Color.White.copy(alpha = if (dark) 0.12f else 0.30f),
        0.7f to Color.White.copy(alpha = if (dark) 0.12f else 0.30f),
        1f to Color.White.copy(alpha = if (dark) 0.55f else 0.95f),
    )
    val outerEdge = if (dark) Color.Black.copy(alpha = 0.45f) else Color(0xFF1B2140).copy(alpha = 0.13f)

    val index = tabs.indexOfFirst { it.route == selectedRoute }.coerceAtLeast(0)
    val position by animateFloatAsState(index.toFloat(), spring(dampingRatio = 0.72f, stiffness = 320f), label = "tabPosition")
    val pill = if (dark) Color.White.copy(alpha = 0.18f) else scheme.primary.copy(alpha = 0.16f)
    val pillRim = Color.White.copy(alpha = if (dark) 0.40f else 0.90f)

    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, bottom = 12.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(70.dp)
                .shadow(
                    elevation = 20.dp, shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.22f), spotColor = Color.Black.copy(alpha = 0.30f),
                )
                .clip(shape)
                .hazeChild(
                    state = hazeState,
                    style = HazeStyle(
                        backgroundColor = scheme.background,
                        tint = HazeTint(tint),
                        blurRadius = 32.dp,
                        noiseFactor = 0.02f,
                    ),
                )
                .background(sheen)
                .border(BorderStroke(0.75.dp, outerEdge), shape)
                .padding(1.dp)
                .border(BorderStroke(1.5.dp, rim), RoundedCornerShape(35.dp))
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .drawBehind {
                    val slot = size.width / tabs.size
                    val gap = 6.dp.toPx()
                    // The farther it still has to go, the more it stretches.
                    val stretch = abs(index - position).coerceAtMost(1f) * slot * 0.3f
                    val topLeft = Offset(position * slot + gap - stretch / 2, 0f)
                    val area = Size(slot - gap * 2 + stretch, size.height)
                    val corner = CornerRadius(26.dp.toPx())
                    drawRoundRect(pill, topLeft, area, corner)
                    drawRoundRect(pillRim, topLeft, area, corner, style = Stroke(1.dp.toPx()))
                },
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                GlassTabItem(
                    tab = tab,
                    selected = tab.route == selectedRoute,
                    dark = dark,
                    onClick = { onSelect(tab.route) },
                    modifier = Modifier.weight(1f).tourTarget("tab_${tab.route}"),
                )
            }
        }
    }
}

@Composable
private fun GlassTabItem(
    tab: GlassTab,
    selected: Boolean,
    dark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val content by animateColorAsState(if (selected) scheme.primary else scheme.onSurfaceVariant, label = "tabContent")
    val itemShape = RoundedCornerShape(26.dp)

    Column(
        modifier
            .padding(horizontal = 6.dp)
            .height(52.dp)
            .clip(itemShape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val lift by animateFloatAsState(if (selected) 1f else 0f, spring(dampingRatio = 0.45f, stiffness = 380f), label = "tabIcon")
        Icon(
            tab.icon, contentDescription = null, tint = content,
            modifier = Modifier.size(24.dp).graphicsLayer {
                scaleX = 1f + 0.18f * lift
                scaleY = scaleX
                translationY = -1.5.dp.toPx() * lift
            },
        )
        Text(tab.label, style = MaterialTheme.typography.labelSmall, color = content)
    }
}

private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue
