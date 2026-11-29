package com.example.ui.screens.createhabit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.components.AppSegmentedButton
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
    onShowInfoDialog: (String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = effectiveAccent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = tr(
                        language,
                        "Wie oft?",
                        "რამდენად ხშირად?",
                        "执行频率",
                        "How often?",
                        "À quelle fréquence ?"
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(
                onClick = {
                    onShowInfoDialog(
                        tr(language, "Häufigkeit & Rhythmus", "სიხშირე და რიტმი", "频率与节奏", "Frequency & Rhythm", "Fréquence et rythme"),
                        tr(
                            language,
                            "• Täglich: Jeden Tag aktiv bleiben.\n• Tage: Bestimmte Wochentage (Mo–So), Monatstage oder Jahrestage.\n• X-mal: Flexibles Ziel pro Woche, Monat oder Jahr.\n• Intervall: Alle N Tage wiederholen.",
                            "• ყოველდღე: ყოველდღიური შესრულება.\n• დღეები: არჩეული კვირის, თვის ან წლის დღეები.\n• X-ჯერ: მიზანი კვირაში, თვეში ან წელიწადში.\n• ინტერვალი: ყოველ N დღეში.",
                            "• 每天：每日打卡。\n• 指定日期：选择固定星期几、每月日期或年度日期。\n• X次：按周/月/年的灵活次数目标。\n• 间隔：每 N 天循环一次。",
                            "• Daily: Active every single day.\n• Days: Selected weekdays, days of month, or yearly dates.\n• X times: Flexible target per week, month, or year.\n• Interval: Repeat every N days.",
                            "• Quotidien : chaque jour.\n• Jours : certains jours de la semaine, du mois ou de l'année.\n• X fois : objectif flexible par semaine, mois ou an.\n• Intervalle : tous les N jours."
                        )
                    )
                },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = tr(language, "Info", "ინფო", "说明", "Info", "Info"),
                    tint = TextSecondary.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // 4 Equal-Width Symmetrical Pills
        val isDaily = frequency == "DAILY"
        val isSpecific = frequency == "SPECIFIC"
        val isPeriodic = frequency in listOf("TIMES_WEEKLY", "TIMES_MONTHLY", "TIMES_YEARLY")
        val isInterval = frequency == "INTERVAL"

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FrequencyPill(
                label = tr(language, "Täglich", "ყოველდღე", "每天", "Daily", "Quotidien"),
                isSelected = isDaily,
                activeColor = activeColor,
                effectiveAccent = effectiveAccent,
                borderColor = borderColor,
                isEInk = isEInk,
                onClick = { onFrequencyChange("DAILY") },
                modifier = Modifier.weight(1f).testTag("freq_quick_daily")
            )
            FrequencyPill(
                label = tr(language, "Tage", "დღეები", "指定日期", "Days", "Jours"),
                isSelected = isSpecific,
                activeColor = activeColor,
                effectiveAccent = effectiveAccent,
                borderColor = borderColor,
                isEInk = isEInk,
                onClick = { onFrequencyChange("SPECIFIC") },
                modifier = Modifier.weight(1f).testTag("freq_quick_weekdays")
            )
            FrequencyPill(
                label = tr(language, "X-mal", "X-ჯერ", "X次", "X times", "X fois"),
                isSelected = isPeriodic,
                activeColor = activeColor,
                effectiveAccent = effectiveAccent,
                borderColor = borderColor,
                isEInk = isEInk,
                onClick = {
                    val freq = when (periodType) {
                        "MONTH" -> "TIMES_MONTHLY"
                        "YEAR" -> "TIMES_YEARLY"
                        else -> "TIMES_WEEKLY"
                    }
                    onFrequencyChange(freq)
                },
                modifier = Modifier.weight(1f).testTag("freq_quick_3x")
            )
            FrequencyPill(
                label = tr(language, "Intervall", "ინტერვალი", "间隔", "Interval", "Intervalle"),
                isSelected = isInterval,
                activeColor = activeColor,
                effectiveAccent = effectiveAccent,
                borderColor = borderColor,
                isEInk = isEInk,
                onClick = { onFrequencyChange("INTERVAL") },
                modifier = Modifier.weight(1f).testTag("freq_quick_interval")
            )
        }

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
                    showPeriodSwitcher = false
                )
            }
        }

        // Unified Periodic controls (Week | Month | Year + Slider + Calculation Rhythm directly visible)
        AnimatedVisibility(visible = isPeriodic) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AppSegmentedButton(
                    options = listOf(
                        tr(language, "Woche", "კვირა", "周", "Week", "Semaine"),
                        tr(language, "Monat", "თვე", "月", "Month", "Mois"),
                        tr(language, "Jahr", "წელი", "年", "Year", "Année")
                    ),
                    selectedIndex = when (periodType) {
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
                        onPeriodTypeChange(chosen)
                        onFrequencyChange(
                            when (chosen) {
                                "MONTH" -> "TIMES_MONTHLY"
                                "YEAR" -> "TIMES_YEARLY"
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
                    activeColor = effectiveAccent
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
                    onShowInfoDialog = onShowInfoDialog
                )
            }
        }

        // Unified Interval controls (Slider + Rhythm Behavior directly visible)
        AnimatedVisibility(visible = isInterval) {
            HabitIntervalConfigSection(
                language = language,
                intervalDays = intervalDays,
                onIntervalDaysChange = onIntervalDaysChange,
                isFlexibleInterval = isFlexibleInterval,
                onIsFlexibleIntervalChange = onIsFlexibleIntervalChange,
                activeColor = effectiveAccent,
                isNegative = isNegative,
                onShowInfoDialog = onShowInfoDialog
            )
        }
    }
}

@Composable
private fun FrequencyPill(
    label: String,
    isSelected: Boolean,
    activeColor: Color,
    effectiveAccent: Color,
    borderColor: Color,
    isEInk: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = when {
            isSelected && isEInk -> Color(0xFF111115)
            isSelected -> activeColor.copy(alpha = 0.16f)
            else -> ProgressTrack
        },
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) effectiveAccent else borderColor
        ),
        modifier = modifier.height(44.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = when {
                    isSelected && isEInk -> Color.White
                    isSelected -> activeColor
                    else -> TextPrimary
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
