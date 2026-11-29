package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.data.PeriodicStreakCalculator
import com.example.tr
import com.example.ui.theme.*
import com.frequent.habits.R
import java.util.Locale

private fun formatChartNumber(value: Float): String {
    val roundedInt = kotlin.math.round(value)
    return if (kotlin.math.abs(value - roundedInt) < 0.05f) {
        roundedInt.toInt().toString()
    } else {
        String.format(Locale.getDefault(), "%.1f", value)
    }
}

@Composable
fun HabitVolumeProgressionCard(
    habit: Habit,
    logs: List<HabitLog>,
    language: String,
    accentColor: Color = PrimaryViolet,
    onInfoClick: (String, String) -> Unit
) {
    val initialTab = remember(habit.id, habit.frequency) {
        when (habit.frequency) {
            "TIMES_MONTHLY" -> 1
            "TIMES_YEARLY" -> 2
            else -> 0
        }
    }
    var selectedTimeframeIndex by rememberSaveable(habit.id, habit.frequency) { mutableIntStateOf(initialTab) }

    val volumeStats = remember(habit, logs, selectedTimeframeIndex) {
        calculateHabitVolumeStats(habit, logs, selectedTimeframeIndex)
    }

    val isPeriodic = PeriodicStreakCalculator.isPeriodicHabit(habit)
    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else accentColor
    val periodUnitWord = when (selectedTimeframeIndex) {
        0 -> tr(language, "Woche", "კვირა", "周", "week", "semaine")
        1 -> tr(language, "Monat", "თვე", "月", "month", "mois")
        else -> tr(language, "Jahr", "წელი", "年", "year", "an")
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                if (isEInk) 1.5.dp else 1.2.dp,
                if (isEInk) Color(0xFF111115) else AppBorder,
                RoundedCornerShape(20.dp)
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(
                            if (isEInk) Color(0xFF111115).copy(alpha = 0.08f) else accentColor.copy(alpha = 0.18f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_bar_chart),
                        contentDescription = "Volume",
                        tint = effectiveAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isPeriodic) {
                        tr(language, "DURCHSCHNITT & ZIEL", "საშუალო და მიზანი", "均值与目标", "AVERAGE & GOAL", "MOYENNE & OBJECTIF")
                    } else {
                        tr(language, "ABSCHLUSS-VOLUMEN", "დასრულების მოცულობა", "完成量统计", "COMPLETION VOLUME", "VOLUME D'EXÉCUTION")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                InfoIconButton(
                    title = if (isPeriodic) {
                        tr(language, "Durchschnitt & Periodenziel", "საშუალო და მიზანი", "均值与周期目标", "Average & Period Goal", "Moyenne et objectif")
                    } else {
                        tr(language, "Abschluss-Volumen", "დასრულების მოცულობა", "完成量统计", "Completion Volume", "Volume d'exécution")
                    },
                    explanation = tr(
                        language,
                        "Zeigt deinen Durchschnitt pro Zeitraum (nur aktive Zeiträume seit Startdatum) sowie die gestrichelte Ziel-Linie und erreichte Perioden.\n\nGezählt werden nur tatsächlich abgeschlossene Tage (bzw. aufsummierte Einheiten bei Summen-Gewohnheiten). Leere Ruhetage (Mond) und pausierte Tage werden nicht als Abschluss mitgezählt.",
                        "აჩვენებს საშუალო მაჩვენებელს პერიოდში (მხოლოდ აქტიური პერიოდები დაწყებიდან) და მიზნის ხაზს.\n\nითვლება მხოლოდ რეალურად შესრულებული დღეები (ან ჯამური ერთეულები). დასვენების (მთვარე) და პაუზის დღეები არ ემატება.",
                        "显示每个活跃周期的平均值、目标虚线和达标周期数。\n\n柱状图仅统计实际完成的天数（或累计数值习惯的总量），达标后的休息日（月亮）和暂停日不会计入。",
                        "Shows your average per active period since start date alongside the dashed target line and periods on target.\n\nOnly actual completed check-ins (or summed units for aggregate habits) are counted — empty rest days (moon) and paused days are excluded.",
                        "Affiche votre moyenne par période active depuis le début, la ligne d'objectif et les périodes réussies.\n\nSeules les validations réelles (ou unités cumulées) comptent : les jours de repos (lune) et de pause sont exclus."
                    ),
                    onClick = onInfoClick
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            TimeframeSelectorPills(
                selectedTimeframeIndex = selectedTimeframeIndex,
                onTimeframeSelected = { selectedTimeframeIndex = it },
                language = language,
                customLabels = listOf(
                    tr(language, "Wöchentlich", "ყოველკვირეული", "每周", "Weekly", "Hebdo"),
                    tr(language, "Monatlich", "ყოველთვიური", "每月", "Monthly", "Mensuel"),
                    tr(language, "Jährlich", "ყოველწლიური", "每年", "Yearly", "Annuel")
                ),
                accentColor = accentColor
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Summary Metrics: Average + Target/Hit Rate
            val avgStr = formatChartNumber(volumeStats.averagePerPeriod)
            val avgText = when {
                volumeStats.isAggregateSum && volumeStats.unitLabel.isNotBlank() ->
                    "Ø $avgStr ${volumeStats.unitLabel} / $periodUnitWord"
                volumeStats.isAggregateSum ->
                    "Ø $avgStr / $periodUnitWord"
                volumeStats.periodDenominator != null && selectedTimeframeIndex != 2 ->
                    "Ø $avgStr/${volumeStats.periodDenominator} ${tr(language, "pro", "/", "/", "per", "par")} $periodUnitWord"
                else ->
                    "Ø $avgStr / $periodUnitWord"
            }

            val isNegLimitMode = habit.isNegative && volumeStats.isAggregateSum
            val refTarget = volumeStats.referenceTarget
            val avgMeetsTarget = refTarget != null && volumeStats.totalActivePeriods > 0 && if (isNegLimitMode) {
                volumeStats.hitTargetPeriods == volumeStats.totalActivePeriods || volumeStats.averagePerPeriod <= refTarget
            } else {
                volumeStats.averagePerPeriod >= refTarget
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isEInk) AppCard else accentColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, if (isEInk) AppBorder else accentColor.copy(alpha = 0.28f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = avgText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }

                if (refTarget != null) {
                    val targetStr = formatChartNumber(refTarget)
                    val goalWord = if (isNegLimitMode) {
                        tr(language, "Max", "მაქს.", "上限", "Max", "Max")
                    } else {
                        tr(language, "Ziel", "მიზანი", "目标", "Goal", "Obj.")
                    }
                    val targetLabel = if (volumeStats.isAggregateSum && volumeStats.unitLabel.isNotBlank()) {
                        "$goalWord: $targetStr ${volumeStats.unitLabel}"
                    } else if (!volumeStats.isAggregateSum && volumeStats.periodDenominator != null && selectedTimeframeIndex != 2) {
                        "$goalWord: $targetStr/${volumeStats.periodDenominator}"
                    } else {
                        "$goalWord: $targetStr"
                    }
                    val hitText = if (volumeStats.totalActivePeriods > 0) {
                        " · ${volumeStats.hitTargetPeriods}/${volumeStats.totalActivePeriods} ✓"
                    } else ""
                    val pillColor = if (isEInk) {
                        AppCard
                    } else if (avgMeetsTarget) {
                        SuccessGreen.copy(alpha = 0.14f)
                    } else {
                        ProgressTrack
                    }
                    val pillBorder = if (isEInk) {
                        AppBorder
                    } else if (avgMeetsTarget) {
                        SuccessGreen.copy(alpha = 0.4f)
                    } else {
                        AppBorder
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = pillColor,
                        border = BorderStroke(1.dp, pillBorder)
                    ) {
                        Text(
                            text = targetLabel + hitText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (!isEInk && avgMeetsTarget) SuccessGreen else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HabitAverageBarChart(
                stats = volumeStats,
                habit = habit,
                habitColor = accentColor,
                language = language,
                isEInk = isEInk
            )
        }
    }
}

@Composable
private fun HabitAverageBarChart(
    stats: HabitVolumeStats,
    habit: Habit,
    habitColor: Color,
    language: String,
    isEInk: Boolean,
    modifier: Modifier = Modifier
) {
    val bars = stats.bars
    if (bars.isEmpty()) return

    val maxDataVal = bars.maxOfOrNull { it.value } ?: 1f
    val maxTargetVal = bars.mapNotNull { it.targetValue }.maxOrNull() ?: 0f
    val maxScale = maxOf(maxDataVal, maxTargetVal, 1f)
    val refTarget = stats.referenceTarget
    val isNegLimitMode = habit.isNegative && stats.isAggregateSum

    Column(modifier = modifier.fillMaxWidth()) {
        val plotHeight = 124.dp
        val containerHeight = 160.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(containerHeight)
        ) {
            if (refTarget != null && refTarget > 0f) {
                val targetRatio = (refTarget / maxScale).coerceIn(0f, 1f)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(plotHeight)
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                ) {
                    val lineY = size.height * (1f - targetRatio)
                    drawLine(
                        color = when {
                            isEInk -> Color(0xFF111115)
                            isNegLimitMode -> ErrorRed.copy(alpha = 0.72f)
                            else -> SuccessGreen.copy(alpha = 0.72f)
                        },
                        start = Offset(0f, lineY),
                        end = Offset(size.width, lineY),
                        strokeWidth = 1.6.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                bars.forEach { bar ->
                    val ratio = if (bar.isActivePeriod) (bar.value / maxScale).coerceIn(0f, 1f) else 0f
                    val barHeight = (plotHeight - 4.dp) * ratio
                    val renderedBarHeight = if (barHeight < 5.dp) 5.dp else barHeight
                    val hitsTarget = bar.targetValue != null && if (isNegLimitMode) {
                        bar.hasExplicitCheckIn && !bar.hasExplicitFail && bar.value <= bar.targetValue
                    } else {
                        bar.value >= bar.targetValue
                    }
                    val overLimit = bar.targetValue != null && isNegLimitMode && (bar.value > bar.targetValue || bar.hasExplicitFail)
                    val barColor = when {
                        !bar.isActivePeriod -> if (isEInk) Color(0xFFF4F4F5) else ProgressTrack.copy(alpha = 0.35f)
                        bar.value <= 0f && !(isNegLimitMode && hitsTarget) -> if (isEInk) Color(0xFFE4E4E7) else ProgressTrack
                        isEInk && overLimit -> Color(0xFF52525B)
                        isEInk && hitsTarget -> Color(0xFF111115)
                        isEInk -> Color(0xFF71717A)
                        overLimit -> ErrorRed
                        hitsTarget -> SuccessGreen
                        bar.targetValue != null -> habitColor.copy(alpha = 0.62f)
                        else -> habitColor
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        if (bar.isActivePeriod && (bar.value > 0f || (isNegLimitMode && bar.hasExplicitCheckIn))) {
                            Text(
                                text = formatChartNumber(bar.value),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.58f)
                                .height(renderedBarHeight)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(barColor)
                                .then(
                                    if (isEInk && bar.isActivePeriod) {
                                        Modifier.border(0.8.dp, Color(0xFF111115), RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    } else Modifier
                                )
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            bars.forEach { bar ->
                Text(
                    text = bar.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (!bar.isActivePeriod) TextSecondary.copy(alpha = 0.45f) else TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = if (bar.isCurrentPeriod) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (refTarget != null && refTarget > 0f) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Canvas(modifier = Modifier.width(18.dp).height(4.dp)) {
                    drawLine(
                        color = when {
                            isEInk -> Color(0xFF111115)
                            isNegLimitMode -> ErrorRed.copy(alpha = 0.8f)
                            else -> SuccessGreen.copy(alpha = 0.8f)
                        },
                        start = Offset(0f, size.height / 2f),
                        end = Offset(size.width, size.height / 2f),
                        strokeWidth = 1.6.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()), 0f)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isNegLimitMode) {
                        tr(language, "Max. Limit", "მაქს. ლიმიტი", "上限线", "Max limit", "Limite max")
                    } else {
                        tr(language, "Ziel-Linie", "მიზნის ხაზი", "目标线", "Target line", "Ligne d'objectif")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontSize = 10.sp
                )
            }
        }
    }
}