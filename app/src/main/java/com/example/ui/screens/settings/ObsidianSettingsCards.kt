package com.example.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Composable
internal fun ObsidianVaultCard(
    language: String,
    folderUri: String?,
    isLinked: Boolean,
    strokeWidth: Dp,
    borderColor: Color,
    isEInk: Boolean,
    accentColor: Color = PrimaryViolet,
    onPickFolder: () -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val iconTint = palette.accentLuminous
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
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderSpecial,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = tr(language, "Daily Notes Vault", "Daily Notes საქაღალდე", "每日笔记 Vault", "Daily Notes Vault", "Coffre Daily Notes"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = if (isLinked) palette.successBg else palette.elevatedBg,
                    border = BorderStroke(
                        1.dp,
                        when {
                            isLinked && isEInk -> emeraldEInk
                            isLinked -> SuccessGreen.copy(alpha = 0.45f)
                            else -> palette.border
                        }
                    ),
                    shape = FrequencyShapes.ChipShape
                ) {
                    Text(
                        text = if (isLinked) {
                            tr(language, "Aktiv", "აქტიური", "已启用", "Active", "Actif")
                        } else {
                            tr(language, "Inaktiv", "არააქტიური", "未启用", "Inactive", "Inactif")
                        },
                        fontFamily = FrequencyDisplayFontFamily,
                        color = when {
                            isLinked && isEInk -> emeraldEInk
                            isLinked -> SuccessGreen
                            else -> palette.mutedMeta
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (!isLinked) {
                Text(
                    text = tr(
                        language,
                        "Wähle deinen lokalen Obsidian Daily-Notes-Ordner aus. Alle Änderungen bleiben 100 % lokal auf deinem Gerät.",
                        "აირჩიეთ Obsidian-ის ლოკალური საქაღალდე.",
                        "请选择本地 Obsidian Daily Notes 文件夹。所有写入均 100% 本地完成。",
                        "Select your local Obsidian Daily Notes folder. Everything stays 100% local on your device.",
                        "Sélectionnez votre dossier local Obsidian Daily Notes. Tout reste 100 % local."
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedMeta
                )
            }

            Surface(
                color = if (isLinked) palette.successBg else palette.elevatedBg,
                shape = FrequencyShapes.ControlShape,
                border = BorderStroke(
                    width = strokeWidth.coerceAtMost(1.25.dp),
                    color = if (isLinked) (if (isEInk) emeraldEInk else SuccessGreen.copy(alpha = 0.4f)) else borderColor
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isLinked) Icons.Default.CheckCircle else Icons.Default.FolderOff,
                        contentDescription = null,
                        tint = when {
                            isLinked && isEInk -> emeraldEInk
                            isLinked -> SuccessGreen
                            else -> palette.mutedMeta
                        },
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (folderUri.isNullOrBlank()) {
                            tr(language, "Noch kein Ordner ausgewählt", "საქაღალდე არ არის არჩეული", "尚未选择文件夹", "No folder selected yet", "Aucun dossier sélectionné")
                        } else {
                            val decoded = try { java.net.URLDecoder.decode(folderUri, "UTF-8") } catch (_: Exception) { folderUri }
                            decoded.substringAfterLast(":").substringAfterLast("/")
                        },
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (isLinked) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isLinked) TextPrimary else palette.mutedMeta,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (isLinked) {
                FrequencySecondaryButton(
                    text = tr(language, "Ordner ändern", "საქაღალდის შეცვლა", "更改文件夹", "Change Folder", "Changer de dossier"),
                    onClick = onPickFolder,
                    accentColor = accentColor,
                    iconVector = Icons.Default.FolderOpen,
                    iconTint = iconTint,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "obsidian_vault_folder_button"
                )
            } else {
                FrequencyPrimaryButton(
                    text = tr(language, "Ordner auswählen", "საქაღალდის არჩევა", "选择文件夹", "Select Folder", "Choisir le dossier"),
                    onClick = onPickFolder,
                    accentColor = accentColor,
                    iconVector = Icons.Default.FolderOpen,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "obsidian_vault_folder_button"
                )
            }
        }
    }
}

@Composable
internal fun ObsidianSyncActionCard(
    language: String,
    isLinked: Boolean,
    isEInk: Boolean,
    strokeWidth: Dp,
    borderColor: Color,
    lastSyncInfo: Triple<Long, String?, String?>,
    isEveningSyncEnabled: Boolean,
    onEveningSyncToggle: (Boolean) -> Unit,
    selectedTargetDate: LocalDate,
    onOpenDatePicker: () -> Unit,
    isSyncing: Boolean,
    batchProgressText: String?,
    statusMessage: String?,
    isStatusError: Boolean,
    accentColor: Color = PrimaryViolet,
    onSyncToday: () -> Unit,
    onSyncSelectedDate: () -> Unit,
    onSyncLast30Days: () -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val effectiveAccent = accentColor
    val iconTint = palette.accentLuminous
    val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White

    val switchColors = frequencySwitchColors(effectiveAccent)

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
                    Icon(Icons.Default.Sync, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
                    Text(
                        text = tr(language, "Synchronisation", "სინქრონიზაცია", "同步", "Synchronization", "Synchronisation"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                val (lastTime, _, _) = lastSyncInfo
                if (lastTime > 0L) {
                    val timeStr = remember(lastTime) { SimpleDateFormat("dd.MM., HH:mm", Locale.getDefault()).format(Date(lastTime)) }
                    Surface(
                        color = palette.elevatedBg,
                        border = BorderStroke(1.dp, palette.border),
                        shape = FrequencyShapes.ChipShape
                    ) {
                        Text(
                            text = timeStr,
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.mutedMeta,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEveningSyncToggle(!isEveningSyncEnabled) }
                    .padding(vertical = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                ) {
                    Text(
                        text = tr(language, "Abendlicher Auto-Sync (22:30 Uhr)", "საღამოს ავტო-სინქი (22:30)", "晚间自动同步 (22:30)", "Evening Auto-Sync (22:30)", "Synchro auto du soir (22h30)"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = tr(language, "Schreibt täglich automatisch deinen Rückblick in die Notiz.", "ყოველდღე 22:30-ზე წერს მიმოხილვას.", "每天 22:30 自动将当日进度写入笔记。", "Automatically writes your daily review every evening.", "Écrit automatiquement votre bilan chaque soir."),
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedMeta
                    )
                }
                Switch(
                    checked = isEveningSyncEnabled,
                    onCheckedChange = onEveningSyncToggle,
                    colors = switchColors
                )
            }

            HorizontalDivider(color = palette.borderSubtle)

            if (!isLinked) {
                Surface(
                    color = palette.elevatedBg,
                    shape = FrequencyShapes.ControlShape,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = palette.mutedMeta, modifier = Modifier.size(18.dp))
                        Text(
                            text = tr(
                                language,
                                "Bitte verknüpfe zuerst oben deinen Vault-Ordner, um Notizen zu synchronisieren.",
                                "სინქრონიზაციისთვის ჯერ აირჩიეთ საქაღალდე ზემოთ.",
                                "请先在上方关联 Obsidian 文件夹后再执行同步。",
                                "Please link your vault folder above first to sync notes.",
                                "Veuillez d'abord lier votre dossier ci-dessus pour synchroniser."
                            ),
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedMeta
                        )
                    }
                }
            }

            FrequencyPrimaryButton(
                text = tr(language, "Heute synchronisieren", "დღევანდელი სინქი", "立即同步今日", "Sync Today", "Synchroniser aujourd'hui"),
                onClick = onSyncToday,
                enabled = isLinked && !isSyncing,
                isLoading = isSyncing && batchProgressText == null,
                iconVector = Icons.Default.Today,
                accentColor = accentColor,
                modifier = Modifier.fillMaxWidth(),
                testTag = "obsidian_sync_today_button"
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(FrequencyShapes.ControlShape)
                        .background(palette.elevatedBg)
                        .border(1.dp, borderColor, FrequencyShapes.ControlShape)
                        .clickable(enabled = isLinked && !isSyncing, onClick = onOpenDatePicker)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = if (isLinked) iconTint else palette.mutedMeta,
                        modifier = Modifier.size(16.dp)
                    )
                    Column {
                        Text(
                            text = tr(language, "Datum", "თარიღი", "日期", "Date", "Date"),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.mutedMeta
                        )
                        Text(
                            text = selectedTargetDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1
                        )
                    }
                }

                FrequencySecondaryButton(
                    text = tr(language, "Syncen", "სინქი", "同步该日", "Sync Date", "Synchroniser"),
                    onClick = onSyncSelectedDate,
                    enabled = isLinked && !isSyncing,
                    accentColor = accentColor,
                    iconVector = Icons.Default.Sync,
                    iconTint = if (isLinked) iconTint else palette.mutedMeta,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    testTag = "obsidian_sync_date_button"
                )
            }

            FrequencySecondaryButton(
                text = if (isSyncing && batchProgressText != null) {
                    tr(
                        language,
                        "Synchronisiere ($batchProgressText)...",
                        "სინქრონიზაცია ($batchProgressText)...",
                        "正在同步 ($batchProgressText)...",
                        "Syncing ($batchProgressText)...",
                        "Synchronisation ($batchProgressText)..."
                    )
                } else {
                    tr(language, "Letzte 30 Tage synchronisieren", "ბოლო 30 დღის სინქრონიზაცია", "同步过去 30 天", "Sync Last 30 Days", "Synchroniser les 30 derniers jours")
                },
                onClick = onSyncLast30Days,
                enabled = isLinked && !isSyncing,
                isLoading = isSyncing && batchProgressText != null,
                accentColor = accentColor,
                iconVector = Icons.Default.History,
                iconTint = if (isLinked) iconTint else palette.mutedMeta,
                modifier = Modifier.fillMaxWidth(),
                testTag = "obsidian_sync_30days_button"
            )

            AnimatedVisibility(visible = statusMessage != null) {
                val msg = statusMessage ?: ""
                val tint = if (isStatusError) FailedRed else if (isEInk) Color(0xFF047857) else SuccessGreen
                val bgTint = if (isStatusError) palette.failedBg else palette.successBg
                Surface(
                    color = bgTint,
                    shape = FrequencyShapes.ControlShape,
                    border = BorderStroke(1.dp, if (isEInk) tint.copy(alpha = 0.72f) else tint.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isStatusError) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = msg,
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = tint,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
