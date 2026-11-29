package com.example.ui.screens.stats

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.tr
import com.example.ui.components.InfoIconButton
import com.example.ui.components.TimeframeSelectorPills
import com.example.ui.theme.*
import java.util.Locale
import kotlin.math.roundToInt

data class SuccessRateStats(
    val doneCount: Int = 0,
    val missedCount: Int = 0,
    val skippedCount: Int = 0,
    val pendingCount: Int = 0,
    val totalCount: Int = 0
)

fun calculateHabitSuccessStatsForPeriod(
    habit: Habit,
    logs: List<HabitLog>,
    periodIndex: Int // 0 = Week, 1 = Month, 2 = Year, 3 = Total
): SuccessRateStats {
    val today = EffectiveDateHelper.today()
    val todayStr = today.toString()

    val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
    val rawHabitStartDate = java.time.Instant.ofEpochMilli(validStartMillis.coerceAtLeast(946684800000L)).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
    val habitStartDate = if (rawHabitStartDate.isBefore(today.minusYears(5))) today.minusYears(5) else rawHabitStartDate
    val startSdfStr = habitStartDate.toString()

    val startDate = when (periodIndex) {
        0 -> { // This Week
            val dayOfWeek = today.dayOfWeek.value
            val weekStart = today.minusDays((dayOfWeek - 1).toLong())
            if (weekStart.isBefore(habitStartDate)) habitStartDate else weekStart
        }
        1 -> { // This Month
            val monthStart = today.withDayOfMonth(1)
            if (monthStart.isBefore(habitStartDate)) habitStartDate else monthStart
        }
        2 -> { // This Year
            val yearStart = today.withDayOfYear(1)
            if (yearStart.isBefore(habitStartDate)) habitStartDate else yearStart
        }
        else -> habitStartDate
    }

    if (startDate.isAfter(today)) {
        return SuccessRateStats()
    }

    val habitLogs = logs.filter { it.habitId == habit.id }
    val logsByDate = habitLogs.associateBy { it.date }
    val isPeriodic = PeriodicStreakCalculator.isPeriodicHabit(habit)

    var done = 0
    var missed = 0
    var skipped = 0
    var pending = 0

    var current = startDate
    while (!current.isAfter(today)) {
        val dateStr = current.toString()
        val isActive = isHabitActiveOnDate(habit, dateStr, habitLogs)
        val isBonus = !isActive && HabitScheduleExceptionHelper.isBonusOnDate(habit, dateStr)
        if (isActive || isBonus) {
            val log = logsByDate[dateStr]
            val status = if (isPeriodic && isActive) {
                val isMet = PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, dateStr, habitLogs)
                val isOptional = PeriodicStreakCalculator.isPeriodicBufferDay(habit, dateStr, habitLogs)
                if (dateStr == todayStr && (log == null || log.value == 0f || log.value == -3f) && !isMet && isOptional) {
                    "INACTIVE"
                } else {
                    getLogStatus(habit, log, dateStr, startSdfStr, todayStr, isMet, habitLogs)
                }
            } else {
                getLogStatus(habit, log, dateStr, startSdfStr, todayStr, logs = habitLogs)
            }
            when (status) {
                "SUCCESS" -> done++
                "FAILED" -> missed++
                "PAUSED" -> skipped++
                "PENDING" -> pending++
            }
        }
        current = current.plusDays(1)
    }

    val total = done + missed + skipped + pending
    return SuccessRateStats(done, missed, skipped, pending, total)
}

fun calculateOverallSuccessStats(
    allHabits: List<Habit>,
    allLogs: List<HabitLog>,
    periodIndex: Int = 0 // 0 = Week, 1 = Month, 2 = Year, 3 = Total
): SuccessRateStats {
    val activeHabits = allHabits.filter { !it.isArchived }
    if (activeHabits.isEmpty()) return SuccessRateStats()

    var totalDone = 0
    var totalMissed = 0
    var totalSkipped = 0
    var totalPending = 0

    activeHabits.forEach { habit ->
        val habitStats = calculateHabitSuccessStatsForPeriod(habit, allLogs, periodIndex)
        totalDone += habitStats.doneCount
        totalMissed += habitStats.missedCount
        totalSkipped += habitStats.skippedCount
        totalPending += habitStats.pendingCount
    }

    val total = totalDone + totalMissed + totalSkipped + totalPending
    return SuccessRateStats(totalDone, totalMissed, totalSkipped, totalPending, total)
}

