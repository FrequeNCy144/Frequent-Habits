package com.example.data

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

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
            try { LocalDate.parse(targetDateStr) } catch (e: Exception) { EffectiveDateHelper.today() }
        } else EffectiveDateHelper.today()

        val habitStartDate = try {
            Instant.ofEpochMilli(validStartMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        } catch (e: Exception) {
            today
        }

        if (habitStartDate.isAfter(today)) return 0 to 0

        val isCalendar = habit.isCalendarPeriodicMode()
        val habitLogs = logs.filter { it.habitId == habit.id }

        if (isCalendar) {
            return calculateCalendarPeriodicStreak(
                habit = habit,
                habitLogs = habitLogs,
                habitStartDate = habitStartDate,
                today = today,
                targetTimes = targetTimes,
                completedDates = completedDates,
                failedDates = failedDates,
                pausedDates = pausedDates
            )
        }

        var longestStreak = 0
        var tempStreak = 0
        var currDate = habitStartDate
        val daysSuccessMap = mutableMapOf<LocalDate, Boolean>()

        while (!currDate.isAfter(today)) {
            val currStr = currDate.toString()
            if (pausedDates.contains(currStr)) {
                currDate = currDate.plusDays(1)
                continue
            }

            val startOfWindow = when (habit.frequency) {
                "TIMES_WEEKLY" -> currDate.minusDays(6)
                "TIMES_MONTHLY" -> currDate.minusDays(29)
                else -> currDate.minusDays(364)
            }
            val effectiveStart = if (startOfWindow.isBefore(habitStartDate)) habitStartDate else startOfWindow

            if (habit.type == "NUMBER" && habit.isAggregateSum) {
                val startStr = effectiveStart.toString()
                val endStr = currStr
                val habitLogsInWindow = habitLogs.filter { l ->
                    l.date >= startStr && l.date <= endStr
                }
                val effectiveNumericTarget = habit.targetValue
                val windowSum = habitLogsInWindow.filter { !it.isPaused && it.value > 0f }.sumOf { it.value.toDouble() }.toFloat()
                val isSuccess = if (habit.isNegative) {
                    val hasAnyCheckIn = habitLogsInWindow.any { !it.isPaused && (it.value > 0f || it.value == -2f) }
                    val hasExplicitFail = habitLogsInWindow.any { !it.isPaused && it.value == -1f }
                    hasAnyCheckIn && !hasExplicitFail && windowSum <= effectiveNumericTarget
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
                    } else if (completedDates.contains(dayStr)) {
                        completedInWindow++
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
        var checkDate = today
        if (pausedDates.contains(today.toString()) || daysSuccessMap[today] != true) {
            checkDate = today.minusDays(1)
            while (!checkDate.isBefore(habitStartDate) && pausedDates.contains(checkDate.toString())) {
                checkDate = checkDate.minusDays(1)
            }
        }
        while (!checkDate.isBefore(habitStartDate)) {
            val checkStr = checkDate.toString()
            if (pausedDates.contains(checkStr)) {
                checkDate = checkDate.minusDays(1)
                continue
            }
            if (daysSuccessMap[checkDate] == true) {
                currentStreak++
                checkDate = checkDate.minusDays(1)
            } else {
                break
            }
        }

        return currentStreak to longestStreak
    }

    private fun calculateCalendarPeriodicStreak(
        habit: Habit,
        habitLogs: List<HabitLog>,
        habitStartDate: LocalDate,
        today: LocalDate,
        targetTimes: Int,
        completedDates: Set<String>,
        failedDates: Set<String>,
        pausedDates: Set<String>
    ): Pair<Int, Int> {
        var tempStreak = 0
        var longestStreak = 0
        var periodCursor = habitStartDate

        while (!periodCursor.isAfter(today)) {
            val (periodStart, periodEnd) = when (habit.frequency) {
                "TIMES_WEEKLY" -> periodCursor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) to
                    periodCursor.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
                "TIMES_MONTHLY" -> periodCursor.withDayOfMonth(1) to
                    periodCursor.withDayOfMonth(periodCursor.lengthOfMonth())
                else -> periodCursor.withDayOfYear(1) to
                    periodCursor.withMonth(12).withDayOfMonth(31)
            }
            val effectiveStart = if (periodStart.isBefore(habitStartDate)) habitStartDate else periodStart
            val effectiveEnd = if (periodEnd.isAfter(today)) today else periodEnd
            val isFinished = periodEnd.isBefore(today)

            var unpausedDays = 0
            var pausedInPeriod = 0
            var completedInPeriod = 0
            var d = effectiveStart
            while (!d.isAfter(effectiveEnd)) {
                val dStr = d.toString()
                if (pausedDates.contains(dStr)) {
                    pausedInPeriod++
                } else {
                    unpausedDays++
                    if (completedDates.contains(dStr)) completedInPeriod++
                }
                d = d.plusDays(1)
            }

            if (unpausedDays > 0) {
                val isAggregate = habit.type == "NUMBER" && habit.isAggregateSum
                if (isAggregate) {
                    val startStr = effectiveStart.toString()
                    val endStr = effectiveEnd.toString()
                    val periodLogs = habitLogs.filter { l -> l.date in startStr..endStr && !l.isPaused }
                    val windowSum = periodLogs.filter { it.value > 0f }.sumOf { it.value.toDouble() }.toFloat()
                    val hasAnyCheckIn = periodLogs.any { it.value > 0f || it.value == -2f }
                    val hasExplicitFail = periodLogs.any { it.value == -1f }
                    val succeeded = if (habit.isNegative) {
                        hasAnyCheckIn && !hasExplicitFail && windowSum <= habit.targetValue
                    } else {
                        windowSum >= habit.targetValue
                    }
                    if (succeeded) {
                        tempStreak += unpausedDays
                        if (tempStreak > longestStreak) longestStreak = tempStreak
                    } else if (isFinished || (habit.isNegative && (hasExplicitFail || windowSum > habit.targetValue))) {
                        tempStreak = 0
                    }
                } else {
                    val adjustedTarget = (targetTimes - pausedInPeriod).coerceAtLeast(1)
                    val succeeded = completedInPeriod >= adjustedTarget
                    if (succeeded) {
                        tempStreak += unpausedDays
                        if (tempStreak > longestStreak) longestStreak = tempStreak
                    } else if (isFinished) {
                        tempStreak = 0
                    } else {
                        val missing = (adjustedTarget - completedInPeriod).coerceAtLeast(0)
                        val remainingAfterToday = ChronoUnit.DAYS.between(today, periodEnd).toInt().coerceAtLeast(0)
                        val todayStr = today.toString()
                        val canStillCompleteToday = !pausedDates.contains(todayStr) &&
                            !completedDates.contains(todayStr) &&
                            !failedDates.contains(todayStr)
                        val possibleRemaining = remainingAfterToday + (if (canStillCompleteToday) 1 else 0)
                        if (possibleRemaining < missing) {
                            tempStreak = 0
                        }
                    }
                }
            }

            periodCursor = periodEnd.plusDays(1)
        }

        return tempStreak to longestStreak
    }

    fun isPeriodicTargetSatisfied(habit: Habit, dateStr: String, logs: List<HabitLog>): Boolean {
        if (habit.frequency != "TIMES_WEEKLY" && habit.frequency != "TIMES_MONTHLY" && habit.frequency != "TIMES_YEARLY") {
            return false
        }
        val targetTimes = habit.getPeriodicTargetCount(
            when (habit.frequency) {
                "TIMES_WEEKLY" -> 3
                "TIMES_MONTHLY" -> 15
                else -> 50
            }
        )
        val curDate = try { LocalDate.parse(dateStr) } catch (e: Exception) { EffectiveDateHelper.today() }
        val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
        val habitStartDate = try {
            Instant.ofEpochMilli(validStartMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        } catch (e: Exception) {
            curDate
        }
        if (habitStartDate.isAfter(curDate)) return false

        val isCalendar = habit.isCalendarPeriodicMode()
        val startOfWindow = when (habit.frequency) {
            "TIMES_WEEKLY" -> if (isCalendar) curDate.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY)) else curDate.minusDays(6)
            "TIMES_MONTHLY" -> if (isCalendar) curDate.withDayOfMonth(1) else curDate.minusDays(29)
            else -> if (isCalendar) curDate.withDayOfYear(1) else curDate.minusDays(364)
        }
        val effectiveStart = if (startOfWindow.isBefore(habitStartDate)) habitStartDate else startOfWindow
        val startStr = effectiveStart.toString()
        val endStr = curDate.toString()
        val habitLogsInWindow = logs.filter { l ->
            l.habitId == habit.id && l.date in startStr..endStr
        }

        if (habit.type == "NUMBER" && habit.isAggregateSum) {
            val windowSum = habitLogsInWindow.filter { !it.isPaused && it.value > 0f }.sumOf { it.value.toDouble() }.toFloat()
            return if (habit.isNegative) {
                val hasAnyCheckIn = habitLogsInWindow.any { !it.isPaused && (it.value > 0f || it.value == -2f) }
                val hasExplicitFail = habitLogsInWindow.any { !it.isPaused && it.value == -1f }
                hasAnyCheckIn && !hasExplicitFail && windowSum <= habit.targetValue
            } else {
                windowSum >= habit.targetValue
            }
        }

        val pausedInWindow = habitLogsInWindow.count { it.isPaused }
        val completedInWindow = habitLogsInWindow.count { !it.isPaused && isLogCompleted(habit, it) }
        val adjustedTarget = (targetTimes - pausedInWindow).coerceAtLeast(1)
        return completedInWindow >= adjustedTarget
    }

    fun isPeriodicTargetSatisfiedWithoutDate(habit: Habit, dateStr: String, logs: List<HabitLog>): Boolean {
        if (!isPeriodicHabit(habit)) return false
        if (habit.type == "NUMBER" && habit.isAggregateSum && !habit.isNegative) return false
        val logsWithoutDate = logs.filter { !(it.habitId == habit.id && it.date == dateStr) }
        return isPeriodicTargetSatisfied(habit, dateStr, logsWithoutDate)
    }

    fun isPeriodicHabit(habit: Habit): Boolean {
        return habit.frequency == "TIMES_WEEKLY" ||
            habit.frequency == "TIMES_MONTHLY" ||
            habit.frequency == "TIMES_YEARLY"
    }

    fun isPeriodicBufferDay(habit: Habit, dateStr: String, logs: List<HabitLog>): Boolean {
        if (!isPeriodicHabit(habit)) return false
        if (!isHabitActiveOnDate(habit, dateStr, logs)) return false

        val curDate = try { LocalDate.parse(dateStr) } catch (_: Exception) { EffectiveDateHelper.today() }
        val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
        val habitStartDate = try {
            Instant.ofEpochMilli(validStartMillis.coerceAtLeast(946684800000L)).atZone(ZoneId.systemDefault()).toLocalDate()
        } catch (_: Exception) { curDate }
        if (habitStartDate.isAfter(curDate)) return false

        val todayLog = logs.firstOrNull { it.habitId == habit.id && it.date == dateStr }
        if (todayLog != null) {
            if (todayLog.isPaused || todayLog.value == -1f) return false
            if (isLogCompleted(habit, todayLog)) return false
        }
        if (isPeriodicTargetSatisfied(habit, dateStr, logs)) return false

        val isCalendar = habit.isCalendarPeriodicMode()
        val windowDays = when (habit.frequency) {
            "TIMES_WEEKLY" -> 7L
            "TIMES_MONTHLY" -> 30L
            else -> 365L
        }

        val defaultTarget = when (habit.frequency) {
            "TIMES_WEEKLY" -> 3
            "TIMES_MONTHLY" -> 15
            else -> 50
        }
        val targetTimes = habit.getPeriodicTargetCount(defaultTarget)

        if (isCalendar) {
            val periodStart = when (habit.frequency) {
                "TIMES_WEEKLY" -> curDate.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                "TIMES_MONTHLY" -> curDate.withDayOfMonth(1)
                else -> curDate.withDayOfYear(1)
            }
            val periodEnd = when (habit.frequency) {
                "TIMES_WEEKLY" -> curDate.with(java.time.temporal.TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY))
                "TIMES_MONTHLY" -> curDate.withDayOfMonth(curDate.lengthOfMonth())
                else -> curDate.withMonth(12).withDayOfMonth(31)
            }
            val effectiveStart = if (periodStart.isBefore(habitStartDate)) habitStartDate else periodStart
            val remainingDaysAfterToday = java.time.temporal.ChronoUnit.DAYS.between(curDate, periodEnd).toInt().coerceAtLeast(0)

            val startStr = effectiveStart.toString()
            val endStr = curDate.toString()
            val habitLogsInWindow = logs.filter { it.habitId == habit.id && it.date in startStr..endStr }

            if (habit.type == "NUMBER" && habit.isAggregateSum) {
                if (habit.isNegative) {
                    val windowFailed = habitLogsInWindow.any { !it.isPaused && it.value == -1f } ||
                        habitLogsInWindow.filter { !it.isPaused && it.value > 0f }.sumOf { it.value.toDouble() }.toFloat() > habit.targetValue
                    if (windowFailed) return false
                }
                return remainingDaysAfterToday >= 1
            }

            val pausedInWindow = habitLogsInWindow.count { it.isPaused }
            val completedInWindow = habitLogsInWindow.count { !it.isPaused && isLogCompleted(habit, it) }
            val adjustedTarget = (targetTimes - pausedInWindow).coerceAtLeast(1)
            val missingCompletions = (adjustedTarget - completedInWindow).coerceAtLeast(0)
            return remainingDaysAfterToday >= missingCompletions
        } else {
            val initialWindowEnd = habitStartDate.plusDays(windowDays - 1L)
            if (curDate.isBefore(initialWindowEnd)) {
                val remainingDaysAfterToday = java.time.temporal.ChronoUnit.DAYS.between(curDate, initialWindowEnd).toInt().coerceAtLeast(0)
                val startStr = habitStartDate.toString()
                val endStr = curDate.toString()
                val habitLogsInWindow = logs.filter { it.habitId == habit.id && it.date in startStr..endStr }
                if (habit.type == "NUMBER" && habit.isAggregateSum) {
                    if (habit.isNegative) {
                        val windowFailed = habitLogsInWindow.any { !it.isPaused && it.value == -1f } ||
                            habitLogsInWindow.filter { !it.isPaused && it.value > 0f }.sumOf { it.value.toDouble() }.toFloat() > habit.targetValue
                        if (windowFailed) return false
                    }
                    return remainingDaysAfterToday >= 1
                }
                val pausedInWindow = habitLogsInWindow.count { it.isPaused }
                val completedInWindow = habitLogsInWindow.count { !it.isPaused && isLogCompleted(habit, it) }
                val adjustedTarget = (targetTimes - pausedInWindow).coerceAtLeast(1)
                val missingCompletions = (adjustedTarget - completedInWindow).coerceAtLeast(0)
                return remainingDaysAfterToday >= missingCompletions
            }

            // Steady-state rolling mode: buffer is active only while at least one completion
            // (or positive value for aggregate sums) exists in the trailing window AND enough
            // days remain before that oldest anchor drops out of the window.
            val rollingStart = curDate.minusDays(windowDays - 1L)
            val effectiveStart = if (rollingStart.isBefore(habitStartDate)) habitStartDate else rollingStart
            val startStr = effectiveStart.toString()
            val endStr = curDate.toString()
            val habitLogsInWindow = logs.filter { it.habitId == habit.id && it.date in startStr..endStr }

            if (habit.type == "NUMBER" && habit.isAggregateSum) {
                if (habit.isNegative) {
                    val windowFailed = habitLogsInWindow.any { !it.isPaused && it.value == -1f } ||
                        habitLogsInWindow.filter { !it.isPaused && it.value > 0f }.sumOf { it.value.toDouble() }.toFloat() > habit.targetValue
                    if (windowFailed) return false
                }
                val oldestPositiveDate = habitLogsInWindow
                    .filter { !it.isPaused && (it.value > 0f || (habit.isNegative && it.value == -2f)) }
                    .mapNotNull { try { LocalDate.parse(it.date) } catch (_: Exception) { null } }
                    .minOrNull() ?: return false
                val expiryDate = oldestPositiveDate.plusDays(windowDays - 1L)
                val remainingBeforeExpiry = java.time.temporal.ChronoUnit.DAYS.between(curDate, expiryDate).toInt().coerceAtLeast(0)
                return remainingBeforeExpiry >= 1
            }

            val pausedInWindow = habitLogsInWindow.count { it.isPaused }
            val completedLogsInWindow = habitLogsInWindow.filter { !it.isPaused && isLogCompleted(habit, it) }
            if (completedLogsInWindow.isEmpty()) return false

            val adjustedTarget = (targetTimes - pausedInWindow).coerceAtLeast(1)
            val missingCompletions = (adjustedTarget - completedLogsInWindow.size).coerceAtLeast(0)
            if (missingCompletions == 0) return false

            val oldestCompletedDate = completedLogsInWindow
                .mapNotNull { try { LocalDate.parse(it.date) } catch (_: Exception) { null } }
                .minOrNull() ?: return false
            val expiryDate = oldestCompletedDate.plusDays(windowDays - 1L)
            val remainingBeforeExpiry = java.time.temporal.ChronoUnit.DAYS.between(curDate, expiryDate).toInt().coerceAtLeast(0)
            return remainingBeforeExpiry >= missingCompletions
        }
    }

    fun evaluatePositiveAggregatePeriodStatus(
        habit: Habit,
        log: HabitLog?,
        dateStr: String,
        todayStr: String,
        logs: List<HabitLog>?
    ): String {
        if (log != null && (log.value == -2f || log.value > 0f)) {
            if (isLogCompleted(habit, log)) return "SUCCESS"
            val (periodMet, periodOpen) = checkPositiveAggregatePeriodState(habit, dateStr, todayStr, logs)
            return when {
                periodMet -> "SUCCESS"
                dateStr == todayStr || periodOpen -> "PENDING"
                else -> "FAILED"
            }
        }
        if (log != null && log.value != -3f && log.value != 0f) {
            return "FAILED"
        }
        val (periodMet, _) = checkPositiveAggregatePeriodState(habit, dateStr, todayStr, logs)
        if (dateStr == todayStr) {
            return if (periodMet && log?.value == -3f) "REST" else "PENDING"
        }
        return if (periodMet) "REST" else "INACTIVE"
    }

    private fun checkPositiveAggregatePeriodState(
        habit: Habit,
        dateStr: String,
        todayStr: String,
        logs: List<HabitLog>?
    ): Pair<Boolean, Boolean> {
        val curDate = try { LocalDate.parse(dateStr) } catch (_: Exception) { EffectiveDateHelper.today() }
        val todayDate = try { LocalDate.parse(todayStr) } catch (_: Exception) { EffectiveDateHelper.today() }
        if (logs == null) return false to (curDate == todayDate)

        val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
        val habitStartDate = try {
            Instant.ofEpochMilli(validStartMillis.coerceAtLeast(946684800000L)).atZone(ZoneId.systemDefault()).toLocalDate()
        } catch (_: Exception) { curDate }
        if (habitStartDate.isAfter(curDate)) return false to false

        if (habit.isCalendarPeriodicMode()) {
            val (periodStart, periodEnd) = when (habit.frequency) {
                "TIMES_WEEKLY" -> curDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) to
                    curDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
                "TIMES_MONTHLY" -> curDate.withDayOfMonth(1) to
                    curDate.withDayOfMonth(curDate.lengthOfMonth())
                else -> curDate.withDayOfYear(1) to
                    curDate.withMonth(12).withDayOfMonth(31)
            }
            val effectiveStart = if (periodStart.isBefore(habitStartDate)) habitStartDate else periodStart
            val effectiveEnd = if (periodEnd.isAfter(todayDate)) todayDate else periodEnd
            val startStr = effectiveStart.toString()
            val endStr = effectiveEnd.toString()
            val periodLogs = logs.filter { it.habitId == habit.id && !it.isPaused && it.date in startStr..endStr }
            val sum = periodLogs.filter { it.value > 0f }.sumOf { it.value.toDouble() }.toFloat()
            val periodMet = sum >= habit.targetValue || periodLogs.any { it.value == -2f }
            val periodOpen = !periodEnd.isBefore(todayDate)
            return periodMet to periodOpen
        }

        val windowDays = when (habit.frequency) {
            "TIMES_WEEKLY" -> 7L
            "TIMES_MONTHLY" -> 30L
            else -> 365L
        }
        val maxCheckEnd = curDate.plusDays(windowDays - 1L).let { if (it.isAfter(todayDate)) todayDate else it }
        var checkDate = curDate
        while (!checkDate.isAfter(maxCheckEnd)) {
            if (isPeriodicTargetSatisfied(habit, checkDate.toString(), logs)) {
                return true to false
            }
            checkDate = checkDate.plusDays(1)
        }
        val periodOpen = ChronoUnit.DAYS.between(curDate, todayDate) < windowDays
        return false to periodOpen
    }
}
