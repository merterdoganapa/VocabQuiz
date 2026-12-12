package com.mea.feature_main.ui

import androidx.compose.runtime.remember
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Animatable
import com.mea.core_ui.components.AnimatedCounter
import com.mea.core_ui.components.staggeredEntrance
import com.mea.core_ui.components.LexiconLoading
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.vector.ImageVector
import com.mea.core_ui.components.LexiconChip
import com.mea.core_ui.theme.LexiconTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mea.core_data.R as CoreR
import com.mea.core_ui.components.LexiconButton
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.components.LexiconProgressBar
import com.mea.core_ui.components.LevelBadge
import com.mea.core_ui.components.MessageState
import com.mea.core_ui.components.LocalBottomBarInset
import com.mea.core_ui.theme.Spacing
import com.mea.feature_main.domain.model.DailyCount
import com.mea.feature_main.domain.model.Stats
import com.mea.feature_main.domain.model.WeekAccuracy
import java.time.LocalDate

@Composable
fun StatsRoute(onPracticeHard: () -> Unit, viewModel: StatsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Entering the tab refreshes, so a session just finished shows up without a manual reload.
    LaunchedEffect(Unit) { viewModel.refresh() }
    StatsScreen(state, onRetry = viewModel::refresh, onPracticeHard = onPracticeHard)
}

