package com.mea.feature_main.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mea.core_data.R as CoreR
import com.mea.core_data.session.XpLevel
import com.mea.core_ui.components.AnimatedCounter
import com.mea.core_ui.components.LexiconProgressBar
import com.mea.core_ui.components.breathe
import com.mea.core_ui.components.LocalBottomBarInset
import com.mea.core_ui.components.ProgressRing
import com.mea.core_ui.components.SkeletonBlock
import com.mea.core_ui.components.TactileBox
import com.mea.core_ui.components.edge
import com.mea.core_ui.components.tactile
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.theme.Spacing
import com.mea.feature_main.domain.model.Quest

/**
 * The one card that answers "what should I do today?": goal ring, level, quests and a single main action. It replaces the
 * separate goal, level and learn cards that used to compete for attention.
 */
@Composable
internal fun PlanHero(
    studied: Int,
    goal: Int,
    xp: Int,
    freezes: Int,
    quests: List<Quest>,
    subtitle: String,
    onContinue: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.extraLarge
    val base = LexiconTheme.colors.accentLearn
    val reached = goal > 0 && studied >= goal
    val level = XpLevel.forXp(xp)
    val onHero = Color.White

    Box(Modifier.fillMaxWidth().tactile(shape, base, base.edge(0.4f), borderColor = null)) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Brush.linearGradient(listOf(base, base.edge(0.32f).copy(alpha = 1f))))
                .drawBehind {
                    drawCircle(Color.White.copy(alpha = 0.07f), radius = size.width * 0.42f, center = Offset(size.width * 0.95f, -size.height * 0.05f))
                    drawCircle(Color.White.copy(alpha = 0.05f), radius = size.width * 0.3f, center = Offset(size.width * 0.05f, size.height * 1.02f))
                }
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                ProgressRing(
                    progress = if (goal > 0) studied.toFloat() / goal else 0f,
                    size = 96.dp,
                    strokeWidth = 11.dp,
                    color = onHero,
                    trackColor = onHero.copy(alpha = 0.22f),
                ) {
                    if (reached) {
                        Icon(Icons.Rounded.Check, null, tint = onHero, modifier = Modifier.size(40.dp))
                    } else {
                        AnimatedCounter(studied, style = MaterialTheme.typography.headlineLarge, color = onHero)
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(stringResource(CoreR.string.plan_title), style = MaterialTheme.typography.titleLarge, color = onHero)
                    Text(
                        if (reached) stringResource(CoreR.string.daily_goal_reached) else stringResource(CoreR.string.plan_goal_progress, studied, goal),
                        style = MaterialTheme.typography.titleSmall,
                        color = onHero.copy(alpha = 0.9f),
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(CoreR.string.level_label, level.level), style = MaterialTheme.typography.labelLarge, color = onHero)
                        Text(
                            stringResource(CoreR.string.level_xp_progress, level.xpIntoLevel, level.xpForNext),
                            style = MaterialTheme.typography.labelMedium,
                            color = onHero.copy(alpha = 0.85f),
                        )
                    }
                    LexiconProgressBar(level.ratio, color = onHero, trackColor = onHero.copy(alpha = 0.22f), height = 8.dp)
                }
            }
            if (quests.isNotEmpty() || freezes > 0) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    if (quests.isNotEmpty()) {
                        quests.forEach { q ->
                            Box(
                                Modifier.size(20.dp).background(if (q.done) onHero else onHero.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) { if (q.done) Icon(Icons.Rounded.Check, null, tint = base, modifier = Modifier.size(14.dp)) }
                        }
                        Text(
                            stringResource(CoreR.string.plan_quests, quests.count { it.done }, quests.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = onHero.copy(alpha = 0.92f),
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    if (freezes > 0) {
                        Text(stringResource(CoreR.string.streak_freezes, freezes), style = MaterialTheme.typography.labelMedium, color = onHero.copy(alpha = 0.85f))
                    }
                }
            }
            TactileBox(
                Modifier.fillMaxWidth().breathe(),
                shape = MaterialTheme.shapes.large,
                container = onHero,
                edgeColor = Color(0xFFCFD2F5),
                borderColor = null,
                onClick = onContinue,
            ) {
                Column(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(CoreR.string.plan_continue), style = MaterialTheme.typography.titleMedium, color = base)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** Four activities, each with its own identity colour. */
@Composable
internal fun PracticeGrid(
    learnSubtitle: String,
    quizSubtitle: String,
    reviewDue: Int,
    onLearn: () -> Unit,
    onQuiz: () -> Unit,
    onMatch: () -> Unit,
    onReview: () -> Unit,
    onSpeed: () -> Unit,
    onSpell: () -> Unit,
) {
    val colors = LexiconTheme.colors
    val scheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(stringResource(CoreR.string.practice_title), style = MaterialTheme.typography.headlineSmall, color = scheme.onBackground)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            PracticeTile(stringResource(CoreR.string.learn_today), learnSubtitle, Icons.Rounded.School, colors.accentLearn, Color.White, onLearn, Modifier.weight(1f))
            PracticeTile(stringResource(CoreR.string.start_quiz), quizSubtitle, Icons.Rounded.Quiz, colors.accentQuiz, Color.White, onQuiz, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            PracticeTile(stringResource(CoreR.string.match_title), stringResource(CoreR.string.match_sub_short), Icons.Rounded.SwapHoriz, colors.accentMatch, Color.White, onMatch, Modifier.weight(1f))
            val due = reviewDue > 0
            PracticeTile(
                stringResource(CoreR.string.review),
                if (due) stringResource(CoreR.string.review_due_short, reviewDue) else stringResource(CoreR.string.review_none_short),
                Icons.Rounded.Replay,
                if (due) colors.accentReview else scheme.surfaceVariant,
                if (due) Color.White else scheme.onSurfaceVariant,
                onReview,
                Modifier.weight(1f),
                enabled = due,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            PracticeTile(stringResource(CoreR.string.speed_title), stringResource(CoreR.string.speed_sub), Icons.Rounded.Speed, colors.accentSpeed, Color.White, onSpeed, Modifier.weight(1f))
            PracticeTile(stringResource(CoreR.string.spell_title), stringResource(CoreR.string.spell_sub), Icons.Rounded.SortByAlpha, colors.accentSpell, Color.White, onSpell, Modifier.weight(1f))
        }
    }
}

@Composable
private fun PracticeTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    container: Color,
    content: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    TactileBox(
        modifier.defaultMinSize(minHeight = 124.dp),
        shape = MaterialTheme.shapes.large,
        container = container,
        edgeColor = if (enabled) container.edge(0.35f) else MaterialTheme.colorScheme.outlineVariant,
        borderColor = null,
        onClick = onClick,
        enabled = enabled,
    ) {
        Column(Modifier.fillMaxWidth().defaultMinSize(minHeight = 120.dp).padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.size(40.dp).background(content.copy(alpha = 0.18f), MaterialTheme.shapes.medium), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = content, modifier = Modifier.size(24.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = content, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = content.copy(alpha = 0.9f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** Shimmering outline of the home screen while data loads. */
@Composable
internal fun HomeSkeleton(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        userScrollEnabled = false,
        contentPadding = PaddingValues(start = Spacing.md, top = Spacing.md, end = Spacing.md, bottom = Spacing.md + LocalBottomBarInset.current),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        item { SkeletonBlock(height = 44.dp, shape = CircleShape) }
        item { SkeletonBlock(height = 270.dp) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                SkeletonBlock(Modifier.weight(1f), height = 124.dp)
                SkeletonBlock(Modifier.weight(1f), height = 124.dp)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                SkeletonBlock(Modifier.weight(1f), height = 124.dp)
                SkeletonBlock(Modifier.weight(1f), height = 124.dp)
            }
        }
        item { SkeletonBlock(height = 150.dp) }
    }
}
