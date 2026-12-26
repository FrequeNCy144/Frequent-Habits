package com.example.ui.components.dialogs.addvalue

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Habit
import com.example.tr
import com.example.ui.theme.*

@Composable
fun WidgetAddValueManualSection(
    habit: Habit,
    language: String,
    manualInputValue: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    val effectiveAccent = if (palette.isEInk) Color.Black else accentColor
    val onAccent = when {
        palette.isEInk -> Color.White
        effectiveAccent.luminance() > 0.58f -> Color.Black
        else -> Color.White
    }
    val selectedRim = if (palette.isEInk) Color.Black else lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val locUnit = com.example.getLocalizedUnit(habit.unit, language)
        Text(
            text = tr(
                language,
                "Manuell eintragen ($locUnit):",
                "ხელით შეყვანა ($locUnit):",
                "手动记录 ($locUnit):",
                "Manual log ($locUnit):"
            ),
            fontFamily = FrequencyDisplayFontFamily,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = palette.mutedMeta
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(48.dp)
                    .background(palette.inputBg, FrequencyShapes.InputShape)
                    .border(
                        width = if (palette.isEInk) 1.5.dp else 1.dp,
                        color = palette.border,
                        shape = FrequencyShapes.InputShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                var isManualFocused by remember { mutableStateOf(false) }
                BasicTextField(
                    value = manualInputValue,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.matches(Regex("""^\d*([.,]\d*)?$"""))) {
                            onValueChange(input)
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        }
                    ),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FrequencyDisplayFontFamily,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    ),
                    cursorBrush = SolidColor(palette.accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("widget_value_input")
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused && !isManualFocused) {
                                isManualFocused = true
                                onValueChange("")
                            } else if (!focusState.isFocused) {
                                isManualFocused = false
                            }
                        }
                )
            }

            val presets = if (habit.clickIncrement > 0f && habit.clickIncrement != 1f) {
                val inc = habit.clickIncrement.toInt()
                listOf(1, inc, inc * 2, inc * 5)
            } else {
                listOf(1, 5, 10, 15)
            }
            presets.forEach { preset ->
                val isSelected = manualInputValue == preset.toString()
                Surface(
                    onClick = {
                        onValueChange(preset.toString())
                    },
                    shape = FrequencyShapes.ControlShape,
                    color = if (isSelected) effectiveAccent else palette.elevatedBg,
                    border = BorderStroke(
                        width = if (palette.isEInk) 1.5.dp else 1.dp,
                        color = if (isSelected) selectedRim else palette.border
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = preset.toString(),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            color = if (isSelected) onAccent else TextPrimary
                        )
                    }
                }
            }
        }
    }
}
