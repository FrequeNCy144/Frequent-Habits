package com.example.ui.screens.today

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.data.DayRingBreakdown
import com.example.data.EffectiveDateHelper
import com.example.ui.theme.LocalEInkMode
import com.example.ui.theme.PrimaryViolet
import java.time.LocalDate
import java.time.YearMonth
import java.util.Calendar
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun TodayCalendarStripSection(
    todayDateString: String,
    minWeekStartMillis: Long,
    weekStartCalendar: Calendar,
    selectedDate: String,
    minDateStr: String,
    earliestHabitDateStr: String,
    language: String,
    onSelectDay: (String) -> Unit,
    onSelectDateAndSyncWeek: (String) -> Unit,
    pendingPastDates: Set<String> = emptySet(),
    statusMap: Map<String, String> = emptyMap(),
    breakdownMap: Map<String, DayRingBreakdown> = emptyMap(),
    accentColor: Color = PrimaryViolet,
    isMonthExpanded: Boolean = false,
    onMonthExpandedChange: (Boolean) -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val isEInk = LocalEInkMode.current
    val density = LocalDensity.current

    val todayDate = remember(todayDateString) {
        try { LocalDate.parse(todayDateString) } catch (e: Exception) { EffectiveDateHelper.today() }
    }
    val todayMonday = remember(todayDate) {
        todayDate.with(java.time.DayOfWeek.MONDAY)
    }

    val currentWeekMonday = remember(weekStartCalendar) {
        java.time.Instant.ofEpochMilli(weekStartCalendar.timeInMillis)
            .atZone(java.time.ZoneId.systemDefault())
            .toLocalDate()
            .with(java.time.DayOfWeek.MONDAY)
    }

    val minMonday = remember(minWeekStartMillis, todayMonday, currentWeekMonday) {
        val baseMin = if (minWeekStartMillis > 0) {
            java.time.Instant.ofEpochMilli(minWeekStartMillis)
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate()
                .with(java.time.DayOfWeek.MONDAY)
                .coerceAtMost(todayMonday)
        } else {
            todayMonday.minusYears(1).with(java.time.DayOfWeek.MONDAY)
        }
        if (currentWeekMonday < baseMin) currentWeekMonday else baseMin
    }

    val totalWeeks = remember(minMonday, todayMonday) {
        (java.time.temporal.ChronoUnit.WEEKS.between(minMonday, todayMonday).toInt() + 1).coerceAtLeast(1)
    }
    val maxPageIndex = totalWeeks - 1

    val currentWeekPageIndex = remember(minMonday, currentWeekMonday, maxPageIndex) {
        java.time.temporal.ChronoUnit.WEEKS.between(minMonday, currentWeekMonday).toInt().coerceIn(0, maxPageIndex)
    }

    val pagerState = key(minMonday, totalWeeks) {
        rememberPagerState(
            initialPage = currentWeekPageIndex,
            pageCount = { totalWeeks }
        )
    }

    var isUserSwiping by remember { mutableStateOf(false) }

    LaunchedEffect(pagerState.isScrollInProgress) {
        if (pagerState.isScrollInProgress) {
            isUserSwiping = true
        }
    }

    // Sync from viewModel to pagerState when currentWeekStart changes outside (e.g. date picker / Heute)
    LaunchedEffect(currentWeekMonday, totalWeeks) {
        val targetPage = java.time.temporal.ChronoUnit.WEEKS.between(minMonday, currentWeekMonday).toInt().coerceIn(0, maxPageIndex)
        if (pagerState.currentPage != targetPage && !pagerState.isScrollInProgress && !isUserSwiping) {
            pagerState.animateScrollToPage(targetPage)
        }
    }

    // Sync from pagerState to viewModel when settled page changes via swipe
    LaunchedEffect(pagerState.settledPage, pagerState.isScrollInProgress) {
        if (!pagerState.isScrollInProgress && isUserSwiping) {
            val pageMonday = minMonday.plusWeeks(pagerState.settledPage.toLong())
            if (pageMonday != currentWeekMonday) {
                val selLocalDate = try { LocalDate.parse(selectedDate) } catch (e: Exception) { todayDate }
                val dayOffset = (selLocalDate.dayOfWeek.value - 1).coerceIn(0, 6)
                var targetDate = pageMonday.plusDays(dayOffset.toLong())
                if (targetDate > todayDate) targetDate = todayDate
                val minLocalDate = try { LocalDate.parse(minDateStr) } catch (e: Exception) { todayDate }
                if (targetDate < minLocalDate) targetDate = minLocalDate

                onSelectDateAndSyncWeek(targetDate.toString())
            }
            isUserSwiping = false
        }
    }

    val canSwipePrev = pagerState.currentPage > 0
    val canSwipeNext = pagerState.currentPage < maxPageIndex

    // Continuous interactive morph progress: 0f = Week Timeline, 1f = Month Calendar
    val expandProgress = remember { Animatable(if (isMonthExpanded) 1f else 0f) }
    var isDraggingMorph by remember { mutableStateOf(false) }
    var lastReportedExpanded by remember { mutableStateOf(isMonthExpanded) }

    val morphTravelPx = with(density) { 210.dp.toPx() }.coerceAtLeast(1f)
    val latestIsExpanded by rememberUpdatedState(isMonthExpanded)
    val latestOnExpandedChange by rememberUpdatedState(onMonthExpandedChange)

    val settleSpring = remember {
        spring<Float>(
            dampingRatio = 0.88f,
            stiffness = Spring.StiffnessMediumLow
        )
    }

    // Sync external state toggles (BackHandler, day selection, Heute button, handle click)
    LaunchedEffect(isMonthExpanded, isEInk) {
        if (isDraggingMorph) return@LaunchedEffect
        val target = if (isMonthExpanded) 1f else 0f
        if (isEInk) {
            expandProgress.snapTo(target)
        } else if (abs(expandProgress.value - target) > 0.001f) {
            expandProgress.animateTo(target, animationSpec = settleSpring)
        }
        lastReportedExpanded = isMonthExpanded
    }

    val anchorMonday = remember(pagerState.currentPage, minMonday) {
        minMonday.plusWeeks(pagerState.currentPage.toLong())
    }
    val currentMonth = remember(todayDate) { YearMonth.from(todayDate) }
    val morphMonth = remember(selectedDate, currentMonth) {
        val parsed = try { YearMonth.parse(selectedDate.take(7)) } catch (_: Exception) { currentMonth }
        if (parsed > currentMonth) currentMonth else parsed
    }
    // Track actual month shown inside TodayMonthCalendarView so closing from another month morphs smoothly too
    var activeDisplayedMonth by remember(selectedDate, currentMonth) { mutableStateOf(morphMonth) }
    val effectiveMorphMonth = if (expandProgress.value >= 0.999f || lastReportedExpanded) {
        activeDisplayedMonth
    } else {
        morphMonth
    }
    val effectiveMorphAnchorMonday = remember(anchorMonday, effectiveMorphMonth, selectedDate) {
        // When collapsing from a browsed month that doesn't contain anchorMonday, anchor to the selected day's week or first week
        val weekContainsMonth = (0..6).any { YearMonth.from(anchorMonday.plusDays(it.toLong())) == effectiveMorphMonth }
        if (weekContainsMonth) {
            anchorMonday
        } else {
            val selDate = try { LocalDate.parse(selectedDate) } catch (_: Exception) { effectiveMorphMonth.atDay(1) }
            if (YearMonth.from(selDate) == effectiveMorphMonth) {
                selDate.with(java.time.DayOfWeek.MONDAY)
            } else {
                effectiveMorphMonth.atDay(1).with(java.time.DayOfWeek.MONDAY)
            }
        }
    }

    val progress = expandProgress.value

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isEInk) {
                    Modifier
                } else {
                    Modifier.pointerInput(morphTravelPx) {
                        val slop = viewConfiguration.touchSlop
                        awaitEachGesture {
                            val down = awaitFirstDown(
                                requireUnconsumed = false,
                                pass = PointerEventPass.Initial
                            )
                            var totalDx = 0f
                            var totalDy = 0f
                            var lockedVertical = false
                            var lockedHorizontal = false
                            var dragStartProgress = expandProgress.value
                            val velocityTracker = VelocityTracker()
                            velocityTracker.addPosition(down.uptimeMillis, down.position)

                            while (true) {
                                val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) break

                                val delta = change.positionChange()
                                totalDx += delta.x
                                totalDy += delta.y
                                velocityTracker.addPosition(change.uptimeMillis, change.position)

                                if (!lockedVertical && !lockedHorizontal) {
                                    if (abs(totalDy) > slop && abs(totalDy) > abs(totalDx) * 1.15f) {
                                        val isMidMorph = expandProgress.value > 0.01f && expandProgress.value < 0.99f
                                        val validDirection =
                                            isMidMorph ||
                                                (expandProgress.value <= 0.01f && totalDy > 0f) ||
                                                (expandProgress.value >= 0.99f && totalDy < 0f)
                                        if (validDirection) {
                                            lockedVertical = true
                                            isDraggingMorph = true
                                            dragStartProgress = expandProgress.value
                                        } else {
                                            lockedHorizontal = true
                                        }
                                    } else if (abs(totalDx) > slop && abs(totalDx) > abs(totalDy) * 1.15f) {
                                        lockedHorizontal = true
                                    }
                                }

                                if (lockedVertical) {
                                    change.consume()
                                    val nextProgress = (dragStartProgress + totalDy / morphTravelPx).coerceIn(0f, 1f)
                                    coroutineScope.launch {
                                        expandProgress.snapTo(nextProgress)
                                    }
                                }
                            }

                            if (lockedVertical) {
                                val velocityY = velocityTracker.calculateVelocity().y
                                val cur = expandProgress.value
                                val settleExpanded = when {
                                    velocityY > 420f -> true
                                    velocityY < -420f -> false
                                    else -> cur >= 0.45f
                                }
                                val target = if (settleExpanded) 1f else 0f
                                coroutineScope.launch {
                                    expandProgress.animateTo(
                                        targetValue = target,
                                        initialVelocity = velocityY / morphTravelPx,
                                        animationSpec = settleSpring
                                    )
                                    isDraggingMorph = false
                                    lastReportedExpanded = settleExpanded
                                    if (latestIsExpanded != settleExpanded) {
                                        latestOnExpandedChange(settleExpanded)
                                    }
                                }
                            }
                        }
                    }
                }
            )
    ) {
        when {
            progress <= 0.002f -> {
                TodayWeekHeader(
                    pagerState = pagerState,
                    minMonday = minMonday,
                    selectedDate = selectedDate,
                    todayDateString = todayDateString,
                    minDateStr = minDateStr,
                    earliestHabitDateStr = earliestHabitDateStr,
                    language = language,
                    canSwipePrev = canSwipePrev,
                    canSwipeNext = canSwipeNext,
                    coroutineScope = coroutineScope,
                    onSelectDay = onSelectDay,
                    pendingPastDates = pendingPastDates,
                    statusMap = statusMap,
                    breakdownMap = breakdownMap,
                    accentColor = accentColor
                )
            }
            progress >= 0.998f -> {
                TodayMonthCalendarView(
                    selectedDate = selectedDate,
                    todayDateString = todayDateString,
                    language = language,
                    onSelectDate = onSelectDateAndSyncWeek,
                    onClose = { onMonthExpandedChange(false) },
                    minDateStr = minDateStr,
                    pendingPastDates = pendingPastDates,
                    statusMap = statusMap,
                    breakdownMap = breakdownMap,
                    accentColor = accentColor,
                    onDisplayedMonthChanged = { activeDisplayedMonth = it }
                )
            }
            else -> {
                TodayCalendarMorphLayer(
                    progress = progress,
                    anchorMonday = effectiveMorphAnchorMonday,
                    displayedMonth = effectiveMorphMonth,
                    selectedDate = selectedDate,
                    todayDateString = todayDateString,
                    minDateStr = minDateStr,
                    earliestHabitDateStr = earliestHabitDateStr,
                    language = language,
                    canSwipePrev = canSwipePrev,
                    canSwipeNext = canSwipeNext,
                    pendingPastDates = pendingPastDates,
                    statusMap = statusMap,
                    breakdownMap = breakdownMap,
                    accentColor = accentColor
                )
            }
        }
    }
}
