package com.example.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.obsidian.ObsidianDailyNotesManager
import com.example.data.obsidian.ObsidianSyncResult
import java.time.LocalDate

class ObsidianEveningSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val folderUri = ObsidianDailyNotesManager.getFolderUri(applicationContext)
        if (folderUri.isNullOrBlank() || !ObsidianDailyNotesManager.isEveningSyncEnabled(applicationContext)) {
            return Result.success()
        }

        // Write the daily review for today
        val result = ObsidianDailyNotesManager.syncDate(
            applicationContext,
            com.example.data.EffectiveDateHelper.today(applicationContext)
        )
        return when (result) {
            is ObsidianSyncResult.Success -> Result.success()
            is ObsidianSyncResult.Error -> Result.retry()
        }
    }
}
