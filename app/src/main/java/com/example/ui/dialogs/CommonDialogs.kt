package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.EffectiveDateHelper
import com.example.tr
import com.example.ui.components.AppCalendarDayStyle
import com.example.ui.components.AppMonthCalendar
import com.example.ui.theme.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SimpleDatePickerDialog(
    initialYear: Int,
    initialMonth: Int,
    initialDay: Int,
    language: String = "de",
    accentColor: Color = PrimaryViolet,
    onDateSelected: (year: Int, month: Int, day: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val effectiveAccent = palette.accent
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val today = remember { EffectiveDateHelper.today() }
    val initialDate = remember(initialYear, initialMonth, initialDay) {
        try {
            LocalDate.of(initialYear, (initialMonth + 1).coerceIn(1, 12), initialDay.coerceIn(1, 31))
        } catch (_: Exception) {
            today
        }
    }
    var selectedDate by remember(initialDate) { mutableStateOf(initialDate) }
    var displayedMonth by remember(initialDate) { mutableStateOf(YearMonth.from(initialDate)) }

    val formattedSelected = remember(selectedDate, language) {
        val locale = when (language) {
            "de" -> Locale.GERMAN
            "fr" -> Locale.FRENCH
            "zh" -> Locale.CHINESE
            "ru" -> Locale.forLanguageTag("ru")
            else -> Locale.ENGLISH
        }
        val pat = if (language == "ru") "EEE, dd MMM yyyy" else "EEE, dd. MMM yyyy"
        selectedDate.format(DateTimeFormatter.ofPattern(pat, locale))
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = palette.cardBg,
            shape = FrequencyShapes.DialogShape,
            border = BorderStroke(if (palette.isEInk) 1.5.dp else 1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(language, "Startdatum wählen", "საწყისი თარიღი", "选择开始日期", "Select Start Date", "Date de début"),
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = FrequencyDisplayFontFamily,
                            color = palette.mutedMeta,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = formattedSelected,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FrequencyDisplayFontFamily,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        onClick = {
                            selectedDate = today
                            displayedMonth = YearMonth.from(today)
                        },
                        shape = FrequencyShapes.ChipShape,
                        color = palette.elevatedBg,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.testTag("btn_datepicker_today")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(effectiveAccent, CircleShape)
                            )
                            Text(
                                text = tr(language, "Heute", "დღეს", "今天", "Today", "Aujourd'hui"),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FrequencyDisplayFontFamily,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                AppMonthCalendar(
                    displayedMonth = displayedMonth,
                    onMonthChange = { displayedMonth = it },
                    language = language,
                    todayDate = today,
                    accentColor = effectiveAccent,
                    dayStyleProvider = { date ->
                        val isSelected = date == selectedDate
                        AppCalendarDayStyle(
                            fillColor = when {
                                isSelected -> effectiveAccent
                                else -> Color.Transparent
                            },
                            borderColor = when {
                                date == today && !isSelected -> effectiveAccent.copy(alpha = 0.6f)
                                else -> Color.Transparent
                            },
                            textColor = when {
                                isSelected -> onAccent
                                else -> TextPrimary
                            },
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    onDayClick = { clicked ->
                        selectedDate = clicked
                    }
                )

                FrequencyDialogButtons(
                    dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                    confirmText = tr(language, "Übernehmen", "არჩევა", "确定", "Select", "Valider"),
                    onDismiss = onDismiss,
                    onConfirm = {
                        onDateSelected(selectedDate.year, selectedDate.monthValue - 1, selectedDate.dayOfMonth)
                        onDismiss()
                    },
                    accentColor = accentColor,
                    confirmTestTag = "btn_datepicker_confirm"
                )
            }
        }
    }
}

@Composable
fun ExplanationDialog(
    title: String,
    explanation: String,
    language: String = "en",
    accentColor: Color = PrimaryViolet,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            shape = FrequencyShapes.DialogShape,
            modifier = Modifier.fillMaxWidth()
        ) { palette ->
            val iconTint = palette.accentLuminous
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = palette.accent.copy(alpha = if (palette.isEInk) 0.12f else 0.16f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(color = palette.borderSubtle)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FrequencyBodyFontFamily,
                        color = TextSecondary,
                        lineHeight = 20.sp
                    )
                }

                FrequencyPrimaryButton(
                    text = tr(language, "Verstanden", "კარგი", "好的", "OK", "OK"),
                    onClick = onDismiss,
                    accentColor = accentColor,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "btn_explanation_ok"
                )
            }
        }
    }
}

@Composable
fun ExplanationDialog(
    title: String,
    explanation: String,
    onDismiss: () -> Unit
) {
    ExplanationDialog(
        title = title,
        explanation = explanation,
        language = "en",
        accentColor = PrimaryViolet,
        onDismiss = onDismiss
    )
}
