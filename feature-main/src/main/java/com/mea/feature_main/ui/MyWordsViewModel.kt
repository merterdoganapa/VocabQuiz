package com.mea.feature_main.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mea.core_data.data.UserManager
import com.mea.core_data.data.model.Word
import com.mea.core_data.data.model.primaryTranslation
import com.mea.feature_main.domain.usecase.GetMyWordsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MyWordsUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val query: String = "",
    val allWords: List<Word> = emptyList(),
) {
    /** Matches the English word or its Turkish translation. */
    val visibleWords: List<Word>
        get() = if (query.isBlank()) allWords else allWords.filter {
            it.word.contains(query, ignoreCase = true) ||
                it.primaryTranslation().contains(query, ignoreCase = true)
        }
}

@HiltViewModel
class MyWordsViewModel @Inject constructor(
    private val getMyWordsUseCase: GetMyWordsUseCase,
    private val userManager: UserManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyWordsUiState())
    val uiState: StateFlow<MyWordsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, hasError = false) }
            try {
                val words = getMyWordsUseCase(userManager.getUserData()?.userId.orEmpty()).orEmpty()
                _uiState.update { it.copy(isLoading = false, allWords = words) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, hasError = true) }
            }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
    }
}
