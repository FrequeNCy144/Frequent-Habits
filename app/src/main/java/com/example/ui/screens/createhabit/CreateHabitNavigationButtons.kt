package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.theme.AppBorder
import com.example.ui.theme.TextSecondary

@Composable
fun CreateHabitNavigationButtons(
    currentStep: Int,
    isEditing: Boolean,
    language: String,
    activeColor: Color,
    onDismiss: () -> Unit,
    onStepSelected: (Int) -> Unit,
    onPerformSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (currentStep) {
            1 -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("cancel_habit_button"),
                        border = BorderStroke(1.dp, AppBorder),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
                    ) {
                        Text(
                            text = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel"),
                            fontWeight = FontWeight.Medium,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Button(
                        onClick = { onStepSelected(2) },
                        colors = ButtonDefaults.buttonColors(containerColor = activeColor),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(50.dp)
                            .testTag("next_step_ziel_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = tr(language, "Weiter: Ziel →", "შემდეგი: მიზანი →", "下一步：目标 →", "Next: Target →"),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                }
            }
            2 -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { onStepSelected(1) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("step_back_button"),
                        border = BorderStroke(1.dp, AppBorder),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
                    ) {
                        Text(
                            text = tr(language, "← Zurück", "← უკან", "← 上一步", "← Back"),
                            fontWeight = FontWeight.Medium,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Button(
                        onClick = { onStepSelected(3) },
                        colors = ButtonDefaults.buttonColors(containerColor = activeColor),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(50.dp)
                            .testTag("next_step_details_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = tr(language, "Weiter: Details →", "შემდეგი: დეტალები →", "下一步：细节 →", "Next: Details →"),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                }
            }
            else -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { onStepSelected(2) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("step_back_button"),
                        border = BorderStroke(1.dp, AppBorder),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
                    ) {
                        Text(
                            text = tr(language, "← Zurück", "← უკან", "← 上一步", "← Back"),
                            fontWeight = FontWeight.Medium,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Button(
                        onClick = onPerformSave,
                        colors = ButtonDefaults.buttonColors(containerColor = activeColor),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(50.dp)
                            .testTag("step_create_habit_button"),
                        shape = RoundedCornerShape(12.dp)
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
                                tr(language, "Speichern", "შენახვა", "保存", "Save")
                            } else {
                                tr(language, "Erstellen", "შექმნა", "创建", "Create")
                            },
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
