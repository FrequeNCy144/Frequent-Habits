package com.example.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

object PeriodicStreakCalculator {

    fun calculatePeriodicStreak(
        habit: Habit,
        logs: List<HabitLog>,
        validStartMillis: Long,
        targetDateStr: String?,
        completedDates: Set<String>,
        failedDates: Set<String>,
        pausedDates: Set<String>
    ): Pair<Int, Int>? {
        if (habit.frequency != "TIMES_WEEKLY" && habit.frequency != "TIMES_MONTHLY" && habit.frequency != "TIMES_YEARLY") {
            return null
        }

        val defaultTarget = when (habit.frequency) {
            "TIMES_WEEKLY" -> 3
            "TIMES_MONTHLY" -> 15
            else -> 50
        }
        val targetTimes = habit.getPeriodicTargetCount(defaultTarget)
        val today = if (targetDateStr != null) {
            try { LocalDate.parse(targetDateStr) } catch (e: Exception) { LocalDate.now() }
        } else LocalDate.now()

        val habitStartDate = try {
            Instant.ofEpochMilli(validStartMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        } catch (e: Exception) {
            today
        }

        if (habitStartDate.isAfter(today)) return 0 to 0

        var longestStreak = 0
        var tempStreak = 0
        var currDate = habitStartDate
        val daysSuccessMap = mutableMapOf<LocalDate, Boolean>()
        val isCalendar = habit.isCalendarPeriodicMode()

        while (!currDate.isAfter(today)) {
            val startOfWindow = when (habit.frequency) {
                "TIMES_WEEKLY" -> if (isCalendar) currDate.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY)) else currDate.minusDays(6)
                "TIMES_MONTHLY" -> if (isCalendar) currDate.withDayOfMonth(1) else currDate.minusDays(29)
                else -> if (isCalendar) currDate.withDayOfYear(1) else currDate.minusDays(364)
            }
            val effectiveStart = if (startOfWindow.isBefore(habitStartDate)) habitStartDate else startOfWindow

            if (habit.type == "NUMBER" && habit.isAggregateSum) {
                val startStr = effectiveStart.toString()
                val endStr = currDate.toString()
                val habitLogsInWindow = logs.filter { l ->
                    l.habitId == habit.id && l.date >= startStr && l.date <= endStr
                }
                val effectiveNumericTarget = habit.targetValue
                val windowSum = habitLogsInWindow.filter { !it.isPaused }.sumOf { it.value.toDouble() }.toFloat()
                val isSuccess = if (habit.isNegative) {
                    windowSum <= effectiveNumericTarget
                } else {
                    windowSum >= effectiveNumericTarget
                }
                daysSuccessMap[currDate] = isSuccess
            } else {
                val effectiveTarget = targetTimes

                var completedInWindow = 0
                var pausedInWindow = 0
                var dDate = effectiveStart
                while (!dDate.isAfter(currDate)) {
                    val dayStr = dDate.toString()
                    if (pausedDates.contains(dayStr)) {
                        pausedInWindow++
                    } else if (habit.isNegative) {
                        if (!failedDates.contains(dayStr)) {
                            completedInWindow++
                        }
                    } else {
                        if (completedDates.contains(dayStr)) completedInWindow++
                    }
                    dDate = dDate.plusDays(1)
                }
                val adjustedTarget = (effectiveTarget - pausedInWindow).coerceAtLeast(1)
                val isSuccess = completedInWindow >= adjustedTarget
                daysSuccessMap[currDate] = isSuccess
            }

            if (daysSuccessMap[currDate] == true) {
                tempStreak++
                if (tempStreak > longestStreak) longestStreak = tempStreak
            } else {
                if (currDate != today) {
                    tempStreak = 0
                }
            }
            currDate = currDate.plusDays(1)
        }

        var currentStreak = 0
        val startFrom = if (daysSuccessMap[today] == true) today else today.minusDays(1)
        var checkDate = startFrom
        while (!checkDate.isBefore(habitStartDate) && daysSuccessMap[checkDate] == true) {
            currentStreak++
            checkDate = checkDate.minusDays(1)
        }

        return currentStreak to longestStreak
    }
}
