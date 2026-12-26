package com.example.ui.screens.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DayRingBreakdown
import com.example.data.OverallCalendarData
import com.example.ui.theme.*
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
internal fun OverallHeatmapMatrix(
    lazyRowState: LazyListState,
    startMonday: LocalDate,
    totalWeeks: Int,
    todayDate: LocalDate,
    todayDateString: String,
    earliestAllowedDate: LocalDate,
    selectedDayStr: String,
    overallCalendarData: OverallCalendarData,
    pendingPastDates: Set<String>,
    dailyNoteDates: Set<String>,
    weekdayLabels: List<String>,
    locale: Locale,
    language: String,
    accentColor: Color,
    palette: FrequencyPalette,
    isEInk: Boolean,
    isLightMode: Boolean,
    onSelectDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cellSize = 23.dp
    val rowGap = 4.dp
    val colGap = 3.5.dp
    val monthHeaderHeight = 18.dp
    val monthHeaderGap = 4.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("overall_heatmap_matrix"),
        verticalAlignment = Alignment.Top
    ) {
        // Pinned Weekday Column (MO..SO)
        Column(
            modifier = Modifier.width(24.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(monthHeaderHeight + monthHeaderGap))
            Column(verticalArrangement = Arrangement.spacedBy(rowGap)) {
                weekdayLabels.forEach { label ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(cellSize),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = label,
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.mutedMeta,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Horizontally Scrollable Multi-Month Matrix (Columns = Weeks, Rows = MO..SO)
        val showStartFade = lazyRowState.canScrollBackward
        val showEndFade = lazyRowState.canScrollForward
        LazyRow(
            state = lazyRowState,
            horizontalArrangement = Arrangement.spacedBy(colGap),
            contentPadding = PaddingValues(start = 2.dp, end = 6.dp),
            modifier = Modifier
                .weight(1f)
                .then(
                    if (isEInk || (!showStartFade && !showEndFade)) {
                        Modifier
                    } else {
                        Modifier
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .drawWithContent {
                                drawContent()
                                if (size.width > 20f) {
                                    val fadeFraction = (12.dp.toPx() / size.width).coerceIn(0.01f, 0.06f)
                                    val startColor = if (showStartFade) Color.Transparent else Color.Black
                                    val endColor = if (showEndFade) Color.Transparent else Color.Black
                                    drawRect(
                                        brush = Brush.horizontalGradient(
                                            colorStops = arrayOf(
                                                0f to startColor,
                                                fadeFraction to Color.Black,
                                                (1f - fadeFraction) to Color.Black,
                                                1f to endColor
                                            )
                                        ),
                                        blendMode = BlendMode.DstIn
                                    )
                                }
                            }
                    }
                )
        ) {
            items(
                count = totalWeeks,
                key = { weekIndex -> startMonday.plusWeeks(weekIndex.toLong()).toString() }
            ) { weekIndex ->
                val weekMonday = remember(startMonday, weekIndex) {
                    startMonday.plusWeeks(weekIndex.toLong())
                }
                val monthLabel = remember(weekMonday, weekIndex, totalWeeks, language, locale) {
                    resolveWeekColumnMonthLabel(
                        weekMonday = weekMonday,
                        weekIndex = weekIndex,
                        language = language,
                        locale = locale
                    )
                }

                Column(
                    modifier = Modifier.width(cellSize),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Month & Year label aligned to the start week of each month
                    Box(
                        modifier = Modifier
                            .width(cellSize)
                            .height(monthHeaderHeight),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (monthLabel != null) {
                            Text(
                                text = monthLabel,
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (monthLabel.contains("'")) palette.accentLuminous else palette.mutedMeta,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Visible,
                                textAlign = TextAlign.Start
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(monthHeaderGap))

                    Column(verticalArrangement = Arrangement.spacedBy(rowGap)) {
                        for (dayOffset in 0..6) {
                            val date = weekMonday.plusDays(dayOffset.toLong())
                            val dateStr = date.toString()
                            val isFuture = date > todayDate
                            val isToday = dateStr == todayDateString
                            val isSelected = dateStr == selectedDayStr
                            val isEnabled = !isFuture && date >= earliestAllowedDate
                            val dayBreakdown = overallCalendarData.breakdownMap[dateStr]
                            val dayStatus = overallCalendarData.statusMap[dateStr] ?: "INACTIVE"
                            val hasPastPending = dateStr < todayDateString && dateStr in pendingPastDates
                            val hasNote = !isFuture && dateStr in dailyNoteDates

                            HeatmapStatusRingCell(
                                dateStr = dateStr,
                                isSelected = isSelected,
                                isToday = isToday,
                                isFuture = isFuture,
                                isEnabled = isEnabled,
                                dayBreakdown = dayBreakdown,
                                dayStatus = dayStatus,
                                hasPastPending = hasPastPending,
                                hasNote = hasNote,
                                accentColor = accentColor,
                                palette = palette,
                                isEInk = isEInk,
                                isLightMode = isLightMode,
                                onClick = { onSelectDate(dateStr) },
                                modifier = Modifier.size(cellSize)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun resolveWeekColumnMonthLabel(
    weekMonday: LocalDate,
    weekIndex: Int,
    language: String,
    locale: Locale
): String? {
    val firstOfMonth = (0..6).map { weekMonday.plusDays(it.toLong()) }.firstOrNull { it.dayOfMonth == 1 }
    val nextWeekMonday = weekMonday.plusWeeks(1)
    val nextWeekHasFirst = (0..6).any { nextWeekMonday.plusDays(it.toLong()).dayOfMonth == 1 }

    val targetDate = when {
        firstOfMonth != null -> firstOfMonth
        weekIndex == 0 && !nextWeekHasFirst -> weekMonday
        else -> return null
    }

    val rawMonth = if (language == "zh") {
        "${targetDate.monthValue}月"
    } else {
        targetDate.month.getDisplayName(TextStyle.SHORT_STANDALONE, locale)
            .replace(".", "")
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    }

    return if (targetDate.monthValue == 1 || weekIndex == 0) {
        val shortYear = (targetDate.year % 100).toString().padStart(2, '0')
        "$rawMonth '$shortYear"
    } else {
        rawMonth
    }
}

@Composable
internal fun HeatmapStatusRingCell(
    dateStr: String,
    isSelected: Boolean,
    isToday: Boolean,
    isFuture: Boolean,
    isEnabled: Boolean,
    dayBreakdown: DayRingBreakdown?,
    dayStatus: String,
    hasPastPending: Boolean,
    hasNote: Boolean,
    accentColor: Color,
    palette: FrequencyPalette,
    isEInk: Boolean,
    isLightMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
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
    val showStatusRing = isEnabled && !isFuture && totalUnits > 0.001f

    val doneRatio = if (totalUnits > 0f) (effectiveDoneUnits / totalUnits).coerceIn(0f, 1f) else 0f
    val nonDoneTotal = effectiveFailedUnits + effectivePausedUnits + effectivePendingUnits
    val remainingRatio = (1f - doneRatio).coerceAtLeast(0f)
    val failedRatio = if (nonDoneTotal > 0f) remainingRatio * (effectiveFailedUnits / nonDoneTotal) else 0f
    val pausedRatio = if (nonDoneTotal > 0f) remainingRatio * (effectivePausedUnits / nonDoneTotal) else 0f
    val pendingRatio = if (nonDoneTotal > 0f) remainingRatio * (effectivePendingUnits / nonDoneTotal) else 0f

    val successColor = SuccessGreen
    val failedColor = FailedRed
    val pausedColor = if (isLightMode || isEInk) RestBlueLight else RestBlue
    val pendingColor = when {
        !isToday -> if (isLightMode || isEInk) Color(0xFFD97706) else Color(0xFFFACC15)
        else -> accentColor.copy(alpha = if (isEInk) 0.78f else 0.65f)
    }
    val inactiveRingColor = when {
        isEInk -> palette.borderSubtle.copy(alpha = 0.68f)
        isLightMode -> palette.border.copy(alpha = 0.72f)
        else -> palette.border.copy(alpha = 0.62f)
    }
    val noteDotColor = if (isEInk) Color(0xFFD97706) else HabitYellow
    val cellShape = RoundedCornerShape(7.dp)

    Box(
        modifier = modifier
            .clip(cellShape)
            .then(
                when {
                    isSelected -> Modifier
                        .background(
                            color = accentColor.copy(alpha = if (isEInk) 0.14f else if (isLightMode) 0.16f else 0.24f),
                            shape = cellShape
                        )
                        .border(
                            width = if (isEInk) 1.6.dp else 1.4.dp,
                            color = if (isLightMode || isEInk) accentColor else palette.accentLuminous,
                            shape = cellShape
                        )
                    isToday -> Modifier
                        .background(palette.elevatedBg, cellShape)
                        .border(0.9.dp, palette.accentLuminous.copy(alpha = 0.55f), cellShape)
                    else -> Modifier
                }
            )
            .semantics { contentDescription = dateStr }
            .clickable(enabled = isEnabled, role = Role.Button, onClick = onClick)
            .testTag("heatmap_day_$dateStr"),
        contentAlignment = Alignment.Center
    ) {
        if (isFuture || !isEnabled) {
            Box(
                modifier = Modifier
                    .size(3.5.dp)
                    .background(palette.mutedMeta.copy(alpha = 0.16f), CircleShape)
            )
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp)
            ) {
                if (!showStatusRing) {
                    val strokeW = 1.15.dp.toPx()
                    val r = (size.minDimension - strokeW) / 2f
                    drawCircle(
                        color = inactiveRingColor,
                        radius = r,
                        style = Stroke(width = strokeW)
                    )
                } else {
                    val strokeWidth = 2.dp.toPx()
                    val inset = strokeWidth / 2f
                    val radius = (size.minDimension - strokeWidth) / 2f
                    val arcSize = Size(
                        width = size.width - strokeWidth,
                        height = size.height - strokeWidth
                    )
                    val topLeft = Offset(inset, inset)

                    data class Segment(val ratio: Float, val color: Color, val dashed: Boolean)
                    val segments = buildList {
                        if (doneRatio > 0.008f) add(Segment(doneRatio, successColor, dashed = false))
                        if (failedRatio > 0.008f) add(Segment(failedRatio, failedColor, dashed = false))
                        if (pausedRatio > 0.008f) add(Segment(pausedRatio, pausedColor, dashed = false))
                        if (pendingRatio > 0.008f) add(Segment(pendingRatio, pendingColor, dashed = true))
                    }

                    if (segments.size == 1) {
                        val seg = segments.first()
                        val stroke = if (seg.dashed) {
                            Stroke(
                                width = strokeWidth,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.6.dp.toPx(), 2.2.dp.toPx()), 0f)
                            )
                        } else {
                            Stroke(width = strokeWidth)
                        }
                        drawCircle(color = seg.color, radius = radius, style = stroke)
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
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.2.dp.toPx(), 2.2.dp.toPx()), 0f)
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

                if (hasNote) {
                    drawCircle(
                        color = noteDotColor,
                        radius = 2.dp.toPx(),
                        center = center
                    )
                }
            }
        }
    }
}
