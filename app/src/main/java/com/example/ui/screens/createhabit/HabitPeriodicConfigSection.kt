package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
    periodicMode: String?, // null, "CALENDAR", "ROLLING"
    onPeriodicModeChange: (String) -> Unit,
    hasPeriodicModeError: Boolean = false,
    startDateMillis: Long = System.currentTimeMillis(),
    isNumeric: Boolean = false,
    isAggregateSum: Boolean = false,
    onIsAggregateSumChange: (Boolean) -> Unit = {},
    activeColor: Color,
    onShowInfoDialog: (String, String) -> Unit = { _, _ -> }
) {
    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else activeColor
    val cardBorderColor = when {
        hasPeriodicModeError && periodicMode == null -> FailedRed
        isEInk -> Color(0xFF111115)
        else -> AppBorder
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppCard, RoundedCornerShape(16.dp))
            .border(
                width = if ((hasPeriodicModeError && periodicMode == null) || isEInk) 1.5.dp else 1.dp,
                color = cardBorderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
            .testTag("periodic_rhythm_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Berechnungs-Rhythmus Section (Fester Kalender vs. Gleitend)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tr(
                    language,
                    "Berechnungs-Rhythmus:",
                    "გამოთვლის რიტმი:",
                    "计算节奏模式：",
                    "Calculation Rhythm:",
                    "Rythme de calcul :"
                ),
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
                            "Calculation Rhythm: Fixed Calendar vs. Rolling",
                            "Rythme de calcul : Calendaire vs Glissant"
                        ),
                        tr(
                            language,
                            "• Fester Kalender: Das Ziel richtet sich nach dem starren Kalender (Mo.–So. bei Wochen, 1.–Letzter bei Monaten). Perfekt für organisatorische Routinen wie Putzen oder Finanzen. Reset erfolgt pünktlich zum Wochen-/Monatsbeginn.\n\n" +
                                "• Gleitend (Rolling): Betrachtet kontinuierlich die zurückliegenden 7 bzw. 30 Tage ab heute. Ideal für Sport, Fitness und Regeneration – verhindert künstliche Einbrüche am Montag nach Workouts am Wochenende.",
                            "• ფიქსირებული კალენდარი: მიზანი მიბმულია კალენდარულ კვირასა (ორშ–კვი) ან თვეზე (1–ბოლო დღე). განახლება ხდება ყოველ ორშაბათს ან თვის 1-ში.\n\n" +
                                "• მოძრავი: მუდმივად ითვლის ბოლო 7 ან 30 დღეს დღეიდან. იდეალურია სპორტისა და აღდგენისთვის.",
                            "• 固定日历：严格按照日历周（周一至周日）或日历月（1号至月末）结算。适合家务打扫或财务对账等周期性事务，每逢周一或月初准时重置。\n\n" +
                                "• 滑动周期（Rolling）：始终动态统计以今日为基准的前 7 天或 30 天。特别适合健身运动、身体恢复或节制习惯，避免周末锻炼后周一因重置带来的挫败感。",
                            "• Fixed Calendar: Progress is tied to fixed calendar intervals (Mon–Sun for weeks, 1st to last day for months). Ideal for routine organizational habits like cleaning or finances.\n\n" +
                                "• Rolling Window: Continuously evaluates the trailing 7 or 30 days from today. Ideal for workouts, fitness, and recovery – prevents sudden Monday resets after weekend activities.",
                            "• Calendaire fixe : Le suivi suit des périodes fixes (lun–dim pour la semaine, 1er–dernier jour du mois). Idéal pour l'organisation ou les finances.\n\n" +
                                "• Fenêtre glissante : Évalue en continu les 7 ou 30 derniers jours à partir d'aujourd'hui. Idéal pour le sport et la récupération sans remise à zéro brutale le lundi."
                        )
                    )
                },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = tr(language, "Info", "ინფო", "说明", "Info", "Info"),
                    tint = TextSecondary.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        AppSegmentedButton(
            options = listOf(
                tr(language, "Fester Kalender", "ფიქსირებული კალენდარი", "固定日历", "Fixed Calendar", "Calendaire fixe"),
                tr(language, "Gleitend", "მოძრავი", "滑动周期", "Rolling", "Glissant")
            ),
            selectedIndex = when (periodicMode) {
                "CALENDAR" -> 0
                "ROLLING" -> 1
                else -> -1
            },
            onOptionSelected = { idx ->
                onPeriodicModeChange(if (idx == 0) "CALENDAR" else "ROLLING")
            },
            accentColor = effectiveAccent,
            testTagPrefix = "periodic_mode"
        )

        if (hasPeriodicModeError && periodicMode == null) {
            Text(
                text = tr(
                    language,
                    "Bitte wähle einen Berechnungs-Rhythmus aus",
                    "გთხოვთ აირჩიოთ რიტმის რეჟიმი",
                    "请选择一个计算节奏模式",
                    "Please select a calculation rhythm",
                    "Veuillez sélectionner un rythme de calcul"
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
                color = if (isEInk) AppCard else ProgressTrack.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, effectiveAccent.copy(alpha = if (isEInk) 1f else 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_calendar),
                        contentDescription = null,
                        tint = effectiveAccent,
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

        // Aggregate Sum Switch for numeric habits
        if (isNumeric) {
            HorizontalDivider(color = if (isEInk) Color(0xFF111115).copy(alpha = 0.3f) else AppBorder.copy(alpha = 0.5f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onIsAggregateSumChange(!isAggregateSum) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr(
                        language,
                        "Gesamtsumme als Ziel",
                        "ჯამური მნიშვნელობა",
                        "累计总量目标",
                        "Aggregate sum target",
                        "Objectif en somme cumulée"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
                Switch(
                    checked = isAggregateSum,
                    onCheckedChange = { onIsAggregateSumChange(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = effectiveAccent,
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
        java.time.DayOfWeek.MONDAY -> tr(language, "Mo.", "ორშ", "周一", "Mon", "Lun")
        java.time.DayOfWeek.TUESDAY -> tr(language, "Di.", "სამ", "周二", "Tue", "Mar")
        java.time.DayOfWeek.WEDNESDAY -> tr(language, "Mi.", "ოთხ", "周三", "Wed", "Mer")
        java.time.DayOfWeek.THURSDAY -> tr(language, "Do.", "ხუთ", "周四", "Thu", "Jeu")
        java.time.DayOfWeek.FRIDAY -> tr(language, "Fr.", "პარ", "周五", "Fri", "Ven")
        java.time.DayOfWeek.SATURDAY -> tr(language, "Sa.", "შაბ", "周六", "Sat", "Sam")
        java.time.DayOfWeek.SUNDAY -> tr(language, "So.", "კვი", "周日", "Sun", "Dim")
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
    val today = com.example.data.EffectiveDateHelper.today()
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
                            "Starts on Mon, ${formatDate(startDate)} – regular tracking from Monday to Sunday.",
                            "Démarre le lun. ${formatDate(startDate)} – suivi régulier du lundi au dimanche."
                        )
                    } else {
                        val endOfWeek = startDate.with(java.time.temporal.TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY))
                        val days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endOfWeek) + 1
                        tr(
                            language,
                            "Startet am ${formatDayOfWeek(language, startDate.dayOfWeek)}, ${formatDate(startDate)} – erste Periode läuft bis So., ${formatDate(endOfWeek)} ($days Tage). Danach regulär immer Mo.–So.",
                            "იწყება ${formatDate(startDate)}-ში – პირველი პერიოდი: ${formatDate(endOfWeek)}-მდე ($days დღე). შემდეგ ყოველთვის ორშ–კვირა.",
                            "从 ${formatDate(startDate)} 开始 – 首期至周日 ${formatDate(endOfWeek)}（共 $days 天），之后固定按周一至周日计算。",
                            "Starts on ${formatDayOfWeek(language, startDate.dayOfWeek)}, ${formatDate(startDate)} – first period runs until Sun, ${formatDate(endOfWeek)} ($days days). Then regular Mon–Sun.",
                            "Démarre le ${formatDayOfWeek(language, startDate.dayOfWeek)} ${formatDate(startDate)} – première période jusqu'au dim. ${formatDate(endOfWeek)} ($days j). Puis du lundi au dimanche."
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
                            "Current initial period: ${formatDayOfWeek(language, startDate.dayOfWeek)}, ${formatDate(startDate)} until Sun, ${formatDate(endOfWeek)} ($days days). Then regular Mon–Sun.",
                            "Période initiale en cours : ${formatDayOfWeek(language, startDate.dayOfWeek)} ${formatDate(startDate)} au dim. ${formatDate(endOfWeek)} ($days j). Puis du lundi au dimanche."
                        )
                    } else {
                        tr(
                            language,
                            "Reguläre Periode: Zählt immer von Montag bis Sonntag (Reset jeden Montag auf 0).",
                            "რეგულარული პერიოდი: ორშაბათიდან კვირამდე (განახლება ყოველ ორშაბათს).",
                            "固定周期：每周一至周日（每周一重置为 0）。",
                            "Regular period: Always counts from Monday to Sunday (resets to 0 every Monday).",
                            "Période régulière : compte toujours du lundi au dimanche (remise à zéro chaque lundi)."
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
                            "Starts on ${formatDate(startDate)} – regular tracking from 1st to last day of month.",
                            "Démarre le ${formatDate(startDate)} – suivi régulier du 1er au dernier jour du mois."
                        )
                    } else {
                        val endOfMonth = startDate.with(java.time.temporal.TemporalAdjusters.lastDayOfMonth())
                        val days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endOfMonth) + 1
                        tr(
                            language,
                            "Startet am ${formatDate(startDate)} – erste Periode läuft bis zum ${formatDate(endOfMonth)} ($days Tage). Danach regulär immer vom 1. bis zum Monatsletzten.",
                            "იწყება ${formatDate(startDate)}-ში – პირველი პერიოდი: ${formatDate(endOfMonth)}-მდე ($days დღე). შემდეგ ყოველთვის 1-დან ბოლომდე.",
                            "从 ${formatDate(startDate)} 开始 – 首期至月末 ${formatDate(endOfMonth)}（共 $days 天），之后固定按每月 1 号至月末计算。",
                            "Starts on ${formatDate(startDate)} – first period runs until ${formatDate(endOfMonth)} ($days days). Then regular 1st to last day of month.",
                            "Démarre le ${formatDate(startDate)} – première période jusqu'au ${formatDate(endOfMonth)} ($days j). Puis du 1er au dernier jour du mois."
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
                            "Current initial period: ${formatDate(startDate)} until ${formatDate(endOfMonth)} ($days days). Then regular 1st to last day of month.",
                            "Période initiale en cours : du ${formatDate(startDate)} au ${formatDate(endOfMonth)} ($days j). Puis du 1er au dernier jour du mois."
                        )
                    } else {
                        tr(
                            language,
                            "Reguläre Periode: Zählt immer vom 1. bis zum Monatsletzten (Reset am 1. des Monats).",
                            "რეგულარული პერიოდი: 1-დან თვის ბოლომდე (განახლება თვის 1-ში).",
                            "固定周期：每月 1 号至月末（每月 1 号重置为 0）。",
                            "Regular period: Always counts from 1st to last day of month (resets on 1st of month).",
                            "Période régulière : compte du 1er au dernier jour du mois (remise à zéro le 1er)."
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
                    "Regular period: Always counts from January 1st to December 31st (calendar year).",
                    "Période régulière : compte du 1er janvier au 31 décembre (année calendaire)."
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
                "Starts on ${formatDate(startDate)} – counts the trailing $daysWindow days starting from that date.",
                "Démarre le ${formatDate(startDate)} – prend en compte les $daysWindow derniers jours à partir de cette date."
            )
        } else {
            tr(
                language,
                "Gleitendes Zeitfenster: Berücksichtigt ab heute jeweils die zurückliegenden $daysWindow Tage (frühestens ab Startdatum).",
                "მოძრავი ფანჯარა: ითვლის ბოლო $daysWindow დღეს დღეიდან (დაწყების თარიღიდან).",
                "滑动窗口：自今日起始终回溯计算最近 $daysWindow 天（最早不早于起始日期）。",
                "Rolling window: Always considers the trailing $daysWindow days from today (no earlier than start date).",
                "Fenêtre glissante : prend en compte les $daysWindow derniers jours depuis aujourd'hui (pas avant la date de début)."
            )
        }
    }
}
