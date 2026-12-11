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

const val SPELL_WORDS = 8

/** One letter on the table; [id] tells apart repeated letters. */
data class LetterTile(val id: Int, val ch: Char)

enum class SpellStatus { Typing, Wrong, Correct }

data class SpellResult(
    val total: Int,
    val clean: Int,
    val wrongTries: Int,
    val progressSaved: Boolean,
    val session: SessionResult?,
)

data class SpellUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val notEnoughWords: Boolean = false,
    val index: Int = 0,
    val total: Int = 0,
    val meaning: String = "",
    val length: Int = 0,
    val tray: List<LetterTile> = emptyList(),
    val placed: List<LetterTile> = emptyList(),
    val status: SpellStatus = SpellStatus.Typing,
    val isSubmitting: Boolean = false,
    val result: SpellResult? = null,
)

/** Words that make a good spelling puzzle: one lowercase-able alphabetic token, 3..10 letters, with a meaning. */
internal fun spellable(word: Word): Boolean {
    val w = word.word.trim()
    return w.length in 3..10 && w.all { it.isLetter() } && word.primaryTranslation().isNotBlank()
}

/** The letters of [word] in a random order that differs from the word itself when possible. */
internal fun scramble(word: String, random: kotlin.random.Random = kotlin.random.Random.Default): List<LetterTile> {
    val tiles = word.mapIndexed { i, c -> LetterTile(i, c) }
    if (tiles.map { it.ch }.toSet().size == 1) return tiles
    var out = tiles.shuffled(random)
    var tries = 0
    while (out.joinToString("") { it.ch.toString() } == word && tries++ < 10) out = tiles.shuffled(random)
    return out
}

@HiltViewModel
class SpellViewModel @Inject constructor(
    private val words: MatchWordsRepository,
    private val sessions: SessionRepository,
    private val userManager: UserManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SpellUiState())
    val uiState: StateFlow<SpellUiState> = _uiState.asStateFlow()

    private val userId: String get() = userManager.getUserData()?.userId.orEmpty()
    private val sessionId = UUID.randomUUID().toString()
    private var round: List<Word> = emptyList()
    private var all: List<LetterTile> = emptyList()
    private val wrongTries = mutableMapOf<String, Int>()
    private val helped = mutableSetOf<String>()
    private var startedAt = 0L

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = SpellUiState(isLoading = true)
            try {
                val picked = words.knownWords(userId).filter(::spellable).shuffled().take(SPELL_WORDS)
                if (picked.size < SPELL_WORDS) {
                    _uiState.value = SpellUiState(isLoading = false, notEnoughWords = true)
                    return@launch
                }
                round = picked
                wrongTries.clear()
                helped.clear()
                startedAt = System.currentTimeMillis()
                show(0)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = SpellUiState(isLoading = false, hasError = true)
            }
        }
    }

    private fun show(index: Int) {
        val w = round[index]
        all = scramble(w.word.trim().lowercase())
        _uiState.value = SpellUiState(
            isLoading = false,
            index = index,
            total = round.size,
            meaning = w.primaryTranslation().trim(),
            length = all.size,
            tray = all,
        )
    }

    fun tapTray(tile: LetterTile) {
        val s = _uiState.value
        if (s.status != SpellStatus.Typing || s.result != null || s.placed.size >= s.length || tile !in s.tray) return
        val placed = s.placed + tile
        _uiState.update { it.copy(tray = it.tray - tile, placed = placed) }
        if (placed.size == s.length) check(placed)
    }

    fun tapPlaced(tile: LetterTile) {
        val s = _uiState.value
        if (s.status != SpellStatus.Typing || tile !in s.placed) return
        _uiState.update { it.copy(placed = it.placed - tile, tray = it.tray + tile) }
    }

    /** Places the next right letter; the word then no longer counts as spelled without help. */
    fun hint() {
        val s = _uiState.value
        val target = round.getOrNull(s.index)?.word?.trim()?.lowercase() ?: return
        if (s.status != SpellStatus.Typing || s.result != null) return
        helped += round[s.index].id
        // Keep the correct prefix typed so far, drop the rest back on the tray, then add one right letter.
        var prefix = 0
        while (prefix < s.placed.size && s.placed[prefix].ch == target[prefix]) prefix++
        val keep = s.placed.take(prefix)
        val pool = (all - keep.toSet()).toMutableList()
        if (keep.size >= target.length) return
        val next = pool.first { it.ch == target[keep.size] }
        pool.remove(next)
        val placed = keep + next
        _uiState.update { it.copy(placed = placed, tray = pool) }
        if (placed.size == s.length) check(placed)
    }

    private fun check(placed: List<LetterTile>) {
        val s = _uiState.value
        val word = round[s.index]
        val guess = placed.joinToString("") { it.ch.toString() }
        if (guess == word.word.trim().lowercase()) {
            _uiState.update { it.copy(status = SpellStatus.Correct) }
            viewModelScope.launch {
                delay(CORRECT_MS)
                if (s.index + 1 < round.size) show(s.index + 1) else finish()
            }
        } else {
            wrongTries[word.id] = (wrongTries[word.id] ?: 0) + 1
            _uiState.update { it.copy(status = SpellStatus.Wrong) }
            viewModelScope.launch {
                delay(WRONG_MS)
                _uiState.update { it.copy(status = SpellStatus.Typing, placed = emptyList(), tray = all) }
            }
        }
    }

    private fun finish() {
        val answers = round.map { SessionAnswer(it.id, (wrongTries[it.id] ?: 0) == 0 && it.id !in helped) }
        val seconds = ((System.currentTimeMillis() - startedAt) / 1000).toInt().coerceAtLeast(0)
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val session = try {
                sessions.complete(sessionId, SessionType.Spell, answers, startedAt, seconds)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    result = SpellResult(round.size, answers.count { a -> a.correct }, wrongTries.values.sum(), session != null, session),
                )
            }
        }
    }

    private companion object {
        const val CORRECT_MS = 650L
        const val WRONG_MS = 650L
    }
}
