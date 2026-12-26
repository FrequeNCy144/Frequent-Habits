package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.SmartInsight
import com.example.SmartInsightEngine
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.data.HabitStatModel
import com.example.data.PendingCatchUpSummary
import com.example.data.PendingWindowPreferences
import com.example.data.PerfectDaysStats
import com.example.ui.theme.AppBg
import com.example.ui.theme.LocalEInkMode
import java.util.Calendar

@Suppress("UNUSED_PARAMETER")
@Composable
fun SmartInsightCard(
    language: String,
    userName: String,
    todayDateString: String,
    smartInsightDismissedDate: String,
    onDismiss: (String) -> Unit,
    perfectDaysStats: PerfectDaysStats,
    habitsWithStats: List<HabitStatModel>,
    allLogs: List<HabitLog>,
    allHabits: List<Habit>,
    dismissedReviews: Set<String> = emptySet(),
    pendingCatchUpSummary: PendingCatchUpSummary = PendingCatchUpSummary(),
    catchUpInsightsEnabled: Boolean = true,
    onDismissReview: (String) -> Unit = {},
    onOpenMonthlyReview: (Int, Int) -> Unit = { _, _ -> },
    onOpenYearlyReview: (Int) -> Unit = {},
    onOpenCatchUp: () -> Unit = {}
) {
    val context = LocalContext.current
    val isEInk = LocalEInkMode.current
    val isLightMode = !isEInk && AppBg.red > 0.5f

    val pendingDaysCount = remember(pendingCatchUpSummary) {
        pendingCatchUpSummary.pastEntries.map { it.dateStr }.distinct().size
    }

    val pendingWindowDays = PendingWindowPreferences.getWindowDays(context)
    val isEvening = Calendar.getInstance().get(Calendar.HOUR_OF_DAY) >= 18
    val allowStrictToday = pendingWindowDays == 1 && isEvening

    val hasUrgentCatchUp = catchUpInsightsEnabled && (
        (pendingCatchUpSummary.pastPendingCount > 0 && (pendingCatchUpSummary.minDaysUntilExpiry ?: Int.MAX_VALUE) <= 2) ||
            (allowStrictToday && pendingCatchUpSummary.todayPendingCount > 0)
        )

    if (!SmartInsightEngine.hasUnlockedSmartInsights(allLogs) && !hasUrgentCatchUp) {
        return
    }

    var dismissedIdsInSession by remember(todayDateString) { mutableStateOf(emptySet<String>()) }

    val prioritizedInsights = remember(
        allLogs,
        allHabits,
        habitsWithStats,
        perfectDaysStats,
        language,
        userName,
        todayDateString,
        dismissedReviews,
        pendingCatchUpSummary.pastPendingCount,
        pendingCatchUpSummary.todayPendingCount,
        pendingCatchUpSummary.minDaysUntilExpiry,
        pendingDaysCount,
        catchUpInsightsEnabled,
        allowStrictToday
    ) {
        val raw = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = allHabits,
            allLogs = allLogs,
            language = language,
            userName = userName,
            todayDateString = todayDateString,
            currentStreak = perfectDaysStats.currentStreak,
            completionRate = perfectDaysStats.totalCompletionRate,
            dismissedReviews = dismissedReviews,
            checkCooldowns = true,
            pendingCatchUpCount = pendingCatchUpSummary.pastPendingCount,
            pendingCatchUpDaysCount = pendingDaysCount,
            pendingMinDaysUntilExpiry = pendingCatchUpSummary.minDaysUntilExpiry,
            includeCatchUpInsight = catchUpInsightsEnabled,
            longestStreak = perfectDaysStats.perfectDaysStreak,
            pendingTodayCount = pendingCatchUpSummary.todayPendingCount,
            allowStrictSameDayCatchUp = allowStrictToday
        )
        SmartInsightEngine.prioritizeInsights(raw, todayDateString)
    }

    val visibleQueue = remember(prioritizedInsights, dismissedIdsInSession, todayDateString) {
        prioritizedInsights.filter { insight ->
            insight.id !in dismissedIdsInSession &&
                !SmartInsightEngine.isInsightDismissed(context, insight, todayDateString)
        }
    }

    val activeInsight = visibleQueue.firstOrNull()
    var lastRenderedInsight by remember { mutableStateOf<SmartInsight?>(null) }
    if (activeInsight != null) {
        lastRenderedInsight = activeInsight
    }
    val cardToDisplay = activeInsight ?: lastRenderedInsight ?: return

    LaunchedEffect(activeInsight?.id, todayDateString) {
        if (activeInsight != null) {
            SmartInsightEngine.recordInsightShown(context, activeInsight, todayDateString)
        }
    }

    val stackDepth = visibleQueue.size
    val targetBottomPeekSpace = when {
        stackDepth >= 3 -> 14.dp
        stackDepth == 2 -> 7.dp
        else -> 0.dp
    }
    val bottomPeekSpace by animateDpAsState(
        targetValue = targetBottomPeekSpace,
        animationSpec = tween(durationMillis = if (isEInk) 0 else 220, easing = LinearOutSlowInEasing),
        label = "SmartInsightPeekSpace"
    )

    val dismissSingleInsight: (SmartInsight) -> Unit = { insight ->
        SmartInsightEngine.dismissInsight(context, insight, todayDateString)
        dismissedIdsInSession = dismissedIdsInSession + insight.id
        if (insight.isReviewPrompt) {
            val key = if (insight.reviewMonth == null) {
                "yearly_${insight.reviewYear}"
            } else {
                "monthly_${insight.reviewYear}_${insight.reviewMonth}"
            }
            onDismissReview(key)
        }
    }

    val resolveCtaClick: (SmartInsight) -> (() -> Unit)? = { insight ->
        when {
            insight.isReviewPrompt -> {
                {
                    if (insight.reviewMonth != null && insight.reviewYear != null) {
                        dismissSingleInsight(insight)
                        onOpenMonthlyReview(insight.reviewYear, insight.reviewMonth)
                    } else if (insight.reviewYear != null) {
                        dismissSingleInsight(insight)
                        onOpenYearlyReview(insight.reviewYear)
                    }
                }
            }
            insight.isCatchUpPrompt && insight.id != "STRICT_TODAY_REMINDER" -> onOpenCatchUp
            else -> null
        }
    }

    var enableEnterAnimation by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(450L)
        enableEnterAnimation = true
    }

    AnimatedVisibility(
        visible = activeInsight != null,
        enter = if (isEInk || !enableEnterAnimation) EnterTransition.None else {
            expandVertically(animationSpec = tween(260, easing = LinearOutSlowInEasing)) +
                fadeIn(animationSpec = tween(240))
        },
        exit = if (isEInk) ExitTransition.None else {
            shrinkVertically(animationSpec = tween(240, easing = LinearOutSlowInEasing)) +
                fadeOut(animationSpec = tween(180))
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 10.dp + bottomPeekSpace)
        ) {
            // Subtle third backing card when 3+ insights are queued in stack
            if (stackDepth >= 3) {
                val thirdAccent = insightAccentColor(visibleQueue[2], isEInk, isLightMode)
                PeekingStackCard(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(horizontal = 18.dp)
                        .offset(y = 14.dp),
                    accentColor = thirdAccent,
                    isEInk = isEInk,
                    isLightMode = isLightMode,
                    layerIndex = 2
                )
            }

            // Subtle second backing card when 2+ insights are queued in stack
            if (stackDepth >= 2) {
                val secondAccent = insightAccentColor(visibleQueue[1], isEInk, isLightMode)
                PeekingStackCard(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(horizontal = 9.dp)
                        .offset(y = 7.dp),
                    accentColor = secondAccent,
                    isEInk = isEInk,
                    isLightMode = isLightMode,
                    layerIndex = 1
                )
            }

            AnimatedContent(
                targetState = cardToDisplay,
                contentKey = { it.id },
                transitionSpec = {
                    if (isEInk) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        (fadeIn(tween(220, easing = LinearOutSlowInEasing)) +
                            slideInVertically(tween(220, easing = LinearOutSlowInEasing)) { it / 14 } +
                            scaleIn(initialScale = 0.97f, animationSpec = tween(220))) togetherWith
                            (slideOutHorizontally(tween(190, easing = LinearOutSlowInEasing)) { -it / 4 } +
                                fadeOut(tween(160)))
                    }
                },
                label = "SmartInsightStackTransition"
            ) { insight ->
                val iconColor = insightAccentColor(insight, isEInk, isLightMode)
                val insightIcon = insightIconPainter(insight)

                key(insight.id) {
                    SwipeableInsightContainer(
                        insightKey = insight.id,
                        isEInk = isEInk,
                        onSwipedDismiss = { dismissSingleInsight(insight) }
                    ) {
                        SmartInsightFrontCard(
                            insight = insight,
                            language = language,
                            iconPainter = insightIcon,
                            iconColor = iconColor,
                            isEInk = isEInk,
                            isLightMode = isLightMode,
                            stackTotalCount = stackDepth,
                            isTopCard = true,
                            onCtaClick = resolveCtaClick(insight),
                            onDismissClick = { dismissSingleInsight(insight) },
                            cardTestTag = "smart_insight_card"
                        )
                    }
                }
            }
        }
    }
}