package com.example.ui.screens.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.components.AppTextField
import com.example.ui.components.ColorPaletteSelector
import com.example.ui.theme.*
import com.frequent.habits.R

@Composable
fun FolderVisualsCard(
    language: String,
    activeColor: Color,
    iconSearchQuery: String,
    onIconSearchQueryChange: (String) -> Unit,
    selectedCategoryId: String,
    onSelectCategoryId: (String) -> Unit,
    displayIcons: List<Pair<String, Any>>,
    selectedIcon: String,
    onSelectIcon: (String) -> Unit,
    selectedColor: String,
    onSelectColor: (String) -> Unit,
    nestedScrollConnection: NestedScrollConnection
) {
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val effectiveAccent = activeColor
    val onAccentFg = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (isEInk) {
        lerp(effectiveAccent, Color.Black, 0.25f)
    } else {
        lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(palette = palette, shape = FrequencyShapes.HeroCardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = FrequencyShapes.ChipShape,
                color = HabitOrange.copy(alpha = 0.15f),
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_palette),
                        contentDescription = null,
                        tint = HabitOrange,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = tr(language, "Aussehen anpassen", "გარეგნობის მორგება", "定制视觉外观", "Customize Visuals"),
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = tr(language, "Icon auswählen", "ხატულას არჩევა", "选择图标", "Select Icon"),
            fontFamily = FrequencyDisplayFontFamily,
            style = MaterialTheme.typography.labelMedium,
            color = palette.mutedMeta,
            fontWeight = FontWeight.Medium
        )

        AppTextField(
            value = iconSearchQuery,
            onValueChange = onIconSearchQueryChange,
            placeholderText = tr(language, "Icon durchsuchen...", "ძიება...", "搜索图标...", "Search icon..."),
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = palette.mutedMeta, modifier = Modifier.size(20.dp))
            },
            trailingIcon = {
                if (iconSearchQuery.isNotBlank()) {
                    IconButton(onClick = { onIconSearchQueryChange("") }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextPrimary.copy(alpha = 0.78f), modifier = Modifier.size(16.dp))
                    }
                }
            },
            accentColor = activeColor,
            testTag = "input_folder_icon_search"
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(HabitIconMapping.categories) { cat ->
                val isCatSelected = selectedCategoryId == cat.id
                Surface(
                    shape = FrequencyShapes.ChipShape,
                    color = if (isCatSelected) effectiveAccent else palette.elevatedBg,
                    border = BorderStroke(
                        width = if (isCatSelected || isEInk) 1.5.dp else 1.dp,
                        color = if (isCatSelected) selectedRim else palette.border
                    ),
                    modifier = Modifier
                        .clip(FrequencyShapes.ChipShape)
                        .clickable { onSelectCategoryId(cat.id) }
                ) {
                    Text(
                        text = cat.getLocalizedName(language),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isCatSelected) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isCatSelected) onAccentFg else TextPrimary,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .background(palette.elevatedBg, FrequencyShapes.CardShape)
                .border(if (isEInk) 1.5.dp else 1.dp, palette.border, FrequencyShapes.CardShape)
                .padding(8.dp)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 48.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(nestedScrollConnection)
            ) {
                items(displayIcons) { iconPair ->
                    val key = iconPair.first
                    val isSelected = selectedIcon == key
                    var showTooltip by remember { mutableStateOf(false) }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                if (isSelected) effectiveAccent else palette.cardBg,
                                FrequencyShapes.ControlShape
                            )
                            .border(
                                width = if (isSelected || isEInk) 1.5.dp else 1.dp,
                                color = if (isSelected) selectedRim else palette.border,
                                shape = FrequencyShapes.ControlShape
                            )
                            .pointerInput(key) {
                                detectTapGestures(
                                    onTap = { onSelectIcon(key) },
                                    onLongPress = { showTooltip = true }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = HabitIconMapping.getIcon(key),
                            contentDescription = key,
                            tint = if (isSelected) onAccentFg else TextPrimary.copy(alpha = 0.85f),
                            modifier = Modifier.size(24.dp)
                        )

                        if (showTooltip) {
                            val density = LocalDensity.current
                            val offsetInPx = with(density) { -52.dp.roundToPx() }
                            Popup(
                                alignment = Alignment.TopCenter,
                                offset = IntOffset(0, offsetInPx),
                                onDismissRequest = { showTooltip = false }
                            ) {
                                Surface(
                                    color = palette.cardBg,
                                    shape = FrequencyShapes.ChipShape,
                                    border = BorderStroke(1.dp, palette.border),
                                    modifier = Modifier.widthIn(max = 200.dp)
                                ) {
                                    Text(
                                        text = HabitIconMapping.getIconLabel(key, language),
                                        fontFamily = FrequencyDisplayFontFamily,
                                        color = TextPrimary,
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = palette.borderSubtle, thickness = 1.dp)

        Text(
            text = tr(language, "Farbe auswählen", "ფერის არჩევა", "选择颜色", "Select Color"),
            fontFamily = FrequencyDisplayFontFamily,
            style = MaterialTheme.typography.labelMedium,
            color = palette.mutedMeta,
            fontWeight = FontWeight.Medium
        )

        ColorPaletteSelector(
            selectedColorKey = selectedColor,
            onColorSelected = onSelectColor,
            language = language
        )
    }
}
