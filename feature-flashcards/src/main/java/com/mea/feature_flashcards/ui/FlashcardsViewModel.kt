package com.mea.feature_flashcards.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mea.core_data.data.UserManager
import com.mea.core_data.session.SessionAnswer
import com.mea.core_data.settings.SettingsStore
import com.mea.core_data.session.SessionRepository
import com.mea.core_data.session.SessionResult
import com.mea.core_data.session.SessionType
import com.mea.feature_flashcards.domain.model.Flashcard
import com.mea.feature_flashcards.domain.usecase.GetFlashcardsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

const val REVIEW_ARG = "review"
const val HARD_ARG = "hard"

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
    /** False when sending the session to the server failed. */
    val progressSaved: Boolean = true,
    /** Streak, learned count and new badges as the server reports them; null if saving failed. */
    val session: SessionResult? = null,
    /** Spaced-repetition review rather than new words; changes the empty-state wording. */
    val isReview: Boolean = false,
) {
    val current: Flashcard? get() = cards.getOrNull(currentIndex)
    val isEmpty: Boolean get() = !isLoading && !hasError && cards.isEmpty()
}

@HiltViewModel
class FlashcardsViewModel @Inject constructor(
    private val getFlashcardsUseCase: GetFlashcardsUseCase,
    private val sessions: SessionRepository,
    private val userManager: UserManager,
    private val settings: SettingsStore,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    /** Review mode (spaced repetition) is chosen by the navigation argument. */
    private val review: Boolean = savedStateHandle[REVIEW_ARG] ?: false

    /** Practice of the most-missed words instead of new ones. */
    private val hard: Boolean = savedStateHandle[HARD_ARG] ?: false

    private val _uiState = MutableStateFlow(FlashcardsUiState())
    val uiState: StateFlow<FlashcardsUiState> = _uiState.asStateFlow()

    private val userId: String get() = userManager.getUserData()?.userId.orEmpty()

    /** Stays the same across retries so the server never counts this session twice. */
    private val sessionId = UUID.randomUUID().toString()
    private var startedAt = 0L
    internal var clock: () -> Long = { System.currentTimeMillis() }

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = FlashcardsUiState(isLoading = true, isReview = review)
            try {
                val cards = getFlashcardsUseCase(userId, review, settings.flashcardLevel.value, settings.flashcardCategory.value, hard, settings.flashcardTopic.value)
                startedAt = clock()
                _uiState.value = FlashcardsUiState(isLoading = false, cards = cards, isReview = review)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = FlashcardsUiState(isLoading = false, hasError = true, isReview = review)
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
        val answers = responses.map { SessionAnswer(it.flashcard.id, it.answer == FlashcardAnswer.Know) }
        viewModelScope.launch {
            _uiState.update {
                it.copy(responses = responses, currentIndex = it.cards.size, isFlipped = false, isSubmitting = true)
            }
            val session = try {
                sessions.complete(
                    sessionId = sessionId,
                    type = if (review) SessionType.Review else SessionType.Flashcard,
                    answers = answers,
                    startedAtMs = startedAt,
                    durationSec = ((clock() - startedAt) / 1000).toInt().coerceAtLeast(0),
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            _uiState.update {
                it.copy(isSubmitting = false, isFinished = true, progressSaved = session != null, session = session)
            }
        }
    }
}
