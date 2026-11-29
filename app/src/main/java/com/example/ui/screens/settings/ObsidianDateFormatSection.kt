package com.example.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EffectiveDateHelper
import com.example.data.obsidian.ObsidianDailyNotesManager
import com.example.tr
import com.example.ui.theme.*

@Composable
fun ObsidianDateFormatSection(
    dateFormat: String,
    onDateFormatChange: (String) -> Unit,
    language: String
) {
    val context = LocalContext.current
    val isEInk = LocalEInkMode.current
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder
    var dateLocale by remember { mutableStateOf(ObsidianDailyNotesManager.getDateLocale(context)) }

    val standardPresets = listOf(
        "yyyy-MM-dd" to "YYYY-MM-DD",
        "dd.MM.yyyy" to "DD.MM.YYYY",
        "yyyyMMdd" to "YYYYMMDD",
        "dddd, MMMM Do YYYY" to "dddd, MMMM Do YYYY"
    )
    val isStandardPreset = standardPresets.any { it.first.equals(dateFormat, ignoreCase = true) }
    var isCustomSelected by remember { mutableStateOf(!isStandardPreset) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = tr(
                language,
                "Dateinamen-Format",
                "თარიღის ფორმატი",
                "文件名日期格式",
                "File Date Format",
                "Format de date du fichier"
            ),
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            standardPresets.forEach { (formatKey, label) ->
                val isSelected = !isCustomSelected && dateFormat.equals(formatKey, ignoreCase = true)
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        isCustomSelected = false
                        onDateFormatChange(formatKey)
                        ObsidianDailyNotesManager.setDateFormat(context, formatKey)
                    },
                    label = {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = borderColor,
                        selectedBorderColor = PrimaryViolet
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = AppCard,
                        labelColor = TextSecondary,
                        selectedContainerColor = PrimaryViolet.copy(alpha = 0.16f),
                        selectedLabelColor = PrimaryViolet
                    )
                )
            }

            FilterChip(
                selected = isCustomSelected,
                onClick = { isCustomSelected = true },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = if (isCustomSelected) PrimaryViolet else TextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                },
                label = {
                    Text(
                        text = tr(language, "Eigenes Format", "საკუთარი", "自定义", "Custom", "Personnalisé"),
                        fontSize = 12.sp,
                        fontWeight = if (isCustomSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                shape = RoundedCornerShape(10.dp),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isCustomSelected,
                    borderColor = borderColor,
                    selectedBorderColor = PrimaryViolet
                ),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = AppCard,
                    labelColor = TextSecondary,
                    selectedContainerColor = PrimaryViolet.copy(alpha = 0.16f),
                    selectedLabelColor = PrimaryViolet
                )
            )
        }

        AnimatedVisibility(visible = isCustomSelected) {
            OutlinedTextField(
                value = dateFormat,
                onValueChange = { newFormat ->
                    onDateFormatChange(newFormat)
                    ObsidianDailyNotesManager.setDateFormat(context, newFormat)
                },
                label = {
                    Text(
                        tr(
                            language,
                            "Eigenes Format (z.B. dddd, MMMM Do YYYY)",
                            "საკუთარი ფორმატი",
                            "自定义格式",
                            "Custom Format",
                            "Format personnalisé"
                        ),
                        fontSize = 12.sp
                    )
                },
                placeholder = { Text("dddd, MMMM Do YYYY", fontSize = 12.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    if (dateFormat.isNotBlank()) {
                        IconButton(onClick = {
                            onDateFormatChange("yyyy-MM-dd")
                            ObsidianDailyNotesManager.setDateFormat(context, "yyyy-MM-dd")
                            isCustomSelected = false
                        }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = tr(language, "Zurücksetzen", "გასუფთავება", "重置", "Reset", "Réinitialiser"),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            )
        }

        val hasTextTokens = dateFormat.contains("dddd", ignoreCase = true) ||
            dateFormat.contains("MMMM", ignoreCase = true) ||
            dateFormat.contains("Do", ignoreCase = true) ||
            dateFormat.contains("MMM", ignoreCase = true)

        AnimatedVisibility(visible = hasTextTokens) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = tr(language, "Sprache für ausgeschriebene Daten", "ენის თარიღი", "日期文本语言", "Date Name Language", "Langue de date"),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    listOf(
                        "app" to tr(language, "App-Standard", "აპლიკაცია", "应用语言", "App Default", "Par défaut"),
                        "en" to "English",
                        "de" to "Deutsch"
                    ).forEach { (code, label) ->
                        val isLocSelected = dateLocale.equals(code, ignoreCase = true)
                        FilterChip(
                            selected = isLocSelected,
                            onClick = {
                                dateLocale = code
                                ObsidianDailyNotesManager.setDateLocale(context, code)
                            },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isLocSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isLocSelected,
                                borderColor = borderColor,
                                selectedBorderColor = PrimaryViolet
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = AppCard,
                                labelColor = TextSecondary,
                                selectedContainerColor = PrimaryViolet.copy(alpha = 0.16f),
                                selectedLabelColor = PrimaryViolet
                            )
                        )
                    }
                }
            }
        }

        val previewName = remember(dateFormat, dateLocale) {
            ObsidianDailyNotesManager.resolveTargetFileName(context, EffectiveDateHelper.today(context))
        }

        Surface(
            color = PrimaryViolet.copy(alpha = 0.08f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, if (isEInk) borderColor else PrimaryViolet.copy(alpha = 0.28f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = PrimaryViolet,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(
                            language,
                            "Vorschau Dateiname (heute)",
                            "ფაილის სახელის გადახედვა",
                            "今日文件名预览",
                            "Today's Filename Preview",
                            "Aperçu du fichier (aujourd'hui)"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Text(
                        text = previewName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
