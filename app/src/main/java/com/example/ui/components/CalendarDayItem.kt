package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DayRingBreakdown
import com.example.data.EffectiveDateHelper
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.data.getLogStatus
import com.example.data.isHabitActiveOnDate
import com.example.data.isLogCompleted
import androidx.compose.ui.draw.clip
import com.example.ui.screens.today.FrequencyBodyFontFamily
import com.example.ui.screens.today.FrequencyDisplayFontFamily
import com.example.ui.screens.today.rememberTodayFrequencyPalette
import com.example.ui.theme.*

@Composable
fun CalendarDayItem(
    dayStr: String,
    dayNum: String,
    dayName: String,
    isSelected: Boolean,
    onSelect: (String) -> Unit,
    isToday: Boolean,
    isFuture: Boolean,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    dayStatus: String = "INACTIVE",
    dayBreakdown: DayRingBreakdown? = null,
    hasPastPending: Boolean = false,
    accentColor: Color = PrimaryViolet
) {
    val isEInk = LocalEInkMode.current
    val isLightMode = !isEInk && AppBg.red > 0.5f
    val palette = rememberTodayFrequencyPalette(accentColor)

    val effectiveDoneUnits: Float
    val effectiveFailedUnits: Float
    val effectivePausedUnits: Float
    val effectivePendingUnits: Float

    if (dayBreakdown != null && (dayBreakdown.totalActiveCount > 0 || dayBreakdown.pausedCount > 0 || hasPastPending)) {
        val rawDone = (dayBreakdown.completedCount.toFloat() + dayBreakdown.partialCreditSum).coerceAtLeast(0f)
        val rawFailed = dayBreakdown.failedCount.toFloat().coerceAtLeast(0f)
        val rawPaused = dayBreakdown.pausedCount.toFloat().coerceAtLeast(0f)
        val rawPendingBase = (dayBreakdown.pendingCount.toFloat() - dayBreakdown.partialCreditSum).coerceAtLeast(0f)
        val rawPending = if (hasPastPending && rawPendingBase <= 0.001f) 1f else rawPendingBase

        effectiveDoneUnits = rawDone
        effectiveFailedUnits = rawFailed
        effectivePausedUnits = rawPaused
        effectivePendingUnits = rawPending
    } else {
        val isPastPendingFallback = hasPastPending || (dayStatus == "PENDING" && !isToday && !isFuture)
        effectiveDoneUnits = if (dayStatus == "SUCCESS") 1f else 0f
        effectiveFailedUnits = if (dayStatus == "FAILED") 1f else 0f
        effectivePausedUnits = if (dayStatus == "PAUSED") 1f else 0f
        effectivePendingUnits = if (isPastPendingFallback || (isToday && (dayStatus == "PENDING" || dayStatus == "INACTIVE"))) 1f else 0f
    }

    val totalUnits = effectiveDoneUnits + effectiveFailedUnits + effectivePausedUnits + effectivePendingUnits
    val showRing = isEnabled && !isFuture && totalUnits > 0.001f
    val isPerfectDay = showRing &&
        effectiveDoneUnits > 0.001f &&
        effectiveFailedUnits <= 0.001f &&
        effectivePendingUnits <= 0.001f &&
        effectivePausedUnits <= 0.001f

    val targetDoneRatio = if (totalUnits > 0f) (effectiveDoneUnits / totalUnits).coerceIn(0f, 1f) else 0f
    val animatedDoneRatio by animateFloatAsState(
        targetValue = targetDoneRatio,
        animationSpec = if (isEInk) snap() else tween(durationMillis = 250),
        label = "dayRingDoneRatio"
    )

    val dayScale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = if (isEInk) snap() else tween(120),
        label = "dayScale"
    )

    val successColor = SuccessGreen
    val failedColor = FailedRed
    val pausedColor = if (isLightMode || isEInk) RestBlueLight else RestBlue
    val pendingColor = when {
        !isToday -> if (isLightMode || isEInk) Color(0xFFD97706) else Color(0xFFFACC15)
        else -> accentColor.copy(alpha = if (isEInk) 0.78f else 0.6f)
    }

    val weekdayColor = when {
        !isEnabled -> TextSecondary.copy(alpha = 0.28f)
        isSelected -> palette.accentLuminous
        isToday -> palette.accentLuminous
        isFuture -> TextSecondary.copy(alpha = 0.35f)
        else -> palette.mutedMeta
    }

    val dateColor = when {
        !isEnabled -> TextSecondary.copy(alpha = 0.28f)
        isSelected -> TextPrimary
        isToday -> palette.accentLuminous
        isFuture -> TextSecondary.copy(alpha = 0.38f)
        else -> TextPrimary
    }

    // Selected day gets a luminous accent-tinted + bordered pill in Dark/Light/Color E-Ink mode;
    // unselected days sit inside subtle recessed tiles echoing precision calendar grids.
    val tileShape = RoundedCornerShape(14.dp)
    val bgModifier = if (isSelected) {
        Modifier
            .clip(tileShape)
            .background(
                color = accentColor.copy(alpha = if (isEInk) 0.11f else if (isLightMode) 0.14f else 0.20f),
                shape = tileShape
            )
            .border(
                width = if (isEInk) 1.8.dp else 1.5.dp,
                color = if (isLightMode || isEInk) accentColor else palette.accentLuminous,
                shape = tileShape
            )
            .padding(vertical = 8.dp, horizontal = 2.dp)
    } else if (isEInk) {
        Modifier
            .clip(tileShape)
            .border(
                width = 0.85.dp,
                color = palette.borderSubtle.copy(alpha = if (isFuture || !isEnabled) 0.3f else 0.75f),
                shape = tileShape
            )
            .padding(vertical = 8.dp, horizontal = 2.dp)
    } else {
        Modifier
            .clip(tileShape)
            .background(
                color = palette.cardBg.copy(alpha = if (isFuture || !isEnabled) 0.22f else 0.50f),
                shape = tileShape
            )
            .border(
                width = 0.65.dp,
                color = palette.borderSubtle.copy(alpha = if (isFuture || !isEnabled) 0.28f else 0.65f),
                shape = tileShape
            )
            .padding(vertical = 8.dp, horizontal = 2.dp)
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = dayScale
                scaleY = dayScale
            }
            .clip(tileShape)
            .clickable(enabled = isEnabled) { onSelect(dayStr) }
            .then(bgModifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Weekday Name (e.g. MO)
        Text(
            text = dayName.uppercase(),
            fontFamily = FrequencyBodyFontFamily,
            color = weekdayColor,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            letterSpacing = 0.6.sp
        )

        Spacer(modifier = Modifier.height(5.dp))

        // Date Number with Dynamic Multi-Status Circle
        Box(
            modifier = Modifier.size(34.dp),
            contentAlignment = Alignment.Center
        ) {
            if (showRing) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = if (isPerfectDay) 2.2.dp.toPx() else 2.0.dp.toPx()
                    val inset = strokeWidth / 2f
                    val radius = (size.minDimension - strokeWidth) / 2f
                    val arcSize = androidx.compose.ui.geometry.Size(
                        width = size.width - strokeWidth,
                        height = size.height - strokeWidth
                    )
                    val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)

                    if (isPerfectDay && !isEInk) {
                        drawCircle(
                            color = successColor.copy(alpha = if (isLightMode) 0.12f else 0.16f),
                            radius = radius - strokeWidth * 0.4f
                        )
                    }

                    // Keep animated done ratio clamped to remaining non-done weights
                    val nonDoneTotal = effectiveFailedUnits + effectivePausedUnits + effectivePendingUnits
                    val remainingRatio = (1f - animatedDoneRatio).coerceAtLeast(0f)
                    val failedRatio = if (nonDoneTotal > 0f) remainingRatio * (effectiveFailedUnits / nonDoneTotal) else 0f
                    val pausedRatio = if (nonDoneTotal > 0f) remainingRatio * (effectivePausedUnits / nonDoneTotal) else 0f
                    val pendingRatio = if (nonDoneTotal > 0f) remainingRatio * (effectivePendingUnits / nonDoneTotal) else 0f

                    data class RingSegment(
                        val ratio: Float,
                        val color: Color,
                        val dashed: Boolean
                    )

                    val segments = buildList {
                        if (animatedDoneRatio > 0.008f) add(RingSegment(animatedDoneRatio, successColor, dashed = false))
                        if (failedRatio > 0.008f) add(RingSegment(failedRatio, failedColor, dashed = false))
                        if (pausedRatio > 0.008f) add(RingSegment(pausedRatio, pausedColor, dashed = false))
                        if (pendingRatio > 0.008f) add(RingSegment(pendingRatio, pendingColor, dashed = true))
                    }

                    if (segments.size == 1) {
                        val seg = segments.first()
                        val stroke = if (seg.dashed) {
                            Stroke(
                                width = strokeWidth,
                                pathEffect = PathEffect.dashPathEffect(
                                    floatArrayOf(4.dp.toPx(), 3.dp.toPx()),
                                    0f
                                )
                            )
                        } else {
                            Stroke(width = strokeWidth)
                        }
                        drawCircle(
                            color = seg.color,
                            radius = radius,
                            style = stroke
                        )
                    } else if (segments.size > 1) {
                        val gapAngle = 10f
                        val totalGap = gapAngle * segments.size
                        val usableSweep = (360f - totalGap).coerceAtLeast(180f)
                        var currentStart = -90f

                        segments.forEach { seg ->
                            val sweep = (seg.ratio * usableSweep).coerceAtLeast(4f)
                            val stroke = if (seg.dashed) {
                                Stroke(
                                    width = strokeWidth,
                                    cap = StrokeCap.Round,
                                    pathEffect = PathEffect.dashPathEffect(
                                        floatArrayOf(3.5.dp.toPx(), 3.dp.toPx()),
                                        0f
                                    )
                                )
                            } else {
                                Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            }
                            drawArc(
                                color = seg.color,
                                startAngle = currentStart,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = stroke
                            )
                            currentStart += sweep + gapAngle
                        }
                    }
                }
            }

            Text(
                text = dayNum,
                fontFamily = FrequencyDisplayFontFamily,
                color = dateColor,
                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
}

