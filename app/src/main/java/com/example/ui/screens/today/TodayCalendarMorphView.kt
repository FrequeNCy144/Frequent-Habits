package com.example.ui.screens.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.example.data.DayRingBreakdown
import com.example.tr
import com.example.ui.theme.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

/**
 * Shared height calculation matching TodayMonthCalendarView so the scrubbable morph
 * lands with zero layout jump at progress = 1f.
 */
internal fun computeMonthCalendarTotalHeight(
    availableWidth: Dp,
    rowCount: Int
): Dp {
    val gridW = (availableWidth - 24.dp).coerceAtLeast(140.dp)
    val cellW = (gridW - 18.dp) / 7f
    val gridTopY = 88.dp // top(10) + header(48) + gap(8) + weekdays(16) + gap(6)
    val gridHeight = cellW * rowCount + 4.dp * (rowCount - 1).coerceAtLeast(0)
    return gridTopY + gridHeight + 8.dp + 48.dp + 4.dp
}

internal const val WEEK_STRIP_MORPH_HEIGHT_DP = 81f

/**
 * Per-element continuous morph layer rendered strictly when 0f < progress < 1f.
 * Every cell of the active week individually interpolates its X, Y, width, height,
 * corner radius, ring size, and weekday label directly into its month grid slot,
 * while surrounding weeks unfold outward from behind the active row.
 */
