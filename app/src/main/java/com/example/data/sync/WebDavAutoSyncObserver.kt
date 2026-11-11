package com.example.data.sync

import android.content.Context
import kotlinx.coroutines.*

object WebDavAutoSyncObserver {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var debounceJob: Job? = null
    private const val DEBOUNCE_DELAY_MS = 3000L

    fun notifyChange(context: Context) {
        val appContext = context.applicationContext
        if (!WebDavSyncPreferences.isConfigured(appContext)) return
        if (!WebDavSyncPreferences.isAutoSyncOnChange(appContext)) return

        // If offline / airplane mode, silently mark pending and do not launch network jobs
        if (!WebDavSyncManager.isNetworkAvailable(appContext)) {
            WebDavSyncPreferences.setSyncPending(appContext, true)
            return
        }

        // Mark sync as pending in case app is killed before debounce finishes
        WebDavSyncPreferences.setSyncPending(appContext, true)

        debounceJob?.cancel()
        debounceJob = scope.launch {
            delay(DEBOUNCE_DELAY_MS)
            if (isActive && WebDavSyncManager.isNetworkAvailable(appContext)) {
                WebDavSyncManager.sync(appContext, force = false)
            }
        }
    }

    fun syncImmediatelyIfPending(context: Context) {
        val appContext = context.applicationContext
        if (!WebDavSyncPreferences.isConfigured(appContext)) return
        if (!WebDavSyncPreferences.isSyncOnAppStart(appContext) && !WebDavSyncPreferences.isSyncPending(appContext)) return

        // Silently skip if offline / in airplane mode
        if (!WebDavSyncManager.isNetworkAvailable(appContext)) {
            return
        }

        scope.launch {
            WebDavSyncManager.sync(appContext, force = false)
        }
    }
}
