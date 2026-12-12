package com.mea.feature_main.ui

import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import com.mea.core_ui.components.staggeredEntrance
import androidx.compose.foundation.layout.offset
import com.mea.core_ui.components.floatY
import androidx.compose.animation.core.animateFloat
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.TextButton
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
    /** Words due for review; when [reviewFirst] the main action reviews them and new words step back. */
    reviewDue: Int = 0,
    reviewFirst: Boolean = false,
    onReview: () -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.extraLarge
    val base = LexiconTheme.colors.accentLearn
    val reached = goal > 0 && studied >= goal
    val level = XpLevel.forXp(xp)
    val onHero = Color.White
    val drift by androidx.compose.animation.core.rememberInfiniteTransition(label = "heroDrift").animateFloat(
        0f, 1f, androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(14000, easing = androidx.compose.animation.core.LinearEasing)), label = "heroDriftValue",
    )

    Box(Modifier.fillMaxWidth().tactile(shape, base, base.edge(0.4f), borderColor = null)) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Brush.linearGradient(listOf(base, base.edge(0.32f).copy(alpha = 1f))))
                .drawBehind {
                    val a = kotlin.math.sin(drift * 2f * Math.PI.toFloat())
                    val b = kotlin.math.cos(drift * 2f * Math.PI.toFloat())
                    drawCircle(Color.White.copy(alpha = 0.07f), radius = size.width * (0.42f + 0.02f * a), center = Offset(size.width * (0.95f + 0.03f * b), -size.height * 0.05f + size.height * 0.04f * a))
                    drawCircle(Color.White.copy(alpha = 0.05f), radius = size.width * (0.3f + 0.02f * b), center = Offset(size.width * (0.05f + 0.04f * a), size.height * (1.02f - 0.04f * b)))
                    // A few slow motes drifting upward.
                    for (i in 0 until 6) {
                        val t = (drift * (0.6f + i * 0.13f) + i * 0.17f) % 1f
                        drawCircle(Color.White.copy(alpha = 0.18f * (1f - t)), radius = (3f + i % 3 * 2f).dp.toPx(), center = Offset(size.width * (0.12f + i * 0.15f + 0.02f * a), size.height * (1f - t)))
                    }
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
                onClick = if (reviewFirst) onReview else onContinue,
            ) {
                Column(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        stringResource(if (reviewFirst) CoreR.string.plan_review else CoreR.string.plan_continue),
                        style = MaterialTheme.typography.titleMedium,
                        color = base,
                    )
                    Text(
                        if (reviewFirst) stringResource(CoreR.string.review_due_short, reviewDue) else subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (reviewFirst) {
                TextButton(onClick = onContinue, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(stringResource(CoreR.string.plan_new_words), style = MaterialTheme.typography.labelLarge, color = onHero)
                }
            }
        }
    }
}

/** The practice modes, with due reviews first because they are the ones that cannot wait. */
@Composable
internal fun PracticeGrid(
    quizSubtitle: String,
    reviewDue: Int,
    onQuiz: () -> Unit,
    onMatch: () -> Unit,
    onReview: () -> Unit,
    onSpeed: () -> Unit,
    onSpell: () -> Unit,
    /** False while the plan card above already leads with the review. */
    showReview: Boolean = true,
) {
    val colors = LexiconTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(stringResource(CoreR.string.practice_title), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
        if (showReview) ReviewBanner(reviewDue, onReview)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            PracticeTile(stringResource(CoreR.string.start_quiz), quizSubtitle, Icons.Rounded.Quiz, colors.accentQuiz, Color.White, onQuiz, Modifier.weight(1f))
            PracticeTile(stringResource(CoreR.string.match_title), stringResource(CoreR.string.match_sub_short), Icons.Rounded.SwapHoriz, colors.accentMatch, Color.White, onMatch, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            PracticeTile(stringResource(CoreR.string.speed_title), stringResource(CoreR.string.speed_sub), Icons.Rounded.Speed, colors.accentSpeed, Color.White, onSpeed, Modifier.weight(1f))
            PracticeTile(stringResource(CoreR.string.spell_title), stringResource(CoreR.string.spell_sub), Icons.Rounded.SortByAlpha, colors.accentSpell, Color.White, onSpell, Modifier.weight(1f))
        }
    }
}

