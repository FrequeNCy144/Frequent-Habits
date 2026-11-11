package com.example.ui.components
import com.frequent.habits.R

import androidx.compose.ui.res.painterResource

import android.content.Context
import android.media.MediaPlayer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.ClearFocusOnKeyboardDismiss
import com.example.ui.theme.*
import com.example.tr
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioSoundscapeDialog(
    language: String,
    importedAudios: List<File>,
    selectedAudioFile: File?,
    onSelectAudio: (File?) -> Unit,
    onDeleteAudioClick: (File) -> Unit,
    onDismiss: () -> Unit,
    onImportAudioClick: (() -> Unit)? = null,
    onAudiosChanged: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    ClearFocusOnKeyboardDismiss()

    var searchQuery by remember { mutableStateOf("") }
    var isSearchFocused by remember { mutableStateOf(false) }
    var previewFile by remember { mutableStateOf<File?>(null) }
    var previewPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var fileToRename by remember { mutableStateOf<File?>(null) }
    var renameText by remember { mutableStateOf("") }

    if (isSearchFocused) {
        BackHandler {
            focusManager.clearFocus()
            keyboardController?.hide()
        }
    }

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
        importedAudios.filter { file ->
            searchQuery.isBlank() || file.name.contains(searchQuery, ignoreCase = true)
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = {
            try {
                previewPlayer?.stop()
                previewPlayer?.release()
                previewPlayer = null
            } catch (e: Exception) {
                e.printStackTrace()
            }
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = AppCard,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { StandardSheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PrimaryViolet.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_music),
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(language, "Fokus-Audio Bibliothek", "აუდიო ბგერების ფოკუსირება", "专注背景白噪音", "Focus Audio Soundscapes"),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(language, "Sound auswählen & verwalten", "აირჩიეთ და მართეთ ხმები", "选择与管理声音", "Select & manage sounds"),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                if (onImportAudioClick != null) {
                    IconButton(
                        onClick = onImportAudioClick,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PrimaryViolet.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Import Audio",
                            tint = PrimaryViolet,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ClearFocusOnKeyboardDismiss()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = {
                            focusManager.clearFocus(force = true)
                            keyboardController?.hide()
                        })
                    },
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Search Field
                AppTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholderText = tr(language, "Sound suchen...", "ხმის ძებნა...", "搜索白噪音...", "Search sound..."),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(22.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextSecondary, modifier = Modifier.size(20.dp))
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus(force = true); keyboardController?.hide() }),
                    modifier = Modifier
                        .heightIn(min = 54.dp)
                        .onFocusChanged { isSearchFocused = it.isFocused },
                    singleLine = true,
                    containerColor = AppBg,
                    testTag = "sound_search_query"
                )

                // Info Banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppBg, RoundedCornerShape(12.dp))
                        .border(1.dp, AppBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = PrimaryViolet, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(language, "Eigene Sounds laufen während des Timers im Loop.", "მორგებული ხმები მეორდება ტაიმერის დროს.", "自定义白噪音将在计时期间循环播放。", "Custom audio will loop continuously during focus timers."),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                // Audio list
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Mute / None option
                    item {
                        Surface(
                            onClick = {
                                onSelectAudio(null)
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selectedAudioFile == null) PrimaryViolet.copy(alpha = 0.15f) else AppBg,
                            border = BorderStroke(1.dp, if (selectedAudioFile == null) PrimaryViolet else AppBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(ProgressTrack, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(painter = painterResource(id = R.drawable.ic_volume_off), contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = tr(language, "Kein Sound (Stumm)", "ხმა არ არის (დადუმებული)", "静音（已静音）", "No Sound (Muted)"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary,
                                            fontWeight = if (selectedAudioFile == null) FontWeight.Bold else FontWeight.Medium
                                        )
                                        Text(
                                            text = tr(language, "Fokus-Timer läuft lautlos", "ტაიმერი მუშაობს ჩუმად", "专注计时静音运行", "Focus timer runs silently"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                RadioButton(
                                    selected = selectedAudioFile == null,
                                    onClick = { onSelectAudio(null) },
                                    colors = RadioButtonDefaults.colors(selectedColor = PrimaryViolet)
                                )
                            }
                        }
                    }

                    if (filteredAudios.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(painter = painterResource(id = R.drawable.ic_volume_off), contentDescription = null, tint = TextSecondary.copy(alpha = 0.5f), modifier = Modifier.size(36.dp))
                                Text(
                                    text = tr(language, "Noch keine eigenen Sounds importiert.", "მორგებული ხმები ჯერ არ არის იმპორტირებული.", "尚未导入任何自定义声音。", "No custom sounds imported yet."),
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    } else {
                        items(filteredAudios, key = { it.absolutePath }) { file ->
                            val isSelected = selectedAudioFile?.absolutePath == file.absolutePath
                            val isPreviewing = previewFile?.absolutePath == file.absolutePath

                            Surface(
                                onClick = {
                                    onSelectAudio(file)
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) PrimaryViolet.copy(alpha = 0.15f) else AppBg,
                                border = BorderStroke(1.dp, if (isSelected) PrimaryViolet else AppBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        // Preview Play/Pause button
                                        IconButton(
                                            onClick = {
                                                if (isPreviewing) {
                                                    try {
                                                        previewPlayer?.stop()
                                                        previewPlayer?.release()
                                                        previewPlayer = null
                                                        previewFile = null
                                                    } catch (e: Exception) {
                                                        e.printStackTrace()
                                                    }
                                                } else {
                                                    try {
                                                        previewPlayer?.stop()
                                                        previewPlayer?.release()
                                                        val mp = MediaPlayer().apply {
                                                            setDataSource(file.absolutePath)
                                                            isLooping = true
                                                            prepare()
                                                            start()
                                                        }
                                                        previewPlayer = mp
                                                        previewFile = file
                                                    } catch (e: Exception) {
                                                        e.printStackTrace()
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(if (isPreviewing) SuccessGreen else PrimaryViolet, CircleShape)
                                        ) {
                                            Icon(
                                                painter = if (isPreviewing) painterResource(id = R.drawable.ic_pause) else painterResource(id = R.drawable.ic_play_arrow),
                                                contentDescription = "Preview",
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = file.nameWithoutExtension,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextPrimary,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        // Download Button
                                        IconButton(
                                            onClick = {
                                                val success = AudioSoundscapeManager.downloadAudioFile(context, file)
                                                val msg = if (success) {
                                                    tr(language, "Audio in Downloads gespeichert", "აუდიო შენახულია ჩამოტვირთვებში", "音频已保存到下载目录", "Audio saved to Downloads")
                                                } else {
                                                    tr(language, "Download fehlgeschlagen", "ჩამოტვირთვა ვერ მოხერხდა", "下载失败", "Download failed")
                                                }
                                                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "Download audio",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        // Rename File Button
                                        IconButton(
                                            onClick = {
                                                fileToRename = file
                                                renameText = file.nameWithoutExtension
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Rename audio",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        // Delete File Button
                                        IconButton(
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
                                                onDeleteAudioClick(file)
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete audio",
                                                tint = ErrorRed.copy(alpha = 0.7f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { onSelectAudio(file) },
                                            colors = RadioButtonDefaults.colors(selectedColor = PrimaryViolet)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (onImportAudioClick != null) {
                        OutlinedButton(
                            onClick = onImportAudioClick,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, PrimaryViolet),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryViolet),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tr(language, "Audio importieren", "აუდიოს იმპორტი", "导入音频", "Import Audio"),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Button(
                        onClick = {
                            try {
                                previewPlayer?.stop()
                                previewPlayer?.release()
                                previewPlayer = null
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(tr(language, "Fertig", "შესრულებულია", "完成", "Done"), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (fileToRename != null) {
        val targetFile = fileToRename!!
        AlertDialog(
            onDismissRequest = { fileToRename = null },
            containerColor = AppCard,
            title = {
                Text(
                    text = tr(language, "Audio umbenennen", "აუდიოს გადარქმევა", "重命名音频", "Rename Audio"),
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = tr(language, "Gib einen neuen Namen für die Audiodatei ein:", "შეიყვანეთ აუდიო ფაილის ახალი სახელი:", "输入音频文件的新名称：", "Enter a new name for the audio file:"),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    AppTextField(
                        value = renameText,
                        onValueChange = { renameText = it },
                        placeholderText = tr(language, "Neuer Name", "ახალი სახელი", "新名称", "New Name"),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val newFile = AudioSoundscapeManager.renameAudioFile(context, targetFile, renameText)
                        if (newFile != null) {
                            if (selectedAudioFile?.absolutePath == targetFile.absolutePath) {
                                onSelectAudio(newFile)
                            }
                            onAudiosChanged?.invoke()
                        }
                        fileToRename = null
                    }
                ) {
                    Text(
                        text = tr(language, "Speichern", "შენახვა", "保存", "Save"),
                        color = PrimaryViolet,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { fileToRename = null }) {
                    Text(
                        text = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel"),
                        color = TextSecondary
                    )
                }
            }
        )
    }
}
