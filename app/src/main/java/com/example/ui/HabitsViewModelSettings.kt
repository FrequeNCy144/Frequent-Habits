package com.example.ui

import android.content.Context
import android.content.SharedPreferences
import com.example.HabitWidgetProvider
import com.example.NotificationHelper
import com.example.ui.theme.updateAccentColors
import com.example.ui.theme.updateThemeColors

internal fun SharedPreferences.safeGetString(key: String, def: String): String =
    try { getString(key, def) ?: def } catch (_: ClassCastException) { def }

internal fun SharedPreferences.safeGetInt(key: String, def: Int): Int =
    try { getInt(key, def) } catch (_: ClassCastException) { def }

internal fun SharedPreferences.safeGetBoolean(key: String, def: Boolean): Boolean =
    try { getBoolean(key, def) } catch (_: ClassCastException) { def }

internal fun SharedPreferences.safeGetFloat(key: String, def: Float): Float =
    try { getFloat(key, def) } catch (_: ClassCastException) { def }

internal fun SharedPreferences.safeGetStringSet(key: String, def: Set<String>): Set<String> =
    try { getStringSet(key, def)?.toSet() ?: def } catch (_: ClassCastException) { def }

private fun HabitsViewModel.mirrorSettingsWrite(commitSync: Boolean = false, block: SharedPreferences.Editor.() -> Unit) {
    val now = System.currentTimeMillis()
    val appEditor = sharedPrefs.edit().apply {
        block()
        putLong("settings_updated_at", now)
    }
    val legacyEditor = getApplication<android.app.Application>()
        .getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
        .edit()
        .apply {
            block()
            putLong("settings_updated_at", now)
        }
    if (commitSync) {
        appEditor.commit()
        legacyEditor.commit()
    } else {
        appEditor.apply()
        legacyEditor.apply()
    }
}

fun HabitsViewModel.setLanguage(lang: String) {
    _language.value = lang
    mirrorSettingsWrite { putString("language", lang) }
}

