package com.mea.feature_main

import com.mea.core_data.data.UserManager
import com.mea.core_data.data.UserData
import com.mea.feature_main.data.model.BadgeProgressDto
import com.mea.feature_main.data.model.DailyDto
import com.mea.feature_main.data.model.HardWordDto
import com.mea.feature_main.data.model.StatsResponse
import com.mea.feature_main.data.model.StatsSummaryDto
import com.mea.feature_main.domain.model.Stats
import com.mea.feature_main.domain.model.WeekAccuracy
import com.mea.feature_main.domain.model.toDomain
import com.mea.feature_main.domain.repository.MainFeatureRepository
import com.mea.feature_main.domain.usecase.GetStatsUseCase
import com.mea.feature_main.ui.StatsViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private class StatsRepo(var result: () -> Stats?) : MainFeatureRepository {
    var lastDate: String? = null
    override suspend fun getMyWords(userId: String) = emptyList<com.mea.core_data.data.model.Word>()
    override suspend fun updateUserLoginActivity(userId: String, loginDate: String) = null
    override suspend fun getRecommendedWords(userId: String) = emptyList<com.mea.core_data.data.model.Word>()
    override suspend fun getStats(userId: String, localDate: String): Stats? {
        lastDate = localDate
        return result()
    }
}

class StatsMappingTest {
    @Test
    fun `parses the real server payload, hard word translations are keyed by language`() {
        val json = """{"data":{"summary":{"learnedCount":2},"hardWords":[{"id":"w1","word":"read","level":"A1","partOfSpeech":"verb",
            "translations":{"tr":[{"translation":"okumak","examples":[{"sentence":"x","translation":"-"}]}]},"wrongCount":1}],
            "badges":[{"id":"habit","group":"streak","current":4,"target":30,"earned":false,"earnedAt":null}]}}"""
        val stats = com.google.gson.Gson().fromJson(json, com.mea.feature_main.data.model.StatsApiResponse::class.java).data!!.toDomain()
        assertEquals("okumak", stats.hardWords.single().translation)
        assertEquals(2, stats.learnedCount)
    }

    @Test
    fun `null fields from the wire map to safe defaults`() {
        val stats = StatsResponse(
            summary = null, today = null, levels = null, activeDates = null, daily = null,
            weeklyAccuracy = null, hardWords = null, reviewDue = null, badges = null,
        ).toDomain()
        assertEquals(0, stats.learnedCount)
        assertTrue(stats.isEmpty)
        assertTrue(stats.badges.isEmpty())
    }

    @Test
    fun `maps summary, hard words and badges`() {
        val stats = StatsResponse(
            summary = StatsSummaryDto(12, 3, 100, 4, 9, 7, 2, 600, 130, 1),
            today = null, levels = null, activeDates = listOf("2026-12-01"),
            daily = listOf(DailyDto("2026-12-01", 5, 4, 1), DailyDto(null, 1, 1, 0)),
            weeklyAccuracy = null,
            hardWords = listOf(HardWordDto("w1", "cat", "A1", "noun", mapOf("tr" to listOf(com.mea.core_data.data.model.WordTranslation("kedi", emptyList()))), 3), HardWordDto(null, "x", null, null, null, 1)),
            reviewDue = 6,
            badges = listOf(BadgeProgressDto("first_page", "words", 10, 10, true, 1L), BadgeProgressDto("habit", "streak", 4, 30, false, null)),
        ).toDomain()
        assertEquals(12, stats.learnedCount)
        assertFalse(stats.isEmpty)
        assertEquals(1, stats.daily.size)
        assertEquals("kedi", stats.hardWords.single().translation)
        assertEquals(1, stats.earnedBadges)
        assertEquals(4f / 30f, stats.badges[1].ratio, 0.0001f)
        assertEquals(6, stats.reviewDue)
        assertTrue("2026-12-01" in stats.activeDates)
    }

    @Test
    fun `weekly accuracy ratio is null without answers`() {
        assertNull(WeekAccuracy("2026-11-29", 0, 0).ratio)
        assertEquals(0.75f, WeekAccuracy("2026-11-29", 3, 1).ratio!!, 0.0001f)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModelTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    private val users = UserManager().apply { setUserData(UserData("token", "user-1", "Ada", null)) }

    private fun vm(repo: StatsRepo) = StatsViewModel(GetStatsUseCase(repo), users, FakeSettings())

    @Test
    fun `loads stats and sends the device date`() = runTest {
        val repo = StatsRepo { Stats(learnedCount = 5) }
        val vm = vm(repo)
        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.hasError)
        assertEquals(5, state.stats?.learnedCount)
        assertNotNull(repo.lastDate)
        assertTrue(repo.lastDate!!.matches(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}")))
    }

    @Test
    fun `failure on first load shows error and refresh recovers`() = runTest {
        var fail = true
        val repo = StatsRepo { if (fail) throw RuntimeException("x") else Stats(learnedCount = 2) }
        val vm = vm(repo)
        assertTrue(vm.uiState.value.hasError)
        fail = false
        vm.refresh()
        assertFalse(vm.uiState.value.hasError)
        assertEquals(2, vm.uiState.value.stats?.learnedCount)
    }

    @Test
    fun `failed refresh keeps the stats already shown`() = runTest {
        var fail = false
        val repo = StatsRepo { if (fail) throw RuntimeException("x") else Stats(learnedCount = 2) }
        val vm = vm(repo)
        fail = true
        vm.refresh()
        assertFalse(vm.uiState.value.hasError)
        assertEquals(2, vm.uiState.value.stats?.learnedCount)
    }
}
