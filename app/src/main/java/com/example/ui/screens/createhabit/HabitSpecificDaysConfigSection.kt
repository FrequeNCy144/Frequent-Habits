package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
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
    selectedMonthDays: Set<Int>, // 1..31, 32 for "Last day of month"
    onToggleMonthDay: (Int) -> Unit,
    selectedYearDays: Set<String>, // "MM-DD", e.g. "03-15", "12-31"
    onAddYearDay: (String) -> Unit,
    onRemoveYearDay: (String) -> Unit,
    activeColor: Color,
    showPeriodSwitcher: Boolean = true
) {
    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else activeColor
    val containerColor = if (isEInk) AppCard else ProgressTrack.copy(alpha = 0.55f)
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder
    var showYearDatePicker by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(if (isEInk) 1.2.dp else 1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (showPeriodSwitcher) {
                Text(
                    text = tr(language, "Rhythmus auswählen", "აირჩიეთ რიტმი", "选择节奏类型", "Select Rhythm", "Choisir le rythme"),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )

                val specificOptions = listOf(
                    tr(language, "Woche", "კვირა", "周", "Week", "Semaine"),
                    tr(language, "Monat", "თვე", "月", "Month", "Mois"),
                    tr(language, "Jahr", "წელი", "年", "Year", "Année")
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
                    accentColor = effectiveAccent
                )
            }

            when (specificType) {
                "WEEK" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = tr(
                                language,
                                "Wochentage auswählen:",
                                "აირჩიეთ კვირის დღეები:",
                                "选择每周固定日：",
                                "Select weekdays:",
                                "Jours de la semaine :"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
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
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            daysLabels.forEach { (isoDay, label) ->
                                val isSelected = selectedWeekdays.contains(isoDay)
                                Surface(
                                    onClick = { onToggleWeekday(isoDay) },
                                    shape = CircleShape,
                                    color = when {
                                        isSelected && isEInk -> Color(0xFF111115)
                                        isSelected -> effectiveAccent
                                        else -> AppCard
                                    },
                                    border = BorderStroke(1.dp, if (isSelected) effectiveAccent else borderColor),
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .testTag("weekday_btn_$isoDay")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isSelected) Color.White else TextSecondary,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "MONTH" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = tr(
                                language,
                                "Tage im Monat antippen:",
                                "აირჩიეთ თვის დღეები:",
                                "点击选择月份日期：",
                                "Tap days of the month:",
                                "Touchez les jours du mois :"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )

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
                                            color = when {
                                                isSelected && isEInk -> Color(0xFF111115)
                                                isSelected -> effectiveAccent
                                                else -> AppCard
                                            },
                                            border = BorderStroke(1.dp, if (isSelected) effectiveAccent else borderColor),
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

                        val isLastDaySelected = selectedMonthDays.contains(32)
                        Surface(
                            onClick = { onToggleMonthDay(32) },
                            shape = RoundedCornerShape(12.dp),
                            color = AppCard,
                            border = BorderStroke(1.dp, if (isLastDaySelected) effectiveAccent else borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("month_day_last_day_toggle")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tr(
                                            language,
                                            "Immer am letzten Tag des Monats",
                                            "ყოველთვის თვის ბოლო დღეს",
                                            "每月最后一天",
                                            "Always on last day of month",
                                            "Toujours le dernier jour du mois"
                                        ),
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
                                            "Executes on the last day of any month (Feb 28/29, Apr 30, May 31, etc.)",
                                            "S'active le dernier jour de chaque mois (28/29 fév, 30 avr, 31 mai, etc.)"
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
                                        checkedTrackColor = effectiveAccent,
                                        uncheckedThumbColor = TextSecondary,
                                        uncheckedTrackColor = borderColor
                                    )
                                )
                            }
                        }
                    }
                }

                "YEAR" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = tr(
                                language,
                                "Feste Jahrestage (jährlich wiederkehrend):",
                                "ფიქსირებული დღეები წელიწადში:",
                                "固定年度日期（每年循环）：",
                                "Fixed dates per year:",
                                "Dates fixes par an :"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )

                        if (selectedYearDays.isEmpty()) {
                            Text(
                                text = tr(
                                    language,
                                    "Noch keine Tage im Jahr hinzugefügt.",
                                    "დღეები არ არის დამატებული.",
                                    "尚未添加任何年度日期。",
                                    "No year dates added yet.",
                                    "Aucune date ajoutée pour l'instant."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary.copy(alpha = 0.75f)
                            )
                        } else {
                            val sortedDays = selectedYearDays.sorted()
                            val monthNames = listOf(
                                tr(language, "Jan", "იან", "1月", "Jan", "Jan"),
                                tr(language, "Feb", "თებ", "2月", "Feb", "Fév"),
                                tr(language, "Mär", "მარ", "3月", "Mar", "Mar"),
                                tr(language, "Apr", "აპრ", "4月", "Apr", "Avr"),
                                tr(language, "Mai", "მაი", "5月", "May", "Mai"),
                                tr(language, "Jun", "ივნ", "6月", "Jun", "Juin"),
                                tr(language, "Jul", "ივლ", "7月", "Jul", "Juil"),
                                tr(language, "Aug", "აგვ", "8月", "Aug", "Août"),
                                tr(language, "Sep", "სექ", "9月", "Sep", "Sep"),
                                tr(language, "Okt", "ოქტ", "10月", "Oct", "Oct"),
                                tr(language, "Nov", "ნოე", "11月", "Nov", "Nov"),
                                tr(language, "Dez", "დეკ", "12月", "Dec", "Déc")
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                sortedDays.forEach { dateStr ->
                                    val parts = dateStr.split("-")
                                    val monthNum = parts.getOrNull(0)?.toIntOrNull() ?: 1
                                    val dayNum = parts.getOrNull(1)?.toIntOrNull() ?: 1
                                    val monthLabel = monthNames.getOrElse(monthNum - 1) { "$monthNum" }

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = AppCard,
                                        border = BorderStroke(1.dp, borderColor),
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
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = tr(language, "Entfernen", "წაშლა", "删除", "Remove", "Supprimer"),
                                                    tint = TextSecondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { showYearDatePicker = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isEInk) Color(0xFF111115) else effectiveAccent.copy(alpha = 0.15f),
                                contentColor = if (isEInk) Color.White else effectiveAccent
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 44.dp)
                                .testTag("add_year_day_button")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr(
                                    language,
                                    "Datum im Jahr hinzufügen",
                                    "თარიღის დამატება",
                                    "添加年度日期",
                                    "Add Date in Year",
                                    "Ajouter une date"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showYearDatePicker) {
        HabitYearDayPickerDialog(
            language = language,
            activeColor = effectiveAccent,
            isEInk = isEInk,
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
    isEInk: Boolean = LocalEInkMode.current,
    onDismiss: () -> Unit,
    onDateSelected: (month: Int, day: Int) -> Unit
) {
    var selectedMonth by remember { mutableIntStateOf(1) }
    var selectedDay by remember { mutableIntStateOf(1) }
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder
    val effectiveAccent = if (isEInk) Color(0xFF111115) else activeColor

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

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppCard,
        title = {
            Text(
                text = tr(
                    language,
                    "Datum im Jahr auswählen",
                    "აირჩიეთ თარიღი",
                    "选择年度日期",
                    "Select Date in Year",
                    "Choisir une date dans l'année"
                ),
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
                Text(
                    text = tr(language, "Monat wählen:", "აირჩიეთ თვე:", "选择月份：", "Select Month:", "Choisir le mois :"),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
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
                                        color = if (isSelected) effectiveAccent else ProgressTrack,
                                        border = BorderStroke(1.dp, if (isSelected) effectiveAccent else borderColor),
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

                Text(
                    text = tr(
                        language,
                        "Tag wählen: $selectedDay",
                        "აირჩიეთ დღე: $selectedDay",
                        "选择日期：$selectedDay",
                        "Select Day: $selectedDay",
                        "Choisir le jour : $selectedDay"
                    ),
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
                                        color = if (isSelected) effectiveAccent else ProgressTrack,
                                        border = BorderStroke(1.dp, if (isSelected) effectiveAccent else borderColor),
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
                colors = ButtonDefaults.textButtonColors(contentColor = effectiveAccent)
            ) {
                Text(tr(language, "Hinzufügen", "დამატება", "添加", "Add", "Ajouter"), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
            ) {
                Text(tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"))
            }
        }
    )
}
