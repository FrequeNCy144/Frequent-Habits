package com.example.ui.components

import com.example.data.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.temporal.IsoFields





fun getWeekOfYear(date: java.time.LocalDate): Int {
    val cal = java.util.Calendar.getInstance()
    cal.set(date.year, date.monthValue - 1, date.dayOfMonth)
    return cal.get(java.util.Calendar.WEEK_OF_YEAR)
}

fun getHabitStartLocalDate(habit: Habit): java.time.LocalDate {
    val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
    return try {
        java.time.Instant.ofEpochMilli(validStartMillis).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
    } catch (e: Exception) {
        java.time.LocalDate.of(2024, 1, 1)
    }
}

fun calculateHabitAverageScoreInRange(
    habit: Habit,
    logs: List<HabitLog>,
    startDate: java.time.LocalDate,
    endDate: java.time.LocalDate
): Float {
    if (startDate.isAfter(endDate)) return 0f
    val today = EffectiveDateHelper.today()
    val actualEnd = if (endDate.isAfter(today)) today else endDate
    
    val habitStartDate = getHabitStartLocalDate(habit)
    val effectiveStart = if (startDate.isBefore(habitStartDate)) habitStartDate else startDate

    if (effectiveStart.isAfter(actualEnd)) return 0f

    val totalDays = java.time.temporal.ChronoUnit.DAYS.between(effectiveStart, actualEnd) + 1
    if (totalDays <= 0) return 0f

    val step = if (totalDays > 60) 7L else if (totalDays > 14) 3L else 1L
    var sum = 0f
    var count = 0
    var curr = effectiveStart
    while (!curr.isAfter(actualEnd)) {
        sum += calculateHabitStrengthOnDate(habit, logs, curr.toString()).toFloat()
        count++
        curr = curr.plusDays(step)
    }
    return if (count > 0) (sum / count).coerceIn(0f, 100f) else 0f
}

fun calculateOverallAverageScoreInRange(
    activeHabits: List<Habit>,
    allLogs: List<HabitLog>,
    startDate: java.time.LocalDate,
    endDate: java.time.LocalDate
): Float {
    if (activeHabits.isEmpty() || startDate.isAfter(endDate)) return 0f
    val today = EffectiveDateHelper.today()
    val actualEnd = if (endDate.isAfter(today)) today else endDate
    if (startDate.isAfter(actualEnd)) return 0f

    val habitsWithStart = activeHabits.map { habit ->
        habit to getHabitStartLocalDate(habit)
    }

    val earliestHabitStart = habitsWithStart.minOfOrNull { it.second } ?: startDate
    val effectiveStart = if (startDate.isBefore(earliestHabitStart)) earliestHabitStart else startDate

    if (effectiveStart.isAfter(actualEnd)) return 0f

    val totalDays = java.time.temporal.ChronoUnit.DAYS.between(effectiveStart, actualEnd) + 1
    if (totalDays <= 0) return 0f

    val step = if (totalDays > 180) 7L else 1L
    var sum = 0f
    var count = 0
    var curr = effectiveStart
    while (!curr.isAfter(actualEnd)) {
        val currDate = curr
        val habitsOnCurr = habitsWithStart.filter { !it.second.isAfter(currDate) }.map { it.first }
        if (habitsOnCurr.isNotEmpty()) {
            val dateStr = currDate.toString()
            val dailyAvg = habitsOnCurr.map { calculateHabitStrengthOnDate(it, allLogs, dateStr) }.average().toFloat()
            sum += dailyAvg
            count++
        }
        curr = curr.plusDays(step)
    }
    return if (count > 0) (sum / count).coerceIn(0f, 100f) else 0f
}