@Composable
fun StatsScreen(
    state: StatsUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onPracticeHard: () -> Unit = {},
) {
    val stats = state.stats
    when {
        stats == null && state.isLoading -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            LexiconLoading(color = MaterialTheme.colorScheme.secondary, mascot = true)
        }

        stats == null -> MessageState(
            message = stringResource(CoreR.string.error_generic),
            modifier = modifier,
            actionText = stringResource(CoreR.string.retry),
            onAction = onRetry,
        )

        else -> Column(
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = Spacing.md, top = Spacing.md, end = Spacing.md, bottom = Spacing.md + LocalBottomBarInset.current),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Row(Modifier.fillMaxWidth().staggeredEntrance(0, "stats0"), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    stringResource(CoreR.string.statistics),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                LexiconChip(
                    stringResource(CoreR.string.level_label, com.mea.core_data.session.XpLevel.forXp(stats.xp).level),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Box(Modifier.staggeredEntrance(1, "stats1")) { SummaryGrid(stats) }
            if (stats.isEmpty) {
                LexiconCard(Modifier.fillMaxWidth()) {
                    Text(
                        stringResource(CoreR.string.stats_empty_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Box(Modifier.staggeredEntrance(2, "stats2")) { LevelsCard(stats) }
            Box(Modifier.staggeredEntrance(3, "stats3")) { ActivityCard(stats, state.today) }
            Box(Modifier.staggeredEntrance(4, "stats4")) { DailyCard(stats.daily) }
            Box(Modifier.staggeredEntrance(5, "stats5")) { AccuracyCard(stats.weeklyAccuracy) }
            Box(Modifier.staggeredEntrance(6, "stats6")) { HardWordsCard(stats, onPracticeHard) }
            Spacer(Modifier.height(Spacing.md))
        }
    }
}

@Composable
private fun SummaryGrid(stats: Stats) {
    val lexicon = LexiconTheme.colors
    val ctx = androidx.compose.ui.platform.LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            StatTile(Icons.Rounded.MenuBook, MaterialTheme.colorScheme.primary, stringResource(CoreR.string.stats_learned), stats.learnedCount, { it.toString() }, Modifier.weight(1f).fillMaxHeight())
            StatTile(Icons.Rounded.Verified, lexicon.success, stringResource(CoreR.string.stats_quiz_mastered), stats.quizMasteredCount, { it.toString() }, Modifier.weight(1f).fillMaxHeight())
        }
        Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            StatTile(Icons.Rounded.LocalFireDepartment, lexicon.streak, stringResource(CoreR.string.stats_streak), stats.streak, { ctx.resources.getQuantityString(CoreR.plurals.days_count, it, it) }, Modifier.weight(1f).fillMaxHeight())
            StatTile(Icons.Rounded.EmojiEvents, lexicon.streak, stringResource(CoreR.string.stats_longest_streak), stats.longestStreak, { ctx.resources.getQuantityString(CoreR.plurals.days_count, it, it) }, Modifier.weight(1f).fillMaxHeight())
        }
        LexiconCard(Modifier.fillMaxWidth(), contentPadding = 20.dp) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Box(
                    Modifier.size(44.dp).background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Schedule, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(26.dp))
                }
                Column {
                    Text(formatDuration(stats.totalStudySec), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(stringResource(CoreR.string.stats_study_time), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun formatDuration(totalSec: Int): String {
    val minutes = totalSec / 60
    if (totalSec in 1..59) return stringResource(CoreR.string.duration_seconds, totalSec)
    return if (minutes < 60) stringResource(CoreR.string.duration_minutes, minutes)
    else stringResource(CoreR.string.duration_hours_minutes, minutes / 60, minutes % 60)
}

@Composable
private fun StatTile(icon: ImageVector, tint: Color, label: String, value: Int, format: (Int) -> String, modifier: Modifier = Modifier) {
    LexiconCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(26.dp))
            AnimatedCounter(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface, format = format)
        }
        Spacer(Modifier.height(Spacing.xs))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SectionCard(title: String, hint: String? = null, content: @Composable () -> Unit) {
    LexiconCard(Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        if (hint != null) {
            Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(Spacing.sm))
        content()
    }
}

@Composable
private fun LevelsCard(stats: Stats) {
    if (stats.levels.isEmpty()) return
    SectionCard(stringResource(CoreR.string.stats_levels)) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            stats.levels.forEach { level ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    LevelBadge(level.level)
                    LexiconProgressBar(level.ratio, Modifier.weight(1f), color = MaterialTheme.colorScheme.primary)
                    Text(
                        "${level.learned} / ${level.total}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** 12 weeks x 7 days grid, the oldest week first; days after today are left blank. */
@Composable
private fun ActivityCard(stats: Stats, today: String) {
    val end = runCatching { LocalDate.parse(today) }.getOrNull() ?: return
    // Columns are weeks starting Monday; the last column holds the current week.
    val currentWeekStart = end.minusDays((end.dayOfWeek.value - 1).toLong())
    val weeks = 12
    val first = currentWeekStart.minusWeeks((weeks - 1).toLong())
    val active = MaterialTheme.colorScheme.primary
    val idle = MaterialTheme.colorScheme.surfaceVariant
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) { reveal.animateTo(1f, tween(1400, delayMillis = 200, easing = LinearEasing)) }
    SectionCard(stringResource(CoreR.string.stats_activity)) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .aspectRatio(weeks / 7f)
        ) {
            val gap = 4.dp.toPx()
            val cell = (size.width - gap * (weeks - 1)) / weeks
            for (w in 0 until weeks) for (d in 0 until 7) {
                val date = first.plusDays((w * 7 + d).toLong())
                if (date.isAfter(end)) continue
                val color = if (date.toString() in stats.activeDates) active else idle
                // A diagonal wave: cells pop in from the oldest corner to today.
                val s = ((reveal.value * 2f) - (w + d) / (weeks + 7f)).coerceIn(0f, 1f)
                if (s <= 0f) continue
                val side = cell * s
                drawRoundRect(
                    color,
                    topLeft = Offset(w * (cell + gap) + (cell - side) / 2, d * (cell + gap) + (cell - side) / 2),
                    size = Size(side, side),
                    cornerRadius = CornerRadius(4.dp.toPx()),
                )
            }
        }
    }
}

@Composable
private fun DailyCard(daily: List<DailyCount>) {
    SectionCard(stringResource(CoreR.string.stats_daily), stringResource(CoreR.string.stats_daily_hint)) {
        if (daily.none { it.studied > 0 }) {
            EmptyChartText()
        } else {
            BarChart(daily.map { it.studied.toFloat() }, MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun AccuracyCard(weeks: List<WeekAccuracy>) {
    SectionCard(stringResource(CoreR.string.stats_accuracy), stringResource(CoreR.string.stats_accuracy_hint)) {
        if (weeks.none { it.total > 0 }) {
            EmptyChartText()
        } else {
            BarChart(weeks.map { it.ratio ?: 0f }, MaterialTheme.colorScheme.tertiary, max = 1f)
        }
    }
}

@Composable
private fun EmptyChartText() {
    Text(
        stringResource(CoreR.string.stats_empty_chart),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun BarChart(values: List<Float>, color: Color, max: Float = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    val grow = remember { Animatable(0f) }
    LaunchedEffect(Unit) { grow.animateTo(1f, tween(1100, delayMillis = 300, easing = FastOutSlowInEasing)) }
    Canvas(Modifier.fillMaxWidth().height(96.dp)) {
        if (values.isEmpty()) return@Canvas
        val gap = 3.dp.toPx()
        val barWidth = (size.width - gap * (values.size - 1)) / values.size
        values.forEachIndexed { i, v ->
            val x = i * (barWidth + gap)
            drawRoundRect(track, Offset(x, size.height - 3.dp.toPx()), Size(barWidth, 3.dp.toPx()), CornerRadius(2.dp.toPx()))
            // Each bar starts a little after the one to its left.
            val local = (grow.value * 1.6f - 0.6f * i / values.size).coerceIn(0f, 1f)
            val h = (v / max).coerceIn(0f, 1f) * size.height * local
            if (h > 0f) {
                drawRoundRect(color, Offset(x, size.height - h), Size(barWidth, h), CornerRadius(2.dp.toPx()))
            }
        }
    }
}

@Composable
private fun HardWordsCard(stats: Stats, onPractice: () -> Unit) {
    SectionCard(stringResource(CoreR.string.stats_hard_words)) {
        if (stats.hardWords.isEmpty()) {
            Text(
                stringResource(CoreR.string.stats_empty_hard),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                stats.hardWords.forEach { w ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(w.word, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(w.translation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            pluralStringResource(CoreR.plurals.stats_mistakes_count, w.wrongCount, w.wrongCount),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                LexiconButton(
                    text = stringResource(CoreR.string.practice_hard_words),
                    onClick = onPractice,
                    modifier = Modifier.fillMaxWidth().padding(top = Spacing.xs),
                )
            }
        }
    }
}
