package com.example.ui.screens.createhabit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.components.AutoResizeText
import com.example.ui.theme.*

@Composable
fun HabitWizardStepper(
    currentStep: Int,
    activeColor: Color,
    language: String,
    onStepSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val effectiveAccent = activeColor
    val inactiveTrack = if (isEInk) Color(0xFF111115).copy(alpha = 0.20f) else palette.border

    val steps = listOf(
        Triple(1, tr(language, "Idee & Stil", "იდეა", "名称样式", "Basics", "Idée"), "wizard_step_1"),
        Triple(2, tr(language, "Rhythmus", "რიტმი", "频率目标", "Rhythm", "Rythme"), "wizard_step_2"),
        Triple(3, tr(language, "Extras", "დამატებითი", "进阶确认", "Extras", "Options"), "wizard_step_3")
    )

    // Smooth physical motion: line travels from 0% (node 1) to 50% (node 2) to 100% (node 3)
    val targetFraction = when (currentStep) {
        1 -> 0f
        2 -> 0.5f
        else -> 1f
    }
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = if (isEInk) einkAnimationSpec(250) else tween(durationMillis = 380, easing = FastOutSlowInEasing),
        label = "timeline_track_motion"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Continuous animated connecting beam running behind the 3 nodes
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp)
                .height(38.dp)
        ) {
            val x1 = size.width * (1f / 6f)
            val x3 = size.width * (5f / 6f)
            val y = size.height / 2f
            val strokeWidthPx = 3.dp.toPx()

            // Inactive track across the entire distance from node 1 to node 3
            drawLine(
                color = inactiveTrack,
                start = Offset(x1, y),
                end = Offset(x3, y),
                strokeWidth = strokeWidthPx,
                cap = StrokeCap.Round
            )

            // Animated active beam traveling smoothly across the screen
            if (animatedFraction > 0.001f) {
                val currentX = x1 + (x3 - x1) * animatedFraction
                drawLine(
                    color = effectiveAccent,
                    start = Offset(x1, y),
                    end = Offset(currentX, y),
                    strokeWidth = strokeWidthPx,
                    cap = StrokeCap.Round
                )
            }
        }

        // Interactive milestone nodes + labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            steps.forEach { (stepNumber, title, tag) ->
                val isSelected = currentStep == stepNumber
                val isCompleted = stepNumber < currentStep

                TimelineStepNode(
                    stepNumber = stepNumber,
                    label = title,
                    isSelected = isSelected,
                    isCompleted = isCompleted,
                    activeColor = effectiveAccent,
                    palette = palette,
                    onClick = { onStepSelected(stepNumber) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(tag)
                )
            }
        }
    }
}

@Composable
private fun TimelineStepNode(
    stepNumber: Int,
    label: String,
    isSelected: Boolean,
    isCompleted: Boolean,
    activeColor: Color,
    palette: FrequencyPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEInk = palette.isEInk
    val onAccent = if (activeColor.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (isEInk) {
        lerp(activeColor, Color.Black, 0.35f)
    } else {
        lerp(activeColor, Color.White, 0.25f).copy(alpha = 0.50f)
    }

    val nodeBg by animateColorAsState(
        targetValue = when {
            isSelected || isCompleted -> activeColor
            isEInk -> palette.cardBg
            else -> palette.elevatedBg
        },
        animationSpec = einkAnimationSpec(220),
        label = "timeline_node_bg_$stepNumber"
    )

    val labelColor = when {
        isSelected -> palette.accentLuminous
        isCompleted -> TextPrimary
        else -> palette.mutedMeta
    }

    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 38.dp halo slot centered over the animated beam
        Box(
            modifier = Modifier.size(38.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            color = activeColor.copy(alpha = if (isEInk) 0.16f else 0.20f),
                            shape = CircleShape
                        )
                        .border(
                            width = if (isEInk) 1.5.dp else 1.dp,
                            color = activeColor.copy(alpha = if (isEInk) 0.75f else 0.48f),
                            shape = CircleShape
                        )
                )
            }

            Surface(
                shape = CircleShape,
                color = nodeBg,
                border = BorderStroke(
                    width = if (isEInk && (isSelected || isCompleted)) 1.5.dp else 1.25.dp,
                    color = if (isSelected || isCompleted) selectedRim else palette.border
                ),
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = onAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Text(
                            text = stepNumber.toString(),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) onAccent else TextPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        AutoResizeText(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = FrequencyDisplayFontFamily,
                textAlign = TextAlign.Center
            ),
            fontWeight = if (isSelected || isCompleted) FontWeight.Bold else FontWeight.Medium,
            color = labelColor,
            maxFontSize = 12.sp,
            minFontSize = 10.sp,
            maxLines = 1
        )
    }
}
