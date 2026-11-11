package com.example.data.sync

import org.json.JSONObject
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

data class ScannedWebDavCredentials(
    val serverUrl: String,
    val username: String = "",
    val password: String = "",
    val syncFolder: String? = null
)

object WebDavQrParser {

    fun parse(rawText: String): ScannedWebDavCredentials? {
        val text = rawText.trim()
        if (text.isEmpty()) return null

        // 1. Nextcloud Custom Scheme: nc://login/server:<url>&user:<user>&password:<pass>
        if (text.startsWith("nc://login/")) {
            return parseNextcloudScheme(text)
        }

        // 2. JSON Format: {"server":"...", "loginName":"...", "appPassword":"..."}
        if (text.startsWith("{") && text.endsWith("}")) {
            val jsonResult = parseJson(text)
            if (jsonResult != null) return jsonResult
        }

        // 3. URL with embedded credentials: https://user:pass@host/path
        if (text.startsWith("http://") || text.startsWith("https://")) {
            val urlResult = parseHttpUrlWithAuth(text)
            if (urlResult != null) return urlResult
        }

        // 4. Plain domain or URL
        if (text.contains(".") && !text.contains(" ") && !text.contains("\n")) {
            return ScannedWebDavCredentials(serverUrl = text)
        }

        return null
    }

    private fun parseNextcloudScheme(text: String): ScannedWebDavCredentials? {
        // Example: nc://login/server:https%3A%2F%2Fnextcloud.com&user:john&password:secret
        val content = text.removePrefix("nc://login/")
        val params = content.split("&")
        var server = ""
        var user = ""
        var pass = ""

        for (param in params) {
            val colonIndex = param.indexOf(':')
            if (colonIndex > 0) {
                val key = param.substring(0, colonIndex).trim()
                val value = decodeUrl(param.substring(colonIndex + 1).trim())
                when (key) {
                    "server" -> server = value
                    "user", "loginName", "username" -> user = value
                    "password", "appPassword", "token" -> pass = value
                }
            }
        }

        if (server.isNotBlank()) {
            return ScannedWebDavCredentials(
                serverUrl = server,
                username = user,
                password = pass
            )
        }
        return null
    }

    private fun parseJson(text: String): ScannedWebDavCredentials? {
        return try {
            val json = JSONObject(text)
            val server = json.optString("server", json.optString("url", json.optString("domain", "")))
            val user = json.optString("loginName", json.optString("user", json.optString("username", "")))
            val pass = json.optString("appPassword", json.optString("password", json.optString("token", "")))
            val folder = json.optString("syncFolder", json.optString("folder", ""))

            if (server.isNotBlank()) {
                ScannedWebDavCredentials(
                    serverUrl = server,
                    username = user,
                    password = pass,
                    syncFolder = if (folder.isNotBlank()) folder else null
                )
            } else null
        } catch (e: Exception) {
            null
        }
    }

    private fun parseHttpUrlWithAuth(text: String): ScannedWebDavCredentials? {
        return try {
            val javaUrl = java.net.URI(text).toURL()
            val userInfo = javaUrl.userInfo
            if (!userInfo.isNullOrBlank() && userInfo.contains(":")) {
                val parts = userInfo.split(":", limit = 2)
                val user = decodeUrl(parts[0])
                val pass = decodeUrl(parts[1])
                // Reconstruct clean URL without credentials
                val portStr = if (javaUrl.port != -1 && javaUrl.port != javaUrl.defaultPort) ":${javaUrl.port}" else ""
                val cleanUrl = "${javaUrl.protocol}://${javaUrl.host}$portStr${javaUrl.path}"
                ScannedWebDavCredentials(serverUrl = cleanUrl, username = user, password = pass)
            } else {
                ScannedWebDavCredentials(serverUrl = text)
            }
        } catch (e: Exception) {
            ScannedWebDavCredentials(serverUrl = text)
        }
    }

    private fun decodeUrl(value: String): String {
        return try {
            URLDecoder.decode(value, StandardCharsets.UTF_8.name())
        } catch (e: Exception) {
            value
        }
    }
}
