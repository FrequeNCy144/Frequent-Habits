package com.example.ui.components.dialogs.addvalue

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.FocusTimerManager
import com.example.data.Habit
import com.example.tr
import com.example.ui.*
import com.example.ui.logNumericalHabit
import com.example.ui.theme.*

@Composable
fun WidgetAddValueActionButtons(
    context: Context,
    habit: Habit,
    selectedDate: String,
    manualInputValue: String,
    timerDurationSeconds: Int,
    isCurrentHabitInTimer: Boolean,
    viewModel: HabitsViewModel,
    language: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val resetColor = if (isEInk) TextPrimary else HabitOrange
    val failedColor = if (isEInk) TextPrimary else FailedRed

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FrequencySecondaryButton(
                text = tr(language, "Reset", "გადატვირთვა", "重置", "Reset", "Réinitialiser"),
                onClick = {
                    if (isCurrentHabitInTimer) {
                        FocusTimerManager.stopTimer(context, logProgress = false)
                    }
                    viewModel.logNumericalHabit(habit.id, selectedDate, 0f)
                    onDismiss()
                },
                accentColor = accentColor,
                textColor = resetColor,
                borderColor = if (isEInk) palette.border else resetColor.copy(alpha = 0.55f),
                modifier = Modifier.weight(1f)
            )

            FrequencySecondaryButton(
                text = tr(language, "Failed", "ჩაიშალა", "失败", "Failed", "Échoué"),
                onClick = {
                    if (isCurrentHabitInTimer) {
                        FocusTimerManager.stopTimer(context, logProgress = false)
                    }
                    viewModel.logNumericalHabit(habit.id, selectedDate, -1f)
                    onDismiss()
                },
                accentColor = accentColor,
                textColor = failedColor,
                borderColor = if (isEInk) palette.border else failedColor.copy(alpha = 0.6f),
                modifier = Modifier.weight(1f)
            )
        }

        FrequencyPrimaryButton(
            text = tr(language, "Save", "შენახვა", "保存", "Save", "Enregistrer"),
            onClick = {
                val fValue = manualInputValue.replace(',', '.').toFloatOrNull() ?: (timerDurationSeconds / 60f)
                if (isCurrentHabitInTimer) {
                    FocusTimerManager.stopTimer(context, logProgress = false)
                }
                if (fValue <= 0f) {
                    val valToSave = if (habit.isNegative) -2f else 0f
                    viewModel.logNumericalHabit(habit.id, selectedDate, valToSave)
                } else {
                    viewModel.logNumericalHabit(habit.id, selectedDate, fValue)
                }
                onDismiss()
            },
            accentColor = accentColor,
            minHeight = 52.dp,
            fontSize = 15.sp,
            modifier = Modifier.fillMaxWidth(),
            testTag = "widget_save_button"
        )
    }
}
