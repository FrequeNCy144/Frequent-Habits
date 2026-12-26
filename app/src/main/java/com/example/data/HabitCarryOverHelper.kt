package com.example.data

import java.time.LocalDate

object HabitCarryOverHelper {

    fun evaluateDate(
        habit: Habit,
        targetDate: LocalDate,
        logs: List<HabitLog>,
        startLocalDate: LocalDate,
        todayDate: LocalDate = EffectiveDateHelper.today()
    ): FlexibleDayInfo {
        if (targetDate.isBefore(startLocalDate)) {
            return FlexibleDayInfo(isActive = false)
        }
        if (!HabitSchedulePackageCHelper.isCarryOverHabit(habit)) {
            return FlexibleDayInfo(isActive = false)
        }

        val evalLimit = if (targetDate.isAfter(todayDate)) targetDate else todayDate

        val logsByDate = HashMap<LocalDate, HabitLog>()
        for (l in logs) {
            if (l.habitId != habit.id) continue
            val d = parseLocalDateFast(l.date) ?: continue
            if (!d.isBefore(startLocalDate) && !d.isAfter(evalLimit)) {
                logsByDate[d] = l
            }
        }

        val effectiveDueDates = ArrayList<LocalDate>()
        val seenDue = HashSet<LocalDate>()
        var scan = startLocalDate
        while (!scan.isAfter(evalLimit)) {
            if (matchesRawFixedBase(habit, scan, startLocalDate)) {
                val swapTargetStr = if (habit.scheduleExceptions.isNotBlank()) {
                    HabitScheduleExceptionHelper.getSwappedTargetForReplacedDate(habit, scan.toString())
                } else null
                val effective = swapTargetStr?.let { parseLocalDateFast(it) } ?: scan
                if (!effective.isBefore(startLocalDate) && !effective.isAfter(evalLimit) && seenDue.add(effective)) {
                    effectiveDueDates.add(effective)
                }
            }
            scan = scan.plusDays(1)
        }
        if (habit.scheduleExceptions.isNotBlank()) {
            for (ex in HabitScheduleExceptionHelper.parseExceptions(habit)) {
                if (ex.type == HabitScheduleExceptionHelper.TYPE_SWAP) {
                    val target = parseLocalDateFast(ex.activeDate) ?: continue
                    val source = ex.replacedDate?.let { parseLocalDateFast(it) } ?: continue
                    if (source.isAfter(evalLimit) &&
                        !target.isBefore(startLocalDate) &&
                        !target.isAfter(evalLimit) &&
                        matchesRawFixedBase(habit, source, startLocalDate) &&
                        seenDue.add(target)
                    ) {
                        effectiveDueDates.add(target)
                    }
                }
            }
        }
        if (effectiveDueDates.size > 1) {
            effectiveDueDates.sort()
        }

        val canAccumulateNumeric = !habit.isNegative && habit.type == "NUMBER"

        for (i in effectiveDueDates.indices) {
            val d1 = effectiveDueDates[i]
            if (d1.isAfter(targetDate) && d1.isAfter(todayDate)) break

            val d2: LocalDate? = effectiveDueDates.getOrNull(i + 1)
            val logOnD1 = logsByDate[d1]

            // Resolved directly on d1 (completed, paused, explicit fail, or quit-habit relapse) -> never carries over
            val resolvedOnD1 = logOnD1 != null && (
                logOnD1.isPaused ||
                    isLogFailedOrRelapsed(habit, logOnD1) ||
                    isLogCompleted(habit, logOnD1)
                )

            if (resolvedOnD1) {
                if (targetDate == d1) {
                    return FlexibleDayInfo(isActive = true)
                }
                continue
            }

            // Unresolved on d1: scan d1+1 .. searchEnd for completion, pause/fail on carried day, or accumulated numeric completion
            val searchEnd = when {
                d2 != null -> d2.minusDays(1)
                else -> evalLimit
            }
            var resolvedAt: LocalDate? = null
            var priorBeforeResolved = 0f
            var accumulatedNumeric = if (canAccumulateNumeric && logOnD1 != null && logOnD1.value > 0f) {
                logOnD1.value.toDouble()
            } else 0.0
            var priorBeforeToday = accumulatedNumeric.toFloat()
            var capturedTodayPrior = false

            if (!searchEnd.isBefore(d1.plusDays(1))) {
                var c = d1.plusDays(1)
                while (!c.isAfter(searchEnd)) {
                    if (!c.isBefore(todayDate) && !capturedTodayPrior) {
                        priorBeforeToday = accumulatedNumeric.toFloat()
                        capturedTodayPrior = true
                    }
                    val l = logsByDate[c]
                    if (l != null) {
                        if (l.isPaused || isLogFailedOrRelapsed(habit, l) || isLogCompleted(habit, l)) {
                            resolvedAt = c
                            priorBeforeResolved = accumulatedNumeric.toFloat()
                            break
                        } else if (canAccumulateNumeric && l.value > 0f) {
                            val effTarget = if (l.isMinimalViable && habit.minimalViableValue != null) {
                                habit.minimalViableValue
                            } else {
                                habit.targetValue
                            }
                            if ((accumulatedNumeric + l.value.toDouble()) >= effTarget.toDouble()) {
                                resolvedAt = c
                                priorBeforeResolved = accumulatedNumeric.toFloat()
                                break
                            } else {
                                accumulatedNumeric += l.value.toDouble()
                            }
                        }
                    }
                    c = c.plusDays(1)
                }
            }
            if (!capturedTodayPrior) {
                priorBeforeToday = accumulatedNumeric.toFloat()
            }

            if (resolvedAt != null) {
                if (targetDate == d1) {
                    return FlexibleDayInfo(
                        isActive = false,
                        isOriginShiftedOut = true,
                        shiftedToDate = resolvedAt.toString()
                    )
                }
                if (targetDate.isAfter(d1) && targetDate.isBefore(resolvedAt)) {
                    return FlexibleDayInfo(isActive = false)
                }
                if (targetDate == resolvedAt) {
                    return FlexibleDayInfo(
                        isActive = true,
                        isShiftedTarget = true,
                        originDueDate = d1.toString(),
                        priorCarriedValue = priorBeforeResolved
                    )
                }
                continue
            }

            // Still unresolved: carries onto todayDate ONLY if todayDate > d1 AND (d2 hasn't arrived yet)
            val canCarryToToday = todayDate.isAfter(d1) && (d2 == null || todayDate.isBefore(d2))
            if (canCarryToToday) {
                if (targetDate == d1) {
                    return FlexibleDayInfo(
                        isActive = false,
                        isOriginShiftedOut = true,
                        shiftedToDate = todayDate.toString()
                    )
                }
                if (targetDate == todayDate) {
                    return FlexibleDayInfo(
                        isActive = true,
                        isShiftedTarget = true,
                        originDueDate = d1.toString(),
                        priorCarriedValue = priorBeforeToday
                    )
                }
                if (targetDate.isAfter(d1) && targetDate.isBefore(todayDate)) {
                    return FlexibleDayInfo(isActive = false)
                }
                continue
            }

            // Otherwise (d1 is today/future, or d2 already arrived so d1 expired): d1 stays active on d1
            if (targetDate == d1) {
                return FlexibleDayInfo(isActive = true)
            }
        }

        return FlexibleDayInfo(isActive = false)
    }

