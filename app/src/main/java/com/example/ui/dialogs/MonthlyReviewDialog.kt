package com.example.ui.dialogs

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlin.math.absoluteValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.LocalDarkMode
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.data.calculateMonthlyReviewData
import com.example.ui.HabitsViewModel
import com.example.ui.dialogs.review.*
import com.example.ui.theme.AppBg
import com.example.ui.theme.LocalEInkMode
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MonthlyReviewDialog(
    year: Int,
    month: Int,
    allHabits: List<Habit>,
    allLogs: List<HabitLog>,
    language: String,
    viewModel: HabitsViewModel,
    onDismiss: () -> Unit
) {
    val pendingWindowDays = viewModel.pendingWindowDays.collectAsStateWithLifecycle().value
    val todayDateString = viewModel.todayDateString.collectAsStateWithLifecycle().value
    val accentColor = viewModel.accentColor.collectAsStateWithLifecycle().value
    val allMilestoneRewards = viewModel.allMilestoneRewards.collectAsStateWithLifecycle().value
    val isEInk = LocalEInkMode.current
    val isDarkMode = LocalDarkMode.current
    val accent = accentColor

    ReviewSystemBarsEffect(isEInk = isEInk)

    BackHandler {
        onDismiss()
    }

    val reviewData = remember(year, month, allHabits, allLogs, allMilestoneRewards, language, pendingWindowDays, todayDateString) {
        calculateMonthlyReviewData(
            year = year,
            month = month,
            allHabits = allHabits,
            allLogs = allLogs,
            allMilestoneRewards = allMilestoneRewards,
            language = language,
            pendingWindowDays = pendingWindowDays,
            todayOverrideStr = todayDateString
        )
    }
    val pageCount = 7
    val pagerState = rememberPagerState(pageCount = { pageCount })
    val coroutineScope = rememberCoroutineScope()

    val (primaryGlow, deepMid, deepBase) = if (!isDarkMode && !isEInk) {
        when (pagerState.currentPage) {
            0 -> Triple(accent.copy(alpha = 0.22f), Color(0xFFEEF2FF), Color(0xFFF8FAFC))
            1 -> Triple(Color(0xFF059669).copy(alpha = 0.20f), Color(0xFFECFDF5), Color(0xFFF8FAFC))
            2 -> Triple(Color(0xFF7C3AED).copy(alpha = 0.22f), Color(0xFFF5F3FF), Color(0xFFF8FAFC))
            3 -> Triple(Color(0xFFD97706).copy(alpha = 0.20f), Color(0xFFFFFBEB), Color(0xFFF8FAFC))
            4 -> Triple(Color(0xFFF59E0B).copy(alpha = 0.22f), Color(0xFFFEF3C7), Color(0xFFF8FAFC))
            5 -> Triple(Color(0xFF4F46E5).copy(alpha = 0.20f), Color(0xFFEEF2FF), Color(0xFFF8FAFC))
            else -> Triple(Color(0xFF2563EB).copy(alpha = 0.20f), Color(0xFFEFF6FF), Color(0xFFF8FAFC))
        }
    } else {
        when (pagerState.currentPage) {
            0 -> Triple(accent.copy(alpha = 0.50f), Color(0xFF1E1B4B), Color(0xFF0B1120))
            1 -> Triple(Color(0xFF059669).copy(alpha = 0.45f), Color(0xFF064E3B), Color(0xFF062820))
            2 -> Triple(Color(0xFF7C3AED).copy(alpha = 0.50f), Color(0xFF3B0764), Color(0xFF0F172A))
            3 -> Triple(Color(0xFFD97706).copy(alpha = 0.45f), Color(0xFF451A03), Color(0xFF18181B))
            4 -> Triple(Color(0xFFF59E0B).copy(alpha = 0.50f), Color(0xFF78350F), Color(0xFF1C1917))
            5 -> Triple(Color(0xFF4F46E5).copy(alpha = 0.50f), Color(0xFF1E1B4B), Color(0xFF0B1120))
            else -> Triple(Color(0xFF2563EB).copy(alpha = 0.50f), Color(0xFF1E3A8A), Color(0xFF090D16))
        }
    }

    val animPrimaryGlow by animateColorAsState(primaryGlow, animationSpec = tween(400), label = "monthlyGlow")
    val animDeepMid by animateColorAsState(deepMid, animationSpec = tween(400), label = "monthlyMid")
    val animDeepBase by animateColorAsState(deepBase, animationSpec = tween(400), label = "monthlyBase")

    val gradientColors = when {
        isEInk -> listOf(AppBg, AppBg)
        !isDarkMode -> listOf(
            Color(0xFFF8FAFC),
            animPrimaryGlow,
            animDeepMid,
            animDeepBase,
            Color(0xFFF8FAFC)
        )
        else -> listOf(
            Color(0xFF070B14).copy(alpha = 0.65f),
            animPrimaryGlow,
            animDeepMid,
            animDeepBase,
            Color(0xFF070B14).copy(alpha = 0.50f)
        )
    }

    val baseBgColor = when {
        isEInk -> AppBg
        !isDarkMode -> Color(0xFFF8FAFC)
        else -> Color(0xFF070B14)
    }

    // Rendered directly in the host Activity's edge-to-edge Window so gradient fills seamlessly
    // behind the status bar/cutout and WindowInsets.safeDrawing keeps the bottom action bar visible.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(50f)
            .background(baseBgColor)
            .background(Brush.verticalGradient(gradientColors))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("monthly_review_overlay"),
        contentAlignment = Alignment.TopCenter
    ) {
        val waveAccent = when (pagerState.currentPage) {
            0 -> accent
            1 -> Color(0xFF059669)
            2 -> Color(0xFF7C3AED)
            3 -> Color(0xFFD97706)
            4 -> Color(0xFFF59E0B)
            5 -> Color(0xFF4F46E5)
            else -> Color(0xFF2563EB)
        }
        val animWaveAccent by animateColorAsState(waveAccent, animationSpec = tween(420), label = "monthlyWaveAccent")
        val waveSecondary = if (!isDarkMode && !isEInk) Color(0xFF6366F1) else Color(0xFF60A5FA)

        FrequencyReviewBackgroundWaves(
            accentColor = animWaveAccent,
            secondaryColor = waveSecondary,
            pageOffset = pagerState.currentPage + pagerState.currentPageOffsetFraction
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            ReviewDialogTopBar(
                currentPage = pagerState.currentPage,
                pageCount = pageCount,
                language = language,
                onJumpToPage = { idx ->
                    coroutineScope.launch { pagerState.animateScrollToPage(idx) }
                },
                onDismiss = onDismiss,
                accentColor = accentColor
            )

            Spacer(modifier = Modifier.height(4.dp))

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (!isEInk) {
                                val scale = 1f - (pageOffset * 0.055f)
                                scaleX = scale
                                scaleY = scale
                                alpha = 1f - (pageOffset * 0.35f)
                            }
                        }
                ) {
                    when (page) {
                        0 -> MonthlyReviewCoverSlide(year, month, language, reviewData)
                        1 -> MonthlyReviewVolumeSlide(year, month, language, reviewData)
                        2 -> MonthlyReviewMVPSlide(year, month, language, reviewData)
                        3 -> MonthlyReviewFocusSlide(year, month, language, reviewData)
                        4 -> MonthlyReviewAwardsSlide(year, month, language, reviewData.unlockedAwards, isActive = pagerState.currentPage == 4)
                        5 -> TimeCapsuleSlide("MONTHLY", year, month, language, viewModel, isActive = pagerState.currentPage == 5)
                        else -> MonthlyReviewSummarySlide(year, month, language, reviewData, onDismiss, accentColor = accentColor)
                    }
                }
            }

            ReviewDialogBottomBar(
                currentPage = pagerState.currentPage,
                pageCount = pageCount,
                language = language,
                onPrevious = {
                    if (pagerState.currentPage > 0) {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                        }
                    }
                },
                onNextOrFinish = {
                    if (pagerState.currentPage == pageCount - 1) {
                        onDismiss()
                    } else {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                accentColor = accentColor
            )
        }
    }
}
