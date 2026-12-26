package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DailyBackupWorker
import com.example.HabitWidgetProvider
import com.example.data.BackupManager
import com.example.data.CsvImporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream

fun HabitsViewModel.saveBackupFolderUri(uri: String) {
    _backupFolderUri.value = uri
    sharedPrefs.edit().putString("backup_folder_uri", uri).apply()
    getApplication<android.app.Application>()
        .getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
        .edit().putString("backup_folder_uri", uri).apply()
    DailyBackupWorker.scheduleDailyBackup(getApplication())
    val lang = language.value
    _syncStatus.value = when (lang) {
        "de" -> "Sicherungsordner gespeichert! Täglicher Export ist aktiv."
        "ka" -> "სარეზერვო საქაღალდე შენახულია! ყოველდღიური ექსპორტი აქტიურია."
        "zh" -> "备份文件夹已保存！每日自动导出已启用。"
        "fr" -> "Dossier de sauvegarde enregistré ! L'export quotidien est actif."
        "ru" -> "Папка резервных копий сохранена! Ежедневный экспорт активен."
        else -> "Backup folder saved! Daily export is active."
    }
}

fun HabitsViewModel.triggerManualBackup() {
    viewModelScope.launch {
        val lang = language.value
        _syncStatus.value = when (lang) {
            "de" -> "Sicherung wird erstellt..."
            "ka" -> "სარეზერვო ასლი იქმნება..."
            "zh" -> "正在创建备份..."
            "fr" -> "Création de la sauvegarde en cours..."
            "ru" -> "Создание резервной копии..."
            else -> "Creating backup..."
        }
        val uriStr = _backupFolderUri.value
        if (uriStr.isEmpty()) {
            _syncStatus.value = when (lang) {
                "de" -> "Fehler: Kein Ordner ausgewählt!"
                "ka" -> "შეცდომა: საქაღალდე არ არის არჩეული!"
                "zh" -> "错误：未选择文件夹！"
                "fr" -> "Erreur : Aucun dossier sélectionné !"
                "ru" -> "Ошибка: папка не выбрана!"
                else -> "Error: No folder selected!"
            }
            return@launch
        }
        val success = BackupManager.performBackup(getApplication(), uriStr)
        _syncStatus.value = if (success) {
            when (lang) {
                "de" -> "Sicherung erfolgreich erstellt! 🎉"
                "ka" -> "სარეზერვო ასლი წარმატებით შეიქმნა! 🎉"
                "zh" -> "备份创建成功！🎉"
                "fr" -> "Sauvegarde créée avec succès ! 🎉"
                "ru" -> "Резервная копия успешно создана! 🎉"
                else -> "Backup created successfully! 🎉"
            }
        } else {
            when (lang) {
                "de" -> "Fehler beim Erstellen der Sicherung!"
                "ka" -> "შეცდომა სარეზერვო ასლის შექმნისას!"
                "zh" -> "创建备份时出错！"
                "fr" -> "Erreur lors de la création de la sauvegarde !"
                "ru" -> "Ошибка при создании резервной копии!"
                else -> "Error creating backup!"
            }
        }
    }
}

