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
    showTypeChangeWarningDialog: Boolean = false,
    onConfirmTypeChangeWarning: () -> Unit = {},
    onDismissTypeChangeWarning: () -> Unit = {},
    language: String
) {
    if (showTypeChangeWarningDialog) {
        AlertDialog(
            onDismissRequest = onDismissTypeChangeWarning,
            containerColor = AppCard,
            title = {
                Text(
                    text = tr(
                        language,
                        "Grundtyp oder Messart ändern?",
                        "ტიპის ან მიმართულების შეცვლა?",
                        "更改基础类型或计量方式？",
                        "Change Type or Direction?",
                        "Modifier le type ou la direction ?"
                    ),
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = tr(
                        language,
                        "Das nachträgliche Ändern von Richtung (Aufbauen ↔ Abgewöhnen) oder Messart (Ja/Nein ↔ Zahlenbasiert) berechnet alle Statistiken neu und wandelt bestehende Einträge um.\n\nBeim Wechsel von Zahlenbasiert auf Ja/Nein gehen erfasste Einzelwerte verloren (nur Erfüllung bleibt erhalten). Möchtest du fortfahren?",
                        "მიმართულების ან გაზომვის ტიპის შეცვლა გადაითვლის ყველა სტატისტიკას და გარდაქმნის არსებულ ჩანაწერებს. რიცხვითიდან დიახ/არაზე გადასვლისას კონკრეტული რიცხვები წაიშლება. გსურთ გაგრძელება?",
                        "更改目标方向（养成 ↔ 戒除）或计量方式（是/否 ↔ 数值）会重新计算所有统计数据并转换历史记录。\n\n从“数值”切换为“是/否”时，原有的具体数值将被精简为达成状态。确定继续吗？",
                        "Changing the direction (Build ↔ Quit) or measurement type (Yes/No ↔ Numeric) will recalculate all statistics and convert existing log entries.\n\nSwitching from Numeric to Yes/No drops detailed numeric values (keeping pass/fail status). Do you want to proceed?",
                        "Modifier la direction ou le type de mesure recalcule toutes les statistiques et convertit les entrées existantes (le passage de Numérique à Oui/Non supprime les valeurs détaillées). Continuer ?"
                    ),
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmTypeChangeWarning,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                ) {
                    Text(
                        text = tr(
                            language,
                            "Trotzdem speichern",
                            "მაინც შენახვა",
                            "仍然保存",
                            "Save Anyway",
                            "Enregistrer quand même"
                        ),
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissTypeChangeWarning) {
                    Text(
                        text = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                        color = TextSecondary
                    )
                }
            }
        )
    }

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
                val noonMillis = com.example.data.EffectiveDateHelper.dateToEpochMillisNoon(
                    java.time.LocalDate.of(year, month + 1, day)
                )
                onStartDateSelected(noonMillis)
            },
            onDismiss = onDismissStartDatePicker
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
