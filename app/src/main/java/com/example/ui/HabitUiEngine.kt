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
        val today = EffectiveDateHelper.today()
        var earliestDate = if (all.isNotEmpty()) {
            all.map { habitStartLocalDate(it, today) }.minOrNull() ?: today
        } else today
        if (logs.isNotEmpty()) {
            val earliestLogDate = logs.mapNotNull { log ->
                try { LocalDate.parse(log.date) } catch (_: Exception) { null }
            }.minOrNull()
            if (earliestLogDate != null && earliestLogDate.isBefore(earliestDate)) {
                earliestDate = earliestLogDate
            }
        }
        if (today.isBefore(earliestDate)) earliestDate = today
        val monday = earliestDate.with(java.time.DayOfWeek.MONDAY)
        return monday.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    fun calculateMinDateStr(habits: List<Habit>, archHabits: List<Habit>, logs: List<HabitLog>): String {
        val all = habits + archHabits
        val today = EffectiveDateHelper.today()
        var earliestDate = if (all.isNotEmpty()) {
            all.map { habitStartLocalDate(it, today) }.minOrNull() ?: today
        } else today
        if (logs.isNotEmpty()) {
            val earliestLogDate = logs.mapNotNull { log ->
                try { LocalDate.parse(log.date) } catch (_: Exception) { null }
            }.minOrNull()
            if (earliestLogDate != null && earliestLogDate.isBefore(earliestDate)) {
                earliestDate = earliestLogDate
            }
        }
        if (today.isBefore(earliestDate)) earliestDate = today
        return earliestDate.toString()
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

    fun calculateTodayProgress(
        habits: List<Habit>,
        logs: List<HabitLog>,
        date: String,
        todayStr: String = EffectiveDateHelper.todayString()
    ): Pair<Int, Int> {
        val logsMap = logs.filter { it.date == date }.associateBy { it.habitId }
        val logsByHabit = logs.groupBy { it.habitId }
        val activeHabits = habits.filter { habit ->
            val isCompletedInFuture = if (habit.isFinishable && habit.isCompletedGoal && habit.completedAt != null) {
                val compDateStr = EffectiveDateHelper.epochMillisToEffectiveDateString(habit.completedAt)
                date > compDateStr
            } else false
            if (isCompletedInFuture || habit.isArchived) return@filter false
            val habitLogs = logsByHabit[habit.id].orEmpty()
            val log = logsMap[habit.id]
            val isMeaningfulFlexLog = log != null && (
                log.isPaused ||
                    isLogFailedOrRelapsed(habit, log) ||
                    isLogCompleted(habit, log) ||
                    (!habit.isNegative && habit.type == "NUMBER" && log.value > 0f)
                )
            val includeLogOnly = log != null && (!HabitSchedulePatternHelper.hasAutoDeferralBehavior(habit) || isMeaningfulFlexLog)
            isHabitActiveOnDate(habit, date, habitLogs, todayStr) ||
                HabitScheduleExceptionHelper.isBonusOnDate(habit, date) ||
                includeLogOnly
        }
        var completedCount = 0
        var nonPausedActiveCount = 0
        activeHabits.forEach { habit ->
            val habitLogs = logsByHabit[habit.id].orEmpty()
            val log = logsMap[habit.id]
            val isPaused = log != null && log.isPaused
            if (!isPaused) {
                val isScheduled = isHabitActiveOnDate(habit, date, habitLogs, todayStr)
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
                    val isBufferOptional = com.example.data.PeriodicStreakCalculator.isPeriodicBufferDay(habit, date, habitLogs, todayStr)
                    if (!isBufferOptional) {
                        nonPausedActiveCount++
                        val isExplicitlyFailed = log != null && isLogFailedOrRelapsed(habit, log)
                        val isDoneToday = HabitSchedulePackageCHelper.isAutoDeferralDateCompleted(habit, date, log, habitLogs, todayStr)
                        val isPeriodic = com.example.data.PeriodicStreakCalculator.isPeriodicHabit(habit)
                        val isPeriodicMet = isPeriodic &&
                            com.example.data.PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, date, habitLogs, todayStr)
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

    fun calculateActiveHabitUiItems(
        habits: List<Habit>,
        logs: List<HabitLog>,
        date: String,
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays(),
        todayStr: String = EffectiveDateHelper.todayString()
    ): List<HabitUiItem> {
        val actualTodayStr = todayStr
        val actualTodayDate = try { LocalDate.parse(actualTodayStr) } catch (_: Exception) { EffectiveDateHelper.today() }
        val targetLocalDate = try { LocalDate.parse(date) } catch (_: Exception) { actualTodayDate }
        val isPastDate = date < actualTodayStr
        val logsForDateMap = logs.filter { it.date == date }.associateBy { it.habitId }
        val logsByHabit = logs.groupBy { it.habitId }

        val flexInfoByHabitId = habits.associate { habit ->
            val info = if (!habit.isArchived && HabitSchedulePatternHelper.hasAutoDeferralBehavior(habit)) {
                HabitSchedulePackageCHelper.evaluateAutoDeferralDate(
                    habit = habit,
                    targetDate = targetLocalDate,
                    logs = logsByHabit[habit.id].orEmpty(),
                    startLocalDate = habitStartLocalDate(habit, actualTodayDate),
                    todayDate = actualTodayDate
                )
            } else null
            habit.id to info
        }

        val activeHabits = habits.filter { habit ->
            val isCompletedInFuture = if (habit.isFinishable && habit.isCompletedGoal && habit.completedAt != null) {
                val compDateStr = EffectiveDateHelper.epochMillisToEffectiveDateString(habit.completedAt)
                date > compDateStr
            } else false
            if (isCompletedInFuture) return@filter false
            val habitLogs = logsByHabit[habit.id].orEmpty()
            val flexInfo = flexInfoByHabitId[habit.id]
            val log = logsForDateMap[habit.id]
            val isMeaningfulFlexLog = log != null && (
                log.isPaused ||
                    isLogFailedOrRelapsed(habit, log) ||
                    isLogCompleted(habit, log) ||
                    (!habit.isNegative && habit.type == "NUMBER" && log.value > 0f)
                )
            val includeLogOnly = log != null && (!HabitSchedulePatternHelper.hasAutoDeferralBehavior(habit) || isMeaningfulFlexLog)
            isHabitActiveOnDate(habit, date, habitLogs, actualTodayStr) ||
                (!habit.isArchived && HabitScheduleExceptionHelper.isSwappedOutOnDate(habit, date)) ||
                (!habit.isArchived && flexInfo?.isOriginShiftedOut == true) ||
                HabitScheduleExceptionHelper.isBonusOnDate(habit, date) ||
                includeLogOnly
        }
        val mappedItems = activeHabits.map { habit ->
            val habitLogs = logsByHabit[habit.id].orEmpty()
            val flexInfo = flexInfoByHabitId[habit.id]
            val log = logsForDateMap[habit.id]
            val currentValue = log?.value ?: 0f
            val hasLog = log != null
            val isScheduledOnDate = isHabitActiveOnDate(habit, date, habitLogs, actualTodayStr)
            val isManualSwappedOut = !habit.isArchived &&
                !isScheduledOnDate &&
                HabitScheduleExceptionHelper.isSwappedOutOnDate(habit, date)
            val isBonusDay = !isManualSwappedOut &&
                !isScheduledOnDate &&
                HabitScheduleExceptionHelper.isBonusOnDate(habit, date)
            val isAutoDeferredOut = !habit.isArchived &&
                !isManualSwappedOut &&
                !isScheduledOnDate &&
                !isBonusDay &&
                (flexInfo?.isOriginShiftedOut == true)
            val isSwappedOutDay = isManualSwappedOut || isAutoDeferredOut
            val swappedToDate = when {
                isManualSwappedOut -> HabitScheduleExceptionHelper.getSwappedTargetForReplacedDate(habit, date)
                isAutoDeferredOut -> flexInfo?.shiftedToDate
                else -> null
            }
            val isPaused = !isSwappedOutDay && log?.isPaused == true
            val isSick = !isSwappedOutDay && log?.isSick == true
            val isMinimalViable = !isSwappedOutDay && log?.isMinimalViable == true
            val isManualSwappedIn = !isSwappedOutDay && HabitScheduleExceptionHelper.isSwappedInOnDate(habit, date)
            val isAutoDeferredIn = !isSwappedOutDay && !isManualSwappedIn && !isBonusDay && isScheduledOnDate && (flexInfo?.isShiftedTarget == true)
            val isSwappedDay = isManualSwappedIn || isAutoDeferredIn
            val swapReplacedDate = when {
                isManualSwappedIn -> HabitScheduleExceptionHelper.getSwapReplacedDate(habit, date)
                isAutoDeferredIn -> flexInfo?.originDueDate
                else -> null
            }
            val isAutoDeferred = isAutoDeferredOut || isAutoDeferredIn
            val isPeriodicType = PeriodicStreakCalculator.isPeriodicHabit(habit)
            val inPendingWindow = isHabitDateInPendingWindow(habit, date, actualTodayStr, pendingWindowDays)
            val effectiveTargetValue = if (isMinimalViable && habit.type == "NUMBER" && habit.minimalViableValue != null) {
                habit.minimalViableValue
            } else habit.targetValue

            val carriedOffset = if (!isSwappedOutDay && !habit.isNegative && habit.type == "NUMBER" && isAutoDeferredIn) {
                (flexInfo?.priorCarriedValue ?: 0f).coerceAtLeast(0f)
            } else {
                0f
            }

            var status = when {
                isSwappedOutDay -> "SWAPPED_OUT"
                isPaused -> "PAUSED"
                isBonusDay -> when {
                    log != null && isLogFailedOrRelapsed(habit, log) -> "FAILED"
                    log != null && isLogCompleted(habit, log) -> "SUCCESS"
                    !isPastDate -> "PENDING"
                    else -> "INACTIVE"
                }
                !isScheduledOnDate && HabitSchedulePatternHelper.hasAutoDeferralBehavior(habit) -> when {
                    log != null && isLogFailedOrRelapsed(habit, log) -> "FAILED"
                    log != null && isLogCompleted(habit, log) -> "SUCCESS"
                    else -> "INACTIVE"
                }
                log == null || log.value == -3f || log.value == 0f -> {
                    if (isPastDate && !isPeriodicType && !inPendingWindow) "FAILED" else "PENDING"
                }
                log.value == -1f -> "FAILED"
                log.value == -2f -> "SUCCESS"
                else -> {
                    if (habit.type == "BINARY") {
                        if (habit.isNegative) "FAILED" else "SUCCESS"
                    } else {
                        if (habit.isNegative) {
                            if (log.value > effectiveTargetValue) "FAILED" else "SUCCESS"
                        } else {
                            if ((log.value + carriedOffset) >= effectiveTargetValue) "SUCCESS"
                            else if (isPastDate && !isPeriodicType && !inPendingWindow) "FAILED"
                            else "PENDING"
                        }
                    }
                }
            }

            val periodicMetrics = HabitPeriodicUiHelper.evaluate(
                habit = habit,
                logs = logs,
                date = date,
                log = log,
                isPaused = isPaused,
                isPastDate = isPastDate,
                inPendingWindow = inPendingWindow,
                actualTodayDate = actualTodayDate,
                actualTodayStr = actualTodayStr,
                pendingWindowDays = pendingWindowDays
            )
            if (!isSwappedOutDay && periodicMetrics.updatedStatus != null) {
                status = periodicMetrics.updatedStatus
            }

            val isPeriodicTargetReachedForRest = periodicMetrics.isAnyTargetReached &&
                (!(habit.type == "NUMBER" && habit.isAggregateSum) || habit.isNegative)
            if (!isSwappedOutDay && isPeriodicTargetReachedForRest && !isPaused && !isBonusDay && log?.value == -3f) {
                status = "REST"
            }

            if (!isSwappedOutDay && !isPaused && !isBonusDay && isPeriodicType && !(habit.type == "NUMBER" && habit.isAggregateSum) && status == "PENDING") {
                if (log != null && log.value != -3f && log.value != 0f) {
                    if (!inPendingWindow) {
                        status = "FAILED"
                    }
                } else if (isPastDate && !isPeriodicTargetReachedForRest && !inPendingWindow) {
                    val isBufferDay = com.example.data.PeriodicStreakCalculator.isPeriodicBufferDay(habit, date, logs, actualTodayStr)
                    status = if (isBufferDay) "INACTIVE" else "FAILED"
                }
            }

            val isCompleted = status == "SUCCESS"
            val isFailed = status == "FAILED"
            val isRest = status == "REST"

            val isPeriodicBufferOptional = !isSwappedOutDay && !isPaused && !isFailed && !isCompleted && !isRest && !isBonusDay &&
                com.example.data.PeriodicStreakCalculator.isPeriodicBufferDay(habit, date, logs, actualTodayStr)
            val isPendingHighlight = !isSwappedOutDay && status == "PENDING" && !isPeriodicTargetReachedForRest && !isPeriodicBufferOptional

            val streakResult = HabitCalculationEngine.calculateStreakDetailed(
                habit,
                logs,
                targetDateStr = date,
                pendingWindowDays = pendingWindowDays
            )
            val hasPendingPastDays = if (date == actualTodayStr) {
                streakResult.hasPendingPastDays
            } else {
                HabitCalculationEngine.calculateStreakDetailed(
                    habit,
                    logs,
                    targetDateStr = actualTodayStr,
                    pendingWindowDays = pendingWindowDays
                ).hasPendingPastDays
            }
            val totalAchievedValue = if (habit.isFinishable) HabitCalculationEngine.calculateTotalAchievedValue(habit, logs) else 0f
            val isGoalTargetReached = habit.isFinishable && !habit.isCompletedGoal && HabitCalculationEngine.isGoalTargetReached(habit, logs)
            HabitUiItem(
                habit = habit,
                currentValue = currentValue,
                isCompleted = isCompleted,
                isFailed = isFailed,
                isPaused = isPaused,
                hasLog = hasLog,
                isWeeklyTargetReached = periodicMetrics.isWeeklyTargetReached,
                weeklyLoggedCount = periodicMetrics.weeklyLoggedCount,
                weeklyTargetCount = periodicMetrics.weeklyTargetCount,
                streak = streakResult.currentStreak,
                isMinimalViable = isMinimalViable,
                totalAchievedValue = totalAchievedValue,
                isGoalTargetReached = isGoalTargetReached,
                isMonthlyTargetReached = periodicMetrics.isMonthlyTargetReached,
                monthlyLoggedCount = periodicMetrics.monthlyLoggedCount,
                monthlyTargetCount = periodicMetrics.monthlyTargetCount,
                isWeeklyNumeric = periodicMetrics.isWeeklyNumeric,
                weeklySum = periodicMetrics.weeklySum,
                isMonthlyNumeric = periodicMetrics.isMonthlyNumeric,
                monthlySum = periodicMetrics.monthlySum,
                isYearlyTargetReached = periodicMetrics.isYearlyTargetReached,
                yearlyLoggedCount = periodicMetrics.yearlyLoggedCount,
                yearlyTargetCount = periodicMetrics.yearlyTargetCount,
                isYearlyNumeric = periodicMetrics.isYearlyNumeric,
                yearlySum = periodicMetrics.yearlySum,
                isCustomTargetReached = periodicMetrics.isCustomTargetReached,
                customLoggedCount = periodicMetrics.customLoggedCount,
                customTargetCount = periodicMetrics.customTargetCount,
                isCustomNumeric = periodicMetrics.isCustomNumeric,
                customSum = periodicMetrics.customSum,
                isPeriodicBufferOptional = isPeriodicBufferOptional,
                isSwappedDay = isSwappedDay,
                swapReplacedDate = swapReplacedDate,
                isSwappedOutDay = isSwappedOutDay,
                swappedToDate = swappedToDate,
                isAutoDeferred = isAutoDeferred,
                isBonusDay = isBonusDay,
                isRest = isRest,
                isSick = isSick,
                hasPendingPastDays = hasPendingPastDays,
                isPendingHighlight = isPendingHighlight,
                carriedProgressOffset = carriedOffset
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

    fun calculateProfileStats(
        habits: List<Habit>,
        logs: List<HabitLog>,
        perfectDaysState: PerfectDaysStats,
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
    ): ProfileStats {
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
            val (_, longestStreak) = HabitCalculationEngine.calculateStreak(
                habit = habit,
                logs = effectiveLogs,
                targetDateStr = compDateStr,
                pendingWindowDays = pendingWindowDays
            )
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
            "ru" -> Locale.forLanguageTag("ru")
            else -> Locale.US
        }
        val dayNameFormatter = DateTimeFormatter.ofPattern("E", loc)
        val cal = startCal.clone() as Calendar
        val days = mutableListOf<Pair<String, Pair<String, String>>>()
        for (i in 0 until 7) {
            val dateStr = sdfDb.format(cal.time)
            val localDate = try { LocalDate.parse(dateStr) } catch (_: Exception) { com.example.data.EffectiveDateHelper.today() }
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
                "ru" -> Locale.forLanguageTag("ru")
                else -> Locale.US
            }
            if (localDate == today) {
                when (lang) {
                    "de" -> "Heute"
                    "ka" -> "დღეს"
                    "zh" -> "今天"
                    "fr" -> "Aujourd'hui"
                    "ru" -> "Сегодня"
                    else -> "Today"
                }
            } else {
                when (lang) {
                    "de" -> localDate.format(DateTimeFormatter.ofPattern("d. MMMM", loc))
                    "ka" -> localDate.format(DateTimeFormatter.ofPattern("d MMMM", loc))
                    "zh" -> localDate.format(DateTimeFormatter.ofPattern("M月d日", loc))
                    "fr" -> localDate.format(DateTimeFormatter.ofPattern("d MMMM", loc))
                    "ru" -> localDate.format(DateTimeFormatter.ofPattern("d MMMM", loc))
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
            "ru" -> Locale.forLanguageTag("ru")
            else -> Locale.US
        }
        val dayNameFormatter = DateTimeFormatter.ofPattern("E", loc)
        val todayCal = com.example.data.EffectiveDateHelper.todayCalendar()
        return (0..6).map { i ->
            val c = todayCal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, -i)
            val dateStr = sdfDb.format(c.time)
            val localDate = try { LocalDate.parse(dateStr) } catch (_: Exception) { com.example.data.EffectiveDateHelper.today() }
            localDate.format(dayNumFormatter) to localDate.format(dayNameFormatter)
        }.reversed()
    }
}
