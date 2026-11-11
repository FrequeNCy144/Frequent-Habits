package com.example.data.sync

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

sealed class WebDavDiscoveryResult {
    data class Success(val resolvedUrl: String, val message: String) : WebDavDiscoveryResult()
    data class AuthRequired(val candidateUrl: String, val message: String) : WebDavDiscoveryResult()
    data class NotFound(val message: String) : WebDavDiscoveryResult()
    data class Error(val error: String) : WebDavDiscoveryResult()
}

object WebDavDiscoveryHelper {

    suspend fun discover(
        domainOrUrl: String,
        user: String,
        pass: String
    ): WebDavDiscoveryResult = withContext(Dispatchers.IO) {
        val cleanInput = WebDavClient.sanitizeUrl(domainOrUrl)
        if (cleanInput.isBlank()) {
            return@withContext WebDavDiscoveryResult.Error("Eingabe ist leer")
        }

        val parsedUrl = try {
            URL(cleanInput)
        } catch (e: Exception) {
            return@withContext WebDavDiscoveryResult.Error("Ungültige Domain oder URL")
        }

        val originHost = "${parsedUrl.protocol}://${parsedUrl.authority}".trimEnd('/')
        val currentPath = parsedUrl.path.trimEnd('/')

        val candidatePaths = mutableListOf<String>()

        if (currentPath.isNotEmpty() && currentPath != "/") {
            candidatePaths.add("$originHost$currentPath/")
            candidatePaths.add("$originHost$currentPath")
        }

        // 1. Nextcloud universal endpoint (works for both E-Mail and Username without user in path)
        candidatePaths.add("$originHost/remote.php/webdav/")

        // 2. Nextcloud / ownCloud RFC 6764 well-known discovery
        candidatePaths.add("$originHost/.well-known/webdav")

        // 3. User-specific endpoint (if username does not contain @)
        val encodedUser = try {
            URLEncoder.encode(user.trim(), "UTF-8").replace("+", "%20")
        } catch (e: Exception) {
            user.trim()
        }
        if (encodedUser.isNotBlank() && !user.contains("@")) {
            candidatePaths.add("$originHost/remote.php/dav/files/$encodedUser/")
            candidatePaths.add("$originHost/dav/files/$encodedUser/")
        }

        // 4. Generic WebDAV paths (Synology, QNAP, Apache, Nginx, MagentaCLOUD, etc.)
        candidatePaths.add("$originHost/webdav/")
        candidatePaths.add("$originHost/dav/")
        candidatePaths.add("$originHost/")

        var candidateWithAuthRequired: String? = null

        for (candidate in candidatePaths.distinct()) {
            val probe = probeEndpoint(candidate, user, pass)
            when (probe) {
                is ProbeOutcome.Success -> {
                    return@withContext WebDavDiscoveryResult.Success(
                        resolvedUrl = probe.finalUrl,
                        message = "WebDAV-Endpunkt gefunden!"
                    )
                }
                is ProbeOutcome.AuthRequired -> {
                    if (candidateWithAuthRequired == null) {
                        candidateWithAuthRequired = probe.finalUrl
                    }
                }
                is ProbeOutcome.Redirect -> {
                    val redirectedOutcome = probeEndpoint(probe.redirectTarget, user, pass)
                    when (redirectedOutcome) {
                        is ProbeOutcome.Success -> {
                            return@withContext WebDavDiscoveryResult.Success(
                                resolvedUrl = redirectedOutcome.finalUrl,
                                message = "WebDAV-Endpunkt via Redirect gefunden!"
                            )
                        }
                        is ProbeOutcome.AuthRequired -> {
                            if (candidateWithAuthRequired == null) {
                                candidateWithAuthRequired = redirectedOutcome.finalUrl
                            }
                        }
                        else -> { /* continue */ }
                    }
                }
                is ProbeOutcome.NotFound, is ProbeOutcome.Failed -> {
                    // Continue with next candidate
                }
            }
        }

        if (candidateWithAuthRequired != null) {
            return@withContext WebDavDiscoveryResult.AuthRequired(
                candidateUrl = candidateWithAuthRequired,
                message = "WebDAV-Server gefunden (Authentifizierung erforderlich)"
            )
        }

        WebDavDiscoveryResult.NotFound("Kein WebDAV-Endpunkt unter dieser Domain gefunden.")
    }

