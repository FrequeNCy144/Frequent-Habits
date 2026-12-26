package com.example.ui

import com.example.data.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class PeriodicUiMetrics(
    val isWeeklyTargetReached: Boolean = false,
    val weeklyLoggedCount: Int = 0,
    val weeklyTargetCount: Int = 0,
    val isWeeklyNumeric: Boolean = false,
    val weeklySum: Float = 0f,
    val isMonthlyTargetReached: Boolean = false,
    val monthlyLoggedCount: Int = 0,
    val monthlyTargetCount: Int = 0,
    val isMonthlyNumeric: Boolean = false,
    val monthlySum: Float = 0f,
    val isYearlyTargetReached: Boolean = false,
    val yearlyLoggedCount: Int = 0,
    val yearlyTargetCount: Int = 0,
    val isYearlyNumeric: Boolean = false,
    val yearlySum: Float = 0f,
    val isCustomTargetReached: Boolean = false,
    val customLoggedCount: Int = 0,
    val customTargetCount: Int = 0,
    val isCustomNumeric: Boolean = false,
    val customSum: Float = 0f,
    val updatedStatus: String? = null
) {
    val isAnyTargetReached: Boolean
        get() = isWeeklyTargetReached || isMonthlyTargetReached || isYearlyTargetReached || isCustomTargetReached
}

object HabitPeriodicUiHelper {

    fun evaluate(
        habit: Habit,
        logs: List<HabitLog>,
        date: String,
        log: HabitLog?,
        isPaused: Boolean,
        isPastDate: Boolean,
        inPendingWindow: Boolean,
        actualTodayDate: LocalDate,
        actualTodayStr: String,
        pendingWindowDays: Int
    ): PeriodicUiMetrics {
        if (!habit.isPeriodicFrequency()) return PeriodicUiMetrics()

        val curDate = try { LocalDate.parse(date) } catch (_: Exception) { EffectiveDateHelper.today() }
        val isCalendar = habit.isCalendarPeriodicMode()
        val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
        val habitStartDate = try {
            Instant.ofEpochMilli(validStartMillis.coerceAtLeast(946684800000L))
                .atZone(ZoneId.systemDefault()).toLocalDate()
        } catch (_: Exception) { curDate }

        val clampEnd = if (curDate.isAfter(actualTodayDate)) curDate else actualTodayDate
        val win = habit.resolvePeriodicWindow(
            curDate = curDate,
            habitStartDate = habitStartDate,
            isCalendar = isCalendar,
            todayDate = clampEnd
        )
        val startStr = win.windowStart.toString()
        val endStr = win.windowEnd.toString()
        val habitLogsInWindow = logs.filter { l ->
            l.habitId == habit.id && l.date >= startStr && l.date <= endStr
        }

        val isNumericAggregate = habit.type == "NUMBER" && habit.isAggregateSum
        var targetReached = false
        var loggedCount = 0
        var targetCount = 0
        var numericSum = 0f
        var updatedStatus: String? = null

        if (isNumericAggregate) {
            val effectiveTarget = habit.targetValue
            numericSum = habitLogsInWindow.filter { !it.isPaused && it.value > 0f }.sumOf { it.value.toDouble() }.toFloat()
            val hasAnyCheckIn = habitLogsInWindow.any { !it.isPaused && (it.value > 0f || it.value == -2f) }
            val hasExplicitFail = habitLogsInWindow.any { !it.isPaused && it.value == -1f }
            targetReached = if (habit.isNegative) {
                hasAnyCheckIn && !hasExplicitFail && numericSum <= effectiveTarget
            } else {
                numericSum >= effectiveTarget
            }
            val isExplicitFail = log != null && log.value == -1f && !isPaused
            updatedStatus = when {
                isPaused -> "PAUSED"
                isExplicitFail -> "FAILED"
                habit.isNegative -> when {
                    log != null && (log.value == -2f || log.value > 0f) ->
                        if (log.value > effectiveTarget || numericSum > effectiveTarget) "FAILED" else "SUCCESS"
                    numericSum > effectiveTarget -> "FAILED"
                    isPastDate && !inPendingWindow && !targetReached -> "INACTIVE"
                    else -> "PENDING"
                }
                else -> {
                    val evalStatus = PeriodicStreakCalculator.evaluatePositiveAggregatePeriodStatus(
                        habit = habit,
                        log = log,
                        dateStr = date,
                        todayStr = actualTodayStr,
                        logs = logs,
                        pendingWindowDays = pendingWindowDays
                    )
                    if (evalStatus == "REST" && log?.value != -3f) "PENDING" else evalStatus
                }
            }
        } else {
            val defaultTarget = when (habit.frequency) {
                "TIMES_WEEKLY" -> 3
                "TIMES_MONTHLY" -> 15
                HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> 5
                else -> 50
            }
            targetCount = habit.getPeriodicTargetCount(defaultTarget)
            val pausedInWindow = habitLogsInWindow.count { it.isPaused }
            loggedCount = habitLogsInWindow.count { !it.isPaused && isLogCompleted(habit, it) }
            val adjustedTarget = (targetCount - pausedInWindow).coerceAtLeast(1)
            targetReached = loggedCount >= adjustedTarget
        }

        return when (habit.frequency) {
            "TIMES_WEEKLY" -> PeriodicUiMetrics(
                isWeeklyTargetReached = targetReached,
                weeklyLoggedCount = loggedCount,
                weeklyTargetCount = targetCount,
                isWeeklyNumeric = isNumericAggregate,
                weeklySum = numericSum,
                updatedStatus = updatedStatus
            )
            "TIMES_MONTHLY" -> PeriodicUiMetrics(
                isMonthlyTargetReached = targetReached,
                monthlyLoggedCount = loggedCount,
                monthlyTargetCount = targetCount,
                isMonthlyNumeric = isNumericAggregate,
                monthlySum = numericSum,
                updatedStatus = updatedStatus
            )
            "TIMES_YEARLY" -> PeriodicUiMetrics(
                isYearlyTargetReached = targetReached,
                yearlyLoggedCount = loggedCount,
                yearlyTargetCount = targetCount,
                isYearlyNumeric = isNumericAggregate,
                yearlySum = numericSum,
                updatedStatus = updatedStatus
            )
            else -> PeriodicUiMetrics(
                isCustomTargetReached = targetReached,
                customLoggedCount = loggedCount,
                customTargetCount = targetCount,
                isCustomNumeric = isNumericAggregate,
                customSum = numericSum,
                updatedStatus = updatedStatus
            )
        }
    }
}
