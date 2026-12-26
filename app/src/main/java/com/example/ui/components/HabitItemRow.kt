package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.data.Habit
import com.example.ui.HabitIconMapping
import com.example.ui.components.habitrow.*
import com.example.ui.screens.today.rememberTodayFrequencyPalette
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HabitItemRow(
    modifier: Modifier = Modifier,
    habit: Habit,
    currentValue: Float,
    isCompleted: Boolean,
    isFailed: Boolean,
    isPaused: Boolean,
    hasLog: Boolean,
    isMinimalViable: Boolean = false,
    onToggle: (Int, Boolean) -> Unit,
    onAddQuantity: (Int, Float, Float) -> Unit,
    onLongClick: (Habit) -> Unit,
    language: String,
    vibrationEnabled: Boolean = true,
    selectedDate: String = "",
    isWeeklyTargetReached: Boolean = false,
    weeklyLoggedCount: Int = 0,
    weeklyTargetCount: Int = 0,
    streak: Int = 0,
    isReorderMode: Boolean = false,
    anchorName: String? = null,
    anchorCompleted: Boolean = false,
    anchorJustCompleted: Boolean = false,
    onMoveUp: ((Int) -> Unit)? = null,
    onMoveDown: ((Int) -> Unit)? = null,
    listState: LazyListState? = null,
    isBeingDragged: Boolean = false,
    dragTranslationY: Float = 0f,
    onDragStart: (() -> Unit)? = null,
    onDragDelta: ((Float) -> Unit)? = null,
    onDragEnd: (() -> Unit)? = null,
    totalAchievedValue: Float = 0f,
    isGoalTargetReached: Boolean = false,
    onCompleteGoal: ((Habit) -> Unit)? = null,
    isMonthlyTargetReached: Boolean = false,
    monthlyLoggedCount: Int = 0,
    monthlyTargetCount: Int = 0,
    isWeeklyNumeric: Boolean = false,
    weeklySum: Float = 0f,
    isMonthlyNumeric: Boolean = false,
    monthlySum: Float = 0f,
    isYearlyTargetReached: Boolean = false,
    yearlyLoggedCount: Int = 0,
    yearlyTargetCount: Int = 0,
    isYearlyNumeric: Boolean = false,
    yearlySum: Float = 0f,
    isCustomTargetReached: Boolean = false,
    customLoggedCount: Int = 0,
    customTargetCount: Int = 0,
    isCustomNumeric: Boolean = false,
    customSum: Float = 0f,
    isPeriodicOptional: Boolean = false,
    isSwappedDay: Boolean = false,
    swapReplacedDate: String? = null,
    isSwappedOutDay: Boolean = false,
    swappedToDate: String? = null,
    isAutoDeferred: Boolean = false,
    isBonusDay: Boolean = false,
    isRest: Boolean = false,
    isSick: Boolean = false,
    hasPendingPastDays: Boolean = false,
    isPendingHighlight: Boolean = true,
    isPastDate: Boolean = false,
    carriedProgressOffset: Float = 0f,
    onPendingFlameClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val isEInk = LocalEInkMode.current
    val palette = rememberTodayFrequencyPalette(PrimaryViolet)
    val habitColor = HabitIconMapping.getColor(habit.color)

    val animatedBgColor by animateColorAsState(
        targetValue = when {
            isEInk -> when {
                isSwappedOutDay -> palette.elevatedBg
                isSick -> lerp(Color.White, HabitTeal, 0.07f)
                isPaused -> lerp(Color.White, HabitOrange, 0.06f)
                isCompleted -> lerp(Color.White, SuccessGreen, 0.07f)
                isRest -> lerp(Color.White, SuccessGreen, 0.05f)
                isFailed -> lerp(Color.White, FailedRed, 0.06f)
                else -> Color.White
            }
            isSwappedOutDay -> palette.elevatedBg.copy(alpha = 0.45f)
            isSick -> lerp(palette.cardBg, HabitTeal, 0.14f)
            isPaused -> palette.pausedBg
            isCompleted -> palette.successBg
            isRest -> lerp(palette.cardBg, palette.successBg, 0.40f)
            isFailed -> palette.failedBg
            else -> palette.cardBg
        },
        animationSpec = if (isEInk) snap() else tween(140),
        label = "bgColor"
    )
    val animatedBorderColor by animateColorAsState(
        targetValue = when {
            isSwappedOutDay -> if (isEInk) Color(0xFF71717A) else TextSecondary.copy(alpha = 0.45f)
            isSick -> (if (isEInk) Color(0xFF0F766E) else HabitTeal).copy(alpha = if (isEInk) 0.92f else 0.78f)
            isPaused -> HabitOrange.copy(alpha = if (isEInk) 0.92f else 0.78f)
            isCompleted -> SuccessGreen.copy(alpha = if (isEInk) 0.92f else 0.78f)
            isRest -> SuccessGreen.copy(alpha = if (isEInk) 0.85f else 0.72f)
            isFailed -> FailedRed.copy(alpha = if (isEInk) 0.92f else 0.78f)
            else -> palette.border
        },
        animationSpec = if (isEInk) snap() else tween(140),
        label = "borderColor"
    )

    val checkboxScale by animateFloatAsState(
        targetValue = if (!isEInk && (isPaused || isCompleted || isFailed || isRest)) 1.05f else 1.0f,
        animationSpec = if (isEInk) snap() else tween(100),
        label = "checkboxScale"
    )

    val isNumerical = habit.type == "NUMBER" || habit.type == "NUMERICAL" || (habit.targetValue > 1f && habit.type != "BINARY")
    val targetVal = if (habit.targetValue > 0f) habit.targetValue else 1f
    val safeCurrentValue = when (currentValue) {
        -1f, -3f -> 0f
        -2f -> if (habit.isNegative) 0f else targetVal
        else -> currentValue.coerceAtLeast(0f)
    }
    val effectiveNumericValue = if (isFailed && !habit.isNegative) 0f else (safeCurrentValue + carriedProgressOffset)
    val progressRatio = when {
        isWeeklyNumeric -> (weeklySum / targetVal).coerceIn(0f, 1f)
        isMonthlyNumeric -> (monthlySum / targetVal).coerceIn(0f, 1f)
        isYearlyNumeric -> (yearlySum / targetVal).coerceIn(0f, 1f)
        isCustomNumeric -> (customSum / targetVal).coerceIn(0f, 1f)
        isNumerical -> (effectiveNumericValue / targetVal).coerceIn(0f, 1f)
        isCompleted -> 1f
        else -> 0f
    }
    val animatedProgressRatio by animateFloatAsState(
        targetValue = progressRatio,
        animationSpec = if (isEInk) snap() else tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "progressRatio"
    )

    val completionAnim = remember(habit.id) { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()
    val cardShadowElevation by animateDpAsState(
        targetValue = if (isBeingDragged && !isEInk) 12.dp else 0.dp,
        animationSpec = if (isEInk) snap() else spring(),
        label = "shadowElevation"
    )
    val dragZIndex = if (isBeingDragged) 1000f else 0f

    val triggerUserFeedback = {
        FeedbackHelper.playCompletionFeedback(context, vibrationEnabled)
        if (!isEInk) {
            coroutineScope.launch {
                completionAnim.snapTo(0f)
                completionAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    val handleUserToggle = {
        if (!isNumerical && !isCompleted && !isFailed) {
            triggerUserFeedback()
        }
        onToggle(habit.id, hasLog)
    }

    val handleUserAddQuantity = {
        val step = if (habit.clickIncrement > 0f) habit.clickIncrement else 1f
        val effectiveBefore = safeCurrentValue + carriedProgressOffset
        if (effectiveBefore < targetVal && effectiveBefore + step >= targetVal) {
            triggerUserFeedback()
        }
        onAddQuantity(habit.id, safeCurrentValue, step)
    }

    val handleUserLongPressQuantity = {
        val longStep = habit.longPressIncrement
        if (longStep != null && longStep > 0f) {
            val effectiveBefore = safeCurrentValue + carriedProgressOffset
            if (effectiveBefore < targetVal && effectiveBefore + longStep >= targetVal) {
                triggerUserFeedback()
            }
            onAddQuantity(habit.id, safeCurrentValue, longStep)
        } else {
            onToggle(habit.id, hasLog)
        }
    }

    val popProgress = completionAnim.value
    val cardScale = 1f + if (popProgress > 0f && popProgress < 1f) {
        0.025f * kotlin.math.sin(popProgress * Math.PI.toFloat())
    } else 0f

    val extraPopScale = if (popProgress > 0f && popProgress < 1f) {
        0.35f * kotlin.math.sin(popProgress * Math.PI.toFloat())
    } else 0f
    val popRotation = if (popProgress > 0f && popProgress < 1f) {
        (1f - popProgress) * -25f
    } else 0f

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by if (isEInk) {
        remember { mutableStateOf(0.4f) }
    } else {
        infiniteTransition.animateFloat(
            initialValue = 0.2f,
            targetValue = 0.6f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseAlpha"
        )
    }

    val stackLineFlowAnim = remember(habit.id) {
        Animatable(if (anchorCompleted && !anchorJustCompleted) 1f else 0f)
    }

    LaunchedEffect(anchorCompleted, anchorJustCompleted) {
        if (!anchorCompleted) {
            stackLineFlowAnim.snapTo(0f)
        } else if (anchorJustCompleted) {
            stackLineFlowAnim.snapTo(0f)
            stackLineFlowAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing)
            )
        } else {
            stackLineFlowAnim.snapTo(1f)
        }
    }
    val stackLineFlowProgress = stackLineFlowAnim.value

    val stackTargetEffectAnim = remember(habit.id) {
        Animatable(if (anchorCompleted && !anchorJustCompleted) 1f else 0f)
    }

    LaunchedEffect(anchorCompleted, anchorJustCompleted, stackLineFlowProgress >= 0.92f) {
        if (!anchorCompleted) {
            stackTargetEffectAnim.snapTo(0f)
        } else if (anchorJustCompleted) {
            if (stackLineFlowProgress >= 0.92f) {
                stackTargetEffectAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing)
                )
            }
        } else {
            stackTargetEffectAnim.snapTo(1f)
        }
    }
    val stackTargetEffectProgress = stackTargetEffectAnim.value
    val isStackAuraActive = stackTargetEffectProgress > 0.02f

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .zIndex(dragZIndex)
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
                translationY = if (isBeingDragged) dragTranslationY else 0f
                shadowElevation = cardShadowElevation.toPx()
            }
            .habitRowCardBackground(
                animatedBgColor = animatedBgColor,
                animatedBorderColor = animatedBorderColor,
                anchorName = anchorName,
                stackLineFlowProgress = stackLineFlowProgress,
                isStackAuraActive = isStackAuraActive,
                stackTargetEffectProgress = stackTargetEffectProgress,
                pulseAlpha = pulseAlpha,
                popProgress = popProgress,
                isPaused = isPaused,
                isCompleted = isCompleted,
                isFailed = isFailed,
                isRest = isRest,
                isSwappedOutDay = isSwappedOutDay,
                isEInk = isEInk
            )
            .let { m ->
                val isLockedSwappedOut = isSwappedOutDay && !isAutoDeferred
                if (isReorderMode) {
                    m
                } else {
                    m.combinedClickable(
                        onClick = {
                            if (isLockedSwappedOut) onLongClick(habit) else handleUserToggle()
                        },
                        onLongClick = { onLongClick(habit) }
                    )
                }
            }
            .testTag("habit_card_${habit.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            HabitRowContent(
                habit = habit,
                currentValue = currentValue,
                isCompleted = isCompleted,
                isFailed = isFailed,
                isPaused = isPaused,
                isSick = isSick,
                isMinimalViable = isMinimalViable,
                isWeeklyTargetReached = isWeeklyTargetReached,
                weeklyLoggedCount = weeklyLoggedCount,
                weeklyTargetCount = weeklyTargetCount,
                streak = streak,
                isNumerical = isNumerical,
                habitColor = habitColor,
                checkboxScale = checkboxScale,
                isStackAuraActive = isStackAuraActive,
                stackTargetEffectProgress = stackTargetEffectProgress,
                anchorCompleted = anchorCompleted,
                totalAchievedValue = totalAchievedValue,
                language = language,
                modifier = Modifier.weight(1f),
                isMonthlyTargetReached = isMonthlyTargetReached,
                monthlyLoggedCount = monthlyLoggedCount,
                monthlyTargetCount = monthlyTargetCount,
                isWeeklyNumeric = isWeeklyNumeric,
                weeklySum = weeklySum,
                isMonthlyNumeric = isMonthlyNumeric,
                monthlySum = monthlySum,
                isYearlyTargetReached = isYearlyTargetReached,
                yearlyLoggedCount = yearlyLoggedCount,
                yearlyTargetCount = yearlyTargetCount,
                isYearlyNumeric = isYearlyNumeric,
                yearlySum = yearlySum,
                isCustomTargetReached = isCustomTargetReached,
                customLoggedCount = customLoggedCount,
                customTargetCount = customTargetCount,
                isCustomNumeric = isCustomNumeric,
                customSum = customSum,
                isSwappedDay = isSwappedDay,
                swapReplacedDate = swapReplacedDate,
                isSwappedOutDay = isSwappedOutDay,
                swappedToDate = swappedToDate,
                isAutoDeferred = isAutoDeferred,
                isBonusDay = isBonusDay,
                isRest = isRest,
                hasPendingPastDays = hasPendingPastDays,
                carriedProgressOffset = carriedProgressOffset,
                onPendingFlameClick = onPendingFlameClick
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isReorderMode) {
                    HabitRowReorderControls(
                        habitId = habit.id,
                        onMoveUp = onMoveUp,
                        onMoveDown = onMoveDown
                    )
                } else {
                    val isLockedSwappedOut = isSwappedOutDay && !isAutoDeferred
                    if (!isLockedSwappedOut) {
                        HabitRowTimerIndicator(
                            habit = habit,
                            currentValue = currentValue,
                            onAddQuantity = onAddQuantity
                        )
                    }

                    val isPeriodicTargetReached = when (habit.frequency) {
                        "TIMES_WEEKLY" -> isWeeklyTargetReached
                        "TIMES_MONTHLY" -> isMonthlyTargetReached
                        "TIMES_YEARLY" -> isYearlyTargetReached
                        com.example.data.HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> isCustomTargetReached
                        else -> false
                    }

                    HabitRowStatusCheckbox(
                        habit = habit,
                        isNumerical = isNumerical,
                        isCompleted = isCompleted,
                        isFailed = isFailed,
                        isPaused = isPaused,
                        isWeeklyTargetReached = isPeriodicTargetReached,
                        habitColor = habitColor,
                        checkboxScale = checkboxScale,
                        extraPopScale = extraPopScale,
                        popRotation = popRotation,
                        popProgress = popProgress,
                        animatedProgressRatio = animatedProgressRatio,
                        isPeriodicOptional = isPeriodicOptional,
                        isRest = isRest,
                        isSick = isSick,
                        isSwappedOutDay = isSwappedOutDay,
                        isAutoDeferred = isAutoDeferred,
                        isPendingHighlight = isPendingHighlight,
                        isPastDate = isPastDate,
                        vibrationEnabled = vibrationEnabled,
                        onLongClick = if (isNumerical && !isLockedSwappedOut) { { handleUserLongPressQuantity() } } else null,
                        onClick = {
                            if (isLockedSwappedOut) {
                                onLongClick(habit)
                            } else if (isNumerical) {
                                handleUserAddQuantity()
                            } else {
                                handleUserToggle()
                            }
                        }
                    )
                }
            }
        }
    }
}
