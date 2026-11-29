package com.example.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    onDismiss: () -> Unit,
    onSave: (Set<Int>) -> Unit
) {
    // Empty set means "all habits" by convention
    var isAllSelected by remember { mutableStateOf(initiallySelectedIds.isEmpty()) }
    var selectedIds by remember {
        mutableStateOf(
            if (initiallySelectedIds.isEmpty()) allHabits.map { it.id }.toSet() else initiallySelectedIds
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = AppCard,
            border = androidx.compose.foundation.BorderStroke(1.dp, AppBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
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
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Toggle "All Habits"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ProgressTrack)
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
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Switch(
                        checked = isAllSelected,
                        onCheckedChange = { next ->
                            isAllSelected = next
                            selectedIds = if (next) allHabits.map { it.id }.toSet() else emptySet()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PrimaryViolet,
                            checkedTrackColor = PrimaryViolet.copy(alpha = 0.3f)
                        )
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
                                .clip(RoundedCornerShape(8.dp))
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
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isAllSelected) TextSecondary else TextPrimary,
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
                                    checkedColor = PrimaryViolet,
                                    uncheckedColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                            fontSize = 13.sp
                        )
                    }

                    Button(
                        onClick = {
                            val finalResult = if (isAllSelected || selectedIds.size == allHabits.size) {
                                emptySet() // Empty means all
                            } else {
                                selectedIds
                            }
                            onSave(finalResult)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = tr(language, "Speichern", "შენახვა", "保存", "Save", "Enregistrer"),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
