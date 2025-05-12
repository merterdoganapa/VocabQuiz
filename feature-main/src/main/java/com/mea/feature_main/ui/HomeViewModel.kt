package com.mea.feature_main.ui

import androidx.lifecycle.viewModelScope
import com.mea.core_data.UserManager
import com.mea.core_data.base.BaseViewModel
import com.mea.core_data.model.word.Word
import com.mea.core_data.today
import com.mea.feature_main.data.model.UpdateUserActivityResponse
import com.mea.feature_main.domain.usecase.GetWordsUseCase
import com.mea.feature_main.domain.usecase.UpdateUserActivityUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getWordsUseCase: GetWordsUseCase,
    private val updateUserActivityUseCase: UpdateUserActivityUseCase,
    private val userManager: UserManager
) : BaseViewModel() {

    init {
        viewModelScope.launch {
            val userActivity = updateUserActivity()
            println(userActivity)
        }
    }

    private suspend fun getWords(): List<Word>? {
        return getWordsUseCase()
    }

    private suspend fun updateUserActivity() : UpdateUserActivityResponse? {
        return updateUserActivityUseCase.invoke(
            userId = userManager.getUserData()?.userId ?: "",
            loginDate = Date().today()
        )
    }

}