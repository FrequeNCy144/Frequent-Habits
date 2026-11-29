package com.example.ui.screens.stats

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.data.HabitStatModel
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.theme.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HabitStatItem(
    model: HabitStatModel,
    shortDayNames: List<String>,
    dayNumbers: List<String>,
    language: String,
    accentColor: Color = PrimaryViolet,
    allFolders: List<HabitFolder> = emptyList(),
    onClick: (Int) -> Unit,
    onLongClick: ((Habit) -> Unit)? = null,
    onToggleDay: ((Int, String) -> Unit)? = null
) {
    val habit = model.habit
    val strength = model.strength
    val habitColor = HabitIconMapping.getColor(habit.color)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val arrowOffsetX by animateDpAsState(
        targetValue = if (isPressed) 8.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "habit_stat_arrow_offset"
    )
    val arrowScale by animateFloatAsState(
        targetValue = if (isPressed) 1.25f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "habit_stat_arrow_scale"
    )

    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else accentColor
    val effectiveHabitColor = if (isEInk) Color(0xFF111115) else habitColor
    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isEInk) 1.5.dp else 1.dp,
                color = if (isPressed) effectiveAccent.copy(alpha = 0.7f) else if (isEInk) Color(0xFF111115) else AppBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = { onClick(habit.id) },
                onLongClick = if (onLongClick != null) { { onLongClick(habit) } } else null
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(effectiveHabitColor.copy(alpha = if (isEInk) 0.08f else 0.15f), CircleShape)
                            .border(1.dp, effectiveHabitColor.copy(alpha = if (isEInk) 1f else 0.3f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = HabitIconMapping.getIcon(habit.icon),
                            contentDescription = habit.name,
                            tint = effectiveHabitColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        val parentFolder = remember(habit.folderId, allFolders) {
                            if (habit.folderId != null) allFolders.find { it.id == habit.folderId } else null
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = habit.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (parentFolder != null) {
                                val folderColor = if (isEInk) Color(0xFF111115) else HabitIconMapping.getColor(parentFolder.color)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(folderColor.copy(alpha = if (isEInk) 0.08f else 0.15f))
                                        .border(if (isEInk) 0.8.dp else 0.5.dp, folderColor.copy(alpha = if (isEInk) 0.8f else 0.35f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 5.dp, vertical = 1.5.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = HabitIconMapping.getIcon(parentFolder.icon),
                                            contentDescription = parentFolder.name,
                                            tint = folderColor,
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Text(
                                            text = parentFolder.name,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = folderColor,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = tr(language, "Stärke: $strength", "სიძლიერე: $strength", "稳固度：$strength", "Strength: $strength", "Force : $strength"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "View Details",
                    tint = if (isPressed) effectiveAccent else TextSecondary,
                    modifier = Modifier
                        .offset(x = arrowOffsetX)
                        .scale(arrowScale)
                        .size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                for (i in 0 until 7) {
                    val dayName = shortDayNames.getOrElse(i) { "" }
                    val dayNum = dayNumbers.getOrElse(i) { "" }
                    val status = model.past7DaysStatuses.getOrElse(i) { "INACTIVE" }
                    val dateStr = model.past7DaysDates.getOrNull(i)
                    val isRest = status == "REST"
                    val cellColor = if (isEInk) {
                        when (status) {
                            "SUCCESS" -> Color(0xFF111115)
                            "REST" -> AppCard
                            "FAILED" -> Color(0xFF3F3F46)
                            "PENDING" -> Color(0xFFE4E4E7)
                            "PAUSED" -> Color(0xFFA1A1AA)
                            else -> AppCard
                        }
                    } else {
                        when (status) {
                            "SUCCESS" -> SuccessGreen
                            "REST" -> SuccessGreen.copy(alpha = 0.14f)
                            "FAILED" -> ErrorRed
                            "PENDING" -> HabitYellow
                            "PAUSED" -> accentColor.copy(alpha = 0.15f)
                            else -> ProgressTrack
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.then(
                            if (dateStr != null && onToggleDay != null) {
                                Modifier.clickable {
                                    onToggleDay(habit.id, dateStr)
                                }
                            } else Modifier
                        )
                    ) {
                        Text(
                            text = dayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontSize = 9.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(cellColor)
                                .then(
                                    when {
                                        isRest -> Modifier.border(1.2.dp, if (isEInk) Color(0xFF111115) else SuccessGreen, RoundedCornerShape(6.dp))
                                        isEInk && status in listOf("SUCCESS", "FAILED", "PENDING", "PAUSED") -> Modifier.border(1.dp, Color(0xFF111115), RoundedCornerShape(6.dp))
                                        isEInk -> Modifier.border(0.8.dp, Color(0xFF111115).copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                                        else -> Modifier
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayNum,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isEInk) {
                                    when (status) {
                                        "SUCCESS", "FAILED" -> Color.White
                                        "REST", "PENDING", "PAUSED" -> Color(0xFF111115)
                                        else -> TextSecondary
                                    }
                                } else {
                                    when (status) {
                                        "SUCCESS", "FAILED" -> Color.White
                                        "REST" -> SuccessGreen
                                        "PENDING" -> Color(0xFF111115)
                                        else -> TextPrimary
                                    }
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

