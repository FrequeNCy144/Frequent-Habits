package com.example.ui.screens.settings

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.EffectiveDateHelper
import com.example.data.obsidian.ObsidianDailyNotesManager
import com.example.data.obsidian.ObsidianSyncResult
import com.example.tr
import com.example.ui.HabitsViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

fun LazyListScope.obsidianSettingsSubpage(
    viewModel: HabitsViewModel,
    language: String,
    accentColor: Color = PrimaryViolet
) {
    item {
        ObsidianSettingsSubpageContent(
            viewModel = viewModel,
            language = language,
            accentColor = accentColor
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ObsidianSettingsSubpageContent(
    viewModel: HabitsViewModel,
    language: String,
    accentColor: Color = PrimaryViolet
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val iconTint = palette.accentLuminous
    val strokeWidth = if (isEInk) 1.5.dp else 1.dp
    val borderColor = palette.border

    val allHabits by viewModel.habits.collectAsStateWithLifecycle()

    var folderUri by remember { mutableStateOf(ObsidianDailyNotesManager.getFolderUri(context)) }
    var dateFormat by remember { mutableStateOf(ObsidianDailyNotesManager.getDateFormat(context)) }
    var isEveningSyncEnabled by remember { mutableStateOf(ObsidianDailyNotesManager.isEveningSyncEnabled(context)) }
    var lastSyncInfo by remember { mutableStateOf(ObsidianDailyNotesManager.getLastSyncInfo(context)) }
    var isSyncing by remember { mutableStateOf(false) }
    var batchProgressText by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isStatusError by remember { mutableStateOf(false) }

    var selectedTargetDate by remember { mutableStateOf(EffectiveDateHelper.today(context).minusDays(1)) }
    var showDatePickerDialog by remember { mutableStateOf(false) }

    var isSyncFrontmatter by remember { mutableStateOf(ObsidianDailyNotesManager.isSyncFrontmatterEnabled(context)) }
    var isSyncChecklist by remember { mutableStateOf(ObsidianDailyNotesManager.isSyncChecklistEnabled(context)) }
    var isSyncIndividual by remember { mutableStateOf(ObsidianDailyNotesManager.isSyncIndividualHabitsEnabled(context)) }
    var syncedHabitIds by remember { mutableStateOf(ObsidianDailyNotesManager.getSyncedHabitIds(context)) }
    var showHabitSelectDialog by remember { mutableStateOf(false) }

    val isLinked = !folderUri.isNullOrBlank()

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            try {
                val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(uri, takeFlags)
                ObsidianDailyNotesManager.setFolderUri(context, uri.toString())
                folderUri = uri.toString()
                isStatusError = false
                statusMessage = tr(
                    language,
                    "Obsidian-Ordner erfolgreich verknüpft!",
                    "Obsidian-ის საქაღალდე დაკავშირებულია!",
                    "Obsidian 文件夹已成功关联！",
                    "Obsidian folder linked successfully!",
                    "Dossier Obsidian lié avec succès !"
                )
            } catch (e: Exception) {
                isStatusError = true
                statusMessage = tr(
                    language,
                    "Fehler beim Verknüpfen: ${e.message}",
                    "შეცდომა: ${e.message}",
                    "关联失败：${e.message}",
                    "Linking error: ${e.message}",
                    "Erreur de liaison : ${e.message}"
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Vault & Ordner-Verbindung
        ObsidianVaultCard(
            language = language,
            folderUri = folderUri,
            isLinked = isLinked,
            strokeWidth = strokeWidth,
            borderColor = borderColor,
            isEInk = isEInk,
            accentColor = accentColor,
            onPickFolder = { folderPickerLauncher.launch(null) }
        )

        // 2. Dateiformat & Notiz-Inhalt (zuerst einrichten)
        val unarchivedHabits = remember(allHabits) { allHabits.filter { !it.isArchived } }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.HeroCardShape
                )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = tr(
                            language,
                            "Format & Inhalt",
                            "ფორმატი და შინაარსი",
                            "格式与内容",
                            "Format & Content",
                            "Format et contenu"
                        ),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                ObsidianDateFormatSection(
                    dateFormat = dateFormat,
                    onDateFormatChange = { dateFormat = it },
                    language = language,
                    accentColor = accentColor
                )

                HorizontalDivider(color = palette.borderSubtle)

                ObsidianSyncOptionsSection(
                    language = language,
                    isSyncFrontmatter = isSyncFrontmatter,
                    onSyncFrontmatterChange = {
                        isSyncFrontmatter = it
                        ObsidianDailyNotesManager.setSyncFrontmatterEnabled(context, it)
                    },
                    isSyncChecklist = isSyncChecklist,
                    onSyncChecklistChange = {
                        isSyncChecklist = it
                        ObsidianDailyNotesManager.setSyncChecklistEnabled(context, it)
                    },
                    isSyncIndividual = isSyncIndividual,
                    onSyncIndividualChange = {
                        isSyncIndividual = it
                        ObsidianDailyNotesManager.setSyncIndividualHabitsEnabled(context, it)
                    },
                    totalHabitsCount = unarchivedHabits.size,
                    selectedHabitsCount = if (syncedHabitIds.isEmpty()) {
                        unarchivedHabits.size
                    } else {
                        syncedHabitIds.count { id -> unarchivedHabits.any { it.id == id } }
                    },
                    accentColor = accentColor,
                    onOpenHabitSelection = { showHabitSelectDialog = true }
                )
            }
        }

        // 3. Synchronisation & Automatik (danach syncen)
        ObsidianSyncActionCard(
            language = language,
            isLinked = isLinked,
            isEInk = isEInk,
            strokeWidth = strokeWidth,
            borderColor = borderColor,
            lastSyncInfo = lastSyncInfo,
            isEveningSyncEnabled = isEveningSyncEnabled,
            onEveningSyncToggle = { enabled ->
                isEveningSyncEnabled = enabled
                ObsidianDailyNotesManager.setEveningSyncEnabled(context, enabled)
            },
            selectedTargetDate = selectedTargetDate,
            onOpenDatePicker = { showDatePickerDialog = true },
            isSyncing = isSyncing,
            batchProgressText = batchProgressText,
            statusMessage = statusMessage,
            isStatusError = isStatusError,
            accentColor = accentColor,
            onSyncToday = {
                scope.launch {
                    isSyncing = true
                    batchProgressText = null
                    val res = ObsidianDailyNotesManager.syncToday(context, language)
                    isSyncing = false
                    lastSyncInfo = ObsidianDailyNotesManager.getLastSyncInfo(context)
                    when (res) {
                        is ObsidianSyncResult.Success -> {
                            isStatusError = false
                            statusMessage = tr(
                                language,
                                "Heutige Notiz '${res.fileName}' aktualisiert.",
                                "დღევანდელი ჩანაწერი განახლდა.",
                                "今日笔记 '${res.fileName}' 已更新。",
                                "Today's note '${res.fileName}' updated.",
                                "Note du jour '${res.fileName}' mise à jour."
                            )
                        }
                        is ObsidianSyncResult.Error -> {
                            isStatusError = true
                            statusMessage = res.message
                        }
                    }
                }
            },
            onSyncSelectedDate = {
                scope.launch {
                    isSyncing = true
                    batchProgressText = null
                    val res = ObsidianDailyNotesManager.syncDate(context, selectedTargetDate, language)
                    isSyncing = false
                    lastSyncInfo = ObsidianDailyNotesManager.getLastSyncInfo(context)
                    val formatted = selectedTargetDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                    when (res) {
                        is ObsidianSyncResult.Success -> {
                            isStatusError = false
                            statusMessage = tr(
                                language,
                                "Notiz für $formatted aktualisiert.",
                                "ჩანაწერი $formatted განახლდა.",
                                "$formatted 的笔记已更新。",
                                "Note for $formatted updated.",
                                "Note du $formatted mise à jour."
                            )
                        }
                        is ObsidianSyncResult.Error -> {
                            isStatusError = true
                            statusMessage = res.message
                        }
                    }
                }
            },
            onSyncLast30Days = {
                scope.launch {
                    isSyncing = true
                    var successCount = 0
                    val today = EffectiveDateHelper.today(context)
                    withContext(Dispatchers.IO) {
                        for (i in 0..29) {
                            withContext(Dispatchers.Main) {
                                batchProgressText = "${i + 1} / 30"
                            }
                            val res = ObsidianDailyNotesManager.syncDate(context, today.minusDays(i.toLong()), language)
                            if (res is ObsidianSyncResult.Success) successCount++
                        }
                    }
                    isSyncing = false
                    batchProgressText = null
                    lastSyncInfo = ObsidianDailyNotesManager.getLastSyncInfo(context)
                    isStatusError = successCount == 0
                    statusMessage = tr(
                        language,
                        "Letzte 30 Tage synchronisiert ($successCount Notizen).",
                        "ბოლო 30 დღე სინქრონიზებულია ($successCount).",
                        "已同步过去 30 天（共 $successCount 篇笔记）。",
                        "Last 30 days synced ($successCount notes).",
                        "30 derniers jours synchronisés ($successCount notes)."
                    )
                }
            }
        )
    }

    if (showDatePickerDialog) {
        val initialMillis = selectedTargetDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePickerDialog = false },
            shape = FrequencyShapes.DialogShape,
            tonalElevation = 0.dp,
            colors = DatePickerDefaults.colors(containerColor = palette.cardBg),
            confirmButton = {
                FrequencyPrimaryButton(
                    text = "OK",
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedTargetDate = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
                        }
                        showDatePickerDialog = false
                    },
                    accentColor = accentColor,
                    minHeight = 40.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                )
            },
            dismissButton = {
                FrequencyTextButton(
                    text = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                    onClick = { showDatePickerDialog = false },
                    accentColor = accentColor,
                    color = palette.mutedMeta
                )
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showHabitSelectDialog) {
        val unarchivedHabits = remember(allHabits) { allHabits.filter { !it.isArchived } }
        ObsidianHabitSelectionDialog(
            allHabits = unarchivedHabits,
            initiallySelectedIds = syncedHabitIds,
            language = language,
            accentColor = accentColor,
            onDismiss = { showHabitSelectDialog = false },
            onSave = { updatedIds ->
                syncedHabitIds = updatedIds
                ObsidianDailyNotesManager.setSyncedHabitIds(context, updatedIds)
                showHabitSelectDialog = false
            }
        )
    }
}
