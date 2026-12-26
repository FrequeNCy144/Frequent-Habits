package com.example.ui.dialogs

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PendingCatchUpEntry
import com.example.getLocalizedUnit
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.theme.*
import com.frequent.habits.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
internal fun CatchUpDateHeader(
    dateStr: String,
    count: Int,
    today: LocalDate,
    windowDays: Int,
    language: String,
    amberTint: Color,
    palette: FrequencyPalette,
    entries: List<PendingCatchUpEntry> = emptyList(),
    onNavigateToDate: ((String) -> Unit)? = null
) {
    val isEInk = palette.isEInk
    val (exactDate, relativeDate) = remember(dateStr, today, language) {
        formatCatchUpDateParts(dateStr, today, language)
    }
    val daysLeft = remember(dateStr, today, windowDays, entries) {
        try {
            com.example.data.minDaysUntilExpiryForDate(entries, dateStr, today, windowDays)
        } catch (_: Exception) {
            Int.MAX_VALUE
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(amberTint, CircleShape)
        )
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = exactDate,
                style = MaterialTheme.typography.labelLarge,
                fontFamily = FrequencyDisplayFontFamily,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            if (relativeDate != null) {
                Text(
                    text = "($relativeDate)",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FrequencyBodyFontFamily,
                    color = palette.mutedMeta,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = "· $count",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FrequencyDisplayFontFamily,
                color = palette.mutedMeta,
                fontWeight = FontWeight.SemiBold
            )
            if (daysLeft <= 2) {
                val urgentColor = if (daysLeft == 1) FailedRed else amberTint
                val urgentLabel = if (daysLeft == 1) {
                    tr(language, "Noch 1 Tag", "1 დღე დარჩა", "还剩1天", "1 day left", "1 jour restant")
                } else {
                    tr(language, "Noch 2 Tage", "2 დღე დარჩა", "还剩2天", "2 days left", "2 jours restants")
                }
                Surface(
                    shape = FrequencyShapes.ChipShape,
                    color = if (isEInk) palette.cardBg else urgentColor.copy(alpha = 0.14f),
                    border = BorderStroke(if (isEInk) 1.2.dp else 1.dp, urgentColor.copy(alpha = if (isEInk) 0.85f else 0.40f))
                ) {
                    Text(
                        text = urgentLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FrequencyDisplayFontFamily,
                        color = urgentColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        if (onNavigateToDate != null) {
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val arrowOffsetX by animateDpAsState(
                targetValue = if (isPressed && !isEInk) 5.dp else 0.dp,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                label = "catch_up_arrow_offset"
            )
            val arrowScale by animateFloatAsState(
                targetValue = if (isPressed && !isEInk) 1.18f else 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                label = "catch_up_arrow_scale"
            )

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(FrequencyShapes.ControlShape)
                    .background(if (isEInk) palette.cardBg else palette.elevatedBg, FrequencyShapes.ControlShape)
                    .border(
                        width = if (isEInk) 1.2.dp else 1.dp,
                        color = if (isPressed) palette.accentLuminous else if (isEInk) palette.border else palette.borderSubtle,
                        shape = FrequencyShapes.ControlShape
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(),
                        onClick = { onNavigateToDate(dateStr) }
                    )
                    .testTag("catch_up_jump_day_$dateStr"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = tr(language, "Zum Tag", "დღეზე", "前往该日", "Go to day", "Aller au jour"),
                    tint = if (isPressed && !isEInk) palette.accentLuminous else palette.mutedMeta,
                    modifier = Modifier
                        .offset(x = arrowOffsetX)
                        .scale(arrowScale)
                        .size(21.dp)
                )
            }
        }
    }
}

@Composable
internal fun CatchUpEntryRow(
    entry: PendingCatchUpEntry,
    language: String,
    palette: FrequencyPalette,
    canPause: Boolean = true,
    onComplete: () -> Unit,
    onRest: () -> Unit = {},
    onPause: () -> Unit = {},
    onFail: () -> Unit,
    onOpenNumericInput: () -> Unit,
    onQuickAddStep: (Float) -> Unit
) {
    val isEInk = palette.isEInk
    val isLightMode = !isEInk && !palette.isDark
    val habit = entry.habit
    val rawHabitColor = HabitIconMapping.getColor(habit.color)
    val habitColor = when {
        !isEInk -> rawHabitColor
        rawHabitColor.luminance() > 0.62f -> Color(0xFFD97706)
        else -> lerp(rawHabitColor, Color(0xFF0F172A), 0.18f)
    }
    val isNumerical = habit.type == "NUMBER" || habit.type == "NUMERICAL" || (habit.targetValue > 1f && habit.type != "BINARY")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape,
                accentTint = habitColor,
                tintStrength = 0.03f,
                borderColor = if (isEInk) palette.border else palette.borderSubtle
            )
            .testTag("catch_up_row_${habit.id}_${entry.dateStr}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(habitColor.copy(alpha = if (isEInk) 0.12f else 0.16f), CircleShape)
                        .border(1.dp, habitColor.copy(alpha = if (isEInk) 0.78f else 0.36f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = HabitIconMapping.getIcon(habit.icon),
                        contentDescription = habit.name,
                        tint = habitColor,
                        modifier = Modifier.size(17.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = habit.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = FrequencyDisplayFontFamily,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isNumerical) {
                        val curStr = if (entry.currentValue % 1f == 0f) entry.currentValue.toInt().toString() else entry.currentValue.toString()
                        val tgtStr = if (habit.targetValue % 1f == 0f) habit.targetValue.toInt().toString() else habit.targetValue.toString()
                        val unitStr = if (habit.unit.isNotBlank()) " ${getLocalizedUnit(habit.unit, language)}" else ""
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(onClick = onOpenNumericInput)
                                .padding(vertical = 2.dp, horizontal = 2.dp)
                                .testTag("catch_up_edit_${habit.id}_${entry.dateStr}")
                        ) {
                            Text(
                                text = "$curStr / $tgtStr$unitStr",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FrequencyBodyFontFamily,
                                color = habitColor,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = tr(language, "Wert eingeben", "მნიშვნელობა", "输入数值", "Enter value", "Entrer valeur"),
                                tint = habitColor.copy(alpha = 0.85f),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                if (isNumerical) {
                    val step = if (habit.clickIncrement > 0f) habit.clickIncrement else 1f
                    val stepStr = if (step % 1f == 0f) "+${step.toInt()}" else "+$step"
                    Surface(
                        shape = FrequencyShapes.ControlShape,
                        color = if (isEInk) palette.cardBg else habitColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, habitColor.copy(alpha = if (isEInk) 0.80f else 0.45f)),
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .clip(FrequencyShapes.ControlShape)
                            .clickable { onQuickAddStep(step) }
                            .testTag("catch_up_step_${habit.id}_${entry.dateStr}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stepStr,
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = FrequencyDisplayFontFamily,
                                color = habitColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
            ) {
                if (entry.isPeriodicTargetReached) {
                    val moonColor = if (isEInk || isLightMode) RestBlueLight else RestBlue
                    CatchUpCircleAction(
                        contentDescription = tr(language, "Ruhetag", "დასვენება", "休息日", "Rest day", "Jour de repos"),
                        fg = moonColor,
                        bg = if (isEInk) palette.cardBg else moonColor.copy(alpha = 0.16f),
                        border = if (isEInk) Color(0xFF047857) else SuccessGreen.copy(alpha = 0.8f),
                        iconRes = R.drawable.ic_moon,
                        onClick = onRest,
                        modifier = Modifier.testTag("catch_up_rest_${habit.id}_${entry.dateStr}")
                    )
                }

                CatchUpCircleAction(
                    contentDescription = if (canPause) {
                        tr(language, "Pause", "პაუზა", "暂停", "Pause", "Pause")
                    } else {
                        tr(language, "Keine Skip-Gutscheine verfügbar", "პაუზის კრედიტები ამოიწურა", "没有可用跳过额度", "No skip credits available", "Aucun crédit disponible")
                    },
                    fg = if (canPause) Color.White else palette.mutedMeta,
                    bg = if (canPause) HabitOrange else palette.elevatedBg,
                    border = if (!canPause) palette.borderSubtle else if (isEInk) Color(0xFFC2410C) else HabitOrange,
                    icon = if (canPause) null else Icons.Default.Lock,
                    iconRes = if (canPause) R.drawable.ic_pause else null,
                    enabled = canPause,
                    onClick = onPause,
                    modifier = Modifier.testTag("catch_up_pause_${habit.id}_${entry.dateStr}")
                )

                CatchUpCircleAction(
                    contentDescription = tr(language, "Erledigt", "შესრულებული", "完成", "Complete", "Terminer"),
                    fg = Color.White,
                    bg = if (isEInk) Color(0xFF047857) else SuccessGreen,
                    border = if (isEInk) Color(0xFF047857) else SuccessGreen,
                    icon = Icons.Default.Check,
                    onClick = onComplete,
                    modifier = Modifier.testTag("catch_up_complete_${habit.id}_${entry.dateStr}")
                )

                CatchUpCircleAction(
                    contentDescription = tr(language, "Gescheitert", "ჩავარდნა", "未达成", "Failed", "Échoué"),
                    fg = Color.White,
                    bg = FailedRed,
                    border = FailedRed,
                    icon = Icons.Default.Close,
                    onClick = onFail,
                    modifier = Modifier.testTag("catch_up_fail_${habit.id}_${entry.dateStr}")
                )
            }
        }
    }
}

@Composable
private fun CatchUpCircleAction(
    contentDescription: String,
    fg: Color,
    bg: Color,
    border: Color,
    icon: ImageVector? = null,
    iconRes: Int? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(38.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.2.dp, border, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        when {
            icon != null -> Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
            iconRes != null -> Icon(
                painter = painterResource(id = iconRes),
                contentDescription = contentDescription,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
internal fun CatchUpNumericInputDialog(
    entry: PendingCatchUpEntry,
    language: String,
    accentColor: Color,
    onDismiss: () -> Unit,
    onSave: (Float) -> Unit
) {
    val initText = if (entry.currentValue > 0f) {
        if (entry.currentValue % 1f == 0f) entry.currentValue.toInt().toString() else entry.currentValue.toString()
    } else ""
    var input by remember { mutableStateOf(initText) }
    val unitStr = if (entry.habit.unit.isNotBlank()) " (${getLocalizedUnit(entry.habit.unit, language)})" else ""

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(16.dp)
        ) { palette ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "${entry.habit.name} · ${entry.dateStr}",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FrequencyDisplayFontFamily,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.replace(',', '.') },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    label = {
                        Text(
                            text = tr(language, "Wert eingeben", "მნიშვნელობა", "输入数值", "Enter value", "Entrer valeur") + unitStr,
                            fontFamily = FrequencyBodyFontFamily
                        )
                    },
                    shape = FrequencyShapes.InputShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = palette.inputBg,
                        unfocusedContainerColor = palette.inputBg,
                        focusedBorderColor = palette.accent,
                        unfocusedBorderColor = palette.border,
                        cursorColor = palette.accent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                FrequencyDialogButtons(
                    dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                    confirmText = tr(language, "Speichern", "შენახვა", "保存", "Save", "Enregistrer"),
                    onDismiss = onDismiss,
                    onConfirm = {
                        val parsed = input.trim().toFloatOrNull()
                        if (parsed != null && parsed >= 0f) {
                            onSave(parsed)
                        } else {
                            onDismiss()
                        }
                    },
                    accentColor = accentColor
                )
            }
        }
    }
}

internal fun formatCatchUpDateParts(dateStr: String, today: LocalDate, language: String): Pair<String, String?> {
    return try {
        val date = LocalDate.parse(dateStr)
        val diff = ChronoUnit.DAYS.between(date, today)
        val loc = when (language) {
            "de" -> Locale.GERMANY
            "ka" -> Locale.forLanguageTag("ka")
            "zh" -> Locale.SIMPLIFIED_CHINESE
            "fr" -> Locale.FRANCE
            "ru" -> Locale.forLanguageTag("ru")
            else -> Locale.US
        }
        val pattern = when (language) {
            "zh" -> "yyyy年M月d日"
            "en", "ru" -> "d MMM yyyy"
            else -> "d. MMM yyyy"
        }
        val exactDate = date.format(DateTimeFormatter.ofPattern(pattern, loc))
        val relative = when {
            diff == 0L -> tr(language, "Heute", "დღეს", "今天", "Today", "Aujourd'hui")
            diff == 1L -> tr(language, "Gestern", "გუშინ", "昨天", "Yesterday", "Hier")
            diff >= 2L -> if (language == "ru") {
                val dInt = diff.toInt()
                com.example.ruPlural(dInt, "$dInt день назад", "$dInt дня назад", "$dInt дней назад")
            } else {
                tr(
                    language,
                    "vor $diff Tagen",
                    "$diff დღის წინ",
                    "${diff}天前",
                    "$diff days ago",
                    "il y a $diff j"
                )
            }
            else -> null
        }
        exactDate to relative
    } catch (_: Exception) {
        dateStr to null
    }
}

internal fun formatCatchUpDate(dateStr: String, today: LocalDate, language: String): String {
    val (exact, rel) = formatCatchUpDateParts(dateStr, today, language)
    return if (rel != null) "$exact ($rel)" else exact
}
