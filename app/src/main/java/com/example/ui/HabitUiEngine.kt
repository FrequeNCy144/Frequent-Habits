package com.example.ui

import com.example.data.*
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale

object HabitUiEngine {

    fun calculateMinWeekStartMillis(habits: List<Habit>, archHabits: List<Habit>, logs: List<HabitLog>): Long {
        val all = habits + archHabits
        var earliestMs = if (all.isNotEmpty()) {
            all.map { if (it.startDate > 946684800000L) it.startDate else it.createdAt }.minOrNull() ?: System.currentTimeMillis()
        } else System.currentTimeMillis()
        if (logs.isNotEmpty()) {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val earliestLogMs = logs.mapNotNull { log ->
                try { sdf.parse(log.date)?.time } catch (e: Exception) { null }
            }.minOrNull()
            if (earliestLogMs != null) earliestMs = minOf(earliestMs, earliestLogMs)
        }
        earliestMs = minOf(earliestMs, EffectiveDateHelper.todayEpochMillisNoon())
        val cal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            timeInMillis = earliestMs
            val dayOfWeek = get(Calendar.DAY_OF_WEEK)
            val daysToSubtract = (dayOfWeek - Calendar.MONDAY + 7) % 7
            add(Calendar.DAY_OF_YEAR, -daysToSubtract)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun calculateMinDateStr(habits: List<Habit>, archHabits: List<Habit>, logs: List<HabitLog>): String {
        val all = habits + archHabits
        var earliestMs = if (all.isNotEmpty()) {
            all.map { if (it.startDate > 946684800000L) it.startDate else it.createdAt }.minOrNull() ?: System.currentTimeMillis()
        } else System.currentTimeMillis()
        if (logs.isNotEmpty()) {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val earliestLogMs = logs.mapNotNull { log ->
                try { sdf.parse(log.date)?.time } catch (e: Exception) { null }
            }.minOrNull()
            if (earliestLogMs != null) earliestMs = minOf(earliestMs, earliestLogMs)
        }
        earliestMs = minOf(earliestMs, EffectiveDateHelper.todayEpochMillisNoon())
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(earliestMs))
    }

    fun calculateOldestHabitDateMs(active: List<Habit>, arch: List<Habit>, logs: List<HabitLog>): Long {
        val habits = active + arch
        var earliestMs = if (habits.isNotEmpty()) {
            habits.map {
                if (it.startDate > 946684800000L) it.startDate else it.createdAt
            }.minOrNull() ?: System.currentTimeMillis()
        } else System.currentTimeMillis()
        if (logs.isNotEmpty()) {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val earliestLogMs = logs.mapNotNull { log ->
                try { sdf.parse(log.date)?.time } catch (e: Exception) { null }
            }.minOrNull()
            if (earliestLogMs != null) earliestMs = minOf(earliestMs, earliestLogMs)
        }
        return earliestMs
    }

    fun calculateHeatmapCanPrevMonth(monthCal: Calendar, activeHabits: List<Habit>, archHabits: List<Habit>, logs: List<HabitLog>): Boolean {
        val oldestHabitDateMs = calculateOldestHabitDateMs(activeHabits, archHabits, logs)
        val oldestCal = Calendar.getInstance().apply { timeInMillis = oldestHabitDateMs }
        val currentCalMonth = monthCal.get(Calendar.MONTH) + monthCal.get(Calendar.YEAR) * 12
        val oldestCalMonth = oldestCal.get(Calendar.MONTH) + oldestCal.get(Calendar.YEAR) * 12
        return currentCalMonth > oldestCalMonth
    }