@Composable
fun SuccessRateCard(
    title: String,
    doneCount: Int,
    missedCount: Int,
    skippedCount: Int,
    pendingCount: Int,
    language: String,
    infoTitle: String,
    infoExplanation: String,
    onInfoClick: (String, String) -> Unit,
    showTimeframeSelector: Boolean = false,
    selectedTimeframeIndex: Int = 0,
    accentColor: Color = PrimaryViolet,
    onTimeframeSelected: (Int) -> Unit = {}
) {
    val totalCount = doneCount + missedCount + skippedCount + pendingCount
    val donePct = if (totalCount > 0) ((doneCount.toFloat() / totalCount.toFloat()) * 100f).roundToInt() else 0
    val missedPct = if (totalCount > 0) ((missedCount.toFloat() / totalCount.toFloat()) * 100f).roundToInt() else 0
    val skippedPct = if (totalCount > 0) ((skippedCount.toFloat() / totalCount.toFloat()) * 100f).roundToInt() else 0
    val pendingPct = if (totalCount > 0) ((pendingCount.toFloat() / totalCount.toFloat()) * 100f).roundToInt() else 0

    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else accentColor
    val effectiveSuccessColor = if (isEInk) Color(0xFF111115) else SuccessGreen
    val animProgress = remember { Animatable(if (isEInk) 1f else 0f) }
    LaunchedEffect(doneCount, missedCount, skippedCount, pendingCount, selectedTimeframeIndex, isEInk) {
        if (isEInk) {
            animProgress.snapTo(1f)
        } else {
            animProgress.snapTo(0f)
            animProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
            )
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(if (isEInk) 1.5.dp else 1.2.dp, if (isEInk) Color(0xFF111115) else AppBorder, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(effectiveAccent.copy(alpha = if (isEInk) 0.12f else 0.18f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Success Rate",
                            tint = effectiveAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title.uppercase(Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    InfoIconButton(
                        title = infoTitle,
                        explanation = infoExplanation,
                        onClick = onInfoClick
                    )
                }
            }

            // Timeframe Selector Row (if enabled)
            if (showTimeframeSelector) {
                Spacer(modifier = Modifier.height(14.dp))
                TimeframeSelectorPills(
                    selectedTimeframeIndex = selectedTimeframeIndex,
                    onTimeframeSelected = onTimeframeSelected,
                    language = language,
                    accentColor = accentColor
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Ring Canvas + Center Content
            val isLightMode = !isEInk && AppBg.red > 0.5f
            val doneColor = if (isEInk) Color(0xFF111115) else SuccessGreen
            val missedColor = if (isEInk) Color(0xFF3F3F46) else HabitRed
            val skippedColor = if (isEInk) Color(0xFFA1A1AA) else Color(0xFFF97316)
            val pendingColor = when {
                isEInk -> Color(0xFFD4D4D8)
                isLightMode -> Color(0xFFEAB308)
                else -> Color(0xFFFACC15)
            }
            val pendingTextColor = when {
                isEInk -> TextPrimary
                isLightMode -> Color(0xFFB45309)
                else -> Color(0xFFFACC15)
            }

            Box(
                modifier = Modifier.size(180.dp),
                contentAlignment = Alignment.Center
            ) {
                val ringTrackColor = ProgressTrack

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val animatedFactor = animProgress.value
                    val strokeWidth = 16.dp.toPx()
                    val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)

                    if (totalCount == 0) {
                        drawArc(
                            color = ringTrackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = stroke
                        )
                    } else {
                        val activeValues = listOf(
                            doneCount to doneColor,
                            missedCount to missedColor,
                            skippedCount to skippedColor,
                            pendingCount to pendingColor
                        ).filter { it.first > 0 }

                        val activeCount = activeValues.size
                        val gapAngle = if (activeCount > 1) 6f else 0f
                        val totalGapAngle = activeCount * gapAngle
                        val availableAngle = (360f - totalGapAngle) * animatedFactor

                        var currentStartAngle = -90f

                        activeValues.forEach { (count, color) ->
                            val sweep = (count.toFloat() / totalCount.toFloat()) * availableAngle
                            if (sweep > 0f) {
                                drawArc(
                                    color = color,
                                    startAngle = currentStartAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = stroke
                                )
                                currentStartAngle += sweep + gapAngle
                            }
                        }
                    }
                }

                // Center Information
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(effectiveSuccessColor.copy(alpha = if (isEInk) 0.12f else 0.18f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Success",
                            tint = effectiveSuccessColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$donePct%",
                        style = MaterialTheme.typography.headlineLarge,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tr(
                            language,
                            "$doneCount von $totalCount",
                            "$doneCount $totalCount -დან",
                            "$doneCount / $totalCount",
                            "$doneCount of $totalCount",
                            "$doneCount sur $totalCount"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Summary Metrics Cards at the bottom (symmetrical 2x2 grid)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricPillBox(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.CheckCircle,
                        iconTint = if (isEInk) Color.White else SuccessGreen,
                        bgColor = if (isEInk) doneColor else SuccessGreen.copy(alpha = if (isLightMode) 0.14f else 0.18f),
                        textColor = if (isEInk) TextPrimary else SuccessGreen,
                        value = "$donePct%",
                        count = doneCount,
                        label = tr(language, "Erreicht", "შესრულებულია", "完成", "Done", "Terminé")
                    )
                    MetricPillBox(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Close,
                        iconTint = if (isEInk) Color.White else HabitRed,
                        bgColor = if (isEInk) missedColor else HabitRed.copy(alpha = if (isLightMode) 0.14f else 0.18f),
                        textColor = if (isEInk) TextPrimary else HabitRed,
                        value = "$missedPct%",
                        count = missedCount,
                        label = tr(language, "Gescheitert", "გაუშვა", "未达成", "Missed", "Échoué")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricPillBox(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.FastForward,
                        iconTint = if (isEInk) Color(0xFF111115) else Color(0xFFF97316),
                        bgColor = if (isEInk) skippedColor else Color(0xFFF97316).copy(alpha = if (isLightMode) 0.14f else 0.18f),
                        textColor = if (isEInk) TextPrimary else Color(0xFFF97316),
                        value = "$skippedPct%",
                        count = skippedCount,
                        label = tr(language, "Skipped", "გამოტოვებული", "已跳过", "Skipped", "Ignoré")
                    )
                    MetricPillBox(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Schedule,
                        iconTint = if (isEInk) Color(0xFF111115) else pendingTextColor,
                        bgColor = if (isEInk) pendingColor else pendingColor.copy(alpha = if (isLightMode) 0.16f else 0.18f),
                        textColor = pendingTextColor,
                        value = "$pendingPct%",
                        count = pendingCount,
                        label = tr(language, "Ausstehend", "მომლოდინე", "待完成", "Pending", "En attente")
                    )
                }
            }
        }
    }
}

@Composable
fun MetricPillBox(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    bgColor: Color,
    value: String,
    count: Int,
    label: String,
    textColor: Color = iconTint
) {
    val isEInk = LocalEInkMode.current
    val isLightMode = !isEInk && AppBg.red > 0.5f
    val accentForSurface = if (isEInk) Color(0xFF111115) else textColor
    val tileSurfaceColor = when {
        isEInk -> AppCard
        isLightMode -> lerp(AppBg, accentForSurface, 0.06f)
        else -> lerp(ProgressTrack, accentForSurface, 0.08f)
    }
    val tileBorderColor = when {
        isEInk -> Color(0xFF111115)
        isLightMode -> lerp(AppBorder, accentForSurface, 0.30f)
        else -> lerp(AppBorder, accentForSurface, 0.32f)
    }

    Surface(
        modifier = modifier,
        color = tileSurfaceColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (isEInk) 1.2.dp else 1.dp, tileBorderColor)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(bgColor, CircleShape)
                    .border(
                        width = if (isEInk) 1.dp else 0.8.dp,
                        color = if (isEInk) Color(0xFF111115) else accentForSurface.copy(alpha = 0.35f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
                color = TextSecondary,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
