package com.example.ui.screens.createhabit

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.theme.*

@Composable
fun HabitWizardStepper(
    currentStep: Int,
    activeColor: Color,
    language: String,
    onStepSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else activeColor
    val inactiveTrack = if (isEInk) Color(0xFFDADAE0) else ProgressTrack

    val steps = listOf(
        Triple(1, tr(language, "Idee", "იდეა", "名称样式", "Basics", "Idée"), "wizard_step_1"),
        Triple(2, tr(language, "Rhythmus", "რიტმი", "频率目标", "Rhythm", "Rythme"), "wizard_step_2"),
        Triple(3, tr(language, "Extras", "დამატებითი", "进阶确认", "Extras", "Options"), "wizard_step_3")
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        steps.forEach { (stepNumber, title, tag) ->
            val isSelected = currentStep == stepNumber
            val isCompleted = stepNumber < currentStep
            val barColor by animateColorAsState(
                targetValue = if (stepNumber <= currentStep) effectiveAccent else inactiveTrack,
                label = "wizard_bar_color_$stepNumber"
            )

            WizardStepColumn(
                stepNumber = stepNumber,
                label = title,
                isSelected = isSelected,
                isCompleted = isCompleted,
                barColor = barColor,
                activeColor = effectiveAccent,
                isEInk = isEInk,
                onClick = { onStepSelected(stepNumber) },
                modifier = Modifier
                    .weight(1f)
                    .testTag(tag)
            )
        }
    }
}

@Composable
private fun WizardStepColumn(
    stepNumber: Int,
    label: String,
    isSelected: Boolean,
    isCompleted: Boolean,
    barColor: Color,
    activeColor: Color,
    isEInk: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        isSelected && isEInk -> Color(0xFF111115)
        isSelected -> activeColor.copy(alpha = 0.14f)
        isCompleted && !isEInk -> activeColor.copy(alpha = 0.06f)
        else -> AppCard
    }
    val borderColor = when {
        isSelected -> activeColor
        isEInk -> Color(0xFF111115)
        else -> AppBorder
    }
    val textColor = when {
        isSelected && isEInk -> Color.White
        isSelected -> activeColor
        isCompleted -> TextPrimary
        else -> TextSecondary
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(barColor)
        )

        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(11.dp),
            color = bgColor,
            border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 38.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = if (isEInk) TextPrimary else activeColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                } else {
                    Text(
                        text = "$stepNumber.",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected || isCompleted) FontWeight.Bold else FontWeight.Medium,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
