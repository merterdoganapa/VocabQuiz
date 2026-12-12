package com.mea.core_data.widget

import com.mea.core_network.AppLanguage
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.widget.RemoteViews
import com.mea.core_data.R
import com.mea.core_data.notifications.studySnapshot
import com.mea.core_data.settings.SharedPrefsSettingsStore

/** Home-screen widget: the streak and today's goal, from what the device last saw. Tapping opens the app. */
class StudyWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { manager.updateAppWidget(it, build(context)) }
    }

    companion object {
        internal fun build(base: Context): RemoteViews {
            val context = AppLanguage.wrap(base)
            val settings = SharedPrefsSettingsStore(
                context.getSharedPreferences(SharedPrefsSettingsStore.FILE, Context.MODE_PRIVATE),
            )
            val s = settings.studySnapshot()
            val views = RemoteViews(context.packageName, R.layout.widget_study)
            views.setTextViewText(R.id.widget_streak, context.getString(R.string.widget_streak, s.streak))
            views.setProgressBar(R.id.widget_progress, 100, widgetPercent(s.todayStudied, s.dailyGoal), false)
            views.setTextViewText(
                R.id.widget_goal,
                if (s.todayStudied >= s.dailyGoal) context.getString(R.string.daily_goal_reached)
                else context.getString(R.string.daily_goal_progress, s.todayStudied, s.dailyGoal),
            )
            context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
                val pending = PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
                views.setOnClickPendingIntent(R.id.widget_root, pending)
            }
            return views
        }
    }
}

fun widgetPercent(done: Int, goal: Int): Int =
    if (goal <= 0) 0 else (done * 100 / goal).coerceIn(0, 100)

/** Pushes fresh numbers to every placed widget; a no-op until [init] has run. */
object StudyWidgetUpdater {
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun refresh() {
        val context = appContext ?: return
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, StudyWidgetProvider::class.java))
        if (ids.isEmpty()) return
        val views = StudyWidgetProvider.build(context)
        ids.forEach { manager.updateAppWidget(it, views) }
    }
}
