package com.example.ui.screens.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
    accentColor: Color = PrimaryViolet,
    onSaved: () -> Unit
) {
    item {
        WebDavSettingsSubpageContent(
            lang = lang,
            accentColor = accentColor,
            onSaved = onSaved
        )
    }
}

@Composable
private fun WebDavSettingsSubpageContent(
    lang: String,
    accentColor: Color = PrimaryViolet,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val iconTint = palette.accentLuminous
    val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val emeraldEInk = Color(0xFF047857)
    val strokeWidth = if (isEInk) 1.5.dp else 1.dp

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

    val switchColors = frequencySwitchColors(effectiveAccent)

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
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = tr(lang, "Synchronisations-Status", "სინქრონიზაციის სტატუსი", "同步状态", "Sync Status", "Statut de synchronisation"),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        color = if (isConfigured) palette.successBg else palette.elevatedBg,
                        border = BorderStroke(
                            1.dp,
                            when {
                                isConfigured && isEInk -> emeraldEInk
                                isConfigured -> SuccessGreen.copy(alpha = 0.45f)
                                else -> palette.border
                            }
                        ),
                        shape = FrequencyShapes.ChipShape
                    ) {
                        Text(
                            text = if (isConfigured) tr(lang, "Aktiv", "აქტიური", "已启用", "Active", "Actif") else tr(lang, "Inaktiv", "არააქტიური", "未启用", "Inactive", "Inactif"),
                            fontFamily = FrequencyDisplayFontFamily,
                            color = when {
                                isConfigured && isEInk -> emeraldEInk
                                isConfigured -> SuccessGreen
                                else -> palette.mutedMeta
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (isConfigured) {
                    val lastSyncFormatted = if (lastSyncTimestamp > 0) {
                        val loc = when (lang) {
                            "de" -> Locale.GERMANY
                            "fr" -> Locale.FRANCE
                            "zh" -> Locale.SIMPLIFIED_CHINESE
                            "ru" -> Locale.forLanguageTag("ru")
                            else -> Locale.US
                        }
                        SimpleDateFormat("dd.MM.yyyy, HH:mm", loc).format(Date(lastSyncTimestamp))
                    } else {
                        tr(lang, "Noch nie", "არასდროს", "从未", "Never", "Jamais")
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = tr(lang, "Zuletzt synchronisiert: $lastSyncFormatted", "ბოლო სინქრონიზაცია: $lastSyncFormatted", "上次同步：$lastSyncFormatted", "Last synced: $lastSyncFormatted", "Dernière synchro : $lastSyncFormatted"),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (lastSyncStatus.isNotEmpty()) {
                            val isOk = lastSyncStatus.contains("Erfolgreich", ignoreCase = true) ||
                                lastSyncStatus.contains("OK", ignoreCase = true) ||
                                lastSyncStatus.contains("Success", ignoreCase = true) ||
                                lastSyncStatus.contains("Успеш", ignoreCase = true)
                            Text(
                                text = lastSyncStatus,
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    isOk && isEInk -> emeraldEInk
                                    isOk -> SuccessGreen
                                    else -> FailedRed
                                }
                            )
                        }
                    }

                    FrequencyPrimaryButton(
                        text = tr(lang, "Jetzt syncen", "სინქრონიზაცია", "立即同步", "Sync now", "Synchroniser"),
                        onClick = {
                            if (!WebDavSyncManager.isNetworkAvailable(context)) {
                                Toast.makeText(context, tr(lang, "Offline: Keine Internetverbindung vorhanden.", "ოფლაინ: ინტერნეტი არ არის", "离线：无网络连接。", "Offline: No internet connection.", "Hors ligne : Aucune connexion."), Toast.LENGTH_SHORT).show()
                                return@FrequencyPrimaryButton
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
                        isLoading = isSyncing,
                        iconVector = Icons.Default.Sync,
                        accentColor = accentColor,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "sync_now_button"
                    )

                    if (lastErrorLog.isNotBlank()) {
                        val errorTint = FailedRed
                        FrequencyTextButton(
                            text = tr(lang, "Fehlerprotokoll anzeigen / kopieren", "შეცდომის ლოგი", "查看错误日志", "View / Copy error log", "Journal d'erreurs"),
                            onClick = { errorLogToShow = lastErrorLog },
                            accentColor = accentColor,
                            color = errorTint,
                            iconVector = Icons.Default.BugReport,
                            fontSize = 12.sp,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "view_error_log_button"
                        )
                    }
                } else {
                    Text(
                        text = tr(lang, "Richte unten deinen Server ein, um die WebDAV-Synchronisation zu aktivieren.", "შეიყვანეთ სერვერის მონაცემები ქვემოთ სინქრონიზაციის ჩასართავად.", "在下方填写服务器信息以启用 WebDAV 同步。", "Enter your server details below to enable WebDAV sync.", "Saisissez vos informations ci-dessous pour activer WebDAV."),
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedMeta
                    )
                }
            }
        }

        // Card 2: Server-Verbindung & Test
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
                    onOpenQrScanner = { showQrScanner = true },
                    accentColor = accentColor
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FrequencySecondaryButton(
                        text = tr(lang, "Verbindung testen", "ტესტირება", "测试连接", "Test connection", "Tester"),
                        onClick = {
                            if (serverUrl.isBlank()) {
                                testStatusMessage = tr(lang, "Bitte Server-URL eingeben", "შეიყვანეთ URL", "请输入服务器 URL", "Please enter server URL", "Entrez l'URL")
                                return@FrequencySecondaryButton
                            }
                            isTestingConnection = true
                            testStatusMessage = null
                            resolveEndpointInBackground { resolvedUrl ->
                                coroutineScope.launch {
                                    val res = WebDavClient.testConnection(resolvedUrl, username, password)
                                    isTestingConnection = false
                                    when (res) {
                                        is SyncResult.Success -> { testStatusMessage = "✓ ${res.message}"; detailedTestLog = null }
                                        is SyncResult.AuthError -> {
                                            val msg = when (lang) {
                                                "de" -> "✗ Anmeldefehler (HTTP 401/403)"
                                                "fr" -> "✗ Erreur d'authentification (HTTP 401/403)"
                                                "ka" -> "✗ ავტორიზაციის შეცდომა (HTTP 401/403)"
                                                "zh" -> "✗ 认证失败 (HTTP 401/403)"
                                                "ru" -> "✗ Ошибка авторизации (HTTP 401/403)"
                                                else -> "✗ Auth error (HTTP 401/403)"
                                            }
                                            testStatusMessage = msg
                                            detailedTestLog = "URL: $resolvedUrl\nUser: $username\n${res.message}"
                                        }
                                        is SyncResult.NetworkError -> { testStatusMessage = "✗ ${res.message}"; detailedTestLog = "URL: $resolvedUrl\n${res.message}" }
                                        is SyncResult.ServerError -> { testStatusMessage = "✗ HTTP ${res.code}: ${res.message}"; detailedTestLog = "URL: $resolvedUrl\nHTTP ${res.code}: ${res.message}" }
                                        else -> {
                                            val msg = when (lang) {
                                                "de" -> "✗ Verbindung fehlgeschlagen"
                                                "fr" -> "✗ Échec de la connexion"
                                                "ka" -> "✗ კავშირი ვერ შედგა"
                                                "zh" -> "✗ 连接失败"
                                                "ru" -> "✗ Ошибка подключения"
                                                else -> "✗ Connection failed"
                                            }
                                            testStatusMessage = msg
                                            detailedTestLog = "URL: $resolvedUrl\n$res"
                                        }
                                    }
                                }
                            }
                        },
                        enabled = !isTestingConnection,
                        isLoading = isTestingConnection,
                        accentColor = accentColor,
                        iconVector = Icons.Default.NetworkCheck,
                        iconTint = iconTint,
                        testTag = "test_connection_button"
                    )

                    if (testStatusMessage != null) {
                        Text(
                            text = testStatusMessage!!,
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = when {
                                testStatusMessage!!.startsWith("✓") && isEInk -> emeraldEInk
                                testStatusMessage!!.startsWith("✓") -> SuccessGreen
                                else -> FailedRed
                            },
                            modifier = Modifier.weight(1f, fill = false).padding(start = 8.dp)
                        )
                    }
                }

                if (detailedTestLog != null) {
                    val diagTint = FailedRed
                    Surface(
                        shape = FrequencyShapes.ControlShape,
                        color = palette.failedBg,
                        border = BorderStroke(strokeWidth, if (isEInk) FailedRed.copy(alpha = 0.72f) else FailedRed.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth().testTag("webdav_diagnostic_error_card")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = tr(lang, "Fehler-Diagnose:", "დიაგნოსტიკა:", "诊断信息：", "Diagnostic Details:", "Diagnostic :"),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = diagTint
                                )
                                FrequencyTextButton(
                                    text = tr(lang, "Kopieren", "კოპირება", "复制", "Copy", "Copier"),
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("WebDAV Error Log", detailedTestLog))
                                        Toast.makeText(context, tr(lang, "Kopiert!", "კოპირებულია!", "已复制！", "Copied!", "Copié !"), Toast.LENGTH_SHORT).show()
                                    },
                                    accentColor = accentColor,
                                    color = diagTint,
                                    fontSize = 11.sp,
                                    minHeight = 36.dp,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = detailedTestLog!!,
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Card 3: Hintergrund-Automatisierung & Speichern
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
                    switchColors = switchColors,
                    accentColor = accentColor
                )

                FrequencyPrimaryButton(
                    text = tr(lang, "Einstellungen speichern", "პარამეტრების შენახვა", "保存设置", "Save Settings", "Enregistrer"),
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
                    accentColor = accentColor,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "save_webdav_config_button"
                )
            }
        }
    }

    if (errorLogToShow != null) {
        SyncErrorDialog(
            errorLog = errorLogToShow!!,
            accentColor = accentColor,
            onDismiss = { errorLogToShow = null }
        )
    }

    if (showQrScanner) {
        WebDavQrScannerDialog(
            lang = lang,
            accentColor = accentColor,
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
