package com.example.ui.screens.settings

import android.media.MediaPlayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.tr
import com.example.ui.components.AudioSoundscapeManager
import com.example.ui.theme.*
import java.io.File

fun LazyListScope.audioSettingsSection(
    language: String,
    importedAudios: List<File>,
    accentColor: Color = PrimaryViolet,
    onImportAudioClick: () -> Unit,
    onDeleteAudio: (File) -> Unit,
    onAudiosChanged: () -> Unit
) {
    item {
        AudioSettingsHeader(
            language = language,
            totalCount = importedAudios.size,
            accentColor = accentColor,
            onImportAudioClick = onImportAudioClick
        )
    }

    item {
        AudioLibraryContent(
            language = language,
            importedAudios = importedAudios,
            accentColor = accentColor,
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
    accentColor: Color = PrimaryViolet,
    onImportAudioClick: () -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val iconTint = palette.accentLuminous

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(effectiveAccent.copy(alpha = 0.16f))
                            .border(
                                width = if (isEInk) 1.25.dp else 1.dp,
                                color = effectiveAccent.copy(alpha = if (isEInk) 0.70f else 0.45f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LibraryMusic,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.padding(end = 8.dp)) {
                        Text(
                            text = tr(language, "Audio & Klangwelten", "აუდიო ბიბლიოთეკა", "音频与白噪音", "Audio & Soundscapes", "Audio et ambiances"),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (totalCount == 1) {
                                tr(language, "1 Audiodatei importiert", "1 აუდიო", "1 个音频文件", "1 audio file imported", "1 fichier audio importé")
                            } else {
                                tr(language, "$totalCount Audiodateien importiert", "$totalCount აუდიო", "$totalCount 个音频文件", "$totalCount audio files imported", "$totalCount fichiers audio importés")
                            },
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedMeta
                        )
                    }
                }

                // Top Add Button
                FrequencyPrimaryButton(
                    text = tr(language, "Hinzufügen", "დამატება", "添加", "Add", "Ajouter"),
                    onClick = onImportAudioClick,
                    accentColor = accentColor,
                    iconVector = Icons.Default.Add,
                    fontSize = 13.sp,
                    minHeight = 44.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            Text(
                text = tr(
                    language,
                    "Importierte Sounds werden dauerhaft im privaten Speicher der App gesichert. Du kannst sie jederzeit anhören, exportieren oder in deinen Gewohnheits-Timern verwenden.",
                    "იმპორტირებული აუდიო ინახება აპში. შეგიძლიათ მოუსმინოთ ან გამოიყენოთ ტაიმერებში.",
                    "导入的音频将安全保存在应用程序内部存储中。你可以随时试听、导出或在计时器中使用。",
                    "Imported audio files remain securely stored inside the app. You can preview, export, or assign them to habit timers at any time.",
                    "Les fichiers audio importés sont stockés en toute sécurité dans l'application. Vous pouvez les écouter, les exporter ou les utiliser dans vos minuteurs."
                ),
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedMeta,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun AudioLibraryContent(
    language: String,
    importedAudios: List<File>,
    accentColor: Color = PrimaryViolet,
    onImportAudioClick: () -> Unit,
    onDeleteAudio: (File) -> Unit,
    onAudiosChanged: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val palette = rememberFrequencyPalette(accentColor)
    val effectiveAccent = accentColor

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
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FrequencyBodyFontFamily),
            placeholder = {
                Text(
                    text = tr(language, "Sounds durchsuchen...", "ხმების ძებნა...", "搜索音频...", "Search sounds...", "Rechercher des sons..."),
                    fontFamily = FrequencyBodyFontFamily,
                    color = palette.mutedMeta,
                    fontSize = 14.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = palette.mutedMeta,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search",
                            tint = TextPrimary.copy(alpha = 0.82f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            singleLine = true,
            shape = FrequencyShapes.InputShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = palette.inputBg,
                unfocusedContainerColor = palette.inputBg,
                focusedBorderColor = effectiveAccent,
                unfocusedBorderColor = palette.border,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = effectiveAccent
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
        )

        // List or Empty States
        if (importedAudios.isEmpty()) {
            EmptyAudiosCard(
                language = language,
                accentColor = accentColor,
                onImportAudioClick = onImportAudioClick
            )
        } else if (filteredAudios.isEmpty()) {
            NoSearchResultsCard(
                language = language,
                query = searchQuery,
                accentColor = accentColor,
                onResetQuery = { searchQuery = "" }
            )
        } else {
            filteredAudios.forEach { file ->
                val isPlaying = previewPlayer != null && previewPlayer?.isPlaying == true && previewFile?.absolutePath == file.absolutePath

                AudioItemCard(
                    language = language,
                    file = file,
                    isPlaying = isPlaying,
                    accentColor = accentColor,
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
                            tr(language, "Audio in Downloads gespeichert", "აუდიო შენახულია ჩამოტვირთვებში", "音频已保存到下载目录", "Audio saved to Downloads", "Audio enregistré dans Téléchargements")
                        } else {
                            tr(language, "Download fehlgeschlagen", "ჩამოტვირთვა ვერ მოხერხდა", "下载失败", "Download failed", "Échec du téléchargement")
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
        Dialog(onDismissRequest = { fileToRename = null }) {
            FrequencyDialogSurface(
                accentColor = accentColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = tr(language, "Sound umbenennen", "აუდიოს სახელის შეცვლა", "重命名音频", "Rename Sound", "Renommer le son"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    OutlinedTextField(
                        value = renameText,
                        onValueChange = { renameText = it },
                        singleLine = true,
                        shape = FrequencyShapes.InputShape,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FrequencyBodyFontFamily),
                        label = {
                            Text(
                                text = tr(language, "Name", "სახელი", "名称", "Name", "Nom"),
                                fontFamily = FrequencyBodyFontFamily
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = palette.inputBg,
                            unfocusedContainerColor = palette.inputBg,
                            focusedBorderColor = effectiveAccent,
                            unfocusedBorderColor = palette.border,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = effectiveAccent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    FrequencyDialogButtons(
                        dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                        confirmText = tr(language, "Speichern", "შენახვა", "保存", "Save", "Enregistrer"),
                        onDismiss = { fileToRename = null },
                        onConfirm = {
                            val renamed = AudioSoundscapeManager.renameAudioFile(context, file, renameText)
                            if (renamed != null) {
                                onAudiosChanged()
                            }
                            fileToRename = null
                        },
                        accentColor = accentColor
                    )
                }
            }
        }
    }

    // Delete Confirmation Dialog
    fileToDelete?.let { file ->
        Dialog(onDismissRequest = { fileToDelete = null }) {
            FrequencyDialogSurface(
                accentColor = accentColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = tr(language, "Sound löschen?", "წავშალოთ ხმა?", "删除音频？", "Delete Sound?", "Supprimer le son ?"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = tr(
                            language,
                            "Möchtest du '${file.nameWithoutExtension}' wirklich aus der App löschen?",
                            "დარწმუნებული ხართ, რომ გსურთ წაშლა?",
                            "你确定要从应用中删除 '${file.nameWithoutExtension}' 吗？",
                            "Do you really want to delete '${file.nameWithoutExtension}' from the app?",
                            "Voulez-vous vraiment supprimer « ${file.nameWithoutExtension} » de l'application ?"
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.mutedMeta
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FrequencyDialogButtons(
                        dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                        confirmText = tr(language, "Löschen", "წაშლა", "删除", "Delete", "Supprimer"),
                        onDismiss = { fileToDelete = null },
                        onConfirm = {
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
                        accentColor = accentColor,
                        confirmContainerColor = FailedRed
                    )
                }
            }
        }
    }
}

