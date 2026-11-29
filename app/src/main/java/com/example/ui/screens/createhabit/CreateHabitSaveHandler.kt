package com.example.ui.screens.createhabit

import com.example.data.MilestoneReward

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
        val specDays = when (frequency) {
            "SPECIFIC" -> {
                when (specificType) {
                    "MONTH" -> "month:" + (if (selectedMonthDays.isEmpty()) "1" else selectedMonthDays.sorted().joinToString(","))
                    "YEAR" -> "year:" + (if (selectedYearDays.isEmpty()) "01-01" else selectedYearDays.sorted().joinToString(","))
                    else -> specificDaysSet.sorted().joinToString(",")
                }
            }
            "TIMES_WEEKLY" -> if (periodicMode == "CALENDAR") "$timesWeekly:calendar" else "$timesWeekly:rolling"
            "TIMES_MONTHLY" -> if (periodicMode == "CALENDAR") "$targetDaysPerMonth:calendar" else "$targetDaysPerMonth:rolling"
            "TIMES_YEARLY" -> if (periodicMode == "CALENDAR") "$targetDaysPerYear:calendar" else "$targetDaysPerYear:rolling"
            "INTERVAL" -> if (isFlexibleInterval == false) "$intervalDays:alternate" else "$intervalDays:flexible"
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

        onSave(
            name, isNegative, category, selectedIcon, selectedColor, type, finalUnit, finalTargetVal, finalClickIncrement, finalLongPressIncrement,
            frequency, startDateMillis, specDays, reminderEnabled, firstHour, firstMin, customRemindersStr, description, milestoneRewards,
            minViableValue, minViableTextStr, placeholderWhy, stackedOnHabitId,
            isFinishable, totalTargetVal, if (isFinishable) difficulty else "MEDIUM",
            folderId, challengeMode, challengeSuccessRate, isAggregateSum
        )
    }
}
