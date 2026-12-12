package com.mea.feature_quiz.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mea.core_data.data.UserManager
import com.mea.core_data.data.model.Word
import com.mea.core_data.data.model.primaryTranslation
import com.mea.core_data.session.SessionAnswer
import com.mea.core_data.session.SessionRepository
import com.mea.core_data.session.SessionResult
import com.mea.core_data.session.SessionType
import com.mea.feature_quiz.data.repository.MatchWordsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

const val MATCH_PAIRS = 6

/** One tappable card; [wordId] is shared by the English and Turkish card of the same pair. */
data class MatchTile(val wordId: String, val text: String, val isEnglish: Boolean) {
    val key: String get() = (if (isEnglish) "e_" else "t_") + wordId
}

data class MatchResult(
    val pairs: Int,
    /** Pairs matched without a single wrong tap. */
    val clean: Int,
    val mistakes: Int,
    val seconds: Int,
    val progressSaved: Boolean,
    val session: SessionResult?,
)

data class MatchUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    /** Fewer than [MATCH_PAIRS] usable known words. */
    val notEnoughWords: Boolean = false,
    val english: List<MatchTile> = emptyList(),
    val turkish: List<MatchTile> = emptyList(),
    val selected: MatchTile? = null,
    val matched: Set<String> = emptySet(),
    /** Keys of the two tiles of a wrong guess, shown red for a moment. */
    val wrong: Set<String> = emptySet(),
    /** Right pairs in a row without a wrong tap. */
    val combo: Int = 0,
    val isSubmitting: Boolean = false,
    val result: MatchResult? = null,
) {
    val pairs: Int get() = english.size
}

/** Picks up to [count] words with a Turkish meaning that differs from the word itself, none sharing a meaning, so each pair has one right answer. */
internal fun pickPairs(words: List<Word>, count: Int, random: kotlin.random.Random = kotlin.random.Random.Default): List<Word> {
    val seenMeanings = mutableSetOf<String>()
    return words.shuffled(random)
        .filter { it.primaryTranslation().isNotBlank() && !it.primaryTranslation().trim().equals(it.word.trim(), ignoreCase = true) }
        .filter { seenMeanings.add(it.primaryTranslation().trim().lowercase()) }
        .take(count)
}

@HiltViewModel
class MatchViewModel @Inject constructor(
    private val words: MatchWordsRepository,
    private val sessions: SessionRepository,
    private val userManager: UserManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchUiState())
    val uiState: StateFlow<MatchUiState> = _uiState.asStateFlow()

    private val userId: String get() = userManager.getUserData()?.userId.orEmpty()

    /** Wrong taps per word id; a word with none counts as answered correctly. */
    private val mistakes = mutableMapOf<String, Int>()
    private val sessionId = UUID.randomUUID().toString()
    private var startedAt = 0L
    private var pausedAt: Long? = null
    private var pausedMs = 0L
    internal var clock: () -> Long = { System.currentTimeMillis() }

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = MatchUiState(isLoading = true)
            try {
                val picked = pickPairs(words.knownWords(userId), MATCH_PAIRS)
                mistakes.clear()
                startedAt = clock()
                pausedAt = null
                pausedMs = 0L
                _uiState.value = if (picked.size < MATCH_PAIRS) {
                    MatchUiState(isLoading = false, notEnoughWords = true)
                } else {
                    MatchUiState(
                        isLoading = false,
                        english = picked.map { MatchTile(it.id, it.word, true) }.shuffled(),
                        turkish = picked.map { MatchTile(it.id, it.primaryTranslation().trim(), false) }.shuffled(),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = MatchUiState(isLoading = false, hasError = true)
            }
        }
    }

    /** Time spent paused (the mascot is talking) does not count towards the game's duration. */
    fun setPaused(paused: Boolean) {
        val since = pausedAt
        if (paused) {
            if (since == null) pausedAt = clock()
        } else if (since != null) {
            pausedMs += clock() - since
            pausedAt = null
        }
    }

    fun tap(tile: MatchTile) {
        val state = _uiState.value
        if (state.isSubmitting || state.result != null || tile.wordId in state.matched || state.wrong.isNotEmpty()) return
        val current = state.selected
        when {
            current == null || current.isEnglish == tile.isEnglish ->
                _uiState.update { it.copy(selected = if (current == tile) null else tile) }

            current.wordId == tile.wordId -> {
                val matched = state.matched + tile.wordId
                _uiState.update { it.copy(matched = matched, selected = null, combo = it.combo + 1) }
                if (matched.size == state.pairs) finish()
            }

            else -> {
                // Both words involved are marked as missed.
                mistakes[current.wordId] = (mistakes[current.wordId] ?: 0) + 1
                mistakes[tile.wordId] = (mistakes[tile.wordId] ?: 0) + 1
                _uiState.update { it.copy(wrong = setOf(current.key, tile.key), selected = null, combo = 0) }
                viewModelScope.launch {
                    delay(WRONG_FLASH_MS)
                    _uiState.update { it.copy(wrong = emptySet()) }
                }
            }
        }
    }

    private fun finish() {
        val state = _uiState.value
        val ids = state.english.map { it.wordId }
        val answers = ids.map { SessionAnswer(it, (mistakes[it] ?: 0) == 0) }
        val seconds = ((clock() - startedAt - pausedMs) / 1000).toInt().coerceAtLeast(0)
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val session = try {
                sessions.complete(sessionId, SessionType.Match, answers, startedAt, seconds)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    result = MatchResult(
                        pairs = ids.size,
                        clean = answers.count { a -> a.correct },
                        mistakes = mistakes.values.sum() / 2,
                        seconds = seconds,
                        progressSaved = session != null,
                        session = session,
                    ),
                )
            }
        }
    }

    private companion object {
        const val WRONG_FLASH_MS = 600L
    }
}
