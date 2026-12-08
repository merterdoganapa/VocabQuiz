package com.mea.feature_main.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mea.core_data.data.UserManager
import com.mea.core_data.data.model.Word
import com.mea.core_data.today
import com.mea.feature_main.data.model.UpdateUserActivityResponse
import com.mea.feature_main.domain.usecase.GetRecommendedWordsUseCase
import com.mea.feature_main.domain.usecase.UpdateUserActivityUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val activity: UpdateUserActivityResponse? = null,
    val recommendedWords: List<Word> = emptyList(),
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val updateUserActivityUseCase: UpdateUserActivityUseCase,
    private val getRecommendedWordsUseCase: GetRecommendedWordsUseCase,
    private val userManager: UserManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val userId: String get() = userManager.getUserData()?.userId.orEmpty()

    init {
        load()
    }

    /** Full (re)load: streak first, then recommendations. Shows the loading state. */
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, hasError = false) }
            try {
                val activity = updateUserActivityUseCase(userId = userId, loginDate = Date().today())
                val words = getRecommendedWordsUseCase(userId).orEmpty()
                _uiState.update { it.copy(isLoading = false, activity = activity, recommendedWords = words) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, hasError = true) }
            }
        }
    }

    /** Quiet refresh used when coming back from a session; keeps current content on failure. */
    fun refreshRecommended() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            try {
                val words = getRecommendedWordsUseCase(userId).orEmpty()
                _uiState.update { it.copy(recommendedWords = words) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }
}
