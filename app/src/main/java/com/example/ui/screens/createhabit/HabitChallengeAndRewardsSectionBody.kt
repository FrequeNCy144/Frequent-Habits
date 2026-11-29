package com.example.ui.screens.createhabit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.MilestoneReward
import com.example.tr
import com.example.ui.components.AppSegmentedButton
import com.example.ui.components.AppTextField
import com.example.ui.components.InfoIconButton
import com.example.ui.dialogs.STANDARD_TROPHIES
import com.example.ui.theme.*

@Composable
internal fun HabitChallengeAndRewardsSectionBody(
    language: String,
    activeColor: Color,
    isEInk: Boolean,
    isNumeric: Boolean,
    isNegative: Boolean,
    unit: String,
    targetValue: String,
    isFinishable: Boolean,
    onFinishableChange: (Boolean) -> Unit,
    totalTargetValue: String,
    onTotalTargetValueChange: (String) -> Unit,
    difficulty: String,
    onDifficultyChange: (String) -> Unit,
    challengeMode: String,
    onChallengeModeChange: (String) -> Unit,
    challengeSuccessRate: Int,
    onChallengeSuccessRateChange: (Int) -> Unit,
    milestoneRewards: List<MilestoneReward>,
    onAddRewardClick: () -> Unit,
    onRemoveReward: (MilestoneReward) -> Unit,
    onShowInfoDialog: (String, String) -> Unit
) {
    val effectiveAccent = if (isEInk) Color(0xFF111115) else activeColor
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Goal Horizon: Routine vs Challenge / Finishable Goal
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = tr(language, "Ziel-Horizont", "მიზნის ტიპი", "目标周期", "Goal Horizon", "Horizon d'objectif"),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(
                    onClick = {
                        onShowInfoDialog(
                            tr(language, "Ziel-Horizont & Abschließbare Ziele", "მიზნის ჰორიზონტი", "目标周期与可达成目标", "Goal Horizon & Finishable Goals", "Horizon et objectifs atteignables"),
                            tr(
                                language,
                                "• Dauerhafte Routine: Für fortlaufende Gewohnheiten ohne festes Enddatum.\n\n• Abschließbares Ziel / Challenge: Sammle z. B. 30 erfolgreiche Tage oder 300 Seiten insgesamt. Sobald erreicht, wandert das Ziel in deine Ruhmeshalle!",
                                "• მუდმივი ჩვევა: უვადო ჩვევებისთვის.\n\n• დასრულებადი მიზანი / გამოწვევა: მიაღწიეთ კონკრეტულ მიზანს (მაგ. 30 დღე).",
                                "• 持续习惯：无固定结束日期的长期习惯。\n\n• 可达成目标/挑战：累计达到设定天数或总量后自动封存至成就馆！",
                                "• Ongoing Routine: Continuous habits with no end date.\n\n• Finishable Goal / Challenge: Accumulate target days or total units (e.g. 30 days or 300 pages) to master and archive into your Hall of Fame!",
                                "• Routine continue : habitudes sans date de fin.\n\n• Défi / Objectif final : atteignez un total de jours ou d'unités pour entrer au Panthéon !"
                            )
                        )
                    },
                    modifier = Modifier.size(20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = tr(language, "Info", "ინფო", "说明", "Info", "Info"),
                        tint = TextSecondary.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            AppSegmentedButton(
                options = listOf(
                    tr(language, "Dauerhaft", "მუდმივი", "持续习惯", "Ongoing", "Continu"),
                    if (isNegative) {
                        tr(language, "Tage-Challenge", "გამოწვევა", "天数挑战", "Challenge", "Défi")
                    } else {
                        tr(language, "Festes Ziel", "დასრულებადი", "可达成目标", "Finishable Goal", "Objectif fini")
                    }
                ),
                selectedIndex = if (isFinishable) 1 else 0,
                onOptionSelected = { index -> onFinishableChange(index == 1) },
                accentColor = effectiveAccent,
                testTagPrefix = "goal_horizon"
            )

            AnimatedVisibility(visible = isFinishable) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isEInk) AppCard else ProgressTrack.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = when {
                                challengeMode == "STREAK" -> tr(language, "Ziel-Streak (Tage am Stück)", "სამიზნე სტრიკი", "目标连续天数", "Target Streak (Days)", "Série cible (jours)")
                                challengeMode == "SUCCESS_RATE" -> tr(language, "Challenge-Zeitraum (Tage)", "გამოწვევის დღეები", "挑战周期天数", "Challenge Days", "Durée du défi (jours)")
                                isNegative -> tr(language, "Challenge-Dauer (Tage)", "გამოწვევის დღეები", "挑战天数", "Challenge Duration (Days)", "Durée du défi (jours)")
                                !isNumeric -> tr(language, "Ziel-Anzahl (Tage)", "სამიზნე დღეები", "目标达成天数", "Target Days", "Jours cibles")
                                else -> {
                                    val u = if (unit.isNotBlank()) " ($unit)" else ""
                                    tr(language, "Gesamtziel$u", "საერთო მიზანი$u", "总目标$u", "Total Target$u", "Objectif total$u")
                                }
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        AppTextField(
                            value = totalTargetValue,
                            onValueChange = { input ->
                                if (input.isEmpty() || input.matches(Regex("""^\d*([.,]\d*)?$"""))) {
                                    onTotalTargetValueChange(input)
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            placeholderText = "30",
                            accentColor = effectiveAccent,
                            singleLine = true,
                            testTag = "input_total_target_value"
                        )

                        ChallengeSettingsSection(
                            language = language,
                            challengeMode = challengeMode,
                            onChallengeModeChange = onChallengeModeChange,
                            challengeSuccessRate = challengeSuccessRate,
                            onChallengeSuccessRateChange = onChallengeSuccessRateChange,
                            isNegative = isNegative,
                            onShowInfoDialog = onShowInfoDialog
                        )

                        HabitDifficultySection(
                            language = language,
                            difficulty = difficulty,
                            onDifficultyChange = onDifficultyChange,
                            onShowInfoDialog = onShowInfoDialog
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            color = if (isEInk) Color(0xFF111115).copy(alpha = 0.35f) else AppBorder.copy(alpha = 0.6f),
            thickness = 1.dp
        )

        // 2. Milestone Rewards
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = tr(language, "Meilenstein-Belohnungen", "ჯილდოები", "里程碑奖励", "Milestone Rewards", "Récompenses d'étape"),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                InfoIconButton(
                    title = tr(language, "Meilenstein-Belohnungen", "ჯილდოები", "里程碑奖励", "Milestone Rewards", "Récompenses"),
                    explanation = tr(
                        language,
                        "Verknüpfe persönliche Belohnungen direkt mit Meilensteinen (z. B. 30 Tage Serie = neues Buch). Sobald erreicht, schaltet sich deine Belohnung frei!",
                        "დააკავშირეთ ჯილდოები მიღწევებთან (მაგ. 30-დღიანი სერია).",
                        "将个人奖励与里程碑绑定（如连续 30 天 = 买一本新书）。达成目标后立即解锁！",
                        "Link personal rewards directly to milestones (e.g. 30-day streak = new book). Unlocked automatically when hit!",
                        "Associez des récompenses personnelles à vos paliers (ex. série de 30 jours)."
                    ),
                    onClick = { t, e -> onShowInfoDialog(t, e) }
                )
            }

            milestoneRewards.forEach { reward ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isEInk) AppCard else ProgressTrack,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = reward.rewardText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            val condText = when (reward.conditionType) {
                                "STREAK" -> tr(language, "${reward.conditionValue} Tage Serie", "${reward.conditionValue} დღის სერია", "${reward.conditionValue} 天连续", "${reward.conditionValue} Day Streak", "Série de ${reward.conditionValue} jours")
                                "COMPLETIONS" -> tr(language, "${reward.conditionValue} Erledigungen", "${reward.conditionValue} შესრულება", "${reward.conditionValue} 次完成", "${reward.conditionValue} Completions", "${reward.conditionValue} réussites")
                                "TROPHY_COUPLED" -> {
                                    val trophy = STANDARD_TROPHIES.find { it.id == reward.trophyId }
                                    trophy?.let {
                                        tr(language, "Trophäe: ${it.titleDe}", "ტროფი: ${it.titleKa}", "奖杯：${it.titleZh}", "Trophy: ${it.titleEn}", "Trophée : ${it.titleEn}")
                                    } ?: (reward.trophyId ?: "")
                                }
                                else -> ""
                            }
                            if (condText.isNotEmpty()) {
                                Text(
                                    text = condText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        IconButton(
                            onClick = { onRemoveReward(reward) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = tr(language, "Belohnung entfernen", "წაშლა", "删除奖励", "Delete reward", "Supprimer"),
                                tint = FailedRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onAddRewardClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, borderColor),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = ProgressTrack.copy(alpha = 0.5f),
                    contentColor = TextPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tr(language, "Belohnung hinzufügen", "დაამატე ჯილდო", "添加奖励", "Add Reward", "Ajouter une récompense"),
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
