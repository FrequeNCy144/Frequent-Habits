package com.example.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Year
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

private fun habitStartLocalDate(habit: Habit): LocalDate {
    val validMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
    val epochStr = EffectiveDateHelper.epochMillisToEffectiveDateString(validMillis)
    return try {
        LocalDate.parse(epochStr)
    } catch (_: Exception) {
        EffectiveDateHelper.today()
    }
}

private fun habitCompletedLocalDate(habit: Habit): LocalDate? {
    if (!habit.isFinishable || !habit.isCompletedGoal || habit.completedAt == null) return null
    val str = EffectiveDateHelper.epochMillisToEffectiveDateString(habit.completedAt)
    return try {
        LocalDate.parse(str)
    } catch (_: Exception) {
        null
    }
}

private fun habitEffectiveEvalEnd(habit: Habit, periodEnd: LocalDate): LocalDate {
    val completed = habitCompletedLocalDate(habit)
    return if (completed != null && completed.isBefore(periodEnd)) completed else periodEnd
}

private fun isoDayOfWeekToCalendar(dayOfWeek: DayOfWeek): Int {
    return when (dayOfWeek) {
        DayOfWeek.MONDAY -> Calendar.MONDAY
        DayOfWeek.TUESDAY -> Calendar.TUESDAY
        DayOfWeek.WEDNESDAY -> Calendar.WEDNESDAY
        DayOfWeek.THURSDAY -> Calendar.THURSDAY
        DayOfWeek.FRIDAY -> Calendar.FRIDAY
        DayOfWeek.SATURDAY -> Calendar.SATURDAY
        DayOfWeek.SUNDAY -> Calendar.SUNDAY
    }
}

private data class PeriodStatusSummary(
    val successRate: Int,
    val restDaysCount: Int
)

