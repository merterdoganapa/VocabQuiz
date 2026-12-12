package com.mea.feature_main

import com.mea.core_data.data.UserData
import com.mea.core_data.data.UserManager
import com.mea.core_data.data.model.Example
import com.mea.core_data.data.model.Word
import com.mea.core_data.data.model.WordTranslation
import com.mea.core_data.data.model.firstExample
import com.mea.core_data.data.model.primaryTranslation
import com.mea.feature_main.domain.repository.MainFeatureRepository
import com.mea.feature_main.domain.usecase.GetMyWordsUseCase
import com.mea.feature_main.ui.HomeViewModel
import com.mea.feature_main.domain.model.Stats
import com.mea.feature_main.domain.usecase.GetStatsUseCase
import com.mea.feature_main.ui.MyWordsViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private fun word(en: String, tr: String, example: String? = null) = Word(
    id = en,
    word = en,
    level = "A1",
    partOfSpeech = "noun",
    translations = hashMapOf(
        "tr" to listOf(
            WordTranslation(tr, if (example == null) emptyList() else listOf(Example(example, "çeviri"))),
        ),
    ),
)

private class FakeMainRepository(
    var myWords: () -> List<Word>? = { emptyList() },
    var stats: () -> Stats? = { Stats() },
) : MainFeatureRepository {
    override suspend fun getMyWords(userId: String) = myWords()
    override suspend fun getStats(userId: String, localDate: String) = stats()
}

private fun users() = UserManager().apply { setUserData(UserData("token", "user-1", "Ada", null)) }

class WordExtensionsTest {
    @Test
    fun `primary translation and example fall back to empty`() {
        val w = word("cat", "kedi", example = "The cat sleeps.")
        assertEquals("kedi", w.primaryTranslation())
        assertEquals("The cat sleeps.", w.firstExample()?.sentence)

        // The server sends one language; whatever it is, it is the one shown.
        val spanish = w.copy(translations = HashMap(w.translations.mapKeys { "es" }))
        assertEquals("kedi", spanish.primaryTranslation())
        assertEquals("", w.copy(translations = HashMap()).primaryTranslation())
        assertNull(word("dog", "köpek").firstExample())
    }
}

class MyWordsViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private fun viewModel(repo: FakeMainRepository) = MyWordsViewModel(GetMyWordsUseCase(repo), users())

    @Test
    fun `loads words and filters by english or turkish text`() {
        val vm = viewModel(FakeMainRepository(myWords = { listOf(word("cat", "kedi"), word("dog", "köpek")) }))
        assertEquals(2, vm.uiState.value.visibleWords.size)

        vm.onQueryChange("CA")
        assertEquals(listOf("cat"), vm.uiState.value.visibleWords.map { it.word })

        vm.onQueryChange("köp")
        assertEquals(listOf("dog"), vm.uiState.value.visibleWords.map { it.word })

        vm.onQueryChange("  ")
        assertEquals(2, vm.uiState.value.visibleWords.size)

        vm.onQueryChange("zzz")
        assertTrue(vm.uiState.value.visibleWords.isEmpty())
    }

    @Test
    fun `failure sets error and retry recovers`() {
        var fail = true
        val vm = viewModel(FakeMainRepository(myWords = {
            if (fail) throw RuntimeException("offline") else listOf(word("cat", "kedi"))
        }))
        assertTrue(vm.uiState.value.hasError)

        fail = false
        vm.load()

        assertFalse(vm.uiState.value.hasError)
        assertEquals(1, vm.uiState.value.allWords.size)
    }
}

class HomeViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val studied = Stats(streak = 3, lastLogin = "2026-01-01", week = List(7) { true })

    private fun viewModel(repo: FakeMainRepository, settings: FakeSettings = FakeSettings()) =
        HomeViewModel(GetStatsUseCase(repo), settings, users())

    @Test
    fun `exposes today progress, goal and due reviews from stats`() {
        val vm = viewModel(FakeMainRepository(stats = { studied.copy(todayStudied = 4, reviewDue = 7) }), FakeSettings(goal = 20))

        assertEquals(4, vm.uiState.value.todayStudied)
        assertEquals(7, vm.uiState.value.reviewDue)
        assertEquals(20, vm.uiState.value.dailyGoal)
    }

    @Test
    fun `changing the goal updates the state`() {
        val settings = FakeSettings()
        val vm = viewModel(FakeMainRepository(), settings)

        settings.setDailyGoal(5)
        assertEquals(5, vm.uiState.value.dailyGoal)
    }

    @Test
    fun `loads streak and recommended words`() {
        val vm = viewModel(FakeMainRepository(stats = { studied.copy(recommended = listOf(word("cat", "kedi"))) }))

        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.hasError)
        assertEquals(3, state.activity?.streak)
        assertEquals(1, state.recommendedWords.size)
    }

    @Test
    fun `failure shows error`() {
        val vm = viewModel(FakeMainRepository(stats = { throw RuntimeException("offline") }))
        assertTrue(vm.uiState.value.hasError)
    }

    @Test
    fun `quiet refresh updates words and keeps content when it fails`() {
        var words = listOf(word("cat", "kedi"))
        var fail = false
        val vm = viewModel(FakeMainRepository(
            stats = { if (fail) throw RuntimeException("offline") else studied.copy(recommended = words) },
        ))

        words = listOf(word("dog", "köpek"), word("cow", "inek"))
        vm.refreshRecommended()
        assertEquals(2, vm.uiState.value.recommendedWords.size)

        fail = true
        vm.refreshRecommended()
        assertEquals(2, vm.uiState.value.recommendedWords.size)
        assertFalse(vm.uiState.value.hasError)
    }
}
