package com.example.ui.screens.createhabit

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.data.*

private val intSetPackageCSaver = Saver<Set<Int>, ArrayList<Int>>(
    save = { ArrayList(it) },
    restore = { it.toSet() }
)

@Stable
class SchedulePackageCState(
    carryOverInitial: Boolean,
    monthIntervalInitial: Int,
    customTargetInitial: Int,
    customAmountInitial: Int,
    customUnitCodeInitial: String,
    intervalWeekSubDaysInitial: Boolean,
    intervalWeekdaysInitial: Set<Int>,
    intervalMonthSubDaysInitial: Boolean,
    intervalMonthDaysInitial: Set<Int>,
    intervalMonthRulesInitial: List<MonthWeekdayRule>,
    intervalMonthSubModeInitial: String
) {
    var carryOverEnabled by mutableStateOf(carryOverInitial)
    var monthInterval by mutableIntStateOf(monthIntervalInitial.coerceIn(1, 24))
    var customPeriodTarget by mutableIntStateOf(customTargetInitial.coerceAtLeast(1))
    var customPeriodAmount by mutableIntStateOf(customAmountInitial.coerceAtLeast(1))
    var customPeriodUnitCode by mutableStateOf(customUnitCodeInitial)

    val customPeriodUnit: IntervalUnit
        get() = IntervalUnit.fromCode(customPeriodUnitCode)

    var intervalWeekSubDaysEnabled by mutableStateOf(intervalWeekSubDaysInitial)
    var intervalWeekdays by mutableStateOf(intervalWeekdaysInitial)
    var intervalMonthSubDaysEnabled by mutableStateOf(intervalMonthSubDaysInitial)
    var intervalMonthDays by mutableStateOf(intervalMonthDaysInitial)
    var intervalMonthWeekdayRules by mutableStateOf(intervalMonthRulesInitial)
    var intervalMonthSubMode by mutableStateOf(intervalMonthSubModeInitial)

    fun updateCustomPeriodUnit(unit: IntervalUnit) {
        customPeriodUnitCode = unit.code
        customPeriodAmount = customPeriodAmount.coerceIn(1, unit.maxAmount)
        val maxTarget = HabitSchedulePackageCHelper.maxTargetDays(customPeriodAmount, unit)
        customPeriodTarget = customPeriodTarget.coerceIn(1, maxTarget)
    }

    fun updateCustomPeriodAmount(amount: Int) {
        val unit = customPeriodUnit
        customPeriodAmount = amount.coerceIn(1, unit.maxAmount)
        val maxTarget = HabitSchedulePackageCHelper.maxTargetDays(customPeriodAmount, unit)
        customPeriodTarget = customPeriodTarget.coerceIn(1, maxTarget)
    }

    fun updateCustomPeriodTarget(target: Int) {
        val maxTarget = HabitSchedulePackageCHelper.maxTargetDays(customPeriodAmount, customPeriodUnit)
        customPeriodTarget = target.coerceIn(1, maxTarget)
    }

    fun toggleIntervalWeekday(day: Int) {
        intervalWeekdays = if (day in intervalWeekdays) {
            if (intervalWeekdays.size > 1) intervalWeekdays - day else intervalWeekdays
        } else {
            intervalWeekdays + day
        }
    }

    fun toggleIntervalMonthDay(day: Int) {
        intervalMonthDays = if (day in intervalMonthDays) {
            if (intervalMonthDays.size + intervalMonthWeekdayRules.size > 1) {
                intervalMonthDays - day
            } else {
                intervalMonthDays
            }
        } else {
            intervalMonthDays + day
        }
    }

    fun toggleIntervalMonthWeekdayRule(rule: MonthWeekdayRule) {
        intervalMonthWeekdayRules = if (rule in intervalMonthWeekdayRules) {
            if (intervalMonthDays.size + intervalMonthWeekdayRules.size > 1) {
                intervalMonthWeekdayRules - rule
            } else {
                intervalMonthWeekdayRules
            }
        } else {
            intervalMonthWeekdayRules + rule
        }
    }

    fun toCustomSpec(periodicMode: String?): CustomPeriodicSpec {
        return CustomPeriodicSpec(
            targetCount = customPeriodTarget,
            periodAmount = customPeriodAmount,
            periodUnit = customPeriodUnit,
            isCalendar = periodicMode == "CALENDAR"
        )
    }

    fun buildIntervalSpec(
        intervalSubMode: String,
        intervalAmount: Int,
        intervalUnit: IntervalUnit,
        isFlexible: Boolean,
        cycleActiveDays: Int,
        cycleRestDays: Int
    ): IntervalSpec {
        if (intervalSubMode == "CYCLE") {
            return IntervalSpec.ActiveRest(activeDays = cycleActiveDays, restDays = cycleRestDays)
        }
        val weekdays = if (intervalUnit == IntervalUnit.WEEK && intervalWeekSubDaysEnabled) {
            intervalWeekdays.filter { it in 1..7 }.toSortedSet().ifEmpty { setOf(1) }
        } else {
            emptySet()
        }
        val monthSpec = if (intervalUnit == IntervalUnit.MONTH && intervalMonthSubDaysEnabled) {
            val days = intervalMonthDays
            val rules = intervalMonthWeekdayRules
            if (days.isNotEmpty() || rules.isNotEmpty()) {
                MonthSpecificSpec(calendarDays = days, weekdayRules = rules, intervalMonths = 1)
            } else {
                MonthSpecificSpec(calendarDays = setOf(1), intervalMonths = 1)
            }
        } else {
            null
        }
        return IntervalSpec.Every(
            amount = intervalAmount,
            unit = intervalUnit,
            isFlexible = isFlexible,
            weekdays = weekdays,
            monthSpec = monthSpec
        )
    }
}

