package com.mea.feature_main.ui

import com.mea.core_data.base.BaseViewModel
import com.mea.core_data.model.word.Word
import com.mea.feature_main.domain.usecase.GetWordsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getWordsUseCase: GetWordsUseCase
) : BaseViewModel() {

    private suspend fun getWords(): List<Word>? {
        return getWordsUseCase()
    }

}