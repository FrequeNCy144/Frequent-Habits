package com.example.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.MilestoneReward
import com.example.tr
import com.example.ui.theme.*

@Composable
fun CustomRewardCatalogItem(
    achievement: FrequencyAchievement,
    reward: MilestoneReward,
    language: String,
    palette: FrequencyPalette,
    onRedeem: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val isEInk = palette.isEInk
    val isLightMode = !palette.isDark && !isEInk
    val effectiveAccent = palette.accent
    val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (isEInk) lerp(effectiveAccent, Color.Black, 0.25f) else lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    val progress = (achievement.currentValue.toFloat() / achievement.targetValue.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val isReached = achievement.isUnlocked
    val isRedeemed = reward.isRedeemed

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape,
                borderColor = if (isReached) palette.accent.copy(alpha = if (isEInk) 0.72f else 0.52f) else palette.border
            )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FrequencySealBadge(
                    rarity = FrequencyRarity.CUSTOM,
                    iconKey = "gift",
                    isUnlocked = isReached,
                    size = 40.dp,
                    habitColor = achievement.habitColor,
                    progressFraction = if (!isReached) progress else null
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = reward.rewardText,
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 14.5.sp,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            RarityPill(
                                rarity = FrequencyRarity.CUSTOM,
                                language = language,
                                isEInk = isEInk,
                                isLightMode = isLightMode,
                                compact = true
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = "Delete",
                                tint = TextPrimary.copy(alpha = 0.78f),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }

                    if (achievement.habitName != null) {
                        Text(
                            text = achievement.habitName,
                            fontFamily = FrequencyBodyFontFamily,
                            color = palette.mutedMeta,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr(language, "Fortschritt", "პროგრესი", "进度", "Progress", "Progression"),
                    fontFamily = FrequencyBodyFontFamily,
                    color = palette.mutedMeta,
                    fontSize = 11.sp
                )
                Text(
                    text = if (reward.conditionType == "GOAL_COMPLETE") "${achievement.currentValue}%" else "${achievement.currentValue} / ${achievement.targetValue}",
                    fontFamily = FrequencyDisplayFontFamily,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = palette.accent,
                trackColor = palette.border
            )

            if (isReached) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isRedeemed) {
                        Surface(
                            onClick = { onRedeem(false) },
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
                                    Icons.Default.Check,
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
                            onClick = { onRedeem(true) },
                            shape = FrequencyShapes.ChipShape,
                            color = effectiveAccent,
                            border = BorderStroke(
                                width = if (isEInk) 1.5.dp else 1.dp,
                                color = selectedRim
                            )
                        ) {
                            Text(
                                text = tr(language, "Jetzt einlösen 🎁", "გამოყენება 🎁", "立即兑现 🎁", "Redeem now 🎁", "Utiliser 🎁"),
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = onAccentColor,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FinishableGoalCatalogItem(
    achievement: FrequencyAchievement,
    language: String,
    palette: FrequencyPalette,
    onOpenHabit: (() -> Unit)? = null,
    onDeleteGoal: (() -> Unit)? = null
) {
    val isEInk = palette.isEInk
    val isLightMode = !palette.isDark && !isEInk
    val progress = (achievement.currentValue.toFloat() / achievement.targetValue.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val isReached = achievement.isUnlocked

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape,
                borderColor = if (isReached) SuccessGreen.copy(alpha = if (isEInk) 0.72f else 0.45f) else palette.border
            )
            .clip(FrequencyShapes.CardShape)
            .then(
                if (onOpenHabit != null) Modifier.clickable(onClick = onOpenHabit)
                else Modifier
            )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FrequencySealBadge(
                    rarity = FrequencyRarity.CUSTOM,
                    iconKey = "target",
                    isUnlocked = isReached,
                    size = 40.dp,
                    habitColor = achievement.habitColor,
                    progressFraction = if (!isReached) progress else null
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = achievement.title,
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 14.5.sp,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        RarityPill(
                            rarity = FrequencyRarity.CUSTOM,
                            language = language,
                            isEInk = isEInk,
                            isLightMode = isLightMode,
                            compact = true
                        )
                    }
                    Text(
                        text = if (isReached) {
                            tr(language, "Endziel gemeistert ✓", "მიზანი მიღწეულია ✓", "终点目标已达成 ✓", "Goal mastered ✓", "Objectif maîtrisé ✓")
                        } else {
                            tr(language, "Aktives Endziel", "აქტიური მიზანი", "进行中的目标", "Active End Goal", "Objectif actif")
                        },
                        fontFamily = FrequencyBodyFontFamily,
                        color = if (isReached) (if (isEInk) Color(0xFF047857) else SuccessGreen) else palette.mutedMeta,
                        fontSize = 12.sp
                    )
                }

                if (isReached && onDeleteGoal != null) {
                    IconButton(
                        onClick = onDeleteGoal,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = tr(language, "Löschen", "წაშლა", "删除", "Delete", "Supprimer"),
                            tint = TextPrimary.copy(alpha = 0.72f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else if (onOpenHabit != null) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = palette.mutedMeta,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr(language, "Zielfortschritt", "პროგრესი", "目标进度", "Goal Progress", "Progression"),
                    fontFamily = FrequencyBodyFontFamily,
                    color = palette.mutedMeta,
                    fontSize = 11.sp
                )
                Text(
                    text = "${achievement.currentValue} / ${achievement.targetValue}",
                    fontFamily = FrequencyDisplayFontFamily,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (isReached) SuccessGreen else palette.accent,
                trackColor = palette.border
            )
        }
    }
}

@Composable
fun FrequencyAchievementDetailDialog(
    achievement: FrequencyAchievement,
    language: String,
    palette: FrequencyPalette,
    onDismiss: () -> Unit,
    onOpenHabit: ((Int) -> Unit)? = null,
    onRedeemReward: ((Int, Boolean) -> Unit)? = null,
    onDeleteAchievement: ((FrequencyAchievement) -> Unit)? = null
) {
    val isEInk = palette.isEInk
    val isLightSurface = !palette.isDark
    val target = achievement.targetValue.coerceAtLeast(1)
    val fraction = if (achievement.isUnlocked) 1f else (achievement.currentValue.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    val pct = (fraction * 100f).toInt().coerceIn(0, 100)
    val (_, rarityColor) = rarityDisplayMeta(achievement.rarity, language, isLightSurface || isEInk)
    val reward = achievement.milestoneReward
    val canDelete = onDeleteAchievement != null &&
        (reward != null || (achievement.finishableHabit != null && achievement.finishableHabit.isCompletedGoal))

    Dialog(onDismissRequest = onDismiss) {
        FrequencyDialogSurface(
            accentColor = palette.accent,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FrequencySealBadge(
                    rarity = achievement.rarity,
                    iconKey = achievement.iconKey,
                    isUnlocked = achievement.isUnlocked,
                    size = 54.dp,
                    habitColor = achievement.habitColor,
                    progressFraction = if (!achievement.isUnlocked && fraction > 0f) fraction else null
                )
                Spacer(modifier = Modifier.height(10.dp))
                RarityPill(
                    rarity = achievement.rarity,
                    language = language,
                    isEInk = isEInk,
                    isLightMode = isLightSurface
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (!achievement.isUnlocked && achievement.isSecret) "???" else achievement.title,
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = achievement.description,
                    fontFamily = FrequencyBodyFontFamily,
                    fontSize = 13.5.sp,
                    color = palette.mutedMeta,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    color = palette.elevatedBg,
                    shape = FrequencyShapes.ControlShape,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr(language, "Fortschritt & Status", "სტატუსი და პროგრესი", "进度与条件", "Progress & Status", "Progression & Statut"),
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "${achievement.currentValue.coerceAtMost(target)} / $target ($pct%)",
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (achievement.isUnlocked) (if (isEInk) Color(0xFF047857) else SuccessGreen) else rarityColor
                            )
                        }
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = if (achievement.isUnlocked) (if (isEInk) Color(0xFF047857) else SuccessGreen) else rarityColor,
                            trackColor = palette.cardBg
                        )
                        Text(
                            text = achievement.triggerDetail,
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 12.5.sp,
                            color = if (achievement.isUnlocked) (if (isEInk) Color(0xFF047857) else SuccessGreen) else palette.mutedMeta
                        )
                    }
                }
                if (reward != null && achievement.isUnlocked && onRedeemReward != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val redeemed = reward.isRedeemed
                    OutlinedButton(
                        onClick = { onRedeemReward(reward.id, !redeemed) },
                        shape = FrequencyShapes.ControlShape,
                        border = BorderStroke(1.dp, if (redeemed) SuccessGreen else palette.accent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (redeemed) {
                                tr(language, "Eingelöst ✓ (rückgängig)", "გამოყენებული ✓", "已兑现 ✓", "Redeemed ✓ (undo)", "Utilisé ✓")
                            } else {
                                tr(language, "Belohnung einlösen", "ჯილდოს გამოყენება", "兑现奖励", "Redeem Reward", "Utiliser la récompense")
                            },
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (redeemed) (if (isEInk) Color(0xFF047857) else SuccessGreen) else palette.accentLuminous
                        )
                    }
                }
                if (achievement.habitId != null && onOpenHabit != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenHabit(achievement.habitId)
                        },
                        shape = FrequencyShapes.ControlShape,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = tr(language, "Gewohnheit ansehen", "ჩვევის ნახვა", "查看习惯详情", "View Habit", "Voir l'habitude"),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                }
                if (canDelete) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { onDeleteAchievement?.invoke(achievement) },
                        shape = FrequencyShapes.ControlShape,
                        border = BorderStroke(1.dp, FailedRed.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("detail_dialog_delete_button")
                    ) {
                        Text(
                            text = tr(language, "Ziel / Belohnung löschen", "მიზნის წაშლა", "删除目标 / 奖励", "Delete Goal / Reward", "Supprimer"),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FailedRed
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                FrequencyPrimaryButton(
                    text = tr(language, "Verstanden", "გასაგებია", "知道了", "Got it", "Compris"),
                    onClick = onDismiss,
                    accentColor = palette.accent,
                    minHeight = 44.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
