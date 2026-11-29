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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    val effectiveAccent = if (isEInk) Color(0xFF111115) else accentColor
    val effectivePrimary = if (isEInk) Color(0xFF111115) else PrimaryViolet
    val effectiveFlame = if (isEInk) Color(0xFF111115) else HabitStreakFlame

    val allMilestoneRewards by viewModel.allMilestoneRewards.collectAsStateWithLifecycle(initialValue = emptyList())
    val redeemableRewardsCount = remember(allMilestoneRewards) {
        allMilestoneRewards.count { it.unlockedAt > 0L && !it.isRedeemed }
    }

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

    var selectedReviewYear by remember { mutableStateOf<Int?>(null) }
    var selectedReviewMonth by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var showReviewArchive by remember { mutableStateOf(false) }
    var showRewardsOverview by remember { mutableStateOf(false) }
    var showReviewExplanation by remember { mutableStateOf(false) }

    val deepLinkReviewMonth by viewModel.deepLinkReviewMonth.collectAsStateWithLifecycle()
    val deepLinkReviewYear by viewModel.deepLinkReviewYear.collectAsStateWithLifecycle()

    LaunchedEffect(deepLinkReviewMonth) {
        deepLinkReviewMonth?.let {
            selectedReviewMonth = it
            viewModel.setDeepLinkReviewMonth(null)
        }
    }

    LaunchedEffect(deepLinkReviewYear) {
        deepLinkReviewYear?.let {
            selectedReviewYear = it
            viewModel.setDeepLinkReviewYear(null)
        }
    }
    val currentYear = remember { EffectiveDateHelper.today().year }
    val availableYears = remember(allLogs, currentYear) {
        val logYears = allLogs.mapNotNull {
            if (it.date.length >= 4) it.date.substring(0, 4).toIntOrNull() else null
        }
        logYears.filter { y -> y < currentYear }
            .distinct()
            .sortedDescending()
    }

    val currentYearMonth = remember {
        val t = EffectiveDateHelper.today()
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
                .background(AppBg)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 140.dp, top = 28.dp)
        ) {
            item(key = "stats_top_row") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .defaultMinSize(minHeight = 44.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .border(1.dp, if (isEInk) AppBorder else effectivePrimary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .background(if (isEInk) AppCard else effectivePrimary.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                            .clickable { showRewardsOverview = true }
                            .align(Alignment.CenterStart)
                            .testTag("btn_milestones_overview"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_trophy),
                            contentDescription = tr(language, "Meilensteine", "ეტაპები", "里程碑", "Milestones", "Jalons"),
                            tint = effectivePrimary,
                            modifier = Modifier.size(20.dp)
                        )

                        if (redeemableRewardsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 4.dp, y = (-4).dp)
                                    .size(18.dp)
                                    .background(effectiveFlame, CircleShape)
                                    .border(1.5.dp, AppBg, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (redeemableRewardsCount > 9) "9+" else "$redeemableRewardsCount",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text(
                        text = tr(language, "Statistiken", "სტატისტიკა", "统计", "Statistics", "Statistiques"),
                        style = MaterialTheme.typography.displayLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .border(1.dp, if (isEInk) AppBorder else effectiveAccent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .background(if (isEInk) AppCard else effectiveAccent.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                            .clickable { showReviewArchive = true }
                            .align(Alignment.CenterEnd)
                            .testTag("btn_review_archive"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_sparkle),
                            contentDescription = tr(language, "Rückblicke", "მიმოხილვები", "回顾", "Reviews", "Bilans"),
                            tint = effectiveAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Subheading: Overall Statistiken
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(16.dp)
                            .background(effectiveAccent, RoundedCornerShape(2.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(language, "Overall Statistiken", "საერთო სტატისტიკა", "综合统计", "Overall Statistics", "Statistiques globales"),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Beautifully designed Overall Statistics Card with enlarged semi-circle gauge
            item {
                StatsOverallCard(
                    strength = strength,
                    language = language,
                    accentColor = accentColor,
                    onOverallClick = onOverallClick
                )
            }

            // Subheading 2: Habits im Detail
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(16.dp)
                            .background(effectiveAccent, RoundedCornerShape(2.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(language, "Habits im Detail", "ჩვევები დეტალურად", "习惯明细", "Habits in Detail", "Habitudes en détail"),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (habitsWithStats.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = tr(language, "Keine Gewohnheiten verfügbar", "არ არის ხელმისაწვდომი ჩვევები", "暂无可用习惯", "No habits available", "Aucune habitude disponible"),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onAddClick,
                            colors = ButtonDefaults.buttonColors(containerColor = effectiveAccent),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr(language, "Gewohnheit erstellen", "შექმენი ჩვევა", "创建习惯", "Create Habit", "Créer une habitude"),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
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
                onDismiss = { activeExplanation = null }
            )
        }

        if (selectedReviewYear != null) {
            val year = selectedReviewYear!!
            YearlyReviewDialog(
                year = year,
                allHabits = allHabits,
                allLogs = allLogs,
                language = language,
                viewModel = viewModel,
                onDismiss = {
                    viewModel.dismissReview("yearly_${year}")
                    selectedReviewYear = null
                }
            )
        }

        if (selectedReviewMonth != null) {
            val (year, month) = selectedReviewMonth!!
            MonthlyReviewDialog(
                year = year,
                month = month,
                allHabits = allHabits,
                allLogs = allLogs,
                language = language,
                viewModel = viewModel,
                onDismiss = {
                    viewModel.dismissReview("monthly_${year}_${month}")
                    selectedReviewMonth = null
                }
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
                selectedReviewMonth = y to m
                showReviewArchive = false
            },
            onSelectReviewYear = { y ->
                selectedReviewYear = y
                showReviewArchive = false
            },
            onDismiss = { showReviewArchive = false }
        )

        if (showRewardsOverview) {
            com.example.ui.dialogs.RewardsOverviewSheet(
                viewModel = viewModel,
                language = language,
                onDismiss = { showRewardsOverview = false }
            )
        }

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
    }
}
