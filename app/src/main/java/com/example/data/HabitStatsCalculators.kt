package com.example.data

import java.util.Locale

fun calculateTargetPeriodStats(
    habit: Habit,
    logs: List<HabitLog>,
    referenceDate: java.time.LocalDate = EffectiveDateHelper.today()
): HabitTargetStats {
    val today = referenceDate
    val todayStr = today.toString()

    // Filter logs for this habit
    val habitLogs = logs.filter { it.habitId == habit.id }
    val logsByDate = habitLogs.associateBy { it.date }

    // Get start of week (Monday) and end of week (Sunday)
    val startOfWeek = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
    val endOfWeek = startOfWeek.plusDays(6)

    // Get start of month and end of month
    val startOfMonth = today.withDayOfMonth(1)
    val endOfMonth = today.withDayOfMonth(today.lengthOfMonth())

    // Get start of quarter and end of quarter
    val currentMonthValue = today.monthValue
    val startMonthOfQuarter = ((currentMonthValue - 1) / 3) * 3 + 1
    val startOfQuarter = today.withMonth(startMonthOfQuarter).withDayOfMonth(1)
    val endOfQuarter = startOfQuarter.plusMonths(2).let { it.withDayOfMonth(it.lengthOfMonth()) }

    // Get start of year and end of year
    val startOfYear = today.withDayOfYear(1)
    val endOfYear = today.withMonth(12).withDayOfMonth(31)

    fun getScheduledDaysCount(start: java.time.LocalDate, end: java.time.LocalDate): Int {
        var count = 0
        var current = start
        while (!current.isAfter(end)) {
            if (isHabitActiveOnDate(habit, current.toString(), habitLogs, todayStr)) {
                count++
            }
            current = current.plusDays(1)
        }
        return count
    }

    fun getDaysInPeriod(start: java.time.LocalDate, end: java.time.LocalDate): Int {
        return (java.time.temporal.ChronoUnit.DAYS.between(start, end) + 1).toInt()
    }

    val isPeriodic = PeriodicStreakCalculator.isPeriodicHabit(habit)
    val isNumerical = habit.type == "NUMBER"
    val isAggregatePeriodic = isNumerical && habit.isAggregateSum && isPeriodic

    fun getTargetCount(start: java.time.LocalDate, end: java.time.LocalDate): Float {
        val daysInPeriod = getDaysInPeriod(start, end)
        val isFullMonth = start.dayOfMonth == 1 && end.dayOfMonth == end.lengthOfMonth() && start.month == end.month && start.year == end.year
        val isFullYear = start.dayOfYear == 1 && end.monthValue == 12 && end.dayOfMonth == 31 && start.year == end.year
        return when (habit.frequency) {
            "TIMES_WEEKLY" -> {
                val mult = habit.getPeriodicMultiplier().coerceAtLeast(1)
                val timesWeekly = habit.getPeriodicTargetCount(3)
                if (daysInPeriod == 7 * mult) timesWeekly.toFloat() else (timesWeekly * (daysInPeriod / (7f * mult)))
            }
            "TIMES_MONTHLY" -> {
                val mult = habit.getPeriodicMultiplier().coerceAtLeast(1)
                val timesMonthly = habit.getPeriodicTargetCount(15)
                if (isFullMonth && mult == 1) timesMonthly.toFloat()
                else if (isFullYear) (timesMonthly * 12f) / mult
                else timesMonthly * (daysInPeriod / (30f * mult))
            }
            "TIMES_YEARLY" -> {
                val mult = habit.getPeriodicMultiplier().coerceAtLeast(1)
                val timesYearly = habit.getPeriodicTargetCount(50)
                if (isFullYear && mult == 1) timesYearly.toFloat()
                else if (isFullMonth) (timesYearly / 12f) / mult
                else if (daysInPeriod == 7) (timesYearly / 52f) / mult
                else timesYearly * (daysInPeriod / (365f * mult))
            }
            HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> {
                val customSpec = HabitSchedulePackageCHelper.parseCustomPeriodicSpec(habit.specificDays)
                val periodDays = HabitSchedulePackageCHelper.approxPeriodDays(customSpec).toFloat().coerceAtLeast(1f)
                customSpec.targetCount * (daysInPeriod / periodDays)
            }
            else -> getScheduledDaysCount(start, end).toFloat()
        }
    }

    fun getAggregatePeriodicTarget(start: java.time.LocalDate, end: java.time.LocalDate): Float {
        val daysInPeriod = getDaysInPeriod(start, end)
        val isFullMonth = start.dayOfMonth == 1 && end.dayOfMonth == end.lengthOfMonth() && start.month == end.month && start.year == end.year
        val isFullYear = start.dayOfYear == 1 && end.monthValue == 12 && end.dayOfMonth == 31 && start.year == end.year
        val base = habit.targetValue
        return when (habit.frequency) {
            "TIMES_WEEKLY" -> {
                val mult = habit.getPeriodicMultiplier().coerceAtLeast(1)
                if (daysInPeriod == 7 * mult) base else base * (daysInPeriod / (7f * mult))
            }
            "TIMES_MONTHLY" -> {
                val mult = habit.getPeriodicMultiplier().coerceAtLeast(1)
                when {
                    isFullMonth && mult == 1 -> base
                    isFullYear -> (base * 12f) / mult
                    else -> base * (daysInPeriod / (30f * mult))
                }
            }
            HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> {
                val periodDays = habit.getApproxPeriodicWindowDays().toFloat().coerceAtLeast(1f)
                base * (daysInPeriod / periodDays)
            }
            else -> {
                val mult = habit.getPeriodicMultiplier().coerceAtLeast(1)
                when {
                    isFullYear && mult == 1 -> base
                    isFullMonth -> (base / 12f) / mult
                    daysInPeriod == 7 -> (base / 52f) / mult
                    else -> base * (daysInPeriod / (365f * mult))
                }
            }
        }
    }

    val effectiveEndOfWeek = if (endOfWeek.isAfter(today)) today else endOfWeek
    val effectiveEndOfMonth = if (endOfMonth.isAfter(today)) today else endOfMonth
    val effectiveEndOfQuarter = if (endOfQuarter.isAfter(today)) today else endOfQuarter
    val effectiveEndOfYear = if (endOfYear.isAfter(today)) today else endOfYear

    val todayTargetCount = when {
        isPeriodic -> 0f
        isHabitActiveOnDate(habit, todayStr, habitLogs, todayStr) -> 1f
        else -> 0f
    }

    fun getActualStatsInPeriod(start: java.time.LocalDate, end: java.time.LocalDate): Float {
        var sum = 0f
        var count = 0f
        var current = start
        while (!current.isAfter(end)) {
            val log = logsByDate[current.toString()]
            if (log != null) {
                if (!log.isPaused) {
                    if (isNumerical) {
                        if (log.value > 0f) {
                            sum += log.value
                        }
                    } else if (isLogCompleted(habit, log)) {
                        count += 1f
                    }
                }
            }
            current = current.plusDays(1)
        }
        return if (isNumerical) sum else count
    }

    val todayLog = logsByDate[todayStr]
    val todayActual = if (todayLog?.isPaused == true) {
        0f
    } else if (isNumerical) {
        todayLog?.value?.takeIf { it > 0f } ?: 0f
    } else {
        if (todayLog != null && isLogCompleted(habit, todayLog)) 1f else 0f
    }

    val todayTarget = if (isNumerical) todayTargetCount * habit.targetValue else todayTargetCount
    val weekTarget = if (isAggregatePeriodic) getAggregatePeriodicTarget(startOfWeek, endOfWeek)
        else if (isNumerical) getTargetCount(startOfWeek, endOfWeek) * habit.targetValue
        else getTargetCount(startOfWeek, endOfWeek)
    val monthTarget = if (isAggregatePeriodic) getAggregatePeriodicTarget(startOfMonth, endOfMonth)
        else if (isNumerical) getTargetCount(startOfMonth, endOfMonth) * habit.targetValue
        else getTargetCount(startOfMonth, endOfMonth)
    val quarterTarget = if (isAggregatePeriodic) getAggregatePeriodicTarget(startOfQuarter, endOfQuarter)
        else if (isNumerical) getTargetCount(startOfQuarter, endOfQuarter) * habit.targetValue
        else getTargetCount(startOfQuarter, endOfQuarter)
    val yearTarget = if (isAggregatePeriodic) getAggregatePeriodicTarget(startOfYear, endOfYear)
        else if (isNumerical) getTargetCount(startOfYear, endOfYear) * habit.targetValue
        else getTargetCount(startOfYear, endOfYear)

    val weekActual = getActualStatsInPeriod(startOfWeek, effectiveEndOfWeek)
    val monthActual = getActualStatsInPeriod(startOfMonth, effectiveEndOfMonth)
    val quarterActual = getActualStatsInPeriod(startOfQuarter, effectiveEndOfQuarter)
    val yearActual = getActualStatsInPeriod(startOfYear, effectiveEndOfYear)

    return HabitTargetStats(
        today = TargetPeriodStats(todayActual, todayTarget, isNumerical),
        week = TargetPeriodStats(weekActual, weekTarget, isNumerical),
        month = TargetPeriodStats(monthActual, monthTarget, isNumerical),
        quarter = TargetPeriodStats(quarterActual, quarterTarget, isNumerical),
        year = TargetPeriodStats(yearActual, yearTarget, isNumerical)
    )
}