fun calculateHabitTrendPoints(
    habit: Habit,
    logs: List<HabitLog>,
    timeframeIndex: Int
): List<TrendPoint> {
    val today = EffectiveDateHelper.today()
    val points = mutableListOf<TrendPoint>()

    when (timeframeIndex) {
        0 -> { // Weekly
            for (i in 5 downTo 0) {
                val weekStart = today.minusWeeks(i.toLong()).with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                val weekEnd = weekStart.plusDays(6)
                val score = calculateHabitAverageScoreInRange(habit, logs, weekStart, weekEnd)
                val weekNum = getWeekOfYear(weekStart)
                val label = "KW$weekNum"
                points.add(TrendPoint(label, score, 0))
            }
        }
        1 -> { // Monthly
            for (i in 5 downTo 0) {
                val monthDate = today.minusMonths(i.toLong())
                val startOfMonth = monthDate.withDayOfMonth(1)
                val endOfMonth = monthDate.withDayOfMonth(monthDate.lengthOfMonth())
                val score = calculateHabitAverageScoreInRange(habit, logs, startOfMonth, endOfMonth)
                val monthName = monthDate.month.getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.getDefault())
                points.add(TrendPoint(monthName, score, 0))
            }
        }
        2 -> { // Yearly (default 4 years, auto-expands back to earliest history)
            val earliestLogYear = logs.filter { it.habitId == habit.id }
                .minOfOrNull { it.date.take(4).toIntOrNull() ?: today.year }
            val startYear = resolveYearlyStartYear(today, getHabitStartLocalDate(habit), earliestLogYear)
            for (year in startYear..today.year) {
                val startOfYear = LocalDate.of(year, 1, 1)
                val endOfYear = startOfYear.withDayOfYear(startOfYear.lengthOfYear())
                val score = calculateHabitAverageScoreInRange(habit, logs, startOfYear, endOfYear)
                points.add(TrendPoint(year.toString(), score, 0))
            }
        }
    }
    return points
}

private fun resolveYearlyStartYear(
    today: LocalDate,
    earliestHabitDate: LocalDate?,
    earliestLogYear: Int? = null
): Int {
    val defaultStart = today.year - 3
    val habitYear = earliestHabitDate?.year ?: today.year
    val logYear = earliestLogYear ?: today.year
    return minOf(defaultStart, habitYear, logYear).coerceIn(1970, today.year)
}

fun calculateOverallTrendPoints(
    allHabits: List<Habit>,
    allLogs: List<HabitLog>,
    timeframeIndex: Int
): List<TrendPoint> {
    val today = EffectiveDateHelper.today()
    val points = mutableListOf<TrendPoint>()
    val activeHabits = allHabits.filter { !it.isArchived }

    if (activeHabits.isEmpty()) {
        val labels = when (timeframeIndex) {
            0 -> (5 downTo 0).map { i ->
                val weekStart = today.minusWeeks(i.toLong()).with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                "KW${getWeekOfYear(weekStart)}"
            }
            1 -> (5 downTo 0).map { i ->
                today.minusMonths(i.toLong()).month.getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.getDefault())
            }
            else -> (3 downTo 0).map { i ->
                today.minusYears(i.toLong()).year.toString()
            }
        }
        return labels.map { TrendPoint(it, 0f, 0) }
    }

    when (timeframeIndex) {
        0 -> { // Weekly
            for (i in 5 downTo 0) {
                val weekStart = today.minusWeeks(i.toLong()).with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                val weekEnd = weekStart.plusDays(6)
                val score = calculateOverallAverageScoreInRange(activeHabits, allLogs, weekStart, weekEnd)
                val weekNum = getWeekOfYear(weekStart)
                val label = "KW$weekNum"
                points.add(TrendPoint(label, score, 0))
            }
        }
        1 -> { // Monthly
            for (i in 5 downTo 0) {
                val monthDate = today.minusMonths(i.toLong())
                val startOfMonth = monthDate.withDayOfMonth(1)
                val endOfMonth = monthDate.withDayOfMonth(monthDate.lengthOfMonth())
                val score = calculateOverallAverageScoreInRange(activeHabits, allLogs, startOfMonth, endOfMonth)
                val monthName = monthDate.month.getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.getDefault())
                points.add(TrendPoint(monthName, score, 0))
            }
        }
        2 -> { // Yearly (default 4 years, auto-expands back to earliest history)
            val earliestHabitDate = activeHabits.minOfOrNull { getHabitStartLocalDate(it) }
            val earliestLogYear = allLogs.minOfOrNull { it.date.take(4).toIntOrNull() ?: today.year }
            val startYear = resolveYearlyStartYear(today, earliestHabitDate, earliestLogYear)
            for (year in startYear..today.year) {
                val startOfYear = LocalDate.of(year, 1, 1)
                val endOfYear = startOfYear.withDayOfYear(startOfYear.lengthOfYear())
                val score = calculateOverallAverageScoreInRange(activeHabits, allLogs, startOfYear, endOfYear)
                points.add(TrendPoint(year.toString(), score, 0))
            }
        }
    }
    return points
}

