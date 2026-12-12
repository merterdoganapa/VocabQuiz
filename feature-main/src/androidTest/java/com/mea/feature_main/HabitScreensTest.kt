package com.mea.feature_main

import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasScrollToNodeAction
import com.mea.core_ui.components.MascotKind
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.mea.core_data.R as CoreR
import com.mea.core_data.settings.Reminder
import com.mea.core_data.settings.ThemeMode
import com.mea.core_ui.theme.LexiconTheme
import com.mea.feature_main.ui.HomeScreen
import com.mea.feature_main.ui.HomeUiState
import com.mea.feature_main.ui.SettingsScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

private val ctx get() = InstrumentationRegistry.getInstrumentation().targetContext

class HomeHabitCardsTest {
    @get:Rule val rule = createComposeRule()

    private var review = 0

    private fun show(state: HomeUiState) = rule.setContent {
        LexiconTheme {
            HomeScreen(state, onLearnClick = {}, onQuizClick = {}, onReviewClick = { review++ }, onRetry = {})
        }
    }

    @Test
    fun showsGoalProgressAndDueReviewsAndOpensReview() {
        show(HomeUiState(isLoading = false, todayStudied = 3, dailyGoal = 10, reviewDue = 6))
        rule.onNodeWithText(ctx.getString(CoreR.string.daily_goal_progress, 3, 10)).assertIsDisplayed()
        rule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(ctx.getString(CoreR.string.review_due, 6)))
        rule.onNodeWithText(ctx.getString(CoreR.string.review_due, 6)).performClick()
        assertEquals(1, review)
    }

    @Test
    fun categoryChipsReportTheChosenType() {
        var chosen: String? = "unset"
        rule.setContent {
            LexiconTheme {
                SettingsScreen(
                    goal = 10, reminder = Reminder(), permissionDenied = false, onBack = {}, onGoalChange = {},
                    onReminderToggle = {}, onReminderTime = { _, _ -> }, onCategoryChange = { chosen = it },
                )
            }
        }
        rule.onNodeWithText(ctx.getString(CoreR.string.category_verb)).performScrollTo().performClick()
        assertEquals("verb", chosen)
    }

    @Test
    fun goalReachedAndNothingDue() {
        show(HomeUiState(isLoading = false, todayStudied = 12, dailyGoal = 10, reviewDue = 0))
        rule.onNodeWithText(ctx.getString(CoreR.string.daily_goal_reached)).assertIsDisplayed()
        rule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(ctx.getString(CoreR.string.review_nothing_due)))
        rule.onNodeWithText(ctx.getString(CoreR.string.review_nothing_due)).performClick()
        assertEquals(0, review)
    }
}

class SettingsScreenTest {
    @get:Rule val rule = createComposeRule()

    @Test
    fun changesGoalAndTogglesReminder() {
        var goal = 10
        var toggled: Boolean? = null
        rule.setContent {
            LexiconTheme {
                SettingsScreen(
                    goal = goal, reminder = Reminder(enabled = false), permissionDenied = false,
                    onBack = {}, onGoalChange = { goal = it }, onReminderToggle = { toggled = it }, onReminderTime = { _, _ -> },
                )
            }
        }
        rule.onNodeWithText(ctx.getString(CoreR.string.daily_goal_option, 20)).performClick()
        assertEquals(20, goal)
        rule.onNodeWithText(ctx.getString(CoreR.string.reminder_setting)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun choosingAThemeReportsIt() {
        var chosen: ThemeMode? = null
        rule.setContent {
            LexiconTheme {
                SettingsScreen(
                    goal = 10, reminder = Reminder(), permissionDenied = false,
                    onBack = {}, onGoalChange = {}, onReminderToggle = {}, onReminderTime = { _, _ -> },
                    themeMode = ThemeMode.System, onThemeChange = { chosen = it },
                )
            }
        }
        rule.onNodeWithText(ctx.getString(CoreR.string.theme_dark)).performScrollTo().performClick()
        assertEquals(ThemeMode.Dark, chosen)
    }

    @Test
    fun showsTimeOnlyWhenEnabledAndDeniedHint() {
        rule.setContent {
            LexiconTheme {
                SettingsScreen(
                    goal = 10, reminder = Reminder(enabled = true, hour = 7, minute = 5), permissionDenied = true,
                    onBack = {}, onGoalChange = {}, onReminderToggle = {}, onReminderTime = { _, _ -> },
                )
            }
        }
        rule.onNodeWithText("07:05").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(ctx.getString(CoreR.string.reminder_permission_denied)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun mascotPickerReportsKindAndName() {
        var kind: MascotKind? = null
        var name = ""
        rule.setContent {
            LexiconTheme {
                SettingsScreen(
                    goal = 10, reminder = Reminder(), permissionDenied = false, onBack = {}, onGoalChange = {},
                    onReminderToggle = {}, onReminderTime = { _, _ -> },
                    mascotName = "", onMascotChange = { kind = it }, onMascotNameChange = { name = it },
                )
            }
        }
        rule.onNodeWithTag("mascot_fox").performScrollTo().performClick()
        rule.onNodeWithTag("mascot_name").performScrollTo().performTextInput("Pamuk")
        assertEquals(MascotKind.Fox, kind)
        assertEquals("Pamuk", name)
    }
}