object StreakCalculator {
    fun calculate(
        habits: List<Habit>,
        logs: List<HabitLog>,
        targetDateStr: String? = null,
        startDateOverrideStr: String? = null,
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
    ): PerfectDaysStats {
        val nonArchivedHabits = habits.filter { !it.isArchived }
        if (nonArchivedHabits.isEmpty()) return PerfectDaysStats(0, 0, 0, 0, 0, false)

        val actualTodayDate = EffectiveDateHelper.today()
        val actualTodayEpoch = actualTodayDate.toEpochDay().toInt()

        val targetEpoch = if (targetDateStr != null) {
            try { java.time.LocalDate.parse(targetDateStr).toEpochDay().toInt() } catch (e: Exception) { actualTodayEpoch }
        } else actualTodayEpoch
        val todayEpoch = targetEpoch.coerceAtMost(actualTodayEpoch)
        val refTodayStr = java.time.LocalDate.ofEpochDay(todayEpoch.toLong()).toString()

        var oldestStartEpoch = todayEpoch
        val habitStartStrById = mutableMapOf<Int, String>()
        nonArchivedHabits.forEach { habit ->
            val validStartMillis = if (habit.startDate > 946684800000L) {
                habit.startDate
            } else if (habit.createdAt > 946684800000L) {
                habit.createdAt
            } else {
                EffectiveDateHelper.todayEpochMillisNoon()
            }
            val startLocal = java.time.Instant.ofEpochMilli(validStartMillis)
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate()
            habitStartStrById[habit.id] = startLocal.toString()
            val startEpoch = startLocal.toEpochDay().toInt()
            if (startEpoch < oldestStartEpoch) {
                oldestStartEpoch = startEpoch
            }
        }

        if (startDateOverrideStr != null) {
            val overrideEpoch = try {
                java.time.LocalDate.parse(startDateOverrideStr).toEpochDay().toInt()
            } catch (_: Exception) {
                oldestStartEpoch
            }
            if (overrideEpoch > oldestStartEpoch) {
                oldestStartEpoch = overrideEpoch
            }
        }

        if (oldestStartEpoch > todayEpoch) return PerfectDaysStats(0, 0, 0, 0, 0, false)

        val logsByDateAndHabit = logs.groupBy { it.date }.mapValues { entry ->
            entry.value.associateBy { it.habitId }
        }
        val logsByHabitId = logs.groupBy { it.habitId }

        var totalPerfectDays = 0
        var perfectDaysStreak = 0
        var currentPerfectStreak = 0
        var hasPendingPastDays = false

        var totalCompletedCompletions = 0
        var totalPossibleCompletions = 0

        for (epochDay in oldestStartEpoch..todayEpoch) {
            val date = java.time.LocalDate.ofEpochDay(epochDay.toLong())
            val dateStr = String.format(Locale.US, "%04d-%02d-%02d", date.year, date.monthValue, date.dayOfMonth)

            val activeHabits = nonArchivedHabits.filter { habit ->
                val isCompletedInFuture = if (habit.isFinishable && habit.isCompletedGoal && habit.completedAt != null) {
                    val compDateStr = EffectiveDateHelper.epochMillisToEffectiveDateString(habit.completedAt)
                    dateStr > compDateStr
                } else false
                !habit.isArchived && !isCompletedInFuture && (
                    isHabitActiveOnDate(habit, dateStr, logsByHabitId[habit.id], refTodayStr) ||
                        HabitScheduleExceptionHelper.isBonusOnDate(habit, dateStr)
                )
            }

            if (activeHabits.isEmpty()) {
                continue
            }

            val dayLogs = logsByDateAndHabit[dateStr] ?: emptyMap()
            var allCompletedThisDay = true
            var checkedAnyOnDay = false
            var anyFailedOnDay = false

            activeHabits.forEach { habit ->
                val habitLogs = logsByHabitId[habit.id].orEmpty()
                val log = dayLogs[habit.id]
                val isPaused = log != null && log.isPaused
                if (isPaused) return@forEach

                val isScheduledRegular = isHabitActiveOnDate(habit, dateStr, habitLogs, refTodayStr)
                val isBonusOnly = !isScheduledRegular && !habit.isArchived && HabitScheduleExceptionHelper.isBonusOnDate(habit, dateStr)
                if (isBonusOnly) {
                    val isExplicitlyFailed = log != null && log.value == -1f
                    val bonusSuccessful = !isExplicitlyFailed && log != null && isLogCompleted(habit, log)
                    if (bonusSuccessful) {
                        checkedAnyOnDay = true
                        totalPossibleCompletions++
                        totalCompletedCompletions++
                    }
                    return@forEach
                }

                val isPeriodic = PeriodicStreakCalculator.isPeriodicHabit(habit)
                val isBufferOptional = isPeriodic && PeriodicStreakCalculator.isPeriodicBufferDay(habit, dateStr, habitLogs, refTodayStr)
                if (isBufferOptional) return@forEach

                checkedAnyOnDay = true
                totalPossibleCompletions++
                val isExplicitlyFailed = log != null && log.value == -1f
                if (isExplicitlyFailed) anyFailedOnDay = true
                val isPeriodicMet = isPeriodic && PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, dateStr, habitLogs, refTodayStr)
                val successful = if (isPeriodic && habit.type == "NUMBER" && habit.isAggregateSum) {
                    !isExplicitlyFailed && isPeriodicMet
                } else {
                    !isExplicitlyFailed && (
                        HabitSchedulePackageCHelper.isAutoDeferralDateCompleted(habit, dateStr, log, habitLogs, refTodayStr) ||
                            isPeriodicMet
                        )
                }

                if (successful) {
                    totalCompletedCompletions++
                } else {
                    allCompletedThisDay = false
                    val isNegativeExceedFail = (habit.isNegative && habit.type == "NUMBER" && log != null && log.value > 0f && !isPeriodic && log.value > habit.targetValue) ||
                        (habit.isNegative && isPeriodic && habit.type == "NUMBER" && habit.isAggregateSum && !isPeriodicMet && log != null && log.value > 0f)
                    if (isExplicitlyFailed || isNegativeExceedFail) {
                        anyFailedOnDay = true
                    } else {
                        val startSdfStr = habitStartStrById[habit.id] ?: dateStr
                        val hStatus = getLogStatus(
                            habit = habit,
                            log = log,
                            dateStr = dateStr,
                            startSdfStr = startSdfStr,
                            todayStr = refTodayStr,
                            isWeeklyTargetReached = isPeriodicMet,
                            logs = habitLogs,
                            pendingWindowDays = pendingWindowDays
                        )
                        if (hStatus != "PENDING") {
                            anyFailedOnDay = true
                        }
                    }
                }
            }

            if (checkedAnyOnDay && allCompletedThisDay) {
                totalPerfectDays++
                currentPerfectStreak++
                if (currentPerfectStreak > perfectDaysStreak) {
                    perfectDaysStreak = currentPerfectStreak
                }
            } else if (checkedAnyOnDay) {
                if (anyFailedOnDay) {
                    currentPerfectStreak = 0
                } else if (epochDay < todayEpoch) {
                    hasPendingPastDays = true
                }
            }
        }

