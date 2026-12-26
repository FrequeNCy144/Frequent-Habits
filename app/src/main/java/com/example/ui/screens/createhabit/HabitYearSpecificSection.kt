package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HabitSchedulePackageBHelper
import com.example.data.YearRelativeRule
import com.example.tr
import com.example.ui.components.AppSegmentedButton
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun HabitYearSpecificSection(
    language: String,
    yearSubMode: String, // "FIXED", "RELATIVE"
    onYearSubModeChange: (String) -> Unit,
    selectedYearDays: Set<String>,
    onAddYearDay: (String) -> Unit,
    onRemoveYearDay: (String) -> Unit,
    selectedYearRelativeRules: List<YearRelativeRule>,
    onAddYearRelativeRule: (YearRelativeRule) -> Unit,
    onRemoveYearRelativeRule: (YearRelativeRule) -> Unit,
    activeColor: Color,
    palette: FrequencyPalette,
    isEInk: Boolean,
    borderColor: Color
) {
    var showFixedDatePicker by remember { mutableStateOf(false) }
    var showRelativeDatePicker by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AppSegmentedButton(
            options = listOf(
                tr(language, "Feste Daten", "ფიქსირებული", "固定日期", "Fixed Dates", "Dates fixes"),
                tr(language, "Relative Jahrestage", "ფარდობითი", "相对规则", "Relative Dates", "Dates relatives")
            ),
            selectedIndex = if (yearSubMode == "RELATIVE") 1 else 0,
            onOptionSelected = { idx -> onYearSubModeChange(if (idx == 1) "RELATIVE" else "FIXED") },
            accentColor = activeColor
        )

        if (yearSubMode == "RELATIVE") {
            // Relative Rules Section
            Text(
                text = tr(
                    language,
                    "Relative Jahrestage (z. B. 2. Sonntag im Mai):",
                    "ფარდობითი წლიური დღეები (მაგ. მე-2 კვირა მაისში):",
                    "相对年度日期（例如：5月第2个周日）：",
                    "Relative annual dates (e.g. 2nd Sunday in May):",
                    "Dates annuelles relatives (ex. 2e dimanche de mai) :"
                ),
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )

            if (selectedYearRelativeRules.isEmpty()) {
                Text(
                    text = tr(
                        language,
                        "Noch keine relativen Jahrestage hinzugefügt.",
                        "ფარდობითი დღეები არ არის დამატებული.",
                        "尚未添加任何相对年度日期。",
                        "No relative annual dates added yet.",
                        "Aucune date relative ajoutée."
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedMeta
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    selectedYearRelativeRules.forEach { rule ->
                        val ruleLabel = HabitSchedulePackageBHelper.formatYearRelativeRule(rule, language)
                        Surface(
                            shape = FrequencyShapes.ControlShape,
                            color = palette.inputBg,
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = ruleLabel,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .clickable(
                                            role = Role.Button,
                                            onClick = { onRemoveYearRelativeRule(rule) }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = tr(language, "Entfernen", "წაშლა", "删除", "Remove", "Supprimer"),
                                        tint = palette.mutedMeta,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            FrequencySecondaryButton(
                text = tr(
                    language,
                    "Relativen Jahrestag hinzufügen",
                    "ფარდობითი თარიღის დამატება",
                    "添加相对年度日期",
                    "Add Relative Annual Date",
                    "Ajouter une date relative"
                ),
                onClick = { showRelativeDatePicker = true },
                accentColor = activeColor,
                iconVector = Icons.Default.Add,
                iconTint = palette.accentLuminous,
                minHeight = 44.dp,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "add_relative_year_day_button"
            )
        } else {
            // Fixed Dates Section
            Text(
                text = tr(
                    language,
                    "Feste Jahrestage (jährlich wiederkehrend):",
                    "ფიქსირებული დღეები წელიწადში:",
                    "固定年度日期（每年循环）：",
                    "Fixed dates per year:",
                    "Dates fixes par an :"
                ),
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )

            if (selectedYearDays.isEmpty()) {
                Text(
                    text = tr(
                        language,
                        "Noch keine Tage im Jahr hinzugefügt.",
                        "დღეები არ არის დამატებული.",
                        "尚未添加任何年度日期。",
                        "No year dates added yet.",
                        "Aucune date ajoutée pour l'instant."
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedMeta
                )
            } else {
                val sortedDays = selectedYearDays.sorted()
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    sortedDays.forEach { dateStr ->
                        val parts = dateStr.split("-")
                        val monthNum = parts.getOrNull(0)?.toIntOrNull() ?: 1
                        val dayNum = parts.getOrNull(1)?.toIntOrNull() ?: 1
                        val monthLabel = HabitSchedulePackageBHelper.formatMonthNameShort(monthNum, language)

                        Surface(
                            shape = FrequencyShapes.ControlShape,
                            color = palette.inputBg,
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$dayNum. $monthLabel ($dateStr)",
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .clickable(
                                            role = Role.Button,
                                            onClick = { onRemoveYearDay(dateStr) }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = tr(language, "Entfernen", "წაშლა", "删除", "Remove", "Supprimer"),
                                        tint = palette.mutedMeta,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            FrequencySecondaryButton(
                text = tr(
                    language,
                    "Datum im Jahr hinzufügen",
                    "თარიღის დამატება",
                    "添加年度日期",
                    "Add Date in Year",
                    "Ajouter une date"
                ),
                onClick = { showFixedDatePicker = true },
                accentColor = activeColor,
                iconVector = Icons.Default.Add,
                iconTint = palette.accentLuminous,
                minHeight = 44.dp,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "add_year_day_button"
            )
        }
    }

    if (showFixedDatePicker) {
        HabitYearDayPickerDialog(
            language = language,
            activeColor = activeColor,
            isEInk = isEInk,
            onDismiss = { showFixedDatePicker = false },
            onDateSelected = { month, day ->
                val dateStr = String.format(Locale.US, "%02d-%02d", month, day)
                onAddYearDay(dateStr)
                showFixedDatePicker = false
            }
        )
    }

    if (showRelativeDatePicker) {
        HabitYearRelativeRulePickerDialog(
            language = language,
            activeColor = activeColor,
            isEInk = isEInk,
            onDismiss = { showRelativeDatePicker = false },
            onRuleSelected = { rule ->
                onAddYearRelativeRule(rule)
                showRelativeDatePicker = false
            }
        )
    }
}
