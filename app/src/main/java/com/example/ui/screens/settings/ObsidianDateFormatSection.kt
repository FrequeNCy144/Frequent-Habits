package com.example.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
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
    language: String,
    accentColor: Color = PrimaryViolet
) {
    val context = LocalContext.current
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (isEInk) lerp(effectiveAccent, Color.Black, 0.35f) else lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    val iconTint = palette.accentLuminous
    val borderColor = palette.border
    val strokeWidth = if (isEInk) 1.5.dp else 1.dp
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
            fontFamily = FrequencyDisplayFontFamily,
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
                Surface(
                    shape = FrequencyShapes.ChipShape,
                    color = if (isSelected) effectiveAccent else palette.elevatedBg,
                    border = BorderStroke(
                        width = if (isSelected || isEInk) 1.5.dp else 1.dp,
                        color = if (isSelected) selectedRim else borderColor
                    ),
                    modifier = Modifier
                        .clip(FrequencyShapes.ChipShape)
                        .clickable {
                            isCustomSelected = false
                            onDateFormatChange(formatKey)
                            ObsidianDailyNotesManager.setDateFormat(context, formatKey)
                        }
                ) {
                    Text(
                        text = label,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isSelected) onAccentColor else TextPrimary,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
                    )
                }
            }

            Surface(
                shape = FrequencyShapes.ChipShape,
                color = if (isCustomSelected) effectiveAccent else palette.elevatedBg,
                border = BorderStroke(
                    width = if (isCustomSelected || isEInk) 1.5.dp else 1.dp,
                    color = if (isCustomSelected) selectedRim else borderColor
                ),
                modifier = Modifier
                    .clip(FrequencyShapes.ChipShape)
                    .clickable { isCustomSelected = true }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = if (isCustomSelected) onAccentColor else TextPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = tr(language, "Eigenes Format", "საკუთარი", "自定义", "Custom", "Personnalisé"),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 12.sp,
                        fontWeight = if (isCustomSelected) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isCustomSelected) onAccentColor else TextPrimary
                    )
                }
            }
        }

        AnimatedVisibility(visible = isCustomSelected) {
            OutlinedTextField(
                value = dateFormat,
                onValueChange = { newFormat ->
                    onDateFormatChange(newFormat)
                    ObsidianDailyNotesManager.setDateFormat(context, newFormat)
                },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FrequencyBodyFontFamily),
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
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 12.sp
                    )
                },
                placeholder = {
                    Text(
                        "dddd, MMMM Do YYYY",
                        fontFamily = FrequencyBodyFontFamily,
                        color = palette.mutedMeta,
                        fontSize = 12.sp
                    )
                },
                singleLine = true,
                shape = FrequencyShapes.InputShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.inputBg,
                    unfocusedContainerColor = palette.inputBg,
                    focusedBorderColor = effectiveAccent,
                    unfocusedBorderColor = borderColor,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = effectiveAccent
                ),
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
                                tint = TextPrimary.copy(alpha = 0.78f),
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
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.mutedMeta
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
                        "de" to "Deutsch",
                        "fr" to "Français",
                        "ru" to "Русский"
                    ).forEach { (code, label) ->
                        val isLocSelected = dateLocale.equals(code, ignoreCase = true)
                        Surface(
                            shape = FrequencyShapes.ChipShape,
                            color = if (isLocSelected) effectiveAccent else palette.elevatedBg,
                            border = BorderStroke(
                                width = if (isLocSelected || isEInk) 1.5.dp else 1.dp,
                                color = if (isLocSelected) selectedRim else borderColor
                            ),
                            modifier = Modifier
                                .clip(FrequencyShapes.ChipShape)
                                .clickable {
                                    dateLocale = code
                                    ObsidianDailyNotesManager.setDateLocale(context, code)
                                }
                        ) {
                            Text(
                                text = label,
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = if (isLocSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isLocSelected) onAccentColor else TextPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        val previewName = remember(dateFormat, dateLocale) {
            ObsidianDailyNotesManager.resolveTargetFileName(context, EffectiveDateHelper.today(context))
        }

        Surface(
            color = palette.elevatedBg,
            shape = FrequencyShapes.ControlShape,
            border = BorderStroke(strokeWidth, borderColor),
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
                    tint = iconTint,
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
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.mutedMeta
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
