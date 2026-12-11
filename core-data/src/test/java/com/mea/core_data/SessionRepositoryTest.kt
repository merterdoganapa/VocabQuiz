package com.mea.core_data

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mea.core_data.data.UserData
import com.mea.core_data.data.UserManager
import com.mea.core_data.session.RemoteSessionRepository
import com.mea.core_data.session.SessionAnswer
import com.mea.core_data.session.SessionApiResponse
import com.mea.core_data.session.SessionType
import com.mea.core_network.HttpMethod
import com.mea.core_network.NetworkRequestable
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

private class FakeNetwork(private val json: String) : NetworkRequestable {
    var endpoint: String? = null
    var method: HttpMethod? = null
    var body: Map<*, *>? = null

    @Suppress("UNCHECKED_CAST")
    override suspend fun <T> request(
        endpoint: String,
        method: HttpMethod,
        body: Any?,
        headers: Map<String, String>,
        responseType: TypeToken<T>,
    ): T {
        this.endpoint = endpoint
        this.method = method
        this.body = body as? Map<*, *>
        return Gson().fromJson(json, responseType.type)
    }
}

private class FakeSettings : com.mea.core_data.settings.SettingsStore {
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

class SessionRepositoryTest {
    private val settings = FakeSettings()
    private val users = UserManager().apply { setUserData(UserData("t", "user-1", "Ada", null)) }

    private fun repo(json: String) = FakeNetwork(json).let { it to RemoteSessionRepository(it, users, settings) }

    @Test
    fun `posts the session to the recording endpoint and maps the server answer`() = runBlocking {
        val (network, repo) = repo(
            """{"status":200,"message":"ok","data":{"sessionId":"s","correct":1,"total":2,"streak":4,
               "longestStreak":9,"learnedCount":30,"newBadges":[{"id":"first_page"},{"id":""}],"duplicate":false}}""",
        )

        val result = repo.complete(
            sessionId = "session-12345",
            type = SessionType.Quiz,
            answers = listOf(SessionAnswer("w1", true), SessionAnswer("w2", false)),
            startedAtMs = 111L,
            durationSec = 75,
        )

        assertEquals("/api/complete-session", network.endpoint)
        assertEquals(HttpMethod.POST, network.method)
        val body = network.body!!
        assertEquals("session-12345", body["sessionId"])
        assertEquals("quiz", body["type"])
        assertEquals("user-1", body["userId"])
        assertEquals(75, body["durationSec"])
        assertEquals(
            listOf(mapOf("wordId" to "w1", "correct" to true), mapOf("wordId" to "w2", "correct" to false)),
            body["answers"],
        )
        assertTrue((body["localDate"] as String).matches(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}")))

        assertEquals(4, result.streak)
        assertEquals(9, result.longestStreak)
        assertEquals(30, result.learnedCount)
        assertEquals(listOf("first_page"), result.newBadges.map { it.id }) // blank ids are dropped
        assertEquals(body["localDate"], settings.lastStudyDate)
    }

    @Test
    fun `a response without data is an error so the caller can show the unsaved warning`() {
        val (_, repo) = repo("""{"status":400,"message":"answers must contain 1-100 items"}""")

        try {
            runBlocking { repo.complete("session-12345", SessionType.Flashcard, emptyList(), 0L, 0) }
            fail("expected an exception")
        } catch (e: IllegalStateException) {
            assertEquals("answers must contain 1-100 items", e.message)
        }
    }

    @Test
    fun `session types use the wire names the backend expects`() {
        assertEquals(listOf("quiz", "flashcard", "review", "match", "speed", "spell"), SessionType.values().map { it.wire })
    }
}
