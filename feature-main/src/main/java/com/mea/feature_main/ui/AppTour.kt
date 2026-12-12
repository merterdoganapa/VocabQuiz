package com.mea.feature_main.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.mea.core_ui.components.LexiconButton
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.components.LocalMascotName
import com.mea.core_ui.components.Mascot
import com.mea.core_ui.components.MascotMood
import com.mea.core_ui.theme.Spacing
import com.mea.core_data.R as CoreR

/** One stop of the guided tour: what to light up, on which tab, and what to say about it. */
internal data class TourStop(val target: String, val tab: String, val title: Int, val text: Int)

internal const val TOUR_HERO = "hero"
internal const val TOUR_PRACTICE = "practice"

internal val TOUR_STOPS = listOf(
    TourStop(TOUR_HERO, "home", CoreR.string.tour_plan_title, CoreR.string.tour_plan_text),
    TourStop(TOUR_PRACTICE, "home", CoreR.string.tour_practice_title, CoreR.string.tour_practice_text),
    TourStop("tab_stats", "stats", CoreR.string.tour_stats_title, CoreR.string.tour_stats_text),
    TourStop("tab_profile", "profile", CoreR.string.tour_profile_title, CoreR.string.tour_profile_text),
)

/** Where the tour is and where its targets currently sit on screen. */
@Stable
class AppTour(seen: Boolean, private val onSeen: () -> Unit) {
    private var index by mutableIntStateOf(-1)

    /** True from first launch until the tour has been finished or skipped; other popups wait for it. */
    var pending by mutableStateOf(!seen)
        private set
    internal val bounds = mutableStateMapOf<String, Rect>()

    val isRunning: Boolean get() = index >= 0
    internal val step: Int get() = index
    internal val stop: TourStop? get() = TOUR_STOPS.getOrNull(index)

    fun start() {
        pending = true
        index = 0
    }

    fun next() {
        if (index < TOUR_STOPS.lastIndex) index++ else finish()
    }

    fun finish() {
        index = -1
        pending = false
        onSeen()
    }
}

/** Without a tour (previews, tests) targets register nowhere and nothing waits. */
val LocalAppTour = staticCompositionLocalOf { AppTour(seen = true, onSeen = {}) }

/** Marks this element as something the tour can light up. */
fun Modifier.tourTarget(key: String): Modifier = composed {
    val tour = LocalAppTour.current
    onGloballyPositioned { tour.bounds[key] = it.boundsInRoot() }
}

/** Dims the screen except for the current target and lets the mascot explain it. Put it above everything it covers. */
@Composable
internal fun AppTourOverlay(tour: AppTour, modifier: Modifier = Modifier) {
    val stop = tour.stop ?: return
    BackHandler { tour.finish() }
    var origin by remember { mutableStateOf(Offset.Zero) }
    val target = tour.bounds[stop.target]?.translate(-origin.x, -origin.y) ?: Rect.Zero
    val hole by animateRectAsState(target, spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow), label = "tourHole")
    val ring = MaterialTheme.colorScheme.inversePrimary

    Box(
        modifier
            .fillMaxSize()
            .onGloballyPositioned { origin = it.positionInRoot() }
            // Swallows taps so nothing underneath reacts while the tour is talking.
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { tour.next() },
    ) {
        Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
            drawRect(Color.Black.copy(alpha = 0.66f))
            if (!hole.isEmpty) {
                val pad = 8.dp.toPx()
                val area = hole.inflate(pad)
                val corner = CornerRadius(24.dp.toPx())
                drawRoundRect(Color.Transparent, area.topLeft, area.size, corner, blendMode = BlendMode.Clear)
                drawRoundRect(ring, area.topLeft, area.size, corner, style = Stroke(3.dp.toPx()))
            }
        }
        // The card goes on whichever side of the target has more room.
        Layout(content = { TourCard(tour, stop) }, modifier = Modifier.fillMaxSize()) { measurables, constraints ->
            val margin = Spacing.md.roundToPx()
            val gap = 20.dp.roundToPx()
            val card = measurables.first().measure(Constraints(maxWidth = constraints.maxWidth - margin * 2, maxHeight = constraints.maxHeight))
            val above = hole.top.toInt()
            val below = constraints.maxHeight - hole.bottom.toInt()
            val y = if (below >= above) hole.bottom.toInt() + gap else hole.top.toInt() - gap - card.height
            layout(constraints.maxWidth, constraints.maxHeight) {
                card.place(margin, y.coerceIn(margin, (constraints.maxHeight - card.height - margin).coerceAtLeast(margin)))
            }
        }
    }
}

@Composable
private fun TourCard(tour: AppTour, stop: TourStop) {
    val scheme = MaterialTheme.colorScheme
    val last = tour.step == TOUR_STOPS.lastIndex
    LexiconCard(Modifier.fillMaxWidth(), contentPadding = 20.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Mascot(if (last) MascotMood.Cheer else MascotMood.Happy, size = 64.dp)
            Column(Modifier.weight(1f)) {
                Text(LocalMascotName.current, style = MaterialTheme.typography.labelMedium, color = scheme.primary)
                Text(stringResource(stop.title), style = MaterialTheme.typography.titleLarge, color = scheme.onSurface)
            }
        }
        Text(
            stringResource(stop.text),
            style = MaterialTheme.typography.bodyLarge,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.padding(top = Spacing.xs, bottom = Spacing.sm),
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(
                stringResource(CoreR.string.onboarding_step, tour.step + 1, TOUR_STOPS.size),
                style = MaterialTheme.typography.labelLarge,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            if (!last) TextButton(onClick = tour::finish) { Text(stringResource(CoreR.string.onboarding_skip)) }
            LexiconButton(stringResource(if (last) CoreR.string.tour_done else CoreR.string.onboarding_next), onClick = tour::next)
        }
    }
}
