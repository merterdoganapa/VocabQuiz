package com.mea.feature_main.ui

import com.mea.core_data.base.BaseViewModel
import com.mea.core_data.data.model.Word
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
) : BaseViewModel() {

    private suspend fun getWords(): List<Word>? {
        return null
    }

}