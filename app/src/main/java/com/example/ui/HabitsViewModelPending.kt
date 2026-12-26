package com.example.ui

import androidx.lifecycle.viewModelScope
import com.example.HabitWidgetProvider
import com.example.data.HabitLog
import com.example.data.PendingCatchUpEntry
import com.example.data.PendingWindowPreferences
import com.example.data.PeriodicStreakCalculator
import kotlinx.coroutines.launch

fun HabitsViewModel.setPendingWindowDays(days: Int) {
    val clamped = days.coerceIn(
        PendingWindowPreferences.MIN_WINDOW_DAYS,
        PendingWindowPreferences.MAX_WINDOW_DAYS
    )
    PendingWindowPreferences.setWindowDays(getApplication(), clamped)
    com.example.data.FrequencyDisciplinePreferences.syncPendingWindowDays(getApplication(), clamped)
    com.example.NotificationHelper.scheduleSmartInsightNotifications(getApplication())
    HabitWidgetProvider.triggerUpdate(getApplication(), fullUpdate = true)
    com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.completePendingEntry(entry: PendingCatchUpEntry) {
    viewModelScope.launch {
        val habit = entry.habit
        val effectiveTarget = if (entry.isMinimalViable && habit.minimalViableValue != null) {
            habit.minimalViableValue
        } else {
            habit.targetValue
        }
        val nextValue = if (habit.type == "BINARY" || habit.isNegative) -2f else effectiveTarget
        repository.logHabit(habit.id, entry.dateStr, nextValue)
        recordHabitCompleted(habit.id)
        checkAutoFinishableGoal(habit.id)
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}

fun HabitsViewModel.failPendingEntry(entry: PendingCatchUpEntry) {
    viewModelScope.launch {
        repository.logHabit(entry.habit.id, entry.dateStr, -1f)
        checkAutoFinishableGoal(entry.habit.id)
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}

fun HabitsViewModel.pausePendingEntry(entry: PendingCatchUpEntry) {
    viewModelScope.launch {
        val allowed = com.example.data.FrequencyDisciplinePreferences.consumePauseForHabit(
            getApplication(),
            entry.dateStr,
            entry.habit.id,
            perfectDaysStats.value.currentStreak
        )
        if (!allowed) return@launch
        repository.setPauseStateForHabit(entry.habit.id, entry.dateStr, true)
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}

fun HabitsViewModel.restPendingEntry(entry: PendingCatchUpEntry) {
    viewModelScope.launch {
        val canRest = PeriodicStreakCalculator.isPeriodicTargetSatisfiedWithoutDate(
            habit = entry.habit,
            dateStr = entry.dateStr,
            logs = allLogs.value
        )
        if (canRest) {
            repository.logHabit(entry.habit.id, entry.dateStr, -3f)
            HabitWidgetProvider.triggerUpdate(getApplication())
        }
    }
}

fun HabitsViewModel.logPendingNumericEntry(entry: PendingCatchUpEntry, value: Float) {
    viewModelScope.launch {
        val habit = entry.habit
        val target = habit.targetValue
        if ((!habit.isNegative && value >= target) ||
            (habit.isNegative && (value == -2f || (value > 0f && value <= target)))
        ) {
            recordHabitCompleted(habit.id)
        }
        if (value == 0f) {
            repository.unlogHabit(habit.id, entry.dateStr)
        } else {
            repository.logHabit(habit.id, entry.dateStr, value)
        }
        checkAutoFinishableGoal(habit.id)
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}
