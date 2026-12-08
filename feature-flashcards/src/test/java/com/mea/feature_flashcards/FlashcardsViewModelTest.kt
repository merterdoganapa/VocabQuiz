package com.mea.feature_flashcards

import com.mea.core_data.data.UserData
import com.mea.core_data.data.UserManager
import com.mea.feature_flashcards.domain.model.Flashcard
import com.mea.feature_flashcards.domain.repository.FlashcardsRepository
import com.mea.feature_flashcards.domain.usecase.GetFlashcardsUseCase
import com.mea.feature_flashcards.domain.usecase.MarkWordsAsLearnedUseCase
import com.mea.feature_flashcards.ui.FlashcardAnswer
import com.mea.feature_flashcards.ui.FlashcardsViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private fun card(id: String) = Flashcard(id = id, word = "word-$id", translations = hashMapOf())

private class FakeFlashcardsRepository(
    var cards: () -> List<Flashcard> = { emptyList() },
    var markResult: () -> List<String>? = { emptyList() },
) : FlashcardsRepository {
    val marked = mutableListOf<List<String>>()
    override suspend fun getRandomFlashcards(userId: String) = cards()
    override suspend fun markWordsAsLearned(userId: String, wordIds: List<String>): List<String>? {
        marked += wordIds
        return markResult()
    }
}

class FlashcardsViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private fun viewModel(repo: FakeFlashcardsRepository): FlashcardsViewModel {
        val users = UserManager().apply { setUserData(UserData("token", "user-1", "Ada", null)) }
        return FlashcardsViewModel(GetFlashcardsUseCase(repo), MarkWordsAsLearnedUseCase(repo), users)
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
    fun `finishing marks only known words as learned`() {
        val repo = FakeFlashcardsRepository(cards = { listOf(card("1"), card("2"), card("3")) })
        val vm = viewModel(repo)

        vm.answer(FlashcardAnswer.Know)
        vm.answer(FlashcardAnswer.DontKnow)
        vm.answer(FlashcardAnswer.Know)

        val state = vm.uiState.value
        assertTrue(state.isFinished)
        assertTrue(state.progressSaved)
        assertEquals(3, state.responses.size)
        assertEquals(listOf(listOf("1", "3")), repo.marked)
    }

    @Test
    fun `nothing is sent when no card was known`() {
        val repo = FakeFlashcardsRepository(cards = { listOf(card("1")) })
        val vm = viewModel(repo)

        vm.answer(FlashcardAnswer.DontKnow)

        assertTrue(vm.uiState.value.isFinished)
        assertTrue(repo.marked.isEmpty())
    }

    @Test
    fun `save failure still finishes the session but reports it`() {
        val repo = FakeFlashcardsRepository(
            cards = { listOf(card("1")) },
            markResult = { throw RuntimeException("offline") },
        )
        val vm = viewModel(repo)

        vm.answer(FlashcardAnswer.Know)

        assertTrue(vm.uiState.value.isFinished)
        assertFalse(vm.uiState.value.progressSaved)
    }

    @Test
    fun `answers after the session ended are ignored`() {
        val repo = FakeFlashcardsRepository(cards = { listOf(card("1")) })
        val vm = viewModel(repo)

        vm.answer(FlashcardAnswer.Know)
        vm.answer(FlashcardAnswer.Know)

        assertEquals(1, vm.uiState.value.responses.size)
        assertEquals(1, repo.marked.size)
    }
}
