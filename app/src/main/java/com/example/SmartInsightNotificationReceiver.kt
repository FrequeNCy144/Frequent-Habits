package com.example

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.data.AppDatabase
import com.example.data.EffectiveDateHelper
import com.example.data.HabitCalculationEngine
import com.example.data.PendingCatchUpCalculator
import com.example.data.PendingCatchUpSummary
import com.example.data.PendingWindowPreferences
import com.frequent.habits.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmartInsightNotificationReceiver : BroadcastReceiver() {

    companion object {
        private const val MIN_REGULAR_PUSH_GAP_MS = 3L * 24 * 60 * 60 * 1000
    }

    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean("insight_notifications_enabled", true)
        if (!enabled) return

        val isStrictEveningIntent = intent.getBooleanExtra("strict_evening_check", false)
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                evaluateAndShowInsight(context, isStrictEveningIntent)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                pendingResult.finish()
                NotificationHelper.scheduleSmartInsightNotifications(context)
            }
        }
    }

    private suspend fun evaluateAndShowInsight(context: Context, isStrictEveningIntent: Boolean) {
        val db = AppDatabase.getDatabase(context).habitDao()
        val allHabits = db.getAllHabitsRaw()
        if (allHabits.isEmpty()) return
        val allLogs = db.getAllLogsRaw()

        val prefs = context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
        val language = prefs.getString("language", "en") ?: "en"
        val userName = prefs.getString("user_name", "") ?: ""
        val dismissedReviews = prefs.getStringSet("dismissed_reviews", emptySet()) ?: emptySet()
        val catchUpInsightsEnabled = prefs.getBoolean("catch_up_insights_enabled", true)
        val reviewNotificationsEnabled = prefs.getBoolean("review_notifications_enabled", true)

        val todayDateString = EffectiveDateHelper.todayString(context)
        val pendingWindowDays = PendingWindowPreferences.getWindowDays(context)
        val catchUpSummary = if (catchUpInsightsEnabled) {
            PendingCatchUpCalculator.calculate(
                habits = allHabits,
                logs = allLogs,
                todayStr = todayDateString,
                pendingWindowDays = pendingWindowDays
            )
        } else {
            PendingCatchUpSummary()
        }
        val catchUpDaysCount = catchUpSummary.pastEntries.map { it.dateStr }.distinct().size
        val isStrictEvening = isStrictEveningIntent ||
            java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) >= 18
        val allowStrictSameDayCatchUp = pendingWindowDays == 1 && isStrictEvening

        val hasUrgentCatchUp = catchUpInsightsEnabled && (
            (catchUpSummary.pastPendingCount > 0 && (catchUpSummary.minDaysUntilExpiry ?: Int.MAX_VALUE) <= 2) ||
                (allowStrictSameDayCatchUp && catchUpSummary.todayPendingCount > 0)
            )

        if (!SmartInsightEngine.hasUnlockedSmartInsights(allLogs) && !hasUrgentCatchUp) {
            return
        }

        val perfectStats = HabitCalculationEngine.calculatePerfectDaysStats(
            habits = allHabits,
            logs = allLogs,
            targetDateStr = todayDateString,
            pendingWindowDays = pendingWindowDays
        )

        val rawInsights = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = allHabits,
            allLogs = allLogs,
            language = language,
            userName = userName,
            todayDateString = todayDateString,
            currentStreak = perfectStats.currentStreak,
            completionRate = perfectStats.totalCompletionRate,
            dismissedReviews = dismissedReviews,
            checkCooldowns = true,
            pendingCatchUpCount = catchUpSummary.pastPendingCount,
            pendingCatchUpDaysCount = catchUpDaysCount,
            pendingMinDaysUntilExpiry = catchUpSummary.minDaysUntilExpiry,
            includeCatchUpInsight = catchUpInsightsEnabled,
            longestStreak = perfectStats.perfectDaysStreak,
            pendingTodayCount = catchUpSummary.todayPendingCount,
            allowStrictSameDayCatchUp = allowStrictSameDayCatchUp
        )

        val lastSent = prefs.getLong("insight_notification_last_sent", 0L)
        val lastCatchUpDate = prefs.getString("insight_catchup_last_sent_date", "") ?: ""
        val lastNotifiedId = prefs.getString("insight_notification_last_id", "") ?: ""
        val now = System.currentTimeMillis()
        val regularPushAllowed = now - lastSent >= MIN_REGULAR_PUSH_GAP_MS

        val candidates = SmartInsightEngine.prioritizeInsights(rawInsights, todayDateString)
            .filter { insight ->
                if (SmartInsightEngine.isInsightDismissed(context, insight, todayDateString)) {
                    return@filter false
                }
                when {
                    // Urgent catch-up alerts are sent at most once per day (never delayed by regular gap)
                    insight.isCatchUpPrompt -> lastCatchUpDate != todayDateString
                    // Avoid duplicate pushes when dedicated ReviewNotificationReceiver is active
                    insight.isReviewPrompt -> !reviewNotificationsEnabled && lastNotifiedId != insight.id
                    // Regular exciting milestones/patterns only when something noteworthy occurred
                    else -> regularPushAllowed && lastNotifiedId != insight.id
                }
            }

        val selected = candidates.firstOrNull() ?: return
        val cleanText = selected.cleanText

        val channelName = when (language) {
            "de" -> "Smart Insights"
            "ka" -> "ჭკვიანი ანალიტიკა"
            "zh" -> "智能洞察"
            "fr" -> "Smart Insights"
            "ru" -> "Смарт-инсайты"
            else -> "Smart Insights"
        }
        val channelDesc = when (language) {
            "de" -> "Meilensteine, besondere Muster & Nachtrage-Hinweise"
            "ka" -> "მნიშვნელოვანი ნიშნულები და შეხსენებები"
            "zh" -> "里程碑、关键趋势与补录提醒"
            "fr" -> "Caps franchis, tendances marquantes et rappels de rattrapage"
            "ru" -> "Достижения, важные закономерности и напоминания о дозаписи"
            else -> "Milestones, standout patterns & catch-up reminders"
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "insight_notifications"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = channelDesc
            }
            notificationManager.createNotificationChannel(channel)
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            9903,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = tr(
            language,
            "Neuer Smart Insight 💡",
            "ახალი ჭკვიანი ანალიტიკა 💡",
            "新的智能洞察 💡",
            "New Smart Insight 💡",
            "Nouveau Smart Insight 💡"
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(cleanText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(cleanText))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        notificationManager.notify(9903, notification)

        val editor = prefs.edit().putString("insight_notification_last_id", selected.id)
        if (selected.isCatchUpPrompt) {
            editor.putString("insight_catchup_last_sent_date", todayDateString)
        } else {
            SmartInsightEngine.recordInsightShown(context, selected, todayDateString)
            editor.putLong("insight_notification_last_sent", now)
        }
        editor.apply()
    }
}
