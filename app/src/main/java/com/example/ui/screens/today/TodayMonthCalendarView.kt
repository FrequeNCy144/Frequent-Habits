package com.example.ui.screens.today

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DayRingBreakdown
import com.example.data.EffectiveDateHelper
import com.example.tr
import com.example.ui.theme.*
import com.frequent.habits.R
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun TodayMonthCalendarView(
    selectedDate: String,
    todayDateString: String,
    language: String,
    onSelectDate: (String) -> Unit,
    onClose: () -> Unit,
    minDateStr: String = "",
    pendingPastDates: Set<String> = emptySet(),
    statusMap: Map<String, String> = emptyMap(),
    breakdownMap: Map<String, DayRingBreakdown> = emptyMap(),
    accentColor: Color = PrimaryViolet,
    modifier: Modifier = Modifier,
    onDisplayedMonthChanged: ((YearMonth) -> Unit)? = null
) {
    val isEInk = LocalEInkMode.current
    val isLightMode = !isEInk && AppBg.red > 0.5f
    val palette = rememberTodayFrequencyPalette(accentColor)

    val todayDate = remember(todayDateString) {
        try { LocalDate.parse(todayDateString) } catch (e: Exception) { EffectiveDateHelper.today() }
    }
    val currentMonth = remember(todayDate) { YearMonth.from(todayDate) }

    var displayedMonth by remember(selectedDate) {
        val initialYm = try {
            YearMonth.parse(selectedDate.take(7))
        } catch (e: Exception) {
            currentMonth
        }
        mutableStateOf(if (initialYm > currentMonth) currentMonth else initialYm)
    }

    var isPickerMode by remember { mutableStateOf(false) }
    var pickerYear by remember(displayedMonth) { mutableStateOf(displayedMonth.year) }

    LaunchedEffect(displayedMonth) {
        onDisplayedMonthChanged?.invoke(displayedMonth)
    }

    val minAllowedDate = remember(minDateStr, todayDate) {
        val parsed = try {
            if (minDateStr.isNotBlank()) LocalDate.parse(minDateStr) else todayDate
        } catch (_: Exception) {
            todayDate
        }
        if (parsed.isAfter(todayDate)) todayDate else parsed
    }
    val minAllowedYm = remember(minAllowedDate) { YearMonth.from(minAllowedDate) }
    val minLimitYear = minAllowedYm.year
    val canGoPrev = displayedMonth > minAllowedYm
    val canGoNext = displayedMonth < currentMonth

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

    val monthTitle = remember(displayedMonth, locale) {
        val monthName = displayedMonth.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
        "$monthName ${displayedMonth.year}"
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

    val gridCells = remember(displayedMonth) {
        val firstDay = displayedMonth.atDay(1)
        val leadingEmpty = (firstDay.dayOfWeek.value - 1).coerceIn(0, 6)
        val daysInMonth = displayedMonth.lengthOfMonth()
        val totalSlots = ((leadingEmpty + daysInMonth + 6) / 7) * 7
        List(totalSlots) { index ->
            val dayNumber = index - leadingEmpty + 1
            if (dayNumber in 1..daysInMonth) displayedMonth.atDay(dayNumber) else null
        }
    }

    val isShowingCurrentMonth = displayedMonth == currentMonth
    val isTodaySelected = selectedDate == todayDateString
    val showHeuteButton = !isShowingCurrentMonth || !isTodaySelected

    val swipeMonthThresholdPx = with(LocalDensity.current) { 48.dp.toPx() }
    val cardShape = FrequencyShapes.HeroCardShape

    Surface(
        color = palette.cardBg,
        shape = cardShape,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(
            width = if (isEInk) 1.5.dp else 1.dp,
            color = if (isEInk) Color(0xFF111115) else palette.border
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("today_month_calendar_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isEInk) {
                        Modifier
                    } else {
                        Modifier.drawBehind {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        accentColor.copy(alpha = if (isLightMode) 0.04f else 0.075f),
                                        Color.Transparent
                                    ),
                                    startY = 0f,
                                    endY = 80.dp.toPx()
                                )
                            )
                        }
                    }
                )
                .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header: Prev Month, Clickable Month Title (opens Year/Month picker), Heute Button, Next Month
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Prev Month
                IconButton(
                    onClick = {
                        if (isPickerMode) {
                            pickerYear = (pickerYear - 1).coerceAtLeast(minLimitYear)
                        } else if (canGoPrev) {
                            displayedMonth = displayedMonth.minusMonths(1)
                        }
                    },
                    enabled = if (isPickerMode) pickerYear > minLimitYear else canGoPrev,
                    modifier = Modifier.testTag("btn_month_prev")
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = tr(language, "Vorheriger Monat", "წინა თვე", "上个月", "Previous Month", "Mois précédent"),
                        tint = if ((isPickerMode && pickerYear > minLimitYear) || (!isPickerMode && canGoPrev)) TextPrimary else palette.mutedMeta.copy(alpha = 0.25f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Center Title (Clickable to switch between Calendar Grid & Year/Month Picker)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        isPickerMode -> palette.accentLuminous.copy(alpha = if (isEInk) 0.12f else 0.16f)
                        isEInk -> palette.cardBg
                        else -> palette.elevatedBg.copy(alpha = 0.72f)
                    },
                    border = BorderStroke(
                        width = if (isPickerMode && isEInk) 1.4.dp else 0.9.dp,
                        color = if (isPickerMode) {
                            palette.accentLuminous.copy(alpha = if (isEInk) 0.85f else 0.55f)
                        } else {
                            palette.borderSubtle
                        }
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            pickerYear = displayedMonth.year
                            isPickerMode = !isPickerMode
                        }
                        .testTag("btn_toggle_month_picker")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isPickerMode) "$pickerYear" else monthTitle,
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 15.sp,
                            color = if (isPickerMode) palette.accentLuminous else TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = if (isPickerMode) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = tr(language, "Monat/Jahr wählen", "თვე/წელი", "选择年月", "Pick month & year", "Choisir mois/année"),
                            tint = if (isPickerMode) palette.accentLuminous else palette.mutedMeta,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Right Actions: Optional "Heute" Chip + Next Month + Close/Collapse Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (showHeuteButton) {
                        Surface(
                            shape = CircleShape,
                            color = palette.elevatedBg,
                            border = BorderStroke(1.dp, palette.accentLuminous.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    onSelectDate(todayDateString)
                                    onClose()
                                }
                                .testTag("btn_month_jump_today")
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

                    // Next Month
                    IconButton(
                        onClick = {
                            if (isPickerMode) {
                                pickerYear = (pickerYear + 1).coerceAtMost(todayDate.year)
                            } else if (canGoNext) {
                                displayedMonth = displayedMonth.plusMonths(1)
                            }
                        },
                        enabled = if (isPickerMode) pickerYear < todayDate.year else canGoNext,
                        modifier = Modifier.testTag("btn_month_next")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = tr(language, "Nächster Monat", "შემდეგი თვე", "下个月", "Next Month", "Mois suivant"),
                            tint = if ((isPickerMode && pickerYear < todayDate.year) || (!isPickerMode && canGoNext)) TextPrimary else palette.mutedMeta.copy(alpha = 0.25f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Body: Animated switch between Month Grid and Year/Month Picker
            AnimatedContent(
                targetState = isPickerMode,
                transitionSpec = {
                    if (isEInk) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(150))
                    }
                },
                label = "month_calendar_mode"
            ) { pickerActive ->
                if (pickerActive) {
                    MonthGridPicker(
                        pickerYear = pickerYear,
                        currentYear = todayDate.year,
                        currentMonth = todayDate.monthValue,
                        selectedYear = displayedMonth.year,
                        selectedMonth = displayedMonth.monthValue,
                        language = language,
                        palette = palette,
                        isEInk = isEInk,
                        minYear = minAllowedYm.year,
                        minMonth = minAllowedYm.monthValue,
                        onYearSelected = { pickerYear = it },
                        onMonthSelected = { monthNum ->
                            displayedMonth = YearMonth.of(pickerYear, monthNum)
                            isPickerMode = false
                        }
                    )
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.pointerInput(displayedMonth, canGoPrev, canGoNext) {
                            var totalDragX = 0f
                            detectHorizontalDragGestures(
                                onDragStart = { totalDragX = 0f },
                                onDragCancel = { totalDragX = 0f },
                                onDragEnd = {
                                    if (totalDragX > swipeMonthThresholdPx && canGoPrev) {
                                        displayedMonth = displayedMonth.minusMonths(1)
                                    } else if (totalDragX < -swipeMonthThresholdPx && canGoNext) {
                                        displayedMonth = displayedMonth.plusMonths(1)
                                    }
                                    totalDragX = 0f
                                },
                                onHorizontalDrag = { _, dragAmount ->
                                    totalDragX += dragAmount
                                }
                            )
                        }
                    ) {
                        // Weekday labels
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp),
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

                        // Day Cells
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            gridCells.chunked(7).forEach { week ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    week.forEach { date ->
                                        if (date == null) {
                                            Spacer(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                            )
                                        } else {
                                            val dateStr = date.toString()
                                            val isSelected = dateStr == selectedDate
                                            val isToday = dateStr == todayDateString
                                            val isFuture = dateStr > todayDateString
                                            val earliestAllowed = minAllowedDate.toString()
                                            val isDayEnabled = !isFuture && dateStr >= earliestAllowed
                                            val dayBreakdown = breakdownMap[dateStr]
                                            val dayStatus = statusMap[dateStr] ?: "INACTIVE"
                                            val hasPastPending = dateStr < todayDateString && dateStr in pendingPastDates

                                            TodayMonthDayCell(
                                                date = date,
                                                isSelected = isSelected,
                                                isToday = isToday,
                                                isFuture = isFuture,
                                                isEnabled = isDayEnabled,
                                                dayBreakdown = dayBreakdown,
                                                dayStatus = dayStatus,
                                                hasPastPending = hasPastPending,
                                                accentColor = accentColor,
                                                palette = palette,
                                                isEInk = isEInk,
                                                isLightMode = isLightMode,
                                                onClick = {
                                                    onSelectDate(dateStr)
                                                    onClose()
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Subtle pull-up handle (vertical scrub handled by TodayCalendarStripSection; tap still closes smoothly)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClose
                    )
                    .testTag("month_calendar_collapse_handle"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (isEInk) {
                                TextPrimary.copy(alpha = 0.45f)
                            } else {
                                palette.mutedMeta.copy(alpha = 0.42f)
                            }
                        )
                )
            }
        }
    }
}
