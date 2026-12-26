package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.components.AppTextField
import com.example.ui.theme.*

@Composable
internal fun HabitStackingSelectionDialog(
    language: String,
    activeHabits: List<Habit>,
    allFolders: List<HabitFolder>,
    selectedStackedHabit: Habit?,
    accentColor: Color,
    onSelectStackedHabit: (Habit?) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    // Alphabetically sorted & filtered habits
    val filteredHabits = remember(activeHabits, searchQuery) {
        val sorted = activeHabits.sortedBy { it.name.lowercase() }
        if (searchQuery.isBlank()) {
            sorted
        } else {
            sorted.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
    }

    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (isEInk) {
        lerp(effectiveAccent, Color.Black, 0.35f)
    } else {
        lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    }

    Dialog(onDismissRequest = onDismiss) {
        FrequencyDialogSurface(
            accentColor = effectiveAccent,
            shape = FrequencyShapes.DialogShape,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.82f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header with title and close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(language, "Anker-Gewohnheit wählen", "ანკერის არჩევა", "选择锚点习惯", "Choose Anchor Habit"),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = tr(
                                language,
                                "Alphabetisch geordnet (${activeHabits.size} verfügbar)",
                                "ანბანის მიხედვით (${activeHabits.size})",
                                "按字母排序（共 ${activeHabits.size} 个）",
                                "Sorted alphabetically (${activeHabits.size} available)"
                            ),
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedMeta
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search field
                AppTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholderText = tr(language, "Gewohnheit suchen...", "ძებნა...", "搜索习惯...", "Search habit..."),
                    singleLine = true,
                    containerColor = palette.inputBg,
                    accentColor = effectiveAccent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Option: Standalone / No Anchor
                Surface(
                    onClick = { onSelectStackedHabit(null) },
                    shape = FrequencyShapes.ControlShape,
                    color = if (selectedStackedHabit == null) effectiveAccent else palette.elevatedBg,
                    border = BorderStroke(
                        if (isEInk && selectedStackedHabit == null) 1.5.dp else 1.dp,
                        if (selectedStackedHabit == null) selectedRim else palette.border
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selectedStackedHabit == null) onAccent.copy(alpha = 0.20f)
                                        else palette.cardBg
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = null,
                                    tint = if (selectedStackedHabit == null) onAccent else TextPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = tr(
                                    language,
                                    "Keine Anker-Gewohnheit (Eigenständig)",
                                    "ანკერის გარეშე (დამოუკიდებელი)",
                                    "无锚点习惯（独立）",
                                    "No Anchor Habit (Standalone)"
                                ),
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selectedStackedHabit == null) onAccent else TextPrimary,
                                fontWeight = if (selectedStackedHabit == null) FontWeight.Bold else FontWeight.SemiBold
                            )
                        }
                        if (selectedStackedHabit == null) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = onAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = palette.borderSubtle, thickness = 1.dp)
                Spacer(modifier = Modifier.height(6.dp))

                // List of habits with 1px divider between each
                if (filteredHabits.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tr(language, "Keine Gewohnheiten gefunden", "ვერ მოიძებნა", "未找到习惯", "No habits found"),
                            fontFamily = FrequencyBodyFontFamily,
                            color = palette.mutedMeta,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        itemsIndexed(filteredHabits, key = { _, habit -> habit.id }) { index, habit ->
                            val isSelected = habit.id == selectedStackedHabit?.id
                            val rawHColor = HabitIconMapping.getColor(habit.color)
                            val hColor = if (isEInk && rawHColor.luminance() > 0.58f) lerp(rawHColor, Color(0xFF0F172A), 0.25f) else rawHColor
                            val folder = allFolders.find { it.id == habit.folderId }

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) effectiveAccent else Color.Transparent)
                                        .clickable { onSelectStackedHabit(habit) }
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Left: Habit Icon + Habit Name (+ Folder subtitle if present)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) onAccent.copy(alpha = 0.20f) else hColor.copy(alpha = 0.18f)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = HabitIconMapping.getIcon(habit.icon),
                                                contentDescription = null,
                                                tint = if (isSelected) onAccent else hColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = habit.name,
                                                fontFamily = FrequencyDisplayFontFamily,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                color = if (isSelected) onAccent else TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (folder != null) {
                                                Text(
                                                    text = folder.name,
                                                    fontFamily = FrequencyBodyFontFamily,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isSelected) onAccent.copy(alpha = 0.85f) else palette.mutedMeta,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }

                                    // Right: Folder badge / icon on the right side + checkmark if selected
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (folder != null) {
                                            val rawFColor = HabitIconMapping.getColor(folder.color)
                                            val fColor = if (isEInk && rawFColor.luminance() > 0.58f) lerp(rawFColor, Color(0xFF0F172A), 0.25f) else rawFColor
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = when {
                                                    isSelected -> onAccent.copy(alpha = 0.16f)
                                                    else -> fColor.copy(alpha = 0.15f)
                                                },
                                                border = BorderStroke(
                                                    1.dp,
                                                    when {
                                                        isSelected -> onAccent.copy(alpha = 0.40f)
                                                        else -> fColor.copy(alpha = if (isEInk) 0.70f else 0.35f)
                                                    }
                                                )
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = HabitIconMapping.getIcon(folder.icon),
                                                        contentDescription = null,
                                                        tint = if (isSelected) onAccent else fColor,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = folder.name,
                                                        fontFamily = FrequencyDisplayFontFamily,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                        color = if (isSelected) onAccent else fColor,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }

                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = onAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                // 1px separator line between rows (as requested by user)
                                if (index < filteredHabits.lastIndex) {
                                    HorizontalDivider(
                                        color = palette.borderSubtle,
                                        thickness = 1.dp,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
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
