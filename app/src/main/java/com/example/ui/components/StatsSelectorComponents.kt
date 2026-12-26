package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun InfoIconButton(
    title: String,
    explanation: String,
    onClick: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(28.dp)
            .clip(CircleShape)
            .background(palette.inputBg, CircleShape)
            .border(
                width = if (palette.isEInk) 1.25.dp else 1.dp,
                color = palette.border,
                shape = CircleShape
            )
            .clickable { onClick(title, explanation) },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = "Info",
            tint = if (palette.isEInk) palette.accent else palette.accentLuminous,
            modifier = Modifier.size(16.dp)
        )
    }
}

// Data model and helpers for Trends & Progression
data class TrendPoint(
    val label: String,
    val score: Float,
    val completions: Int
)

@Composable
fun TimeframeSelectorPills(
    selectedTimeframeIndex: Int,
    onTimeframeSelected: (Int) -> Unit,
    language: String,
    modifier: Modifier = Modifier,
    customLabels: List<String>? = null,
    badges: List<Int>? = null,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    val effectiveAccent = accentColor
    val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (palette.isEInk) {
        lerp(effectiveAccent, Color.Black, 0.25f)
    } else {
        lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    }
    val unselectedContent = if (palette.isEInk) TextPrimary else TextPrimary.copy(alpha = 0.84f)

    val labels = customLabels ?: when (language) {
        "de" -> listOf("Diese Woche", "Diesen Monat", "Dieses Jahr", "Gesamt")
        "ka" -> listOf("ამ კვირაში", "ამ თვეში", "ამ წელს", "სულ")
        "zh" -> listOf("本周", "本月", "今年", "总计")
        "fr" -> listOf("Cette semaine", "Ce mois-ci", "Cette année", "Total")
        "ru" -> listOf("Неделя", "Месяц", "Год", "Всего")
        else -> listOf("This Week", "This Month", "This Year", "Total")
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(FrequencyShapes.ControlShape)
            .background(palette.inputBg)
            .border(if (palette.isEInk) 1.5.dp else 1.dp, palette.border, FrequencyShapes.ControlShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        labels.forEachIndexed { index, label ->
            val isSelected = selectedTimeframeIndex == index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) effectiveAccent else Color.Transparent)
                    .then(
                        if (isSelected) {
                            Modifier.border(
                                width = if (palette.isEInk) 1.5.dp else 1.dp,
                                color = selectedRim,
                                shape = RoundedCornerShape(10.dp)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onTimeframeSelected(index) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Text(
                        text = label,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isSelected) onAccentColor else unselectedContent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val badgeCount = badges?.getOrNull(index) ?: 0
                    if (badgeCount > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                                .background(
                                    color = if (isSelected) onAccentColor else effectiveAccent,
                                    shape = CircleShape
                                )
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected) effectiveAccent else onAccentColor
                            )
                        }
                    }
                }
            }
        }
    }
}
