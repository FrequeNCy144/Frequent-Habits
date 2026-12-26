package com.example.ui.components.dialogs.addvalue

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.FocusTimerManager
import com.example.data.Habit
import com.example.ui.*
import com.example.ui.logNumericalHabit
import com.example.ui.theme.*
import com.frequent.habits.R
import java.io.File

@Composable
fun WidgetTimerControlCard(
    context: Context,
    habit: Habit,
    selectedDate: String,
    currentValue: Float,
    selectedAudioFile: File?,
    isCurrentHabitInTimer: Boolean,
    globalIsRunning: Boolean,
    globalSecondsRemaining: Int,
    initialTimerSeconds: Int,
    timerSecondsRemaining: Int,
    timerDurationSeconds: Int,
    defaultMinutes: Int,
    manualInputValue: String,
    viewModel: HabitsViewModel,
    onResetTimerDuration: (Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    val effectiveAccent = if (palette.isEInk) Color.Black else palette.accent
    val onAccentFg = when {
        palette.isEInk -> Color.White
        effectiveAccent.luminance() > 0.58f -> Color.Black
        else -> Color.White
    }
    val selectedRim = if (palette.isEInk) Color.Black else lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    val controlBorderWidth = if (palette.isEInk) 1.5.dp else 1.dp
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = palette.elevatedBg,
            border = BorderStroke(if (palette.isEInk) 1.5.dp else 1.dp, palette.border),
            modifier = Modifier.wrapContentSize()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                IconButton(
                    onClick = {
                        focusManager.clearFocus()
                        if (isCurrentHabitInTimer) {
                            FocusTimerManager.stopTimer(context, logProgress = false)
                        }
                        val mins = manualInputValue.toIntOrNull() ?: defaultMinutes
                        onResetTimerDuration(mins * 60)
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .background(palette.cardBg, CircleShape)
                        .border(controlBorderWidth, palette.border, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset Timer",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = {
                        focusManager.clearFocus()
                        if (isCurrentHabitInTimer) {
                            if (globalIsRunning) {
                                FocusTimerManager.pauseTimer(context)
                            } else {
                                if (globalSecondsRemaining <= 0) {
                                    FocusTimerManager.startTimer(
                                        context = context,
                                        habitId = habit.id.toLong(),
                                        habitName = habit.name,
                                        habitColor = habit.color,
                                        durationMinutes = timerDurationSeconds / 60f,
                                        selectedDate = selectedDate,
                                        currentValue = currentValue,
                                        audioFile = selectedAudioFile,
                                        totalSecondsOverride = timerDurationSeconds
                                    )
                                } else {
                                    FocusTimerManager.resumeTimer(context)
                                }
                            }
                        } else {
                            FocusTimerManager.startTimer(
                                context = context,
                                habitId = habit.id.toLong(),
                                habitName = habit.name,
                                habitColor = habit.color,
                                durationMinutes = timerDurationSeconds / 60f,
                                selectedDate = selectedDate,
                                currentValue = currentValue,
                                audioFile = selectedAudioFile,
                                totalSecondsOverride = timerDurationSeconds
                            )
                        }
                    },
                    modifier = Modifier
                        .size(54.dp)
                        .background(effectiveAccent, CircleShape)
                        .border(controlBorderWidth, selectedRim, CircleShape)
                ) {
                    if (isCurrentHabitInTimer && globalIsRunning) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_pause),
                            contentDescription = "Pause",
                            tint = onAccentFg,
                            modifier = Modifier.size(28.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play",
                            tint = onAccentFg,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                IconButton(
                    onClick = {
                        focusManager.clearFocus()
                        val loggedMins = if (isCurrentHabitInTimer && initialTimerSeconds > timerSecondsRemaining) {
                            ((initialTimerSeconds - timerSecondsRemaining + 59) / 60).coerceAtLeast(1)
                        } else {
                            (timerDurationSeconds / 60).coerceAtLeast(1)
                        }
                        if (isCurrentHabitInTimer) {
                            FocusTimerManager.stopTimer(context, logProgress = false)
                        }
                        viewModel.logNumericalHabit(habit.id, selectedDate, currentValue + loggedMins)
                        onDismiss()
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .background(palette.cardBg, CircleShape)
                        .border(controlBorderWidth, palette.border, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Complete Session",
                        tint = if (palette.isEInk) TextPrimary else SuccessGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
