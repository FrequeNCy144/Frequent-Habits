package com.example.ui.screens.settings

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.theme.*

fun LazyListScope.dataBackupSettingsSection(
    language: String,
    autoBackupFolderUri: String?,
    isWebDavConfigured: Boolean = false,
    syncStatus: String? = null,
    onClearSyncStatus: () -> Unit = {},
    onShowArchivedList: () -> Unit,
    onPickCsvFile: () -> Unit,
    onOpenWebDav: () -> Unit,
    onOpenObsidian: () -> Unit,
    onOpenBackup: () -> Unit,
    onShowWipeDialog: () -> Unit
) {
    if (!syncStatus.isNullOrBlank()) {
        item {
            val isError = isBackupSyncError(syncStatus)
            val tintColor = if (isError) ErrorRed else SuccessGreen
            Card(
                colors = CardDefaults.cardColors(containerColor = tintColor.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, tintColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .clickable { onClearSyncStatus() }
            ) {
                Text(
                    text = syncStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = tintColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }

    // Card 1: Archivierte Gewohnheiten (kompakt, nur 1 Icon)
    item {
        val isEInk = LocalEInkMode.current
        val strokeWidth = if (isEInk) 1.5.dp else 1.dp
        val borderColor = if (isEInk) Color(0xFF111115) else AppBorder

        Card(
            colors = CardDefaults.cardColors(containerColor = AppCard),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(strokeWidth, borderColor, RoundedCornerShape(20.dp))
                .clickable(onClick = onShowArchivedList)
                .testTag("open_archive_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Inbox,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = tr(language, "Archivierte Gewohnheiten", "დაარქივებული ჩვევები", "已归档习惯", "Archived Habits", "Habitudes archivées"),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tr(language, "Inaktive Gewohnheiten ansehen & reaktivieren", "პაუზაზე მყოფი ჩვევების ნახვა", "查看并重新启用已暂停的习惯", "View & reactivate suspended habits", "Voir et réactiver les habitudes"),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    // Card 2: Loop Habit Tracker Import (CSV / ZIP / DB)
    item {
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
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.UploadFile,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = tr(language, "Loop Habit Tracker Import", "Loop Habit Tracker იმპორტი", "Loop Habit Tracker 导入", "Loop Habit Tracker Import", "Import Loop Habit Tracker"),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = tr(
                        language,
                        "Importiere deine Historie direkt als ZIP, CSV oder Loop-Datenbank (.db) aus Loop Habit Tracker bzw. HabitBuilder – inklusive anpassbarer Ziele.",
                        "დააიმპორტეთ ისტორია Loop Habit Tracker-იდან ან HabitBuilder-იდან (ZIP / CSV / DB).",
                        "直接从 Loop Habit Tracker 或 HabitBuilder 导入完整历史记录（ZIP / CSV / DB），支持导入前调整目标。",
                        "Import your full history directly via ZIP, CSV, or Loop database (.db) from Loop Habit Tracker or HabitBuilder — with editable goals.",
                        "Importez tout votre historique (ZIP, CSV ou base .db) depuis Loop Habit Tracker ou HabitBuilder avec objectifs modifiables."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onPickCsvFile,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(language, "CSV / ZIP / DB importieren", "CSV / ZIP / DB იმპორტი", "导入 CSV / ZIP / DB", "Import CSV / ZIP / DB", "Importer CSV / ZIP / DB"),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    // Card 3: WebDAV Cloud-Synchronisation
    item {
        WebDavSyncSettingsCard(
            lang = language,
            isConfigured = isWebDavConfigured,
            onOpenConfig = onOpenWebDav
        )
    }

    // Card 4: Obsidian Daily Notes Integration
    item {
        ObsidianSettingsCard(
            language = language,
            onOpenConfig = onOpenObsidian
        )
    }

    // Card 5: Backup & Wiederherstellung (einheitlich mit Aktiv-Plakette & Button)
    item {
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
            Column(modifier = Modifier.padding(16.dp)) {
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
                            text = tr(language, "Backup & Wiederherstellung", "სარეზერვო ასლი და აღდგენა", "备份与恢复", "Backup & Restore", "Sauvegarde & restauration"),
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

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = tr(
                        language,
                        "Erstellt automatisch tägliche lokale Sicherungen in einem gewählten Ordner oder erlaubt manuelles Exportieren und Wiederherstellen.",
                        "ქმნის ავტომატურ ლოკალურ სარეზერვო ასლებს არჩეულ საქაღალდეში ან გაძლევთ ხელით ექსპორტის საშუალებას.",
                        "在指定文件夹自动创建每日本地备份，或随时手动导出与恢复数据。",
                        "Automatically saves daily local backups to a chosen folder or lets you manually export and restore.",
                        "Crée automatiquement des sauvegardes locales quotidiennes ou permet d'exporter et restaurer manuellement."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onOpenBackup,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("setup_backup_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(
                            language,
                            "Backup einrichten & verwalten",
                            "სარეზერვო ასლის მართვა",
                            "配置与管理备份",
                            "Configure & Manage Backup",
                            "Configurer et gérer la sauvegarde"
                        ),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    // Card 6: Gefahrenbereich
    item {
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
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(20.dp))
                    Text(
                        text = tr(language, "Gefahrenbereich", "საშიში ზონა", "危险区域", "Danger Zone", "Zone de danger"),
                        style = MaterialTheme.typography.titleMedium,
                        color = ErrorRed,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = tr(language, "Hiermit werden alle Gewohnheiten unwiderruflich gelöscht.", "ყველა ჩვევა და ისტორია სამუდამოდ წაიშლება.", "此操作将永久删除所有习惯与历史记录。", "This permanently deletes all habits and tracking history.", "Supprime définitivement toutes les habitudes et l'historique."),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Button(
                    onClick = { onShowWipeDialog() },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr(language, "Alles löschen", "ყველაფრის წაშლა", "清空所有数据", "Wipe All Data", "Tout supprimer"), color = Color.White)
                }
            }
        }
    }
}
