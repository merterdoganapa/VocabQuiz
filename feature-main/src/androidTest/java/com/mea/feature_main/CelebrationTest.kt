package com.mea.feature_main

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.mea.core_data.R as CoreR
import com.mea.core_data.session.EarnedBadge
import com.mea.core_data.session.SessionResult
import com.mea.core_ui.components.SessionCelebrations
import com.mea.core_ui.components.SessionRewardsCard
import com.mea.core_ui.theme.LexiconTheme
import org.junit.Rule
import org.junit.Test

private val ctx get() = InstrumentationRegistry.getInstrumentation().targetContext

class CelebrationTest {
    @get:Rule val rule = createComposeRule()

    private val result = SessionResult(
        streak = 7, longestStreak = 7, learnedCount = 12,
        newBadges = listOf(EarnedBadge("full_week")),
        xpGained = 45, totalXp = 160, level = 2, previousLevel = 1, streakExtended = true,
    )

    @Test
    fun celebrationsRunBadgeThenLevelThenStreak() {
        rule.setContent { LexiconTheme { SessionCelebrations(result) } }
        rule.onNodeWithText(ctx.getString(CoreR.string.new_badge_title)).assertIsDisplayed()
        rule.onNodeWithText(ctx.getString(CoreR.string.celebrate_continue)).performClick()
        rule.onNodeWithText(ctx.getString(CoreR.string.celebrate_level_up_title)).assertIsDisplayed()
        rule.onNodeWithText(ctx.getString(CoreR.string.celebrate_continue)).performClick()
        rule.onNodeWithText(ctx.getString(CoreR.string.celebrate_streak_title, 7)).assertIsDisplayed()
        rule.onNodeWithText(ctx.getString(CoreR.string.celebrate_continue)).performClick()
        rule.onAllNodesWithText(ctx.getString(CoreR.string.celebrate_continue)).assertCountEquals(0)
    }

    @Test
    fun nothingShowsWhenNothingWasUnlocked() {
        rule.setContent { LexiconTheme { SessionCelebrations(SessionResult(1, 1, 3, emptyList(), xpGained = 10, totalXp = 10)) } }
        rule.onAllNodesWithText(ctx.getString(CoreR.string.celebrate_continue)).assertCountEquals(0)
    }

    @Test
    fun rewardsCardShowsLevelProgress() {
        rule.setContent { LexiconTheme { SessionRewardsCard(result) } }
        rule.onNodeWithText(ctx.getString(CoreR.string.level_label, 2)).assertIsDisplayed()
        rule.onNodeWithText(ctx.getString(CoreR.string.level_xp_progress, 35, 150)).assertIsDisplayed()
    }
}
