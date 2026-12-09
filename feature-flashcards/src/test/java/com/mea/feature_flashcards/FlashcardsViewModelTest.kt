package com.mea.feature_flashcards

import com.mea.core_data.data.UserData
import com.mea.core_data.data.UserManager
import com.mea.core_data.session.SessionAnswer
import com.mea.core_data.session.SessionRepository
import com.mea.core_data.session.SessionResult
import com.mea.core_data.session.SessionType
import com.mea.feature_flashcards.domain.model.Flashcard
import androidx.lifecycle.SavedStateHandle
import com.mea.core_data.settings.SettingsStore
import com.mea.feature_flashcards.domain.repository.FlashcardsRepository
import com.mea.feature_flashcards.ui.HARD_ARG
import com.mea.feature_flashcards.ui.REVIEW_ARG
import com.mea.feature_flashcards.domain.usecase.GetFlashcardsUseCase
import com.mea.feature_flashcards.ui.FlashcardAnswer
import com.mea.feature_flashcards.ui.FlashcardsViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private fun card(id: String) = Flashcard(id = id, word = "word-$id", translations = hashMapOf())

private class FakeFlashcardsRepository(
    var cards: () -> List<Flashcard> = { emptyList() },
    var review: () -> List<Flashcard> = { emptyList() },
) : FlashcardsRepository {
    var hard: () -> List<Flashcard> = { emptyList() }
    var lastLevel: String? = "unset"
    var lastCategory: String? = "unset"
    var lastTopic: String? = "unset"
    override suspend fun getHardFlashcards(userId: String) = hard()
    override suspend fun getRandomFlashcards(userId: String, level: String?, category: String?, topic: String?): List<Flashcard> {
        lastTopic = topic
        lastLevel = level
        lastCategory = category
        return cards()
    }
    override suspend fun getReviewFlashcards(userId: String) = review()
}

private class FakeSettings(level: String? = null, category: String? = null) : SettingsStore {
    override val dailyGoal = kotlinx.coroutines.flow.MutableStateFlow(10)
    override val reminder = kotlinx.coroutines.flow.MutableStateFlow(com.mea.core_data.settings.Reminder())
    override val flashcardLevel = kotlinx.coroutines.flow.MutableStateFlow(level)
    override var lastStudyDate: String? = null
    override fun setDailyGoal(goal: Int) { dailyGoal.value = goal }
    override fun setReminder(reminder: com.mea.core_data.settings.Reminder) { this.reminder.value = reminder }
    override fun setFlashcardLevel(level: String?) { flashcardLevel.value = level }
    override val flashcardCategory = kotlinx.coroutines.flow.MutableStateFlow(category)
    override fun setFlashcardCategory(category: String?) { flashcardCategory.value = category }
    override val themeMode = kotlinx.coroutines.flow.MutableStateFlow(com.mea.core_data.settings.ThemeMode.System)
    override fun setThemeMode(mode: com.mea.core_data.settings.ThemeMode) { themeMode.value = mode }
}

private class FakeSessionRepository(
    var result: () -> SessionResult = { SessionResult(streak = 2, longestStreak = 4, learnedCount = 9, newBadges = emptyList()) },
) : SessionRepository {
    class Call(val sessionId: String, val type: SessionType, val answers: List<SessionAnswer>, val durationSec: Int)

    val calls = mutableListOf<Call>()

    override suspend fun complete(
        sessionId: String,
        type: SessionType,
        answers: List<SessionAnswer>,
        startedAtMs: Long,
        durationSec: Int,
    ): SessionResult {
        calls += Call(sessionId, type, answers, durationSec)
        return result()
    }
}

class FlashcardsViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private var now = 5_000_000L

    private fun viewModel(
        repo: FakeFlashcardsRepository,
        sessions: FakeSessionRepository = FakeSessionRepository(),
        reviewMode: Boolean = false,
        hardMode: Boolean = false,
        settings: SettingsStore = FakeSettings(),
    ): FlashcardsViewModel {
        val users = UserManager().apply { setUserData(UserData("token", "user-1", "Ada", null)) }
        return FlashcardsViewModel(GetFlashcardsUseCase(repo), sessions, users, settings, SavedStateHandle(mapOf(REVIEW_ARG to reviewMode, HARD_ARG to hardMode))).also { it.clock = { now }; it.load() } // reload so the session starts on the test clock
    }

    @Test
    fun `loads cards on init`() {
        val vm = viewModel(FakeFlashcardsRepository(cards = { listOf(card("1"), card("2")) }))

        assertFalse(vm.uiState.value.isLoading)
        assertEquals(2, vm.uiState.value.cards.size)
        assertEquals("1", vm.uiState.value.current?.id)
    }

    @Test
    fun `load failure shows error and empty list shows empty state`() {
        val failing = viewModel(FakeFlashcardsRepository(cards = { throw RuntimeException("offline") }))
        assertTrue(failing.uiState.value.hasError)

        val empty = viewModel(FakeFlashcardsRepository())
        assertTrue(empty.uiState.value.isEmpty)
    }

    @Test
    fun `flip toggles and answering resets the flip`() {
        val vm = viewModel(FakeFlashcardsRepository(cards = { listOf(card("1"), card("2")) }))

        vm.flip()
        assertTrue(vm.uiState.value.isFlipped)
        vm.flip()
        assertFalse(vm.uiState.value.isFlipped)

        vm.flip()
        vm.answer(FlashcardAnswer.Know)
        assertFalse(vm.uiState.value.isFlipped)
        assertEquals(1, vm.uiState.value.currentIndex)
    }

    @Test
    fun `finishing reports every answer, known or not`() {
        val sessions = FakeSessionRepository()
        val vm = viewModel(FakeFlashcardsRepository(cards = { listOf(card("1"), card("2"), card("3")) }), sessions)

        vm.answer(FlashcardAnswer.Know)
        vm.answer(FlashcardAnswer.DontKnow)
        now += 42_000
        vm.answer(FlashcardAnswer.Know)

        val state = vm.uiState.value
        assertTrue(state.isFinished)
        assertTrue(state.progressSaved)
        assertEquals(9, state.session?.learnedCount)
        assertEquals(3, state.responses.size)

        val call = sessions.calls.single()
        assertEquals(SessionType.Flashcard, call.type)
        assertEquals(
            listOf(SessionAnswer("1", true), SessionAnswer("2", false), SessionAnswer("3", true)),
            call.answers,
        )
        assertEquals(42, call.durationSec)
    }

    @Test
    fun `a session where nothing was known is still recorded`() {
        val sessions = FakeSessionRepository()
        val vm = viewModel(FakeFlashcardsRepository(cards = { listOf(card("1")) }), sessions)

        vm.answer(FlashcardAnswer.DontKnow)

        assertTrue(vm.uiState.value.isFinished)
        assertEquals(listOf(SessionAnswer("1", false)), sessions.calls.single().answers)
    }

    @Test
    fun `save failure still finishes the session but reports it`() {
        val sessions = FakeSessionRepository(result = { throw RuntimeException("offline") })
        val vm = viewModel(FakeFlashcardsRepository(cards = { listOf(card("1")) }), sessions)

        vm.answer(FlashcardAnswer.Know)

        assertTrue(vm.uiState.value.isFinished)
        assertFalse(vm.uiState.value.progressSaved)
        assertNull(vm.uiState.value.session)
    }

    @Test
    fun `answers after the session ended are ignored`() {
        val sessions = FakeSessionRepository()
        val vm = viewModel(FakeFlashcardsRepository(cards = { listOf(card("1")) }), sessions)

        vm.answer(FlashcardAnswer.Know)
        vm.answer(FlashcardAnswer.Know)

        assertEquals(1, vm.uiState.value.responses.size)
        assertEquals(1, sessions.calls.size)
    }

    @Test
    fun `review mode loads due words and records a review session`() {
        val sessions = FakeSessionRepository()
        val vm = viewModel(
            FakeFlashcardsRepository(cards = { listOf(card("new")) }, review = { listOf(card("old")) }),
            sessions,
            reviewMode = true,
        )
        assertEquals("old", vm.uiState.value.cards.single().id)
        vm.answer(FlashcardAnswer.Know)
        assertEquals(SessionType.Review, sessions.calls.single().type)
    }

    @Test
    fun `new words are limited to the chosen level`() {
        val repo = FakeFlashcardsRepository(cards = { listOf(card("1")) })
        viewModel(repo, settings = FakeSettings(level = "A2"))
        assertEquals("A2", repo.lastLevel)
    }

    @Test
    fun `category is sent for new words and hard practice loads the missed words`() {
        val repo = FakeFlashcardsRepository(cards = { listOf(card("1")) }).also { it.hard = { listOf(card("missed")) } }
        viewModel(repo, settings = FakeSettings(category = "verb"))
        assertEquals("verb", repo.lastCategory)

        val hardVm = viewModel(repo, hardMode = true)
        assertEquals("missed", hardVm.uiState.value.cards.single().id)
    }
}
