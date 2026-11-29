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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tr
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
    val isEInk = LocalEInkMode.current
    val buttonContainer = if (isEInk) Color(0xFF111115) else activeColor
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder
    val isLastStep = currentStep >= totalSteps

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AppBg)
    ) {
        HorizontalDivider(
            color = if (isEInk) Color(0xFF111115) else AppBorder.copy(alpha = 0.6f),
            thickness = 1.dp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (currentStep <= 1) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(0.85f)
                        .height(50.dp)
                        .testTag("step_cancel_button"),
                    border = BorderStroke(if (isEInk) 1.5.dp else 1.dp, borderColor),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = AppCard,
                        contentColor = TextPrimary
                    )
                ) {
                    Text(
                        text = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onBackStep,
                    modifier = Modifier
                        .weight(0.85f)
                        .height(50.dp)
                        .testTag("step_back_button"),
                    border = BorderStroke(if (isEInk) 1.5.dp else 1.dp, borderColor),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = AppCard,
                        contentColor = TextPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr(language, "Zurück", "უკან", "上一步", "Back", "Retour"),
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!isLastStep) {
                Button(
                    onClick = onNextStep,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonContainer,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1.15f)
                        .height(50.dp)
                        .testTag(if (currentStep == 1) "next_step_rhythm_button" else "next_step_extras_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = tr(language, "Weiter", "შემდეგი", "下一步", "Next", "Suivant"),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                Button(
                    onClick = onPerformSave,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonContainer,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1.15f)
                        .height(50.dp)
                        .testTag("step_create_habit_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isEditing) {
                            tr(language, "Speichern", "შენახვა", "保存", "Save", "Enregistrer")
                        } else {
                            tr(language, "Gewohnheit erstellen", "შექმნა", "创建习惯", "Create Habit", "Créer l'habitude")
                        },
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
