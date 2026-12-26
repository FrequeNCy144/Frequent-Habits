package com.example.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class ParsedBackupData(
    val habits: List<Habit>,
    val logs: List<HabitLog>,
    val dailyNotes: List<DailyNote>,
    val timeCapsuleNotes: List<TimeCapsuleNote>,
    val milestoneRewards: List<MilestoneReward>,
    val tombstonesArray: JSONArray?,
    val settingsJson: JSONObject?,
    val foldersArray: JSONArray?
)

object BackupRestoreValidator {

    private val SQLITE_HEADER = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)

    fun isSqliteDatabase(bytes: ByteArray): Boolean {
        if (bytes.size < SQLITE_HEADER.size) return false
        for (i in SQLITE_HEADER.indices) {
            if (bytes[i] != SQLITE_HEADER[i]) return false
        }
        return true
    }

    fun isZipArchive(bytes: ByteArray): Boolean {
        if (bytes.size < 4) return false
        return bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte() &&
            ((bytes[2] == 0x03.toByte() && bytes[3] == 0x04.toByte()) ||
                (bytes[2] == 0x05.toByte() && bytes[3] == 0x06.toByte()))
    }

    fun localizedError(lang: String, code: String, detail: String = ""): String {
        return when (code) {
            "EMPTY_FILE" -> when (lang) {
                "de" -> "Die ausgewählte Datei ist leer (0 Bytes)."
                "ka" -> "არჩეული ფაილი ცარიელია (0 ბაიტი)."
                "zh" -> "所选文件为空（0 字节）。"
                "fr" -> "Le fichier sélectionné est vide (0 octet)."
                "ru" -> "Выбранный файл пуст (0 байт)."
                else -> "The selected file is empty (0 bytes)."
            }
            "SQLITE_DB" -> when (lang) {
                "de" -> "Dies ist eine SQLite-Datenbank (.db, z. B. Loop Habit Tracker). Bitte nutze stattdessen 'Daten -> Loop Habit Tracker Import'."
                "ka" -> "ეს არის SQLite მონაცემთა ბაზა (.db). გთხოვთ გამოიყენოთ 'მონაცემები -> იმპორტი'."
                "zh" -> "这是一个 SQLite 数据库文件（如 Loop Habit Tracker）。请改用“数据 -> 导入”功能。"
                "fr" -> "Ceci est une base SQLite (.db, ex. Loop Habit Tracker). Utilisez plutôt l'option d'importation."
                "ru" -> "Это база данных SQLite (.db, напр. Loop Habit Tracker). Используйте «Данные -> Импорт Loop Habit Tracker»."
                else -> "This is a SQLite database (.db, e.g. Loop Habit Tracker). Please use 'Data -> Loop Habit Tracker Import' instead."
            }
            "LOOP_ZIP_IMPORT" -> when (lang) {
                "de" -> "Dies ist ein Loop-Habit-Tracker-CSV-Export (.zip). Bitte nutze stattdessen 'Daten -> Loop Habit Tracker Import'."
                "ka" -> "ეს არის Loop Habit Tracker-ის CSV არქივი (.zip). გთხოვთ გამოიყენოთ 'მონაცემები -> Loop Habit Tracker იმპორტი'."
                "zh" -> "这是一个 Loop Habit Tracker CSV 导出压缩包（.zip）。请改用“数据 -> Loop Habit Tracker 导入”功能。"
                "fr" -> "Ceci est un export CSV Loop Habit Tracker (.zip). Veuillez plutôt utiliser 'Données -> Import Loop Habit Tracker'."
                "ru" -> "Это CSV-архив Loop Habit Tracker (.zip). Используйте «Данные -> Импорт Loop Habit Tracker»."
                else -> "This is a Loop Habit Tracker CSV export (.zip). Please use 'Data -> Loop Habit Tracker Import' instead."
            }
            "NOT_A_BACKUP" -> when (lang) {
                "de" -> "Ungültiges Backup-Format: Es wurden keine gültigen Frequent-Habits-Sicherungsdaten gefunden."
                "ka" -> "არასწორი სარეზერვო ფორმატი: სარეზერვო მონაცემები ვერ მოიძებნა."
                "zh" -> "无效的备份格式：未找到有效的习惯备份数据。"
                "fr" -> "Format de sauvegarde invalide : aucune donnée de sauvegarde valide trouvée."
                "ru" -> "Неверный формат резервной копии: допустимые данные Frequent Habits не найдены."
                else -> "Invalid backup format: No valid Frequent Habits backup data was found."
            }
            "OUT_OF_MEMORY" -> when (lang) {
                "de" -> "Zu wenig Arbeitsspeicher zum Verarbeiten dieser Backup-Datei. Deaktiviere optional Audio-Dateien im Backup oder starte die App neu."
                "ka" -> "არასაკმარისი ოპერატიული მეხსიერება სარეზერვო ფაილის დასამუშავებლად."
                "zh" -> "内存不足，无法处理此备份文件。建议在备份中关闭音频文件或重启应用后重试。"
                "fr" -> "Mémoire insuffisante pour traiter ce fichier de sauvegarde. Essayez sans les fichiers audio ou redémarrez l'application."
                "ru" -> "Недостаточно памяти для обработки файла копии. Исключите аудиофайлы из резервной копии или перезапустите приложение."
                else -> "Not enough memory to process this backup file. Try excluding audio files from backups or restart the app."
            }
            "JSON_TOO_LARGE" -> when (lang) {
                "de" -> "Die Backup-Datei ist zu groß (über 32 MB reines JSON) und wurde nicht geladen."
                "ka" -> "სარეზერვო ფაილი ძალიან დიდია (32 MB-ზე მეტი JSON) და არ ჩაიტვირთა."
                "zh" -> "备份文件过大（JSON 超过 32 MB），未进行加载。"
                "fr" -> "Le fichier de sauvegarde est trop volumineux (JSON > 32 Mo) et n'a pas été chargé."
                "ru" -> "Файл резервной копии слишком велик (более 32 МБ чистого JSON) и не загружен."
                else -> "The backup file is too large (over 32 MB of raw JSON) and was not loaded."
            }
            "CORRUPTED_DATA" -> {
                val suffix = if (detail.isNotBlank()) " ($detail)" else ""
                when (lang) {
                    "de" -> "Die Backup-Datei ist beschädigt und wurde nicht geladen$suffix."
                    "ka" -> "სარეზერვო ფაილი დაზიანებულია და არ ჩაიტვირთა$suffix."
                    "zh" -> "备份文件已损坏，未进行任何更改$suffix。"
                    "fr" -> "Le fichier de sauvegarde est corrompu et n'a pas été chargé$suffix."
                    "ru" -> "Файл резервной копии повреждён и не был загружен$suffix."
                    else -> "The backup file is corrupted and was not loaded$suffix."
                }
            }
            else -> when (lang) {
                "de" -> "Ungültige Backup-Datei${if (detail.isNotBlank()) ": $detail" else "."}"
                "ka" -> "არასწორი სარეზერვო ფაილი${if (detail.isNotBlank()) ": $detail" else "."}"
                "zh" -> "无效的备份文件${if (detail.isNotBlank()) "：$detail" else "。"}"
                "fr" -> "Fichier de sauvegarde invalide${if (detail.isNotBlank()) " : $detail" else "."}"
                "ru" -> "Неверный файл резервной копии${if (detail.isNotBlank()) ": $detail" else "."}"
                else -> "Invalid backup file${if (detail.isNotBlank()) ": $detail" else "."}"
            }
        }
    }

    fun parseAndValidateBackupJson(jsonString: String): Result<ParsedBackupData> {
        return try {
            val cleanJson = jsonString.trim().removePrefix("\uFEFF")
            if (cleanJson.isEmpty()) {
                return Result.failure(IllegalArgumentException("EMPTY_FILE"))
            }

            val rootJson: JSONObject
            val habitsArray: JSONArray

            when {
                cleanJson.startsWith("{") -> {
                    rootJson = JSONObject(cleanJson)
                    val rawHabits = rootJson.opt("habits")
                    if (rawHabits !is JSONArray) {
                        return Result.failure(IllegalArgumentException("NOT_A_BACKUP"))
                    }
                    habitsArray = rawHabits
                }
                cleanJson.startsWith("[") -> {
                    habitsArray = JSONArray(cleanJson)
                    rootJson = JSONObject()
                }
                else -> {
                    return Result.failure(IllegalArgumentException("NOT_A_BACKUP"))
                }
            }

            val parsedHabits = ArrayList<Habit>(habitsArray.length())
            val validHabitIds = HashSet<Int>(habitsArray.length().coerceAtLeast(16))
            for (i in 0 until habitsArray.length()) {
                val hJson = habitsArray.optJSONObject(i)
                    ?: return Result.failure(IllegalArgumentException("CORRUPTED_DATA:Invalid habit entry at #$i"))
                if (!hJson.has("id") || !hJson.has("name")) {
                    return Result.failure(IllegalArgumentException("NOT_A_BACKUP"))
                }
                val name = hJson.optString("name", "").trim()
                if (name.isEmpty()) {
                    return Result.failure(IllegalArgumentException("CORRUPTED_DATA:Habit #$i has empty name"))
                }
                val habitId = hJson.getInt("id")
                val rawUuid = hJson.optString("syncUuid", "")
                val habit = Habit(
                    id = habitId,
                    name = name,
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
                    createdAt = hJson.optLong("createdAt", System.currentTimeMillis()),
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
                    updatedAt = hJson.optLong("updatedAt", hJson.optLong("createdAt", System.currentTimeMillis()))
                )
                parsedHabits.add(habit)
                validHabitIds.add(habitId)
            }

            val parsedLogs = ArrayList<HabitLog>()
            val logsArray = rootJson.optJSONArray("logs")
            if (logsArray != null) {
                for (i in 0 until logsArray.length()) {
                    val lJson = logsArray.optJSONObject(i)
                        ?: return Result.failure(IllegalArgumentException("CORRUPTED_DATA:Invalid log entry at #$i"))
                    if (!lJson.has("habitId") || !lJson.has("date")) {
                        return Result.failure(IllegalArgumentException("CORRUPTED_DATA:Log #$i missing fields"))
                    }
                    val logHabitId = lJson.getInt("habitId")
                    if (logHabitId !in validHabitIds) continue
                    parsedLogs.add(
                        HabitLog(
                            id = lJson.optInt("id", 0),
                            habitId = logHabitId,
                            date = lJson.getString("date"),
                            value = lJson.optDouble("value", 1.0).toFloat(),
                            timestamp = lJson.optLong("timestamp", System.currentTimeMillis()),
                            isPaused = lJson.optBoolean("isPaused", false),
                            isMinimalViable = lJson.optBoolean("isMinimalViable", false)
                        )
                    )
                }
            }

            val parsedNotes = ArrayList<DailyNote>()
            val notesArray = rootJson.optJSONArray("dailyNotes")
            if (notesArray != null) {
                for (i in 0 until notesArray.length()) {
                    val nJson = notesArray.optJSONObject(i)
                        ?: return Result.failure(IllegalArgumentException("CORRUPTED_DATA:Invalid note at #$i"))
                    val date = nJson.optString("date", "")
                    if (date.isBlank()) continue
                    parsedNotes.add(
                        DailyNote(
                            date = date,
                            content = nJson.optString("content", ""),
                            updatedAt = nJson.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            val parsedTcNotes = ArrayList<TimeCapsuleNote>()
            val tcNotesArray = rootJson.optJSONArray("timeCapsuleNotes")
            if (tcNotesArray != null) {
                for (i in 0 until tcNotesArray.length()) {
                    val tcJson = tcNotesArray.optJSONObject(i)
                        ?: return Result.failure(IllegalArgumentException("CORRUPTED_DATA:Invalid capsule note at #$i"))
                    val type = tcJson.optString("type", "")
                    val targetPeriod = tcJson.optString("targetPeriod", "")
                    if (type.isBlank() || targetPeriod.isBlank()) continue
                    parsedTcNotes.add(
                        TimeCapsuleNote(
                            id = tcJson.optInt("id", 0),
                            type = type,
                            targetPeriod = targetPeriod,
                            content = tcJson.optString("content", ""),
                            createdAt = tcJson.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = tcJson.optLong("updatedAt", tcJson.optLong("createdAt", System.currentTimeMillis()))
                        )
                    )
                }
            }

            val parsedMilestones = ArrayList<MilestoneReward>()
            val milestoneArray = rootJson.optJSONArray("milestoneRewards")
            if (milestoneArray != null) {
                for (i in 0 until milestoneArray.length()) {
                    val mJson = milestoneArray.optJSONObject(i)
                        ?: return Result.failure(IllegalArgumentException("CORRUPTED_DATA:Invalid milestone at #$i"))
                    val rewardHabitId = mJson.optInt("habitId", -1)
                    if (rewardHabitId !in validHabitIds) continue
                    val rewardText = mJson.optString("rewardText", "")
                    if (rewardText.isBlank()) continue
                    parsedMilestones.add(
                        MilestoneReward(
                            id = mJson.optInt("id", 0),
                            habitId = rewardHabitId,
                            rewardText = rewardText,
                            description = mJson.optString("description", ""),
                            isRedeemed = mJson.optBoolean("isRedeemed", false),
                            unlockedAt = mJson.optLong("unlockedAt", 0L),
                            conditionType = mJson.optString("conditionType", ""),
                            conditionValue = mJson.optInt("conditionValue", 0),
                            trophyId = mJson.optString("trophyId", ""),
                            syncUuid = mJson.optString("syncUuid", "").ifBlank { UUID.randomUUID().toString() },
                            updatedAt = mJson.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            val settingsJson = rootJson.optJSONObject("settings")
            val foldersArray = rootJson.optJSONArray("folders") ?: settingsJson?.optJSONArray("saved_habit_folders")

            Result.success(
                ParsedBackupData(
                    habits = parsedHabits,
                    logs = parsedLogs,
                    dailyNotes = parsedNotes,
                    timeCapsuleNotes = parsedTcNotes,
                    milestoneRewards = parsedMilestones,
                    tombstonesArray = rootJson.optJSONArray("tombstones"),
                    settingsJson = settingsJson,
                    foldersArray = foldersArray
                )
            )
        } catch (oom: OutOfMemoryError) {
            System.gc()
            Result.failure(IllegalArgumentException("OUT_OF_MEMORY"))
        } catch (e: Throwable) {
            Result.failure(IllegalArgumentException("CORRUPTED_DATA:${e.localizedMessage ?: "JSON"}"))
        }
    }
}
