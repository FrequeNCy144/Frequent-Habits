package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.data.HabitSchedulePackageBHelper
import com.example.data.HabitSchedulePatternHelper
import com.example.data.MonthOrdinal
import com.example.data.YearRelativeRule
import com.example.tr
import com.example.ui.theme.*

@Composable
fun HabitYearRelativeRulePickerDialog(
    language: String,
    activeColor: Color,
    isEInk: Boolean,
    onDismiss: () -> Unit,
    onRuleSelected: (YearRelativeRule) -> Unit
) {
    val palette = rememberFrequencyPalette(activeColor)
    val effectiveAccent = activeColor
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val borderColor = palette.border

    var selectedMonth by remember { mutableIntStateOf(5) } // May default
    var selectedOrdinal by remember { mutableStateOf(MonthOrdinal.SECOND) }
    var selectedWeekday by remember { mutableIntStateOf(7) } // Sunday default

    val currentRule = remember(selectedMonth, selectedOrdinal, selectedWeekday) {
        YearRelativeRule(selectedMonth, selectedOrdinal, selectedWeekday)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = palette.cardBg,
            border = BorderStroke(if (isEInk) 1.5.dp else 1.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = tr(
                        language,
                        "Relativen Jahrestag festlegen",
                        "წლიური ფარდობითი თარიღი",
                        "设置年度相对日期",
                        "Set Relative Annual Date",
                        "Date annuelle relative"
                    ),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                // Live Preview
                Surface(
                    shape = FrequencyShapes.ControlShape,
                    color = palette.elevatedBg,
                    border = BorderStroke(1.dp, effectiveAccent.copy(alpha = if (isEInk) 0.7f else 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = tr(language, "Vorschau:", "გადახედვა:", "预览：", "Preview:", "Aperçu :"),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.mutedMeta
                        )
                        Text(
                            text = HabitSchedulePackageBHelper.formatYearRelativeRule(currentRule, language),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.accentLuminous,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Step 1: Select Month (1..12)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr(language, "1. Monat wählen:", "1. აირჩიეთ თვე:", "1. 选择月份：", "1. Select Month:", "1. Choisir le mois :"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )

                    val months = (1..12).toList()
                    val chunkedMonths = months.chunked(6)
                    chunkedMonths.forEach { rowMonths ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            rowMonths.forEach { m ->
                                val isSelected = m == selectedMonth
                                val label = HabitSchedulePackageBHelper.formatMonthNameShort(m, language)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clickable { selectedMonth = m },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = FrequencyShapes.ChipShape,
                                        color = if (isSelected) effectiveAccent else palette.elevatedBg,
                                        border = BorderStroke(1.dp, if (isSelected) effectiveAccent else borderColor),
                                        modifier = Modifier.fillMaxWidth().height(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = label,
                                                fontFamily = FrequencyDisplayFontFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSelected) onAccent else TextPrimary,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Step 2: Select Ordinal (1st..5th, Last)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr(language, "2. Welcher im Monat?", "2. რომელი თვეში?", "2. 第几个？", "2. Which Occurrence?", "2. Quel ordre dans le mois ?"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )

                    val ordinals = listOf(
                        MonthOrdinal.FIRST,
                        MonthOrdinal.SECOND,
                        MonthOrdinal.THIRD,
                        MonthOrdinal.FOURTH,
                        MonthOrdinal.FIFTH,
                        MonthOrdinal.LAST
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ordinals.forEach { ord ->
                            val isSelected = ord == selectedOrdinal
                            val label = HabitSchedulePatternHelper.formatMonthOrdinalShort(ord, language)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clickable { selectedOrdinal = ord },
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = FrequencyShapes.ChipShape,
                                    color = if (isSelected) effectiveAccent else palette.elevatedBg,
                                    border = BorderStroke(1.dp, if (isSelected) effectiveAccent else borderColor),
                                    modifier = Modifier.fillMaxWidth().height(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            fontFamily = FrequencyDisplayFontFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) onAccent else TextPrimary,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Step 3: Select Weekday (Mo..So)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr(language, "3. Wochentag wählen:", "3. აირჩიეთ კვირის დღე:", "3. 选择星期几：", "3. Select Weekday:", "3. Choisir le jour :"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.labelMedium,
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
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        daysLabels.forEach { (isoDay, label) ->
                            val isSelected = isoDay == selectedWeekday
                            Surface(
                                onClick = { selectedWeekday = isoDay },
                                shape = CircleShape,
                                color = if (isSelected) effectiveAccent else palette.elevatedBg,
                                border = BorderStroke(1.dp, if (isSelected) effectiveAccent else borderColor),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .aspectRatio(1f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        fontFamily = FrequencyDisplayFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) onAccent else TextPrimary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                // Actions: Cancel / Add
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                            fontFamily = FrequencyDisplayFontFamily,
                            color = palette.mutedMeta
                        )
                    }
                    Button(
                        onClick = { onRuleSelected(currentRule) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = effectiveAccent,
                            contentColor = onAccent
                        ),
                        shape = FrequencyShapes.ControlShape,
                        modifier = Modifier.weight(1.3f).testTag("confirm_year_relative_rule_button")
                    ) {
                        Text(
                            text = tr(language, "Hinzufügen", "დამატება", "添加", "Add", "Ajouter"),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
