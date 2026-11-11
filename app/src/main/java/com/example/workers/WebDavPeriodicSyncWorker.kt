package com.example.workers

import android.content.Context
import androidx.work.*
import com.example.data.sync.SyncResult
import com.example.data.sync.WebDavSyncManager
import com.example.data.sync.WebDavSyncPreferences
import java.util.concurrent.TimeUnit

class WebDavPeriodicSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        if (!WebDavSyncPreferences.isConfigured(applicationContext)) {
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
        private const val WORK_NAME = "WebDavPeriodicSyncWork"

        fun schedule(context: Context, intervalMinutes: Int, wifiOnly: Boolean) {
            val workManager = WorkManager.getInstance(context)

            if (intervalMinutes <= 0) {
                workManager.cancelUniqueWork(WORK_NAME)
                return
            }

            // Android WorkManager minimum periodic interval is 15 minutes
            val effectiveMinutes = maxOf(intervalMinutes.toLong(), 15L)

            val constraints = Constraints.Builder()
                .setRequiredNetworkType(if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(false)
                .build()

            val syncRequest = PeriodicWorkRequestBuilder<WebDavPeriodicSyncWorker>(
                effectiveMinutes,
                TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

            workManager.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                syncRequest
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
