package com.mea.feature_main.data.repository

import android.content.Context
import com.mea.core_data.session.Progress
import com.mea.core_network.AppLanguage
import com.mea.feature_main.domain.model.Stats
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The last statistics, shared by Home, Profile, Statistics, Badges and the Wardrobe. The server is asked again
 * only after a lesson or a reward, on a new day, for another user or language, or after [MAX_AGE_MS].
 */
@Singleton
class StatsCache internal constructor(
    private val language: () -> String,
    private val clock: () -> Long,
    /** Made-up statistics for store screenshots; always null outside a debuggable build that asks for them. */
    private val demo: (() -> Stats?)? = null,
) {
    @Inject
    constructor(@ApplicationContext context: Context) : this(
        { AppLanguage.current(context) },
        System::currentTimeMillis,
        { if (DemoStats.enabled(context)) DemoStats.stats(AppLanguage.current(context)) else null },
    )

    private data class Key(val userId: String, val date: String, val language: String, val version: Int)

    private val mutex = Mutex()
    private var key: Key? = null
    private var at = 0L
    private var stats: Stats? = null

    /** Screens asking at the same time share one request. A failed one is not kept. */
    suspend fun get(userId: String, date: String, fetch: suspend () -> Stats?): Stats? = mutex.withLock {
        demo?.invoke()?.let { return@withLock it }
        val wanted = Key(userId, date, language(), Progress.version)
        val kept = stats
        if (kept != null && key == wanted && clock() - at < MAX_AGE_MS) return@withLock kept
        fetch()?.also {
            stats = it
            key = wanted
            at = clock()
        }
    }

    private companion object {
        /** Long enough to move between screens, short enough to notice study done on another phone. */
        const val MAX_AGE_MS = 5 * 60 * 1000L
    }
}
