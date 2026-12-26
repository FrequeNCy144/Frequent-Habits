package com.example.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Habit
import com.example.data.MilestoneReward
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.theme.*

@Composable
fun PersonalGoalsSection(
    masteredGoals: List<Habit>,
    customAchievements: List<FrequencyAchievement>,
    allMilestoneRewards: List<MilestoneReward>,
    language: String,
    accentColor: Color,
    onRedeemReward: (Int, Boolean) -> Unit,
    onDeleteReward: (MilestoneReward) -> Unit,
    onViewHabitStats: (Habit) -> Unit,
    onDeleteMasteredGoal: (Habit) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (isEInk) lerp(effectiveAccent, Color.Black, 0.25f) else lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)

    // Attach at most one primary reward to each MasteredGoalCard (preferring GOAL_COMPLETE reward)
    val attachedRewardByHabitId = remember(masteredGoals, allMilestoneRewards) {
        masteredGoals.associate { goal ->
            val reward = allMilestoneRewards.firstOrNull { it.habitId == goal.id && it.conditionType == "GOAL_COMPLETE" }
                ?: allMilestoneRewards.firstOrNull { it.habitId == goal.id }
            goal.id to reward
        }
    }
    val embeddedRewardIds = remember(attachedRewardByHabitId) {
        attachedRewardByHabitId.values.filterNotNull().map { it.id }.toSet()
    }
    val masteredHabitIds = remember(masteredGoals) {
        masteredGoals.map { it.id }.toSet()
    }

    val remainingCustomItems = remember(customAchievements, embeddedRewardIds, masteredHabitIds) {
        customAchievements.filter { ach ->
            val reward = ach.milestoneReward
            when {
                reward != null -> reward.id !in embeddedRewardIds
                ach.finishableHabit != null -> ach.finishableHabit.id !in masteredHabitIds
                else -> true
            }
        }.sortedWith(
            compareByDescending<FrequencyAchievement> { it.isUnlocked && it.milestoneReward?.isRedeemed == false }
                .thenByDescending { !it.isUnlocked }
                .thenByDescending { it.currentValue.toFloat() / it.targetValue.coerceAtLeast(1).toFloat() }
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section Header (Reflect-only: goals & rewards are created inside habit creation/editing)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = tr(
                    language,
                    "Persönliche Ziele",
                    "პირადი მიზნები",
                    "个人目标",
                    "Personal Goals",
                    "Objectifs personnels"
                ),
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            val totalGoalsCount = masteredGoals.size + remainingCustomItems.size
            if (totalGoalsCount > 0) {
                Text(
                    text = "$totalGoalsCount",
                    fontFamily = FrequencyBodyFontFamily,
                    fontSize = 12.sp,
                    color = palette.mutedMeta
                )
            }
        }

        if (masteredGoals.isEmpty() && remainingCustomItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .frequencyCardSurface(
                        palette = palette,
                        shape = FrequencyShapes.CardShape
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = tr(
                            language,
                            "Noch keine persönlichen Ziele oder Belohnungen",
                            "მიზნები და ჯილდოები ჯერ არ არის",
                            "尚未设定个人目标与奖励",
                            "No personal goals or rewards yet",
                            "Aucun objectif ou récompense pour l'instant"
                        ),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = tr(
                            language,
                            "Lege beim Erstellen oder Bearbeiten einer Gewohnheit ein Endziel oder eine persönliche Belohnung fest – alles erscheint gesammelt hier.",
                            "მიუთითეთ მიზანი ან ჯილდო ჩვევის შექმნისას ან რედაქტირებისას.",
                            "在创建或编辑习惯时设定终点目标或个人奖励，都会统一展示在这里。",
                            "Set an end goal or personal reward when creating or editing a habit — everything comes together right here.",
                            "Définissez un objectif final ou une récompense lors de la création ou modification d'une habitude."
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = palette.mutedMeta,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // 1. Active Custom Rewards & Active Finishable Goals
            remainingCustomItems.forEach { ach ->
                val reward = ach.milestoneReward
                val activeHabit = ach.finishableHabit
                if (reward != null) {
                    PersonalRewardCard(
                        achievement = ach,
                        reward = reward,
                        language = language,
                        palette = palette,
                        effectiveAccent = effectiveAccent,
                        onAccent = onAccent,
                        selectedRim = selectedRim,
                        onRedeem = { redeemed -> onRedeemReward(reward.id, redeemed) },
                        onDelete = { onDeleteReward(reward) },
                        onOpenHabit = activeHabit?.let { h -> { onViewHabitStats(h) } }
                    )
                } else if (activeHabit != null) {
                    ActiveGoalProgressCard(
                        achievement = ach,
                        habit = activeHabit,
                        language = language,
                        palette = palette,
                        onClick = { onViewHabitStats(activeHabit) }
                    )
                }
            }

            // 2. Mastered Goals (with optional embedded attached reward)
            masteredGoals.forEach { habit ->
                MasteredGoalCard(
                    habit = habit,
                    language = language,
                    accentColor = accentColor,
                    attachedReward = attachedRewardByHabitId[habit.id],
                    onRedeemReward = onRedeemReward,
                    onViewStats = onViewHabitStats,
                    onDelete = onDeleteMasteredGoal
                )
            }
        }
    }
}

@Composable
private fun PersonalRewardCard(
    achievement: FrequencyAchievement,
    reward: MilestoneReward,
    language: String,
    palette: FrequencyPalette,
    effectiveAccent: Color,
    onAccent: Color,
    selectedRim: Color,
    onRedeem: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onOpenHabit: (() -> Unit)? = null
) {
    val isEInk = palette.isEInk
    val target = achievement.targetValue.coerceAtLeast(1)
    val progress = (achievement.currentValue.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    val isReached = achievement.isUnlocked
    val isGoalComplete = reward.conditionType == "GOAL_COMPLETE"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape,
                borderColor = if (isReached && !reward.isRedeemed) effectiveAccent.copy(alpha = if (isEInk) 0.72f else 0.52f) else palette.border
            )
            .then(
                if (onOpenHabit != null) Modifier.clickable { onOpenHabit() } else Modifier
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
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
                    Text(
                        text = reward.rewardText,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!achievement.habitName.isNullOrBlank()) {
                        Text(
                            text = achievement.habitName + if (isGoalComplete) {
                                " • " + tr(language, "Zielabschluss", "მიზანი", "目标达成", "Goal End", "Objectif")
                            } else "",
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 12.sp,
                            color = palette.mutedMeta,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = tr(language, "Belohnung löschen", "წაშლა", "删除奖励", "Delete reward", "Supprimer"),
                        tint = palette.mutedMeta,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(language, "Fortschritt", "პროგრესი", "进度", "Progress", "Progression"),
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 11.sp,
                        color = palette.mutedMeta
                    )
                    Text(
                        text = if (isGoalComplete) "${achievement.currentValue}%" else "${achievement.currentValue} / ${achievement.targetValue}",
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = effectiveAccent,
                    trackColor = palette.border
                )
            }

            if (isReached) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (reward.isRedeemed) {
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
                                color = onAccent,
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
private fun ActiveGoalProgressCard(
    achievement: FrequencyAchievement,
    habit: Habit,
    language: String,
    palette: FrequencyPalette,
    onClick: () -> Unit
) {
    val isEInk = palette.isEInk
    val habitColor = HabitIconMapping.getColor(habit.color)
    val target = achievement.targetValue.coerceAtLeast(1)
    val progress = (achievement.currentValue.toFloat() / target.toFloat()).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape
            )
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(habitColor.copy(alpha = if (isEInk) 0.12f else 0.14f), CircleShape)
                        .border(1.dp, habitColor.copy(alpha = if (isEInk) 0.68f else 0.34f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = HabitIconMapping.getIcon(habit.icon),
                        contentDescription = habit.name,
                        tint = habitColor,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = habit.name,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = tr(language, "Aktives Endziel", "აქტიური მიზანი", "进行中的目标", "Active End Goal", "Objectif en cours"),
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 12.sp,
                        color = palette.mutedMeta
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = tr(language, "Details öffnen", "დეტალები", "查看详情", "Open details", "Ouvrir"),
                    tint = palette.mutedMeta,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = tr(language, "Zielfortschritt", "პროგრესი", "目标进度", "Goal Progress", "Progression"),
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 11.sp,
                        color = palette.mutedMeta
                    )
                    Text(
                        text = "${achievement.currentValue} / ${achievement.targetValue}",
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = habitColor,
                    trackColor = palette.border
                )
            }
        }
    }
}
