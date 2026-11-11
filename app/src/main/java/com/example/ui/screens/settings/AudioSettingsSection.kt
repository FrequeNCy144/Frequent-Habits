package com.example.ui.screens.settings

import android.content.Context
import android.media.MediaPlayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.components.AudioSoundscapeManager
import com.example.ui.theme.*
import com.frequent.habits.R
import java.io.File

fun LazyListScope.audioSettingsSection(
    language: String,
    importedAudios: List<File>,
    onImportAudioClick: () -> Unit,
    onDeleteAudio: (File) -> Unit,
    onAudiosChanged: () -> Unit,
    // Optional compatibility parameters
    selectedAudioFile: File? = null,
    onShowAudioDialog: (() -> Unit)? = null,
    onSelectAudio: ((File?) -> Unit)? = null
) {
    item {
        AudioSettingsHeader(
            language = language,
            totalCount = importedAudios.size,
            onImportAudioClick = onImportAudioClick
        )
    }

    item {
        AudioLibraryContent(
            language = language,
            importedAudios = importedAudios,
            onImportAudioClick = onImportAudioClick,
            onDeleteAudio = onDeleteAudio,
            onAudiosChanged = onAudiosChanged
        )
    }
}

@Composable
private fun AudioSettingsHeader(
    language: String,
    totalCount: Int,
    onImportAudioClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AppBorder, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PrimaryViolet.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LibraryMusic,
                            contentDescription = null,
                            tint = PrimaryViolet,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = tr(language, "Audio & Klangwelten", "აუდიო ბიბლიოთეკა", "音频与白噪音", "Audio & Soundscapes"),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (totalCount == 1) {
                                tr(language, "1 Audiodatei importiert", "1 აუდიო", "1 个音频文件", "1 audio file imported")
                            } else {
                                tr(language, "$totalCount Audiodateien importiert", "$totalCount აუდიო", "$totalCount 个音频文件", "$totalCount audio files imported")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                // Top Add Button
                Button(
                    onClick = onImportAudioClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add audio",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr(language, "Hinzufügen", "დამატება", "添加", "Add"),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Text(
                text = tr(
                    language,
                    "Importierte Sounds werden dauerhaft im privaten Speicher der App gesichert. Du kannst sie jederzeit anhören, exportieren oder in deinen Gewohnheits-Timern verwenden.",
                    "იმპორტირებული აუდიო ინახება აპში.",
                    "导入的音频将安全保存在应用程序内部存储中。你可以随时试听、导出或在计时器中使用。",
                    "Imported audio files remain securely stored inside the app. You can preview, export, or assign them to habit timers at any time."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun AudioLibraryContent(
    language: String,
    importedAudios: List<File>,
    onImportAudioClick: () -> Unit,
    onDeleteAudio: (File) -> Unit,
    onAudiosChanged: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    var searchQuery by remember { mutableStateOf("") }
    var previewPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var previewFile by remember { mutableStateOf<File?>(null) }

    var fileToRename by remember { mutableStateOf<File?>(null) }
    var renameText by remember { mutableStateOf("") }

    var fileToDelete by remember { mutableStateOf<File?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            try {
                previewPlayer?.stop()
                previewPlayer?.release()
                previewPlayer = null
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val filteredAudios = remember(importedAudios, searchQuery) {
        if (searchQuery.isBlank()) {
            importedAudios
        } else {
            val q = searchQuery.trim().lowercase()
            importedAudios.filter { it.nameWithoutExtension.lowercase().contains(q) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = tr(language, "Sounds durchsuchen...", "ხმების ძებნა...", "搜索音频...", "Search sounds..."),
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = AppCard,
                unfocusedContainerColor = AppCard,
                focusedBorderColor = PrimaryViolet,
                unfocusedBorderColor = AppBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
        )

        // List or Empty States
        if (importedAudios.isEmpty()) {
            EmptyAudiosCard(language = language, onImportAudioClick = onImportAudioClick)
        } else if (filteredAudios.isEmpty()) {
            NoSearchResultsCard(language = language, query = searchQuery, onResetQuery = { searchQuery = "" })
        } else {
            filteredAudios.forEach { file ->
                val isPlaying = previewPlayer != null && previewPlayer?.isPlaying == true && previewFile?.absolutePath == file.absolutePath

                AudioItemCard(
                    language = language,
                    file = file,
                    isPlaying = isPlaying,
                    onTogglePlay = {
                        try {
                            if (isPlaying) {
                                previewPlayer?.stop()
                                previewPlayer?.release()
                                previewPlayer = null
                                previewFile = null
                            } else {
                                previewPlayer?.stop()
                                previewPlayer?.release()
                                val mp = MediaPlayer()
                                mp.setDataSource(file.absolutePath)
                                mp.isLooping = true
                                mp.prepare()
                                mp.start()
                                previewPlayer = mp
                                previewFile = file
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            previewPlayer = null
                            previewFile = null
                        }
                    },
                    onExport = {
                        val success = AudioSoundscapeManager.downloadAudioFile(context, file)
                        val msg = if (success) {
                            tr(language, "Audio in Downloads gespeichert", "აუდიო შენახულია ჩამოტვირთვებში", "音频已保存到下载目录", "Audio saved to Downloads")
                        } else {
                            tr(language, "Download fehlgeschlagen", "ჩამოტვირთვა ვერ მოხერხდა", "下载失败", "Download failed")
                        }
                        android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                    },
                    onRename = {
                        fileToRename = file
                        renameText = file.nameWithoutExtension
                    },
                    onDelete = {
                        fileToDelete = file
                    }
                )
            }
        }
    }

    // Rename Dialog
    fileToRename?.let { file ->
        AlertDialog(
            onDismissRequest = { fileToRename = null },
            title = {
                Text(
                    text = tr(language, "Sound umbenennen", "აუდიოს სახელის შეცვლა", "重命名音频", "Rename Sound"),
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    label = { Text(tr(language, "Name", "სახელი", "名称", "Name")) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryViolet,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val renamed = AudioSoundscapeManager.renameAudioFile(context, file, renameText)
                        if (renamed != null) {
                            onAudiosChanged()
                        }
                        fileToRename = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet)
                ) {
                    Text(tr(language, "Speichern", "შენახვა", "保存", "Save"), color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { fileToRename = null }) {
                    Text(tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel"), color = TextSecondary)
                }
            },
            containerColor = AppCard
        )
    }

    // Delete Confirmation Dialog
    fileToDelete?.let { file ->
        AlertDialog(
            onDismissRequest = { fileToDelete = null },
            title = {
                Text(
                    text = tr(language, "Sound löschen?", "წავშალოთ ხმა?", "删除音频？", "Delete Sound?"),
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = tr(
                        language,
                        "Möchtest du '${file.nameWithoutExtension}' wirklich aus der App löschen?",
                        "დარწმუნებული ხართ, რომ გსურთ წაშლა?",
                        "你确定要从应用中删除 '${file.nameWithoutExtension}' 吗？",
                        "Do you really want to delete '${file.nameWithoutExtension}' from the app?"
                    ),
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (previewFile?.absolutePath == file.absolutePath) {
                            try {
                                previewPlayer?.stop()
                                previewPlayer?.release()
                                previewPlayer = null
                                previewFile = null
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                        onDeleteAudio(file)
                        fileToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FailedRed)
                ) {
                    Text(tr(language, "Löschen", "წაშლა", "删除", "Delete"), color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { fileToDelete = null }) {
                    Text(tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel"), color = TextSecondary)
                }
            },
            containerColor = AppCard
        )
    }
}

