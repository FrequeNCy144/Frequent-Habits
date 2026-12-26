package com.example.ui.screens.createhabit

import androidx.compose.runtime.saveable.Saver
import com.example.data.CustomPeriodicSpec
import com.example.data.Habit
import com.example.data.HabitSchedulePackageBHelper
import com.example.data.HabitSchedulePackageCHelper
import com.example.data.HabitSchedulePatternHelper
import com.example.data.IntervalSpec
import com.example.data.IntervalUnit
import com.example.data.MonthOrdinal
import com.example.data.MonthWeekdayRule
import com.example.data.YearRelativeRule

internal data class InitialScheduleState(
    val frequency: String,
    val specificDaysSet: Set<Int>,
    val weekInterval: Int,
    val timesWeekly: Int,
    val targetDaysPerMonth: Int,
    val targetDaysPerYear: Int,
    val periodMultiplier: Int,
    val periodicMode: String,
    val periodType: String,
    val specificType: String,
    val monthSubMode: String,
    val monthInterval: Int,
    val selectedMonthDays: Set<Int>,
    val selectedMonthWeekdayRuleTokens: List<String>,
    val yearSubMode: String,
    val selectedYearDays: List<String>,
    val selectedYearRelativeRuleTokens: List<String>,
    val intervalSubMode: String,
    val intervalAmount: Int,
    val intervalUnitCode: String,
    val isFlexibleInterval: Boolean,
    val cycleActiveDays: Int,
    val cycleRestDays: Int,
    val carryOverEnabled: Boolean,
    val customPeriodTarget: Int,
    val customPeriodAmount: Int,
    val customPeriodUnitCode: String,
    val intervalWeekSubDaysEnabled: Boolean,
    val intervalWeekdays: Set<Int>,
    val intervalMonthSubDaysEnabled: Boolean,
    val intervalMonthDays: Set<Int>,
    val intervalMonthWeekdayRuleTokens: List<String>,
    val intervalMonthSubMode: String
)

internal object CreateHabitScheduleStateHelper {

    val monthRuleListSaver = Saver<List<MonthWeekdayRule>, ArrayList<String>>(
        save = { ArrayList(it.map { rule -> rule.toToken() }) },
        restore = { list -> list.mapNotNull { MonthWeekdayRule.parseToken(it) } }
    )

    val yearRelativeRuleListSaver = Saver<List<YearRelativeRule>, ArrayList<String>>(
        save = { ArrayList(it.map { rule -> rule.toToken() }) },
        restore = { list -> list.mapNotNull { YearRelativeRule.parseToken(it) } }
    )

