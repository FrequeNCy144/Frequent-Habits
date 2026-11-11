package com.example.data.sync

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import javax.net.ssl.HttpsURLConnection

object WebDavClient {

    private const val CONNECT_TIMEOUT_MS = 30000 // 30 seconds
    private const val READ_TIMEOUT_MS = 600000   // 10 minutes for large audio file syncs (e.g. 100+ MB soundscapes)

    private fun createAuthHeader(user: String, pass: String): String? {
        if (user.isEmpty() && pass.isEmpty()) return null
        val token = "$user:$pass".toByteArray(Charsets.UTF_8)
        return "Basic " + Base64.encodeToString(token, Base64.NO_WRAP)
    }

    fun sanitizeUrl(rawUrl: String): String {
        var clean = rawUrl.trim(' ', '\t', '\n', '\r', '"', '\'')
        
        // Strip accidental double paste on mobile/e-ink keyboards (e.g. "https://domain.orghttps://domain.org/...")
        val secondHttpIdx = clean.indexOf("http://", startIndex = 4).takeIf { it > 0 }
            ?: clean.indexOf("https://", startIndex = 4).takeIf { it > 0 }
        if (secondHttpIdx != null) {
            clean = clean.substring(secondHttpIdx).trim()
        }

        if (!clean.startsWith("http://", ignoreCase = true) && !clean.startsWith("https://", ignoreCase = true)) {
            clean = "https://$clean"
        }
        return clean
    }

    private fun setRequestMethodSafe(conn: HttpURLConnection, method: String) {
        try {
            conn.requestMethod = method
        } catch (e: java.net.ProtocolException) {
            // Android's HttpURLConnection restricts methods to [OPTIONS, GET, HEAD, POST, PUT, DELETE, TRACE, PATCH].
            // For WebDAV extensions (MKCOL, PROPFIND, etc.), bypass check via method-override headers and reflection.
            conn.setRequestProperty("X-HTTP-Method-Override", method)
            conn.setRequestProperty("X-Method-Override", method)

            var clazz: Class<*>? = conn.javaClass
            while (clazz != null && clazz != Any::class.java) {
                try {
                    val field = clazz.getDeclaredField("method")
                    field.isAccessible = true
                    field.set(conn, method)
                    break
                } catch (ignored: NoSuchFieldException) {
                    clazz = clazz.superclass
                }
            }

            try {
                val delegateField = conn.javaClass.getDeclaredField("delegate")
                delegateField.isAccessible = true
                val delegate = delegateField.get(conn)
                if (delegate is HttpURLConnection) {
                    var delClazz: Class<*>? = delegate.javaClass
                    while (delClazz != null && delClazz != Any::class.java) {
                        try {
                            val methodField = delClazz.getDeclaredField("method")
                            methodField.isAccessible = true
                            methodField.set(delegate, method)
                            break
                        } catch (ignored: NoSuchFieldException) {
                            delClazz = delClazz.superclass
                        }
                    }
                }
            } catch (ignored: Exception) {}
        }
    }

