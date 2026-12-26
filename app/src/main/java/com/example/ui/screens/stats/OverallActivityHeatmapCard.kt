package com.example.ui.screens.stats

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.ui.unit.sp
import com.example.data.CalendarGridCellData
import com.example.data.DailyNote
import com.example.data.EffectiveDateHelper
import com.example.data.OverallCalendarData
import com.example.tr
import com.example.ui.HabitsViewModel
import com.example.ui.components.InfoIconButton
import com.example.ui.selectDateAndSyncWeek
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale

internal fun resolveHeatmapEarliestAllowedDate(
    firstHabitDate: LocalDate?,
    todayDate: LocalDate,
    minFloorDate: LocalDate = LocalDate.of(2000, 1, 1)
): LocalDate {
    val candidate = firstHabitDate ?: todayDate
    return maxOf(candidate, minFloorDate).coerceAtMost(todayDate)
}

@Composable
fun OverallActivityHeatmapCard(
    language: String,
    viewModel: HabitsViewModel,
    overallCalendarData: OverallCalendarData = OverallCalendarData(),
    todayDateString: String = EffectiveDateHelper.todayString(),
    firstHabitDateStr: String? = null,
    allDailyNotes: List<DailyNote> = emptyList(),
    pendingPastDates: Set<String> = emptySet(),
    accentColor: Color = PrimaryViolet,
    onNavigateToToday: () -> Unit = {},
    onExplanationClick: (String, String) -> Unit = { _, _ -> },
    @Suppress("UNUSED_PARAMETER") heatmapYearGridData: List<List<CalendarGridCellData>> = emptyList(),
    @Suppress("UNUSED_PARAMETER") heatmapYearMonthLabels: List<Pair<Int, String>> = emptyList(),
    @Suppress("UNUSED_PARAMETER") activeCell: CalendarGridCellData? = null,
    @Suppress("UNUSED_PARAMETER") formattedDate: String = ""
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val isLightMode = !isEInk && AppBg.red > 0.5f
    val effectiveAccent = accentColor
    val coroutineScope = rememberCoroutineScope()

    val todayDate = remember(todayDateString) {
        try { LocalDate.parse(todayDateString) } catch (_: Exception) { EffectiveDateHelper.today() }
    }
    val todayMonday = remember(todayDate) { todayDate.with(DayOfWeek.MONDAY) }

    val minFloorDate = remember { LocalDate.of(2000, 1, 1) }
    val firstHabitDate = remember(firstHabitDateStr) {
        firstHabitDateStr?.takeIf { it.isNotBlank() }?.let {
            runCatching { LocalDate.parse(it) }.getOrNull()
        }
    }
    val earliestAllowedDate = remember(firstHabitDate, todayDate, minFloorDate) {
        resolveHeatmapEarliestAllowedDate(
            firstHabitDate = firstHabitDate,
            todayDate = todayDate,
            minFloorDate = minFloorDate
        )
    }

    // Ensure at least ~24 weeks of multi-month history while spanning all the way back to the oldest habit
    val startMonday = remember(firstHabitDate, todayDate, minFloorDate) {
        val sixMonthsBaseline = todayDate.minusWeeks(23)
        val baseline = if (firstHabitDate != null && firstHabitDate < sixMonthsBaseline) {
            firstHabitDate
        } else {
            sixMonthsBaseline
        }
        baseline.coerceAtLeast(minFloorDate).with(DayOfWeek.MONDAY)
    }

    val totalWeeks = remember(startMonday, todayMonday) {
        (ChronoUnit.WEEKS.between(startMonday, todayMonday).toInt() + 1).coerceAtLeast(1)
    }
    val latestWeekIndex = (totalWeeks - 1).coerceAtLeast(0)

    var selectedDayStr by remember(todayDateString) {
        mutableStateOf(todayDateString)
    }
    LaunchedEffect(earliestAllowedDate, todayDate, todayDateString) {
        val currentSelected = runCatching { LocalDate.parse(selectedDayStr) }.getOrNull()
        if (currentSelected == null || currentSelected < earliestAllowedDate || currentSelected > todayDate) {
            selectedDayStr = todayDateString
        }
    }

    val lazyRowState = rememberLazyListState(
        initialFirstVisibleItemIndex = latestWeekIndex
    )
    var didAlignInitialScroll by remember { mutableStateOf(false) }
    LaunchedEffect(totalWeeks) {
        if (!didAlignInitialScroll || !lazyRowState.isScrollInProgress) {
            lazyRowState.scrollToItem(latestWeekIndex)
            didAlignInitialScroll = true
        }
    }

    val isLatestWeekVisible by remember(lazyRowState, latestWeekIndex) {
        derivedStateOf {
            val visibleIndices = lazyRowState.layoutInfo.visibleItemsInfo.map { it.index }
            visibleIndices.isEmpty() || latestWeekIndex in visibleIndices
        }
    }
    val isTodaySelected = selectedDayStr == todayDateString
    val showHeuteButton = !isTodaySelected || !isLatestWeekVisible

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

    val dailyNoteDates = remember(allDailyNotes) {
        allDailyNotes.filter { it.content.isNotBlank() }.map { it.date }.toSet()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("overall_calendar_history_card")
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // 1. Header row (fixed height, zero layout shift when Heute pill appears)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(effectiveAccent.copy(alpha = if (isEInk) 0.12f else 0.16f), CircleShape)
                            .border(
                                1.dp,
                                effectiveAccent.copy(alpha = if (isEInk) 0.60f else 0.30f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Calendar History",
                            tint = effectiveAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = tr(language, "KALENDER-HISTORIE", "კალენდრის ისტორია", "日历历史", "CALENDAR HISTORY", "HISTORIQUE DU CALENDRIER"),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 11.sp,
                        letterSpacing = 0.85.sp,
                        color = palette.mutedMeta,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    InfoIconButton(
                        title = tr(language, "Kalender-Historie", "კალენდრის ისტორია", "日历历史", "Calendar History", "Historique du calendrier"),
                        explanation = tr(
                            language,
                            "Scrollbare 7-Tage-Heatmap über mehrere Monate mit mehrfarbigen Status-Ringen (Erreicht, Verfehlt, Ruhetag, Offen). Tippe auf einen Kreis, um Datum, Quote & Notiz unten zu sehen.",
                            "მრავალთვიანი სქროლვადი 7-დღიანი რუკა სტატუსის რგოლებით (შესრულებული, ვერ მოხერხდა, დასვენება, ღია). შეეხეთ რგოლს დეტალების სანახავად.",
                            "可横向滑动的多月7行状态圆环热力图（完成、未达成、休息日、待补录）。点击任意圆环即可在下方查看日期详情与便签。",
                            "Horizontally scrollable multi-month 7-row heatmap with status rings (Done, Missed, Rest, Open). Tap any ring to view the date, completion rate, and notes below.",
                            "Heatmap multi-mois à 7 lignes avec anneaux de statut (Terminé, Échoué, Repos, Ouvert). Touchez un anneau pour voir la date et les détails ci-dessous."
                        ),
                        onClick = { t, e -> onExplanationClick(t, e) }
                    )
                }

                AnimatedVisibility(
                    visible = showHeuteButton,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.elevatedBg,
                        border = BorderStroke(1.dp, palette.accentLuminous.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable {
                                selectedDayStr = todayDateString
                                coroutineScope.launch {
                                    lazyRowState.animateScrollToItem(latestWeekIndex)
                                }
                            }
                            .testTag("stats_month_jump_today")
                    ) {
                        Text(
                            text = tr(language, "Heute", "დღეს", "今天", "Today", "Aujourd'hui"),
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accentLuminous,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // 2. 7-Row Scrollable Multi-Month Status-Ring Matrix
            OverallHeatmapMatrix(
                lazyRowState = lazyRowState,
                startMonday = startMonday,
                totalWeeks = totalWeeks,
                todayDate = todayDate,
                todayDateString = todayDateString,
                earliestAllowedDate = earliestAllowedDate,
                selectedDayStr = selectedDayStr,
                overallCalendarData = overallCalendarData,
                pendingPastDates = pendingPastDates,
                dailyNoteDates = dailyNoteDates,
                weekdayLabels = weekdayLabels,
                locale = locale,
                language = language,
                accentColor = accentColor,
                palette = palette,
                isEInk = isEInk,
                isLightMode = isLightMode,
                onSelectDate = { clickedDateStr ->
                    val clickedDate = runCatching { LocalDate.parse(clickedDateStr) }.getOrNull()
                    if (clickedDate != null && clickedDate >= earliestAllowedDate && clickedDate <= todayDate) {
                        selectedDayStr = clickedDateStr
                    }
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Horizontal Legend
            HeatmapLegendRow(
                language = language,
                palette = palette,
                isEInk = isEInk,
                isLightMode = isLightMode
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Selected Day Details Section
            HeatmapSelectedDayDetailsCard(
                selectedDayStr = selectedDayStr,
                todayDateString = todayDateString,
                todayDate = todayDate,
                dayProgress = overallCalendarData.progressMap[selectedDayStr],
                dayStatus = overallCalendarData.statusMap[selectedDayStr] ?: "INACTIVE",
                dayBreakdown = overallCalendarData.breakdownMap[selectedDayStr],
                hasPastPending = selectedDayStr < todayDateString && selectedDayStr in pendingPastDates,
                allDailyNotes = allDailyNotes,
                language = language,
                locale = locale,
                accentColor = accentColor,
                effectiveAccent = effectiveAccent,
                palette = palette,
                isEInk = isEInk,
                isLightMode = isLightMode,
                onJumpToDay = {
                    viewModel.selectDateAndSyncWeek(selectedDayStr)
                    onNavigateToToday()
                }
            )
        }
    }
}
