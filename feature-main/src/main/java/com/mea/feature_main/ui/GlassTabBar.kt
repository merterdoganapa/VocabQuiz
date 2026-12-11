package com.mea.feature_main.ui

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
    val shape = RoundedCornerShape(32.dp)

    // Mostly opaque so cards scrolling underneath never blend into the labels; the blur only softens what shows through.
    val glassTint = if (dark) Color(0xFF1A1D26).copy(alpha = 0.86f) else Color.White.copy(alpha = 0.88f)
    val rim = Brush.verticalGradient(
        if (dark) listOf(Color.White.copy(alpha = 0.32f), Color.White.copy(alpha = 0.12f))
        else listOf(scheme.outlineVariant, scheme.outlineVariant.copy(alpha = 0.6f)),
    )

    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, bottom = 12.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(68.dp)
                .shadow(elevation = 24.dp, shape = shape, ambientColor = Color.Black.copy(alpha = 0.4f), spotColor = Color.Black.copy(alpha = 0.4f))
                .clip(shape)
                .hazeChild(
                    state = hazeState,
                    style = HazeStyle(
                        backgroundColor = scheme.background,
                        tint = HazeTint(glassTint),
                        blurRadius = 24.dp,
                        noiseFactor = 0.04f,
                    ),
                )
                .background(
                    Brush.verticalGradient(
                        if (dark) listOf(Color.White.copy(alpha = 0.07f), Color.Transparent)
                        else listOf(Color.White.copy(alpha = 0.40f), Color.White.copy(alpha = 0.06f)),
                    ),
                )
                .border(BorderStroke(1.5.dp, rim), shape)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                GlassTabItem(
                    tab = tab,
                    selected = tab.route == selectedRoute,
                    dark = dark,
                    onClick = { onSelect(tab.route) },
                    modifier = Modifier.weight(1f),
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
    val pill by animateColorAsState(
        if (selected) {
            if (dark) Color.White.copy(alpha = 0.14f) else scheme.primary.copy(alpha = 0.14f)
        } else Color.Transparent,
        label = "tabPill",
    )
    val content by animateColorAsState(if (selected) scheme.primary else scheme.onSurfaceVariant, label = "tabContent")
    val itemShape = RoundedCornerShape(24.dp)

    Column(
        modifier
            .padding(horizontal = 6.dp)
            .height(52.dp)
            .clip(itemShape)
            .background(pill, itemShape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(tab.icon, contentDescription = null, tint = content, modifier = Modifier.size(24.dp))
        Text(tab.label, style = MaterialTheme.typography.labelSmall, color = content)
    }
}

private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue
