package com.example.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.BackupManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

object WebDavSyncManager {

    private val syncMutex = Mutex()
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()
    private val _remoteSyncEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val remoteSyncEvents: SharedFlow<Unit> = _remoteSyncEvents.asSharedFlow()

    private fun isWifiConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
               caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun hasRequiredNetworkForSync(context: Context, force: Boolean = false): Boolean {
        if (!isNetworkAvailable(context)) return false
        if (!force && WebDavSyncPreferences.isWifiOnly(context) && !isWifiConnected(context)) return false
        return true
    }

    suspend fun sync(context: Context, force: Boolean = false): SyncResult = withContext(Dispatchers.IO) {
        if (!WebDavSyncPreferences.isConfigured(context)) {
            return@withContext SyncResult.NotConfigured("WebDAV ist noch nicht eingerichtet.")
        }

        if (!isNetworkAvailable(context)) {
            WebDavSyncPreferences.setSyncPending(context, true)
            return@withContext SyncResult.Offline("Keine Internetverbindung vorhanden.")
        }

        if (WebDavSyncPreferences.isWifiOnly(context) && !isWifiConnected(context) && !force) {
            WebDavSyncPreferences.setSyncPending(context, true)
            return@withContext SyncResult.Offline("Synchronisation pausiert: Nur-WLAN ist aktiv.")
        }

        // Concurrency lock
        syncMutex.withLock {
            _isSyncing.value = true
            val revisionAtSyncStart = WebDavSyncPreferences.getLocalChangeRevision(context)
            try {
                val rawUrl = WebDavSyncPreferences.getServerUrl(context).trim()
                val user = WebDavSyncPreferences.getUsername(context)
                val pass = WebDavSyncPreferences.getPassword(context)
                val folder = WebDavSyncPreferences.getSyncFolder(context)

                var baseUrl = WebDavClient.sanitizeUrl(rawUrl)
                if (!baseUrl.endsWith("/")) baseUrl += "/"

                val cleanFolder = folder.trim('/')
                val folderUrl = if (cleanFolder.isEmpty()) baseUrl else "$baseUrl$cleanFolder/"
                val fileUrl = "${folderUrl}habits_sync.zip"

                val remoteZipTempFile = java.io.File(context.cacheDir, "remote_habits_sync.zip")
                val localZipTempFile = java.io.File(context.cacheDir, "local_habits_sync.zip")

                try {
                    // 1. Ensure remote folder exists
                    val ensureRes = WebDavClient.ensureCollectionExists(folderUrl, user, pass)
                    if (ensureRes is SyncResult.AuthError) {
                        val msg = ensureRes.message
                        val log = buildDetailedErrorLog(context, "AuthError", msg, 401)
                        WebDavSyncPreferences.setLastSyncStatus(context, msg)
                        WebDavSyncPreferences.setLastSyncErrorLog(context, log)
                        return@withContext SyncResult.AuthError(msg, errorLog = log)
                    }

                    // 2. Download remote habits_sync.zip directly to cache file
                    val downloadRes = WebDavClient.downloadToFile(fileUrl, user, pass, remoteZipTempFile)
                    if (downloadRes.code == 401 || downloadRes.code == 403) {
                        val msg = downloadRes.error ?: "Authentifizierungsfehler (${downloadRes.code}). Zugangsdaten / App-Passwort prüfen."
                        val log = buildDetailedErrorLog(context, "AuthError", msg, downloadRes.code)
                        WebDavSyncPreferences.setLastSyncStatus(context, msg)
                        WebDavSyncPreferences.setLastSyncErrorLog(context, log)
                        return@withContext SyncResult.AuthError(msg, errorLog = log)
                    }

                    var finalJsonToUpload: String

                    if (downloadRes.code == 404 || !remoteZipTempFile.exists() || remoteZipTempFile.length() == 0L) {
                        // No sync file on server yet -> Export local database as initial sync state
                        finalJsonToUpload = BackupManager.exportDatabaseToJson(context)
                    } else {
                        // 3. Extract remote sync ZIP directly from file
                        val extracted = WebDavSyncZipHelper.extractSyncZipFile(context, remoteZipTempFile)
                        val remoteJson = extracted.jsonString

                        if (remoteJson.isNullOrBlank()) {
                            // Corrupt remote file or unable to read JSON, fallback to local export
                            finalJsonToUpload = BackupManager.exportDatabaseToJson(context)
                        } else {
                            // 4. Merge remote data with local Room DB
                            val mergeResult = SyncMergeEngine.mergeRemoteJsonWithLocalDb(context, remoteJson)
                            finalJsonToUpload = mergeResult.mergedJson ?: BackupManager.exportDatabaseToJson(context)
                        }
                    }

                    // 5. Pack merged state into ZIP cache file
                    val syncAudios = WebDavSyncPreferences.isSyncAudioFiles(context)
                    WebDavSyncZipHelper.createSyncZipFile(context, finalJsonToUpload, localZipTempFile, includeAudios = syncAudios)

                    // 6. Upload file directly to server using streaming
                    val uploadRes = WebDavClient.uploadFile(fileUrl, user, pass, localZipTempFile)

                    if (uploadRes.success) {
                        val now = System.currentTimeMillis()
                        val successNote = if (syncAudios) "Erfolgreich synchronisiert (inkl. Audio)" else "Erfolgreich synchronisiert (Daten & Notizen)"
                        WebDavSyncPreferences.setLastSyncTimestamp(context, now)
                        WebDavSyncPreferences.setLastSyncStatus(context, successNote)
                        WebDavSyncPreferences.setLastSyncErrorLog(context, "")
                        val hasNewerLocalChanges = WebDavSyncPreferences.getLocalChangeRevision(context) != revisionAtSyncStart
                        if (hasNewerLocalChanges) {
                            WebDavSyncPreferences.setSyncPending(context, true)
                            com.example.workers.WebDavOneShotSyncWorker.enqueueForPendingChange(context, delaySeconds = 1L)
                        } else {
                            WebDavSyncPreferences.setSyncPending(context, false)
                        }
                        try { com.example.HabitWidgetProvider.triggerUpdate(context, fullUpdate = true) } catch (_: Exception) {}
                        _remoteSyncEvents.tryEmit(Unit)
                        SyncResult.Success("Synchronisation erfolgreich abgeschlossen!", now)
                    } else {
                        val errorMsg = uploadRes.error ?: "Upload fehlgeschlagen (HTTP ${uploadRes.code})"
                        val errorType = if (uploadRes.code == 401 || uploadRes.code == 403) "AuthError" else "ServerError"
                        val log = buildDetailedErrorLog(context, errorType, errorMsg, uploadRes.code)
                        WebDavSyncPreferences.setLastSyncStatus(context, errorMsg)
                        WebDavSyncPreferences.setLastSyncErrorLog(context, log)
                        WebDavSyncPreferences.setSyncPending(context, true)
                        if (uploadRes.code == 401 || uploadRes.code == 403) {
                            SyncResult.AuthError(errorMsg, errorLog = log)
                        } else {
                            SyncResult.ServerError(uploadRes.code, errorMsg, errorLog = log)
                        }
                    }
                } finally {
                    try { remoteZipTempFile.delete() } catch (_: Exception) {}
                    try { localZipTempFile.delete() } catch (_: Exception) {}
                }
            } catch (e: Throwable) {
                e.printStackTrace()
                val err = "Sync-Fehler (${e.javaClass.simpleName}): ${e.localizedMessage ?: "Unbekannter Fehler"}"
                val log = buildDetailedErrorLog(context, "NetworkError", err, exception = e)
                WebDavSyncPreferences.setLastSyncStatus(context, err)
                WebDavSyncPreferences.setLastSyncErrorLog(context, log)
                WebDavSyncPreferences.setSyncPending(context, true)
                SyncResult.NetworkError(err, errorLog = log)
            } finally {
                _isSyncing.value = false
            }
        }
    }

