package com.mea.feature_main

import com.mea.core_data.session.Progress
import com.mea.feature_main.data.repository.StatsCache
import com.mea.feature_main.domain.model.Stats
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class StatsCacheTest {
    private var now = 0L
    private var calls = 0
    private val cache = StatsCache({ "tr" }, { now })

    private suspend fun ask(user: String = "u", day: String = "2026-12-12") = cache.get(user, day) { calls++; Stats() }

    @Test
    fun `asks again only when the answer may have changed`() = runTest {
        ask()
        ask()
        assertEquals(1, calls)

        Progress.changed()
        ask()
        assertEquals(2, calls)

        now += 6 * 60 * 1000
        ask()
        ask(day = "2026-12-13")
        ask(user = "other", day = "2026-12-13")
        assertEquals(5, calls)
    }

    @Test
    fun `a failed request is not kept`() = runTest {
        cache.get("u", "d") { calls++; null }
        cache.get("u", "d") { calls++; null }
        assertEquals(2, calls)
    }
}
