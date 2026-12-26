package com.example.ui.screens.createhabit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.IntervalUnit
import com.example.data.MonthWeekdayRule
import com.example.tr
import com.example.ui.components.AppSegmentedButton
import com.example.ui.components.InfoIconButton
import com.example.ui.theme.*

@Composable
internal fun HabitBasicsFrequencySection(
    language: String,
    activeColor: Color,
    effectiveAccent: Color,
    borderColor: Color,
    isEInk: Boolean,
    isNegative: Boolean,
    type: String,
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

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = palette.accentLuminous,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = tr(
                        language,
                        "Wie oft?",
                        "რამდენად ხშირად?",
                        "执行频率",
                        "How often?",
                        "À quelle fréquence ?"
                    ),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            InfoIconButton(
                title = tr(language, "Häufigkeit & Rhythmus", "სიხშირე და რიტმი", "频率与节奏", "Frequency & Rhythm", "Fréquence et rythme"),
                explanation = tr(
                    language,
                    "• Täglich: Jeden Tag aktiv bleiben.\n• Tage: Wochentage (Mo–So), Kalendertage/Wochentage im Monat (z. B. 1. Mo) oder Jahrestage.\n• X-mal: Flexibles Ziel pro Woche, Monat oder Jahr.\n• Intervall: Alle X Tage/Wochen/Monate/Jahre oder Aktiv/Pause-Zyklus.",
                    "• ყოველდღე: ყოველდღიური შესრულება.\n• დღეები: არჩეული კვირის, თვის (მაგ. 1-ლი ორშ) ან წლის დღეები.\n• X-ჯერ: მიზანი კვირაში, თვეში ან წელიწადში.\n• ინტერვალი: ყოველ X დღე/კვირა/თვე/წელიწადში ან აქტიური/პაუზა ციკლი.",
                    "• 每天：每日打卡。\n• 指定日期：每周固定日、每月具体日或第几个星期几，或年度日期。\n• X次：按周/月/年的灵活次数目标。\n• 间隔：每 X 天/周/月/年，或连续/休息循环。",
                    "• Daily: Active every single day.\n• Days: Selected weekdays, month calendar/weekdays (e.g. 1st Mon), or year dates.\n• X times: Flexible target per week, month, or year.\n• Interval: Every X days/weeks/months/years or Active/Rest cycle.",
                    "• Quotidien : chaque jour.\n• Jours : jours de semaine, dates/jours relatifs du mois (ex. 1er lun.) ou de l'année.\n• X fois : objectif flexible par semaine, mois ou an.\n• Intervalle : tous les X j/sem/mois/ans ou cycle Actif/Repos."
                ),
                onClick = onShowInfoDialog,
                accentColor = effectiveAccent
            )
        }

        // Unified 4-Mode Frequency Segmented Control
        val isDaily = frequency == "DAILY"
        val isSpecific = frequency == "SPECIFIC"
        val isPeriodic = frequency in listOf(
            "TIMES_WEEKLY",
            "TIMES_MONTHLY",
            "TIMES_YEARLY",
            com.example.data.HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM
        )
        val isInterval = frequency == "INTERVAL"

        AppSegmentedButton(
            options = listOf(
                tr(language, "Täglich", "ყოველდღე", "每天", "Daily", "Quotidien"),
                tr(language, "Tage", "დღეები", "指定日期", "Days", "Jours"),
                tr(language, "X-mal", "X-ჯერ", "X次", "X times", "X fois"),
                tr(language, "Intervall", "ინტერვალი", "间隔", "Interval", "Intervalle")
            ),
            selectedIndex = when {
                isSpecific -> 1
                isPeriodic -> 2
                isInterval -> 3
                else -> 0
            },
            onOptionSelected = { idx ->
                when (idx) {
                    0 -> onFrequencyChange("DAILY")
                    1 -> onFrequencyChange("SPECIFIC")
                    2 -> {
                        val freq = when (periodType) {
                            "MONTH" -> "TIMES_MONTHLY"
                            "YEAR" -> "TIMES_YEARLY"
                            "CUSTOM" -> com.example.data.HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM
                            else -> "TIMES_WEEKLY"
                        }
                        onFrequencyChange(freq)
                    }
                    3 -> onFrequencyChange("INTERVAL")
                }
            },
            accentColor = effectiveAccent,
            testTagPrefix = "freq_mode"
        )

        // Unified Specific Days controls (Week | Month | Year always accessible without dropdown)
        AnimatedVisibility(visible = isSpecific) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AppSegmentedButton(
                    options = listOf(
                        tr(language, "Woche", "კვირა", "周", "Week", "Semaine"),
                        tr(language, "Monat", "თვე", "月", "Month", "Mois"),
                        tr(language, "Jahr", "წელი", "年", "Year", "Année")
                    ),
                    selectedIndex = when (specificType) {
                        "MONTH" -> 1
                        "YEAR" -> 2
                        else -> 0
                    },
                    onOptionSelected = { idx ->
                        val chosen = when (idx) {
                            1 -> "MONTH"
                            2 -> "YEAR"
                            else -> "WEEK"
                        }
                        onSpecificTypeChange(chosen)
                    },
                    accentColor = effectiveAccent,
                    testTagPrefix = "specific_period"
                )

                HabitSpecificDaysConfigSection(
                    language = language,
                    specificType = specificType,
                    onSpecificTypeChange = onSpecificTypeChange,
                    selectedWeekdays = specificDaysSet,
                    onToggleWeekday = onToggleWeekday,
                    selectedMonthDays = selectedMonthDays,
                    onToggleMonthDay = onToggleMonthDay,
                    selectedYearDays = selectedYearDays,
                    onAddYearDay = onAddYearDay,
                    onRemoveYearDay = onRemoveYearDay,
                    activeColor = effectiveAccent,
                    showPeriodSwitcher = false,
                    monthSubMode = monthSubMode,
                    onMonthSubModeChange = onMonthSubModeChange,
                    selectedMonthWeekdayRules = selectedMonthWeekdayRules,
                    onToggleMonthWeekdayRule = onToggleMonthWeekdayRule,
                    weekInterval = weekInterval,
                    onWeekIntervalChange = onWeekIntervalChange,
                    yearSubMode = yearSubMode,
                    onYearSubModeChange = onYearSubModeChange,
                    selectedYearRelativeRules = selectedYearRelativeRules,
                    onAddYearRelativeRule = onAddYearRelativeRule,
                    onRemoveYearRelativeRule = onRemoveYearRelativeRule,
                    monthInterval = packageCState?.monthInterval ?: 1,
                    onMonthIntervalChange = { packageCState?.monthInterval = it.coerceIn(1, 24) },
                    carryOverEnabled = packageCState?.carryOverEnabled ?: false,
                    onCarryOverEnabledChange = { packageCState?.carryOverEnabled = it },
                    onShowInfoDialog = onShowInfoDialog
                )
            }
        }

        // Unified Periodic controls (Week | Month | Year | Custom + Target + Calculation Rhythm)
        AnimatedVisibility(visible = isPeriodic) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AppSegmentedButton(
                    options = listOf(
                        tr(language, "Woche", "კვირა", "周", "Week", "Semaine"),
                        tr(language, "Monat", "თვე", "月", "Month", "Mois"),
                        tr(language, "Jahr", "წელი", "年", "Year", "Année"),
                        com.example.data.HabitSchedulePackageCHelper.formatCustomTimesTitle(language)
                    ),
                    selectedIndex = when (periodType) {
                        "MONTH" -> 1
                        "YEAR" -> 2
                        "CUSTOM" -> 3
                        else -> 0
                    },
                    onOptionSelected = { idx ->
                        val chosen = when (idx) {
                            1 -> "MONTH"
                            2 -> "YEAR"
                            3 -> "CUSTOM"
                            else -> "WEEK"
                        }
                        onPeriodTypeChange(chosen)
                        onFrequencyChange(
                            when (chosen) {
                                "MONTH" -> "TIMES_MONTHLY"
                                "YEAR" -> "TIMES_YEARLY"
                                "CUSTOM" -> com.example.data.HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM
                                else -> "TIMES_WEEKLY"
                            }
                        )
                    },
                    accentColor = effectiveAccent,
                    testTagPrefix = "periodic_period"
                )

                HabitPeriodicTargetCard(
                    language = language,
                    periodType = periodType,
                    targetDaysPerWeek = timesWeekly,
                    onTargetDaysPerWeekChange = onTimesWeeklyChange,
                    targetDaysPerMonth = targetDaysPerMonth,
                    onTargetDaysPerMonthChange = onTargetDaysPerMonthChange,
                    targetDaysPerYear = targetDaysPerYear,
                    onTargetDaysPerYearChange = onTargetDaysPerYearChange,
                    periodicMode = periodicMode,
                    isNegative = isNegative,
                    activeColor = effectiveAccent,
                    periodMultiplier = periodMultiplier,
                    onPeriodMultiplierChange = onPeriodMultiplierChange,
                    packageCState = packageCState
                )

                HabitPeriodicConfigSection(
                    language = language,
                    periodType = periodType,
                    periodicMode = periodicMode,
                    onPeriodicModeChange = onPeriodicModeChange,
                    startDateMillis = startDateMillis,
                    isNumeric = type == "NUMBER",
                    isAggregateSum = isAggregateSum,
                    onIsAggregateSumChange = onIsAggregateSumChange,
                    activeColor = effectiveAccent,
                    onShowInfoDialog = onShowInfoDialog,
                    periodMultiplier = periodMultiplier,
                    packageCState = packageCState
                )
            }
        }

        // Unified Interval controls (Every X + Unit or Active/Rest Cycle)
        AnimatedVisibility(visible = isInterval) {
            HabitIntervalConfigSection(
                language = language,
                intervalDays = intervalDays,
                onIntervalDaysChange = onIntervalDaysChange,
                isFlexibleInterval = isFlexibleInterval,
                onIsFlexibleIntervalChange = onIsFlexibleIntervalChange,
                activeColor = effectiveAccent,
                isNegative = isNegative,
                onShowInfoDialog = onShowInfoDialog,
                intervalSubMode = intervalSubMode,
                onIntervalSubModeChange = onIntervalSubModeChange,
                intervalUnit = intervalUnit,
                onIntervalUnitChange = onIntervalUnitChange,
                cycleActiveDays = cycleActiveDays,
                onCycleActiveDaysChange = onCycleActiveDaysChange,
                cycleRestDays = cycleRestDays,
                onCycleRestDaysChange = onCycleRestDaysChange,
                packageCState = packageCState
            )
        }
    }
}
