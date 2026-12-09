package com.mea.core_data.session

import com.google.gson.reflect.TypeToken
import com.mea.core_data.data.UserManager
import com.mea.core_data.settings.SettingsStore
import com.mea.core_data.today
import com.mea.core_network.HttpMethod
import com.mea.core_network.NetworkRequestable
import com.mea.core_network.Response
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

enum class SessionType(val wire: String) {
    Quiz("quiz"),
    Flashcard("flashcard"),
    Review("review"),
}

/** One answered word: [correct] is "got it right" for quizzes and "I know" for flashcards. */
data class SessionAnswer(val wordId: String, val correct: Boolean)

data class EarnedBadge(val id: String)

/** What the server says after recording a session. */
data class SessionResult(
    val streak: Int,
    val longestStreak: Int,
    val learnedCount: Int,
    val newBadges: List<EarnedBadge>,
    val xpGained: Int = 0,
    val totalXp: Int = 0,
    val level: Int = 1,
    val previousLevel: Int = 1,
    /** True when this session was the first of its day, so the streak moved. */
    val streakExtended: Boolean = false,
    val freezeUsed: Boolean = false,
    val freezeEarned: Boolean = false,
    val freezes: Int = 0,
    /** Ids of daily quests this session finished (each paid bonus XP). */
    val questsCompleted: List<String> = emptyList(),
)

interface SessionRepository {
    /**
     * Sends a finished session. [sessionId] must be the same on every retry of the same session
     * so the server does not count it twice.
     */
    suspend fun complete(
        sessionId: String,
        type: SessionType,
        answers: List<SessionAnswer>,
        startedAtMs: Long,
        durationSec: Int,
    ): SessionResult
}

internal class SessionApiResponse : Response<SessionDto>()

internal data class SessionDto(
    val streak: Int = 0,
    val longestStreak: Int = 0,
    val learnedCount: Int = 0,
    val newBadges: List<BadgeDto>? = null,
    val xpGained: Int = 0,
    val totalXp: Int = 0,
    val level: Int = 1,
    val previousLevel: Int = 1,
    val streakExtended: Boolean = false,
    val freezeUsed: Boolean = false,
    val freezeEarned: Boolean = false,
    val freezes: Int = 0,
    val questsCompleted: List<String>? = null,
)

internal data class BadgeDto(val id: String = "")

@Singleton
internal class RemoteSessionRepository @Inject constructor(
    private val network: NetworkRequestable,
    private val userManager: UserManager,
    private val settings: SettingsStore,
) : SessionRepository {

    override suspend fun complete(
        sessionId: String,
        type: SessionType,
        answers: List<SessionAnswer>,
        startedAtMs: Long,
        durationSec: Int,
    ): SessionResult {
        val response = network.request(
            endpoint = "/api/complete-session",
            method = HttpMethod.POST,
            body = mapOf(
                "userId" to userManager.getUserData()?.userId.orEmpty(),
                "sessionId" to sessionId,
                "type" to type.wire,
                "localDate" to Date().today(),
                "startedAt" to startedAtMs,
                "durationSec" to durationSec,
                "answers" to answers.map { mapOf("wordId" to it.wordId, "correct" to it.correct) },
            ),
            responseType = object : TypeToken<SessionApiResponse>() {},
        )
        val data = response.data ?: throw IllegalStateException(response.message.ifBlank { "Session was not recorded" })
        val today = Date().today()
        settings.lastStudyDate = today
        settings.knownStreak = data.streak
        settings.knownTodayStudied = (if (settings.knownDate == today) settings.knownTodayStudied else 0) + answers.size
        settings.knownDate = today
        com.mea.core_data.widget.StudyWidgetUpdater.refresh()
        return SessionResult(
            streak = data.streak,
            longestStreak = data.longestStreak,
            learnedCount = data.learnedCount,
            newBadges = data.newBadges.orEmpty().filter { it.id.isNotBlank() }.map { EarnedBadge(it.id) },
            xpGained = data.xpGained,
            totalXp = data.totalXp,
            level = data.level.coerceAtLeast(1),
            previousLevel = data.previousLevel.coerceAtLeast(1),
            streakExtended = data.streakExtended,
            freezeUsed = data.freezeUsed,
            freezeEarned = data.freezeEarned,
            freezes = data.freezes,
            questsCompleted = data.questsCompleted.orEmpty(),
        )
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class SessionModule {
    @Binds
    abstract fun bindSessionRepository(impl: RemoteSessionRepository): SessionRepository
}
