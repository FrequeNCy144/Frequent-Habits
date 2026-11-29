package com.example.ui.screens.createhabit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.components.AppSegmentedButton
import com.example.ui.components.AppTextField
import com.example.ui.components.InfoIconButton
import com.example.ui.theme.*
import com.frequent.habits.R

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HabitBasicsConfigCard(
    language: String,
    activeColor: Color,
    isNegative: Boolean,
    isEditMode: Boolean,
    hasTypeChanged: Boolean,
    // Type & Amount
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
    onShowInfoDialog: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else activeColor
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder

    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(if (isEInk) 1.5.dp else 1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .testTag("habit_basics_config_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Measurement Type (Yes/No vs Numeric)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            painter = painterResource(id = R.drawable.ic_target),
                            contentDescription = null,
                            tint = effectiveAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = tr(
                                language,
                                "Wie möchtest du tracken?",
                                "როგორ გსურთ აღრიცხვა?",
                                "如何记录？",
                                "How will you track it?",
                                "Comment suivre ?"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (isEditMode && hasTypeChanged) {
                        val warnColor = if (isEInk) TextPrimary else Color(0xFFFF9800)
                        Surface(
                            color = if (isEInk) AppCard else warnColor.copy(alpha = 0.14f),
                            border = if (isEInk) BorderStroke(1.dp, Color(0xFF111115)) else null,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = tr(language, "Einträge angepasst", "ჩანაწერები გარდაიქმნება", "将转换记录", "Converts logs", "Convertit l'historique"),
                                style = MaterialTheme.typography.labelSmall,
                                color = warnColor,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                AppSegmentedButton(
                    options = listOf(
                        tr(language, "Abhaken (Ja/Nein)", "დიახ / არა", "打卡（是/否）", "Checkmark (Yes/No)", "Cocher (Oui/Non)"),
                        tr(language, "Menge / Zähler", "რაოდენობა", "数值 / 计数", "Amount / Counter", "Quantité / Compteur")
                    ),
                    selectedIndex = if (type == "NUMBER") 1 else 0,
                    onOptionSelected = { idx ->
                        if (idx == 1) {
                            onTypeChange("NUMBER")
                            if (unit.isBlank()) onUnitChange(tr(language, "Minuten", "წუთი", "分钟", "Minutes", "Minutes"))
                            if (targetValueStr.isBlank() || targetValueStr == "1") onTargetValueChange("20")
                        } else {
                            onTypeChange("BINARY")
                        }
                    },
                    accentColor = effectiveAccent,
                    testTagPrefix = "measurement_type"
                )

                AnimatedVisibility(visible = type == "NUMBER") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppTextField(
                                value = targetValueStr,
                                onValueChange = { input ->
                                    if (input.isEmpty() || input.matches(Regex("""^\d*([.,]\d*)?$"""))) {
                                        onTargetValueChange(input)
                                    }
                                },
                                placeholderText = "20",
                                labelText = if (isNegative) {
                                    tr(language, "Tageslimit (max)", "ლიმიტი", "每日上限", "Daily limit", "Limite / jour")
                                } else {
                                    tr(language, "Zielwert", "მიზანი", "目标值", "Target", "Objectif")
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                accentColor = effectiveAccent,
                                modifier = Modifier.weight(1f),
                                testTag = "input_quick_target_value"
                            )

                            AppTextField(
                                value = unit,
                                onValueChange = onUnitChange,
                                placeholderText = tr(language, "z. B. Min.", "წუთი", "分钟", "e.g. min", "ex. min"),
                                labelText = tr(language, "Einheit", "ერთეული", "单位", "Unit", "Unité"),
                                accentColor = effectiveAccent,
                                modifier = Modifier.weight(1.3f),
                                testTag = "input_quick_unit"
                            )
                        }

                        val commonUnits = if (isNegative) {
                            listOf(
                                tr(language, "Tassen", "ჭიქა", "杯", "Cups", "Tasses"),
                                tr(language, "Minuten", "წუთი", "分钟", "Minutes", "Minutes"),
                                tr(language, "Stunden", "საათი", "小时", "Hours", "Heures"),
                                tr(language, "Mal", "ჯერ", "次", "Times", "Fois")
                            )
                        } else {
                            listOf(
                                tr(language, "Minuten", "წუთი", "分钟", "Minutes", "Minutes"),
                                tr(language, "km", "კმ", "公里", "km", "km"),
                                tr(language, "Liter", "ლიტრი", "升", "Liters", "Litres"),
                                tr(language, "Seiten", "გვერდი", "页", "Pages", "Pages"),
                                tr(language, "Mal", "ჯერ", "次", "Times", "Fois")
                            )
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            commonUnits.forEach { u ->
                                val isSelected = unit.equals(u, ignoreCase = true)
                                Surface(
                                    onClick = { onUnitChange(u) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        isSelected && isEInk -> Color(0xFF111115)
                                        isSelected -> activeColor.copy(alpha = 0.16f)
                                        else -> ProgressTrack
                                    },
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) effectiveAccent else borderColor
                                    )
                                ) {
                                    Text(
                                        text = u,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = when {
                                            isSelected && isEInk -> Color.White
                                            isSelected -> activeColor
                                            else -> TextSecondary
                                        },
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        // 2-Value Quick Increment Configuration (Short Tap + / Long Press +)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isEInk) AppCard else ProgressTrack.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = effectiveAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = tr(
                                                language,
                                                "Schnell-Schritte (+ Taste)",
                                                "სწრაფი ნაბიჯები (+ ღილაკი)",
                                                "快捷增量（+ 按钮）",
                                                "Quick steps (+ button)",
                                                "Incréments rapides (bouton +)"
                                            ),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    InfoIconButton(
                                        title = tr(
                                            language,
                                            "Kurzer Tap & Langer Druck",
                                            "მოკლე და ხანგრძლივი შეხება",
                                            "短按与长按",
                                            "Tap & Long Press",
                                            "Appui court et long"
                                        ),
                                        explanation = tr(
                                            language,
                                            "• Kurzer Tap auf +: Addiert den ersten Wert (Standard: +1).\n• Gedrückt halten auf +: Addiert direkt den zweiten Wert (z. B. +5). Bleibt das zweite Feld leer, öffnet langes Drücken das Eingabe-Fenster.",
                                            "• მოკლე შეხება +-ზე: უმატებს პირველ მნიშვნელობას (ნაგულისხმევი: +1).\n• ხანგრძლივი დაჭერა +-ზე: უმატებს მეორე მნიშვნელობას (თუ ცარიელია, გახსნის შეყვანის ფანჯარას).",
                                            "• 短按 +：增加第一个数值（默认 +1）。\n• 长按 +：直接增加第二个数值（如 +5）；若留空，长按将打开手动输入弹窗。",
                                            "• Short tap on +: Adds the first value (default +1).\n• Long press on +: Directly adds the second value (e.g. +5). If left blank, long press opens the manual input dialog.",
                                            "• Appui court sur + : ajoute la 1re valeur (+1 par défaut).\n• Appui long sur + : ajoute directement la 2e valeur (ex. +5). Si vide, ouvre la saisie manuelle."
                                        ),
                                        onClick = onShowInfoDialog
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    AppTextField(
                                        value = clickIncrementStr,
                                        onValueChange = { input ->
                                            if (input.isEmpty() || input.matches(Regex("""^\d*([.,]\d*)?$"""))) {
                                                onClickIncrementChange(input)
                                            }
                                        },
                                        labelText = tr(
                                            language,
                                            "Kurzer Tap",
                                            "მოკლე შეხება",
                                            "短按增量",
                                            "Short tap",
                                            "Appui court"
                                        ),
                                        placeholderText = "1",
                                        leadingIcon = {
                                            Text(
                                                text = "+",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = effectiveAccent
                                            )
                                        },
                                        containerColor = AppCard,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        accentColor = effectiveAccent,
                                        modifier = Modifier.weight(1f),
                                        testTag = "input_click_increment"
                                    )

                                    AppTextField(
                                        value = longPressIncrementStr,
                                        onValueChange = { input ->
                                            if (input.isEmpty() || input.matches(Regex("""^\d*([.,]\d*)?$"""))) {
                                                onLongPressIncrementChange(input)
                                            }
                                        },
                                        labelText = tr(
                                            language,
                                            "Langer Druck",
                                            "ხანგრძლივი",
                                            "长按增量",
                                            "Long press",
                                            "Appui long"
                                        ),
                                        placeholderText = tr(language, "z. B. 5", "მაგ. 5", "例如 5", "e.g. 5", "ex. 5"),
                                        leadingIcon = {
                                            Text(
                                                text = "+",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = effectiveAccent
                                            )
                                        },
                                        containerColor = AppCard,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        accentColor = effectiveAccent,
                                        modifier = Modifier.weight(1f),
                                        testTag = "input_long_press_increment"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                color = if (isEInk) Color(0xFF111115).copy(alpha = 0.35f) else AppBorder.copy(alpha = 0.6f),
                thickness = 1.dp
            )

            // 2. Unified Frequency & Rhythm
            HabitBasicsFrequencySection(
                language = language,
                activeColor = activeColor,
                effectiveAccent = effectiveAccent,
                borderColor = borderColor,
                isEInk = isEInk,
                isNegative = isNegative,
                type = type,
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
        }
    }
}
