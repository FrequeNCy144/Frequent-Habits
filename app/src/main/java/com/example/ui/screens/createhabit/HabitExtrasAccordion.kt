package com.example.ui.screens.createhabit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.components.AppTextField
import com.example.ui.components.InfoIconButton
import com.example.ui.screens.today.TodayFolderDialog
import com.example.ui.theme.*
import com.frequent.habits.R

@Composable
internal fun ExtraAccordionCard(
    title: String,
    summaryText: String,
    hasActiveValue: Boolean,
    icon: ImageVector,
    activeColor: Color,
    initiallyExpanded: Boolean = false,
    content: @Composable () -> Unit
) {
    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else activeColor
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder
    var expanded by remember { mutableStateOf(initiallyExpanded) }

    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (isEInk) 1.5.dp else if (expanded) 1.2.dp else 1.dp,
            color = if (expanded && !isEInk) effectiveAccent.copy(alpha = 0.55f) else borderColor
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(
                            when {
                                isEInk && hasActiveValue -> Color(0xFF111115)
                                isEInk -> ProgressTrack
                                hasActiveValue -> activeColor.copy(alpha = 0.16f)
                                else -> ProgressTrack
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = when {
                            isEInk && hasActiveValue -> Color.White
                            isEInk -> TextPrimary
                            hasActiveValue -> activeColor
                            else -> TextSecondary
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = summaryText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (hasActiveValue && !isEInk) activeColor else TextSecondary,
                        fontWeight = if (hasActiveValue) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        color = if (isEInk) Color(0xFF111115).copy(alpha = 0.35f) else AppBorder.copy(alpha = 0.6f),
                        thickness = 1.dp
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        content()
                    }
                }
            }
        }
    }
}

@Composable
internal fun HabitRemindersSectionBody(
    language: String,
    activeColor: Color,
    reminders: List<String>,
    onAddReminderClick: () -> Unit,
    onRemoveReminder: (Int) -> Unit,
    onEditReminder: (Int, String) -> Unit
) {
    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else activeColor
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        reminders.forEachIndexed { index, reminderTime ->
            Surface(
                onClick = { onEditReminder(index, reminderTime) },
                shape = RoundedCornerShape(12.dp),
                color = ProgressTrack.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = effectiveAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = reminderTime,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    IconButton(
                        onClick = { onRemoveReminder(index) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = tr(language, "Entfernen", "წაშლა", "删除", "Delete", "Supprimer"),
                            tint = FailedRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onAddReminderClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, borderColor),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = ProgressTrack.copy(alpha = 0.5f),
                contentColor = TextPrimary
            )
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = tr(language, "Erinnerung hinzufügen", "შეხსენების დამატება", "添加提醒", "Add Reminder", "Ajouter un rappel"),
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
internal fun HabitFolderAndStartBody(
    language: String,
    activeColor: Color,
    allFolders: List<HabitFolder>,
    selectedFolderId: Int?,
    onFolderSelected: (Int?) -> Unit,
    onCreateFolder: ((name: String, icon: String, color: String) -> Int)?
) {
    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else activeColor
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var isDropdownOpen by remember { mutableStateOf(false) }

    if (showNewFolderDialog && onCreateFolder != null) {
        TodayFolderDialog(
            folder = null,
            language = language,
            accentColor = activeColor,
            onDismiss = { showNewFolderDialog = false },
            onSave = { name, icon, color ->
                val newId = onCreateFolder(name, icon, color)
                onFolderSelected(newId)
                showNewFolderDialog = false
            }
        )
    }

    val selectedFolder = remember(allFolders, selectedFolderId) {
        allFolders.find { it.id == selectedFolderId }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Folder selector
        Text(
            text = tr(language, "Ordner", "საქაღალდე", "文件夹", "Folder", "Dossier"),
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                Surface(
                    onClick = { isDropdownOpen = true },
                    shape = RoundedCornerShape(12.dp),
                    color = ProgressTrack.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = selectedFolder?.let { HabitIconMapping.getIcon(it.icon) } ?: Icons.Default.Folder,
                                contentDescription = null,
                                tint = selectedFolder?.let {
                                    if (isEInk) TextPrimary else HabitIconMapping.getColor(it.color)
                                } ?: TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = selectedFolder?.name ?: tr(language, "Kein Ordner", "საქაღალდის გარეშე", "无文件夹", "No Folder", "Aucun dossier"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selectedFolder != null) TextPrimary else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = TextSecondary)
                    }
                }

                DropdownMenu(
                    expanded = isDropdownOpen,
                    onDismissRequest = { isDropdownOpen = false },
                    containerColor = AppCard,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    DropdownMenuItem(
                        text = { Text(tr(language, "Kein Ordner", "საქაღალდის გარეშე", "无文件夹", "No Folder", "Aucun dossier"), color = TextSecondary) },
                        leadingIcon = { Icon(Icons.Default.Close, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp)) },
                        onClick = { onFolderSelected(null); isDropdownOpen = false }
                    )
                    allFolders.forEach { folder ->
                        val fColor = if (isEInk) TextPrimary else HabitIconMapping.getColor(folder.color)
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = folder.name,
                                    color = TextPrimary,
                                    fontWeight = if (folder.id == selectedFolderId) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            leadingIcon = {
                                Icon(HabitIconMapping.getIcon(folder.icon), contentDescription = null, tint = fColor, modifier = Modifier.size(18.dp))
                            },
                            onClick = { onFolderSelected(folder.id); isDropdownOpen = false }
                        )
                    }
                }
            }

            if (onCreateFolder != null) {
                Surface(
                    onClick = { showNewFolderDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    color = effectiveAccent,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = tr(language, "Neuer Ordner", "ახალი საქაღალდე", "新文件夹", "New Folder", "Nouveau dossier"),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
