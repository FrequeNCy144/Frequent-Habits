package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BackupArchiveHelper
import com.example.tr
import com.example.ui.HabitsViewModel
import com.example.ui.clearSyncStatus
import com.example.ui.theme.*

internal fun isBackupSyncError(status: String?): Boolean {
    if (status.isNullOrBlank()) return false
    return status.startsWith("Fehler") ||
        status.startsWith("Error") ||
        status.startsWith("Restore failed") ||
        status.startsWith("Échec") ||
        status.startsWith("Erreur") ||
        status.startsWith("შეცდომა") ||
        status.startsWith("ეს არის SQLite") ||
        status.startsWith("არასწორი") ||
        status.startsWith("არჩეული") ||
        status.startsWith("სარეზერვო ფაილი დაზიანებულია") ||
        status.startsWith("错误") ||
        status.startsWith("恢复失败") ||
        status.startsWith("这是") ||
        status.startsWith("所选") ||
        status.startsWith("无效") ||
        status.startsWith("备份文件已损坏") ||
        status.startsWith("Dies ist eine") ||
        status.startsWith("Ungültige") ||
        status.startsWith("Invalid") ||
        status.startsWith("This is a SQLite") ||
        status.startsWith("The selected") ||
        status.startsWith("The backup") ||
        status.startsWith("Die ausgewählte") ||
        status.startsWith("Die Backup-Datei") ||
        status.startsWith("Ceci est une") ||
        status.startsWith("Format de sauvegarde") ||
        status.startsWith("Le fichier") ||
        status.startsWith("Fichier") ||
        status.startsWith("Zu wenig") ||
        status.startsWith("Not enough") ||
        status.startsWith("არასაკმარისი") ||
        status.startsWith("მეხსიერება") ||
        status.startsWith("სარეზერვო ფაილი ძალიან") ||
        status.startsWith("内存") ||
        status.startsWith("备份文件过大") ||
        status.startsWith("Mémoire")
}

