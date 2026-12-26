package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MonthWeekdayRule
import com.example.tr
import com.example.ui.components.AppSegmentedButton
import com.example.ui.components.InfoIconButton
import com.example.ui.theme.*

@Composable
fun HabitSpecificDaysConfigSection(
    language: String,
    specificType: String, // "WEEK", "MONTH", "YEAR"
    onSpecificTypeChange: (String) -> Unit,
    selectedWeekdays: Set<Int>, // 1..7 (Mo..So)
    onToggleWeekday: (Int) -> Unit,
    selectedMonthDays: Set<Int>, // 1..31, 32 for "Last day of month"
    onToggleMonthDay: (Int) -> Unit,
    selectedYearDays: Set<String>, // "MM-DD", e.g. "03-15", "12-31"
    onAddYearDay: (String) -> Unit,
    onRemoveYearDay: (String) -> Unit,
    activeColor: Color,
    showPeriodSwitcher: Boolean = true,
    monthSubMode: String = "CALENDAR",
    onMonthSubModeChange: (String) -> Unit = {},
    selectedMonthWeekdayRules: List<MonthWeekdayRule> = emptyList(),
    onToggleMonthWeekdayRule: (MonthWeekdayRule) -> Unit = {},
    weekInterval: Int = 1,
    onWeekIntervalChange: (Int) -> Unit = {},
    yearSubMode: String = "FIXED",
    onYearSubModeChange: (String) -> Unit = {},
    selectedYearRelativeRules: List<com.example.data.YearRelativeRule> = emptyList(),
    onAddYearRelativeRule: (com.example.data.YearRelativeRule) -> Unit = {},
    onRemoveYearRelativeRule: (com.example.data.YearRelativeRule) -> Unit = {},
    monthInterval: Int = 1,
    onMonthIntervalChange: (Int) -> Unit = {},
    carryOverEnabled: Boolean = false,
    onCarryOverEnabledChange: (Boolean) -> Unit = {},
    onShowInfoDialog: (String, String) -> Unit = { _, _ -> }
) {
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val effectiveAccent = activeColor
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val borderColor = palette.border

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
    Surface(
        shape = FrequencyShapes.ControlShape,
        color = palette.elevatedBg,
        border = BorderStroke(if (isEInk) 1.2.dp else 1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (showPeriodSwitcher) {
                Text(
                    text = tr(language, "Rhythmus auswählen", "აირჩიეთ რიტმი", "选择节奏类型", "Select Rhythm", "Choisir le rythme"),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.mutedMeta,
                    fontWeight = FontWeight.SemiBold
                )

                val specificOptions = listOf(
                    tr(language, "Woche", "კვირა", "周", "Week", "Semaine"),
                    tr(language, "Monat", "თვე", "月", "Month", "Mois"),
                    tr(language, "Jahr", "წელი", "年", "Year", "Année")
                )
                val selectedSpecificIndex = when (specificType) {
                    "MONTH" -> 1
                    "YEAR" -> 2
                    else -> 0
                }

                AppSegmentedButton(
                    options = specificOptions,
                    selectedIndex = selectedSpecificIndex,
                    onOptionSelected = { idx ->
                        val chosen = when (idx) {
                            1 -> "MONTH"
                            2 -> "YEAR"
                            else -> "WEEK"
                        }
                        onSpecificTypeChange(chosen)
                    },
                    accentColor = effectiveAccent
                )
            }

            when (specificType) {
                "WEEK" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr(language, "Wiederholung:", "გამეორება:", "重复周期：", "Repeat:", "Répétition :"),
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            val weekLabel = if (weekInterval == 1) {
                                tr(language, "Jede Woche", "ყოველ კვირას", "每周", "Every week", "Chaque semaine")
                            } else {
                                tr(language, "Alle $weekInterval Wochen", "ყოველ $weekInterval კვირაში", "每 $weekInterval 周", "Every $weekInterval weeks", "Toutes les $weekInterval sem.")
                            }
                            CompactRepeatPill(
                                label = weekLabel,
                                canDecrement = weekInterval > 1,
                                canIncrement = weekInterval < 12,
                                onDecrement = { onWeekIntervalChange((weekInterval - 1).coerceAtLeast(1)) },
                                onIncrement = { onWeekIntervalChange((weekInterval + 1).coerceAtMost(12)) },
                                palette = palette,
                                borderColor = borderColor
                            )
                        }

                        Text(
                            text = tr(
                                language,
                                "Wochentage auswählen:",
                                "აირჩიეთ კვირის დღეები:",
                                "选择每周固定日：",
                                "Select weekdays:",
                                "Jours de la semaine :"
                            ),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        val daysLabels = listOf(
                            1 to tr(language, "Mo", "ორშ", "一", "Mo", "Lu"),
                            2 to tr(language, "Di", "სამ", "二", "Tu", "Ma"),
                            3 to tr(language, "Mi", "ოთხ", "三", "We", "Me"),
                            4 to tr(language, "Do", "ხუთ", "四", "Th", "Je"),
                            5 to tr(language, "Fr", "პარ", "五", "Fr", "Ve"),
                            6 to tr(language, "Sa", "შაბ", "六", "Sa", "Sa"),
                            7 to tr(language, "So", "კვი", "日", "Su", "Di")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            daysLabels.forEach { (isoDay, label) ->
                                val isSelected = selectedWeekdays.contains(isoDay)
                                Surface(
                                    onClick = { onToggleWeekday(isoDay) },
                                    shape = CircleShape,
                                    color = if (isSelected) effectiveAccent else palette.inputBg,
                                    border = BorderStroke(1.dp, if (isSelected) effectiveAccent else borderColor),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .aspectRatio(1f)
                                        .testTag("weekday_btn_$isoDay")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            fontFamily = FrequencyDisplayFontFamily,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isSelected) onAccent else TextPrimary,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "MONTH" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val safeMonthInterval = monthInterval.coerceIn(1, 24)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr(language, "Wiederholung:", "გამეორება:", "重复周期：", "Repeat:", "Répétition :"),
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            val monthLabel = if (safeMonthInterval == 1) {
                                tr(language, "Jeden Monat", "ყოველ თვეს", "每月", "Every month", "Chaque mois")
                            } else {
                                tr(language, "Alle $safeMonthInterval Monate", "ყოველ $safeMonthInterval თვეში", "每 $safeMonthInterval 个月", "Every $safeMonthInterval months", "Tous les $safeMonthInterval mois")
                            }
                            CompactRepeatPill(
                                label = monthLabel,
                                canDecrement = safeMonthInterval > 1,
                                canIncrement = safeMonthInterval < 24,
                                onDecrement = { onMonthIntervalChange((safeMonthInterval - 1).coerceAtLeast(1)) },
                                onIncrement = { onMonthIntervalChange((safeMonthInterval + 1).coerceAtMost(24)) },
                                palette = palette,
                                borderColor = borderColor,
                                minusTag = "month_interval_minus",
                                plusTag = "month_interval_plus"
                            )
                        }

                        val calTab = tr(language, "Kalendertage", "თარიღები", "具体日期", "Calendar Days", "Dates du mois") +
                            if (selectedMonthDays.isNotEmpty()) " (${selectedMonthDays.size})" else ""
                        val wdTab = tr(language, "Wochentage", "კვირის დღეები", "星期规律", "Weekdays", "Jours de semaine") +
                            if (selectedMonthWeekdayRules.isNotEmpty()) " (${selectedMonthWeekdayRules.size})" else ""

                        AppSegmentedButton(
                            options = listOf(calTab, wdTab),
                            selectedIndex = if (monthSubMode == "WEEKDAYS") 1 else 0,
                            onOptionSelected = { idx ->
                                onMonthSubModeChange(if (idx == 1) "WEEKDAYS" else "CALENDAR")
                            },
                            accentColor = effectiveAccent,
                            testTagPrefix = "month_submode"
                        )

                        if (selectedMonthDays.isNotEmpty() && selectedMonthWeekdayRules.isNotEmpty()) {
                            Text(
                                text = tr(
                                    language,
                                    "Kombiniert aktiv: Kalendertage & Wochentags-Regeln gelten gemeinsam.",
                                    "კომბინირებული: მოქმედებს როგორც თარიღები, ასევე კვირის წესები.",
                                    "组合生效：具体日期与星期规律将同时触发。",
                                    "Combined active: Both calendar days & weekday rules apply.",
                                    "Combiné actif : dates et règles s'appliquent ensemble."
                                ),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.accentLuminous,
                                fontSize = 11.sp
                            )
                        }

                        if (monthSubMode == "WEEKDAYS") {
                            HabitMonthWeekdaySection(
                                language = language,
                                selectedRules = selectedMonthWeekdayRules,
                                onToggleRule = onToggleMonthWeekdayRule,
                                activeColor = effectiveAccent,
                                allowEmpty = selectedMonthDays.isNotEmpty()
                            )
                        } else {
                            for (row in 0..4) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    for (col in 1..7) {
                                        val dayNum = row * 7 + col
                                        if (dayNum <= 31) {
                                            val isSelected = selectedMonthDays.contains(dayNum)
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .clickable(onClick = { onToggleMonthDay(dayNum) })
                                                    .testTag("month_day_btn_$dayNum"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (isSelected) effectiveAccent else palette.inputBg,
                                                    border = BorderStroke(1.dp, if (isSelected) effectiveAccent else borderColor),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(34.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = "$dayNum",
                                                            fontFamily = FrequencyDisplayFontFamily,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (isSelected) onAccent else TextPrimary,
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            val isLastDaySelected = selectedMonthDays.contains(32)
                            val lastDayTitle = tr(
                                language,
                                "Immer am letzten Tag des Monats",
                                "ყოველთვის თვის ბოლო დღეს",
                                "每月最后一天",
                                "Always on last day of month",
                                "Toujours le dernier jour du mois"
                            )
                            Surface(
                                onClick = { onToggleMonthDay(32) },
                                shape = FrequencyShapes.ControlShape,
                                color = palette.inputBg,
                                border = BorderStroke(1.dp, if (isLastDaySelected) effectiveAccent else borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("month_day_last_day_toggle")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = lastDayTitle,
                                            fontFamily = FrequencyDisplayFontFamily,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        InfoIconButton(
                                            title = lastDayTitle,
                                            explanation = tr(
                                                language,
                                                "Führt das Habit am Monatsletzten aus (28./29. Feb, 30. Apr, 31. Mai etc.).",
                                                "აპლიკაცია გააქტიურებს თვის ბოლო დღეს.",
                                                "在每个月的最后一天执行（如28/29日、30日、31日等）。",
                                                "Executes on the last day of any month (Feb 28/29, Apr 30, May 31, etc.).",
                                                "S'active le dernier jour de chaque mois (28/29 fév, 30 avr, 31 mai, etc.)."
                                            ),
                                            onClick = onShowInfoDialog,
                                            accentColor = effectiveAccent
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Switch(
                                        checked = isLastDaySelected,
                                        onCheckedChange = { onToggleMonthDay(32) },
                                        colors = frequencySwitchColors(effectiveAccent)
                                    )
                                }
                            }
                        }
                    }
                }

                "YEAR" -> {
                    HabitYearSpecificSection(
                        language = language,
                        yearSubMode = yearSubMode,
                        onYearSubModeChange = onYearSubModeChange,
                        selectedYearDays = selectedYearDays,
                        onAddYearDay = onAddYearDay,
                        onRemoveYearDay = onRemoveYearDay,
                        selectedYearRelativeRules = selectedYearRelativeRules,
                        onAddYearRelativeRule = onAddYearRelativeRule,
                        onRemoveYearRelativeRule = onRemoveYearRelativeRule,
                        activeColor = effectiveAccent,
                        palette = palette,
                        isEInk = isEInk,
                        borderColor = borderColor
                    )
                }
            }
        }
    }

    HabitCarryOverToggleCard(
        language = language,
        enabled = carryOverEnabled,
        onEnabledChange = onCarryOverEnabledChange,
        activeColor = activeColor,
        onShowInfoDialog = onShowInfoDialog
    )
    }
}

@Composable
internal fun CompactRepeatPill(
    label: String,
    canDecrement: Boolean,
    canIncrement: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    palette: FrequencyPalette,
    borderColor: Color,
    minusTag: String? = null,
    plusTag: String? = null
) {
    Surface(
        shape = FrequencyShapes.ChipShape,
        color = palette.inputBg,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(enabled = canDecrement, role = Role.Button, onClick = onDecrement)
                    .let { if (minusTag != null) it.testTag(minusTag) else it },
                contentAlignment = Alignment.Center
            ) {
                Text("-", fontFamily = FrequencyDisplayFontFamily, fontWeight = FontWeight.Bold, color = if (canDecrement) palette.accentLuminous else palette.mutedMeta)
            }
            Text(text = label, fontFamily = FrequencyDisplayFontFamily, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = palette.accentLuminous)
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(enabled = canIncrement, role = Role.Button, onClick = onIncrement)
                    .let { if (plusTag != null) it.testTag(plusTag) else it },
                contentAlignment = Alignment.Center
            ) {
                Text("+", fontFamily = FrequencyDisplayFontFamily, fontWeight = FontWeight.Bold, color = if (canIncrement) palette.accentLuminous else palette.mutedMeta)
            }
        }
    }
}
