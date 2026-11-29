package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootAndAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        when (action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            "android.intent.action.QUICKBOOT_POWERON",
            "com.htc.intent.action.QUICKBOOT_POWERON",
            "android.intent.action.LOCKED_BOOT_COMPLETED" -> {
                NotificationHelper.rescheduleAllAlarms(context)
                com.example.widget.WidgetAlarmHelper.scheduleNextMidnightAlarm(context)
                com.example.data.sync.WebDavScheduledSyncScheduler.scheduleAll(context)
                com.example.data.sync.WebDavScheduledSyncScheduler.catchUpIfMissedToday(context)
                HabitWidgetProvider.triggerUpdate(context, fullUpdate = true)
            }
        }
    }
}
