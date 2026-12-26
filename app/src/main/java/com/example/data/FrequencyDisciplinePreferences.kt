package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class PauseMode(val id: String) {
    FREE("FREE"),
    EARNED("EARNED");

    companion object {
        fun fromId(raw: String?): PauseMode = when (raw?.uppercase()) {
            "EARNED" -> EARNED
            else -> FREE
        }
    }
}

enum class FrequencyPreset(
    val id: String,
    val defaultDisplayName: String,
    val pendingWindowDays: Int,
    val defaultCarryOverEnabled: Boolean,
    val pauseMode: PauseMode,
    val pauseDaysPerCredit: Int,
    val pauseMaxCredits: Int,
    val minimalViablePromptEnabled: Boolean,
    val defaultChallengeSuccessRate: Int,
    val requireWhyOnCreate: Boolean,
    val tooManyHabitsThreshold: Int,
    val defaultChallengeModeEnabled: Boolean
) {
    HARMONIC(
        id = "HARMONIC",
        defaultDisplayName = "Harmonic",
        pendingWindowDays = 14,
        defaultCarryOverEnabled = true,
        pauseMode = PauseMode.FREE,
        pauseDaysPerCredit = 5,
        pauseMaxCredits = 3,
        minimalViablePromptEnabled = true,
        defaultChallengeSuccessRate = 75,
        requireWhyOnCreate = false,
        tooManyHabitsThreshold = 6,
        defaultChallengeModeEnabled = false
    ),
    FOCUSED(
        id = "FOCUSED",
        defaultDisplayName = "Focused",
        pendingWindowDays = 7,
        defaultCarryOverEnabled = false,
        pauseMode = PauseMode.EARNED,
        pauseDaysPerCredit = 5,
        pauseMaxCredits = 3,
        minimalViablePromptEnabled = true,
        defaultChallengeSuccessRate = 85,
        requireWhyOnCreate = false,
        tooManyHabitsThreshold = 5,
        defaultChallengeModeEnabled = false
    ),
    LOCKED_IN(
        id = "LOCKED_IN",
        defaultDisplayName = "Locked-In",
        pendingWindowDays = 1,
        defaultCarryOverEnabled = false,
        pauseMode = PauseMode.EARNED,
        pauseDaysPerCredit = 7,
        pauseMaxCredits = 3,
        minimalViablePromptEnabled = false,
        defaultChallengeSuccessRate = 95,
        requireWhyOnCreate = true,
        tooManyHabitsThreshold = 3,
        defaultChallengeModeEnabled = true
    ),
    CUSTOM(
        id = "CUSTOM",
        defaultDisplayName = "Custom",
        pendingWindowDays = 7,
        defaultCarryOverEnabled = false,
        pauseMode = PauseMode.EARNED,
        pauseDaysPerCredit = 5,
        pauseMaxCredits = 3,
        minimalViablePromptEnabled = true,
        defaultChallengeSuccessRate = 85,
        requireWhyOnCreate = false,
        tooManyHabitsThreshold = 5,
        defaultChallengeModeEnabled = false
    );

    companion object {
        val corePresets = listOf(HARMONIC, FOCUSED, LOCKED_IN)
        val selectablePresets = listOf(HARMONIC, FOCUSED, LOCKED_IN, CUSTOM)

        fun fromId(raw: String?): FrequencyPreset = when (raw?.uppercase()) {
            "HARMONIC" -> HARMONIC
            "FOCUSED" -> FOCUSED
            "LOCKED_IN" -> LOCKED_IN
            "CUSTOM" -> CUSTOM
            else -> FOCUSED
        }

        fun resolve(
            pendingWindowDays: Int,
            defaultCarryOverEnabled: Boolean,
            pauseMode: PauseMode,
            pauseDaysPerCredit: Int = 5,
            pauseMaxCredits: Int = 3,
            minimalViablePromptEnabled: Boolean,
            defaultChallengeSuccessRate: Int,
            requireWhyOnCreate: Boolean = false,
            tooManyHabitsThreshold: Int = FOCUSED.tooManyHabitsThreshold,
            defaultChallengeModeEnabled: Boolean = FOCUSED.defaultChallengeModeEnabled
        ): FrequencyPreset {
            return corePresets.firstOrNull { preset ->
                preset.pendingWindowDays == pendingWindowDays &&
                    preset.defaultCarryOverEnabled == defaultCarryOverEnabled &&
                    preset.pauseMode == pauseMode &&
                    (pauseMode == PauseMode.FREE ||
                        (preset.pauseDaysPerCredit == pauseDaysPerCredit && preset.pauseMaxCredits == pauseMaxCredits)) &&
                    preset.minimalViablePromptEnabled == minimalViablePromptEnabled &&
                    preset.defaultChallengeSuccessRate == defaultChallengeSuccessRate &&
                    preset.requireWhyOnCreate == requireWhyOnCreate &&
                    preset.tooManyHabitsThreshold == tooManyHabitsThreshold &&
                    preset.defaultChallengeModeEnabled == defaultChallengeModeEnabled
            } ?: CUSTOM
        }
    }
}

