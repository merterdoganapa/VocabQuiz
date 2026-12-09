package com.mea.core_data

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mea.core_data.data.UserData
import com.mea.core_data.data.UserManager
import com.mea.core_data.session.InMemoryPendingSessionStore
import com.mea.core_data.session.RemoteSessionRepository
import com.mea.core_data.session.SessionAnswer
import com.mea.core_data.session.SessionType
import com.mea.core_network.HttpMethod
import com.mea.core_network.NetworkRequestable
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

private class SwitchableNetwork(var online: Boolean) : NetworkRequestable {
    var calls = 0
    val sentIds = mutableListOf<String>()

    @Suppress("UNCHECKED_CAST")
    override suspend fun <T> request(
        endpoint: String,
        method: HttpMethod,
        body: Any?,
        headers: Map<String, String>,
        responseType: TypeToken<T>,
    ): T {
        calls++
        if (!online) throw IOException("no connection")
        sentIds += (body as Map<*, *>)["sessionId"] as String
        val json = """{"status":200,"message":"ok","data":{"streak":3,"longestStreak":3,"learnedCount":5,"xpGained":10}}"""
        return Gson().fromJson(json, responseType.type)
    }
}

private class OfflineSettings : com.mea.core_data.settings.SettingsStore {
    override val dailyGoal = kotlinx.coroutines.flow.MutableStateFlow(10)
    override val reminder = kotlinx.coroutines.flow.MutableStateFlow(com.mea.core_data.settings.Reminder())
    override val flashcardLevel = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    override fun setFlashcardLevel(level: String?) { flashcardLevel.value = level }
    override val flashcardCategory = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    override fun setFlashcardCategory(category: String?) { flashcardCategory.value = category }
    override val themeMode = kotlinx.coroutines.flow.MutableStateFlow(com.mea.core_data.settings.ThemeMode.System)
    override fun setThemeMode(mode: com.mea.core_data.settings.ThemeMode) { themeMode.value = mode }
    override var lastStudyDate: String? = null
    override fun setDailyGoal(goal: Int) { dailyGoal.value = goal }
    override fun setReminder(reminder: com.mea.core_data.settings.Reminder) { this.reminder.value = reminder }
}

class OfflineTest {
    private val users = UserManager().apply { setUserData(UserData("t", "user-1", "Ada", null)) }

    private fun answers() = listOf(SessionAnswer("w1", true), SessionAnswer("w2", false))

    @Test
    fun `a session finished offline is stored and reported as saved offline`() = runBlocking {
        val network = SwitchableNetwork(online = false)
        val store = InMemoryPendingSessionStore()
        val repo = RemoteSessionRepository(network, users, OfflineSettings(), store)

        val result = repo.complete("session-aaaa1", SessionType.Flashcard, answers(), 1L, 30)

        assertTrue(result.savedOffline)
        assertEquals(listOf("session-aaaa1"), store.all().map { it.sessionId })
    }

    @Test
    fun `stored sessions are sent with their original id once the network is back`() = runBlocking {
        val network = SwitchableNetwork(online = false)
        val store = InMemoryPendingSessionStore()
        val repo = RemoteSessionRepository(network, users, OfflineSettings(), store)
        repo.complete("session-aaaa1", SessionType.Quiz, answers(), 1L, 30)
        repo.complete("session-bbbb2", SessionType.Review, answers(), 2L, 20)

        repo.syncPending() // still offline: nothing is lost
        assertEquals(2, store.all().size)

        network.online = true
        repo.syncPending()
        assertTrue(store.all().isEmpty())
        assertEquals(listOf("session-aaaa1", "session-bbbb2"), network.sentIds)
    }

    @Test
    fun `an online session is not stored and also flushes older ones`() = runBlocking {
        val network = SwitchableNetwork(online = false)
        val store = InMemoryPendingSessionStore()
        val repo = RemoteSessionRepository(network, users, OfflineSettings(), store)
        repo.complete("session-aaaa1", SessionType.Quiz, answers(), 1L, 30)

        network.online = true
        val result = repo.complete("session-bbbb2", SessionType.Quiz, answers(), 2L, 30)

        assertFalse(result.savedOffline)
        assertEquals(10, result.xpGained)
        assertTrue(store.all().isEmpty())
        assertEquals(listOf("session-bbbb2", "session-aaaa1"), network.sentIds)
    }

    @Test
    fun `cached lists are served when loading fails and refreshed when it works`() = runBlocking {
        val cache = InMemoryOfflineCache()
        val type = object : TypeToken<List<String>>() {}
        val gson = Gson()

        assertEquals(listOf("a", "b"), cache.cachedList("k", gson, type) { listOf("a", "b") })
        assertEquals(listOf("a", "b"), cache.cachedList("k", gson, type) { throw IOException("offline") })
        assertEquals(listOf("c"), cache.cachedList("k", gson, type) { listOf("c") })
        // An empty answer does not wipe what is stored.
        assertEquals(emptyList<String>(), cache.cachedList("k", gson, type) { emptyList() })
        assertEquals(listOf("c"), cache.cachedList("k", gson, type) { throw IOException("offline") })
    }

    @Test
    fun `without a stored copy the original error is rethrown`() {
        try {
            runBlocking { InMemoryOfflineCache().cachedList("none", Gson(), object : TypeToken<List<String>>() {}) { throw IOException("offline") } }
            fail("expected an IOException")
        } catch (e: IOException) {
            assertEquals("offline", e.message)
        }
    }
}
