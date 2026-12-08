package com.mea.feature_flashcards.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mea.core_data.data.UserManager
import com.mea.feature_flashcards.domain.model.Flashcard
import com.mea.feature_flashcards.domain.usecase.GetFlashcardsUseCase
import com.mea.feature_flashcards.domain.usecase.MarkWordsAsLearnedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class FlashcardAnswer { Know, DontKnow }

data class FlashcardResponse(
    val flashcard: Flashcard,
    val answer: FlashcardAnswer,
)

data class FlashcardsUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val cards: List<Flashcard> = emptyList(),
    val currentIndex: Int = 0,
    val isFlipped: Boolean = false,
    val responses: List<FlashcardResponse> = emptyList(),
    val isSubmitting: Boolean = false,
    val isFinished: Boolean = false,
    /** False when sending the known words to the server failed. */
    val progressSaved: Boolean = true,
) {
    val current: Flashcard? get() = cards.getOrNull(currentIndex)
    val isEmpty: Boolean get() = !isLoading && !hasError && cards.isEmpty()
}

@HiltViewModel
class FlashcardsViewModel @Inject constructor(
    private val getFlashcardsUseCase: GetFlashcardsUseCase,
    private val markWordsAsLearnedUseCase: MarkWordsAsLearnedUseCase,
    private val userManager: UserManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FlashcardsUiState())
    val uiState: StateFlow<FlashcardsUiState> = _uiState.asStateFlow()

    private val userId: String get() = userManager.getUserData()?.userId.orEmpty()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = FlashcardsUiState(isLoading = true)
            try {
                val cards = getFlashcardsUseCase(userId)
                _uiState.value = FlashcardsUiState(isLoading = false, cards = cards)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = FlashcardsUiState(isLoading = false, hasError = true)
            }
        }
    }

    fun flip() {
        _uiState.update { it.copy(isFlipped = !it.isFlipped) }
    }

    fun answer(answer: FlashcardAnswer) {
        val state = _uiState.value
        val card = state.current ?: return
        if (state.isSubmitting || state.isFinished) return

        val responses = state.responses + FlashcardResponse(card, answer)
        val nextIndex = state.currentIndex + 1
        if (nextIndex < state.cards.size) {
            _uiState.update { it.copy(responses = responses, currentIndex = nextIndex, isFlipped = false) }
        } else {
            finish(responses)
        }
    }

    private fun finish(responses: List<FlashcardResponse>) {
        val knownIds = responses.filter { it.answer == FlashcardAnswer.Know }.map { it.flashcard.id }
        viewModelScope.launch {
            _uiState.update {
                it.copy(responses = responses, currentIndex = it.cards.size, isFlipped = false, isSubmitting = true)
            }
            val saved = try {
                if (knownIds.isNotEmpty()) markWordsAsLearnedUseCase(userId, knownIds)
                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                false
            }
            _uiState.update { it.copy(isSubmitting = false, isFinished = true, progressSaved = saved) }
        }
    }
}