data class CustomPresetSnapshot(
    val customPresetName: String = "",
    val pendingWindowDays: Int = FrequencyPreset.CUSTOM.pendingWindowDays,
    val defaultCarryOverEnabled: Boolean = FrequencyPreset.CUSTOM.defaultCarryOverEnabled,
    val pauseMode: PauseMode = FrequencyPreset.CUSTOM.pauseMode,
    val pauseDaysPerCredit: Int = FrequencyPreset.CUSTOM.pauseDaysPerCredit,
    val pauseMaxCredits: Int = FrequencyPreset.CUSTOM.pauseMaxCredits,
    val minimalViablePromptEnabled: Boolean = FrequencyPreset.CUSTOM.minimalViablePromptEnabled,
    val defaultChallengeSuccessRate: Int = FrequencyPreset.CUSTOM.defaultChallengeSuccessRate,
    val requireWhyOnCreate: Boolean = FrequencyPreset.CUSTOM.requireWhyOnCreate,
    val tooManyHabitsThreshold: Int = FrequencyPreset.CUSTOM.tooManyHabitsThreshold,
    val defaultChallengeModeEnabled: Boolean = FrequencyPreset.CUSTOM.defaultChallengeModeEnabled
) {
    fun toJsonString(): String {
        return org.json.JSONObject().apply {
            put("name", customPresetName)
            put("windowDays", pendingWindowDays)
            put("carryOver", defaultCarryOverEnabled)
            put("pauseMode", pauseMode.id)
            put("pauseDays", pauseDaysPerCredit)
            put("pauseMax", pauseMaxCredits)
            put("minimalPrompt", minimalViablePromptEnabled)
            put("challengeRate", defaultChallengeSuccessRate)
            put("requireWhy", requireWhyOnCreate)
            put("tooManyThreshold", tooManyHabitsThreshold)
            put("defaultChallengeMode", defaultChallengeModeEnabled)
        }.toString()
    }

    companion object {
        fun fromJsonString(raw: String?): CustomPresetSnapshot? {
            if (raw.isNullOrBlank()) return null
            return try {
                val obj = org.json.JSONObject(raw)
                CustomPresetSnapshot(
                    customPresetName = obj.optString("name", "").replace("\n", " ").trim().take(24),
                    pendingWindowDays = obj.optInt("windowDays", FrequencyPreset.CUSTOM.pendingWindowDays)
                        .coerceIn(PendingWindowPreferences.MIN_WINDOW_DAYS, PendingWindowPreferences.MAX_WINDOW_DAYS),
                    defaultCarryOverEnabled = obj.optBoolean("carryOver", FrequencyPreset.CUSTOM.defaultCarryOverEnabled),
                    pauseMode = PauseMode.fromId(obj.optString("pauseMode", FrequencyPreset.CUSTOM.pauseMode.id)),
                    pauseDaysPerCredit = obj.optInt("pauseDays", FrequencyPreset.CUSTOM.pauseDaysPerCredit).coerceIn(1, 30),
                    pauseMaxCredits = obj.optInt("pauseMax", FrequencyPreset.CUSTOM.pauseMaxCredits).coerceIn(1, 10),
                    minimalViablePromptEnabled = obj.optBoolean("minimalPrompt", FrequencyPreset.CUSTOM.minimalViablePromptEnabled),
                    defaultChallengeSuccessRate = obj.optInt("challengeRate", FrequencyPreset.CUSTOM.defaultChallengeSuccessRate).coerceIn(50, 100),
                    requireWhyOnCreate = obj.optBoolean("requireWhy", FrequencyPreset.CUSTOM.requireWhyOnCreate),
                    tooManyHabitsThreshold = obj.optInt("tooManyThreshold", FrequencyPreset.CUSTOM.tooManyHabitsThreshold).coerceIn(2, 12),
                    defaultChallengeModeEnabled = obj.optBoolean("defaultChallengeMode", FrequencyPreset.CUSTOM.defaultChallengeModeEnabled)
                )
            } catch (_: Throwable) {
                null
            }
        }
    }
}

