package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.components.AppSegmentedButton
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun HabitSpecificDaysConfigSection(
    language: String,
    specificType: String, // "WEEK", "MONTH", "YEAR"
    onSpecificTypeChange: (String) -> Unit,
    selectedWeekdays: Set<Int>, // 1..7 (Mo..So)
    onToggleWeekday: (Int) -> Unit,
    onSetWeekdays: (Set<Int>) -> Unit,
    selectedMonthDays: Set<Int>, // 1..31, 32 for "Last day of month"
    onToggleMonthDay: (Int) -> Unit,
    onSetMonthDays: (Set<Int>) -> Unit,
    selectedYearDays: Set<String>, // "MM-DD", e.g. "03-15", "12-31"
    onAddYearDay: (String) -> Unit,
    onRemoveYearDay: (String) -> Unit,
    activeColor: Color
) {
    var showYearDatePicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppCard, RoundedCornerShape(16.dp))
            .border(1.dp, AppBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Specific Type Segmented Selector: Woche | Monat | Jahr
        Text(
            text = tr(language, "Rhythmus auswählen", "აირჩიეთ რიტმი", "选择节奏类型", "Select Rhythm"),
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            fontWeight = FontWeight.SemiBold
        )

        val specificOptions = listOf(
            tr(language, "Woche", "კვირა", "周", "Week"),
            tr(language, "Monat", "თვე", "月", "Month"),
            tr(language, "Jahr", "წელი", "年", "Year")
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
            accentColor = activeColor
        )

        when (specificType) {
            "WEEK" -> {
                // Weekday Pills (Mo..So)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val daysLabels = listOf(
                        1 to tr(language, "Mo", "ორშ", "一", "Mo"),
                        2 to tr(language, "Di", "სამ", "二", "Tu"),
                        3 to tr(language, "Mi", "ოთხ", "三", "We"),
                        4 to tr(language, "Do", "ხუთ", "四", "Th"),
                        5 to tr(language, "Fr", "პარ", "五", "Fr"),
                        6 to tr(language, "Sa", "შაბ", "六", "Sa"),
                        7 to tr(language, "So", "კვი", "日", "Su")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        daysLabels.forEach { (isoDay, label) ->
                            val isSelected = selectedWeekdays.contains(isoDay)
                            Surface(
                                onClick = { onToggleWeekday(isoDay) },
                                shape = CircleShape,
                                color = if (isSelected) activeColor else ProgressTrack,
                                border = BorderStroke(1.dp, if (isSelected) activeColor else AppBorder),
                                modifier = Modifier
                                    .size(42.dp)
                                    .testTag("weekday_btn_$isoDay")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) Color.White else TextSecondary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }

            "MONTH" -> {
                // Month Day Grid (1..31)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr(language, "Tage im Monat antippen:", "აირჩიეთ თვის დღეები:", "点击选择月份日期：", "Tap days of the month:"),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    // 1..31 grid in rows of 7
                    for (row in 0..4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (col in 1..7) {
                                val dayNum = row * 7 + col
                                if (dayNum <= 31) {
                                    val isSelected = selectedMonthDays.contains(dayNum)
                                    Surface(
                                        onClick = { onToggleMonthDay(dayNum) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) activeColor else ProgressTrack,
                                        border = BorderStroke(1.dp, if (isSelected) activeColor else AppBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(34.dp)
                                            .testTag("month_day_btn_$dayNum")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$dayNum",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSelected) Color.White else TextPrimary,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // Dedicated Toggle for "Immer am letzten Tag des Monats"
                    val isLastDaySelected = selectedMonthDays.contains(32)
                    Surface(
                        onClick = { onToggleMonthDay(32) },
                        shape = RoundedCornerShape(12.dp),
                        color = ProgressTrack,
                        border = BorderStroke(1.dp, if (isLastDaySelected) activeColor else AppBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("month_day_last_day_toggle")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr(language, "Immer am letzten Tag des Monats", "ყოველთვის თვის ბოლო დღეს", "每月最后一天", "Always on last day of month"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = tr(
                                        language,
                                        "Führt das Habit am Monatsletzten aus (28./29. Feb, 30. Apr, 31. Mai etc.)",
                                        "აპლიკაცია გააქტიურებს თვის ბოლო დღეს",
                                        "在每个月的最后一天执行（如28/29日、30日、31日等）",
                                        "Executes on the last day of any month (Feb 28/29, Apr 30, May 31, etc.)"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = isLastDaySelected,
                                onCheckedChange = { onToggleMonthDay(32) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = activeColor,
                                    uncheckedThumbColor = TextSecondary,
                                    uncheckedTrackColor = AppBorder
                                )
                            )
                        }
                    }
                }
            }

            "YEAR" -> {
                // Year Date Selector (Dates in the year, e.g. "03-15", "12-31")
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr(language, "Feste Jahrestage (jährlich wiederkehrend):", "ფიქსირებული დღეები წელიწადში:", "固定年度日期（每年循环）：", "Fixed dates per year:"),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    // List of added year days
                    if (selectedYearDays.isEmpty()) {
                        Text(
                            text = tr(language, "Noch keine Tage im Jahr hinzugefügt.", "დღეები არ არის დამატებული.", "尚未添加任何年度日期。", "No year dates added yet."),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary.copy(alpha = 0.7f)
                        )
                    } else {
                        val sortedDays = selectedYearDays.sorted()
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            sortedDays.forEach { dateStr ->
                                val parts = dateStr.split("-")
                                val monthNum = parts.getOrNull(0)?.toIntOrNull() ?: 1
                                val dayNum = parts.getOrNull(1)?.toIntOrNull() ?: 1
                                val monthNames = listOf("Jan", "Feb", "Mär", "Apr", "Mai", "Jun", "Jul", "Aug", "Sep", "Okt", "Nov", "Dez")
                                val monthLabel = monthNames.getOrElse(monthNum - 1) { "$monthNum" }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ProgressTrack,
                                    border = BorderStroke(1.dp, AppBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "$dayNum. $monthLabel ($dateStr)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        IconButton(
                                            onClick = { onRemoveYearDay(dateStr) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Remove",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Button to add a date
                    Button(
                        onClick = { showYearDatePicker = true },
                        colors = ButtonDefaults.buttonColors(containerColor = activeColor.copy(alpha = 0.15f), contentColor = activeColor),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("add_year_day_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = tr(language, "Datum im Jahr hinzufügen", "თარიღის დამატება", "添加年度日期", "Add Date in Year"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showYearDatePicker) {
        HabitYearDayPickerDialog(
            language = language,
            activeColor = activeColor,
            onDismiss = { showYearDatePicker = false },
            onDateSelected = { month, day ->
                val dateStr = String.format(Locale.US, "%02d-%02d", month, day)
                onAddYearDay(dateStr)
                showYearDatePicker = false
            }
        )
    }
}

@Composable
fun HabitYearDayPickerDialog(
    language: String,
    activeColor: Color,
    onDismiss: () -> Unit,
    onDateSelected: (month: Int, day: Int) -> Unit
) {
    var selectedMonth by remember { mutableIntStateOf(1) }
    var selectedDay by remember { mutableIntStateOf(1) }

    val monthNames = listOf(
        1 to tr(language, "Jan", "იან", "1月", "Jan"),
        2 to tr(language, "Feb", "თებ", "2月", "Feb"),
        3 to tr(language, "Mär", "მარ", "3月", "Mar"),
        4 to tr(language, "Apr", "აპრ", "4月", "Apr"),
        5 to tr(language, "Mai", "მაი", "5月", "May"),
        6 to tr(language, "Jun", "ივნ", "6月", "Jun"),
        7 to tr(language, "Jul", "ივლ", "7月", "Jul"),
        8 to tr(language, "Aug", "აგვ", "8月", "Aug"),
        9 to tr(language, "Sep", "სექ", "9月", "Sep"),
        10 to tr(language, "Okt", "ოქტ", "10月", "Oct"),
        11 to tr(language, "Nov", "ნოე", "11月", "Nov"),
        12 to tr(language, "Dez", "დეკ", "12月", "Dec")
    )

    val daysInMonth = when (selectedMonth) {
        2 -> 29 // Allow Feb 29 for leap years
        4, 6, 9, 11 -> 30
        else -> 31
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppCard,
        title = {
            Text(
                text = tr(language, "Datum im Jahr auswählen", "აირჩიეთ თარიღი", "选择年度日期", "Select Date in Year"),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // 1. Month 4x3 Grid (All 12 months immediately visible with zero scrolling!)
                Text(
                    text = tr(language, "Monat wählen:", "აირჩიეთ თვე:", "选择月份：", "Select Month:"),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )

                // 3 rows of 4 columns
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
                                        color = if (isSelected) activeColor else ProgressTrack,
                                        border = BorderStroke(1.dp, if (isSelected) activeColor else AppBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(34.dp)
                                            .testTag("month_picker_btn_$monthNum")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = monthItem.second,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSelected) Color.White else TextPrimary,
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

                // 2. Day 7-column Grid (1..31)
                Text(
                    text = tr(language, "Tag wählen: $selectedDay", "აირჩიეთ დღე: $selectedDay", "选择日期：$selectedDay", "Select Day: $selectedDay"),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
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
                                        color = if (isSelected) activeColor else ProgressTrack,
                                        border = BorderStroke(1.dp, if (isSelected) activeColor else AppBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(32.dp)
                                            .testTag("day_picker_btn_$dayNum")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$dayNum",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSelected) Color.White else TextPrimary,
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
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onDateSelected(selectedMonth, selectedDay) },
                colors = ButtonDefaults.textButtonColors(contentColor = activeColor)
            ) {
                Text(tr(language, "Hinzufügen", "დამატება", "添加", "Add"), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
            ) {
                Text(tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel"))
            }
        }
    )
}