fun HabitsViewModel.triggerManualRestoreFromUri(uri: Uri) {
    viewModelScope.launch {
        val lang = language.value
        _syncStatus.value = when (lang) {
            "de" -> "Daten werden wiederhergestellt..."
            "ka" -> "მონაცემები აღდგება..."
            "zh" -> "正在恢复数据..."
            "fr" -> "Restauration des données en cours..."
            "ru" -> "Восстановление данных..."
            else -> "Restoring data..."
        }
        val context = getApplication<android.app.Application>()
        val (success, errorMsg) = withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BackupManager.restoreDatabaseFromInputStreamDetailed(context, stream)
                } ?: Pair(false, com.example.data.BackupRestoreValidator.localizedError(lang, "NOT_A_BACKUP"))
            } catch (oom: OutOfMemoryError) {
                System.gc()
                Pair(false, com.example.data.BackupRestoreValidator.localizedError(lang, "OUT_OF_MEMORY"))
            } catch (e: Throwable) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                e.printStackTrace()
                Pair(false, e.localizedMessage ?: com.example.data.BackupRestoreValidator.localizedError(lang, "CORRUPTED_DATA"))
            }
        }

        if (success) {
            reloadSettingsFromPrefs()
            _syncStatus.value = when (lang) {
                "de" -> "Sicherung erfolgreich wiederhergestellt! 🎉"
                "ka" -> "სარეზერვო ასლი წარმატებით აღდგა! 🎉"
                "zh" -> "备份已成功恢复！🎉"
                "fr" -> "Sauvegarde restaurée avec succès ! 🎉"
                "ru" -> "Резервная копия успешно восстановлена! 🎉"
                else -> "Backup successfully restored! 🎉"
            }
        } else {
            _syncStatus.value = if (errorMsg.isNotBlank()) {
                errorMsg
            } else {
                when (lang) {
                    "de" -> "Fehler bei der Wiederherstellung!"
                    "ka" -> "შეცდომა აღდგენისას!"
                    "zh" -> "恢复失败！"
                    "fr" -> "Échec de la restauration !"
                    "ru" -> "Ошибка восстановления!"
                    else -> "Restore failed!"
                }
            }
        }
        try { HabitWidgetProvider.triggerUpdate(context, fullUpdate = true) } catch (_: Throwable) {}
    }
}

fun HabitsViewModel.exportBackupToUri(uri: Uri) {
    viewModelScope.launch {
        val lang = language.value
        _syncStatus.value = when (lang) {
            "de" -> "Backup-Datei wird exportiert..."
            "ka" -> "სარეზერვო ფაილი ექსპორტირდება..."
            "zh" -> "正在导出备份文件..."
            "fr" -> "Exportation du fichier de sauvegarde..."
            "ru" -> "Экспорт файла резервной копии..."
            else -> "Exporting backup file..."
        }
        val context = getApplication<android.app.Application>()
        val success = BackupManager.exportBackupToUri(context, uri)
        _syncStatus.value = if (success) {
            when (lang) {
                "de" -> "Backup-Datei erfolgreich gespeichert! 🎉"
                "ka" -> "სარეზერვო ფაილი წარმატებით შეინახა! 🎉"
                "zh" -> "备份文件保存成功！🎉"
                "fr" -> "Fichier de sauvegarde enregistré avec succès ! 🎉"
                "ru" -> "Файл резервной копии сохранён! 🎉"
                else -> "Backup file saved successfully! 🎉"
            }
        } else {
            when (lang) {
                "de" -> "Fehler beim Exportieren der Sicherung!"
                "ka" -> "შეცდომა ექსპორტისას!"
                "zh" -> "导出备份时出错！"
                "fr" -> "Erreur lors de l'exportation !"
                "ru" -> "Ошибка при экспорте резервной копии!"
                else -> "Error exporting backup!"
            }
        }
    }
}

