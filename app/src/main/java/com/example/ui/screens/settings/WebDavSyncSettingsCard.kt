package com.example.ui.screens.settings

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.sync.*
import com.example.tr
import com.example.ui.components.AppTextField
import com.example.ui.components.StandardSheetDragHandle
import com.example.ui.theme.*
import com.example.workers.WebDavPeriodicSyncWorker
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WebDavSyncSettingsCard(
    lang: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var showConfigSheet by remember { mutableStateOf(false) }
    var isConfigured by remember { mutableStateOf(WebDavSyncPreferences.isConfigured(context)) }
    var lastSyncTimestamp by remember { mutableStateOf(WebDavSyncPreferences.getLastSyncTimestamp(context)) }
    var lastSyncStatus by remember { mutableStateOf(WebDavSyncPreferences.getLastSyncStatus(context)) }
    var lastErrorLog by remember { mutableStateOf(WebDavSyncPreferences.getLastSyncErrorLog(context)) }
    var errorLogToShow by remember { mutableStateOf<String?>(null) }

    val isSyncing by WebDavSyncManager.isSyncing.collectAsState()

    fun refreshState() {
        isConfigured = WebDavSyncPreferences.isConfigured(context)
        lastSyncTimestamp = WebDavSyncPreferences.getLastSyncTimestamp(context)
        lastSyncStatus = WebDavSyncPreferences.getLastSyncStatus(context)
        lastErrorLog = WebDavSyncPreferences.getLastSyncErrorLog(context)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, AppBorder, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppCard)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Card Header: matching all other cards in DataBackupSettingsSection
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudSync,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = tr(lang, "WebDAV Cloud-Synchronisation", "WebDAV ღრუბლოვანი სინქრონიზაცია", "WebDAV 云端同步", "WebDAV Cloud Sync", "Synchronisation Cloud WebDAV"),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    color = if (isConfigured) PrimaryViolet.copy(alpha = 0.15f) else ProgressTrack,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isConfigured) {
                            tr(lang, "Aktiv", "აქტიური", "已启用", "Active", "Actif")
                        } else {
                            tr(lang, "Reiner Offline-Modus", "ოფლაინ რეჟიმი", "纯本地离线模式", "Offline Mode", "Mode hors ligne")
                        },
                        color = if (isConfigured) PrimaryViolet else TextSecondary,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = tr(lang, "Eigener Server (Nextcloud, NAS, ZIP-Merge)", "საკუთარი სერვერი (Nextcloud, NAS, ZIP-Merge)", "自建服务器 (Nextcloud、NAS、ZIP合并)", "Self-hosted server (Nextcloud, NAS, ZIP merge)", "Serveur personnel (Nextcloud, NAS, fusion ZIP)"),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (!isConfigured) {
                Text(
                    text = tr(
                        lang,
                        "Die App arbeitet 100% lokal und offline (kein Netzwerkverkehr). Optional kannst du deine Gewohnheiten über deinen eigenen WebDAV-Server (z.B. Nextcloud oder NAS) synchronisieren.",
                        "აპი მუშაობს 100% ლოკალურად და ოფლაინში. სურვილისამებრ შეგიძლიათ WebDAV-ით სინქრონიზაცია.",
                        "本应用默认 100% 本地离线运行，零后台网络请求。如需多端同步，可自愿配置 Nextcloud / NAS 等自建 WebDAV。",
                        "The app runs 100% locally and offline (no network traffic). Optionally sync habits across devices using your own WebDAV server (e.g. Nextcloud or NAS).",
                        "L'application fonctionne à 100% localement et hors ligne (aucun trafic réseau). Vous pouvez facultativement synchroniser via votre propre serveur WebDAV."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { showConfigSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("setup_webdav_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(lang, "WebDAV einrichten", "WebDAV-ის გამართვა", "配置 WebDAV", "Set up WebDAV", "Configurer WebDAV"),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                // Configured View
                val lastSyncFormatted = if (lastSyncTimestamp > 0) {
                    val sdf = SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale.getDefault())
                    sdf.format(Date(lastSyncTimestamp))
                } else {
                    tr(lang, "Noch nie", "არასდროს", "从未", "Never", "Jamais")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(lang, "Zuletzt erfolgreich synchronisiert:", "ბოლო წარმატებული სინქრონიზაცია:", "上次成功同步：", "Last successfully synced:", "Dernière synchro réussie :"),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = lastSyncFormatted,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        if (lastSyncStatus.isNotEmpty()) {
                            Text(
                                text = lastSyncStatus,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (lastSyncStatus.contains("Erfolgreich", ignoreCase = true) || lastSyncStatus.contains("OK", ignoreCase = true) || lastSyncStatus.contains("Success", ignoreCase = true)) {
                                    SuccessGreen
                                } else {
                                    FailedRed
                                },
                                maxLines = 1
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (!WebDavSyncManager.isNetworkAvailable(context)) {
                                val offlineMsg = tr(
                                    lang,
                                    "Offline (Flugmodus): Keine Internetverbindung vorhanden.",
                                    "ოფლაინ: ინტერნეტი არ არის",
                                    "离线 (飞行模式)：无网络连接。",
                                    "Offline (Airplane mode): No internet connection.",
                                    "Hors ligne : Aucune connexion Internet."
                                )
                                Toast.makeText(context, offlineMsg, Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            coroutineScope.launch {
                                val res = WebDavSyncManager.sync(context, force = true)
                                refreshState()
                                if (res !is SyncResult.Success) {
                                    val log = res.errorLog.ifBlank { WebDavSyncPreferences.getLastSyncErrorLog(context) }
                                    if (log.isNotBlank()) {
                                        errorLogToShow = log
                                    }
                                }
                                val toastMsg = when (res) {
                                    is SyncResult.Success -> tr(lang, "Erfolgreich synchronisiert! 🎉", "წარმატებით დასინქრონდა! 🎉", "同步成功！🎉", "Synced successfully! 🎉", "Synchronisé avec succès ! 🎉")
                                    is SyncResult.Offline -> tr(lang, "Offline: ${res.message}", "ოფლაინ: ${res.message}", "离线：${res.message}", "Offline: ${res.message}", "Hors ligne : ${res.message}")
                                    is SyncResult.AuthError -> tr(lang, "Anmeldefehler: Zugangsdaten prüfen", "ავტორიზაციის შეცდომა", "认证失败：请检查凭据", "Auth error: check credentials", "Erreur d'authentification")
                                    else -> tr(lang, "Synchronisationsfehler", "სინქრონიზაციის შეცდომა", "同步错误", "Sync error", "Erreur de synchronisation")
                                }
                                Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = !isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("sync_now_button")
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                        } else {
                            Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr(lang, "Jetzt syncen", "სინქრონიზაცია", "立即同步", "Sync now", "Synchroniser"),
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (lastErrorLog.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = { errorLogToShow = lastErrorLog },
                        modifier = Modifier.fillMaxWidth().testTag("view_error_log_button")
                    ) {
                        Icon(Icons.Default.BugReport, contentDescription = null, tint = FailedRed, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr(lang, "Fehlerprotokoll anzeigen / kopieren", "შეცდომის ლოგის ნახვა / კოპირება", "查看/复制错误日志", "View / Copy error log", "Voir / Copier le journal d'erreurs"),
                            color = FailedRed,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { showConfigSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("webdav_settings_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AppBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                ) {
                    Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp), tint = PrimaryViolet)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(lang, "Einstellungen & Intervalle", "პარამეტრები და ინტერვალები", "设置与同步间隔", "Settings & Intervals", "Paramètres & Intervalles"),
                        color = TextPrimary
                    )
                }
            }
        }
    }

    if (errorLogToShow != null) {
        com.example.ui.components.SyncErrorDialog(
            errorLog = errorLogToShow!!,
            onDismiss = { errorLogToShow = null }
        )
    }

    if (showConfigSheet) {
        WebDavConfigBottomSheet(
            lang = lang,
            onDismiss = {
                showConfigSheet = false
                refreshState()
            }
        )
    }
}