    private fun openConnection(targetUrl: String, user: String, pass: String, method: String, customReadTimeoutMs: Int = READ_TIMEOUT_MS): HttpURLConnection {
        val clean = sanitizeUrl(targetUrl)
        val url = URL(clean)
        val conn = (if (url.protocol.equals("https", ignoreCase = true)) {
            url.openConnection() as HttpsURLConnection
        } else {
            url.openConnection() as HttpURLConnection
        }).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = customReadTimeoutMs
            setRequestMethodSafe(this, method)
            instanceFollowRedirects = true
            createAuthHeader(user, pass)?.let { setRequestProperty("Authorization", it) }
            setRequestProperty("User-Agent", "FrequentHabits-Android-WebDAV/1.0")
            setRequestProperty("Accept", "*/*")
            setRequestProperty("Connection", "Keep-Alive")
        }
        return conn
    }

    suspend fun testConnection(serverUrl: String, user: String, pass: String): SyncResult = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            var cleanUrl = sanitizeUrl(serverUrl)
            if (!cleanUrl.endsWith("/")) cleanUrl += "/"

            var currentConn = openConnection(cleanUrl, user, pass, "OPTIONS", customReadTimeoutMs = 25000)
            conn = currentConn
            var responseCode = try { currentConn.responseCode } catch (_: Exception) { 0 }

            var redirectHops = 0
            while (responseCode in listOf(301, 302, 307, 308) && redirectHops < 3) {
                val rawLoc = conn?.getHeaderField("Location")?.trim()
                if (!rawLoc.isNullOrBlank()) {
                    val nextUrl = if (rawLoc.startsWith("http://", ignoreCase = true) || rawLoc.startsWith("https://", ignoreCase = true)) {
                        rawLoc
                    } else {
                        try {
                            URL(URL(cleanUrl), rawLoc).toString()
                        } catch (e: Exception) {
                            "${cleanUrl.trimEnd('/')}/${rawLoc.trimStart('/')}"
                        }
                    }
                    conn?.disconnect()
                    cleanUrl = sanitizeUrl(nextUrl)
                    val nextConn = openConnection(cleanUrl, user, pass, "OPTIONS", customReadTimeoutMs = 25000)
                    conn = nextConn
                    responseCode = try { nextConn.responseCode } catch (_: Exception) { 0 }
                    redirectHops++
                } else {
                    break
                }
            }

            if (responseCode == HttpURLConnection.HTTP_BAD_METHOD || responseCode == 405 || responseCode == HttpURLConnection.HTTP_NOT_IMPLEMENTED || responseCode == 400) {
                conn?.disconnect()
                val headConn = openConnection(cleanUrl, user, pass, "HEAD", customReadTimeoutMs = 25000)
                conn = headConn
                responseCode = try { headConn.responseCode } catch (_: Exception) { 0 }
                if (responseCode == HttpURLConnection.HTTP_BAD_METHOD || responseCode == 405 || responseCode == 400) {
                    headConn.disconnect()
                    val getConn = openConnection(cleanUrl, user, pass, "GET", customReadTimeoutMs = 25000)
                    conn = getConn
                    responseCode = try { getConn.responseCode } catch (_: Exception) { 0 }
                }
            }

            when (responseCode) {
                in 200..299, 207 -> SyncResult.Success("Verbindung erfolgreich (HTTP $responseCode) zu $cleanUrl")
                401, 403 -> SyncResult.AuthError("Authentifizierungsfehler (HTTP $responseCode). Bitte Nextcloud App-Passwort / Zugangsdaten prüfen.")
                404 -> SyncResult.Success("Server erreichbar, Verzeichnis wird bei Bedarf angelegt (HTTP 404)")
                523 -> SyncResult.ServerError(523, "Cloudflare HTTP 523 (Origin Unreachable): Der Nextcloud-Server ist über Cloudflare derzeit nicht erreichbar.")
                in 500..599 -> SyncResult.ServerError(responseCode, "Server meldet internen Fehler (HTTP $responseCode)")
                else -> SyncResult.ServerError(responseCode, "Unerwartete Serverantwort (HTTP $responseCode)")
            }
        } catch (e: java.net.UnknownHostException) {
            SyncResult.NetworkError("DNS-Fehler: Host nicht gefunden (${e.message ?: serverUrl})")
        } catch (e: java.net.ConnectException) {
            SyncResult.NetworkError("Verbindung abgelehnt: ${e.message ?: "Server offline oder falscher Port"}")
        } catch (e: javax.net.ssl.SSLException) {
            SyncResult.NetworkError("SSL/Zertifikatsfehler: ${e.message ?: "Zertifikat nicht vertrauenswürdig"}")
        } catch (e: java.net.SocketTimeoutException) {
            SyncResult.NetworkError("Zeitüberschreitung beim Verbindungsaufbau")
        } catch (e: Exception) {
            SyncResult.NetworkError("Verbindungsfehler (${e::class.simpleName}): ${e.message ?: e.localizedMessage}")
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun ensureCollectionExists(folderUrl: String, user: String, pass: String): SyncResult = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            var urlWithSlash = sanitizeUrl(folderUrl)
            if (!urlWithSlash.endsWith("/")) urlWithSlash += "/"

            conn = openConnection(urlWithSlash, user, pass, "MKCOL", customReadTimeoutMs = 30000)
            val code = try { conn.responseCode } catch (_: Exception) { 0 }

            if (code in 200..299 || code == 405 || code == 301 || code == 302) {
                SyncResult.Success("Ordner bereit ($code)")
            } else if (code == 401 || code == 403) {
                SyncResult.AuthError("Authentifizierungsfehler (HTTP $code) beim Anlegen des Ordners. Bitte Nextcloud App-Passwort prüfen.")
            } else if (code == 404 || code == 409) {
                SyncResult.ServerError(code, "Übergeordnetes Nextcloud-Verzeichnis existiert nicht (HTTP $code)")
            } else {
                SyncResult.ServerError(code, "MKCOL fehlgeschlagen (HTTP $code)")
            }
        } catch (e: Exception) {
            SyncResult.NetworkError("Netzwerkfehler beim Anlegen des Ordners: ${e.localizedMessage ?: "Verbindungsabbruch"}")
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun downloadToFile(fileUrl: String, user: String, pass: String, targetFile: java.io.File): DownloadResponse = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            conn = openConnection(fileUrl, user, pass, "GET", customReadTimeoutMs = READ_TIMEOUT_MS)
            val code = try { conn.responseCode } catch (_: Exception) { 0 }

            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext DownloadResponse(code = 404, bytes = null, error = null)
            }
            if (code == 401 || code == 403) {
                return@withContext DownloadResponse(code = code, bytes = null, error = "Authentifizierungsfehler ($code). Bitte Nextcloud App-Passwort prüfen.")
            }
            if (code !in 200..299 && code > 0) {
                return@withContext DownloadResponse(code = code, bytes = null, error = "Server meldet HTTP $code")
            }

            try {
                conn.inputStream.use { input ->
                    targetFile.outputStream().use { output ->
                        val buffer = ByteArray(65536)
                        var bytesRead: Int
                        while (input.read(buffer).also { bytesRead = it } != -1) {
                            output.write(buffer, 0, bytesRead)
                        }
                        output.flush()
                    }
                }
            } catch (ioe: java.io.IOException) {
                val errCode = try { conn.responseCode } catch (_: Exception) { code }
                if (errCode == 401 || errCode == 403) {
                    return@withContext DownloadResponse(code = errCode, bytes = null, error = "Authentifizierungsfehler ($errCode). Bitte Nextcloud App-Passwort prüfen.")
                }
                return@withContext DownloadResponse(code = errCode, bytes = null, error = "Verbindungsabbruch beim Download (${ioe.localizedMessage})")
            }

            DownloadResponse(code = if (code > 0) code else 200, bytes = null, error = null)
        } catch (e: java.net.UnknownHostException) {
            DownloadResponse(code = 0, bytes = null, error = "Offline oder Server nicht erreichbar")
        } catch (e: java.net.SocketTimeoutException) {
            DownloadResponse(code = 0, bytes = null, error = "Zeitüberschreitung beim Download (Große Audio-Dateien benötigen gute Verbindung)")
        } catch (e: Throwable) {
            val code = try { conn?.responseCode ?: 0 } catch (_: Exception) { 0 }
            DownloadResponse(code = code, bytes = null, error = e.localizedMessage ?: "Download-Fehler")
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun downloadFileBytes(fileUrl: String, user: String, pass: String): DownloadResponse = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            conn = openConnection(fileUrl, user, pass, "GET", customReadTimeoutMs = 60000)
            val code = try { conn.responseCode } catch (_: Exception) { 0 }

            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext DownloadResponse(code = 404, bytes = null, error = null)
            }
            if (code == 401 || code == 403) {
                return@withContext DownloadResponse(code = code, bytes = null, error = "Authentifizierungsfehler ($code). Bitte Nextcloud App-Passwort prüfen.")
            }
            if (code !in 200..299 && code > 0) {
                return@withContext DownloadResponse(code = code, bytes = null, error = "Server meldet HTTP $code")
            }

            val inputStream: InputStream = conn.inputStream
            val byteBuffer = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var bytesRead: Int
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                byteBuffer.write(buffer, 0, bytesRead)
            }
            DownloadResponse(code = if (code > 0) code else 200, bytes = byteBuffer.toByteArray(), error = null)
        } catch (e: java.net.UnknownHostException) {
            DownloadResponse(code = 0, bytes = null, error = "Offline oder Server nicht erreichbar")
        } catch (e: java.net.SocketTimeoutException) {
            DownloadResponse(code = 0, bytes = null, error = "Zeitüberschreitung")
        } catch (e: Exception) {
            val code = try { conn?.responseCode ?: 0 } catch (_: Exception) { 0 }
            DownloadResponse(code = code, bytes = null, error = e.localizedMessage ?: "Download-Fehler")
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun uploadFile(fileUrl: String, user: String, pass: String, fileToUpload: java.io.File, contentType: String = "application/zip"): UploadResponse = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            conn = openConnection(fileUrl, user, pass, "PUT", customReadTimeoutMs = READ_TIMEOUT_MS).apply {
                doOutput = true
                setRequestProperty("Content-Type", contentType)
                setRequestProperty("Expect", "")
                setFixedLengthStreamingMode(fileToUpload.length())
            }

            try {
                fileToUpload.inputStream().use { input ->
                    conn.outputStream.use { os ->
                        val buffer = ByteArray(65536)
                        var bytesRead: Int
                        while (input.read(buffer).also { bytesRead = it } != -1) {
                            os.write(buffer, 0, bytesRead)
                        }
                        os.flush()
                    }
                }
            } catch (ioe: java.io.IOException) {
                val code = try { conn.responseCode } catch (_: Exception) { 0 }
                if (code == 401 || code == 403) {
                    return@withContext UploadResponse(code = code, success = false, error = "Authentifizierungsfehler ($code). Bitte Nextcloud App-Passwort prüfen.")
                }
                if (code == 404 || code == 409) {
                    return@withContext UploadResponse(code = code, success = false, error = "Zielordner existiert nicht auf dem Server ($code).")
                }
                if (code == 413) {
                    return@withContext UploadResponse(code = code, success = false, error = "Upload-Fehler: Datei überschreitet das Nextcloud-Server-Limit (HTTP 413).")
                }
                if (code == 523) {
                    return@withContext UploadResponse(code = 523, success = false, error = "Cloudflare Error 523 (Origin Unreachable): Der Nextcloud-Server ist über Cloudflare nicht erreichbar.")
                }
                if (code > 0) {
                    return@withContext UploadResponse(code = code, success = false, error = "Server meldet HTTP $code (${ioe.localizedMessage})")
                }
                return@withContext UploadResponse(code = 0, success = false, error = "Netzwerkunterbrechung beim Upload: ${ioe.localizedMessage ?: "Verbindung vom Server zurückgesetzt"}")
            }

            val code = try { conn.responseCode } catch (_: Exception) { 0 }
            if (code in 200..299 || code == 201 || code == 204) {
                UploadResponse(code = code, success = true, error = null)
            } else if (code == 401 || code == 403) {
                UploadResponse(code = code, success = false, error = "Authentifizierungsfehler ($code). Bitte Nextcloud App-Passwort prüfen.")
            } else if (code == 413) {
                UploadResponse(code = code, success = false, error = "Upload-Fehler: Datei überschreitet das Nextcloud-Server-Limit (HTTP 413).")
            } else if (code == 523) {
                UploadResponse(code = 523, success = false, error = "Cloudflare Error 523 (Origin Unreachable): Der Nextcloud-Server ist über Cloudflare derzeit nicht erreichbar.")
            } else if (code > 0) {
                UploadResponse(code = code, success = false, error = "HTTP-Fehler $code beim Upload")
            } else {
                UploadResponse(code = 0, success = false, error = "Upload abgebrochen: Keine Serverantwort erhalten")
            }
        } catch (e: Throwable) {
            val code = try { conn?.responseCode ?: 0 } catch (_: Exception) { 0 }
            val errorMsg = if (code == 401 || code == 403) {
                "Authentifizierungsfehler ($code). Bitte Nextcloud App-Passwort prüfen."
            } else if (code == 404 || code == 409) {
                "Zielordner nicht gefunden auf Server ($code)."
            } else if (code == 413) {
                "Upload-Fehler: Datei überschreitet das Nextcloud-Server-Limit (HTTP 413)."
            } else if (code == 523) {
                "Cloudflare Error 523 (Origin Unreachable): Nextcloud-Server über Cloudflare nicht erreichbar."
            } else if (code > 0) {
                "HTTP-Fehler $code beim Upload (${e.localizedMessage})"
            } else {
                "Upload-Fehler (${e.javaClass.simpleName}): ${e.localizedMessage ?: "Zeitüberschreitung / Verbindung abgebrochen"}"
            }
            UploadResponse(code = code, success = false, error = errorMsg)
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun uploadFileBytes(fileUrl: String, user: String, pass: String, data: ByteArray, contentType: String = "application/zip"): UploadResponse = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            conn = openConnection(fileUrl, user, pass, "PUT", customReadTimeoutMs = 120000).apply {
                doOutput = true
                setRequestProperty("Content-Type", contentType)
                setRequestProperty("Content-Length", data.size.toString())
            }

            try {
                conn.outputStream.use { os ->
                    os.write(data)
                    os.flush()
                }
            } catch (ioe: java.io.IOException) {
                val code = try { conn.responseCode } catch (_: Exception) { 0 }
                if (code == 401 || code == 403) {
                    return@withContext UploadResponse(code = code, success = false, error = "Authentifizierungsfehler ($code). Bitte Nextcloud App-Passwort prüfen.")
                }
                if (code == 404 || code == 409) {
                    return@withContext UploadResponse(code = code, success = false, error = "Zielordner existiert nicht auf dem Server ($code).")
                }
                if (code == 413) {
                    return@withContext UploadResponse(code = code, success = false, error = "Upload-Fehler: Datei überschreitet das Nextcloud-Server-Limit (HTTP 413).")
                }
                if (code > 0) {
                    return@withContext UploadResponse(code = code, success = false, error = "Server meldet HTTP $code (${ioe.localizedMessage})")
                }
            }

            val code = try { conn.responseCode } catch (_: Exception) { 0 }
            if (code in 200..299 || code == 201 || code == 204) {
                UploadResponse(code = code, success = true, error = null)
            } else if (code == 401 || code == 403) {
                UploadResponse(code = code, success = false, error = "Authentifizierungsfehler ($code). Bitte Nextcloud App-Passwort prüfen.")
            } else {
                UploadResponse(code = code, success = false, error = "HTTP-Fehler $code beim Upload")
            }
        } catch (e: Exception) {
            val code = try { conn?.responseCode ?: 0 } catch (_: Exception) { 0 }
            val errorMsg = if (code == 401 || code == 403) {
                "Authentifizierungsfehler ($code). Bitte Nextcloud App-Passwort prüfen."
            } else if (code == 404 || code == 409) {
                "Zielordner nicht gefunden auf Server ($code)."
            } else if (code == 413) {
                "Upload-Fehler: Datei überschreitet das Nextcloud-Server-Limit (HTTP 413)."
            } else if (code > 0) {
                "HTTP-Fehler $code beim Upload (${e.localizedMessage})"
            } else {
                "Upload-Fehler (${e.javaClass.simpleName}): ${e.localizedMessage ?: "Verbindung unterbrochen (Broken pipe)"}"
            }
            UploadResponse(code = code, success = false, error = errorMsg)
        } finally {
            conn?.disconnect()
        }
    }

    data class DownloadResponse(val code: Int, val bytes: ByteArray?, val error: String?)
    data class UploadResponse(val code: Int, val success: Boolean, val error: String?)
}
