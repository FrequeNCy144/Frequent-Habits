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

object HabitStatsEngine {

    fun calculateOverallCalendar(
        habits: List<Habit>,
        logs: List<HabitLog>,
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays(),
        todayStr: String = EffectiveDateHelper.todayString()
    ): OverallCalendarData {
        val statusMap = mutableMapOf<String, String>()
        val progressMap = mutableMapOf<String, Pair<Int, Int>>()
        val breakdownMap = mutableMapOf<String, DayRingBreakdown>()
        val nonArchivedHabits = habits.filter { !it.isArchived }
        if (nonArchivedHabits.isNotEmpty()) {
            val todayDate = try {
                LocalDate.parse(todayStr)
            } catch (_: Exception) {
                EffectiveDateHelper.today()
            }
            val startLocalDate = nonArchivedHabits.map { habit ->
                habitStartLocalDate(habit, todayDate)
            }.minOrNull()?.coerceAtLeast(todayDate.minusYears(5)) ?: todayDate
            val maxLocalDate = todayDate.plusMonths(1).withDayOfMonth(1)

            val logsByHabitId = logs.groupBy { it.habitId }
            val logsByDateAndHabit = logs.groupBy { it.date }.mapValues { entry ->
                entry.value.associateBy { it.habitId }
            }

            var cursorDate = startLocalDate
            while (!cursorDate.isAfter(maxLocalDate)) {
                val dateStr = cursorDate.toString()

                val activeHabits = nonArchivedHabits.filter { habit ->
                    val isCompletedInFuture = if (habit.isFinishable && habit.isCompletedGoal && habit.completedAt != null) {
                        val compDateStr = EffectiveDateHelper.epochMillisToEffectiveDateString(habit.completedAt)
                        dateStr > compDateStr
                    } else {
                        false
                    }
                    !isCompletedInFuture && (
                        isHabitActiveOnDate(habit, dateStr, logsByHabitId[habit.id], todayStr) ||
                            HabitScheduleExceptionHelper.isBonusOnDate(habit, dateStr)
                        )
                }
                if (activeHabits.isNotEmpty()) {
                    val logsMap = logsByDateAndHabit[dateStr].orEmpty()
                    var completedCount = 0
                    var pendingCount = 0
                    var failedCount = 0
                    var pausedCount = 0
                    var partialCreditSum = 0f
                    var nonPausedActiveCount = 0

                    var anyPending = false
                    var anyFailed = false
                    var anySuccess = false
                    var anyPaused = false

                    activeHabits.forEach { habit ->
                        val habitLogs = logsByHabitId[habit.id].orEmpty()
                        val log = logsMap[habit.id]
                        val isPaused = log != null && log.isPaused
                        val isExplicitlyFailed = log != null && log.value == -1f
                        val isRegularActive = isHabitActiveOnDate(habit, dateStr, habitLogs, todayStr)
                        val isBonusOnly = !isRegularActive && HabitScheduleExceptionHelper.isBonusOnDate(habit, dateStr)
                        if (isBonusOnly) {
                            val isBonusCompleted = !isPaused && !isExplicitlyFailed && log != null && isLogCompleted(habit, log)
                            if (isBonusCompleted) {
                                nonPausedActiveCount++
                                completedCount++
                                anySuccess = true
                            } else {
                                val hStatus = getLogStatus(habit, log, dateStr, "1970-01-01", todayStr, false, habitLogs, pendingWindowDays = pendingWindowDays)
                                if (hStatus == "PENDING") {
                                    anyPending = true
                                    pendingCount++
                                    nonPausedActiveCount++
                                } else if (hStatus == "FAILED") {
                                    anyFailed = true
                                    failedCount++
                                    nonPausedActiveCount++
                                } else if (hStatus == "PAUSED") {
                                    anyPaused = true
                                    pausedCount++
                                }
                            }
                            return@forEach
                        }

                        val isPeriodic = PeriodicStreakCalculator.isPeriodicHabit(habit)
                        val isPeriodicTargetReached = isPeriodic &&
                            PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, dateStr, habitLogs, todayStr)
                        val isBufferOptional = !isPaused && isPeriodic &&
                            PeriodicStreakCalculator.isPeriodicBufferDay(habit, dateStr, habitLogs, todayStr)

                        val hStatus = if (!isBufferOptional) {
                            getLogStatus(habit, log, dateStr, "1970-01-01", todayStr, isPeriodicTargetReached, habitLogs, pendingWindowDays = pendingWindowDays)
                        } else {
                            "INACTIVE"
                        }

                        if (isPaused) {
                            pausedCount++
                            anyPaused = true
                        } else if (!isBufferOptional && hStatus != "INACTIVE") {
                            nonPausedActiveCount++
                            val isCompleted = hStatus == "SUCCESS" || hStatus == "REST" ||
                                (!isExplicitlyFailed && (
                                    HabitSchedulePackageCHelper.isAutoDeferralDateCompleted(habit, dateStr, log, habitLogs, todayStr) ||
                                        isPeriodicTargetReached
                                    ))
                            if (isCompleted) {
                                completedCount++
                                anySuccess = true
                            } else if (hStatus == "FAILED") {
                                failedCount++
                                anyFailed = true
                            } else if (hStatus == "PENDING") {
                                pendingCount++
                                anyPending = true
                                if (!habit.isNegative && habit.type == "NUMBER" && log != null && log.value > 0f && habit.targetValue > 0f) {
                                    partialCreditSum += (log.value / habit.targetValue).coerceIn(0f, 0.99f)
                                }
                            }
                        }
                    }

                    progressMap[dateStr] = completedCount to nonPausedActiveCount
                    breakdownMap[dateStr] = DayRingBreakdown(
                        completedCount = completedCount,
                        pendingCount = pendingCount,
                        failedCount = failedCount,
                        pausedCount = pausedCount,
                        partialCreditSum = partialCreditSum,
                        totalActiveCount = nonPausedActiveCount
                    )

                    val combinedStatus = if (dateStr > todayStr) "INACTIVE" else {
                        when {
                            anyPending -> "PENDING"
                            anyFailed -> "FAILED"
                            anySuccess -> "SUCCESS"
                            anyPaused -> "PAUSED"
                            else -> "INACTIVE"
                        }
                    }
                    statusMap[dateStr] = combinedStatus
                } else {
                    progressMap[dateStr] = 0 to 0
                    statusMap[dateStr] = "INACTIVE"
                    breakdownMap[dateStr] = DayRingBreakdown()
                }

                cursorDate = cursorDate.plusDays(1)
            }
        }
        return OverallCalendarData(statusMap, progressMap, breakdownMap)
    }

    fun calculateStatsScreenData(
        habits: List<Habit>,
        logs: List<HabitLog>,
        monthCal: Calendar,
        lang: String,
        folders: List<HabitFolder> = emptyList(),
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
    ): List<HabitStatModel> {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val todayCal = EffectiveDateHelper.todayCalendar()
        val daysList = (0..6).map { i ->
            val c = todayCal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, -i)
            sdf.format(c.time)
        }.reversed()

        val activeHabits = habits.filter { !(it.isFinishable && it.isCompletedGoal) }
        val sortedActiveHabits = sortHabitsLikeTodayOrder(activeHabits, folders)

        return sortedActiveHabits.map { habit ->
            val habitLogs = logs.filter { it.habitId == habit.id }
            val logsByDate = habitLogs.associateBy { it.date }
            val todayStr = EffectiveDateHelper.todayString()
            val strength = calculateHabitStrength(habit, habitLogs, todayStr = todayStr, pendingWindowDays = pendingWindowDays)

            val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
            val startSdfStr = try {
                Instant.ofEpochMilli(validStartMillis.coerceIn(946684800000L, 4102444800000L))
                    .atZone(ZoneId.systemDefault()).toLocalDate().toString()
            } catch (_: Throwable) {
                todayStr
            }
            val isPeriodicType = habit.isPeriodicFrequency()
            val past7DaysStatuses = daysList.map { dateStr ->
                val log = logsByDate[dateStr]
                val isPeriodicMet = isPeriodicType && PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, dateStr, habitLogs, todayStr)
                getLogStatus(habit, log, dateStr, startSdfStr, todayStr, isPeriodicMet, habitLogs, pendingWindowDays = pendingWindowDays)
            }

            val temp = monthCal.clone() as Calendar
            temp.set(Calendar.DAY_OF_MONTH, 1)
            val year = temp.get(Calendar.YEAR)
            val month = temp.get(Calendar.MONTH)

            temp.firstDayOfWeek = Calendar.MONDAY
            val dayOfWeek = temp.get(Calendar.DAY_OF_WEEK)
            val daysToSubtract = (dayOfWeek - Calendar.MONDAY + 7) % 7
            temp.add(Calendar.DAY_OF_YEAR, -daysToSubtract)

            val monthGridList = mutableListOf<List<CalendarGridCellData?>>()
            val cursor = temp.clone() as Calendar

            for (w in 0 until 6) {
                if (w >= 4 && cursor.get(Calendar.MONTH) != month) {
                    break
                }

                val weekDays = mutableListOf<CalendarGridCellData?>()
                var hasDaysInMonth = false
                for (d in 0 until 7) {
                    val cellYear = cursor.get(Calendar.YEAR)
                    val cellMonth = cursor.get(Calendar.MONTH)
                    val dateStr = sdf.format(cursor.time)

                    if (cellYear == year && cellMonth == month) {
                        hasDaysInMonth = true
                        val isActive = isHabitActiveOnDate(habit, dateStr, habitLogs, todayStr)
                        val isBonus = !isActive && HabitScheduleExceptionHelper.isBonusOnDate(habit, dateStr)
                        var progressTotal = 0
                        var progressCompleted = 0
                        var combinedStatus = "INACTIVE"

                        if (isActive || isBonus) {
                            val log = logsByDate[dateStr]
                            val isPaused = log != null && log.isPaused
                            val isExplicitlyFailed = log != null && log.value == -1f
                            if (isBonus) {
                                val bonusDone = !isPaused && !isExplicitlyFailed && log != null && isLogCompleted(habit, log)
                                if (bonusDone) {
                                    progressTotal = 1
                                    progressCompleted = 1
                                }
                                combinedStatus = getLogStatus(habit, log, dateStr, startSdfStr, todayStr, false, habitLogs, pendingWindowDays = pendingWindowDays)
                            } else {
                                val isPeriodicMet = isPeriodicType && PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, dateStr, habitLogs, todayStr)
                                val isBufferOptional = !isPaused && isPeriodicType && PeriodicStreakCalculator.isPeriodicBufferDay(habit, dateStr, habitLogs, todayStr)
                                combinedStatus = getLogStatus(habit, log, dateStr, startSdfStr, todayStr, isPeriodicMet, habitLogs, pendingWindowDays = pendingWindowDays)
                                if (!isPaused && !isBufferOptional) {
                                    progressTotal = 1
                                    if (combinedStatus == "SUCCESS" || (!isExplicitlyFailed && (HabitSchedulePackageCHelper.isAutoDeferralDateCompleted(habit, dateStr, log, habitLogs, todayStr) || isPeriodicMet))) {
                                        progressCompleted = 1
                                    }
                                }
                            }
                        }

                        val isToday = dateStr == todayStr
                        val isFuture = dateStr > todayStr
                        val isOutOfRange = false
                        val dayOfMonth = cursor.get(Calendar.DAY_OF_MONTH)

                        weekDays.add(
                            CalendarGridCellData(
                                day = dayOfMonth,
                                dateStr = dateStr,
                                combinedStatus = combinedStatus,
                                isToday = isToday,
                                isFuture = isFuture,
                                total = progressTotal,
                                completed = progressCompleted,
                                isOutOfRange = isOutOfRange
                            )
                        )
                    } else {
                        weekDays.add(null)
                    }
                    cursor.add(Calendar.DAY_OF_YEAR, 1)
                }
                if (hasDaysInMonth) {
                    monthGridList.add(weekDays)
                }
            }

            val currentCal = EffectiveDateHelper.todayCalendar().apply {
                firstDayOfWeek = Calendar.MONDAY

                val dayOfWeek = get(Calendar.DAY_OF_WEEK)
                val daysToSubtract = (dayOfWeek - Calendar.MONDAY + 7) % 7
                add(Calendar.DAY_OF_YEAR, -daysToSubtract)
            }

            val startCal = (currentCal.clone() as Calendar).apply {
                add(Calendar.WEEK_OF_YEAR, -23)
            }

            val yearWeeksList = mutableListOf<List<CalendarGridCellData>>()
            val yearCursor = startCal.clone() as Calendar
            for (w in 0 until 24) {
                val weekDays = mutableListOf<CalendarGridCellData>()
                for (d in 0 until 7) {
                    val dateStr = sdf.format(yearCursor.time)

                    val isActive = isHabitActiveOnDate(habit, dateStr, habitLogs, todayStr)
                    val isBonus = !isActive && HabitScheduleExceptionHelper.isBonusOnDate(habit, dateStr)
                    var progressTotal = 0
                    var progressCompleted = 0
                    var combinedStatus = "INACTIVE"

                    if (isActive || isBonus) {
                        val log = logsByDate[dateStr]
                        val isPaused = log != null && log.isPaused
                        val isExplicitlyFailed = log != null && log.value == -1f
                        if (isBonus) {
                            val bonusDone = !isPaused && !isExplicitlyFailed && log != null && isLogCompleted(habit, log)
                            if (bonusDone) {
                                progressTotal = 1
                                progressCompleted = 1
                            }
                            combinedStatus = getLogStatus(habit, log, dateStr, startSdfStr, todayStr, false, habitLogs, pendingWindowDays = pendingWindowDays)
                        } else {
                            val isPeriodicMet = isPeriodicType && PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, dateStr, habitLogs, todayStr)
                            val isBufferOptional = !isPaused && isPeriodicType && PeriodicStreakCalculator.isPeriodicBufferDay(habit, dateStr, habitLogs, todayStr)
                            combinedStatus = getLogStatus(habit, log, dateStr, startSdfStr, todayStr, isPeriodicMet, habitLogs, pendingWindowDays = pendingWindowDays)
                            if (!isPaused && !isBufferOptional) {
                                progressTotal = 1
                                if (combinedStatus == "SUCCESS" || (!isExplicitlyFailed && (HabitSchedulePackageCHelper.isAutoDeferralDateCompleted(habit, dateStr, log, habitLogs, todayStr) || isPeriodicMet))) {
                                    progressCompleted = 1
                                }
                            }
                        }
                    }

                    val isToday = dateStr == todayStr
                    val isFuture = dateStr > todayStr
                    val isOutOfRange = false
                    val dayOfMonth = yearCursor.get(Calendar.DAY_OF_MONTH)

                    weekDays.add(
                        CalendarGridCellData(
                            day = dayOfMonth,
                            dateStr = dateStr,
                            combinedStatus = combinedStatus,
                            isToday = isToday,
                            isFuture = isFuture,
                            total = progressTotal,
                            completed = progressCompleted,
                            isOutOfRange = isOutOfRange
                        )
                    )
                    yearCursor.add(Calendar.DAY_OF_YEAR, 1)
                }
                yearWeeksList.add(weekDays)
            }

            val yearMonthLabels = mutableListOf<Pair<Int, String>>()
            val sdfMonth = SimpleDateFormat(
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
            var lastAddedIndex = -10
            var lastMonthStr = ""

            yearWeeksList.forEachIndexed { index, weekDays ->
                val mondayDate = weekDays.first().dateStr
                val date = try { sdf.parse(mondayDate) } catch (_: Exception) { null }
                if (date != null) {
                    val calForLabel = Calendar.getInstance().apply { time = date }
                    val monthStr = sdfMonth.format(calForLabel.time)
                    if (monthStr != lastMonthStr) {
                        if (index - lastAddedIndex >= 3) {
                            yearMonthLabels.add(index to monthStr)
                            lastAddedIndex = index
                        }
                        lastMonthStr = monthStr
                    }
                }
            }

            HabitStatModel(
                habit = habit,
                strength = strength,
                past7DaysStatuses = past7DaysStatuses,
                past7DaysDates = daysList,
                monthGridData = monthGridList,
                yearGridData = yearWeeksList,
                yearMonthLabels = yearMonthLabels
            )
        }
    }

    internal fun sortHabitsLikeTodayOrder(
        habits: List<Habit>,
        folders: List<HabitFolder>
    ): List<Habit> {
        val baseOrdered = habits.sortedWith(
            compareBy<Habit> { it.sortOrder }.thenByDescending { it.id }
        )
        if (folders.isEmpty()) return baseOrdered

        val validFolderIds = folders.map { it.id }.toSet()
        val indexByHabitId = baseOrdered.mapIndexed { idx, habit -> habit.id to idx }.toMap()

        val habitsByFolder = baseOrdered
            .filter { it.folderId != null && validFolderIds.contains(it.folderId) }
            .groupBy { it.folderId!! }

        val looseHabits = baseOrdered.filter {
            it.folderId == null || !validFolderIds.contains(it.folderId)
        }

        val blocks = mutableListOf<Pair<Int, List<Habit>>>()

        habitsByFolder.forEach { (_, contained) ->
            val firstPos = contained.firstOrNull()?.let { indexByHabitId[it.id] } ?: return@forEach
            blocks.add(firstPos to contained)
        }
        looseHabits.forEach { habit ->
            val pos = indexByHabitId[habit.id] ?: return@forEach
            blocks.add(pos to listOf(habit))
        }

        return blocks
            .sortedBy { it.first }
            .flatMap { it.second }
    }

}