fun calculateOverallVolumePoints(
    allHabits: List<Habit>,
    allLogs: List<HabitLog>,
    timeframeIndex: Int
): List<TrendPoint> {
    val today = EffectiveDateHelper.today()
    val activeHabits = allHabits.filter { !it.isArchived }

    val buckets: List<Triple<String, LocalDate, LocalDate>> = when (timeframeIndex) {
        0 -> (5 downTo 0).map { i ->
            val weekStart = today.minusWeeks(i.toLong()).with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
            val weekEnd = weekStart.plusDays(6)
            Triple("KW${getWeekOfYear(weekStart)}", weekStart, weekEnd)
        }
        1 -> (5 downTo 0).map { i ->
            val monthDate = today.minusMonths(i.toLong())
            val startOfMonth = monthDate.withDayOfMonth(1)
            val endOfMonth = monthDate.withDayOfMonth(monthDate.lengthOfMonth())
            val monthName = monthDate.month.getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.getDefault())
            Triple(monthName, startOfMonth, endOfMonth)
        }
        else -> {
            val earliestHabitDate = activeHabits.minOfOrNull { getHabitStartLocalDate(it) }
            val earliestLogYear = allLogs.minOfOrNull { it.date.take(4).toIntOrNull() ?: today.year }
            val startYear = resolveYearlyStartYear(today, earliestHabitDate, earliestLogYear)
            (startYear..today.year).map { year ->
                val startOfYear = LocalDate.of(year, 1, 1)
                val endOfYear = startOfYear.withDayOfYear(startOfYear.lengthOfYear())
                Triple(year.toString(), startOfYear, endOfYear)
            }
        }
    }

    if (activeHabits.isEmpty()) {
        return buckets.map { TrendPoint(it.first, 0f, 0) }
    }

    val logsByHabitId = allLogs.groupBy { it.habitId }
    val startDatesByHabitId = activeHabits.associate { it.id to getHabitStartLocalDate(it) }

    return buckets.map { (label, bucketStart, bucketEnd) ->
        val cappedEnd = if (bucketEnd.isAfter(today)) today else bucketEnd
        var totalCompletions = 0
        if (!bucketStart.isAfter(cappedEnd)) {
            activeHabits.forEach { habit ->
                val habitLogs = logsByHabitId[habit.id].orEmpty()
                if (habit.type == "NUMBER" && habit.isAggregateSum && PeriodicStreakCalculator.isPeriodicHabit(habit)) {
                    totalCompletions += HabitCompletionCalculators.countCompletedAggregatePeriodsInRange(
                        habit = habit,
                        habitLogs = habitLogs,
                        rangeStart = bucketStart,
                        rangeEnd = cappedEnd,
                        maxCutoffDate = today
                    )
                } else {
                    val habitStart = startDatesByHabitId[habit.id] ?: bucketStart
                    val effectiveStart = if (bucketStart.isBefore(habitStart)) habitStart else bucketStart
                    if (!effectiveStart.isAfter(cappedEnd)) {
                        val effStartStr = effectiveStart.toString()
                        val effEndStr = cappedEnd.toString()
                        totalCompletions += habitLogs.count { log ->
                            !log.isPaused && log.date in effStartStr..effEndStr && isLogCompleted(habit, log)
                        }
                    }
                }
            }
        }
        TrendPoint(label, 0f, totalCompletions)
    }
}

fun calculateHabitVolumePoints(
    habit: Habit,
    logs: List<HabitLog>,
    timeframeIndex: Int
): List<TrendPoint> {
    return calculateHabitVolumeStats(habit, logs, timeframeIndex).bars.map {
        TrendPoint(it.label, it.value, it.value.toInt())
    }
}

data class HabitVolumeBarPoint(
    val label: String,
    val value: Float,
    val targetValue: Float?,
    val isActivePeriod: Boolean,
    val isCurrentPeriod: Boolean,
    val possibleDays: Int,
    val hasExplicitCheckIn: Boolean = false,
    val hasExplicitFail: Boolean = false
)

data class HabitVolumeStats(
    val bars: List<HabitVolumeBarPoint>,
    val averagePerPeriod: Float,
    val referenceTarget: Float?,
    val periodDenominator: Int?,
    val hitTargetPeriods: Int,
    val totalActivePeriods: Int,
    val isAggregateSum: Boolean,
    val unitLabel: String
)

