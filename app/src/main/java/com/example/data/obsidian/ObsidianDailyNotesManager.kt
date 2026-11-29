package com.example.data.obsidian

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.work.*
import com.example.data.AppDatabase
import com.example.workers.ObsidianEveningSyncWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.concurrent.TimeUnit

sealed class ObsidianSyncResult {
    data class Success(val fileName: String, val message: String) : ObsidianSyncResult()
    data class Error(val message: String) : ObsidianSyncResult()
}

object ObsidianDailyNotesManager {

    private const val PREFS_NAME = "obsidian_sync_prefs"
    private const val KEY_FOLDER_URI = "folder_uri"
    private const val KEY_DATE_FORMAT = "date_format"
    private const val KEY_FILE_PREFIX = "file_prefix"
    private const val KEY_EVENING_SYNC_ENABLED = "evening_sync_enabled"
    private const val KEY_EVENING_SYNC_HOUR = "evening_sync_hour"
    private const val KEY_EVENING_SYNC_MINUTE = "evening_sync_minute"
    private const val KEY_LAST_SYNC_TIME = "last_sync_time"
    private const val KEY_LAST_SYNC_DATE = "last_sync_date"
    private const val KEY_LAST_SYNC_STATUS = "last_sync_status"

    private const val KEY_DATE_LOCALE = "date_locale"
    private const val KEY_SYNC_FRONTMATTER = "sync_frontmatter"
    private const val KEY_SYNC_CHECKLIST = "sync_checklist"
    private const val KEY_SYNC_INDIVIDUAL_HABITS = "sync_individual_habits"
    private const val KEY_SYNCED_HABIT_IDS = "synced_habit_ids"

    const val DEFAULT_DATE_FORMAT = "yyyy-MM-dd"
    const val WORK_NAME = "ObsidianEveningSyncWork"

    private fun getPrefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getFolderUri(context: Context): String? =
        getPrefs(context).getString(KEY_FOLDER_URI, null)

    fun setFolderUri(context: Context, uri: String?) {
        getPrefs(context).edit().putString(KEY_FOLDER_URI, uri).apply()
        if (!uri.isNullOrBlank() && isEveningSyncEnabled(context)) {
            scheduleEveningSync(context)
        }
    }

    fun getDateFormat(context: Context): String =
        getPrefs(context).getString(KEY_DATE_FORMAT, DEFAULT_DATE_FORMAT) ?: DEFAULT_DATE_FORMAT

    fun setDateFormat(context: Context, format: String) {
        getPrefs(context).edit().putString(KEY_DATE_FORMAT, format).apply()
    }

    fun getDateLocale(context: Context): String =
        getPrefs(context).getString(KEY_DATE_LOCALE, "app") ?: "app"

    fun setDateLocale(context: Context, localeCode: String) {
        getPrefs(context).edit().putString(KEY_DATE_LOCALE, localeCode).apply()
    }

    fun getFilePrefix(context: Context): String =
        getPrefs(context).getString(KEY_FILE_PREFIX, "") ?: ""

    fun setFilePrefix(context: Context, prefix: String) {
        getPrefs(context).edit().putString(KEY_FILE_PREFIX, prefix).apply()
    }

    fun isEveningSyncEnabled(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_EVENING_SYNC_ENABLED, true)

