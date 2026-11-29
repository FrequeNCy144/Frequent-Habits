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

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = AppCard,
            border = BorderStroke(1.dp, AppBorder),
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
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextSecondary,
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
                    containerColor = ProgressTrack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Option: Standalone / No Anchor
                Surface(
                    onClick = { onSelectStackedHabit(null) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selectedStackedHabit == null) accentColor.copy(alpha = 0.12f) else ProgressTrack,
                    border = BorderStroke(1.dp, if (selectedStackedHabit == null) accentColor.copy(alpha = 0.4f) else AppBorder),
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
                                    .background(TextSecondary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = null,
                                    tint = TextSecondary,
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
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selectedStackedHabit == null) accentColor else TextPrimary,
                                fontWeight = if (selectedStackedHabit == null) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                        if (selectedStackedHabit == null) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = AppBorder, thickness = 1.dp)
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
                            color = TextSecondary,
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
                            val hColor = HabitIconMapping.getColor(habit.color)
                            val folder = allFolders.find { it.id == habit.folderId }

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) accentColor.copy(alpha = 0.12f) else Color.Transparent)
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
                                                .background(hColor.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = HabitIconMapping.getIcon(habit.icon),
                                                contentDescription = null,
                                                tint = hColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = habit.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                color = if (isSelected) accentColor else TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (folder != null) {
                                                Text(
                                                    text = folder.name,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary,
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
                                            val fColor = HabitIconMapping.getColor(folder.color)
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = fColor.copy(alpha = 0.15f),
                                                border = BorderStroke(1.dp, fColor.copy(alpha = 0.35f))
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = HabitIconMapping.getIcon(folder.icon),
                                                        contentDescription = null,
                                                        tint = fColor,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = folder.name,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                        color = fColor,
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
                                                tint = accentColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                // 1px separator line between rows (as requested by user)
                                if (index < filteredHabits.lastIndex) {
                                    HorizontalDivider(
                                        color = AppBorder.copy(alpha = 0.65f),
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
