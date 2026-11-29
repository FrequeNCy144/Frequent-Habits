package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.theme.*

@Composable
fun HabitPeriodicTargetCard(
    language: String,
    periodType: String, // "WEEK", "MONTH", "YEAR"
    targetDaysPerWeek: Int,
    onTargetDaysPerWeekChange: (Int) -> Unit,
    targetDaysPerMonth: Int,
    onTargetDaysPerMonthChange: (Int) -> Unit,
    targetDaysPerYear: Int,
    onTargetDaysPerYearChange: (Int) -> Unit,
    periodicMode: String?,
    isNegative: Boolean = false,
    activeColor: Color
) {
    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else activeColor
    val containerColor = if (isEInk) AppCard else ProgressTrack.copy(alpha = 0.55f)
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder
    val trackInactive = if (isEInk) Color(0xFFD4D4D8) else ProgressTrack

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(if (isEInk) 1.2.dp else 1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (periodType) {
                "WEEK" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isNegative) {
                                tr(
                                    language,
                                    "Abstinente Tage / Woche",
                                    "სუფთა დღეები კვირაში",
                                    "每周保持天数",
                                    "Clean days per week",
                                    "Jours réussis / semaine"
                                )
                            } else {
                                tr(
                                    language,
                                    "Aktive Tage / Woche",
                                    "აქტიური დღეები კვირაში",
                                    "每周活跃天数",
                                    "Active days per week",
                                    "Jours actifs / semaine"
                                )
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = effectiveAccent.copy(alpha = if (isEInk) 0.1f else 0.14f),
                            border = BorderStroke(1.dp, effectiveAccent.copy(alpha = if (isEInk) 1f else 0.35f))
                        ) {
                            Text(
                                text = "$targetDaysPerWeek / 7",
                                style = MaterialTheme.typography.titleSmall,
                                color = effectiveAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Slider(
                        value = targetDaysPerWeek.toFloat(),
                        onValueChange = { onTargetDaysPerWeekChange(it.toInt().coerceIn(1, 7)) },
                        valueRange = 1f..7f,
                        steps = 5,
                        colors = SliderDefaults.colors(
                            thumbColor = effectiveAccent,
                            activeTrackColor = effectiveAccent,
                            inactiveTrackColor = trackInactive,
                            activeTickColor = Color.White.copy(alpha = 0.65f),
                            inactiveTickColor = effectiveAccent.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("periodic_week_slider")
                    )
                }

                "MONTH" -> {
                    val isCalendar = periodicMode == "CALENDAR"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when {
                                isNegative && isCalendar -> tr(
                                    language,
                                    "Abstinente Tage / Monat",
                                    "სუფთა დღეები თვეში",
                                    "每月保持天数",
                                    "Clean days per month",
                                    "Jours réussis / mois"
                                )
                                isNegative -> tr(
                                    language,
                                    "Abstinente Tage / 30 Tage",
                                    "სუფთა დღეები 30 დღეში",
                                    "30天保持天数",
                                    "Clean days per 30 days",
                                    "Jours réussis / 30 jours"
                                )
                                isCalendar -> tr(
                                    language,
                                    "Aktive Tage / Monat",
                                    "აქტიური დღეები თვეში",
                                    "每月活跃天数",
                                    "Active days per month",
                                    "Jours actifs / mois"
                                )
                                else -> tr(
                                    language,
                                    "Aktive Tage / 30 Tage",
                                    "აქტიური დღეები 30 დღეში",
                                    "30天活跃天数",
                                    "Active days per 30 days",
                                    "Jours actifs / 30 jours"
                                )
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = effectiveAccent.copy(alpha = if (isEInk) 0.1f else 0.14f),
                            border = BorderStroke(1.dp, effectiveAccent.copy(alpha = if (isEInk) 1f else 0.35f))
                        ) {
                            Text(
                                text = "$targetDaysPerMonth / 30",
                                style = MaterialTheme.typography.titleSmall,
                                color = effectiveAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Slider(
                        value = targetDaysPerMonth.toFloat(),
                        onValueChange = { onTargetDaysPerMonthChange(it.toInt().coerceIn(1, 30)) },
                        valueRange = 1f..30f,
                        steps = 28,
                        colors = SliderDefaults.colors(
                            thumbColor = effectiveAccent,
                            activeTrackColor = effectiveAccent,
                            inactiveTrackColor = trackInactive
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("periodic_month_slider")
                    )
                }

                "YEAR" -> {
                    var yearInputStr by remember(targetDaysPerYear) { mutableStateOf(targetDaysPerYear.toString()) }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isNegative) {
                                tr(
                                    language,
                                    "Abstinente Tage / Jahr",
                                    "სუფთა დღეები წელიწადში",
                                    "每年保持天数",
                                    "Clean days per year",
                                    "Jours réussis / an"
                                )
                            } else {
                                tr(
                                    language,
                                    "Aktive Tage / Jahr",
                                    "აქტიური დღეები წელიწადში",
                                    "每年活跃天数",
                                    "Active days per year",
                                    "Jours actifs / an"
                                )
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = yearInputStr,
                            onValueChange = { input ->
                                yearInputStr = input
                                val parsed = input.toIntOrNull()
                                if (parsed != null && parsed in 1..365) {
                                    onTargetDaysPerYearChange(parsed)
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = AppCard,
                                unfocusedContainerColor = AppCard,
                                focusedBorderColor = effectiveAccent,
                                unfocusedBorderColor = borderColor,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .width(84.dp)
                                .height(48.dp)
                                .testTag("periodic_year_input")
                        )
                    }

                    Slider(
                        value = targetDaysPerYear.toFloat().coerceIn(1f, 365f),
                        onValueChange = {
                            val intVal = it.toInt().coerceIn(1, 365)
                            yearInputStr = intVal.toString()
                            onTargetDaysPerYearChange(intVal)
                        },
                        valueRange = 1f..365f,
                        colors = SliderDefaults.colors(
                            thumbColor = effectiveAccent,
                            activeTrackColor = effectiveAccent,
                            inactiveTrackColor = trackInactive
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("periodic_year_slider")
                    )
                }
            }
        }
    }
}
