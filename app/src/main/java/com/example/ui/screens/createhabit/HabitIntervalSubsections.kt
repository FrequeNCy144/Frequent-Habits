package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HabitSchedulePatternHelper
import com.example.data.IntervalUnit
import com.example.tr
import com.example.ui.components.AppSegmentedButton
import com.example.ui.components.InfoIconButton
import com.example.ui.theme.*

@Composable
internal fun IntervalAmountAndUnitCard(
    language: String,
    intervalAmount: Int,
    onIntervalAmountChange: (Int) -> Unit,
    intervalUnit: IntervalUnit,
    onIntervalUnitChange: (IntervalUnit) -> Unit,
    isFlexibleInterval: Boolean?,
    activeColor: Color,
    isNegative: Boolean,
    weekdays: Set<Int> = emptySet(),
    monthSpec: com.example.data.MonthSpecificSpec? = null,
    onShowInfoDialog: (String, String) -> Unit = { _, _ -> }
) {
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val cardAccent = if (isNegative) HabitOrange else activeColor

    var amountText by remember(intervalAmount, intervalUnit) {
        mutableStateOf(intervalAmount.toString())
    }

    Surface(
        shape = FrequencyShapes.ControlShape,
        color = palette.elevatedBg,
        border = BorderStroke(if (isEInk) 1.2.dp else 1.dp, palette.border),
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
                    text = if (isNegative) {
                        tr(language, "Mindestpause zwischen Vorfällen", "მინიმალური ინტერვალი", "两次之间最少间隔", "Minimum break between", "Pause minimale entre")
                    } else {
                        tr(language, "Wiederholungs-Intervall", "განმეორების ინტერვალი", "重复间隔", "Repeat interval", "Intervalle de répétition")
                    },
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                InfoIconButton(
                    title = tr(language, "Wiederholungs-Intervall", "განმეორების ინტერვალი", "重复间隔", "Repeat interval", "Intervalle de répétition"),
                    explanation = tr(
                        language,
                        "Lege den Abstand zwischen zwei Terminen fest (z. B. alle 3 Tage, alle 2 Wochen oder alle 6 Monate).\n\nKürzere Monate werden automatisch aufs Monatsende angepasst (z. B. 31. ➔ 28. Feb, danach wieder 31.).",
                        "განსაზღვრეთ ინტერვალი ორ შესრულებას შორის.\n\nმოკლე თვეები ავტომატურად მოერგება თვის ბოლო დღეს.",
                        "设置两次执行之间的间隔（例如每3天、每2周或每6个月）。\n\n较短月份将自动顺应月末（如 31 日 ➔ 2 月 28 日，下月恢复 31 日）。",
                        "Set the cadence between occurrences (e.g. every 3 days, 2 weeks, or 6 months).\n\nShorter months adjust to month-end automatically (e.g. Jan 31 ➔ Feb 28, then Mar 31).",
                        "Définissez l'espacement entre deux occurrences (ex. tous les 3 jours ou 2 semaines).\n\nLes mois plus courts s'ajustent automatiquement en fin de mois (ex. 31 ➔ 28 fév, puis 31)."
                    ),
                    onClick = onShowInfoDialog,
                    accentColor = cardAccent
                )
            }

            NumericStepperField(
                valueText = amountText,
                onValueTextChange = { raw ->
                    val digitsOnly = raw.filter { it.isDigit() }.take(3)
                    amountText = digitsOnly
                    digitsOnly.toIntOrNull()?.let { parsed ->
                        if (parsed >= 1) {
                            onIntervalAmountChange(parsed.coerceIn(1, intervalUnit.maxAmount))
                        }
                    }
                },
                onDecrement = {
                    val next = (intervalAmount - 1).coerceAtLeast(1)
                    amountText = next.toString()
                    onIntervalAmountChange(next)
                },
                onIncrement = {
                    val next = (intervalAmount + 1).coerceAtMost(intervalUnit.maxAmount)
                    amountText = next.toString()
                    onIntervalAmountChange(next)
                },
                canDecrement = intervalAmount > 1,
                canIncrement = intervalAmount < intervalUnit.maxAmount,
                suffixLabel = HabitSchedulePatternHelper.formatIntervalUnitLabel(intervalUnit, intervalAmount, language),
                accentColor = cardAccent,
                testTagPrefix = "interval_amount",
                language = language
            )

            // Unified Segmented Unit Switcher (Tag | Woche | Monat | Jahr)
            AppSegmentedButton(
                options = IntervalUnit.entries.map { unit ->
                    HabitSchedulePatternHelper.formatIntervalUnitLabel(unit, 1, language)
                        .replaceFirstChar { it.uppercase() }
                },
                selectedIndex = IntervalUnit.entries.indexOf(intervalUnit).coerceAtLeast(0),
                onOptionSelected = { idx ->
                    IntervalUnit.entries.getOrNull(idx)?.let(onIntervalUnitChange)
                },
                accentColor = cardAccent,
                testTagPrefix = "interval_unit"
            )
        }
    }
}

