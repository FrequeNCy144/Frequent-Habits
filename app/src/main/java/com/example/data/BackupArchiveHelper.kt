package com.example.data

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Handles ZIP and document storage file operations for backups, keeping BackupManager clean and focused.
 */
object BackupArchiveHelper {

    private const val KEY_INCLUDE_AUDIOS_IN_BACKUP = "backup_include_audio_files"
    private const val MAX_JSON_BYTES = 32L * 1024L * 1024L // 32 MB safety cap for JSON payload

    fun isIncludeAudiosInBackup(context: Context): Boolean {
        val appPrefs = context.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
        val prefs = context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
        return when {
            appPrefs.contains(KEY_INCLUDE_AUDIOS_IN_BACKUP) ->
                appPrefs.getBoolean(KEY_INCLUDE_AUDIOS_IN_BACKUP, false)
            prefs.contains(KEY_INCLUDE_AUDIOS_IN_BACKUP) ->
                prefs.getBoolean(KEY_INCLUDE_AUDIOS_IN_BACKUP, false)
            else -> false
        }
    }

    fun setIncludeAudiosInBackup(context: Context, include: Boolean) {
        context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_INCLUDE_AUDIOS_IN_BACKUP, include).apply()
        context.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_INCLUDE_AUDIOS_IN_BACKUP, include).apply()
    }

    suspend fun exportBackupToOutputStream(context: Context, outputStream: OutputStream): Boolean = withContext(Dispatchers.IO) {
        try {
            val jsonContent = BackupManager.exportDatabaseToJson(context)
            val includeAudios = isIncludeAudiosInBackup(context)
            val audioFiles = if (includeAudios) {
                com.example.ui.components.AudioSoundscapeManager.listImportedAudios(context)
            } else {
                emptyList()
            }

            ZipOutputStream(outputStream.buffered()).use { zos ->
                // 1. Write backup.json
                zos.putNextEntry(ZipEntry("backup.json"))
                zos.write(jsonContent.toByteArray(Charsets.UTF_8))
                zos.closeEntry()

                // 2. Optionally stream custom audio files in chunks (no full-file RAM buffering)
                val buffer = ByteArray(65536)
                audioFiles.forEach { aFile ->
                    if (aFile.exists() && aFile.isFile && aFile.length() > 0L) {
                        try {
                            zos.putNextEntry(ZipEntry("audios/${aFile.name}"))
                            aFile.inputStream().buffered(65536).use { input ->
                                var read: Int
                                while (input.read(buffer).also { read = it } != -1) {
                                    zos.write(buffer, 0, read)
                                }
                            }
                            zos.closeEntry()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }
            true
        } catch (e: Throwable) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            e.printStackTrace()
            false
        }
    }

    suspend fun restoreDatabaseFromInputStream(context: Context, inputStream: InputStream): Boolean = withContext(Dispatchers.IO) {
        restoreDatabaseFromInputStreamDetailed(context, inputStream).first
    }

    suspend fun restoreDatabaseFromInputStreamDetailed(context: Context, inputStream: InputStream): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val lang = context.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
            .getString("language", null)
            ?: context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
                .getString("language", "en")
            ?: "en"

        var tempFile: File? = null
        var stagingAudioDir: File? = null

        try {
            // 1. Stream upload directly to a temp cache file (never load whole archive into JVM heap)
            tempFile = File.createTempFile("restore_upload_", ".tmp", context.cacheDir)
            tempFile.outputStream().buffered(65536).use { out ->
                val copyBuf = ByteArray(65536)
                var n: Int
                while (inputStream.read(copyBuf).also { n = it } != -1) {
                    out.write(copyBuf, 0, n)
                }
            }

            val totalBytes = tempFile.length()
            if (totalBytes <= 0L) {
                return@withContext Pair(false, BackupRestoreValidator.localizedError(lang, "EMPTY_FILE"))
            }

            // 2. Inspect only the first 32 bytes for file magic header
            val header = ByteArray(minOf(totalBytes, 32L).toInt())
            tempFile.inputStream().use { fis ->
                var offset = 0
                while (offset < header.size) {
                    val read = fis.read(header, offset, header.size - offset)
                    if (read <= 0) break
                    offset += read
                }
            }

            if (BackupRestoreValidator.isSqliteDatabase(header)) {
                return@withContext Pair(false, BackupRestoreValidator.localizedError(lang, "SQLITE_DB"))
            }

            var jsonString: String? = null
            var hasLoopCsvFiles = false
            val stagedAudioFiles = mutableListOf<File>()

            if (BackupRestoreValidator.isZipArchive(header)) {
                val stageDir = File(context.cacheDir, "restore_audios_stage_${System.nanoTime()}").apply { mkdirs() }
                stagingAudioDir = stageDir
                val buf = ByteArray(65536)

                try {
                    ZipInputStream(tempFile.inputStream().buffered(65536)).use { zis ->
                        var entry = zis.nextEntry
                        while (entry != null) {
                            val entryName = entry.name
                            val baseName = File(entryName).name
                            if (!entry.isDirectory && (baseName.equals("Habits.csv", ignoreCase = true) ||
                                    baseName.equals("Checkmarks.csv", ignoreCase = true))
                            ) {
                                hasLoopCsvFiles = true
                            }

                            val isPrimaryJson = !entry.isDirectory && entryName.equals("backup.json", ignoreCase = true)
                            val isFallbackJson = !entry.isDirectory && entryName.endsWith(".json", ignoreCase = true)

                            if (isPrimaryJson || (isFallbackJson && jsonString == null)) {
                                val baos = ByteArrayOutputStream()
                                var jsonTotal = 0L
                                var n: Int
                                while (zis.read(buf).also { n = it } > 0) {
                                    jsonTotal += n
                                    if (jsonTotal > MAX_JSON_BYTES) {
                                        return@withContext Pair(false, BackupRestoreValidator.localizedError(lang, "JSON_TOO_LARGE"))
                                    }
                                    baos.write(buf, 0, n)
                                }
                                jsonString = baos.toString(Charsets.UTF_8.name())
                            } else if (!entry.isDirectory && entryName.startsWith("audios/")) {
                                val safeName = baseName.replace("[/\\\\]".toRegex(), "_")
                                if (safeName.isNotEmpty() && safeName != "." && safeName != "..") {
                                    val stagedFile = File(stageDir, safeName)
                                    stagedFile.outputStream().buffered(65536).use { audioOut ->
                                        var n: Int
                                        while (zis.read(buf).also { n = it } > 0) {
                                            audioOut.write(buf, 0, n)
                                        }
                                    }
                                    if (stagedFile.length() > 0L) {
                                        stagedAudioFiles.add(stagedFile)
                                    } else {
                                        stagedFile.delete()
                                    }
                                }
                            }
                            zis.closeEntry()
                            entry = zis.nextEntry
                        }
                    }
                } catch (oom: OutOfMemoryError) {
                    System.gc()
                    return@withContext Pair(false, BackupRestoreValidator.localizedError(lang, "OUT_OF_MEMORY"))
                } catch (e: Throwable) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    return@withContext Pair(
                        false,
                        BackupRestoreValidator.localizedError(lang, "CORRUPTED_DATA", e.localizedMessage ?: "ZIP")
                    )
                }

                // Release temporary uploaded ZIP immediately before parsing/restoring DB
                try { tempFile.delete() } catch (_: Throwable) {}
                tempFile = null

                if (jsonString == null) {
                    val code = if (hasLoopCsvFiles) "LOOP_ZIP_IMPORT" else "NOT_A_BACKUP"
                    return@withContext Pair(false, BackupRestoreValidator.localizedError(lang, code))
                }
            } else {
                // Plain JSON check via small prefix before reading file
                val prefixLen = minOf(totalBytes, 512L).toInt()
                val prefixBytes = ByteArray(prefixLen)
                tempFile.inputStream().use { fis ->
                    var offset = 0
                    while (offset < prefixLen) {
                        val read = fis.read(prefixBytes, offset, prefixLen - offset)
                        if (read <= 0) break
                        offset += read
                    }
                }
                val prefixStr = String(prefixBytes, Charsets.UTF_8).trimStart('\uFEFF', ' ', '\n', '\r', '\t')
                if (!prefixStr.startsWith("{") && !prefixStr.startsWith("[")) {
                    return@withContext Pair(false, BackupRestoreValidator.localizedError(lang, "NOT_A_BACKUP"))
                }
                if (totalBytes > MAX_JSON_BYTES) {
                    return@withContext Pair(false, BackupRestoreValidator.localizedError(lang, "JSON_TOO_LARGE"))
                }
                jsonString = tempFile.readText(Charsets.UTF_8).trim().removePrefix("\uFEFF")
                try { tempFile.delete() } catch (_: Throwable) {}
                tempFile = null
            }

            val (success, message) = BackupManager.restoreDatabaseFromJsonDetailed(context, jsonString!!)
            if (success && stagedAudioFiles.isNotEmpty()) {
                val audioDir = File(context.filesDir, "audios")
                if (!audioDir.exists()) audioDir.mkdirs()
                stagedAudioFiles.forEach { stagedFile ->
                    try {
                        val dest = File(audioDir, stagedFile.name)
                        if (dest.exists()) dest.delete()
                        if (!stagedFile.renameTo(dest)) {
                            stagedFile.inputStream().buffered(65536).use { inp ->
                                dest.outputStream().buffered(65536).use { out ->
                                    inp.copyTo(out, 65536)
                                }
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            Pair(success, message)
        } catch (oom: OutOfMemoryError) {
            System.gc()
            Pair(false, BackupRestoreValidator.localizedError(lang, "OUT_OF_MEMORY"))
        } catch (e: Throwable) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            e.printStackTrace()
            Pair(false, BackupRestoreValidator.localizedError(lang, "CORRUPTED_DATA", e.localizedMessage ?: ""))
        } finally {
            try { tempFile?.delete() } catch (_: Throwable) {}
            try { stagingAudioDir?.deleteRecursively() } catch (_: Throwable) {}
        }
    }

    suspend fun createBackupZipFile(context: Context): File = withContext(Dispatchers.IO) {
        val backupDir = File(context.cacheDir, "backups")
        if (!backupDir.exists()) backupDir.mkdirs()
        val sdf = SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.US)
        val file = File(backupDir, "backup_frequent_habits_${sdf.format(Date())}.zip")
        val exported = file.outputStream().use { os ->
            exportBackupToOutputStream(context, os)
        }
        if (exported) {
            recordLastBackupTimestamp(context)
        }
        file
    }

    suspend fun exportBackupToUri(context: Context, targetUri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val success = context.contentResolver.openOutputStream(targetUri)?.use { os ->
                exportBackupToOutputStream(context, os)
            } ?: false
            if (success) {
                recordLastBackupTimestamp(context)
            }
            success
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun performBackup(context: Context, treeUriStr: String): Boolean = withContext(Dispatchers.IO) {
        if (treeUriStr.isEmpty()) return@withContext false
        try {
            val treeUri = Uri.parse(treeUriStr)
            val rootFolder = DocumentFile.fromTreeUri(context, treeUri) ?: return@withContext false
            if (!rootFolder.exists() || !rootFolder.canWrite()) return@withContext false

            val sdf = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US)
            val dateStr = sdf.format(Date())
            val filename = "backup_frequent_habits_$dateStr.zip"

            val backupFile = rootFolder.createFile("application/zip", filename) ?: return@withContext false
            val success = context.contentResolver.openOutputStream(backupFile.uri)?.use { os ->
                exportBackupToOutputStream(context, os)
            } ?: false

            if (!success) return@withContext false

            // Cleanup oldest backups if count > 3
            val files = rootFolder.listFiles()
            val backupFiles = mutableListOf<DocumentFile>()
            if (files != null) {
                for (file in files) {
                    if (file.isFile) {
                        val name = file.name
                        if (name != null && name.startsWith("backup_frequent_habits_") && (name.endsWith(".zip") || name.endsWith(".json"))) {
                            backupFiles.add(file)
                        }
                    }
                }
            }
            backupFiles.sortBy { it.name }

            if (backupFiles.size > 3) {
                val toDeleteCount = backupFiles.size - 3
                for (i in 0 until toDeleteCount) {
                    backupFiles[i].delete()
                }
            }

            recordLastBackupTimestamp(context)

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun recordLastBackupTimestamp(context: Context) {
        val timeStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
            .edit()
            .putString("last_backup_time", timeStr)
            .apply()
    }

    fun hasConfiguredOrCompletedBackup(
        backupFolderUri: String?,
        lastBackupTime: String?,
        legacyBackupUri: String? = null
    ): Boolean {
        return !backupFolderUri.isNullOrBlank() ||
            !lastBackupTime.isNullOrBlank() ||
            !legacyBackupUri.isNullOrBlank()
    }

    fun isBackupSafeUnlocked(context: Context, backupFolderUriOverride: String = ""): Boolean {
        if (backupFolderUriOverride.isNotBlank()) return true
        val appPrefs = context.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
        val settingsPrefs = context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
        val defaultPrefs = context.getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)

        val folderUri = listOf(
            appPrefs.getString("backup_folder_uri", null),
            settingsPrefs.getString("backup_folder_uri", null),
            defaultPrefs.getString("backup_folder_uri", null)
        ).firstOrNull { !it.isNullOrBlank() }

        val lastTime = listOf(
            settingsPrefs.getString("last_backup_time", null),
            appPrefs.getString("last_backup_time", null),
            defaultPrefs.getString("last_backup_time", null)
        ).firstOrNull { !it.isNullOrBlank() }

        val legacyUri = defaultPrefs.getString("auto_backup_folder_uri", null)
        return hasConfiguredOrCompletedBackup(
            backupFolderUri = folderUri,
            lastBackupTime = lastTime,
            legacyBackupUri = legacyUri
        )
    }
}
