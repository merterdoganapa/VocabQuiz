package com.mea.feature_quiz

import com.mea.core_data.data.UserData
import com.mea.core_data.data.UserManager
import com.mea.core_data.data.model.WordTranslation
import com.mea.feature_quiz.data.model.Answer
import com.mea.feature_quiz.data.model.Question
import com.mea.feature_quiz.domain.repository.QuizRepository
import com.mea.feature_quiz.domain.usecase.GetQuestionsUseCase
import com.mea.feature_quiz.domain.usecase.MarkWordsAsLearnedUseCase
import com.mea.feature_quiz.ui.OPTION_COUNT
import com.mea.feature_quiz.ui.QuizViewModel
import com.mea.feature_quiz.ui.toQuizQuestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private fun answer(id: String, tr: String) = Answer(
    id = id,
    word = id,
    translation = hashMapOf("tr" to listOf(WordTranslation(tr, emptyList()))),
)

/** Backend-shaped question: 11 answers, [correct] at [correctIndex]. */
private fun question(id: String, correctIndex: Int = 3, count: Int = 11): Question = Question(
    questionId = id,
    questionWord = "word-$id",
    partOfSpeech = "noun",
    level = "A1",
    answers = List(count) { answer("a$it", if (it == correctIndex) "dogru" else "yanlis$it") },
    correctAnswerIndex = correctIndex,
)

private class FakeQuizRepository(
    var questions: () -> List<Question>? = { emptyList() },
    var markResult: () -> List<String>? = { emptyList() },
) : QuizRepository {
    val markedIds = mutableListOf<List<String>>()
    override suspend fun getQuestions(userId: String) = questions()
    override suspend fun markWordsAsLearned(userId: String, wordIds: List<String>): List<String>? {
        markedIds += wordIds
        return markResult()
    }
}

class QuizQuestionMappingTest {
    @Test
    fun `keeps the correct answer and trims to option count`() {
        val result = question("q1").toQuizQuestion()!!

        assertEquals(OPTION_COUNT, result.options.size)
        assertEquals("dogru", result.options[result.correctIndex])
        assertEquals(result.options.size, result.options.distinct().size)
    }

    @Test
    fun `correct answer is visible whatever its position in the backend list`() {
        for (index in 0..10) {
            val result = question("q", correctIndex = index).toQuizQuestion()!!
            assertEquals("dogru", result.options[result.correctIndex])
        }
    }

    @Test
    fun `drops blank and duplicate distractors`() {
        val q = Question(
            "q", "w", "noun", "A1",
            answers = listOf(
                answer("a", "dogru"),
                answer("b", "Dogru"), // same as correct, ignoring case
                answer("c", " "),
                answer("d", "x"),
                answer("e", "x"),
            ),
            correctAnswerIndex = 0,
        )

        val result = q.toQuizQuestion()!!

        assertEquals(listOf("dogru", "x"), result.options.sorted())
    }

    @Test
    fun `returns null when correct index is out of range or no distractor exists`() {
        assertNull(question("q", correctIndex = 3).copy(correctAnswerIndex = 99).toQuizQuestion())
        assertNull(question("q", correctIndex = 0, count = 1).toQuizQuestion())
    }
}

class QuizViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private fun viewModel(repo: FakeQuizRepository): QuizViewModel {
        val users = UserManager().apply { setUserData(UserData("token", "user-1", "Ada", null)) }
        return QuizViewModel(GetQuestionsUseCase(repo), MarkWordsAsLearnedUseCase(repo), users)
    }

    @Test
    fun `loads questions on init`() {
        val vm = viewModel(FakeQuizRepository(questions = { listOf(question("1"), question("2")) }))

        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.hasError)
        assertEquals(2, state.questions.size)
        assertEquals(0, state.currentIndex)
    }

    @Test
    fun `network failure shows error state and retry recovers`() {
        var fail = true
        val vm = viewModel(FakeQuizRepository(questions = {
            if (fail) throw RuntimeException("offline") else listOf(question("1"))
        }))
        assertTrue(vm.uiState.value.hasError)

        fail = false
        vm.load()

        assertFalse(vm.uiState.value.hasError)
        assertEquals(1, vm.uiState.value.questions.size)
    }

    @Test
    fun `null or unusable questions give the empty state`() {
        val vm = viewModel(FakeQuizRepository(questions = { null }))
        assertTrue(vm.uiState.value.isEmpty)
    }

    @Test
    fun `only the first answer per question counts`() {
        val vm = viewModel(FakeQuizRepository(questions = { listOf(question("1")) }))
        val correct = vm.uiState.value.current!!.correctIndex
        val wrong = (correct + 1) % OPTION_COUNT

        vm.selectAnswer(wrong)
        vm.selectAnswer(correct)

        assertEquals(wrong, vm.uiState.value.selectedIndex)
    }

    @Test
    fun `next question advances, clears selection and stops at the last one`() {
        val vm = viewModel(FakeQuizRepository(questions = { listOf(question("1"), question("2")) }))
        vm.selectAnswer(0)

        vm.nextQuestion()
        assertEquals(1, vm.uiState.value.currentIndex)
        assertNull(vm.uiState.value.selectedIndex)
        assertTrue(vm.uiState.value.isLastQuestion)

        vm.nextQuestion()
        assertEquals(1, vm.uiState.value.currentIndex)
    }

    @Test
    fun `complete quiz scores answers, marks only correct words and counts skips`() {
        val repo = FakeQuizRepository(questions = { listOf(question("1"), question("2"), question("3")) })
        val vm = viewModel(repo)

        // 1: correct
        vm.selectAnswer(vm.uiState.value.current!!.correctIndex)
        vm.nextQuestion()
        // 2: wrong
        vm.selectAnswer((vm.uiState.value.current!!.correctIndex + 1) % OPTION_COUNT)
        vm.nextQuestion()
        // 3: skipped (never answered)
        vm.completeQuiz()

        val result = vm.uiState.value.result!!
        assertEquals(3, result.totalQuestions)
        assertEquals(1, result.correctAnswers)
        assertTrue(result.progressSaved)
        assertEquals(listOf(listOf("1")), repo.markedIds)
        assertTrue(result.attempts[0].isCorrect)
        assertFalse(result.attempts[1].isCorrect)
        assertFalse(result.attempts[1].isSkipped)
        assertTrue(result.attempts[2].isSkipped)
        assertNull(result.attempts[2].userAnswer)
    }

    @Test
    fun `nothing is sent when no answer is correct`() {
        val repo = FakeQuizRepository(questions = { listOf(question("1")) })
        val vm = viewModel(repo)

        vm.completeQuiz()

        assertTrue(repo.markedIds.isEmpty())
        assertEquals(0, vm.uiState.value.result!!.correctAnswers)
    }

    @Test
    fun `save failure is reported but result is still shown`() {
        val repo = FakeQuizRepository(
            questions = { listOf(question("1")) },
            markResult = { throw RuntimeException("offline") },
        )
        val vm = viewModel(repo)
        vm.selectAnswer(vm.uiState.value.current!!.correctIndex)

        vm.completeQuiz()

        val result = vm.uiState.value.result
        assertNotNull(result)
        assertFalse(result!!.progressSaved)
        assertEquals(1, result.correctAnswers)
    }

    @Test
    fun `completing twice does not submit twice`() {
        val repo = FakeQuizRepository(questions = { listOf(question("1")) })
        val vm = viewModel(repo)
        vm.selectAnswer(vm.uiState.value.current!!.correctIndex)

        vm.completeQuiz()
        vm.completeQuiz()

        assertEquals(1, repo.markedIds.size)
    }
}
