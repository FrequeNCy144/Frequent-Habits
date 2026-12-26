package com.example.data

import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.*
import java.util.concurrent.ConcurrentHashMap

object HabitCalculationEngine {

    private val epochDaysCache = ConcurrentHashMap<String, Int>()

    fun dateToEpochDaysFast(dateStr: String): Int {
        return epochDaysCache.getOrPut(dateStr) {
            try {
                val parts = dateStr.split("-")
                if (parts.size == 3) {
                    val year = parts[0].toInt()
                    val month = parts[1].toInt()
                    val day = parts[2].toInt()
                    LocalDate.of(year, month, day).toEpochDay().toInt()
                } else {
                    0
                }
            } catch (e: Exception) {
                0
            }
        }
    }

    fun millisToEpochDays(millis: Long): Int {
        return try {
            val instant = java.time.Instant.ofEpochMilli(millis)
            val zoneId = ZoneId.systemDefault()
            instant.atZone(zoneId).toLocalDate().toEpochDay().toInt()
        } catch (e: Exception) {
            (millis / 86400000L).toInt()
        }
    }
    fun calculateStreak(
        habit: Habit,
        logs: List<HabitLog>,
        targetDateStr: String? = null,
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
    ): Pair<Int, Int> {
        val result = calculateStreakDetailed(habit, logs, targetDateStr, pendingWindowDays)
        return result.currentStreak to result.longestStreak
    }

    fun calculateStreakDetailed(
        habit: Habit,
        logs: List<HabitLog>,
        targetDateStr: String? = null,
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
    ): HabitStreakResult {
        val validStartMillis = if (habit.startDate > 946684800000L) {
            habit.startDate
        } else if (habit.createdAt > 946684800000L) {
            habit.createdAt
        } else {
            EffectiveDateHelper.todayEpochMillisNoon()
        }
        val startSdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val startSdfStr = startSdf.format(Date(validStartMillis))

        val targetMaxDateStr = targetDateStr ?: "9999-12-31"
        val habitLogs = logs.filter { it.habitId == habit.id && it.date >= startSdfStr && it.date <= targetMaxDateStr }

        val completedDates = mutableSetOf<String>()
        val pausedDates = mutableSetOf<String>()
        val failedDates = mutableSetOf<String>()
        habitLogs.forEach { log ->
            if (log.isPaused) {
                pausedDates.add(log.date)
            }
            if (log.value == -1f) {
                failedDates.add(log.date)
            }
            val isCompleted = isLogCompleted(habit, log)
            if (isCompleted && !log.isPaused) {
                completedDates.add(log.date)
            }
        }

        val periodicResult = PeriodicStreakCalculator.calculatePeriodicStreakDetailed(
            habit = habit,
            logs = logs,
            validStartMillis = validStartMillis,
            targetDateStr = targetDateStr,
            completedDates = completedDates,
            failedDates = failedDates,
            pausedDates = pausedDates,
            pendingWindowDays = pendingWindowDays
        )
        if (periodicResult != null) {
            return periodicResult
        }

        val actualTodayEpoch = EffectiveDateHelper.todayEpochDay().toInt()
        val targetEpoch = if (targetDateStr != null) dateToEpochDaysFast(targetDateStr) else actualTodayEpoch
        val todayEpoch = targetEpoch.coerceAtMost(actualTodayEpoch)
        val startEpoch = millisToEpochDays(validStartMillis)

        if (startEpoch > todayEpoch) return HabitStreakResult(0, 0, false)

        val logsByDate = habitLogs.associateBy { it.date }
        val completedEpochDays = completedDates.map { dateToEpochDaysFast(it) }.toSet()
        val pausedEpochDays = pausedDates.map { dateToEpochDaysFast(it) }.toSet()

        val getDayStr = { ep: Int ->
            val localDate = LocalDate.ofEpochDay(ep.toLong())
            String.format(Locale.US, "%04d-%02d-%02d", localDate.year, localDate.monthValue, localDate.dayOfMonth)
        }
        val refTodayStr = getDayStr(todayEpoch)

        var hasPendingPastDays = false
        var longest = 0
        var tempStreak = 0

        for (d in startEpoch..todayEpoch) {
            val dStr = getDayStr(d)
            val isScheduled = isHabitActiveOnDate(habit, dStr, habitLogs, refTodayStr)
            val isBonus = !isScheduled && HabitScheduleExceptionHelper.isBonusOnDate(habit, dStr)
            if ((!isScheduled && !isBonus) || pausedEpochDays.contains(d)) {
                continue
            }

            val successful = completedEpochDays.contains(d) ||
                HabitSchedulePackageCHelper.isAutoDeferralDateCompleted(habit, dStr, logsByDate[dStr], habitLogs, refTodayStr)

            if (isBonus && !successful) {
                continue
            }

            if (successful) {
                tempStreak++
                if (tempStreak > longest) longest = tempStreak
            } else {
                val status = getLogStatus(
                    habit = habit,
                    log = logsByDate[dStr],
                    dateStr = dStr,
                    startSdfStr = startSdfStr,
                    todayStr = refTodayStr,
                    isWeeklyTargetReached = false,
                    logs = habitLogs,
                    pendingWindowDays = pendingWindowDays
                )
                if (status == "PENDING") {
                    if (d < todayEpoch) {
                        hasPendingPastDays = true
                    }
                } else {
                    tempStreak = 0
                }
            }
        }

        var currentStreak = 0
        var cursor = todayEpoch
        var continueChecking = true

        while (continueChecking && cursor >= startEpoch) {
            val dStr = getDayStr(cursor)
            val isScheduled = isHabitActiveOnDate(habit, dStr, habitLogs, refTodayStr)
            val isBonus = !isScheduled && HabitScheduleExceptionHelper.isBonusOnDate(habit, dStr)
            if ((!isScheduled && !isBonus) || pausedEpochDays.contains(cursor)) {
                cursor--
                continue
            }

            val successful = completedEpochDays.contains(cursor) ||
                HabitSchedulePackageCHelper.isAutoDeferralDateCompleted(habit, dStr, logsByDate[dStr], habitLogs, refTodayStr)

            if (isBonus) {
                if (successful) currentStreak++
                cursor--
                continue
            }

            if (successful) {
                currentStreak++
                cursor--
            } else {
                val status = getLogStatus(
                    habit = habit,
                    log = logsByDate[dStr],
                    dateStr = dStr,
                    startSdfStr = startSdfStr,
                    todayStr = refTodayStr,
                    isWeeklyTargetReached = false,
                    logs = habitLogs,
                    pendingWindowDays = pendingWindowDays
                )
                if (status == "PENDING") {
                    cursor--
                } else {
                    continueChecking = false
                }
            }
        }

        return HabitStreakResult(currentStreak, longest, hasPendingPastDays)
    }

