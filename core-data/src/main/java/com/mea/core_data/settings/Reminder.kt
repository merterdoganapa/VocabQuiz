package com.mea.core_data.settings

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.mea.core_network.AppLanguage
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.mea.core_data.R
import com.mea.core_data.notifications.LaunchTarget
import com.mea.core_data.notifications.NotificationPlanner
import com.mea.core_data.notifications.ReminderKind
import com.mea.core_data.notifications.StudySnapshot
import com.mea.core_data.notifications.studySnapshot
import com.mea.core_data.today
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Date
import java.util.concurrent.TimeUnit

private const val WORK_NAME = "daily_study_reminder"
private const val CHANNEL_ID = "study_reminder"
private const val NOTIFICATION_ID = 1001

/** Milliseconds from [now] until the next occurrence of [hour]:[minute] (today if still ahead, else tomorrow). */
internal fun delayUntilNext(now: LocalDateTime, hour: Int, minute: Int): Long {
    var target = now.toLocalDate().atTime(hour, minute)
    if (!target.isAfter(now)) target = target.plusDays(1)
    return Duration.between(now, target).toMillis()
}

/** Schedules (or cancels) the once-a-day study reminder. */
object ReminderScheduler {
    fun apply(context: Context, reminder: Reminder) {
        val work = WorkManager.getInstance(context)
        if (!reminder.enabled) {
            work.cancelUniqueWork(WORK_NAME)
            return
        }
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delayUntilNext(LocalDateTime.now(), reminder.hour, reminder.minute), TimeUnit.MILLISECONDS)
            .build()
        // UPDATE so a changed time replaces the old schedule instead of stacking a second one.
        work.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
    }
}

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val settings = SharedPrefsSettingsStore(
            applicationContext.getSharedPreferences(SharedPrefsSettingsStore.FILE, Context.MODE_PRIVATE),
        )
        if (!settings.reminder.value.enabled) return Result.success()
        val today = Date().today()
        // At most one nudge a day, and none while the user is likely asleep.
        if (settings.lastNotifiedDate == today) return Result.success()
        if (NotificationPlanner.isQuietHour(LocalTime.now().hour)) return Result.success()
        val snapshot = settings.studySnapshot()
        val kind = NotificationPlanner.choose(snapshot) ?: return Result.success()
        if (notify(AppLanguage.wrap(applicationContext), kind, snapshot)) settings.lastNotifiedDate = today
        return Result.success()
    }

    private fun notify(context: Context, kind: ReminderKind, s: StudySnapshot): Boolean {
        val allowed = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (!allowed) return false

        val (channelId, channelName) = when (kind) {
            ReminderKind.StreakAtRisk -> "streak_alert" to R.string.channel_streak
            ReminderKind.ReviewDue -> "review_due" to R.string.channel_review
            ReminderKind.GoalAlmost -> "goal_nudge" to R.string.channel_goal
            ReminderKind.Daily -> CHANNEL_ID to R.string.reminder_channel_name
        }
        val (title, text) = when (kind) {
            ReminderKind.StreakAtRisk -> context.getString(R.string.notif_streak_title, s.streak) to context.getString(R.string.notif_streak_text)
            ReminderKind.ReviewDue -> context.getString(R.string.notif_review_title, s.reviewDue) to context.getString(R.string.notif_review_text)
            ReminderKind.GoalAlmost -> context.getString(R.string.notif_goal_title) to context.getString(R.string.notif_goal_text, s.dailyGoal - s.todayStudied)
            ReminderKind.Daily -> context.getString(R.string.reminder_title) to context.getString(R.string.reminder_text)
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(channelId, context.getString(channelName), NotificationManager.IMPORTANCE_DEFAULT))
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            LaunchTarget.forKind(kind)?.let { putExtra(LaunchTarget.EXTRA, it.wire) }
        }
        // One request code per kind so each notification keeps its own destination extra.
        val pending = launch?.let {
            PendingIntent.getActivity(context, kind.ordinal, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(context.applicationInfo.icon)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        return true
    }
}

/** Applies a reminder preference to the system; a seam so view models stay testable. */
fun interface ReminderApplier {
    fun apply(reminder: Reminder)
}

@dagger.Module
@dagger.hilt.InstallIn(dagger.hilt.components.SingletonComponent::class)
internal object ReminderModule {
    @dagger.Provides
    fun provideReminderApplier(@dagger.hilt.android.qualifiers.ApplicationContext context: Context): ReminderApplier =
        ReminderApplier { ReminderScheduler.apply(context, it) }
}
