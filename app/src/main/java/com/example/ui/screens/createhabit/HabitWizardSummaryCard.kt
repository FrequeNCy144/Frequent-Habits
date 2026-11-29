package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.theme.*

@Composable
fun HabitWizardSummaryCard(
    language: String,
    name: String,
    selectedIcon: String,
    activeColor: Color,
    isNegative: Boolean,
    type: String,
    targetValueStr: String,
    unit: String,
    frequency: String,
    timesWeekly: Int,
    targetDaysPerMonth: Int,
    targetDaysPerYear: Int,
    specificType: String,
    specificDaysSet: Set<Int>,
    selectedMonthDays: Set<Int>,
    selectedYearDays: Set<String>,
    intervalDays: Int,
    startDateStr: String,
    modifier: Modifier = Modifier
) {
    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else activeColor
    val borderColor = if (isEInk) Color(0xFF111115) else activeColor.copy(alpha = 0.4f)

    val dayShortLabels = mapOf(
        1 to tr(language, "Mo", "ორშ", "一", "Mon", "Lu"),
        2 to tr(language, "Di", "სამ", "二", "Tue", "Ma"),
        3 to tr(language, "Mi", "ოთხ", "三", "Wed", "Me"),
        4 to tr(language, "Do", "ხუთ", "四", "Thu", "Je"),
        5 to tr(language, "Fr", "პარ", "五", "Fri", "Ve"),
        6 to tr(language, "Sa", "შაბ", "六", "Sat", "Sa"),
        7 to tr(language, "So", "კვი", "日", "Sun", "Di")
    )

    val frequencySummary = when (frequency) {
        "DAILY" -> tr(language, "Täglich", "ყოველდღე", "每天", "Daily", "Quotidien")
        "SPECIFIC" -> when (specificType) {
            "MONTH" -> tr(language, "${selectedMonthDays.size} Monatstag(e)", "${selectedMonthDays.size} დღე თვეში", "每月 ${selectedMonthDays.size} 天", "${selectedMonthDays.size} month day(s)", "${selectedMonthDays.size} jour(s)/mois")
            "YEAR" -> tr(language, "${selectedYearDays.size} Jahrestag(e)", "${selectedYearDays.size} დღე წელში", "每年 ${selectedYearDays.size} 天", "${selectedYearDays.size} year date(s)", "${selectedYearDays.size} date(s)/an")
            else -> specificDaysSet.sorted().mapNotNull { dayShortLabels[it] }.joinToString(", ")
                .ifBlank { tr(language, "Wochentage", "დღეები", "固定日期", "Weekdays", "Jours") }
        }
        "TIMES_WEEKLY" -> tr(language, "$timesWeekly× / Woche", "$timesWeekly× კვირაში", "每周 $timesWeekly 次", "$timesWeekly× / week", "$timesWeekly× / sem.")
        "TIMES_MONTHLY" -> tr(language, "$targetDaysPerMonth× / Monat", "$targetDaysPerMonth× თვეში", "每月 $targetDaysPerMonth 次", "$targetDaysPerMonth× / month", "$targetDaysPerMonth× / mois")
        "TIMES_YEARLY" -> tr(language, "$targetDaysPerYear× / Jahr", "$targetDaysPerYear× წელში", "每年 $targetDaysPerYear 次", "$targetDaysPerYear× / year", "$targetDaysPerYear× / an")
        "INTERVAL" -> tr(language, "Alle $intervalDays Tage", "ყოველ $intervalDays დღეში", "每 $intervalDays 天", "Every $intervalDays days", "Tous les $intervalDays j.")
        else -> frequency
    }

    val targetSummary = if (type == "NUMBER") {
        val cleanTarget = targetValueStr.ifBlank { "1" }
        val cleanUnit = unit.trim()
        if (cleanUnit.isNotEmpty()) "$cleanTarget $cleanUnit" else cleanTarget
    } else {
        tr(language, "Abhaken", "მონიშვნა", "打卡", "Checkmark", "Cocher")
    }

    val directionText = if (isNegative) {
        tr(language, "Abgewöhnen", "თავის დანებება", "戒除", "Quit", "Arrêter")
    } else {
        tr(language, "Aufbauen", "აშენება", "养成", "Build", "Construire")
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isEInk) AppCard else activeColor.copy(alpha = 0.08f)
        ),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(if (isEInk) 1.5.dp else 1.2.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .testTag("habit_wizard_summary_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isEInk) Color(0xFF111115) else activeColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = HabitIconMapping.getIcon(selectedIcon),
                    contentDescription = null,
                    tint = if (isEInk) Color.White else activeColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = name.ifBlank { tr(language, "Deine Gewohnheit", "შენი ჩვევა", "你的习惯", "Your Habit", "Votre habitude") },
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$directionText · $targetSummary",
                    style = MaterialTheme.typography.bodySmall,
                    color = effectiveAccent,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$frequencySummary · ${tr(language, "ab", "დან", "自", "from", "dès")} $startDateStr",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
