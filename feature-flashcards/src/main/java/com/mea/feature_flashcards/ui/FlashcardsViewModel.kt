package com.mea.feature_flashcards.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.mea.core_data.UserManager
import com.mea.core_data.base.BaseViewModel
import com.mea.feature_flashcards.domain.model.Flashcard
import com.mea.feature_flashcards.domain.usecase.GetFlashcardsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FlashcardsViewModel @Inject constructor(
    private val getFlashcardsUseCase: GetFlashcardsUseCase,
    private val userManager: UserManager,
) : BaseViewModel() {

    private var _flashcardsData = MutableLiveData<FlashcardsScreenData>()
    val flashcardsData: LiveData<FlashcardsScreenData> = _flashcardsData

    init {
        viewModelScope.launch {
            val flashcards = getFlashcardsUseCase(userManager.getUserData()?.userId ?: "")
            _flashcardsData.value = FlashcardsScreenData(
                flashCards = flashcards,
                currentFlashcardIndex = 0
            )
        }
    }

}

data class FlashcardsScreenData(
    val flashCards: List<Flashcard>,
    val currentFlashcardIndex: Int,
)