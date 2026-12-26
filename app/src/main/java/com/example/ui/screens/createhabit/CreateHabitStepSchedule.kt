package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IntervalUnit
import com.example.data.MonthWeekdayRule
import com.example.tr
import com.example.ui.components.AppSegmentedButtonWithIcons
import com.example.ui.components.InfoIconButton
import com.example.ui.theme.*
import com.frequent.habits.R

@Composable
fun CreateHabitStepSchedule(
    language: String,
    activeColor: Color,
    isNegative: Boolean,
    onNegativeChange: (Boolean) -> Unit,
    isEditMode: Boolean,
    hasDirectionChanged: Boolean,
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
    onShowInfoDialog: (String, String) -> Unit,
    monthSubMode: String = "CALENDAR",
    onMonthSubModeChange: (String) -> Unit = {},
    selectedMonthWeekdayRules: List<MonthWeekdayRule> = emptyList(),
    onToggleMonthWeekdayRule: (MonthWeekdayRule) -> Unit = {},
    intervalSubMode: String = "EVERY",
    onIntervalSubModeChange: (String) -> Unit = {},
    intervalUnit: IntervalUnit = IntervalUnit.DAY,
    onIntervalUnitChange: (IntervalUnit) -> Unit = {},
    cycleActiveDays: Int = 5,
    onCycleActiveDaysChange: (Int) -> Unit = {},
    cycleRestDays: Int = 2,
    onCycleRestDaysChange: (Int) -> Unit = {},
    weekInterval: Int = 1,
    onWeekIntervalChange: (Int) -> Unit = {},
    periodMultiplier: Int = 1,
    onPeriodMultiplierChange: (Int) -> Unit = {},
    yearSubMode: String = "FIXED",
    onYearSubModeChange: (String) -> Unit = {},
    selectedYearRelativeRules: List<com.example.data.YearRelativeRule> = emptyList(),
    onAddYearRelativeRule: (com.example.data.YearRelativeRule) -> Unit = {},
    onRemoveYearRelativeRule: (com.example.data.YearRelativeRule) -> Unit = {},
    packageCState: SchedulePackageCState? = null
) {
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val effectiveAccent = activeColor
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (isEInk) lerp(effectiveAccent, Color.Black, 0.35f) else lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)

    // Direction (Build vs Quit) placed cleanly at the top of Step 2
    HabitDirectionCard(
        language = language,
        activeColor = activeColor,
        isNegative = isNegative,
        onNegativeChange = onNegativeChange,
        isEditMode = isEditMode,
        hasDirectionChanged = hasDirectionChanged,
        onShowInfoDialog = onShowInfoDialog
    )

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
        onShowInfoDialog = onShowInfoDialog,
        monthSubMode = monthSubMode,
        onMonthSubModeChange = onMonthSubModeChange,
        selectedMonthWeekdayRules = selectedMonthWeekdayRules,
        onToggleMonthWeekdayRule = onToggleMonthWeekdayRule,
        intervalSubMode = intervalSubMode,
        onIntervalSubModeChange = onIntervalSubModeChange,
        intervalUnit = intervalUnit,
        onIntervalUnitChange = onIntervalUnitChange,
        cycleActiveDays = cycleActiveDays,
        onCycleActiveDaysChange = onCycleActiveDaysChange,
        cycleRestDays = cycleRestDays,
        onCycleRestDaysChange = onCycleRestDaysChange,
        weekInterval = weekInterval,
        onWeekIntervalChange = onWeekIntervalChange,
        periodMultiplier = periodMultiplier,
        onPeriodMultiplierChange = onPeriodMultiplierChange,
        yearSubMode = yearSubMode,
        onYearSubModeChange = onYearSubModeChange,
        selectedYearRelativeRules = selectedYearRelativeRules,
        onAddYearRelativeRule = onAddYearRelativeRule,
        onRemoveYearRelativeRule = onRemoveYearRelativeRule,
        packageCState = packageCState
    )

    // Directly accessible Start Date Card on Step 2
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape
            )
            .clickable(onClick = onStartDateClick)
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
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(effectiveAccent.copy(alpha = 0.16f), CircleShape)
                        .border(
                            1.dp,
                            effectiveAccent.copy(alpha = if (isEInk) 0.70f else 0.30f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_calendar),
                        contentDescription = null,
                        tint = palette.accentLuminous,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = tr(language, "Startdatum", "დაწყების თარიღი", "开始日期", "Start Date", "Date de début"),
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.mutedMeta,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = startDateStr,
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Box(
                modifier = Modifier
                    .background(effectiveAccent, FrequencyShapes.ChipShape)
                    .border(
                        width = if (isEInk) 1.5.dp else 1.dp,
                        color = selectedRim,
                        shape = FrequencyShapes.ChipShape
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = tr(language, "Ändern", "შეცვლა", "更改", "Change", "Modifier"),
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 12.sp,
                    color = onAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun HabitDirectionCard(
    language: String,
    activeColor: Color,
    isNegative: Boolean,
    onNegativeChange: (Boolean) -> Unit,
    isEditMode: Boolean,
    hasDirectionChanged: Boolean,
    onShowInfoDialog: (String, String) -> Unit
) {
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val effectiveAccent = activeColor

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape
            )
            .testTag("habit_direction_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(
                                effectiveAccent.copy(alpha = 0.16f),
                                CircleShape
                            )
                            .border(
                                1.dp,
                                effectiveAccent.copy(alpha = if (isEInk) 0.70f else 0.30f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (isNegative) R.drawable.ic_arrow_downward else R.drawable.ic_arrow_upward
                            ),
                            contentDescription = null,
                            tint = palette.accentLuminous,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = tr(language, "Richtung", "მიმართულება", "习惯方向", "Direction", "Direction"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    InfoIconButton(
                        title = tr(language, "Gewohnheits-Richtung", "მიზნის მიმართულება", "目标方向", "Habit Direction", "Direction de l'habitude"),
                        explanation = tr(
                            language,
                            "• Aufbauen: Positive Gewohnheiten entwickeln (z. B. Lesen, Sport, Wasser trinken).\n\n• Abgewöhnen: Laster reduzieren oder stoppen (z. B. Rauchen, Zucker, Social Media).",
                            "• აშენება: დადებითი ჩვევების განვითარება.\n\n• თავის დანებება: არასასურველი ჩვევების შემცირება ან შეწყვეტა.",
                            "• 养成：培养积极的好习惯。\n\n• 戒除：减少或戒掉坏习惯。",
                            "• Build: Develop positive habits (e.g. reading, exercise, water).\n\n• Quit: Reduce or break unwanted habits (e.g. smoking, sugar).",
                            "• Construire : développer de bonnes habitudes.\n\n• Arrêter : réduire ou cesser une mauvaise habitude."
                        ),
                        onClick = onShowInfoDialog,
                        accentColor = effectiveAccent
                    )
                }

                if (isEditMode && hasDirectionChanged) {
                    val warnColor = if (isEInk) Color(0xFFD97706) else Color(0xFFFF9800)
                    Surface(
                        color = warnColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, warnColor.copy(alpha = if (isEInk) 0.75f else 0.35f)),
                        shape = FrequencyShapes.ChipShape
                    ) {
                        Text(
                            text = tr(language, "Statistik neu berechnet", "სტატისტიკა განახლდება", "将重算统计", "Recalculates stats", "Recalcul des stats"),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = warnColor,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            AppSegmentedButtonWithIcons(
                options = listOf(
                    tr(language, "Aufbauen", "აშენება", "养成", "Build", "Construire") to R.drawable.ic_arrow_upward,
                    tr(language, "Abgewöhnen", "თავის დანებება", "戒除", "Quit", "Arrêter") to R.drawable.ic_arrow_downward
                ),
                selectedIndex = if (isNegative) 1 else 0,
                onOptionSelected = { index -> onNegativeChange(index == 1) },
                accentColor = effectiveAccent,
                testTagPrefix = "goal_segment"
            )
        }
    }
}
