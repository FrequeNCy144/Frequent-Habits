package com.example.ui.screens.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.sync.*
import com.example.tr
import com.example.ui.components.SyncErrorDialog
import com.example.ui.theme.*
import com.example.workers.WebDavPeriodicSyncWorker
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

fun LazyListScope.webDavSettingsSubpage(
    lang: String,
    onSaved: () -> Unit
) {
    item {
        WebDavSettingsSubpageContent(
            lang = lang,
            onSaved = onSaved
        )
    }
}

@Composable
private fun WebDavSettingsSubpageContent(
    lang: String,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isEInk = LocalEInkMode.current
    val strokeWidth = if (isEInk) 1.5.dp else 1.dp
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder

    var isConfigured by remember { mutableStateOf(WebDavSyncPreferences.isConfigured(context)) }
    var lastSyncTimestamp by remember { mutableStateOf(WebDavSyncPreferences.getLastSyncTimestamp(context)) }
    var lastSyncStatus by remember { mutableStateOf(WebDavSyncPreferences.getLastSyncStatus(context)) }
    var lastErrorLog by remember { mutableStateOf(WebDavSyncPreferences.getLastSyncErrorLog(context)) }
    var errorLogToShow by remember { mutableStateOf<String?>(null) }
    val isSyncing by WebDavSyncManager.isSyncing.collectAsState()

    var serverUrl by remember { mutableStateOf(WebDavSyncPreferences.getServerUrl(context)) }
    var username by remember { mutableStateOf(WebDavSyncPreferences.getUsername(context)) }
    var password by remember { mutableStateOf(WebDavSyncPreferences.getPassword(context)) }
    var syncFolder by remember { mutableStateOf(WebDavSyncPreferences.getSyncFolder(context)) }
    var showPassword by remember { mutableStateOf(false) }

    var autoSyncOnChange by remember { mutableStateOf(WebDavSyncPreferences.isAutoSyncOnChange(context)) }
    var syncOnAppStart by remember { mutableStateOf(WebDavSyncPreferences.isSyncOnAppStart(context)) }
    var intervalMinutes by remember { mutableStateOf(WebDavSyncPreferences.getPeriodicIntervalMinutes(context)) }
    var wifiOnly by remember { mutableStateOf(WebDavSyncPreferences.isWifiOnly(context)) }
    var syncAudioFiles by remember { mutableStateOf(WebDavSyncPreferences.isSyncAudioFiles(context)) }
    var scheduledSyncEnabled by remember { mutableStateOf(WebDavSyncPreferences.isScheduledSyncEnabled(context)) }
    var scheduledSyncTimes by remember { mutableStateOf(WebDavSyncPreferences.getScheduledSyncTimes(context)) }

    var testStatusMessage by remember { mutableStateOf<String?>(null) }
    var isTestingConnection by remember { mutableStateOf(false) }
    var detailedTestLog by remember { mutableStateOf<String?>(null) }
    var showQrScanner by remember { mutableStateOf(false) }

    val switchColors = SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = PrimaryViolet,
        uncheckedThumbColor = TextSecondary,
        uncheckedTrackColor = ProgressTrack,
        uncheckedBorderColor = AppBorder
    )

    fun refreshSyncState() {
        isConfigured = WebDavSyncPreferences.isConfigured(context)
        lastSyncTimestamp = WebDavSyncPreferences.getLastSyncTimestamp(context)
        lastSyncStatus = WebDavSyncPreferences.getLastSyncStatus(context)
        lastErrorLog = WebDavSyncPreferences.getLastSyncErrorLog(context)
    }

    fun resolveEndpointInBackground(onFound: (String) -> Unit) {
        val clean = WebDavClient.sanitizeUrl(serverUrl)
        serverUrl = clean
        val domainPart = clean.removePrefix("https://").removePrefix("http://").trimEnd('/')
        val isSimpleDomain = !domainPart.contains("/")
        if (isSimpleDomain && clean.isNotBlank()) {
            coroutineScope.launch {
                val resolved = when (val res = WebDavDiscoveryHelper.discover(clean, username, password)) {
                    is WebDavDiscoveryResult.Success -> res.resolvedUrl
                    is WebDavDiscoveryResult.AuthRequired -> res.candidateUrl
                    else -> clean
                }
                serverUrl = resolved
                onFound(resolved)
            }
        } else {
            onFound(clean)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Card 1: Status & Manueller Sync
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
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.CloudSync, contentDescription = null, tint = PrimaryViolet, modifier = Modifier.size(20.dp))
                        Text(
                            text = tr(lang, "Synchronisations-Status", "სინქრონიზაციის სტატუსი", "同步状态", "Sync Status", "Statut de synchronisation"),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        color = if (isConfigured) SuccessGreen.copy(alpha = 0.15f) else ProgressTrack,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isConfigured) tr(lang, "Aktiv", "აქტიური", "已启用", "Active", "Actif") else tr(lang, "Inaktiv", "არააქტიური", "未启用", "Inactive", "Inactif"),
                            color = if (isConfigured) SuccessGreen else TextSecondary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (isConfigured) {
                    val lastSyncFormatted = if (lastSyncTimestamp > 0) {
                        SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale.getDefault()).format(Date(lastSyncTimestamp))
                    } else {
                        tr(lang, "Noch nie", "არასდროს", "从未", "Never", "Jamais")
                    }
                    Column {
                        Text(
                            text = tr(lang, "Zuletzt synchronisiert: $lastSyncFormatted", "ბოლო სინქრონიზაცია: $lastSyncFormatted", "上次同步：$lastSyncFormatted", "Last synced: $lastSyncFormatted", "Dernière synchro : $lastSyncFormatted"),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (lastSyncStatus.isNotEmpty()) {
                            Text(
                                text = lastSyncStatus,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (lastSyncStatus.contains("Erfolgreich", ignoreCase = true) || lastSyncStatus.contains("OK", ignoreCase = true) || lastSyncStatus.contains("Success", ignoreCase = true)) SuccessGreen else FailedRed
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (!WebDavSyncManager.isNetworkAvailable(context)) {
                                Toast.makeText(context, tr(lang, "Offline: Keine Internetverbindung vorhanden.", "ოფლაინ: ინტერნეტი არ არის", "离线：无网络连接。", "Offline: No internet connection.", "Hors ligne : Aucune connexion."), Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            coroutineScope.launch {
                                val res = WebDavSyncManager.sync(context, force = true)
                                refreshSyncState()
                                if (res !is SyncResult.Success) {
                                    val log = res.errorLog.ifBlank { WebDavSyncPreferences.getLastSyncErrorLog(context) }
                                    if (log.isNotBlank()) errorLogToShow = log
                                }
                                val toastMsg = when (res) {
                                    is SyncResult.Success -> tr(lang, "Erfolgreich synchronisiert! 🎉", "წარმატებით დასინქრონდა! 🎉", "同步成功！🎉", "Synced successfully! 🎉", "Synchronisé ! 🎉")
                                    is SyncResult.Offline -> tr(lang, "Offline: ${res.message}", "ოფლაინ: ${res.message}", "离线：${res.message}", "Offline: ${res.message}", "Hors ligne : ${res.message}")
                                    is SyncResult.AuthError -> tr(lang, "Anmeldefehler: Zugangsdaten prüfen", "ავტორიზაციის შეცდომა", "认证失败", "Auth error: check credentials", "Erreur d'authentification")
                                    else -> tr(lang, "Synchronisationsfehler", "სინქრონიზაციის შეცდომა", "同步错误", "Sync error", "Erreur de synchronisation")
                                }
                                Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = !isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("sync_now_button")
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                        } else {
                            Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tr(lang, "Jetzt syncen", "სინქრონიზაცია", "立即同步", "Sync now", "Synchroniser"), color = Color.White, fontWeight = FontWeight.SemiBold)
                    }

                    if (lastErrorLog.isNotBlank()) {
                        TextButton(
                            onClick = { errorLogToShow = lastErrorLog },
                            modifier = Modifier.fillMaxWidth().testTag("view_error_log_button")
                        ) {
                            Icon(Icons.Default.BugReport, contentDescription = null, tint = FailedRed, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr(lang, "Fehlerprotokoll anzeigen / kopieren", "შეცდომის ლოგი", "查看错误日志", "View / Copy error log", "Journal d'erreurs"), color = FailedRed, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                } else {
                    Text(
                        text = tr(lang, "Richte unten deinen Server ein, um die WebDAV-Synchronisation zu aktivieren.", "შეიყვანეთ სერვერის მონაცემები ქვემოთ სინქრონიზაციის ჩასართავად.", "在下方填写服务器信息以启用 WebDAV 同步。", "Enter your server details below to enable WebDAV sync.", "Saisissez vos informations ci-dessous pour activer WebDAV."),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Card 2: Server-Verbindung & Test
        Card(
            colors = CardDefaults.cardColors(containerColor = AppCard),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(strokeWidth, borderColor, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                WebDavServerInputSection(
                    lang = lang,
                    serverUrl = serverUrl,
                    onServerUrlChange = { serverUrl = it; testStatusMessage = null },
                    username = username,
                    onUsernameChange = { username = it; testStatusMessage = null },
                    syncFolder = syncFolder,
                    onSyncFolderChange = { syncFolder = it },
                    password = password,
                    onPasswordChange = { password = it; testStatusMessage = null },
                    showPassword = showPassword,
                    onToggleShowPassword = { showPassword = !showPassword },
                    onOpenQrScanner = { showQrScanner = true }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = {
                            if (serverUrl.isBlank()) {
                                testStatusMessage = tr(lang, "Bitte Server-URL eingeben", "შეიყვანეთ URL", "请输入服务器 URL", "Please enter server URL", "Entrez l'URL")
                                return@OutlinedButton
                            }
                            isTestingConnection = true
                            testStatusMessage = null
                            resolveEndpointInBackground { resolvedUrl ->
                                coroutineScope.launch {
                                    val res = WebDavClient.testConnection(resolvedUrl, username, password)
                                    isTestingConnection = false
                                    when (res) {
                                        is SyncResult.Success -> { testStatusMessage = "✓ ${res.message}"; detailedTestLog = null }
                                        is SyncResult.AuthError -> { testStatusMessage = "✗ Anmeldefehler (HTTP 401/403)"; detailedTestLog = "URL: $resolvedUrl\nBenutzer: $username\n${res.message}" }
                                        is SyncResult.NetworkError -> { testStatusMessage = "✗ ${res.message}"; detailedTestLog = "URL: $resolvedUrl\nFehler: ${res.message}" }
                                        is SyncResult.ServerError -> { testStatusMessage = "✗ HTTP ${res.code}: ${res.message}"; detailedTestLog = "URL: $resolvedUrl\nHTTP ${res.code}: ${res.message}" }
                                        else -> { testStatusMessage = "✗ Verbindung fehlgeschlagen"; detailedTestLog = "URL: $resolvedUrl\nErgebnis: $res" }
                                    }
                                }
                            }
                        },
                        enabled = !isTestingConnection,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, borderColor),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                        modifier = Modifier.testTag("test_connection_button")
                    ) {
                        if (isTestingConnection) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = PrimaryViolet)
                        } else {
                            Icon(Icons.Default.NetworkCheck, contentDescription = null, modifier = Modifier.size(16.dp), tint = PrimaryViolet)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr(lang, "Verbindung testen", "ტესტირება", "测试连接", "Test connection", "Tester"), color = TextPrimary)
                    }

                    if (testStatusMessage != null) {
                        Text(
                            text = testStatusMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (testStatusMessage!!.startsWith("✓")) SuccessGreen else FailedRed,
                            modifier = Modifier.weight(1f, fill = false).padding(start = 8.dp)
                        )
                    }
                }

                if (detailedTestLog != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = FailedRed.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, FailedRed.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth().testTag("webdav_diagnostic_error_card")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(tr(lang, "Fehler-Diagnose:", "დიაგნოსტიკა:", "诊断信息：", "Diagnostic Details:", "Diagnostic :"), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = FailedRed)
                                TextButton(onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("WebDAV Error Log", detailedTestLog))
                                    Toast.makeText(context, tr(lang, "Kopiert!", "კოპირებულია!", "已复制！", "Copied!", "Copié !"), Toast.LENGTH_SHORT).show()
                                }) {
                                    Text(tr(lang, "Kopieren", "კოპირება", "复制", "Copy", "Copier"), color = FailedRed, fontSize = 11.sp)
                                }
                            }
                            Text(text = detailedTestLog!!, style = MaterialTheme.typography.bodySmall, color = TextPrimary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Card 3: Hintergrund-Automatisierung & Speichern
        Card(
            colors = CardDefaults.cardColors(containerColor = AppCard),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(strokeWidth, borderColor, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                WebDavAutomationSection(
                    lang = lang,
                    autoSyncOnChange = autoSyncOnChange,
                    onAutoSyncOnChangeChange = { autoSyncOnChange = it },
                    syncOnAppStart = syncOnAppStart,
                    onSyncOnAppStartChange = { syncOnAppStart = it },
                    wifiOnly = wifiOnly,
                    onWifiOnlyChange = { wifiOnly = it },
                    syncAudioFiles = syncAudioFiles,
                    onSyncAudioFilesChange = { syncAudioFiles = it },
                    intervalMinutes = intervalMinutes,
                    onIntervalMinutesChange = { intervalMinutes = it },
                    scheduledSyncEnabled = scheduledSyncEnabled,
                    onScheduledSyncEnabledChange = { scheduledSyncEnabled = it },
                    scheduledSyncTimes = scheduledSyncTimes,
                    onScheduledSyncTimesChange = { scheduledSyncTimes = it },
                    switchColors = switchColors
                )

                Button(
                    onClick = {
                        resolveEndpointInBackground { resolvedUrl ->
                            WebDavSyncPreferences.setServerUrl(context, resolvedUrl)
                            WebDavSyncPreferences.setUsername(context, username)
                            WebDavSyncPreferences.setPassword(context, password)
                            WebDavSyncPreferences.setSyncFolder(context, syncFolder)
                            WebDavSyncPreferences.setAutoSyncOnChange(context, autoSyncOnChange)
                            WebDavSyncPreferences.setSyncOnAppStart(context, syncOnAppStart)
                            WebDavSyncPreferences.setPeriodicIntervalMinutes(context, intervalMinutes)
                            WebDavSyncPreferences.setWifiOnly(context, wifiOnly)
                            WebDavSyncPreferences.setSyncAudioFiles(context, syncAudioFiles)
                            WebDavSyncPreferences.setScheduledSyncEnabled(context, scheduledSyncEnabled)
                            WebDavSyncPreferences.setScheduledSyncTimes(context, scheduledSyncTimes)
                            WebDavPeriodicSyncWorker.schedule(context, intervalMinutes, wifiOnly)
                            WebDavScheduledSyncScheduler.scheduleAll(context)
                            refreshSyncState()
                            Toast.makeText(context, tr(lang, "WebDAV-Einstellungen gespeichert!", "პარამეტრები შენახულია!", "WebDAV 配置已保存！", "WebDAV settings saved!", "Enregistré !"), Toast.LENGTH_SHORT).show()
                            onSaved()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("save_webdav_config_button")
                ) {
                    Text(tr(lang, "Einstellungen speichern", "პარამეტრების შენახვა", "保存设置", "Save Settings", "Enregistrer"), color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (errorLogToShow != null) {
        SyncErrorDialog(errorLog = errorLogToShow!!, onDismiss = { errorLogToShow = null })
    }

    if (showQrScanner) {
        WebDavQrScannerDialog(
            lang = lang,
            onQrScanned = { scannedRaw ->
                showQrScanner = false
                val parsed = WebDavQrParser.parse(scannedRaw)
                if (parsed != null) {
                    serverUrl = parsed.serverUrl
                    if (parsed.username.isNotBlank()) username = parsed.username
                    if (parsed.password.isNotBlank()) password = parsed.password
                    if (!parsed.syncFolder.isNullOrBlank()) syncFolder = parsed.syncFolder
                    Toast.makeText(context, tr(lang, "QR-Code erkannt!", "QR წაკითხულია!", "已识别二维码！", "QR Code detected!", "QR Code détecté !"), Toast.LENGTH_SHORT).show()
                    resolveEndpointInBackground {}
                } else {
                    Toast.makeText(context, tr(lang, "Keine WebDAV-Daten im QR-Code gefunden", "QR არ შეიცავს WebDAV მონაცემებს", "未识别到 WebDAV 信息", "No WebDAV info found in QR", "Aucune info WebDAV"), Toast.LENGTH_LONG).show()
                }
            },
            onDismiss = { showQrScanner = false }
        )
    }
}
