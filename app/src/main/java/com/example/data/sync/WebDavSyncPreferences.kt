package com.example.data.sync

import android.content.Context
import android.content.SharedPreferences

object WebDavSyncPreferences {
    private const val PREFS_NAME = "webdav_sync_prefs"

    private const val KEY_SERVER_URL = "server_url"
    private const val KEY_USERNAME = "username"
    private const val KEY_PASSWORD = "password"
    private const val KEY_SYNC_FOLDER = "sync_folder"
    private const val KEY_AUTO_SYNC_ON_CHANGE = "auto_sync_on_change"
    private const val KEY_SYNC_ON_APP_START = "sync_on_app_start"
    private const val KEY_PERIODIC_INTERVAL = "periodic_interval_minutes"
    private const val KEY_WIFI_ONLY = "wifi_only"
    private const val KEY_LAST_SYNC_TIMESTAMP = "last_sync_timestamp"
    private const val KEY_LAST_SYNC_STATUS = "last_sync_status"
    private const val KEY_LAST_SYNC_ERROR_LOG = "last_sync_error_log"
    private const val KEY_PENDING_SYNC = "pending_sync"
    private const val KEY_SYNC_AUDIO_FILES = "sync_audio_files"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getServerUrl(context: Context): String =
        getPrefs(context).getString(KEY_SERVER_URL, "") ?: ""

    fun setServerUrl(context: Context, url: String) {
        getPrefs(context).edit().putString(KEY_SERVER_URL, url.trim()).apply()
    }

    fun getUsername(context: Context): String =
        getPrefs(context).getString(KEY_USERNAME, "") ?: ""

    fun setUsername(context: Context, username: String) {
        getPrefs(context).edit().putString(KEY_USERNAME, username.trim()).apply()
    }

    fun getPassword(context: Context): String =
        getPrefs(context).getString(KEY_PASSWORD, "") ?: ""

    fun setPassword(context: Context, pass: String) {
        getPrefs(context).edit().putString(KEY_PASSWORD, pass).apply()
    }

    fun getSyncFolder(context: Context): String =
        getPrefs(context).getString(KEY_SYNC_FOLDER, "habits_sync") ?: "habits_sync"

    fun setSyncFolder(context: Context, folder: String) {
        val clean = folder.trim().trim('/')
        getPrefs(context).edit().putString(KEY_SYNC_FOLDER, if (clean.isEmpty()) "habits_sync" else clean).apply()
    }

    fun isAutoSyncOnChange(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_AUTO_SYNC_ON_CHANGE, true)

    fun setAutoSyncOnChange(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_AUTO_SYNC_ON_CHANGE, enabled).apply()
    }

    fun isSyncOnAppStart(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_SYNC_ON_APP_START, true)

    fun setSyncOnAppStart(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_SYNC_ON_APP_START, enabled).apply()
    }

    fun getPeriodicIntervalMinutes(context: Context): Int =
        getPrefs(context).getInt(KEY_PERIODIC_INTERVAL, 0) // 0 = Aus

    fun setPeriodicIntervalMinutes(context: Context, minutes: Int) {
        getPrefs(context).edit().putInt(KEY_PERIODIC_INTERVAL, minutes).apply()
    }

    fun isWifiOnly(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_WIFI_ONLY, false)

    fun setWifiOnly(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_WIFI_ONLY, enabled).apply()
    }

    fun isSyncAudioFiles(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_SYNC_AUDIO_FILES, false)

    fun setSyncAudioFiles(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_SYNC_AUDIO_FILES, enabled).apply()
    }

    fun getLastSyncTimestamp(context: Context): Long =
        getPrefs(context).getLong(KEY_LAST_SYNC_TIMESTAMP, 0L)

    fun setLastSyncTimestamp(context: Context, timestamp: Long) {
        getPrefs(context).edit().putLong(KEY_LAST_SYNC_TIMESTAMP, timestamp).apply()
    }

    fun getLastSyncStatus(context: Context): String =
        getPrefs(context).getString(KEY_LAST_SYNC_STATUS, "") ?: ""

    fun setLastSyncStatus(context: Context, status: String) {
        getPrefs(context).edit().putString(KEY_LAST_SYNC_STATUS, status).apply()
    }

    fun getLastSyncErrorLog(context: Context): String =
        getPrefs(context).getString(KEY_LAST_SYNC_ERROR_LOG, "") ?: ""

    fun setLastSyncErrorLog(context: Context, log: String) {
        getPrefs(context).edit().putString(KEY_LAST_SYNC_ERROR_LOG, log).apply()
    }

    fun isSyncPending(context: Context): Boolean =
        getPrefs(context).getBoolean(KEY_PENDING_SYNC, false)

    fun setSyncPending(context: Context, pending: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_PENDING_SYNC, pending).apply()
    }

    fun isConfigured(context: Context): Boolean {
        val url = getServerUrl(context)
        return url.isNotEmpty() && (url.startsWith("http://") || url.startsWith("https://"))
    }

    fun clearCredentials(context: Context) {
        getPrefs(context).edit().clear().apply()
    }
}
