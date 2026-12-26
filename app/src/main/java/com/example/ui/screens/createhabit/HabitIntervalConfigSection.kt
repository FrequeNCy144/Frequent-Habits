package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.IntervalUnit
import com.example.tr
import com.example.ui.components.AppSegmentedButton
import com.example.ui.components.InfoIconButton
import com.example.ui.theme.*

@Composable
fun HabitIntervalConfigSection(
    language: String,
    intervalDays: Int,
    onIntervalDaysChange: (Int) -> Unit,
    isFlexibleInterval: Boolean?,
    onIsFlexibleIntervalChange: (Boolean) -> Unit,
    hasIntervalRhythmError: Boolean = false,
    activeColor: Color,
    isNegative: Boolean,
    onShowInfoDialog: (String, String) -> Unit = { _, _ -> },
    intervalSubMode: String = "EVERY",
    onIntervalSubModeChange: (String) -> Unit = {},
    intervalUnit: IntervalUnit = IntervalUnit.DAY,
    onIntervalUnitChange: (IntervalUnit) -> Unit = {},
    cycleActiveDays: Int = 5,
    onCycleActiveDaysChange: (Int) -> Unit = {},
    cycleRestDays: Int = 2,
    onCycleRestDaysChange: (Int) -> Unit = {},
    packageCState: SchedulePackageCState? = null
) {
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val effectiveAccent = activeColor

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AppSegmentedButton(
            options = listOf(
                tr(language, "Alle X", "ყოველ X", "每 X", "Every X", "Tous les X"),
                tr(language, "Aktiv / Pause", "აქტიური / პაუზა", "连续 / 休息", "Active / Rest", "Actif / Repos")
            ),
            selectedIndex = if (intervalSubMode == "CYCLE") 1 else 0,
            onOptionSelected = { idx ->
                onIntervalSubModeChange(if (idx == 1) "CYCLE" else "EVERY")
            },
            accentColor = effectiveAccent,
            testTagPrefix = "interval_submode"
        )

        if (intervalSubMode == "CYCLE") {
            IntervalActiveRestCycleCard(
                language = language,
                activeDays = cycleActiveDays,
                onActiveDaysChange = onCycleActiveDaysChange,
                restDays = cycleRestDays,
                onRestDaysChange = onCycleRestDaysChange,
                activeColor = activeColor,
                isNegative = isNegative,
                onShowInfoDialog = onShowInfoDialog
            )
            if (packageCState != null) {
                HabitCarryOverToggleCard(
                    language = language,
                    enabled = packageCState.carryOverEnabled,
                    onEnabledChange = { packageCState.carryOverEnabled = it },
                    activeColor = activeColor,
                    onShowInfoDialog = onShowInfoDialog
                )
            }
        } else {
            val previewWeekdays = if (packageCState != null && packageCState.intervalWeekSubDaysEnabled) {
                packageCState.intervalWeekdays
            } else emptySet()
            val previewMonthSpec = if (packageCState != null && packageCState.intervalMonthSubDaysEnabled) {
                com.example.data.MonthSpecificSpec(
                    calendarDays = packageCState.intervalMonthDays,
                    weekdayRules = packageCState.intervalMonthWeekdayRules,
                    intervalMonths = 1
                ).takeIf { it.hasAnySelection }
            } else null

            IntervalAmountAndUnitCard(
                language = language,
                intervalAmount = intervalDays,
                onIntervalAmountChange = onIntervalDaysChange,
                intervalUnit = intervalUnit,
                onIntervalUnitChange = onIntervalUnitChange,
                isFlexibleInterval = isFlexibleInterval,
                activeColor = activeColor,
                isNegative = isNegative,
                weekdays = previewWeekdays,
                monthSpec = previewMonthSpec,
                onShowInfoDialog = onShowInfoDialog
            )

            if (packageCState != null && (intervalUnit == IntervalUnit.WEEK || intervalUnit == IntervalUnit.MONTH)) {
                IntervalSubDaysCard(
                    language = language,
                    intervalUnit = intervalUnit,
                    packageCState = packageCState,
                    activeColor = activeColor,
                    onShowInfoDialog = onShowInfoDialog
                )
            }

            // Rhythm Behavior Card (L2 sub-panel matching sibling sub-cards)
            val rhythmBorderColor = when {
                hasIntervalRhythmError && isFlexibleInterval == null -> FailedRed
                else -> palette.border
            }
            Surface(
                shape = FrequencyShapes.ControlShape,
                color = palette.elevatedBg,
                border = BorderStroke(
                    width = if ((hasIntervalRhythmError && isFlexibleInterval == null) || isEInk) 1.5.dp else 1.dp,
                    color = rhythmBorderColor
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(
                            language,
                            "Rhythmus-Verhalten:",
                            "რიტმის რეჟიმი:",
                            "节奏模式：",
                            "Rhythm Behavior:",
                            "Comportement du rythme :"
                        ),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (hasIntervalRhythmError && isFlexibleInterval == null) FailedRed else TextPrimary
                    )

                    InfoIconButton(
                        title = tr(
                            language,
                            "Rhythmus-Verhalten: Flexibel vs. Starr",
                            "რიტმის რეჟიმი: მოქნილი vs ფიქსირებული",
                            "节奏模式：灵活 vs 固定交替",
                            "Rhythm Behavior: Flexible vs. Alternate",
                            "Comportement du rythme : Flexible vs Fixe"
                        ),
                        explanation = tr(
                            language,
                            "• Flexibel: Solange das Habit offen ist, wandert der fällige Termin automatisch mit auf Heute (ohne Fehltage). Der neue Abstand (z. B. 2 Wochen oder 3 Monate) startet erst ab deinem Abschluss.\n\n" +
                                "• Starr: Der Rhythmus bleibt strikt im festen Kalender-Takt ab dem Startdatum, unabhängig davon, wann du das Habit tatsächlich erledigst.",
                            "• მოქნილი: შესრულებამდე ვადა ავტომატურად გადმოდის დღევანდელ დღეზე. შემდეგი ათვლა იწყება შესრულების დღიდან.\n\n• ფიქსირებული: გრაფიკი მიბმულია საწყის თარიღზე.",
                            "• 灵活：在完成前会自动顺延至今天且不产生漏打卡惩罚；完成后从完成日起重新计算下一个周期（日/周/月/年）。\n\n• 固定：严格按起始日期固定循环，不受实际完成日期影响。",
                            "• Flexible: While uncompleted, your due task rolls forward onto Today (without missing-day penalties). The next interval starts from the day you complete it.\n\n" +
                                "• Fixed: Stays strictly anchored to your start date cadence regardless of when you complete it.",
                            "• Flexible : tant qu'elle n'est pas validée, l'échéance suit automatiquement aujourd'hui (sans pénalité). L'intervalle suivant repart de la validation.\n\n• Fixe : reste strictement calé sur le calendrier depuis le début."
                        ),
                        onClick = onShowInfoDialog,
                        accentColor = effectiveAccent
                    )
                }

                AppSegmentedButton(
                    options = listOf(
                        tr(language, "Flexibel", "მოქნილი", "灵活", "Flexible", "Flexible"),
                        tr(language, "Starr", "ფიქსირებული", "固定交替", "Alternate", "Fixe")
                    ),
                    selectedIndex = when (isFlexibleInterval) {
                        true -> 0
                        false -> 1
                        else -> -1
                    },
                    onOptionSelected = { index -> onIsFlexibleIntervalChange(index == 0) },
                    accentColor = effectiveAccent,
                    testTagPrefix = "interval_mode"
                )

                if (hasIntervalRhythmError && isFlexibleInterval == null) {
                    Text(
                        text = tr(
                            language,
                            "Bitte wähle ein Rhythmus-Verhalten aus",
                            "გთხოვთ აირჩიოთ რიტმის რეჟიმი",
                            "请选择节奏模式",
                            "Please select a rhythm behavior",
                            "Veuillez choisir un comportement"
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = FailedRed,
                        fontWeight = FontWeight.Medium
                    )
                }
                }
            }

            if (packageCState != null && isFlexibleInterval == false) {
                HabitCarryOverToggleCard(
                    language = language,
                    enabled = packageCState.carryOverEnabled,
                    onEnabledChange = { packageCState.carryOverEnabled = it },
                    activeColor = activeColor,
                    onShowInfoDialog = onShowInfoDialog
                )
            }
        }
    }
}

