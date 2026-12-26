package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.components.AppTextField
import com.example.ui.theme.*

@Composable
fun HabitIconPickerDialog(
    language: String,
    selectedIcon: String,
    iconSearchQuery: String,
    onIconSearchQueryChange: (String) -> Unit,
    filteredIcons: List<Pair<String, Int>>,
    activeColor: Color,
    onIconSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val effectiveAccent = activeColor
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (isEInk) {
        lerp(effectiveAccent, Color.Black, 0.35f)
    } else {
        lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    }

    var selectedCategoryId by remember { mutableStateOf("all") }

    val displayedIcons = remember(filteredIcons, iconSearchQuery, selectedCategoryId) {
        if (iconSearchQuery.isNotBlank() || selectedCategoryId == "all") {
            filteredIcons
        } else {
            val categoryKeys = HabitIconMapping.categories
                .find { it.id == selectedCategoryId }
                ?.keys
                ?.toSet()
                .orEmpty()
            if (categoryKeys.isEmpty()) filteredIcons else filteredIcons.filter { it.first in categoryKeys }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        FrequencyDialogSurface(
            accentColor = effectiveAccent,
            shape = FrequencyShapes.DialogShape,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.78f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(
                            language,
                            "Symbol auswählen",
                            "აირჩიეთ სიმბოლო",
                            "选择图标",
                            "Choose Icon",
                            "Choisir une icône"
                        ),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = tr(language, "Schließen", "დახურვა", "关闭", "Close", "Fermer"),
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                AppTextField(
                    value = iconSearchQuery,
                    onValueChange = onIconSearchQueryChange,
                    accentColor = effectiveAccent,
                    placeholderText = tr(
                        language,
                        "Symbol suchen (z.B. Sport, Buch, Wasser)...",
                        "ძიება...",
                        "搜索图标...",
                        "Search icon...",
                        "Rechercher une icône..."
                    ),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = palette.mutedMeta,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = if (iconSearchQuery.isNotBlank()) {
                        {
                            IconButton(onClick = { onIconSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = tr(language, "Löschen", "გასუფთავება", "清除", "Clear", "Effacer"),
                                    tint = palette.mutedMeta,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    } else null,
                    testTag = "icon_search_input"
                )

                // Category filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HabitIconMapping.categories.forEach { category ->
                        val isSelected = selectedCategoryId == category.id && iconSearchQuery.isBlank()
                        Surface(
                            onClick = {
                                selectedCategoryId = category.id
                                if (iconSearchQuery.isNotBlank()) onIconSearchQueryChange("")
                            },
                            shape = FrequencyShapes.ChipShape,
                            color = when {
                                isSelected -> effectiveAccent
                                isEInk -> palette.cardBg
                                else -> palette.elevatedBg
                            },
                            border = BorderStroke(
                                width = if (isSelected && isEInk) 1.5.dp else 1.dp,
                                color = if (isSelected) selectedRim else palette.border
                            )
                        ) {
                            Text(
                                text = category.getLocalizedName(language),
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isSelected) onAccent else TextPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(if (isEInk) palette.cardBg else palette.elevatedBg, RoundedCornerShape(16.dp))
                        .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                        .padding(10.dp)
                ) {
                    if (displayedIcons.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tr(language, "Keine Symbole gefunden", "სიმბოლო ვერ მოიძებნა", "未找到图标", "No icons found", "Aucune icône trouvée"),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.mutedMeta
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 48.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(displayedIcons, key = { it.first }) { (key, _) ->
                                val isSelected = selectedIcon == key
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) effectiveAccent else palette.cardBg)
                                        .border(
                                            width = if (isSelected && isEInk) 1.5.dp else 1.dp,
                                            color = if (isSelected) selectedRim else palette.border,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            onIconSelect(key)
                                            onDismiss()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = HabitIconMapping.getIcon(key),
                                        contentDescription = key,
                                        tint = if (isSelected) onAccent else TextPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
