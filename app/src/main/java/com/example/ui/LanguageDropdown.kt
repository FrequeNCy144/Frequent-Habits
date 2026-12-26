package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageDropdown(
    currentLanguage: String,
    onLanguageSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    val languages = listOf(
        "en" to "English 🇬🇧",
        "de" to "Deutsch 🇩🇪",
        "fr" to "Français 🇫🇷",
        "ru" to "Русский 🇷🇺",
        "ka" to "ქართული 🇬🇪",
        "zh" to "简体中文 🇨🇳"
    )

    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = languages.find { it.first == currentLanguage }?.second ?: "English 🇬🇧"

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FrequencyDisplayFontFamily,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            ),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = palette.inputBg,
                unfocusedContainerColor = palette.inputBg,
                focusedBorderColor = if (palette.isEInk) palette.accent else accentColor,
                unfocusedBorderColor = palette.border,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedTrailingIconColor = if (palette.isEInk) palette.accent else palette.accentLuminous,
                unfocusedTrailingIconColor = palette.mutedMeta
            ),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            shape = FrequencyShapes.InputShape
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(palette.cardBg)
                .border(
                    width = if (palette.isEInk) 1.5.dp else 1.dp,
                    color = palette.border,
                    shape = FrequencyShapes.ControlShape
                )
        ) {
            languages.forEach { (code, label) ->
                val isSelected = code == currentLanguage
                DropdownMenuItem(
                    text = {
                        Text(
                            text = label,
                            fontFamily = if (isSelected) FrequencyDisplayFontFamily else FrequencyBodyFontFamily,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) {
                                palette.accentLuminous
                            } else {
                                TextPrimary
                            }
                        )
                    },
                    onClick = {
                        onLanguageSelected(code)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}
