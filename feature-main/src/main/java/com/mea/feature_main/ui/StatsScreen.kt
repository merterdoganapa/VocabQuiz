package com.mea.feature_main.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Stairs
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timelapse
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mea.core_data.R as CoreR
import com.mea.core_data.session.XpLevel
import com.mea.core_ui.components.AnimatedCounter
import com.mea.core_ui.components.LexiconButton
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.components.LexiconChip
import com.mea.core_ui.components.LexiconLoading
import com.mea.core_ui.components.LocalBottomBarInset
import com.mea.core_ui.components.Mascot
import com.mea.core_ui.components.MascotMood
import com.mea.core_ui.components.MessageState
import com.mea.core_ui.components.staggeredEntrance
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.theme.Spacing
import com.mea.feature_main.domain.model.LevelProgress
import com.mea.feature_main.domain.model.Stats
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun StatsRoute(onPracticeHard: () -> Unit, onReview: () -> Unit = {}, viewModel: StatsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Entering the tab refreshes, so a session just finished shows up without a manual reload.
    LaunchedEffect(Unit) { viewModel.refresh() }
    StatsScreen(state, onRetry = viewModel::refresh, onPracticeHard = onPracticeHard, onReview = onReview)
}

@Composable
fun StatsScreen(
    state: StatsUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onPracticeHard: () -> Unit = {},
    onReview: () -> Unit = {},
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
                    stringResource(CoreR.string.level_label, XpLevel.forXp(stats.xp).level),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            if (stats.isEmpty) {
                EmptyStats()
            } else {
                Box(Modifier.staggeredEntrance(1, "stats1")) { WeekHero(stats) }
                InsightCard(stats, Modifier.staggeredEntrance(2, "stats2"))
                Box(Modifier.staggeredEntrance(3, "stats3")) { ActivityCard(stats, state.dailyGoal) }
                Box(Modifier.staggeredEntrance(4, "stats4")) { AccuracyCard(stats) }
                Box(Modifier.staggeredEntrance(5, "stats5")) { MemoryCard(stats, onReview) }
                Box(Modifier.staggeredEntrance(6, "stats6")) { LevelsCard(stats) }
                Box(Modifier.staggeredEntrance(7, "stats7")) { ConsistencyCard(stats, state.today) }
                Box(Modifier.staggeredEntrance(8, "stats8")) { HardWordsCard(stats, onPracticeHard) }
                Box(Modifier.staggeredEntrance(9, "stats9")) { TotalsGrid(stats) }
            }
            Spacer(Modifier.height(Spacing.md))
        }
    }
}

@Composable
private fun EmptyStats() {
    LexiconCard(Modifier.fillMaxWidth(), contentPadding = 24.dp) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Mascot(MascotMood.Sleepy, size = 120.dp)
            Text(
                stringResource(CoreR.string.stats_empty_hint),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** The headline: how much was answered this week, against the week before. */
@Composable
private fun WeekHero(stats: Stats) {
    val (week, before) = remember(stats.daily) { weekOverWeek(stats.daily) }
    val primary = LexiconTheme.colors.accentLearn
    val gradient = Brush.linearGradient(listOf(primary, lerp(primary, Color.Black, 0.35f)))
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(gradient)
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Text(stringResource(CoreR.string.stats_this_week), style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.85f))
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            AnimatedCounter(week.studied, style = MaterialTheme.typography.displayMedium, color = Color.White, format = { it.toString() })
            Text(
                stringResource(CoreR.string.stats_answers),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        val change = week.studied - before.studied
        Text(
            when {
                before.studied == 0 -> stringResource(CoreR.string.stats_week_first)
                change > 0 -> stringResource(CoreR.string.stats_week_up, change)
                change < 0 -> stringResource(CoreR.string.stats_week_down, -change)
                else -> stringResource(CoreR.string.stats_week_same)
            },
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.18f)).padding(horizontal = 12.dp, vertical = 6.dp),
        )
        Spacer(Modifier.height(Spacing.xs))
        Row(Modifier.fillMaxWidth()) {
            HeroFigure("${week.activeDays}/7", stringResource(CoreR.string.stats_active_days), Modifier.weight(1f))
            HeroFigure(week.accuracy?.let { "%$it" } ?: "–", stringResource(CoreR.string.stats_accuracy_short), Modifier.weight(1f))
            HeroFigure(pluralStringResource(CoreR.plurals.days_count, stats.streak, stats.streak), stringResource(CoreR.string.stats_streak), Modifier.weight(1f))
        }
    }
}

@Composable
private fun HeroFigure(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = Color.White)
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f), textAlign = TextAlign.Center)
    }
}

