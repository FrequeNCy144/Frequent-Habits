package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.LocalDarkMode
import com.example.data.BackupManager
import com.example.tr
import com.example.ui.*
import com.example.ui.components.AudioSoundscapeManager
import com.example.ui.components.ModernBackButton
import com.example.ui.dialogs.CsvImportPreviewDialog
import com.example.ui.screens.settings.*
import com.example.ui.theme.*
import java.io.File

@Composable
fun SettingsScreen(
    viewModel: HabitsViewModel,
    language: String,
    initialSubpage: String? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    val backupFolderUri by viewModel.backupFolderUri.collectAsStateWithLifecycle()
    val vibrationEnabled by viewModel.vibrationEnabled.collectAsStateWithLifecycle()
    val accentColorName by viewModel.accentColorName.collectAsStateWithLifecycle()
    val accentColor = remember(accentColorName) { HabitIconMapping.getColor(accentColorName) }
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val isCurrentDark = LocalDarkMode.current
    val widgetOpacity by viewModel.widgetOpacity.collectAsStateWithLifecycle()
    val infoCardsEnabled by viewModel.infoCardsEnabled.collectAsStateWithLifecycle()
    val coloredFolderCardsEnabled by viewModel.coloredFolderCardsEnabled.collectAsStateWithLifecycle()
    val reviewNotificationsEnabled by viewModel.reviewNotificationsEnabled.collectAsStateWithLifecycle()
    val insightNotificationsEnabled by viewModel.insightNotificationsEnabled.collectAsStateWithLifecycle()
    val monthlyReviewEnabled by viewModel.monthlyReviewEnabled.collectAsStateWithLifecycle()
    val yearlyReviewEnabled by viewModel.yearlyReviewEnabled.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val profileImageUri by viewModel.profileImageUri.collectAsStateWithLifecycle()
    val dayStartHour by viewModel.dayStartHour.collectAsStateWithLifecycle()
    val isWebDavConfigured by viewModel.isWebDavConfigured.collectAsStateWithLifecycle()

    var selectedSubpage by rememberSaveable { mutableStateOf<String?>(initialSubpage) }
    fun navigateSettingsBack() {
        selectedSubpage = when {
            selectedSubpage?.startsWith("data_") == true -> "data"
            else -> null
        }
    }
    BackHandler(enabled = selectedSubpage != null) {
        navigateSettingsBack()
    }

    var showWipeConfirm by remember { mutableStateOf(false) }
    var showArchivedList by remember { mutableStateOf(false) }
    var importedAudios by remember { mutableStateOf<List<File>>(emptyList()) }

    val profileImagePickerLauncherSettings = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                val file = File(context.filesDir, "profile_avatar.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    file.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                viewModel.updateProfileImageUri(Uri.fromFile(file).toString())
                Toast.makeText(
                    context,
                    tr(language, "Profilbild aktualisiert", "პროფილის სურათი განახლდა", "头像已更新", "Profile picture updated"),
                    Toast.LENGTH_SHORT
                ).show()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        hasNotificationPermission = isGranted
        viewModel.setReviewNotificationsEnabled(isGranted)
    }

    val refreshAudios = remember(context) {
        {
            importedAudios = AudioSoundscapeManager.listImportedAudios(context)
        }
    }

    LaunchedEffect(Unit) {
        refreshAudios()
    }

    val audioPickerLauncherSettings = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val imported = AudioSoundscapeManager.importAudioFromUri(context, uri)
            if (imported != null) {
                refreshAudios()
                Toast.makeText(
                    context,
                    tr(language, "Audio erfolgreich importiert: ${imported.nameWithoutExtension}", "აუდიო წარმატებით იმპორტირებულია: ${imported.nameWithoutExtension}", "已成功导入音频: ${imported.nameWithoutExtension}", "Audio imported successfully: ${imported.nameWithoutExtension}"),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    context,
                    tr(language, "Import fehlgeschlagen. Bitte wähle eine gültige Audiodatei.", "იმპორტი ვერ მოხერხდა", "导入失败，请选择有效的音频文件。", "Import failed. Please choose a valid audio file."),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    if (showArchivedList) {
        ArchivedHabitsSubpage(
            language = language,
            viewModel = viewModel,
            onDismiss = { showArchivedList = false }
        )
    } else {
        val folderLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocumentTree()
        ) { uri ->
            if (uri != null) {
                try {
                    val takeFlags: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    context.contentResolver.takePersistableUriPermission(uri, takeFlags)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                viewModel.saveBackupFolderUri(uri.toString())
            }
        }

        val fileLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                viewModel.triggerManualRestoreFromUri(uri)
            }
        }

        val createBackupLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/zip")
        ) { uri ->
            if (uri != null) {
                viewModel.exportBackupToUri(uri)
            }
        }

        val csvPreview by viewModel.csvPreviewState.collectAsStateWithLifecycle()
        val isAnalyzingCsv by viewModel.isAnalyzingCsv.collectAsStateWithLifecycle()
        val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()

        val csvPickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                viewModel.analyzeCsvImport(uri)
            }
        }

        if (csvPreview != null || isAnalyzingCsv) {
            CsvImportPreviewDialog(
                preview = csvPreview,
                isAnalyzing = isAnalyzingCsv,
                language = language,
                onUpdateHabit = { idx, updated -> viewModel.updateCsvPreviewHabit(idx, updated) },
                onConfirm = { replace -> viewModel.confirmCsvImport(replace) },
                onDismiss = { viewModel.dismissCsvPreview() }
            )
        }

        AnimatedContent(
            targetState = selectedSubpage,
            transitionSpec = {
                val isForward = (initialState == null && targetState != null) ||
                    (initialState == "data" && targetState?.startsWith("data_") == true)
                val isBackward = (targetState == null && initialState != null) ||
                    (targetState == "data" && initialState?.startsWith("data_") == true)
                if (isForward) {
                    (slideInHorizontally { width -> width } + fadeIn(animationSpec = tween(300)))
                        .togetherWith(slideOutHorizontally { width -> -width } + fadeOut(animationSpec = tween(300)))
                } else if (isBackward) {
                    (slideInHorizontally { width -> -width } + fadeIn(animationSpec = tween(300)))
                        .togetherWith(slideOutHorizontally { width -> width } + fadeOut(animationSpec = tween(300)))
                } else {
                    fadeIn(animationSpec = tween(300)).togetherWith(fadeOut(animationSpec = tween(300)))
                }
            },
            label = "settings_page_transition",
            modifier = Modifier.fillMaxSize()
        ) { currentSubpage ->
            Column(modifier = Modifier.fillMaxSize().background(AppBg)) {
                // Top Header
                Surface(
                    color = AppBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, top = 28.dp, end = 16.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ModernBackButton(
                            onClick = {
                                if (currentSubpage != null) {
                                    navigateSettingsBack()
                                } else {
                                    onBack()
                                }
                            },
                            testTag = "settings_back_button"
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        val headerTitle = when (currentSubpage) {
                            "profile" -> tr(language, "Profil & Konto", "Profile & Account")
                            "appearance" -> tr(language, "Erscheinungsbild & Sprache", "Appearance & Language")
                            "behavior" -> tr(language, "Tracking & Tageslogik", "ტრეკინგი და დღის ლოგიკა", "追踪与每日逻辑", "Tracking & Day Logic", "Suivi et logique du jour")
                            "notifications" -> tr(language, "Push-Benachrichtigungen", "Push Notifications")
                            "audio" -> tr(language, "Töne & Entspannung", "Audio & Soundscapes")
                            "data" -> tr(language, "Daten, Sync & Archiv", "Data, Sync & Archive")
                            "data_webdav" -> tr(language, "WebDAV Cloud-Sync", "WebDAV სინქრონიზაცია", "WebDAV 云端同步", "WebDAV Cloud Sync", "Synchronisation WebDAV")
                            "data_obsidian" -> "Obsidian Daily Notes"
                            "data_backup" -> tr(language, "Backup & Wiederherstellung", "სარეზერვო ასლი და აღდგენა", "备份与恢复", "Backup & Restore", "Sauvegarde & restauration")
                            "about" -> tr(language, "Support & Über die App", "Support & About")
                            else -> tr(language, "Einstellungen", "Settings")
                        }
                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp)
                ) {
                    if (currentSubpage == null) {
                        settingsMainMenu(
                            language = language,
                            userName = userName,
                            dayStartHour = dayStartHour,
                            importedAudiosCount = importedAudios.size,
                            accentColor = accentColor,
                            context = context,
                            uriHandler = uriHandler,
                            onSelectSubpage = { selectedSubpage = it }
                        )
                    } else when (currentSubpage) {
                        "profile" -> {
                            profileSettingsSection(
                                language = language,
                                userName = userName,
                                profileImageUri = profileImageUri,
                                viewModel = viewModel,
                                photoPickerLauncher = profileImagePickerLauncherSettings,
                                onNameChange = { newName -> viewModel.updateUserName(newName) }
                            )
                        }
                        "appearance" -> {
                            appearanceSettingsSection(
                                language = language,
                                themeMode = themeMode,
                                isDark = isCurrentDark,
                                coloredFolderCardsEnabled = coloredFolderCardsEnabled,
                                widgetOpacity = widgetOpacity,
                                accentColorName = accentColorName,
                                viewModel = viewModel
                            )
                        }
                        "behavior" -> {
                            behaviorSettingsSection(
                                language = language,
                                isVibrationEnabled = vibrationEnabled,
                                isInfoCardsEnabled = infoCardsEnabled,
                                viewModel = viewModel
                            )
                        }
                        "audio" -> {
                            audioSettingsSection(
                                language = language,
                                importedAudios = importedAudios,
                                onImportAudioClick = {
                                    try {
                                        audioPickerLauncherSettings.launch(AudioSoundscapeManager.AUDIO_MIME_TYPES)
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                },
                                onDeleteAudio = { file ->
                                    file.delete()
                                    refreshAudios()
                                },
                                onAudiosChanged = {
                                    refreshAudios()
                                }
                            )
                        }
                        "notifications" -> {
                            notificationsSettingsSection(
                                language = language,
                                reviewNotificationsEnabled = reviewNotificationsEnabled,
                                insightNotificationsEnabled = insightNotificationsEnabled,
                                monthlyReviewEnabled = monthlyReviewEnabled,
                                yearlyReviewEnabled = yearlyReviewEnabled,
                                viewModel = viewModel,
                                permissionLauncher = permissionLauncher,
                                hasNotificationPermission = hasNotificationPermission
                            )
                        }
                        "data" -> {
                            dataBackupSettingsSection(
                                language = language,
                                autoBackupFolderUri = backupFolderUri,
                                isWebDavConfigured = isWebDavConfigured,
                                syncStatus = syncStatus,
                                onClearSyncStatus = { viewModel.clearSyncStatus() },
                                onShowArchivedList = { showArchivedList = true },
                                onPickCsvFile = {
                                    try {
                                        csvPickerLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*"))
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                },
                                onOpenWebDav = { selectedSubpage = "data_webdav" },
                                onOpenObsidian = { selectedSubpage = "data_obsidian" },
                                onOpenBackup = { selectedSubpage = "data_backup" },
                                onShowWipeDialog = { showWipeConfirm = true }
                            )
                        }
                        "data_webdav" -> {
                            webDavSettingsSubpage(
                                lang = language,
                                onSaved = { viewModel.refreshWebDavConfigured() }
                            )
                        }
                        "data_obsidian" -> {
                            obsidianSettingsSubpage(
                                viewModel = viewModel,
                                language = language
                            )
                        }
                        "data_backup" -> {
                            localBackupSettingsSubpage(
                                language = language,
                                autoBackupFolderUri = backupFolderUri,
                                lastBackupTime = BackupManager.getLastBackupTime(context),
                                onPickFolder = {
                                    try {
                                        folderLauncher.launch(null)
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                },
                                onManualBackup = { viewModel.triggerManualBackup() },
                                onPickRestoreFile = {
                                    try {
                                        fileLauncher.launch(arrayOf(
                                            "application/zip",
                                            "application/x-zip-compressed",
                                            "application/octet-stream",
                                            "application/json",
                                            "text/plain",
                                            "*/*"
                                        ))
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                },
                                onExportBackupFile = {
                                    try {
                                        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm", java.util.Locale.US)
                                        createBackupLauncher.launch("backup_frequent_habits_${sdf.format(java.util.Date())}.zip")
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                },
                                onShareBackup = {
                                    viewModel.shareBackupFile(context)
                                },
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }

        if (showWipeConfirm) {
            AlertDialog(
                onDismissRequest = { showWipeConfirm = false },
                title = { Text(text = tr(language, "ALLE DATEN LÖSCHEN?", "წაშალოთ ყველა მონაცემი?", "确定清空所有数据？", "WIPE ALL DATA?")) },
                text = { Text(text = tr(language, "Möchtest du wirklich alle angelegten Gewohnheiten und Log-Einträge restlos entfernen? Das kann nicht rückgängig gemacht werden!", "Are you sure you want to clear all habits and historic progress permanently? This action cannot be undone!")) },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.wipeAllData()
                            showWipeConfirm = false
                            Toast.makeText(
                                context,
                                tr(language, "Alle Daten gelöscht", "ყველა მონაცემი წაშლილია", "所有数据已清空", "All data wiped"),
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                    ) {
                        Text(tr(language, "Ja, Löschen", "Yes, Wipe"))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showWipeConfirm = false }) {
                        Text(tr(language, "Abbrechen", "Cancel"))
                    }
                }
            )
        }
    }
}
