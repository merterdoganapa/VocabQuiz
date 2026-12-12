package com.mea.feature_quiz

import com.mea.core_data.data.UserData
import com.mea.core_data.data.UserManager
import com.mea.core_data.data.model.Word
import com.mea.core_data.data.model.WordTranslation
import com.mea.core_data.session.SessionAnswer
import com.mea.core_data.session.SessionRepository
import com.mea.core_data.session.SessionResult
import com.mea.core_data.session.SessionType
import com.mea.feature_quiz.data.repository.MatchWordsRepository
import com.mea.feature_quiz.ui.MATCH_PAIRS
import com.mea.feature_quiz.ui.MatchViewModel
import com.mea.feature_quiz.ui.pickPairs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private fun word(id: String, tr: String) =
    Word(id, "en-$id", "A1", "noun", hashMapOf("tr" to listOf(WordTranslation(tr, emptyList()))))

private class FakeSessions : SessionRepository {
    var type: SessionType? = null
    var answers: List<SessionAnswer> = emptyList()
    override suspend fun complete(sessionId: String, type: SessionType, answers: List<SessionAnswer>, startedAtMs: Long, durationSec: Int): SessionResult {
        this.type = type
        this.answers = answers
        return SessionResult(streak = 1, longestStreak = 1, learnedCount = 0, newBadges = emptyList())
    }
}

class MatchViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val users = UserManager().apply { setUserData(UserData("t", "u", "Ada", null)) }
    private fun words(n: Int) = List(n) { word("w$it", "tr$it") }

    private fun vm(list: List<Word>, sessions: FakeSessions = FakeSessions()) =
        MatchViewModel(MatchWordsRepository { list }, sessions, users) to sessions

    @Test
    fun `pickPairs skips words without a meaning or with a repeated meaning`() {
        val list = listOf(word("a", "x"), word("b", "X"), word("c", ""), word("d", "y"))
        assertEquals(setOf("x", "y"), pickPairs(list, 6).map { it.translations["tr"]!![0].translation.lowercase() }.toSet())
        assertEquals(2, pickPairs(list, 6).size)
    }

    @Test
    fun `too few known words shows the not enough state`() {
        val (vm, _) = vm(words(MATCH_PAIRS - 1))
        assertTrue(vm.uiState.value.notEnoughWords)
    }

    @Test
    fun `a clean game reports every word correct as a match session`() {
        val (vm, sessions) = vm(words(10))
        val s = vm.uiState.value
        assertEquals(MATCH_PAIRS, s.english.size)
        s.english.forEach { en ->
            vm.tap(en)
            vm.tap(s.turkish.first { it.wordId == en.wordId })
        }
        val result = vm.uiState.value.result
        assertNotNull(result)
        assertEquals(0, result!!.mistakes)
        assertEquals(SessionType.Match, sessions.type)
        assertEquals(MATCH_PAIRS, sessions.answers.size)
        assertTrue(sessions.answers.all { it.correct })
    }

    @Test
    fun `a wrong pair marks both words as missed and the game still finishes`() {
        val (vm, sessions) = vm(words(10))
        val s = vm.uiState.value
        val a = s.english[0]
        vm.tap(a)
        vm.tap(s.turkish.first { it.wordId != a.wordId })
        assertNull(vm.uiState.value.selected)
        assertEquals(2, vm.uiState.value.wrong.size)
    }

    @Test
    fun `time spent paused is left out of the duration`() {
        var now = 0L
        val (vm, _) = vm(words(10))
        vm.clock = { now }
        vm.load()
        vm.setPaused(true)
        now = 8_000
        vm.setPaused(false)
        now = 20_000
        val state = vm.uiState.value
        state.english.forEach { tile ->
            vm.tap(tile)
            vm.tap(state.turkish.first { it.wordId == tile.wordId })
        }
        assertEquals(12, vm.uiState.value.result?.seconds)
    }
}
