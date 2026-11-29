package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.sync.SyncResult
import com.example.data.sync.WebDavScheduledSyncScheduler
import com.example.data.sync.WebDavSyncManager
import com.example.data.sync.WebDavSyncPreferences
import com.example.workers.WebDavOneShotSyncWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Receives fixed-time WebDAV sync alarms, immediately schedules tomorrow's occurrence,
 * runs an immediate sync if online, and enqueues WorkManager fallback if offline or interrupted.
 */
class WebDavSyncAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        // Always reschedule next day's alarms immediately
        WebDavScheduledSyncScheduler.scheduleAll(appContext)

        if (!WebDavSyncPreferences.isConfigured(appContext) ||
            !WebDavSyncPreferences.isScheduledSyncEnabled(appContext)
        ) {
            return
        }

        // Enqueue WorkManager fallback first so offline or background kills still complete the sync
        WebDavOneShotSyncWorker.enqueueForScheduledSync(appContext)

        if (!WebDavSyncManager.isNetworkAvailable(appContext)) {
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val res = WebDavSyncManager.sync(appContext, force = false)
                if (res is SyncResult.Success) {
                    try {
                        androidx.work.WorkManager.getInstance(appContext)
                            .cancelUniqueWork("WebDavScheduledSyncWork")
                    } catch (_: Exception) {}
                }
            } catch (_: Exception) {
            } finally {
                try {
                    pendingResult.finish()
                } catch (_: Exception) {}
            }
        }
    }

    companion object {
        const val ACTION_SCHEDULED_WEBDAV_SYNC = "com.example.sync.ACTION_SCHEDULED_WEBDAV_SYNC"
        const val EXTRA_HOUR = "extra_hour"
        const val EXTRA_MINUTE = "extra_minute"
    }
}