fun getHabitProgressForDate(dateStr: String, habits: List<Habit>, logs: List<HabitLog>): Pair<Int, Int> {
    val logsByHabitId = logs.groupBy { it.habitId }
    val activeHabits = habits.filter { isHabitActiveOnDate(it, dateStr, logsByHabitId[it.id]) }
    if (activeHabits.isEmpty()) return 0 to 0

    val logsMap = logs.filter { it.date == dateStr }.associateBy { it.habitId }
    var completedCount = 0
    var nonPausedActiveCount = 0
    activeHabits.forEach { habit ->
        val habitLogs = logsByHabitId[habit.id].orEmpty()
        val log = logsMap[habit.id]
        val isPaused = log != null && log.isPaused
        if (!isPaused) {
            val isBufferOptional = com.example.data.PeriodicStreakCalculator.isPeriodicBufferDay(habit, dateStr, habitLogs)
            if (!isBufferOptional) {
                nonPausedActiveCount++
                val isExplicitlyFailed = log != null && log.value == -1f
                val isPeriodicMet = com.example.data.PeriodicStreakCalculator.isPeriodicHabit(habit) &&
                    com.example.data.PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, dateStr, habitLogs)
                if (!isExplicitlyFailed && (isLogCompleted(habit, log) || isPeriodicMet)) {
                    completedCount++
                }
            }
        }
    }
    return completedCount to nonPausedActiveCount
}

