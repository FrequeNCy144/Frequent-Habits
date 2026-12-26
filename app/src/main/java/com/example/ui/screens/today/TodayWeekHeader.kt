package com.example.ui.screens.today

import androidx.compose.animation.core.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.CalendarDayItem
import com.example.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun TodayWeekHeader(
    pagerState: PagerState,
    minMonday: LocalDate,
    selectedDate: String,
    todayDateString: String,
    minDateStr: String,
    earliestHabitDateStr: String,
    language: String,
    canSwipePrev: Boolean,
    canSwipeNext: Boolean,
    coroutineScope: CoroutineScope,
    onSelectDay: (String) -> Unit,
    pendingPastDates: Set<String> = emptySet(),
    statusMap: Map<String, String> = emptyMap(),
    breakdownMap: Map<String, com.example.data.DayRingBreakdown> = emptyMap(),
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberTodayFrequencyPalette(accentColor)
    val isEInk = LocalEInkMode.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val prevInteractionSource = remember { MutableInteractionSource() }
        val prevIsPressed by prevInteractionSource.collectIsPressedAsState()
        val prevOffsetX by animateDpAsState(
            targetValue = if (prevIsPressed) (-5).dp else 0.dp,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
            label = "prev_week_offset"
        )
        IconButton(
            onClick = {
                if (canSwipePrev && pagerState.currentPage - 1 >= 0) {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                    }
                }
            },
            enabled = canSwipePrev,
            interactionSource = prevInteractionSource,
            modifier = Modifier
                .size(30.dp)
                .testTag("prev_week_button")
        ) {
            Icon(
                imageVector = Icons.Default.ChevronLeft,
                contentDescription = "Previous Week",
                tint = when {
                    !canSwipePrev -> TextSecondary.copy(alpha = 0.25f)
                    prevIsPressed -> palette.accentLuminous
                    else -> palette.mutedMeta
                },
                modifier = Modifier
                    .offset(x = prevOffsetX)
                    .size(21.dp)
            )
        }

        // Borderless week strip with soft side fade directly into the ambient Frequency backdrop
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 6.dp),
            modifier = Modifier
                .weight(1f)
                .then(
                    if (isEInk) {
                        Modifier
                    } else {
                        Modifier
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .drawWithContent {
                                drawContent()
                                if (size.width > 16f) {
                                    val fadeFraction = (12.dp.toPx() / size.width).coerceIn(0.02f, 0.14f)
                                    drawRect(
                                        brush = Brush.horizontalGradient(
                                            colorStops = arrayOf(
                                                0f to Color.Transparent,
                                                fadeFraction to Color.Black,
                                                (1f - fadeFraction) to Color.Black,
                                                1f to Color.Transparent
                                            )
                                        ),
                                        blendMode = BlendMode.DstIn
                                    )
                                }
                            }
                    }
                ),
            key = { page -> page }
        ) { page ->
            val pageMonday = remember(page, minMonday) { minMonday.plusWeeks(page.toLong()) }
            val pageDays = remember(pageMonday, language) {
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
                    val d = pageMonday.plusDays(i.toLong())
                    Triple(
                        d.format(dbFmt),
                        d.format(numFmt),
                        if (language == "ka") d.format(nameFmt).take(3) else d.format(nameFmt).uppercase(loc).replace(".", "").take(2)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                pageDays.forEach { (dayStr, dayNum, dayName) ->
                    val isSelected = dayStr == selectedDate
                    val effectiveMinDate = minOf(minDateStr, earliestHabitDateStr, selectedDate)
                    val isDayEnabled = dayStr >= effectiveMinDate && dayStr <= todayDateString
                    key(dayStr) {
                        CalendarDayItem(
                            dayStr = dayStr,
                            dayNum = dayNum,
                            dayName = dayName,
                            isSelected = isSelected,
                            onSelect = onSelectDay,
                            isToday = dayStr == todayDateString,
                            isFuture = dayStr > todayDateString,
                            modifier = Modifier.weight(1f),
                            isEnabled = isDayEnabled,
                            dayStatus = statusMap[dayStr] ?: "INACTIVE",
                            dayBreakdown = breakdownMap[dayStr],
                            hasPastPending = dayStr < todayDateString && dayStr in pendingPastDates,
                            accentColor = accentColor
                        )
                    }
                }
            }
        }

        val nextInteractionSource = remember { MutableInteractionSource() }
        val nextIsPressed by nextInteractionSource.collectIsPressedAsState()
        val nextOffsetX by animateDpAsState(
            targetValue = if (nextIsPressed) 5.dp else 0.dp,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
            label = "next_week_offset"
        )
        IconButton(
            onClick = {
                if (canSwipeNext && pagerState.currentPage + 1 < pagerState.pageCount) {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    }
                }
            },
            enabled = canSwipeNext,
            interactionSource = nextInteractionSource,
            modifier = Modifier
                .size(30.dp)
                .testTag("next_week_button")
        ) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Next Week",
                tint = when {
                    !canSwipeNext -> TextSecondary.copy(alpha = 0.25f)
                    nextIsPressed -> palette.accentLuminous
                    else -> palette.mutedMeta
                },
                modifier = Modifier
                    .offset(x = nextOffsetX)
                    .size(21.dp)
            )
        }
    }
}
