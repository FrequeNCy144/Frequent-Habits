package com.example.ui.components.colorpicker

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.components.InfoIconButton
import com.example.ui.theme.*

@Composable
fun SavedColorSlotsRow(
    savedSlots: List<String>,
    currentHex: String,
    selectedSlotIndex: Int?,
    language: String,
    onSelectSlot: (Int, String) -> Unit,
    onSaveSlot: (Int, String) -> Unit,
    onDeleteSlot: (Int) -> Unit,
    onShowInfo: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = tr(language, "Gespeicherte Farben", "შენახული ფერები", "已保存颜色", "Saved Colors", "Couleurs enregistrées"),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mutedMeta,
                    fontWeight = FontWeight.Medium
                )
                InfoIconButton(
                    title = tr(language, "Gespeicherte Farben", "შენახული ფერები", "已保存颜色", "Saved Colors", "Couleurs enregistrées"),
                    explanation = "",
                    onClick = { _, _ -> onShowInfo() },
                    accentColor = accentColor
                )
            }
            Text(
                text = tr(
                    language,
                    "Tippen: Laden • Halten: Speichern",
                    "შეხება: ჩატვირთვა • დაჭერა: შენახვა",
                    "点击加载 • 长按保存",
                    "Tap: Load • Hold: Save",
                    "Appui : Charger • Maintien : Sauver"
                ),
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = palette.mutedMeta.copy(alpha = 0.75f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            savedSlots.forEachIndexed { index, slotHex ->
                val slotColor = if (slotHex.isNotBlank()) {
                    try {
                        Color(android.graphics.Color.parseColor(slotHex))
                    } catch (_: Exception) {
                        null
                    }
                } else null

                val isSlotActive = selectedSlotIndex == index

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(slotColor ?: palette.elevatedBg)
                        .border(
                            width = if (isSlotActive) 2.5.dp else 1.dp,
                            color = when {
                                isSlotActive && isEInk -> Color.Black
                                isSlotActive -> Color.White
                                else -> palette.border
                            },
                            shape = CircleShape
                        )
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = {
                                    if (slotColor != null) {
                                        onSelectSlot(index, slotHex)
                                    } else {
                                        onSaveSlot(index, currentHex)
                                    }
                                },
                                onLongPress = {
                                    onSaveSlot(index, currentHex)
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (slotColor == null) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Save Color Slot",
                            tint = TextPrimary.copy(alpha = 0.72f),
                            modifier = Modifier.size(18.dp)
                        )
                    } else if (isSlotActive) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = if (slotColor.luminance() > 0.58f) Color.Black else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        if (selectedSlotIndex != null) {
            val activeIndex = selectedSlotIndex
            val activeSlotHex = savedSlots.getOrNull(activeIndex) ?: ""
            val activeHasColor = activeSlotHex.isNotBlank()

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = palette.elevatedBg,
                shape = FrequencyShapes.ControlShape,
                border = BorderStroke(if (isEInk) 1.5.dp else 1.dp, palette.border)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${tr(language, "Slot", "სლოტი", "槽位", "Slot", "Empl.")} ${activeIndex + 1}",
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FrequencySecondaryButton(
                            text = if (activeHasColor) {
                                tr(language, "Ersetzen", "ჩანაცვლება", "替换", "Replace", "Remplacer")
                            } else {
                                tr(language, "Speichern", "შენახვა", "保存", "Save", "Sauver")
                            },
                            onClick = { onSaveSlot(activeIndex, currentHex) },
                            accentColor = accentColor,
                            iconVector = Icons.Default.Refresh,
                            minHeight = 36.dp,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            fontSize = 12.sp
                        )

                        if (activeHasColor) {
                            val dangerFg = if (isEInk) TextPrimary else FailedRed
                            FrequencySecondaryButton(
                                text = tr(language, "Löschen", "წაშლა", "删除", "Delete", "Supprimer"),
                                onClick = { onDeleteSlot(activeIndex) },
                                accentColor = accentColor,
                                iconVector = Icons.Default.Delete,
                                iconTint = dangerFg,
                                textColor = dangerFg,
                                containerColor = if (isEInk) palette.cardBg else palette.failedBg,
                                borderColor = if (isEInk) palette.border else FailedRed.copy(alpha = 0.5f),
                                minHeight = 36.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
