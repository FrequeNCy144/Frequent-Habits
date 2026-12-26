package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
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
    val allMilestoneRewards by viewModel.allMilestoneRewards.collectAsStateWithLifecycle()
    val allDailyNotes by viewModel.allDailyNotes.collectAsStateWithLifecycle()
    val accentColorName by viewModel.accentColorName.collectAsStateWithLifecycle()
    val accentColor = remember(accentColorName) { HabitIconMapping.getColor(accentColorName) }
    val isEInk = LocalEInkMode.current

    val heatmapYearGridData by viewModel.heatmapYearGridData.collectAsStateWithLifecycle()
    val heatmapYearMonthLabels by viewModel.heatmapYearMonthLabels.collectAsStateWithLifecycle()

    val activeCell by viewModel.activeHeatmapCell.collectAsStateWithLifecycle()
    val formattedDate by viewModel.formattedActiveCellDate.collectAsStateWithLifecycle()
    val firstHabitDateStr by viewModel.firstHabitDateStr.collectAsStateWithLifecycle()
    val pendingWindowDays by viewModel.pendingWindowDays.collectAsStateWithLifecycle()
    val pendingCatchUpSummary by viewModel.pendingCatchUpSummary.collectAsStateWithLifecycle()
    val pauseCreditState by viewModel.pauseCreditState.collectAsStateWithLifecycle()
    val todayDateString by viewModel.todayDateString.collectAsStateWithLifecycle()
    val overallCalendarData by viewModel.overallCalendarData.collectAsStateWithLifecycle()

    var activeExplanation by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showCatchUpSheet by remember { mutableStateOf(false) }
    var showReviewArchive by remember { mutableStateOf(false) }
    var showReviewExplanation by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val isNYReviewWindow = remember { isNewYearReviewPeriod(context) }

    val currentYear = remember(todayDateString) {
        try { java.time.LocalDate.parse(todayDateString).year } catch (_: Exception) { EffectiveDateHelper.today(context).year }
    }
    val bannerReviewYear = remember(todayDateString) {
        val d = try { java.time.LocalDate.parse(todayDateString) } catch (_: Exception) { EffectiveDateHelper.today(context) }
        if (d.monthValue == 1) d.year - 1 else d.year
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

    val palette = rememberFrequencyPalette(accentColor)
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
                    isEInk = palette.isEInk,
                    extraFade = 68.dp
                )
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = topSafePadding + 84.dp, bottom = 140.dp)
        ) {
            // Yearly Review Banner (Shown strictly during New Year period when logs exist for that year)
            if (isNYReviewWindow && (availableYears.contains(bannerReviewYear) || allLogs.any { it.date.startsWith("$bannerReviewYear-") })) {
                item(key = "yearly_review_banner") {
                    OverallReviewBannerCard(
                        currentYear = bannerReviewYear,
                        language = language,
                        accentColor = accentColor,
                        onStartReview = { viewModel.setDeepLinkReviewYear(bannerReviewYear) }
                    )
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

                val cardBorderColor = ringColor.copy(alpha = if (isEInk) 0.72f else 0.78f)
                val cardBorderWidth = 1.5.dp

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .frequencyCardSurface(
                            palette = palette,
                            shape = FrequencyShapes.HeroCardShape,
                            borderColor = cardBorderColor,
                            borderWidth = cardBorderWidth
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Title and info button above the semi-circle gauge
                        val effectiveBadgeAccent = accentColor
                        val effectiveRingColor = if (isEInk && strength in 35..69) Color(0xFFD97706) else ringColor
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
                                        .size(30.dp)
                                        .background(effectiveBadgeAccent.copy(alpha = if (isEInk) 0.12f else 0.16f), CircleShape)
                                        .border(
                                            1.dp,
                                            effectiveBadgeAccent.copy(alpha = if (isEInk) 0.60f else 0.30f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_trending_up),
                                        contentDescription = "Strength",
                                        tint = effectiveBadgeAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = tr(language, "GESAMT-STÄRKE", "საერთო სიძლიერე", "综合稳固度", "OVERALL STRENGTH", "FORCE GLOBALE"),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.85.sp,
                                    color = palette.mutedMeta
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
                            val trackColor = if (isEInk) Color(0xFFE4E4E7) else palette.elevatedBg
                            Canvas(
                                modifier = Modifier
                                    .width(290.dp)
                                    .height(150.dp)
                            ) {
                                val strokeWidth = 17.dp.toPx()
                                val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                val arcRadius = minOf((size.width - strokeWidth) / 2f, size.height - strokeWidth / 2f)
                                val arcCenter = Offset(size.width / 2f, strokeWidth / 2f + arcRadius)
                                val topLeft = Offset(arcCenter.x - arcRadius, arcCenter.y - arcRadius)
                                val arcSize = Size(arcRadius * 2f, arcRadius * 2f)

                                // Instrument tick marks along inside curve
                                val tickInnerR = arcRadius - strokeWidth * 0.92f
                                val tickOuterR = arcRadius - strokeWidth * 0.65f
                                val tickCount = 12
                                for (i in 0..tickCount) {
                                    val angleRad = PI + (i.toFloat() / tickCount.toFloat()) * PI
                                    val p1 = Offset(
                                        arcCenter.x + cos(angleRad).toFloat() * tickInnerR,
                                        arcCenter.y + sin(angleRad).toFloat() * tickInnerR
                                    )
                                    val p2 = Offset(
                                        arcCenter.x + cos(angleRad).toFloat() * tickOuterR,
                                        arcCenter.y + sin(angleRad).toFloat() * tickOuterR
                                    )
                                    val isMajor = i % 3 == 0
                                    drawLine(
                                        color = if (isEInk) Color(0xFF111115).copy(alpha = if (isMajor) 0.5f else 0.22f)
                                        else palette.border.copy(alpha = if (isMajor) 0.75f else 0.38f),
                                        start = p1,
                                        end = p2,
                                        strokeWidth = if (isMajor) 1.5.dp.toPx() else 1.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }

                                drawArc(
                                    color = trackColor,
                                    startAngle = 180f,
                                    sweepAngle = 180f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = stroke
                                )
                                drawArc(
                                    color = if (isEInk) Color(0xFF111115).copy(alpha = 0.25f) else palette.borderSubtle,
                                    startAngle = 180f,
                                    sweepAngle = 180f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
                                )

                                if (sweepHalfVal > 0f) {
                                    if (!isEInk) {
                                        drawArc(
                                            color = effectiveRingColor.copy(alpha = 0.26f),
                                            startAngle = 180f,
                                            sweepAngle = sweepHalfVal,
                                            useCenter = false,
                                            topLeft = topLeft,
                                            size = arcSize,
                                            style = Stroke(width = strokeWidth + 8.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                    drawArc(
                                        brush = if (isEInk) {
                                            Brush.horizontalGradient(listOf(effectiveRingColor, effectiveRingColor))
                                        } else {
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    effectiveRingColor.copy(alpha = 0.85f),
                                                    effectiveRingColor,
                                                    lerp(effectiveRingColor, Color.White, 0.28f)
                                                )
                                            )
                                        },
                                        startAngle = 180f,
                                        sweepAngle = sweepHalfVal,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = stroke
                                    )
                                    if (!isEInk) {
                                        val endRad = (180.0 + sweepHalfVal.toDouble()) * (PI / 180.0)
                                        val tipCenter = Offset(
                                            arcCenter.x + cos(endRad).toFloat() * arcRadius,
                                            arcCenter.y + sin(endRad).toFloat() * arcRadius
                                        )
                                        drawCircle(
                                            color = lerp(effectiveRingColor, Color.White, 0.65f),
                                            radius = strokeWidth * 0.26f,
                                            center = tipCenter
                                        )
                                    }
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(bottom = 8.dp)
                            ) {
                                Text(
                                    text = "${animatedStrength.toInt()}",
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 36.sp,
                                    letterSpacing = (-1.0).sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary
                                )
                                val strLabel = getStrengthLabel(strength, language)
                                if (strLabel.isNotBlank()) {
                                    Text(
                                        text = strLabel,
                                        fontFamily = FrequencyDisplayFontFamily,
                                        fontSize = 14.sp,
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
                        onPendingFlameClick = { showCatchUpSheet = true },
                        onInfoClick = { t, e -> activeExplanation = t to e }
                    )
                }
            }

            // 3. Activity Calendar History Card
            item(key = "overall_calendar") {
                OverallActivityHeatmapCard(
                    language = language,
                    viewModel = viewModel,
                    overallCalendarData = overallCalendarData,
                    todayDateString = todayDateString,
                    firstHabitDateStr = firstHabitDateStr,
                    allDailyNotes = allDailyNotes,
                    pendingPastDates = remember(pendingCatchUpSummary) { pendingCatchUpSummary.pastEntries.map { it.dateStr }.toSet() },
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
                    accentColor = accentColor,
                    onExplanationClick = { t, e -> activeExplanation = t to e }
                )
            }
            // 5. Overall Success Rate Card (Donut Chart + Timeframe Switcher Tabs)
            item(key = "overall_success_rate") {
                var selectedTimeframeIndex by rememberSaveable { mutableIntStateOf(0) }
                val overallStats = remember(allHabits, allLogs, selectedTimeframeIndex, pendingWindowDays, todayDateString) {
                    calculateOverallSuccessStats(allHabits, allLogs, selectedTimeframeIndex, pendingWindowDays, todayDateString)
                }
                val hasPeriodicOrRest = remember(overallStats.restCount) {
                    overallStats.restCount > 0
                }

                SuccessRateCard(
                    title = tr(language, "Gesamt-Erfolgsquote", "საერთო წარმატების მაჩვენებელი", "综合成功率", "Overall Success Rate", "Taux de réussite global"),
                    doneCount = overallStats.doneCount,
                    missedCount = overallStats.missedCount,
                    skippedCount = overallStats.skippedCount,
                    restCount = overallStats.restCount,
                    language = language,
                    infoTitle = tr(language, "Gesamt-Erfolgsquote", "საერთო წარმატების მაჩვენებელი", "综合成功率", "Overall Success Rate", "Taux de réussite global"),
                    infoExplanation = if (hasPeriodicOrRest) {
                        tr(
                            language,
                            "Aufschlüsselung der gewerteten Gewohnheitstage nach Status (Erreicht, Gescheitert, Skipped/Pausiert, Ruhetag).\n\nDer Prozentwert in der Mitte berechnet sich rein aus abgeschlossenen Tagen (Erreicht / (Erreicht + Gescheitert)). Noch offene Tage im Nachholfenster siehst du direkt an den gelben Tageskreisen im Zeitstrahl sowie über die gestrichelte Flamme.",
                            "შეფასებული დღეების დაყოფა სტატუსის მიხედვით (შესრულებული, ვერ მოხერხდა, გამოტოვებული, დასვენება).\n\nცენტრალური პროცენტი ითვლება დასრულებული დღეებიდან (შესრულებული / (შესრულებული + ვერ მოხერხდა)). ღია დღეები ჩანს ზედა ყვითელ რგოლებზე ან წყვეტილ ცეცხლზე დაჭერით.",
                            "按状态统计已评估的习惯天数（完成、未达成、跳过、休息日）。\n\n中心百分比仅基于已结算天数计算（完成 / (完成 + 未达成)）。待补录的开放天数可直接查看顶部黄色时间轴圆圈或点击虚线火焰。",
                            "Breakdown of evaluated habit days by status (Done, Missed, Skipped/Paused, Rest).\n\nThe center percentage is computed solely from settled days (Done / (Done + Missed)). Still-open days inside the catch-up window are shown by the yellow timeline rings and the dashed flame.",
                            "Répartition des jours évalués par statut (Terminé, Échoué, Ignoré, Repos).\n\nLe pourcentage central est calculé uniquement sur les jours clôturés (Terminé / (Terminé + Échoué)). Les jours ouverts apparaissent sur les anneaux jaunes et via la flamme pointillée."
                        )
                    } else {
                        tr(
                            language,
                            "Aufschlüsselung der gewerteten Gewohnheitstage nach Status (Erreicht, Gescheitert, Skipped/Pausiert).\n\nDer Prozentwert in der Mitte berechnet sich rein aus abgeschlossenen Tagen (Erreicht / (Erreicht + Gescheitert)). Noch offene Tage im Nachholfenster siehst du direkt an den gelben Tageskreisen im Zeitstrahl sowie über die gestrichelte Flamme.",
                            "შეფასებული დღეების დაყოფა სტატუსის მიხედვით (შესრულებული, ვერ მოხერხდა, გამოტოვებული).\n\nცენტრალური პროცენტი ითვლება დასრულებული დღეებიდან (შესრულებული / (შესრულებული + ვერ მოხერხდა)). ღია დღეები ჩანს ზედა ყვითელ რგოლებზე ან წყვეტილ ცეცხლზე დაჭერით.",
                            "按状态统计已评估的习惯天数（完成、未达成、跳过）。\n\n中心百分比仅基于已结算天数计算（完成 / (完成 + 未达成)）。待补录的开放天数可直接查看顶部黄色时间轴圆圈或点击虚线火焰。",
                            "Breakdown of evaluated habit days by status (Done, Missed, Skipped/Paused).\n\nThe center percentage is computed solely from settled days (Done / (Done + Missed)). Still-open days inside the catch-up window are shown by the yellow timeline rings and the dashed flame.",
                            "Répartition des jours évalués par statut (Terminé, Échoué, Ignoré).\n\nLe pourcentage central est calculé uniquement sur les jours clôturés (Terminé / (Terminé + Échoué)). Les jours ouverts apparaissent sur les anneaux jaunes et via la flamme pointillée."
                        )
                    },
                    onInfoClick = { t, e -> activeExplanation = t to e },
                    showTimeframeSelector = true,
                    selectedTimeframeIndex = selectedTimeframeIndex,
                    accentColor = accentColor,
                    showRest = hasPeriodicOrRest,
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
                    onNavigateToToday()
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
                title = tr(language, "Gesamt-Statistiken", "საერთო სტატისტიკა", "综合统计", "Overall Statistics", "Statistiques globales"),
                accentColor = accentColor,
                leadingContent = {
                    ModernBackButton(onClick = onBack, accentColor = accentColor)
                },
                trailingContent = {
                    FrequencyIconButton(
                        onClick = { showReviewArchive = true },
                        accentColor = accentColor,
                        testTag = "btn_overall_review_archive"
                    ) { _ ->
                        Icon(
                            painter = painterResource(id = R.drawable.ic_sparkle),
                            contentDescription = tr(language, "Rückblicke", "მიმოხილვები", "回顾", "Reviews", "Bilans"),
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )
        }
    }
}

