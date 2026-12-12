package com.mea.core_data.session

import com.mea.core_data.energy.LessonCost
import com.mea.core_data.energy.NoLessonCost
import com.google.gson.reflect.TypeToken
import com.mea.core_data.Analytics
import com.mea.core_data.NoAnalytics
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
import kotlinx.coroutines.CancellationException
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

enum class SessionType(val wire: String) {
    Quiz("quiz"),
    Flashcard("flashcard"),
    Review("review"),
    Match("match"),
    Speed("speed"),
    Spell("spell"),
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
    /** True when the device was offline: the session is stored and will be sent later, so no rewards are known yet. */
    val savedOffline: Boolean = false,
    /** Names the session on the server, for rewards that act on it; empty when it was only saved offline. */
    val sessionId: String = "",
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

    /** Sends sessions that were finished offline. Safe to call at any time; stops quietly while still offline. */
    suspend fun syncPending() {}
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
    private val pending: PendingSessionStore = InMemoryPendingSessionStore(),
    private val analytics: Analytics = NoAnalytics,
    private val lessonCost: LessonCost = NoLessonCost,
) : SessionRepository {

    override suspend fun complete(
        sessionId: String,
        type: SessionType,
        answers: List<SessionAnswer>,
        startedAtMs: Long,
        durationSec: Int,
    ): SessionResult {
        val session = PendingSession(
            sessionId = sessionId,
            type = type.wire,
            localDate = Date().today(),
            startedAt = startedAtMs,
            durationSec = durationSec,
            answers = answers.map { PendingAnswer(it.wordId, it.correct) },
        )
        analytics.log(
            "lesson_complete",
            mapOf("type" to type.wire, "total" to answers.size, "correct" to answers.count { it.correct }, "seconds" to durationSec),
        )
        settings.lessonsFinished += 1
        lessonCost.lessonFinished(type)
        val data = try {
            send(session)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IllegalStateException) {
            // The server answered and refused the session; retrying the same data would not help.
            throw e
        } catch (e: Exception) {
            // No connection: keep the session and send it when the device is back online.
            pending.add(session)
            noteStudied(answers.size, settings.knownStreak)
            return SessionResult(
                streak = settings.knownStreak,
                longestStreak = settings.knownStreak,
                learnedCount = 0,
                newBadges = emptyList(),
                savedOffline = true,
            )
        }
        noteStudied(answers.size, data.streak)
        syncPending()
        return SessionResult(
            sessionId = sessionId,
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

    override suspend fun syncPending() {
        for (session in pending.all()) {
            try {
                settings.knownStreak = send(session).streak
                pending.remove(session.sessionId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalStateException) {
                // Refused by the server. Keep it a while in case it was only busy, then give up.
                if (System.currentTimeMillis() - session.queuedAt > GIVE_UP_AFTER_MS) pending.remove(session.sessionId)
            } catch (e: Exception) {
                return // still offline: try again later
            }
        }
    }

    private suspend fun send(session: PendingSession): SessionDto {
        val response = network.request(
            endpoint = "/api/complete-session",
            method = HttpMethod.POST,
            body = mapOf(
                "userId" to userManager.getUserData()?.userId.orEmpty(),
                "sessionId" to session.sessionId,
                "type" to session.type,
                "localDate" to session.localDate,
                "startedAt" to session.startedAt,
                "durationSec" to session.durationSec,
                "answers" to session.answers.map { mapOf("wordId" to it.wordId, "correct" to it.correct) },
            ),
            responseType = object : TypeToken<SessionApiResponse>() {},
        )
        return response.data?.also { Progress.changed() }
            ?: throw IllegalStateException(response.message.ifBlank { "Session was not recorded" })
    }

    /** Keeps the on-device numbers the reminder and the widget read in step with what was just studied. */
    private fun noteStudied(count: Int, streak: Int) {
        val today = Date().today()
        settings.lastStudyDate = today
        settings.knownStreak = streak
        settings.knownTodayStudied = (if (settings.knownDate == today) settings.knownTodayStudied else 0) + count
        settings.knownDate = today
        com.mea.core_data.widget.StudyWidgetUpdater.refresh()
    }

    private companion object {
        const val GIVE_UP_AFTER_MS = 7L * 24 * 60 * 60 * 1000
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class SessionModule {
    @Binds
    abstract fun bindSessionRepository(impl: RemoteSessionRepository): SessionRepository
}
