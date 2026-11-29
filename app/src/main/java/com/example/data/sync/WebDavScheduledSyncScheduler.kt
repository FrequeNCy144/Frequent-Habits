package com.example.data.sync

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.WebDavSyncAlarmReceiver
import com.example.workers.WebDavOneShotSyncWorker
import java.util.Calendar

/**
 * Schedules fixed daily WebDAV sync alarms at user-configured HH:mm times,
 * and provides catch-up detection if the device slept through a scheduled time.
 */
object WebDavScheduledSyncScheduler {

    private const val PREFS_NAME = "webdav_sync_prefs"
    private const val KEY_ACTIVE_REQ_CODES = "scheduled_sync_req_codes"
    private const val REQ_CODE_BASE = 77000
    private const val CATCHUP_THROTTLE_MS = 10 * 60 * 1000L

    fun scheduleAll(context: Context) {
        val appContext = context.applicationContext
        cancelAll(appContext)

        if (!WebDavSyncPreferences.isConfigured(appContext) ||
            !WebDavSyncPreferences.isScheduledSyncEnabled(appContext)
        ) {
            return
        }

        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val times = WebDavSyncPreferences.getScheduledSyncTimes(appContext)
        if (times.isEmpty()) return

        val nowMs = System.currentTimeMillis()
        val reqCodes = mutableSetOf<String>()

        for ((hour, minute) in times) {
            val reqCode = REQ_CODE_BASE + hour * 100 + minute
            val intent = Intent(appContext, WebDavSyncAlarmReceiver::class.java).apply {
                action = WebDavSyncAlarmReceiver.ACTION_SCHEDULED_WEBDAV_SYNC
                putExtra(WebDavSyncAlarmReceiver.EXTRA_HOUR, hour)
                putExtra(WebDavSyncAlarmReceiver.EXTRA_MINUTE, minute)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                appContext,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= nowMs + 5_000L) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            setExactOrAllowWhileIdle(alarmManager, cal.timeInMillis, pendingIntent)
            reqCodes.add(reqCode.toString())
        }

        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_ACTIVE_REQ_CODES, reqCodes)
            .apply()
    }

    fun cancelAll(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val storedCodes = prefs.getStringSet(KEY_ACTIVE_REQ_CODES, emptySet()) ?: emptySet()

        storedCodes.mapNotNull { it.toIntOrNull() }.forEach { reqCode ->
            val intent = Intent(appContext, WebDavSyncAlarmReceiver::class.java).apply {
                action = WebDavSyncAlarmReceiver.ACTION_SCHEDULED_WEBDAV_SYNC
            }
            val pendingIntent = PendingIntent.getBroadcast(
                appContext,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
        }
        prefs.edit().remove(KEY_ACTIVE_REQ_CODES).apply()
    }

    /**
     * Checks whether any configured sync time earlier today was missed (e.g. device was asleep/frozen)
     * and enqueues/triggers a catch-up sync if needed.
     */
    fun catchUpIfMissedToday(context: Context) {
        val appContext = context.applicationContext
        if (!WebDavSyncPreferences.isConfigured(appContext) ||
            !WebDavSyncPreferences.isScheduledSyncEnabled(appContext)
        ) {
            return
        }

        val nowMs = System.currentTimeMillis()
        val lastAttempt = WebDavSyncPreferences.getLastScheduledCatchUpMs(appContext)
        if (nowMs - lastAttempt < CATCHUP_THROTTLE_MS) return

        val times = WebDavSyncPreferences.getScheduledSyncTimes(appContext)
        if (times.isEmpty()) return

        val lastSyncMs = WebDavSyncPreferences.getLastSyncTimestamp(appContext)
        var hasMissedSlotToday = false

        for ((hour, minute) in times) {
            val slotCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val slotMs = slotCal.timeInMillis
            if (slotMs <= nowMs && lastSyncMs < slotMs) {
                hasMissedSlotToday = true
                break
            }
        }

        if (hasMissedSlotToday) {
            WebDavSyncPreferences.setLastScheduledCatchUpMs(appContext, nowMs)
            WebDavOneShotSyncWorker.enqueueForScheduledSync(appContext)
        }
    }

    private fun setExactOrAllowWhileIdle(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (_: SecurityException) {
            try {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } catch (_: Exception) {}
        } catch (_: Exception) {}
    }
}
