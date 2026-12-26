package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.components.AutoResizeText
import com.example.ui.theme.*

@Composable
fun CreateHabitNavigationButtons(
    currentStep: Int,
    totalSteps: Int = 3,
    isEditing: Boolean,
    language: String,
    activeColor: Color,
    onDismiss: () -> Unit,
    onBackStep: () -> Unit,
    onNextStep: () -> Unit,
    onPerformSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val isLastStep = currentStep >= totalSteps

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(if (isEInk) palette.canvasBg else palette.canvasBg.copy(alpha = 0.94f))
    ) {
        HorizontalDivider(
            color = if (isEInk) Color(0xFF111115) else palette.borderSubtle,
            thickness = 1.dp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (currentStep <= 1) {
                FrequencySecondaryButton(
                    text = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                    onClick = onDismiss,
                    accentColor = activeColor,
                    fontSize = 13.sp,
                    maxLines = 1,
                    minHeight = 50.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                    modifier = Modifier.weight(0.85f),
                    testTag = "step_cancel_button"
                )
            } else {
                FrequencySecondaryButton(
                    text = tr(language, "Zurück", "უკან", "上一步", "Back", "Retour"),
                    onClick = onBackStep,
                    accentColor = activeColor,
                    iconVector = Icons.AutoMirrored.Filled.ArrowBack,
                    fontSize = 13.sp,
                    maxLines = 1,
                    minHeight = 50.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                    modifier = Modifier.weight(0.85f),
                    testTag = "step_back_button"
                )
            }

            if (!isLastStep) {
                FrequencyPrimaryButton(
                    text = tr(language, "Weiter", "შემდეგი", "下一步", "Next", "Suivant"),
                    onClick = onNextStep,
                    accentColor = activeColor,
                    trailingIconVector = Icons.AutoMirrored.Filled.ArrowForward,
                    fontSize = 13.sp,
                    maxLines = 1,
                    minHeight = 50.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                    modifier = Modifier.weight(1.15f),
                    testTag = if (currentStep == 1) "next_step_rhythm_button" else "next_step_extras_button"
                )
            } else {
                FrequencyPrimaryButton(
                    text = if (isEditing) {
                        tr(language, "Speichern", "შენახვა", "保存", "Save", "Enregistrer")
                    } else {
                        tr(language, "Gewohnheit erstellen", "შექმნა", "创建习惯", "Create Habit", "Créer l'habitude")
                    },
                    onClick = onPerformSave,
                    accentColor = activeColor,
                    iconVector = Icons.Default.Check,
                    fontSize = 13.sp,
                    maxLines = 1,
                    minHeight = 50.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                    modifier = Modifier.weight(1.15f),
                    testTag = "step_create_habit_button"
                )
            }
        }
    }
}
