package com.example

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.frequent.habits.R
import com.example.data.AppDatabase
import com.example.data.getApproxPeriodicWindowDays
import com.example.data.getPeriodicTargetCount
import com.example.data.isHabitActiveOnDate
import com.example.data.isLogCompleted
import com.example.data.Habit
import com.example.data.HabitLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HabitReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getIntExtra("habitId", -1)
        val habitName = intent.getStringExtra("habitName") ?: ""
        val reminderHour = intent.getIntExtra("reminderHour", -1)
        val reminderMinute = intent.getIntExtra("reminderMinute", -1)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                com.example.data.EffectiveDateHelper.init(context)
                com.example.data.PendingWindowPreferences.init(context)
                val prefs = context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
                val remindersMasterEnabled = prefs.getBoolean("notifications_enabled", true)
                val db = AppDatabase.getDatabase(context)
                val todayStr = com.example.data.EffectiveDateHelper.todayString(context)

                if (habitId != -1) {
                    // Individual Reminder Flow
                    val habit = db.habitDao().getHabitByIdSuspend(habitId)
                    if (habit != null && !habit.isArchived && remindersMasterEnabled) {
                        val allLogs = db.habitDao().getLogsForHabitRaw(habitId)
                        val isDueToday = isHabitActiveOnDate(habit, todayStr, allLogs, todayStr) ||
                            com.example.data.HabitScheduleExceptionHelper.isBonusOnDate(habit, todayStr)
                        if (isDueToday) {
                            val log = allLogs.firstOrNull { it.date == todayStr }
                            val isPausedToday = log?.isPaused == true
                            val isRestToday = log?.value == -3f
                            val isCompletedToday = isLogCompleted(habit, log)
                            val isPeriodicHabit = com.example.data.PeriodicStreakCalculator.isPeriodicHabit(habit)
                            val isPeriodicMet = isPeriodicHabit &&
                                com.example.data.PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, todayStr, allLogs, todayStr)
                            val isBufferOptional = isPeriodicHabit &&
                                com.example.data.PeriodicStreakCalculator.isPeriodicBufferDay(habit, todayStr, allLogs, todayStr)

                            if (!isPausedToday && !isRestToday && !isCompletedToday && !isPeriodicMet && !isBufferOptional) {
                                val missedDays = if (isPeriodicHabit) {
                                    hasMissedPeriodicWindow(context, habit, allLogs)
                                } else {
                                    hasMissedLast3ActiveDays(context, habit, allLogs)
                                }
                                showIndividualNotification(context, habitId, habit.name, habit.why, missedDays)
                            }
                        }
                        // Reschedule alarm for next occurrence
                        NotificationHelper.scheduleAllHabitReminders(context, habit)
                    }
                } else {
                    // Fallback to General Reminder Flow
                    if (remindersMasterEnabled) {
                        val allHabits = db.habitDao().getAllHabitsRaw()
                        val allLogs = db.habitDao().getAllLogsRaw()
                        val logsByHabit = allLogs.groupBy { it.habitId }
                        val todayLogsMap = allLogs.filter { it.date == todayStr }.associateBy { it.habitId }

                        val pendingHabits = allHabits.filter { habit ->
                            if (habit.isArchived) return@filter false
                            val habitLogs = logsByHabit[habit.id].orEmpty()
                            val isDueToday = isHabitActiveOnDate(habit, todayStr, habitLogs, todayStr) ||
                                com.example.data.HabitScheduleExceptionHelper.isBonusOnDate(habit, todayStr)
                            if (!isDueToday) return@filter false
                            val log = todayLogsMap[habit.id]
                            if (log?.isPaused == true || log?.value == -3f) return@filter false
                            if (isLogCompleted(habit, log)) return@filter false
                            val isPeriodicMet = com.example.data.PeriodicStreakCalculator.isPeriodicHabit(habit) &&
                                com.example.data.PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, todayStr, habitLogs, todayStr)
                            val isBufferOptional = com.example.data.PeriodicStreakCalculator.isPeriodicBufferDay(habit, todayStr, habitLogs, todayStr)
                            !isPeriodicMet && !isBufferOptional
                        }

                        if (pendingHabits.isNotEmpty()) {
                            showNotification(context, pendingHabits.size)
                        }
                    }

                    // Reschedule general reminder for tomorrow
                    val isGeneralEnabled = prefs.getBoolean("reminder_enabled", false)
                    if (isGeneralEnabled && remindersMasterEnabled) {
                        val h = if (reminderHour != -1) reminderHour else prefs.getInt("reminder_hour", 20)
                        val m = if (reminderMinute != -1) reminderMinute else prefs.getInt("reminder_minute", 0)
                        NotificationHelper.scheduleReminder(context, h, m)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun hasMissedLast3ActiveDays(context: Context, habit: Habit, logs: List<HabitLog>): Boolean {
        val completedDates = logs.filter { isLogCompleted(habit, it) }.map { it.date }.toSet()
        val pausedOrRestDates = logs.filter { it.isPaused || it.value == -3f }.map { it.date }.toSet()
        val effectiveToday = com.example.data.EffectiveDateHelper.today(context)

        var missedCount = 0
        var dayOffset = 0
        var activeDaysFound = 0

        while (activeDaysFound < 3 && dayOffset < 365) {
            val date = effectiveToday.minusDays(dayOffset.toLong())
            val dateStr = date.toString()

            if (isHabitActiveOnDate(habit, dateStr, logs) && !pausedOrRestDates.contains(dateStr)) {
                activeDaysFound++
                if (!completedDates.contains(dateStr)) {
                    missedCount++
                }
            }
            dayOffset++
        }

        return activeDaysFound >= 3 && missedCount == 3
    }

    private fun hasMissedPeriodicWindow(context: Context, habit: Habit, logs: List<HabitLog>): Boolean {
        val effectiveToday = com.example.data.EffectiveDateHelper.today(context)
        val logsByDate = logs.filter { it.habitId == habit.id }.associateBy { it.date }

        val missedLast3Days = (0..2).all { offset ->
            val dateStr = effectiveToday.minusDays(offset.toLong()).toString()
            val log = logsByDate[dateStr]
            log == null || (!log.isPaused && !isLogCompleted(habit, log) && !(habit.isAggregateSum && habit.type == "NUMBER" && log.value > 0f))
        }
        if (!missedLast3Days) return false

        val windowDays = habit.getApproxPeriodicWindowDays().toInt().coerceIn(1, 365)
        if (habit.type == "NUMBER" && habit.isAggregateSum) {
            var windowSum = 0f
            var hasCheckIn = false
            var hasFail = false
            for (offset in 0 until windowDays) {
                val log = logsByDate[effectiveToday.minusDays(offset.toLong()).toString()] ?: continue
                if (log.isPaused) continue
                if (log.value > 0f) {
                    windowSum += log.value
                    hasCheckIn = true
                } else if (log.value == -2f) {
                    hasCheckIn = true
                } else if (log.value == -1f) {
                    hasFail = true
                }
            }
            return if (habit.isNegative) {
                !hasCheckIn || hasFail || windowSum > habit.targetValue
            } else {
                windowSum < habit.targetValue
            }
        }

        val completedInWindow = (0 until windowDays).count { offset ->
            val log = logsByDate[effectiveToday.minusDays(offset.toLong()).toString()]
            log != null && !log.isPaused && isLogCompleted(habit, log)
        }
        val targetTimes = habit.getPeriodicTargetCount(3)
        return completedInWindow < targetTimes
    }

    private fun showIndividualNotification(context: Context, habitId: Int, habitName: String, habitWhy: String, shouldShowWhy: Boolean) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "habit_reminders"

        val prefs = context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
        val language = prefs.getString("language", "en") ?: "en"

        val channelName = when (language) {
            "de" -> "Gewohnheiten Erinnerungen"
            "ka" -> "ჩვევების შეხსენებები"
            "zh" -> "习惯提醒"
            "fr" -> "Rappels d'habitudes"
            "ru" -> "Напоминания о привычках"
            else -> "Habit Reminders"
        }
        val channelDesc = when (language) {
            "de" -> "Erinnert an noch nicht erledigte Gewohnheiten"
            "ka" -> "შეხსენება შეუსრულებელი ჩვევების შესახებ"
            "zh" -> "提醒尚未完成的习惯"
            "fr" -> "Rappelle les habitudes non complétées"
            "ru" -> "Напоминает о невыполненных привычках"
            else -> "Reminds you of pending habits"
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = channelDesc
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            habitId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = when (language) {
            "de" -> "Zeit für deine Gewohnheit! 🚀"
            "ka" -> "დროა თქვენი ჩვევისთვის! 🚀"
            "zh" -> "该完成你的习惯了！🚀"
            "fr" -> "C'est l'heure de votre habitude ! 🚀"
            "ru" -> "Время для привычки! 🚀"
            else -> "Time for your habit! 🚀"
        }
        val text = if (shouldShowWhy && habitWhy.isNotBlank()) {
            when (language) {
                "de" -> "Dein „Warum“: „$habitWhy“"
                "ka" -> "შენი „რატომ“: „$habitWhy“"
                "zh" -> "你的“为什么”：“$habitWhy”"
                "fr" -> "Votre « Pourquoi » : « $habitWhy »"
                "ru" -> "Ваше «Зачем»: «$habitWhy»"
                else -> "Your 'Why': \"$habitWhy\""
            }
        } else {
            when (language) {
                "de" -> "Hast du '$habitName' heute schon erledigt? Bleib dran!"
                "ka" -> "შეასრულეთ '$habitName' დღეს? განაგრძეთ!"
                "zh" -> "今天完成“$habitName”了吗？坚持下去！"
                "fr" -> "Avez-vous complété '$habitName' aujourd'hui ? Continuez !"
                "ru" -> "Вы уже выполнили «$habitName» сегодня? Продолжайте в том же духе!"
                else -> "Did you complete '$habitName' today? Keep it up!"
            }
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()

        notificationManager.notify(habitId, notification)
    }

    private fun showNotification(context: Context, pendingCount: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "habit_reminders"

        val prefs = context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
        val language = prefs.getString("language", "en") ?: "en"

        val channelName = when (language) {
            "de" -> "Gewohnheiten Erinnerungen"
            "ka" -> "ჩვევების შეხსენებები"
            "zh" -> "习惯提醒"
            "fr" -> "Rappels d'habitudes"
            "ru" -> "Напоминания о привычках"
            else -> "Habit Reminders"
        }
        val channelDesc = when (language) {
            "de" -> "Erinnert an noch nicht erledigte Gewohnheiten"
            "ka" -> "შეხსენება შეუსრულებელი ჩვევების შესახებ"
            "zh" -> "提醒尚未完成的习惯"
            "fr" -> "Rappelle les habitudes non complétées"
            "ru" -> "Напоминает о невыполненных привычках"
            else -> "Reminds you of pending habits"
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = channelDesc
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            99,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = when (language) {
            "de" -> "Vergiss deine Habits nicht! 🚀"
            "ka" -> "არ დაგავიწყდეთ თქვენი ჩვევები! 🚀"
            "zh" -> "别忘了你的习惯！🚀"
            "fr" -> "N'oubliez pas vos habitudes ! 🚀"
            "ru" -> "Не забудьте о своих привычках! 🚀"
            else -> "Don't forget your habits! 🚀"
        }
        val text = when (language) {
            "de" -> "Du hast heute noch $pendingCount Gewohnheit(en) offen. Bleib dran!"
            "ka" -> "დღეს ჯერ კიდევ გაქვთ $pendingCount ჩვევა შესასრულებელი. განაგრძეთ!"
            "zh" -> "你今天还有 $pendingCount 个习惯待完成。加油！"
            "fr" -> "Il vous reste $pendingCount habitude(s) à accomplir aujourd'hui. Continuez !"
            "ru" -> "На сегодня ${ruPlural(pendingCount, "осталась", "остались", "осталось")} $pendingCount ${ruPlural(pendingCount, "привычка", "привычки", "привычек")}. Продолжайте!"
            else -> "You still have $pendingCount habit(s) pending today. Keep going!"
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()

        notificationManager.notify(101, notification)
    }
}