    fun extractInitialState(
        editingHabit: Habit?,
        defaultCarryOverEnabled: Boolean = false
    ): InitialScheduleState {
        val raw = editingHabit?.specificDays ?: ""
        val rawClean = HabitSchedulePackageCHelper.stripCarryOver(raw)
        val freq = when (editingHabit?.frequency) {
            "EVERYDAY", null -> "DAILY"
            "SPECIFIC_DAYS" -> "SPECIFIC"
            else -> editingHabit.frequency
        }

        val weekSpec = if (freq == "SPECIFIC" && !rawClean.startsWith("month:") && !rawClean.startsWith("year:")) {
            HabitSchedulePackageBHelper.parseWeekSpecificSpec(raw)
        } else null
        val weekInterval = weekSpec?.intervalWeeks ?: 1
        val weekDays = weekSpec?.days ?: emptySet()

        val periodicSpec = if (freq in listOf("TIMES_WEEKLY", "TIMES_MONTHLY", "TIMES_YEARLY")) {
            HabitSchedulePackageBHelper.parsePeriodicSpec(raw)
        } else null
        val customSpec = if (freq == HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM) {
            HabitSchedulePackageCHelper.parseCustomPeriodicSpec(raw)
        } else {
            CustomPeriodicSpec(targetCount = 5, periodAmount = 14, periodUnit = IntervalUnit.DAY, isCalendar = false)
        }
        val periodMultiplier = periodicSpec?.periodMultiplier ?: 1
        val periodicNum = periodicSpec?.targetCount

        val timesWeekly = if (freq == "TIMES_WEEKLY") (periodicNum ?: 3) else 3
        val targetDaysPerMonth = if (freq == "TIMES_MONTHLY") (periodicNum ?: 15) else 15
        val targetDaysPerYear = if (freq == "TIMES_YEARLY") (periodicNum ?: 50) else 50
        val periodicMode = if (freq in listOf("TIMES_WEEKLY", "TIMES_MONTHLY", "TIMES_YEARLY", HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM)) {
            when {
                rawClean.contains(":calendar") -> "CALENDAR"
                else -> "ROLLING"
            }
        } else "ROLLING"
        val periodType = when (freq) {
            "TIMES_MONTHLY" -> "MONTH"
            "TIMES_YEARLY" -> "YEAR"
            HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> "CUSTOM"
            else -> "WEEK"
        }

        val specificType = when {
            rawClean.startsWith("month:") -> "MONTH"
            rawClean.startsWith("year:") -> "YEAR"
            else -> "WEEK"
        }
        val monthSpec = if (rawClean.startsWith("month:")) {
            HabitSchedulePatternHelper.parseMonthSpecificSpec(raw)
        } else null
        val monthSubMode = if (monthSpec != null && monthSpec.isWeekdayModePreferred) "WEEKDAYS" else "CALENDAR"
        val monthInterval = monthSpec?.intervalMonths?.coerceIn(1, 24) ?: 1
        val selectedMonthDays = when {
            monthSpec != null && monthSpec.hasAnySelection -> monthSpec.calendarDays
            else -> setOf(1, 15)
        }
        val selectedMonthRules = when {
            monthSpec != null && monthSpec.hasAnySelection -> monthSpec.weekdayRules.map { it.toToken() }
            else -> emptyList()
        }

        val yearSpec = if (rawClean.startsWith("year:")) {
            HabitSchedulePackageBHelper.parseYearSpecificSpec(raw)
        } else null
        val yearSubMode = if (yearSpec != null && yearSpec.isRelativeOnly) "RELATIVE" else "FIXED"
        val selectedYearDays = yearSpec?.fixedDates?.toList() ?: emptyList()
        val selectedYearRelativeRules = yearSpec?.relativeRules?.map { it.toToken() } ?: emptyList()

        val intervalSpec = if (freq == "INTERVAL") {
            HabitSchedulePatternHelper.parseIntervalSpec(raw)
        } else {
            IntervalSpec.Every(amount = 2, unit = IntervalUnit.DAY, isFlexible = true)
        }
        val intervalSubMode = if (intervalSpec is IntervalSpec.ActiveRest) "CYCLE" else "EVERY"
        val everySpec = intervalSpec as? IntervalSpec.Every
        val intervalAmount = everySpec?.amount ?: 2
        val intervalUnitCode = everySpec?.unit?.code ?: IntervalUnit.DAY.code
        val isFlexible = everySpec?.isFlexible ?: true
        val cycleActiveDays = (intervalSpec as? IntervalSpec.ActiveRest)?.activeDays ?: 5
        val cycleRestDays = (intervalSpec as? IntervalSpec.ActiveRest)?.restDays ?: 2
        val carryOverEnabled = if (editingHabit != null) {
            HabitSchedulePackageCHelper.isCarryOverHabit(editingHabit)
        } else {
            defaultCarryOverEnabled
        }

        val intervalWeekSubDaysEnabled = everySpec != null && everySpec.unit == IntervalUnit.WEEK && everySpec.weekdays.isNotEmpty()
        val intervalWeekdays = everySpec?.weekdays?.takeIf { it.isNotEmpty() } ?: setOf(1)
        val intervalMonthSpec = everySpec?.monthSpec
        val intervalMonthSubDaysEnabled = everySpec != null && everySpec.unit == IntervalUnit.MONTH && intervalMonthSpec?.hasAnySelection == true
        val intervalMonthDays = when {
            intervalMonthSpec != null && intervalMonthSpec.hasAnySelection -> intervalMonthSpec.calendarDays
            else -> setOf(1)
        }
        val intervalMonthRuleTokens = intervalMonthSpec?.weekdayRules?.map { it.toToken() } ?: emptyList()
        val intervalMonthSubMode = if (intervalMonthSpec?.isWeekdayModePreferred == true) "WEEKDAYS" else "CALENDAR"

        return InitialScheduleState(
            frequency = freq,
            specificDaysSet = weekDays.ifEmpty { setOf(1, 2, 3, 4, 5) },
            weekInterval = weekInterval,
            timesWeekly = timesWeekly,
            targetDaysPerMonth = targetDaysPerMonth,
            targetDaysPerYear = targetDaysPerYear,
            periodMultiplier = periodMultiplier,
            periodicMode = periodicMode,
            periodType = periodType,
            specificType = specificType,
            monthSubMode = monthSubMode,
            monthInterval = monthInterval,
            selectedMonthDays = selectedMonthDays,
            selectedMonthWeekdayRuleTokens = selectedMonthRules,
            yearSubMode = yearSubMode,
            selectedYearDays = selectedYearDays,
            selectedYearRelativeRuleTokens = selectedYearRelativeRules,
            intervalSubMode = intervalSubMode,
            intervalAmount = intervalAmount,
            intervalUnitCode = intervalUnitCode,
            isFlexibleInterval = isFlexible,
            cycleActiveDays = cycleActiveDays,
            cycleRestDays = cycleRestDays,
            carryOverEnabled = carryOverEnabled,
            customPeriodTarget = customSpec.targetCount,
            customPeriodAmount = customSpec.periodAmount,
            customPeriodUnitCode = customSpec.periodUnit.code,
            intervalWeekSubDaysEnabled = intervalWeekSubDaysEnabled,
            intervalWeekdays = intervalWeekdays,
            intervalMonthSubDaysEnabled = intervalMonthSubDaysEnabled,
            intervalMonthDays = intervalMonthDays,
            intervalMonthWeekdayRuleTokens = intervalMonthRuleTokens,
            intervalMonthSubMode = intervalMonthSubMode
        )
    }
}
