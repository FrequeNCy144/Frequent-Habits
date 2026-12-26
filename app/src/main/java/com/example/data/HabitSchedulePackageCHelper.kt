package com.example.data

import com.example.tr
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

data class CustomPeriodicSpec(
    val targetCount: Int = 5,
    val periodAmount: Int = 70,
    val periodUnit: IntervalUnit = IntervalUnit.DAY,
    val isCalendar: Boolean = false
)

object HabitSchedulePackageCHelper {
    const val FREQUENCY_TIMES_CUSTOM = "TIMES_CUSTOM"
    const val CARRY_OVER_SUFFIX = "|carry"

    fun hasCarryOver(specificDays: String?): Boolean {
        if (specificDays.isNullOrBlank()) return false
        return specificDays.contains(CARRY_OVER_SUFFIX)
    }

    fun stripCarryOver(specificDays: String?): String {
        if (specificDays.isNullOrBlank()) return ""
        return specificDays.replace(CARRY_OVER_SUFFIX, "").trim()
    }

    fun withCarryOver(specificDays: String, enabled: Boolean): String {
        val base = stripCarryOver(specificDays)
        return if (enabled) "$base$CARRY_OVER_SUFFIX" else base
    }

    fun supportsCarryOver(habit: Habit): Boolean {
        return when (habit.frequency) {
            "SPECIFIC", "SPECIFIC_DAYS" -> true
            "INTERVAL" -> !HabitSchedulePatternHelper.isFlexibleIntervalHabit(habit)
            else -> false
        }
    }

    fun isCarryOverHabit(habit: Habit): Boolean {
        if (!hasCarryOver(habit.specificDays)) return false
        return supportsCarryOver(habit)
    }

    fun hasAutoDeferralBehavior(habit: Habit): Boolean {
        return HabitSchedulePatternHelper.isFlexibleIntervalHabit(habit) || isCarryOverHabit(habit)
    }

    fun evaluateAutoDeferralDate(
        habit: Habit,
        targetDate: LocalDate,
        logs: List<HabitLog>,
        startLocalDate: LocalDate,
        todayDate: LocalDate = EffectiveDateHelper.today()
    ): FlexibleDayInfo? {
        return when {
            HabitSchedulePatternHelper.isFlexibleIntervalHabit(habit) -> {
                HabitFlexibleIntervalHelper.evaluateDate(
                    habit = habit,
                    targetDate = targetDate,
                    logs = logs,
                    startLocalDate = startLocalDate,
                    todayDate = todayDate
                )
            }
            isCarryOverHabit(habit) -> {
                HabitCarryOverHelper.evaluateDate(
                    habit = habit,
                    targetDate = targetDate,
                    logs = logs,
                    startLocalDate = startLocalDate,
                    todayDate = todayDate
                )
            }
            else -> null
        }
    }

    fun isAutoDeferralDateCompleted(
        habit: Habit,
        dateStr: String,
        log: HabitLog?,
        logs: List<HabitLog>?,
        todayStr: String = EffectiveDateHelper.todayString()
    ): Boolean {
        if (log == null || log.isPaused || isLogFailedOrRelapsed(habit, log)) return false
        if (isLogCompleted(habit, log)) return true
        if (habit.isNegative || habit.type != "NUMBER" || logs == null) return false
        if (!HabitSchedulePatternHelper.hasAutoDeferralBehavior(habit)) return false
        val date = try { LocalDate.parse(dateStr) } catch (_: Exception) { return false }
        val todayDate = try { LocalDate.parse(todayStr) } catch (_: Exception) { EffectiveDateHelper.today() }
        val info = evaluateAutoDeferralDate(
            habit = habit,
            targetDate = date,
            logs = logs,
            startLocalDate = habitStartLocalDate(habit, todayDate),
            todayDate = todayDate
        ) ?: return false
        if (!info.isActive || !info.isShiftedTarget || info.priorCarriedValue <= 0f) return false
        val effTarget = if (log.isMinimalViable && habit.minimalViableValue != null) {
            habit.minimalViableValue
        } else {
            habit.targetValue
        }
        val added = if (log.value > 0f) log.value else 0f
        return (info.priorCarriedValue + added) >= effTarget
    }

