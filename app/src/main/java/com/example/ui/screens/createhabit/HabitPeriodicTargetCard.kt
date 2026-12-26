package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HabitSchedulePackageCHelper
import com.example.data.HabitSchedulePatternHelper
import com.example.data.IntervalUnit
import com.example.tr
import com.example.ui.theme.*

@Composable
fun HabitPeriodicTargetCard(
    language: String,
    periodType: String, // "WEEK", "MONTH", "YEAR", "CUSTOM"
    targetDaysPerWeek: Int,
    onTargetDaysPerWeekChange: (Int) -> Unit,
    targetDaysPerMonth: Int,
    onTargetDaysPerMonthChange: (Int) -> Unit,
    targetDaysPerYear: Int,
    onTargetDaysPerYearChange: (Int) -> Unit,
    periodicMode: String?,
    isNegative: Boolean = false,
    activeColor: Color,
    periodMultiplier: Int = 1,
    onPeriodMultiplierChange: (Int) -> Unit = {},
    packageCState: SchedulePackageCState? = null
) {
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val effectiveAccent = activeColor
    val containerColor = palette.elevatedBg
    val borderColor = palette.border
    val mult = periodMultiplier.coerceIn(1, 12)

    Surface(
        shape = FrequencyShapes.ControlShape,
        color = containerColor,
        border = BorderStroke(if (isEInk) 1.2.dp else 1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (periodType != "CUSTOM") {
                // Multi-Period Stepper (e.g. 1 Woche, 2 Wochen, 3 Monate / Quartal, etc.)
                val maxMultiplier = if (periodType == "YEAR") 5 else 12
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(language, "Zeitraum:", "პერიოდი:", "周期跨度：", "Period:", "Période :"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    val periodLabel = when (periodType) {
                        "WEEK" -> if (mult == 1) tr(language, "1 Woche", "1 კვირა", "1周", "1 week", "1 sem.") else tr(language, "$mult Wochen", "$mult კვირა", "$mult 周", "$mult weeks", "$mult sem.")
                        "MONTH" -> when (mult) {
                            1 -> tr(language, "1 Monat", "1 თვე", "1个月", "1 month", "1 mois")
                            3 -> tr(language, "Quartal (3 Mon.)", "კვარტალი", "季度（3个月）", "Quarter (3 mo.)", "Trimestre (3 m.)")
                            else -> tr(language, "$mult Monate", "$mult თვე", "$mult 个月", "$mult months", "$mult mois")
                        }
                        else -> if (mult == 1) tr(language, "1 Jahr", "1 წელი", "1年", "1 year", "1 an") else tr(language, "$mult Jahre", "$mult წელი", "$mult 年", "$mult years", "$mult ans")
                    }
                    CompactRepeatPill(
                        label = periodLabel,
                        canDecrement = mult > 1,
                        canIncrement = mult < maxMultiplier,
                        onDecrement = { onPeriodMultiplierChange((mult - 1).coerceAtLeast(1)) },
                        onIncrement = { onPeriodMultiplierChange((mult + 1).coerceAtMost(maxMultiplier)) },
                        palette = palette,
                        borderColor = borderColor
                    )
                }
            }

            when (periodType) {
                "WEEK" -> {
                    val maxDays = 7 * mult
                    val currentVal = targetDaysPerWeek.coerceIn(1, maxDays)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isNegative) {
                                if (mult == 1) {
                                    tr(language, "Abstinente Tage / Woche", "სუფთა დღეები კვირაში", "每周保持天数", "Clean days per week", "Jours réussis / semaine")
                                } else {
                                    tr(language, "Abstinente Tage / $mult Wochen", "სუფთა დღეები $mult კვირაში", "每 $mult 周保持天数", "Clean days per $mult weeks", "Jours réussis / $mult sem.")
                                }
                            } else {
                                if (mult == 1) {
                                    tr(language, "Aktive Tage / Woche", "აქტიური დღეები კვირაში", "每周活跃天数", "Active days per week", "Jours actifs / semaine")
                                } else {
                                    tr(language, "Aktive Tage / $mult Wochen", "აქტიური დღეები $mult კვირაში", "每 $mult 周活跃天数", "Active days per $mult weeks", "Jours actifs / $mult sem.")
                                }
                            },
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = FrequencyShapes.ChipShape,
                            color = effectiveAccent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, effectiveAccent.copy(alpha = if (isEInk) 0.70f else 0.45f))
                        ) {
                            Text(
                                text = "$currentVal / $maxDays",
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.accentLuminous,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    FrequencySlider(
                        value = currentVal.toFloat(),
                        onValueChange = { onTargetDaysPerWeekChange(it.toInt().coerceIn(1, maxDays)) },
                        valueRange = 1f..maxDays.toFloat(),
                        steps = (maxDays - 2).coerceAtLeast(0),
                        accentColor = activeColor,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "periodic_week_slider"
                    )
                }

                "MONTH" -> {
                    val isCalendar = periodicMode == "CALENDAR"
                    val maxDays = 30 * mult
                    val currentVal = targetDaysPerMonth.coerceIn(1, maxDays)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when {
                                isNegative && isCalendar && mult == 1 -> tr(language, "Abstinente Tage / Monat", "სუფთა დღეები თვეში", "每月保持天数", "Clean days per month", "Jours réussis / mois")
                                isNegative -> tr(language, "Abstinente Tage / $maxDays Tage", "სუფთა დღეები $maxDays დღეში", "$maxDays 天保持天数", "Clean days per $maxDays days", "Jours réussis / $maxDays jours")
                                isCalendar && mult == 1 -> tr(language, "Aktive Tage / Monat", "აქტიური დღეები თვეში", "每月活跃天数", "Active days per month", "Jours actifs / mois")
                                else -> tr(language, "Aktive Tage / $maxDays Tage", "აქტიური დღეები $maxDays დღეში", "$maxDays 天活跃天数", "Active days per $maxDays days", "Jours actifs / $maxDays jours")
                            },
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = FrequencyShapes.ChipShape,
                            color = effectiveAccent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, effectiveAccent.copy(alpha = if (isEInk) 0.70f else 0.45f))
                        ) {
                            Text(
                                text = "$currentVal / $maxDays",
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.accentLuminous,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    FrequencySlider(
                        value = currentVal.toFloat(),
                        onValueChange = { onTargetDaysPerMonthChange(it.toInt().coerceIn(1, maxDays)) },
                        valueRange = 1f..maxDays.toFloat(),
                        steps = (maxDays - 2).coerceAtLeast(0),
                        accentColor = activeColor,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "periodic_month_slider"
                    )
                }

                "YEAR" -> {
                    val maxDays = 365 * mult
                    val currentVal = targetDaysPerYear.coerceIn(1, maxDays)
                    var yearInputStr by remember(currentVal) { mutableStateOf(currentVal.toString()) }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isNegative) {
                                if (mult == 1) {
                                    tr(language, "Abstinente Tage / Jahr", "სუფთა დღეები წელიწადში", "每年保持天数", "Clean days per year", "Jours réussis / an")
                                } else {
                                    tr(language, "Abstinente Tage / $mult Jahre", "სუფთა დღეები $mult წელიწადში", "每 $mult 年保持天数", "Clean days per $mult years", "Jours réussis / $mult ans")
                                }
                            } else {
                                if (mult == 1) {
                                    tr(language, "Aktive Tage / Jahr", "აქტიური დღეები წელიწადში", "每年活跃天数", "Active days per year", "Jours actifs / an")
                                } else {
                                    tr(language, "Aktive Tage / $mult Jahre", "აქტიური დღეები $mult წელიწადში", "每 $mult 年活跃天数", "Active days per $mult years", "Jours actifs / $mult ans")
                                }
                            },
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = yearInputStr,
                            onValueChange = { input ->
                                yearInputStr = input
                                val parsed = input.toIntOrNull()
                                if (parsed != null && parsed in 1..maxDays) {
                                    onTargetDaysPerYearChange(parsed)
                                }
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = FrequencyDisplayFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = FrequencyShapes.InputShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = palette.inputBg,
                                unfocusedContainerColor = palette.inputBg,
                                focusedBorderColor = effectiveAccent,
                                unfocusedBorderColor = palette.border,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .width(92.dp)
                                .height(48.dp)
                                .testTag("periodic_year_input")
                        )
                    }

                    FrequencySlider(
                        value = currentVal.toFloat().coerceIn(1f, maxDays.toFloat()),
                        onValueChange = {
                            val intVal = it.toInt().coerceIn(1, maxDays)
                            yearInputStr = intVal.toString()
                            onTargetDaysPerYearChange(intVal)
                        },
                        valueRange = 1f..maxDays.toFloat(),
                        accentColor = activeColor,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "periodic_year_slider"
                    )
                }

                "CUSTOM" -> {
                    val customUnit = packageCState?.customPeriodUnit ?: IntervalUnit.DAY
                    val customAmount = (packageCState?.customPeriodAmount ?: 14).coerceIn(1, customUnit.maxAmount)
                    val maxDays = HabitSchedulePackageCHelper.maxTargetDays(customAmount, customUnit)
                    val currentVal = (packageCState?.customPeriodTarget ?: 5).coerceIn(1, maxDays)

                    var amountInputStr by remember(customAmount, customUnit) { mutableStateOf(customAmount.toString()) }
                    var targetInputStr by remember(currentVal) { mutableStateOf(currentVal.toString()) }

                    Text(
                        text = tr(language, "Eigener Zeitraum:", "საკუთარი პერიოდი:", "自定义周期长度：", "Custom timeframe:", "Période personnalisée :"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )

                    NumericStepperField(
                        valueText = amountInputStr,
                        onValueTextChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(3)
                            amountInputStr = digits
                            digits.toIntOrNull()?.let { parsed ->
                                if (parsed >= 1) packageCState?.updateCustomPeriodAmount(parsed)
                            }
                        },
                        onDecrement = {
                            val next = (customAmount - 1).coerceAtLeast(1)
                            amountInputStr = next.toString()
                            packageCState?.updateCustomPeriodAmount(next)
                        },
                        onIncrement = {
                            val next = (customAmount + 1).coerceAtMost(customUnit.maxAmount)
                            amountInputStr = next.toString()
                            packageCState?.updateCustomPeriodAmount(next)
                        },
                        canDecrement = customAmount > 1,
                        canIncrement = customAmount < customUnit.maxAmount,
                        suffixLabel = HabitSchedulePatternHelper.formatIntervalUnitLabel(customUnit, customAmount, language, short = false),
                        accentColor = effectiveAccent,
                        testTagPrefix = "custom_period_amount",
                        language = language
                    )

                    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
                    val selectedRim = if (isEInk) {
                        lerp(effectiveAccent, Color.Black, 0.35f)
                    } else {
                        lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(FrequencyShapes.ControlShape)
                            .background(palette.inputBg)
                            .border(if (isEInk) 1.5.dp else 1.dp, borderColor, FrequencyShapes.ControlShape)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IntervalUnit.entries.forEach { u ->
                            val isSel = customUnit == u
                            val uLabel = HabitSchedulePatternHelper.formatIntervalUnitLabel(u, 1, language, short = true)
                                .replaceFirstChar { it.uppercase() }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSel) effectiveAccent else Color.Transparent)
                                    .then(
                                        if (isSel) Modifier.border(if (isEInk) 1.5.dp else 1.dp, selectedRim, RoundedCornerShape(10.dp)) else Modifier
                                    )
                                    .clickable { packageCState?.updateCustomPeriodUnit(u) }
                                    .padding(vertical = 8.dp)
                                    .testTag("custom_period_unit_${u.code}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = uLabel,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSel) onAccent else if (isEInk) TextPrimary else TextPrimary.copy(alpha = 0.84f),
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val unitText = HabitSchedulePatternHelper.formatIntervalUnitLabel(customUnit, customAmount, language, short = false)
                        Text(
                            text = if (isNegative) {
                                tr(
                                    language,
                                    "Abstinente Tage / $customAmount $unitText",
                                    "სუფთა დღეები / $customAmount $unitText",
                                    "每 $customAmount $unitText 保持天数",
                                    "Clean days per $customAmount $unitText",
                                    "Jours réussis / $customAmount $unitText"
                                )
                            } else {
                                tr(
                                    language,
                                    "Aktive Tage / $customAmount $unitText",
                                    "აქტიური დღეები / $customAmount $unitText",
                                    "每 $customAmount $unitText 活跃天数",
                                    "Active days per $customAmount $unitText",
                                    "Jours actifs / $customAmount $unitText"
                                )
                            },
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )

                        if (maxDays > 30) {
                            OutlinedTextField(
                                value = targetInputStr,
                                onValueChange = { input ->
                                    targetInputStr = input
                                    val parsed = input.toIntOrNull()
                                    if (parsed != null && parsed in 1..maxDays) {
                                        packageCState?.updateCustomPeriodTarget(parsed)
                                    }
                                },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = FrequencyShapes.InputShape,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = palette.inputBg,
                                    unfocusedContainerColor = palette.inputBg,
                                    focusedBorderColor = effectiveAccent,
                                    unfocusedBorderColor = palette.border,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier
                                    .width(88.dp)
                                    .height(48.dp)
                                    .testTag("custom_period_target_input")
                            )
                        } else {
                            Surface(
                                shape = FrequencyShapes.ChipShape,
                                color = effectiveAccent.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, effectiveAccent.copy(alpha = if (isEInk) 0.70f else 0.45f))
                            ) {
                                Text(
                                    text = "$currentVal / $maxDays",
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.accentLuminous,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    FrequencySlider(
                        value = currentVal.toFloat().coerceIn(1f, maxDays.toFloat().coerceAtLeast(2f)),
                        onValueChange = {
                            val intVal = it.toInt().coerceIn(1, maxDays)
                            targetInputStr = intVal.toString()
                            packageCState?.updateCustomPeriodTarget(intVal)
                        },
                        valueRange = 1f..maxDays.toFloat().coerceAtLeast(2f),
                        steps = if (maxDays in 3..30) maxDays - 2 else 0,
                        accentColor = activeColor,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "custom_period_target_slider"
                    )
                }
            }
        }
    }
}
