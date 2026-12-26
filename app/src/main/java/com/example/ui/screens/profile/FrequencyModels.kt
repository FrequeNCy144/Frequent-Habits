package com.example.ui.screens.profile

import androidx.compose.runtime.Immutable
import com.example.data.Habit
import com.example.data.MilestoneReward

enum class FrequencyRarity {
    COMMON,     // Impuls (Electric Blue / Slate)
    RARE,       // Welle (Ice Cyan / Silver)
    EPIC,       // Resonanz (Indigo / Violet)
    LEGENDARY,  // Harmonie (Gold / Amber Glow)
    CUSTOM      // Eigene Ziele & Belohnungen (Emerald / Violet Glow)
}

enum class FrequencyCategory {
    STREAKS,      // Rhythmus
    COMPLETIONS,  // Frequenz
    PERFECT_DAYS, // Präzision
    SIGNALS,      // Methoden & Feature-Impulse
    CUSTOM        // Persönliche Ziele & Belohnungen
}

@Immutable
data class FrequencyAchievement(
    val id: String,
    val key: String,
    val category: FrequencyCategory,
    val rarity: FrequencyRarity,
    val title: String,
    val description: String,
    val triggerDetail: String,
    val iconKey: String, // "fire", "target", "calendar", "sun", "moon", "anchor", "sparkle", "gift", "question", etc.
    val isUnlocked: Boolean,
    val unlockTimestamp: Long? = null,
    val unlockDateStr: String? = null, // "yyyy-MM-dd"
    val currentValue: Int = 0,
    val targetValue: Int = 1,
    val habitId: Int? = null,
    val habitName: String? = null,
    val habitColor: String? = null,
    val milestoneReward: MilestoneReward? = null,
    val isSecret: Boolean = false,
    val finishableHabit: Habit? = null
)

@Immutable
data class FrequencyComingUp(
    val id: String,
    val title: String,
    val progressFraction: Float, // 0.0f..1.0f
    val progressLabel: String, // e.g. "Noch 3 Tage • 4 von 7"
    val rarity: FrequencyRarity,
    val iconKey: String,
    val habitColor: String? = null,
    val isReward: Boolean = false
)

@Immutable
data class FrequencyTimelineItem(
    val achievement: FrequencyAchievement,
    val dayNumber: String,    // "8"
    val weekdayShort: String, // "DI"
    val monthName: String,    // "Dezember"
    val year: Int,            // 2026
    val isNewToday: Boolean = false
)

@Immutable
data class FrequencyRingsStats(
    val totalUnlocked: Int,
    val totalPossible: Int,
    val streaksUnlocked: Int,
    val streaksPossible: Int,
    val completionsUnlocked: Int,
    val completionsPossible: Int,
    val perfectDaysUnlocked: Int,
    val perfectDaysPossible: Int,
    val signalsUnlocked: Int,
    val signalsPossible: Int,
    val customUnlocked: Int,
    val customPossible: Int
)
