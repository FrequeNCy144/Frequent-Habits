package com.example.ui.screens.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FrequencyOrbitSpotlightCard(
    achievement: FrequencyAchievement,
    language: String,
    palette: FrequencyPalette,
    onRedeemReward: (Int, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onOpenHabit: ((Int) -> Unit)? = null,
    onDeleteAchievement: ((FrequencyAchievement) -> Unit)? = null,
    onDismiss: (() -> Unit)? = null
) {
    val isEInk = palette.isEInk
    val isLightSurface = !palette.isDark
    val categoryAccent = when (achievement.category) {
        FrequencyCategory.SIGNALS -> if (palette.isDark) Color(0xFFF59E0B) else Color(0xFFD97706)
        FrequencyCategory.PERFECT_DAYS -> if (palette.isDark) Color(0xFFA855F7) else Color(0xFF9333EA)
        FrequencyCategory.COMPLETIONS -> if (palette.isDark) Color(0xFF6366F1) else Color(0xFF4F46E5)
        FrequencyCategory.STREAKS -> if (palette.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
        FrequencyCategory.CUSTOM -> if (palette.isDark) Color(0xFF10B981) else Color(0xFF059669)
    }
    val habitIdForCard = achievement.habitId
    val canOpenHabit = habitIdForCard != null && onOpenHabit != null

    Box(
        modifier = modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape,
                accentTint = categoryAccent,
                tintStrength = if (achievement.isUnlocked) 0.08f else 0.03f
            )
            .clip(FrequencyShapes.HeroCardShape)
            .then(
                if (canOpenHabit) {
                    Modifier.clickable { onOpenHabit?.invoke(habitIdForCard!!) }
                } else {
                    Modifier
                }
            )
            .testTag("frequency_orbit_spotlight_card")
    ) {
        AnimatedContent(
            targetState = achievement,
            transitionSpec = {
                if (isEInk) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    fadeIn(tween(90)) togetherWith fadeOut(tween(65))
                }
            },
            label = "orbit_spotlight_content"
        ) { ach ->
            val (rarityLabel, rarityColor) = rarityDisplayMeta(ach.rarity, language, isLightSurface || isEInk)
            val categoryLabel = orbitCategoryLabel(ach.category, language)
            val target = ach.targetValue.coerceAtLeast(1)
            val fraction = if (ach.isUnlocked) 1f else (ach.currentValue.toFloat() / target.toFloat()).coerceIn(0f, 1f)
            val pct = (fraction * 100f).toInt().coerceIn(0, 100)
            val unlockedDateText = remember(ach.unlockTimestamp, ach.unlockDateStr, language) {
                ach.unlockTimestamp?.let { ts ->
                    val locale = when (language) {
                        "de" -> Locale.GERMAN
                        "fr" -> Locale.FRENCH
                        "zh" -> Locale.SIMPLIFIED_CHINESE
                        "ka" -> Locale.forLanguageTag("ka")
                        "ru" -> Locale.forLanguageTag("ru")
                        else -> Locale.US
                    }
                    val pat = if (language == "ru") "d MMMM yyyy" else "d. MMMM yyyy"
                    SimpleDateFormat(pat, locale).format(Date(ts))
                } ?: ach.unlockDateStr.orEmpty()
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    FrequencySealBadge(
                        rarity = ach.rarity,
                        iconKey = ach.iconKey,
                        isUnlocked = ach.isUnlocked,
                        size = 54.dp,
                        habitColor = ach.habitColor,
                        progressFraction = if (!ach.isUnlocked && fraction > 0f) fraction else null
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${rarityLabel.uppercase(Locale.getDefault())} · ${categoryLabel.uppercase(Locale.getDefault())}",
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 10.sp,
                                letterSpacing = 0.85.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (ach.isUnlocked) rarityColor else palette.mutedMeta,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (ach.isUnlocked) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(if (isEInk) Color(0xFF047857) else SuccessGreen, CircleShape)
                                )
                            }
                        }

                        Text(
                            text = if (!ach.isUnlocked && ach.isSecret) "???" else ach.title,
                            fontFamily = FrequencySerifFontFamily,
                            fontSize = 20.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = ach.description,
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            color = palette.mutedMeta,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val canDelete = onDeleteAchievement != null &&
                        (ach.milestoneReward != null || (ach.finishableHabit != null && ach.finishableHabit.isCompletedGoal))
                    if (canDelete || onDismiss != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.align(Alignment.Top)
                        ) {
                            if (canDelete) {
                                IconButton(
                                    onClick = { onDeleteAchievement?.invoke(ach) },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .testTag("orbit_spotlight_delete_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = tr(language, "Löschen", "წაშლა", "删除", "Delete", "Supprimer"),
                                        tint = FailedRed.copy(alpha = 0.85f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            if (onDismiss != null) {
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .testTag("orbit_spotlight_close_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = tr(language, "Schließen", "დახურვა", "关闭", "Close", "Fermer"),
                                        tint = palette.mutedMeta,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(if (isEInk) Color(0xFFCBD5E1) else palette.borderSubtle)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val progressSummary = if (ach.isUnlocked) {
                            unlockedDateText.ifBlank { ach.triggerDetail }
                        } else {
                            val baseDetail = ach.triggerDetail.ifBlank { "${ach.currentValue.coerceAtMost(target)} / $target" }
                            if (target > 1) "$baseDetail ($pct%)" else baseDetail
                        }
                        Text(
                            text = progressSummary,
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 11.5.sp,
                            color = if (ach.isUnlocked) (if (isEInk) Color(0xFF047857) else SuccessGreen) else palette.mutedMeta,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        LinearProgressIndicator(
                            progress = { if (ach.isUnlocked) 1f else fraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = if (ach.isUnlocked) (if (isEInk) Color(0xFF047857) else SuccessGreen) else rarityColor,
                            trackColor = palette.elevatedBg
                        )
                    }

                    val reward = ach.milestoneReward
                    val achHabitId = ach.habitId
                    val hasRightAction = (reward != null && ach.isUnlocked) || (achHabitId != null && onOpenHabit != null)
                    if (hasRightAction) {
                        Spacer(modifier = Modifier.width(12.dp))
                    }

                    when {
                        reward != null && ach.isUnlocked && !reward.isRedeemed -> {
                            val onAccent = if (palette.accent.luminance() > 0.58f) Color.Black else Color.White
                            Surface(
                                onClick = { onRedeemReward(reward.id, true) },
                                shape = FrequencyShapes.ChipShape,
                                color = palette.accent,
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = tr(language, "Einlösen", "გამოყენება", "兑现", "Redeem", "Utiliser"),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = onAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        reward != null && ach.isUnlocked && reward.isRedeemed -> {
                            val redeemedTint = if (isEInk) Color(0xFF047857) else SuccessGreen
                            Surface(
                                onClick = { onRedeemReward(reward.id, false) },
                                shape = FrequencyShapes.ChipShape,
                                color = if (isEInk) lerp(palette.cardBg, SuccessGreen, 0.10f) else SuccessGreen.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, redeemedTint.copy(alpha = 0.48f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = redeemedTint,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = tr(language, "Eingelöst", "გამოყენებული", "已兑现", "Redeemed", "Utilisé"),
                                        fontFamily = FrequencyDisplayFontFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = redeemedTint
                                    )
                                }
                            }
                        }
                        achHabitId != null && onOpenHabit != null -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier
                                    .clip(FrequencyShapes.ChipShape)
                                    .clickable { onOpenHabit(achHabitId) }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                    .testTag("orbit_spotlight_view_habit")
                            ) {
                                Text(
                                    text = tr(language, "Gewohnheit", "ჩვევა", "查看习惯", "View Habit", "Voir habitude"),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accentLuminous
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = palette.accentLuminous,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun orbitCategoryLabel(category: FrequencyCategory, language: String): String = when (category) {
    FrequencyCategory.STREAKS -> tr(language, "Serien", "სერიები", "连续", "Streaks", "Séries")
    FrequencyCategory.COMPLETIONS -> tr(language, "Abschlüsse", "შესრულებები", "打卡", "Completions", "Réussites")
    FrequencyCategory.PERFECT_DAYS -> tr(language, "Perfekt", "სრულყოფილი", "完美日", "Perfect Days", "Parfaits")
    FrequencyCategory.SIGNALS -> tr(language, "Impulse", "იმპულსები", "脉冲", "Impulses", "Impulsions")
    FrequencyCategory.CUSTOM -> tr(language, "Ziele", "მიზნები", "目标", "Goals", "Objectifs")
}
