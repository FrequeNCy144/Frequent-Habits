package com.example.widget

import android.content.Context
import android.content.res.Configuration

/**
 * Resolves whether the widget should be rendered in Dark Mode, Light Mode, or high-contrast E-Ink Mode.
 * Correctly evaluates user theme preferences, system day/night modes, and E-Ink display mode.
 */
object WidgetThemeHelper {

    fun isWidgetInDarkMode(context: Context): Boolean {
        val sharedPrefs = context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
        val habitPrefs = context.getSharedPreferences("habit_prefs", Context.MODE_PRIVATE)

        // 1. E-Ink Mode is ALWAYS pure light paper mode with high contrast (never dark on E-Paper)
        val isEInk = sharedPrefs.getBoolean("e_ink_mode_enabled", habitPrefs.getBoolean("e_ink_mode_enabled", false))
        if (isEInk) {
            return false
        }

        // 2. User-configured theme mode ("DARK", "LIGHT", or "SYSTEM")
        val themeMode = sharedPrefs.getString("theme_mode", habitPrefs.getString("theme_mode", null))
        if (themeMode != null) {
            when (themeMode) {
                "DARK" -> return true
                "LIGHT" -> return false
                "SYSTEM" -> {
                    val nightModeFlags = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                    return nightModeFlags == Configuration.UI_MODE_NIGHT_YES
                }
            }
        }

        // 3. Fallback to dark_mode_enabled if explicitly saved
        if (sharedPrefs.contains("dark_mode_enabled")) {
            return sharedPrefs.getBoolean("dark_mode_enabled", true)
        }
        if (habitPrefs.contains("dark_mode_enabled")) {
            return habitPrefs.getBoolean("dark_mode_enabled", true)
        }

        // 4. Default to current system night mode
        val nightModeFlags = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return nightModeFlags == Configuration.UI_MODE_NIGHT_YES
    }

    fun isEInkMode(context: Context): Boolean {
        val sharedPrefs = context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
        val habitPrefs = context.getSharedPreferences("habit_prefs", Context.MODE_PRIVATE)
        return sharedPrefs.getBoolean("e_ink_mode_enabled", habitPrefs.getBoolean("e_ink_mode_enabled", false))
    }
}
