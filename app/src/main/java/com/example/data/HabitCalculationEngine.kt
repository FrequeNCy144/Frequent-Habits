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
    fun calculateStreak(habit: Habit, logs: List<HabitLog>, targetDateStr: String? = null): Pair<Int, Int> {
        // Return (currentStreak, longestStreak)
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
        if (habitLogs.isEmpty()) return 0 to 0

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

        val periodicResult = PeriodicStreakCalculator.calculatePeriodicStreak(
            habit = habit,
            logs = logs,
            validStartMillis = validStartMillis,
            targetDateStr = targetDateStr,
            completedDates = completedDates,
            failedDates = failedDates,
            pausedDates = pausedDates
        )
        if (periodicResult != null) {
            return periodicResult
        }

        val actualTodayEpoch = EffectiveDateHelper.todayEpochDay().toInt()
        val targetEpoch = if (targetDateStr != null) dateToEpochDaysFast(targetDateStr) else actualTodayEpoch
        val todayEpoch = targetEpoch.coerceAtMost(actualTodayEpoch)
        val startEpoch = millisToEpochDays(validStartMillis)

        if (startEpoch > todayEpoch) return 0 to 0

        val completedEpochDays = completedDates.map { dateToEpochDaysFast(it) }.toSet()
        val pausedEpochDays = pausedDates.map { dateToEpochDaysFast(it) }.toSet()

        val getDayStr = { ep: Int ->
            val localDate = java.time.LocalDate.ofEpochDay(ep.toLong())
            String.format(Locale.US, "%04d-%02d-%02d", localDate.year, localDate.monthValue, localDate.dayOfMonth)
        }

        var longest = 0
        var tempStreak = 0

        for (d in startEpoch..todayEpoch) {
            val dStr = getDayStr(d)
            val isScheduled = isHabitActiveOnDate(habit, dStr, habitLogs)
            val isBonus = !isScheduled && HabitScheduleExceptionHelper.isBonusOnDate(habit, dStr)
            if ((!isScheduled && !isBonus) || pausedEpochDays.contains(d)) {
                continue
            }

            val successful = completedEpochDays.contains(d)

            if (isBonus && !successful) {
                continue
            }

            if (successful) {
                tempStreak++
                if (tempStreak > longest) longest = tempStreak
            } else {
                tempStreak = 0
            }
        }

        // Current streak backwards
        var currentStreak = 0
        var cursor = todayEpoch
        var continueChecking = true

        while (continueChecking && cursor >= startEpoch) {
            val dStr = getDayStr(cursor)
            val isScheduled = isHabitActiveOnDate(habit, dStr, habitLogs)
            val isBonus = !isScheduled && HabitScheduleExceptionHelper.isBonusOnDate(habit, dStr)
            if ((!isScheduled && !isBonus) || pausedEpochDays.contains(cursor)) {
                cursor--
                continue
            }

            val successful = completedEpochDays.contains(cursor)

            if (isBonus) {
                if (successful) currentStreak++
                cursor--
                continue
            }

            if (successful) {
                currentStreak++
                cursor--
            } else {
                if (cursor == todayEpoch) {
                    // Check yesterday (and skip inactive / uncompleted bonus days)
                    var prev = cursor - 1
                    var prevStr = getDayStr(prev)
                    while (prev >= startEpoch) {
                        val prevSched = isHabitActiveOnDate(habit, prevStr, habitLogs)
                        val prevBonusDone = !prevSched && HabitScheduleExceptionHelper.isBonusOnDate(habit, prevStr) &&
                            completedEpochDays.contains(prev)
                        if ((prevSched || prevBonusDone) && !pausedEpochDays.contains(prev)) break
                        prev--
                        if (prev >= startEpoch) {
                            prevStr = getDayStr(prev)
                        }
                    }

                    val yesterdaySuccessful = if (prev >= startEpoch) {
                        completedEpochDays.contains(prev)
                    } else {
                        false
                    }

                    if (yesterdaySuccessful && prev >= startEpoch) {
                        cursor = prev
                    } else {
                        continueChecking = false
                    }
                } else {
                    continueChecking = false
                }
            }
        }

        return currentStreak to longest
    }

    fun calculateTotalStrength(habits: List<Habit>, logs: List<HabitLog>): Int {
        if (habits.isEmpty()) return 0
        // Calculate average strength score of all habits
        val strengths = habits.map { calculateHabitStrength(it, logs) }
        return strengths.average().toInt().coerceIn(0, 100)
    }

    fun calculateHabitStrength(habit: Habit, logs: List<HabitLog>, todayStr: String? = null): Int {
        return com.example.data.calculateHabitStrength(habit, logs, todayStr)
    }

    fun calculateCompletionRate(habit: Habit, logs: List<HabitLog>, todayStr: String? = null): Int {
        return HabitCompletionCalculators.calculateCompletionRate(habit, logs, todayStr)
    }

    fun getCompletedLogsCount(habit: Habit, logs: List<HabitLog>, period: String, referenceTimeMs: Long? = null): Int {
        return HabitCompletionCalculators.getCompletedLogsCount(habit, logs, period, referenceTimeMs)
    }

    fun calculatePerfectDaysStats(habits: List<Habit>, logs: List<HabitLog>, targetDateStr: String? = null): PerfectDaysStats {
        return StreakCalculator.calculate(habits, logs, targetDateStr = targetDateStr)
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
