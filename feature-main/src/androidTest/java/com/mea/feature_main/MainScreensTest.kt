package com.mea.feature_main

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import com.mea.core_data.R as CoreR
import com.mea.core_data.data.UserData
import com.mea.core_data.data.model.Word
import com.mea.core_data.data.model.WordTranslation
import com.mea.core_ui.theme.LexiconTheme
import com.mea.feature_main.data.model.UpdateUserActivityResponse
import com.mea.feature_main.ui.HomeScreen
import com.mea.feature_main.ui.HomeUiState
import com.mea.feature_main.ui.MyWordsScreen
import com.mea.feature_main.ui.MyWordsUiState
import com.mea.feature_main.ui.ProfileScreen
import com.mea.feature_main.ui.ProfileUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

private fun word(en: String, tr: String) = Word(
    id = en, word = en, level = "A1", partOfSpeech = "noun",
    translations = hashMapOf("tr" to listOf(WordTranslation(tr, emptyList()))),
)

private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
private fun str(id: Int, vararg args: Any) = context.getString(id, *args)

class HomeScreenTest {
    @get:Rule val rule = createComposeRule()

    private var learn = 0
    private var quiz = 0
    private var retry = 0

    private fun show(state: HomeUiState) = rule.setContent {
        LexiconTheme { HomeScreen(state, onLearnClick = { learn++ }, onQuizClick = { quiz++ }, onReviewClick = {}, onRetry = { retry++ }) }
    }

    private val streak = UpdateUserActivityResponse(streak = 4, lastLogin = "2026-01-01", weekActivity = List(7) { it < 4 })

    @Test
    fun showsStreakActionsAndRecommendedWords() {
        show(HomeUiState(isLoading = false, activity = streak, recommendedWords = listOf(word("cat", "kedi"))))

        rule.onNodeWithText(str(CoreR.string.streak_title, 4)).assertIsDisplayed()
        rule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(str(CoreR.string.plan_continue)))
        rule.onNodeWithText(str(CoreR.string.plan_continue)).assertIsDisplayed()
        rule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(str(CoreR.string.start_quiz)))
        rule.onNodeWithText(str(CoreR.string.start_quiz)).assertIsDisplayed()
        // The filters, goal and review cards push the suggestions below the fold; the list scrolls.
        rule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("cat"))
        rule.onNodeWithText("cat").assertIsDisplayed()
        rule.onNodeWithText("kedi").assertIsDisplayed()
    }

    @Test
    fun actionCardsInvokeTheirCallbacks() {
        show(HomeUiState(isLoading = false, activity = streak))

        rule.onNodeWithText(str(CoreR.string.plan_continue)).performClick()
        rule.onNodeWithText(str(CoreR.string.start_quiz)).performClick()
        rule.onNodeWithText(str(CoreR.string.quiz_mode_cloze)).performClick()

        assertEquals(1, learn)
        assertEquals(1, quiz)
    }

    @Test
    fun loadingHidesTheContent() {
        show(HomeUiState(isLoading = true))

        rule.onNodeWithText(str(CoreR.string.plan_continue)).assertDoesNotExist()
    }

    @Test
    fun errorOffersRetry() {
        show(HomeUiState(isLoading = false, hasError = true))

        rule.onNodeWithText(str(CoreR.string.error_generic)).assertIsDisplayed()
        rule.onNodeWithText(str(CoreR.string.retry)).performClick()

        assertEquals(1, retry)
    }
}

class ProfileScreenTest {
    @get:Rule val rule = createComposeRule()

    private var myWords = 0
    private var logout = 0

    private fun show(state: ProfileUiState) = rule.setContent {
        LexiconTheme { ProfileScreen(state, onMyWordsClick = { myWords++ }, onBadgesClick = {}, onSettingsClick = {}, onLogoutClick = { logout++ }) }
    }

    private val user = UserData("token", "uid", "Ada Lovelace", null)

    @Test
    fun showsNameAndLearnedCount() {
        show(ProfileUiState(user, learnedWordsCount = 128))

        rule.onNodeWithText("Ada Lovelace").assertIsDisplayed()
        rule.onNodeWithText(str(CoreR.string.learned_words_count, 128)).assertIsDisplayed()
    }

    @Test
    fun hidesCountUntilLoaded() {
        show(ProfileUiState(user, learnedWordsCount = null))

        rule.onNodeWithText(str(CoreR.string.learned_words_count, 0)).assertDoesNotExist()
    }

    @Test
    fun actionsInvokeTheirCallbacks() {
        show(ProfileUiState(user, 1))

        rule.onNodeWithText(str(CoreR.string.my_words)).performClick()
        rule.onNodeWithText(str(CoreR.string.logout)).performScrollTo().performClick()
        // Logging out asks first; the dialog's confirm button carries the same label as the row.
        rule.onAllNodesWithText(str(CoreR.string.logout)).onLast().performClick()

        assertEquals(1, myWords)
        assertEquals(1, logout)
    }
}

class MyWordsScreenTest {
    @get:Rule val rule = createComposeRule()

    private val queries = mutableListOf<String>()
    private var retry = 0
    private var back = 0

    private fun show(state: MyWordsUiState) = rule.setContent {
        LexiconTheme {
            MyWordsScreen(state, onQueryChange = { queries += it }, onRetry = { retry++ }, onBack = { back++ })
        }
    }

    private val words = listOf(word("cat", "kedi"), word("dog", "köpek"))

    @Test
    fun listsTheWords() {
        show(MyWordsUiState(isLoading = false, allWords = words))

        rule.onNodeWithText("cat").assertIsDisplayed()
        rule.onNodeWithText("köpek").assertIsDisplayed()
    }

    @Test
    fun typingInSearchReportsTheQuery() {
        show(MyWordsUiState(isLoading = false, allWords = words))

        rule.onNodeWithText(str(CoreR.string.search_words)).performTextInput("ca")

        assertEquals("ca", queries.last())
    }

    @Test
    fun filteredListHidesNonMatches() {
        show(MyWordsUiState(isLoading = false, allWords = words, query = "cat"))

        // "cat" is also in the search field, so assert on the translations instead.
        rule.onNodeWithText("kedi").assertIsDisplayed()
        rule.onNodeWithText("köpek").assertDoesNotExist()
    }

    @Test
    fun noMatchesShowsSearchMessage() {
        show(MyWordsUiState(isLoading = false, allWords = words, query = "zzz"))
        rule.onNodeWithText(str(CoreR.string.no_search_results)).assertIsDisplayed()
    }

    @Test
    fun emptyListShowsOnboardingMessage() {
        show(MyWordsUiState(isLoading = false))
        rule.onNodeWithText(str(CoreR.string.no_words_yet)).assertIsDisplayed()
    }

    @Test
    fun errorOffersRetryAndBackWorks() {
        show(MyWordsUiState(isLoading = false, hasError = true))

        rule.onNodeWithText(str(CoreR.string.retry)).performClick()
        rule.onNodeWithContentDescription(str(CoreR.string.back)).performClick()

        assertEquals(1, retry)
        assertEquals(1, back)
    }
}
