package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.*
import com.example.ui.dialogs.*
import com.example.ui.screens.stats.*
import com.example.ui.theme.*
import com.frequent.habits.R

// STATS SCREEN
@Composable
fun StatsScreen(
    viewModel: HabitsViewModel,
    language: String,
    onAddClick: () -> Unit,
    onHabitClick: (Int) -> Unit,
    onOverallClick: () -> Unit,
    onEditHabit: ((Habit) -> Unit)? = null,
    onReorderClick: (() -> Unit)? = null,
    listState: LazyListState = rememberLazyListState()
) {
    val strength by viewModel.totalStrength.collectAsStateWithLifecycle()
    val habitsWithStats by viewModel.statsScreenData.collectAsStateWithLifecycle()
    val allFolders by viewModel.allFolders.collectAsStateWithLifecycle()
    val statsDayNamesAndNumbers by viewModel.statsDayNamesAndNumbers.collectAsStateWithLifecycle()
    val accentColorName by viewModel.accentColorName.collectAsStateWithLifecycle()
    val isEInk = LocalEInkMode.current
    val accentColor = remember(accentColorName) { HabitIconMapping.getColor(accentColorName) }
    val palette = rememberFrequencyPalette(accentColor)
    val effectiveAccent = accentColor
    val topSafePadding = WindowInsets.statusBars
        .union(WindowInsets.displayCutout)
        .asPaddingValues()
        .calculateTopPadding()

    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val profileImageUri by viewModel.profileImageUri.collectAsStateWithLifecycle()
    val perfectDaysStats by viewModel.perfectDaysStats.collectAsStateWithLifecycle()
    val isDarkMode = LocalDarkMode.current

    var longPressedHabit by remember { mutableStateOf<Habit?>(null) }
    var showDeleteConfirmHabit by remember { mutableStateOf<Habit?>(null) }
    var showArchiveConfirmHabit by remember { mutableStateOf<Habit?>(null) }

    var activeExplanation by remember { mutableStateOf<Pair<String, String>?>(null) }

    val onStatItemClick = remember(onHabitClick) {
        { habitId: Int ->
            onHabitClick(habitId)
        }
    }

    val allHabits by viewModel.allHabits.collectAsStateWithLifecycle()
    val allLogs by viewModel.allLogs.collectAsStateWithLifecycle()
    val allMilestoneRewards by viewModel.allMilestoneRewards.collectAsStateWithLifecycle()
    val todayDateString by viewModel.todayDateString.collectAsStateWithLifecycle()
    val pendingWindowDays by viewModel.pendingWindowDays.collectAsStateWithLifecycle()

    var showStatsShareDialog by remember { mutableStateOf(false) }
    var showReviewArchive by remember { mutableStateOf(false) }
    var showReviewExplanation by remember { mutableStateOf(false) }
    val currentYear = remember(todayDateString) {
        try { java.time.LocalDate.parse(todayDateString).year } catch (_: Exception) { EffectiveDateHelper.today().year }
    }
    val availableYears = remember(allLogs, currentYear) {
        val logYears = allLogs.mapNotNull {
            if (it.date.length >= 4) it.date.substring(0, 4).toIntOrNull() else null
        }
        logYears.filter { y -> y < currentYear }
            .distinct()
            .sortedDescending()
    }

    val currentYearMonth = remember(todayDateString) {
        val t = try { java.time.LocalDate.parse(todayDateString) } catch (_: Exception) { EffectiveDateHelper.today() }
        t.year to t.monthValue
    }
    val availableMonths = remember(allLogs, currentYearMonth) {
        val logMonths = allLogs.mapNotNull { log ->
            if (log.date.length >= 7) {
                val parts = log.date.split("-")
                if (parts.size >= 2) {
                    val y = parts[0].toIntOrNull()
                    val m = parts[1].toIntOrNull()
                    if (y != null && m != null) {
                        y to m
                    } else null
                } else null
            } else null
        }
        val (cY, cM) = currentYearMonth
        
        // A month is only available if it's strictly in the past (before current year/month)
        logMonths.filter { (y, m) -> 
            y < cY || (y == cY && m < cM)
        }.distinct()
        .sortedWith(compareByDescending<Pair<Int, Int>> { it.first }.thenByDescending { it.second })
    }

    val shortDayNames = remember(statsDayNamesAndNumbers) { statsDayNamesAndNumbers.map { it.first } }
    val dayNumbers = remember(statsDayNamesAndNumbers) { statsDayNamesAndNumbers.map { it.second } }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .frequencyTopScrollFade(
                    listState = listState,
                    topSafePadding = topSafePadding,
                    isEInk = palette.isEInk
                )
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(top = topSafePadding + 20.dp, bottom = 140.dp)
        ) {
            item(key = "stats_top_row") {
                FrequencySubpageHeader(
                    title = tr(language, "Statistiken", "სტატისტიკა", "统计", "Statistics", "Statistiques"),
                    accentColor = accentColor,
                    isMainTabTitle = true,
                    modifier = Modifier.padding(bottom = 10.dp),
                    leadingContent = {
                        FrequencyIconButton(
                            onClick = { showStatsShareDialog = true },
                            accentColor = accentColor,
                            testTag = "btn_stats_share"
                        ) { _ ->
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = tr(language, "Statistiken teilen", "სტატისტიკის გაზიარება", "分享统计", "Share Statistics", "Partager les statistiques"),
                                tint = palette.accentLuminous,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    trailingContent = {
                        FrequencyIconButton(
                            onClick = { showReviewArchive = true },
                            accentColor = accentColor,
                            testTag = "btn_review_archive"
                        ) { _ ->
                            Icon(
                                painter = painterResource(id = R.drawable.ic_sparkle),
                                contentDescription = tr(language, "Rückblicke", "მიმოხილვები", "回顾", "Reviews", "Bilans"),
                                tint = palette.accentLuminous,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )
            }

            // Subheading: Overall Statistiken
            item(key = "stats_section_overall") {
                StatsFrequencySectionHeader(
                    title = tr(language, "Overall Statistiken", "საერთო სტატისტიკა", "综合统计", "Overall Statistics", "Statistiques globales"),
                    palette = palette,
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            }

            // Beautifully designed Overall Statistics Card with enlarged semi-circle gauge
            item(key = "stats_overall_card") {
                StatsOverallCard(
                    strength = strength,
                    language = language,
                    accentColor = accentColor,
                    onOverallClick = onOverallClick
                )
            }

            // Subheading 2: Habits im Detail
            item(key = "stats_section_habits") {
                StatsFrequencySectionHeader(
                    title = tr(language, "Habits im Detail", "ჩვევები დეტალურად", "习惯明细", "Habits in Detail", "Habitudes en détail"),
                    palette = palette,
                    modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                )
            }

            if (habitsWithStats.isEmpty()) {
                item(key = "stats_empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .frequencyCardSurface(
                                palette = palette,
                                shape = FrequencyShapes.CardShape
                            )
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = tr(language, "Keine Gewohnheiten verfügbar", "არ არის ხელმისაწვდომი ჩვევები", "暂无可用习惯", "No habits available", "Aucune habitude disponible"),
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.mutedMeta,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        FrequencyPrimaryButton(
                            text = tr(language, "Gewohnheit erstellen", "შექმენი ჩვევა", "创建习惯", "Create Habit", "Créer une habitude"),
                            onClick = onAddClick,
                            accentColor = accentColor,
                            iconVector = Icons.Default.Add
                        )
                    }
                }
            } else {
                items(
                    items = habitsWithStats, 
                    key = { it.habit.id },
                    contentType = { "STAT_CARD" }
                ) { model ->
                    HabitStatItem(
                        model = model,
                        shortDayNames = shortDayNames,
                        dayNumbers = dayNumbers,
                        language = language,
                        accentColor = accentColor,
                        allFolders = allFolders,
                        todayDateString = todayDateString,
                        onClick = onStatItemClick,
                        onLongClick = { habit ->
                            longPressedHabit = habit
                        }
                    )
                }
            }
        } // Close LazyColumn

        if (activeExplanation != null) {
            ExplanationDialog(
                title = activeExplanation!!.first,
                explanation = activeExplanation!!.second,
                language = language,
                accentColor = accentColor,
                onDismiss = { activeExplanation = null }
            )
        }

        if (showReviewExplanation) {
            ExplanationDialog(
                title = tr(language, "Rückblicke & Berichte", "მიმოხილვები და ანგარიშები", "回顾与报告", "Reviews & Reports", "Bilans et rapports"),
                explanation = tr(
                    language,
                    """Rückblicke sind Zusammenfassungen deiner Gewohnheiten.

• Sie werden immer am 1. Tag des Folgemonats bzw. Folgejahres freigeschaltet.
• Der Score ist der Durchschnitt aller Habit-Stärken zu diesem Zeitpunkt.
• Du kannst Monats- und Jahresrückblicke einzeln in den Einstellungen aktivieren.""",
                    """მიმოხილვები არის შენი ჩვევების პროგრესის შეჯამება.

• ის განბლოკილია მომდევნო თვის ან წლის პირველ დღეს.
• ქულა არის იმ დროისთვის ყველა ჩვევის ძალის საშუალო.
• შეგიძლია პარამეტრებიდან ცალ-ცალკე ჩართო ყოველთვიური და ყოველწლიური მიმოხილვა.""",
                    """回顾是您习惯精进的总结。

• 它们总是在下个月或下一年的第一天解锁。
• 得分是当时所有习惯强度的平均值。
• 您可以在设置中分别开启月度或年度回顾。""",
                    """Reviews are summaries of your habit progress.

• They are unlocked on the 1st day of the following month or year.
• The score is the average of all habit strengths at that time.
• You can toggle Monthly and Yearly reviews independently in settings.""",
                    """Les bilans sont des résumés de la progression de vos habitudes.

• Ils sont débloqués le 1er jour du mois ou de l'année suivante.
• Le score correspond à la moyenne de la force de toutes les habitudes à ce moment-là.
• Vous pouvez activer indépendamment les bilans mensuels et annuels dans les paramètres."""
                ),
                language = language,
                accentColor = accentColor,
                onDismiss = { showReviewExplanation = false }
            )
        }
        
        ReviewArchiveDialog(
            showReviewArchive = showReviewArchive,
            availableYears = availableYears,
            availableMonths = availableMonths,
            allHabits = allHabits,
            allLogs = allLogs,
            language = language,
            onShowReviewExplanation = { showReviewExplanation = true },
            onSelectReviewMonth = { (y, m) ->
                viewModel.setDeepLinkReviewMonth(y to m)
                showReviewArchive = false
            },
            onSelectReviewYear = { y ->
                viewModel.setDeepLinkReviewYear(y)
                showReviewArchive = false
            },
            onDismiss = { showReviewArchive = false },
            allMilestoneRewards = allMilestoneRewards,
            pendingWindowDays = pendingWindowDays,
            todayDateString = todayDateString
        )

        com.example.ui.screens.stats.StatsHabitActionDialogs(
            longPressedHabit = longPressedHabit,
            showDeleteConfirmHabit = showDeleteConfirmHabit,
            showArchiveConfirmHabit = showArchiveConfirmHabit,
            allFolders = allFolders,
            viewModel = viewModel,
            language = language,
            onDismissBottomSheet = { longPressedHabit = null },
            onEditHabit = onEditHabit,
            onReorderClick = onReorderClick,
            onDismissDeleteDialog = { showDeleteConfirmHabit = null },
            onDismissArchiveDialog = { showArchiveConfirmHabit = null },
            onRequestDelete = { showDeleteConfirmHabit = it },
            onRequestArchive = { showArchiveConfirmHabit = it }
        )

        if (showStatsShareDialog) {
            com.example.ui.share.ProfileShareDialog(
                userName = userName,
                profileImageUri = profileImageUri,
                habits = allHabits,
                logs = allLogs,
                language = language,
                onDismiss = { showStatsShareDialog = false },
                accentColor = accentColor,
                overallStrength = strength,
                perfectDaysTotal = perfectDaysStats.totalPerfectDays,
                defaultDarkStyle = isDarkMode && !isEInk
            )
        }
    }
}

@Composable
private fun StatsFrequencySectionHeader(
    title: String,
    palette: FrequencyPalette,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = FrequencySerifFontFamily,
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.5.sp,
            letterSpacing = 0.15.sp,
            color = palette.sectionTitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    brush = if (palette.isEInk) {
                        Brush.horizontalGradient(
                            listOf(palette.sectionRuleStart, palette.sectionRuleStart)
                        )
                    } else {
                        Brush.horizontalGradient(
                            colors = listOf(
                                palette.sectionRuleStart,
                                palette.accent.copy(alpha = if (palette.isDark) 0.14f else 0.10f),
                                Color.Transparent
                            )
                        )
                    }
                )
        )
    }
}
