package com.example.ui.screens.stats

import com.example.data.EffectiveDateHelper
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.data.HabitScheduleExceptionHelper
import com.example.data.PendingWindowPreferences
import com.example.data.PeriodicStreakCalculator
import com.example.data.getLogStatus
import com.example.data.isHabitActiveOnDate

data class SuccessRateStats(
    val doneCount: Int = 0,
    val missedCount: Int = 0,
    val skippedCount: Int = 0,
    val restCount: Int = 0,
    val totalCount: Int = 0
)

fun calculateHabitSuccessStatsForPeriod(
    habit: Habit,
    logs: List<HabitLog>,
    periodIndex: Int, // 0 = Week, 1 = Month, 2 = Year, 3 = Total
    pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays(),
    todayStr: String = EffectiveDateHelper.todayString()
): SuccessRateStats {
    val today = try { java.time.LocalDate.parse(todayStr) } catch (_: Exception) { EffectiveDateHelper.today() }

    val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
    val rawHabitStartDate = java.time.Instant.ofEpochMilli(validStartMillis.coerceAtLeast(946684800000L))
        .atZone(java.time.ZoneId.systemDefault())
        .toLocalDate()
    val habitStartDate = if (rawHabitStartDate.isBefore(today.minusYears(5))) today.minusYears(5) else rawHabitStartDate
    val startSdfStr = habitStartDate.toString()

    val startDate = when (periodIndex) {
        0 -> { // This Week
            val dayOfWeek = today.dayOfWeek.value
            val weekStart = today.minusDays((dayOfWeek - 1).toLong())
            if (weekStart.isBefore(habitStartDate)) habitStartDate else weekStart
        }
        1 -> { // This Month
            val monthStart = today.withDayOfMonth(1)
            if (monthStart.isBefore(habitStartDate)) habitStartDate else monthStart
        }
        2 -> { // This Year
            val yearStart = today.withDayOfYear(1)
            if (yearStart.isBefore(habitStartDate)) habitStartDate else yearStart
        }
        else -> habitStartDate
    }

    if (startDate.isAfter(today)) {
        return SuccessRateStats()
    }

    val habitLogs = logs.filter { it.habitId == habit.id }
    val logsByDate = habitLogs.associateBy { it.date }
    val isPeriodic = PeriodicStreakCalculator.isPeriodicHabit(habit)

    var done = 0
    var missed = 0
    var skipped = 0
    var rest = 0

    var current = startDate
    while (!current.isAfter(today)) {
        val dateStr = current.toString()
        val isActive = isHabitActiveOnDate(habit, dateStr, habitLogs, todayStr)
        val isBonus = !isActive && HabitScheduleExceptionHelper.isBonusOnDate(habit, dateStr)
        if (isActive || isBonus) {
            val log = logsByDate[dateStr]
            val status = if (isPeriodic && isActive) {
                val isMet = PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, dateStr, habitLogs, todayStr)
                val isOptional = PeriodicStreakCalculator.isPeriodicBufferDay(habit, dateStr, habitLogs, todayStr)
                if (dateStr == todayStr && (log == null || log.value == 0f || log.value == -3f) && !isMet && isOptional) {
                    "INACTIVE"
                } else {
                    getLogStatus(habit, log, dateStr, startSdfStr, todayStr, isMet, habitLogs, pendingWindowDays = pendingWindowDays)
                }
            } else {
                getLogStatus(habit, log, dateStr, startSdfStr, todayStr, logs = habitLogs, pendingWindowDays = pendingWindowDays)
            }
            when (status) {
                "SUCCESS" -> done++
                "FAILED" -> missed++
                "PAUSED" -> skipped++
                "REST" -> if (log?.value == -3f) rest++
            }
        }
        current = current.plusDays(1)
    }

    val total = done + missed + skipped + rest
    return SuccessRateStats(done, missed, skipped, rest, total)
}

fun calculateOverallSuccessStats(
    allHabits: List<Habit>,
    allLogs: List<HabitLog>,
    periodIndex: Int = 0, // 0 = Week, 1 = Month, 2 = Year, 3 = Total
    pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays(),
    todayStr: String = EffectiveDateHelper.todayString()
): SuccessRateStats {
    val activeHabits = allHabits.filter { !it.isArchived }
    if (activeHabits.isEmpty()) return SuccessRateStats()

    var totalDone = 0
    var totalMissed = 0
    var totalSkipped = 0
    var totalRest = 0

    activeHabits.forEach { habit ->
        val habitStats = calculateHabitSuccessStatsForPeriod(habit, allLogs, periodIndex, pendingWindowDays, todayStr)
        totalDone += habitStats.doneCount
        totalMissed += habitStats.missedCount
        totalSkipped += habitStats.skippedCount
        totalRest += habitStats.restCount
    }

    val total = totalDone + totalMissed + totalSkipped + totalRest
    return SuccessRateStats(totalDone, totalMissed, totalSkipped, totalRest, total)
}
