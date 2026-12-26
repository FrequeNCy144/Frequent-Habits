package com.example.widget

import android.content.Context
import android.content.res.Configuration

/**
 * Resolves whether the widget should be rendered in Dark Mode, Light Mode, or high-contrast E-Ink Mode.
 * Supports both global app theme settings and per-widget overrides configured via HabitWidgetConfigActivity.
 */
object WidgetThemeHelper {

    fun isWidgetInDarkMode(context: Context): Boolean {
        val appPrefs = context.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
        val sharedPrefs = context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
        val habitPrefs = context.getSharedPreferences("habit_prefs", Context.MODE_PRIVATE)

        // 1. E-Ink Mode is ALWAYS pure light paper mode with high contrast (never dark on E-Paper)
        if (isEInkMode(context)) {
            return false
        }

        // 2. User-configured theme mode ("DARK", "LIGHT", or "SYSTEM")
        val themeMode = appPrefs.getString("theme_mode", null)
            ?: sharedPrefs.getString("theme_mode", null)
            ?: habitPrefs.getString("theme_mode", null)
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
        if (appPrefs.contains("dark_mode_enabled")) {
            return appPrefs.getBoolean("dark_mode_enabled", true)
        }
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

    fun isWidgetInDarkMode(context: Context, widgetId: Int): Boolean {
        if (widgetId <= 0) return isWidgetInDarkMode(context)
        return when (WidgetConfigPreferences.getWidgetConfig(context, widgetId).themeMode) {
            WidgetThemeOverride.DARK -> true
            WidgetThemeOverride.LIGHT -> false
            WidgetThemeOverride.E_INK -> false
            WidgetThemeOverride.SYSTEM -> {
                val nightModeFlags = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                nightModeFlags == Configuration.UI_MODE_NIGHT_YES
            }
            WidgetThemeOverride.FOLLOW_APP -> isWidgetInDarkMode(context)
        }
    }

    fun isEInkMode(context: Context): Boolean {
        return com.example.data.EInkPreferences.isEInkModeEnabled(context)
    }

    fun isEInkMode(context: Context, widgetId: Int): Boolean {
        if (widgetId <= 0) return isEInkMode(context)
        return when (WidgetConfigPreferences.getWidgetConfig(context, widgetId).themeMode) {
            WidgetThemeOverride.E_INK -> true
            WidgetThemeOverride.DARK,
            WidgetThemeOverride.LIGHT,
            WidgetThemeOverride.SYSTEM -> false
            WidgetThemeOverride.FOLLOW_APP -> isEInkMode(context)
        }
    }
}