fun HabitsViewModel.shareBackupFile(context: Context) {
    viewModelScope.launch {
        val lang = language.value
        _syncStatus.value = when (lang) {
            "de" -> "Sicherung wird für das Teilen vorbereitet..."
            "ka" -> "სარეზერვო ასლი მზადდება გასაზიარებლად..."
            "zh" -> "正在准备分享备份..."
            "fr" -> "Préparation de la sauvegarde pour le partage..."
            "ru" -> "Подготовка резервной копии к отправке..."
            else -> "Preparing backup to share..."
        }
        try {
            val file = BackupManager.createBackupZipFile(context)
            val uri = FileProvider.getUriForFile(context, "com.example.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/zip"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooserTitle = when (lang) {
                "de" -> "Backup teilen / versenden"
                "ka" -> "სარეზერვო ასლის გაზიარება"
                "zh" -> "分享/发送备份"
                "fr" -> "Partager / envoyer la sauvegarde"
                "ru" -> "Поделиться / отправить резервную копию"
                else -> "Share / send backup"
            }
            context.startActivity(Intent.createChooser(shareIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
            _syncStatus.value = when (lang) {
                "de" -> "Backup bereit zum Teilen! 🚀"
                "ka" -> "სარეზერვო ასლი მზადაა! 🚀"
                "zh" -> "备份已准备好分享！🚀"
                "fr" -> "Sauvegarde prête à être partagée ! 🚀"
                "ru" -> "Резервная копия готова к отправке! 🚀"
                else -> "Backup ready to share! 🚀"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            _syncStatus.value = when (lang) {
                "de" -> "Fehler beim Teilen: ${e.localizedMessage}"
                "fr" -> "Erreur lors du partage : ${e.localizedMessage}"
                "ru" -> "Ошибка при отправке: ${e.localizedMessage}"
                else -> "Error sharing backup: ${e.localizedMessage}"
            }
        }
    }
}

fun HabitsViewModel.triggerManualRestoreFromStream(inputStream: InputStream) {
    viewModelScope.launch {
        val lang = language.value
        _syncStatus.value = when (lang) {
            "de" -> "Daten werden wiederhergestellt..."
            "ka" -> "მონაცემები აღდგება..."
            "zh" -> "正在恢复数据..."
            "fr" -> "Restauration des données en cours..."
            "ru" -> "Восстановление данных..."
            else -> "Restoring data..."
        }
        val success = BackupManager.restoreDatabaseFromInputStream(getApplication(), inputStream)
        if (success) {
            reloadSettingsFromPrefs()
        }
        _syncStatus.value = if (success) {
            when (lang) {
                "de" -> "Sicherung erfolgreich wiederhergestellt! 🎉"
                "ka" -> "სარეზერვო ასლი წარმატებით აღდგა! 🎉"
                "zh" -> "备份已成功恢复！🎉"
                "fr" -> "Sauvegarde restaurée avec succès ! 🎉"
                "ru" -> "Резервная копия успешно восстановлена! 🎉"
                else -> "Backup successfully restored! 🎉"
            }
        } else {
            when (lang) {
                "de" -> "Fehler bei der Wiederherstellung! Ungültige Datei."
                "ka" -> "შეცდომა აღდგენისას! არასწორი ფაილი."
                "zh" -> "恢复失败！无效的文件。"
                "fr" -> "Échec de la restauration ! Fichier invalide."
                "ru" -> "Ошибка восстановления! Некорректный файл."
                else -> "Restore failed! Invalid file."
            }
        }
        HabitWidgetProvider.triggerUpdate(getApplication(), fullUpdate = true)
    }
}

fun HabitsViewModel.triggerManualRestore(jsonString: String) {
    viewModelScope.launch {
        val lang = language.value
        _syncStatus.value = when (lang) {
            "de" -> "Daten werden wiederhergestellt..."
            "ka" -> "მონაცემები აღდგება..."
            "zh" -> "正在恢复数据..."
            "fr" -> "Restauration des données en cours..."
            "ru" -> "Восстановление данных..."
            else -> "Restoring data..."
        }
        val success = BackupManager.restoreDatabaseFromJson(getApplication(), jsonString)
        if (success) {
            reloadSettingsFromPrefs()
        }
        _syncStatus.value = if (success) {
            when (lang) {
                "de" -> "Sicherung erfolgreich wiederhergestellt! 🎉"
                "ka" -> "სარეზერვო ასლი წარმატებით აღდგა! 🎉"
                "zh" -> "备份已成功恢复！🎉"
                "fr" -> "Sauvegarde restaurée avec succès ! 🎉"
                "ru" -> "Резервная копия успешно восстановлена! 🎉"
                else -> "Backup successfully restored! 🎉"
            }
        } else {
            when (lang) {
                "de" -> "Fehler bei der Wiederherstellung! Ungültige Datei."
                "ka" -> "შეცდომა აღდგენისას! არასწორი ფაილი."
                "zh" -> "恢复失败！无效的文件。"
                "fr" -> "Erreur lors de la restauration ! Fichier non valide."
                "ru" -> "Ошибка восстановления! Некорректный файл."
                else -> "Error during restore! Invalid file."
            }
        }
    }
}

fun HabitsViewModel.reloadSettingsFromPrefs() {
    val uName = sharedPrefs.safeGetString("user_name", "")
    _userName.value = if (uName == "Inlitx") "" else uName

    val pUri = sharedPrefs.safeGetString("profile_image_uri", "")
    _profileImageUri.value = when {
        avatarFile.exists() && avatarFile.length() > 0 -> Uri.fromFile(avatarFile).toString()
        pUri.startsWith("file://") -> {
            val f = File(pUri.removePrefix("file://"))
            if (f.exists() && f.length() > 0) pUri else ""
        }
        else -> pUri
    }
    _smartInsightDismissedDate.value = sharedPrefs.safeGetString("smart_insight_dismissed_date", "")
    _language.value = sharedPrefs.safeGetString("language", "en")
    _accentColorName.value = sharedPrefs.safeGetString("accent_color_name", "PURPLE")
    _themeMode.value = sharedPrefs.safeGetString("theme_mode", "DARK")
    _darkModeEnabled.value = sharedPrefs.safeGetBoolean("dark_mode_enabled", true)
    _eInkModeEnabled.value = try { com.example.data.EInkPreferences.isEInkModeEnabled(getApplication()) } catch (_: Throwable) { false }
    _widgetOpacity.value = sharedPrefs.safeGetFloat("widget_opacity", 0.9f)
    _gameMode.value = sharedPrefs.safeGetString("game_mode", "FREE")
    _unlockedStorySlots.value = sharedPrefs.safeGetInt("unlocked_story_slots", 1).coerceAtLeast(1)
    _storyModeCompleted.value = sharedPrefs.safeGetBoolean("story_mode_completed", false)
    _storyModeExited.value = sharedPrefs.safeGetBoolean(com.example.data.StoryModeEngine.PREF_STORY_EXITED, false) || _storyModeCompleted.value
    _storyCycleStartDate.value = sharedPrefs.safeGetString(com.example.data.StoryModeEngine.PREF_CYCLE_START_DATE, "")
    _suppressTooManyHabitsWarning.value = sharedPrefs.safeGetBoolean("suppress_too_many_habits_warning", false)
    _christmasDecorEnabled.value = sharedPrefs.safeGetBoolean("christmas_decor_enabled", true)
    _newYearsEveDecorEnabled.value = sharedPrefs.safeGetBoolean("new_years_eve_decor_enabled", true)
    _dismissedGoalIds.value = sharedPrefs.safeGetStringSet("dismissed_goal_dialog_ids", emptySet())
        .mapNotNull { it.toIntOrNull() }.toSet()
    _vibrationEnabled.value = sharedPrefs.safeGetBoolean("vibration_enabled", true)
    _infoCardsEnabled.value = sharedPrefs.safeGetBoolean("info_cards_enabled", true)
    _coloredFolderCardsEnabled.value = sharedPrefs.safeGetBoolean("colored_folder_cards_enabled", true)
    _moveCompletedToBottom.value = sharedPrefs.safeGetBoolean("move_completed_to_bottom", false)
    _reviewNotificationsEnabled.value = sharedPrefs.safeGetBoolean("notifications_enabled", true)
    _dismissedReviews.value = sharedPrefs.safeGetStringSet("dismissed_reviews", emptySet())
    _insightNotificationsEnabled.value = sharedPrefs.safeGetBoolean("insight_notifications_enabled", true)
    _smartInsightsInAppEnabled.value = sharedPrefs.safeGetBoolean("smart_insights_in_app_enabled", true)
    _catchUpInsightsEnabled.value = sharedPrefs.safeGetBoolean("catch_up_insights_enabled", true)
    _monthlyReviewEnabled.value = sharedPrefs.safeGetBoolean("monthly_review_enabled", true)
    _yearlyReviewEnabled.value = sharedPrefs.safeGetBoolean("yearly_review_enabled", true)
    val hadOnboardedBefore = sharedPrefs.safeGetBoolean("has_onboarded", false)
    _hasOnboarded.value = hadOnboardedBefore &&
        sharedPrefs.safeGetInt(HabitsViewModel.PREF_ONBOARDING_VERSION, 0) >= HabitsViewModel.CURRENT_ONBOARDING_VERSION
    _hasCompletedInitialOnboarding.value =
        sharedPrefs.safeGetBoolean("has_completed_initial_onboarding", false) || hadOnboardedBefore
    _backupFolderUri.value = sharedPrefs.safeGetString("backup_folder_uri", "")
    _notificationsEnabled.value = sharedPrefs.safeGetBoolean("reminder_enabled", false)
    _notificationsHour.value = sharedPrefs.safeGetInt("reminder_hour", 18)
    _notificationsMinute.value = sharedPrefs.safeGetInt("reminder_minute", 0)
    _isSaskiaUnlocked.value = sharedPrefs.safeGetBoolean("is_saskia_unlocked", false)
    _allFolders.value = try { com.example.data.FolderStorageHelper.loadFolders(getApplication()) } catch (_: Throwable) { emptyList() }
    com.example.ui.theme.updateThemeColors(
        if (_eInkModeEnabled.value) false else _darkModeEnabled.value,
        isEInk = _eInkModeEnabled.value
    )
    com.example.ui.theme.updateAccentColors(_accentColorName.value)
    refreshWebDavConfigured()
    try { com.example.data.sync.WebDavScheduledSyncScheduler.scheduleAll(getApplication()) } catch (_: Throwable) {}
    try { com.example.data.PendingWindowPreferences.reload(getApplication()) } catch (_: Throwable) {}
    try { com.example.data.FrequencyDisciplinePreferences.reload(getApplication()) } catch (_: Throwable) {}
    try { refreshEffectiveToday() } catch (_: Throwable) {}
    try { startDayRolloverWatcher() } catch (_: Throwable) {}
    try { com.example.widget.WidgetAlarmHelper.scheduleNextMidnightAlarm(getApplication()) } catch (_: Throwable) {}
    try { HabitWidgetProvider.triggerUpdate(getApplication(), fullUpdate = true) } catch (_: Throwable) {}
}

fun HabitsViewModel.clearSyncStatus() {
    _syncStatus.value = null
}

fun HabitsViewModel.analyzeCsvImport(uri: Uri) {
    viewModelScope.launch {
        _isAnalyzingCsv.value = true
        val preview = CsvImporter.analyzeFile(getApplication(), uri)
        _csvPreviewState.value = preview
        _isAnalyzingCsv.value = false
    }
}

fun HabitsViewModel.updateCsvPreviewHabit(index: Int, updatedHabit: com.example.data.ImportedHabitData) {
    val current = _csvPreviewState.value ?: return
    if (index !in current.habits.indices) return
    val updatedList = current.habits.toMutableList()
    updatedList[index] = updatedHabit
    _csvPreviewState.value = current.copy(habits = updatedList)
}

fun HabitsViewModel.confirmCsvImport(replaceExisting: Boolean) {
    val preview = _csvPreviewState.value ?: return
    viewModelScope.launch {
        _isAnalyzingCsv.value = true
        val success = CsvImporter.importDataToDatabase(getApplication(), preview, replaceExisting)
        _isAnalyzingCsv.value = false
        _csvPreviewState.value = null
        val lang = language.value
        _syncStatus.value = if (success) {
            HabitWidgetProvider.triggerUpdate(getApplication(), fullUpdate = true)
            val count = preview.habits.size
            when (lang) {
                "de" -> "Import erfolgreich! $count Gewohnheiten importiert. 🎉"
                "ka" -> "იმპორტი წარმატებულია! $count ჩვევა იმპორტირებულია. 🎉"
                "zh" -> "导入成功！已导入 $count 个习惯。🎉"
                "fr" -> "Import réussi ! $count habitudes importées. 🎉"
                "ru" -> "Импорт завершён! ${com.example.ruPlural(count, "Импортирована $count привычка", "Импортировано $count привычки", "Импортировано $count привычек")}. 🎉"
                else -> "Import successful! $count habits imported. 🎉"
            }
        } else {
            when (lang) {
                "de" -> "Fehler beim Import!"
                "ka" -> "შეცდომა იმპორტისას!"
                "zh" -> "导入失败！"
                "fr" -> "Erreur lors de l'importation !"
                "ru" -> "Ошибка при импорте!"
                else -> "Error during import!"
            }
        }
    }
}

fun HabitsViewModel.dismissCsvPreview() {
    _csvPreviewState.value = null
}

fun HabitsViewModel.wipeAllData() {
    viewModelScope.launch {
        repository.clearAllData()
        _allFolders.value = emptyList()
        com.example.data.FolderStorageHelper.saveFolders(getApplication(), emptyList())
        HabitWidgetProvider.triggerUpdate(getApplication(), fullUpdate = true)
    }
}

fun HabitsViewModel.triggerManualSync(onComplete: ((Boolean, String) -> Unit)? = null) {
    viewModelScope.launch {
        refreshWebDavConfigured()
        val result = com.example.data.sync.WebDavSyncManager.sync(getApplication(), force = true)
        val success = result is com.example.data.sync.SyncResult.Success
        if (success) {
            reloadSettingsFromPrefs()
        }
        val lang = language.value
        val msg = when (result) {
            is com.example.data.sync.SyncResult.Success -> when (lang) {
                "de" -> "Synchronisation erfolgreich"
                "ka" -> "სინქრონიზაცია წარმატებულია"
                "zh" -> "同步成功"
                "fr" -> "Synchronisation réussie"
                "ru" -> "Синхронизация завершена"
                else -> "Sync successful"
            }
            is com.example.data.sync.SyncResult.NotConfigured -> when (lang) {
                "de" -> "WebDAV nicht eingerichtet"
                "ka" -> "WebDAV არ არის გამართული"
                "zh" -> "未配置 WebDAV"
                "fr" -> "WebDAV non configuré"
                "ru" -> "WebDAV не настроен"
                else -> "WebDAV not configured"
            }
            is com.example.data.sync.SyncResult.Offline -> when (lang) {
                "de" -> "Offline (Keine Verbindung)"
                "ka" -> "ოფლაინ (კავშირი არ არის)"
                "zh" -> "离线（无网络连接）"
                "fr" -> "Hors ligne (aucune connexion)"
                "ru" -> "Офлайн (нет соединения)"
                else -> "Offline (No connection)"
            }
            is com.example.data.sync.SyncResult.AuthError -> when (lang) {
                "de" -> "Anmeldung fehlgeschlagen"
                "ka" -> "ავტორიზაცია ვერ შედგა"
                "zh" -> "认证失败"
                "fr" -> "Échec d'authentification"
                "ru" -> "Ошибка авторизации"
                else -> "Authentication failed"
            }
            is com.example.data.sync.SyncResult.ServerError -> when (lang) {
                "de" -> "Serverfehler (${result.code})"
                "ka" -> "სერვერის შეცდომა (${result.code})"
                "zh" -> "服务器错误 (${result.code})"
                "fr" -> "Erreur serveur (${result.code})"
                "ru" -> "Ошибка сервера (${result.code})"
                else -> "Server error (${result.code})"
            }
            is com.example.data.sync.SyncResult.NetworkError -> when (lang) {
                "de" -> "Netzwerkfehler"
                "ka" -> "ქსელის შეცდომა"
                "zh" -> "网络错误"
                "fr" -> "Erreur réseau"
                "ru" -> "Сетевая ошибка"
                else -> "Network error"
            }
        }
        if (!success) {
            val log = when (result) {
                is com.example.data.sync.SyncResult.AuthError -> result.errorLog
                is com.example.data.sync.SyncResult.ServerError -> result.errorLog
                is com.example.data.sync.SyncResult.NetworkError -> result.errorLog
                is com.example.data.sync.SyncResult.Offline -> result.errorLog
                is com.example.data.sync.SyncResult.NotConfigured -> result.errorLog
                else -> ""
            }
            if (log.isNotBlank()) {
                _syncErrorLog.value = log
            }
        }
        onComplete?.invoke(success, msg)
    }
}

fun HabitsViewModel.initObsidianSync() {
    val app = getApplication<android.app.Application>()
    try {
        if (!com.example.data.obsidian.ObsidianDailyNotesManager.getFolderUri(app).isNullOrBlank()) {
            if (com.example.data.obsidian.ObsidianDailyNotesManager.isEveningSyncEnabled(app)) {
                com.example.data.obsidian.ObsidianDailyNotesManager.scheduleEveningSync(app)
            }
            viewModelScope.launch(Dispatchers.IO) {
                com.example.data.obsidian.ObsidianDailyNotesManager.checkAndCatchUpYesterday(app, language.value)
            }
        }
    } catch (_: Throwable) {}
}
