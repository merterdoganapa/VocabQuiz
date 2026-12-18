package com.mea.feature_main.ui

import com.mea.feature_main.domain.repository.MainFeatureRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mea.core_data.data.UserData
import com.mea.core_data.data.UserManager
import com.mea.feature_main.domain.usecase.GetStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.mea.core_data.today
import java.util.Date
import javax.inject.Inject

data class ProfileUiState(
    val user: UserData? = null,
    /** Null until loaded (or if loading failed), so the UI can hide the stat. */
    val learnedWordsCount: Int? = null,
    val deletion: Deletion = Deletion.Idle,
)

enum class Deletion { Idle, Running, Failed, Done }

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userManager: UserManager,
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: android.content.Context,
    private val getStats: GetStatsUseCase,
    private val repository: MainFeatureRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState(user = if (com.mea.feature_main.data.repository.DemoStats.enabled(context)) com.mea.feature_main.data.repository.DemoStats.user() else userManager.getUserData()))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun deleteAccount() {
        if (_uiState.value.deletion == Deletion.Running) return
        _uiState.update { it.copy(deletion = Deletion.Running) }
        viewModelScope.launch {
            val deleted = try {
                repository.deleteAccount()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            }
            _uiState.update { it.copy(deletion = if (deleted) Deletion.Done else Deletion.Failed) }
        }
    }

    fun dismissDeletionError() = _uiState.update { it.copy(deletion = Deletion.Idle) }

    fun refresh() {
        val userId = userManager.getUserData()?.userId ?: return
        viewModelScope.launch {
            try {
                val count = getStats(userId, Date().today())?.learnedCount ?: return@launch
                _uiState.update { it.copy(learnedWordsCount = count) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }
}
