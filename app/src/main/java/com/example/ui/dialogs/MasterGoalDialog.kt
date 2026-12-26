package com.example.ui.dialogs
import com.frequent.habits.R

import androidx.compose.ui.res.painterResource

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.Habit
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.theme.*

@Composable
fun MasterGoalDialog(
    habit: Habit,
    totalAchievedValue: Float,
    rewardTitle: String? = null,
    language: String,
    accentColor: Color = PrimaryViolet,
    onDismiss: () -> Unit,
    onConfirmMastered: (reflectionNote: String, claimReward: Boolean) -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val habitColor = HabitIconMapping.getColor(habit.color)
    val displayHabitColor = when {
        !isEInk -> habitColor
        habitColor.luminance() > 0.62f -> Color(0xFFD97706)
        else -> lerp(habitColor, Color(0xFF0F172A), 0.18f)
    }
    val effectiveTrophyTint = if (isEInk) Color(0xFFD97706) else HabitYellow
    val isNumerical = habit.type == "NUMBER" || habit.type == "NUMERICAL" || (habit.targetValue > 1f && habit.type != "BINARY")
    val formattedAchieved = if (totalAchievedValue % 1f == 0f) totalAchievedValue.toInt().toString() else totalAchievedValue.toString()
    val formattedTarget = if ((habit.totalTargetValue ?: 0f) % 1f == 0f) (habit.totalTargetValue?.toInt() ?: 0).toString() else (habit.totalTargetValue ?: 0f).toString()
    val unitStr = if (habit.unit.isNotBlank()) " ${habit.unit}" else if (!isNumerical) " " + tr(language, "Tage", "დღე", "天", "days", "jours") else ""

    Dialog(
        onDismissRequest = {
            if (rewardTitle.isNullOrBlank()) {
                onConfirmMastered("", false)
            } else {
                onDismiss()
            }
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.DialogShape,
                    accentTint = effectiveTrophyTint,
                    tintStrength = if (isEInk) 0.04f else 0.05f,
                    borderColor = effectiveTrophyTint.copy(alpha = if (isEInk) 0.75f else 0.55f),
                    borderWidth = 1.5.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(effectiveTrophyTint.copy(alpha = if (isEInk) 0.08f else 0.16f))
                        .border(2.dp, effectiveTrophyTint, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_trophy),
                        contentDescription = null,
                        tint = effectiveTrophyTint,
                        modifier = Modifier.size(42.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (habit.isNegative) {
                            tr(language, "Challenge gemeistert! 🏆", "გამოწვევა შესრულებულია! 🏆", "挑战成功！🏆", "Challenge Mastered! 🏆", "Défi relevé ! 🏆")
                        } else {
                            tr(language, "Ziel gemeistert! 🏆", "მიზანი მიღწეულია! 🏆", "目标达成！🏆", "Goal Mastered! 🏆", "Objectif maîtrisé ! 🏆")
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontFamily = FrequencyDisplayFontFamily,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = habit.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = FrequencyDisplayFontFamily,
                        color = displayHabitColor,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    val celebrationText = if (habit.isNegative) {
                        when (habit.challengeMode) {
                            "STREAK" -> tr(
                                language,
                                "Glückwunsch! Du hast $formattedAchieved Tage fehlerfreien Streak am Stück durchgehalten und die Challenge gemeistert!",
                                "გილოცავთ! თქვენ შეინარჩუნეთ $formattedAchieved დღიანი უწყვეტი სტრიკი!",
                                "祝贺！你已达成连续 $formattedAchieved 天不破戒的惊人记录，挑战成功！",
                                "Congratulations! You maintained an unbroken streak of $formattedAchieved days and conquered the challenge!",
                                "Félicitations ! Vous avez maintenu une série ininterrompue de $formattedAchieved jours et relevé le défi !"
                            )
                            "SUCCESS_RATE" -> tr(
                                language,
                                "Glückwunsch! Du hast die Challenge über $formattedTarget Tage mit deiner Zielquote erfolgreich abgeschlossen!",
                                "გილოცავთ! თქვენ წარმატებით დაასრულეთ $formattedTarget დღიანი გამოწვევა!",
                                "祝贺！你已成功在 $formattedTarget 天内达成目标成功率，挑战成功！",
                                "Congratulations! You successfully completed the $formattedTarget-day challenge with your target rate!",
                                "Félicitations ! Vous avez réussi le défi sur $formattedTarget jours avec votre taux cible !"
                            )
                            else -> tr(
                                language,
                                "Glückwunsch! Du hast $formattedAchieved abstinente Tage gesammelt und die Challenge gemeistert!",
                                "გილოცავთ! თქვენ შეაგროვეთ $formattedAchieved სუფთა დღე!",
                                "祝贺！你已累计达成 $formattedAchieved 个清爽天数，挑战成功！",
                                "Congratulations! You accumulated $formattedAchieved clean days and conquered the challenge!",
                                "Félicitations ! Vous avez accumulé $formattedAchieved jours sobres et relevé le défi !"
                            )
                        }
                    } else {
                        tr(
                            language,
                            "Glückwunsch! Du hast $formattedAchieved von $formattedTarget$unitStr erreicht und dieses Ziel erfolgreich abgeschlossen.",
                            "გილოცავთ! თქვენ მიაღწიეთ $formattedAchieved / $formattedTarget$unitStr და წარმატებით დაასრულეთ ეს მიზანი.",
                            "祝贺！你已完成 $formattedAchieved / $formattedTarget$unitStr，成功达成目标！",
                            "Congratulations! You reached $formattedAchieved of $formattedTarget$unitStr and mastered this goal.",
                            "Félicitations ! Vous avez atteint $formattedAchieved sur $formattedTarget$unitStr et accompli cet objectif."
                        )
                    }
                    Text(
                        text = celebrationText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FrequencyBodyFontFamily,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }

                if (!rewardTitle.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .frequencyCardSurface(
                                palette = palette,
                                shape = FrequencyShapes.ControlShape,
                                accentTint = palette.accent,
                                tintStrength = if (isEInk) 0.06f else 0.12f,
                                borderColor = palette.accent.copy(alpha = if (isEInk) 0.75f else 0.45f),
                                borderWidth = 1.dp
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(text = "🎁", fontSize = 26.sp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr(language, "Deine Belohnung", "თქვენი ჯილდო", "你的奖励", "Your Reward", "Votre récompense"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    color = palette.accentLuminous,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = rewardTitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = FrequencyBodyFontFamily,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (!rewardTitle.isNullOrBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FrequencySecondaryButton(
                            text = tr(language, "Klasse! 🎉", "გასაოცარია! 🎉", "太棒了！🎉", "Awesome! 🎉", "Génial ! 🎉"),
                            onClick = { onConfirmMastered("", false) },
                            accentColor = accentColor,
                            minHeight = 52.dp,
                            maxLines = 2,
                            modifier = Modifier.weight(1f),
                            testTag = "master_goal_awesome_button"
                        )

                        FrequencyPrimaryButton(
                            text = tr(language, "Einlösen 🎁", "გამოისყიდე 🎁", "兑换奖励 🎁", "Claim 🎁", "Réclamer 🎁"),
                            onClick = { onConfirmMastered("", true) },
                            accentColor = accentColor,
                            containerColor = if (isEInk) Color(0xFFD97706) else HabitYellow,
                            contentColor = if (isEInk) Color.White else Color.Black,
                            minHeight = 52.dp,
                            maxLines = 2,
                            modifier = Modifier.weight(1f),
                            testTag = "master_goal_claim_button"
                        )
                    }
                } else {
                    FrequencyPrimaryButton(
                        text = tr(language, "Abschließen 🏆", "დასრულება 🏆", "完成 🏆", "Complete 🏆", "Terminer 🏆"),
                        onClick = { onConfirmMastered("", false) },
                        accentColor = accentColor,
                        containerColor = if (isEInk) Color(0xFFD97706) else HabitYellow,
                        contentColor = if (isEInk) Color.White else Color.Black,
                        minHeight = 52.dp,
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "master_goal_complete_button"
                    )
                }
            }
        }
    }
}
