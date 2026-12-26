package com.example.ui.screens.createhabit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HabitFolder
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.screens.today.TodayFolderDialog
import com.example.ui.theme.*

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
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val effectiveAccent = activeColor
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (isEInk) {
        lerp(effectiveAccent, Color.Black, 0.35f)
    } else {
        lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    }
    var expanded by remember { mutableStateOf(initiallyExpanded) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape,
                accentTint = if (expanded) effectiveAccent else null,
                tintStrength = if (expanded) 0.03f else 0f,
                borderColor = if (expanded) effectiveAccent.copy(alpha = if (isEInk) 0.72f else 0.52f) else palette.border,
                borderWidth = if (isEInk) 1.5.dp else if (expanded) 1.2.dp else 1.dp
            )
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
                        .clip(FrequencyShapes.ControlShape)
                        .background(if (hasActiveValue) effectiveAccent else palette.elevatedBg)
                        .border(
                            width = if (isEInk) 1.25.dp else 1.dp,
                            color = if (hasActiveValue) selectedRim else palette.border,
                            shape = FrequencyShapes.ControlShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (hasActiveValue) onAccent else TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = summaryText,
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (hasActiveValue) palette.accentLuminous else palette.mutedMeta,
                        fontWeight = if (hasActiveValue) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        color = if (isEInk) Color(0xFF111115).copy(alpha = 0.35f) else palette.borderSubtle,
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
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        reminders.forEachIndexed { index, reminderTime ->
            Surface(
                onClick = { onEditReminder(index, reminderTime) },
                shape = FrequencyShapes.ControlShape,
                color = palette.elevatedBg,
                border = BorderStroke(if (isEInk) 1.25.dp else 1.dp, palette.border),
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
                            tint = palette.accentLuminous,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = reminderTime,
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    IconButton(
                        onClick = { onRemoveReminder(index) }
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

        FrequencySecondaryButton(
            text = tr(language, "Erinnerung hinzufügen", "შეხსენების დამატება", "添加提醒", "Add Reminder", "Ajouter un rappel"),
            onClick = onAddReminderClick,
            accentColor = activeColor,
            iconVector = Icons.Default.Add,
            minHeight = 46.dp,
            modifier = Modifier.fillMaxWidth()
        )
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
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val effectiveAccent = activeColor
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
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
            fontFamily = FrequencyDisplayFontFamily,
            style = MaterialTheme.typography.labelMedium,
            color = palette.mutedMeta,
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
                    shape = FrequencyShapes.ControlShape,
                    color = palette.inputBg,
                    border = BorderStroke(if (isEInk) 1.25.dp else 1.dp, palette.border),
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
                                    val raw = HabitIconMapping.getColor(it.color)
                                    if (isEInk && raw.luminance() > 0.58f) lerp(raw, Color(0xFF0F172A), 0.25f) else raw
                                } ?: TextPrimary.copy(alpha = 0.78f),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = selectedFolder?.name ?: tr(language, "Kein Ordner", "საქაღალდის გარეშე", "无文件夹", "No Folder", "Aucun dossier"),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selectedFolder != null) TextPrimary else TextPrimary.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = TextPrimary)
                    }
                }

                DropdownMenu(
                    expanded = isDropdownOpen,
                    onDismissRequest = { isDropdownOpen = false },
                    containerColor = palette.cardBg,
                    shape = FrequencyShapes.CardShape
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                tr(language, "Kein Ordner", "საქაღალდის გარეშე", "无文件夹", "No Folder", "Aucun dossier"),
                                fontFamily = FrequencyBodyFontFamily,
                                color = palette.mutedMeta
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Close, contentDescription = null, tint = palette.mutedMeta, modifier = Modifier.size(16.dp)) },
                        onClick = { onFolderSelected(null); isDropdownOpen = false }
                    )
                    allFolders.forEach { folder ->
                        val rawFColor = HabitIconMapping.getColor(folder.color)
                        val fColor = if (isEInk && rawFColor.luminance() > 0.58f) lerp(rawFColor, Color(0xFF0F172A), 0.25f) else rawFColor
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = folder.name,
                                    fontFamily = FrequencyDisplayFontFamily,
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
                    shape = FrequencyShapes.ControlShape,
                    color = effectiveAccent,
                    border = if (isEInk) {
                        BorderStroke(1.5.dp, lerp(effectiveAccent, Color.Black, 0.35f))
                    } else {
                        BorderStroke(1.dp, lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f))
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = tr(language, "Neuer Ordner", "ახალი საქაღალდე", "新文件夹", "New Folder", "Nouveau dossier"),
                            tint = onAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
