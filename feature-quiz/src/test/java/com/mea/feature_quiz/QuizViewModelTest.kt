package com.mea.feature_quiz

import com.mea.core_data.data.UserData
import com.mea.core_data.data.UserManager
import com.mea.core_data.data.model.WordTranslation
import androidx.lifecycle.SavedStateHandle
import com.mea.core_data.session.QuizMode
import com.mea.core_data.session.SessionAnswer
import com.mea.core_data.session.SessionRepository
import com.mea.core_data.session.SessionResult
import com.mea.core_data.session.SessionType
import com.mea.feature_quiz.data.model.Answer
import com.mea.feature_quiz.data.model.Question
import com.mea.feature_quiz.domain.repository.QuizRepository
import com.mea.feature_quiz.domain.usecase.GetQuestionsUseCase
import com.mea.feature_quiz.ui.MODE_ARG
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
) : QuizRepository {
    var lastMode: QuizMode? = null
    override suspend fun getQuestions(userId: String, mode: QuizMode): List<Question>? {
        lastMode = mode
        return questions()
    }
}

private class FakeSessionRepository(
    var result: () -> SessionResult = { SessionResult(streak = 3, longestStreak = 5, learnedCount = 12, newBadges = emptyList()) },
) : SessionRepository {
    class Call(val sessionId: String, val type: SessionType, val answers: List<SessionAnswer>, val startedAtMs: Long, val durationSec: Int)

    val calls = mutableListOf<Call>()

    override suspend fun complete(
        sessionId: String,
        type: SessionType,
        answers: List<SessionAnswer>,
        startedAtMs: Long,
        durationSec: Int,
    ): SessionResult {
        calls += Call(sessionId, type, answers, startedAtMs, durationSec)
        return result()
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

    private var now = 1_000_000L

    private fun viewModel(
        repo: FakeQuizRepository,
        sessions: FakeSessionRepository = FakeSessionRepository(),
        mode: QuizMode = QuizMode.Meaning,
    ): QuizViewModel {
        val users = UserManager().apply { setUserData(UserData("token", "user-1", "Ada", null)) }
        return QuizViewModel(GetQuestionsUseCase(repo), sessions, users, SavedStateHandle(mapOf(MODE_ARG to mode.wire))).also { it.clock = { now }; it.load() } // reload so the session starts on the test clock
    }

    private fun wrongIndex(vm: QuizViewModel) = (vm.uiState.value.current!!.correctIndex + 1) % OPTION_COUNT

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
        val wrong = wrongIndex(vm)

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
    fun `complete quiz scores answers and reports every answered question, skipping none`() {
        val sessions = FakeSessionRepository()
        val vm = viewModel(FakeQuizRepository(questions = { listOf(question("1"), question("2"), question("3")) }), sessions)

        // 1: correct
        vm.selectAnswer(vm.uiState.value.current!!.correctIndex)
        vm.nextQuestion()
        // 2: wrong
        vm.selectAnswer(wrongIndex(vm))
        vm.nextQuestion()
        // 3: skipped (never answered)
        now += 95_000
        vm.completeQuiz()

        val result = vm.uiState.value.result!!
        assertEquals(3, result.totalQuestions)
        assertEquals(1, result.correctAnswers)
        assertTrue(result.progressSaved)
        assertEquals(12, result.session?.learnedCount)
        assertTrue(result.attempts[0].isCorrect)
        assertFalse(result.attempts[1].isCorrect)
        assertTrue(result.attempts[2].isSkipped)
        assertNull(result.attempts[2].userAnswer)

        val call = sessions.calls.single()
        assertEquals(SessionType.Quiz, call.type)
        assertEquals(listOf(SessionAnswer("1", true), SessionAnswer("2", false)), call.answers)
        assertEquals(95, call.durationSec)
    }

    @Test
    fun `a wrong answer is still reported so accuracy and hard words can be tracked`() {
        val sessions = FakeSessionRepository()
        val vm = viewModel(FakeQuizRepository(questions = { listOf(question("1")) }), sessions)
        vm.selectAnswer(wrongIndex(vm))

        vm.completeQuiz()

        assertEquals(listOf(SessionAnswer("1", false)), sessions.calls.single().answers)
        assertEquals(0, vm.uiState.value.result!!.correctAnswers)
    }

    @Test
    fun `nothing is sent when every question was skipped`() {
        val sessions = FakeSessionRepository()
        val vm = viewModel(FakeQuizRepository(questions = { listOf(question("1")) }), sessions)

        vm.completeQuiz()

        assertTrue(sessions.calls.isEmpty())
        assertTrue(vm.uiState.value.result!!.progressSaved)
    }

    @Test
    fun `save failure is reported but result is still shown`() {
        val sessions = FakeSessionRepository(result = { throw RuntimeException("offline") })
        val vm = viewModel(FakeQuizRepository(questions = { listOf(question("1")) }), sessions)
        vm.selectAnswer(vm.uiState.value.current!!.correctIndex)

        vm.completeQuiz()

        val result = vm.uiState.value.result
        assertNotNull(result)
        assertFalse(result!!.progressSaved)
        assertNull(result.session)
        assertEquals(1, result.correctAnswers)
    }

    @Test
    fun `completing twice does not submit twice`() {
        val sessions = FakeSessionRepository()
        val vm = viewModel(FakeQuizRepository(questions = { listOf(question("1")) }), sessions)
        vm.selectAnswer(vm.uiState.value.current!!.correctIndex)

        vm.completeQuiz()
        vm.completeQuiz()

        assertEquals(1, sessions.calls.size)
    }

    @Test
    fun `cloze mode asks the server for cloze questions and offers english words`() {
        val repo = FakeQuizRepository(questions = { listOf(question("1").copy(clozeSentence = "I _____ every day.")) })
        val vm = viewModel(repo, mode = QuizMode.Cloze)

        assertEquals(QuizMode.Cloze, repo.lastMode)
        val q = vm.uiState.value.current!!
        assertEquals("I _____ every day.", q.clozeSentence)
        assertTrue(q.options.all { it.startsWith("a") }) // the Answer.word values, not translations
        assertEquals("a3", q.options[q.correctIndex])
    }

    @Test
    fun `cloze questions without a sentence are dropped and listening keeps translations`() {
        assertNull(question("1").toQuizQuestion(QuizMode.Cloze))
        val listening = question("1").toQuizQuestion(QuizMode.Listening)!!
        assertEquals("dogru", listening.options[listening.correctIndex])
        assertNull(listening.clozeSentence)
    }
}
