package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.HabitWidgetProvider
import com.example.workers.WidgetMidnightWorker

/**
 * Handles scheduling widget midnight update alarms and staleness tracking.
 */
object WidgetAlarmHelper {

    private const val PREFS_NAME = "habits_settings"
    private const val KEY_LAST_WIDGET_RENDERED_DATE = "last_widget_rendered_date"

    @Volatile
    private var inMemoryLastRenderedDate = ""

    fun markWidgetRendered(context: Context, dateStr: String) {
        inMemoryLastRenderedDate = dateStr
        try {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LAST_WIDGET_RENDERED_DATE, dateStr)
                .commit()
        } catch (_: Exception) {}
    }

    fun isWidgetDateStale(
        context: Context,
        currentEffectiveDate: String = com.example.data.EffectiveDateHelper.todayString(context)
    ): Boolean {
        val memoryDate = inMemoryLastRenderedDate
        if (memoryDate.isNotBlank()) {
            return memoryDate != currentEffectiveDate
        }
        val lastRendered = try {
            val loaded = context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_LAST_WIDGET_RENDERED_DATE, "") ?: ""
            if (loaded.isNotBlank()) inMemoryLastRenderedDate = loaded
            loaded
        } catch (_: Exception) { "" }
        return lastRendered != currentEffectiveDate
    }

    fun scheduleNextMidnightAlarm(context: Context) {
        val appContext = context.applicationContext
        try {
            val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(appContext, HabitWidgetProvider::class.java).apply {
                action = HabitWidgetProvider.ACTION_UPDATE_HABITS
                putExtra(HabitWidgetProvider.EXTRA_FULL_UPDATE, true)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                appContext,
                998877,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val dayStartHour = com.example.data.EffectiveDateHelper.getDayStartHour(appContext)
            val cutoffMs = com.example.data.EffectiveDateHelper.millisUntilNextCutoffZoned(
                offsetHours = dayStartHour
            )
            val triggerAt = System.currentTimeMillis() + cutoffMs + 2_000L
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                    } else {
                        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                    }
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                }
            } catch (_: SecurityException) {
                try {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                } catch (_: Exception) {}
            }

            // JobScheduler-backed backup so devices like Onyx Boox catch up immediately upon wake
            val delayMs = (triggerAt - System.currentTimeMillis() + 8_000L).coerceAtLeast(10_000L)
            WidgetMidnightWorker.scheduleRolloverAndWatchdog(appContext, delayMs)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
