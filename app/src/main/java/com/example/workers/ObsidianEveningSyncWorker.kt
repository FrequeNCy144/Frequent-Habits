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

        val appPrefs = applicationContext.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
        val settingsPrefs = applicationContext.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
        val lang = appPrefs.getString("language", null)
            ?: settingsPrefs.getString("language", "en")
            ?: "en"

        // Write the daily review for today
        val result = ObsidianDailyNotesManager.syncDate(
            applicationContext,
            com.example.data.EffectiveDateHelper.today(applicationContext),
            lang
        )
        return when (result) {
            is ObsidianSyncResult.Success -> Result.success()
            is ObsidianSyncResult.Error -> Result.retry()
        }
    }
}
