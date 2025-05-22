package com.mea.feature_flashcards.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.mea.core_data.data.UserManager
import com.mea.core_data.base.BaseViewModel
import com.mea.feature_flashcards.domain.model.Flashcard
import com.mea.feature_flashcards.domain.usecase.GetFlashcardsUseCase
import com.mea.feature_flashcards.domain.usecase.MarkWordsAsLearnedUseCase
import com.yuyakaido.android.cardstackview.Direction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FlashcardsViewModel @Inject constructor(
    private val getFlashcardsUseCase: GetFlashcardsUseCase,
    private val markWordsAsLearnedUseCase: MarkWordsAsLearnedUseCase,
    private val userManager: UserManager,
) : BaseViewModel() {

    private var _flashcardsData = MutableLiveData<FlashcardsScreenData>()
    val flashcardsData: LiveData<FlashcardsScreenData> = _flashcardsData

    private var _currentFlashcardIndex = MutableLiveData<Int>()
    val currentFlashcardIndex: LiveData<Int> = _currentFlashcardIndex

    private var _progress = MutableLiveData<Int>()
    val progress: LiveData<Int> = _progress

    private var _userResponses = MutableLiveData<List<FlashcardResponse>>()
    val userResponses: LiveData<List<FlashcardResponse>> = _userResponses

    private var _navigateToResult = MutableLiveData<Boolean>()
    val navigateToResult: LiveData<Boolean> = _navigateToResult

    private var _isEmptyFlashcards = MutableLiveData<Boolean>()
    val isEmptyFlashcards: LiveData<Boolean> = _isEmptyFlashcards

    private val responses = mutableListOf<FlashcardResponse>()

    init {
        viewModelScope.launch {
            showLoader()
            val flashcards = getFlashcardsUseCase(userManager.getUserData()?.userId ?: "")
            if (flashcards.isEmpty()) {
                _isEmptyFlashcards.value = true
            } else {
                _flashcardsData.value = FlashcardsScreenData(
                    flashCards = flashcards
                )
                _currentFlashcardIndex.value = 0
                _progress.value = 0
            }
            hideLoader()
        }
    }

    fun onCardSwiped(direction: Direction) {
        val currentData = _flashcardsData.value ?: return
        val currentIndex = _currentFlashcardIndex.value ?: 0
        val currentFlashcard = currentData.flashCards.getOrNull(currentIndex) ?: return

        val response = when (direction) {
            Direction.Right -> Response.Know
            Direction.Left -> Response.DontKnow
            else -> return
        }

        val flashCardResponse = FlashcardResponse(
            flashcard = currentFlashcard,
            response = response
        )

        handleResponse(flashCardResponse)
    }

    fun onKnowButtonClicked() {
        val currentData = _flashcardsData.value ?: return
        val currentIndex = _currentFlashcardIndex.value ?: 0
        val currentFlashcard = currentData.flashCards.getOrNull(currentIndex) ?: return
        handleResponse(
            FlashcardResponse(
                flashcard = currentFlashcard,
                response = Response.Know
            )
        )
    }

    fun onDontKnowButtonClicked() {
        val currentData = _flashcardsData.value ?: return
        val currentIndex = _currentFlashcardIndex.value ?: 0
        val currentFlashcard = currentData.flashCards.getOrNull(currentIndex) ?: return
        handleResponse(
            FlashcardResponse(
                flashcard = currentFlashcard,
                response = Response.DontKnow
            )
        )
    }

    private fun handleResponse(flashcardResponse: FlashcardResponse) {
        responses.add(flashcardResponse)
        _userResponses.value = responses.toList()
        
        val currentData = _flashcardsData.value ?: return
        val nextIndex = (_currentFlashcardIndex.value ?: 0) + 1

        // Update progress
        val totalCards = currentData.flashCards.size
        val progressPercentage = ((nextIndex.toFloat() / totalCards) * 100).toInt()
        _progress.value = progressPercentage

        if (nextIndex < currentData.flashCards.size) {
            _currentFlashcardIndex.value = nextIndex
        } else {
            // All cards completed, mark words as learned and navigate to result
            val learnedWordIds = responses
                .filter { it.response == Response.Know }
                .map { it.flashcard.id }

            viewModelScope.launch {
                markWordsAsLearnedUseCase(
                    userId = userManager.getUserData()?.userId ?: "",
                    wordIds = learnedWordIds
                )
                _navigateToResult.value = true
            }
        }
    }

    fun onNavigatedToResult() {
        _navigateToResult.value = false
    }
}

data class FlashcardsScreenData(
    val flashCards: List<Flashcard>
)

data class FlashcardResponse(
    val flashcard: Flashcard,
    val response: Response
)

enum class Response {
    Know,
    DontKnow
}