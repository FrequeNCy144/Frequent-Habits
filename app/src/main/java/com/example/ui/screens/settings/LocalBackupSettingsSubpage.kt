package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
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
    accentColor: Color = PrimaryViolet,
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
        val palette = rememberFrequencyPalette(accentColor)
        val isEInk = palette.isEInk
        val effectiveAccent = accentColor
        val iconTint = palette.accentLuminous
        val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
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
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = tr(language, "Automatisches Ordner-Backup", "ავტომატური სარეზერვო ასლი", "自动文件夹备份", "Automatic Folder Backup", "Sauvegarde automatique"),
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

                Text(
                    text = tr(
                        language,
                        "Wähle einen lokalen Ordner aus. Die App erstellt dort täglich automatisch ein Backup (die letzten 3 Versionen werden behalten).",
                        "აირჩიეთ საქაღალდე ყოველდღიური ავტომატური სარეზერვო ასლებისთვის (ინახება ბოლო 3 ვერსია).",
                        "选择一个本地文件夹。应用将每天自动保存备份（保留最近 3 天版本）。",
                        "Select a local folder. The app automatically saves daily backups there (retaining the latest 3 versions).",
                        "Sélectionnez un dossier local pour les sauvegardes quotidiennes automatiques (3 dernières versions conservées)."
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedMeta
                )

                Surface(
                    color = palette.elevatedBg,
                    shape = FrequencyShapes.ControlShape,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (autoBackupFolderUri.isNullOrEmpty()) {
                            tr(language, "Kein Ordner ausgewählt", "საქაღალდე არ არის არჩეული", "未选择文件夹", "No folder selected", "Aucun dossier sélectionné")
                        } else {
                            autoBackupFolderUri
                        },
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = when {
                            autoBackupFolderUri.isNullOrEmpty() -> ErrorRed
                            isEInk -> emeraldEInk
                            else -> SuccessGreen
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                if (lastBackupTime.isNotBlank()) {
                    Text(
                        text = tr(language, "Letztes Backup: $lastBackupTime", "ბოლო ასლი: $lastBackupTime", "上次备份：$lastBackupTime", "Last backup: $lastBackupTime", "Dernière sauvegarde : $lastBackupTime"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FrequencyPrimaryButton(
                        text = tr(language, "Ordner wählen", "არჩევა", "选择文件夹", "Select Folder", "Dossier"),
                        onClick = onPickFolder,
                        accentColor = accentColor,
                        iconVector = Icons.Default.Folder,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                        modifier = Modifier.weight(1f)
                    )

                    FrequencySecondaryButton(
                        text = tr(language, "Jetzt sichern", "შენახვა", "立即备份", "Backup Now", "Sauvegarder"),
                        onClick = onManualBackup,
                        accentColor = accentColor,
                        enabled = isBackupActive,
                        iconVector = Icons.Default.Backup,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (syncStatus != null) {
                    val isErr = isBackupSyncError(syncStatus)
                    Text(
                        text = syncStatus ?: "",
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = when {
                            isErr -> ErrorRed
                            isEInk -> Color(0xFF047857)
                            else -> SuccessGreen
                        },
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
        val palette = rememberFrequencyPalette(accentColor)
        val isEInk = palette.isEInk
        val effectiveAccent = accentColor
        val iconTint = palette.accentLuminous
        val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.HeroCardShape
                )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Restore, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
                    Text(
                        text = tr(language, "Manuelles Backup & Einspielen", "ხელით მართვა და აღდგენა", "手动导出与恢复", "Manual Export & Restore", "Export et restauration manuels"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                FrequencyPrimaryButton(
                    text = tr(language, "Backup einspielen (Wiederherstellen)", "ასლის აღდგენა", "从文件恢复备份", "Restore Backup from File", "Restaurer une sauvegarde"),
                    onClick = onPickRestoreFile,
                    accentColor = accentColor,
                    iconVector = Icons.Default.Restore,
                    modifier = Modifier.fillMaxWidth()
                )

                if (syncStatus != null) {
                    val isErr = isBackupSyncError(syncStatus)
                    val tint = when {
                        isErr -> ErrorRed
                        isEInk -> Color(0xFF047857)
                        else -> SuccessGreen
                    }
                    Surface(
                        color = tint.copy(alpha = 0.12f),
                        shape = FrequencyShapes.ControlShape,
                        border = BorderStroke(1.dp, if (isEInk) tint.copy(alpha = 0.72f) else tint.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.clearSyncStatus() }
                    ) {
                        Text(
                            text = syncStatus ?: "",
                            fontFamily = FrequencyDisplayFontFamily,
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
                    FrequencySecondaryButton(
                        text = tr(language, "Herunterladen", "ჩამოტვირთვა", "下载", "Download", "Télécharger"),
                        onClick = onExportBackupFile,
                        accentColor = accentColor,
                        iconVector = Icons.Default.Download,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                        modifier = Modifier.weight(1f)
                    )

                    FrequencySecondaryButton(
                        text = tr(language, "Teilen", "გაზიარება", "分享", "Share", "Partager"),
                        onClick = onShareBackup,
                        accentColor = accentColor,
                        iconVector = Icons.Default.Share,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(
                    color = palette.borderSubtle,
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
                            fontFamily = FrequencyDisplayFontFamily,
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
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedMeta
                        )
                    }
                    Switch(
                        checked = includeAudios,
                        onCheckedChange = { checked ->
                            includeAudios = checked
                            BackupArchiveHelper.setIncludeAudiosInBackup(context, checked)
                        },
                        colors = frequencySwitchColors(effectiveAccent),
                        modifier = Modifier.testTag("backup_include_audios_switch")
                    )
                }
            }
        }
    }
}
