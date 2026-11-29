package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.*
import com.example.ui.components.*
import com.example.ui.dialogs.*
import com.example.ui.screens.stats.*
import com.example.ui.share.isNewYearReviewPeriod
import com.example.ui.theme.*
import com.frequent.habits.R

@Composable
fun OverallStatsScreen(
    viewModel: HabitsViewModel,
    language: String,
    onBack: () -> Unit,
    onNavigateToToday: () -> Unit
) {
    val strength by viewModel.totalStrength.collectAsStateWithLifecycle()
    val habitsWithStats by viewModel.statsScreenData.collectAsStateWithLifecycle()
    val perfectDaysStats by viewModel.perfectDaysStats.collectAsStateWithLifecycle()
    val allHabits by viewModel.allHabits.collectAsStateWithLifecycle()
    val allLogs by viewModel.allLogs.collectAsStateWithLifecycle()
    val allDailyNotes by viewModel.allDailyNotes.collectAsStateWithLifecycle()
    val accentColorName by viewModel.accentColorName.collectAsStateWithLifecycle()
    val accentColor = remember(accentColorName) { HabitIconMapping.getColor(accentColorName) }
    val isEInk = LocalEInkMode.current

    val heatmapYearGridData by viewModel.heatmapYearGridData.collectAsStateWithLifecycle()
    val heatmapYearMonthLabels by viewModel.heatmapYearMonthLabels.collectAsStateWithLifecycle()

    val activeCell by viewModel.activeHeatmapCell.collectAsStateWithLifecycle()
    val formattedDate by viewModel.formattedActiveCellDate.collectAsStateWithLifecycle()
    val firstHabitDateStr by viewModel.firstHabitDateStr.collectAsStateWithLifecycle()

    var activeExplanation by remember { mutableStateOf<Pair<String, String>?>(null) }
    var selectedReviewYear by remember { mutableStateOf<Int?>(null) }
    var selectedReviewMonth by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var showReviewArchive by remember { mutableStateOf(false) }
    var showReviewExplanation by remember { mutableStateOf(false) }
    val isNYReviewWindow = remember { isNewYearReviewPeriod() }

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

    Box(modifier = Modifier.fillMaxSize().background(AppBg)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 140.dp, top = 84.dp)
        ) {
            // Yearly Review Banner (Shown strictly during New Year period)
            if (isNYReviewWindow) {
                item(key = "yearly_review_banner") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Transparent
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isEInk) {
                                    Modifier.background(AppCard, shape = RoundedCornerShape(20.dp))
                                } else {
                                    Modifier.background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                accentColor,
                                                accentColor.copy(alpha = 0.85f),
                                                accentColor.copy(alpha = 0.70f)
                                            )
                                        ),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                }
                            )
                            .border(if (isEInk) 1.5.dp else 1.dp, if (isEInk) Color(0xFF111115) else Color.White.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                            .padding(18.dp)
                    ) {
                        val bannerFg = if (isEInk) TextPrimary else Color.White
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        color = if (isEInk) Color(0xFF111115).copy(alpha = 0.08f) else Color.White.copy(alpha = 0.2f),
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = "✨ " + (tr(language, "RÜCKBLICK $currentYear", "$currentYear მიმოხილვა", "$currentYear 年度回顾", "$currentYear REVIEW", "BILAN $currentYear")),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = bannerFg,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = tr(language, "Dein Jahresrückblick $currentYear", "თქვენი $currentYear ამბავი", "你的 $currentYear 年度故事", "Your $currentYear Story", "Votre bilan $currentYear"),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = bannerFg,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = tr(language, "Highlights, Statistiken & Star-Gewohnheiten entdecken", "აღმოაჩინეთ თქვენი მაჩვენებლები, სტატისტიკა და ვარსკვლავების ჩვევები", "探索你的高光时刻、数据统计与明星习惯", "Discover your highlights, stats & star habits", "Découvrez vos temps forts, stats et habitudes phares"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isEInk) TextSecondary else Color.White.copy(alpha = 0.85f)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Button(
                                onClick = { selectedReviewYear = currentYear },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isEInk) Color(0xFF111115) else Color.White,
                                    contentColor = if (isEInk) Color.White else accentColor
                                ),
                                shape = RoundedCornerShape(12.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = if (isEInk) 0.dp else 2.dp)
                            ) {
                                val btnTextColor = if (isEInk) Color.White else accentColor
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Play",
                                    tint = btnTextColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = tr(language, "Starten", "თამაში", "开始体验", "Play", "Lancer"),
                                    fontWeight = FontWeight.Bold,
                                    color = btnTextColor
                                )
                            }
                        }
                    }
                }
            }
            }

            // 1. Overall Account Strength Gauge
            item(key = "overall_strength") {
                var hasAnimatedStatsStrength by rememberSaveable { mutableStateOf(false) }
                val animStrength = remember { Animatable(if (hasAnimatedStatsStrength) strength.toFloat() else 0f) }

                LaunchedEffect(strength, isEInk) {
                    if (isEInk) {
                        animStrength.snapTo(strength.toFloat())
                        hasAnimatedStatsStrength = true
                    } else if (!hasAnimatedStatsStrength) {
                        animStrength.snapTo(0f)
                        animStrength.animateTo(
                            targetValue = strength.toFloat(),
                            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
                        )
                        hasAnimatedStatsStrength = true
                    } else {
                        animStrength.animateTo(
                            targetValue = strength.toFloat(),
                            animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                        )
                    }
                }
                val animatedStrength = animStrength.value
                val ringColor = remember(strength) {
                    when {
                        strength < 35 -> HabitRed
                        strength < 70 -> HabitYellow
                        else -> SuccessGreen
                    }
                }

                val cardBorderColor = if (isEInk) Color(0xFF111115) else ringColor.copy(alpha = 0.85f)
                val cardBorderWidth = 2.dp

                Card(
                    colors = CardDefaults.cardColors(containerColor = AppCard),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(cardBorderWidth, cardBorderColor, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Title and info button above the semi-circle gauge
                        val effectiveBadgeAccent = if (isEInk) Color(0xFF111115) else accentColor
                        val effectiveRingColor = if (isEInk) Color(0xFF111115) else ringColor
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(effectiveBadgeAccent.copy(alpha = if (isEInk) 0.12f else 0.18f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_trending_up),
                                        contentDescription = "Strength",
                                        tint = effectiveBadgeAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = tr(language, "GESAMT-STÄRKE", "საერთო სიძლიერე", "综合稳固度", "OVERALL STRENGTH", "FORCE GLOBALE"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                InfoIconButton(
                                    title = tr(language, "Gesamt-Stärke Score", "სიძლიერის საერთო ქულა", "综合稳固度评分", "Overall Strength Score", "Score de force globale"),
                                    explanation = tr(
                                        language,
                                        "Der Durchschnitt der Stärke-Scores (0-100) all deiner aktiven Gewohnheiten. Der Score jeder Gewohnheit basiert auf den letzten 30 Tagen, wobei jüngere Einträge leicht höher gewichtet werden und heute noch ausstehende Aufgaben den Score nicht reduzieren.",
                                        "ყველა აქტიური ჩვევის სიძლიერის საშუალო ქულა (0-100). თითოეული ჩვევის ქულა ეფუძნება ბოლო 30 დღეს. დღევანდელი მომლოდინე დავალებები არ ამცირებს ქულას.",
                                        "所有活跃习惯的平均强度得分（0-100）。每个习惯的得分基于过去30天。今天待办的任务不会降低得分。",
                                        "The average strength score (0-100) of all your active habits. Each habit's score is based on the last 30 days, with recent entries weighted slightly higher. Pending tasks for today do not reduce the score.",
                                        "La moyenne des scores de force (0-100) de toutes vos habitudes actives sur les 30 derniers jours. Les tâches en attente aujourd'hui ne réduisent pas le score."
                                    ),
                                    onClick = { t, e -> activeExplanation = t to e },
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(155.dp)
                                .padding(top = 4.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            val sweepHalfVal = (animatedStrength / 100f) * 180f
                            Canvas(
                                modifier = Modifier
                                    .width(290.dp)
                                    .height(150.dp)
                            ) {
                                val strokeWidth = 18.dp.toPx()
                                val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
                                val arcSize = Size(size.width - strokeWidth, (size.height * 2) - strokeWidth)

                                drawArc(
                                    color = ProgressTrack,
                                    startAngle = 180f,
                                    sweepAngle = 180f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = stroke
                                )

                                if (sweepHalfVal > 0f) {
                                    drawArc(
                                        color = effectiveRingColor,
                                        startAngle = 180f,
                                        sweepAngle = sweepHalfVal,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = stroke
                                    )
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(bottom = 8.dp)
                            ) {
                                Text(
                                    text = "${animatedStrength.toInt()}",
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary
                                )
                                val strLabel = getStrengthLabel(strength, language)
                                if (strLabel.isNotBlank()) {
                                    Text(
                                        text = strLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = effectiveRingColor
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Account Streaks (Current Streak & Best Streak)
            item(key = "overall_account_streaks_grid") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OverallPerfectDaysCard(
                        perfectDaysStats = perfectDaysStats,
                        language = language,
                        accentColor = accentColor,
                        onInfoClick = { t, e -> activeExplanation = t to e }
                    )
                }
            }
            // 3. Activity Heatmap Card
            item(key = "overall_calendar") {
                OverallActivityHeatmapCard(
                    language = language,
                    viewModel = viewModel,
                    heatmapYearGridData = heatmapYearGridData,
                    heatmapYearMonthLabels = heatmapYearMonthLabels,
                    activeCell = activeCell,
                    formattedDate = formattedDate,
                    firstHabitDateStr = firstHabitDateStr,
                    allDailyNotes = allDailyNotes,
                    accentColor = accentColor,
                    onNavigateToToday = onNavigateToToday,
                    onExplanationClick = { t, e -> activeExplanation = t to e }
                )
            }

            // 4. Focus Highlights
            item(key = "overall_focus_highlights") {
                OverallFocusHighlightsCard(
                    habitsWithStats = habitsWithStats,
                    language = language,
                    onExplanationClick = { t, e -> activeExplanation = t to e }
                )
            }
            // 5. Overall Success Rate Card (Donut Chart + Timeframe Switcher Tabs)
            item(key = "overall_success_rate") {
                var selectedTimeframeIndex by rememberSaveable { mutableIntStateOf(0) }
                val overallStats = remember(allHabits, allLogs, selectedTimeframeIndex) {
                    calculateOverallSuccessStats(allHabits, allLogs, selectedTimeframeIndex)
                }

                SuccessRateCard(
                    title = tr(language, "Gesamt-Erfolgsquote", "საერთო წარმატების მაჩვენებელი", "综合成功率", "Overall Success Rate", "Taux de réussite global"),
                    doneCount = overallStats.doneCount,
                    missedCount = overallStats.missedCount,
                    skippedCount = overallStats.skippedCount,
                    pendingCount = overallStats.pendingCount,
                    language = language,
                    infoTitle = tr(language, "Gesamt-Erfolgsquote", "საერთო წარმატების მაჩვენებელი", "综合成功率", "Overall Success Rate", "Taux de réussite global"),
                    infoExplanation = tr(
                        language,
                        "Aufschlüsselung aller gewerteten Gewohnheitstage nach Status (Erreicht, Gescheitert, Skipped/Pausiert, Ausstehend). Leere Ruhetage (Mond) nach erreichtem Wochen-/Periodenziel und offene Puffer-Tage werden nicht als gescheitert gezählt.",
                        "შეფასებული დღეების დაყოფა სტატუსის მიხედვით (შესრულებული, ვერ მოხერხდა, გამოტოვებული, მომლოდინე). მიზნის მიღწევის შემდეგ დასვენების დღეები (მთვარე) არ ითვლება გაცდენილად.",
                        "按状态统计所有计入评估的习惯日期（已完成、未达成、已跳过、待完成）。周期达标后的休息日（月亮）和缓冲日不会计为未达成。",
                        "Breakdown of evaluated scheduled days by status (Done, Missed, Skipped/Paused, Pending). Empty rest days (moon) after reaching a periodic goal and open buffer days are never counted as Missed.",
                        "Répartition des jours évalués par statut (Terminé, Échoué, Ignoré, En attente). Les jours de repos (lune) après un objectif périodique atteint et les jours tampons ne comptent pas comme Échoué."
                    ),
                    onInfoClick = { t, e -> activeExplanation = t to e },
                    showTimeframeSelector = true,
                    selectedTimeframeIndex = selectedTimeframeIndex,
                    accentColor = accentColor,
                    onTimeframeSelected = { selectedTimeframeIndex = it }
                )
            }

            // 6. Overall Score Trend Card (Line Chart)
            item(key = "overall_score_trend") {
                OverallScoreTrendCard(
                    allHabits = allHabits,
                    allLogs = allLogs,
                    language = language,
                    accentColor = accentColor,
                    onInfoClick = { t, e -> activeExplanation = t to e }
                )
            }

            // 7. Overall Volume Progression Card (Bar Chart)
            item(key = "overall_volume_progression") {
                OverallVolumeProgressionCard(
                    allHabits = allHabits,
                    allLogs = allLogs,
                    language = language,
                    accentColor = accentColor,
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
                title = tr(language, "Rückblicke & Berichte", "მიმოხილვები და ანგარიშები", "回顾与报告", "Reviews & Reports", "Bilans & Rapports"),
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
                    """Les bilans résument la progression de vos habitudes.

• Ils se débloquent le 1er jour du mois ou de l'année suivante.
• Le score correspond à la moyenne de la force de toutes vos habitudes à ce moment-là.
• Vous pouvez activer les bilans mensuels et annuels séparément dans les paramètres."""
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
                    text = tr(language, "Gesamt-Statistiken", "საერთო სტატისტიკა", "综合统计", "Overall Statistics", "Statistiques globales"),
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