/** The mascot reads the numbers out: at most two observations, only when there is something to observe. */
@Composable
private fun InsightCard(stats: Stats, modifier: Modifier = Modifier) {
    val (week, before) = remember(stats.daily) { weekOverWeek(stats.daily) }
    val weekday = remember(stats.daily) { busiestWeekday(stats.daily) }
    val accuracy = week.accuracy
    val previous = before.accuracy
    val change = if (accuracy != null && previous != null) accuracy - previous else 0
    val accuracyLine = when {
        change >= 5 -> stringResource(CoreR.string.stats_insight_accuracy_up, change)
        change <= -5 -> stringResource(CoreR.string.stats_insight_accuracy_down, -change)
        else -> null
    }
    val weekdayLine = weekday?.let {
        stringResource(CoreR.string.stats_insight_weekday, it.getDisplayName(TextStyle.FULL, Locale.getDefault()))
    }
    val lines = listOfNotNull(accuracyLine, weekdayLine)
    if (lines.isEmpty()) return
    LexiconCard(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Mascot(MascotMood.Happy, size = 64.dp)
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                lines.forEach { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface) }
            }
        }
    }
}

/** A card with a tinted icon beside its title; [trailing] sits at the end of the header. */
@Composable
private fun SectionCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    hint: String? = null,
    trailing: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    LexiconCard(Modifier.fillMaxWidth(), contentPadding = 20.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconBadge(icon, tint)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                if (hint != null) {
                    Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            trailing()
        }
        Spacer(Modifier.height(Spacing.md))
        content()
    }
}