fun calculateHabitVolumeStats(
    habit: Habit,
    logs: List<HabitLog>,
    timeframeIndex: Int
): HabitVolumeStats {
    val today = EffectiveDateHelper.today()
    val habitStartDate = getHabitStartLocalDate(habit)
    val habitLogs = logs.filter { it.habitId == habit.id }
    val logsByDate = habitLogs.associateBy { it.date }
    val isAggregate = habit.type == "NUMBER" && habit.isAggregateSum && PeriodicStreakCalculator.isPeriodicHabit(habit)

    val periodRanges: List<Triple<String, LocalDate, LocalDate>> = when (timeframeIndex) {
        0 -> (5 downTo 0).map { i ->
            val weekStart = today.minusWeeks(i.toLong()).with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
            val weekEnd = weekStart.plusDays(6)
            Triple("KW${getWeekOfYear(weekStart)}", weekStart, weekEnd)
        }
        1 -> (5 downTo 0).map { i ->
            val monthDate = today.minusMonths(i.toLong())
            val startOfMonth = monthDate.withDayOfMonth(1)
            val endOfMonth = monthDate.withDayOfMonth(monthDate.lengthOfMonth())
            val monthName = monthDate.month.getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.getDefault())
            Triple(monthName, startOfMonth, endOfMonth)
        }
        else -> {
            val earliestLogYear = habitLogs.minOfOrNull { it.date.take(4).toIntOrNull() ?: today.year }
            val startYear = resolveYearlyStartYear(today, habitStartDate, earliestLogYear)
            (startYear..today.year).map { year ->
                val startOfYear = LocalDate.of(year, 1, 1)
                val endOfYear = startOfYear.withDayOfYear(startOfYear.lengthOfYear())
                Triple(year.toString(), startOfYear, endOfYear)
            }
        }
    }

    fun targetForRange(start: LocalDate, end: LocalDate, applyStartClip: Boolean): Float? {
        val mult = habit.getPeriodicMultiplier().toFloat()
        val spanDays = (ChronoUnit.DAYS.between(start, end) + 1).toFloat().coerceAtLeast(1f)
        if (isAggregate) {
            val baseTarget = habit.targetValue / mult
            return when (habit.frequency) {
                "TIMES_WEEKLY" -> when (timeframeIndex) {
                    0 -> baseTarget
                    1 -> baseTarget * spanDays / 7f
                    else -> baseTarget * 52f
                }
                "TIMES_MONTHLY" -> when (timeframeIndex) {
                    0 -> baseTarget * 7f / 30f
                    1 -> baseTarget
                    else -> baseTarget * 12f
                }
                "TIMES_YEARLY" -> when (timeframeIndex) {
                    0 -> baseTarget / 52f
                    1 -> baseTarget / 12f
                    else -> baseTarget
                }
                HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> {
                    val periodDays = HabitSchedulePackageCHelper.approxPeriodDays(
                        HabitSchedulePackageCHelper.parseCustomPeriodicSpec(habit.specificDays)
                    ).toFloat().coerceAtLeast(1f)
                    habit.targetValue * (spanDays / periodDays)
                }
                else -> null
            }
        }
        val activeStart = if (applyStartClip && start.isBefore(habitStartDate)) habitStartDate else start
        val daysInRange = (ChronoUnit.DAYS.between(activeStart, end) + 1).toInt().coerceAtLeast(0)
        return when (habit.frequency) {
            "TIMES_WEEKLY" -> {
                val t = habit.getPeriodicTargetCount(3).toFloat() / mult
                when (timeframeIndex) {
                    0 -> t
                    1 -> t * (spanDays / 7f)
                    else -> t * 52f
                }
            }
            "TIMES_MONTHLY" -> {
                val t = habit.getPeriodicTargetCount(15).toFloat() / mult
                when (timeframeIndex) {
                    0 -> t * (7f / 30f)
                    1 -> t
                    else -> t * 12f
                }
            }
            "TIMES_YEARLY" -> {
                val t = habit.getPeriodicTargetCount(50).toFloat() / mult
                when (timeframeIndex) {
                    0 -> t / 52f
                    1 -> t / 12f
                    else -> t
                }
            }
            HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> {
                val cSpec = HabitSchedulePackageCHelper.parseCustomPeriodicSpec(habit.specificDays)
                val periodDays = HabitSchedulePackageCHelper.approxPeriodDays(cSpec).toFloat().coerceAtLeast(1f)
                cSpec.targetCount * (spanDays / periodDays)
            }
            "DAILY" -> if (daysInRange > 0) daysInRange.toFloat() else null
            "SPECIFIC", "INTERVAL" -> {
                if (habit.frequency == "INTERVAL" && HabitSchedulePatternHelper.isFlexibleIntervalHabit(habit)) {
                    null
                } else {
                    var scheduled = 0
                    var d = activeStart
                    while (!d.isAfter(end)) {
                        if (isHabitActiveOnDate(habit, d.toString(), habitLogs, today.toString())) {
                            scheduled++
                        }
                        d = d.plusDays(1)
                    }
                    if (scheduled > 0) scheduled.toFloat() else null
                }
            }
            else -> null
        }
    }

    val bars = periodRanges.map { (label, start, end) ->
        val isActivePeriod = !end.isBefore(habitStartDate) && !start.isAfter(today)
        val isCurrentPeriod = !today.isBefore(start) && !today.isAfter(end)
        val evalStart = if (start.isBefore(habitStartDate)) habitStartDate else start
        val evalEnd = if (end.isAfter(today)) today else end

        var valSum = 0f
        var pausedDays = 0
        var hasExplicitCheckIn = false
        var hasExplicitFail = false
        if (isActivePeriod && !evalStart.isAfter(evalEnd)) {
            var d = evalStart
            while (!d.isAfter(evalEnd)) {
                val dateStr = d.toString()
                val log = logsByDate[dateStr]
                if (log?.isPaused == true) {
                    pausedDays++
                } else if (isAggregate) {
                    if (log != null) {
                        if (log.value > 0f || log.value == -2f) {
                            hasExplicitCheckIn = true
                        }
                        if (log.value == -1f) {
                            hasExplicitFail = true
                        }
                        if (log.value > 0f) {
                            valSum += log.value
                        }
                    }
                } else {
                    if (log != null && !log.isPaused && (log.value != 0f && log.value != -3f)) {
                        hasExplicitCheckIn = true
                    }
                    if (log?.value == -1f) {
                        hasExplicitFail = true
                    }
                    if (isLogCompleted(habit, log)) {
                        valSum += 1f
                    }
                }
                d = d.plusDays(1)
            }
        }

        val rawTarget = targetForRange(start, end, applyStartClip = true)
        val adjustedTarget = if (rawTarget != null && !isAggregate && (habit.frequency == "DAILY" || habit.frequency == "SPECIFIC" || PeriodicStreakCalculator.isPeriodicHabit(habit) || (habit.frequency == "INTERVAL" && !HabitSchedulePatternHelper.isFlexibleIntervalHabit(habit)))) {
            val remaining = rawTarget - pausedDays
            if (remaining <= 0f) null else remaining.coerceAtLeast(1f)
        } else rawTarget

        val possibleDays = (ChronoUnit.DAYS.between(start, end) + 1).toInt()
        HabitVolumeBarPoint(
            label = label,
            value = valSum,
            targetValue = adjustedTarget,
            isActivePeriod = isActivePeriod,
            isCurrentPeriod = isCurrentPeriod,
            possibleDays = possibleDays,
            hasExplicitCheckIn = hasExplicitCheckIn,
            hasExplicitFail = hasExplicitFail
        )
    }

    val activeBars = bars.filter { it.isActivePeriod }
    val avgSample = if (activeBars.size > 1 && activeBars.last().isCurrentPeriod && !activeBars.last().hasExplicitCheckIn) {
        activeBars.dropLast(1)
    } else {
        activeBars
    }
    val average = if (avgSample.isNotEmpty()) {
        avgSample.map { it.value }.average().toFloat()
    } else 0f

    val refTarget = periodRanges.lastOrNull()?.let { targetForRange(it.second, it.third, applyStartClip = false) }
    val denom = if (isAggregate) null else when (timeframeIndex) {
        0 -> 7
        1 -> 30
        else -> 365
    }
    val hitPeriods = activeBars.count { bar ->
        val t = bar.targetValue ?: return@count false
        if (habit.isNegative && isAggregate) {
            bar.hasExplicitCheckIn && !bar.hasExplicitFail && bar.value <= t
        } else {
            bar.value >= t
        }
    }

    return HabitVolumeStats(
        bars = bars,
        averagePerPeriod = average,
        referenceTarget = refTarget,
        periodDenominator = denom,
        hitTargetPeriods = hitPeriods,
        totalActivePeriods = activeBars.size,
        isAggregateSum = isAggregate,
        unitLabel = habit.unit
    )
}