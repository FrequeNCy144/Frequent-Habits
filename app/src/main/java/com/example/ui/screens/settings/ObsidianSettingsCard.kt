package com.example.ui.screens.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppDatabase
import com.example.data.obsidian.ObsidianDailyNotesManager
import com.example.data.obsidian.ObsidianMarkdownFormatter
import com.example.data.obsidian.ObsidianSyncResult
import com.example.tr
import com.example.ui.HabitsViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Composable
fun ObsidianSettingsCard(
    viewModel: HabitsViewModel,
    language: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var folderUri by remember { mutableStateOf(ObsidianDailyNotesManager.getFolderUri(context)) }
    var dateFormat by remember { mutableStateOf(ObsidianDailyNotesManager.getDateFormat(context)) }
    var isEveningSyncEnabled by remember { mutableStateOf(ObsidianDailyNotesManager.isEveningSyncEnabled(context)) }
    var lastSyncInfo by remember { mutableStateOf(ObsidianDailyNotesManager.getLastSyncInfo(context)) }
    var isSyncing by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            try {
                val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(uri, takeFlags)
                ObsidianDailyNotesManager.setFolderUri(context, uri.toString())
                folderUri = uri.toString()
                statusMessage = tr(
                    language,
                    "Obsidian-Ordner erfolgreich verknüpft!",
                    "Obsidian-ის საქაღალდე დაკავშირებულია!",
                    "Obsidian 文件夹已成功关联！",
                    "Obsidian folder linked successfully!",
                    "Dossier Obsidian lié avec succès !"
                )
            } catch (e: Exception) {
                statusMessage = "Fehler: ${e.message}"
            }
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AppBorder, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color(0xFF8B5CF6).copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = "Obsidian",
                        tint = Color(0xFF8B5CF6),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Obsidian Daily Notes",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(
                            language,
                            "Tagesrückblick & Checklisten automatisch einspeisen",
                            "დღის მიმოხილვის ავტომატური სინქრონიზაცია",
                            "自动同步每日回顾与待办清单",
                            "Auto-sync daily habit reviews into notes",
                            "Synchroniser automatiquement le bilan dans les notes"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Folder path display / selection
            Text(
                text = tr(language, "Daily Notes Ordner:", "Daily Notes საქაღალდე:", "每日笔记文件夹：", "Daily Notes Folder:", "Dossier Daily Notes :"),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ProgressTrack)
                    .clickable { folderPickerLauncher.launch(null) }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (folderUri.isNullOrBlank()) {
                            tr(language, "Ordner auswählen (z. B. Vault/Daily Notes/)", "აირჩიეთ საქაღალდე", "选择文件夹 (如 Vault/Daily Notes/)", "Select folder (e.g. Vault/Daily Notes/)", "Sélectionner le dossier")
                        } else {
                            val decoded = try { java.net.URLDecoder.decode(folderUri, "UTF-8") } catch (e: Exception) { folderUri ?: "" }
                            decoded.substringAfterLast(":").substringAfterLast("/")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (folderUri.isNullOrBlank()) TextSecondary else TextPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "Select Folder",
                        tint = PrimaryViolet,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Date Format Preset Selector
            Text(
                text = tr(language, "Dateinamen-Format:", "თარიღის ფორმატი:", "文件名日期格式：", "File Date Format:", "Format de date du fichier :"),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val presets = listOf("yyyy-MM-dd" to "YYYY-MM-DD", "dd.MM.yyyy" to "DD.MM.YYYY", "yyyyMMdd" to "YYYYMMDD")
                presets.forEach { (formatKey, label) ->
                    val isSelected = dateFormat == formatKey
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            dateFormat = formatKey
                            ObsidianDailyNotesManager.setDateFormat(context, formatKey)
                        },
                        label = {
                            Text(text = label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryViolet.copy(alpha = 0.2f),
                            selectedLabelColor = PrimaryViolet
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Evening Sync Toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(language, "Abendlicher Rückblick-Sync", "საღამოს სინქრონიზაცია", "晚间回顾自动同步", "Evening Review Sync", "Synchronisation du soir"),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = tr(
                            language,
                            "Schreibt täglich um 22:30 Uhr automatisch den Rückblick in die Notiz.",
                            "ყოველდღე 22:30-ზე ავტომატურად წერს დღის მიმოხილვას.",
                            "每天 22:30 自动将全天回顾写入该日笔记。",
                            "Automatically writes review to note daily at 22:30.",
                            "Écrit automatiquement le bilan dans la note à 22h30."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Switch(
                    checked = isEveningSyncEnabled,
                    onCheckedChange = { checked ->
                        isEveningSyncEnabled = checked
                        ObsidianDailyNotesManager.setEveningSyncEnabled(context, checked)
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons (Gestern eintragen, Heute eintragen)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = {
                        if (folderUri.isNullOrBlank()) {
                            statusMessage = tr(language, "Bitte zuerst einen Ordner wählen!", "გთხოვთ ჯერ აირჩიოთ საქაღალდე!", "请先选择文件夹！", "Please select a folder first!", "Veuillez d'abord choisir un dossier !")
                            return@OutlinedButton
                        }
                        scope.launch {
                            isSyncing = true
                            val res = ObsidianDailyNotesManager.syncYesterday(context, language)
                            isSyncing = false
                            lastSyncInfo = ObsidianDailyNotesManager.getLastSyncInfo(context)
                            statusMessage = when (res) {
                                is ObsidianSyncResult.Success -> tr(language, "Gestrige Notiz '${res.fileName}' aktualisiert! ✅", "გუშინდელი ჩანაწერი განახლდა! ✅", "昨日笔记 '${res.fileName}' 已更新！✅", "Yesterday's note '${res.fileName}' updated! ✅", "Note d'hier '${res.fileName}' mise à jour ! ✅")
                                is ObsidianSyncResult.Error -> res.message
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    enabled = !isSyncing
                ) {
                    Text(
                        text = tr(language, "Gestern eintragen", "გუშინდელი", "写入昨日", "Sync Yesterday", "Inscrire hier"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = {
                        if (folderUri.isNullOrBlank()) {
                            statusMessage = tr(language, "Bitte zuerst einen Ordner wählen!", "გთხოვთ ჯერ აირჩიოთ საქაღალდე!", "请先选择文件夹！", "Please select a folder first!", "Veuillez d'abord choisir un dossier !")
                            return@Button
                        }
                        scope.launch {
                            isSyncing = true
                            val res = ObsidianDailyNotesManager.syncToday(context, language)
                            isSyncing = false
                            lastSyncInfo = ObsidianDailyNotesManager.getLastSyncInfo(context)
                            statusMessage = when (res) {
                                is ObsidianSyncResult.Success -> tr(language, "Heutige Notiz '${res.fileName}' aktualisiert! ✅", "დღევანდელი ჩანაწერი განახლდა! ✅", "今日笔记 '${res.fileName}' 已更新！✅", "Today's note '${res.fileName}' updated! ✅", "Note d'aujourd'hui '${res.fileName}' mise à jour ! ✅")
                                is ObsidianSyncResult.Error -> res.message
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                    shape = RoundedCornerShape(10.dp),
                    enabled = !isSyncing
                ) {
                    Text(
                        text = tr(language, "Heute eintragen", "დღევანდელი", "写入今日", "Sync Today", "Inscrire aujourd'hui"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Actions: Copy Markdown / Share
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val db = AppDatabase.getDatabase(context)
                            val allHabits = withContext(Dispatchers.IO) { db.habitDao().getAllHabitsRaw() }
                            val today = LocalDate.now()
                            val dateStr = today.format(DateTimeFormatter.ISO_LOCAL_DATE)
                            val logs = withContext(Dispatchers.IO) { db.habitDao().getLogsForDateRaw(dateStr) }

                            val md = ObsidianMarkdownFormatter.formatDayMarkdown(
                                date = today,
                                habits = allHabits,
                                logs = logs,
                                lang = language
                            )

                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Obsidian Daily Habits", md)
                            clipboard.setPrimaryClip(clip)

                            Toast.makeText(
                                context,
                                tr(language, "Markdown in die Zwischenablage kopiert! 📋", "Markdown კოპირებულია! 📋", "Markdown 已复制到剪贴板！📋", "Markdown copied to clipboard! 📋", "Markdown copié dans le presse-papiers ! 📋"),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = tr(language, "Kopieren", "კოპირება", "复制", "Copy", "Copier"),
                        fontSize = 12.sp
                    )
                }

                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val db = AppDatabase.getDatabase(context)
                            val allHabits = withContext(Dispatchers.IO) { db.habitDao().getAllHabitsRaw() }
                            val today = LocalDate.now()
                            val dateStr = today.format(DateTimeFormatter.ISO_LOCAL_DATE)
                            val logs = withContext(Dispatchers.IO) { db.habitDao().getLogsForDateRaw(dateStr) }

                            val md = ObsidianMarkdownFormatter.formatDayMarkdown(
                                date = today,
                                habits = allHabits,
                                logs = logs,
                                lang = language
                            )

                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Obsidian Daily Habits ($dateStr)")
                                putExtra(Intent.EXTRA_TEXT, md)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Obsidian Markdown teilen"))
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = tr(language, "Teilen", "გაზიარება", "分享", "Share", "Partager"),
                        fontSize = 12.sp
                    )
                }
            }

            // Status message
            if (statusMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = statusMessage ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (statusMessage?.contains("Fehler", ignoreCase = true) == true || statusMessage?.contains("Error", ignoreCase = true) == true) FailedRed else SuccessGreen,
                    fontWeight = FontWeight.Medium
                )
            }

            // Last Sync info footer
            val (lastTime, lastDate, lastStatus) = lastSyncInfo
            if (lastTime > 0L) {
                Spacer(modifier = Modifier.height(8.dp))
                val timeStr = remember(lastTime) {
                    SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(lastTime))
                }
                Text(
                    text = tr(
                        language,
                        "Letzter Sync: $timeStr ($lastDate)",
                        "ბოლო სინქრონიზაცია: $timeStr ($lastDate)",
                        "上次同步：$timeStr ($lastDate)",
                        "Last sync: $timeStr ($lastDate)",
                        "Dernière synchronisation : $timeStr ($lastDate)"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}
