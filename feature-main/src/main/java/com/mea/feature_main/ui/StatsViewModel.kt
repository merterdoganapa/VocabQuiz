package com.mea.feature_main.ui

import com.mea.core_data.settings.DEFAULT_DAILY_GOAL
import com.mea.core_data.settings.SettingsStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mea.core_data.data.UserManager
import com.mea.core_data.today
import com.mea.feature_main.domain.model.Stats
import com.mea.feature_main.domain.usecase.GetStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StatsUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val stats: Stats? = null,
    /** The device's today, used by the calendar and daily chart to align their axes. */
    val today: String = "",
    /** The learner's daily word goal, drawn on the activity chart. */
    val dailyGoal: Int = DEFAULT_DAILY_GOAL,
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val getStatsUseCase: GetStatsUseCase,
    private val userManager: UserManager,
    private val settings: SettingsStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    internal var todayProvider: () -> String = { java.util.Date().today() }

    init {
        refresh()
    }

    /** Reloads without blanking the screen when data is already showing. */
    fun refresh() {
        viewModelScope.launch {
            val today = todayProvider()
            _uiState.update { it.copy(isLoading = it.stats == null, hasError = false, today = today, dailyGoal = settings.dailyGoal.value) }
            try {
                val stats = getStatsUseCase(userManager.getUserData()?.userId.orEmpty(), today)
                _uiState.update { it.copy(isLoading = false, hasError = stats == null && it.stats == null, stats = stats ?: it.stats) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, hasError = it.stats == null) }
            }
        }
    }
}
