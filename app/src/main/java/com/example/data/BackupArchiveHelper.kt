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

    suspend fun exportBackupToOutputStream(context: Context, outputStream: OutputStream): Boolean = withContext(Dispatchers.IO) {
        try {
            val jsonContent = BackupManager.exportDatabaseToJson(context)
            val audioFiles = com.example.ui.components.AudioSoundscapeManager.listImportedAudios(context)

            val zos = ZipOutputStream(outputStream)
            // 1. Write backup.json
            zos.putNextEntry(ZipEntry("backup.json"))
            zos.write(jsonContent.toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            // 2. Write custom audio files
            audioFiles.forEach { aFile ->
                try {
                    zos.putNextEntry(ZipEntry("audios/${aFile.name}"))
                    aFile.inputStream().use { input ->
                        input.copyTo(zos)
                    }
                    zos.closeEntry()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            zos.close()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun restoreDatabaseFromInputStream(context: Context, inputStream: InputStream): Boolean = withContext(Dispatchers.IO) {
        restoreDatabaseFromInputStreamDetailed(context, inputStream).first
    }

    suspend fun restoreDatabaseFromInputStreamDetailed(context: Context, inputStream: InputStream): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        try {
            val bytes = inputStream.readBytes()
            if (bytes.isEmpty()) return@withContext Pair(false, "Datei ist leer (0 Bytes)")

            var jsonString: String? = null

            // 1. Try reading as ZIP archive
            try {
                val zis = ZipInputStream(bytes.inputStream())
                var entry = zis.nextEntry
                var hasZipEntries = false
                val audioDir = File(context.filesDir, "audios")
                if (!audioDir.exists()) audioDir.mkdirs()

                while (entry != null) {
                    hasZipEntries = true
                    val entryName = entry.name
                    val isJsonEntry = entryName.equals("backup.json", ignoreCase = true) ||
                            entryName.endsWith(".json", ignoreCase = true)

                    if (isJsonEntry && jsonString == null) {
                        val baos = ByteArrayOutputStream()
                        val buf = ByteArray(4096)
                        var n: Int
                        while (zis.read(buf).also { n = it } > 0) {
                            baos.write(buf, 0, n)
                        }
                        jsonString = baos.toString(Charsets.UTF_8.name())
                    } else if (entryName.startsWith("audios/")) {
                        val audioFileName = entryName.removePrefix("audios/")
                        if (audioFileName.isNotEmpty()) {
                            val destFile = File(audioDir, audioFileName)
                            destFile.outputStream().use { os ->
                                val buf = ByteArray(4096)
                                var n: Int
                                while (zis.read(buf).also { n = it } > 0) {
                                    os.write(buf, 0, n)
                                }
                            }
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
                zis.close()
                if (!hasZipEntries) jsonString = null
            } catch (e: Exception) {
                jsonString = null
            }

            // 2. Fallback to plain JSON string if not a ZIP archive or if ZIP extraction didn't yield jsonString
            if (jsonString == null) {
                jsonString = String(bytes, Charsets.UTF_8)
            }

            val success = BackupManager.restoreDatabaseFromJson(context, jsonString)
            if (success) {
                Pair(true, "OK")
            } else {
                Pair(false, "Ungültiges JSON-Format")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(false, e.localizedMessage ?: "Wiederherstellungsfehler")
        }
    }

    suspend fun createBackupZipFile(context: Context): File = withContext(Dispatchers.IO) {
        val backupDir = File(context.cacheDir, "backups")
        if (!backupDir.exists()) backupDir.mkdirs()
        val sdf = SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.US)
        val file = File(backupDir, "backup_frequent_habits_${sdf.format(Date())}.zip")
        file.outputStream().use { os ->
            exportBackupToOutputStream(context, os)
        }
        file
    }

    suspend fun exportBackupToUri(context: Context, targetUri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val success = context.contentResolver.openOutputStream(targetUri)?.use { os ->
                exportBackupToOutputStream(context, os)
            } ?: false
            if (success) {
                val timeStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
                    .edit()
                    .putString("last_backup_time", timeStr)
                    .apply()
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

            val timeStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
                .edit()
                .putString("last_backup_time", timeStr)
                .apply()

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
