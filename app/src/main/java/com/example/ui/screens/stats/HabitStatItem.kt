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
import com.example.data.EffectiveDateHelper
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
    todayDateString: String = EffectiveDateHelper.todayString(),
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

    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val effectiveHabitColor = habitColor
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape,
                borderColor = if (isPressed) effectiveAccent.copy(alpha = 0.72f) else null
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(effectiveHabitColor.copy(alpha = if (isEInk) 0.12f else 0.14f), CircleShape)
                            .border(1.dp, effectiveHabitColor.copy(alpha = if (isEInk) 0.65f else 0.34f), CircleShape),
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
                    Column(modifier = Modifier.weight(1f)) {
                        val parentFolder = remember(habit.folderId, allFolders) {
                            if (habit.folderId != null) allFolders.find { it.id == habit.folderId } else null
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = habit.name,
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 16.sp,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (parentFolder != null) {
                                val folderColor = HabitIconMapping.getColor(parentFolder.color)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(folderColor.copy(alpha = if (isEInk) 0.10f else 0.14f))
                                        .border(if (isEInk) 0.9.dp else 0.75.dp, folderColor.copy(alpha = if (isEInk) 0.65f else 0.34f), RoundedCornerShape(7.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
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
                                            fontFamily = FrequencyBodyFontFamily,
                                            fontSize = 10.sp,
                                            color = folderColor,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = tr(language, "Stärke: $strength", "სიძლიერე: $strength", "稳固度：$strength", "Strength: $strength", "Force : $strength"),
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 12.5.sp,
                            color = palette.mutedMeta,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "View Details",
                    tint = if (isPressed && !isEInk) palette.accentLuminous else palette.mutedMeta,
                    modifier = Modifier
                        .offset(x = if (isEInk) 0.dp else arrowOffsetX)
                        .scale(if (isEInk) 1f else arrowScale)
                        .size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            val todayStr = todayDateString
            val isLightSurface = !palette.isDark
            val pastPendingAmber = if (isLightSurface) Color(0xFFD97706) else Color(0xFFFACC15)
            val restBlue = if (isLightSurface) RestBlueLight else RestBlue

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
                    val isPastPending = status == "PENDING" && dateStr != null && dateStr < todayStr
                    val isTodayPending = status == "PENDING" && !isPastPending
                    val cellColor = when {
                        status == "SUCCESS" -> SuccessGreen
                        status == "REST" -> restBlue.copy(alpha = if (isEInk) 0.12f else 0.16f)
                        status == "FAILED" -> ErrorRed
                        isPastPending -> pastPendingAmber.copy(alpha = if (isLightSurface) 0.18f else 0.22f)
                        isTodayPending -> palette.elevatedBg
                        status == "PAUSED" -> HabitOrange
                        else -> if (isEInk) palette.cardBg else palette.elevatedBg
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
                            fontFamily = FrequencyBodyFontFamily,
                            color = palette.mutedMeta,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(cellColor)
                                .then(
                                    when {
                                        isRest -> Modifier.border(1.2.dp, restBlue, RoundedCornerShape(8.dp))
                                        isPastPending -> Modifier.border(1.4.dp, pastPendingAmber, RoundedCornerShape(8.dp))
                                        isTodayPending -> Modifier.border(1.dp, if (isEInk) palette.border else palette.border, RoundedCornerShape(8.dp))
                                        status !in listOf("SUCCESS", "FAILED", "PAUSED") -> Modifier.border(0.8.dp, if (isEInk) palette.borderSubtle else palette.borderSubtle, RoundedCornerShape(8.dp))
                                        else -> Modifier
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayNum,
                                fontFamily = FrequencyDisplayFontFamily,
                                color = when {
                                    status == "SUCCESS" || status == "FAILED" || status == "PAUSED" -> Color.White
                                    status == "REST" -> restBlue
                                    isPastPending -> if (isLightSurface) Color(0xFF92400E) else Color(0xFFFDE047)
                                    status == "INACTIVE" -> palette.mutedMeta
                                    else -> TextPrimary
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

