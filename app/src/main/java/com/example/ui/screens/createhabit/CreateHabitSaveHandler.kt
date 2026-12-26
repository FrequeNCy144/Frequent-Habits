package com.example.ui.screens.createhabit

import com.example.data.HabitSchedulePatternHelper
import com.example.data.IntervalSpec
import com.example.data.IntervalUnit
import com.example.data.MilestoneReward
import com.example.data.MonthWeekdayRule

object CreateHabitSaveHandler {
    fun buildSaveParamsAndSave(
        name: String,
        targetValueStr: String,
        clickIncrementStr: String,
        longPressIncrementStr: String,
        frequency: String,
        specificDaysSet: Set<Int>,
        timesWeekly: Int,
        targetDaysPerMonth: Int,
        targetDaysPerYear: Int = 50,
        intervalDays: Int,
        isFlexibleInterval: Boolean? = true,
        periodicMode: String? = null,
        specificType: String = "WEEK",
        selectedMonthDays: Set<Int> = emptySet(),
        selectedYearDays: Set<String> = emptySet(),
        monthSubMode: String = "CALENDAR",
        selectedMonthWeekdayRules: List<MonthWeekdayRule> = emptyList(),
        intervalSubMode: String = "EVERY",
        intervalUnit: IntervalUnit = IntervalUnit.DAY,
        cycleActiveDays: Int = 5,
        cycleRestDays: Int = 2,
        weekInterval: Int = 1,
        periodMultiplier: Int = 1,
        yearSubMode: String = "FIXED",
        selectedYearRelativeRules: List<com.example.data.YearRelativeRule> = emptyList(),
        remindersList: List<String>,
        type: String,
        minimalViableValueStr: String,
        minimalViableText: String,
        isFinishable: Boolean,
        totalTargetValueStr: String,
        unit: String,
        isNegative: Boolean,
        category: String,
        selectedIcon: String,
        selectedColor: String,
        startDateMillis: Long,
        reminderEnabled: Boolean,
        description: String,
        milestoneRewards: List<MilestoneReward>,
        placeholderWhy: String,
        stackedOnHabitId: Int?,
        difficulty: String,
        folderId: Int?,
        challengeMode: String,
        challengeSuccessRate: Int,
        isAggregateSum: Boolean,
        packageCState: SchedulePackageCState? = null,
        onSave: (
            name: String,
            isNegative: Boolean,
            category: String,
            icon: String,
            color: String,
            type: String,
            unit: String,
            targetValue: Float,
            clickIncrement: Float,
            longPressIncrement: Float?,
            frequency: String,
            startDateMillis: Long,
            specificDays: String,
            reminderEnabled: Boolean,
            reminderHour: Int,
            reminderMinute: Int,
            customReminders: String,
            description: String,
            milestoneRewards: List<MilestoneReward>,
            minimalViableValue: Float?,
            minimalViableText: String,
            placeholderWhy: String,
            stackedOnHabitId: Int?,
            isFinishable: Boolean,
            totalTargetValue: Float?,
            difficulty: String,
            folderId: Int?,
            challengeMode: String,
            challengeSuccessRate: Int,
            isAggregateSum: Boolean
        ) -> Unit
    ) {
        val targetVal = targetValueStr.replace(',', '.').toFloatOrNull()?.coerceAtLeast(0.01f) ?: 1f
        val clickIncrementVal = clickIncrementStr.replace(',', '.').toFloatOrNull()?.coerceAtLeast(0.01f) ?: 1f
        val longPressIncrementVal = longPressIncrementStr.replace(',', '.').toFloatOrNull()?.takeIf { it > 0f }
        val carryEnabled = packageCState?.carryOverEnabled == true
        val specDays = when (frequency) {
            "SPECIFIC" -> {
                val baseSpec = when (specificType) {
                    "MONTH" -> {
                        val safeDays = if (selectedMonthDays.isEmpty() && selectedMonthWeekdayRules.isEmpty()) {
                            setOf(1)
                        } else {
                            selectedMonthDays
                        }
                        HabitSchedulePatternHelper.serializeMonthSpecificSpec(
                            calendarDays = safeDays,
                            weekdayRules = selectedMonthWeekdayRules,
                            intervalMonths = packageCState?.monthInterval ?: 1
                        )
                    }
                    "YEAR" -> {
                        val anchorDate = try {
                            java.time.Instant.ofEpochMilli(startDateMillis.coerceAtLeast(946684800000L))
                                .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                        } catch (_: Exception) { com.example.data.EffectiveDateHelper.today() }
                        if (yearSubMode == "RELATIVE") {
                            val safeRules = if (selectedYearRelativeRules.isEmpty()) {
                                val occIdx = ((anchorDate.dayOfMonth - 1) / 7) + 1
                                val ord = com.example.data.MonthOrdinal.entries.firstOrNull { it.nthValue == occIdx } ?: com.example.data.MonthOrdinal.FIRST
                                listOf(com.example.data.YearRelativeRule(anchorDate.monthValue, ord, anchorDate.dayOfWeek.value))
                            } else selectedYearRelativeRules
                            com.example.data.HabitSchedulePackageBHelper.serializeYearSpecificSpec(emptySet(), safeRules)
                        } else {
                            val safeFixed = if (selectedYearDays.isEmpty()) {
                                setOf(String.format(java.util.Locale.US, "%02d-%02d", anchorDate.monthValue, anchorDate.dayOfMonth))
                            } else selectedYearDays
                            com.example.data.HabitSchedulePackageBHelper.serializeYearSpecificSpec(safeFixed, emptyList())
                        }
                    }
                    else -> {
                        val validDays = specificDaysSet.filter { it in 1..7 }.sorted().toSet()
                        com.example.data.HabitSchedulePackageBHelper.serializeWeekSpecificSpec(
                            com.example.data.WeekSpecificSpec(intervalWeeks = weekInterval, days = validDays)
                        )
                    }
                }
                com.example.data.HabitSchedulePackageCHelper.withCarryOver(baseSpec, carryEnabled)
            }
            "TIMES_WEEKLY" -> com.example.data.HabitSchedulePackageBHelper.serializePeriodicSpec(timesWeekly, periodMultiplier, periodicMode == "CALENDAR")
            "TIMES_MONTHLY" -> com.example.data.HabitSchedulePackageBHelper.serializePeriodicSpec(targetDaysPerMonth, periodMultiplier, periodicMode == "CALENDAR")
            "TIMES_YEARLY" -> com.example.data.HabitSchedulePackageBHelper.serializePeriodicSpec(targetDaysPerYear, periodMultiplier, periodicMode == "CALENDAR")
            com.example.data.HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> {
                val customSpec = packageCState?.toCustomSpec(periodicMode) ?: com.example.data.CustomPeriodicSpec()
                com.example.data.HabitSchedulePackageCHelper.serializeCustomPeriodicSpec(customSpec)
            }
            "INTERVAL" -> {
                val intervalSpec = packageCState?.buildIntervalSpec(
                    intervalSubMode = intervalSubMode,
                    intervalAmount = intervalDays,
                    intervalUnit = intervalUnit,
                    isFlexible = isFlexibleInterval != false,
                    cycleActiveDays = cycleActiveDays,
                    cycleRestDays = cycleRestDays
                ) ?: if (intervalSubMode == "CYCLE") {
                    IntervalSpec.ActiveRest(activeDays = cycleActiveDays, restDays = cycleRestDays)
                } else {
                    IntervalSpec.Every(
                        amount = intervalDays,
                        unit = intervalUnit,
                        isFlexible = isFlexibleInterval != false
                    )
                }
                val baseSpec = HabitSchedulePatternHelper.serializeIntervalSpec(intervalSpec)
                val allowCarryOver = intervalSpec is IntervalSpec.ActiveRest ||
                    (intervalSpec is IntervalSpec.Every && !intervalSpec.isFlexible)
                com.example.data.HabitSchedulePackageCHelper.withCarryOver(baseSpec, allowCarryOver && carryEnabled)
            }
            else -> ""
        }

        val firstReminder = remindersList.firstOrNull() ?: "18:00"
        val firstParts = firstReminder.split(":")
        val firstHour = firstParts.getOrNull(0)?.toIntOrNull() ?: 18
        val firstMin = firstParts.getOrNull(1)?.toIntOrNull() ?: 0

        val restReminders = if (remindersList.size > 1) remindersList.drop(1) else emptyList()
        val customRemindersStr = restReminders.joinToString(",")

        val minViableValue = if (type == "NUMBER") minimalViableValueStr.replace(',', '.').toFloatOrNull() else null
        val minViableTextStr = if (type == "BINARY") minimalViableText else ""
        val totalTargetVal = if (isFinishable) {
            val parsed = totalTargetValueStr.replace(',', '.').toFloatOrNull()
            if (parsed != null && parsed > 0f) parsed else 30f
        } else null

        val finalUnit = if (type == "NUMBER") unit else ""
        val finalTargetVal = if (type == "NUMBER") targetVal else 1f
        val finalClickIncrement = if (type == "NUMBER") clickIncrementVal else 1f
        val finalLongPressIncrement = if (type == "NUMBER") longPressIncrementVal else null

        val effectiveAggregateSum = type == "NUMBER" && isAggregateSum && (
            frequency == "TIMES_WEEKLY" ||
                frequency == "TIMES_MONTHLY" ||
                frequency == "TIMES_YEARLY" ||
                frequency == com.example.data.HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM
            )

        onSave(
            name, isNegative, category, selectedIcon, selectedColor, type, finalUnit, finalTargetVal, finalClickIncrement, finalLongPressIncrement,
            frequency, startDateMillis, specDays, reminderEnabled, firstHour, firstMin, customRemindersStr, description, milestoneRewards,
            minViableValue, minViableTextStr, placeholderWhy, stackedOnHabitId,
            isFinishable, totalTargetVal, if (isFinishable) difficulty else "MEDIUM",
            folderId, challengeMode, challengeSuccessRate.coerceIn(50, 100), effectiveAggregateSum
        )
    }
}
