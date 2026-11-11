package com.example.ui.screens.createhabit

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.data.MilestoneReward
import com.example.tr
import com.example.ui.dialogs.*
import com.example.ui.theme.AppCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.*

@Composable
fun CreateHabitDialogsOverlay(
    showStartDatePicker: Boolean,
    startDateMillis: Long,
    onStartDateSelected: (Long) -> Unit,
    onDismissStartDatePicker: () -> Unit,
    showEndDatePicker: Boolean,
    endDateMillis: Long?,
    onEndDateSelected: (Long) -> Unit,
    onDismissEndDatePicker: () -> Unit,
    showAddRewardDialog: Boolean,
    onAddReward: (MilestoneReward) -> Unit,
    onDismissRewardDialog: () -> Unit,
    activeExplanation: Pair<String, String>?,
    onDismissExplanation: () -> Unit,
    showAddCustomDialog: Boolean,
    reminderToEditTime: String?,
    onConfirmReminder: (Int, Int) -> Unit,
    onDismissReminderDialog: () -> Unit,
    showStartDateWarningDialog: Boolean = false,
    onConfirmStartDateWarning: () -> Unit = {},
    onDismissStartDateWarning: () -> Unit = {},
    language: String
) {
    if (showStartDateWarningDialog) {
        AlertDialog(
            onDismissRequest = onDismissStartDateWarning,
            containerColor = AppCard,
            title = {
                Text(
                    text = tr(language, "Startdatum anpassen?", "სტარტის თარიღის შეცვლა?", "调整开始日期？", "Adjust Start Date?"),
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = tr(
                        language,
                        "Wenn du das Startdatum in die Zukunft verlegst (Neuanfang), werden alle früheren Einträge vor diesem Datum gelöscht. Möchtest du fortfahren?",
                        "თუ სტარტის თარიღს გადაიტან მომავალში, წაიშლება ამ თარიღამდე არსებული ყველა ჩანაწერი. გსურს გაგრძელება?",
                        "如果将开始日期推后（重新开始），该日期之前的旧记录将被删除。是否继续？",
                        "Moving the start date forward will delete all previous log entries prior to the new date for a fresh start. Do you want to proceed?"
                    ),
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmStartDateWarning,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) {
                    Text(
                        text = tr(language, "Ja, Einträge löschen", "დიახ, ჩანაწერების წაშლა", "是的，删除旧记录", "Yes, Delete Prior Logs"),
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissStartDateWarning) {
                    Text(
                        text = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel"),
                        color = TextSecondary
                    )
                }
            }
        )
    }

    if (showStartDatePicker) {
        val cal = Calendar.getInstance().apply { timeInMillis = startDateMillis }
        SimpleDatePickerDialog(
            initialYear = cal.get(Calendar.YEAR),
            initialMonth = cal.get(Calendar.MONTH),
            initialDay = cal.get(Calendar.DAY_OF_MONTH),
            onDateSelected = { year, month, day ->
                val selected = Calendar.getInstance().apply {
                    set(year, month, day, 0, 0, 0)
                }
                onStartDateSelected(selected.timeInMillis)
            },
            onDismiss = onDismissStartDatePicker
        )
    }

    if (showEndDatePicker) {
        val cal = Calendar.getInstance().apply {
            timeInMillis = endDateMillis ?: (startDateMillis + 30L * 86400000L)
        }
        SimpleDatePickerDialog(
            initialYear = cal.get(Calendar.YEAR),
            initialMonth = cal.get(Calendar.MONTH),
            initialDay = cal.get(Calendar.DAY_OF_MONTH),
            onDateSelected = { year, month, day ->
                val selected = Calendar.getInstance().apply {
                    set(year, month, day, 23, 59, 59)
                }
                onEndDateSelected(selected.timeInMillis)
            },
            onDismiss = onDismissEndDatePicker
        )
    }

    if (showAddRewardDialog) {
        AddMilestoneRewardDialog(
            language = language,
            onDismiss = onDismissRewardDialog,
            onAdd = onAddReward
        )
    }

    if (activeExplanation != null) {
        ExplanationDialog(
            title = activeExplanation.first,
            explanation = activeExplanation.second,
            onDismiss = onDismissExplanation
        )
    }

    if (showAddCustomDialog) {
        AddCustomReminderDialog(
            language = language,
            initialTime = reminderToEditTime,
            onDismiss = onDismissReminderDialog,
            onConfirm = onConfirmReminder
        )
    }
}
