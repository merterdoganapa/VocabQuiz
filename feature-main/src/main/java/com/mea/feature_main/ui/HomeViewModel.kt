package com.mea.feature_main.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mea.core_model.model.word.Word
import com.mea.feature_main.domain.usecase.GetWordsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getWordsUseCase: GetWordsUseCase
) : ViewModel() {

    init {
        viewModelScope.launch {
            val xd = getWords()
            println(xd)
        }
    }

    private suspend fun getWords(): List<com.mea.core_model.model.word.Word>? {
        return getWordsUseCase()
    }

}