fun LazyListScope.localBackupSettingsSubpage(
    language: String,
    autoBackupFolderUri: String?,
    lastBackupTime: String,
    onPickFolder: () -> Unit,
    onManualBackup: () -> Unit,
    onPickRestoreFile: () -> Unit,
    onExportBackupFile: () -> Unit,
    onShareBackup: () -> Unit,
    viewModel: HabitsViewModel
) {
    // Card 1: Automatisches Ordner-Backup & Status
    item {
        val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
        val isEInk = LocalEInkMode.current
        val strokeWidth = if (isEInk) 1.5.dp else 1.dp
        val borderColor = if (isEInk) Color(0xFF111115) else AppBorder
        val isBackupActive = !autoBackupFolderUri.isNullOrBlank()

        Card(
            colors = CardDefaults.cardColors(containerColor = AppCard),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(strokeWidth, borderColor, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        Icon(
                            imageVector = Icons.Default.Backup,
                            contentDescription = null,
                            tint = PrimaryViolet,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = tr(language, "Automatisches Ordner-Backup", "ავტომატური სარეზერვო ასლი", "自动文件夹备份", "Automatic Folder Backup", "Sauvegarde automatique"),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        color = if (isBackupActive) SuccessGreen.copy(alpha = 0.15f) else ProgressTrack,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isBackupActive) {
                                tr(language, "Aktiv", "აქტიური", "已启用", "Active", "Actif")
                            } else {
                                tr(language, "Inaktiv", "არააქტიური", "未启用", "Inactive", "Inactif")
                            },
                            color = if (isBackupActive) SuccessGreen else TextSecondary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = tr(
                        language,
                        "Wähle einen lokalen Ordner aus. Die App erstellt dort täglich automatisch ein Backup (die letzten 3 Versionen werden behalten).",
                        "აირჩიეთ საქაღალდე ყოველდღიური ავტომატური სარეზერვო ასლებისთვის (ინახება ბოლო 3 ვერსია).",
                        "选择一个本地文件夹。应用将每天自动保存备份（保留最近 3 天版本）。",
                        "Select a local folder. The app automatically saves daily backups there (retaining the latest 3 versions).",
                        "Sélectionnez un dossier local pour les sauvegardes quotidiennes automatiques (3 dernières versions conservées)."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ProgressTrack)
                        .padding(10.dp)
                ) {
                    Text(
                        text = if (autoBackupFolderUri.isNullOrEmpty()) {
                            tr(language, "Kein Ordner ausgewählt", "საქაღალდე არ არის არჩეული", "未选择文件夹", "No folder selected", "Aucun dossier sélectionné")
                        } else {
                            autoBackupFolderUri
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (autoBackupFolderUri.isNullOrEmpty()) ErrorRed else SuccessGreen,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (lastBackupTime.isNotBlank()) {
                    Text(
                        text = tr(language, "Letztes Backup: $lastBackupTime", "ბოლო ასლი: $lastBackupTime", "上次备份：$lastBackupTime", "Last backup: $lastBackupTime", "Dernière sauvegarde : $lastBackupTime"),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onPickFolder,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr(language, "Ordner wählen", "არჩევა", "选择文件夹", "Select Folder", "Dossier"), color = Color.White, maxLines = 1)
                    }

                    Button(
                        onClick = onManualBackup,
                        enabled = isBackupActive,
                        colors = ButtonDefaults.buttonColors(containerColor = ProgressTrack),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp), tint = if (isBackupActive) TextPrimary else TextSecondary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr(language, "Jetzt sichern", "შენახვა", "立即备份", "Backup Now", "Sauvegarder"), color = if (isBackupActive) TextPrimary else TextSecondary, maxLines = 1)
                    }
                }

                if (syncStatus != null) {
                    val isErr = isBackupSyncError(syncStatus)
                    Text(
                        text = syncStatus ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isErr) ErrorRed else SuccessGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { viewModel.clearSyncStatus() }
                    )
                }
            }
        }
    }

    // Card 2: Manuelles Exportieren & Einspielen
    item {
        val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
        val isEInk = LocalEInkMode.current
        val strokeWidth = if (isEInk) 1.5.dp else 1.dp
        val borderColor = if (isEInk) Color(0xFF111115) else AppBorder

        Card(
            colors = CardDefaults.cardColors(containerColor = AppCard),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(strokeWidth, borderColor, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Restore, contentDescription = null, tint = PrimaryViolet, modifier = Modifier.size(20.dp))
                    Text(
                        text = tr(language, "Manuelles Backup & Einspielen", "ხელით მართვა და აღდგენა", "手动导出与恢复", "Manual Export & Restore", "Export et restauration manuels"),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onPickRestoreFile,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tr(language, "Backup einspielen (Wiederherstellen)", "ასლის აღდგენა", "从文件恢复备份", "Restore Backup from File", "Restaurer une sauvegarde"), color = Color.White)
                }

                if (syncStatus != null) {
                    val isErr = isBackupSyncError(syncStatus)
                    val tint = if (isErr) ErrorRed else SuccessGreen
                    Surface(
                        color = tint.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.clearSyncStatus() }
                    ) {
                        Text(
                            text = syncStatus ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = tint,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onExportBackupFile,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp), tint = TextPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr(language, "Herunterladen", "ჩამოტვირთვა", "下载", "Download", "Télécharger"), color = TextPrimary)
                    }

                    OutlinedButton(
                        onClick = onShareBackup,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp), tint = TextPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr(language, "Teilen", "გაზიარება", "分享", "Share", "Partager"), color = TextPrimary)
                    }
                }

                HorizontalDivider(
                    color = borderColor.copy(alpha = if (isEInk) 0.45f else 0.5f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                val context = LocalContext.current
                var includeAudios by remember(syncStatus) {
                    mutableStateOf(BackupArchiveHelper.isIncludeAudiosInBackup(context))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = tr(
                                language,
                                "Audiodateien (Soundscapes) mitsichern",
                                "აუდიო ფაილების (Soundscapes) ჩართვა",
                                "备份中包含音频文件 (Soundscapes)",
                                "Include audio files (soundscapes)",
                                "Inclure les fichiers audio (soundscapes)"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = tr(
                                language,
                                "Standardmäßig aus: Gewohnheiten & Einstellungen sichern blitzschnell (~50 KB) ohne große Audio-Dateien.",
                                "ნაგულისხმევად გამორთულია: მონაცემები სწრაფად ინახება (~50 KB) დიდი აუდიო ფაილების გარეშე.",
                                "默认关闭：仅备份习惯与设置（约 50 KB），快速且不易超出内存限制。",
                                "Off by default: habits & settings back up fast (~50 KB) without large audio files.",
                                "Désactivé par défaut : sauvegarde rapide (~50 Ko) sans gros fichiers audio."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = includeAudios,
                        onCheckedChange = { checked ->
                            includeAudios = checked
                            BackupArchiveHelper.setIncludeAudiosInBackup(context, checked)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = PrimaryViolet,
                            uncheckedThumbColor = if (isEInk) Color(0xFF111115) else TextSecondary,
                            uncheckedTrackColor = ProgressTrack,
                            uncheckedBorderColor = borderColor
                        ),
                        modifier = Modifier.testTag("backup_include_audios_switch")
                    )
                }
            }
        }
    }
}
