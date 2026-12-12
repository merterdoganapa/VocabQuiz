package com.mea.core_ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.unit.dp
import com.mea.core_data.energy.Energy
import com.mea.core_data.energy.EnergyRules
import com.mea.core_ui.theme.LexiconTheme
import kotlinx.coroutines.delay
import com.mea.core_data.R as CoreR

/** How full the running refill is, 0..1. */
private fun refillProgress(energy: Energy, nowMs: Long): Float =
    if (energy.nextAtMs == 0L) 0f
    else (1f - (energy.nextAtMs - nowMs).toFloat() / EnergyRules.REFILL_MS).coerceIn(0f, 1f)

@Composable
private fun energyColor(count: Int): Color =
    if (count == 0) MaterialTheme.colorScheme.error else LexiconTheme.colors.success

/**
 * The header counter. A ring shows the wait for the next point; when the number changes (after a lesson or an
 * ad) the old one rolls away and a "-1" / "+2" floats off, so the cost is seen rather than guessed.
 */
@Composable
fun EnergyPill(energy: Energy, onClick: () -> Unit, modifier: Modifier = Modifier) {
    if (!energy.active) return
    // What was last on screen: coming back from a lesson starts from there and then moves.
    var shown by rememberSaveable { mutableIntStateOf(energy.count) }
    var delta by remember { mutableStateOf(0) }
    val float = remember { Animatable(1f) }
    LaunchedEffect(energy.count) {
        if (energy.count == shown) return@LaunchedEffect
        delay(450) // let the screen finish arriving first
        delta = energy.count - shown
        shown = energy.count
        float.snapTo(0f)
        float.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
    }
    val color = energyColor(shown)
    val description = if (energy.unlimited) stringResource(CoreR.string.energy_unlimited)
    else stringResource(CoreR.string.energy_count, energy.count, EnergyRules.CAPACITY)
    val ring by animateFloatAsState(
        if (energy.unlimited) 0f else refillProgress(energy, System.currentTimeMillis()), tween(600), label = "refill",
    )

    Box(modifier.clearAndSetSemantics { contentDescription = description; onClick { onClick(); true } }) {
        TactileBox(
            shape = RoundedCornerShape(50),
            container = MaterialTheme.colorScheme.surface,
            edgeColor = MaterialTheme.colorScheme.outlineVariant,
            edge = 2.dp,
            onClick = onClick,
        ) {
            Row(
                Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(Modifier.size(24.dp).popOnChange(shown), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.size(24.dp)) {
                        if (ring > 0f) {
                            drawArc(color, -90f, 360f * ring, useCenter = false, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                        }
                    }
                    Icon(Icons.Rounded.Bolt, null, tint = color, modifier = Modifier.size(18.dp))
                }
                if (energy.unlimited) {
                    Icon(Icons.Rounded.AllInclusive, null, tint = color, modifier = Modifier.size(20.dp))
                } else {
                    AnimatedContent(
                        targetState = shown,
                        transitionSpec = {
                            val down = targetState < initialState
                            (slideInVertically { if (down) -it else it } + fadeIn()) togetherWith
                                (slideOutVertically { if (down) it else -it } + fadeOut())
                        },
                        label = "energy",
                    ) { Text(it.toString(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface) }
                }
            }
        }
        val p = float.value
        if (p < 1f && delta != 0) {
            Text(
                if (delta > 0) "+$delta" else "$delta",
                style = MaterialTheme.typography.titleMedium,
                color = if (delta > 0) LexiconTheme.colors.success else MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.BottomCenter).offset(y = (10 + 26 * p).dp).alpha(1f - p * p),
            )
        }
    }
}

/** The five points as cells that fill one after another; the next one shows how far its refill is. */
@Composable
fun EnergyCells(energy: Energy, nowMs: Long, modifier: Modifier = Modifier) {
    val full = energyColor(energy.count)
    val track = MaterialTheme.colorScheme.surfaceVariant
    Row(modifier.fillMaxWidth().clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(EnergyRules.CAPACITY) { index ->
            val filled = energy.unlimited || index < energy.count
            val target = when {
                filled -> 1f
                index == energy.count -> refillProgress(energy, nowMs)
                else -> 0f
            }
            val fill = remember { Animatable(0f) }
            LaunchedEffect(target) {
                if (fill.value == 0f) delay(index * 90L)
                fill.animateTo(target, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
            }
            Box(Modifier.weight(1f).height(56.dp).popWhen(filled), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxWidth().height(56.dp)) {
                    val radius = CornerRadius(14.dp.toPx())
                    drawRoundRect(track, cornerRadius = radius)
                    // Clipped from the cell's own shape, so a sliver of refill never draws as a stray line.
                    clipRect(top = size.height * (1f - fill.value.coerceIn(0f, 1f))) {
                        drawRoundRect(if (filled) full else full.copy(alpha = 0.35f), cornerRadius = radius)
                    }
                }
                Icon(
                    Icons.Rounded.Bolt,
                    null,
                    tint = if (filled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}
