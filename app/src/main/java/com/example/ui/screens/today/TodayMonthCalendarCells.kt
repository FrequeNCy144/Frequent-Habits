package com.example.ui.screens.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DayRingBreakdown
import com.example.ui.theme.*
import java.time.LocalDate

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState

@Composable
fun MonthGridPicker(
    pickerYear: Int,
    currentYear: Int,
    currentMonth: Int,
    selectedYear: Int,
    selectedMonth: Int,
    language: String,
    palette: TodayFrequencyPalette,
    isEInk: Boolean,
    onYearSelected: (Int) -> Unit = {},
    onMonthSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minYear: Int = currentYear,
    minMonth: Int = 1
) {
    val shortMonthNames = remember(language) {
        when (language) {
            "de" -> listOf("Jan", "Feb", "Mär", "Apr", "Mai", "Jun", "Jul", "Aug", "Sep", "Okt", "Nov", "Dez")
            "fr" -> listOf("Janv", "Févr", "Mars", "Avr", "Mai", "Juin", "Juil", "Août", "Sept", "Oct", "Nov", "Déc")
            "ka" -> listOf("იან", "თებ", "მარ", "აპრ", "მაი", "ივნ", "ივლ", "აგვ", "სექ", "ოქტ", "ნოე", "დეკ")
            "zh" -> listOf("1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月")
            "ru" -> listOf("Янв", "Фев", "Мар", "Апр", "Май", "Июн", "Июл", "Авг", "Сен", "Окт", "Ноя", "Дек")
            else -> listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        }
    }

    val effectiveMinYear = minYear.coerceAtMost(currentYear)
    val availableYears = remember(effectiveMinYear, currentYear) {
        (effectiveMinYear..currentYear).toList().reversed()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Year selection row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            availableYears.forEach { y ->
                val isYearSelected = y == pickerYear
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = when {
                        isYearSelected -> palette.accentLuminous.copy(alpha = if (isEInk) 0.16f else 0.22f)
                        isEInk -> palette.cardBg
                        else -> palette.elevatedBg
                    },
                    border = BorderStroke(
                        width = if (isYearSelected) (if (isEInk) 1.5.dp else 1.2.dp) else 0.8.dp,
                        color = if (isYearSelected) palette.accentLuminous else palette.borderSubtle
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onYearSelected(y) }
                        .testTag("year_pick_$y")
                ) {
                    Text(
                        text = "$y",
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = if (isYearSelected) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isYearSelected) palette.accentLuminous else TextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        val rows = (1..12).chunked(4)
        rows.forEach { rowMonths ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowMonths.forEach { m ->
                    val isFutureMonth = pickerYear == currentYear && m > currentMonth
                    val isBeforeMinMonth = pickerYear == effectiveMinYear && m < minMonth
                    val isSelectedMonth = pickerYear == selectedYear && m == selectedMonth
                    val isEnabled = !isFutureMonth && !isBeforeMinMonth

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isSelectedMonth -> palette.accentLuminous.copy(alpha = if (isEInk) 0.15f else 0.22f)
                            isEnabled -> palette.elevatedBg
                            else -> palette.cardBg.copy(alpha = 0.3f)
                        },
                        border = BorderStroke(
                            width = if (isSelectedMonth) (if (isEInk) 1.8.dp else 1.4.dp) else 0.8.dp,
                            color = when {
                                isSelectedMonth -> palette.accentLuminous
                                isEnabled -> palette.borderSubtle
                                else -> palette.borderSubtle.copy(alpha = 0.25f)
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = isEnabled) { onMonthSelected(m) }
                            .testTag("month_pick_$m")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = shortMonthNames.getOrElse(m - 1) { "$m" },
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 13.sp,
                                fontWeight = if (isSelectedMonth) FontWeight.Bold else FontWeight.SemiBold,
                                color = when {
                                    isSelectedMonth -> palette.accentLuminous
                                    isEnabled -> TextPrimary
                                    else -> palette.mutedMeta.copy(alpha = 0.35f)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TodayMonthDayCell(
    date: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    isFuture: Boolean,
    isEnabled: Boolean,
    dayBreakdown: DayRingBreakdown?,
    dayStatus: String,
    hasPastPending: Boolean,
    accentColor: Color,
    palette: TodayFrequencyPalette,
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
    val showRing = isEnabled && !isFuture && totalUnits > 0.001f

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
        else -> accentColor.copy(alpha = if (isEInk) 0.78f else 0.6f)
    }

    val dateColor = when {
        !isEnabled -> TextSecondary.copy(alpha = 0.28f)
        isSelected -> palette.accentLuminous
        isToday -> palette.accentLuminous
        isFuture -> TextSecondary.copy(alpha = 0.35f)
        else -> TextPrimary
    }

    val cellShape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(cellShape)
            .then(
                if (isSelected) {
                    Modifier
                        .background(
                            color = accentColor.copy(alpha = if (isEInk) 0.12f else if (isLightMode) 0.15f else 0.22f),
                            shape = cellShape
                        )
                        .border(
                            width = if (isEInk) 1.8.dp else 1.4.dp,
                            color = if (isLightMode || isEInk) accentColor else palette.accentLuminous,
                            shape = cellShape
                        )
                } else if (isToday) {
                    Modifier
                        .background(palette.elevatedBg, cellShape)
                        .border(1.dp, palette.accentLuminous.copy(alpha = 0.45f), cellShape)
                } else {
                    Modifier
                }
            )
            .clickable(enabled = isEnabled) { onClick() }
            .testTag("month_day_${date}"),
        contentAlignment = Alignment.Center
    ) {
        if (showRing) {
            Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                val strokeWidth = 1.8.dp.toPx()
                val inset = strokeWidth / 2f
                val radius = (size.minDimension - strokeWidth) / 2f
                val arcSize = androidx.compose.ui.geometry.Size(
                    width = size.width - strokeWidth,
                    height = size.height - strokeWidth
                )
                val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)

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
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 2.5.dp.toPx()), 0f)
                        )
                    } else {
                        Stroke(width = strokeWidth)
                    }
                    drawCircle(color = seg.color, radius = radius, style = stroke)
                } else if (segments.size > 1) {
                    val gapAngle = 8f
                    val totalGap = gapAngle * segments.size
                    val usableSweep = (360f - totalGap).coerceAtLeast(180f)
                    var currentStart = -90f

                    segments.forEach { seg ->
                        val sweep = (seg.ratio * usableSweep).coerceAtLeast(4f)
                        val stroke = if (seg.dashed) {
                            Stroke(
                                width = strokeWidth,
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.5.dp.toPx(), 2.5.dp.toPx()), 0f)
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

        // Day Number
        Text(
            text = date.dayOfMonth.toString(),
            fontFamily = FrequencyDisplayFontFamily,
            color = dateColor,
            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = 12.5.sp
        )

        // Accent indicator dot for Today
        if (isToday) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp)
                    .size(4.dp)
                    .background(palette.accentLuminous, CircleShape)
            )
        }
    }
}
