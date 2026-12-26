package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.components.ColorPaletteSelector
import com.example.ui.theme.*

@Composable
fun CreateHabitStepBasis(
    language: String,
    name: String,
    onNameChange: (String) -> Unit,
    nameError: Boolean,
    onNameErrorChange: (Boolean) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    nameFocusRequester: androidx.compose.ui.focus.FocusRequester,
    selectedColor: String,
    onColorSelect: (String) -> Unit,
    selectedIcon: String,
    onIconSelect: (String) -> Unit,
    iconSearchQuery: String,
    onIconSearchQueryChange: (String) -> Unit,
    activeColor: Color,
    habitPreviewColor: Color = activeColor,
    filteredIcons: List<Pair<String, Int>>
) {
    // Card 1: One line for Habit Name, one line for Description
    HabitIdentityHeroCard(
        language = language,
        name = name,
        onNameChange = onNameChange,
        nameError = nameError,
        onNameErrorChange = onNameErrorChange,
        description = description,
        onDescriptionChange = onDescriptionChange,
        nameFocusRequester = nameFocusRequester,
        activeColor = activeColor
    )

    // Card 2: Color Palette + Full vertical grid of all icons
    HabitVisualIdentityCard(
        language = language,
        selectedIcon = selectedIcon,
        onIconSelect = onIconSelect,
        selectedColor = selectedColor,
        onColorSelect = onColorSelect,
        activeColor = activeColor,
        habitPreviewColor = habitPreviewColor
    )
}

@Composable
private fun HabitVisualIdentityCard(
    language: String,
    selectedIcon: String,
    onIconSelect: (String) -> Unit,
    selectedColor: String,
    onColorSelect: (String) -> Unit,
    activeColor: Color,
    habitPreviewColor: Color
) {
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val iconHighlight = habitPreviewColor
    val onIconHighlight = if (iconHighlight.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (isEInk) lerp(iconHighlight, Color.Black, 0.35f) else lerp(iconHighlight, Color.White, 0.25f).copy(alpha = 0.45f)

    val allIcons = remember { HabitIconMapping.iconList }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
            .testTag("habit_visual_identity_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section A: Color Palette
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = tr(language, "Farbe", "ფერი", "颜色", "Color", "Couleur"),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                ColorPaletteSelector(
                    selectedColorKey = selectedColor,
                    onColorSelected = onColorSelect,
                    language = language
                )
            }

            HorizontalDivider(
                color = if (isEInk) Color(0xFF111115).copy(alpha = 0.35f) else palette.borderSubtle,
                thickness = 1.dp
            )

            // Section B: Continuous vertical scrollable grid of all icons
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = tr(
                            language,
                            "Symbol wählen",
                            "აირჩიეთ სიმბოლო",
                            "选择图标",
                            "Choose Icon",
                            "Choisir une icône"
                        ),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${allIcons.size} " + tr(language, "Symbole", "სიმბოლო", "个图标", "icons", "icônes"),
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.mutedMeta
                    )
                }

                // Fixed-height vertically scrollable 6-column icon viewport
                val gridShape = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(252.dp)
                        .clip(gridShape)
                        .background(
                            color = if (isEInk) palette.cardBg else palette.elevatedBg.copy(alpha = 0.45f),
                            shape = gridShape
                        )
                        .border(1.dp, palette.borderSubtle, gridShape)
                ) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(6),
                        contentPadding = PaddingValues(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("habit_icon_grid")
                    ) {
                        items(allIcons, key = { it.first }) { (iconKey, _) ->
                            val isSelected = selectedIcon == iconKey
                            Surface(
                                onClick = { onIconSelect(iconKey) },
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isSelected -> iconHighlight
                                    isEInk -> palette.cardBg
                                    else -> palette.elevatedBg
                                },
                                border = BorderStroke(
                                    width = if (isSelected && isEInk) 1.5.dp else 1.dp,
                                    color = if (isSelected) selectedRim else palette.border
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .testTag("icon_tile_$iconKey")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = HabitIconMapping.getIcon(iconKey),
                                        contentDescription = iconKey,
                                        tint = if (isSelected) onIconHighlight else TextPrimary,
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