    fun setEveningSyncEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_EVENING_SYNC_ENABLED, enabled).apply()
        if (enabled && !getFolderUri(context).isNullOrBlank()) {
            scheduleEveningSync(context)
        } else {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }

    fun getEveningSyncTime(context: Context): Pair<Int, Int> {
        val prefs = getPrefs(context)
        return Pair(
            prefs.getInt(KEY_EVENING_SYNC_HOUR, 22),
            prefs.getInt(KEY_EVENING_SYNC_MINUTE, 30)
        )
    }

    fun setEveningSyncTime(context: Context, hour: Int, minute: Int) {
        getPrefs(context).edit()
            .putInt(KEY_EVENING_SYNC_HOUR, hour)
            .putInt(KEY_EVENING_SYNC_MINUTE, minute)
            .apply()
        if (isEveningSyncEnabled(context) && !getFolderUri(context).isNullOrBlank()) {
            scheduleEveningSync(context)
        }
    }

    fun getLastSyncInfo(context: Context): Triple<Long, String?, String?> {
        val prefs = getPrefs(context)
        return Triple(
            prefs.getLong(KEY_LAST_SYNC_TIME, 0L),
            prefs.getString(KEY_LAST_SYNC_DATE, null),
            prefs.getString(KEY_LAST_SYNC_STATUS, null)
        )
    }

    fun isSyncFrontmatterEnabled(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_SYNC_FRONTMATTER, true)

    fun setSyncFrontmatterEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_SYNC_FRONTMATTER, enabled).apply()
    }

    fun isSyncChecklistEnabled(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_SYNC_CHECKLIST, true)

    fun setSyncChecklistEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_SYNC_CHECKLIST, enabled).apply()
    }

    fun isSyncIndividualHabitsEnabled(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_SYNC_INDIVIDUAL_HABITS, true)

    fun setSyncIndividualHabitsEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_SYNC_INDIVIDUAL_HABITS, enabled).apply()
    }

    fun getSyncedHabitIds(context: Context): Set<Int> {
        val raw = getPrefs(context).getStringSet(KEY_SYNCED_HABIT_IDS, emptySet()) ?: emptySet()
        return raw.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun setSyncedHabitIds(context: Context, ids: Set<Int>) {
        getPrefs(context).edit()
            .putStringSet(KEY_SYNCED_HABIT_IDS, ids.map { it.toString() }.toSet())
            .apply()
    }

    fun getSyncOptions(
        context: Context,
        totalStrengthScore: Int = 0,
        perfectDaysStreak: Int = 0,
        longestPerfectDaysStreak: Int = 0
    ): ObsidianSyncOptions {
        return ObsidianSyncOptions(
            syncFrontmatter = isSyncFrontmatterEnabled(context),
            syncChecklist = isSyncChecklistEnabled(context),
            syncIndividualHabits = isSyncIndividualHabitsEnabled(context),
            selectedHabitIds = getSyncedHabitIds(context),
            totalStrengthScore = totalStrengthScore,
            perfectDaysStreak = perfectDaysStreak,
            longestPerfectDaysStreak = longestPerfectDaysStreak
        )
    }

    fun getEffectiveLocale(context: Context, preferredLocale: java.util.Locale? = null): java.util.Locale {
        if (preferredLocale != null) return preferredLocale
        return when (getDateLocale(context).lowercase()) {
            "en" -> java.util.Locale.ENGLISH
            "de" -> java.util.Locale.GERMAN
            "fr" -> java.util.Locale.FRENCH
            "zh" -> java.util.Locale.SIMPLIFIED_CHINESE
            else -> java.util.Locale.getDefault()
        }
    }

    fun resolveTargetFileName(
        context: Context,
        date: LocalDate,
        customLocale: java.util.Locale? = null
    ): String {
        val pattern = getDateFormat(context)
        val prefix = getFilePrefix(context)
        val locale = getEffectiveLocale(context, customLocale)
        val formattedDate = try {
            ObsidianDateFormatter.format(pattern, date, locale)
        } catch (e: Exception) {
            date.format(DateTimeFormatter.ISO_LOCAL_DATE)
        }
        val base = "$prefix$formattedDate".trim()
        return if (base.endsWith(".md", ignoreCase = true)) base else "$base.md"
    }

    suspend fun syncDate(
        context: Context,
        date: LocalDate,
        lang: String = "de"
    ): ObsidianSyncResult = withContext(Dispatchers.IO) {
        val folderUriStr = getFolderUri(context)
        if (folderUriStr.isNullOrBlank()) {
            return@withContext ObsidianSyncResult.Error("Kein Obsidian-Ordner ausgewählt.")
        }

        val folderUri = try {
            Uri.parse(folderUriStr)
        } catch (e: Exception) {
            return@withContext ObsidianSyncResult.Error("Ungültiger Ordnerpfad: ${e.message}")
        }

        val pickedDir = DocumentFile.fromTreeUri(context, folderUri)
        if (pickedDir == null || !pickedDir.canWrite()) {
            return@withContext ObsidianSyncResult.Error("Keine Schreibberechtigung für den Obsidian-Ordner.")
        }

        val targetFileName = resolveTargetFileName(context, date)

        try {
            val db = AppDatabase.getDatabase(context)
            val allHabits = db.habitDao().getAllHabitsRaw()
            val allLogs = db.habitDao().getAllLogsRaw()
            val dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val logs = db.habitDao().getLogsForDateRaw(dateStr)

            val totalStrength = com.example.data.HabitCalculationEngine.calculateTotalStrength(allHabits, allLogs)
            val perfectStats = com.example.data.StreakCalculator.calculate(allHabits, allLogs, targetDateStr = dateStr)
            val options = getSyncOptions(
                context,
                totalStrengthScore = totalStrength,
                perfectDaysStreak = perfectStats.currentStreak,
                longestPerfectDaysStreak = perfectStats.perfectDaysStreak
            )

            // Look for existing file - check primary filename first
            var file = pickedDir.findFile(targetFileName)
            if (file == null && targetFileName.endsWith(".md")) {
                val withoutExt = targetFileName.removeSuffix(".md")
                file = pickedDir.findFile(withoutExt)
            }

            // If not found, also check fallback locales (e.g. English vs German) if the pattern includes weekday/month
            if (file == null) {
                val candidateLocales = listOf(java.util.Locale.ENGLISH, java.util.Locale.GERMAN, java.util.Locale.getDefault())
                for (candLocale in candidateLocales) {
                    val altName = resolveTargetFileName(context, date, candLocale)
                    if (altName != targetFileName) {
                        val altFile = pickedDir.findFile(altName) ?: pickedDir.findFile(altName.removeSuffix(".md"))
                        if (altFile != null && altFile.exists()) {
                            file = altFile
                            break
                        }
                    }
                }
            }

            val existingContent = if (file != null && file.exists()) {
                context.contentResolver.openInputStream(file.uri)?.use { stream ->
                    stream.bufferedReader(Charsets.UTF_8).readText()
                } ?: ""
            } else {
                ""
            }

            val mergedContent = ObsidianMarkdownFormatter.mergeAllIntoExistingContent(
                existingContent = existingContent,
                date = date,
                habits = allHabits,
                logs = logs,
                options = options,
                lang = lang
            )

            // Diff-Check: Do not overwrite storage if content is identical (prevents Syncthing conflicts)
            val normalizedExisting = existingContent.replace("\r\n", "\n").trim()
            val normalizedMerged = mergedContent.replace("\r\n", "\n").trim()
            if (file != null && file.exists() && normalizedExisting == normalizedMerged) {
                getPrefs(context).edit()
                    .putLong(KEY_LAST_SYNC_TIME, System.currentTimeMillis())
                    .putString(KEY_LAST_SYNC_DATE, dateStr)
                    .putString(KEY_LAST_SYNC_STATUS, "SUCCESS")
                    .apply()

                return@withContext ObsidianSyncResult.Success(
                    fileName = targetFileName,
                    message = "Notiz '$targetFileName' ist bereits auf dem neuesten Stand. (Syncthing-Schutz)"
                )
            }

            if (file == null) {
                file = pickedDir.createFile("text/markdown", targetFileName)
            }

            if (file == null) {
                return@withContext ObsidianSyncResult.Error("Datei '$targetFileName' konnte nicht im Obsidian-Ordner erstellt werden.")
            }

            context.contentResolver.openOutputStream(file.uri, "wt")?.use { stream ->
                stream.bufferedWriter(Charsets.UTF_8).use { writer ->
                    writer.write(mergedContent)
                }
            } ?: return@withContext ObsidianSyncResult.Error("Konnte nicht in '$targetFileName' schreiben.")

            // Record success
            getPrefs(context).edit()
                .putLong(KEY_LAST_SYNC_TIME, System.currentTimeMillis())
                .putString(KEY_LAST_SYNC_DATE, dateStr)
                .putString(KEY_LAST_SYNC_STATUS, "SUCCESS")
                .apply()

            ObsidianSyncResult.Success(
                fileName = targetFileName,
                message = "Notiz '$targetFileName' erfolgreich aktualisiert."
            )
        } catch (e: Exception) {
            getPrefs(context).edit()
                .putString(KEY_LAST_SYNC_STATUS, "ERROR: ${e.message}")
                .apply()
            ObsidianSyncResult.Error("Fehler beim Synchronisieren: ${e.message}")
        }
    }

    suspend fun syncYesterday(context: Context, lang: String = "de"): ObsidianSyncResult {
        return syncDate(context, com.example.data.EffectiveDateHelper.today(context).minusDays(1), lang)
    }

    suspend fun syncToday(context: Context, lang: String = "de"): ObsidianSyncResult {
        return syncDate(context, com.example.data.EffectiveDateHelper.today(context), lang)
    }

    fun scheduleEveningSync(context: Context) {
        val (targetHour, targetMinute) = getEveningSyncTime(context)

        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, targetHour)
            set(Calendar.MINUTE, targetMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(now)) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val initialDelayMs = target.timeInMillis - now.timeInMillis

        val syncRequest = PeriodicWorkRequestBuilder<ObsidianEveningSyncWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(false)
                    .build()
            )
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            syncRequest
        )
    }

    suspend fun checkAndCatchUpYesterday(context: Context, lang: String = "de") = withContext(Dispatchers.IO) {
        val folderUri = getFolderUri(context)
        if (folderUri.isNullOrBlank() || !isEveningSyncEnabled(context)) return@withContext

        val yesterdayStr = com.example.data.EffectiveDateHelper.today(context).minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
        val (_, lastSyncDate, lastStatus) = getLastSyncInfo(context)

        // If yesterday was never synced or failed, run catchup
        if (lastSyncDate != yesterdayStr || lastStatus != "SUCCESS") {
            syncYesterday(context, lang)
        }
    }
}
