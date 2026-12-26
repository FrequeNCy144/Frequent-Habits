package com.example.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.HabitWidgetProvider
import com.example.widget.WidgetAlarmHelper
import java.util.concurrent.TimeUnit

/**
 * JobScheduler-backed backup for widget midnight rollover.
 * On e-ink tablets (e.g. Onyx Boox) where AlarmManager alarms or implicit DATE_CHANGED broadcasts
 * may be delayed or skipped during overnight deep sleep, WorkManager runs promptly upon wake.
 */
class WidgetMidnightWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            com.example.data.EffectiveDateHelper.reload(applicationContext)
            com.example.data.PendingWindowPreferences.reload(applicationContext)
            val todayStr = com.example.data.EffectiveDateHelper.todayString(applicationContext)
            if (WidgetAlarmHelper.isWidgetDateStale(applicationContext, todayStr)) {
                HabitWidgetProvider.refreshWidgetsNowSuspend(applicationContext)
            }
            WidgetAlarmHelper.scheduleNextMidnightAlarm(applicationContext)
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.success()
        }
    }

    companion object {
        private const val ROLLOVER_WORK_NAME = "WidgetMidnightRolloverWork"
        private const val PERIODIC_WORK_NAME = "WidgetMidnightStalenessCheckWork"

        fun scheduleRolloverAndWatchdog(context: Context, delayMillis: Long) {
            try {
                val wm = WorkManager.getInstance(context.applicationContext)

                val oneTimeReq = OneTimeWorkRequestBuilder<WidgetMidnightWorker>()
                    .setInitialDelay(delayMillis.coerceAtLeast(5_000L), TimeUnit.MILLISECONDS)
                    .build()
                wm.enqueueUniqueWork(
                    ROLLOVER_WORK_NAME,
                    ExistingWorkPolicy.REPLACE,
                    oneTimeReq
                )

                val periodicReq = PeriodicWorkRequestBuilder<WidgetMidnightWorker>(
                    1,
                    TimeUnit.HOURS
                ).build()
                wm.enqueueUniquePeriodicWork(
                    PERIODIC_WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    periodicReq
                )
            } catch (_: Exception) {}
        }

        fun cancelAll(context: Context) {
            try {
                val wm = WorkManager.getInstance(context.applicationContext)
                wm.cancelUniqueWork(ROLLOVER_WORK_NAME)
                wm.cancelUniqueWork(PERIODIC_WORK_NAME)
            } catch (_: Exception) {}
        }
    }
}