    fun calculateTodayProgress(habits: List<Habit>, logs: List<HabitLog>, date: String): Pair<Int, Int> {
        val logsMap = logs.filter { it.date == date }.associateBy { it.habitId }
        val activeHabits = habits.filter { habit ->
            val isCompletedInFuture = if (habit.isFinishable && habit.isCompletedGoal && habit.completedAt != null) {
                val compDateStr = EffectiveDateHelper.epochMillisToEffectiveDateString(habit.completedAt)
                date > compDateStr
            } else false
            !isCompletedInFuture && !habit.isArchived && (
                isHabitActiveOnDate(habit, date, logs) ||
                    HabitScheduleExceptionHelper.isBonusOnDate(habit, date) ||
                    logsMap.containsKey(habit.id)
            )
        }
        val logsByHabit = logs.groupBy { it.habitId }
        var completedCount = 0
        var nonPausedActiveCount = 0
        activeHabits.forEach { habit ->
            val habitLogs = logsByHabit[habit.id].orEmpty()
            val log = logsMap[habit.id]
            val isPaused = log != null && log.isPaused
            if (!isPaused) {
                val isScheduled = isHabitActiveOnDate(habit, date, habitLogs)
                val isBonusOrLoggedOnly = !isScheduled && (
                    HabitScheduleExceptionHelper.isBonusOnDate(habit, date) || log != null
                )
                if (isBonusOrLoggedOnly) {
                    val isExplicitlyFailed = log != null && log.value == -1f
                    if (!isExplicitlyFailed && log != null && isLogCompleted(habit, log)) {
                        nonPausedActiveCount++
                        completedCount++
                    }
                } else {
                    val isBufferOptional = com.example.data.PeriodicStreakCalculator.isPeriodicBufferDay(habit, date, habitLogs)
                    if (!isBufferOptional) {
                        nonPausedActiveCount++
                        val isExplicitlyFailed = log != null && log.value == -1f
                        val isDoneToday = isLogCompleted(habit, log)
                        val isPeriodic = com.example.data.PeriodicStreakCalculator.isPeriodicHabit(habit)
                        val isPeriodicMet = isPeriodic &&
                            com.example.data.PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, date, habitLogs)
                        val isSuccessful = !isExplicitlyFailed && (isDoneToday || isPeriodicMet)
                        if (isSuccessful) {
                            completedCount++
                        }
                    }
                }
            }
        }
        return completedCount to nonPausedActiveCount
    }

    fun calculateActiveHabitUiItems(habits: List<Habit>, logs: List<HabitLog>, date: String): List<HabitUiItem> {
        val logsForDateMap = logs.filter { it.date == date }.associateBy { it.habitId }
        val activeHabits = habits.filter { habit ->
            val isCompletedInFuture = if (habit.isFinishable && habit.isCompletedGoal && habit.completedAt != null) {
                val compDateStr = EffectiveDateHelper.epochMillisToEffectiveDateString(habit.completedAt)
                date > compDateStr
            } else false
            !isCompletedInFuture && (
                isHabitActiveOnDate(habit, date, logs) ||
                    HabitScheduleExceptionHelper.isBonusOnDate(habit, date) ||
                    logsForDateMap.containsKey(habit.id)
            )
        }
        val mappedItems = activeHabits.map { habit ->
            val log = logsForDateMap[habit.id]
            val currentValue = log?.value ?: 0f
            val hasLog = log != null
            val isPaused = log?.isPaused == true
            val isMinimalViable = log?.isMinimalViable == true
            val isSwappedDay = HabitScheduleExceptionHelper.isSwappedInOnDate(habit, date)
            val swapReplacedDate = if (isSwappedDay) HabitScheduleExceptionHelper.getSwapReplacedDate(habit, date) else null
            val isBonusDay = !isHabitActiveOnDate(habit, date, logs) && HabitScheduleExceptionHelper.isBonusOnDate(habit, date)
            val effectiveTargetValue = if (isMinimalViable && habit.type == "NUMBER" && habit.minimalViableValue != null) {
                habit.minimalViableValue
            } else habit.targetValue

            var status = when {
                isPaused -> "PAUSED"
                log == null -> "PENDING"
                log.value == -3f -> "PENDING"
                log.value == -1f -> "FAILED"
                log.value == -2f -> "SUCCESS"
                log.value == 0f -> "PENDING"
                else -> {
                    if (habit.type == "BINARY") {
                        if (habit.isNegative) "FAILED" else "SUCCESS"
                    } else {
                        if (habit.isNegative) {
                            if (log.value > effectiveTargetValue) "FAILED" else "SUCCESS"
                        } else {
                            if (log.value >= effectiveTargetValue) "SUCCESS" else "PENDING"
                        }
                    }
                }
            }

            // Calculation of Weekly Period targets
            var isWeeklyTargetReached = false
            var weeklyLoggedCount = 0
            var weeklyTargetCount = 0
            var isWeeklyNumeric = false
            var weeklySum = 0f

            if (habit.frequency == "TIMES_WEEKLY") {
                val curDate = try { LocalDate.parse(date) } catch (e: Exception) { com.example.data.EffectiveDateHelper.today() }
                val isCalendar = habit.isCalendarPeriodicMode()
                val startOfWindow = if (isCalendar) {
                    curDate.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                } else {
                    curDate.minusDays(6)
                }
                val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
                val habitStartDate = try {
                    java.time.Instant.ofEpochMilli(validStartMillis.coerceAtLeast(946684800000L)).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                } catch (e: Exception) { curDate }

                val effectiveStart = if (startOfWindow.isBefore(habitStartDate)) habitStartDate else startOfWindow
                val startOfWindowStr = effectiveStart.toString()
                val endOfWindowStr = curDate.toString()
                val habitLogsInWindow = logs.filter { l ->
                    l.habitId == habit.id && l.date >= startOfWindowStr && l.date <= endOfWindowStr
                }

                val pausedInWindow = habitLogsInWindow.count { it.isPaused }

                if (habit.type == "NUMBER" && habit.isAggregateSum) {
                    isWeeklyNumeric = true
                    val effectiveTarget = habit.targetValue
                    weeklySum = habitLogsInWindow.filter { !it.isPaused && it.value > 0f }.sumOf { it.value.toDouble() }.toFloat()
                    val hasAnyCheckInInWindow = habitLogsInWindow.any { !it.isPaused && (it.value > 0f || it.value == -2f) }
                    val hasExplicitFailInWindow = habitLogsInWindow.any { !it.isPaused && it.value == -1f }
                    isWeeklyTargetReached = if (habit.isNegative) {
                        hasAnyCheckInInWindow && !hasExplicitFailInWindow && weeklySum <= effectiveTarget
                    } else {
                        weeklySum >= effectiveTarget
                    }
                    val isExplicitFail = log != null && log.value == -1f && !isPaused
                    status = when {
                        isPaused -> "PAUSED"
                        isExplicitFail -> "FAILED"
                        habit.isNegative -> when {
                            log != null && (log.value == -2f || log.value > 0f) ->
                                if (log.value > effectiveTarget || weeklySum > effectiveTarget) "FAILED" else "SUCCESS"
                            weeklySum > effectiveTarget -> "FAILED"
                            else -> "PENDING"
                        }
                        isWeeklyTargetReached -> "SUCCESS"
                        else -> "PENDING"
                    }
                } else {
                    val rawTarget = habit.getPeriodicTargetCount(3)
                    weeklyTargetCount = rawTarget
                    weeklyLoggedCount = habitLogsInWindow.count { !it.isPaused && isLogCompleted(habit, it) }
                    val adjustedTarget = (weeklyTargetCount - pausedInWindow).coerceAtLeast(1)
                    isWeeklyTargetReached = weeklyLoggedCount >= adjustedTarget
                }
            }

            // Calculation of Monthly Period targets
            var isMonthlyTargetReached = false
            var monthlyLoggedCount = 0
            var monthlyTargetCount = 0
            var isMonthlyNumeric = false
            var monthlySum = 0f

            if (habit.frequency == "TIMES_MONTHLY") {
                val curDate = try { LocalDate.parse(date) } catch (e: Exception) { com.example.data.EffectiveDateHelper.today() }
                val isCalendar = habit.isCalendarPeriodicMode()
                val startOfWindow = if (isCalendar) {
                    curDate.withDayOfMonth(1)
                } else {
                    curDate.minusDays(29)
                }
                val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
                val habitStartDate = try {
                    java.time.Instant.ofEpochMilli(validStartMillis.coerceAtLeast(946684800000L)).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                } catch (e: Exception) { curDate }

                val effectiveStart = if (startOfWindow.isBefore(habitStartDate)) habitStartDate else startOfWindow
                val startStr = effectiveStart.toString()
                val endStr = curDate.toString()
                val habitLogsInWindow = logs.filter { l ->
                    l.habitId == habit.id && l.date >= startStr && l.date <= endStr
                }

                if (habit.type == "NUMBER" && habit.isAggregateSum) {
                    isMonthlyNumeric = true
                    val effectiveNumericTarget = habit.targetValue
                    monthlySum = habitLogsInWindow.filter { !it.isPaused && it.value > 0f }.sumOf { it.value.toDouble() }.toFloat()
                    val hasAnyCheckInInWindow = habitLogsInWindow.any { !it.isPaused && (it.value > 0f || it.value == -2f) }
                    val hasExplicitFailInWindow = habitLogsInWindow.any { !it.isPaused && it.value == -1f }
                    isMonthlyTargetReached = if (habit.isNegative) {
                        hasAnyCheckInInWindow && !hasExplicitFailInWindow && monthlySum <= effectiveNumericTarget
                    } else {
                        monthlySum >= effectiveNumericTarget
                    }
                    val isExplicitFail = log != null && log.value == -1f && !isPaused
                    status = when {
                        isPaused -> "PAUSED"
                        isExplicitFail -> "FAILED"
                        habit.isNegative -> when {
                            log != null && (log.value == -2f || log.value > 0f) ->
                                if (log.value > effectiveNumericTarget || monthlySum > effectiveNumericTarget) "FAILED" else "SUCCESS"
                            monthlySum > effectiveNumericTarget -> "FAILED"
                            else -> "PENDING"
                        }
                        isMonthlyTargetReached -> "SUCCESS"
                        else -> "PENDING"
                    }
                } else {
                    val rawTargetCount = habit.getPeriodicTargetCount(15)
                    monthlyTargetCount = rawTargetCount
                    val pausedInWindow = habitLogsInWindow.count { it.isPaused }
                    monthlyLoggedCount = habitLogsInWindow.count { !it.isPaused && isLogCompleted(habit, it) }
                    val adjustedTarget = (monthlyTargetCount - pausedInWindow).coerceAtLeast(1)
                    isMonthlyTargetReached = monthlyLoggedCount >= adjustedTarget
                }
            }

            var isYearlyTargetReached = false
            var yearlyLoggedCount = 0
            var yearlyTargetCount = 0
            var isYearlyNumeric = false
            var yearlySum = 0f

            if (habit.frequency == "TIMES_YEARLY") {
                val curDate = try { LocalDate.parse(date) } catch (e: Exception) { com.example.data.EffectiveDateHelper.today() }
                val isCalendar = habit.isCalendarPeriodicMode()
                val startOfWindow = if (isCalendar) {
                    curDate.withDayOfYear(1)
                } else {
                    curDate.minusDays(364)
                }
                val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
                val habitStartDate = try {
                    java.time.Instant.ofEpochMilli(validStartMillis.coerceAtLeast(946684800000L)).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                } catch (e: Exception) { curDate }

                val effectiveStart = if (startOfWindow.isBefore(habitStartDate)) habitStartDate else startOfWindow
                val startStr = effectiveStart.toString()
                val endStr = curDate.toString()
                val habitLogsInWindow = logs.filter { l ->
                    l.habitId == habit.id && l.date >= startStr && l.date <= endStr
                }

                if (habit.type == "NUMBER" && habit.isAggregateSum) {
                    isYearlyNumeric = true
                    val effectiveNumericTarget = habit.targetValue
                    yearlySum = habitLogsInWindow.filter { !it.isPaused && it.value > 0f }.sumOf { it.value.toDouble() }.toFloat()
                    val hasAnyCheckInInWindow = habitLogsInWindow.any { !it.isPaused && (it.value > 0f || it.value == -2f) }
                    val hasExplicitFailInWindow = habitLogsInWindow.any { !it.isPaused && it.value == -1f }
                    isYearlyTargetReached = if (habit.isNegative) {
                        hasAnyCheckInInWindow && !hasExplicitFailInWindow && yearlySum <= effectiveNumericTarget
                    } else {
                        yearlySum >= effectiveNumericTarget
                    }
                    val isExplicitFail = log != null && log.value == -1f && !isPaused
                    status = when {
                        isPaused -> "PAUSED"
                        isExplicitFail -> "FAILED"
                        habit.isNegative -> when {
                            log != null && (log.value == -2f || log.value > 0f) ->
                                if (log.value > effectiveNumericTarget || yearlySum > effectiveNumericTarget) "FAILED" else "SUCCESS"
                            yearlySum > effectiveNumericTarget -> "FAILED"
                            else -> "PENDING"
                        }
                        isYearlyTargetReached -> "SUCCESS"
                        else -> "PENDING"
                    }
                } else {
                    val rawTargetCount = habit.getPeriodicTargetCount(50)
                    yearlyTargetCount = rawTargetCount
                    val pausedInWindow = habitLogsInWindow.count { it.isPaused }
                    yearlyLoggedCount = habitLogsInWindow.count { !it.isPaused && isLogCompleted(habit, it) }
                    val adjustedTarget = (yearlyTargetCount - pausedInWindow).coerceAtLeast(1)
                    isYearlyTargetReached = yearlyLoggedCount >= adjustedTarget
                }
            }

            val isPeriodicTargetReachedForRest = (isWeeklyTargetReached || isMonthlyTargetReached || isYearlyTargetReached) &&
                (!(habit.type == "NUMBER" && habit.isAggregateSum) || habit.isNegative)
            if (isPeriodicTargetReachedForRest && !isPaused && !isBonusDay && log?.value == -3f) {
                status = "REST"
            }

            val isCompleted = status == "SUCCESS"
            val isFailed = status == "FAILED"
            val isRest = status == "REST"

            val isPeriodicBufferOptional = !isPaused && !isFailed && !isCompleted && !isRest &&
                com.example.data.PeriodicStreakCalculator.isPeriodicBufferDay(habit, date, logs)
            val (streakVal, _) = HabitCalculationEngine.calculateStreak(habit, logs, targetDateStr = date)
            val totalAchievedValue = if (habit.isFinishable) HabitCalculationEngine.calculateTotalAchievedValue(habit, logs) else 0f
            val isGoalTargetReached = habit.isFinishable && !habit.isCompletedGoal && HabitCalculationEngine.isGoalTargetReached(habit, logs)
            HabitUiItem(
                habit = habit,
                currentValue = currentValue,
                isCompleted = isCompleted,
                isFailed = isFailed,
                isPaused = isPaused,
                hasLog = hasLog,
                isWeeklyTargetReached = isWeeklyTargetReached,
                weeklyLoggedCount = weeklyLoggedCount,
                weeklyTargetCount = weeklyTargetCount,
                streak = streakVal,
                isMinimalViable = isMinimalViable,
                totalAchievedValue = totalAchievedValue,
                isGoalTargetReached = isGoalTargetReached,
                isMonthlyTargetReached = isMonthlyTargetReached,
                monthlyLoggedCount = monthlyLoggedCount,
                monthlyTargetCount = monthlyTargetCount,
                isWeeklyNumeric = isWeeklyNumeric,
                weeklySum = weeklySum,
                isMonthlyNumeric = isMonthlyNumeric,
                monthlySum = monthlySum,
                isYearlyTargetReached = isYearlyTargetReached,
                yearlyLoggedCount = yearlyLoggedCount,
                yearlyTargetCount = yearlyTargetCount,
                isYearlyNumeric = isYearlyNumeric,
                yearlySum = yearlySum,
                isPeriodicBufferOptional = isPeriodicBufferOptional,
                isSwappedDay = isSwappedDay,
                swapReplacedDate = swapReplacedDate,
                isBonusDay = isBonusDay,
                isRest = isRest
            )
        }
        val itemsById = mappedItems.associateBy { it.habit.id }
        val rootItems = mappedItems.filter { it.habit.stackedOnHabitId == null || !itemsById.containsKey(it.habit.stackedOnHabitId) }
        val childrenMap = mappedItems.filter { it.habit.stackedOnHabitId != null && itemsById.containsKey(it.habit.stackedOnHabitId) }
            .groupBy { it.habit.stackedOnHabitId!! }
        val orderedItems = mutableListOf<HabitUiItem>()
        fun addWithChildren(item: HabitUiItem) {
            orderedItems.add(item)
            childrenMap[item.habit.id]?.forEach { child -> addWithChildren(child) }
        }
        rootItems.forEach { root -> addWithChildren(root) }
        return orderedItems
    }

    fun calculateProfileStats(habits: List<Habit>, logs: List<HabitLog>, perfectDaysState: PerfectDaysStats): ProfileStats {
        val totalGlobalCompletions = habits.sumOf { habit ->
            val compDateStr = habit.completedAt?.let {
                EffectiveDateHelper.epochMillisToEffectiveDateString(it)
            }
            val effectiveLogs = if (habit.isFinishable && habit.isCompletedGoal && compDateStr != null) {
                logs.filter { it.date <= compDateStr }
            } else logs
            HabitCalculationEngine.getCompletedLogsCount(habit, effectiveLogs, "ALL", referenceTimeMs = if (habit.isFinishable && habit.isCompletedGoal) habit.completedAt else null)
        }
        val unlockedCompletions = listOf(10, 50, 200, 500, 1000).count { totalGlobalCompletions >= it }
        val perfectDaysStreak = perfectDaysState.perfectDaysStreak
        val unlockedPerfectDays = listOf(7, 30, 100, 365, 1000).count { perfectDaysStreak >= it }
        val habitStreaks = habits.map { habit ->
            val compDateStr = if (habit.isFinishable && habit.isCompletedGoal) {
                habit.completedAt?.let { EffectiveDateHelper.epochMillisToEffectiveDateString(it) }
            } else null
            val effectiveLogs = if (compDateStr != null) {
                logs.filter { it.date <= compDateStr }
            } else logs
            val (_, longestStreak) = HabitCalculationEngine.calculateStreak(habit, effectiveLogs, targetDateStr = compDateStr)
            val completions = HabitCalculationEngine.getCompletedLogsCount(habit, effectiveLogs, "ALL", referenceTimeMs = if (habit.isFinishable && habit.isCompletedGoal) habit.completedAt else null)
            ProfileHabitStreak(habit, longestStreak, completions)
        }
        val unlockedHabitStreaks = habitStreaks.sumOf { streakInfo ->
            val longestStreak = streakInfo.longestStreak
            var count = 0
            if (longestStreak >= 7) count++
            if (longestStreak >= 14) count++
            if (longestStreak >= 30) count++
            if (longestStreak >= 100) count++
            if (longestStreak >= 365) count++
            count
        }
        val unlockedMasteredGoals = habits.count { it.isFinishable && it.isCompletedGoal }
        val finishableHabitsCount = habits.count { it.isFinishable }
        val totalUnlockedCount = unlockedCompletions + unlockedPerfectDays + unlockedHabitStreaks + unlockedMasteredGoals
        val totalPossibleCount = 5 + 5 + (habits.size * 5) + finishableHabitsCount
        return ProfileStats(
            totalGlobalCompletions = totalGlobalCompletions,
            unlockedCompletions = unlockedCompletions,
            perfectDaysStreak = perfectDaysStreak,
            unlockedPerfectDays = unlockedPerfectDays,
            habitStreaks = habitStreaks,
            unlockedHabitStreaks = unlockedHabitStreaks,
            totalUnlockedCount = totalUnlockedCount,
            totalPossibleCount = totalPossibleCount
        )
    }

    fun calculateCurrentWeekDays(startCal: Calendar, lang: String): List<Pair<String, Pair<String, String>>> {
        val sdfDb = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayNumFormatter = DateTimeFormatter.ofPattern("d", Locale.US)
        val loc = when (lang) {
            "de" -> Locale.GERMANY
            "ka" -> Locale.forLanguageTag("ka")
            "zh" -> Locale.SIMPLIFIED_CHINESE
            "fr" -> Locale.FRANCE
            else -> Locale.US
        }
        val dayNameFormatter = DateTimeFormatter.ofPattern("E", loc)
        val cal = startCal.clone() as Calendar
        val days = mutableListOf<Pair<String, Pair<String, String>>>()
        for (i in 0 until 7) {
            val dateStr = sdfDb.format(cal.time)
            val localDate = LocalDate.parse(dateStr)
            val dayNum = localDate.format(dayNumFormatter)
            val dayName = localDate.format(dayNameFormatter)
            days.add(dateStr to (dayNum to dayName))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return days
    }

    fun formatDisplayDate(dateStr: String, lang: String): String {
        return try {
            val localDate = LocalDate.parse(dateStr)
            val today = com.example.data.EffectiveDateHelper.today()
            val loc = when (lang) {
                "de" -> Locale.GERMANY
                "ka" -> Locale.forLanguageTag("ka")
                "zh" -> Locale.SIMPLIFIED_CHINESE
                "fr" -> Locale.FRANCE
                else -> Locale.US
            }
            if (localDate == today) {
                when (lang) {
                    "de" -> "Heute"
                    "ka" -> "დღეს"
                    "zh" -> "今天"
                    "fr" -> "Aujourd'hui"
                    else -> "Today"
                }
            } else {
                when (lang) {
                    "de" -> localDate.format(DateTimeFormatter.ofPattern("d. MMMM", loc))
                    "ka" -> localDate.format(DateTimeFormatter.ofPattern("d MMMM", loc))
                    "zh" -> localDate.format(DateTimeFormatter.ofPattern("M月d日", loc))
                    "fr" -> localDate.format(DateTimeFormatter.ofPattern("d MMMM", loc))
                    else -> localDate.format(DateTimeFormatter.ofPattern("MMMM d", loc))
                }
            }
        } catch (e: Exception) {
            dateStr
        }
    }

    fun calculateStatsDayNamesAndNumbers(lang: String): List<Pair<String, String>> {
        val sdfDb = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayNumFormatter = DateTimeFormatter.ofPattern("d", Locale.US)
        val loc = when (lang) {
            "de" -> Locale.GERMANY
            "ka" -> Locale.forLanguageTag("ka")
            "zh" -> Locale.SIMPLIFIED_CHINESE
            "fr" -> Locale.FRANCE
            else -> Locale.US
        }
        val dayNameFormatter = DateTimeFormatter.ofPattern("E", loc)
        val todayCal = com.example.data.EffectiveDateHelper.todayCalendar()
        return (0..6).map { i ->
            val c = todayCal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, -i)
            val dateStr = sdfDb.format(c.time)
            val localDate = LocalDate.parse(dateStr)
            localDate.format(dayNumFormatter) to localDate.format(dayNameFormatter)
        }.reversed()
    }
}