fun HabitsViewModel.setAccentColorName(name: String) {
    _accentColorName.value = name
    mirrorSettingsWrite { putString("accent_color_name", name) }
    try {
        getApplication<android.app.Application>()
            .getSharedPreferences("habit_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("accent_color_name", name)
            .apply()
    } catch (_: Exception) {}
    if (name.equals("SYSTEM", ignoreCase = true)) {
        try { HabitIconMapping.initSystemAccentColor(getApplication()) } catch (_: Exception) {}
    }
    updateAccentColors(name)
    HabitWidgetProvider.triggerUpdate(getApplication(), fullUpdate = true)
}

fun HabitsViewModel.setThemeMode(mode: String) {
    _themeMode.value = mode
    mirrorSettingsWrite(commitSync = true) { putString("theme_mode", mode) }
    try {
        getApplication<android.app.Application>()
            .getSharedPreferences("habit_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("theme_mode", mode)
            .commit()
    } catch (_: Exception) {}
    when (mode) {
        "DARK" -> {
            _darkModeEnabled.value = true
            mirrorSettingsWrite(commitSync = true) { putBoolean("dark_mode_enabled", true) }
            updateThemeColors(true, isEInk = _eInkModeEnabled.value)
        }
        "LIGHT" -> {
            _darkModeEnabled.value = false
            mirrorSettingsWrite(commitSync = true) { putBoolean("dark_mode_enabled", false) }
            updateThemeColors(false, isEInk = _eInkModeEnabled.value)
        }
        else -> {
            setAccentColorName("SYSTEM")
        }
    }
    HabitWidgetProvider.triggerUpdate(getApplication(), fullUpdate = true)
}

fun HabitsViewModel.setDarkModeEnabled(enabled: Boolean) {
    setThemeMode(if (enabled) "DARK" else "LIGHT")
}

fun HabitsViewModel.setEInkModeEnabled(enabled: Boolean) {
    _eInkModeEnabled.value = enabled
    com.example.data.EInkPreferences.setEInkModeEnabled(getApplication(), enabled)
    updateThemeColors(if (enabled) false else _darkModeEnabled.value, isEInk = enabled)
    HabitWidgetProvider.triggerUpdate(getApplication(), fullUpdate = true)
}

fun HabitsViewModel.setWidgetScale(scale: Float) {
    _widgetScale.value = scale
    sharedPrefs.edit().putFloat("widget_scale", scale.coerceIn(1.0f, 1.5f)).apply()
    com.example.data.WidgetPreferences.setWidgetScale(getApplication(), scale)
    HabitWidgetProvider.triggerUpdate(getApplication(), fullUpdate = true)
}

fun HabitsViewModel.setWidgetOpacity(opacity: Float) {
    val clamped = opacity.coerceIn(0f, 1f)
    _widgetOpacity.value = clamped
    mirrorSettingsWrite(commitSync = true) { putFloat("widget_opacity", clamped) }
    HabitWidgetProvider.triggerUpdate(getApplication(), fullUpdate = true)
}

fun HabitsViewModel.setVibrationEnabled(enabled: Boolean) {
    _vibrationEnabled.value = enabled
    mirrorSettingsWrite { putBoolean("vibration_enabled", enabled) }
}

fun HabitsViewModel.setInfoCardsEnabled(enabled: Boolean) {
    _infoCardsEnabled.value = enabled
    mirrorSettingsWrite { putBoolean("info_cards_enabled", enabled) }
}

fun HabitsViewModel.setColoredFolderCardsEnabled(enabled: Boolean) {
    _coloredFolderCardsEnabled.value = enabled
    mirrorSettingsWrite { putBoolean("colored_folder_cards_enabled", enabled) }
}

fun HabitsViewModel.setReviewNotificationsEnabled(enabled: Boolean) {
    _reviewNotificationsEnabled.value = enabled
    mirrorSettingsWrite { putBoolean("notifications_enabled", enabled) }
    NotificationHelper.scheduleReviewNotifications(getApplication())
}

fun HabitsViewModel.setMonthlyReviewEnabled(enabled: Boolean) {
    _monthlyReviewEnabled.value = enabled
    mirrorSettingsWrite { putBoolean("monthly_review_enabled", enabled) }
    NotificationHelper.scheduleReviewNotifications(getApplication())
}

fun HabitsViewModel.setInsightNotificationsEnabled(enabled: Boolean) {
    _insightNotificationsEnabled.value = enabled
    mirrorSettingsWrite { putBoolean("insight_notifications_enabled", enabled) }
    if (enabled) {
        NotificationHelper.scheduleSmartInsightNotifications(getApplication())
    } else {
        NotificationHelper.cancelSmartInsightNotifications(getApplication())
    }
}

fun HabitsViewModel.setSmartInsightsInAppEnabled(enabled: Boolean) {
    _smartInsightsInAppEnabled.value = enabled
    mirrorSettingsWrite { putBoolean("smart_insights_in_app_enabled", enabled) }
}

fun HabitsViewModel.setYearlyReviewEnabled(enabled: Boolean) {
    _yearlyReviewEnabled.value = enabled
    mirrorSettingsWrite { putBoolean("yearly_review_enabled", enabled) }
    NotificationHelper.scheduleReviewNotifications(getApplication())
}

fun HabitsViewModel.setOnboarded(completed: Boolean) {
    _hasOnboarded.value = completed
    mirrorSettingsWrite { putBoolean("has_onboarded", completed) }
}

fun HabitsViewModel.resetOnboarding() {
    setOnboarded(false)
}

fun HabitsViewModel.triggerFirstHabitSymbolLegendIfNeeded() {
    val alreadyShown = sharedPrefs.safeGetBoolean("has_shown_first_habit_symbol_legend", false)
    if (!alreadyShown) {
        mirrorSettingsWrite { putBoolean("has_shown_first_habit_symbol_legend", true) }
        _showFirstHabitSymbolLegend.value = true
    }
}

fun HabitsViewModel.dismissFirstHabitSymbolLegend() {
    mirrorSettingsWrite { putBoolean("has_shown_first_habit_symbol_legend", true) }
    _showFirstHabitSymbolLegend.value = false
}

fun HabitsViewModel.setGameMode(mode: String, activeHabitCount: Int = 0) {
    _gameMode.value = mode
    mirrorSettingsWrite { putString("game_mode", mode) }
    if (mode == "STORY") {
        val currentUnlocked = _unlockedStorySlots.value
        if (activeHabitCount > currentUnlocked) {
            setUnlockedStorySlots(activeHabitCount)
        }
    }
}

fun HabitsViewModel.setUnlockedStorySlots(slots: Int) {
    val count = slots.coerceAtLeast(1)
    _unlockedStorySlots.value = count
    mirrorSettingsWrite { putInt("unlocked_story_slots", count) }
}

fun HabitsViewModel.canCreateNewHabit(currentCount: Int): Boolean {
    if (_gameMode.value == "FREE") return true
    return currentCount < _unlockedStorySlots.value
}

fun HabitsViewModel.setNotificationsEnabled(enabled: Boolean) {
    _notificationsEnabled.value = enabled
    mirrorSettingsWrite { putBoolean("reminder_enabled", enabled) }
    if (enabled) {
        NotificationHelper.scheduleReminder(getApplication(), _notificationsHour.value, _notificationsMinute.value)
    } else {
        NotificationHelper.cancelReminder(getApplication())
    }
}

fun HabitsViewModel.unlockSaskia() {
    _isSaskiaUnlocked.value = true
    mirrorSettingsWrite { putBoolean("is_saskia_unlocked", true) }
}

fun HabitsViewModel.updateNotificationTime(hour: Int, minute: Int) {
    _notificationsHour.value = hour
    _notificationsMinute.value = minute
    mirrorSettingsWrite { putInt("reminder_hour", hour); putInt("reminder_minute", minute) }
    if (_notificationsEnabled.value) {
        NotificationHelper.scheduleReminder(getApplication(), hour, minute)
    }
}
