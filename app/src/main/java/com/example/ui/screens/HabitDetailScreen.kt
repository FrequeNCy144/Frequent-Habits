package com.example.ui.screens
import com.frequent.habits.R

import androidx.compose.ui.res.painterResource

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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

    val allHabits by viewModel.allHabits.collectAsStateWithLifecycle()
    val allLogs by viewModel.allLogs.collectAsStateWithLifecycle()
    val habitLogs = remember(habit.id, allLogs) {
        allLogs.filter { it.habitId == habit.id }
    }
    var activeExplanation by remember { mutableStateOf<Pair<String, String>?>(null) }
    val isEInk = LocalEInkMode.current

    Box(modifier = Modifier.fillMaxSize().background(AppBg)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 40.dp, top = 84.dp)
        ) {

        // Strength score card
        item(key = "detail_strength") {
            HabitDetailStrengthCard(
                habit = habit,
                strength = strength,
                language = language,
                onInfoClick = { title, explanation -> activeExplanation = title to explanation }
            )
        }

        // Description card (direkt unter dem Stärke-Feld)
        if (habit.description.isNotBlank()) {
            item(key = "detail_description") {
                val badgeAccent = if (isEInk) Color(0xFF111115) else PrimaryViolet
                Card(
                    colors = CardDefaults.cardColors(containerColor = AppCard),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(if (isEInk) 1.5.dp else 1.dp, if (isEInk) Color(0xFF111115) else AppBorder, RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(badgeAccent.copy(alpha = if (isEInk) 0.12f else 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_description),
                                    contentDescription = "Beschreibung",
                                    tint = badgeAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = tr(language, "BESCHREIBUNG", "აღწერა", "描述说明", "DESCRIPTION", "DESCRIPTION"),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = habit.description,
                            style = MaterialTheme.typography.bodyMedium,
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
                onInfoClick = { t, e -> activeExplanation = t to e }
            )
        }



        // 3. Interactive Monthly Calendar History Card (Placed right after Total Completions)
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
                    onDayClick = { dateStr ->
                        viewModel.toggleBinaryHabit(habit.id, dateStr, false)
                    },
                    onInfoClick = { t, e -> activeExplanation = t to e }
                )
            }
        }

        // Schedule Exceptions Card (Swap & Bonus)
        item(key = "detail_schedule_exceptions") {
            HabitDetailExceptionCard(
                habit = habit,
                allHabits = allHabits,
                logs = allLogs,
                accentColor = accentColor,
                language = language,
                onAddSwap = { hId, activeDate, replacedDate ->
                    viewModel.addSwapException(hId, activeDate, replacedDate)
                },
                onAddBonus = { hId, activeDate ->
                    viewModel.addBonusException(hId, activeDate)
                },
                onRemoveException = { hId, dateStr ->
                    viewModel.removeScheduleException(hId, dateStr)
                },
                onInfoClick = { t, e -> activeExplanation = t to e }
            )
        }

        // Finishable / Milestone Horizon Card with Prognosis
        if (habit.isFinishable && (habit.totalTargetValue ?: 0f) > 0f) {
            item(key = "detail_finishable_milestone") {
                FinishableHabitProgressCard(
                    habit = habit,
                    totalCount = totalCount,
                    logs = habitLogs,
                    language = language,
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
                    onInfoClick = { t, e -> activeExplanation = t to e }
                )
            }
        }

        // 5. Success rate card (Erfolgsquote)
        item(key = "detail_success_rate") {
            var selectedTimeframeIndex by remember { mutableIntStateOf(0) }

            val stats = remember(selectedTimeframeIndex, habit, habitLogs) {
                calculateHabitSuccessStatsForPeriod(
                    habit = habit,
                    logs = habitLogs,
                    periodIndex = selectedTimeframeIndex
                )
            }

            SuccessRateCard(
                title = tr(language, "Erfolgsquote", "წარმატების მაჩვენებელი", "成功率", "Success Rate", "Taux de réussite"),
                doneCount = stats.doneCount,
                missedCount = stats.missedCount,
                skippedCount = stats.skippedCount,
                pendingCount = stats.pendingCount,
                language = language,
                infoTitle = tr(language, "Erfolgsquote", "წარმატების მაჩვენებელი", "成功率", "Success Rate", "Taux de réussite"),
                infoExplanation = tr(
                    language,
                    "Aufschlüsselung aller gewerteten Tage im gewählten Zeitraum nach Status (Erreicht, Gescheitert, Skipped/Pausiert, Ausstehend). Ruhetage (Mond) nach erreichtem Periodenziel und offene Puffer-Tage werden dabei nicht als gescheitert gezählt.",
                    "არჩეულ პერიოდში შეფასებული დღეების დაყოფა სტატუსის მიხედვით. პერიოდული მიზნის მიღწევის შემდეგ დასვენების დღეები (მთვარე) არ ითვლება გაცდენილად.",
                    "按状态统计所选期间内计入评估的天数。周期达标后的休息日（月亮）和缓冲日不会计为未达成。",
                    "Breakdown of evaluated days in the selected period by status (Done, Missed, Skipped/Paused, Pending). Rest days (moon) after reaching a periodic goal and open buffer days are never counted as Missed.",
                    "Répartition des jours évalués sur la période par statut (Terminé, Échoué, Ignoré, En attente). Les jours de repos (lune) après un objectif atteint ne comptent pas comme Échoué."
                ),
                onInfoClick = { t, e -> activeExplanation = t to e },
                showTimeframeSelector = true,
                selectedTimeframeIndex = selectedTimeframeIndex,
                accentColor = accentColor,
                onTimeframeSelected = { selectedTimeframeIndex = it }
            )
        }

        // 6. Habit Score Trend Card (Line Chart)
        item(key = "detail_score_trend") {
            HabitScoreTrendCard(
                habit = habit,
                logs = habitLogs,
                language = language,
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
                onInfoClick = { t, e -> activeExplanation = t to e }
            )
        }
    }

    if (activeExplanation != null) {
        ExplanationDialog(
            title = activeExplanation!!.first,
            explanation = activeExplanation!!.second,
            onDismiss = { activeExplanation = null }
        )
    }

    // Floating Header Overlay with vertical gradient fade-out
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        AppBg,
                        AppBg,
                        AppBg.copy(alpha = 0.9f),
                        AppBg.copy(alpha = 0.5f),
                        Color.Transparent
                    )
                )
            )
            .align(Alignment.TopCenter)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ModernBackButton(onClick = onBack)
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = habit.name,
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
}