    fun maxTargetDays(amount: Int, unit: IntervalUnit): Int {
        val clampedAmount = amount.coerceIn(1, unit.maxAmount)
        return when (unit) {
            IntervalUnit.DAY -> clampedAmount
            IntervalUnit.WEEK -> clampedAmount * 7
            IntervalUnit.MONTH -> clampedAmount * 30
            IntervalUnit.YEAR -> clampedAmount * 365
        }.coerceAtLeast(1)
    }

    fun approxPeriodDays(spec: CustomPeriodicSpec): Double {
        val amount = spec.periodAmount.coerceIn(1, spec.periodUnit.maxAmount).toDouble()
        return when (spec.periodUnit) {
            IntervalUnit.DAY -> amount
            IntervalUnit.WEEK -> amount * 7.0
            IntervalUnit.MONTH -> amount * 30.0
            IntervalUnit.YEAR -> amount * 365.0
        }
    }

    fun parseCustomPeriodicSpec(raw: String?, defaultTarget: Int = 5): CustomPeriodicSpec {
        val clean = stripCarryOver(raw)
        if (clean.isBlank()) return CustomPeriodicSpec(targetCount = defaultTarget)
        val parts = clean.split(":")
        val unit = IntervalUnit.fromCode(parts.getOrNull(2))
        val amount = (parts.getOrNull(1)?.toIntOrNull() ?: 70).coerceIn(1, unit.maxAmount)
        val maxDays = maxTargetDays(amount, unit)
        val target = (parts.getOrNull(0)?.toIntOrNull() ?: defaultTarget).coerceIn(1, maxDays)
        val isCalendar = parts.getOrNull(3)?.trim()?.equals("calendar", ignoreCase = true) == true ||
            clean.contains(":calendar")
        return CustomPeriodicSpec(
            targetCount = target,
            periodAmount = amount,
            periodUnit = unit,
            isCalendar = isCalendar
        )
    }

    fun serializeCustomPeriodicSpec(spec: CustomPeriodicSpec): String {
        val unit = spec.periodUnit
        val amount = spec.periodAmount.coerceIn(1, unit.maxAmount)
        val maxDays = maxTargetDays(amount, unit)
        val target = spec.targetCount.coerceIn(1, maxDays)
        val mode = if (spec.isCalendar) "calendar" else "rolling"
        return "$target:$amount:${unit.code}:$mode"
    }

