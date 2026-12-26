package com.example.data

import java.text.SimpleDateFormat
import java.util.*

object HabitCompletionCalculators {

    fun calculateCompletionRate(
        habit: Habit,
        logs: List<HabitLog>,
        todayStr: String? = null,
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
    ): Int {
        val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
        val startSdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val startSdfStr = startSdf.format(Date(validStartMillis))

        val limitDateStr = todayStr ?: "9999-12-31"
        val habitLogs = logs.filter { it.habitId == habit.id && it.date >= startSdfStr && it.date <= limitDateStr }
        
        val completedEpochDays = habitLogs.filter { log ->
            isLogCompleted(habit, log)
        }.map { HabitCalculationEngine.dateToEpochDaysFast(it.date) }.toSet()
        
        if (habit.isPeriodicFrequency()) {
            val today = if (todayStr != null) {
                try { java.time.LocalDate.parse(todayStr) } catch (_: Exception) { EffectiveDateHelper.today() }
            } else {
                EffectiveDateHelper.today()
            }
            val habitStartDate = try {
                java.time.Instant.ofEpochMilli(validStartMillis.coerceAtLeast(946684800000L))
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            } catch (_: Exception) {
                today
            }
            if (habitStartDate.isAfter(today)) return 0

            val defaultTarget = when (habit.frequency) {
                "TIMES_WEEKLY" -> 3
                "TIMES_MONTHLY" -> 15
                HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> 5
                else -> 50
            }
            val periodDays = habit.getApproxPeriodicWindowDays().coerceAtLeast(1.0)
            val targetTimes = habit.getPeriodicTargetCount(defaultTarget)
            val pausedDates = habitLogs.filter { it.isPaused }.map { it.date }.toSet()
            val totalElapsedDays = (java.time.temporal.ChronoUnit.DAYS.between(habitStartDate, today) + 1L).coerceAtLeast(1L)
            val activeElapsedDays = (totalElapsedDays - pausedDates.size).coerceAtLeast(1L)

            if (habit.isNegative && habit.type == "NUMBER" && habit.isAggregateSum) {
                val hasExplicitCheckIn = habitLogs.any { !it.isPaused && (it.value > 0f || it.value == -2f) }
                val explicitFailCount = habitLogs.count { !it.isPaused && it.value == -1f }
                if (!hasExplicitCheckIn && explicitFailCount == 0) return 0
                val actualSum = habitLogs.filter { !it.isPaused && it.value > 0f }.sumOf { it.value.toDouble() }
                val elapsedPeriods = kotlin.math.ceil(activeElapsedDays / periodDays).coerceAtLeast(1.0)
                val allowedMax = habit.targetValue.toDouble() * elapsedPeriods
                val sumRatio = if (actualSum <= allowedMax || allowedMax <= 0.0) 1.0 else (allowedMax / actualSum)
                val cleanRatio = (activeElapsedDays - explicitFailCount).coerceAtLeast(0).toDouble() / activeElapsedDays.toDouble()
                return (kotlin.math.min(sumRatio, cleanRatio) * 100.0).toInt().coerceIn(0, 100)
            }

            if (habit.type == "NUMBER" && habit.isAggregateSum) {
                val actualSum = habitLogs.filter { !it.isPaused && it.value > 0f }.sumOf { it.value.toDouble() }
                val expectedSum = (habit.targetValue.toDouble() * (activeElapsedDays / periodDays)).coerceAtLeast(0.01)
                return ((actualSum / expectedSum) * 100.0).toInt().coerceIn(0, 100)
            }

            val completedCount = habitLogs.count { !it.isPaused && isLogCompleted(habit, it) }
            val expectedUpToToday = ((activeElapsedDays / periodDays) * targetTimes.toDouble()).coerceAtLeast(1.0)
            return ((completedCount / expectedUpToToday) * 100.0).toInt().coerceIn(0, 100)
        }
        
        val pausedEpochDays = habitLogs.filter { it.isPaused }.map { HabitCalculationEngine.dateToEpochDaysFast(it.date) }.toSet()

        val todayEpoch = if (todayStr != null) {
            try { java.time.LocalDate.parse(todayStr).toEpochDay().toInt() } catch (e: Exception) { EffectiveDateHelper.todayEpochDay().toInt() }
        } else {
            EffectiveDateHelper.todayEpochDay().toInt()
        }
        val refTodayStr = java.time.LocalDate.ofEpochDay(todayEpoch.toLong()).toString()
        val logsByDate = habitLogs.associateBy { it.date }
        val startEpoch = HabitCalculationEngine.millisToEpochDays(validStartMillis)

        if (startEpoch > todayEpoch) return 0

        var completedDays = 0
        var totalDays = 0

        val getDayStr = { ep: Int ->
            val localDate = java.time.LocalDate.ofEpochDay(ep.toLong())
            String.format(Locale.US, "%04d-%02d-%02d", localDate.year, localDate.monthValue, localDate.dayOfMonth)
        }

        for (d in startEpoch..todayEpoch) {
            val dStr = getDayStr(d)
            val isScheduled = isHabitActiveOnDate(habit, dStr, habitLogs, refTodayStr)
            val isBonus = !isScheduled && HabitScheduleExceptionHelper.isBonusOnDate(habit, dStr)
            if ((!isScheduled && !isBonus) || pausedEpochDays.contains(d)) {
                continue
            }
            if (isBonus) {
                val bonusSuccessful = completedEpochDays.contains(d)
                if (bonusSuccessful) {
                    totalDays++
                    completedDays++
                }
                continue
            }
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
                continue
            }
            totalDays++
            if (completedEpochDays.contains(d) ||
                HabitSchedulePackageCHelper.isAutoDeferralDateCompleted(habit, dStr, logsByDate[dStr], habitLogs, refTodayStr)
            ) {
                completedDays++
            }
        }

