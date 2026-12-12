package com.mea.feature_quiz

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.mea.core_data.R as CoreR
import com.mea.core_data.session.QuizMode
import com.mea.core_ui.theme.LexiconTheme
import com.mea.feature_quiz.ui.QuestionAttempt
import com.mea.feature_quiz.ui.QuizQuestion
import com.mea.feature_quiz.ui.QuizResult
import com.mea.feature_quiz.ui.QuizScreen
import com.mea.feature_quiz.ui.QuizUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class QuizScreenTest {
    @get:Rule val rule = createComposeRule()

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private fun str(id: Int, vararg args: Any) = context.getString(id, *args)

    private val questions = listOf(
        QuizQuestion("1", "gather", "verb", "A2", listOf("toplamak", "kırmak", "uçmak", "yazmak"), correctIndex = 0),
        QuizQuestion("2", "brief", "adjective", "B1", listOf("kısa", "uzun", "geniş", "dar"), correctIndex = 0),
    )

    private class Calls {
        val selected = mutableListOf<Int>()
        var next = 0
        var complete = 0
        var retry = 0
        var exit = 0
    }

    private fun show(state: QuizUiState, calls: Calls = Calls()): Calls {
        rule.setContent {
            LexiconTheme {
                QuizScreen(
                    state = state,
                    onSelectAnswer = { calls.selected += it },
                    onNext = { calls.next++ },
                    onComplete = { calls.complete++ },
                    onRetry = { calls.retry++ },
                    onExit = { calls.exit++ },
                )
            }
        }
        return calls
    }

    private fun loaded(index: Int = 0, selected: Int? = null) =
        QuizUiState(isLoading = false, questions = questions, currentIndex = index, selectedIndex = selected)

    @Test
    fun showsWordProgressAndAllFourOptions() {
        show(loaded())

        rule.onNodeWithText("gather").assertIsDisplayed()
        rule.onNodeWithText(str(CoreR.string.question_index_info, "1", "2")).assertIsDisplayed()
        listOf("toplamak", "kırmak", "uçmak", "yazmak").forEach { rule.onNodeWithText(it).assertIsDisplayed() }
    }

    @Test
    fun answerIsOnlyReportedAfterCheckAnswer() {
        val calls = show(loaded())

        rule.onNodeWithText(str(CoreR.string.quiz_check)).assertIsNotEnabled()
        rule.onNodeWithText("uçmak").performClick()
        assertEquals(emptyList<Int>(), calls.selected)

        rule.onNodeWithText(str(CoreR.string.quiz_check)).performClick()
        assertEquals(listOf(2), calls.selected)
    }

    @Test
    fun optionsAreLockedOnceAnswered() {
        show(loaded(selected = 1))

        rule.onNodeWithText("toplamak").assertIsNotEnabled()
        rule.onNodeWithText("kırmak").assertIsNotEnabled()
    }

    @Test
    fun nextButtonOnEarlierQuestionsCompleteOnTheLast() {
        val first = show(loaded(index = 0, selected = 0))
        rule.onNodeWithText(str(CoreR.string.next_question)).performClick()
        assertEquals(1, first.next)
    }

    @Test
    fun lastQuestionOffersCompleteQuiz() {
        val calls = show(loaded(index = 1, selected = 0))

        rule.onNodeWithText(str(CoreR.string.complete_quiz)).performClick()

        assertEquals(1, calls.complete)
        assertEquals(0, calls.next)
    }

    @Test
    fun closeAsksForConfirmationBeforeExiting() {
        val calls = show(loaded())

        rule.onNodeWithContentDescription(str(CoreR.string.exit_session)).performClick()
        rule.onNodeWithText(str(CoreR.string.exit_confirmation)).assertIsDisplayed()
        assertEquals(0, calls.exit)

        rule.onNodeWithText(str(CoreR.string.leave)).performClick()
        assertEquals(1, calls.exit)
    }

    @Test
    fun cancellingTheExitDialogKeepsTheQuiz() {
        val calls = show(loaded())

        rule.onNodeWithContentDescription(str(CoreR.string.exit_session)).performClick()
        rule.onNodeWithText(str(CoreR.string.keep_going)).performClick()

        rule.onNodeWithText("gather").assertIsDisplayed()
        assertEquals(0, calls.exit)
    }

    @Test
    fun errorStateOffersRetry() {
        val calls = show(QuizUiState(isLoading = false, hasError = true))

        rule.onNodeWithText(str(CoreR.string.error_generic)).assertIsDisplayed()
        rule.onNodeWithText(str(CoreR.string.retry)).performClick()

        assertEquals(1, calls.retry)
    }

    @Test
    fun emptyStateOffersBack() {
        val calls = show(QuizUiState(isLoading = false))

        rule.onNodeWithText(str(CoreR.string.no_questions_available)).assertIsDisplayed()
        rule.onNodeWithText(str(CoreR.string.back)).performClick()

        assertEquals(1, calls.exit)
    }

    @Test
    fun resultShowsScoreReviewAndSaveWarning() {
        val result = QuizResult(
            totalQuestions = 3,
            correctAnswers = 1,
            attempts = listOf(
                QuestionAttempt("1", "gather", "toplamak", "toplamak", isCorrect = true, isSkipped = false),
                QuestionAttempt("2", "brief", "uzun", "kısa", isCorrect = false, isSkipped = false),
                QuestionAttempt("3", "cat", null, "kedi", isCorrect = false, isSkipped = true),
            ),
            progressSaved = false,
        )
        val calls = show(loaded().copy(result = result))

        rule.onNodeWithText(str(CoreR.string.quiz_score_text, 1, 3)).assertIsDisplayed()
        rule.onNodeWithText(str(CoreR.string.progress_not_saved)).assertIsDisplayed()
        rule.onNodeWithText("gather").assertIsDisplayed()
        rule.onNodeWithText(str(CoreR.string.done)).performClick()

        assertEquals(1, calls.exit)
    }

    @Test
    fun clozeShowsTheSentenceAndHidesNothingElse() {
        val cloze = QuizQuestion("1", "gather", "verb", "A2", listOf("gather", "break", "fly", "write"), correctIndex = 0, clozeSentence = "We _____ at noon.")
        show(QuizUiState(isLoading = false, questions = listOf(cloze), mode = QuizMode.Cloze))

        rule.onNodeWithText("We _____ at noon.").assertIsDisplayed()
        rule.onNodeWithText(str(CoreR.string.cloze_prompt)).assertIsDisplayed()
        rule.onNodeWithText("break").assertIsDisplayed()
    }

    @Test
    fun listeningHidesTheWordAndOffersAPlayButton() {
        show(QuizUiState(isLoading = false, questions = questions, mode = QuizMode.Listening))

        rule.onNodeWithText("gather").assertDoesNotExist()
        rule.onNodeWithContentDescription(str(CoreR.string.speak_word)).assertIsDisplayed()
        rule.onNodeWithText("toplamak").assertIsDisplayed()
    }
}