    private sealed class ProbeOutcome {
        data class Success(val finalUrl: String, val code: Int) : ProbeOutcome()
        data class AuthRequired(val finalUrl: String, val code: Int) : ProbeOutcome()
        data class Redirect(val redirectTarget: String) : ProbeOutcome()
        data class NotFound(val code: Int) : ProbeOutcome()
        data class Failed(val error: String) : ProbeOutcome()
    }

    private fun probeEndpoint(targetUrl: String, user: String, pass: String): ProbeOutcome {
        var conn: HttpURLConnection? = null
        try {
            val url = URL(targetUrl)
            conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 6000
                readTimeout = 6000
                requestMethod = "OPTIONS"
                instanceFollowRedirects = false
                if (user.isNotBlank() || pass.isNotBlank()) {
                    val token = "$user:$pass".toByteArray(Charsets.UTF_8)
                    val auth = "Basic " + android.util.Base64.encodeToString(token, android.util.Base64.NO_WRAP)
                    setRequestProperty("Authorization", auth)
                }
                setRequestProperty("User-Agent", "FrequentHabits-Android-WebDAV/1.0")
            }

            var code = conn.responseCode

            if (code == HttpURLConnection.HTTP_BAD_METHOD || code == 405 || code == HttpURLConnection.HTTP_NOT_IMPLEMENTED) {
                conn.disconnect()
                conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 6000
                    readTimeout = 6000
                    requestMethod = "HEAD"
                    instanceFollowRedirects = false
                    if (user.isNotBlank() || pass.isNotBlank()) {
                        val token = "$user:$pass".toByteArray(Charsets.UTF_8)
                        val auth = "Basic " + android.util.Base64.encodeToString(token, android.util.Base64.NO_WRAP)
                        setRequestProperty("Authorization", auth)
                    }
                    setRequestProperty("User-Agent", "FrequentHabits-Android-WebDAV/1.0")
                }
                code = conn.responseCode
            }

            if (code in listOf(301, 302, 307, 308)) {
                val location = conn.getHeaderField("Location")?.trim()
                if (!location.isNullOrBlank()) {
                    val resolvedRedirect = resolveRedirect(targetUrl, location)
                    return ProbeOutcome.Redirect(resolvedRedirect)
                }
            }

            return when {
                code in 200..299 || code == 207 -> ProbeOutcome.Success(cleanFolderUrl(targetUrl), code)
                code == 401 || code == 403 -> ProbeOutcome.AuthRequired(cleanFolderUrl(targetUrl), code)
                else -> ProbeOutcome.NotFound(code)
            }
        } catch (e: Exception) {
            return ProbeOutcome.Failed(e.message ?: "Verbindungsfehler")
        } finally {
            conn?.disconnect()
        }
    }

    private fun resolveRedirect(originUrl: String, rawLocation: String): String {
        val location = rawLocation.trim()
        if (location.startsWith("http://", ignoreCase = true) || location.startsWith("https://", ignoreCase = true)) {
            return WebDavClient.sanitizeUrl(location)
        }
        return try {
            val origin = URL(originUrl.trim())
            URL(origin, location).toString()
        } catch (e: Exception) {
            val base = originUrl.trim().trimEnd('/')
            val path = location.trimStart('/')
            "$base/$path"
        }
    }

    private fun cleanFolderUrl(url: String): String {
        return if (!url.endsWith("/")) "$url/" else url
    }
}
