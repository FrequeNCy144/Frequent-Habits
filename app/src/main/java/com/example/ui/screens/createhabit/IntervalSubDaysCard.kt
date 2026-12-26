package com.example.ui.screens.createhabit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.HabitSchedulePatternHelper
import com.example.data.IntervalUnit
import com.example.tr
import com.example.ui.components.AppSegmentedButton
import com.example.ui.components.InfoIconButton
import com.example.ui.theme.*

@Composable
internal fun IntervalSubDaysCard(
    language: String,
    intervalUnit: IntervalUnit,
    packageCState: SchedulePackageCState,
    activeColor: Color,
    onShowInfoDialog: (String, String) -> Unit = { _, _ -> }
) {
    if (intervalUnit != IntervalUnit.WEEK && intervalUnit != IntervalUnit.MONTH) return

    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val effectiveAccent = activeColor
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val borderColor = palette.border

    val isEnabled = if (intervalUnit == IntervalUnit.WEEK) {
        packageCState.intervalWeekSubDaysEnabled
    } else {
        packageCState.intervalMonthSubDaysEnabled
    }

    val toggleAction: (Boolean) -> Unit = { checked ->
        if (intervalUnit == IntervalUnit.WEEK) {
            packageCState.intervalWeekSubDaysEnabled = checked
            if (checked && packageCState.intervalWeekdays.isEmpty()) {
                packageCState.intervalWeekdays = setOf(1)
            }
        } else {
            packageCState.intervalMonthSubDaysEnabled = checked
            if (checked && packageCState.intervalMonthDays.isEmpty() && packageCState.intervalMonthWeekdayRules.isEmpty()) {
                packageCState.intervalMonthDays = setOf(1)
            }
        }
    }

    Surface(
        shape = FrequencyShapes.ControlShape,
        color = palette.elevatedBg,
        border = BorderStroke(if (isEInk && isEnabled) 1.4.dp else 1.dp, if (isEnabled) effectiveAccent.copy(alpha = 0.5f) else borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("interval_subdays_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable { toggleAction(!isEnabled) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val headerTitle = if (intervalUnit == IntervalUnit.WEEK) {
                    tr(
                        language,
                        "Bestimmte Wochentage festlegen",
                        "კონკრეტული კვირის დღეები",
                        "指定周内星期几",
                        "Specify weekdays",
                        "Choisir les jours de semaine"
                    )
                } else {
                    tr(
                        language,
                        "Monatstage / -regeln festlegen",
                        "თვის დღეების / წესების არჩევა",
                        "指定每月日期或规律",
                        "Specify month days / rules",
                        "Choisir jours / règles du mois"
                    )
                }
                val headerExplanation = if (intervalUnit == IntervalUnit.WEEK) {
                    tr(
                        language,
                        "Optional: Nur an bestimmten Wochentagen innerhalb dieses Wochen-Takts aktivieren. Tipp: Bei mehreren Tagen pro Woche empfiehlt sich „Starr“, da „Flexibel“ direkt nach jedem Haken das gesamte Intervall weiterspringt.",
                        "არასავალდებულო: მხოლოდ არჩეულ დღეებში ამ კვირის ციკლში.",
                        "可选：仅在对应间隔周的指定星期几触发。提示：一周选多个日子时建议使用「固定」模式，因为「灵活」模式在每次完成后会跳过整个间隔。",
                        "Optional: Trigger only on selected weekdays within this weekly cycle. Tip: For multiple days in the same week, Fixed/Alternate keeps all of them active, while Flexible jumps the full interval after one completion.",
                        "Optionnel : actif uniquement ces jours dans ce cycle hebdo. Astuce : pour plusieurs jours par semaine, utilisez le mode Fixe (Flexible avance tout l'intervalle après une validation)."
                    )
                } else {
                    tr(
                        language,
                        "Optional: Feste Kalendertage oder Wochentags-Regeln statt nur Startdatum verwenden. Tipp: Bei mehreren Tagen im selben Monat empfiehlt sich „Starr“.",
                        "არასავალდებულო: კალენდარული დღეები ან კვირის წესები.",
                        "可选：使用具体日期或星期规律，而非仅按起始日。提示：同一月内选多个日期时建议使用「固定」模式。",
                        "Optional: Combine calendar days or weekday rules in this month cycle. Tip: Use Fixed/Alternate if you want multiple dates in the same month.",
                        "Optionnel : dates du mois ou règles de jour dans ce cycle. Astuce : utilisez le mode Fixe pour plusieurs dates dans le même mois."
                    )
                }
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = headerTitle,
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    InfoIconButton(
                        title = headerTitle,
                        explanation = headerExplanation,
                        onClick = onShowInfoDialog,
                        accentColor = effectiveAccent
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = isEnabled,
                    onCheckedChange = toggleAction,
                    modifier = Modifier.testTag("interval_subdays_switch"),
                    colors = frequencySwitchColors(effectiveAccent)
                )
            }

            AnimatedVisibility(visible = isEnabled) {
                if (intervalUnit == IntervalUnit.WEEK) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (isoDay in 1..7) {
                            val isSelected = packageCState.intervalWeekdays.contains(isoDay)
                            Surface(
                                onClick = { packageCState.toggleIntervalWeekday(isoDay) },
                                shape = CircleShape,
                                color = if (isSelected) effectiveAccent else palette.inputBg,
                                border = BorderStroke(1.dp, if (isSelected) effectiveAccent else borderColor),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .aspectRatio(1f)
                                    .testTag("interval_weekday_btn_$isoDay")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = HabitSchedulePatternHelper.formatWeekdayShort(isoDay, language),
                                        fontFamily = FrequencyDisplayFontFamily,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) onAccent else TextPrimary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val calCount = packageCState.intervalMonthDays.size
                        val ruleCount = packageCState.intervalMonthWeekdayRules.size
                        val calTab = tr(language, "Kalendertage", "თარიღები", "具体日期", "Calendar Days", "Dates") +
                            if (calCount > 0) " ($calCount)" else ""
                        val wdTab = tr(language, "Wochentage", "კვირის დღეები", "星期规律", "Weekdays", "Jours/sem.") +
                            if (ruleCount > 0) " ($ruleCount)" else ""

                        AppSegmentedButton(
                            options = listOf(calTab, wdTab),
                            selectedIndex = if (packageCState.intervalMonthSubMode == "WEEKDAYS") 1 else 0,
                            onOptionSelected = { idx ->
                                packageCState.intervalMonthSubMode = if (idx == 1) "WEEKDAYS" else "CALENDAR"
                            },
                            accentColor = effectiveAccent,
                            testTagPrefix = "interval_month_submode"
                        )

                        if (packageCState.intervalMonthSubMode == "WEEKDAYS") {
                            HabitMonthWeekdaySection(
                                language = language,
                                selectedRules = packageCState.intervalMonthWeekdayRules,
                                onToggleRule = { packageCState.toggleIntervalMonthWeekdayRule(it) },
                                activeColor = effectiveAccent,
                                allowEmpty = packageCState.intervalMonthDays.isNotEmpty()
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
                                            val isSelected = packageCState.intervalMonthDays.contains(dayNum)
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .clickable { packageCState.toggleIntervalMonthDay(dayNum) }
                                                    .testTag("interval_month_day_btn_$dayNum"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (isSelected) effectiveAccent else palette.inputBg,
                                                    border = BorderStroke(1.dp, if (isSelected) effectiveAccent else borderColor),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(40.dp)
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
                            val isLastSelected = packageCState.intervalMonthDays.contains(32)
                            Surface(
                                onClick = { packageCState.toggleIntervalMonthDay(32) },
                                shape = FrequencyShapes.ControlShape,
                                color = palette.inputBg,
                                border = BorderStroke(1.dp, if (isLastSelected) effectiveAccent else borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("interval_month_last_day_toggle")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = tr(
                                            language,
                                            "Immer am letzten Tag des Monats",
                                            "ყოველთვის თვის ბოლო დღეს",
                                            "每月最后一天",
                                            "Always on last day of month",
                                            "Toujours le dernier jour du mois"
                                        ),
                                        fontFamily = FrequencyDisplayFontFamily,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Switch(
                                        checked = isLastSelected,
                                        onCheckedChange = { packageCState.toggleIntervalMonthDay(32) },
                                        colors = frequencySwitchColors(effectiveAccent)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
