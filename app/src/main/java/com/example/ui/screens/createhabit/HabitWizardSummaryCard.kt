package com.example.ui.screens.createhabit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import com.example.data.HabitSchedulePatternHelper
import com.example.data.IntervalSpec
import com.example.data.IntervalUnit
import com.example.data.MonthWeekdayRule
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
    modifier: Modifier = Modifier,
    monthSubMode: String = "CALENDAR",
    selectedMonthWeekdayRules: List<MonthWeekdayRule> = emptyList(),
    intervalSubMode: String = "EVERY",
    intervalUnit: IntervalUnit = IntervalUnit.DAY,
    cycleActiveDays: Int = 5,
    cycleRestDays: Int = 2,
    weekInterval: Int = 1,
    periodMultiplier: Int = 1,
    yearSubMode: String = "FIXED",
    selectedYearRelativeRules: List<com.example.data.YearRelativeRule> = emptyList(),
    periodicMode: String? = null,
    isFlexibleInterval: Boolean = true,
    packageCState: SchedulePackageCState? = null
) {
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val effectiveAccent = palette.accentLuminous
    val borderColor = if (isEInk) activeColor.copy(alpha = 0.72f) else activeColor.copy(alpha = 0.45f)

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
            "MONTH" -> {
                val monthSpec = com.example.data.MonthSpecificSpec(
                    calendarDays = selectedMonthDays,
                    weekdayRules = selectedMonthWeekdayRules,
                    intervalMonths = packageCState?.monthInterval ?: 1
                )
                if (monthSpec.hasAnySelection) {
                    HabitSchedulePatternHelper.formatMonthSpecificSummary(monthSpec, language)
                } else {
                    tr(language, "Monatstage", "თვის დღეები", "每月日期", "Month days", "Jours/mois")
                }
            }
            "YEAR" -> if (yearSubMode == "RELATIVE") {
                if (selectedYearRelativeRules.size <= 2) {
                    selectedYearRelativeRules.joinToString(", ") {
                        com.example.data.HabitSchedulePackageBHelper.formatYearRelativeRule(it, language)
                    }.ifBlank { tr(language, "Relative Jahrestage", "ფარდობითი", "相对规则", "Relative Dates", "Dates relatives") }
                } else {
                    tr(
                        language,
                        "${selectedYearRelativeRules.size} Jahrestag(e)",
                        "${selectedYearRelativeRules.size} დღე წელში",
                        "每年 ${selectedYearRelativeRules.size} 天",
                        "${selectedYearRelativeRules.size} year date(s)",
                        "${selectedYearRelativeRules.size} date(s)/an"
                    )
                }
            } else {
                tr(language, "${selectedYearDays.size} Jahrestag(e)", "${selectedYearDays.size} დღე წელში", "每年 ${selectedYearDays.size} 天", "${selectedYearDays.size} year date(s)", "${selectedYearDays.size} date(s)/an")
            }
            else -> if (weekInterval > 1) {
                com.example.data.HabitSchedulePackageBHelper.formatWeekSpecificSummary(
                    com.example.data.WeekSpecificSpec(weekInterval, specificDaysSet),
                    language
                )
            } else {
                specificDaysSet.sorted().mapNotNull { dayShortLabels[it] }.joinToString(", ")
                    .ifBlank { tr(language, "Wochentage", "დღეები", "固定日期", "Weekdays", "Jours") }
            }
        }
        "TIMES_WEEKLY" -> if (periodMultiplier > 1) {
            com.example.data.HabitSchedulePackageBHelper.formatPeriodicSummary(
                "TIMES_WEEKLY",
                com.example.data.PeriodicSpec(timesWeekly, periodMultiplier, false),
                language
            )
        } else {
            tr(language, "$timesWeekly× / Woche", "$timesWeekly× კვირაში", "每周 $timesWeekly 次", "$timesWeekly× / week", "$timesWeekly× / sem.")
        }
        "TIMES_MONTHLY" -> if (periodMultiplier > 1) {
            com.example.data.HabitSchedulePackageBHelper.formatPeriodicSummary(
                "TIMES_MONTHLY",
                com.example.data.PeriodicSpec(targetDaysPerMonth, periodMultiplier, false),
                language
            )
        } else {
            tr(language, "$targetDaysPerMonth× / Monat", "$targetDaysPerMonth× თვეში", "每月 $targetDaysPerMonth 次", "$targetDaysPerMonth× / month", "$targetDaysPerMonth× / mois")
        }
        "TIMES_YEARLY" -> if (periodMultiplier > 1) {
            com.example.data.HabitSchedulePackageBHelper.formatPeriodicSummary(
                "TIMES_YEARLY",
                com.example.data.PeriodicSpec(targetDaysPerYear, periodMultiplier, false),
                language
            )
        } else {
            tr(language, "$targetDaysPerYear× / Jahr", "$targetDaysPerYear× წელში", "每年 $targetDaysPerYear 次", "$targetDaysPerYear× / year", "$targetDaysPerYear× / an")
        }
        com.example.data.HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> {
            com.example.data.HabitSchedulePackageCHelper.formatCustomPeriodicSummary(
                packageCState?.toCustomSpec(periodicMode) ?: com.example.data.CustomPeriodicSpec(),
                language
            )
        }
        "INTERVAL" -> {
            val spec = packageCState?.buildIntervalSpec(
                intervalSubMode = intervalSubMode,
                intervalAmount = intervalDays,
                intervalUnit = intervalUnit,
                isFlexible = isFlexibleInterval,
                cycleActiveDays = cycleActiveDays,
                cycleRestDays = cycleRestDays
            ) ?: if (intervalSubMode == "CYCLE") {
                IntervalSpec.ActiveRest(cycleActiveDays, cycleRestDays)
            } else {
                IntervalSpec.Every(intervalDays, intervalUnit, isFlexibleInterval)
            }
            HabitSchedulePatternHelper.formatIntervalSummary(spec, language, short = false)
        }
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

    Box(
        modifier = modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape,
                accentTint = activeColor,
                tintStrength = if (isEInk) 0f else 0.055f,
                borderColor = borderColor,
                borderWidth = if (isEInk) 1.5.dp else 1.2.dp
            )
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
                    .background(activeColor.copy(alpha = 0.18f))
                    .border(
                        if (isEInk) 1.25.dp else 1.dp,
                        activeColor.copy(alpha = if (isEInk) 0.72f else 0.38f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = HabitIconMapping.getIcon(selectedIcon),
                    contentDescription = null,
                    tint = palette.accentLuminous,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = name.ifBlank { tr(language, "Deine Gewohnheit", "შენი ჩვევა", "你的习惯", "Your Habit", "Votre habitude") },
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$directionText · $targetSummary",
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = effectiveAccent,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$frequencySummary · ${tr(language, "ab", "დან", "自", "from", "dès")} $startDateStr",
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mutedMeta,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
