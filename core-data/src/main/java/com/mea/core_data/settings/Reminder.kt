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
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.mea.core_data.R
import com.mea.core_data.today
import java.time.Duration
import java.time.LocalDateTime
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
        // Already studied today: no nagging.
        if (settings.lastStudyDate == Date().today()) return Result.success()
        notify(applicationContext)
        return Result.success()
    }

    private fun notify(context: Context) {
        val allowed = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (!allowed) return

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, context.getString(R.string.reminder_channel_name), NotificationManager.IMPORTANCE_DEFAULT),
        )
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pending = launch?.let {
            PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(context.applicationInfo.icon)
            .setContentTitle(context.getString(R.string.reminder_title))
            .setContentText(context.getString(R.string.reminder_text))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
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
