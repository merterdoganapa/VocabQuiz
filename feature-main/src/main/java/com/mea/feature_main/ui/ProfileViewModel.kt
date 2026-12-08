package com.mea.feature_main.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mea.core_data.data.UserData
import com.mea.core_data.data.UserManager
import com.mea.feature_main.domain.usecase.GetMyWordsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: UserData? = null,
    /** Null until loaded (or if loading failed), so the UI can hide the stat. */
    val learnedWordsCount: Int? = null,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userManager: UserManager,
    private val getMyWordsUseCase: GetMyWordsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState(user = userManager.getUserData()))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun refresh() {
        val userId = userManager.getUserData()?.userId ?: return
        viewModelScope.launch {
            try {
                val count = getMyWordsUseCase(userId)?.size
                _uiState.update { it.copy(learnedWordsCount = count) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }
}