@Composable
internal fun IntervalActiveRestCycleCard(
    language: String,
    activeDays: Int,
    onActiveDaysChange: (Int) -> Unit,
    restDays: Int,
    onRestDaysChange: (Int) -> Unit,
    activeColor: Color,
    isNegative: Boolean,
    onShowInfoDialog: (String, String) -> Unit = { _, _ -> }
) {
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val cardAccent = if (isNegative) HabitOrange else activeColor

    var activeText by remember(activeDays) { mutableStateOf(activeDays.toString()) }
    var restText by remember(restDays) { mutableStateOf(restDays.toString()) }

    Surface(
        shape = FrequencyShapes.ControlShape,
        color = palette.elevatedBg,
        border = BorderStroke(if (isEInk) 1.2.dp else 1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr(language, "Aktiv / Pause Zyklus", "აქტიური / პაუზა ციკლი", "连续 / 休息循环", "Active / Rest Cycle", "Cycle Actif / Repos"),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                InfoIconButton(
                    title = tr(language, "Aktiv / Pause Zyklus", "აქტიური / პაუზა ციკლი", "连续 / 休息循环", "Active / Rest Cycle", "Cycle Actif / Repos"),
                    explanation = tr(
                        language,
                        "Wechselt automatisch zwischen aktiven Tagen und Ruhetagen (z. B. 5 Tage aktiv, 2 Tage Pause).\n\nIn der Pause wird das Habit ausgeblendet. Ruhetage unterbrechen deine Serie nicht.",
                        "ავტომატურად ცვლის აქტიურ და დასვენების დღეებს.\n\nდასვენების დღეებში ჩვევა დამალულია და სერია არ წყდება.",
                        "在连续执行天数与休息天数之间自动交替。\n\n休息日期间将自动跳过并隐藏，不会中断你的连续记录。",
                        "Alternates automatically between active days and rest days.\n\nRest days stay neutral & hidden without breaking your streak.",
                        "Alterne automatiquement entre jours actifs et jours de repos.\n\nLes jours de repos restent neutres et masqués sans casser la série."
                    ),
                    onClick = onShowInfoDialog,
                    accentColor = cardAccent
                )
            }

            // Clean side-by-side layout for Active Days and Rest Days
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = tr(language, "Aktive Tage", "აქტიური დღეები", "连续执行天数", "Active days", "Jours actifs"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.mutedMeta,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    NumericStepperField(
                        valueText = activeText,
                        onValueTextChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(2)
                            activeText = digits
                            digits.toIntOrNull()?.let { parsed ->
                                if (parsed >= 1) onActiveDaysChange(parsed.coerceIn(1, 90))
                            }
                        },
                        onDecrement = {
                            val next = (activeDays - 1).coerceAtLeast(1)
                            activeText = next.toString()
                            onActiveDaysChange(next)
                        },
                        onIncrement = {
                            val next = (activeDays + 1).coerceAtMost(90)
                            activeText = next.toString()
                            onActiveDaysChange(next)
                        },
                        canDecrement = activeDays > 1,
                        canIncrement = activeDays < 90,
                        suffixLabel = null,
                        accentColor = cardAccent,
                        testTagPrefix = "cycle_active",
                        language = language
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = tr(language, "Pausentage (Ruhetage)", "დასვენების დღეები", "休息天数", "Rest days", "Jours de repos"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.mutedMeta,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    NumericStepperField(
                        valueText = restText,
                        onValueTextChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(2)
                            restText = digits
                            digits.toIntOrNull()?.let { parsed ->
                                if (parsed >= 1) onRestDaysChange(parsed.coerceIn(1, 90))
                            }
                        },
                        onDecrement = {
                            val next = (restDays - 1).coerceAtLeast(1)
                            restText = next.toString()
                            onRestDaysChange(next)
                        },
                        onIncrement = {
                            val next = (restDays + 1).coerceAtMost(90)
                            restText = next.toString()
                            onRestDaysChange(next)
                        },
                        canDecrement = restDays > 1,
                        canIncrement = restDays < 90,
                        suffixLabel = null,
                        accentColor = cardAccent,
                        testTagPrefix = "cycle_rest",
                        language = language
                    )
                }
            }

            // Visual cycle blocks preview (max 14 pills)
            val totalCycle = activeDays + restDays
            val previewTotal = totalCycle.coerceAtMost(14)
            val shownActive = ((activeDays.toFloat() / totalCycle.toFloat()) * previewTotal)
                .toInt()
                .coerceIn(1, (previewTotal - if (restDays > 0) 1 else 0).coerceAtLeast(1))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (idx in 0 until previewTotal) {
                    val isActiveBlock = idx < shownActive
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isActiveBlock) cardAccent else palette.inputBg)
                            .border(
                                width = 1.dp,
                                color = if (isActiveBlock) cardAccent else palette.border,
                                shape = RoundedCornerShape(4.dp)
                            )
                    )
                }
            }
        }
    }
}

