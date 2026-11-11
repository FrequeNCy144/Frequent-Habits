package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.net.URLDecoder

object AudioSoundscapeManager {
    private const val PREFS_NAME = "audio_soundscape_prefs"
    private const val KEY_LAST_SELECTED_AUDIO = "last_selected_audio_filename"
    private const val KEY_RECENT_AUDIOS = "recent_audio_filenames"
    private const val PREFIX_CATEGORY = "sound_category_"

    val CATEGORIES = listOf(
        "Alle",
        "Natur & Wetter",
        "Fokus & Noise",
        "Ambiente & Ruhe",
        "Eigene Sounds"
    )

    fun getLastSelectedAudio(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LAST_SELECTED_AUDIO, "") ?: ""
    }

    fun getRecentAudios(context: Context): List<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_RECENT_AUDIOS, "") ?: ""
        if (raw.isEmpty()) return emptyList()
        return raw.split(";").filter { it.isNotEmpty() }
    }

    fun setLastSelectedAudio(context: Context, filename: String?) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LAST_SELECTED_AUDIO, filename ?: "").apply()
        if (!filename.isNullOrEmpty()) {
            val recents = getRecentAudios(context).toMutableList()
            recents.remove(filename)
            recents.add(0, filename)
            val trimmed = recents.take(3)
            prefs.edit().putString(KEY_RECENT_AUDIOS, trimmed.joinToString(";")).apply()
        }
    }

    fun getSoundCategory(context: Context, filename: String): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val stored = prefs.getString(PREFIX_CATEGORY + filename, null)
        if (!stored.isNullOrEmpty()) return stored

        val lower = filename.lowercase()
        return when {
            lower.contains("rain") || lower.contains("regen") || lower.contains("forest") || lower.contains("wald") ||
            lower.contains("ocean") || lower.contains("meer") || lower.contains("wind") || lower.contains("stream") || lower.contains("fluss") ||
            lower.contains("water") || lower.contains("wasser") || lower.contains("storm") -> "Natur & Wetter"

            lower.contains("binaural") || lower.contains("focus") || lower.contains("fokus") || lower.contains("white") ||
            lower.contains("noise") || lower.contains("alpha") || lower.contains("wave") || lower.contains("brown") || lower.contains("pink") -> "Fokus & Noise"

            lower.contains("meditation") || lower.contains("zen") || lower.contains("piano") || lower.contains("ambient") ||
            lower.contains("ruhe") || lower.contains("calm") || lower.contains("sleep") || lower.contains("relax") -> "Ambiente & Ruhe"

            else -> "Eigene Sounds"
        }
    }

    fun setSoundCategory(context: Context, filename: String, category: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(PREFIX_CATEGORY + filename, category).apply()
    }

    val SUPPORTED_EXTENSIONS = listOf("mp3", "m4a", "wav", "ogg", "aac", "flac", "opus", "wma", "webm")

    val AUDIO_MIME_TYPES = arrayOf(
        "audio/*",
        "application/ogg",
        "application/x-ogg",
        "application/octet-stream",
        "audio/mpeg",
        "audio/mp3",
        "audio/wav",
        "audio/x-wav",
        "audio/m4a",
        "audio/x-m4a",
        "audio/mp4",
        "audio/aac",
        "audio/flac",
        "audio/x-flac",
        "audio/opus",
        "audio/x-opus",
        "video/mp4",
        "*/*"
    )

    fun getAudioDirectory(context: Context): File {
        val dir = File(context.filesDir, "audios")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun listImportedAudios(context: Context): List<File> {
        val dir = getAudioDirectory(context)
        return dir.listFiles()?.filter {
            it.isFile && (it.extension.lowercase() in SUPPORTED_EXTENSIONS)
        }?.sortedBy { it.name } ?: emptyList()
    }

    fun importAudioFromUri(context: Context, uri: Uri): File? {
        try {
            val contentResolver = context.contentResolver
            var displayName: String? = null

            // 1. Safely query OpenableColumns.DISPLAY_NAME without failing on providers
            try {
                val projection = arrayOf(OpenableColumns.DISPLAY_NAME)
                contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1 && cursor.moveToFirst()) {
                        val n = cursor.getString(nameIndex)
                        if (!n.isNullOrBlank()) {
                            displayName = n.trim()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // Fallback display name from URI path if cursor didn't provide one
            if (displayName.isNullOrBlank()) {
                val lastSegment = uri.lastPathSegment
                if (!lastSegment.isNullOrBlank()) {
                    displayName = lastSegment.substringAfterLast("/").substringAfterLast(":")
                }
            }

            // Try decoding URL-encoded characters (e.g. My%20Song.mp3)
            if (!displayName.isNullOrBlank()) {
                try {
                    displayName = URLDecoder.decode(displayName, "UTF-8")
                } catch (e: Exception) {
                    // ignore
                }
            }

            // 2. Safely deduce MIME type
            var mimeType = ""
            try {
                mimeType = contentResolver.getType(uri)?.lowercase() ?: ""
            } catch (e: Exception) {
                e.printStackTrace()
            }

            val defaultExt = when {
                mimeType.contains("wav") -> "wav"
                mimeType.contains("ogg") -> "ogg"
                mimeType.contains("aac") -> "aac"
                mimeType.contains("flac") -> "flac"
                mimeType.contains("opus") -> "opus"
                mimeType.contains("m4a") || mimeType.contains("mp4") -> "m4a"
                mimeType.contains("wma") -> "wma"
                mimeType.contains("webm") -> "webm"
                else -> "mp3"
            }

            var baseName: String
            var extension: String

            if (displayName.isNullOrBlank()) {
                baseName = "audio_${System.currentTimeMillis()}"
                extension = defaultExt
            } else {
                val lastDot = displayName!!.lastIndexOf('.')
                if (lastDot > 0 && lastDot < displayName!!.length - 1) {
                    val rawExt = displayName!!.substring(lastDot + 1).lowercase().trim()
                    if (rawExt in SUPPORTED_EXTENSIONS) {
                        extension = rawExt
                        baseName = displayName!!.substring(0, lastDot)
                    } else if (mimeType.startsWith("audio/") || mimeType.contains("ogg") || mimeType.contains("mp4")) {
                        extension = defaultExt
                        baseName = displayName!!.substring(0, lastDot)
                    } else {
                        return null
                    }
                } else {
                    baseName = displayName!!
                    extension = defaultExt
                }
            }

            // Clean baseName of filesystem-invalid chars and leading dots
            baseName = baseName.replace("[/\\\\:*?\"<>|]".toRegex(), "_").trim().trimStart('.').trimEnd('.')
            if (baseName.isBlank()) {
                baseName = "audio_${System.currentTimeMillis()}"
            }

            val destDir = getAudioDirectory(context)
            var targetFile = File(destDir, "$baseName.$extension")
            var counter = 1
            while (targetFile.exists()) {
                targetFile = File(destDir, "${baseName}_$counter.$extension")
                counter++
            }

            // 3. Read input stream directly into target file
            contentResolver.openInputStream(uri)?.use { inputStream ->
                targetFile.outputStream().use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            } ?: return null

            if (targetFile.exists() && targetFile.length() > 0) {
                setLastSelectedAudio(context, targetFile.name)
                return targetFile
            } else {
                targetFile.delete()
                return null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun renameAudioFile(context: Context, file: File, newNameWithoutExtension: String): File? {
        val trimmed = newNameWithoutExtension.trim()
        if (trimmed.isEmpty()) return null
        val ext = file.extension
        val newFileName = if (ext.isNotEmpty()) "$trimmed.$ext" else trimmed
        val newFile = File(file.parentFile, newFileName)
        if (newFile.exists() && newFile.absolutePath != file.absolutePath) return null

        val success = file.renameTo(newFile)
        if (success) {
            val lastSelected = getLastSelectedAudio(context)
            if (lastSelected == file.name) {
                setLastSelectedAudio(context, newFile.name)
            }
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val oldCat = prefs.getString(PREFIX_CATEGORY + file.name, null)
            if (oldCat != null) {
                prefs.edit().remove(PREFIX_CATEGORY + file.name).putString(PREFIX_CATEGORY + newFile.name, oldCat).apply()
            }
            return newFile
        }
        return null
    }

    fun formatFileSize(bytes: Long): String {
        return when {
            bytes >= 1024 * 1024 -> "%.1f MB".format(bytes / (1024f * 1024f))
            bytes >= 1024 -> "${bytes / 1024} KB"
            else -> "$bytes B"
        }
    }

    fun formatDuration(durationMs: Int): String {
        if (durationMs <= 0) return "--:--"
        val totalSecs = durationMs / 1000
        val mins = totalSecs / 60
        val secs = totalSecs % 60
        return "%02d:%02d".format(mins, secs)
    }

    fun downloadAudioFile(context: Context, file: File): Boolean {
        try {
            val resolver = context.contentResolver
            val extension = file.extension.lowercase()
            val mimeType = when (extension) {
                "mp3" -> "audio/mpeg"
                "m4a", "aac" -> "audio/mp4"
                "wav" -> "audio/wav"
                "ogg" -> "audio/ogg"
                "flac" -> "audio/flac"
                "opus" -> "audio/opus"
                "webm" -> "audio/webm"
                else -> "audio/*"
            }
            val fileName = file.name

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                val contentValues = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(android.provider.MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS)
                    put(android.provider.MediaStore.MediaColumns.IS_PENDING, 1)
                }
                val uri = resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { out ->
                        file.inputStream().use { input ->
                            input.copyTo(out)
                        }
                    }
                    contentValues.clear()
                    contentValues.put(android.provider.MediaStore.MediaColumns.IS_PENDING, 0)
                    resolver.update(uri, contentValues, null, null)
                    return true
                }
            } else {
                @Suppress("DEPRECATION")
                val downloadsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
                if (!downloadsDir.exists()) downloadsDir.mkdirs()
                val destFile = File(downloadsDir, fileName)
                file.copyTo(destFile, overwrite = true)
                return true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return false
    }

    fun exportAudioFile(context: Context, file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "com.example.fileprovider",
                file
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                val mime = when (file.extension.lowercase()) {
                    "mp3" -> "audio/mpeg"
                    "m4a", "aac" -> "audio/mp4"
                    "wav" -> "audio/wav"
                    "ogg" -> "audio/ogg"
                    "flac" -> "audio/flac"
                    else -> "audio/*"
                }
                type = mime
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, file.name)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, "Audio exportieren: ${file.name}").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Export fehlgeschlagen: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}
