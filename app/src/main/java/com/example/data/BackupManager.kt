package com.example.data

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.*

object BackupManager {

    suspend fun exportDatabaseToJson(context: Context): String = withContext(Dispatchers.IO) {
        val db = AppDatabase.getDatabase(context)
        val habits = db.habitDao().getAllHabitsRaw()
        val logs = db.habitDao().getAllLogsRaw()
        val notes = db.habitDao().getAllDailyNotesRaw()
        val timeCapsuleNotes = db.habitDao().getAllTimeCapsuleNotesRaw()
        val milestoneRewards = db.habitDao().getAllMilestoneRewardsRaw()

        val rootJson = JSONObject()
        rootJson.put("version", 4)

        val habitMap = habits.associateBy { it.id }

        val habitsArray = JSONArray()
        for (habit in habits) {
            val hJson = JSONObject().apply {
                put("id", habit.id)
                put("name", habit.name)
                put("category", habit.category)
                put("icon", habit.icon)
                put("color", habit.color)
                put("isNegative", habit.isNegative)
                put("type", habit.type)
                put("unit", habit.unit)
                put("targetValue", habit.targetValue.toDouble())
                put("frequency", habit.frequency)
                put("specificDays", habit.specificDays)
                put("startDate", habit.startDate)
                put("createdAt", habit.createdAt)
                put("sortOrder", habit.sortOrder)
                put("reminderEnabled", habit.reminderEnabled)
                put("reminderHour", habit.reminderHour)
                put("reminderMinute", habit.reminderMinute)
                put("customReminders", habit.customReminders)
                put("isArchived", habit.isArchived)
                put("description", habit.description)
                put("clickIncrement", habit.clickIncrement.toDouble())
                if (habit.longPressIncrement != null) {
                    put("longPressIncrement", habit.longPressIncrement.toDouble())
                }
                if (habit.minimalViableValue != null) {
                    put("minimalViableValue", habit.minimalViableValue.toDouble())
                }
                put("minimalViableText", habit.minimalViableText)
                put("why", habit.why)
                if (habit.stackedOnHabitId != null) {
                    put("stackedOnHabitId", habit.stackedOnHabitId)
                }
                if (habit.folderId != null) {
                    put("folderId", habit.folderId)
                }
                put("isFinishable", habit.isFinishable)
                if (habit.totalTargetValue != null) {
                    put("totalTargetValue", habit.totalTargetValue.toDouble())
                }
                put("difficulty", habit.difficulty)
                put("challengeMode", habit.challengeMode)
                put("challengeSuccessRate", habit.challengeSuccessRate)
                put("isCompletedGoal", habit.isCompletedGoal)
                if (habit.completedAt != null) {
                    put("completedAt", habit.completedAt)
                }
                put("completionNote", habit.completionNote)
                put("syncUuid", habit.syncUuid)
                put("isAggregateSum", habit.isAggregateSum)
                put("scheduleExceptions", habit.scheduleExceptions)
                put("updatedAt", habit.updatedAt)
            }
            habitsArray.put(hJson)
        }
        rootJson.put("habits", habitsArray)

        val logsArray = JSONArray()
        for (log in logs) {
            val parentHabit = habitMap[log.habitId]
            val lJson = JSONObject().apply {
                put("id", log.id)
                put("habitId", log.habitId)
                put("habitSyncUuid", parentHabit?.syncUuid ?: "")
                put("habitName", parentHabit?.name ?: "")
                put("date", log.date)
                put("value", log.value.toDouble())
                put("timestamp", log.timestamp)
                put("isPaused", log.isPaused)
                put("isMinimalViable", log.isMinimalViable)
            }
            logsArray.put(lJson)
        }
        rootJson.put("logs", logsArray)

        val notesArray = JSONArray()
        for (note in notes) {
            val nJson = JSONObject().apply {
                put("date", note.date)
                put("content", note.content)
                put("updatedAt", note.updatedAt)
            }
            notesArray.put(nJson)
        }
        rootJson.put("dailyNotes", notesArray)

        val timeCapsuleArray = JSONArray()
        for (tcNote in timeCapsuleNotes) {
            val tcJson = JSONObject().apply {
                put("id", tcNote.id)
                put("type", tcNote.type)
                put("targetPeriod", tcNote.targetPeriod)
                put("content", tcNote.content)
                put("createdAt", tcNote.createdAt)
                put("updatedAt", tcNote.updatedAt)
            }
            timeCapsuleArray.put(tcJson)
        }
        rootJson.put("timeCapsuleNotes", timeCapsuleArray)

        val milestoneArray = JSONArray()
        for (mReward in milestoneRewards) {
            val parentHabit = habitMap[mReward.habitId]
            val mJson = JSONObject().apply {
                put("id", mReward.id)
                put("habitId", mReward.habitId)
                put("habitSyncUuid", parentHabit?.syncUuid ?: "")
                put("rewardText", mReward.rewardText)
                put("description", mReward.description)
                put("isRedeemed", mReward.isRedeemed)
                put("unlockedAt", mReward.unlockedAt)
                put("conditionType", mReward.conditionType)
                put("conditionValue", mReward.conditionValue)
                put("trophyId", mReward.trophyId)
                put("syncUuid", mReward.syncUuid)
                put("updatedAt", mReward.updatedAt)
            }
            milestoneArray.put(mJson)
        }
        rootJson.put("milestoneRewards", milestoneArray)

        // Settings and Preferences Export (read live state from habit_app_prefs with fallback to habits_settings)
        val settingsJson = JSONObject().apply {
            val prefs = context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
            val appPrefs = context.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
            fun pStr(k: String, d: String): String =
                (if (appPrefs.contains(k)) appPrefs.getString(k, d) else prefs.getString(k, d)) ?: d
            fun pBool(k: String, d: Boolean): Boolean =
                if (appPrefs.contains(k)) appPrefs.getBoolean(k, d) else prefs.getBoolean(k, d)
            fun pInt(k: String, d: Int): Int =
                if (appPrefs.contains(k)) appPrefs.getInt(k, d) else prefs.getInt(k, d)
            fun pFloat(k: String, d: Float): Float =
                if (appPrefs.contains(k)) appPrefs.getFloat(k, d) else prefs.getFloat(k, d)
            fun pSet(k: String): Set<String> =
                (if (appPrefs.contains(k)) appPrefs.getStringSet(k, null) else prefs.getStringSet(k, null)) ?: emptySet()

            put("user_name", pStr("user_name", ""))
            put("profile_image_uri", pStr("profile_image_uri", ""))

            val avatarFile = java.io.File(context.filesDir, "profile_avatar.jpg")
            if (avatarFile.exists() && avatarFile.length() > 0) {
                try {
                    val bytes = avatarFile.readBytes()
                    val base64Str = android.util.Base64.encodeToString(bytes, android.util.Base64.DEFAULT)
                    put("profile_image_base64", base64Str)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            val darkEnabled = pBool("dark_mode_enabled", true)
            put("language", pStr("language", "en"))
            put("accent_color_name", pStr("accent_color_name", "PURPLE"))
            put("dark_mode_enabled", darkEnabled)
            put("theme_mode", pStr("theme_mode", if (darkEnabled) "DARK" else "LIGHT"))
            put("e_ink_mode_enabled", EInkPreferences.isEInkModeEnabled(context))
            put("widget_scale", WidgetPreferences.getWidgetScale(context).toDouble())
            put("widget_opacity", pFloat("widget_opacity", 1.0f).toDouble())
            put("vibration_enabled", pBool("vibration_enabled", true))
            put("info_cards_enabled", pBool("info_cards_enabled", true))
            put("colored_folder_cards_enabled", pBool("colored_folder_cards_enabled", true))
            put("notifications_enabled", pBool("notifications_enabled", true))
            put("insight_notifications_enabled", pBool("insight_notifications_enabled", true))
            put("smart_insights_in_app_enabled", pBool("smart_insights_in_app_enabled", true))
            put("monthly_review_enabled", pBool("monthly_review_enabled", true))
            put("yearly_review_enabled", pBool("yearly_review_enabled", true))
            put("reminder_enabled", pBool("reminder_enabled", false))
            put("reminder_hour", pInt("reminder_hour", 18))
            put("reminder_minute", pInt("reminder_minute", 0))
            put("is_saskia_unlocked", pBool("is_saskia_unlocked", false))
            put("smart_insight_dismissed_date", pStr("smart_insight_dismissed_date", ""))
            put("has_onboarded", pBool("has_onboarded", false))
            put("game_mode", pStr("game_mode", "FREE"))
            put("unlocked_story_slots", pInt("unlocked_story_slots", 1))
            put("backup_folder_uri", pStr("backup_folder_uri", ""))
            put("current_perfect_streak", pInt("current_perfect_streak", 0))
            put("day_start_hour", prefs.getInt("day_start_hour", 0).coerceIn(0, 16))

            val dismissedSet = pSet("dismissed_reviews")
            val dismissedArr = JSONArray()
            dismissedSet.forEach { dismissedArr.put(it) }
            put("dismissed_reviews", dismissedArr)

            val achievementSet = pSet("known_unlocked_achievement_ids")
            val achievementArr = JSONArray()
            achievementSet.forEach { achievementArr.put(it) }
            put("known_unlocked_achievement_ids", achievementArr)

            val goalDismissedArr = JSONArray()
            pSet("dismissed_goal_dialog_ids").forEach { goalDismissedArr.put(it) }
            put("dismissed_goal_dialog_ids", goalDismissedArr)

            val colorPrefs = context.getSharedPreferences("habit_prefs", Context.MODE_PRIVATE)
            put("user_saved_color_slots", colorPrefs.getString("user_saved_color_slots", ""))

            val audioPrefs = context.getSharedPreferences("audio_soundscape_prefs", Context.MODE_PRIVATE)
            put("last_selected_audio_filename", audioPrefs.getString("last_selected_audio_filename", ""))
            put("recent_audio_filenames", audioPrefs.getString("recent_audio_filenames", ""))

            val obsidianPrefs = context.getSharedPreferences("obsidian_sync_prefs", Context.MODE_PRIVATE)
            put("obsidian_date_format", obsidianPrefs.getString("date_format", "yyyy-MM-dd"))
            put("obsidian_date_locale", obsidianPrefs.getString("date_locale", "app"))
            put("obsidian_file_prefix", obsidianPrefs.getString("file_prefix", ""))
            put("obsidian_evening_sync_enabled", obsidianPrefs.getBoolean("evening_sync_enabled", true))
            put("obsidian_evening_sync_hour", obsidianPrefs.getInt("evening_sync_hour", 22))
            put("obsidian_evening_sync_minute", obsidianPrefs.getInt("evening_sync_minute", 30))
            put("obsidian_folder_uri", obsidianPrefs.getString("folder_uri", ""))

            // Non-secret WebDAV schedule & behavior preferences (no credentials)
            put("webdav_scheduled_sync_enabled", com.example.data.sync.WebDavSyncPreferences.isScheduledSyncEnabled(context))
            val scheduledTimesStr = com.example.data.sync.WebDavSyncPreferences.getScheduledSyncTimes(context)
                .joinToString(",") { String.format(Locale.US, "%02d:%02d", it.first, it.second) }
            put("webdav_scheduled_sync_times", scheduledTimesStr)
            put("webdav_auto_sync_on_change", com.example.data.sync.WebDavSyncPreferences.isAutoSyncOnChange(context))
            put("webdav_sync_on_app_start", com.example.data.sync.WebDavSyncPreferences.isSyncOnAppStart(context))
            put("webdav_periodic_interval_minutes", com.example.data.sync.WebDavSyncPreferences.getPeriodicIntervalMinutes(context))
            put("webdav_wifi_only", com.example.data.sync.WebDavSyncPreferences.isWifiOnly(context))
            put("webdav_sync_audio_files", com.example.data.sync.WebDavSyncPreferences.isSyncAudioFiles(context))
            put("backup_include_audio_files", BackupArchiveHelper.isIncludeAudiosInBackup(context))

            val foldersStr = prefs.getString("saved_habit_folders", "[]")
            try {
                put("saved_habit_folders", JSONArray(foldersStr))
            } catch (e: Exception) {
                put("saved_habit_folders", JSONArray())
            }
            put("settings_updated_at", prefs.getLong("settings_updated_at", System.currentTimeMillis()))
        }
        rootJson.put("settings", settingsJson)
        val loadedFolders = com.example.data.FolderStorageHelper.loadFolders(context)
        val rootFoldersArray = JSONArray()
        for (folder in loadedFolders) {
            rootFoldersArray.put(JSONObject().apply {
                put("id", folder.id)
                put("name", folder.name)
                put("icon", folder.icon)
                put("color", folder.color)
                put("isCollapsed", folder.isCollapsed)
                put("sortOrder", folder.sortOrder)
                put("syncUuid", folder.syncUuid)
                put("updatedAt", folder.updatedAt)
            })
        }
        rootJson.put("folders", rootFoldersArray)
        rootJson.put("tombstones", com.example.data.sync.SyncTombstoneManager.exportTombstonesToJson(context))

        rootJson.toString(2)
    }

    suspend fun restoreDatabaseFromJson(
        context: Context,
        jsonString: String,
        preserveDevicePreferences: Boolean = false
    ): Boolean = restoreDatabaseFromJsonDetailed(context, jsonString, preserveDevicePreferences).first

    suspend fun restoreDatabaseFromJsonDetailed(
        context: Context,
        jsonString: String,
        preserveDevicePreferences: Boolean = false
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
        val appPrefs = context.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
        val lang = appPrefs.getString("language", null) ?: prefs.getString("language", "en") ?: "en"

        val parsedResult = BackupRestoreValidator.parseAndValidateBackupJson(jsonString)
        val parsed = parsedResult.getOrElse { err ->
            val msg = err.message ?: "CORRUPTED_DATA"
            val code = msg.substringBefore(":")
            val detail = msg.substringAfter(":", "")
            return@withContext Pair(false, BackupRestoreValidator.localizedError(lang, code, detail))
        }

        try {
            val db = AppDatabase.getDatabase(context)
            db.habitDao().replaceAllBackupDataTransaction(
                habits = parsed.habits,
                logs = parsed.logs,
                dailyNotes = parsed.dailyNotes,
                timeCapsuleNotes = parsed.timeCapsuleNotes,
                milestoneRewards = parsed.milestoneRewards
            )

            if (parsed.tombstonesArray != null) {
                val tombstones = com.example.data.sync.SyncTombstoneManager.parseTombstonesFromJson(parsed.tombstonesArray)
                com.example.data.sync.SyncTombstoneManager.mergeRemoteTombstones(context, tombstones)
            }

            val settingsJson = parsed.settingsJson
            if (settingsJson != null) {
                val editor = prefs.edit()
                val appEditor = appPrefs.edit()
                fun putStrBoth(k: String, v: String) {
                    editor.putString(k, v); appEditor.putString(k, v)
                }
                fun putBoolBoth(k: String, v: Boolean) {
                    editor.putBoolean(k, v); appEditor.putBoolean(k, v)
                }
                fun putIntBoth(k: String, v: Int) {
                    editor.putInt(k, v); appEditor.putInt(k, v)
                }
                fun putFloatBoth(k: String, v: Float) {
                    editor.putFloat(k, v); appEditor.putFloat(k, v)
                }
                fun putSetBoth(k: String, v: Set<String>) {
                    editor.putStringSet(k, v); appEditor.putStringSet(k, v)
                }

                if (settingsJson.has("user_name")) putStrBoth("user_name", settingsJson.optString("user_name", ""))
                if (settingsJson.has("profile_image_uri")) putStrBoth("profile_image_uri", settingsJson.optString("profile_image_uri", ""))

                if (settingsJson.has("profile_image_base64")) {
                    val base64Str = settingsJson.optString("profile_image_base64", "")
                    if (base64Str.isNotEmpty()) {
                        try {
                            val bytes = android.util.Base64.decode(base64Str, android.util.Base64.DEFAULT)
                            val avatarFile = java.io.File(context.filesDir, "profile_avatar.jpg")
                            avatarFile.writeBytes(bytes)
                            putStrBoth("profile_image_uri", android.net.Uri.fromFile(avatarFile).toString())
                        } catch (e: Throwable) {
                            e.printStackTrace()
                        }
                    }
                }

                if (settingsJson.has("language")) putStrBoth("language", settingsJson.optString("language", "en"))
                if (!preserveDevicePreferences) {
                    if (settingsJson.has("accent_color_name")) {
                        val ac = settingsJson.optString("accent_color_name", "PURPLE")
                        putStrBoth("accent_color_name", ac)
                        context.getSharedPreferences("habit_prefs", Context.MODE_PRIVATE).edit().putString("accent_color_name", ac).apply()
                    }
                    if (settingsJson.has("dark_mode_enabled")) putBoolBoth("dark_mode_enabled", settingsJson.optBoolean("dark_mode_enabled", true))
                    if (settingsJson.has("theme_mode")) {
                        val tm = settingsJson.optString("theme_mode", "SYSTEM")
                        putStrBoth("theme_mode", tm)
                        context.getSharedPreferences("habit_prefs", Context.MODE_PRIVATE).edit().putString("theme_mode", tm).apply()
                    }
                    if (settingsJson.has("widget_opacity")) putFloatBoth("widget_opacity", settingsJson.optDouble("widget_opacity", 1.0).toFloat())
                    if (settingsJson.has("e_ink_mode_enabled")) {
                        EInkPreferences.setEInkModeEnabled(context, settingsJson.optBoolean("e_ink_mode_enabled", false))
                    }
                    if (settingsJson.has("widget_scale")) {
                        val ws = settingsJson.optDouble("widget_scale", WidgetPreferences.SCALE_STANDARD.toDouble()).toFloat()
                        WidgetPreferences.setWidgetScale(context, ws)
                        appEditor.putFloat("widget_scale", ws.coerceIn(1.0f, 1.5f))
                    }
                }
                if (settingsJson.has("vibration_enabled")) putBoolBoth("vibration_enabled", settingsJson.optBoolean("vibration_enabled", true))
                if (settingsJson.has("info_cards_enabled")) putBoolBoth("info_cards_enabled", settingsJson.optBoolean("info_cards_enabled", true))
                if (settingsJson.has("colored_folder_cards_enabled")) putBoolBoth("colored_folder_cards_enabled", settingsJson.optBoolean("colored_folder_cards_enabled", true))
                if (settingsJson.has("notifications_enabled")) putBoolBoth("notifications_enabled", settingsJson.optBoolean("notifications_enabled", true))
                if (settingsJson.has("insight_notifications_enabled")) putBoolBoth("insight_notifications_enabled", settingsJson.optBoolean("insight_notifications_enabled", true))
                if (settingsJson.has("smart_insights_in_app_enabled")) putBoolBoth("smart_insights_in_app_enabled", settingsJson.optBoolean("smart_insights_in_app_enabled", true))
                if (settingsJson.has("monthly_review_enabled")) putBoolBoth("monthly_review_enabled", settingsJson.optBoolean("monthly_review_enabled", true))
                if (settingsJson.has("yearly_review_enabled")) putBoolBoth("yearly_review_enabled", settingsJson.optBoolean("yearly_review_enabled", true))
                if (settingsJson.has("reminder_enabled")) putBoolBoth("reminder_enabled", settingsJson.optBoolean("reminder_enabled", false))
                if (settingsJson.has("reminder_hour")) putIntBoth("reminder_hour", settingsJson.optInt("reminder_hour", 18))
                if (settingsJson.has("reminder_minute")) putIntBoth("reminder_minute", settingsJson.optInt("reminder_minute", 0))
                if (settingsJson.has("is_saskia_unlocked")) putBoolBoth("is_saskia_unlocked", settingsJson.optBoolean("is_saskia_unlocked", false))
                if (settingsJson.has("smart_insight_dismissed_date")) putStrBoth("smart_insight_dismissed_date", settingsJson.optString("smart_insight_dismissed_date", ""))
                if (settingsJson.has("has_onboarded")) putBoolBoth("has_onboarded", settingsJson.optBoolean("has_onboarded", false))
                if (settingsJson.has("game_mode")) putStrBoth("game_mode", settingsJson.optString("game_mode", "FREE"))
                if (settingsJson.has("unlocked_story_slots")) putIntBoth("unlocked_story_slots", settingsJson.optInt("unlocked_story_slots", 1).coerceAtLeast(1))
                if (settingsJson.has("backup_folder_uri")) putStrBoth("backup_folder_uri", settingsJson.optString("backup_folder_uri", ""))
                if (settingsJson.has("current_perfect_streak")) putIntBoth("current_perfect_streak", settingsJson.optInt("current_perfect_streak", 0))
                if (settingsJson.has("day_start_hour")) putIntBoth("day_start_hour", settingsJson.optInt("day_start_hour", 0).coerceIn(0, 16))
                if (settingsJson.has("settings_updated_at")) editor.putLong("settings_updated_at", settingsJson.optLong("settings_updated_at", System.currentTimeMillis()))

                val dismissedArr = settingsJson.optJSONArray("dismissed_reviews")
                if (dismissedArr != null) {
                    val set = mutableSetOf<String>()
                    for (i in 0 until dismissedArr.length()) set.add(dismissedArr.getString(i))
                    putSetBoth("dismissed_reviews", set)
                }

                val achievementArr = settingsJson.optJSONArray("known_unlocked_achievement_ids")
                if (achievementArr != null) {
                    val set = mutableSetOf<String>()
                    for (i in 0 until achievementArr.length()) set.add(achievementArr.getString(i))
                    putSetBoth("known_unlocked_achievement_ids", set)
                }

                val goalDismissedArr = settingsJson.optJSONArray("dismissed_goal_dialog_ids")
                if (goalDismissedArr != null) {
                    val set = mutableSetOf<String>()
                    for (i in 0 until goalDismissedArr.length()) set.add(goalDismissedArr.getString(i))
                    putSetBoth("dismissed_goal_dialog_ids", set)
                }

                val folderArray = parsed.foldersArray
                if (folderArray != null) {
                    val folderList = mutableListOf<HabitFolder>()
                    for (f in 0 until folderArray.length()) {
                        val fObj = folderArray.getJSONObject(f)
                        folderList.add(
                            HabitFolder(
                                id = fObj.optInt("id", 0),
                                name = fObj.optString("name", "Ordner"),
                                icon = fObj.optString("icon", "folder"),
                                color = fObj.optString("color", "purple"),
                                isCollapsed = fObj.optBoolean("isCollapsed", false),
                                sortOrder = fObj.optInt("sortOrder", f),
                                syncUuid = fObj.optString("syncUuid", "").ifBlank { UUID.randomUUID().toString() },
                                updatedAt = fObj.optLong("updatedAt", System.currentTimeMillis())
                            )
                        )
                    }
                    com.example.data.FolderStorageHelper.saveFolders(context, folderList)
                }

                editor.commit()
                appEditor.commit()
                com.example.data.FolderStorageHelper.init(context)
                com.example.data.EffectiveDateHelper.reload(context)

                if (settingsJson.has("user_saved_color_slots")) {
                    context.getSharedPreferences("habit_prefs", Context.MODE_PRIVATE)
                        .edit().putString("user_saved_color_slots", settingsJson.optString("user_saved_color_slots", "")).apply()
                }

                if (settingsJson.has("last_selected_audio_filename") || settingsJson.has("recent_audio_filenames")) {
                    context.getSharedPreferences("audio_soundscape_prefs", Context.MODE_PRIVATE).edit()
                        .putString("last_selected_audio_filename", settingsJson.optString("last_selected_audio_filename", ""))
                        .putString("recent_audio_filenames", settingsJson.optString("recent_audio_filenames", ""))
                        .apply()
                }

                if (settingsJson.has("obsidian_date_format")) {
                    val obsidianPrefs = context.getSharedPreferences("obsidian_sync_prefs", Context.MODE_PRIVATE)
                    val obsEditor = obsidianPrefs.edit()
                        .putString("date_format", settingsJson.optString("obsidian_date_format", "yyyy-MM-dd"))
                        .putString("date_locale", settingsJson.optString("obsidian_date_locale", "app"))
                        .putString("file_prefix", settingsJson.optString("obsidian_file_prefix", ""))
                        .putBoolean("evening_sync_enabled", settingsJson.optBoolean("obsidian_evening_sync_enabled", true))
                        .putInt("evening_sync_hour", settingsJson.optInt("obsidian_evening_sync_hour", 22))
                        .putInt("evening_sync_minute", settingsJson.optInt("obsidian_evening_sync_minute", 30))
                    val folderUri = settingsJson.optString("obsidian_folder_uri", "")
                    if (folderUri.isNotBlank()) {
                        obsEditor.putString("folder_uri", folderUri)
                    }
                    obsEditor.apply()
                }

                if (settingsJson.has("webdav_scheduled_sync_enabled")) {
                    com.example.data.sync.WebDavSyncPreferences.setScheduledSyncEnabled(
                        context, settingsJson.optBoolean("webdav_scheduled_sync_enabled", false)
                    )
                }
                if (settingsJson.has("webdav_scheduled_sync_times")) {
                    val parsedTimes = settingsJson.optString("webdav_scheduled_sync_times", "")
                        .split(",")
                        .mapNotNull { token ->
                            val parts = token.trim().split(":")
                            if (parts.size == 2) {
                                val h = parts[0].toIntOrNull()
                                val m = parts[1].toIntOrNull()
                                if (h != null && m != null && h in 0..23 && m in 0..59) h to m else null
                            } else null
                        }
                    com.example.data.sync.WebDavSyncPreferences.setScheduledSyncTimes(context, parsedTimes)
                }
                if (settingsJson.has("webdav_auto_sync_on_change")) {
                    com.example.data.sync.WebDavSyncPreferences.setAutoSyncOnChange(
                        context, settingsJson.optBoolean("webdav_auto_sync_on_change", true)
                    )
                }
                if (settingsJson.has("webdav_sync_on_app_start")) {
                    com.example.data.sync.WebDavSyncPreferences.setSyncOnAppStart(
                        context, settingsJson.optBoolean("webdav_sync_on_app_start", true)
                    )
                }
                if (settingsJson.has("webdav_periodic_interval_minutes")) {
                    com.example.data.sync.WebDavSyncPreferences.setPeriodicIntervalMinutes(
                        context, settingsJson.optInt("webdav_periodic_interval_minutes", 0)
                    )
                }
                if (settingsJson.has("webdav_wifi_only")) {
                    com.example.data.sync.WebDavSyncPreferences.setWifiOnly(
                        context, settingsJson.optBoolean("webdav_wifi_only", false)
                    )
                }
                if (settingsJson.has("webdav_sync_audio_files")) {
                    com.example.data.sync.WebDavSyncPreferences.setSyncAudioFiles(
                        context, settingsJson.optBoolean("webdav_sync_audio_files", false)
                    )
                }
                if (settingsJson.has("backup_include_audio_files")) {
                    BackupArchiveHelper.setIncludeAudiosInBackup(
                        context, settingsJson.optBoolean("backup_include_audio_files", false)
                    )
                }
            }

            try {
                com.example.data.sync.WebDavScheduledSyncScheduler.scheduleAll(context)
                com.example.NotificationHelper.scheduleReviewNotifications(context)
                if (prefs.getBoolean("insight_notifications_enabled", true)) {
                    com.example.NotificationHelper.scheduleSmartInsightNotifications(context)
                } else {
                    com.example.NotificationHelper.cancelSmartInsightNotifications(context)
                }
                if (prefs.getBoolean("reminder_enabled", false)) {
                    com.example.NotificationHelper.scheduleReminder(
                        context,
                        prefs.getInt("reminder_hour", 18),
                        prefs.getInt("reminder_minute", 0)
                    )
                } else {
                    com.example.NotificationHelper.cancelReminder(context)
                }
                parsed.habits.forEach { habit ->
                    com.example.NotificationHelper.scheduleAllHabitReminders(context, habit)
                }
            } catch (_: Exception) {}

            Pair(true, "OK")
        } catch (oom: OutOfMemoryError) {
            System.gc()
            Pair(false, BackupRestoreValidator.localizedError(lang, "OUT_OF_MEMORY"))
        } catch (e: Throwable) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            e.printStackTrace()
            Pair(false, BackupRestoreValidator.localizedError(lang, "CORRUPTED_DATA", e.localizedMessage ?: ""))
        }
    }

    suspend fun restoreDatabaseFromInputStream(context: Context, inputStream: java.io.InputStream): Boolean =
        BackupArchiveHelper.restoreDatabaseFromInputStream(context, inputStream)

    suspend fun restoreDatabaseFromInputStreamDetailed(context: Context, inputStream: java.io.InputStream): Pair<Boolean, String> =
        BackupArchiveHelper.restoreDatabaseFromInputStreamDetailed(context, inputStream)

    suspend fun exportBackupToOutputStream(context: Context, outputStream: java.io.OutputStream): Boolean =
        BackupArchiveHelper.exportBackupToOutputStream(context, outputStream)

    suspend fun createBackupZipFile(context: Context): java.io.File =
        BackupArchiveHelper.createBackupZipFile(context)

    suspend fun exportBackupToUri(context: Context, targetUri: Uri): Boolean =
        BackupArchiveHelper.exportBackupToUri(context, targetUri)

    suspend fun performBackup(context: Context, treeUriStr: String): Boolean =
        BackupArchiveHelper.performBackup(context, treeUriStr)

    fun getLastBackupTime(context: Context): String {
        val prefs = context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
        return prefs.getString("last_backup_time", "") ?: ""
    }
}

