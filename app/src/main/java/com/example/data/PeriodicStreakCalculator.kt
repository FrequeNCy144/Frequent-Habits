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
        pausedDates: Set<String>,
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
    ): Pair<Int, Int>? {
        val detailed = calculatePeriodicStreakDetailed(
            habit = habit,
            logs = logs,
            validStartMillis = validStartMillis,
            targetDateStr = targetDateStr,
            completedDates = completedDates,
            failedDates = failedDates,
            pausedDates = pausedDates,
            pendingWindowDays = pendingWindowDays
        ) ?: return null
        return detailed.currentStreak to detailed.longestStreak
    }

    fun calculatePeriodicStreakDetailed(
        habit: Habit,
        logs: List<HabitLog>,
        validStartMillis: Long,
        targetDateStr: String?,
        completedDates: Set<String>,
        failedDates: Set<String>,
        pausedDates: Set<String>,
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
    ): HabitStreakResult? {
        if (!habit.isPeriodicFrequency()) {
            return null
        }

        val defaultTarget = when (habit.frequency) {
            "TIMES_WEEKLY" -> 3
            "TIMES_MONTHLY" -> 15
            HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> 5
            else -> 50
        }
        val targetTimes = habit.getPeriodicTargetCount(defaultTarget)
        val today = if (targetDateStr != null) {
            try { LocalDate.parse(targetDateStr) } catch (e: Exception) { EffectiveDateHelper.today() }
        } else EffectiveDateHelper.today()
        val todayStr = today.toString()

        val habitStartDate = try {
            Instant.ofEpochMilli(validStartMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        } catch (e: Exception) {
            today
        }

        if (habitStartDate.isAfter(today)) return HabitStreakResult(0, 0, false)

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
                pausedDates = pausedDates,
                pendingWindowDays = pendingWindowDays
            )
        }

        var longestStreak = 0
        var tempStreak = 0
        var currDate = habitStartDate
        val daysSuccessMap = mutableMapOf<LocalDate, Boolean>()
        val daysPendingMap = mutableMapOf<LocalDate, Boolean>()
        var hasPendingPastDays = false

        while (!currDate.isAfter(today)) {
            val currStr = currDate.toString()
            if (pausedDates.contains(currStr)) {
                currDate = currDate.plusDays(1)
                continue
            }

            val windowDays = habit.getApproxPeriodicWindowDays().toLong().coerceAtLeast(1L)
            val startOfWindow = currDate.minusDays(windowDays - 1L)
            val effectiveStart = if (startOfWindow.isBefore(habitStartDate)) habitStartDate else startOfWindow

            val isSuccess: Boolean
            val hasExplicitFailInDay: Boolean
            if (habit.type == "NUMBER" && habit.isAggregateSum) {
                val startStr = effectiveStart.toString()
                val endStr = currStr
                val habitLogsInWindow = habitLogs.filter { l ->
                    l.date >= startStr && l.date <= endStr
                }
                val effectiveNumericTarget = habit.targetValue
                val windowSum = habitLogsInWindow.filter { !it.isPaused && it.value > 0f }.sumOf { it.value.toDouble() }.toFloat()
                val hasExplicitFail = habitLogsInWindow.any { !it.isPaused && it.value == -1f }
                hasExplicitFailInDay = failedDates.contains(currStr) || (habit.isNegative && (hasExplicitFail || windowSum > effectiveNumericTarget))
                isSuccess = if (habit.isNegative) {
                    val hasAnyCheckIn = habitLogsInWindow.any { !it.isPaused && (it.value > 0f || it.value == -2f) }
                    hasAnyCheckIn && !hasExplicitFail && windowSum <= effectiveNumericTarget
                } else {
                    windowSum >= effectiveNumericTarget
                }
            } else {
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
                val adjustedTarget = (targetTimes - pausedInWindow).coerceAtLeast(1)
                isSuccess = completedInWindow >= adjustedTarget
                hasExplicitFailInDay = failedDates.contains(currStr)
            }

            daysSuccessMap[currDate] = isSuccess
            val inPendingWindow = isHabitDateInPendingWindow(habit, currStr, todayStr, pendingWindowDays)
            val isPendingDay = !isSuccess && !hasExplicitFailInDay && inPendingWindow
            daysPendingMap[currDate] = isPendingDay
            if (isPendingDay &&
                currDate.isBefore(today) &&
                !completedDates.contains(currStr) &&
                isHabitActiveOnDate(habit, currStr, habitLogs, todayStr) &&
                !isPeriodicBufferDay(habit, currStr, habitLogs, todayStr)
            ) {
                val isCatchUpDay = if (habit.type == "NUMBER" && habit.isAggregateSum && !habit.isNegative) {
                    val dayLog = habitLogs.firstOrNull { it.date == currStr }
                    evaluatePositiveAggregatePeriodStatus(
                        habit = habit,
                        log = dayLog,
                        dateStr = currStr,
                        todayStr = todayStr,
                        logs = habitLogs,
                        pendingWindowDays = pendingWindowDays
                    ) == "PENDING"
                } else {
                    true
                }
                if (isCatchUpDay) {
                    hasPendingPastDays = true
                }
            }

            if (isSuccess) {
                tempStreak++
                if (tempStreak > longestStreak) longestStreak = tempStreak
            } else if (!isPendingDay) {
                tempStreak = 0
            }
            currDate = currDate.plusDays(1)
        }

        var currentStreak = 0
        var checkDate = today
        while (!checkDate.isBefore(habitStartDate)) {
            val checkStr = checkDate.toString()
            if (pausedDates.contains(checkStr)) {
                checkDate = checkDate.minusDays(1)
                continue
            }
            if (daysSuccessMap[checkDate] == true) {
                currentStreak++
                checkDate = checkDate.minusDays(1)
            } else if (daysPendingMap[checkDate] == true) {
                checkDate = checkDate.minusDays(1)
            } else {
                break
            }
        }

        return HabitStreakResult(currentStreak, longestStreak, hasPendingPastDays)
    }

    private fun calculateCalendarPeriodicStreak(
        habit: Habit,
        habitLogs: List<HabitLog>,
        habitStartDate: LocalDate,
        today: LocalDate,
        targetTimes: Int,
        completedDates: Set<String>,
        failedDates: Set<String>,
        pausedDates: Set<String>,
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
    ): HabitStreakResult {
        var tempStreak = 0
        var longestStreak = 0
        var hasPendingPastDays = false
        var periodCursor = habitStartDate
        val todayStr = today.toString()

        while (!periodCursor.isAfter(today)) {
            val win = habit.resolvePeriodicWindow(
                curDate = periodCursor,
                habitStartDate = habitStartDate,
                isCalendar = true,
                todayDate = today
            )
            val periodStart = win.windowStart
            val periodEnd = win.periodEnd
            val effectiveStart = win.windowStart
            val effectiveEnd = win.windowEnd
            val isFinished = periodEnd.isBefore(today)
            val periodEndStillPending = isFinished && isHabitDateInPendingWindow(habit, periodEnd.toString(), todayStr, pendingWindowDays)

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
                    } else if (habit.isNegative && (hasExplicitFail || windowSum > habit.targetValue)) {
                        tempStreak = 0
                    } else if (isFinished) {
                        val hasCatchUpDayInWindow = periodEndStillPending && hasCatchUpDayInCalendarPeriod(
                            habit = habit,
                            habitLogs = habitLogs,
                            effectiveStart = effectiveStart,
                            effectiveEnd = effectiveEnd,
                            today = today,
                            todayStr = todayStr,
                            pausedDates = pausedDates,
                            completedDates = completedDates,
                            failedDates = failedDates,
                            pendingWindowDays = pendingWindowDays
                        )
                        if (hasCatchUpDayInWindow) {
                            hasPendingPastDays = true
                        } else {
                            tempStreak = 0
                        }
                    }
                } else {
                    val adjustedTarget = (targetTimes - pausedInPeriod).coerceAtLeast(1)
                    val succeeded = completedInPeriod >= adjustedTarget
                    if (succeeded) {
                        tempStreak += unpausedDays
                        if (tempStreak > longestStreak) longestStreak = tempStreak
                    } else if (isFinished) {
                        val hasCatchUpDayInWindow = periodEndStillPending && hasCatchUpDayInCalendarPeriod(
                            habit = habit,
                            habitLogs = habitLogs,
                            effectiveStart = effectiveStart,
                            effectiveEnd = effectiveEnd,
                            today = today,
                            todayStr = todayStr,
                            pausedDates = pausedDates,
                            completedDates = completedDates,
                            failedDates = failedDates,
                            pendingWindowDays = pendingWindowDays
                        )
                        if (hasCatchUpDayInWindow) {
                            hasPendingPastDays = true
                        } else {
                            tempStreak = 0
                        }
                    } else {
                        val missing = (adjustedTarget - completedInPeriod).coerceAtLeast(0)
                        val remainingAfterToday = ChronoUnit.DAYS.between(today, periodEnd).toInt().coerceAtLeast(0)
                        val canStillCompleteToday = !pausedDates.contains(todayStr) &&
                            !completedDates.contains(todayStr) &&
                            !failedDates.contains(todayStr)
                        val possibleRemaining = remainingAfterToday + (if (canStillCompleteToday) 1 else 0)
                        if (possibleRemaining < missing) {
                            val hasCatchUpDayInWindow = hasCatchUpDayInCalendarPeriod(
                                habit = habit,
                                habitLogs = habitLogs,
                                effectiveStart = effectiveStart,
                                effectiveEnd = effectiveEnd,
                                today = today,
                                todayStr = todayStr,
                                pausedDates = pausedDates,
                                completedDates = completedDates,
                                failedDates = failedDates,
                                pendingWindowDays = pendingWindowDays
                            )
                            if (hasCatchUpDayInWindow) {
                                hasPendingPastDays = true
                            } else {
                                tempStreak = 0
                            }
                        }
                    }
                }
            }

            periodCursor = periodEnd.plusDays(1)
        }

        return HabitStreakResult(tempStreak, longestStreak, hasPendingPastDays)
    }

    private fun hasCatchUpDayInCalendarPeriod(
        habit: Habit,
        habitLogs: List<HabitLog>,
        effectiveStart: LocalDate,
        effectiveEnd: LocalDate,
        today: LocalDate,
        todayStr: String,
        pausedDates: Set<String>,
        completedDates: Set<String>,
        failedDates: Set<String>,
        pendingWindowDays: Int
    ): Boolean {
        val span = ChronoUnit.DAYS.between(effectiveStart, effectiveEnd)
        if (span < 0) return false
        return (0L..span).any { off ->
            val chkDate = effectiveStart.plusDays(off)
            val chkStr = chkDate.toString()
            if (!chkDate.isBefore(today) ||
                pausedDates.contains(chkStr) ||
                completedDates.contains(chkStr) ||
                failedDates.contains(chkStr) ||
                !isHabitActiveOnDate(habit, chkStr, habitLogs, todayStr)
            ) {
                false
            } else if (habit.type == "NUMBER" && habit.isAggregateSum && !habit.isNegative) {
                val chkLog = habitLogs.firstOrNull { it.date == chkStr }
                evaluatePositiveAggregatePeriodStatus(
                    habit = habit,
                    log = chkLog,
                    dateStr = chkStr,
                    todayStr = todayStr,
                    logs = habitLogs,
                    pendingWindowDays = pendingWindowDays
                ) == "PENDING"
            } else {
                isHabitDateInPendingWindow(habit, chkStr, todayStr, pendingWindowDays)
            }
        }
    }

    fun isPeriodicTargetSatisfied(
        habit: Habit,
        dateStr: String,
        logs: List<HabitLog>,
        todayStr: String = EffectiveDateHelper.todayString()
    ): Boolean {
        if (!habit.isPeriodicFrequency()) {
            return false
        }
        val targetTimes = habit.getPeriodicTargetCount(
            when (habit.frequency) {
                "TIMES_WEEKLY" -> 3
                "TIMES_MONTHLY" -> 15
                HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> 5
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
        val todayDate = try { LocalDate.parse(todayStr) } catch (_: Exception) { EffectiveDateHelper.today() }
        val win = habit.resolvePeriodicWindow(
            curDate = curDate,
            habitStartDate = habitStartDate,
            isCalendar = isCalendar,
            todayDate = todayDate
        )
        val startStr = win.windowStart.toString()
        val endStr = win.windowEnd.toString()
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

    fun isPeriodicTargetSatisfiedWithoutDate(
        habit: Habit,
        dateStr: String,
        logs: List<HabitLog>,
        todayStr: String = EffectiveDateHelper.todayString()
    ): Boolean {
        if (!isPeriodicHabit(habit)) return false
        if (habit.type == "NUMBER" && habit.isAggregateSum && !habit.isNegative) return false
        val logsWithoutDate = logs.filter { !(it.habitId == habit.id && it.date == dateStr) }
        return isPeriodicTargetSatisfied(habit, dateStr, logsWithoutDate, todayStr)
    }

    fun isPeriodicHabit(habit: Habit): Boolean {
        return habit.isPeriodicFrequency()
    }

    fun isPeriodicBufferDay(
        habit: Habit,
        dateStr: String,
        logs: List<HabitLog>,
        todayStr: String = EffectiveDateHelper.todayString()
    ): Boolean {
        if (!isPeriodicHabit(habit)) return false
        if (!isHabitActiveOnDate(habit, dateStr, logs, todayStr)) return false

        val curDate = try { LocalDate.parse(dateStr) } catch (_: Exception) { EffectiveDateHelper.today() }
        val todayDate = try { LocalDate.parse(todayStr) } catch (_: Exception) { EffectiveDateHelper.today() }
        val evalDate = if (todayDate.isAfter(curDate)) todayDate else curDate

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
        if (isPeriodicTargetSatisfied(habit, dateStr, logs, todayStr)) return false

        val isCalendar = habit.isCalendarPeriodicMode()
        val windowDays = habit.getApproxPeriodicWindowDays().toLong().coerceAtLeast(1L)

        val defaultTarget = when (habit.frequency) {
            "TIMES_WEEKLY" -> 3
            "TIMES_MONTHLY" -> 15
            HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> 5
            else -> 50
        }
        val targetTimes = habit.getPeriodicTargetCount(defaultTarget)

        if (isCalendar) {
            val win = habit.resolvePeriodicWindow(
                curDate = curDate,
                habitStartDate = habitStartDate,
                isCalendar = true,
                todayDate = curDate
            )
            val effectiveStart = win.windowStart
            val periodEnd = win.periodEnd
            if (evalDate.isAfter(periodEnd)) return false
            val remainingDaysAfterEval = java.time.temporal.ChronoUnit.DAYS.between(evalDate, periodEnd).toInt().coerceAtLeast(0)

            val startStr = effectiveStart.toString()
            val endStr = evalDate.toString()
            val habitLogsInWindow = logs.filter { it.habitId == habit.id && it.date in startStr..endStr }

            if (habit.type == "NUMBER" && habit.isAggregateSum) {
                if (habit.isNegative) {
                    val windowFailed = habitLogsInWindow.any { !it.isPaused && it.value == -1f } ||
                        habitLogsInWindow.filter { !it.isPaused && it.value > 0f }.sumOf { it.value.toDouble() }.toFloat() > habit.targetValue
                    if (windowFailed) return false
                }
                return remainingDaysAfterEval >= 1
            }

            val pausedInWindow = habitLogsInWindow.count { it.isPaused }
            val completedInWindow = habitLogsInWindow.count { !it.isPaused && isLogCompleted(habit, it) }
            val adjustedTarget = (targetTimes - pausedInWindow).coerceAtLeast(1)
            val missingCompletions = (adjustedTarget - completedInWindow).coerceAtLeast(0)
            return remainingDaysAfterEval >= missingCompletions
        } else {
            val initialWindowEnd = habitStartDate.plusDays(windowDays - 1L)
            if (curDate.isBefore(initialWindowEnd)) {
                if (evalDate.isAfter(initialWindowEnd)) return false
                val remainingDaysAfterEval = java.time.temporal.ChronoUnit.DAYS.between(evalDate, initialWindowEnd).toInt().coerceAtLeast(0)
                val startStr = habitStartDate.toString()
                val endStr = evalDate.toString()
                val habitLogsInWindow = logs.filter { it.habitId == habit.id && it.date in startStr..endStr }
                if (habit.type == "NUMBER" && habit.isAggregateSum) {
                    if (habit.isNegative) {
                        val windowFailed = habitLogsInWindow.any { !it.isPaused && it.value == -1f } ||
                            habitLogsInWindow.filter { !it.isPaused && it.value > 0f }.sumOf { it.value.toDouble() }.toFloat() > habit.targetValue
                        if (windowFailed) return false
                    }
                    return remainingDaysAfterEval >= 1
                }
                val pausedInWindow = habitLogsInWindow.count { it.isPaused }
                val completedInWindow = habitLogsInWindow.count { !it.isPaused && isLogCompleted(habit, it) }
                val adjustedTarget = (targetTimes - pausedInWindow).coerceAtLeast(1)
                val missingCompletions = (adjustedTarget - completedInWindow).coerceAtLeast(0)
                return remainingDaysAfterEval >= missingCompletions
            }

            // Steady-state rolling mode: buffer is active only while at least one completion
            // (or positive value for aggregate sums) exists in the trailing window AND enough
            // days remain before that oldest anchor drops out of the window.
            val rollingStart = curDate.minusDays(windowDays - 1L)
            val effectiveStart = if (rollingStart.isBefore(habitStartDate)) habitStartDate else rollingStart
            val startStr = effectiveStart.toString()
            val endStr = evalDate.toString()
            val habitLogsInWindow = logs.filter { it.habitId == habit.id && it.date in startStr..curDate.toString() }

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
                if (evalDate.isAfter(expiryDate)) return false
                val remainingBeforeExpiry = java.time.temporal.ChronoUnit.DAYS.between(evalDate, expiryDate).toInt().coerceAtLeast(0)
                return remainingBeforeExpiry >= 1
            }

            val pausedInWindow = habitLogsInWindow.count { it.isPaused }
            val completedLogsInWindow = habitLogsInWindow.filter { !it.isPaused && isLogCompleted(habit, it) }
            if (completedLogsInWindow.isEmpty()) return false

            val adjustedTarget = (targetTimes - pausedInWindow).coerceAtLeast(1)
            val futureCompletions = logs.count {
                it.habitId == habit.id && it.date > curDate.toString() && it.date <= endStr && !it.isPaused && isLogCompleted(habit, it)
            }
            val missingCompletions = (adjustedTarget - completedLogsInWindow.size - futureCompletions).coerceAtLeast(0)
            if (missingCompletions == 0) return false

            val oldestCompletedDate = completedLogsInWindow
                .mapNotNull { try { LocalDate.parse(it.date) } catch (_: Exception) { null } }
                .minOrNull() ?: return false
            val expiryDate = oldestCompletedDate.plusDays(windowDays - 1L)
            if (evalDate.isAfter(expiryDate)) return false
            val remainingBeforeExpiry = java.time.temporal.ChronoUnit.DAYS.between(evalDate, expiryDate).toInt().coerceAtLeast(0)
            return remainingBeforeExpiry >= missingCompletions
        }
    }

    fun evaluatePositiveAggregatePeriodStatus(
        habit: Habit,
        log: HabitLog?,
        dateStr: String,
        todayStr: String,
        logs: List<HabitLog>?,
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
    ): String {
        val inPendingWindow = isHabitDateInPendingWindow(habit, dateStr, todayStr, pendingWindowDays)
        if (log != null && (log.value == -2f || log.value > 0f)) {
            if (isLogCompleted(habit, log)) return "SUCCESS"
            val (periodMet, periodOpen) = checkPositiveAggregatePeriodState(habit, dateStr, todayStr, logs)
            return when {
                periodMet -> "SUCCESS"
                dateStr == todayStr || periodOpen || inPendingWindow -> "PENDING"
                else -> "FAILED"
            }
        }
        if (log != null && log.value != -3f && log.value != 0f) {
            return "FAILED"
        }
        val (periodMet, periodOpen) = checkPositiveAggregatePeriodState(habit, dateStr, todayStr, logs)
        if (dateStr == todayStr) {
            return if (periodMet && log?.value == -3f) "REST" else "PENDING"
        }
        if (periodMet) return "REST"
        return when {
            !periodOpen && inPendingWindow -> "PENDING"
            !periodOpen && !inPendingWindow -> "FAILED"
            else -> "INACTIVE"
        }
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
            val win = habit.resolvePeriodicWindow(
                curDate = curDate,
                habitStartDate = habitStartDate,
                isCalendar = true,
                todayDate = todayDate
            )
            val effectiveStart = win.windowStart
            val periodEnd = win.periodEnd
            val effectiveEnd = win.windowEnd
            val startStr = effectiveStart.toString()
            val endStr = effectiveEnd.toString()
            val periodLogs = logs.filter { it.habitId == habit.id && !it.isPaused && it.date in startStr..endStr }
            val sum = periodLogs.filter { it.value > 0f }.sumOf { it.value.toDouble() }.toFloat()
            val periodMet = sum >= habit.targetValue || periodLogs.any { it.value == -2f }
            val periodOpen = !periodEnd.isBefore(todayDate)
            return periodMet to periodOpen
        }

        val windowDays = habit.getApproxPeriodicWindowDays().toLong().coerceAtLeast(1L)
        val maxCheckEnd = curDate.plusDays(windowDays - 1L).let { if (it.isAfter(todayDate)) todayDate else it }
        var checkDate = curDate
        while (!checkDate.isAfter(maxCheckEnd)) {
            if (isPeriodicTargetSatisfied(habit, checkDate.toString(), logs, todayStr)) {
                return true to false
            }
            checkDate = checkDate.plusDays(1)
        }
        val periodOpen = ChronoUnit.DAYS.between(curDate, todayDate) < windowDays
        return false to periodOpen
    }
}
