package com.mea.feature_main.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Height of the bar above the system keys; scrolling screens pad their content by this. */
val BottomBarHeight: Dp = 70.dp

internal data class BarTab(val route: String, val label: String, val icon: NavIcon)

/**
 * A solid, edge-to-edge bar of coloured pictures. The chosen one sits in an outlined tile and hops when picked.
 */
@Composable
internal fun BottomBar(
    tabs: List<BarTab>,
    selectedRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().background(scheme.surface)) {
        Box(Modifier.fillMaxWidth().height(2.dp).background(scheme.outlineVariant))
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().height(BottomBarHeight - 2.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                BarItem(
                    tab = tab,
                    selected = tab.route == selectedRoute,
                    onClick = { onSelect(tab.route) },
                    modifier = Modifier.weight(1f).tourTarget("tab_${tab.route}"),
                )
            }
        }
    }
}

@Composable
private fun BarItem(tab: BarTab, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val fill by animateColorAsState(if (selected) scheme.primary.copy(alpha = 0.13f) else Color.Transparent, label = "barFill")
    val rim by animateColorAsState(if (selected) scheme.primary.copy(alpha = 0.55f) else Color.Transparent, label = "barRim")
    val size = remember { Animatable(1f) }
    val hop = remember { Animatable(0f) }
    val tilt = remember { Animatable(0f) }
    // Counted taps, so only a press hops and not the first drawing of the bar.
    var picks by remember { mutableStateOf(0) }
    LaunchedEffect(picks) {
        if (picks == 0) return@LaunchedEffect
        size.snapTo(0.8f)
        size.animateTo(1f, spring(Spring.DampingRatioHighBouncy, Spring.StiffnessMediumLow))
    }
    LaunchedEffect(picks) {
        if (picks > 0) hop.animateTo(0f, keyframes { durationMillis = 380; -7f at 140; 0f at 300; -2f at 340 })
    }
    LaunchedEffect(picks) {
        if (picks > 0) tilt.animateTo(0f, keyframes { durationMillis = 420; -12f at 100; 10f at 220; -4f at 320 })
    }
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier
            .height(58.dp)
            .semantics { contentDescription = tab.label }
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    picks++
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(width = 64.dp, height = 52.dp).background(fill, shape).border(2.dp, rim, shape))
        NavPicture(
            tab.icon,
            Modifier.size(34.dp).graphicsLayer {
                scaleX = size.value
                scaleY = size.value
                translationY = hop.value.dp.toPx()
                rotationZ = tilt.value
                transformOrigin = TransformOrigin(0.5f, 0.9f)
            },
        )
    }
}
