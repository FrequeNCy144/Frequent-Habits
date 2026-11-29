package com.example.workers

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.sync.SyncResult
import com.example.data.sync.WebDavSyncManager
import com.example.data.sync.WebDavSyncPreferences
import java.util.concurrent.TimeUnit

/**
 * Ensures pending edits, widget toggles, offline changes, and fixed-time scheduled syncs
 * reliably complete via WorkManager even if the app is closed or offline when triggered.
 */
class WebDavOneShotSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        if (!WebDavSyncPreferences.isConfigured(applicationContext)) {
            return Result.success()
        }

        val isScheduledTrigger = inputData.getBoolean(KEY_IS_SCHEDULED, false)
        if (!isScheduledTrigger && !WebDavSyncPreferences.isSyncPending(applicationContext)) {
            return Result.success()
        }

        val result = WebDavSyncManager.sync(applicationContext, force = false)
        return when (result) {
            is SyncResult.Success -> Result.success()
            is SyncResult.Offline -> Result.retry()
            is SyncResult.NetworkError -> Result.retry()
            else -> Result.failure()
        }
    }

    companion object {
        private const val WORK_NAME_CHANGE = "WebDavChangeSyncWork"
        private const val WORK_NAME_SCHEDULED = "WebDavScheduledSyncWork"
        private const val KEY_IS_SCHEDULED = "is_scheduled"

        fun enqueueForPendingChange(context: Context, delaySeconds: Long = 4L) {
            try {
                val appContext = context.applicationContext
                if (!WebDavSyncPreferences.isConfigured(appContext)) return
                val wifiOnly = WebDavSyncPreferences.isWifiOnly(appContext)
                val constraints = Constraints.Builder()
                    .setRequiredNetworkType(if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED)
                    .setRequiresBatteryNotLow(false)
                    .build()
                val req = OneTimeWorkRequestBuilder<WebDavOneShotSyncWorker>()
                    .setConstraints(constraints)
                    .setInitialDelay(delaySeconds.coerceAtLeast(0L), TimeUnit.SECONDS)
                    .build()
                WorkManager.getInstance(appContext).enqueueUniqueWork(
                    WORK_NAME_CHANGE,
                    ExistingWorkPolicy.REPLACE,
                    req
                )
            } catch (_: Exception) {}
        }

        fun cancelPendingChangeWork(context: Context) {
            try {
                WorkManager.getInstance(context.applicationContext).cancelUniqueWork(WORK_NAME_CHANGE)
            } catch (_: Exception) {}
        }

        fun enqueueForScheduledSync(context: Context) {
            try {
                val appContext = context.applicationContext
                if (!WebDavSyncPreferences.isConfigured(appContext)) return
                val wifiOnly = WebDavSyncPreferences.isWifiOnly(appContext)
                val constraints = Constraints.Builder()
                    .setRequiredNetworkType(if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED)
                    .setRequiresBatteryNotLow(false)
                    .build()
                val req = OneTimeWorkRequestBuilder<WebDavOneShotSyncWorker>()
                    .setConstraints(constraints)
                    .setInputData(androidx.work.workDataOf(KEY_IS_SCHEDULED to true))
                    .build()
                WorkManager.getInstance(appContext).enqueueUniqueWork(
                    WORK_NAME_SCHEDULED,
                    ExistingWorkPolicy.REPLACE,
                    req
                )
            } catch (_: Exception) {}
        }
    }
}
