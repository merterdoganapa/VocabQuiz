package com.mea.feature_flashcards

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.mea.core_data.data.model.WordTranslation
import com.mea.core_data.R as CoreR
import com.mea.core_ui.theme.LexiconTheme
import com.mea.feature_flashcards.domain.model.Flashcard
import com.mea.feature_flashcards.ui.FlashcardAnswer
import com.mea.feature_flashcards.ui.FlashcardResponse
import com.mea.feature_flashcards.ui.FlashcardsScreen
import com.mea.feature_flashcards.ui.FlashcardsUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FlashcardsScreenTest {
    @get:Rule val rule = createComposeRule()

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private fun str(id: Int, vararg args: Any) = context.getString(id, *args)

    private fun card(id: String, word: String, tr: String) = Flashcard(
        id = id, word = word, partOfSpeech = "verb", level = "A2",
        translations = hashMapOf("tr" to listOf(WordTranslation(tr, emptyList()))),
    )

    private val cards = listOf(card("1", "gather", "toplamak"), card("2", "brief", "kısa"))

    private class Calls {
        val answers = mutableListOf<FlashcardAnswer>()
        var flips = 0
        var retry = 0
        var exit = 0
    }

    private fun show(state: FlashcardsUiState, calls: Calls = Calls()): Calls {
        rule.setContent {
            LexiconTheme {
                FlashcardsScreen(
                    state = state,
                    onAnswer = { calls.answers += it },
                    onFlip = { calls.flips++ },
                    onRetry = { calls.retry++ },
                    onExit = { calls.exit++ },
                )
            }
        }
        return calls
    }

    private fun loaded(flipped: Boolean = false) =
        FlashcardsUiState(isLoading = false, cards = cards, isFlipped = flipped)

    @Test
    fun showsCurrentWordAndCounter() {
        show(loaded())

        rule.onNodeWithText("gather").assertIsDisplayed()
        rule.onNodeWithText("1 / 2 ${str(CoreR.string.words)}").assertIsDisplayed()
    }

    @Test
    fun flippedCardShowsTheTranslation() {
        show(loaded(flipped = true))

        rule.onNodeWithText("toplamak").assertIsDisplayed()
    }

    @Test
    fun flipButtonReportsFlip() {
        val calls = show(loaded())

        rule.onNodeWithContentDescription(str(CoreR.string.flip_card)).performClick()

        assertEquals(1, calls.flips)
    }

    @Test
    fun iKnowButtonReportsKnow() {
        val calls = show(loaded())

        rule.onNodeWithText(str(CoreR.string.i_know)).performClick()
        rule.waitUntil(5_000) { calls.answers.isNotEmpty() }

        assertEquals(listOf(FlashcardAnswer.Know), calls.answers)
    }

    @Test
    fun iDontKnowButtonReportsDontKnow() {
        val calls = show(loaded())

        rule.onNodeWithText(str(CoreR.string.i_dont_know)).performClick()
        rule.waitUntil(5_000) { calls.answers.isNotEmpty() }

        assertEquals(listOf(FlashcardAnswer.DontKnow), calls.answers)
    }

    @Test
    fun closeConfirmsBeforeExit() {
        val calls = show(loaded())

        rule.onNodeWithContentDescription(str(CoreR.string.exit_session)).performClick()
        rule.onNodeWithText(str(CoreR.string.exit_confirmation)).assertIsDisplayed()
        assertEquals(0, calls.exit)

        rule.onNodeWithText(str(CoreR.string.leave)).performClick()
        assertEquals(1, calls.exit)
    }

    @Test
    fun errorStateOffersRetry() {
        val calls = show(FlashcardsUiState(isLoading = false, hasError = true))

        rule.onNodeWithText(str(CoreR.string.retry)).performClick()

        assertEquals(1, calls.retry)
    }

    @Test
    fun emptyStateOffersBack() {
        val calls = show(FlashcardsUiState(isLoading = false))

        rule.onNodeWithText(str(CoreR.string.no_flashcards_available)).assertIsDisplayed()
        rule.onNodeWithText(str(CoreR.string.back)).performClick()

        assertEquals(1, calls.exit)
    }

    @Test
    fun resultShowsScoreAndSaveWarning() {
        val state = FlashcardsUiState(
            isLoading = false,
            cards = cards,
            currentIndex = 2,
            isFinished = true,
            progressSaved = false,
            responses = listOf(
                FlashcardResponse(cards[0], FlashcardAnswer.Know),
                FlashcardResponse(cards[1], FlashcardAnswer.DontKnow),
            ),
        )
        val calls = show(state)

        rule.onNodeWithText(str(CoreR.string.flashcards_score_text, 1, 2)).assertIsDisplayed()
        rule.onNodeWithText(str(CoreR.string.progress_not_saved)).assertIsDisplayed()
        rule.onNodeWithText(str(CoreR.string.done)).performClick()

        assertEquals(1, calls.exit)
    }
}
