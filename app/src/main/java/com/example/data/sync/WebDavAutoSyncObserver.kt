package com.example.data.sync

import android.content.Context
import com.example.workers.WebDavOneShotSyncWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

object WebDavAutoSyncObserver {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var debounceJob: Job? = null
    private const val DEBOUNCE_DELAY_MS = 3000L
    private const val FOREGROUND_COOLDOWN_MS = 15_000L
    private const val PENDING_BURST_GUARD_MS = 2_500L

    @Volatile
    private var lastForegroundSyncAttemptMs: Long = 0L

    @Volatile
    private var lastPendingSyncAttemptMs: Long = 0L

    @Volatile
    private var pendingForegroundSync: Boolean = false

    fun notifyChange(context: Context, immediateFromWidget: Boolean = false) {
        val appContext = context.applicationContext
        if (!WebDavSyncPreferences.isConfigured(appContext)) return
        if (!WebDavSyncPreferences.isAutoSyncOnChange(appContext)) return

        WebDavSyncPreferences.incrementLocalChangeRevision(appContext)
        WebDavSyncPreferences.setSyncPending(appContext, true)

        // Always arm a WorkManager fallback so changes survive app swipes, Boox freeze, or offline state
        WebDavOneShotSyncWorker.enqueueForPendingChange(
            appContext,
            delaySeconds = if (immediateFromWidget) 0L else 4L
        )

        if (immediateFromWidget || !WebDavSyncManager.hasRequiredNetworkForSync(appContext)) {
            return
        }

        debounceJob?.cancel()
        debounceJob = scope.launch {
            delay(DEBOUNCE_DELAY_MS)
            if (isActive && WebDavSyncManager.hasRequiredNetworkForSync(appContext)) {
                val res = WebDavSyncManager.sync(appContext, force = false)
                if (res is SyncResult.Success) {
                    pendingForegroundSync = false
                    if (!WebDavSyncPreferences.isSyncPending(appContext)) {
                        WebDavOneShotSyncWorker.cancelPendingChangeWork(appContext)
                    }
                }
            }
        }
    }

    fun onAppForegrounded(context: Context) {
        val appContext = context.applicationContext
        if (!WebDavSyncPreferences.isConfigured(appContext)) return

        WebDavScheduledSyncScheduler.catchUpIfMissedToday(appContext)

        val now = System.currentTimeMillis()
        val isPending = WebDavSyncPreferences.isSyncPending(appContext)
        val syncOnStart = WebDavSyncPreferences.isSyncOnAppStart(appContext)

        if (!isPending && !syncOnStart) return

        if (!WebDavSyncManager.hasRequiredNetworkForSync(appContext)) {
            pendingForegroundSync = true
            if (isPending) {
                WebDavOneShotSyncWorker.enqueueForPendingChange(appContext, delaySeconds = 0L)
            }
            return
        }

        if (isPending) {
            if (now - lastPendingSyncAttemptMs < PENDING_BURST_GUARD_MS) return
            lastPendingSyncAttemptMs = now
            lastForegroundSyncAttemptMs = now
        } else {
            if (now - lastForegroundSyncAttemptMs < FOREGROUND_COOLDOWN_MS) return
            lastForegroundSyncAttemptMs = now
        }

        scope.launch {
            val res = WebDavSyncManager.sync(appContext, force = false)
            if (res is SyncResult.Success) {
                pendingForegroundSync = false
                if (!WebDavSyncPreferences.isSyncPending(appContext)) {
                    WebDavOneShotSyncWorker.cancelPendingChangeWork(appContext)
                }
            }
        }
    }

    fun onNetworkAvailable(context: Context) {
        val appContext = context.applicationContext
        if (!WebDavSyncPreferences.isConfigured(appContext)) return
        if (!WebDavSyncManager.hasRequiredNetworkForSync(appContext)) return

        WebDavScheduledSyncScheduler.catchUpIfMissedToday(appContext)

        val isPending = WebDavSyncPreferences.isSyncPending(appContext)
        if (!isPending && !pendingForegroundSync) return

        val now = System.currentTimeMillis()
        if (now - lastPendingSyncAttemptMs < PENDING_BURST_GUARD_MS) return
        lastPendingSyncAttemptMs = now
        lastForegroundSyncAttemptMs = now

        scope.launch {
            // Brief settle delay so interface/DNS is ready right after leaving airplane mode
            delay(800L)
            if (!isActive || !WebDavSyncManager.hasRequiredNetworkForSync(appContext)) return@launch
            val res = WebDavSyncManager.sync(appContext, force = false)
            if (res is SyncResult.Success) {
                pendingForegroundSync = false
                if (!WebDavSyncPreferences.isSyncPending(appContext)) {
                    WebDavOneShotSyncWorker.cancelPendingChangeWork(appContext)
                }
            }
        }
    }

    fun syncImmediatelyIfPending(context: Context) {
        onAppForegrounded(context)
    }
}