@Composable
private fun IconBadge(icon: ImageVector, tint: Color) {
    Box(Modifier.size(40.dp).background(tint.copy(alpha = 0.14f), MaterialTheme.shapes.medium), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(10.dp).background(color, CircleShape))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Names the dashed line, so no label has to sit on top of the bars. */
@Composable
private fun GoalLegend(goal: Int) {
    val line = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(Modifier.width(18.dp).height(2.dp)) {
            drawLine(line, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), size.height,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 3.dp.toPx())))
        }
        Text(stringResource(CoreR.string.stats_goal_line, goal), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun RangeSwitch(range: Int, onRange: (Int) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(Modifier.clip(CircleShape).background(scheme.surfaceVariant).padding(3.dp)) {
        listOf(7, 30).forEach { option ->
            val on = option == range
            val fill by animateColorAsState(if (on) scheme.surface else Color.Transparent, label = "range")
            Text(
                stringResource(CoreR.string.stats_range_days, option),
                style = MaterialTheme.typography.labelLarge,
                color = if (on) scheme.primary else scheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(fill)
                    .clickable(role = Role.Tab) { onRange(option) }
                    .testTag("range_$option")
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )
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
private fun ActivityCard(stats: Stats, goal: Int) {
    var range by rememberSaveable { mutableStateOf(7) }
    var selected by remember(range) { mutableStateOf<Int?>(null) }
    val days = remember(stats.daily, range) { stats.daily.takeLast(range) }
    val summary = remember(days) { summarize(days) }
    val day = selected?.let { days.getOrNull(it) }
    SectionCard(Icons.Rounded.BarChart, LexiconTheme.colors.accentLearn, stringResource(CoreR.string.stats_work), trailing = { RangeSwitch(range) { range = it } }) {
        if (summary.studied == 0) {
            EmptyChartText()
        } else {
            // The readout follows the selection; with none it sums the whole range.
            val met = if (goal > 0) days.count { it.studied >= goal } else 0
            Text(
                if (day != null) stringResource(CoreR.string.stats_day_readout, shortDate(day.date), day.correct, day.wrong)
                else stringResource(CoreR.string.stats_range_readout, summary.studied, met),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("activity_readout"),
            )
            Spacer(Modifier.height(Spacing.sm))
            ActivityBars(days, goal, selected, { selected = it })
            Spacer(Modifier.height(Spacing.xs))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                LegendItem(correctColor, stringResource(CoreR.string.stats_correct))
                LegendItem(wrongColor, stringResource(CoreR.string.stats_wrong))
                if (goal > 0) GoalLegend(goal)
            }
        }
    }
}

@Composable
private fun AccuracyCard(stats: Stats) {
    val weeks = stats.weeklyAccuracy
    var selected by remember { mutableStateOf<Int?>(null) }
    SectionCard(Icons.Rounded.TrackChanges, LexiconTheme.colors.accentMatch, stringResource(CoreR.string.stats_accuracy), stringResource(CoreR.string.stats_accuracy_hint)) {
        val index = selected?.takeIf { it in weeks.indices } ?: weeks.indexOfLast { it.total > 0 }
        val shown = weeks.getOrNull(index)
        if (shown == null) {
            EmptyChartText()
        } else {
            Text(
                stringResource(CoreR.string.stats_week_readout, shortDate(shown.weekStart), shown.correct, shown.total),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Spacing.xs))
            AccuracyBars(weeks, index, { selected = it })
        }
    }
}

/** How the learned words are holding up: still fresh, or due for review. */
@Composable
private fun MemoryCard(stats: Stats, onReview: () -> Unit) {
    val due = stats.reviewDue.coerceIn(0, stats.learnedCount)
    val fresh = stats.learnedCount - due
    SectionCard(Icons.Rounded.Psychology, LexiconTheme.colors.accentSpell, stringResource(CoreR.string.stats_memory), stringResource(CoreR.string.stats_memory_hint)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Box(contentAlignment = Alignment.Center) {
                MemoryRing(fresh, due)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AnimatedCounter(stats.learnedCount, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface, format = { it.toString() })
                    Text(stringResource(CoreR.string.stats_word_unit), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                LegendItem(correctColor, stringResource(CoreR.string.stats_fresh, fresh))
                LegendItem(wrongColor, stringResource(CoreR.string.stats_due, due))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.CheckCircle, null, tint = LexiconTheme.colors.success, modifier = Modifier.size(14.dp))
                    Text(
                        stringResource(CoreR.string.stats_quiz_proven, stats.quizMasteredCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (due > 0) {
            Spacer(Modifier.height(Spacing.sm))
            LexiconButton(stringResource(CoreR.string.mascot_review_now), onClick = onReview, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun LevelsCard(stats: Stats) {
    if (stats.levels.isEmpty()) return
    SectionCard(Icons.Rounded.Stairs, LexiconTheme.colors.accentSpeed, stringResource(CoreR.string.stats_levels), stringResource(CoreR.string.stats_levels_hint)) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            stats.levels.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    pair.forEach { level -> LevelTile(level, Modifier.weight(1f)) }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun LevelTile(level: LevelProgress, modifier: Modifier = Modifier) {
    // Anything started shows at least 1%, so it never reads as untouched.
    val percent = if (level.learned > 0) Math.round(level.ratio * 100).coerceAtLeast(1) else 0
    Row(
        modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), MaterialTheme.shapes.large).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            LevelRing(level.ratio)
            Text("%$percent", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        }
        Column {
            Text(level.level, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text("${level.learned} / ${level.total}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ConsistencyCard(stats: Stats, today: String) {
    val end = parseDate(today) ?: return
    SectionCard(Icons.Rounded.CalendarMonth, LexiconTheme.colors.accentReview, stringResource(CoreR.string.stats_consistency), stringResource(CoreR.string.stats_activity)) {
        Heatmap(stats.activeDates, end)
        Spacer(Modifier.height(Spacing.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            LegendItem(MaterialTheme.colorScheme.primary, stringResource(CoreR.string.stats_studied_day))
            LegendItem(MaterialTheme.colorScheme.surfaceVariant, stringResource(CoreR.string.stats_rest_day))
        }
        Spacer(Modifier.height(Spacing.md))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Figure(pluralStringResource(CoreR.plurals.days_count, stats.streak, stats.streak), stringResource(CoreR.string.stats_streak), Modifier.weight(1f))
            Figure(pluralStringResource(CoreR.plurals.days_count, stats.longestStreak, stats.longestStreak), stringResource(CoreR.string.stats_longest_streak), Modifier.weight(1f))
            Figure(stats.activeDates.size.toString(), stringResource(CoreR.string.stats_study_days), Modifier.weight(1f))
        }
    }
}

@Composable
private fun Figure(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), MaterialTheme.shapes.large).padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
private fun HardWordsCard(stats: Stats, onPractice: () -> Unit) {
    SectionCard(Icons.Rounded.FitnessCenter, LexiconTheme.colors.accentQuiz, stringResource(CoreR.string.stats_hard_words)) {
        if (stats.hardWords.isEmpty()) {
            Text(
                stringResource(CoreR.string.stats_empty_hard),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                stats.hardWords.forEachIndexed { i, w ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), MaterialTheme.shapes.large)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("${i + 1}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Column(Modifier.weight(1f)) {
                            Text(w.word, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(w.translation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            pluralStringResource(CoreR.plurals.stats_mistakes_count, w.wrongCount, w.wrongCount),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.background(wrongColor.copy(alpha = 0.18f), CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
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

@Composable
private fun TotalsGrid(stats: Stats) {
    val average = if (stats.sessionsCompleted > 0) stats.totalStudySec / stats.sessionsCompleted else 0
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(stringResource(CoreR.string.stats_totals), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Tile(Icons.Rounded.Schedule, LexiconTheme.colors.accentSpeed, formatDuration(stats.totalStudySec), stringResource(CoreR.string.stats_study_time), Modifier.weight(1f).fillMaxHeight())
            Tile(Icons.Rounded.Timelapse, LexiconTheme.colors.accentSpell, formatDuration(average), stringResource(CoreR.string.stats_average_session), Modifier.weight(1f).fillMaxHeight())
        }
        Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Tile(Icons.Rounded.CheckCircle, LexiconTheme.colors.accentMatch, stats.sessionsCompleted.toString(), stringResource(CoreR.string.stats_sessions), Modifier.weight(1f).fillMaxHeight())
            Tile(Icons.Rounded.MenuBook, LexiconTheme.colors.accentQuiz, stats.quizzesCompleted.toString(), stringResource(CoreR.string.stats_quizzes), Modifier.weight(1f).fillMaxHeight())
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
private fun Tile(icon: ImageVector, tint: Color, value: String, label: String, modifier: Modifier = Modifier) {
    LexiconCard(modifier) {
        IconBadge(icon, tint)
        Spacer(Modifier.height(Spacing.xs))
        Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
