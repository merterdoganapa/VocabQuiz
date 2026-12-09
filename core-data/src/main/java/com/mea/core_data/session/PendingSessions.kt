package com.mea.core_data.session

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

data class PendingAnswer(val wordId: String, val correct: Boolean)

/** A finished session that could not reach the server yet; resent later with the same [sessionId]. */
data class PendingSession(
    val sessionId: String,
    val type: String,
    val localDate: String,
    val startedAt: Long,
    val durationSec: Int,
    val answers: List<PendingAnswer>,
    val queuedAt: Long = System.currentTimeMillis(),
)

/** Sessions finished while offline, kept on the device until they can be sent. */
interface PendingSessionStore {
    fun all(): List<PendingSession>
    fun add(session: PendingSession)
    fun remove(sessionId: String)
}

class InMemoryPendingSessionStore : PendingSessionStore {
    private val items = mutableListOf<PendingSession>()
    override fun all(): List<PendingSession> = items.toList()
    override fun add(session: PendingSession) {
        items.removeAll { it.sessionId == session.sessionId }
        items += session
    }
    override fun remove(sessionId: String) {
        items.removeAll { it.sessionId == sessionId }
    }
}

@Singleton
class SharedPrefsPendingSessionStore(
    private val prefs: SharedPreferences,
    private val gson: Gson,
) : PendingSessionStore {

    @Inject
    constructor(@ApplicationContext context: Context) :
        this(context.getSharedPreferences("pending_sessions", Context.MODE_PRIVATE), Gson())

    private val type = object : TypeToken<List<PendingSession>>() {}.type

    @Synchronized
    override fun all(): List<PendingSession> =
        runCatching { gson.fromJson<List<PendingSession>>(prefs.getString(KEY, null), type) }.getOrNull().orEmpty()

    @Synchronized
    override fun add(session: PendingSession) {
        val next = (all().filter { it.sessionId != session.sessionId } + session).takeLast(MAX_PENDING)
        prefs.edit().putString(KEY, gson.toJson(next)).apply()
    }

    @Synchronized
    override fun remove(sessionId: String) {
        prefs.edit().putString(KEY, gson.toJson(all().filter { it.sessionId != sessionId })).apply()
    }

    private companion object {
        const val KEY = "queue"
        const val MAX_PENDING = 50
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class PendingSessionModule {
    @Binds
    abstract fun bindStore(impl: SharedPrefsPendingSessionStore): PendingSessionStore
}