@Composable
internal fun rememberSchedulePackageCState(
    editingHabitId: Int?,
    initSched: InitialScheduleState
): SchedulePackageCState {
    var carryOver by rememberSaveable(inputs = arrayOf(editingHabitId)) { mutableStateOf(initSched.carryOverEnabled) }
    var monthInterval by rememberSaveable(inputs = arrayOf(editingHabitId)) { mutableIntStateOf(initSched.monthInterval) }
    var customTarget by rememberSaveable(inputs = arrayOf(editingHabitId)) { mutableIntStateOf(initSched.customPeriodTarget) }
    var customAmount by rememberSaveable(inputs = arrayOf(editingHabitId)) { mutableIntStateOf(initSched.customPeriodAmount) }
    var customUnitCode by rememberSaveable(inputs = arrayOf(editingHabitId)) { mutableStateOf(initSched.customPeriodUnitCode) }
    var intervalWeekEnabled by rememberSaveable(inputs = arrayOf(editingHabitId)) { mutableStateOf(initSched.intervalWeekSubDaysEnabled) }
    var intervalWeekdays by rememberSaveable(inputs = arrayOf(editingHabitId), stateSaver = intSetPackageCSaver) {
        mutableStateOf(initSched.intervalWeekdays)
    }
    var intervalMonthEnabled by rememberSaveable(inputs = arrayOf(editingHabitId)) { mutableStateOf(initSched.intervalMonthSubDaysEnabled) }
    var intervalMonthDays by rememberSaveable(inputs = arrayOf(editingHabitId), stateSaver = intSetPackageCSaver) {
        mutableStateOf(initSched.intervalMonthDays)
    }
    var intervalMonthRules by rememberSaveable(
        inputs = arrayOf(editingHabitId),
        stateSaver = CreateHabitScheduleStateHelper.monthRuleListSaver
    ) {
        mutableStateOf(initSched.intervalMonthWeekdayRuleTokens.mapNotNull { MonthWeekdayRule.parseToken(it) })
    }
    var intervalMonthSubMode by rememberSaveable(inputs = arrayOf(editingHabitId)) {
        mutableStateOf(initSched.intervalMonthSubMode)
    }

    val stateHolder = remember(editingHabitId) {
        SchedulePackageCState(
            carryOverInitial = carryOver,
            monthIntervalInitial = monthInterval,
            customTargetInitial = customTarget,
            customAmountInitial = customAmount,
            customUnitCodeInitial = customUnitCode,
            intervalWeekSubDaysInitial = intervalWeekEnabled,
            intervalWeekdaysInitial = intervalWeekdays,
            intervalMonthSubDaysInitial = intervalMonthEnabled,
            intervalMonthDaysInitial = intervalMonthDays,
            intervalMonthRulesInitial = intervalMonthRules,
            intervalMonthSubModeInitial = intervalMonthSubMode
        )
    }

    LaunchedEffect(
        stateHolder.carryOverEnabled,
        stateHolder.monthInterval,
        stateHolder.customPeriodTarget,
        stateHolder.customPeriodAmount,
        stateHolder.customPeriodUnitCode,
        stateHolder.intervalWeekSubDaysEnabled,
        stateHolder.intervalWeekdays,
        stateHolder.intervalMonthSubDaysEnabled,
        stateHolder.intervalMonthDays,
        stateHolder.intervalMonthWeekdayRules,
        stateHolder.intervalMonthSubMode
    ) {
        carryOver = stateHolder.carryOverEnabled
        monthInterval = stateHolder.monthInterval
        customTarget = stateHolder.customPeriodTarget
        customAmount = stateHolder.customPeriodAmount
        customUnitCode = stateHolder.customPeriodUnitCode
        intervalWeekEnabled = stateHolder.intervalWeekSubDaysEnabled
        intervalWeekdays = stateHolder.intervalWeekdays
        intervalMonthEnabled = stateHolder.intervalMonthSubDaysEnabled
        intervalMonthDays = stateHolder.intervalMonthDays
        intervalMonthRules = stateHolder.intervalMonthWeekdayRules
        intervalMonthSubMode = stateHolder.intervalMonthSubMode
    }

    return stateHolder
}
