package com.example.data.sync

import android.content.Context
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object SyncMergeEngine {

    suspend fun mergeRemoteJsonWithLocalDb(
        context: Context,
        remoteJsonString: String
    ): MergeResult = withContext(Dispatchers.IO) {
        val db = AppDatabase.getDatabase(context)
        val habitDao = db.habitDao()

        var habitsAffected = 0
        var logsAffected = 0

        try {
            val cleanJson = remoteJsonString.trim().removePrefix("\uFEFF")
            val rootJson = if (cleanJson.startsWith("{")) JSONObject(cleanJson) else JSONObject()
            val remoteHabitsArray = if (cleanJson.startsWith("[")) {
                JSONArray(cleanJson)
            } else {
                rootJson.optJSONArray("habits") ?: JSONArray()
            }
            val remoteLogsArray = rootJson.optJSONArray("logs") ?: JSONArray()
            val remoteNotesArray = rootJson.optJSONArray("dailyNotes") ?: JSONArray()
            val remoteTimeCapsulesArray = rootJson.optJSONArray("timeCapsuleNotes") ?: JSONArray()
            val remoteMilestonesArray = rootJson.optJSONArray("milestoneRewards") ?: JSONArray()
            val remoteSettingsJson = rootJson.optJSONObject("settings")
            val remoteTombstonesArray = rootJson.optJSONArray("tombstones")

            // 0. Merge remote and local tombstones
            if (remoteTombstonesArray != null) {
                val parsedTombstones = SyncTombstoneManager.parseTombstonesFromJson(remoteTombstonesArray)
                SyncTombstoneManager.mergeRemoteTombstones(context, parsedTombstones)
            }

            // 0b. Deduplicate any duplicate local habits first
            deduplicateLocalHabits(context, habitDao)

            // 1. Process local habits against tombstones & build lookup maps
            val localHabitsInitial = habitDao.getAllHabitsRaw()
            for (localHabit in localHabitsInitial) {
                if (localHabit.syncUuid.isNotBlank() && SyncTombstoneManager.isTombstoned(context, "HABIT", localHabit.syncUuid, localHabit.updatedAt)) {
                    habitDao.deleteHabit(localHabit)
                    habitsAffected++
                }
            }

            // 1b. Merge Folders BEFORE Habits (LWW by updatedAt & syncUuid) so habit.folderId can be remapped
            val remoteFoldersArray = remoteSettingsJson?.optJSONArray("saved_habit_folders")
                ?: rootJson.optJSONArray("folders")
            val remoteFolderIdToLocalFolderId = mutableMapOf<Int, Int>()
            val localFolders = FolderStorageHelper.loadFolders(context).toMutableList()
            val folderSizeBeforeTombstone = localFolders.size
            localFolders.removeAll { folder ->
                folder.syncUuid.isNotBlank() && SyncTombstoneManager.isTombstoned(context, "FOLDER", folder.syncUuid, folder.updatedAt)
            }
            var foldersChanged = localFolders.size != folderSizeBeforeTombstone

            if (remoteFoldersArray != null) {
                val localFolderByUuid = localFolders.filter { it.syncUuid.isNotBlank() }.associateBy { it.syncUuid }.toMutableMap()
                val localFolderById = localFolders.associateBy { it.id }.toMutableMap()

                for (i in 0 until remoteFoldersArray.length()) {
                    val fObj = remoteFoldersArray.getJSONObject(i)
                    val fId = fObj.optInt("id", 0)
                    val fName = fObj.optString("name", "Ordner")
                    val fIcon = fObj.optString("icon", "folder")
                    val fColor = fObj.optString("color", "purple")
                    val fCollapsed = fObj.optBoolean("isCollapsed", false)
                    val fSort = fObj.optInt("sortOrder", i)
                    val fUuid = fObj.optString("syncUuid", "")
                    val fUpdatedAt = fObj.optLong("updatedAt", System.currentTimeMillis())

                    if (fUuid.isNotBlank() && SyncTombstoneManager.isTombstoned(context, "FOLDER", fUuid, fUpdatedAt)) {
                        continue
                    }

                    val byUuid = if (fUuid.isNotBlank()) localFolderByUuid[fUuid] else null
                    val byId = localFolderById[fId]?.takeIf { local ->
                        fUuid.isBlank() || local.syncUuid.isBlank() || local.syncUuid == fUuid
                    }
                    val existing = byUuid ?: byId

                    if (existing == null) {
                        val newFolderId = (_allFoldersMaxId(localFolders)) + 1
                        val newFolder = HabitFolder(
                            id = newFolderId,
                            name = fName,
                            icon = fIcon,
                            color = fColor,
                            isCollapsed = fCollapsed,
                            sortOrder = fSort,
                            syncUuid = if (fUuid.isNotBlank()) fUuid else UUID.randomUUID().toString(),
                            updatedAt = fUpdatedAt
                        )
                        localFolders.add(newFolder)
                        localFolderByUuid[newFolder.syncUuid] = newFolder
                        localFolderById[newFolder.id] = newFolder
                        if (fId > 0) remoteFolderIdToLocalFolderId[fId] = newFolderId
                        foldersChanged = true
                    } else {
                        if (fId > 0) remoteFolderIdToLocalFolderId[fId] = existing.id
                        if (fUpdatedAt > existing.updatedAt) {
                            val updated = existing.copy(
                                name = fName,
                                icon = fIcon,
                                color = fColor,
                                isCollapsed = fCollapsed,
                                sortOrder = fSort,
                                syncUuid = if (existing.syncUuid.isNotBlank()) existing.syncUuid else fUuid,
                                updatedAt = fUpdatedAt
                            )
                            val idx = localFolders.indexOfFirst { it.id == existing.id }
                            if (idx != -1) {
                                localFolders[idx] = updated
                            }
                            localFolderByUuid[updated.syncUuid] = updated
                            localFolderById[updated.id] = updated
                            foldersChanged = true
                        }
                    }
                }
            }
            if (foldersChanged) {
                FolderStorageHelper.saveFolders(context, localFolders)
            }
            val validLocalFolderIds = localFolders.map { it.id }.toSet()

            val localHabits = habitDao.getAllHabitsRaw()
            val localHabitsByUuid = localHabits.filter { it.syncUuid.isNotBlank() }.associateBy { it.syncUuid }.toMutableMap()
            val localHabitsByName = localHabits.associateBy { it.name.trim().lowercase() }.toMutableMap()

            // 2. Merge Remote Habits (LWW + SyncUUID matching)
            val remoteHabitIdToLocalHabitId = mutableMapOf<Int, Int>()
            val pendingStackRemaps = mutableListOf<Pair<Int, Int>>() // localHabitId to remoteParentHabitId

            for (i in 0 until remoteHabitsArray.length()) {
                val hJson = remoteHabitsArray.getJSONObject(i)
                val remoteHabit = parseHabitFromJson(hJson)

                // Skip if deleted via tombstone
                if (remoteHabit.syncUuid.isNotBlank() && SyncTombstoneManager.isTombstoned(context, "HABIT", remoteHabit.syncUuid, remoteHabit.updatedAt)) {
                    continue
                }

                val remappedFolderId = remoteHabit.folderId?.let { rFid ->
                    if (remoteFoldersArray != null) {
                        remoteFolderIdToLocalFolderId[rFid]?.takeIf { it in validLocalFolderIds }
                    } else {
                        rFid.takeIf { it in validLocalFolderIds }
                    }
                }

                val existingLocal = (if (remoteHabit.syncUuid.isNotBlank()) localHabitsByUuid[remoteHabit.syncUuid] else null)
                    ?: localHabitsByName[remoteHabit.name.trim().lowercase()]

                if (existingLocal == null) {
                    // Habit does not exist locally -> Insert as new local habit
                    val newHabit = remoteHabit.copy(
                        id = 0, // let Room generate unique local primary key
                        folderId = remappedFolderId,
                        syncUuid = if (remoteHabit.syncUuid.isNotBlank()) remoteHabit.syncUuid else UUID.randomUUID().toString()
                    )
                    val newId = habitDao.insertHabit(newHabit).toInt()
                    val saved = newHabit.copy(id = newId)
                    localHabitsByUuid[saved.syncUuid] = saved
                    localHabitsByName[saved.name.trim().lowercase()] = saved
                    if (remoteHabit.id > 0) remoteHabitIdToLocalHabitId[remoteHabit.id] = newId
                    if (remoteHabit.stackedOnHabitId != null) {
                        pendingStackRemaps.add(newId to remoteHabit.stackedOnHabitId)
                    }
                    habitsAffected++
                } else {
                    if (remoteHabit.id > 0) remoteHabitIdToLocalHabitId[remoteHabit.id] = existingLocal.id
                    // Habit exists on both devices -> Apply Last-Write-Wins (LWW)
                    if (remoteHabit.updatedAt > existingLocal.updatedAt) {
                        val mergedHabit = remoteHabit.copy(
                            id = existingLocal.id,
                            folderId = remappedFolderId,
                            syncUuid = if (remoteHabit.syncUuid.isNotBlank()) remoteHabit.syncUuid else existingLocal.syncUuid
                        )
                        habitDao.updateHabit(mergedHabit)
                        localHabitsByUuid[mergedHabit.syncUuid] = mergedHabit
                        localHabitsByName[mergedHabit.name.trim().lowercase()] = mergedHabit
                        if (remoteHabit.stackedOnHabitId != null) {
                            pendingStackRemaps.add(existingLocal.id to remoteHabit.stackedOnHabitId)
                        }
                        habitsAffected++
                    }
                }
            }

            // Remap stackedOnHabitId to local habit IDs once all remote habits have been resolved
            for ((localId, remoteParentId) in pendingStackRemaps) {
                val mappedParentId = remoteHabitIdToLocalHabitId[remoteParentId]?.takeIf { it != localId }
                val current = habitDao.getHabitByIdSuspend(localId)
                if (current != null && current.stackedOnHabitId != mappedParentId) {
                    habitDao.updateHabit(current.copy(stackedOnHabitId = mappedParentId))
                }
            }

            // Refresh local habits lookup for log mapping
            val currentHabits = habitDao.getAllHabitsRaw()
            val currentHabitByUuid = currentHabits.filter { it.syncUuid.isNotBlank() }.associateBy { it.syncUuid }
            val currentHabitByName = currentHabits.associateBy { it.name.trim().lowercase() }
            val currentHabitById = currentHabits.associateBy { it.id }

            // 3. Merge HabitLogs (LWW by timestamp & UUID habit resolution)
            val localLogsInitial = habitDao.getAllLogsRaw()
            for (localLog in localLogsInitial) {
                val h = currentHabitById[localLog.habitId]
                if (h != null) {
                    if (h.syncUuid.isNotBlank() && SyncTombstoneManager.isTombstoned(context, "LOG", "${h.syncUuid}_${localLog.date}", localLog.timestamp)) {
                        habitDao.deleteLog(localLog)
                        logsAffected++
                    }
                }
            }

            val localLogs = habitDao.getAllLogsRaw()
            val localLogMap = localLogs.associateBy { "${it.habitId}_${it.date}" }.toMutableMap()

            for (i in 0 until remoteLogsArray.length()) {
                val lJson = remoteLogsArray.getJSONObject(i)
                val remoteLogUuid = lJson.optString("habitSyncUuid", "")
                val remoteLogHabitName = lJson.optString("habitName", "")

                val targetHabit = (if (remoteLogUuid.isNotBlank()) currentHabitByUuid[remoteLogUuid] else null)
                    ?: (if (remoteLogHabitName.isNotBlank()) currentHabitByName[remoteLogHabitName.trim().lowercase()] else null)

                if (targetHabit == null) continue // Habit does not exist on local device

                val remoteLog = parseHabitLogFromJson(lJson, targetHabit.id)
                val logKey = "${targetHabit.id}_${remoteLog.date}"

                // Check tombstone for log
                if (targetHabit.syncUuid.isNotBlank() && SyncTombstoneManager.isTombstoned(context, "LOG", "${targetHabit.syncUuid}_${remoteLog.date}", remoteLog.timestamp)) {
                    continue
                }

                val localLog = localLogMap[logKey]

                if (localLog == null) {
                    // New log entry from remote
                    habitDao.insertLog(remoteLog.copy(id = 0))
                    localLogMap[logKey] = remoteLog
                    logsAffected++
                } else {
                    // Both devices have log entry for this day -> LWW by timestamp
                    if (remoteLog.timestamp > localLog.timestamp) {
                        val updated = localLog.copy(
                            value = remoteLog.value,
                            timestamp = remoteLog.timestamp,
                            isPaused = remoteLog.isPaused,
                            isMinimalViable = remoteLog.isMinimalViable
                        )
                        habitDao.insertLog(updated)
                        localLogMap[logKey] = updated
                        logsAffected++
                    }
                }
            }

            // 4. Merge DailyNotes (LWW by updatedAt)
            val localNotes = habitDao.getAllDailyNotesRaw()
            val localNotesMap = localNotes.associateBy { it.date }.toMutableMap()

            for (i in 0 until remoteNotesArray.length()) {
                val nJson = remoteNotesArray.getJSONObject(i)
                val date = nJson.optString("date", "")
                val content = nJson.optString("content", "")
                val updatedAt = nJson.optLong("updatedAt", System.currentTimeMillis())

                if (date.isNotBlank()) {
                    if (SyncTombstoneManager.isTombstoned(context, "DAILY_NOTE", date, updatedAt)) {
                        val local = localNotesMap[date]
                        if (local != null) {
                            habitDao.deleteDailyNote(local)
                            localNotesMap.remove(date)
                        }
                        continue
                    }

                    val local = localNotesMap[date]
                    if (local == null) {
                        val newNote = DailyNote(date = date, content = content, updatedAt = updatedAt)
                        habitDao.insertDailyNote(newNote)
                        localNotesMap[date] = newNote
                    } else if (updatedAt > local.updatedAt) {
                        val updated = local.copy(content = content, updatedAt = updatedAt)
                        habitDao.insertDailyNote(updated)
                        localNotesMap[date] = updated
                    }
                }
            }

            // 5. Merge TimeCapsuleNotes (LWW by updatedAt)
            val localTCNotes = habitDao.getAllTimeCapsuleNotesRaw()
            val localTCMap = localTCNotes.associateBy { "${it.type}_${it.targetPeriod}" }.toMutableMap()

            for (i in 0 until remoteTimeCapsulesArray.length()) {
                val tcJson = remoteTimeCapsulesArray.getJSONObject(i)
                val type = tcJson.optString("type", "")
                val target = tcJson.optString("targetPeriod", "")
                val content = tcJson.optString("content", "")
                val createdAt = tcJson.optLong("createdAt", System.currentTimeMillis())
                val updatedAt = tcJson.optLong("updatedAt", createdAt)
                val key = "${type}_${target}"

                if (type.isNotBlank() && target.isNotBlank()) {
                    if (SyncTombstoneManager.isTombstoned(context, "TIME_CAPSULE", key, updatedAt)) {
                        val local = localTCMap[key]
                        if (local != null) {
                            habitDao.deleteTimeCapsuleNote(local)
                            localTCMap.remove(key)
                        }
                        continue
                    }

                    val local = localTCMap[key]
                    if (local == null) {
                        val newTc = TimeCapsuleNote(
                            id = 0,
                            type = type,
                            targetPeriod = target,
                            content = content,
                            createdAt = createdAt,
                            updatedAt = updatedAt
                        )
                        habitDao.insertTimeCapsuleNote(newTc)
                        localTCMap[key] = newTc
                    } else if (updatedAt > local.updatedAt) {
                        val updated = local.copy(content = content, updatedAt = updatedAt)
                        habitDao.insertTimeCapsuleNote(updated)
                        localTCMap[key] = updated
                    }
                }
            }

            // 6. Merge MilestoneRewards (LWW by updatedAt & UUID)
            val localMilestones = habitDao.getAllMilestoneRewardsRaw()
            val localMilestonesByUuid = localMilestones.filter { it.syncUuid.isNotBlank() }.associateBy { it.syncUuid }.toMutableMap()
            val localMilestonesByKey = localMilestones.associateBy { "${it.habitId}_${it.rewardText}" }.toMutableMap()

            for (i in 0 until remoteMilestonesArray.length()) {
                val mJson = remoteMilestonesArray.getJSONObject(i)
                val remoteHabitUuid = mJson.optString("habitSyncUuid", "")
                val rawHabitId = mJson.optInt("habitId", 0)
                val targetHabit = (if (remoteHabitUuid.isNotBlank()) currentHabitByUuid[remoteHabitUuid] else null)
                    ?: remoteHabitIdToLocalHabitId[rawHabitId]?.let { currentHabitById[it] }
                    ?: (if (remoteHabitUuid.isBlank()) currentHabitById[rawHabitId] else null)

                if (targetHabit == null) continue

                val rewardText = mJson.optString("rewardText", "")
                val syncUuid = mJson.optString("syncUuid", "")
                val updatedAt = mJson.optLong("updatedAt", System.currentTimeMillis())
                val key = "${targetHabit.id}_${rewardText}"

                if (syncUuid.isNotBlank() && SyncTombstoneManager.isTombstoned(context, "MILESTONE", syncUuid, updatedAt)) {
                    val local = localMilestonesByUuid[syncUuid] ?: localMilestonesByKey[key]
                    if (local != null) {
                        habitDao.deleteMilestoneReward(local)
                        localMilestonesByUuid.remove(syncUuid)
                        localMilestonesByKey.remove(key)
                    }
                    continue
                }

                val existing = (if (syncUuid.isNotBlank()) localMilestonesByUuid[syncUuid] else null) ?: localMilestonesByKey[key]

                if (existing == null) {
                    val newM = MilestoneReward(
                        id = 0,
                        habitId = targetHabit.id,
                        rewardText = rewardText,
                        description = mJson.optString("description", ""),
                        isRedeemed = mJson.optBoolean("isRedeemed", false),
                        unlockedAt = mJson.optLong("unlockedAt", 0L),
                        conditionType = mJson.optString("conditionType", ""),
                        conditionValue = mJson.optInt("conditionValue", 0),
                        trophyId = mJson.optString("trophyId", ""),
                        syncUuid = if (syncUuid.isNotBlank()) syncUuid else UUID.randomUUID().toString(),
                        updatedAt = updatedAt
                    )
                    habitDao.insertMilestoneReward(newM)
                    localMilestonesByUuid[newM.syncUuid] = newM
                    localMilestonesByKey[key] = newM
                } else if (updatedAt > existing.updatedAt) {
                    val updated = existing.copy(
                        rewardText = rewardText,
                        description = mJson.optString("description", existing.description),
                        isRedeemed = mJson.optBoolean("isRedeemed", existing.isRedeemed),
                        unlockedAt = mJson.optLong("unlockedAt", existing.unlockedAt),
                        conditionType = mJson.optString("conditionType", existing.conditionType),
                        conditionValue = mJson.optInt("conditionValue", existing.conditionValue),
                        trophyId = mJson.optString("trophyId", existing.trophyId),
                        updatedAt = updatedAt
                    )
                    habitDao.updateMilestoneReward(updated)
                    localMilestonesByUuid[updated.syncUuid] = updated
                    localMilestonesByKey[key] = updated
                }
            }

            // 7. Merge Settings (LWW via settings_updated_at; preserves display-specific modes)
            if (remoteSettingsJson != null) {
                val prefs = context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
                val appPrefs = context.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
                val localSettingsUpdatedAt = maxOf(
                    prefs.getLong("settings_updated_at", 0L),
                    appPrefs.getLong("settings_updated_at", 0L)
                )
                val remoteSettingsUpdatedAt = remoteSettingsJson.optLong("settings_updated_at", 0L)

                if (remoteSettingsUpdatedAt > localSettingsUpdatedAt) {
                    val editor = prefs.edit()
                    val appEditor = appPrefs.edit()
                    fun putStrBoth(k: String, v: String) { editor.putString(k, v); appEditor.putString(k, v) }
                    fun putBoolBoth(k: String, v: Boolean) { editor.putBoolean(k, v); appEditor.putBoolean(k, v) }
                    fun putIntBoth(k: String, v: Int) { editor.putInt(k, v); appEditor.putInt(k, v) }
                    if (remoteSettingsJson.has("user_name")) putStrBoth("user_name", remoteSettingsJson.optString("user_name", ""))
                    if (remoteSettingsJson.has("profile_image_uri")) putStrBoth("profile_image_uri", remoteSettingsJson.optString("profile_image_uri", ""))
                    if (remoteSettingsJson.has("profile_image_base64")) {
                        val base64Str = remoteSettingsJson.optString("profile_image_base64", "")
                        if (base64Str.isNotEmpty()) {
                            try {
                                val bytes = android.util.Base64.decode(base64Str, android.util.Base64.DEFAULT)
                                val avatarFile = java.io.File(context.filesDir, "profile_avatar.jpg")
                                avatarFile.writeBytes(bytes)
                                putStrBoth("profile_image_uri", android.net.Uri.fromFile(avatarFile).toString())
                            } catch (_: Exception) {}
                        }
                    }
                    if (remoteSettingsJson.has("language")) putStrBoth("language", remoteSettingsJson.optString("language", "en"))
                    if (remoteSettingsJson.has("vibration_enabled")) putBoolBoth("vibration_enabled", remoteSettingsJson.optBoolean("vibration_enabled", true))
                    if (remoteSettingsJson.has("info_cards_enabled")) putBoolBoth("info_cards_enabled", remoteSettingsJson.optBoolean("info_cards_enabled", true))
                    if (remoteSettingsJson.has("colored_folder_cards_enabled")) putBoolBoth("colored_folder_cards_enabled", remoteSettingsJson.optBoolean("colored_folder_cards_enabled", true))
                    if (remoteSettingsJson.has("notifications_enabled")) putBoolBoth("notifications_enabled", remoteSettingsJson.optBoolean("notifications_enabled", true))
                    if (remoteSettingsJson.has("smart_insights_in_app_enabled")) putBoolBoth("smart_insights_in_app_enabled", remoteSettingsJson.optBoolean("smart_insights_in_app_enabled", true))
                    if (remoteSettingsJson.has("catch_up_insights_enabled")) putBoolBoth("catch_up_insights_enabled", remoteSettingsJson.optBoolean("catch_up_insights_enabled", true))
                    if (remoteSettingsJson.has("insight_notifications_enabled")) putBoolBoth("insight_notifications_enabled", remoteSettingsJson.optBoolean("insight_notifications_enabled", true))
                    if (remoteSettingsJson.has("monthly_review_enabled")) putBoolBoth("monthly_review_enabled", remoteSettingsJson.optBoolean("monthly_review_enabled", true))
                    if (remoteSettingsJson.has("yearly_review_enabled")) putBoolBoth("yearly_review_enabled", remoteSettingsJson.optBoolean("yearly_review_enabled", true))
                    if (remoteSettingsJson.has("has_shown_first_habit_symbol_legend")) putBoolBoth("has_shown_first_habit_symbol_legend", remoteSettingsJson.optBoolean("has_shown_first_habit_symbol_legend", false))
                    if (remoteSettingsJson.has("has_shown_first_missed_day_guide")) putBoolBoth("has_shown_first_missed_day_guide", remoteSettingsJson.optBoolean("has_shown_first_missed_day_guide", false))
                    if (remoteSettingsJson.has("day_start_hour")) putIntBoth("day_start_hour", remoteSettingsJson.optInt("day_start_hour", 0).coerceIn(0, 16))
                    if (remoteSettingsJson.has(PendingWindowPreferences.KEY_PENDING_WINDOW_DAYS)) {
                        putIntBoth(
                            PendingWindowPreferences.KEY_PENDING_WINDOW_DAYS,
                            remoteSettingsJson.optInt(
                                PendingWindowPreferences.KEY_PENDING_WINDOW_DAYS,
                                PendingWindowPreferences.DEFAULT_WINDOW_DAYS
                            ).coerceIn(PendingWindowPreferences.MIN_WINDOW_DAYS, PendingWindowPreferences.MAX_WINDOW_DAYS)
                        )
                    }
                    if (remoteSettingsJson.has(FrequencyDisciplinePreferences.KEY_FREQUENCY_PRESET)) {
                        putStrBoth(
                            FrequencyDisciplinePreferences.KEY_FREQUENCY_PRESET,
                            remoteSettingsJson.optString(FrequencyDisciplinePreferences.KEY_FREQUENCY_PRESET, FrequencyPreset.FOCUSED.id)
                        )
                    }
                    if (remoteSettingsJson.has(FrequencyDisciplinePreferences.KEY_DEFAULT_CARRY_OVER)) {
                        putBoolBoth(
                            FrequencyDisciplinePreferences.KEY_DEFAULT_CARRY_OVER,
                            remoteSettingsJson.optBoolean(FrequencyDisciplinePreferences.KEY_DEFAULT_CARRY_OVER, false)
                        )
                    }
                    if (remoteSettingsJson.has(FrequencyDisciplinePreferences.KEY_MINIMAL_VIABLE_PROMPT)) {
                        putBoolBoth(
                            FrequencyDisciplinePreferences.KEY_MINIMAL_VIABLE_PROMPT,
                            remoteSettingsJson.optBoolean(FrequencyDisciplinePreferences.KEY_MINIMAL_VIABLE_PROMPT, true)
                        )
                    }
                    if (remoteSettingsJson.has(FrequencyDisciplinePreferences.KEY_DEFAULT_CHALLENGE_RATE)) {
                        putIntBoth(
                            FrequencyDisciplinePreferences.KEY_DEFAULT_CHALLENGE_RATE,
                            remoteSettingsJson.optInt(FrequencyDisciplinePreferences.KEY_DEFAULT_CHALLENGE_RATE, 85).coerceIn(50, 100)
                        )
                    }
                    if (remoteSettingsJson.has(FrequencyDisciplinePreferences.KEY_REQUIRE_WHY_ON_CREATE)) {
                        putBoolBoth(
                            FrequencyDisciplinePreferences.KEY_REQUIRE_WHY_ON_CREATE,
                            remoteSettingsJson.optBoolean(FrequencyDisciplinePreferences.KEY_REQUIRE_WHY_ON_CREATE, false)
                        )
                    }
                    if (remoteSettingsJson.has(FrequencyDisciplinePreferences.KEY_TOO_MANY_HABITS_THRESHOLD)) {
                        putIntBoth(
                            FrequencyDisciplinePreferences.KEY_TOO_MANY_HABITS_THRESHOLD,
                            remoteSettingsJson.optInt(FrequencyDisciplinePreferences.KEY_TOO_MANY_HABITS_THRESHOLD, 5).coerceIn(2, 12)
                        )
                    }
                    if (remoteSettingsJson.has(FrequencyDisciplinePreferences.KEY_DEFAULT_CHALLENGE_MODE)) {
                        putBoolBoth(
                            FrequencyDisciplinePreferences.KEY_DEFAULT_CHALLENGE_MODE,
                            remoteSettingsJson.optBoolean(FrequencyDisciplinePreferences.KEY_DEFAULT_CHALLENGE_MODE, false)
                        )
                    }
                    if (remoteSettingsJson.has(FrequencyDisciplinePreferences.KEY_CUSTOM_PRESET_NAME)) {
                        putStrBoth(
                            FrequencyDisciplinePreferences.KEY_CUSTOM_PRESET_NAME,
                            remoteSettingsJson.optString(FrequencyDisciplinePreferences.KEY_CUSTOM_PRESET_NAME, "").take(24)
                        )
                    }
                    if (remoteSettingsJson.has(FrequencyDisciplinePreferences.KEY_CUSTOM_SNAPSHOT_JSON)) {
                        putStrBoth(
                            FrequencyDisciplinePreferences.KEY_CUSTOM_SNAPSHOT_JSON,
                            remoteSettingsJson.optString(FrequencyDisciplinePreferences.KEY_CUSTOM_SNAPSHOT_JSON, "")
                        )
                    }
                    if (remoteSettingsJson.has(FrequencyDisciplinePreferences.KEY_PAUSE_DAYS_PER_CREDIT)) {
                        putIntBoth(
                            FrequencyDisciplinePreferences.KEY_PAUSE_DAYS_PER_CREDIT,
                            remoteSettingsJson.optInt(FrequencyDisciplinePreferences.KEY_PAUSE_DAYS_PER_CREDIT, 5).coerceIn(1, 30)
                        )
                    }
                    if (remoteSettingsJson.has(FrequencyDisciplinePreferences.KEY_PAUSE_MAX_CREDITS)) {
                        putIntBoth(
                            FrequencyDisciplinePreferences.KEY_PAUSE_MAX_CREDITS,
                            remoteSettingsJson.optInt(FrequencyDisciplinePreferences.KEY_PAUSE_MAX_CREDITS, 3).coerceIn(1, 10)
                        )
                    }
                    if (remoteSettingsJson.has("story_mode_completed")) {
                        putBoolBoth("story_mode_completed", remoteSettingsJson.optBoolean("story_mode_completed", false))
                    }
                    if (remoteSettingsJson.has(StoryModeEngine.PREF_STORY_EXITED)) {
                        putBoolBoth(StoryModeEngine.PREF_STORY_EXITED, remoteSettingsJson.optBoolean(StoryModeEngine.PREF_STORY_EXITED, false))
                    }
                    if (remoteSettingsJson.has(StoryModeEngine.PREF_CYCLE_START_DATE)) {
                        putStrBoth(StoryModeEngine.PREF_CYCLE_START_DATE, remoteSettingsJson.optString(StoryModeEngine.PREF_CYCLE_START_DATE, ""))
                    }
                    if (remoteSettingsJson.has("has_completed_initial_onboarding")) {
                        putBoolBoth("has_completed_initial_onboarding", remoteSettingsJson.optBoolean("has_completed_initial_onboarding", false))
                    }
                    if (remoteSettingsJson.has("onboarding_version_completed")) {
                        putIntBoth(
                            "onboarding_version_completed",
                            remoteSettingsJson.optInt("onboarding_version_completed", 0).coerceAtLeast(0)
                        )
                    }
                    if (remoteSettingsJson.has("suppress_too_many_habits_warning")) {
                        putBoolBoth("suppress_too_many_habits_warning", remoteSettingsJson.optBoolean("suppress_too_many_habits_warning", false))
                    }
                    if (remoteSettingsJson.has("christmas_decor_enabled")) {
                        putBoolBoth("christmas_decor_enabled", remoteSettingsJson.optBoolean("christmas_decor_enabled", true))
                    }
                    if (remoteSettingsJson.has("new_years_eve_decor_enabled")) {
                        putBoolBoth("new_years_eve_decor_enabled", remoteSettingsJson.optBoolean("new_years_eve_decor_enabled", true))
                    }
                    if (remoteSettingsJson.has(FrequencyDisciplinePreferences.KEY_PAUSE_MODE)) {
                        putStrBoth(
                            FrequencyDisciplinePreferences.KEY_PAUSE_MODE,
                            remoteSettingsJson.optString(FrequencyDisciplinePreferences.KEY_PAUSE_MODE, PauseMode.FREE.id)
                        )
                    }
                    if (remoteSettingsJson.has(FrequencyDisciplinePreferences.KEY_BANKED_EARNED_PAUSES)) {
                        putIntBoth(
                            FrequencyDisciplinePreferences.KEY_BANKED_EARNED_PAUSES,
                            remoteSettingsJson.optInt(FrequencyDisciplinePreferences.KEY_BANKED_EARNED_PAUSES, 0)
                                .coerceIn(0, 10)
                        )
                    }
                    if (remoteSettingsJson.has(FrequencyDisciplinePreferences.KEY_LAST_STREAK_CHUNK)) {
                        putIntBoth(
                            FrequencyDisciplinePreferences.KEY_LAST_STREAK_CHUNK,
                            remoteSettingsJson.optInt(FrequencyDisciplinePreferences.KEY_LAST_STREAK_CHUNK, 0).coerceAtLeast(0)
                        )
                    }
                    val spentPauseArr = remoteSettingsJson.optJSONArray(FrequencyDisciplinePreferences.KEY_SPENT_PAUSE_DATES)
                    if (spentPauseArr != null) {
                        val set = mutableSetOf<String>()
                        for (i in 0 until spentPauseArr.length()) set.add(spentPauseArr.getString(i))
                        editor.putStringSet(FrequencyDisciplinePreferences.KEY_SPENT_PAUSE_DATES, set)
                        appEditor.putStringSet(FrequencyDisciplinePreferences.KEY_SPENT_PAUSE_DATES, set)
                    }
                    editor.putLong("settings_updated_at", remoteSettingsUpdatedAt)
                    appEditor.putLong("settings_updated_at", remoteSettingsUpdatedAt)
                    editor.commit()
                    appEditor.commit()
                    EffectiveDateHelper.reload(context)
                    PendingWindowPreferences.reload(context)
                    FrequencyDisciplinePreferences.reload(context)
                }
            }

            // 9. Export complete merged database state
            val mergedJsonString = BackupManager.exportDatabaseToJson(context)
            MergeResult(
                success = true,
                mergedJson = mergedJsonString,
                habitsAffected = habitsAffected,
                logsAffected = logsAffected
            )
        } catch (e: Exception) {
            e.printStackTrace()
            MergeResult(
                success = false,
                mergedJson = null,
                habitsAffected = 0,
                logsAffected = 0,
                error = e.localizedMessage
            )
        }
    }

    private fun _allFoldersMaxId(folders: List<HabitFolder>): Int {
        return folders.maxOfOrNull { it.id } ?: 0
    }

    private fun parseHabitFromJson(hJson: JSONObject): Habit {
        val rawUuid = hJson.optString("syncUuid", "")
        val createdAt = hJson.optLong("createdAt", System.currentTimeMillis())
        return Habit(
            id = hJson.optInt("id", 0),
            name = hJson.getString("name"),
            category = hJson.optString("category", "Allgemein"),
            icon = hJson.optString("icon", "sparkle"),
            color = hJson.optString("color", "purple"),
            isNegative = hJson.optBoolean("isNegative", false),
            type = hJson.optString("type", "BINARY"),
            unit = hJson.optString("unit", ""),
            targetValue = hJson.optDouble("targetValue", 1.0).toFloat(),
            frequency = hJson.optString("frequency", "DAILY"),
            specificDays = hJson.optString("specificDays", ""),
            startDate = hJson.optLong("startDate", System.currentTimeMillis()),
            createdAt = createdAt,
            sortOrder = hJson.optInt("sortOrder", 0),
            reminderEnabled = hJson.optBoolean("reminderEnabled", false),
            reminderHour = hJson.optInt("reminderHour", 18),
            reminderMinute = hJson.optInt("reminderMinute", 0),
            customReminders = hJson.optString("customReminders", ""),
            isArchived = hJson.optBoolean("isArchived", false),
            description = hJson.optString("description", ""),
            clickIncrement = hJson.optDouble("clickIncrement", 1.0).toFloat(),
            longPressIncrement = if (hJson.has("longPressIncrement") && !hJson.isNull("longPressIncrement")) hJson.getDouble("longPressIncrement").toFloat() else null,
            minimalViableValue = if (hJson.has("minimalViableValue") && !hJson.isNull("minimalViableValue")) hJson.getDouble("minimalViableValue").toFloat() else null,
            minimalViableText = hJson.optString("minimalViableText", ""),
            why = hJson.optString("why", ""),
            stackedOnHabitId = if (hJson.has("stackedOnHabitId") && !hJson.isNull("stackedOnHabitId")) hJson.getInt("stackedOnHabitId") else null,
            folderId = if (hJson.has("folderId") && !hJson.isNull("folderId")) hJson.getInt("folderId") else null,
            isFinishable = hJson.optBoolean("isFinishable", false),
            totalTargetValue = if (hJson.has("totalTargetValue") && !hJson.isNull("totalTargetValue")) hJson.getDouble("totalTargetValue").toFloat() else null,
            difficulty = hJson.optString("difficulty", "MEDIUM"),
            challengeMode = hJson.optString("challengeMode", "ACCUMULATE"),
            challengeSuccessRate = hJson.optInt("challengeSuccessRate", 90),
            isCompletedGoal = hJson.optBoolean("isCompletedGoal", false),
            completedAt = if (hJson.has("completedAt") && !hJson.isNull("completedAt")) hJson.getLong("completedAt") else null,
            completionNote = hJson.optString("completionNote", ""),
            syncUuid = if (rawUuid.isNotBlank()) rawUuid else UUID.randomUUID().toString(),
            isAggregateSum = hJson.optBoolean("isAggregateSum", false),
            scheduleExceptions = hJson.optString("scheduleExceptions", ""),
            updatedAt = hJson.optLong("updatedAt", createdAt)
        )
    }

    private fun parseHabitLogFromJson(lJson: JSONObject, mappedHabitId: Int): HabitLog {
        return HabitLog(
            id = 0,
            habitId = mappedHabitId,
            date = lJson.getString("date"),
            value = lJson.optDouble("value", 1.0).toFloat(),
            timestamp = lJson.optLong("timestamp", System.currentTimeMillis()),
            isPaused = lJson.optBoolean("isPaused", false),
            isMinimalViable = lJson.optBoolean("isMinimalViable", false)
        )
    }

    private suspend fun deduplicateLocalHabits(context: Context, habitDao: HabitDao) {
        val habits = habitDao.getAllHabitsRaw()
        if (habits.size <= 1) return

        // 1. Ensure all habits have syncUuid
        for (h in habits) {
            if (h.syncUuid.isBlank()) {
                val newUuid = UUID.randomUUID().toString()
                habitDao.updateHabit(h.copy(syncUuid = newUuid))
            }
        }

        val refreshedHabits = habitDao.getAllHabitsRaw()

        // 2. Group by normalized name + type + frequency + folderId
        val nameGrouped = refreshedHabits.groupBy { "${it.name.trim().lowercase()}_${it.type}_${it.frequency}_${it.folderId ?: -1}" }

        for ((_, group) in nameGrouped) {
            if (group.size > 1) {
                // Keep the one with the most recent updatedAt (or highest ID)
                val sorted = group.sortedWith(compareByDescending<Habit> { it.updatedAt }.thenByDescending { it.id })
                val kept = sorted.first()
                val duplicates = sorted.drop(1)

                for (dup in duplicates) {
                    try {
                        // Migrate logs from duplicate to kept habit
                        val dupLogs = habitDao.getLogsForHabitRaw(dup.id)
                        val keptLogs = habitDao.getLogsForHabitRaw(kept.id).associateBy { it.date }
                        for (log in dupLogs) {
                            if (!keptLogs.containsKey(log.date)) {
                                habitDao.insertLog(log.copy(id = 0, habitId = kept.id))
                            }
                            habitDao.deleteLog(log)
                        }

                        // Delete duplicate habit
                        habitDao.deleteHabit(dup)

                        // Record tombstone for duplicate's syncUuid so other devices delete it
                        if (dup.syncUuid.isNotBlank() && dup.syncUuid != kept.syncUuid) {
                            SyncTombstoneManager.recordHabitTombstone(context, dup.syncUuid, dup.id)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    data class MergeResult(
        val success: Boolean,
        val mergedJson: String?,
        val habitsAffected: Int,
        val logsAffected: Int,
        val error: String? = null
    )
}