private fun computePeriodStatusSummary(
    habits: List<Habit>,
    allLogs: List<HabitLog>,
    periodStart: LocalDate,
    effectivePeriodEnd: LocalDate,
    todayStr: String,
    pendingWindowDays: Int
): PeriodStatusSummary {
    if (effectivePeriodEnd.isBefore(periodStart)) return PeriodStatusSummary(0, 0)
    val logsByHabit = allLogs.groupBy { it.habitId }
    var settledSuccess = 0
    var settledFailed = 0
    var restDays = 0

    for (h in habits) {
        val hStart = habitStartLocalDate(h)
        val hStartStr = hStart.toString()
        val hEnd = habitEffectiveEvalEnd(h, effectivePeriodEnd)
        if (hStart.isAfter(hEnd)) continue

        val startDay = if (hStart.isAfter(periodStart)) hStart else periodStart
        if (startDay.isAfter(hEnd)) continue

        val hLogs = logsByHabit[h.id].orEmpty()
        val logsByDate = hLogs.associateBy { it.date }
        val isPeriodic = h.isPeriodicFrequency()

        var cursor = startDay
        while (!cursor.isAfter(hEnd)) {
            val dStr = cursor.toString()
            val isScheduled = isHabitActiveOnDate(h, dStr, hLogs, todayStr)
            val isBonus = !isScheduled && HabitScheduleExceptionHelper.isBonusOnDate(h, dStr)
            if (isScheduled || isBonus) {
                val isPeriodicMet = isPeriodic &&
                    PeriodicStreakCalculator.isPeriodicTargetSatisfied(h, dStr, hLogs, todayStr)
                val status = getLogStatus(
                    habit = h,
                    log = logsByDate[dStr],
                    dateStr = dStr,
                    startSdfStr = hStartStr,
                    todayStr = todayStr,
                    isWeeklyTargetReached = isPeriodicMet,
                    logs = hLogs,
                    pendingWindowDays = pendingWindowDays
                )
                when (status) {
                    "SUCCESS" -> settledSuccess++
                    "FAILED" -> settledFailed++
                    "REST" -> restDays++
                }
            }
            cursor = cursor.plusDays(1)
        }
    }

    val totalSettled = settledSuccess + settledFailed
    val successRate = if (totalSettled > 0) {
        ((settledSuccess.toFloat() / totalSettled.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    } else 0

    return PeriodStatusSummary(successRate = successRate, restDaysCount = restDays)
}

private fun expectedCompletionsInRange(
    habit: Habit,
    habitLogs: List<HabitLog>,
    rangeStart: LocalDate,
    rangeEnd: LocalDate,
    todayStr: String = EffectiveDateHelper.todayString()
): Int {
    val hStart = habitStartLocalDate(habit)
    val effectiveStart = if (hStart.isAfter(rangeStart)) hStart else rangeStart
    val effectiveEnd = habitEffectiveEvalEnd(habit, rangeEnd)
    if (effectiveStart.isAfter(effectiveEnd)) return 0

    val spanDays = (ChronoUnit.DAYS.between(effectiveStart, effectiveEnd).toInt() + 1).coerceAtLeast(1)
    return when (habit.frequency) {
        "TIMES_WEEKLY" -> {
            val mult = habit.getPeriodicMultiplier().coerceAtLeast(1)
            ((habit.getPeriodicTargetCount(3) * (spanDays / (7.0 * mult))).roundToInt()).coerceAtLeast(1)
        }
        "TIMES_MONTHLY" -> {
            val mult = habit.getPeriodicMultiplier().coerceAtLeast(1)
            val monthsFactor = spanDays / (30.0 * mult)
            (habit.getPeriodicTargetCount(15) * monthsFactor).roundToInt().coerceAtLeast(1)
        }
        "TIMES_YEARLY" -> {
            val mult = habit.getPeriodicMultiplier().coerceAtLeast(1)
            val yearFactor = spanDays / (365.0 * mult)
            (habit.getPeriodicTargetCount(50) * yearFactor).roundToInt().coerceAtLeast(1)
        }
        HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> {
            val spec = HabitSchedulePackageCHelper.parseCustomPeriodicSpec(habit.specificDays)
            val periodDays = HabitSchedulePackageCHelper.approxPeriodDays(spec).coerceAtLeast(1.0)
            (spec.targetCount * (spanDays / periodDays)).roundToInt().coerceAtLeast(1)
        }
        else -> {
            var scheduled = 0
            var d = effectiveStart
            while (!d.isAfter(effectiveEnd)) {
                if (isHabitActiveOnDate(habit, d.toString(), habitLogs, todayStr)) scheduled++
                d = d.plusDays(1)
            }
            scheduled
        }
    }
}

private fun periodBoundedHabitCopy(habit: Habit, periodStart: LocalDate): Habit {
    val origStart = habitStartLocalDate(habit)
    val clampedStart = if (origStart.isAfter(periodStart)) origStart else periodStart
    val millis = clampedStart.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() + 12 * 3600 * 1000L
    return habit.copy(startDate = millis)
}

fun calculateMonthlyReviewData(
    year: Int,
    month: Int,
    allHabits: List<Habit>,
    allLogs: List<HabitLog>,
    language: String,
    pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays(),
    todayOverrideStr: String? = null,
    allMilestoneRewards: List<MilestoneReward> = emptyList()
): MonthlyReviewData {
    val ym = YearMonth.of(year, month)
    val monthStart = ym.atDay(1)
    val monthEnd = ym.atEndOfMonth()
    val todayStr = todayOverrideStr ?: EffectiveDateHelper.todayString()
    val todayDate = try { LocalDate.parse(todayStr) } catch (_: Exception) { EffectiveDateHelper.today() }
    val effectiveMonthEnd = if (monthEnd.isAfter(todayDate)) todayDate else monthEnd
    val effectiveMonthEndStr = effectiveMonthEnd.toString()
    val monthPrefix = String.format(Locale.US, "%04d-%02d-", year, month)

    val habitsById = allHabits.associateBy { it.id }
    val monthLogs = allLogs.filter { it.date.startsWith(monthPrefix) && it.date <= effectiveMonthEndStr }
    val validMonthLogs = monthLogs.filter { log -> isLogCompleted(log, habitsById[log.habitId]) }
    val totalCompletions = validMonthLogs.size
    val totalCheckIns = monthLogs.count { it.value != 0f && it.value != -3f && !it.isPaused }

    val activeDates = validMonthLogs.map { it.date }.distinct()
    val activeDaysCount = activeDates.size
    val totalDaysInEval = if (!effectiveMonthEnd.isBefore(monthStart)) {
        (ChronoUnit.DAYS.between(monthStart, effectiveMonthEnd).toInt() + 1).coerceAtLeast(1)
    } else 0
    val activeDaysPercentage = if (totalDaysInEval > 0) {
        ((activeDaysCount.toFloat() / totalDaysInEval.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    } else 0

    val prevYm = ym.minusMonths(1)
    val prevMonthPrefix = String.format(Locale.US, "%04d-%02d-", prevYm.year, prevYm.monthValue)
    val prevMonthLastDay = prevYm.atEndOfMonth().toString()
    val validPrevLogs = allLogs.filter { log ->
        log.date.startsWith(prevMonthPrefix) && isLogCompleted(log, habitsById[log.habitId])
    }
    val prevMonthCompletions = validPrevLogs.size
    val growthPercentage = if (prevMonthCompletions > 0) {
        (((totalCompletions - prevMonthCompletions).toFloat() / prevMonthCompletions) * 100f).roundToInt()
    } else 0

    val nonArchivedHabits = allHabits.filter { !it.isArchived }
    val habitsAtStart = nonArchivedHabits.filter { habitStartLocalDate(it).toString() <= prevMonthLastDay }
    val startScore = if (habitsAtStart.isNotEmpty()) {
        habitsAtStart.map { calculateHabitStrengthOnDate(it, allLogs, prevMonthLastDay) }.average().roundToInt()
    } else 0

    val habitsAtEnd = nonArchivedHabits.filter { habitStartLocalDate(it).toString() <= effectiveMonthEndStr }
    val endScore = if (habitsAtEnd.isNotEmpty()) {
        habitsAtEnd.map { calculateHabitStrengthOnDate(it, allLogs, habitEffectiveEvalEnd(it, effectiveMonthEnd).toString()) }
            .average().roundToInt()
    } else 0
    val scoreDelta = endScore - startScore

    val completionsByHabitId = validMonthLogs.groupingBy { it.habitId }.eachCount()
    val mvpCandidates = nonArchivedHabits.ifEmpty { allHabits }
    val mvpHabit = mvpCandidates
        .filter { (completionsByHabitId[it.id] ?: 0) > 0 }
        .maxByOrNull { completionsByHabitId[it.id] ?: 0 }
        ?: allHabits.filter { (completionsByHabitId[it.id] ?: 0) > 0 }
            .maxByOrNull { completionsByHabitId[it.id] ?: 0 }
    val mvpCompletions = mvpHabit?.let { completionsByHabitId[it.id] ?: 0 } ?: 0
    val mvpStrength = mvpHabit?.let {
        calculateHabitStrengthOnDate(it, allLogs, habitEffectiveEvalEnd(it, effectiveMonthEnd).toString())
    } ?: 0

    // Focus Habit: lowest completion ratio (< 100%) among currently active, non-finished habits active during this month
    val logsByHabit = allLogs.groupBy { it.habitId }
    val focusCandidates = nonArchivedHabits.mapNotNull { h ->
        if (h.isFinishable && h.isCompletedGoal) return@mapNotNull null
        val hLogs = logsByHabit[h.id].orEmpty()
        val expected = expectedCompletionsInRange(h, hLogs, monthStart, effectiveMonthEnd, todayStr)
        if (expected <= 0) return@mapNotNull null
        val comps = completionsByHabitId[h.id] ?: 0
        val ratio = comps.toFloat() / expected.toFloat()
        if (ratio < 1.0f) Triple(h, comps, expected) to ratio else null
    }
    val lowestFocus = focusCandidates.minByOrNull { it.second }?.first
    val focusHabit = lowestFocus?.first
    val focusCompletions = lowestFocus?.second ?: 0
    val focusExpected = lowestFocus?.third ?: 0

    val logsByDayOfWeek = validMonthLogs.groupBy { log ->
        try {
            isoDayOfWeekToCalendar(LocalDate.parse(log.date).dayOfWeek)
        } catch (_: Exception) {
            Calendar.MONDAY
        }
    }
    val bestDayEntry = logsByDayOfWeek.maxByOrNull { it.value.size }
    val bestDayOfWeekNum = bestDayEntry?.key ?: Calendar.MONDAY
    val bestDayOfWeekName = if (bestDayEntry != null) getDayOfWeekNameLocalized(bestDayOfWeekNum, language) else "—"
    val bestDayOfWeekRate = bestDayEntry?.value?.size ?: 0

    val statusSummary = computePeriodStatusSummary(
        habits = nonArchivedHabits,
        allLogs = allLogs,
        periodStart = monthStart,
        effectivePeriodEnd = effectiveMonthEnd,
        todayStr = todayStr,
        pendingWindowDays = pendingWindowDays
    )

    val perfectDaysCount = if (!effectiveMonthEnd.isBefore(monthStart) && nonArchivedHabits.isNotEmpty()) {
        StreakCalculator.calculate(
            habits = nonArchivedHabits,
            logs = allLogs,
            targetDateStr = effectiveMonthEndStr,
            startDateOverrideStr = monthStart.toString(),
            pendingWindowDays = pendingWindowDays
        ).totalPerfectDays
    } else 0

    val bestStreakList = nonArchivedHabits.map { h ->
        val evalEndStr = habitEffectiveEvalEnd(h, effectiveMonthEnd).toString()
        val boundedHabit = periodBoundedHabitCopy(h, monthStart)
        val res = HabitCalculationEngine.calculateStreakDetailed(
            habit = boundedHabit,
            logs = allLogs,
            targetDateStr = evalEndStr,
            pendingWindowDays = pendingWindowDays
        )
        h to res.longestStreak
    }
    val bestStreakPair = bestStreakList.maxByOrNull { it.second }
    val mvpStreak = mvpHabit?.let { mvp ->
        bestStreakList.find { it.first.id == mvp.id }?.second ?: run {
            val evalEndStr = habitEffectiveEvalEnd(mvp, effectiveMonthEnd).toString()
            HabitCalculationEngine.calculateStreakDetailed(
                habit = periodBoundedHabitCopy(mvp, monthStart),
                logs = allLogs,
                targetDateStr = evalEndStr,
                pendingWindowDays = pendingWindowDays
            ).longestStreak
        }
    } ?: 0

    val weekdayBreakdown = (1..7).map { isoValue ->
        val calDay = isoDayOfWeekToCalendar(DayOfWeek.of(isoValue))
        logsByDayOfWeek[calDay]?.size ?: 0
    }
    val bestSingleDayEntry = validMonthLogs.groupingBy { it.date }.eachCount().maxByOrNull { it.value }
    val bestDayDateStr = bestSingleDayEntry?.key
    val bestDayCompletions = bestSingleDayEntry?.value ?: 0
    val habitCount = habitsAtEnd.size

    val unlockedAwards = ReviewAwardsCalculator.computeUnlockedInPeriod(
        allHabits = allHabits,
        allLogs = allLogs,
        allMilestoneRewards = allMilestoneRewards,
        periodStart = monthStart,
        effectivePeriodEnd = effectiveMonthEnd,
        pendingWindowDays = pendingWindowDays,
        language = language
    )

    return MonthlyReviewData(
        year = year,
        month = month,
        monthName = getMonthNameLocalized(month, language),
        totalCompletions = totalCompletions,
        totalCheckIns = totalCheckIns,
        prevMonthCompletions = prevMonthCompletions,
        growthPercentage = growthPercentage,
        startScore = startScore,
        endScore = endScore,
        scoreDelta = scoreDelta,
        mvpHabit = mvpHabit,
        mvpCompletions = mvpCompletions,
        mvpStrength = mvpStrength,
        focusHabit = focusHabit,
        focusCompletions = focusCompletions,
        focusExpected = focusExpected,
        bestDayOfWeekName = bestDayOfWeekName,
        bestDayOfWeekRate = bestDayOfWeekRate,
        activeDaysCount = activeDaysCount,
        activeDaysPercentage = activeDaysPercentage,
        perfectDaysCount = perfectDaysCount,
        successRate = statusSummary.successRate,
        restDaysCount = statusSummary.restDaysCount,
        bestStreak = bestStreakPair?.second ?: 0,
        bestStreakHabit = if ((bestStreakPair?.second ?: 0) > 0) bestStreakPair?.first else null,
        mvpStreak = mvpStreak,
        bestDayDateStr = bestDayDateStr,
        bestDayCompletions = bestDayCompletions,
        weekdayBreakdown = weekdayBreakdown,
        habitCount = habitCount,
        unlockedAwards = unlockedAwards
    )
}

fun calculateYearlyReviewData(
    year: Int,
    allHabits: List<Habit>,
    allLogs: List<HabitLog>,
    language: String,
    pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays(),
    todayOverrideStr: String? = null,
    allMilestoneRewards: List<MilestoneReward> = emptyList()
): YearlyReviewData {
    val yearPrefix = "$year-"
    val yearStart = LocalDate.of(year, 1, 1)
    val yearEnd = LocalDate.of(year, 12, 31)
    val todayStr = todayOverrideStr ?: EffectiveDateHelper.todayString()
    val todayDate = try { LocalDate.parse(todayStr) } catch (_: Exception) { EffectiveDateHelper.today() }
    val effectiveYearEnd = if (yearEnd.isAfter(todayDate)) todayDate else yearEnd
    val effectiveYearEndStr = effectiveYearEnd.toString()

    val habitsById = allHabits.associateBy { it.id }
    val yearLogs = allLogs.filter { it.date.startsWith(yearPrefix) && it.date <= effectiveYearEndStr }
    val validYearLogs = yearLogs.filter { log -> isLogCompleted(log, habitsById[log.habitId]) }
    val totalCompletions = validYearLogs.size
    val totalCheckIns = yearLogs.count { it.value != 0f && it.value != -3f && !it.isPaused }

    val activeDates = validYearLogs.map { it.date }.distinct()
    val totalActiveDays = activeDates.size
    val totalYearDays = if (!effectiveYearEnd.isBefore(yearStart)) {
        (ChronoUnit.DAYS.between(yearStart, effectiveYearEnd).toInt() + 1).coerceAtLeast(1)
    } else Year.of(year).length()
    val activeDaysPercentage = if (totalActiveDays > 0 && totalYearDays > 0) {
        ((totalActiveDays.toFloat() / totalYearDays.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    } else 0

    val nonArchivedHabits = allHabits.filter { !it.isArchived }
    val prevYearLastDay = "${year - 1}-12-31"

    val habitsAtStart = nonArchivedHabits.filter { habitStartLocalDate(it).toString() <= prevYearLastDay }
    val startScore = if (habitsAtStart.isNotEmpty()) {
        habitsAtStart.map { calculateHabitStrengthOnDate(it, allLogs, prevYearLastDay) }.average().roundToInt()
    } else 0

    val habitsAtEnd = nonArchivedHabits.filter { habitStartLocalDate(it).toString() <= effectiveYearEndStr }
    val endScore = if (habitsAtEnd.isNotEmpty()) {
        habitsAtEnd.map { calculateHabitStrengthOnDate(it, allLogs, habitEffectiveEvalEnd(it, effectiveYearEnd).toString()) }
            .average().roundToInt()
    } else 0
    val scoreDelta = endScore - startScore

    val completionsByHabitId = validYearLogs.groupingBy { it.habitId }.eachCount()
    val topHabit = nonArchivedHabits
        .filter { (completionsByHabitId[it.id] ?: 0) > 0 }
        .maxByOrNull { completionsByHabitId[it.id] ?: 0 }
        ?: allHabits.filter { (completionsByHabitId[it.id] ?: 0) > 0 }
            .maxByOrNull { completionsByHabitId[it.id] ?: 0 }
    val topHabitCompletions = topHabit?.let { completionsByHabitId[it.id] ?: 0 } ?: 0

    // Biggest Climber (positive strength gain during the year)
    val climberPair = habitsAtEnd.map { h ->
        val startH = if (habitStartLocalDate(h).toString() <= prevYearLastDay) {
            calculateHabitStrengthOnDate(h, allLogs, prevYearLastDay)
        } else 0
        val endH = calculateHabitStrengthOnDate(h, allLogs, habitEffectiveEvalEnd(h, effectiveYearEnd).toString())
        h to (endH - startH)
    }.filter { it.second > 0 }.maxByOrNull { it.second }
    val growthHabit = climberPair?.first
    val growthDelta = climberPair?.second ?: 0
    val growthHabitCompletions = growthHabit?.let { completionsByHabitId[it.id] ?: 0 } ?: 0

    // Growth Area / Focus Habit for next year (lowest completion ratio < 100% among active non-finished habits)
    val logsByHabit = allLogs.groupBy { it.habitId }
    val focusCandidates = nonArchivedHabits.mapNotNull { h ->
        if (h.isFinishable && h.isCompletedGoal) return@mapNotNull null
        val hLogs = logsByHabit[h.id].orEmpty()
        val expected = expectedCompletionsInRange(h, hLogs, yearStart, effectiveYearEnd, todayStr)
        if (expected <= 0) return@mapNotNull null
        val comps = completionsByHabitId[h.id] ?: 0
        val ratio = comps.toFloat() / expected.toFloat()
        if (ratio < 1.0f) Triple(h, comps, expected) to ratio else null
    }
    val lowestFocus = focusCandidates.minByOrNull { it.second }?.first
    val focusHabit = lowestFocus?.first
    val focusCompletions = lowestFocus?.second ?: 0
    val focusExpected = lowestFocus?.third ?: 0

    val completionsByMonth = validYearLogs.groupBy {
        if (it.date.length >= 7) it.date.substring(5, 7).toIntOrNull() ?: 1 else 1
    }
    val bestMonthEntry = completionsByMonth.maxByOrNull { it.value.size }
    val bestMonthNum = bestMonthEntry?.key ?: 1
    val bestMonthName = if (bestMonthEntry != null) getMonthNameLocalized(bestMonthNum, language) else "—"
    val bestMonthCompletions = bestMonthEntry?.value?.size ?: 0

    val completionsByDayOfWeek = validYearLogs.groupBy { log ->
        try {
            isoDayOfWeekToCalendar(LocalDate.parse(log.date).dayOfWeek)
        } catch (_: Exception) {
            Calendar.MONDAY
        }
    }
    val bestDayOfWeekEntry = completionsByDayOfWeek.maxByOrNull { it.value.size }
    val bestDayOfWeekNum = bestDayOfWeekEntry?.key ?: Calendar.MONDAY
    val bestDayOfWeekName = if (bestDayOfWeekEntry != null) getDayOfWeekNameLocalized(bestDayOfWeekNum, language) else "—"
    val bestDayOfWeekCompletions = bestDayOfWeekEntry?.value?.size ?: 0

    val perfectDaysCount = if (!effectiveYearEnd.isBefore(yearStart) && nonArchivedHabits.isNotEmpty()) {
        StreakCalculator.calculate(
            habits = nonArchivedHabits,
            logs = allLogs,
            targetDateStr = effectiveYearEndStr,
            startDateOverrideStr = yearStart.toString(),
            pendingWindowDays = pendingWindowDays
        ).totalPerfectDays
    } else 0

    val streakPairs = nonArchivedHabits.map { h ->
        val evalEndStr = habitEffectiveEvalEnd(h, effectiveYearEnd).toString()
        val boundedHabit = periodBoundedHabitCopy(h, yearStart)
        val res = HabitCalculationEngine.calculateStreakDetailed(
            habit = boundedHabit,
            logs = allLogs,
            targetDateStr = evalEndStr,
            pendingWindowDays = pendingWindowDays
        )
        h to (res.currentStreak to res.longestStreak)
    }
    val longestStreakPair = streakPairs.maxByOrNull { it.second.second }
    val longestStreakData = longestStreakPair?.second
    val longestStreak = longestStreakData?.second ?: 0
    val longestStreakHabit = if (longestStreak > 0) longestStreakPair?.first else null
    val isStreakActive = (longestStreakData?.first ?: 0) > 0

    val topHabitStreak = topHabit?.let { top ->
        streakPairs.find { it.first.id == top.id }?.second?.second ?: run {
            val evalEndStr = habitEffectiveEvalEnd(top, effectiveYearEnd).toString()
            HabitCalculationEngine.calculateStreakDetailed(
                habit = periodBoundedHabitCopy(top, yearStart),
                logs = allLogs,
                targetDateStr = evalEndStr,
                pendingWindowDays = pendingWindowDays
            ).longestStreak
        }
    } ?: 0

    val topHabitStrength = topHabit?.let { top ->
        calculateHabitStrengthOnDate(top, allLogs, habitEffectiveEvalEnd(top, effectiveYearEnd).toString())
    } ?: 0

    val topHabitSuccessRate = topHabit?.let { top ->
        computePeriodStatusSummary(
            habits = listOf(top),
            allLogs = allLogs,
            periodStart = yearStart,
            effectivePeriodEnd = effectiveYearEnd,
            todayStr = todayStr,
            pendingWindowDays = pendingWindowDays
        ).successRate
    } ?: 0

    val prevYearPrefix = "${year - 1}-"
    val prevYearCompletions = allLogs.count { log ->
        log.date.startsWith(prevYearPrefix) && isLogCompleted(log, habitsById[log.habitId])
    }
    val yearlyGrowthPercentage = if (prevYearCompletions > 0) {
        (((totalCompletions - prevYearCompletions).toFloat() / prevYearCompletions) * 100f).roundToInt()
    } else 0

    val monthlyBreakdown = (1..12).map { m -> completionsByMonth[m]?.size ?: 0 }
    val weekdayBreakdown = (1..7).map { isoValue ->
        val calDay = isoDayOfWeekToCalendar(DayOfWeek.of(isoValue))
        completionsByDayOfWeek[calDay]?.size ?: 0
    }
    val bestSingleDayEntry = validYearLogs.groupingBy { it.date }.eachCount().maxByOrNull { it.value }
    val bestDayDateStr = bestSingleDayEntry?.key
    val bestDayCompletions = bestSingleDayEntry?.value ?: 0
    val habitCount = habitsAtEnd.size

    val statusSummary = computePeriodStatusSummary(
        habits = nonArchivedHabits,
        allLogs = allLogs,
        periodStart = yearStart,
        effectivePeriodEnd = effectiveYearEnd,
        todayStr = todayStr,
        pendingWindowDays = pendingWindowDays
    )

    val unlockedAwards = ReviewAwardsCalculator.computeUnlockedInPeriod(
        allHabits = allHabits,
        allLogs = allLogs,
        allMilestoneRewards = allMilestoneRewards,
        periodStart = yearStart,
        effectivePeriodEnd = effectiveYearEnd,
        pendingWindowDays = pendingWindowDays,
        language = language
    )

    return YearlyReviewData(
        year = year,
        totalCompletions = totalCompletions,
        totalCheckIns = totalCheckIns,
        activeDaysCount = totalActiveDays,
        activeDaysPercentage = activeDaysPercentage,
        topHabit = topHabit,
        topHabitCompletions = topHabitCompletions,
        growthHabit = growthHabit,
        growthHabitCompletions = growthHabitCompletions,
        bestMonthName = bestMonthName,
        bestMonthCompletions = bestMonthCompletions,
        bestDayOfWeekName = bestDayOfWeekName,
        bestDayOfWeekCompletions = bestDayOfWeekCompletions,
        perfectDaysCount = perfectDaysCount,
        longestStreak = longestStreak,
        longestStreakHabit = longestStreakHabit,
        isStreakActive = isStreakActive,
        startScore = startScore,
        endScore = endScore,
        scoreDelta = scoreDelta,
        growthDelta = growthDelta,
        focusHabit = focusHabit,
        focusCompletions = focusCompletions,
        focusExpected = focusExpected,
        successRate = statusSummary.successRate,
        restDaysCount = statusSummary.restDaysCount,
        topHabitStreak = topHabitStreak,
        topHabitStrength = topHabitStrength,
        topHabitSuccessRate = topHabitSuccessRate,
        prevYearCompletions = prevYearCompletions,
        growthPercentage = yearlyGrowthPercentage,
        bestDayDateStr = bestDayDateStr,
        bestDayCompletions = bestDayCompletions,
        monthlyBreakdown = monthlyBreakdown,
        weekdayBreakdown = weekdayBreakdown,
        habitCount = habitCount,
        unlockedAwards = unlockedAwards
    )
}
