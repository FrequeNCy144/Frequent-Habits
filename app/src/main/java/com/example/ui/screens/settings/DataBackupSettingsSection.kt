package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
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
    accentColor: Color = PrimaryViolet,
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
            val palette = rememberFrequencyPalette(accentColor)
            val isEInk = palette.isEInk
            val isError = isBackupSyncError(syncStatus)
            val tintColor = when {
                isError -> ErrorRed
                isEInk -> Color(0xFF047857)
                else -> SuccessGreen
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .frequencyCardSurface(
                        palette = palette,
                        shape = FrequencyShapes.CardShape,
                        accentTint = tintColor,
                        tintStrength = 0.14f,
                        borderColor = if (isEInk) tintColor.copy(alpha = 0.72f) else tintColor.copy(alpha = 0.45f)
                    )
                    .clickable { onClearSyncStatus() }
            ) {
                Text(
                    text = syncStatus,
                    fontFamily = FrequencyDisplayFontFamily,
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
        val palette = rememberFrequencyPalette(accentColor)
        val iconTint = palette.accentLuminous

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.HeroCardShape
                )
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
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = tr(language, "Archivierte Gewohnheiten", "დაარქივებული ჩვევები", "已归档习惯", "Archived Habits", "Habitudes archivées"),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tr(language, "Inaktive Gewohnheiten ansehen & reaktivieren", "პაუზაზე მყოფი ჩვევების ნახვა", "查看并重新启用已暂停的习惯", "View & reactivate suspended habits", "Voir et réactiver les habitudes"),
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedMeta
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = palette.mutedMeta,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    // Card 2: Loop Habit Tracker Import (CSV / ZIP / DB)
    item {
        val palette = rememberFrequencyPalette(accentColor)
        val iconTint = palette.accentLuminous

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.HeroCardShape
                )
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
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = tr(language, "Loop Habit Tracker Import", "Loop Habit Tracker იმპორტი", "Loop Habit Tracker 导入", "Loop Habit Tracker Import", "Import Loop Habit Tracker"),
                        fontFamily = FrequencyDisplayFontFamily,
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
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedMeta
                )

                Spacer(modifier = Modifier.height(14.dp))

                FrequencyPrimaryButton(
                    text = tr(language, "CSV / ZIP / DB importieren", "CSV / ZIP / DB იმპორტი", "导入 CSV / ZIP / DB", "Import CSV / ZIP / DB", "Importer CSV / ZIP / DB"),
                    onClick = onPickCsvFile,
                    accentColor = accentColor,
                    iconVector = Icons.Default.UploadFile,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // Card 3: WebDAV Cloud-Synchronisation
    item {
        WebDavSyncSettingsCard(
            lang = language,
            isConfigured = isWebDavConfigured,
            accentColor = accentColor,
            onOpenConfig = onOpenWebDav
        )
    }

    // Card 4: Obsidian Daily Notes Integration
    item {
        ObsidianSettingsCard(
            language = language,
            accentColor = accentColor,
            onOpenConfig = onOpenObsidian
        )
    }

    // Card 5: Backup & Wiederherstellung (einheitlich mit Aktiv-Plakette & Button)
    item {
        val palette = rememberFrequencyPalette(accentColor)
        val isEInk = palette.isEInk
        val iconTint = palette.accentLuminous
        val isBackupActive = !autoBackupFolderUri.isNullOrBlank()
        val emeraldEInk = Color(0xFF047857)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.HeroCardShape
                )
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
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = tr(language, "Backup & Wiederherstellung", "სარეზერვო ასლი და აღდგენა", "备份与恢复", "Backup & Restore", "Sauvegarde & restauration"),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        color = when {
                            isBackupActive -> palette.successBg
                            else -> palette.elevatedBg
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isBackupActive && isEInk -> emeraldEInk
                                isBackupActive -> SuccessGreen.copy(alpha = 0.45f)
                                else -> palette.border
                            }
                        ),
                        shape = FrequencyShapes.ChipShape
                    ) {
                        Text(
                            text = if (isBackupActive) {
                                tr(language, "Aktiv", "აქტიური", "已启用", "Active", "Actif")
                            } else {
                                tr(language, "Inaktiv", "არააქტიური", "未启用", "Inactive", "Inactif")
                            },
                            fontFamily = FrequencyDisplayFontFamily,
                            color = when {
                                isBackupActive && isEInk -> emeraldEInk
                                isBackupActive -> SuccessGreen
                                else -> palette.mutedMeta
                            },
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
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedMeta
                )

                Spacer(modifier = Modifier.height(14.dp))

                FrequencyPrimaryButton(
                    text = tr(
                        language,
                        "Backup einrichten & verwalten",
                        "სარეზერვო ასლის მართვა",
                        "配置与管理备份",
                        "Configure & Manage Backup",
                        "Configurer et gérer la sauvegarde"
                    ),
                    onClick = onOpenBackup,
                    accentColor = accentColor,
                    iconVector = Icons.Default.Settings,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "setup_backup_button"
                )
            }
        }
    }

    // Card 6: Gefahrenbereich
    item {
        val palette = rememberFrequencyPalette(accentColor)
        val isEInk = palette.isEInk
        val dangerTint = ErrorRed

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.HeroCardShape,
                    accentTint = ErrorRed,
                    tintStrength = 0.05f,
                    borderColor = ErrorRed.copy(alpha = if (isEInk) 0.72f else 0.35f)
                )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, tint = dangerTint, modifier = Modifier.size(20.dp))
                    Text(
                        text = tr(language, "Gefahrenbereich", "საშიში ზონა", "危险区域", "Danger Zone", "Zone de danger"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = dangerTint,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = tr(language, "Hiermit werden alle Gewohnheiten unwiderruflich gelöscht.", "ყველა ჩვევა და ისტორია სამუდამოდ წაიშლება.", "此操作将永久删除所有习惯与历史记录。", "This permanently deletes all habits and tracking history.", "Supprime définitivement toutes les habitudes et l'historique."),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedMeta,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                FrequencyPrimaryButton(
                    text = tr(language, "Alles löschen", "ყველაფრის წაშლა", "清空所有数据", "Wipe All Data", "Tout supprimer"),
                    onClick = { onShowWipeDialog() },
                    accentColor = accentColor,
                    containerColor = ErrorRed,
                    contentColor = Color.White,
                    iconVector = Icons.Default.DeleteForever,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
