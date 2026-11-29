package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.theme.*
import com.frequent.habits.R

@Composable
fun CreateHabitStepSchedule(
    language: String,
    activeColor: Color,
    isNegative: Boolean,
    isEditMode: Boolean,
    hasTypeChanged: Boolean,
    // Measurement
    type: String,
    onTypeChange: (String) -> Unit,
    targetValueStr: String,
    onTargetValueChange: (String) -> Unit,
    clickIncrementStr: String,
    onClickIncrementChange: (String) -> Unit,
    longPressIncrementStr: String,
    onLongPressIncrementChange: (String) -> Unit,
    unit: String,
    onUnitChange: (String) -> Unit,
    // Frequency
    frequency: String,
    onFrequencyChange: (String) -> Unit,
    periodType: String,
    onPeriodTypeChange: (String) -> Unit,
    timesWeekly: Int,
    onTimesWeeklyChange: (Int) -> Unit,
    targetDaysPerMonth: Int,
    onTargetDaysPerMonthChange: (Int) -> Unit,
    targetDaysPerYear: Int,
    onTargetDaysPerYearChange: (Int) -> Unit,
    periodicMode: String?,
    onPeriodicModeChange: (String) -> Unit,
    isAggregateSum: Boolean,
    onIsAggregateSumChange: (Boolean) -> Unit,
    specificType: String,
    onSpecificTypeChange: (String) -> Unit,
    specificDaysSet: Set<Int>,
    onToggleWeekday: (Int) -> Unit,
    selectedMonthDays: Set<Int>,
    onToggleMonthDay: (Int) -> Unit,
    selectedYearDays: Set<String>,
    onAddYearDay: (String) -> Unit,
    onRemoveYearDay: (String) -> Unit,
    intervalDays: Int,
    onIntervalDaysChange: (Int) -> Unit,
    isFlexibleInterval: Boolean?,
    onIsFlexibleIntervalChange: (Boolean) -> Unit,
    startDateMillis: Long,
    startDateStr: String,
    onStartDateClick: () -> Unit,
    onShowInfoDialog: (String, String) -> Unit
) {
    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else activeColor
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder

    HabitBasicsConfigCard(
        language = language,
        activeColor = activeColor,
        isNegative = isNegative,
        isEditMode = isEditMode,
        hasTypeChanged = hasTypeChanged,
        type = type,
        onTypeChange = onTypeChange,
        targetValueStr = targetValueStr,
        onTargetValueChange = onTargetValueChange,
        clickIncrementStr = clickIncrementStr,
        onClickIncrementChange = onClickIncrementChange,
        longPressIncrementStr = longPressIncrementStr,
        onLongPressIncrementChange = onLongPressIncrementChange,
        unit = unit,
        onUnitChange = onUnitChange,
        frequency = frequency,
        onFrequencyChange = onFrequencyChange,
        periodType = periodType,
        onPeriodTypeChange = onPeriodTypeChange,
        timesWeekly = timesWeekly,
        onTimesWeeklyChange = onTimesWeeklyChange,
        targetDaysPerMonth = targetDaysPerMonth,
        onTargetDaysPerMonthChange = onTargetDaysPerMonthChange,
        targetDaysPerYear = targetDaysPerYear,
        onTargetDaysPerYearChange = onTargetDaysPerYearChange,
        periodicMode = periodicMode,
        onPeriodicModeChange = onPeriodicModeChange,
        isAggregateSum = isAggregateSum,
        onIsAggregateSumChange = onIsAggregateSumChange,
        specificType = specificType,
        onSpecificTypeChange = onSpecificTypeChange,
        specificDaysSet = specificDaysSet,
        onToggleWeekday = onToggleWeekday,
        selectedMonthDays = selectedMonthDays,
        onToggleMonthDay = onToggleMonthDay,
        selectedYearDays = selectedYearDays,
        onAddYearDay = onAddYearDay,
        onRemoveYearDay = onRemoveYearDay,
        intervalDays = intervalDays,
        onIntervalDaysChange = onIntervalDaysChange,
        isFlexibleInterval = isFlexibleInterval,
        onIsFlexibleIntervalChange = onIsFlexibleIntervalChange,
        startDateMillis = startDateMillis,
        onShowInfoDialog = onShowInfoDialog
    )

    // Directly accessible Start Date Card on Step 2
    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(if (isEInk) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            onClick = onStartDateClick,
            shape = RoundedCornerShape(18.dp),
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("step2_start_date_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_calendar),
                        contentDescription = null,
                        tint = effectiveAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = tr(language, "Startdatum", "დაწყების თარიღი", "开始日期", "Start Date", "Date de début"),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = startDateStr,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = tr(language, "Ändern", "შეცვლა", "更改", "Change", "Modifier"),
                    style = MaterialTheme.typography.labelLarge,
                    color = effectiveAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
