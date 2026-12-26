package com.example.data

import java.time.LocalDate

data class FlexibleDayInfo(
    val isActive: Boolean,
    val isOriginShiftedOut: Boolean = false,
    val shiftedToDate: String? = null,
    val isShiftedTarget: Boolean = false,
    val originDueDate: String? = null,
    val priorCarriedValue: Float = 0f
)

object HabitFlexibleIntervalHelper {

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
        val spec = HabitSchedulePatternHelper.parseIntervalSpec(habit.specificDays)
        if (spec !is IntervalSpec.Every || !spec.isFlexible) {
            return FlexibleDayInfo(isActive = false)
        }

        val amount = spec.amount.coerceAtLeast(1)
        val unit = spec.unit
        val evalLimit = if (targetDate.isAfter(todayDate)) targetDate else todayDate
        val canAccumulateNumeric = !habit.isNegative && habit.type == "NUMBER"

        val logsByDate = HashMap<LocalDate, HabitLog>()
        val sortedDates = ArrayList<LocalDate>()
        for (l in logs) {
            if (l.habitId != habit.id) continue
            val d = parseLocalDateFast(l.date) ?: continue
            if (d.isBefore(startLocalDate) || d.isAfter(evalLimit)) continue
            val prev = logsByDate.put(d, l)
            if (prev == null) {
                sortedDates.add(d)
            }
        }
        sortedDates.sort()

        var cycleDue = findFirstMatchingSubDayOnOrAfter(startLocalDate, spec)
        var logIdx = 0

        while (true) {
            val manualTargetStr = HabitScheduleExceptionHelper.getSwappedTargetForReplacedDate(habit, cycleDue.toString())
            val effectiveDue = if (manualTargetStr != null) {
                parseLocalDateFast(manualTargetStr) ?: cycleDue
            } else {
                cycleDue
            }

            if (targetDate.isBefore(effectiveDue)) {
                return FlexibleDayInfo(isActive = false)
            }
            if (effectiveDue.isAfter(evalLimit)) {
                return FlexibleDayInfo(isActive = false)
            }

            // Advance log index to first log >= effectiveDue
            while (logIdx < sortedDates.size && sortedDates[logIdx].isBefore(effectiveDue)) {
                logIdx++
            }

            var resolvedDate: LocalDate? = null
            var priorBeforeResolved = 0f
            var accumulatedNumeric = 0.0
            var priorBeforeToday = 0f
            var capturedTodayPrior = false
            var scanIdx = logIdx

            while (scanIdx < sortedDates.size) {
                val d = sortedDates[scanIdx]
                val log = logsByDate[d]
                if (log != null) {
                    if (d == todayDate && !capturedTodayPrior) {
                        priorBeforeToday = accumulatedNumeric.toFloat()
                        capturedTodayPrior = true
                    } else if (d.isAfter(todayDate) && !capturedTodayPrior) {
                        priorBeforeToday = accumulatedNumeric.toFloat()
                        capturedTodayPrior = true
                    }

                    if (log.isPaused || isLogFailedOrRelapsed(habit, log) || isLogCompleted(habit, log)) {
                        resolvedDate = d
                        priorBeforeResolved = accumulatedNumeric.toFloat()
                        logIdx = scanIdx + 1
                        break
                    } else if (canAccumulateNumeric && log.value > 0f) {
                        val effTarget = if (log.isMinimalViable && habit.minimalViableValue != null) {
                            habit.minimalViableValue
                        } else {
                            habit.targetValue
                        }
                        if ((accumulatedNumeric + log.value.toDouble()) >= effTarget.toDouble()) {
                            resolvedDate = d
                            priorBeforeResolved = accumulatedNumeric.toFloat()
                            logIdx = scanIdx + 1
                            break
                        } else {
                            accumulatedNumeric += log.value.toDouble()
                        }
                    }
                }
                scanIdx++
            }
            if (!capturedTodayPrior) {
                priorBeforeToday = accumulatedNumeric.toFloat()
            }

            if (resolvedDate != null) {
                if (resolvedDate == effectiveDue) {
                    if (targetDate == effectiveDue) {
                        return FlexibleDayInfo(isActive = true)
                    }
                } else {
                    if (targetDate == effectiveDue) {
                        return FlexibleDayInfo(
                            isActive = false,
                            isOriginShiftedOut = true,
                            shiftedToDate = resolvedDate.toString()
                        )
                    }
                    if (targetDate.isAfter(effectiveDue) && targetDate.isBefore(resolvedDate)) {
                        return FlexibleDayInfo(isActive = false)
                    }
                    if (targetDate == resolvedDate) {
                        return FlexibleDayInfo(
                            isActive = true,
                            isShiftedTarget = true,
                            originDueDate = effectiveDue.toString(),
                            priorCarriedValue = priorBeforeResolved
                        )
                    }
                }
                val rawNext = HabitSchedulePatternHelper.addInterval(resolvedDate, 1, amount, unit)
                cycleDue = findFirstMatchingSubDayOnOrAfter(rawNext, spec)
                continue
            }

            // Unresolved open cycle starting at effectiveDue (with effectiveDue <= evalLimit)
            if (todayDate.isBefore(effectiveDue)) {
                // Future scheduled due date
                return FlexibleDayInfo(isActive = targetDate == effectiveDue)
            }
            if (effectiveDue == todayDate) {
                return FlexibleDayInfo(isActive = targetDate == todayDate)
            }

            // Overdue open cycle: effectiveDue < todayDate
            return when {
                targetDate == effectiveDue -> {
                    FlexibleDayInfo(
                        isActive = false,
                        isOriginShiftedOut = true,
                        shiftedToDate = todayDate.toString()
                    )
                }
                targetDate == todayDate -> {
                    FlexibleDayInfo(
                        isActive = true,
                        isShiftedTarget = true,
                        originDueDate = effectiveDue.toString(),
                        priorCarriedValue = priorBeforeToday
                    )
                }
                else -> FlexibleDayInfo(isActive = false)
            }
        }
    }

    private fun findFirstMatchingSubDayOnOrAfter(
        candidate: LocalDate,
        spec: IntervalSpec.Every
    ): LocalDate {
        if (spec.unit == IntervalUnit.WEEK && spec.weekdays.isNotEmpty()) {
            for (offset in 0L..6L) {
                val d = candidate.plusDays(offset)
                if (spec.weekdays.contains(d.dayOfWeek.value)) return d
            }
        } else if (spec.unit == IntervalUnit.MONTH && spec.monthSpec != null && spec.monthSpec.hasAnySelection) {
            val matchSpec = spec.monthSpec.copy(intervalMonths = 1)
            for (offset in 0L..400L) {
                val d = candidate.plusDays(offset)
                if (matchSpec.matches(d)) return d
            }
        }
        return candidate
    }

    private fun parseLocalDateFast(dateStr: String): LocalDate? {
        return try {
            LocalDate.parse(dateStr)
        } catch (_: Exception) {
            null
        }
    }
}
