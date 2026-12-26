package com.example.data.sync

import android.content.Context
import com.example.ui.components.AudioSoundscapeManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object WebDavSyncZipHelper {

    data class ExtractedSyncData(
        val jsonString: String?,
        val audiosExtractedCount: Int
    )

    suspend fun createSyncZipFile(
        context: Context,
        jsonContent: String,
        targetZipFile: File,
        includeAudios: Boolean = false
    ): Boolean = withContext(Dispatchers.IO) {
        var zos: ZipOutputStream? = null
        try {
            zos = ZipOutputStream(targetZipFile.outputStream())
            val jsonEntry = ZipEntry("backup.json")
            zos.putNextEntry(jsonEntry)
            zos.write(jsonContent.toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            if (includeAudios) {
                val audioFiles = try {
                    AudioSoundscapeManager.listImportedAudios(context)
                } catch (e: Exception) {
                    emptyList<File>()
                }

                val buffer = ByteArray(65536)
                audioFiles.forEach { file ->
                    if (file.exists() && file.isFile && file.length() > 0) {
                        try {
                            val audioEntry = ZipEntry("audios/${file.name}")
                            zos.putNextEntry(audioEntry)
                            file.inputStream().use { input ->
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
            e.printStackTrace()
            false
        } finally {
            try { zos?.finish() } catch (_: Exception) {}
            try { zos?.flush() } catch (_: Exception) {}
            try { zos?.close() } catch (_: Exception) {}
        }
    }

    suspend fun createSyncZip(context: Context, jsonContent: String): ByteArray = withContext(Dispatchers.IO) {
        val tempFile = File(context.cacheDir, "temp_sync_export.zip")
        try {
            createSyncZipFile(context, jsonContent, tempFile)
            if (tempFile.exists()) tempFile.readBytes() else ByteArray(0)
        } finally {
            try { tempFile.delete() } catch (_: Exception) {}
        }
    }

    suspend fun extractSyncZipFile(context: Context, zipFile: File): ExtractedSyncData = withContext(Dispatchers.IO) {
        var extractedJson: String? = null
        var extractedAudios = 0

        val audioDir = File(context.filesDir, "audios")
        if (!audioDir.exists()) {
            audioDir.mkdirs()
        }

        val audioDirCanonical = audioDir.canonicalPath
        val buffer = ByteArray(65536)
        try {
            ZipInputStream(zipFile.inputStream().buffered(65536)).use { zis ->
                var entry = zis.nextEntry

                while (entry != null) {
                    val entryName = entry.name

                    if (!entry.isDirectory) {
                        val isPrimaryJson = entryName.equals("backup.json", ignoreCase = true)
                        val isFallbackJson = entryName.endsWith(".json", ignoreCase = true)
                        if (isPrimaryJson || (isFallbackJson && extractedJson == null)) {
                            val baos = ByteArrayOutputStream()
                            var read: Int
                            while (zis.read(buffer).also { read = it } != -1) {
                                baos.write(buffer, 0, read)
                            }
                            extractedJson = baos.toString(Charsets.UTF_8.name())
                        } else if (entryName.startsWith("audios/")) {
                            val rawTail = entryName.removePrefix("audios/").trim()
                            val safeName = File(rawTail).name.replace("[/\\\\]".toRegex(), "_")
                            if (safeName.isNotEmpty() && safeName != "." && safeName != "..") {
                                val targetFile = File(audioDir, safeName)
                                if (targetFile.canonicalPath.startsWith(audioDirCanonical + File.separator)) {
                                    if (!targetFile.exists() || targetFile.length() == 0L) {
                                        targetFile.outputStream().use { os ->
                                            var read: Int
                                            while (zis.read(buffer).also { read = it } != -1) {
                                                os.write(buffer, 0, read)
                                            }
                                            os.flush()
                                        }
                                        extractedAudios++
                                    }
                                }
                            }
                        }
                    }

                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        } catch (e: Throwable) {
            e.printStackTrace()
            if (extractedJson == null) {
                try {
                    val rawStr = zipFile.readText(Charsets.UTF_8).trim()
                    if (rawStr.startsWith("{") || rawStr.startsWith("[")) {
                        extractedJson = rawStr
                    }
                } catch (_: Exception) {}
            }
        }

        ExtractedSyncData(
            jsonString = extractedJson,
            audiosExtractedCount = extractedAudios
        )
    }

    suspend fun extractSyncZip(context: Context, zipBytes: ByteArray): ExtractedSyncData = withContext(Dispatchers.IO) {
        val tempFile = File(context.cacheDir, "temp_sync_import.zip")
        try {
            tempFile.writeBytes(zipBytes)
            extractSyncZipFile(context, tempFile)
        } finally {
            try { tempFile.delete() } catch (_: Exception) {}
        }
    }
}
