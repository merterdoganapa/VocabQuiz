package com.mea.core_data

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

/** Product events. Never ids, names or what was typed: only what happened and how many. */
interface Analytics {
    fun log(event: String, params: Map<String, Any> = emptyMap()) {}
    fun setLanguage(code: String) {}
}

/** For tests and previews. */
object NoAnalytics : Analytics

@Singleton
class FirebaseAnalyticsLogger @Inject constructor(@ApplicationContext private val context: Context) : Analytics {
    private val firebase get() = FirebaseAnalytics.getInstance(context)

    override fun log(event: String, params: Map<String, Any>) {
        val bundle = Bundle()
        params.forEach { (key, value) ->
            if (value is Number) bundle.putLong(key, value.toLong()) else bundle.putString(key, value.toString())
        }
        firebase.logEvent(event, bundle)
    }

    override fun setLanguage(code: String) = firebase.setUserProperty("learner_language", code)
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class AnalyticsModule {
    @Binds
    abstract fun bindAnalytics(impl: FirebaseAnalyticsLogger): Analytics
}