data class FrequencyDisciplineSettings(
    val pendingWindowDays: Int = FrequencyPreset.FOCUSED.pendingWindowDays,
    val defaultCarryOverEnabled: Boolean = FrequencyPreset.FOCUSED.defaultCarryOverEnabled,
    val pauseMode: PauseMode = FrequencyPreset.FOCUSED.pauseMode,
    val pauseDaysPerCredit: Int = FrequencyPreset.FOCUSED.pauseDaysPerCredit,
    val pauseMaxCredits: Int = FrequencyPreset.FOCUSED.pauseMaxCredits,
    val minimalViablePromptEnabled: Boolean = FrequencyPreset.FOCUSED.minimalViablePromptEnabled,
    val defaultChallengeSuccessRate: Int = FrequencyPreset.FOCUSED.defaultChallengeSuccessRate,
    val requireWhyOnCreate: Boolean = FrequencyPreset.FOCUSED.requireWhyOnCreate,
    val tooManyHabitsThreshold: Int = FrequencyPreset.FOCUSED.tooManyHabitsThreshold,
    val defaultChallengeModeEnabled: Boolean = FrequencyPreset.FOCUSED.defaultChallengeModeEnabled,
    val explicitCustomSelected: Boolean = false,
    val customPresetName: String = "",
    val savedCustomSnapshot: CustomPresetSnapshot? = null,
    val spentPauseDates: Set<String> = emptySet(),
    val bankedEarnedPauses: Int = 0,
    val lastSyncedStreakChunk: Int = 0,
    val hasExplicitBankedState: Boolean = false
) {
    val resolvedPreset: FrequencyPreset
        get() = if (explicitCustomSelected) {
            FrequencyPreset.CUSTOM
        } else {
            FrequencyPreset.resolve(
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
        }

    fun toCustomSnapshot(): CustomPresetSnapshot = CustomPresetSnapshot(
        customPresetName = customPresetName,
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

    fun displayPresetName(fallbackCustomLabel: String = "Custom"): String {
        return when (resolvedPreset) {
            FrequencyPreset.CUSTOM -> customPresetName.trim().ifBlank { fallbackCustomLabel }
            else -> resolvedPreset.defaultDisplayName
        }
    }
}

data class PauseCreditState(
    val pauseMode: PauseMode = PauseMode.FREE,
    val availableCredits: Int = 0,
    val maxCredits: Int = FrequencyDisciplinePreferences.DEFAULT_MAX_PAUSE_CREDITS,
    val progressDaysInCycle: Int = 0,
    val daysPerCredit: Int = FrequencyDisciplinePreferences.DEFAULT_DAYS_PER_PAUSE_CREDIT,
    val spentDates: Set<String> = emptySet(),
    val currentPerfectStreak: Int = 0
) {
    val isEarnedMode: Boolean get() = pauseMode == PauseMode.EARNED
    val isUnlimited: Boolean get() = pauseMode == PauseMode.FREE
    val badgeText: String get() = if (isUnlimited) "∞" else "$availableCredits/$maxCredits"
    val daysUntilNextCredit: Int
        get() = if (isUnlimited || availableCredits >= maxCredits) 0
        else (daysPerCredit - progressDaysInCycle).coerceAtLeast(1)

    fun isHabitCharged(dateStr: String, habitId: Int): Boolean {
        val key = FrequencyDisciplinePreferences.habitPauseKey(dateStr, habitId)
        return key in spentDates || dateStr in spentDates
    }

    fun canPauseDate(dateStr: String, alreadyHasPausedHabitOnDate: Boolean = false): Boolean {
        if (isUnlimited) return true
        if (alreadyHasPausedHabitOnDate || dateStr in spentDates) return true
        return availableCredits > 0
    }

    fun canPauseHabit(dateStr: String, habitId: Int): Boolean {
        if (isUnlimited) return true
        if (isHabitCharged(dateStr, habitId)) return true
        return availableCredits > 0
    }

    fun creditsNeededForHabits(dateStr: String, habitIds: List<Int>): Int {
        if (isUnlimited) return 0
        return habitIds.distinct().count { !isHabitCharged(dateStr, it) }
    }

    fun canPauseHabits(dateStr: String, habitIds: List<Int>): Boolean {
        if (isUnlimited) return true
        return availableCredits >= creditsNeededForHabits(dateStr, habitIds)
    }
}

object FrequencyDisciplinePreferences {
    private const val PREFS_NAME = "habits_settings"
    private const val FALLBACK_PREFS_NAME = "habit_app_prefs"

    const val KEY_FREQUENCY_PRESET = "frequency_preset"
    const val KEY_CUSTOM_PRESET_NAME = "custom_preset_name"
    const val KEY_DEFAULT_CARRY_OVER = "default_carry_over_enabled"
    const val KEY_MINIMAL_VIABLE_PROMPT = "minimal_viable_prompt_enabled"
    const val KEY_DEFAULT_CHALLENGE_RATE = "default_challenge_success_rate"
    const val KEY_REQUIRE_WHY_ON_CREATE = "require_why_on_create"
    const val KEY_TOO_MANY_HABITS_THRESHOLD = "too_many_habits_threshold"
    const val KEY_DEFAULT_CHALLENGE_MODE = "default_challenge_mode_enabled"
    const val KEY_CUSTOM_SNAPSHOT_JSON = "custom_preset_snapshot_json"
    const val KEY_PAUSE_MODE = "pause_mode"
    const val KEY_PAUSE_DAYS_PER_CREDIT = "pause_days_per_credit"
    const val KEY_PAUSE_MAX_CREDITS = "pause_max_credits"
    const val KEY_SPENT_PAUSE_DATES = "earned_pause_spent_dates"
    const val KEY_BANKED_EARNED_PAUSES = "earned_pause_banked"
    const val KEY_LAST_STREAK_CHUNK = "earned_pause_last_chunk"

    const val DEFAULT_DAYS_PER_PAUSE_CREDIT = 5
    const val DEFAULT_MAX_PAUSE_CREDITS = 3
    const val DAYS_PER_PAUSE_CREDIT = 7
    const val MAX_PAUSE_CREDITS = 3
    val CHALLENGE_RATE_PRESETS = listOf(75, 85, 95)
    val PAUSE_DAYS_PRESETS = listOf(3, 5, 7, 10)
    val PAUSE_MAX_PRESETS = listOf(2, 3, 5)
    val TOO_MANY_THRESHOLD_PRESETS = listOf(3, 4, 5, 6, 8)

    fun habitPauseKey(dateStr: String, habitId: Int): String = "$dateStr#$habitId"

    @Volatile
    private var isInitialized = false

    private val _settingsState = MutableStateFlow(FrequencyDisciplineSettings())
    val settingsState: StateFlow<FrequencyDisciplineSettings> = _settingsState.asStateFlow()

    fun init(context: Context) {
        if (!isInitialized) {
            synchronized(this) {
                if (!isInitialized) {
                    PendingWindowPreferences.init(context)
                    loadFromPrefs(context)
                    isInitialized = true
                }
            }
        }
    }

    fun reload(context: Context) {
        synchronized(this) {
            PendingWindowPreferences.reload(context)
            loadFromPrefs(context)
            isInitialized = true
        }
    }

    private fun readString(primary: SharedPreferences, fallback: SharedPreferences?, key: String, default: String): String {
        return try {
            when {
                primary.contains(key) -> primary.getString(key, default) ?: default
                fallback?.contains(key) == true -> fallback.getString(key, default) ?: default
                else -> default
            }
        } catch (_: Throwable) { default }
    }

    private fun readBoolean(primary: SharedPreferences, fallback: SharedPreferences?, key: String, default: Boolean): Boolean {
        return try {
            when {
                primary.contains(key) -> primary.getBoolean(key, default)
                fallback?.contains(key) == true -> fallback.getBoolean(key, default)
                else -> default
            }
        } catch (_: Throwable) { default }
    }

    private fun readInt(primary: SharedPreferences, fallback: SharedPreferences?, key: String, default: Int): Int {
        return try {
            when {
                primary.contains(key) -> primary.getInt(key, default)
                fallback?.contains(key) == true -> fallback.getInt(key, default)
                else -> default
            }
        } catch (_: Throwable) { default }
    }

    private fun readStringSet(primary: SharedPreferences, fallback: SharedPreferences?, key: String): Set<String> {
        return try {
            when {
                primary.contains(key) -> primary.getStringSet(key, null)?.toSet() ?: emptySet()
                fallback?.contains(key) == true -> fallback.getStringSet(key, null)?.toSet() ?: emptySet()
                else -> emptySet()
            }
        } catch (_: Throwable) { emptySet() }
    }

    private fun loadFromPrefs(context: Context) {
        val primary = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val fallback = try { context.getSharedPreferences(FALLBACK_PREFS_NAME, Context.MODE_PRIVATE) } catch (_: Throwable) { null }
        val storedPresetId = readString(primary, fallback, KEY_FREQUENCY_PRESET, FrequencyPreset.FOCUSED.id)
        val windowDays = PendingWindowPreferences.currentWindowDays()
        val carryOver = readBoolean(primary, fallback, KEY_DEFAULT_CARRY_OVER, FrequencyPreset.FOCUSED.defaultCarryOverEnabled)
        val minimalPrompt = readBoolean(primary, fallback, KEY_MINIMAL_VIABLE_PROMPT, FrequencyPreset.FOCUSED.minimalViablePromptEnabled)
        val challengeRate = readInt(primary, fallback, KEY_DEFAULT_CHALLENGE_RATE, FrequencyPreset.FOCUSED.defaultChallengeSuccessRate).coerceIn(50, 100)
        val requireWhy = readBoolean(primary, fallback, KEY_REQUIRE_WHY_ON_CREATE, FrequencyPreset.FOCUSED.requireWhyOnCreate)
        val tooManyThreshold = readInt(primary, fallback, KEY_TOO_MANY_HABITS_THRESHOLD, FrequencyPreset.FOCUSED.tooManyHabitsThreshold).coerceIn(2, 12)
        val defaultChallengeMode = readBoolean(primary, fallback, KEY_DEFAULT_CHALLENGE_MODE, FrequencyPreset.FOCUSED.defaultChallengeModeEnabled)
        val pauseMode = PauseMode.fromId(readString(primary, fallback, KEY_PAUSE_MODE, FrequencyPreset.FOCUSED.pauseMode.id))
        val pauseDaysPerCredit = readInt(primary, fallback, KEY_PAUSE_DAYS_PER_CREDIT, FrequencyPreset.FOCUSED.pauseDaysPerCredit).coerceIn(1, 30)
        val pauseMaxCredits = readInt(primary, fallback, KEY_PAUSE_MAX_CREDITS, FrequencyPreset.FOCUSED.pauseMaxCredits).coerceIn(1, 10)
        val customPresetName = readString(primary, fallback, KEY_CUSTOM_PRESET_NAME, "").take(24)
        val savedCustomSnapshot = CustomPresetSnapshot.fromJsonString(
            readString(primary, fallback, KEY_CUSTOM_SNAPSHOT_JSON, "")
        )
        val spentDates = readStringSet(primary, fallback, KEY_SPENT_PAUSE_DATES)
        val hasBanked = primary.contains(KEY_BANKED_EARNED_PAUSES) || (fallback?.contains(KEY_BANKED_EARNED_PAUSES) == true)
        val banked = readInt(primary, fallback, KEY_BANKED_EARNED_PAUSES, 0).coerceIn(0, pauseMaxCredits)
        val lastChunk = readInt(primary, fallback, KEY_LAST_STREAK_CHUNK, 0).coerceAtLeast(0)

        _settingsState.value = FrequencyDisciplineSettings(
            pendingWindowDays = windowDays,
            defaultCarryOverEnabled = carryOver,
            pauseMode = pauseMode,
            pauseDaysPerCredit = pauseDaysPerCredit,
            pauseMaxCredits = pauseMaxCredits,
            minimalViablePromptEnabled = minimalPrompt,
            defaultChallengeSuccessRate = challengeRate,
            requireWhyOnCreate = requireWhy,
            tooManyHabitsThreshold = tooManyThreshold,
            defaultChallengeModeEnabled = defaultChallengeMode,
            explicitCustomSelected = storedPresetId.equals(FrequencyPreset.CUSTOM.id, ignoreCase = true),
            customPresetName = customPresetName,
            savedCustomSnapshot = savedCustomSnapshot,
            spentPauseDates = spentDates,
            bankedEarnedPauses = banked,
            lastSyncedStreakChunk = lastChunk,
            hasExplicitBankedState = hasBanked
        )
    }

    private fun writeBoth(context: Context, block: SharedPreferences.Editor.() -> Unit) {
        val now = System.currentTimeMillis()
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().apply {
            block()
            putLong("settings_updated_at", now)
            commit()
        }
        try {
            context.getSharedPreferences(FALLBACK_PREFS_NAME, Context.MODE_PRIVATE).edit().apply {
                block()
                putLong("settings_updated_at", now)
                commit()
            }
        } catch (_: Throwable) {}
    }

    fun currentSettings(): FrequencyDisciplineSettings = _settingsState.value

    fun applyPreset(context: Context, preset: FrequencyPreset) {
        init(context)
        if (preset == FrequencyPreset.CUSTOM) {
            selectCustomPreset(context)
            return
        }
        PendingWindowPreferences.setWindowDays(context, preset.pendingWindowDays)
        val current = _settingsState.value
        val updated = current.copy(
            pendingWindowDays = preset.pendingWindowDays,
            defaultCarryOverEnabled = preset.defaultCarryOverEnabled,
            pauseMode = preset.pauseMode,
            pauseDaysPerCredit = preset.pauseDaysPerCredit,
            pauseMaxCredits = preset.pauseMaxCredits,
            minimalViablePromptEnabled = preset.minimalViablePromptEnabled,
            defaultChallengeSuccessRate = preset.defaultChallengeSuccessRate,
            requireWhyOnCreate = preset.requireWhyOnCreate,
            tooManyHabitsThreshold = preset.tooManyHabitsThreshold,
            defaultChallengeModeEnabled = preset.defaultChallengeModeEnabled,
            explicitCustomSelected = false,
            bankedEarnedPauses = current.bankedEarnedPauses.coerceIn(0, preset.pauseMaxCredits)
        )
        writeBoth(context) {
            putString(KEY_FREQUENCY_PRESET, preset.id)
            putBoolean(KEY_DEFAULT_CARRY_OVER, updated.defaultCarryOverEnabled)
            putString(KEY_PAUSE_MODE, updated.pauseMode.id)
            putInt(KEY_PAUSE_DAYS_PER_CREDIT, updated.pauseDaysPerCredit)
            putInt(KEY_PAUSE_MAX_CREDITS, updated.pauseMaxCredits)
            putBoolean(KEY_MINIMAL_VIABLE_PROMPT, updated.minimalViablePromptEnabled)
            putInt(KEY_DEFAULT_CHALLENGE_RATE, updated.defaultChallengeSuccessRate)
            putBoolean(KEY_REQUIRE_WHY_ON_CREATE, updated.requireWhyOnCreate)
            putInt(KEY_TOO_MANY_HABITS_THRESHOLD, updated.tooManyHabitsThreshold)
            putBoolean(KEY_DEFAULT_CHALLENGE_MODE, updated.defaultChallengeModeEnabled)
            putInt(KEY_BANKED_EARNED_PAUSES, updated.bankedEarnedPauses)
        }
        _settingsState.value = updated
    }

    fun selectCustomPreset(context: Context) {
        init(context)
        val current = _settingsState.value
        val snapshot = current.savedCustomSnapshot
        val shouldRestoreSaved = snapshot != null && current.resolvedPreset != FrequencyPreset.CUSTOM
        if (shouldRestoreSaved && snapshot != null) {
            PendingWindowPreferences.setWindowDays(context, snapshot.pendingWindowDays)
            val updated = current.copy(
                pendingWindowDays = snapshot.pendingWindowDays,
                defaultCarryOverEnabled = snapshot.defaultCarryOverEnabled,
                pauseMode = snapshot.pauseMode,
                pauseDaysPerCredit = snapshot.pauseDaysPerCredit,
                pauseMaxCredits = snapshot.pauseMaxCredits,
                minimalViablePromptEnabled = snapshot.minimalViablePromptEnabled,
                defaultChallengeSuccessRate = snapshot.defaultChallengeSuccessRate,
                requireWhyOnCreate = snapshot.requireWhyOnCreate,
                tooManyHabitsThreshold = snapshot.tooManyHabitsThreshold,
                defaultChallengeModeEnabled = snapshot.defaultChallengeModeEnabled,
                customPresetName = snapshot.customPresetName,
                explicitCustomSelected = true,
                bankedEarnedPauses = current.bankedEarnedPauses.coerceIn(0, snapshot.pauseMaxCredits)
            )
            writeBoth(context) {
                putString(KEY_FREQUENCY_PRESET, FrequencyPreset.CUSTOM.id)
                putString(KEY_CUSTOM_PRESET_NAME, updated.customPresetName)
                putBoolean(KEY_DEFAULT_CARRY_OVER, updated.defaultCarryOverEnabled)
                putString(KEY_PAUSE_MODE, updated.pauseMode.id)
                putInt(KEY_PAUSE_DAYS_PER_CREDIT, updated.pauseDaysPerCredit)
                putInt(KEY_PAUSE_MAX_CREDITS, updated.pauseMaxCredits)
                putBoolean(KEY_MINIMAL_VIABLE_PROMPT, updated.minimalViablePromptEnabled)
                putInt(KEY_DEFAULT_CHALLENGE_RATE, updated.defaultChallengeSuccessRate)
                putBoolean(KEY_REQUIRE_WHY_ON_CREATE, updated.requireWhyOnCreate)
                putInt(KEY_TOO_MANY_HABITS_THRESHOLD, updated.tooManyHabitsThreshold)
                putBoolean(KEY_DEFAULT_CHALLENGE_MODE, updated.defaultChallengeModeEnabled)
                putInt(KEY_BANKED_EARNED_PAUSES, updated.bankedEarnedPauses)
            }
            _settingsState.value = updated
        } else {
            val savedSnap = current.savedCustomSnapshot ?: current.toCustomSnapshot()
            val updated = current.copy(
                explicitCustomSelected = true,
                savedCustomSnapshot = savedSnap
            )
            writeBoth(context) {
                putString(KEY_FREQUENCY_PRESET, FrequencyPreset.CUSTOM.id)
                putString(KEY_CUSTOM_SNAPSHOT_JSON, savedSnap.toJsonString())
            }
            _settingsState.value = updated
        }
    }

    fun setCustomPresetName(context: Context, name: String) {
        init(context)
        val sanitized = name.replace("\n", " ").trim().take(24)
        val base = _settingsState.value.copy(customPresetName = sanitized, explicitCustomSelected = true)
        val snapshot = base.toCustomSnapshot()
        val updated = base.copy(savedCustomSnapshot = snapshot)
        writeBoth(context) {
            putString(KEY_CUSTOM_PRESET_NAME, sanitized)
            putString(KEY_FREQUENCY_PRESET, FrequencyPreset.CUSTOM.id)
            putString(KEY_CUSTOM_SNAPSHOT_JSON, snapshot.toJsonString())
        }
        _settingsState.value = updated
    }

    fun applyCustomSettings(
        context: Context,
        customName: String,
        pendingWindowDays: Int,
        defaultCarryOverEnabled: Boolean,
        pauseMode: PauseMode,
        pauseDaysPerCredit: Int,
        pauseMaxCredits: Int,
        minimalViablePromptEnabled: Boolean,
        defaultChallengeSuccessRate: Int,
        requireWhyOnCreate: Boolean,
        tooManyHabitsThreshold: Int = _settingsState.value.tooManyHabitsThreshold,
        defaultChallengeModeEnabled: Boolean = _settingsState.value.defaultChallengeModeEnabled
    ) {
        init(context)
        val sanitizedName = customName.replace("\n", " ").trim().take(24)
        val clampedWindow = pendingWindowDays.coerceIn(
            PendingWindowPreferences.MIN_WINDOW_DAYS,
            PendingWindowPreferences.MAX_WINDOW_DAYS
        )
        val clampedDaysPerCredit = pauseDaysPerCredit.coerceIn(1, 30)
        val clampedMaxCredits = pauseMaxCredits.coerceIn(1, 10)
        val clampedRate = defaultChallengeSuccessRate.coerceIn(50, 100)
        val clampedThreshold = tooManyHabitsThreshold.coerceIn(2, 12)

        PendingWindowPreferences.setWindowDays(context, clampedWindow)
        val current = _settingsState.value
        val baseUpdated = current.copy(
            pendingWindowDays = clampedWindow,
            defaultCarryOverEnabled = defaultCarryOverEnabled,
            pauseMode = pauseMode,
            pauseDaysPerCredit = clampedDaysPerCredit,
            pauseMaxCredits = clampedMaxCredits,
            minimalViablePromptEnabled = minimalViablePromptEnabled,
            defaultChallengeSuccessRate = clampedRate,
            requireWhyOnCreate = requireWhyOnCreate,
            tooManyHabitsThreshold = clampedThreshold,
            defaultChallengeModeEnabled = defaultChallengeModeEnabled,
            explicitCustomSelected = true,
            customPresetName = sanitizedName,
            bankedEarnedPauses = current.bankedEarnedPauses.coerceIn(0, clampedMaxCredits)
        )
        val snapshot = baseUpdated.toCustomSnapshot()
        val updated = baseUpdated.copy(savedCustomSnapshot = snapshot)
        writeBoth(context) {
            putString(KEY_FREQUENCY_PRESET, FrequencyPreset.CUSTOM.id)
            putString(KEY_CUSTOM_PRESET_NAME, sanitizedName)
            putBoolean(KEY_DEFAULT_CARRY_OVER, updated.defaultCarryOverEnabled)
            putString(KEY_PAUSE_MODE, updated.pauseMode.id)
            putInt(KEY_PAUSE_DAYS_PER_CREDIT, updated.pauseDaysPerCredit)
            putInt(KEY_PAUSE_MAX_CREDITS, updated.pauseMaxCredits)
            putBoolean(KEY_MINIMAL_VIABLE_PROMPT, updated.minimalViablePromptEnabled)
            putInt(KEY_DEFAULT_CHALLENGE_RATE, updated.defaultChallengeSuccessRate)
            putBoolean(KEY_REQUIRE_WHY_ON_CREATE, updated.requireWhyOnCreate)
            putInt(KEY_TOO_MANY_HABITS_THRESHOLD, updated.tooManyHabitsThreshold)
            putBoolean(KEY_DEFAULT_CHALLENGE_MODE, updated.defaultChallengeModeEnabled)
            putInt(KEY_BANKED_EARNED_PAUSES, updated.bankedEarnedPauses)
            putString(KEY_CUSTOM_SNAPSHOT_JSON, snapshot.toJsonString())
        }
        _settingsState.value = updated
    }

    private fun updateFieldAndMarkCustom(
        context: Context,
        transform: (FrequencyDisciplineSettings) -> FrequencyDisciplineSettings,
        write: SharedPreferences.Editor.(FrequencyDisciplineSettings) -> Unit
    ) {
        init(context)
        val candidate = transform(_settingsState.value)
        val resolved = FrequencyPreset.resolve(
            pendingWindowDays = candidate.pendingWindowDays,
            defaultCarryOverEnabled = candidate.defaultCarryOverEnabled,
            pauseMode = candidate.pauseMode,
            pauseDaysPerCredit = candidate.pauseDaysPerCredit,
            pauseMaxCredits = candidate.pauseMaxCredits,
            minimalViablePromptEnabled = candidate.minimalViablePromptEnabled,
            defaultChallengeSuccessRate = candidate.defaultChallengeSuccessRate,
            requireWhyOnCreate = candidate.requireWhyOnCreate,
            tooManyHabitsThreshold = candidate.tooManyHabitsThreshold,
            defaultChallengeModeEnabled = candidate.defaultChallengeModeEnabled
        )
        val isCustom = resolved == FrequencyPreset.CUSTOM
        val newSnapshot = if (isCustom) candidate.toCustomSnapshot() else candidate.savedCustomSnapshot
        val finalState = candidate.copy(
            explicitCustomSelected = isCustom,
            savedCustomSnapshot = newSnapshot
        )
        writeBoth(context) {
            write(finalState)
            putString(KEY_FREQUENCY_PRESET, if (isCustom) FrequencyPreset.CUSTOM.id else resolved.id)
            if (isCustom && newSnapshot != null) {
                putString(KEY_CUSTOM_SNAPSHOT_JSON, newSnapshot.toJsonString())
            }
        }
        _settingsState.value = finalState
    }

    fun syncPendingWindowDays(context: Context, days: Int) {
        val clamped = days.coerceIn(PendingWindowPreferences.MIN_WINDOW_DAYS, PendingWindowPreferences.MAX_WINDOW_DAYS)
        updateFieldAndMarkCustom(context, { it.copy(pendingWindowDays = clamped) }) {}
    }

    fun setPauseMode(context: Context, mode: PauseMode) {
        updateFieldAndMarkCustom(context, { it.copy(pauseMode = mode) }) {
            putString(KEY_PAUSE_MODE, mode.id)
        }
    }

    fun setPauseDaysPerCredit(context: Context, days: Int) {
        val clamped = days.coerceIn(1, 30)
        updateFieldAndMarkCustom(context, { it.copy(pauseDaysPerCredit = clamped) }) {
            putInt(KEY_PAUSE_DAYS_PER_CREDIT, clamped)
        }
    }

    fun setPauseMaxCredits(context: Context, maxCredits: Int) {
        val clamped = maxCredits.coerceIn(1, 10)
        updateFieldAndMarkCustom(
            context,
            { it.copy(pauseMaxCredits = clamped, bankedEarnedPauses = it.bankedEarnedPauses.coerceIn(0, clamped)) }
        ) { updated ->
            putInt(KEY_PAUSE_MAX_CREDITS, clamped)
            putInt(KEY_BANKED_EARNED_PAUSES, updated.bankedEarnedPauses)
        }
    }

    fun setDefaultCarryOverEnabled(context: Context, enabled: Boolean) {
        updateFieldAndMarkCustom(context, { it.copy(defaultCarryOverEnabled = enabled) }) {
            putBoolean(KEY_DEFAULT_CARRY_OVER, enabled)
        }
    }

    fun setMinimalViablePromptEnabled(context: Context, enabled: Boolean) {
        updateFieldAndMarkCustom(context, { it.copy(minimalViablePromptEnabled = enabled) }) {
            putBoolean(KEY_MINIMAL_VIABLE_PROMPT, enabled)
        }
    }

    fun setDefaultChallengeSuccessRate(context: Context, rate: Int) {
        val clamped = rate.coerceIn(50, 100)
        updateFieldAndMarkCustom(context, { it.copy(defaultChallengeSuccessRate = clamped) }) {
            putInt(KEY_DEFAULT_CHALLENGE_RATE, clamped)
        }
    }

    fun setRequireWhyOnCreate(context: Context, enabled: Boolean) {
        updateFieldAndMarkCustom(context, { it.copy(requireWhyOnCreate = enabled) }) {
            putBoolean(KEY_REQUIRE_WHY_ON_CREATE, enabled)
        }
    }

    fun setTooManyHabitsThreshold(context: Context, threshold: Int) {
        val clamped = threshold.coerceIn(2, 12)
        updateFieldAndMarkCustom(context, { it.copy(tooManyHabitsThreshold = clamped) }) {
            putInt(KEY_TOO_MANY_HABITS_THRESHOLD, clamped)
        }
    }

    fun setDefaultChallengeModeEnabled(context: Context, enabled: Boolean) {
        updateFieldAndMarkCustom(context, { it.copy(defaultChallengeModeEnabled = enabled) }) {
            putBoolean(KEY_DEFAULT_CHALLENGE_MODE, enabled)
        }
    }

    fun syncPerfectStreak(context: Context, currentPerfectStreak: Int) {
        init(context)
        val safeStreak = currentPerfectStreak.coerceAtLeast(0)
        val current = _settingsState.value
        val daysPerCredit = current.pauseDaysPerCredit.coerceAtLeast(1)
        val maxCredits = current.pauseMaxCredits.coerceAtLeast(1)
        val newChunk = safeStreak / daysPerCredit

        if (!current.hasExplicitBankedState) {
            val initialBanked = (newChunk.coerceAtMost(maxCredits) - current.spentPauseDates.size)
                .coerceIn(0, maxCredits)
            val updated = current.copy(
                bankedEarnedPauses = initialBanked,
                lastSyncedStreakChunk = newChunk,
                hasExplicitBankedState = true
            )
            writeBoth(context) {
                putInt(KEY_BANKED_EARNED_PAUSES, initialBanked)
                putInt(KEY_LAST_STREAK_CHUNK, newChunk)
            }
            _settingsState.value = updated
            return
        }

        val updatedBanked = when {
            newChunk > current.lastSyncedStreakChunk ->
                (current.bankedEarnedPauses + (newChunk - current.lastSyncedStreakChunk)).coerceAtMost(maxCredits)
            else -> current.bankedEarnedPauses.coerceAtMost(maxCredits)
        }

        if (updatedBanked != current.bankedEarnedPauses || newChunk != current.lastSyncedStreakChunk) {
            val updated = current.copy(
                bankedEarnedPauses = updatedBanked,
                lastSyncedStreakChunk = newChunk
            )
            writeBoth(context) {
                putInt(KEY_BANKED_EARNED_PAUSES, updatedBanked)
                putInt(KEY_LAST_STREAK_CHUNK, newChunk)
            }
            _settingsState.value = updated
        }
    }

    /**
     * Charges 1 pause credit for a single [habitId] on [dateStr] (free in unlimited mode or if already charged).
     */
    fun consumePauseForHabit(
        context: Context,
        dateStr: String,
        habitId: Int,
        currentPerfectStreak: Int
    ): Boolean {
        init(context)
        syncPerfectStreak(context, currentPerfectStreak)
        val current = _settingsState.value
        if (current.pauseMode == PauseMode.FREE) return true
        val key = habitPauseKey(dateStr, habitId)
        if (key in current.spentPauseDates || dateStr in current.spentPauseDates) return true
        if (current.bankedEarnedPauses <= 0) return false

        val maxCredits = current.pauseMaxCredits.coerceAtLeast(1)
        val newSpent = current.spentPauseDates + key
        val newBanked = (current.bankedEarnedPauses - 1).coerceIn(0, maxCredits)
        val updated = current.copy(
            spentPauseDates = newSpent,
            bankedEarnedPauses = newBanked,
            hasExplicitBankedState = true
        )
        writeBoth(context) {
            putStringSet(KEY_SPENT_PAUSE_DATES, newSpent)
            putInt(KEY_BANKED_EARNED_PAUSES, newBanked)
        }
        _settingsState.value = updated
        return true
    }

    /**
     * Charges 1 pause credit per uncharged habit in [habitIds] atomically.
     */
    fun consumePausesForHabits(
        context: Context,
        dateStr: String,
        habitIds: List<Int>,
        currentPerfectStreak: Int
    ): Boolean {
        init(context)
        syncPerfectStreak(context, currentPerfectStreak)
        val current = _settingsState.value
        if (current.pauseMode == PauseMode.FREE) return true
        val toCharge = habitIds.distinct().filter { id ->
            val key = habitPauseKey(dateStr, id)
            key !in current.spentPauseDates && dateStr !in current.spentPauseDates
        }
        if (toCharge.isEmpty()) return true
        if (current.bankedEarnedPauses < toCharge.size) return false

        val maxCredits = current.pauseMaxCredits.coerceAtLeast(1)
        val newSpent = current.spentPauseDates + toCharge.map { habitPauseKey(dateStr, it) }
        val newBanked = (current.bankedEarnedPauses - toCharge.size).coerceIn(0, maxCredits)
        val updated = current.copy(
            spentPauseDates = newSpent,
            bankedEarnedPauses = newBanked,
            hasExplicitBankedState = true
        )
        writeBoth(context) {
            putStringSet(KEY_SPENT_PAUSE_DATES, newSpent)
            putInt(KEY_BANKED_EARNED_PAUSES, newBanked)
        }
        _settingsState.value = updated
        return true
    }

    fun refundPauseForHabit(context: Context, dateStr: String, habitId: Int) {
        init(context)
        val current = _settingsState.value
        val key = habitPauseKey(dateStr, habitId)
        if (key !in current.spentPauseDates) return

        val maxCredits = current.pauseMaxCredits.coerceAtLeast(1)
        val newSpent = current.spentPauseDates - key
        val newBanked = (current.bankedEarnedPauses + 1).coerceIn(0, maxCredits)
        val updated = current.copy(
            spentPauseDates = newSpent,
            bankedEarnedPauses = newBanked,
            hasExplicitBankedState = true
        )
        writeBoth(context) {
            putStringSet(KEY_SPENT_PAUSE_DATES, newSpent)
            putInt(KEY_BANKED_EARNED_PAUSES, newBanked)
        }
        _settingsState.value = updated
    }

    fun consumePauseForDate(context: Context, dateStr: String, currentPerfectStreak: Int): Boolean {
        init(context)
        syncPerfectStreak(context, currentPerfectStreak)
        val current = _settingsState.value
        if (current.pauseMode == PauseMode.FREE) return true
        if (dateStr in current.spentPauseDates) return true
        if (current.bankedEarnedPauses <= 0) return false

        val maxCredits = current.pauseMaxCredits.coerceAtLeast(1)
        val newSpent = current.spentPauseDates + dateStr
        val newBanked = (current.bankedEarnedPauses - 1).coerceIn(0, maxCredits)
        val updated = current.copy(
            spentPauseDates = newSpent,
            bankedEarnedPauses = newBanked,
            hasExplicitBankedState = true
        )
        writeBoth(context) {
            putStringSet(KEY_SPENT_PAUSE_DATES, newSpent)
            putInt(KEY_BANKED_EARNED_PAUSES, newBanked)
        }
        _settingsState.value = updated
        return true
    }

    fun refundPauseForDate(context: Context, dateStr: String) {
        init(context)
        val current = _settingsState.value
        if (dateStr !in current.spentPauseDates) return

        val maxCredits = current.pauseMaxCredits.coerceAtLeast(1)
        val newSpent = current.spentPauseDates - dateStr
        val newBanked = (current.bankedEarnedPauses + 1).coerceIn(0, maxCredits)
        val updated = current.copy(
            spentPauseDates = newSpent,
            bankedEarnedPauses = newBanked,
            hasExplicitBankedState = true
        )
        writeBoth(context) {
            putStringSet(KEY_SPENT_PAUSE_DATES, newSpent)
            putInt(KEY_BANKED_EARNED_PAUSES, newBanked)
        }
        _settingsState.value = updated
    }

    fun calculatePauseCreditState(
        settings: FrequencyDisciplineSettings,
        currentPerfectStreak: Int
    ): PauseCreditState {
        val safeStreak = currentPerfectStreak.coerceAtLeast(0)
        val daysPerCredit = settings.pauseDaysPerCredit.coerceAtLeast(1)
        val maxCredits = settings.pauseMaxCredits.coerceAtLeast(1)
        val available = if (settings.hasExplicitBankedState) {
            settings.bankedEarnedPauses.coerceIn(0, maxCredits)
        } else {
            ((safeStreak / daysPerCredit).coerceAtMost(maxCredits) - settings.spentPauseDates.size)
                .coerceIn(0, maxCredits)
        }
        val progressInCycle = if (available >= maxCredits) daysPerCredit else safeStreak % daysPerCredit
        return PauseCreditState(
            pauseMode = settings.pauseMode,
            availableCredits = available,
            maxCredits = maxCredits,
            progressDaysInCycle = progressInCycle,
            daysPerCredit = daysPerCredit,
            spentDates = settings.spentPauseDates,
            currentPerfectStreak = safeStreak
        )
    }

    fun setStateForTest(settings: FrequencyDisciplineSettings) {
        _settingsState.value = settings
        PendingWindowPreferences.setWindowDaysForTest(settings.pendingWindowDays)
        isInitialized = true
    }
}
