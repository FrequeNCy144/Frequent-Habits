package com.example

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.core.content.ContextCompat
import com.example.data.EffectiveDateHelper
import com.example.data.PendingWindowPreferences
import com.example.data.sync.WebDavAutoSyncObserver
import com.example.data.sync.WebDavScheduledSyncScheduler
import com.example.data.sync.WebDavSyncPreferences
import com.example.widget.WidgetAlarmHelper

/**
 * Application entry point that keeps widget midnight refresh alarms and WebDAV scheduled syncs armed,
 * and catches up stale widgets / missed scheduled syncs immediately on screen wake, date change, or reconnect.
 */
class HabitApplication : Application() {

    private val screenAndDateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action ?: return
            if (action == Intent.ACTION_USER_PRESENT ||
                action == Intent.ACTION_SCREEN_ON ||
                action == Intent.ACTION_DATE_CHANGED ||
                action == Intent.ACTION_TIME_CHANGED ||
                action == Intent.ACTION_TIMEZONE_CHANGED
            ) {
                val appCtx = context.applicationContext
                EffectiveDateHelper.reload(appCtx)
                PendingWindowPreferences.reload(appCtx)
                val todayStr = EffectiveDateHelper.todayString(appCtx)
                val clockOrZoneChanged = action == Intent.ACTION_TIME_CHANGED ||
                    action == Intent.ACTION_TIMEZONE_CHANGED
                val stale = WidgetAlarmHelper.isWidgetDateStale(appCtx, todayStr)
                if (stale) {
                    HabitWidgetProvider.triggerUpdate(appCtx, fullUpdate = true)
                }
                if (stale || clockOrZoneChanged) {
                    WidgetAlarmHelper.scheduleNextMidnightAlarm(appCtx)
                }
                WebDavScheduledSyncScheduler.catchUpIfMissedToday(appCtx)
                if (WebDavSyncPreferences.isSyncPending(appCtx)) {
                    WebDavAutoSyncObserver.syncImmediatelyIfPending(appCtx)
                }
            }
        }
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            WebDavAutoSyncObserver.onNetworkAvailable(applicationContext)
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            if (networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                WebDavAutoSyncObserver.onNetworkAvailable(applicationContext)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        try { EffectiveDateHelper.init(this) } catch (_: Throwable) {}
        try { PendingWindowPreferences.init(this) } catch (_: Throwable) {}
        try {
            val todayStr = EffectiveDateHelper.todayString(this)
            if (WidgetAlarmHelper.isWidgetDateStale(this, todayStr)) {
                HabitWidgetProvider.triggerUpdate(this, fullUpdate = true)
            }
        } catch (_: Throwable) {}
        try { WidgetAlarmHelper.scheduleNextMidnightAlarm(this) } catch (_: Throwable) {}
        try { WebDavScheduledSyncScheduler.scheduleAll(this) } catch (_: Throwable) {}

        try {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_USER_PRESENT)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_DATE_CHANGED)
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
            }
            ContextCompat.registerReceiver(
                this,
                screenAndDateReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )
        } catch (_: Exception) {}

        try {
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            cm?.registerDefaultNetworkCallback(networkCallback)
        } catch (_: Throwable) {}
    }
}
