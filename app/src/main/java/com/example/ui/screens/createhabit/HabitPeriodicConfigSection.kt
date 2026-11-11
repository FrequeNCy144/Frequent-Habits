package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.components.AppSegmentedButton
import com.example.ui.theme.*
import com.frequent.habits.R

@Composable
fun HabitPeriodicConfigSection(
    language: String,
    periodType: String, // "WEEK", "MONTH", "YEAR"
    onPeriodTypeChange: (String) -> Unit,
    targetDaysPerWeek: Int,
    onTargetDaysPerWeekChange: (Int) -> Unit,
    targetDaysPerMonth: Int,
    onTargetDaysPerMonthChange: (Int) -> Unit,
    targetDaysPerYear: Int,
    onTargetDaysPerYearChange: (Int) -> Unit,
    periodicMode: String?, // null, "CALENDAR", "ROLLING"
    onPeriodicModeChange: (String) -> Unit,
    hasPeriodicModeError: Boolean = false,
    startDateMillis: Long = System.currentTimeMillis(),
    isNumeric: Boolean = false,
    isNegative: Boolean = false,
    isAggregateSum: Boolean = false,
    onIsAggregateSumChange: (Boolean) -> Unit = {},
    activeColor: Color,
    onShowInfoDialog: (String, String) -> Unit = { _, _ -> }
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppCard, RoundedCornerShape(16.dp))
            .border(1.dp, AppBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Period Type Segmented Selector: Woche | Monat | Jahr
        Text(
            text = tr(language, "Zeitraum auswählen", "აირჩიეთ პერიოდი", "选择周期", "Select Period"),
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            fontWeight = FontWeight.SemiBold
        )

        val periodOptions = listOf(
            tr(language, "Woche", "კვირა", "周", "Week"),
            tr(language, "Monat", "თვე", "月", "Month"),
            tr(language, "Jahr", "წელი", "年", "Year")
        )
        val selectedPeriodIndex = when (periodType) {
            "MONTH" -> 1
            "YEAR" -> 2
            else -> 0
        }

        AppSegmentedButton(
            options = periodOptions,
            selectedIndex = selectedPeriodIndex,
            onOptionSelected = { idx ->
                val chosen = when (idx) {
                    1 -> "MONTH"
                    2 -> "YEAR"
                    else -> "WEEK"
                }
                onPeriodTypeChange(chosen)
            },
            accentColor = activeColor
        )

        when (periodType) {
            "WEEK" -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isNegative) {
                                tr(language, "Abstinente Tage / Woche", "სუფთა დღეები კვირაში", "每周保持天数", "Clean days per week")
                            } else {
                                tr(language, "Aktive Tage / Woche", "აქტიური დღეები კვირაში", "每周活跃天数", "Active days per week")
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "$targetDaysPerWeek / 7",
                            style = MaterialTheme.typography.titleMedium,
                            color = activeColor,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Slider(
                        value = targetDaysPerWeek.toFloat(),
                        onValueChange = { onTargetDaysPerWeekChange(it.toInt().coerceIn(1, 7)) },
                        valueRange = 1f..7f,
                        steps = 5,
                        colors = SliderDefaults.colors(
                            thumbColor = activeColor,
                            activeTrackColor = activeColor,
                            inactiveTrackColor = ProgressTrack
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("periodic_week_slider")
                    )
                }
            }

            "MONTH" -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isNegative) {
                                tr(language, "Abstinente Tage / 30 Tage", "სუფთა დღეები 30 დღეში", "30天保持天数", "Clean days per 30 days")
                            } else {
                                tr(language, "Aktive Tage / 30 Tage", "აქტიური დღეები 30 დღეში", "30天活跃天数", "Active days per 30 days")
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "$targetDaysPerMonth / 30",
                            style = MaterialTheme.typography.titleMedium,
                            color = activeColor,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Slider(
                        value = targetDaysPerMonth.toFloat(),
                        onValueChange = { onTargetDaysPerMonthChange(it.toInt().coerceIn(1, 30)) },
                        valueRange = 1f..30f,
                        steps = 28,
                        colors = SliderDefaults.colors(
                            thumbColor = activeColor,
                            activeTrackColor = activeColor,
                            inactiveTrackColor = ProgressTrack
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("periodic_month_slider")
                    )
                }
            }

            "YEAR" -> {
                var yearInputStr by remember(targetDaysPerYear) { mutableStateOf(targetDaysPerYear.toString()) }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isNegative) {
                                tr(language, "Abstinente Tage / Jahr", "სუფთა დღეები წელიწადში", "每年保持天数", "Clean days per year")
                            } else {
                                tr(language, "Zielanzahl / Kalenderjahr", "მიზანი წელიწადში", "每年目标天数", "Target days per calendar year")
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = yearInputStr,
                            onValueChange = { input ->
                                yearInputStr = input
                                val parsed = input.toIntOrNull()
                                if (parsed != null && parsed in 1..365) {
                                    onTargetDaysPerYearChange(parsed)
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = ProgressTrack,
                                unfocusedContainerColor = ProgressTrack,
                                focusedBorderColor = activeColor,
                                unfocusedBorderColor = AppBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .width(80.dp)
                                .height(48.dp)
                                .testTag("periodic_year_input")
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Slider(
                            value = targetDaysPerYear.toFloat().coerceIn(1f, 365f),
                            onValueChange = {
                                val intVal = it.toInt().coerceIn(1, 365)
                                yearInputStr = intVal.toString()
                                onTargetDaysPerYearChange(intVal)
                            },
                            valueRange = 1f..365f,
                            colors = SliderDefaults.colors(
                                thumbColor = activeColor,
                                activeTrackColor = activeColor,
                                inactiveTrackColor = ProgressTrack
                            ),
                            modifier = Modifier.weight(1f).testTag("periodic_year_slider")
                        )
                    }
                }
            }
        }

        // Berechnungs-Rhythmus Section (Fester Kalender vs. Gleitend)
        HorizontalDivider(color = AppBorder.copy(alpha = 0.5f))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ProgressTrack,
            border = BorderStroke(
                width = if (hasPeriodicModeError && periodicMode == null) 1.5.dp else 1.dp,
                color = if (hasPeriodicModeError && periodicMode == null) FailedRed else AppBorder
            ),
            modifier = Modifier.fillMaxWidth().testTag("periodic_rhythm_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(language, "Berechnungs-Rhythmus:", "გამოთვლის რიტმი:", "计算节奏模式：", "Calculation Rhythm:"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (hasPeriodicModeError && periodicMode == null) FailedRed else TextPrimary
                    )

                    IconButton(
                        onClick = {
                            onShowInfoDialog(
                                tr(
                                    language,
                                    "Berechnungs-Rhythmus: Fester Kalender vs. Gleitend",
                                    "გამოთვლის რიტმი: კალენდარი vs მოძრავი",
                                    "计算节奏：固定日历 vs 滑动周期",
                                    "Calculation Rhythm: Fixed Calendar vs. Rolling"
                                ),
                                tr(
                                    language,
                                    "• Fester Kalender: Das Ziel richtet sich nach dem starren Kalender (Mo.–So. bei Wochen, 1.–Letzter bei Monaten). Perfekt für organisatorische Routinen wie Putzen oder Finanzen. Reset erfolgt pünktlich zum Wochen-/Monatsbeginn.\n\n" +
                                    "• Gleitend (Rolling): Betrachtet kontinuierlich die zurückliegenden 7 bzw. 30 Tage ab heute. Ideal für Sport, Fitness und Regeneration – verhindert künstliche Einbrüche am Montag nach Workouts am Wochenende.",
                                    "• Fixed Calendar: Tied strictly to calendar weeks (Mon-Sun) or months (1st to end). Ideal for household or finance tasks.\n\n• Rolling: Always considers the last 7 or 30 days from today. Perfect for fitness and recovery without Monday resets.",
                                    "• 固定日历：严格按照日历周（周一至周日）或日历月（1号至月末）结算。适合家务打扫或财务对账等周期性事务，每逢周一或月初准时重置。\n\n• 滑动周期（Rolling）：始终动态统计以今日为基准的前 7 天或 30 天。特别适合健身运动、身体恢复或节制习惯，避免周末锻炼后周一因重置带来的挫败感。",
                                    "• Fixed Calendar: Progress is tied to fixed calendar intervals (Mon–Sun for weeks, 1st to last day for months). Ideal for routine organizational habits like cleaning or finances.\n\n" +
                                    "• Rolling Window: Continuously evaluates the trailing 7 or 30 days from today. Ideal for workouts, fitness, and recovery – prevents sudden Monday resets after weekend activities."
                                )
                            )
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Info",
                            tint = TextSecondary.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                AppSegmentedButton(
                    options = listOf(
                        tr(language, "Fester Kalender", "ფიქსირებული კალენდარი", "固定日历", "Fixed Calendar"),
                        tr(language, "Gleitend", "მოძრავი", "滑动周期", "Rolling")
                    ),
                    selectedIndex = when (periodicMode) {
                        "CALENDAR" -> 0
                        "ROLLING" -> 1
                        else -> -1
                    },
                    onOptionSelected = { idx ->
                        onPeriodicModeChange(if (idx == 0) "CALENDAR" else "ROLLING")
                    },
                    accentColor = activeColor,
                    testTagPrefix = "periodic_mode"
                )

                if (hasPeriodicModeError && periodicMode == null) {
                    Text(
                        text = tr(
                            language,
                            "Bitte wähle einen Berechnungs-Rhythmus aus",
                            "გთხოვთ აირჩიოთ რიტმის რეჟიმი",
                            "请选择一个计算节奏模式",
                            "Please select a calculation rhythm"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = FailedRed,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (periodicMode != null) {
                    val previewText = computePeriodicLivePreview(language, periodType, periodicMode, startDateMillis)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AppCard,
                        border = BorderStroke(1.dp, activeColor.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_calendar),
                                contentDescription = null,
                                tint = activeColor,
                                modifier = Modifier.size(16.dp).padding(top = 2.dp)
                            )
                            Text(
                                text = previewText,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary.copy(alpha = 0.9f),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }

        // Aggregate Sum Switch for numeric habits
        if (isNumeric) {
            HorizontalDivider(color = AppBorder.copy(alpha = 0.5f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onIsAggregateSumChange(!isAggregateSum) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr(language, "Gesamtsumme als Ziel", "ჯამური მნიშვნელობა", "累计总量目标", "Aggregate sum target"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
                Switch(
                    checked = isAggregateSum,
                    onCheckedChange = { onIsAggregateSumChange(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = activeColor,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = ProgressTrack
                    )
                )
            }
        }
    }
}

private fun formatDayOfWeek(language: String, day: java.time.DayOfWeek): String {
    return when (day) {
        java.time.DayOfWeek.MONDAY -> tr(language, "Mo.", "ორშ", "周一", "Mon")
        java.time.DayOfWeek.TUESDAY -> tr(language, "Di.", "სამ", "周二", "Tue")
        java.time.DayOfWeek.WEDNESDAY -> tr(language, "Mi.", "ოთხ", "周三", "Wed")
        java.time.DayOfWeek.THURSDAY -> tr(language, "Do.", "ხუთ", "周四", "Thu")
        java.time.DayOfWeek.FRIDAY -> tr(language, "Fr.", "პარ", "周五", "Fri")
        java.time.DayOfWeek.SATURDAY -> tr(language, "Sa.", "შაბ", "周六", "Sat")
        java.time.DayOfWeek.SUNDAY -> tr(language, "So.", "კვი", "周日", "Sun")
    }
}

private fun formatDate(date: java.time.LocalDate): String {
    return "${date.dayOfMonth.toString().padStart(2, '0')}.${date.monthValue.toString().padStart(2, '0')}."
}

private fun computePeriodicLivePreview(
    language: String,
    periodType: String,
    periodicMode: String,
    startDateMillis: Long
): String {
    val today = java.time.LocalDate.now()
    val startDate = try {
        java.time.Instant.ofEpochMilli(startDateMillis.coerceAtLeast(946684800000L))
            .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
    } catch (e: Exception) { today }

    val isFuture = startDate.isAfter(today)

    return if (periodicMode == "CALENDAR") {
        when (periodType) {
            "WEEK" -> {
                val isStartMonday = startDate.dayOfWeek == java.time.DayOfWeek.MONDAY
                if (isFuture) {
                    if (isStartMonday) {
                        tr(
                            language,
                            "Startet am Mo., ${formatDate(startDate)} – reguläre Zählung immer von Montag bis Sonntag.",
                            "იწყება ორშ., ${formatDate(startDate)} – ყოველთვის ორშაბათიდან კვირამდე.",
                            "从周一 ${formatDate(startDate)} 开始 – 固定按周一至周日周期计算。",
                            "Starts on Mon, ${formatDate(startDate)} – regular tracking from Monday to Sunday."
                        )
                    } else {
                        val endOfWeek = startDate.with(java.time.temporal.TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY))
                        val days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endOfWeek) + 1
                        tr(
                            language,
                            "Startet am ${formatDayOfWeek(language, startDate.dayOfWeek)}, ${formatDate(startDate)} – erste Periode läuft bis So., ${formatDate(endOfWeek)} ($days Tage). Danach regulär immer Mo.–So.",
                            "იწყება ${formatDate(startDate)}-ში – პირველი პერიოდი: ${formatDate(endOfWeek)}-მდე ($days დღე). შემდეგ ყოველთვის ორშ–კვირა.",
                            "从 ${formatDate(startDate)} 开始 – 首期至周日 ${formatDate(endOfWeek)}（共 $days 天），之后固定按周一至周日计算。",
                            "Starts on ${formatDayOfWeek(language, startDate.dayOfWeek)}, ${formatDate(startDate)} – first period runs until Sun, ${formatDate(endOfWeek)} ($days days). Then regular Mon–Sun."
                        )
                    }
                } else {
                    val currentWeekMonday = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                    val isFirstWeek = startDate.isAfter(currentWeekMonday) && !isStartMonday
                    if (isFirstWeek) {
                        val endOfWeek = today.with(java.time.temporal.TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY))
                        val days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endOfWeek) + 1
                        tr(
                            language,
                            "Aktuelle Start-Periode: ${formatDayOfWeek(language, startDate.dayOfWeek)}, ${formatDate(startDate)} bis So., ${formatDate(endOfWeek)} ($days Tage). Danach regulär immer Mo.–So.",
                            "მიმდინარე საწყისი პერიოდი: ${formatDate(startDate)}-დან ${formatDate(endOfWeek)}-მდე ($days დღე). შემდეგ ორშ–კვირა.",
                            "当前起始周期：${formatDate(startDate)} 至周日 ${formatDate(endOfWeek)}（共 $days 天），之后固定按周一至周日计算。",
                            "Current initial period: ${formatDayOfWeek(language, startDate.dayOfWeek)}, ${formatDate(startDate)} until Sun, ${formatDate(endOfWeek)} ($days days). Then regular Mon–Sun."
                        )
                    } else {
                        tr(
                            language,
                            "Reguläre Periode: Zählt immer von Montag bis Sonntag (Reset jeden Montag auf 0).",
                            "რეგულარული პერიოდი: ორშაბათიდან კვირამდე (განახლება ყოველ ორშაბათს).",
                            "固定周期：每周一至周日（每周一重置为 0）。",
                            "Regular period: Always counts from Monday to Sunday (resets to 0 every Monday)."
                        )
                    }
                }
            }
            "MONTH" -> {
                val isStartFirst = startDate.dayOfMonth == 1
                if (isFuture) {
                    if (isStartFirst) {
                        tr(
                            language,
                            "Startet am ${formatDate(startDate)} – reguläre Zählung immer vom 1. bis zum Monatsletzten.",
                            "იწყება ${formatDate(startDate)}-ში – ყოველთვის 1-დან თვის ბოლომდე.",
                            "从 ${formatDate(startDate)} 开始 – 固定按每月 1 号至月末计算。",
                            "Starts on ${formatDate(startDate)} – regular tracking from 1st to last day of month."
                        )
                    } else {
                        val endOfMonth = startDate.with(java.time.temporal.TemporalAdjusters.lastDayOfMonth())
                        val days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endOfMonth) + 1
                        tr(
                            language,
                            "Startet am ${formatDate(startDate)} – erste Periode läuft bis zum ${formatDate(endOfMonth)} ($days Tage). Danach regulär immer vom 1. bis zum Monatsletzten.",
                            "იწყება ${formatDate(startDate)}-ში – პირველი პერიოდი: ${formatDate(endOfMonth)}-მდე ($days დღე). შემდეგ ყოველთვის 1-დან ბოლომდე.",
                            "从 ${formatDate(startDate)} 开始 – 首期至月末 ${formatDate(endOfMonth)}（共 $days 天），之后固定按每月 1 号至月末计算。",
                            "Starts on ${formatDate(startDate)} – first period runs until ${formatDate(endOfMonth)} ($days days). Then regular 1st to last day of month."
                        )
                    }
                } else {
                    val currentMonthFirst = today.withDayOfMonth(1)
                    val isFirstMonth = startDate.isAfter(currentMonthFirst) && !isStartFirst
                    if (isFirstMonth) {
                        val endOfMonth = today.with(java.time.temporal.TemporalAdjusters.lastDayOfMonth())
                        val days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endOfMonth) + 1
                        tr(
                            language,
                            "Aktuelle Start-Periode: ${formatDate(startDate)} bis ${formatDate(endOfMonth)} ($days Tage). Danach regulär immer vom 1. bis zum Monatsletzten.",
                            "მიმდინარე საწყისი პერიოდი: ${formatDate(startDate)}-დან ${formatDate(endOfMonth)}-მდე ($days დღე). შემდეგ 1-დან ბოლომდე.",
                            "当前起始周期：${formatDate(startDate)} 至月末 ${formatDate(endOfMonth)}（共 $days 天），之后固定按每月 1 号至月末计算。",
                            "Current initial period: ${formatDate(startDate)} until ${formatDate(endOfMonth)} ($days days). Then regular 1st to last day of month."
                        )
                    } else {
                        tr(
                            language,
                            "Reguläre Periode: Zählt immer vom 1. bis zum Monatsletzten (Reset am 1. des Monats).",
                            "რეგულარული პერიოდი: 1-დან თვის ბოლომდე (განახლება თვის 1-ში).",
                            "固定周期：每月 1 号至月末（每月 1 号重置为 0）。",
                            "Regular period: Always counts from 1st to last day of month (resets on 1st of month)."
                        )
                    }
                }
            }
            else -> { // YEAR
                tr(
                    language,
                    "Reguläre Periode: Zählt immer vom 1. Januar bis zum 31. Dezember (Kalenderjahr).",
                    "რეგულარული პერიოდი: 1 იანვრიდან 31 დეკემბრამდე (კალენდარული წელი).",
                    "固定周期：每年 1 月 1 日至 12 月 31 日（日历年）。",
                    "Regular period: Always counts from January 1st to December 31st (calendar year)."
                )
            }
        }
    } else {
        // ROLLING
        val daysWindow = when (periodType) {
            "MONTH" -> 30
            "YEAR" -> 365
            else -> 7
        }
        if (isFuture) {
            tr(
                language,
                "Startet am ${formatDate(startDate)} – berücksichtigt ab diesem Tag jeweils die zurückliegenden $daysWindow Tage.",
                "იწყება ${formatDate(startDate)}-ში – ითვლის ბოლო $daysWindow დღეს.",
                "从 ${formatDate(startDate)} 开始 – 自该日起始终回溯计算最近 $daysWindow 天。",
                "Starts on ${formatDate(startDate)} – counts the trailing $daysWindow days starting from that date."
            )
        } else {
            tr(
                language,
                "Gleitendes Zeitfenster: Berücksichtigt ab heute jeweils die zurückliegenden $daysWindow Tage (frühestens ab Startdatum).",
                "მოძრავი ფანჯარა: ითვლის ბოლო $daysWindow დღეს დღეიდან (დაწყების თარიღიდან).",
                "滑动窗口：自今日起始终回溯计算最近 $daysWindow 天（最早不早于起始日期）。",
                "Rolling window: Always considers the trailing $daysWindow days from today (no earlier than start date)."
            )
        }
    }
}