/** Full width and loud when words are due; a quiet line when there is nothing to do. */
@Composable
private fun ReviewBanner(reviewDue: Int, onReview: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val due = reviewDue > 0
    val container = if (due) LexiconTheme.colors.accentReview else scheme.surfaceVariant
    val content = if (due) Color.White else scheme.onSurfaceVariant
    TactileBox(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        container = container,
        edgeColor = if (due) container.edge(0.35f) else scheme.outlineVariant,
        borderColor = null,
        onClick = onReview,
        enabled = due,
    ) {
        Row(Modifier.fillMaxWidth().padding(Spacing.md), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Box(Modifier.size(44.dp).background(content.copy(alpha = 0.18f), MaterialTheme.shapes.medium), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Replay, null, tint = content, modifier = Modifier.size(26.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(stringResource(CoreR.string.review), style = MaterialTheme.typography.titleMedium, color = content)
                Text(
                    if (due) stringResource(CoreR.string.review_due_short, reviewDue) else stringResource(CoreR.string.review_none_short),
                    style = MaterialTheme.typography.labelMedium,
                    color = content.copy(alpha = 0.9f),
                )
            }
            if (due) Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = content)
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
        modifier.defaultMinSize(minHeight = 116.dp).staggeredEntrance((title.length % 6) + 2, "tile-$title"),
        shape = MaterialTheme.shapes.large,
        container = container,
        edgeColor = if (enabled) container.edge(0.35f) else MaterialTheme.colorScheme.outlineVariant,
        borderColor = null,
        onClick = onClick,
        enabled = enabled,
    ) {
        // A large faded copy of the icon bleeding off the corner gives each tile its own picture.
        Icon(
            icon, null, tint = content.copy(alpha = 0.13f),
            modifier = Modifier.align(Alignment.TopEnd).offset(x = 14.dp, y = (-8).dp).size(92.dp).floatY(amplitude = 4f, periodMs = 3400, phase = title.length % 5 / 5f),
        )
        Column(Modifier.fillMaxWidth().defaultMinSize(minHeight = 112.dp).padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.floatY(amplitude = 2.5f, phase = title.length % 7 / 7f).size(40.dp).background(content.copy(alpha = 0.18f), MaterialTheme.shapes.medium), contentAlignment = Alignment.Center) {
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


/** The bird with a speech bubble that says something fitting for the moment; tapping it makes it cheer. */
@Composable
internal fun MascotGreeting(studied: Int, goal: Int, streak: Int) {
    val tailColor = MaterialTheme.colorScheme.surface
    val reached = goal > 0 && studied >= goal
    val hour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
    val night = hour < 5
    var cheering by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(cheering) {
        if (cheering) { kotlinx.coroutines.delay(1600); cheering = false }
    }
    val mood = when {
        cheering -> com.mea.core_ui.components.MascotMood.Cheer
        night -> com.mea.core_ui.components.MascotMood.Sleepy
        reached -> com.mea.core_ui.components.MascotMood.Cheer
        studied == 0 -> com.mea.core_ui.components.MascotMood.Idle
        else -> com.mea.core_ui.components.MascotMood.Happy
    }
    val message = when {
        night -> androidx.compose.ui.res.stringResource(CoreR.string.mascot_night)
        reached -> androidx.compose.ui.res.stringResource(CoreR.string.mascot_goal)
        streak >= 3 -> androidx.compose.ui.res.stringResource(CoreR.string.mascot_streak, streak)
        studied == 0 -> androidx.compose.ui.res.stringResource(CoreR.string.mascot_start, com.mea.core_ui.components.LocalMascotName.current)
        else -> androidx.compose.ui.res.stringResource(CoreR.string.mascot_left, (goal - studied).coerceAtLeast(1))
    }
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Box(
            Modifier
                // No clip here: the cheering jump reaches above the mascot's own box.
                .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) {
                    haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                    cheering = true
                },
        ) { com.mea.core_ui.components.Mascot(mood, size = 88.dp) }
        // Bubble with a small tail pointing at the bird.
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(width = 10.dp, height = 18.dp)) {
                val tail = androidx.compose.ui.graphics.Path().apply {
                    moveTo(size.width, 0f); lineTo(0f, size.height / 2f); lineTo(size.width, size.height); close()
                }
                drawPath(tail, tailColor)
            }
            val name = com.mea.core_ui.components.LocalMascotName.current
            Column(
                Modifier
                    .weight(1f)
                    .background(tailColor, androidx.compose.foundation.shape.RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Text(name, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                androidx.compose.animation.AnimatedContent(
                    message,
                    transitionSpec = { androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(300)) togetherWith androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(200)) },
                    label = "mascotMessage",
                ) { text ->
                    Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}