        val completionRate = if (totalPossibleCompletions > 0) {
            (totalCompletedCompletions.toFloat() / totalPossibleCompletions.toFloat() * 100).toInt().coerceIn(0, 100)
        } else {
            0
        }

        return PerfectDaysStats(
            totalPerfectDays = totalPerfectDays,
            perfectDaysStreak = perfectDaysStreak,
            currentStreak = currentPerfectStreak,
            totalCompletedHabits = totalCompletedCompletions,
            totalCompletionRate = completionRate,
            hasPendingPastDays = hasPendingPastDays
        )
    }
}

fun calculateHabitStrength(
    habit: Habit,
    logs: List<HabitLog>,
    todayStr: String? = null,
    pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
): Int {
    val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
    val today = if (todayStr != null) {
        try { java.time.LocalDate.parse(todayStr) } catch (e: Exception) { EffectiveDateHelper.today() }
    } else {
        EffectiveDateHelper.today()
    }
    val todayDateStr = today.toString()
    val startLocal = try {
        java.time.Instant.ofEpochMilli(validStartMillis).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
    } catch (e: Exception) { today }
    val startSdfStr = startLocal.toString()

    val habitLogs = logs.filter { it.habitId == habit.id && it.date >= startSdfStr && it.date <= todayDateStr }

    val completedEpochDays = habitLogs.filter { log ->
        isLogCompleted(habit, log)
    }.map {
        try { java.time.LocalDate.parse(it.date).toEpochDay().toInt() } catch (e: Exception) { 0 }
    }.toSet()

    if (PeriodicStreakCalculator.isPeriodicHabit(habit)) {
        if (startLocal.isAfter(today)) return 0
        val defaultTarget = when (habit.frequency) {
            "TIMES_WEEKLY" -> 3
            "TIMES_MONTHLY" -> 15
            HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> 5
            else -> 50
        }
        val periodDays = habit.getApproxPeriodicWindowDays().coerceAtLeast(1.0)
        val targetTimes = habit.getPeriodicTargetCount(defaultTarget)
        val limitDate = today.minusDays(29)
        val effectiveLimitDate = if (limitDate.isBefore(startLocal)) startLocal else limitDate
        val limitSdfStr = effectiveLimitDate.toString()

        val logsInWindow = habitLogs.filter { it.date >= limitSdfStr && it.date <= todayDateStr }
        val pausedDates = logsInWindow.filter { it.isPaused }.map { it.date }.toSet()
        val windowTotalDays = (java.time.temporal.ChronoUnit.DAYS.between(effectiveLimitDate, today) + 1L).toInt().coerceAtLeast(1)
        val activeWindowDays = (windowTotalDays - pausedDates.size).coerceAtLeast(0)
        if (activeWindowDays == 0) return 100

        if (habit.isNegative && habit.type == "NUMBER" && habit.isAggregateSum) {
            val hasExplicitCheckIn = logsInWindow.any { !it.isPaused && (it.value > 0f || it.value == -2f) }
            val explicitFailCount = logsInWindow.count { !it.isPaused && it.value == -1f }
            if (!hasExplicitCheckIn && explicitFailCount == 0) return 0
            val actualSum = logsInWindow.filter { !it.isPaused && it.value > 0f }.sumOf { it.value.toDouble() }
            val allowedMax = habit.targetValue.toDouble() * kotlin.math.ceil(activeWindowDays / periodDays).coerceAtLeast(1.0)
            val sumRatio = if (actualSum <= allowedMax || allowedMax <= 0.0) 1.0 else (allowedMax / actualSum)
            val cleanRatio = (activeWindowDays - explicitFailCount).coerceAtLeast(0).toDouble() / activeWindowDays.toDouble()
            return (kotlin.math.min(sumRatio, cleanRatio) * 100.0).toInt().coerceIn(0, 100)
        }
        if (habit.type == "NUMBER" && habit.isAggregateSum) {
            val actualSum = logsInWindow.filter { !it.isPaused && it.value > 0f }.sumOf { it.value.toDouble() }
            val expectedSum = (habit.targetValue.toDouble() * (activeWindowDays / periodDays)).coerceAtLeast(0.01)
            return ((actualSum / expectedSum) * 100.0).toInt().coerceIn(0, 100)
        }
        val completedInLastPeriod = logsInWindow.count { log ->
            !log.isPaused && isLogCompleted(habit, log)
        }
        val expectedCompletions = ((activeWindowDays / periodDays) * targetTimes.toDouble()).coerceAtLeast(1.0)
        return ((completedInLastPeriod.toDouble() / expectedCompletions) * 100.0).toInt().coerceIn(0, 100)
    }
    
    val logsByDate = habitLogs.associateBy { it.date }

    val pausedEpochDays = habitLogs.filter { it.isPaused }.map {
        try { java.time.LocalDate.parse(it.date).toEpochDay().toInt() } catch (e: Exception) { 0 }
    }.toSet()

    val todayEpoch = today.toEpochDay().toInt()
    val startEpoch = try {
        java.time.Instant.ofEpochMilli(validStartMillis).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toEpochDay().toInt()
    } catch (e: Exception) {
        (validStartMillis / 86400000L).toInt()
    }

    var weightedCompleted = 0
    var totalPossibleWeight = 0
    val totalDaysToCheck = 30

    val maxDays = if (todayEpoch - startEpoch + 1 < totalDaysToCheck) {
        todayEpoch - startEpoch + 1
    } else {
        totalDaysToCheck
    }

    if (maxDays <= 0) return 0

    for (i in 0 until maxDays) {
        val currentEpoch = todayEpoch - i
        val currentLocalDate = java.time.LocalDate.ofEpochDay(currentEpoch.toLong())
        val currentEpochStr = currentLocalDate.toString()
        val isScheduled = isHabitActiveOnDate(habit, currentEpochStr, habitLogs, todayDateStr)
        val isBonus = !isScheduled && HabitScheduleExceptionHelper.isBonusOnDate(habit, currentEpochStr)
        if ((!isScheduled && !isBonus) || pausedEpochDays.contains(currentEpoch)) {
            continue
        }
        val dayWeight = 20 + (totalDaysToCheck - i)

        if (isBonus) {
            val bonusSuccessful = completedEpochDays.contains(currentEpoch)
            if (bonusSuccessful) {
                weightedCompleted += dayWeight
                totalPossibleWeight += dayWeight
            }
            continue
        }

        val successful = completedEpochDays.contains(currentEpoch) ||
            HabitSchedulePackageCHelper.isAutoDeferralDateCompleted(habit, currentEpochStr, logsByDate[currentEpochStr], habitLogs, todayDateStr)

        val isPendingInWindow = getLogStatus(
            habit = habit,
            log = logsByDate[currentEpochStr],
            dateStr = currentEpochStr,
            startSdfStr = startSdfStr,
            todayStr = todayDateStr,
            isWeeklyTargetReached = false,
            logs = habitLogs,
            pendingWindowDays = pendingWindowDays
        ) == "PENDING"
        if (isPendingInWindow) {
            continue
        }

        if (successful) {
            weightedCompleted += dayWeight
        }
        totalPossibleWeight += dayWeight
    }

    val percentage = if (totalPossibleWeight > 0) {
        (weightedCompleted.toFloat() / totalPossibleWeight.toFloat() * 100).toInt()
    } else {
        0
    }
    return percentage.coerceIn(0, 100)
}