@Composable
internal fun TodayCalendarMorphLayer(
    progress: Float,
    anchorMonday: LocalDate,
    displayedMonth: YearMonth,
    selectedDate: String,
    todayDateString: String,
    minDateStr: String,
    earliestHabitDateStr: String,
    language: String,
    canSwipePrev: Boolean,
    canSwipeNext: Boolean,
    pendingPastDates: Set<String>,
    statusMap: Map<String, String>,
    breakdownMap: Map<String, DayRingBreakdown>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val p = progress.coerceIn(0f, 1f)
    val palette = rememberTodayFrequencyPalette(accentColor)
    val isEInk = LocalEInkMode.current
    val isLightMode = !isEInk && AppBg.red > 0.5f

    val locale = remember(language) {
        when (language) {
            "de" -> Locale.GERMAN
            "fr" -> Locale.FRENCH
            "zh" -> Locale.CHINESE
            "ka" -> Locale.forLanguageTag("ka")
            "ru" -> Locale.forLanguageTag("ru")
            else -> Locale.ENGLISH
        }
    }

    val weekdayLabels = remember(language) {
        when (language) {
            "de" -> listOf("MO", "DI", "MI", "DO", "FR", "SA", "SO")
            "fr" -> listOf("LU", "MA", "ME", "JE", "VE", "SA", "DI")
            "ka" -> listOf("ორ", "სა", "ოთ", "ხუ", "პა", "შა", "კვ")
            "zh" -> listOf("一", "二", "三", "四", "五", "六", "日")
            "ru" -> listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС")
            else -> listOf("MO", "TU", "WE", "TH", "FR", "SA", "SU")
        }
    }

    val weekDays = remember(anchorMonday, language) {
        val dbFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US)
        val numFmt = DateTimeFormatter.ofPattern("d", Locale.US)
        val loc = when (language) {
            "de" -> Locale.GERMANY
            "fr" -> Locale.FRANCE
            "zh" -> Locale.SIMPLIFIED_CHINESE
            "ka" -> Locale.forLanguageTag("ka")
            "ru" -> Locale.forLanguageTag("ru")
            else -> Locale.US
        }
        val nameFmt = DateTimeFormatter.ofPattern("E", loc)
        (0..6).map { i ->
            val d = anchorMonday.plusDays(i.toLong())
            Triple(
                d,
                d.format(dbFmt),
                if (language == "ka") d.format(nameFmt).take(3) else d.format(nameFmt).uppercase(loc).replace(".", "").take(2)
            )
        }
    }

    val monthWeeks = remember(displayedMonth) {
        val firstDay = displayedMonth.atDay(1)
        val leadingEmpty = (firstDay.dayOfWeek.value - 1).coerceIn(0, 6)
        val daysInMonth = displayedMonth.lengthOfMonth()
        val totalSlots = ((leadingEmpty + daysInMonth + 6) / 7) * 7
        val cells = List(totalSlots) { index ->
            val dayNumber = index - leadingEmpty + 1
            if (dayNumber in 1..daysInMonth) displayedMonth.atDay(dayNumber) else null
        }
        cells.chunked(7)
    }

    val rowCount = monthWeeks.size.coerceAtLeast(1)
    val activeRow = remember(monthWeeks, anchorMonday) {
        val idx = monthWeeks.indexOfFirst { week ->
            week.any { it != null && !it.isBefore(anchorMonday) && it.isBefore(anchorMonday.plusDays(7)) }
        }
        if (idx >= 0) idx else 0
    }

    val monthTitle = remember(displayedMonth, locale) {
        val monthName = displayedMonth.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
        "$monthName ${displayedMonth.year}"
    }

    val todayDate = remember(todayDateString) {
        try { LocalDate.parse(todayDateString) } catch (_: Exception) { com.example.data.EffectiveDateHelper.today() }
    }
    val currentMonth = remember(todayDate) { YearMonth.from(todayDate) }
    val showHeuteButton = displayedMonth != currentMonth || selectedDate != todayDateString

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val totalWidth = maxWidth
        val weekHeight = WEEK_STRIP_MORPH_HEIGHT_DP.dp
        val monthHeight = computeMonthCalendarTotalHeight(totalWidth, rowCount)
        val currentHeight = lerp(weekHeight, monthHeight, p)

        // Exact Week Geometry (matches TodayWeekHeader)
        val weekPagerInnerW = (totalWidth - 72.dp).coerceAtLeast(140.dp)
        val weekCellW = (weekPagerInnerW - 18.dp) / 7f
        val weekCellH = 69.dp
        val weekCellY = 6.dp
        fun weekCellX(col: Int): Dp = 36.dp + (weekCellW + 3.dp) * col

        // Exact Month Geometry (matches TodayMonthCalendarView)
        val monthGridW = (totalWidth - 24.dp).coerceAtLeast(140.dp)
        val monthCellW = (monthGridW - 18.dp) / 7f
        val monthCellH = monthCellW
        val monthGridTopY = 88.dp
        fun monthCellX(col: Int): Dp = 12.dp + (monthCellW + 3.dp) * col
        fun monthCellY(row: Int): Dp = monthGridTopY + (monthCellH + 4.dp) * row

        val activeRowMonthY = monthCellY(activeRow)

        // Smooth eased curves for secondary chrome so motion feels fluid and intentional
        val chromeInAlpha = ((p - 0.30f) / 0.55f).coerceIn(0f, 1f)
        val weekdaysHeaderAlpha = ((p - 0.38f) / 0.48f).coerceIn(0f, 1f)
        val handleAlpha = ((p - 0.58f) / 0.42f).coerceIn(0f, 1f)
        val cardSurfaceAlpha = ((p - 0.04f) / 0.60f).coerceIn(0f, 1f)
        val weekChevronAlpha = (1f - p / 0.35f).coerceIn(0f, 1f)
        val tileWeekdayAlpha = (1f - p / 0.42f).coerceIn(0f, 1f)

        val shimmerAlpha = ((p - 0.12f) / 0.88f).coerceIn(0f, 1f)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(currentHeight)
        ) {
            // 1. Morphing card surface (transparent in week view -> HeroCard in month view)
            if (cardSurfaceAlpha > 0.01f) {
                Surface(
                    color = palette.cardBg.copy(alpha = cardSurfaceAlpha),
                    shape = FrequencyShapes.HeroCardShape,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    border = BorderStroke(
                        width = if (isEInk) 1.5.dp else 1.dp,
                        color = (if (isEInk) Color(0xFF111115) else palette.border).copy(alpha = cardSurfaceAlpha)
                    ),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (!isEInk && shimmerAlpha > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(FrequencyShapes.HeroCardShape)
                                .drawBehind {
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                accentColor.copy(alpha = (if (isLightMode) 0.04f else 0.075f) * shimmerAlpha),
                                                Color.Transparent
                                            ),
                                            startY = 0f,
                                            endY = 80.dp.toPx()
                                        )
                                    )
                                }
                        )
                    }
                }
            }

            // 2. Week side chevrons sliding softly outward as month unfolds
            if (weekChevronAlpha > 0.01f) {
                Box(
                    modifier = Modifier
                        .offset(x = lerp(0.dp, (-10).dp, p), y = weekCellY)
                        .size(width = 30.dp, height = weekCellH)
                        .graphicsLayer { alpha = weekChevronAlpha },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = null,
                        tint = if (canSwipePrev) palette.mutedMeta else TextSecondary.copy(alpha = 0.25f),
                        modifier = Modifier.size(21.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .offset(x = totalWidth - 30.dp + lerp(0.dp, 10.dp, p), y = weekCellY)
                        .size(width = 30.dp, height = weekCellH)
                        .graphicsLayer { alpha = weekChevronAlpha },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = if (canSwipeNext) palette.mutedMeta else TextSecondary.copy(alpha = 0.25f),
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            // 3. Month header gliding softly down into position
            if (chromeInAlpha > 0.01f) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .offset(y = lerp((-12).dp, 10.dp, chromeInAlpha))
                        .height(48.dp)
                        .graphicsLayer { alpha = chromeInAlpha },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isEInk) palette.cardBg else palette.elevatedBg.copy(alpha = 0.72f),
                        border = BorderStroke(0.9.dp, palette.borderSubtle)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = monthTitle,
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 15.sp,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = palette.mutedMeta,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (showHeuteButton) {
                            Surface(
                                shape = CircleShape,
                                color = palette.elevatedBg,
                                border = BorderStroke(1.dp, palette.accentLuminous.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = tr(language, "Heute", "დღეს", "今天", "Today", "Aujourd'hui"),
                                    fontFamily = FrequencyBodyFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accentLuminous,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = if (displayedMonth < currentMonth) TextPrimary else palette.mutedMeta.copy(alpha = 0.25f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // 4. Month weekday header row fading in smoothly at its exact final Y and height
            if (weekdaysHeaderAlpha > 0.01f) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .offset(y = lerp(60.dp, 66.dp, weekdaysHeaderAlpha))
                        .height(16.dp)
                        .graphicsLayer { alpha = weekdaysHeaderAlpha },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    weekdayLabels.forEach { label ->
                        Text(
                            text = label,
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.mutedMeta,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 5. Non-active month week rows unfolding outward from the active week row
            monthWeeks.forEachIndexed { rowIdx, week ->
                if (rowIdx == activeRow) return@forEachIndexed

                val distanceFromActive = abs(rowIdx - activeRow)
                // Stagger reveal slightly so rows closest to the active week emerge first
                val startThreshold = (0.04f + (distanceFromActive - 1) * 0.08f).coerceAtMost(0.45f)
                val rowProgress = ((p - startThreshold) / (1f - startThreshold)).coerceIn(0f, 1f)
                if (rowProgress <= 0.01f) return@forEachIndexed

                val anchorYNow = lerp(weekCellY, activeRowMonthY, p)
                val targetY = monthCellY(rowIdx)
                val currentRowY = lerp(anchorYNow, targetY, rowProgress)
                val rowScale = lerpFloat(0.84f, 1f, rowProgress)

                week.forEachIndexed { colIdx, date ->
                    if (date == null) return@forEachIndexed
                    val dateStr = date.toString()
                    val isSelected = dateStr == selectedDate
                    val isToday = dateStr == todayDateString
                    val isFuture = dateStr > todayDateString
                    val earliestAllowed = if (minDateStr.isNotBlank()) minDateStr else todayDateString
                    val isDayEnabled = !isFuture && dateStr >= earliestAllowed
                    val x = monthCellX(colIdx)

                    MorphDayCell(
                        dayNumber = date.dayOfMonth.toString(),
                        weekdayLabel = null,
                        weekdayAlpha = 0f,
                        isSelected = isSelected,
                        isToday = isToday,
                        isFuture = isFuture,
                        isEnabled = isDayEnabled,
                        dayStatus = statusMap[dateStr] ?: "INACTIVE",
                        dayBreakdown = breakdownMap[dateStr],
                        hasPastPending = dateStr < todayDateString && dateStr in pendingPastDates,
                        accentColor = accentColor,
                        palette = palette,
                        isEInk = isEInk,
                        isLightMode = isLightMode,
                        morphProgress = 1f,
                        cornerRadius = 12.dp,
                        ringSize = (monthCellW - 6.dp).coerceAtLeast(24.dp),
                        modifier = Modifier
                            .offset(x = x, y = currentRowY)
                            .size(width = monthCellW, height = monthCellH)
                            .graphicsLayer {
                                alpha = rowProgress
                                scaleX = rowScale
                                scaleY = rowScale
                            }
                    )
                }
            }

            // 6. Active week's 7 day tiles individually morphing X, Y, width, height, ring & label!
            weekDays.forEachIndexed { colIdx, (date, dayStr, dayName) ->
                val isSelected = dayStr == selectedDate
                val isToday = dayStr == todayDateString
                val isFuture = dayStr > todayDateString
                val effectiveMinDate = minOf(minDateStr, earliestHabitDateStr, selectedDate)
                val isDayEnabled = dayStr >= effectiveMinDate && dayStr <= todayDateString
                val belongsToDisplayedMonth = YearMonth.from(date) == displayedMonth

                val x = lerp(weekCellX(colIdx), monthCellX(colIdx), p)
                val y = lerp(weekCellY, activeRowMonthY, p)
                val w = lerp(weekCellW, monthCellW, p)
                val h = lerp(weekCellH, monthCellH, p)
                val corner = lerp(14.dp, 12.dp, p)
                val ringSize = lerp(34.dp, (monthCellW - 6.dp).coerceAtLeast(24.dp), p)
                val spilloverAlpha = if (belongsToDisplayedMonth) 1f else (1f - p * 1.6f).coerceIn(0f, 1f)

                if (spilloverAlpha > 0.01f) {
                    MorphDayCell(
                        dayNumber = date.dayOfMonth.toString(),
                        weekdayLabel = dayName,
                        weekdayAlpha = tileWeekdayAlpha,
                        isSelected = isSelected,
                        isToday = isToday,
                        isFuture = isFuture,
                        isEnabled = isDayEnabled,
                        dayStatus = statusMap[dayStr] ?: "INACTIVE",
                        dayBreakdown = breakdownMap[dayStr],
                        hasPastPending = dayStr < todayDateString && dayStr in pendingPastDates,
                        accentColor = accentColor,
                        palette = palette,
                        isEInk = isEInk,
                        isLightMode = isLightMode,
                        morphProgress = p,
                        cornerRadius = corner,
                        ringSize = ringSize,
                        modifier = Modifier
                            .offset(x = x, y = y)
                            .size(width = w, height = h)
                            .graphicsLayer { alpha = spilloverAlpha }
                    )
                }
            }

            // 7. Bottom collapse handle fading in softly near expanded state
            if (handleAlpha > 0.01f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                        .height(48.dp)
                        .graphicsLayer { alpha = handleAlpha },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(38.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(
                                if (isEInk) TextPrimary.copy(alpha = 0.45f)
                                else palette.mutedMeta.copy(alpha = 0.42f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun MorphDayCell(
    dayNumber: String,
    weekdayLabel: String?,
    weekdayAlpha: Float,
    isSelected: Boolean,
    isToday: Boolean,
    isFuture: Boolean,
    isEnabled: Boolean,
    dayStatus: String,
    dayBreakdown: DayRingBreakdown?,
    hasPastPending: Boolean,
    accentColor: Color,
    palette: TodayFrequencyPalette,
    isEInk: Boolean,
    isLightMode: Boolean,
    morphProgress: Float,
    cornerRadius: Dp,
    ringSize: Dp,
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
    val isPerfectDay = showRing &&
        effectiveDoneUnits > 0.001f &&
        effectiveFailedUnits <= 0.001f &&
        effectivePendingUnits <= 0.001f &&
        effectivePausedUnits <= 0.001f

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

    val shape = RoundedCornerShape(cornerRadius)
    val tileBgAlpha = lerpFloat(if (isFuture || !isEnabled) 0.22f else 0.50f, 0f, morphProgress)
    val tileBorderAlpha = lerpFloat(if (isFuture || !isEnabled) 0.28f else 0.65f, 0f, morphProgress)

    val bgColor = when {
        isSelected -> accentColor.copy(alpha = lerpFloat(if (isLightMode) 0.14f else 0.20f, if (isLightMode) 0.15f else 0.22f, morphProgress))
        isToday && morphProgress > 0.5f -> palette.elevatedBg.copy(alpha = ((morphProgress - 0.5f) * 2f).coerceIn(0f, 1f))
        else -> palette.cardBg.copy(alpha = tileBgAlpha)
    }
    val borderColor = when {
        isSelected -> if (isLightMode || isEInk) accentColor else palette.accentLuminous
        isToday && morphProgress > 0.5f -> palette.accentLuminous.copy(alpha = 0.45f * ((morphProgress - 0.5f) * 2f).coerceIn(0f, 1f))
        else -> palette.borderSubtle.copy(alpha = tileBorderAlpha)
    }
    val borderWidth = if (isSelected) {
        lerp(if (isEInk) 1.8.dp else 1.5.dp, if (isEInk) 1.8.dp else 1.4.dp, morphProgress)
    } else if (isToday && morphProgress > 0.5f) {
        1.dp
    } else {
        0.65.dp
    }

    val dateColor = when {
        !isEnabled -> TextSecondary.copy(alpha = 0.28f)
        isSelected -> lerp(TextPrimary, palette.accentLuminous, morphProgress)
        isToday -> palette.accentLuminous
        isFuture -> TextSecondary.copy(alpha = 0.36f)
        else -> TextPrimary
    }

    val weekdayColor = when {
        !isEnabled -> TextSecondary.copy(alpha = 0.28f)
        isSelected || isToday -> palette.accentLuminous
        isFuture -> TextSecondary.copy(alpha = 0.35f)
        else -> palette.mutedMeta
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor, shape)
            .then(
                if (borderColor.alpha > 0.01f) Modifier.border(borderWidth, borderColor, shape) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        // Weekday label floats from its week-tile top position upward and fades out cleanly
        if (weekdayLabel != null && weekdayAlpha > 0.01f) {
            Text(
                text = weekdayLabel.uppercase(),
                fontFamily = FrequencyBodyFontFamily,
                color = weekdayColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                letterSpacing = 0.6.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
                    .graphicsLayer {
                        alpha = weekdayAlpha
                        translationY = -morphProgress * 12.dp.toPx()
                    }
            )
        }

        // Day ring + number glides from bottom-center of week tile (offset +9.5dp) to dead-center of square month cell (0dp)
        val ringOffsetY = lerp(9.5.dp, 0.dp, morphProgress)
        Box(
            modifier = Modifier
                .offset(y = ringOffsetY)
                .size(ringSize),
            contentAlignment = Alignment.Center
        ) {
            if (showRing) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = lerpFloat(if (isPerfectDay) 2.2f else 2.0f, 1.8f, morphProgress).dp.toPx()
                    val inset = strokeWidth / 2f
                    val radius = (size.minDimension - strokeWidth) / 2f
                    val arcSize = Size(width = size.width - strokeWidth, height = size.height - strokeWidth)
                    val topLeft = Offset(inset, inset)

                    if (isPerfectDay && !isEInk) {
                        drawCircle(
                            color = successColor.copy(alpha = (if (isLightMode) 0.12f else 0.16f) * (1f - morphProgress * 0.7f)),
                            radius = radius - strokeWidth * 0.4f
                        )
                    }

                    data class Seg(val ratio: Float, val color: Color, val dashed: Boolean)
                    val segments = buildList {
                        if (doneRatio > 0.008f) add(Seg(doneRatio, successColor, dashed = false))
                        if (failedRatio > 0.008f) add(Seg(failedRatio, failedColor, dashed = false))
                        if (pausedRatio > 0.008f) add(Seg(pausedRatio, pausedColor, dashed = false))
                        if (pendingRatio > 0.008f) add(Seg(pendingRatio, pendingColor, dashed = true))
                    }

                    if (segments.size == 1) {
                        val seg = segments.first()
                        val stroke = if (seg.dashed) {
                            Stroke(width = strokeWidth, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 2.5.dp.toPx()), 0f))
                        } else {
                            Stroke(width = strokeWidth)
                        }
                        drawCircle(color = seg.color, radius = radius, style = stroke)
                    } else if (segments.size > 1) {
                        val gapAngle = 8f
                        val usableSweep = (360f - gapAngle * segments.size).coerceAtLeast(180f)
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

            Text(
                text = dayNumber,
                fontFamily = FrequencyDisplayFontFamily,
                color = dateColor,
                fontWeight = if (isSelected || isToday) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontSize = lerpFloat(13.5f, 13f, morphProgress).sp
            )
        }
    }
}

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float {
    return start + (stop - start) * fraction
}
