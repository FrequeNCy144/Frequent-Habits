package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Habit
import com.example.tr
import com.example.ui.theme.*

@Composable
fun ObsidianHabitSelectionDialog(
    allHabits: List<Habit>,
    initiallySelectedIds: Set<Int>,
    language: String,
    accentColor: Color = PrimaryViolet,
    onDismiss: () -> Unit,
    onSave: (Set<Int>) -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White

    // Empty set means "all habits" by convention
    var isAllSelected by remember { mutableStateOf(initiallySelectedIds.isEmpty()) }
    var selectedIds by remember {
        mutableStateOf(
            if (initiallySelectedIds.isEmpty()) allHabits.map { it.id }.toSet() else initiallySelectedIds
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) { _ ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = tr(
                        language,
                        "Gewohnheiten für Obsidian",
                        "ჩვევები Obsidian-ისთვის",
                        "Obsidian 同步习惯选择",
                        "Habits for Obsidian",
                        "Habitudes pour Obsidian"
                    ),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Text(
                    text = tr(
                        language,
                        "Wähle aus, welche Gewohnheiten in die Notiz einfließen sollen.",
                        "აირჩიეთ ჩვევები სინქრონიზაციისთვის.",
                        "选择要写入笔记的习惯项目。",
                        "Select which habits should be included in daily notes.",
                        "Sélectionnez les habitudes à inclure dans les notes."
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedMeta
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Toggle "All Habits"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(FrequencyShapes.ControlShape)
                        .background(palette.elevatedBg)
                        .border(1.dp, palette.border, FrequencyShapes.ControlShape)
                        .clickable {
                            val next = !isAllSelected
                            isAllSelected = next
                            selectedIds = if (next) allHabits.map { it.id }.toSet() else emptySet()
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = tr(
                            language,
                            "Alle Gewohnheiten synchronisieren",
                            "ყველა ჩვევის სინქრონიზაცია",
                            "同步所有习惯",
                            "Sync all habits",
                            "Synchroniser toutes les habitudes"
                        ),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    Switch(
                        checked = isAllSelected,
                        onCheckedChange = { next ->
                            isAllSelected = next
                            selectedIds = if (next) allHabits.map { it.id }.toSet() else emptySet()
                        },
                        colors = frequencySwitchColors(effectiveAccent)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Habits List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                ) {
                    items(allHabits, key = { it.id }) { habit ->
                        val isChecked = isAllSelected || habit.id in selectedIds
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(FrequencyShapes.ChipShape)
                                .clickable(enabled = !isAllSelected) {
                                    selectedIds = if (habit.id in selectedIds) {
                                        selectedIds - habit.id
                                    } else {
                                        selectedIds + habit.id
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = habit.name,
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isAllSelected) palette.mutedMeta else TextPrimary,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Checkbox(
                                checked = isChecked,
                                enabled = !isAllSelected,
                                onCheckedChange = { checked ->
                                    selectedIds = if (checked) {
                                        selectedIds + habit.id
                                    } else {
                                        selectedIds - habit.id
                                    }
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = effectiveAccent,
                                    checkmarkColor = onAccentColor,
                                    uncheckedColor = palette.mutedMeta
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Actions
                FrequencyDialogButtons(
                    dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                    confirmText = tr(language, "Speichern", "შენახვა", "保存", "Save", "Enregistrer"),
                    onDismiss = onDismiss,
                    onConfirm = {
                        val finalResult = if (isAllSelected || selectedIds.size == allHabits.size) {
                            emptySet() // Empty means all
                        } else {
                            selectedIds
                        }
                        onSave(finalResult)
                    },
                    accentColor = accentColor
                )
            }
        }
    }
}
