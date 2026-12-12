package com.mea.core_ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.res.stringResource
import com.mea.core_data.R as CoreR
import com.mea.core_data.avatar.Accessory
import com.mea.core_data.badges.BadgeCatalog
import com.mea.core_data.session.SessionResult
import com.mea.core_data.session.XpLevel
import com.mea.core_ui.theme.Spacing

/** Streak lengths that get their own full-screen celebration. */
internal val STREAK_MILESTONES = setOf(3, 7, 14, 30, 50, 100, 200, 365)

/** At most this many full-screen moments follow one session; the rest would only tire the user. */
private const val MAX_CELEBRATIONS = 3

/** XP earned by the session with the level bar after it; counts up when it first appears. */
@Composable
fun SessionRewardsCard(result: SessionResult, modifier: Modifier = Modifier) {
    if (result.xpGained <= 0) return
    val level = XpLevel.forXp(result.totalXp)
    val shown = remember(result) { Animatable(0f) }
    LaunchedEffect(result) { shown.animateTo(result.xpGained.toFloat(), tween(900)) }
    LexiconCard(modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    stringResource(CoreR.string.xp_gained, shown.value.toInt()),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    stringResource(CoreR.string.level_label, level.level),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            if (result.questsCompleted.isNotEmpty()) {
                Text(
                    stringResource(CoreR.string.quest_complete, result.questsCompleted.size * 15),
                    style = MaterialTheme.typography.bodyMedium,
                    color = com.mea.core_ui.theme.LexiconTheme.colors.success,
                )
            }
            LexiconProgressBar(level.ratio, Modifier.fillMaxWidth())
            Text(
                stringResource(CoreR.string.level_xp_progress, level.xpIntoLevel, level.xpForNext),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            DoubleXpOffer(result.sessionId, result.xpGained)
        }
    }
}

/** Full-screen celebrations for what [result] unlocked, shown once; renders nothing when there is none. */
@Composable
fun SessionCelebrations(result: SessionResult?) {
    var dismissed by rememberSaveable(result?.totalXp, result?.streak) { mutableStateOf(false) }
    if (result == null || dismissed) return
    val badgeNames = result.newBadges.mapNotNull { BadgeCatalog.find(it.id) }.map { stringResource(it.nameRes) }
    val badgeTitle = if (badgeNames.size > 1) stringResource(CoreR.string.new_badges_list_title, badgeNames.size) else stringResource(CoreR.string.new_badge_title)
    val levelTitle = stringResource(CoreR.string.celebrate_level_up_title)
    val levelDetail = stringResource(CoreR.string.celebrate_level_up_detail, result.level)
    val streakTitle = stringResource(CoreR.string.celebrate_streak_title, result.streak)
    val streakDetail = stringResource(CoreR.string.celebrate_streak_detail)
    val savedTitle = stringResource(CoreR.string.celebrate_freeze_used_title)
    val savedDetail = stringResource(CoreR.string.celebrate_freeze_used_detail)
    val earnedTitle = stringResource(CoreR.string.celebrate_freeze_earned_title)
    val earnedDetail = stringResource(CoreR.string.celebrate_freeze_earned_detail)

    val opened = Accessory.unlockedBetween(result.previousLevel, result.level)
    val outfitTitle = stringResource(CoreR.string.celebrate_outfit_title)
    val outfitNames = opened.map { stringResource(accessoryName(it)) }.joinToString(", ")

    val items = buildList {
        if (badgeNames.isNotEmpty()) add(CelebrationItem(CelebrationKind.Badge, badgeTitle, badgeNames.joinToString(", ")))
        if (result.level > result.previousLevel) add(CelebrationItem(CelebrationKind.Level, levelTitle, levelDetail, big = result.level.toString()))
        if (opened.isNotEmpty()) add(CelebrationItem(CelebrationKind.Outfit, outfitTitle, outfitNames, accessory = opened.last()))
        if (result.streakExtended && result.streak in STREAK_MILESTONES) {
            add(CelebrationItem(CelebrationKind.Streak, streakTitle, streakDetail, big = result.streak.toString()))
        }
        if (result.freezeUsed) add(CelebrationItem(CelebrationKind.Freeze, savedTitle, savedDetail))
        else if (result.freezeEarned) add(CelebrationItem(CelebrationKind.Freeze, earnedTitle, earnedDetail))
    }.take(MAX_CELEBRATIONS)
    if (items.isEmpty()) return
    CelebrationOverlay(items, continueLabel = stringResource(CoreR.string.celebrate_continue), onFinished = { dismissed = true })
}
