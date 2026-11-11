package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.theme.*
import com.frequent.habits.R

private data class FrequencyOptionItem(
    val key: String,
    val title: String,
    val subtitle: String,
    val iconRes: Int
)

@Composable
fun HabitScheduleCard(
    language: String,
    frequencyType: String,
    onFrequencyTypeChange: (String) -> Unit,
    isNumeric: Boolean = false,
    periodType: String = "WEEK",
    onPeriodTypeChange: (String) -> Unit = {},
    targetDaysPerWeek: Int,
    onTargetDaysPerWeekChange: (Int) -> Unit,
    targetDaysPerMonth: Int,
    onTargetDaysPerMonthChange: (Int) -> Unit,
    targetDaysPerYear: Int = 50,
    onTargetDaysPerYearChange: (Int) -> Unit = {},
    intervalDays: Int,
    onIntervalDaysChange: (Int) -> Unit,
    isFlexibleInterval: Boolean? = null,
    onIsFlexibleIntervalChange: (Boolean) -> Unit = {},
    hasIntervalRhythmError: Boolean = false,
    periodicMode: String? = null,
    onPeriodicModeChange: (String) -> Unit = {},
    hasPeriodicModeError: Boolean = false,
    startDateMillis: Long = System.currentTimeMillis(),
    specificType: String = "WEEK",
    onSpecificTypeChange: (String) -> Unit = {},
    selectedWeekdays: Set<Int>,
    onToggleWeekday: (Int) -> Unit,
    onSetWeekdays: (Set<Int>) -> Unit = {},
    selectedMonthDays: Set<Int> = setOf(1, 15),
    onToggleMonthDay: (Int) -> Unit = {},
    onSetMonthDays: (Set<Int>) -> Unit = {},
    selectedYearDays: Set<String> = emptySet(),
    onAddYearDay: (String) -> Unit = {},
    onRemoveYearDay: (String) -> Unit = {},
    activeColor: Color,
    isNegative: Boolean = false,
    isAggregateSum: Boolean = false,
    onIsAggregateSumChange: (Boolean) -> Unit = {},
    onShowInfoDialog: (String, String) -> Unit = { _, _ -> }
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AppBorder, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(activeColor.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_calendar),
                            contentDescription = null,
                            tint = activeColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = tr(language, "Häufigkeit & Rhythmus", "სიხშირე და რიტმი", "频率与节奏", "Frequency & Rhythm"),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tr(language, "Wie oft möchtest du aktiv werden?", "რამდენად ხშირად?", "你希望执行此习惯的频率？", "How often do you want to do this?"),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                IconButton(
                    onClick = {
                        onShowInfoDialog(
                            tr(language, "Häufigkeit & Zeitfenster", "სიხშირე და დროის ფანჯარა", "频率与时间窗口", "Frequency & Time Windows"),
                            tr(
                                language,
                                "• Täglich: Du möchtest jeden einzelnen Tag aktiv / frei von einem Laster bleiben.\n\n" +
                                "• X-mal pro Zeitraum: Flexibles Ziel pro Woche (rollierende 7 Tage), Monat (rollierende 30 Tage) oder Kalenderjahr.\n\n" +
                                "• Feste Tage: Ausgewählte Wochentage (Mo–So), Tage im Monat (1.–31.) oder feste Jahrestage.\n\n" +
                                "• Intervall: Wiederholen alle N Tage mit flexibler Fälligkeit oder starrem Kalenderrhythmus.",
                                "• Daily: Active every single day.\n\n• Per Period: Weekly (7-day), Monthly (30-day) or Calendar Year.\n\n• Specific Days: Weekdays, month days or year dates.\n\n• Interval: Every N days.",
                                "• 每日：每天执行或戒断。\n\n• 周期目标：按周（滚动7天）、月（滚动30天）或年度设立目标。\n\n• 固定日期：指定星期几、月份日期（1-31号）或特定纪念日。\n\n• 间隔周期：每 N 天一次，支持灵活或固定模式。",
                                "• Daily: Active or abstinent every single day.\n\n• Per Period: Flexible goal per week (rolling 7 days), month (rolling 30 days) or calendar year.\n\n• Specific Days: Selected weekdays (Mon-Sun), days of the month (1-31), or yearly dates.\n\n• Interval: Repeat every N days with flexible or alternate cycle."
                            )
                        )
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Info",
                        tint = TextSecondary.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // 4 Grouped Frequency Categories
            val freqOptions = listOf(
                FrequencyOptionItem(
                    key = "DAILY",
                    title = tr(language, "Täglich", "ყოველდღიური", "每天", "Daily"),
                    subtitle = if (isNegative) {
                        tr(language, "Jeden Tag frei von diesem Laster bleiben", "ყოველდღე სუფთად დარჩენა", "每天保持戒断", "Stay clean/abstinent every single day")
                    } else {
                        tr(language, "Jeden Tag aktiv", "აქტიურია ყოველდღე", "每日执行打卡", "Active every single day")
                    },
                    iconRes = R.drawable.ic_calendar
                ),
                FrequencyOptionItem(
                    key = "PERIODIC",
                    title = tr(language, "X-mal pro Zeitraum", "პერიოდულად", "按周期次数", "X times per period"),
                    subtitle = when (periodicMode) {
                        "CALENDAR" -> when (periodType) {
                            "YEAR" -> tr(language, "Fester Kalender (Kalenderjahr)", "კალენდარული წელი", "固定日历（日历年）", "Fixed Calendar (Calendar Year)")
                            "MONTH" -> tr(language, "Fester Kalender (1.–Letzter)", "კალენდარული თვე", "固定日历（1号-月末）", "Fixed Calendar (1st–End)")
                            else -> tr(language, "Fester Kalender (Mo.–So.)", "კალენდარული კვირა", "固定日历（周一至周日）", "Fixed Calendar (Mon–Sun)")
                        }
                        "ROLLING" -> when (periodType) {
                            "YEAR" -> tr(language, "Gleitend (365 Tage)", "365 დღე", "滑动 365 天", "Rolling 365 days")
                            "MONTH" -> tr(language, "Gleitend (30 Tage)", "30 დღე", "滑动 30 天", "Rolling 30 days")
                            else -> tr(language, "Gleitend (7 Tage)", "7 დღე", "滑动 7 天", "Rolling 7 days")
                        }
                        else -> when (periodType) {
                            "YEAR" -> tr(language, "Zielanzahl im Kalenderjahr", "წლიური მიზანი", "年度目标天数", "Target per calendar year")
                            "MONTH" -> tr(language, "Zielanzahl im Monat", "თვის მიზანი", "月度目标天数", "Target per month")
                            else -> tr(language, "Zielanzahl pro Woche", "კვირის მიზანი", "每周目标天数", "Target per week")
                        }
                    },
                    iconRes = R.drawable.ic_target
                ),
                FrequencyOptionItem(
                    key = "SPECIFIC",
                    title = tr(language, "Feste Tage", "კონკრეტული დღეები", "指定日期", "Specific Days"),
                    subtitle = when (specificType) {
                        "MONTH" -> tr(language, "Bestimmte Tage im Monat (1.–31.)", "თვის დღეები", "每月特定日期", "Specific days of the month")
                        "YEAR" -> tr(language, "Bestimmte Tage im Jahr", "წლის დღეები", "每年特定日期", "Specific dates of the year")
                        else -> tr(language, "Ausgewählte Wochentage (Mo–So)", "შერჩეული კვირის დღეები", "指定星期几", "Selected weekdays (Mon–Sun)")
                    },
                    iconRes = R.drawable.ic_task
                ),
                FrequencyOptionItem(
                    key = "INTERVAL",
                    title = tr(language, "Festes Intervall", "ინტერვალი", "固定间隔周期", "Fixed Interval"),
                    subtitle = when (isFlexibleInterval) {
                        true -> tr(language, "Alle N Tage (Flexibel bis Erledigung)", "ყოველ N დღეში (მოქნილი)", "每 N 天（灵活周期）", "Every N days (flexible)")
                        false -> tr(language, "Alle N Tage (Starrer Rhythmus)", "ყოველ N დღეში (მკაცრი)", "每 N 天（严格节奏）", "Every N days (alternate)")
                        else -> tr(language, "Wiederholen alle N Tage", "გამეორება ყოველ N დღეში", "每 N 天重复", "Repeat every N days")
                    },
                    iconRes = R.drawable.ic_timer
                )
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                freqOptions.forEach { opt ->
                    val isSelected = when (opt.key) {
                        "DAILY" -> frequencyType == "DAILY"
                        "PERIODIC" -> frequencyType in listOf("TIMES_WEEKLY", "TIMES_MONTHLY", "TIMES_YEARLY")
                        "SPECIFIC" -> frequencyType == "SPECIFIC"
                        "INTERVAL" -> frequencyType == "INTERVAL"
                        else -> false
                    }

                    Surface(
                        onClick = {
                            when (opt.key) {
                                "DAILY" -> onFrequencyTypeChange("DAILY")
                                "PERIODIC" -> {
                                    val targetFreq = when (periodType) {
                                        "MONTH" -> "TIMES_MONTHLY"
                                        "YEAR" -> "TIMES_YEARLY"
                                        else -> "TIMES_WEEKLY"
                                    }
                                    onFrequencyTypeChange(targetFreq)
                                }
                                "SPECIFIC" -> onFrequencyTypeChange("SPECIFIC")
                                "INTERVAL" -> onFrequencyTypeChange("INTERVAL")
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) activeColor.copy(alpha = 0.12f) else ProgressTrack,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) activeColor else AppBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("frequency_option_${opt.key.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(
                                        if (isSelected) activeColor.copy(alpha = 0.22f) else AppCard,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = opt.iconRes),
                                    contentDescription = null,
                                    tint = if (isSelected) activeColor else TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = opt.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) TextPrimary else TextPrimary.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = opt.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSelected) activeColor else TextSecondary,
                                    fontSize = 11.5.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .border(
                                        width = if (isSelected) 0.dp else 1.5.dp,
                                        color = if (isSelected) Color.Transparent else TextSecondary.copy(alpha = 0.4f),
                                        shape = CircleShape
                                    )
                                    .background(
                                        if (isSelected) activeColor else Color.Transparent,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sub-sections
            if (frequencyType in listOf("TIMES_WEEKLY", "TIMES_MONTHLY", "TIMES_YEARLY")) {
                HabitPeriodicConfigSection(
                    language = language,
                    periodType = periodType,
                    onPeriodTypeChange = { newType ->
                        onPeriodTypeChange(newType)
                        val newFreq = when (newType) {
                            "MONTH" -> "TIMES_MONTHLY"
                            "YEAR" -> "TIMES_YEARLY"
                            else -> "TIMES_WEEKLY"
                        }
                        onFrequencyTypeChange(newFreq)
                    },
                    targetDaysPerWeek = targetDaysPerWeek,
                    onTargetDaysPerWeekChange = onTargetDaysPerWeekChange,
                    targetDaysPerMonth = targetDaysPerMonth,
                    onTargetDaysPerMonthChange = onTargetDaysPerMonthChange,
                    targetDaysPerYear = targetDaysPerYear,
                    onTargetDaysPerYearChange = onTargetDaysPerYearChange,
                    periodicMode = periodicMode,
                    onPeriodicModeChange = onPeriodicModeChange,
                    hasPeriodicModeError = hasPeriodicModeError,
                    startDateMillis = startDateMillis,
                    isNumeric = isNumeric,
                    isNegative = isNegative,
                    isAggregateSum = isAggregateSum,
                    onIsAggregateSumChange = onIsAggregateSumChange,
                    activeColor = activeColor,
                    onShowInfoDialog = onShowInfoDialog
                )
            }

            if (frequencyType == "SPECIFIC") {
                HabitSpecificDaysConfigSection(
                    language = language,
                    specificType = specificType,
                    onSpecificTypeChange = onSpecificTypeChange,
                    selectedWeekdays = selectedWeekdays,
                    onToggleWeekday = onToggleWeekday,
                    onSetWeekdays = onSetWeekdays,
                    selectedMonthDays = selectedMonthDays,
                    onToggleMonthDay = onToggleMonthDay,
                    onSetMonthDays = onSetMonthDays,
                    selectedYearDays = selectedYearDays,
                    onAddYearDay = onAddYearDay,
                    onRemoveYearDay = onRemoveYearDay,
                    activeColor = activeColor
                )
            }

            if (frequencyType == "INTERVAL") {
                HabitIntervalConfigSection(
                    language = language,
                    intervalDays = intervalDays,
                    onIntervalDaysChange = onIntervalDaysChange,
                    isFlexibleInterval = isFlexibleInterval,
                    onIsFlexibleIntervalChange = onIsFlexibleIntervalChange,
                    hasIntervalRhythmError = hasIntervalRhythmError,
                    activeColor = activeColor,
                    isNegative = isNegative,
                    onShowInfoDialog = onShowInfoDialog
                )
            }
        }
    }
}