    fun calculateCustomWindow(
        spec: CustomPeriodicSpec,
        curDate: LocalDate,
        habitStartDate: LocalDate,
        todayDate: LocalDate
    ): PeriodicWindow {
        val amount = spec.periodAmount.coerceIn(1, spec.periodUnit.maxAmount).toLong()
        if (!spec.isCalendar) {
            val windowDays = when (spec.periodUnit) {
                IntervalUnit.DAY -> amount
                IntervalUnit.WEEK -> amount * 7L
                IntervalUnit.MONTH -> amount * 30L
                IntervalUnit.YEAR -> amount * 365L
            }.coerceAtLeast(1L)
            val startOfWindow = curDate.minusDays(windowDays - 1L)
            val effStart = if (startOfWindow.isBefore(habitStartDate)) habitStartDate else startOfWindow
            return PeriodicWindow(windowStart = effStart, windowEnd = curDate, periodEnd = curDate)
        }

        val (pStart, pEnd) = when (spec.periodUnit) {
            IntervalUnit.DAY -> {
                val elapsed = ChronoUnit.DAYS.between(habitStartDate, curDate)
                val block = if (elapsed >= 0) elapsed / amount else 0L
                val bStart = habitStartDate.plusDays(block * amount)
                bStart to bStart.plusDays(amount - 1L)
            }
            IntervalUnit.WEEK -> {
                val startMonday = habitStartDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val curMonday = curDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val w = ChronoUnit.WEEKS.between(startMonday, curMonday)
                val b = if (w >= 0) w / amount else 0L
                val bStart = startMonday.plusWeeks(b * amount)
                bStart to bStart.plusWeeks(amount).minusDays(1L)
            }
            IntervalUnit.MONTH -> {
                val startMonth = habitStartDate.withDayOfMonth(1)
                val curMonth = curDate.withDayOfMonth(1)
                val m = ChronoUnit.MONTHS.between(startMonth, curMonth)
                val b = if (m >= 0) m / amount else 0L
                val bStart = startMonth.plusMonths(b * amount)
                bStart to bStart.plusMonths(amount).minusDays(1L)
            }
            IntervalUnit.YEAR -> {
                val y = (curDate.year - habitStartDate.year).toLong()
                val b = if (y >= 0) y / amount else 0L
                val bStart = LocalDate.of((habitStartDate.year + b * amount).toInt(), 1, 1)
                bStart to bStart.plusYears(amount).minusDays(1L)
            }
        }
        val effStart = if (pStart.isBefore(habitStartDate)) habitStartDate else pStart
        val effEnd = if (pEnd.isAfter(todayDate)) todayDate else pEnd
        return PeriodicWindow(windowStart = effStart, windowEnd = effEnd, periodEnd = pEnd)
    }

    fun formatCustomPeriodicSummary(spec: CustomPeriodicSpec, language: String): String {
        val count = spec.targetCount
        val amount = spec.periodAmount
        val unitLabel = HabitSchedulePatternHelper.formatIntervalUnitLabel(spec.periodUnit, amount, language, short = false)
        return when (language) {
            "de" -> "$count× / $amount $unitLabel"
            "ka" -> "$count× ყოველ $amount $unitLabel"
            "zh" -> "每 $amount $unitLabel $count 次"
            "fr" -> "$count× / $amount $unitLabel"
            "ru" -> {
                val ruAcc = when (spec.periodUnit) {
                    IntervalUnit.DAY -> com.example.ruPlural(amount, "день", "дня", "дней")
                    IntervalUnit.WEEK -> com.example.ruPlural(amount, "неделю", "недели", "недель")
                    IntervalUnit.MONTH -> com.example.ruPlural(amount, "месяц", "месяца", "месяцев")
                    IntervalUnit.YEAR -> com.example.ruPlural(amount, "год", "года", "лет")
                }
                "$count× за $amount $ruAcc"
            }
            else -> "$count× / $amount $unitLabel"
        }
    }

    fun formatCustomPeriodBadge(spec: CustomPeriodicSpec, language: String): String {
        val amount = spec.periodAmount
        val unitShort = HabitSchedulePatternHelper.formatIntervalUnitLabel(spec.periodUnit, amount, language, short = true)
        return if (spec.isCalendar) {
            when (language) {
                "de" -> "$amount$unitShort-Block"
                "ka" -> "$amount$unitShort ბლოკი"
                "zh" -> "$amount$unitShort 固定"
                "fr" -> "Bloc $amount$unitShort"
                "ru" -> "Блок $amount$unitShort"
                else -> "$amount$unitShort block"
            }
        } else {
            when (language) {
                "de" -> "Rollierendes $amount$unitShort-Fenster"
                "ka" -> "მცურავი $amount$unitShort ფანჯარა"
                "zh" -> "滚动 $amount$unitShort"
                "fr" -> "Fenêtre $amount$unitShort"
                "ru" -> "Скольз. $amount$unitShort"
                else -> "Rolling $amount$unitShort window"
            }
        }
    }

    fun formatCustomTimesTitle(language: String): String {
        return tr(language, "Frei", "თავისუფ.", "自定义", "Custom", "Libre")
    }
}
