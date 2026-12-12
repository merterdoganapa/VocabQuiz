package com.mea.core_network

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

/**
 * The language the learner reads in; both the interface and the word meanings follow it.
 * Android 13+ keeps the choice itself (and shows it in system settings); older versions use [wrap].
 */
object AppLanguage {
    /** Languages that have both an interface and meanings on the server, each named in itself. */
    val supported = listOf("tr" to "Türkçe", "es" to "Español")

    private const val FILE = "vocabquiz_language"
    private const val KEY = "language"

    private fun prefs(context: Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** False until the learner has confirmed a language on first launch. */
    fun isChosen(context: Context): Boolean = prefs(context).contains(KEY)

    /** The language in use. Before any choice this follows the device, falling back to Turkish. */
    fun current(context: Context): String = wrap(context).getString(R.string.content_language)

    /** Saves the choice. On Android 13+ the system then recreates the activity; below that the caller has to. */
    fun choose(context: Context, code: String) {
        prefs(context).edit().putString(KEY, code).apply()
        if (Build.VERSION.SDK_INT >= 33) {
            context.getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.forLanguageTags(code)
        }
    }

    /** A context whose strings are in the chosen language; needed below Android 13 only. */
    fun wrap(context: Context): Context {
        if (Build.VERSION.SDK_INT >= 33) return context
        val code = prefs(context).getString(KEY, null) ?: return context
        val locale = Locale(code)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration).apply { setLocale(locale) }
        return context.createConfigurationContext(config)
    }
}