    private fun buildDetailedErrorLog(
        context: Context,
        errorType: String,
        message: String,
        httpCode: Int? = null,
        exception: Throwable? = null
    ): String {
        val dateStr = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US).format(java.util.Date())
        val rawUrl = WebDavSyncPreferences.getServerUrl(context).trim()
        val username = WebDavSyncPreferences.getUsername(context)
        val folder = WebDavSyncPreferences.getSyncFolder(context)

        val sb = StringBuilder()
        sb.append("=== WebDAV Sync-Fehlerprotokoll ===\n")
        sb.append("Zeitpunkt: $dateStr\n")
        sb.append("Fehlertyp: $errorType\n")
        if (httpCode != null) sb.append("HTTP Statuscode: $httpCode\n")
        sb.append("Ziel-URL: $rawUrl\n")
        sb.append("Sync-Ordner: $folder\n")
        sb.append("Benutzer: $username\n")
        sb.append("Fehlermeldung: $message\n")
        if (exception != null) {
            sb.append("Ausnahme: ${exception.javaClass.simpleName}: ${exception.message}\n")
            val stack = exception.stackTrace.take(6).joinToString("\n  at ")
            if (stack.isNotBlank()) sb.append("Stacktrace:\n  at $stack\n")
        }
        sb.append("===================================")
        return sb.toString()
    }
}
