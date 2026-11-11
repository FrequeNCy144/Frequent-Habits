package com.example.ui.screens.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebDavConfigBottomSheet(
    lang: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppCard,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { StandardSheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(PrimaryViolet.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = null,
                            tint = PrimaryViolet,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = tr(lang, "WebDAV Synchronisation", "WebDAV სინქრონიზაცია", "WebDAV 同步配置", "WebDAV Sync Config", "Configuration WebDAV"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = tr(lang, "Eigener Server (Nextcloud, NAS, ZIP-Merge)", "საკუთარი სერვერი (Nextcloud, NAS)", "自建服务器 (Nextcloud、NAS)", "Self-hosted server (Nextcloud, NAS)", "Serveur personnel (Nextcloud, NAS)"),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }

            // Nextcloud QR Setup & Server Inputs with Info Card
            WebDavServerInputSection(
                lang = lang,
                serverUrl = serverUrl,
                onServerUrlChange = {
                    serverUrl = it
                    testStatusMessage = null
                },
                username = username,
                onUsernameChange = {
                    username = it
                    testStatusMessage = null
                },
                syncFolder = syncFolder,
                onSyncFolderChange = { syncFolder = it },
                password = password,
                onPasswordChange = {
                    password = it
                    testStatusMessage = null
                },
                showPassword = showPassword,
                onToggleShowPassword = { showPassword = !showPassword },
                onOpenQrScanner = { showQrScanner = true }
            )

            // Test Connection Action & Feedback
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = {
                        if (serverUrl.isBlank()) {
                            testStatusMessage = tr(lang, "Bitte Server-URL eingeben", "შეიყვანეთ URL", "请输入服务器 URL", "Please enter server URL", "Entrez l'URL du serveur")
                            return@OutlinedButton
                        }
                        
                        isTestingConnection = true
                        testStatusMessage = null
                        resolveEndpointInBackground { resolvedUrl ->
                            coroutineScope.launch {
                                val res = WebDavClient.testConnection(resolvedUrl, username, password)
                                isTestingConnection = false
                                when (res) {
                                    is SyncResult.Success -> {
                                        testStatusMessage = "✓ ${res.message}"
                                        detailedTestLog = null
                                    }
                                    is SyncResult.AuthError -> {
                                        testStatusMessage = "✗ Anmeldefehler (HTTP 401/403)"
                                        detailedTestLog = "Ziel-URL: $resolvedUrl\nBenutzer: $username\nStatus: 401/403 Authentifizierung fehlgeschlagen\nDetails: ${res.message}"
                                    }
                                    is SyncResult.NetworkError -> {
                                        testStatusMessage = "✗ ${res.message}"
                                        detailedTestLog = "Ziel-URL: $resolvedUrl\nBenutzer: $username\nFehler: ${res.message}"
                                    }
                                    is SyncResult.ServerError -> {
                                        testStatusMessage = "✗ HTTP ${res.code}: ${res.message}"
                                        detailedTestLog = "Ziel-URL: $resolvedUrl\nBenutzer: $username\nHTTP-Status: ${res.code}\nDetails: ${res.message}"
                                    }
                                    else -> {
                                        testStatusMessage = "✗ Verbindung fehlgeschlagen"
                                        detailedTestLog = "Ziel-URL: $resolvedUrl\nBenutzer: $username\nErgebnis: $res"
                                    }
                                }
                            }
                        }
                    },
                    enabled = !isTestingConnection,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AppBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                    modifier = Modifier.testTag("test_connection_button")
                ) {
                    if (isTestingConnection) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = PrimaryViolet)
                        Spacer(modifier = Modifier.width(6.dp))
                    } else {
                        Icon(Icons.Default.NetworkCheck, contentDescription = null, modifier = Modifier.size(16.dp), tint = PrimaryViolet)
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = tr(lang, "Verbindung testen", "ტესტირება", "测试连接", "Test connection", "Tester la connexion"),
                        color = TextPrimary
                    )
                }

                if (testStatusMessage != null) {
                    Text(
                        text = testStatusMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (testStatusMessage!!.startsWith("✓")) SuccessGreen else FailedRed,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(start = 8.dp)
                    )
                }
            }

            // Diagnostic Log Box with Copy Button (for easy troubleshooting)
            if (detailedTestLog != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = FailedRed.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, FailedRed.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth().testTag("webdav_diagnostic_error_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = tr(lang, "Fehler-Diagnose:", "დიაგნოსტიკა:", "连接诊断信息：", "Diagnostic Details:", "Détails de diagnostic :"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = FailedRed
                            )
                            OutlinedButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("WebDAV Error Log", detailedTestLog)
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(
                                        context,
                                        tr(lang, "Fehlerdetails kopiert!", "კოპირებულია!", "已复制错误日志！", "Error details copied!", "Détails copiés !"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, FailedRed.copy(alpha = 0.4f)),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("copy_error_log_button")
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    tint = FailedRed,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = tr(lang, "Fehler kopieren", "კოპირება", "复制", "Copy error", "Copier"),
                                    color = FailedRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Text(
                            text = detailedTestLog!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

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
                switchColors = switchColors
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Action Buttons: Abbrechen & Speichern
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AppBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = tr(lang, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                        color = TextSecondary
                    )
                }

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
                            WebDavPeriodicSyncWorker.schedule(context, intervalMinutes, wifiOnly)
                            Toast.makeText(context, tr(lang, "WebDAV-Einstellungen gespeichert!", "პარამეტრები შენახულია!", "WebDAV 配置已保存！", "WebDAV settings saved!", "Paramètres WebDAV enregistrés !"), Toast.LENGTH_SHORT).show()
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_webdav_config_button")
                ) {
                    Text(
                        text = tr(lang, "Speichern", "შენახვა", "保存", "Save", "Enregistrer"),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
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
                    Toast.makeText(
                        context,
                        tr(lang, "QR-Code erkannt! WebDAV-Pfad wird ermittelt...", "QR წაკითხულია!", "已识别二维码，正在解析...", "QR Code detected! Resolving path...", "QR Code détecté !"),
                        Toast.LENGTH_SHORT
                    ).show()
                    resolveEndpointInBackground {}
                } else {
                    Toast.makeText(
                        context,
                        tr(lang, "Keine WebDAV-Daten im QR-Code gefunden", "QR არ შეიცავს WebDAV მონაცემებს", "未在二维码中识别到 WebDAV 信息", "No WebDAV info found in QR", "Aucune info WebDAV trouvée"),
                        Toast.LENGTH_LONG
                    ).show()
                }
            },
            onDismiss = { showQrScanner = false }
        )
    }
}
