package com.mea.feature_main.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.mea.core_data.data.UserManager
import com.mea.core_data.base.BaseViewModel
import com.mea.core_data.data.model.Word
import com.mea.core_data.today
import com.mea.feature_main.data.model.UpdateUserActivityResponse
import com.mea.feature_main.domain.usecase.GetRecommendedWordsUseCase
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
    private val getRecommendedWordsUseCase: GetRecommendedWordsUseCase,
    private val userManager: UserManager
) : BaseViewModel() {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private var _updateUserActivityResponse = MutableLiveData<UpdateUserActivityResponse?>()
    val updateUserActivityResponse: LiveData<UpdateUserActivityResponse?> =
        _updateUserActivityResponse

    private var _recommendedWordsResponse = MutableLiveData<List<Word>?>()
    val recommendedWordsResponse: LiveData<List<Word>?> = _recommendedWordsResponse

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val userActivity = updateUserActivity()
                _updateUserActivityResponse.value = userActivity
                val recommendedWords = getRecommendedWords()
                _recommendedWordsResponse.value = recommendedWords
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun getWords(): List<Word>? {
        return getWordsUseCase()
    }

    private suspend fun getRecommendedWords(): List<Word>? {
        val userId = userManager.getUserData()?.userId ?: ""
        return getRecommendedWordsUseCase(userId)
    }

    private suspend fun updateUserActivity(): UpdateUserActivityResponse? {
        return updateUserActivityUseCase.invoke(
            userId = userManager.getUserData()?.userId ?: "",
            loginDate = Date().today()
        )
    }

}
