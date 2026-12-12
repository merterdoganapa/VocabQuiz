package com.mea.feature_main

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.mea.core_data.R as CoreR
import com.mea.core_ui.theme.LexiconTheme
import com.mea.feature_main.domain.model.BadgeStatus
import com.mea.feature_main.domain.model.HardWord
import com.mea.feature_main.domain.model.Stats
import com.mea.feature_main.ui.BadgesScreen
import com.mea.feature_main.ui.StatsScreen
import com.mea.feature_main.ui.StatsUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

private val ctx get() = InstrumentationRegistry.getInstrumentation().targetContext

class StatsScreenTest {
    @get:Rule val rule = createComposeRule()

    private var retry = 0

    private fun show(state: StatsUiState) = rule.setContent {
        LexiconTheme { StatsScreen(state, onRetry = { retry++ }) }
    }

    @Test
    fun emptyAccountShowsGuidance() {
        show(StatsUiState(isLoading = false, stats = Stats(), today = "2026-12-09"))
        rule.onNodeWithText(ctx.getString(CoreR.string.stats_empty_hint)).assertIsDisplayed()
    }

    @Test
    fun showsSummaryAndHardWords() {
        val stats = Stats(
            learnedCount = 42, sessionsCompleted = 3, streak = 5,
            hardWords = listOf(HardWord("w", "hurdle", "B1", "engel", 4)),
        )
        show(StatsUiState(isLoading = false, stats = stats, today = "2026-12-09"))
        rule.onNodeWithText(ctx.getString(CoreR.string.stats_this_week)).assertIsDisplayed()
        rule.onNodeWithText("42").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun hardWordsCanBePracticed() {
        var practice = 0
        val stats = Stats(learnedCount = 3, hardWords = listOf(HardWord("w", "hurdle", "B1", "engel", 4)))
        rule.setContent {
            LexiconTheme {
                StatsScreen(StatsUiState(isLoading = false, stats = stats, today = "2026-12-09"), onRetry = {}, onPracticeHard = { practice++ })
            }
        }
        rule.onNodeWithText(ctx.getString(CoreR.string.practice_hard_words)).performScrollTo().performClick()
        assertEquals(1, practice)
    }

    @Test
    fun errorOffersRetry() {
        show(StatsUiState(isLoading = false, hasError = true))
        rule.onNodeWithText(ctx.getString(CoreR.string.retry)).performClick()
        assertEquals(1, retry)
    }
}

class BadgesScreenTest {
    @get:Rule val rule = createComposeRule()

    @Test
    fun showsEarnedCountAndLockedProgress() {
        val stats = Stats(
            badges = listOf(
                BadgeStatus("first_page", 10, 10, true),
                BadgeStatus("pocket_dictionary", 64, 100, false),
            ),
        )
        rule.setContent {
            LexiconTheme { BadgesScreen(StatsUiState(isLoading = false, stats = stats), onBack = {}, onRetry = {}) }
        }
        rule.onNodeWithText(ctx.getString(CoreR.string.badge_first_page)).assertIsDisplayed()
        rule.onNodeWithText(ctx.getString(CoreR.string.badges_earned_count, 1, 2)).assertIsDisplayed()
        rule.onNodeWithText("64 / 100").assertIsDisplayed()
    }
}
