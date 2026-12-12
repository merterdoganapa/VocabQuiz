package com.mea.core_data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mea.core_network.AppLanguage
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

/** Last successful word sets (flashcards, quiz questions) so study still works without a connection. */
interface OfflineCache {
    fun putJson(key: String, json: String)
    fun getJson(key: String): String?
}

class InMemoryOfflineCache : OfflineCache {
    private val map = mutableMapOf<String, String>()
    override fun putJson(key: String, json: String) { map[key] = json }
    override fun getJson(key: String): String? = map[key]
}

@Singleton
class SharedPrefsOfflineCache @Inject constructor(@ApplicationContext private val context: Context) : OfflineCache {
    private val prefs: SharedPreferences = context.getSharedPreferences("offline_cache", Context.MODE_PRIVATE)
    override fun putJson(key: String, json: String) { prefs.edit().putString(scoped(key), json).apply() }
    override fun getJson(key: String): String? = prefs.getString(scoped(key), null)

    /** Word lists carry meanings in one language, so each language keeps its own copy. */
    private fun scoped(key: String): String {
        val language = AppLanguage.current(context)
        return if (language == "tr") key else "$language:$key"
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class OfflineCacheModule {
    @Binds
    abstract fun bindCache(impl: SharedPrefsOfflineCache): OfflineCache
}

/**
 * Runs [load]; when it fails (typically no connection) falls back to the list stored under [key] by an earlier
 * success. A fresh non-empty result replaces the stored one. Rethrows the original error if nothing is stored.
 */
suspend fun <T> OfflineCache.cachedList(key: String, gson: Gson, type: TypeToken<List<T>>, load: suspend () -> List<T>): List<T> {
    try {
        val fresh = load()
        if (fresh.isNotEmpty()) putJson(key, gson.toJson(fresh, type.type))
        return fresh
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (e: Exception) {
        val stored = getJson(key)?.let { runCatching { gson.fromJson<List<T>>(it, type.type) }.getOrNull() }
        if (stored.isNullOrEmpty()) throw e
        return stored
    }
}