    fun calculateTotalStrength(
        habits: List<Habit>,
        logs: List<HabitLog>,
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
    ): Int {
        if (habits.isEmpty()) return 0
        val strengths = habits.map { calculateHabitStrength(it, logs, pendingWindowDays = pendingWindowDays) }
        return strengths.average().toInt().coerceIn(0, 100)
    }

    fun calculateHabitStrength(
        habit: Habit,
        logs: List<HabitLog>,
        todayStr: String? = null,
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
    ): Int {
        return com.example.data.calculateHabitStrength(habit, logs, todayStr, pendingWindowDays)
    }

    fun calculateCompletionRate(
        habit: Habit,
        logs: List<HabitLog>,
        todayStr: String? = null,
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
    ): Int {
        return HabitCompletionCalculators.calculateCompletionRate(habit, logs, todayStr, pendingWindowDays)
    }

    fun getCompletedLogsCount(habit: Habit, logs: List<HabitLog>, period: String, referenceTimeMs: Long? = null): Int {
        return HabitCompletionCalculators.getCompletedLogsCount(habit, logs, period, referenceTimeMs)
    }

    fun calculatePerfectDaysStats(
        habits: List<Habit>,
        logs: List<HabitLog>,
        targetDateStr: String? = null,
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
    ): PerfectDaysStats {
        return StreakCalculator.calculate(habits, logs, targetDateStr = targetDateStr, pendingWindowDays = pendingWindowDays)
    }

    fun calculateTotalAchievedValue(habit: Habit, logs: List<HabitLog>): Float {
        if (habit.isNegative) {
            return ChallengeCalculationEngine.calculateTotalAchieved(habit, logs)
        }
        val habitLogs = logs.filter { it.habitId == habit.id }
        if (habit.type == "NUMBER" || habit.type == "NUMERICAL") {
            return habitLogs.filter { it.value > 0f && !it.isPaused }.sumOf { it.value.toDouble() }.toFloat()
        }
        return habitLogs.count { isLogCompleted(habit, it) }.toFloat()
    }

    fun isGoalTargetReached(habit: Habit, logs: List<HabitLog>): Boolean {
        return ChallengeCalculationEngine.isGoalTargetReached(habit, logs)
    }
}
