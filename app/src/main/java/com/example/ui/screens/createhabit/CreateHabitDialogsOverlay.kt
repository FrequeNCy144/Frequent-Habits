package com.example.ui.screens.createhabit

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.MilestoneReward
import com.example.tr
import com.example.ui.dialogs.*
import com.example.ui.theme.*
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
    accentColor: Color = PrimaryViolet,
    isFinishableHabit: Boolean = false,
    language: String
) {
    val palette = rememberFrequencyPalette(accentColor)
    if (showTypeChangeWarningDialog) {
        Dialog(onDismissRequest = onDismissTypeChangeWarning) {
            FrequencyDialogSurface(
                accentColor = accentColor,
                modifier = Modifier.fillMaxWidth()
            ) { dialogPalette ->
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = tr(
                            language,
                            "Grundtyp oder Messart ändern?",
                            "ტიპის ან მიმართულების შეცვლა?",
                            "更改基础类型或计量方式？",
                            "Change Type or Direction?",
                            "Modifier le type ou la direction ?"
                        ),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = tr(
                            language,
                            "Das nachträgliche Ändern von Richtung (Aufbauen ↔ Abgewöhnen) oder Messart (Ja/Nein ↔ Zahlenbasiert) berechnet alle Statistiken neu und wandelt bestehende Einträge um.\n\nBeim Wechsel von Zahlenbasiert auf Ja/Nein gehen erfasste Einzelwerte verloren (nur Erfüllung bleibt erhalten). Möchtest du fortfahren?",
                            "მიმართულების ან გაზომვის ტიპის შეცვლა გადაითვლის ყველა სტატისტიკას და გარდაქმნის არსებულ ჩანაწერებს. რიცხვითიდან დიახ/არაზე გადასვლისას კონკრეტული რიცხვები წაიშლება. გსურთ გაგრძელება?",
                            "更改目标方向（养成 ↔ 戒除）或计量方式（是/否 ↔ 数值）会重新计算所有统计数据并转换历史记录。\n\n从“数值”切换为“是/否”时，原有的具体数值将被精简为达成状态。确定继续吗？",
                            "Changing the direction (Build ↔ Quit) or measurement type (Yes/No ↔ Numeric) will recalculate all statistics and convert existing log entries.\n\nSwitching from Numeric to Yes/No drops detailed numeric values (keeping pass/fail status). Do you want to proceed?",
                            "Modifier la direction ou le type de mesure recalcule toutes les statistiques et convertit les entrées existantes (le passage de Numérique à Oui/Non supprime les valeurs détaillées). Continuer ?"
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = dialogPalette.mutedMeta
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FrequencyDialogButtons(
                        dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                        confirmText = tr(
                            language,
                            "Trotzdem speichern",
                            "მაინც შენახვა",
                            "仍然保存",
                            "Save Anyway",
                            "Enregistrer quand même"
                        ),
                        onDismiss = onDismissTypeChangeWarning,
                        onConfirm = onConfirmTypeChangeWarning,
                        accentColor = accentColor,
                        confirmContainerColor = Color(0xFFFF9800)
                    )
                }
            }
        }
    }

    if (showStartDateWarningDialog) {
        Dialog(onDismissRequest = onDismissStartDateWarning) {
            FrequencyDialogSurface(
                accentColor = accentColor,
                modifier = Modifier.fillMaxWidth()
            ) { dialogPalette ->
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = tr(language, "Startdatum anpassen?", "სტარტის თარიღის შეცვლა?", "调整开始日期？", "Adjust Start Date?"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = tr(
                            language,
                            "Wenn du das Startdatum in die Zukunft verlegst (Neuanfang), werden alle früheren Einträge vor diesem Datum gelöscht. Möchtest du fortfahren?",
                            "თუ სტარტის თარიღს გადაიტან მომავალში, წაიშლება ამ თარიღამდე არსებული ყველა ჩანაწერი. გსურს გაგრძელება?",
                            "如果将开始日期推后（重新开始），该日期之前的旧记录将被删除。是否继续？",
                            "Moving the start date forward will delete all previous log entries prior to the new date for a fresh start. Do you want to proceed?"
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = dialogPalette.mutedMeta
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FrequencyDialogButtons(
                        dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel"),
                        confirmText = tr(language, "Ja, Einträge löschen", "დიახ, ჩანაწერების წაშლა", "是的，删除旧记录", "Yes, Delete Prior Logs"),
                        onDismiss = onDismissStartDateWarning,
                        onConfirm = onConfirmStartDateWarning,
                        accentColor = accentColor,
                        confirmContainerColor = ErrorRed
                    )
                }
            }
        }
    }

    if (showStartDatePicker) {
        val cal = Calendar.getInstance().apply { timeInMillis = startDateMillis }
        SimpleDatePickerDialog(
            initialYear = cal.get(Calendar.YEAR),
            initialMonth = cal.get(Calendar.MONTH),
            initialDay = cal.get(Calendar.DAY_OF_MONTH),
            language = language,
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
            accentColor = accentColor,
            isFinishableHabit = isFinishableHabit,
            onDismiss = onDismissRewardDialog,
            onAdd = onAddReward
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

    if (showAddCustomDialog) {
        AddCustomReminderDialog(
            language = language,
            initialTime = reminderToEditTime,
            onDismiss = onDismissReminderDialog,
            onConfirm = onConfirmReminder
        )
    }
}
