package com.mea.feature_quiz.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mea.core_data.data.UserManager
import com.mea.core_data.data.model.primaryTranslation
import com.mea.core_data.session.SessionAnswer
import com.mea.core_data.session.SessionRepository
import com.mea.core_data.session.SessionResult
import com.mea.core_data.session.SessionType
import com.mea.feature_quiz.data.repository.MatchWordsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

const val SPEED_SECONDS = 60
internal const val SPEED_MIN_WORDS = 8

data class SpeedResult(
    val correct: Int,
    val total: Int,
    val bestCombo: Int,
    val progressSaved: Boolean,
    val session: SessionResult?,
)

data class SpeedUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val notEnoughWords: Boolean = false,
    val playing: Boolean = false,
    val secondsLeft: Int = SPEED_SECONDS,
    val word: String = "",
    val shown: String = "",
    val correct: Int = 0,
    val total: Int = 0,
    val combo: Int = 0,
    val bestCombo: Int = 0,
    /** Result of the last answer, shown for a moment; null while waiting for the next one. */
    val feedback: Boolean? = null,
    val isSubmitting: Boolean = false,
    val result: SpeedResult? = null,
)

/** One card of the round: a word and a meaning that is right ([isTrue]) or belongs to another word. */
internal data class SpeedQuestion(val wordId: String, val word: String, val shown: String, val isTrue: Boolean)

@HiltViewModel
class SpeedViewModel @Inject constructor(
    private val words: MatchWordsRepository,
    private val sessions: SessionRepository,
    private val userManager: UserManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SpeedUiState())
    val uiState: StateFlow<SpeedUiState> = _uiState.asStateFlow()

    private val userId: String get() = userManager.getUserData()?.userId.orEmpty()
    private val sessionId = UUID.randomUUID().toString()
    private val answers = mutableListOf<SessionAnswer>()
    private var pool: List<Pair<String, Pair<String, String>>> = emptyList() // id -> (word, meaning)
    private var order: List<Int> = emptyList()
    private var cursor = 0
    private var current: SpeedQuestion? = null
    private var startedAt = 0L
    private var timer: Job? = null

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = SpeedUiState(isLoading = true)
            try {
                val picked = pickPairs(words.knownWords(userId), 60)
                if (picked.size < SPEED_MIN_WORDS) {
                    _uiState.value = SpeedUiState(isLoading = false, notEnoughWords = true)
                    return@launch
                }
                pool = picked.map { it.id to (it.word to it.primaryTranslation().trim()) }
                order = pool.indices.shuffled()
                cursor = 0
                _uiState.value = SpeedUiState(isLoading = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = SpeedUiState(isLoading = false, hasError = true)
            }
        }
    }

    fun start() {
        if (_uiState.value.playing || pool.isEmpty()) return
        startedAt = System.currentTimeMillis()
        nextQuestion()
        _uiState.update { it.copy(playing = true) }
        timer = viewModelScope.launch {
            while (_uiState.value.secondsLeft > 0) {
                delay(1000)
                _uiState.update { it.copy(secondsLeft = it.secondsLeft - 1) }
            }
            finish()
        }
    }

    /** [saysRight]: the player claims the shown meaning belongs to the word. */
    fun answer(saysRight: Boolean) {
        val state = _uiState.value
        val q = current ?: return
        if (!state.playing || state.feedback != null || state.result != null || state.secondsLeft <= 0) return
        val right = saysRight == q.isTrue
        answers += SessionAnswer(q.wordId, right)
        _uiState.update {
            val combo = if (right) it.combo + 1 else 0
            it.copy(
                feedback = right,
                correct = it.correct + if (right) 1 else 0,
                total = it.total + 1,
                combo = combo,
                bestCombo = maxOf(it.bestCombo, combo),
            )
        }
        viewModelScope.launch {
            delay(FEEDBACK_MS)
            if (_uiState.value.result == null) {
                nextQuestion()
                _uiState.update { it.copy(feedback = null) }
            }
        }
    }

    private fun nextQuestion() {
        if (cursor >= order.size) {
            order = pool.indices.shuffled()
            cursor = 0
        }
        val index = order[cursor++]
        val (id, pair) = pool[index]
        val showTrue = kotlin.random.Random.nextBoolean()
        val shown = if (showTrue) {
            pair.second
        } else {
            pool.indices.filter { it != index }.random().let { pool[it].second.second }
        }
        current = SpeedQuestion(id, pair.first, shown, showTrue)
        _uiState.update { it.copy(word = pair.first, shown = shown) }
    }

    private fun finish() {
        timer?.cancel()
        val state = _uiState.value
        if (state.result != null || state.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val session = if (answers.isEmpty()) null else try {
                sessions.complete(sessionId, SessionType.Speed, answers.toList(), startedAt, SPEED_SECONDS)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    result = SpeedResult(it.correct, it.total, it.bestCombo, progressSaved = session != null || answers.isEmpty(), session = session),
                )
            }
        }
    }

    override fun onCleared() {
        timer?.cancel()
    }

    private companion object {
        const val FEEDBACK_MS = 280L
    }
}
