package com.example.ui

import com.example.data.*
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.Date
import java.util.Locale

object HabitDetailStatsEngine {
    fun calculateHabitDetailUiState(
        habitId: Int?,
        habits: List<Habit>,
        logs: List<HabitLog>,
        lang: String,
        monthOffset: Int,
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
    ): HabitDetailUiState? {
        if (habitId == null) return null
        val habit = habits.find { it.id == habitId } ?: return null
        val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
        val startDate = try {
            Instant.ofEpochMilli(validStartMillis.coerceIn(946684800000L, 4102444800000L))
                .atZone(ZoneId.systemDefault()).toLocalDate()
        } catch (_: Throwable) {
            EffectiveDateHelper.today()
        }
        val startSdfStr = startDate.toString()
        val completedDateStr = habit.completedAt?.let {
            EffectiveDateHelper.epochMillisToEffectiveDateString(it)
        }
        val completedLocalDate = completedDateStr?.let {
            try { LocalDate.parse(it) } catch (e: Exception) { null }
        }
        val useCompletedTime = habit.isFinishable && habit.isCompletedGoal && completedLocalDate != null
        val effectiveLogs = if (useCompletedTime) {
            logs.filter { it.date <= completedDateStr!! }
        } else {
            logs
        }
        val referenceToday = if (useCompletedTime) completedLocalDate!! else EffectiveDateHelper.today()
        val today = referenceToday
        val diffMonths = ChronoUnit.MONTHS.between(
            startDate.withDayOfMonth(1),
            today.withDayOfMonth(1)
        ).toInt()
        val minMonthOffset = (-diffMonths).coerceAtMost(0)
        val maxMonthOffset = (-diffMonths).coerceAtLeast(0)
        val actualOffset = monthOffset.coerceIn(minMonthOffset, maxMonthOffset)
        val canPrevMonth = actualOffset > minMonthOffset
        val canNextMonth = actualOffset < maxMonthOffset
        val streakRes = HabitCalculationEngine.calculateStreakDetailed(
            habit,
            effectiveLogs,
            targetDateStr = if (useCompletedTime) completedDateStr else null,
            pendingWindowDays = pendingWindowDays
        )
        val currentStreak = streakRes.currentStreak
        val longestStreak = streakRes.longestStreak
        val hasPendingPastDays = if (useCompletedTime) false else streakRes.hasPendingPastDays
        val strength = HabitCalculationEngine.calculateHabitStrength(
            habit,
            effectiveLogs,
            todayStr = if (useCompletedTime) completedDateStr else null,
            pendingWindowDays = pendingWindowDays
        )
        val completionRate = HabitCalculationEngine.calculateCompletionRate(
            habit,
            effectiveLogs,
            todayStr = if (useCompletedTime) completedDateStr else null,
            pendingWindowDays = pendingWindowDays
        )
        val thisWeekCount = HabitCalculationEngine.getCompletedLogsCount(habit, effectiveLogs, "WEEK", referenceTimeMs = if (useCompletedTime) habit.completedAt else null)
        val thisMonthCount = HabitCalculationEngine.getCompletedLogsCount(habit, effectiveLogs, "MONTH", referenceTimeMs = if (useCompletedTime) habit.completedAt else null)
        val thisYearCount = HabitCalculationEngine.getCompletedLogsCount(habit, effectiveLogs, "YEAR", referenceTimeMs = if (useCompletedTime) habit.completedAt else null)
        val totalCount = HabitCalculationEngine.getCompletedLogsCount(habit, effectiveLogs, "ALL", referenceTimeMs = if (useCompletedTime) habit.completedAt else null)
        val habitLogs = effectiveLogs.filter { it.habitId == habitId }
        val logsByDate = habitLogs.associateBy { it.date }
        val isPeriodicType = habit.isPeriodicFrequency()
        val targetMonthDate = today.withDayOfMonth(1).plusMonths(actualOffset.toLong())
        val monthNameFormatter = DateTimeFormatter.ofPattern(
            "MMMM yyyy",
            when (lang) {
                "de" -> Locale.GERMANY
                "ka" -> Locale.forLanguageTag("ka")
                "zh" -> Locale.SIMPLIFIED_CHINESE
                "fr" -> Locale.FRANCE
                "ru" -> Locale.forLanguageTag("ru")
                else -> Locale.US
            }
        )
        val monthNameStr = targetMonthDate.format(monthNameFormatter)
        val currentMonthDaysCount = targetMonthDate.lengthOfMonth()
        val firstDayOfWeekOffset = (targetMonthDate.dayOfWeek.value - 1)
        val todayStr = today.toString()
        val daysList = mutableListOf<CalendarCellState?>()
        for (i in 0 until firstDayOfWeekOffset) {
            daysList.add(null)
        }
        for (i in 1..currentMonthDaysCount) {
            val dateVal = targetMonthDate.withDayOfMonth(i)
            val dateStr = dateVal.toString()
            val log = logsByDate[dateStr]
            val isExplicitlyFailed = log != null && log.value == -1f
            val isPeriodicMet = isPeriodicType && PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, dateStr, habitLogs, todayStr)
            val status = getLogStatus(habit, log, dateStr, startSdfStr, todayStr, isPeriodicMet, habitLogs, pendingWindowDays = pendingWindowDays)
            val isCompleted = status == "SUCCESS" || (!isExplicitlyFailed && (HabitSchedulePackageCHelper.isAutoDeferralDateCompleted(habit, dateStr, log, habitLogs, todayStr) || isPeriodicMet))

            daysList.add(CalendarCellState(id = dateStr, dayNum = i.toString(), isCompleted = isCompleted, status = status))
        }
        val targetStats = calculateTargetPeriodStats(habit, effectiveLogs, referenceToday)
        val weekdayStats = calculateWeekdayStats(
            habit = habit,
            logs = effectiveLogs,
            pendingWindowDays = pendingWindowDays,
            timeframeIndex = 3
        )
        val mondayOfCurrentWeek = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
        val numWeeks = 15
        val weekdayGridData = List(numWeeks) { weekOffset ->
            val weekStart = mondayOfCurrentWeek.minusWeeks((numWeeks - 1 - weekOffset).toLong())
            List(7) { dayOffset ->
                val cellDate = weekStart.plusDays(dayOffset.toLong())
                val dateStr = cellDate.toString()
                val log = logsByDate[dateStr]
                val isPeriodicMet = isPeriodicType &&
                    PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, dateStr, habitLogs, todayStr)
                val status = getLogStatus(habit, log, dateStr, startSdfStr, todayStr, isPeriodicMet, habitLogs, pendingWindowDays = pendingWindowDays)
                cellDate to status
            }
        }
        val weeksWithMonthLabels = Array(weekdayGridData.size) { "" }
        var lastMonth = -1
        var lastAddedIndex = -10
        weekdayGridData.forEachIndexed { index, weekDays ->
            val monday = weekDays.first().first
            val monthVal = monday.monthValue
            if (monthVal != lastMonth) {
                val formatter = DateTimeFormatter.ofPattern(
                    "MMM",
                    when (lang) {
                        "de" -> Locale.GERMANY
                        "ka" -> Locale.forLanguageTag("ka")
                        "zh" -> Locale.SIMPLIFIED_CHINESE
                        "fr" -> Locale.FRANCE
                        "ru" -> Locale.forLanguageTag("ru")
                        else -> Locale.US
                    }
                )
                val labelStr = monday.format(formatter)
                if (index - lastAddedIndex >= 3) {
                    weeksWithMonthLabels[index] = labelStr
                    lastAddedIndex = index
                } else if (lastAddedIndex == 0) {
                    weeksWithMonthLabels[0] = ""
                    weeksWithMonthLabels[index] = labelStr
                    lastAddedIndex = index
                }
                lastMonth = monthVal
            }
        }
        return HabitDetailUiState(
            habit = habit,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            strength = strength,
            thisWeekCount = thisWeekCount,
            thisMonthCount = thisMonthCount,
            thisYearCount = thisYearCount,
            totalCount = totalCount,
            calendarGridRows = daysList.chunked(7),
            monthName = monthNameStr,
            canPrevMonth = canPrevMonth,
            canNextMonth = canNextMonth,
            completionRate = completionRate,
            targetStats = targetStats,
            weekdayStats = weekdayStats,
            weekdayGridData = weekdayGridData,
            weeksWithMonthLabels = weeksWithMonthLabels.toList(),
            hasPendingPastDays = hasPendingPastDays
        )
    }

    /**
     * Computes completion percentages per weekday (0 = Monday .. 6 = Sunday)
     * for the requested timeframe: 0 = Month (30d), 1 = 3 Months (90d),
     * 2 = Year (365d), 3 = All Time.
     */
    fun calculateWeekdayStats(
        habit: Habit,
        logs: List<HabitLog>,
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays(),
        timeframeIndex: Int = 3
    ): List<Triple<Int, Int, Int>> {
        val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
        val startDate = try {
            Instant.ofEpochMilli(validStartMillis.coerceIn(946684800000L, 4102444800000L))
                .atZone(ZoneId.systemDefault()).toLocalDate()
        } catch (_: Throwable) {
            EffectiveDateHelper.today()
        }
        val completedDateStr = habit.completedAt?.let {
            EffectiveDateHelper.epochMillisToEffectiveDateString(it)
        }
        val completedLocalDate = completedDateStr?.let {
            try { LocalDate.parse(it) } catch (_: Exception) { null }
        }
        val useCompletedTime = habit.isFinishable && habit.isCompletedGoal && completedLocalDate != null
        val today = if (useCompletedTime) completedLocalDate!! else EffectiveDateHelper.today()
        val effectiveLogs = if (useCompletedTime) {
            logs.filter { it.habitId == habit.id && it.date <= completedDateStr!! }
        } else {
            logs.filter { it.habitId == habit.id }
        }
        val logsByDate = effectiveLogs.associateBy { it.date }
        val isPeriodicType = habit.isPeriodicFrequency()
        val startSdfStr = startDate.toString()
        val todayStr = today.toString()

        val rangeStart = when (timeframeIndex) {
            0 -> today.minusDays(29)
            1 -> today.minusDays(89)
            2 -> today.minusDays(364)
            else -> startDate
        }
        val effectiveStart = if (rangeStart.isBefore(startDate)) startDate else rangeStart

        val occurrences = IntArray(7)
        val completions = IntArray(7)
        var currentDay = effectiveStart
        if (!currentDay.isAfter(today)) {
            while (!currentDay.isAfter(today)) {
                val dateStr = currentDay.toString()
                val isActive = isHabitActiveOnDate(habit, dateStr, effectiveLogs, todayStr)
                val isBonus = !isActive && HabitScheduleExceptionHelper.isBonusOnDate(habit, dateStr)
                if (isActive || isBonus) {
                    val log = logsByDate[dateStr]
                    val dayOfWeekIndex = currentDay.dayOfWeek.value - 1
                    if (dayOfWeekIndex in 0..6) {
                        val isPeriodicMet = isPeriodicType &&
                            PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, dateStr, effectiveLogs, todayStr)
                        val status = getLogStatus(habit, log, dateStr, startSdfStr, todayStr, isPeriodicMet, effectiveLogs, pendingWindowDays = pendingWindowDays)
                        if (status != "PENDING" && status != "PAUSED" && status != "INACTIVE" && status != "REST") {
                            occurrences[dayOfWeekIndex]++
                            if (status == "SUCCESS") {
                                completions[dayOfWeekIndex]++
                            }
                        }
                    }
                }
                currentDay = currentDay.plusDays(1)
            }
        }
        return List(7) { index ->
            val total = occurrences[index]
            val completed = completions[index]
            val pct = if (total > 0) (completed.toFloat() / total.toFloat() * 100).toInt() else 0
            Triple(index, completed, pct)
        }
    }
}