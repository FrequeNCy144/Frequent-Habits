package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.components.ModernBackButton
import com.example.ui.theme.*

@Composable
fun CreateHabitHeaderOverlay(
    isEditing: Boolean,
    language: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet,
    onSaveClick: (() -> Unit)? = null,
    customTitle: String? = null,
    topSafePadding: Dp = 0.dp,
    stepperContent: (@Composable () -> Unit)? = null
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val saveBg = effectiveAccent
    val saveBorder = if (isEInk) lerp(effectiveAccent, Color.Black, 0.35f) else lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    val saveContent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val titleText = customTitle ?: if (isEditing) {
        tr(
            language,
            "Gewohnheit bearbeiten",
            "ჩვევის რედაქტირება",
            "编辑习惯",
            "Edit Habit",
            "Modifier l'habitude"
        )
    } else {
        tr(
            language,
            "Neue Gewohnheit",
            "ახალი ჩვევა",
            "新建习惯",
            "New Habit",
            "Nouvelle habitude"
        )
    }

    if (stepperContent != null) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(if (isEInk) palette.canvasBg else Color.Transparent)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = topSafePadding + 14.dp, end = 16.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ModernBackButton(
                    onClick = onDismiss,
                    testTag = "create_back_button",
                    accentColor = accentColor
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = titleText,
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 20.sp,
                    letterSpacing = (-0.3).sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (isEditing && onSaveClick != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        onClick = onSaveClick,
                        shape = FrequencyShapes.ControlShape,
                        color = saveBg,
                        border = BorderStroke(if (isEInk) 1.5.dp else 1.dp, saveBorder),
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("header_save_habit_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = tr(language, "Speichern", "შენახვა", "保存", "Save", "Enregistrer"),
                                tint = saveContent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            stepperContent()

            HorizontalDivider(
                color = if (isEInk) Color(0xFF111115) else palette.borderSubtle,
                thickness = 1.dp
            )
        }
    } else {
        // Legacy overlay mode preserved for TodayFolderDialog compatibility
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(84.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.canvasBg,
                            palette.canvasBg,
                            palette.canvasBg.copy(alpha = 0.9f),
                            palette.canvasBg.copy(alpha = 0.5f),
                            Color.Transparent
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, top = 16.dp, end = 24.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ModernBackButton(
                    onClick = onDismiss,
                    testTag = "create_back_button",
                    accentColor = accentColor
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = titleText,
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.displayMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = 4.dp)
                )
                if (onSaveClick != null) {
                    Surface(
                        onClick = onSaveClick,
                        shape = FrequencyShapes.ControlShape,
                        color = saveBg,
                        border = BorderStroke(if (isEInk) 1.5.dp else 1.dp, saveBorder),
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("header_save_habit_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = tr(language, "Speichern", "შენახვა", "保存", "Save", "Enregistrer"),
                                tint = saveContent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