fun getDayCombinedStatus(dateStr: String, habits: List<Habit>, logs: List<HabitLog>): String {
    val todayStr = EffectiveDateHelper.todayString()
    if (dateStr > todayStr) return "INACTIVE"

    val logsByHabitId = logs.groupBy { it.habitId }
    val activeHabits = habits.filter { isHabitActiveOnDate(it, dateStr, logsByHabitId[it.id]) }
    if (activeHabits.isEmpty()) return "INACTIVE"

    val logsMap = logs.filter { it.date == dateStr }.associateBy { it.habitId }

    var anyPending = false
    var anyFailed = false
    var anySuccess = false
    var anyPaused = false

    activeHabits.forEach { habit ->
        val habitLogs = logsByHabitId[habit.id].orEmpty()
        val log = logsMap[habit.id]
        val isPeriodicTargetReached = (habit.frequency == "TIMES_WEEKLY" ||
            habit.frequency == "TIMES_MONTHLY" ||
            habit.frequency == "TIMES_YEARLY") &&
            com.example.data.PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, dateStr, habitLogs)

        val hStatus = getLogStatus(habit, log, dateStr, "1970-01-01", todayStr, isPeriodicTargetReached, habitLogs)

        if (hStatus == "PENDING") anyPending = true
        if (hStatus == "FAILED") anyFailed = true
        if (hStatus == "SUCCESS" || hStatus == "REST") anySuccess = true
        if (hStatus == "PAUSED") anyPaused = true
    }

    return when {
        anyPending -> "PENDING"
        anyFailed -> "FAILED"
        anySuccess -> "SUCCESS"
        anyPaused -> "PAUSED"
        else -> "SUCCESS"
    }
}
