package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages device-local E-Ink mode preferences.
 * This setting is strictly local to the device and is NEVER synchronized via WebDAV or cloud backup,
 * allowing devices like an Onyx Boox Note Mini C to run in high-contrast 0ms E-Ink mode while
 * other devices (e.g. smartphones) remain in dark mode with smooth animations.
 */
object EInkPreferences {
    private const val PREFS_NAME = "habits_settings"
    private const val KEY_EINK_MODE = "e_ink_mode_enabled"

    private val _eInkModeState = MutableStateFlow(false)
    val eInkModeState: StateFlow<Boolean> = _eInkModeState.asStateFlow()

    private var isInitialized = false

    fun init(context: Context) {
        if (!isInitialized) {
            val p1 = try { getPrefs(context).getBoolean(KEY_EINK_MODE, false) } catch (_: Throwable) { false }
            val p2 = try { context.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE).getBoolean(KEY_EINK_MODE, false) } catch (_: Throwable) { false }
            val p3 = try { context.getSharedPreferences("habit_prefs", Context.MODE_PRIVATE).getBoolean(KEY_EINK_MODE, false) } catch (_: Throwable) { false }
            _eInkModeState.value = p1 || p2 || p3
            isInitialized = true
        }
    }

    fun isEInkModeEnabled(context: Context): Boolean {
        if (!isInitialized) {
            init(context)
        }
        return _eInkModeState.value
    }

    fun setEInkModeEnabled(context: Context, enabled: Boolean) {
        try {
            getPrefs(context).edit().putBoolean(KEY_EINK_MODE, enabled).commit()
        } catch (_: Throwable) {}
        try {
            context.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_EINK_MODE, enabled)
                .commit()
        } catch (_: Throwable) {}
        try {
            context.getSharedPreferences("habit_prefs", Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_EINK_MODE, enabled)
                .commit()
        } catch (_: Throwable) {}

        _eInkModeState.value = enabled
    }

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
}
