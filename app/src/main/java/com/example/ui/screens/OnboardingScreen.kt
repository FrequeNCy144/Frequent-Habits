package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tr
import com.example.ui.*
import com.example.ui.screens.onboarding.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.util.lerp as floatLerp
import kotlin.math.abs

@Composable
fun OnboardingScreen(
    viewModel: HabitsViewModel,
    language: String,
    onFinish: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val totalSteps = 6
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalSteps })

    val accentColorName by viewModel.accentColorName.collectAsStateWithLifecycle()
    val accentColor = remember(accentColorName) { HabitIconMapping.getColor(accentColorName) }
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk

    val topSafePadding = WindowInsets.statusBars
        .union(WindowInsets.displayCutout)
        .asPaddingValues()
        .calculateTopPadding()

    BackHandler(enabled = pagerState.currentPage > 0) {
        coroutineScope.launch {
            pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .frequencyAmbientBackdrop(palette = palette, topInset = topSafePadding)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            // Top Bar with Centered Step Dots & Skip button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                // Centered Dot indicators (smoothly tracks pager drag & animated transitions)
                val pagePos = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                    .coerceIn(0f, (totalSteps - 1).toFloat())
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(totalSteps) { idx ->
                        val activeFraction = if (isEInk) {
                            if (pagerState.currentPage == idx) 1f else 0f
                        } else {
                            (1f - abs(pagePos - idx)).coerceIn(0f, 1f)
                        }
                        val isPassed = pagerState.currentPage > idx
                        val baseColor = when {
                            isPassed -> accentColor.copy(alpha = 0.45f)
                            else -> if (isEInk) Color(0xFFD1D5DB) else palette.border
                        }
                        val activeDotColor = if (isEInk) palette.accentLuminous else accentColor
                        val dotColor = if (isEInk) {
                            if (pagerState.currentPage == idx) activeDotColor else baseColor
                        } else {
                            lerp(baseColor, activeDotColor, activeFraction)
                        }
                        val dotWidth = androidx.compose.ui.unit.lerp(8.dp, 26.dp, activeFraction)
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }

                val showSkip = pagerState.currentPage < totalSteps - 1
                if (isEInk) {
                    if (showSkip) {
                        FrequencyTextButton(
                            text = tr(language, "Überspringen", "გამოტოვება", "跳过", "Skip", "Passer"),
                            onClick = onFinish,
                            accentColor = accentColor,
                            color = palette.mutedMeta,
                            modifier = Modifier.align(Alignment.CenterEnd),
                            testTag = "onboarding_skip_button"
                        )
                    }
                } else {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showSkip,
                        enter = fadeIn(tween(220)) + slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 3 },
                        exit = fadeOut(tween(180)) + slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { it / 3 },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        FrequencyTextButton(
                            text = tr(language, "Überspringen", "გამოტოვება", "跳过", "Skip", "Passer"),
                            onClick = onFinish,
                            accentColor = accentColor,
                            color = palette.mutedMeta,
                            testTag = "onboarding_skip_button"
                        )
                    }
                }
            }

            // Pager content with smooth parallax slide transition (disabled in E-Ink)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                userScrollEnabled = true
            ) { page ->
                val isActivePage = pagerState.currentPage == page
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (!isEInk) {
                                val pageOffset = ((pagerState.currentPage - page) +
                                    pagerState.currentPageOffsetFraction).coerceIn(-1f, 1f)
                                val absOffset = abs(pageOffset)
                                val eased = 1f - absOffset * absOffset * 0.55f
                                translationX = pageOffset * size.width * 0.14f
                                alpha = floatLerp(0.32f, 1f, 1f - absOffset)
                                val scale = floatLerp(0.94f, 1f, eased.coerceIn(0f, 1f))
                                scaleX = scale
                                scaleY = scale
                            }
                        }
                ) {
                    when (page) {
                        0 -> OnboardingStepWelcome(
                            language = language,
                            accentColor = accentColor,
                            isActivePage = isActivePage
                        )
                        1 -> OnboardingStepPersonalize(language = language, viewModel = viewModel)
                        2 -> OnboardingStepPersonalMessage(
                            accentColor = accentColor,
                            isActivePage = isActivePage
                        )
                        3 -> OnboardingStepGameMode(
                            language = language,
                            viewModel = viewModel,
                            isActivePage = isActivePage
                        )
                        4 -> OnboardingStepAndMuchMore(
                            language = language,
                            accentColor = accentColor,
                            isActivePage = isActivePage
                        )
                        5 -> OnboardingStepFinalLaunch(
                            language = language,
                            accentColor = accentColor,
                            isActivePage = isActivePage
                        )
                    }
                }
            }

            // Bottom Navigation Controls (Next / Start) - Full Width
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                val isLastPage = pagerState.currentPage == totalSteps - 1
                val goNext: () -> Unit = {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(
                            page = (pagerState.currentPage + 1).coerceAtMost(totalSteps - 1),
                            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
                        )
                    }
                }
                if (isEInk) {
                    if (!isLastPage) {
                        FrequencyPrimaryButton(
                            text = tr(language, "Weiter", "შემდეგი", "下一步", "Next", "Suivant"),
                            onClick = goNext,
                            accentColor = accentColor,
                            trailingIconVector = Icons.AutoMirrored.Filled.ArrowForward,
                            minHeight = 52.dp,
                            fontSize = 15.sp,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "onboarding_next_button"
                        )
                    } else {
                        FrequencyPrimaryButton(
                            text = tr(language, "Loslegen! 🚀", "დაწყება! 🚀", "开始使用！🚀", "Get Started! 🚀", "C'est parti ! 🚀"),
                            onClick = onFinish,
                            accentColor = accentColor,
                            minHeight = 52.dp,
                            fontSize = 16.sp,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "onboarding_finish_button"
                        )
                    }
                } else {
                    AnimatedContent(
                        targetState = isLastPage,
                        transitionSpec = {
                            val enter = fadeIn(tween(260, delayMillis = 60)) +
                                slideInVertically(tween(300, easing = FastOutSlowInEasing)) { it / 3 }
                            val exit = fadeOut(tween(180)) +
                                slideOutVertically(tween(220, easing = FastOutSlowInEasing)) { -it / 4 }
                            enter togetherWith exit
                        },
                        label = "onboarding_cta_transition"
                    ) { last ->
                        if (!last) {
                            FrequencyPrimaryButton(
                                text = tr(language, "Weiter", "შემდეგი", "下一步", "Next", "Suivant"),
                                onClick = goNext,
                                accentColor = accentColor,
                                trailingIconVector = Icons.AutoMirrored.Filled.ArrowForward,
                                minHeight = 52.dp,
                                fontSize = 15.sp,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "onboarding_next_button"
                            )
                        } else {
                            FrequencyPrimaryButton(
                                text = tr(language, "Loslegen! 🚀", "დაწყება! 🚀", "开始使用！🚀", "Get Started! 🚀", "C'est parti ! 🚀"),
                                onClick = onFinish,
                                accentColor = accentColor,
                                minHeight = 52.dp,
                                fontSize = 16.sp,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "onboarding_finish_button"
                            )
                        }
                    }
                }
            }
        }
    }
}
