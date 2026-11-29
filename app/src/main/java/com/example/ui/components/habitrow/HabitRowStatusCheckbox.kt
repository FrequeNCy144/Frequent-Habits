package com.example.ui.components.habitrow
import com.frequent.habits.R

import androidx.compose.ui.res.painterResource

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Habit
import com.example.ui.components.FeedbackHelper
import com.example.ui.theme.FailedRed
import com.example.ui.theme.HabitOrange
import com.example.ui.theme.LocalEInkMode
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HabitRowStatusCheckbox(
    habit: Habit,
    isNumerical: Boolean,
    isCompleted: Boolean,
    isFailed: Boolean,
    isPaused: Boolean,
    isWeeklyTargetReached: Boolean,
    habitColor: Color,
    checkboxScale: Float,
    extraPopScale: Float,
    popRotation: Float,
    popProgress: Float,
    animatedProgressRatio: Float,
    isPeriodicOptional: Boolean = false,
    isRest: Boolean = false,
    vibrationEnabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val hapticFeedback = LocalHapticFeedback.current
    val isEInk = LocalEInkMode.current
    val coroutineScope = rememberCoroutineScope()
    val bounceScale = remember { Animatable(1f) }
    var floatingDeltaText by remember { mutableStateOf<String?>(null) }
    val deltaAnim = remember { Animatable(0f) }

    val showOptionalDashed = !isPaused && !isCompleted && !isFailed && !isRest && !isWeeklyTargetReached && isPeriodicOptional
    val isPeriodicType = habit.frequency == "TIMES_WEEKLY" || habit.frequency == "TIMES_MONTHLY" || habit.frequency == "TIMES_YEARLY"

    fun formatStepDelta(step: Float): String {
        return if (step % 1f == 0f) {
            "+${step.toInt()}"
        } else {
            "+${step.toBigDecimal().stripTrailingZeros().toPlainString()}"
        }
    }

    val handleTapped = {
        coroutineScope.launch {
            bounceScale.snapTo(0.85f)
            bounceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.55f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        if (isNumerical && !isPaused && !isFailed) {
            FeedbackHelper.playCompletionFeedback(context, vibrationEnabled = vibrationEnabled)
            val step = if (habit.clickIncrement > 0f) habit.clickIncrement else 1f
            floatingDeltaText = formatStepDelta(step)
            coroutineScope.launch {
                deltaAnim.snapTo(0f)
                deltaAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing)
                )
                floatingDeltaText = null
            }
        }
        onClick()
    }

    val handleLongTapped = {
        if (isNumerical && !isPaused) {
            if (vibrationEnabled) {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            val longStep = habit.longPressIncrement
            if (longStep != null && longStep > 0f) {
                coroutineScope.launch {
                    bounceScale.snapTo(0.78f)
                    bounceScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = 0.5f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
                if (!isFailed) {
                    FeedbackHelper.playCompletionFeedback(context, vibrationEnabled = vibrationEnabled)
                    floatingDeltaText = formatStepDelta(longStep)
                    coroutineScope.launch {
                        deltaAnim.snapTo(0f)
                        deltaAnim.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
                        )
                        floatingDeltaText = null
                    }
                }
            }
            onLongClick?.invoke()
        }
    }

    Box(
        modifier = Modifier
            .size(36.dp)
            .semantics {
                if (showOptionalDashed) {
                    contentDescription = "${habit.name}: optional"
                }
            }
            .graphicsLayer {
                val totalScale = (checkboxScale + extraPopScale) * bounceScale.value
                scaleX = totalScale
                scaleY = totalScale
                rotationZ = popRotation
            }
            .drawBehind {
                if (popProgress > 0f && popProgress < 1f && !isEInk) {
                    // 1. Expanding glowing halo ring
                    val haloRadius = (size.width / 2f) + (36.dp.toPx() * popProgress)
                    val haloAlpha = (1f - popProgress) * 0.75f
                    drawCircle(
                        color = SuccessGreen.copy(alpha = haloAlpha),
                        radius = haloRadius,
                        style = Stroke(width = 2.5.dp.toPx() * (1f - popProgress))
                    )

                    // 2. Sparkling particle dots burst
                    val particleCount = 6
                    for (i in 0 until particleCount) {
                        val angle = i * (360f / particleCount) * (Math.PI / 180.0)
                        val dist = 32.dp.toPx() * popProgress
                        val px = (size.width / 2f) + (cos(angle) * dist).toFloat()
                        val py = (size.height / 2f) + (sin(angle) * dist).toFloat()
                        val pAlpha = (1f - popProgress) * 0.9f
                        val pRadius = 3.dp.toPx() * (1f - popProgress)
                        val pColor = if (i % 2 == 0) SuccessGreen else Color(0xFFFFD54F)

                        drawCircle(
                            color = pColor.copy(alpha = pAlpha),
                            radius = pRadius,
                            center = Offset(px, py)
                        )
                    }
                }

                // 3. Circular Progress Ring for numerical / quantity habits
                if (isNumerical && !isCompleted && !isPaused && !isFailed && !isRest) {
                    val strokeWidthPx = 3.dp.toPx()
                    val inset = strokeWidthPx / 2f
                    val arcSize = Size(size.width - strokeWidthPx, size.height - strokeWidthPx)
                    val ringColor = if (isEInk) Color(0xFF111115) else habitColor

                    // Base track ring (dashed when in periodic on-track buffer)
                    drawArc(
                        color = if (showOptionalDashed) {
                            if (isEInk) Color(0xFF111115).copy(alpha = 0.72f) else habitColor.copy(alpha = 0.45f)
                        } else {
                            if (isEInk) Color(0xFF111115).copy(alpha = 0.25f) else habitColor.copy(alpha = 0.25f)
                        },
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(
                            width = strokeWidthPx,
                            cap = StrokeCap.Round,
                            pathEffect = if (showOptionalDashed) {
                                PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)
                            } else null
                        )
                    )

                    // Active progress arc closing up to goal
                    if (animatedProgressRatio > 0f) {
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgressRatio,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(
                                width = strokeWidthPx,
                                cap = StrokeCap.Round
                            )
                        )
                    }
                } else if (!isNumerical && showOptionalDashed) {
                    // 4. Dashed circle border for optional binary periodic habits
                    val strokeWidthPx = 2.dp.toPx()
                    val inset = strokeWidthPx / 2f
                    drawArc(
                        color = if (isEInk) Color(0xFF111115).copy(alpha = 0.78f) else TextSecondary.copy(alpha = 0.65f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - strokeWidthPx, size.height - strokeWidthPx),
                        style = Stroke(
                            width = strokeWidthPx,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)
                        )
                    )
                }
            }
            .background(
                when {
                    isEInk && isPaused -> Color(0xFFA1A1AA)
                    isEInk && isCompleted -> Color(0xFF111115)
                    isEInk && isFailed -> Color(0xFF3F3F46)
                    isEInk && (isRest || (isPeriodicType && isWeeklyTargetReached)) -> Color(0xFFFFFFFF)
                    isEInk && isNumerical -> Color(0xFF111115).copy(alpha = 0.08f)
                    isEInk -> Color.Transparent
                    isPaused -> HabitOrange
                    isCompleted -> SuccessGreen
                    isFailed -> FailedRed
                    isRest -> SuccessGreen.copy(alpha = 0.15f)
                    isPeriodicType && isWeeklyTargetReached -> SuccessGreen.copy(alpha = 0.15f)
                    isNumerical -> habitColor.copy(alpha = 0.12f)
                    else -> Color.Transparent
                },
                CircleShape
            )
            .border(
                width = 2.dp,
                color = when {
                    isEInk && isPaused -> Color(0xFF111115)
                    isEInk && isCompleted -> Color(0xFF111115)
                    isEInk && isFailed -> Color(0xFF111115)
                    isEInk && (isRest || (isPeriodicType && isWeeklyTargetReached)) -> Color(0xFF111115)
                    isEInk && isNumerical -> Color.Transparent
                    isEInk && showOptionalDashed -> Color.Transparent
                    isEInk -> Color(0xFF111115)
                    isPaused -> HabitOrange
                    isCompleted -> SuccessGreen
                    isFailed -> FailedRed
                    isRest -> SuccessGreen
                    isPeriodicType && isWeeklyTargetReached -> SuccessGreen
                    isNumerical -> Color.Transparent
                    showOptionalDashed -> Color.Transparent
                    else -> TextSecondary.copy(alpha = 0.5f)
                },
                shape = CircleShape
            )
            .let { m ->
                if (isNumerical && onLongClick != null) {
                    m.combinedClickable(
                        enabled = !isPaused,
                        onClick = handleTapped,
                        onLongClick = handleLongTapped
                    )
                } else {
                    m.clickable(enabled = !isPaused, onClick = handleTapped)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        when {
            isPaused -> {
                Icon(
                    painter = painterResource(id = R.drawable.ic_pause),
                    contentDescription = "Paused",
                    tint = if (isEInk) Color(0xFF111115) else Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            isFailed -> {
                Icon(Icons.Default.Close, contentDescription = "Failed", tint = Color.White, modifier = Modifier.size(16.dp))
            }
            isRest -> {
                Icon(
                    painter = painterResource(id = R.drawable.ic_moon),
                    contentDescription = "Rest day",
                    tint = if (isEInk) Color(0xFF111115) else SuccessGreen,
                    modifier = Modifier.size(16.dp)
                )
            }
            isNumerical -> {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increment",
                    tint = when {
                        isCompleted -> Color.White
                        isEInk -> Color(0xFF111115)
                        else -> habitColor
                    },
                    modifier = Modifier.size(18.dp)
                )
            }
            isCompleted -> {
                Icon(Icons.Default.Check, contentDescription = "Completed", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            isPeriodicType && isWeeklyTargetReached -> {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Target Reached",
                    tint = if (isEInk) Color(0xFF111115) else SuccessGreen,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (floatingDeltaText != null && deltaAnim.value < 1f) {
            Text(
                text = floatingDeltaText!!,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (isEInk) TextPrimary else if (isCompleted) SuccessGreen else habitColor,
                modifier = Modifier
                    .offset(y = (-24).dp * deltaAnim.value)
                    .graphicsLayer {
                        alpha = (1f - deltaAnim.value).coerceIn(0f, 1f)
                        scaleX = 0.9f + (0.35f * (1f - deltaAnim.value))
                        scaleY = 0.9f + (0.35f * (1f - deltaAnim.value))
                    }
            )
        }
    }
}
