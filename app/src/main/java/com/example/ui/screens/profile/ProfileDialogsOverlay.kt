package com.example.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.data.MilestoneReward
import com.example.tr
import com.example.ui.dialogs.EditProfileDialog
import com.example.ui.dialogs.ExplanationDialog
import com.example.ui.share.ProfileShareDialog
import com.example.ui.theme.FailedRed
import com.example.ui.theme.FrequencyBodyFontFamily
import com.example.ui.theme.FrequencyDialogButtons
import com.example.ui.theme.FrequencyDialogSurface
import com.example.ui.theme.FrequencyDisplayFontFamily
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProfileDialogsOverlay(
    showEditNameDialog: Boolean,
    userName: String,
    profileImageUri: String?,
    language: String,
    onSaveName: (String) -> Unit,
    onChangePhoto: () -> Unit,
    onDismissEditNameDialog: () -> Unit,
    activeExplanation: Pair<String, String>?,
    onDismissExplanation: () -> Unit,
    showProfileShareDialog: Boolean,
    onDismissProfileShareDialog: () -> Unit,
    habits: List<Habit>,
    allLogs: List<HabitLog>,
    habitToDelete: Habit?,
    onConfirmDeleteHabit: (Habit) -> Unit,
    onDismissDeleteHabit: () -> Unit,
    rewardToDelete: MilestoneReward? = null,
    onConfirmDeleteReward: (MilestoneReward) -> Unit = {},
    onDismissDeleteReward: () -> Unit = {},
    accentColor: Color = PrimaryViolet
) {
    if (showEditNameDialog) {
        EditProfileDialog(
            userName = userName,
            profileImageUri = profileImageUri ?: "",
            language = language,
            accentColor = accentColor,
            onSaveName = onSaveName,
            onChangePhoto = onChangePhoto,
            onDismiss = onDismissEditNameDialog
        )
    }

    if (activeExplanation != null) {
        ExplanationDialog(
            title = activeExplanation.first,
            explanation = activeExplanation.second,
            language = language,
            accentColor = accentColor,
            onDismiss = onDismissExplanation
        )
    }

    if (showProfileShareDialog) {
        ProfileShareDialog(
            userName = userName,
            profileImageUri = profileImageUri ?: "",
            habits = habits,
            logs = allLogs,
            language = language,
            onDismiss = onDismissProfileShareDialog,
            accentColor = accentColor
        )
    }

    habitToDelete?.let { habit ->
        Dialog(
            onDismissRequest = onDismissDeleteHabit,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            FrequencyDialogSurface(
                accentColor = accentColor,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(16.dp)
            ) { palette ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = tr(language, "Ziel löschen?", "მიზნის წაშლა?", "删除目标？", "Delete Goal?", "Supprimer l'objectif ?"),
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = FrequencyDisplayFontFamily,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(
                            language,
                            "Möchtest du „${habit.name}“ wirklich unwiderruflich aus deinen gemeisterten Zielen löschen?",
                            "ნამდვილად გსურთ წაშალოთ „${habit.name}“ მიღწეული მიზნებიდან?",
                            "确定要从已掌握的目标中永久删除“${habit.name}”吗？",
                            "Do you really want to permanently delete \"${habit.name}\" from your mastered goals?",
                            "Voulez-vous vraiment supprimer définitivement « ${habit.name} » de vos objectifs maîtrisés ?"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FrequencyBodyFontFamily,
                        color = TextSecondary
                    )
                    FrequencyDialogButtons(
                        dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                        confirmText = tr(language, "Löschen", "წაშლა", "删除", "Delete", "Supprimer"),
                        onDismiss = onDismissDeleteHabit,
                        onConfirm = { onConfirmDeleteHabit(habit) },
                        accentColor = accentColor,
                        confirmContainerColor = FailedRed,
                        dismissTestTag = "delete_goal_cancel_button",
                        confirmTestTag = "delete_goal_confirm_button"
                    )
                }
            }
        }
    }

    rewardToDelete?.let { reward ->
        Dialog(
            onDismissRequest = onDismissDeleteReward,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            FrequencyDialogSurface(
                accentColor = accentColor,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(16.dp)
            ) { _ ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = tr(language, "Belohnung löschen?", "ჯილდოს წაშლა?", "删除奖励？", "Delete Reward?", "Supprimer la récompense ?"),
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = FrequencyDisplayFontFamily,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(
                            language,
                            "Möchtest du die persönliche Belohnung „${reward.rewardText}“ wirklich entfernen?",
                            "ნამდვილად გსურთ პირადი ჯილდოს „${reward.rewardText}“ წაშლა?",
                            "确定移除个人奖励“${reward.rewardText}”吗？",
                            "Remove the personal reward \"${reward.rewardText}\"?",
                            "Supprimer la récompense personnelle « ${reward.rewardText} » ?"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FrequencyBodyFontFamily,
                        color = TextSecondary
                    )
                    FrequencyDialogButtons(
                        dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                        confirmText = tr(language, "Löschen", "წაშლა", "删除", "Delete", "Supprimer"),
                        onDismiss = onDismissDeleteReward,
                        onConfirm = { onConfirmDeleteReward(reward) },
                        accentColor = accentColor,
                        confirmContainerColor = FailedRed,
                        dismissTestTag = "delete_reward_cancel_button",
                        confirmTestTag = "delete_reward_confirm_button"
                    )
                }
            }
        }
    }
}
