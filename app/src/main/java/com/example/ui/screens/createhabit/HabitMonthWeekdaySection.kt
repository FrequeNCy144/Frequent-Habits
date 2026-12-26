package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HabitSchedulePatternHelper
import com.example.data.MonthOrdinal
import com.example.data.MonthWeekdayRule
import com.example.tr
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HabitMonthWeekdaySection(
    language: String,
    selectedRules: List<MonthWeekdayRule>,
    onToggleRule: (MonthWeekdayRule) -> Unit,
    activeColor: Color,
    allowEmpty: Boolean = false
) {
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val effectiveAccent = activeColor
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val borderColor = palette.border

    var activeOrdinal by remember {
        mutableStateOf(selectedRules.firstOrNull()?.ordinal ?: MonthOrdinal.FIRST)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = tr(
                language,
                "Wochentag im Monat wählen (z. B. 1. Mo, Letzter Fr):",
                "აირჩიეთ თვის კვირის დღე (მაგ. 1-ლი ორშ):",
                "选择每月第几个星期几（例如第1个周一、最后周五）：",
                "Pick weekday in month (e.g. 1st Mon, Last Fri):",
                "Jour du mois (ex. 1er lun., dernier ven.) :"
            ),
            fontFamily = FrequencyDisplayFontFamily,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )

        // Step 1: Select occurrence ordinal (1st..5th, Last)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MonthOrdinal.entries.forEach { ordinal ->
                val isSelected = activeOrdinal == ordinal
                val hasRuleWithOrdinal = selectedRules.any { it.ordinal == ordinal }
                Box(
                    modifier = Modifier
                        .weight(if (ordinal == MonthOrdinal.LAST) 1.45f else 1f)
                        .heightIn(min = 48.dp)
                        .clickable { activeOrdinal = ordinal }
                        .testTag("month_ord_${ordinal.token}"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = FrequencyShapes.ChipShape,
                        color = when {
                            isSelected -> effectiveAccent
                            hasRuleWithOrdinal && !isEInk -> effectiveAccent.copy(alpha = 0.14f)
                            else -> palette.inputBg
                        },
                        border = BorderStroke(
                            width = if (isSelected && isEInk) 1.5.dp else 1.dp,
                            color = when {
                                isSelected -> effectiveAccent
                                hasRuleWithOrdinal -> effectiveAccent.copy(alpha = 0.55f)
                                else -> borderColor
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = HabitSchedulePatternHelper.formatMonthOrdinalShort(ordinal, language),
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) onAccent else TextPrimary,
                                fontWeight = if (isSelected || hasRuleWithOrdinal) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Step 2: Tap weekday circle to toggle (activeOrdinal, isoDay)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (isoDay in 1..7) {
                val candidate = MonthWeekdayRule(activeOrdinal, isoDay)
                val isSelected = selectedRules.any { it == candidate }
                val hasOtherOrdinal = !isSelected && selectedRules.any { it.isoWeekday == isoDay }
                Surface(
                    onClick = { onToggleRule(candidate) },
                    shape = CircleShape,
                    color = when {
                        isSelected -> effectiveAccent
                        hasOtherOrdinal && !isEInk -> effectiveAccent.copy(alpha = 0.12f)
                        else -> palette.inputBg
                    },
                    border = BorderStroke(
                        width = if (isSelected && isEInk) 1.5.dp else 1.dp,
                        color = when {
                            isSelected -> effectiveAccent
                            hasOtherOrdinal -> effectiveAccent.copy(alpha = 0.45f)
                            else -> borderColor
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .aspectRatio(1f)
                        .testTag("month_rule_day_$isoDay")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = HabitSchedulePatternHelper.formatWeekdayShort(isoDay, language),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) onAccent else TextPrimary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Selected combinations preview chips
        if (selectedRules.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                selectedRules.forEach { rule ->
                    val label = HabitSchedulePatternHelper.formatMonthWeekdayRule(rule, language)
                    Surface(
                        onClick = { onToggleRule(rule) },
                        shape = FrequencyShapes.ChipShape,
                        color = if (isEInk) palette.inputBg else effectiveAccent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, effectiveAccent.copy(alpha = if (isEInk) 0.78f else 0.45f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("month_rule_chip_${rule.ordinal.token}_${rule.isoWeekday}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.accentLuminous,
                                fontWeight = FontWeight.Bold
                            )
                            if (selectedRules.size > 1 || allowEmpty) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .background(effectiveAccent.copy(alpha = 0.18f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = tr(language, "Entfernen", "წაშლა", "移除", "Remove", "Supprimer"),
                                        tint = palette.accentLuminous,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedRules.any { it.ordinal == MonthOrdinal.FIFTH }) {
            Text(
                text = tr(
                    language,
                    "Hinweis: Monate ohne 5. Vorkommen dieses Wochentags werden neutral übersprungen.",
                    "შენიშვნა: თვეები, სადაც მე-5 დღე არ არის, გამოიტოვება.",
                    "提示：若某月不存在第5个该星期，将自动跳过而不扣分。",
                    "Note: Months without a 5th occurrence of this weekday skip neutrally.",
                    "Note : les mois sans 5e occurrence sont ignorés sans pénalité."
                ),
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedMeta,
                fontSize = 11.sp
            )
        }
    }
}
