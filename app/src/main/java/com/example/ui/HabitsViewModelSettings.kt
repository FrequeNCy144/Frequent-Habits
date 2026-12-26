package com.example.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.viewModelScope
import com.example.HabitWidgetProvider
import com.example.NotificationHelper
import com.example.ui.theme.updateAccentColors
import com.example.ui.theme.updateThemeColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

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

internal fun HabitsViewModel.mirrorSettingsWrite(commitSync: Boolean = false, block: SharedPreferences.Editor.() -> Unit) {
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

fun HabitsViewModel.setChristmasDecorEnabled(enabled: Boolean) {
    _christmasDecorEnabled.value = enabled
    mirrorSettingsWrite { putBoolean("christmas_decor_enabled", enabled) }
}

fun HabitsViewModel.setNewYearsEveDecorEnabled(enabled: Boolean) {
    _newYearsEveDecorEnabled.value = enabled
    mirrorSettingsWrite { putBoolean("new_years_eve_decor_enabled", enabled) }
}

fun HabitsViewModel.setMoveCompletedToBottom(enabled: Boolean) {
    _moveCompletedToBottom.value = enabled
    mirrorSettingsWrite(commitSync = true) { putBoolean("move_completed_to_bottom", enabled) }
    HabitWidgetProvider.triggerUpdate(getApplication(), fullUpdate = true)
}

fun HabitsViewModel.setReviewNotificationsEnabled(enabled: Boolean) {
    _reviewNotificationsEnabled.value = enabled
    mirrorSettingsWrite(commitSync = true) { putBoolean("notifications_enabled", enabled) }
    if (enabled) {
        NotificationHelper.rescheduleAllAlarms(getApplication())
    } else {
        NotificationHelper.cancelAllScheduledHabitAlarms(getApplication())
        NotificationHelper.scheduleReviewNotifications(getApplication())
    }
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

fun HabitsViewModel.setCatchUpInsightsEnabled(enabled: Boolean) {
    _catchUpInsightsEnabled.value = enabled
    mirrorSettingsWrite { putBoolean("catch_up_insights_enabled", enabled) }
    NotificationHelper.scheduleSmartInsightNotifications(getApplication())
}

fun HabitsViewModel.setYearlyReviewEnabled(enabled: Boolean) {
    _yearlyReviewEnabled.value = enabled
    mirrorSettingsWrite { putBoolean("yearly_review_enabled", enabled) }
    NotificationHelper.scheduleReviewNotifications(getApplication())
}

fun HabitsViewModel.setOnboarded(completed: Boolean) {
    _hasOnboarded.value = completed
    if (completed) {
        _hasCompletedInitialOnboarding.value = true
        mirrorSettingsWrite {
            putBoolean("has_onboarded", true)
            putBoolean("has_completed_initial_onboarding", true)
            putInt(HabitsViewModel.PREF_ONBOARDING_VERSION, HabitsViewModel.CURRENT_ONBOARDING_VERSION)
        }
    } else {
        mirrorSettingsWrite { putBoolean("has_onboarded", false) }
    }
}

fun HabitsViewModel.resetOnboarding() {
    _hasCompletedInitialOnboarding.value = true
    mirrorSettingsWrite { putBoolean("has_completed_initial_onboarding", true) }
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

fun HabitsViewModel.triggerFirstMissedDayGuideIfNeeded() {
    val alreadyShown = sharedPrefs.safeGetBoolean("has_shown_first_missed_day_guide", false)
    if (!alreadyShown) {
        mirrorSettingsWrite { putBoolean("has_shown_first_missed_day_guide", true) }
        _showFirstMissedDayGuide.value = true
    }
}

fun HabitsViewModel.dismissFirstMissedDayGuide() {
    mirrorSettingsWrite { putBoolean("has_shown_first_missed_day_guide", true) }
    _showFirstMissedDayGuide.value = false
}

fun HabitsViewModel.requestOpenCatchUpSheet() {
    _openCatchUpSheetEvent.value = _openCatchUpSheetEvent.value + 1
}

fun HabitsViewModel.hasExistingHabits(): Boolean =
    allHabits.value.isNotEmpty() || archivedHabits.value.isNotEmpty()

fun HabitsViewModel.canSelectStoryModeInOnboarding(): Boolean {
    if (_storyModeCompleted.value || _storyModeExited.value) return false
    if (_hasCompletedInitialOnboarding.value && _gameMode.value == "FREE") return false
    if (hasExistingHabits() && _gameMode.value == "FREE") return false
    return true
}

fun HabitsViewModel.setGameMode(mode: String, activeHabitCount: Int = 0, allowFromOnboarding: Boolean = false) {
    val current = _gameMode.value
    if (allowFromOnboarding && hasExistingHabits() && mode != current) {
        return
    }
    if (mode == "STORY") {
        val allowed = if (allowFromOnboarding) {
            canSelectStoryModeInOnboarding()
        } else {
            !_storyModeCompleted.value &&
                !_storyModeExited.value &&
                !(_hasOnboarded.value && current == "FREE") &&
                !(_hasCompletedInitialOnboarding.value && current == "FREE")
        }
        if (!allowed) {
            return
        }
    }
    _gameMode.value = mode
    mirrorSettingsWrite { putString(com.example.data.StoryModeEngine.PREF_GAME_MODE, mode) }
    if (mode == "STORY") {
        val currentUnlocked = _unlockedStorySlots.value.coerceAtLeast(1)
        if (activeHabitCount > currentUnlocked) {
            setUnlockedStorySlots(activeHabitCount)
        }
        if (_storyCycleStartDate.value.isBlank()) {
            val todayStr = com.example.data.EffectiveDateHelper.todayString(getApplication())
            _storyCycleStartDate.value = todayStr
            mirrorSettingsWrite { putString(com.example.data.StoryModeEngine.PREF_CYCLE_START_DATE, todayStr) }
        }
    } else if (mode == "FREE" && current == "STORY" && (!allowFromOnboarding || _hasCompletedInitialOnboarding.value)) {
        _storyModeExited.value = true
        mirrorSettingsWrite { putBoolean(com.example.data.StoryModeEngine.PREF_STORY_EXITED, true) }
    }
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.leaveStoryModePermanently() {
    _storyModeExited.value = true
    _gameMode.value = "FREE"
    mirrorSettingsWrite {
        putBoolean(com.example.data.StoryModeEngine.PREF_STORY_EXITED, true)
        putString(com.example.data.StoryModeEngine.PREF_GAME_MODE, "FREE")
    }
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.setUnlockedStorySlots(slots: Int) {
    val count = slots.coerceAtLeast(1)
    _unlockedStorySlots.value = count
    mirrorSettingsWrite { putInt(com.example.data.StoryModeEngine.PREF_UNLOCKED_SLOTS, count) }
}

fun HabitsViewModel.advanceStoryModeSlot(emitEvent: Boolean = true) {
    val currentSlots = _unlockedStorySlots.value.coerceAtLeast(1)
    if (currentSlots >= com.example.data.StoryModeEngine.TOTAL_CHAPTERS) {
        graduateStoryModeToFreePlay(emitEvent = emitEvent)
        return
    }
    val nextSlots = currentSlots + 1
    val todayStr = com.example.data.EffectiveDateHelper.todayString(getApplication())
    _unlockedStorySlots.value = nextSlots
    _storyCycleStartDate.value = todayStr
    mirrorSettingsWrite {
        putInt(com.example.data.StoryModeEngine.PREF_UNLOCKED_SLOTS, nextSlots)
        putString(com.example.data.StoryModeEngine.PREF_CYCLE_START_DATE, todayStr)
    }
    if (emitEvent) {
        _storyMilestoneEvent.value = com.example.data.StoryMilestoneEvent.SlotUnlocked(
            newSlotCount = nextSlots,
            completedChapter = currentSlots
        )
    }
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.restartCurrentStoryCycle() {
    val todayStr = com.example.data.EffectiveDateHelper.todayString(getApplication())
    _storyCycleStartDate.value = todayStr
    mirrorSettingsWrite { putString(com.example.data.StoryModeEngine.PREF_CYCLE_START_DATE, todayStr) }
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.dismissStoryMilestoneEvent() {
    _storyMilestoneEvent.value = null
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

fun HabitsViewModel.applyFrequencyPreset(preset: com.example.data.FrequencyPreset) {
    com.example.data.FrequencyDisciplinePreferences.applyPreset(getApplication(), preset)
    NotificationHelper.scheduleSmartInsightNotifications(getApplication())
    HabitWidgetProvider.triggerUpdate(getApplication(), fullUpdate = true)
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.setPauseMode(mode: com.example.data.PauseMode) {
    com.example.data.FrequencyDisciplinePreferences.setPauseMode(getApplication(), mode)
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.setDefaultCarryOverEnabled(enabled: Boolean) {
    com.example.data.FrequencyDisciplinePreferences.setDefaultCarryOverEnabled(getApplication(), enabled)
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.setMinimalViablePromptEnabled(enabled: Boolean) {
    com.example.data.FrequencyDisciplinePreferences.setMinimalViablePromptEnabled(getApplication(), enabled)
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.setDefaultChallengeSuccessRate(rate: Int) {
    com.example.data.FrequencyDisciplinePreferences.setDefaultChallengeSuccessRate(getApplication(), rate)
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.setRequireWhyOnCreate(enabled: Boolean) {
    com.example.data.FrequencyDisciplinePreferences.setRequireWhyOnCreate(getApplication(), enabled)
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.setTooManyHabitsThreshold(threshold: Int) {
    com.example.data.FrequencyDisciplinePreferences.setTooManyHabitsThreshold(getApplication(), threshold)
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.setDefaultChallengeModeEnabled(enabled: Boolean) {
    com.example.data.FrequencyDisciplinePreferences.setDefaultChallengeModeEnabled(getApplication(), enabled)
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.selectCustomPreset() {
    com.example.data.FrequencyDisciplinePreferences.selectCustomPreset(getApplication())
    NotificationHelper.scheduleSmartInsightNotifications(getApplication())
    HabitWidgetProvider.triggerUpdate(getApplication(), fullUpdate = true)
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.setCustomPresetName(name: String) {
    com.example.data.FrequencyDisciplinePreferences.setCustomPresetName(getApplication(), name)
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.applyCustomFrequencySettings(
    customName: String,
    pendingWindowDays: Int,
    defaultCarryOverEnabled: Boolean,
    pauseMode: com.example.data.PauseMode,
    pauseDaysPerCredit: Int,
    pauseMaxCredits: Int,
    minimalViablePromptEnabled: Boolean,
    defaultChallengeSuccessRate: Int,
    requireWhyOnCreate: Boolean,
    tooManyHabitsThreshold: Int = com.example.data.FrequencyDisciplinePreferences.currentSettings().tooManyHabitsThreshold,
    defaultChallengeModeEnabled: Boolean = com.example.data.FrequencyDisciplinePreferences.currentSettings().defaultChallengeModeEnabled
) {
    com.example.data.FrequencyDisciplinePreferences.applyCustomSettings(
        context = getApplication(),
        customName = customName,
        pendingWindowDays = pendingWindowDays,
        defaultCarryOverEnabled = defaultCarryOverEnabled,
        pauseMode = pauseMode,
        pauseDaysPerCredit = pauseDaysPerCredit,
        pauseMaxCredits = pauseMaxCredits,
        minimalViablePromptEnabled = minimalViablePromptEnabled,
        defaultChallengeSuccessRate = defaultChallengeSuccessRate,
        requireWhyOnCreate = requireWhyOnCreate,
        tooManyHabitsThreshold = tooManyHabitsThreshold,
        defaultChallengeModeEnabled = defaultChallengeModeEnabled
    )
    NotificationHelper.scheduleSmartInsightNotifications(getApplication())
    HabitWidgetProvider.triggerUpdate(getApplication(), fullUpdate = true)
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.applyFrequencyDefaultsToExistingHabits(
    applyCarryOver: Boolean,
    applyChallengeRate: Boolean,
    applyChallengeMode: Boolean
) {
    if (!applyCarryOver && !applyChallengeRate && !applyChallengeMode) return
    val settings = com.example.data.FrequencyDisciplinePreferences.currentSettings()
    viewModelScope.launch(Dispatchers.IO) {
        val activeHabits = repository.getAllHabitsRaw().filter { !it.isArchived }
        val updated = activeHabits.mapNotNull { habit ->
            var nextHabit = habit
            var changed = false

            if (applyCarryOver && com.example.data.HabitSchedulePackageCHelper.supportsCarryOver(nextHabit)) {
                val updatedSpec = com.example.data.HabitSchedulePackageCHelper.withCarryOver(
                    nextHabit.specificDays,
                    settings.defaultCarryOverEnabled
                )
                if (updatedSpec != nextHabit.specificDays) {
                    nextHabit = nextHabit.copy(specificDays = updatedSpec)
                    changed = true
                }
            }

            if (applyChallengeMode) {
                val targetFinishable = settings.defaultChallengeModeEnabled
                val targetMode = if (targetFinishable) "SUCCESS_RATE" else "ACCUMULATE"
                val targetTotal = if (targetFinishable) (nextHabit.totalTargetValue ?: 30f) else nextHabit.totalTargetValue
                if (nextHabit.isFinishable != targetFinishable ||
                    nextHabit.challengeMode != targetMode ||
                    nextHabit.totalTargetValue != targetTotal
                ) {
                    nextHabit = nextHabit.copy(
                        isFinishable = targetFinishable,
                        challengeMode = targetMode,
                        totalTargetValue = targetTotal
                    )
                    changed = true
                }
            }

            if (applyChallengeRate && nextHabit.challengeSuccessRate != settings.defaultChallengeSuccessRate) {
                nextHabit = nextHabit.copy(challengeSuccessRate = settings.defaultChallengeSuccessRate)
                changed = true
            }

            if (changed) nextHabit else null
        }

        if (updated.isNotEmpty()) {
            repository.updateHabits(updated)
            HabitWidgetProvider.triggerUpdate(getApplication(), fullUpdate = true)
            com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
        }
    }
}

fun HabitsViewModel.setPauseDaysPerCredit(days: Int) {
    com.example.data.FrequencyDisciplinePreferences.setPauseDaysPerCredit(getApplication(), days)
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.setPauseMaxCredits(maxCredits: Int) {
    com.example.data.FrequencyDisciplinePreferences.setPauseMaxCredits(getApplication(), maxCredits)
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.graduateStoryModeToFreePlay(emitEvent: Boolean = true) {
    val wasCompleted = _storyModeCompleted.value
    _storyModeCompleted.value = true
    _storyModeExited.value = true
    _gameMode.value = "FREE"
    _unlockedStorySlots.value = _unlockedStorySlots.value.coerceAtLeast(com.example.data.StoryModeEngine.TOTAL_CHAPTERS)
    mirrorSettingsWrite {
        putBoolean(com.example.data.StoryModeEngine.PREF_STORY_COMPLETED, true)
        putBoolean(com.example.data.StoryModeEngine.PREF_STORY_EXITED, true)
        putString(com.example.data.StoryModeEngine.PREF_GAME_MODE, "FREE")
        putInt(com.example.data.StoryModeEngine.PREF_UNLOCKED_SLOTS, _unlockedStorySlots.value)
    }
    if (emitEvent && !wasCompleted) {
        _storyMilestoneEvent.value = com.example.data.StoryMilestoneEvent.GraduatedToFreePlay
    }
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.setSuppressTooManyHabitsWarning(suppress: Boolean) {
    _suppressTooManyHabitsWarning.value = suppress
    mirrorSettingsWrite { putBoolean("suppress_too_many_habits_warning", suppress) }
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

