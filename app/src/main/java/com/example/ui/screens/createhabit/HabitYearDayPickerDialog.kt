package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.tr
import com.example.ui.theme.*

@Composable
fun HabitYearDayPickerDialog(
    language: String,
    activeColor: Color,
    isEInk: Boolean = LocalEInkMode.current,
    onDismiss: () -> Unit,
    onDateSelected: (month: Int, day: Int) -> Unit
) {
    val palette = rememberFrequencyPalette(activeColor)
    var selectedMonth by remember { mutableIntStateOf(1) }
    var selectedDay by remember { mutableIntStateOf(1) }
    val borderColor = palette.border
    val effectiveAccent = activeColor
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White

    val monthNames = listOf(
        1 to tr(language, "Jan", "იან", "1月", "Jan", "Jan"),
        2 to tr(language, "Feb", "თებ", "2月", "Feb", "Fév"),
        3 to tr(language, "Mär", "მარ", "3月", "Mar", "Mar"),
        4 to tr(language, "Apr", "აპრ", "4月", "Apr", "Avr"),
        5 to tr(language, "Mai", "მაი", "5月", "May", "Mai"),
        6 to tr(language, "Jun", "ივნ", "6月", "Jun", "Juin"),
        7 to tr(language, "Jul", "ივლ", "7月", "Jul", "Juil"),
        8 to tr(language, "Aug", "აგვ", "8月", "Aug", "Août"),
        9 to tr(language, "Sep", "სექ", "9月", "Sep", "Sep"),
        10 to tr(language, "Okt", "ოქტ", "10月", "Oct", "Oct"),
        11 to tr(language, "Nov", "ნოე", "11月", "Nov", "Nov"),
        12 to tr(language, "Dez", "დეკ", "12月", "Dec", "Déc")
    )

    val daysInMonth = when (selectedMonth) {
        2 -> 29
        4, 6, 9, 11 -> 30
        else -> 31
    }

    Dialog(onDismissRequest = onDismiss) {
        FrequencyDialogSurface(
            accentColor = activeColor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                Text(
                    text = tr(
                        language,
                        "Datum im Jahr auswählen",
                        "აირჩიეთ თარიღი",
                        "选择年度日期",
                        "Select Date in Year",
                        "Choisir une date dans l'année"
                    ),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = tr(language, "Monat wählen:", "აირჩიეთ თვე:", "选择月份：", "Select Month:", "Choisir le mois :"),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mutedMeta,
                    fontWeight = FontWeight.SemiBold
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (row in 0..2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (col in 1..4) {
                                val monthNum = row * 4 + col
                                val monthItem = monthNames.find { it.first == monthNum }
                                if (monthItem != null) {
                                    val isSelected = selectedMonth == monthNum
                                    Surface(
                                        onClick = {
                                            selectedMonth = monthNum
                                            val maxDays = when (monthNum) {
                                                2 -> 29
                                                4, 6, 9, 11 -> 30
                                                else -> 31
                                            }
                                            if (selectedDay > maxDays) {
                                                selectedDay = maxDays
                                            }
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) effectiveAccent else palette.elevatedBg,
                                        border = BorderStroke(1.dp, if (isSelected) effectiveAccent else borderColor),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(34.dp)
                                            .testTag("month_picker_btn_$monthNum")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = monthItem.second,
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

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = tr(
                        language,
                        "Tag wählen: $selectedDay",
                        "აირჩიეთ დღე: $selectedDay",
                        "选择日期：$selectedDay",
                        "Select Day: $selectedDay",
                        "Choisir le jour : $selectedDay"
                    ),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mutedMeta,
                    fontWeight = FontWeight.SemiBold
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (row in 0..4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (col in 1..7) {
                                val dayNum = row * 7 + col
                                if (dayNum <= daysInMonth) {
                                    val isSelected = selectedDay == dayNum
                                    Surface(
                                        onClick = { selectedDay = dayNum },
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isSelected) effectiveAccent else palette.elevatedBg,
                                        border = BorderStroke(1.dp, if (isSelected) effectiveAccent else borderColor),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(32.dp)
                                            .testTag("day_picker_btn_$dayNum")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$dayNum",
                                                fontFamily = FrequencyDisplayFontFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSelected) onAccent else TextPrimary,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                FrequencyDialogButtons(
                    dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                    confirmText = tr(language, "Hinzufügen", "დამატება", "添加", "Add", "Ajouter"),
                    onDismiss = onDismiss,
                    onConfirm = { onDateSelected(selectedMonth, selectedDay) },
                    accentColor = activeColor
                )
            }
        }
    }
}
