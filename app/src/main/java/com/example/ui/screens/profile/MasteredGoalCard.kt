package com.example.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Habit
import com.example.data.MilestoneReward
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MasteredGoalCard(
    habit: Habit,
    language: String,
    onDelete: (Habit) -> Unit,
    onViewStats: (Habit) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet,
    attachedReward: MilestoneReward? = null,
    onRedeemReward: ((Int, Boolean) -> Unit)? = null
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val habitColor = HabitIconMapping.getColor(habit.color)
    val effectiveHabitColor = habitColor
    val effectiveAccent = accentColor
    val effectiveAccentText = palette.accentLuminous
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (isEInk) lerp(effectiveAccent, Color.Black, 0.25f) else lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)

    val dateRangeStr = remember(habit.createdAt, habit.completedAt, habit.startDate, language) {
        val pat = if (language == "ru") "dd MMM yyyy" else "dd. MMM yyyy"
        val sdf = SimpleDateFormat(pat, when (language) {
            "de" -> Locale.GERMAN
            "fr" -> Locale.FRENCH
            "zh" -> Locale.SIMPLIFIED_CHINESE
            "ru" -> Locale.forLanguageTag("ru")
            else -> Locale.US
        })
        val startMs = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
        val endMs = habit.completedAt ?: habit.createdAt
        val startFormatted = sdf.format(Date(startMs))
        val endFormatted = sdf.format(Date(endMs))
        if (startFormatted == endFormatted) {
            endFormatted
        } else {
            "$startFormatted – $endFormatted"
        }
    }

    val isLightSurface = !palette.isDark
    val (diffLabel, diffColor, diffIcon) = when (habit.difficulty) {
        "EASY" -> Triple(tr(language, "Leicht", "იოლი", "简单", "Easy", "Facile"), if (isLightSurface) Color(0xFF15803D) else Color(0xFF2ECC71), "🥉")
        "HARD" -> Triple(tr(language, "Schwer", "რთული", "困难", "Hard", "Difficile"), if (isLightSurface) Color(0xFFD97706) else Color(0xFFFFB300), "🥇")
        "ULTRA" -> Triple(tr(language, "Extrem", "ულტრა", "极难", "Ultra", "Extrême"), if (isLightSurface) Color(0xFFA21CAF) else Color(0xFFE040FB), "👑")
        else -> Triple(tr(language, "Mittel", "საშუალო", "中等", "Medium", "Moyen"), if (isLightSurface) Color(0xFF0284C7) else Color(0xFF00E5FF), "🥈")
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape
            )
            .combinedClickable(
                onClick = { onViewStats(habit) },
                onLongClick = { onDelete(habit) }
            )
            .testTag("mastered_goal_card_${habit.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Habit Icon Badge matching Frequency HabitStatItem
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(effectiveHabitColor.copy(alpha = if (isEInk) 0.12f else 0.14f), CircleShape)
                        .border(1.dp, effectiveHabitColor.copy(alpha = if (isEInk) 0.68f else 0.34f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = HabitIconMapping.getIcon(habit.icon),
                        contentDescription = habit.name,
                        tint = effectiveHabitColor,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Title, Date and Difficulty
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = habit.name,
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 16.sp,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isEInk) lerp(palette.cardBg, SuccessGreen, 0.10f) else SuccessGreen.copy(alpha = 0.14f))
                                .border(0.75.dp, if (isEInk) SuccessGreen else SuccessGreen.copy(alpha = 0.38f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = tr(language, "Gemeistert", "მიღწეული", "已达成", "Mastered", "Maîtrisé"),
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isEInk) Color(0xFF047857) else SuccessGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Date Range
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = palette.mutedMeta,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = dateRangeStr,
                                fontFamily = FrequencyBodyFontFamily,
                                fontSize = 12.sp,
                                color = palette.mutedMeta,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Difficulty Tag
                        if (habit.isFinishable) {
                            Text(
                                text = "•",
                                fontFamily = FrequencyBodyFontFamily,
                                fontSize = 12.sp,
                                color = palette.mutedMeta.copy(alpha = 0.55f)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(text = diffIcon, fontSize = 11.sp)
                                Text(
                                    text = diffLabel,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = diffColor
                                )
                            }
                        }

                        if (habit.isNegative) {
                            val modeStr = when (habit.challengeMode) {
                                "STREAK" -> tr(language, "Streak", "სტრიკი", "连续天数", "Streak")
                                "SUCCESS_RATE" -> tr(language, "Quote ${habit.challengeSuccessRate}%", "${habit.challengeSuccessRate}%", "成功率 ${habit.challengeSuccessRate}%", "Rate ${habit.challengeSuccessRate}%")
                                else -> tr(language, "Clean Days", "სუფთა დღეები", "清爽天数", "Clean Days")
                            }
                            Text(
                                text = "•",
                                fontFamily = FrequencyBodyFontFamily,
                                fontSize = 12.sp,
                                color = palette.mutedMeta.copy(alpha = 0.55f)
                            )
                            Text(
                                text = modeStr,
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = effectiveAccentText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                IconButton(
                    onClick = { onDelete(habit) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = tr(language, "Ziel löschen", "წაშლა", "删除", "Delete goal", "Supprimer"),
                        tint = palette.mutedMeta,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = tr(language, "Statistik anzeigen", "სტატისტიკის ნახვა", "查看统计", "View statistics"),
                    tint = palette.mutedMeta,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Optional reflection note
            if (habit.completionNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.elevatedBg, RoundedCornerShape(10.dp))
                        .border(if (isEInk) 1.dp else 0.75.dp, palette.borderSubtle, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "💬", fontSize = 12.sp)
                        Text(
                            text = habit.completionNote,
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 12.sp,
                            color = palette.mutedMeta,
                            fontStyle = FontStyle.Italic,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Embedded attached reward if this mastered goal has a milestone reward
            if (attachedReward != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = FrequencyShapes.ControlShape,
                    color = palette.elevatedBg,
                    border = BorderStroke(if (isEInk) 1.25.dp else 1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = "🎁", fontSize = 15.sp)
                            Column {
                                Text(
                                    text = tr(language, "Ziel-Belohnung", "ჯილდო", "目标奖励", "Goal Reward", "Récompense"),
                                    fontFamily = FrequencyBodyFontFamily,
                                    fontSize = 10.5.sp,
                                    color = palette.mutedMeta,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = attachedReward.rewardText,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 13.sp,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (onRedeemReward != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            if (attachedReward.isRedeemed) {
                                Surface(
                                    onClick = { onRedeemReward(attachedReward.id, false) },
                                    shape = FrequencyShapes.ChipShape,
                                    color = if (isEInk) lerp(palette.cardBg, SuccessGreen, 0.10f) else SuccessGreen.copy(alpha = 0.14f),
                                    border = BorderStroke(
                                        width = if (isEInk) 1.2.dp else 1.dp,
                                        color = if (isEInk) SuccessGreen else SuccessGreen.copy(alpha = 0.45f)
                                    )
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = if (isEInk) Color(0xFF047857) else SuccessGreen,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = tr(language, "Eingelöst ✓", "გამოყენებული ✓", "已兑现 ✓", "Redeemed ✓", "Utilisé ✓"),
                                            fontFamily = FrequencyDisplayFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isEInk) Color(0xFF047857) else SuccessGreen
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    onClick = { onRedeemReward(attachedReward.id, true) },
                                    shape = FrequencyShapes.ChipShape,
                                    color = effectiveAccent,
                                    border = BorderStroke(
                                        width = if (isEInk) 1.5.dp else 1.dp,
                                        color = selectedRim
                                    )
                                ) {
                                    Text(
                                        text = tr(language, "Einlösen", "გამოყენება", "兑现", "Redeem", "Utiliser"),
                                        fontFamily = FrequencyDisplayFontFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = onAccent,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
