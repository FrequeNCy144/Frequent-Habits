package com.example.ui.screens
import com.frequent.habits.R

import androidx.compose.ui.res.painterResource

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.tr
import com.example.ui.*
import com.example.ui.components.ClearFocusOnKeyboardDismiss
import com.example.ui.components.HabitScoreTrendCard
import com.example.ui.components.HabitVolumeProgressionCard
import com.example.ui.components.ModernBackButton
import com.example.ui.dialogs.ExplanationDialog
import com.example.ui.dialogs.PendingCatchUpSheet
import com.example.ui.screens.habitdetail.*
import com.example.ui.screens.stats.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailScreen(
    habit: Habit,
    state: HabitDetailUiState?,
    viewModel: HabitsViewModel,
    language: String,
    onBack: () -> Unit
) {
    ClearFocusOnKeyboardDismiss()
    val currentStreak = state?.currentStreak ?: 0
    val longestStreak = state?.longestStreak ?: 0
    val strength = state?.strength ?: 0
    val habitColor = remember(habit.color) { HabitIconMapping.getColor(habit.color) }
    val accentColorName by viewModel.accentColorName.collectAsStateWithLifecycle()
    val accentColor = remember(accentColorName) { HabitIconMapping.getColor(accentColorName) }

    val totalCount = state?.totalCount ?: 0

    val allLogs by viewModel.allLogs.collectAsStateWithLifecycle()
    val pendingWindowDays by viewModel.pendingWindowDays.collectAsStateWithLifecycle()
    val pendingCatchUpSummary by viewModel.pendingCatchUpSummary.collectAsStateWithLifecycle()
    val pauseCreditState by viewModel.pauseCreditState.collectAsStateWithLifecycle()
    val todayDateString by viewModel.todayDateString.collectAsStateWithLifecycle()
    val habitLogs = remember(habit.id, allLogs) {
        allLogs.filter { it.habitId == habit.id }
    }
    var activeExplanation by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showCatchUpSheet by remember { mutableStateOf(false) }
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val topSafePadding = WindowInsets.statusBars
        .union(WindowInsets.displayCutout)
        .asPaddingValues()
        .calculateTopPadding()
    val headerScrimRampPx = with(density) { 28.dp.toPx() }.coerceAtLeast(1f)
    val headerScrimAlpha by remember(listState, headerScrimRampPx) {
        derivedStateOf {
            when {
                listState.firstVisibleItemIndex > 0 -> 1f
                listState.firstVisibleItemScrollOffset > 0 ->
                    (listState.firstVisibleItemScrollOffset / headerScrimRampPx).coerceIn(0f, 1f)
                else -> 0f
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .frequencyTopScrollFade(
                    listState = listState,
                    topSafePadding = topSafePadding,
                    isEInk = isEInk,
                    extraFade = 68.dp
                )
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = topSafePadding + 84.dp, bottom = 40.dp)
        ) {

        // Strength score card
        item(key = "detail_strength") {
            HabitDetailStrengthCard(
                habit = habit,
                strength = strength,
                language = language,
                accentColor = accentColor,
                onInfoClick = { title, explanation -> activeExplanation = title to explanation }
            )
        }

        // Description card (direkt unter dem Stärke-Feld)
        if (habit.description.isNotBlank()) {
            item(key = "detail_description") {
                val badgeAccent = accentColor
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .frequencyCardSurface(
                            palette = palette,
                            shape = FrequencyShapes.HeroCardShape
                        )
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(badgeAccent.copy(alpha = if (isEInk) 0.12f else 0.16f), CircleShape)
                                    .border(
                                        1.dp,
                                        badgeAccent.copy(alpha = if (isEInk) 0.65f else 0.30f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_description),
                                    contentDescription = "Beschreibung",
                                    tint = badgeAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = tr(language, "BESCHREIBUNG", "აღწერა", "描述说明", "DESCRIPTION", "DESCRIPTION"),
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 11.sp,
                                color = palette.mutedMeta,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.85.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = habit.description,
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 14.sp,
                            color = TextPrimary,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }

        // Streaks cards (Two separate individual cards)
        item(key = "detail_streaks") {
            HabitDetailStreakCards(
                habit = habit,
                currentStreak = currentStreak,
                longestStreak = longestStreak,
                language = language,
                accentColor = accentColor,
                hasPendingPastDays = state?.hasPendingPastDays == true,
                onPendingFlameClick = { showCatchUpSheet = true },
                onInfoClick = { t, e -> activeExplanation = t to e }
            )
        }

        // 3. Monthly Calendar History Card (read-only)
        if (state != null) {
            item(key = "detail_month_calendar") {
                HabitCalendarCard(
                    habit = habit,
                    gridRows = state.calendarGridRows,
                    monthName = state.monthName,
                    habitColor = habitColor,
                    accentColor = accentColor,
                    language = language,
                    canPrevMonth = state.canPrevMonth,
                    canNextMonth = state.canNextMonth,
                    onPrevMonth = { viewModel.navigateCalendarMonth(-1) },
                    onNextMonth = { viewModel.navigateCalendarMonth(1) },
                    onInfoClick = { t, e -> activeExplanation = t to e },
                    todayDateString = todayDateString
                )
            }
        }

        // Finishable / Milestone Horizon Card with Prognosis
        if (habit.isFinishable && (habit.totalTargetValue ?: 0f) > 0f) {
            item(key = "detail_finishable_milestone") {
                FinishableHabitProgressCard(
                    habit = habit,
                    totalCount = totalCount,
                    logs = habitLogs,
                    language = language,
                    accentColor = accentColor,
                    onInfoClick = { t, e -> activeExplanation = t to e }
                )
            }
        }

        // 4. Target performance card (Zielerfüllung) - for numerical and periodic habits
        val isNumericalHabit = habit.type == "NUMBER" || habit.type == "NUMERICAL" || (habit.targetValue > 1f && habit.type != "BINARY")
        val isPeriodicHabit = PeriodicStreakCalculator.isPeriodicHabit(habit)
        if ((isNumericalHabit || isPeriodicHabit) && state?.targetStats != null) {
            item(key = "detail_target_stats") {
                HabitTargetSection(
                    state = state,
                    language = language,
                    accentColor = accentColor,
                    onInfoClick = { t, e -> activeExplanation = t to e }
                )
            }
        }

        // 5. Success rate card (Erfolgsquote)
        item(key = "detail_success_rate") {
            var selectedTimeframeIndex by remember { mutableIntStateOf(0) }

            val stats = remember(selectedTimeframeIndex, habit, habitLogs, pendingWindowDays, todayDateString) {
                calculateHabitSuccessStatsForPeriod(
                    habit = habit,
                    logs = habitLogs,
                    periodIndex = selectedTimeframeIndex,
                    pendingWindowDays = pendingWindowDays,
                    todayStr = todayDateString
                )
            }

            SuccessRateCard(
                title = tr(language, "Erfolgsquote", "წარმატების მაჩვენებელი", "成功率", "Success Rate", "Taux de réussite"),
                doneCount = stats.doneCount,
                missedCount = stats.missedCount,
                skippedCount = stats.skippedCount,
                restCount = stats.restCount,
                language = language,
                infoTitle = tr(language, "Erfolgsquote", "წარმატების მაჩვენებელი", "成功率", "Success Rate", "Taux de réussite"),
                infoExplanation = if (isPeriodicHabit && stats.restCount > 0) {
                    tr(
                        language,
                        "Aufschlüsselung der gewerteten Tage im gewählten Zeitraum nach Status (Erreicht, Gescheitert, Skipped/Pausiert, Ruhetag).\n\nDer Prozentwert in der Mitte berechnet sich rein aus abgeschlossenen Tagen (Erreicht / (Erreicht + Gescheitert)). Noch offene Tage im Nachholfenster erscheinen in der Statistik-Übersicht oder direkt über die gestrichelte Flamme.",
                        "არჩეულ პერიოდში შეფასებული დღეების დაყოფა სტატუსის მიხედვით (შესრულებული, ვერ მოხერხდა, გამოტოვებული, დასვენება).\n\nცენტრალური პროცენტი ითვლება დასრულებული დღეებიდან (შესრულებული / (შესრულებული + ვერ მოხერხდა)). ღია დღეები ნაჩვენებია სტატისტიკის მიმოხილვაში ან წყვეტილ ცეცხლზე დაჭერით.",
                        "按状态统计所选期间内已评估的天数（完成、未达成、跳过、休息日）。\n\n中心百分比仅基于已结算天数计算（完成 / (完成 + 未达成)）。待补录的开放天数可在统计概览卡片或点击虚线火焰查看。",
                        "Breakdown of evaluated days in the selected period by status (Done, Missed, Skipped/Paused, Rest).\n\nThe center percentage is computed solely from settled days (Done / (Done + Missed)). Still-open days inside the catch-up window are managed from the Statistics overview or via the dashed flame.",
                        "Répartition des jours évalués sur la période par statut (Terminé, Échoué, Ignoré, Repos).\n\nLe pourcentage central est calculé uniquement sur les jours clôturés (Terminé / (Terminé + Échoué)). Les jours ouverts sont accessibles dans l'aperçu des statistiques ou via la flamme pointillée."
                    )
                } else {
                    tr(
                        language,
                        "Aufschlüsselung der gewerteten Tage im gewählten Zeitraum nach Status (Erreicht, Gescheitert, Skipped/Pausiert).\n\nDer Prozentwert in der Mitte berechnet sich rein aus abgeschlossenen Tagen (Erreicht / (Erreicht + Gescheitert)). Noch offene Tage im Nachholfenster erscheinen in der Statistik-Übersicht oder direkt über die gestrichelte Flamme.",
                        "არჩეულ პერიოდში შეფასებული დღეების დაყოფა სტატუსის მიხედვით (შესრულებული, ვერ მოხერხდა, გამოტოვებული).\n\nცენტრალური პროცენტი ითვლება დასრულებული დღეებიდან (შესრულებული / (შესრულებული + ვერ მოხერხდა)). ღია დღეები ნაჩვენებია სტატისტიკის მიმოხილვაში ან წყვეტილ ცეცხლზე დაჭერით.",
                        "按状态统计所选期间内已评估的天数（完成、未达成、跳过）。\n\n中心百分比仅基于已结算天数计算（完成 / (完成 + 未达成)）。待补录的开放天数可在统计概览卡片或点击虚线火焰查看。",
                        "Breakdown of evaluated days in the selected period by status (Done, Missed, Skipped/Paused).\n\nThe center percentage is computed solely from settled days (Done / (Done + Missed)). Still-open days inside the catch-up window are managed from the Statistics overview or via the dashed flame.",
                        "Répartition des jours évalués sur la période par statut (Terminé, Échoué, Ignoré).\n\nLe pourcentage central est calculé uniquement sur les jours clôturés (Terminé / (Terminé + Échoué)). Les jours ouverts sont accessibles dans l'aperçu des statistiques ou via la flamme pointillée."
                    )
                },
                onInfoClick = { t, e -> activeExplanation = t to e },
                showTimeframeSelector = true,
                selectedTimeframeIndex = selectedTimeframeIndex,
                accentColor = accentColor,
                showRest = isPeriodicHabit && stats.restCount > 0,
                onTimeframeSelected = { selectedTimeframeIndex = it }
            )
        }

        // 6. Habit Score Trend Card (Line Chart)
        item(key = "detail_score_trend") {
            HabitScoreTrendCard(
                habit = habit,
                logs = habitLogs,
                language = language,
                accentColor = accentColor,
                onInfoClick = { t, e -> activeExplanation = t to e }
            )
        }

        // 7. Completion Volume Progression Card (Bar Chart)
        item(key = "detail_volume_progression") {
            HabitVolumeProgressionCard(
                habit = habit,
                logs = habitLogs,
                language = language,
                accentColor = accentColor,
                onInfoClick = { t, e -> activeExplanation = t to e }
            )
        }

        // Weekday Frequency Section (For ALL habits!)
        item(key = "detail_frequency") {
            WeekdayFrequencySection(
                weekdayStats = state?.weekdayStats ?: emptyList(),
                gridData = state?.weekdayGridData ?: emptyList(),
                weeksWithMonthLabels = state?.weeksWithMonthLabels ?: emptyList(),
                language = language,
                isPeriodicHabit = isPeriodicHabit,
                accentColor = accentColor,
                onInfoClick = { t, e -> activeExplanation = t to e },
                habit = habit,
                habitLogs = habitLogs,
                pendingWindowDays = pendingWindowDays
            )
        }
    }

    if (activeExplanation != null) {
        ExplanationDialog(
            title = activeExplanation!!.first,
            explanation = activeExplanation!!.second,
            language = language,
            accentColor = accentColor,
            onDismiss = { activeExplanation = null }
        )
    }

    if (showCatchUpSheet) {
        PendingCatchUpSheet(
            summary = pendingCatchUpSummary,
            allLogs = allLogs,
            language = language,
            accentColor = accentColor,
            initialFilterHabitId = habit.id,
            todayDateString = todayDateString,
            pauseCreditState = pauseCreditState,
            onDismiss = { showCatchUpSheet = false },
            onComplete = { viewModel.completePendingEntry(it) },
            onFail = { viewModel.failPendingEntry(it) },
            onPause = { viewModel.pausePendingEntry(it) },
            onRest = { viewModel.restPendingEntry(it) },
            onLogNumeric = { entry, value -> viewModel.logPendingNumericEntry(entry, value) },
            onNavigateToDate = { dateStr ->
                showCatchUpSheet = false
                viewModel.selectDateAndSyncWeek(dateStr)
                onBack()
            }
        )
    }

    // Floating Header Overlay (shows ambient backdrop at rest, fades in smooth scrim when scrolled)
    val effectiveScrimAlpha = if (palette.isEInk) 1f else headerScrimAlpha
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.canvasBg.copy(alpha = 0.96f * effectiveScrimAlpha),
                        palette.canvasBg.copy(alpha = 0.84f * effectiveScrimAlpha),
                        palette.canvasBg.copy(alpha = 0.38f * effectiveScrimAlpha),
                        Color.Transparent
                    )
                )
            )
            .align(Alignment.TopCenter)
            .padding(start = 16.dp, top = topSafePadding + 20.dp, end = 16.dp, bottom = 14.dp)
    ) {
        FrequencySubpageHeader(
            title = habit.name,
            accentColor = accentColor,
            leadingContent = {
                ModernBackButton(onClick = onBack, accentColor = accentColor)
            }
        )
    }
}
}

