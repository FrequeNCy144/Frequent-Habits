package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ImportedHabitData
import com.example.tr
import com.example.ui.components.AppSegmentedButton
import com.example.ui.components.AppTextField
import com.example.ui.theme.*

@Composable
internal fun CsvImportHabitEditDialog(
    habit: ImportedHabitData,
    language: String,
    onSave: (ImportedHabitData) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(habit) { mutableStateOf(habit.name) }
    var isNegative by remember(habit) { mutableStateOf(habit.isNegative) }
    var isNumeric by remember(habit) { mutableStateOf(habit.type == "NUMBER") }
    var targetValueStr by remember(habit) {
        mutableStateOf(
            if (habit.targetValue % 1f == 0f) habit.targetValue.toInt().toString()
            else habit.targetValue.toString()
        )
    }
    var unit by remember(habit) { mutableStateOf(habit.unit) }

    val initialFreqType = when (habit.frequency) {
        "TIMES_WEEKLY", "TIMES_MONTHLY", "TIMES_YEARLY", "INTERVAL" -> habit.frequency
        else -> "DAILY"
    }
    val periodicModeSuffix = remember(habit) {
        if (habit.specificDays.contains(":calendar")) ":calendar" else ":rolling"
    }
    val intervalModeSuffix = remember(habit) {
        if (habit.specificDays.contains(":alternate")) ":alternate" else ":flexible"
    }
    var frequency by remember(habit) { mutableStateOf(initialFreqType) }
    var freqCount by remember(habit) {
        val rawNum = habit.specificDays.substringBefore(":").toIntOrNull()
        val fallback = when (initialFreqType) {
            "TIMES_WEEKLY" -> 3
            "TIMES_MONTHLY" -> 12
            "TIMES_YEARLY" -> 50
            "INTERVAL" -> 2
            else -> 1
        }
        mutableIntStateOf(rawNum ?: fallback)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = tr(
                        language,
                        "Import-Ziel anpassen",
                        "მიზნის რედაქტირება",
                        "编辑导入目标",
                        "Customize Imported Goal",
                        "Personnaliser l'objectif"
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = tr(language, "Name", "სახელი", "名称", "Name", "Nom"),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    AppTextField(
                        value = name,
                        onValueChange = { name = it },
                        singleLine = true
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr(language, "Richtung", "მიმართულება", "方向", "Direction", "Direction"),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    AppSegmentedButton(
                        options = listOf(
                            tr(language, "Aufbauen", "აშენება", "养成", "Build", "Construire"),
                            tr(language, "Abgewöhnen", "თავის დანებება", "戒除", "Quit", "Arrêter")
                        ),
                        selectedIndex = if (isNegative) 1 else 0,
                        onOptionSelected = { isNegative = (it == 1) },
                        testTagPrefix = "import_edit_direction"
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr(language, "Art der Messung", "გაზომვის ტიპი", "计量方式", "Measurement Type", "Type de mesure"),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    AppSegmentedButton(
                        options = listOf(
                            tr(language, "Ja / Nein", "დიახ / არა", "是 / 否", "Yes / No", "Oui / Non"),
                            tr(language, "Zahlenbasiert", "რიცხვითი", "数值", "Numeric", "Numérique")
                        ),
                        selectedIndex = if (isNumeric) 1 else 0,
                        onOptionSelected = { isNumeric = (it == 1) },
                        testTagPrefix = "import_edit_type"
                    )
                }

                if (isNumeric) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isNegative) {
                                    tr(language, "Limit (max)", "ლიმიტი", "上限", "Limit (max)", "Limite (max)")
                                } else {
                                    tr(language, "Zielwert", "მიზანი", "目标值", "Target", "Objectif")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            AppTextField(
                                value = targetValueStr,
                                onValueChange = { input ->
                                    if (input.isEmpty() || input.matches(Regex("""^\d*([.,]\d*)?$"""))) {
                                        targetValueStr = input
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = tr(language, "Einheit", "ერთეული", "单位", "Unit", "Unité"),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            AppTextField(
                                value = unit,
                                onValueChange = { unit = it },
                                placeholderText = tr(language, "z. B. Min", "მაგ. წთ", "如：分钟", "e.g. min", "ex. min"),
                                singleLine = true
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr(language, "Häufigkeit", "სიხშირე", "频率", "Frequency", "Fréquence"),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    val freqOptions = listOf(
                        "DAILY" to tr(language, "Täglich", "ყოველდღე", "每天", "Daily", "Quotidien"),
                        "TIMES_WEEKLY" to tr(language, "Pro Woche", "კვირაში", "每周", "Weekly", "Hebdo"),
                        "TIMES_MONTHLY" to tr(language, "Pro Monat", "თვეში", "每月", "Monthly", "Mensuel"),
                        "TIMES_YEARLY" to tr(language, "Pro Jahr", "წელიწადში", "每年", "Yearly", "Annuel"),
                        "INTERVAL" to tr(language, "Intervall", "ინტერვალი", "间隔", "Interval", "Intervalle")
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        freqOptions.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { (key, label) ->
                                    val selected = frequency == key
                                    OutlinedButton(
                                        onClick = {
                                            frequency = key
                                            freqCount = when (key) {
                                                "TIMES_WEEKLY" -> freqCount.coerceIn(1, 6)
                                                "TIMES_MONTHLY" -> freqCount.coerceIn(1, 28)
                                                "TIMES_YEARLY" -> freqCount.coerceIn(1, 365)
                                                "INTERVAL" -> freqCount.coerceAtLeast(2)
                                                else -> 1
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (selected) PrimaryViolet.copy(alpha = 0.16f) else Color.Transparent,
                                            contentColor = if (selected) PrimaryViolet else TextPrimary
                                        ),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) PrimaryViolet else AppBorder
                                        )
                                    ) {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (frequency != "DAILY") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val labelText = when (frequency) {
                                "TIMES_WEEKLY" -> tr(language, "$freqCount× pro Woche", "$freqCount× კვირაში", "每周 $freqCount 次", "$freqCount× per week", "$freqCount× / sem.")
                                "TIMES_MONTHLY" -> tr(language, "$freqCount× pro Monat", "$freqCount× თვეში", "每月 $freqCount 次", "$freqCount× per month", "$freqCount× / mois")
                                "TIMES_YEARLY" -> tr(language, "$freqCount× pro Jahr", "$freqCount× წელიწადში", "每年 $freqCount 次", "$freqCount× per year", "$freqCount× / an")
                                else -> tr(language, "Alle $freqCount Tage", "ყოველ $freqCount დღეში", "每 $freqCount 天", "Every $freqCount days", "Tous les $freqCount jours")
                            }
                            Text(
                                text = labelText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val minVal = if (frequency == "INTERVAL") 2 else 1
                                val maxVal = when (frequency) {
                                    "TIMES_WEEKLY" -> 6
                                    "TIMES_MONTHLY" -> 28
                                    "TIMES_YEARLY" -> 365
                                    else -> 90
                                }
                                IconButton(
                                    onClick = { if (freqCount > minVal) freqCount-- },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease")
                                }
                                IconButton(
                                    onClick = { if (freqCount < maxVal) freqCount++ },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase")
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"))
                    }
                    Button(
                        onClick = {
                            val parsedTarget = targetValueStr.replace(',', '.').toFloatOrNull()?.coerceAtLeast(0.01f) ?: 1f
                            val specDays = when (frequency) {
                                "TIMES_WEEKLY", "TIMES_MONTHLY", "TIMES_YEARLY" -> "$freqCount$periodicModeSuffix"
                                "INTERVAL" -> "$freqCount$intervalModeSuffix"
                                else -> ""
                            }
                            onSave(
                                habit.copy(
                                    name = name.trim().ifBlank { habit.name },
                                    isNegative = isNegative,
                                    type = if (isNumeric) "NUMBER" else "BINARY",
                                    targetValue = if (isNumeric) parsedTarget else 1f,
                                    unit = if (isNumeric) unit.trim() else "",
                                    frequency = frequency,
                                    specificDays = specDays
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet, contentColor = Color.White),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(tr(language, "Übernehmen", "შენახვა", "应用", "Apply", "Appliquer"))
                    }
                }
            }
        }
    }
}