        return if (totalDays > 0) {
            (completedDays.toFloat() / totalDays.toFloat() * 100).toInt().coerceIn(0, 100)
        } else {
            0
        }
    }

    fun getCompletedLogsCount(habit: Habit, logs: List<HabitLog>, period: String, referenceTimeMs: Long? = null): Int {
        val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
        val habitStartDate = try {
            java.time.Instant.ofEpochMilli(validStartMillis.coerceAtLeast(946684800000L))
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        } catch (_: Exception) { EffectiveDateHelper.today() }

        val systemToday = EffectiveDateHelper.today()
        val refDate = if (referenceTimeMs != null) {
            val parsedRef = try {
                java.time.LocalDate.parse(EffectiveDateHelper.epochMillisToEffectiveDateString(referenceTimeMs))
            } catch (_: Exception) { systemToday }
            if (parsedRef.isAfter(systemToday)) systemToday else parsedRef
        } else {
            systemToday
        }

        if (habitStartDate.isAfter(refDate)) return 0

        val periodStart = when (period) {
            "WEEK" -> refDate.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
            "MONTH" -> refDate.withDayOfMonth(1)
            "YEAR" -> refDate.withDayOfYear(1)
            else -> habitStartDate
        }
        val effectiveStart = if (periodStart.isBefore(habitStartDate)) habitStartDate else periodStart
        if (effectiveStart.isAfter(refDate)) return 0

        val habitLogs = logs.filter { it.habitId == habit.id && !it.isPaused }
        if (habit.type == "NUMBER" && habit.isAggregateSum && PeriodicStreakCalculator.isPeriodicHabit(habit)) {
            return countCompletedAggregatePeriodsInRange(
                habit = habit,
                habitLogs = habitLogs,
                rangeStart = effectiveStart,
                rangeEnd = refDate,
                maxCutoffDate = refDate
            )
        }

        val startStr = effectiveStart.toString()
        val endStr = refDate.toString()
        val refTodayStr = refDate.toString()
        return habitLogs.count { log ->
            log.date in startStr..endStr &&
                HabitSchedulePackageCHelper.isAutoDeferralDateCompleted(habit, log.date, log, habitLogs, refTodayStr)
        }
    }

    fun countCompletedAggregatePeriodsInRange(
        habit: Habit,
        habitLogs: List<HabitLog>,
        rangeStart: java.time.LocalDate,
        rangeEnd: java.time.LocalDate,
        maxCutoffDate: java.time.LocalDate = EffectiveDateHelper.today()
    ): Int {
        val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
        val habitStartDate = try {
            java.time.Instant.ofEpochMilli(validStartMillis.coerceAtLeast(946684800000L))
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        } catch (_: Exception) { maxCutoffDate }

        val effectiveCutoff = maxCutoffDate
        val effRangeStart = if (rangeStart.isBefore(habitStartDate)) habitStartDate else rangeStart
        val effRangeEnd = if (rangeEnd.isAfter(effectiveCutoff)) effectiveCutoff else rangeEnd
        if (habitStartDate.isAfter(effectiveCutoff) || effRangeStart.isAfter(effRangeEnd)) return 0

        val validLogs = habitLogs.filter { !it.isPaused && it.habitId == habit.id }
        val startStr = habitStartDate.toString()
        val cutoffStr = effectiveCutoff.toString()
        val filteredLogs = validLogs.filter { it.date in startStr..cutoffStr }.sortedBy { it.date }
        if (filteredLogs.isEmpty()) return 0

        var count = 0
        if (habit.isCalendarPeriodicMode()) {
            var cursor = habitStartDate
            while (!cursor.isAfter(effectiveCutoff)) {
                val win = habit.resolvePeriodicWindow(
                    curDate = cursor,
                    habitStartDate = habitStartDate,
                    isCalendar = true,
                    todayDate = effectiveCutoff
                )
                val pEffStartStr = win.windowStart.toString()
                val pEffEndStr = (if (win.periodEnd.isAfter(effectiveCutoff)) effectiveCutoff else win.periodEnd).toString()
                val periodLogs = filteredLogs.filter { it.date in pEffStartStr..pEffEndStr }

                val anchorDateStr: String? = if (habit.isNegative) {
                    val hasAnyCheckIn = periodLogs.any { it.value > 0f || it.value == -2f }
                    val hasExplicitFail = periodLogs.any { it.value == -1f }
                    val sum = periodLogs.filter { it.value > 0f }.sumOf { it.value.toDouble() }.toFloat()
                    if (hasAnyCheckIn && !hasExplicitFail && sum <= habit.targetValue) {
                        periodLogs.lastOrNull { it.value > 0f || it.value == -2f }?.date
                    } else null
                } else {
                    var runningSum = 0.0
                    var reachedDate: String? = null
                    for (l in periodLogs) {
                        if (l.value == -2f) {
                            reachedDate = l.date
                            break
                        }
                        if (l.value > 0f) {
                            runningSum += l.value.toDouble()
                            if (runningSum >= habit.targetValue.toDouble()) {
                                reachedDate = l.date
                                break
                            }
                        }
                    }
                    reachedDate
                }

                if (anchorDateStr != null) {
                    val anchorDate = try { java.time.LocalDate.parse(anchorDateStr) } catch (_: Exception) { null }
                    if (anchorDate != null && !anchorDate.isBefore(effRangeStart) && !anchorDate.isAfter(effRangeEnd)) {
                        count++
                    }
                }
                cursor = win.periodEnd.plusDays(1)
            }
            return count
        }

        // Rolling mode
        val windowDays = habit.getApproxPeriodicWindowDays().toLong().coerceAtLeast(1L)
        if (habit.isNegative) {
            var winStart = habitStartDate
            while (!winStart.isAfter(effectiveCutoff)) {
                val winEnd = winStart.plusDays(windowDays - 1L).let { if (it.isAfter(effectiveCutoff)) effectiveCutoff else it }
                val wStartStr = winStart.toString()
                val wEndStr = winEnd.toString()
                val windowLogs = filteredLogs.filter { it.date in wStartStr..wEndStr }
                val hasAnyCheckIn = windowLogs.any { it.value > 0f || it.value == -2f }
                val hasExplicitFail = windowLogs.any { it.value == -1f }
                val sum = windowLogs.filter { it.value > 0f }.sumOf { it.value.toDouble() }.toFloat()
                if (hasAnyCheckIn && !hasExplicitFail && sum <= habit.targetValue) {
                    val anchorDateStr = windowLogs.lastOrNull { it.value > 0f || it.value == -2f }?.date
                    val anchorDate = anchorDateStr?.let { try { java.time.LocalDate.parse(it) } catch (_: Exception) { null } }
                    if (anchorDate != null && !anchorDate.isBefore(effRangeStart) && !anchorDate.isAfter(effRangeEnd)) {
                        count++
                    }
                }
                winStart = winStart.plusDays(windowDays)
            }
        } else {
            var eligibleStart = habitStartDate
            val positiveLogs = filteredLogs.filter { it.value > 0f || it.value == -2f }
            val dateLogsPairs = positiveLogs.mapNotNull { l ->
                try { java.time.LocalDate.parse(l.date) to l } catch (_: Exception) { null }
            }
            for ((curDate, log) in dateLogsPairs) {
                val winStart = curDate.minusDays(windowDays - 1L).let { if (it.isBefore(eligibleStart)) eligibleStart else it }
                val logsInWindow = dateLogsPairs.filter { (d, _) -> !d.isBefore(winStart) && !d.isAfter(curDate) }
                val sum = logsInWindow.filter { (_, l) -> l.value > 0f }.sumOf { (_, l) -> l.value.toDouble() }.toFloat()
                if (sum >= habit.targetValue || log.value == -2f) {
                    if (!curDate.isBefore(effRangeStart) && !curDate.isAfter(effRangeEnd)) {
                        count++
                    }
                    eligibleStart = curDate.plusDays(1)
                }
            }
        }
        return count
    }
}