    fun matchesRawFixedBase(habit: Habit, date: LocalDate, startLocalDate: LocalDate): Boolean {
        if (date.isBefore(startLocalDate)) return false
        val cleanSpec = HabitSchedulePackageCHelper.stripCarryOver(habit.specificDays)
        return when (habit.frequency) {
            "INTERVAL" -> {
                when (val spec = HabitSchedulePatternHelper.parseIntervalSpec(cleanSpec)) {
                    is IntervalSpec.ActiveRest -> {
                        HabitSchedulePatternHelper.matchesActiveRest(startLocalDate, date, spec.activeDays, spec.restDays)
                    }
                    is IntervalSpec.Every -> {
                        !spec.isFlexible && HabitSchedulePatternHelper.matchesFixedInterval(startLocalDate, date, spec)
                    }
                }
            }
            "SPECIFIC", "SPECIFIC_DAYS" -> {
                when {
                    cleanSpec.startsWith("month:") -> {
                        HabitSchedulePatternHelper.parseMonthSpecificSpec(cleanSpec).matches(startLocalDate, date)
                    }
                    cleanSpec.startsWith("year:") -> {
                        HabitSchedulePackageBHelper.parseYearSpecificSpec(cleanSpec).matches(date)
                    }
                    else -> {
                        val weekSpec = HabitSchedulePackageBHelper.parseWeekSpecificSpec(cleanSpec)
                        HabitSchedulePackageBHelper.matchesWeekSpecific(startLocalDate, date, weekSpec)
                    }
                }
            }
            else -> false
        }
    }

    private fun parseLocalDateFast(dateStr: String): LocalDate? {
        return try {
            LocalDate.parse(dateStr)
        } catch (_: Exception) {
            null
        }
    }
}
