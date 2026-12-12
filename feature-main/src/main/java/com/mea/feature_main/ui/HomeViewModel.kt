package com.mea.feature_main.ui

import androidx.lifecycle.ViewModel
import com.mea.core_data.Analytics
import com.mea.core_data.NoAnalytics
import androidx.lifecycle.viewModelScope
import com.mea.core_data.data.UserManager
import com.mea.core_data.data.model.Word
import com.mea.core_data.settings.DEFAULT_DAILY_GOAL
import com.mea.core_data.settings.SettingsStore
import com.mea.core_data.today
import com.mea.feature_main.domain.model.BadgeStatus
import com.mea.feature_main.domain.model.Quest
import com.mea.feature_main.domain.model.Stats
import com.mea.feature_main.domain.usecase.GetStatsUseCase
import com.mea.feature_main.data.model.UpdateUserActivityResponse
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
    /** Words studied today and the user's goal, for the progress card. */
    val todayStudied: Int = 0,
    val dailyGoal: Int = DEFAULT_DAILY_GOAL,
    /** Known words whose spaced-repetition review is due. */
    val reviewDue: Int = 0,
    /** CEFR level new flashcards are limited to; null means all levels. */
    val flashcardLevel: String? = null,
    /** Word type new flashcards are limited to; null means all types. */
    val flashcardCategory: String? = null,
    val flashcardTopic: String? = null,
    val xp: Int = 0,
    val freezes: Int = 0,
    /** The badge closest to being earned, if any. */
    val nextBadge: BadgeStatus? = null,
    val quests: List<Quest> = emptyList(),
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getStatsUseCase: GetStatsUseCase,
    private val settings: SettingsStore,
    private val userManager: UserManager,
    private val analytics: Analytics = NoAnalytics,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(dailyGoal = settings.dailyGoal.value, flashcardLevel = settings.flashcardLevel.value, flashcardCategory = settings.flashcardCategory.value, flashcardTopic = settings.flashcardTopic.value))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val userId: String get() = userManager.getUserData()?.userId.orEmpty()

    init {
        viewModelScope.launch { settings.dailyGoal.collect { goal -> _uiState.update { it.copy(dailyGoal = goal) } } }
        viewModelScope.launch { settings.flashcardLevel.collect { level -> _uiState.update { it.copy(flashcardLevel = level) } } }
        viewModelScope.launch { settings.flashcardCategory.collect { c -> _uiState.update { it.copy(flashcardCategory = c) } } }
        viewModelScope.launch { settings.flashcardTopic.collect { t -> _uiState.update { it.copy(flashcardTopic = t) } } }
        load()
    }

    fun setFlashcardTopic(topic: String?) = settings.setFlashcardTopic(topic)

    fun setFlashcardCategory(category: String?) = settings.setFlashcardCategory(category)

    fun setFlashcardLevel(level: String?) = settings.setFlashcardLevel(level)

    /** Full (re)load. Shows the loading state. */
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, hasError = false) }
            val stats = loadStats()
            if (stats == null) {
                _uiState.update { it.copy(isLoading = false, hasError = true) }
                return@launch
            }
            analytics.log("home_loaded", mapOf("review_due" to stats.reviewDue, "today" to stats.todayStudied))
            show(stats)
        }
    }

    /** Quiet refresh used when coming back from a session; keeps current content on failure. */
    fun refreshRecommended() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch { loadStats()?.let(::show) }
    }

    private fun show(stats: Stats) {
        _uiState.update {
            it.copy(
                isLoading = false, hasError = false,
                activity = UpdateUserActivityResponse(stats.streak, stats.lastLogin, stats.week),
                recommendedWords = stats.recommended,
                todayStudied = stats.todayStudied, reviewDue = stats.reviewDue,
                xp = stats.xp, freezes = stats.freezes, nextBadge = stats.nextBadge, quests = stats.quests,
            )
        }
    }

    /** The reminder worker and widget cannot call the server, so they read what Home last saw. */
    private fun rememberForReminders(stats: Stats) {
        settings.knownStreak = stats.streak
        settings.knownReviewDue = stats.reviewDue
        settings.knownTodayStudied = stats.todayStudied
        settings.knownDate = Date().today()
        com.mea.core_data.widget.StudyWidgetUpdater.refresh()
    }

    /** Stats only decorate Home (goal ring, review count), so a failure must not break the screen. */
    private suspend fun loadStats(): Stats? = try {
        getStatsUseCase(userId, Date().today())?.also { rememberForReminders(it) }
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }
}