/**
 * Single cohesive `palette.inputBg` stepper capsule used across Rhythm & Periodic cards:
 * `-`, centered numeric field (+ optional unit suffix), and `+` share the exact same background & hairline border.
 */
@Composable
internal fun NumericStepperField(
    valueText: String,
    onValueTextChange: (String) -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    canDecrement: Boolean,
    canIncrement: Boolean,
    suffixLabel: String?,
    accentColor: Color,
    testTagPrefix: String,
    language: String,
    modifier: Modifier = Modifier
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk

    Surface(
        shape = FrequencyShapes.ControlShape,
        color = palette.inputBg,
        border = BorderStroke(if (isEInk) 1.25.dp else 1.dp, palette.border),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .width(46.dp)
                    .fillMaxHeight()
                    .clickable(
                        enabled = canDecrement,
                        role = Role.Button,
                        onClick = onDecrement
                    )
                    .testTag("${testTagPrefix}_minus"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = tr(language, "Verringern", "შემცირება", "减少", "Decrease", "Diminuer"),
                    tint = if (canDecrement) TextPrimary else palette.mutedMeta.copy(alpha = 0.38f),
                    modifier = Modifier.size(18.dp)
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .padding(vertical = 10.dp)
                    .background(palette.borderSubtle)
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                BasicTextField(
                    value = valueText,
                    onValueChange = onValueTextChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FrequencyDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        textAlign = if (suffixLabel.isNullOrBlank()) TextAlign.Center else TextAlign.End
                    ),
                    cursorBrush = SolidColor(palette.accentLuminous),
                    modifier = Modifier
                        .widthIn(min = 24.dp, max = 56.dp)
                        .testTag("${testTagPrefix}_input")
                )
                if (!suffixLabel.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = suffixLabel,
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.mutedMeta,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .padding(vertical = 10.dp)
                    .background(palette.borderSubtle)
            )

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .width(46.dp)
                    .fillMaxHeight()
                    .clickable(
                        enabled = canIncrement,
                        role = Role.Button,
                        onClick = onIncrement
                    )
                    .testTag("${testTagPrefix}_plus"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = tr(language, "Erhöhen", "გაზრდა", "增加", "Increase", "Augmenter"),
                    tint = if (canIncrement) TextPrimary else palette.mutedMeta.copy(alpha = 0.38f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
