package com.example.ui

import androidx.lifecycle.viewModelScope
import com.example.HabitWidgetProvider
import com.example.data.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

fun HabitsViewModel.toggleBinaryHabit(habitId: Int, date: String, isCurrentlyCompleted: Boolean) {
    viewModelScope.launch {
        val habit = allHabits.value.find { it.id == habitId } ?: return@launch
        val existingLogs = repository.getLogsForHabitOnDate(habitId, date)
        val log = existingLogs.firstOrNull()
        val isPeriodicSatisfiedWithoutToday = PeriodicStreakCalculator.isPeriodicTargetSatisfiedWithoutDate(
            habit = habit,
            dateStr = date,
            logs = allLogs.value
        )

        val actualTodayStr = EffectiveDateHelper.todayString()
        val isExpiredNonPeriodic = date < actualTodayStr &&
            !PeriodicStreakCalculator.isPeriodicHabit(habit) &&
            !isHabitDateInPendingWindow(habit, date, actualTodayStr, pendingWindowDays.value)

        val currentStatus = when {
            log == null -> if (isExpiredNonPeriodic) "FAILED" else "PENDING"
            log.isPaused -> "PAUSED"
            log.value == -3f -> when {
                isPeriodicSatisfiedWithoutToday -> "REST"
                isExpiredNonPeriodic -> "FAILED"
                else -> "PENDING"
            }
            log.value == -1f -> "FAILED"
            log.value == -2f -> "SUCCESS"
            log.value == 0f -> if (isExpiredNonPeriodic) "FAILED" else "PENDING"
            else -> {
                if (habit.type == "BINARY") {
                    if (habit.isNegative) "FAILED" else "SUCCESS"
                } else {
                    val effectiveTarget = if (log.isMinimalViable && habit.minimalViableValue != null) habit.minimalViableValue else habit.targetValue
                    if (habit.isNegative) {
                        if (log.value > effectiveTarget) "FAILED" else "SUCCESS"
                    } else {
                        if (log.value >= effectiveTarget) "SUCCESS"
                        else if (isExpiredNonPeriodic) "FAILED"
                        else "PENDING"
                    }
                }
            }
        }

        val nextStatus = if (isPeriodicSatisfiedWithoutToday) {
            when (currentStatus) {
                "PENDING", "PAUSED" -> "REST"
                "REST" -> "SUCCESS"
                "SUCCESS" -> "PENDING"
                else -> "PENDING"
            }
        } else if (isExpiredNonPeriodic) {
            when (currentStatus) {
                "FAILED", "PAUSED", "PENDING" -> "SUCCESS"
                "SUCCESS" -> "FAILED"
                else -> "SUCCESS"
            }
        } else {
            when (currentStatus) {
                "PENDING", "PAUSED" -> "SUCCESS"
                "SUCCESS" -> "FAILED"
                else -> "PENDING"
            }
        }

        if (nextStatus == "SUCCESS") {
            recordHabitCompleted(habitId)
        }

        when (nextStatus) {
            "PENDING" -> repository.unlogHabit(habitId, date)
            "REST" -> repository.logHabit(habitId, date, -3f)
            "SUCCESS" -> {
                val effectiveTarget = if (log?.isMinimalViable == true && habit.minimalViableValue != null) habit.minimalViableValue else habit.targetValue
                val nextValue = if (habit.type == "BINARY" || habit.isNegative) -2f else effectiveTarget
                repository.logHabit(habitId, date, nextValue)
            }
            else -> repository.logHabit(habitId, date, -1f)
        }
        checkAutoFinishableGoal(habitId)
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}

fun HabitsViewModel.logNumericalHabit(habitId: Int, date: String, value: Float) {
    viewModelScope.launch {
        val habit = allHabits.value.find { it.id == habitId }
        val target = habit?.targetValue ?: 1f
        if (habit != null && ((!habit.isNegative && value >= target) || (habit.isNegative && (value == -2f || (value > 0f && value <= target))))) {
            recordHabitCompleted(habitId)
        }
        if (value == 0f) {
            repository.unlogHabit(habitId, date)
        } else {
            repository.logHabit(habitId, date, value)
        }
        checkAutoFinishableGoal(habitId)
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}

fun HabitsViewModel.checkAutoFinishableGoal(habitId: Int) {
    viewModelScope.launch {
        val habit = allHabits.value.find { it.id == habitId } ?: return@launch
        if (habit.isFinishable) {
            val totalTarget = habit.totalTargetValue ?: 0f
            if (totalTarget > 0f) {
                val currentLogs = allLogs.value
                val isReached = HabitCalculationEngine.isGoalTargetReached(habit, currentLogs)
                if (!habit.isCompletedGoal && isReached) {
                    completeFinishableGoal(habitId)
                } else if (habit.isCompletedGoal && !isReached) {
                    val updated = habit.copy(
                        isCompletedGoal = false,
                        completedAt = null
                    )
                    repository.updateHabit(updated)
                    HabitWidgetProvider.triggerUpdate(getApplication())
                }
            }
        }
    }
}

fun HabitsViewModel.togglePauseHabit(habitId: Int) {
    viewModelScope.launch {
        val date = selectedDate.value
        val existingLog = repository.getLogsForHabitOnDate(habitId, date).firstOrNull()
        val isCurrentlyPaused = existingLog?.isPaused == true
        val isCurrentlySick = existingLog?.isSick == true
        if (!isCurrentlyPaused || isCurrentlySick) {
            val allowed = FrequencyDisciplinePreferences.consumePauseForHabit(
                getApplication(),
                date,
                habitId,
                perfectDaysStats.value.currentStreak
            )
            if (!allowed) return@launch
            repository.setPauseStateForHabit(habitId, date, true)
        } else {
            repository.setPauseStateForHabit(habitId, date, false)
            FrequencyDisciplinePreferences.refundPauseForHabit(getApplication(), date, habitId)
            val remainingNormalPaused = repository.getLogsForDateRaw(date).any { it.isPaused && !it.isSick }
            if (!remainingNormalPaused) {
                FrequencyDisciplinePreferences.refundPauseForDate(getApplication(), date)
            }
        }
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}

fun HabitsViewModel.toggleMinimalViableHabit(habitId: Int) {
    viewModelScope.launch {
        val date = selectedDate.value
        repository.toggleMinimalViableHabit(habitId, date)
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}

fun HabitsViewModel.toggleMinimalViableAllHabitsForSelectedDate() {
    viewModelScope.launch {
        val date = selectedDate.value
        val activeHabits = activeHabitUiItemsForSelectedDate.value.filter { !it.isSwappedOutDay }
        val eligibleHabits = activeHabits.filter {
            (it.habit.minimalViableValue != null && it.habit.minimalViableValue > 0f) || it.habit.minimalViableText.isNotBlank()
        }
        if (eligibleHabits.isEmpty()) return@launch
        
        val allMinimalViable = eligibleHabits.all { it.isMinimalViable }
        val targetMVState = !allMinimalViable
        
        eligibleHabits.forEach { item ->
            repository.setMinimalViableStateForHabit(item.habit.id, date, targetMVState)
        }
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}

fun HabitsViewModel.toggleMinimalViableFolder(folderId: Int) {
    viewModelScope.launch {
        val date = selectedDate.value
        val activeHabits = activeHabitUiItemsForSelectedDate.value.filter { !it.isSwappedOutDay }
        val folderHabits = activeHabits.filter { it.habit.folderId == folderId }
        val eligibleHabits = folderHabits.filter {
            (it.habit.minimalViableValue != null && it.habit.minimalViableValue > 0f) || it.habit.minimalViableText.isNotBlank()
        }
        if (eligibleHabits.isEmpty()) return@launch

        val allMinimalViable = eligibleHabits.all { it.isMinimalViable }
        val targetMVState = !allMinimalViable

        eligibleHabits.forEach { item ->
            repository.setMinimalViableStateForHabit(item.habit.id, date, targetMVState)
        }
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}

fun HabitsViewModel.togglePauseAllHabitsForSelectedDate() {
    viewModelScope.launch {
        val date = selectedDate.value
        val activeHabits = activeHabitUiItemsForSelectedDate.value.filter { !it.isSwappedOutDay && !it.isSick }
        if (activeHabits.isEmpty()) return@launch

        val allPaused = activeHabits.all { it.isPaused }
        val targetPauseState = !allPaused

        if (targetPauseState) {
            val unpausedIds = activeHabits.filter { !it.isPaused }.map { it.habit.id }
            val allowed = FrequencyDisciplinePreferences.consumePausesForHabits(
                getApplication(),
                date,
                unpausedIds,
                perfectDaysStats.value.currentStreak
            )
            if (!allowed) return@launch
        }

        activeHabits.forEach { item ->
            repository.setPauseStateForHabit(item.habit.id, date, targetPauseState)
        }

        if (!targetPauseState) {
            activeHabits.forEach { item ->
                FrequencyDisciplinePreferences.refundPauseForHabit(getApplication(), date, item.habit.id)
            }
            val remainingNormalPaused = repository.getLogsForDateRaw(date).any { it.isPaused && !it.isSick }
            if (!remainingNormalPaused) {
                FrequencyDisciplinePreferences.refundPauseForDate(getApplication(), date)
            }
        }
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}

fun HabitsViewModel.toggleSickDayAllHabitsForSelectedDate() {
    viewModelScope.launch {
        val date = selectedDate.value
        val activeHabits = activeHabitUiItemsForSelectedDate.value.filter { !it.isSwappedOutDay }
        if (activeHabits.isEmpty()) return@launch

        val allSick = activeHabits.all { it.isSick }
        val targetSickState = !allSick

        activeHabits.forEach { item ->
            repository.setSickStateForHabit(item.habit.id, date, targetSickState)
            if (targetSickState) {
                FrequencyDisciplinePreferences.refundPauseForHabit(getApplication(), date, item.habit.id)
            }
        }

        if (targetSickState) {
            val remainingNormalPaused = repository.getLogsForDateRaw(date).any { it.isPaused && !it.isSick }
            if (!remainingNormalPaused) {
                FrequencyDisciplinePreferences.refundPauseForDate(getApplication(), date)
            }
        }
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}

fun HabitsViewModel.toggleFolderCompletion(folderId: Int) {
    viewModelScope.launch {
        val date = selectedDate.value
        val nonPausedInFolder = activeHabitUiItemsForSelectedDate.value.filter { it.habit.folderId == folderId && !it.isPaused && !it.isSwappedOutDay }
        if (nonPausedInFolder.isEmpty()) return@launch
        val requiredInFolder = nonPausedInFolder.filter { !it.isPeriodicBufferOptional }
        val activeHabitsInFolder = if (requiredInFolder.isNotEmpty()) requiredInFolder else nonPausedInFolder

        val allCompleted = activeHabitsInFolder.all {
            it.isCompleted || it.isRest || it.isWeeklyTargetReached || it.isMonthlyTargetReached || it.isYearlyTargetReached || it.isCustomTargetReached
        }
        val allFailed = activeHabitsInFolder.all { it.isFailed }

        if (allCompleted) {
            // Stage 2: Mark all as failed
            activeHabitsInFolder.forEach { item ->
                repository.logHabit(item.habit.id, date, -1f)
            }
        } else if (allFailed) {
            // Stage 3: Reset all to pending/clean
            activeHabitsInFolder.forEach { item ->
                repository.unlogHabit(item.habit.id, date)
            }
        } else {
            // Stage 1: Mark all as completed
            activeHabitsInFolder.forEach { item ->
                val habit = item.habit
                val effectiveTarget = if (item.isMinimalViable && habit.minimalViableValue != null) habit.minimalViableValue else habit.targetValue
                val valueToLog = if (habit.type == "BINARY" || habit.isNegative) -2f else effectiveTarget
                repository.logHabit(habit.id, date, valueToLog)
                recordHabitCompleted(habit.id)
                checkAutoFinishableGoal(habit.id)
            }
        }
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}

fun HabitsViewModel.markFolderAllCompleted(folderId: Int) {
    viewModelScope.launch {
        val date = selectedDate.value
        val activeHabitsInFolder = activeHabitUiItemsForSelectedDate.value.filter { it.habit.folderId == folderId && !it.isPaused && !it.isSwappedOutDay }
        if (activeHabitsInFolder.isEmpty()) return@launch

        activeHabitsInFolder.forEach { item ->
            val habit = item.habit
            val effectiveTarget = if (item.isMinimalViable && habit.minimalViableValue != null) habit.minimalViableValue else habit.targetValue
            val valueToLog = if (habit.type == "BINARY" || habit.isNegative) -2f else effectiveTarget
            repository.logHabit(habit.id, date, valueToLog)
            recordHabitCompleted(habit.id)
            checkAutoFinishableGoal(habit.id)
        }
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}

fun HabitsViewModel.markFolderAllFailed(folderId: Int) {
    viewModelScope.launch {
        val date = selectedDate.value
        val activeHabitsInFolder = activeHabitUiItemsForSelectedDate.value.filter { it.habit.folderId == folderId && !it.isPaused && !it.isSwappedOutDay }
        if (activeHabitsInFolder.isEmpty()) return@launch

        activeHabitsInFolder.forEach { item ->
            val habit = item.habit
            repository.logHabit(habit.id, date, -1f)
        }
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}

fun HabitsViewModel.resetFolderLogs(folderId: Int) {
    viewModelScope.launch {
        val date = selectedDate.value
        val activeHabitsInFolder = activeHabitUiItemsForSelectedDate.value.filter { it.habit.folderId == folderId && !it.isSwappedOutDay }
        if (activeHabitsInFolder.isEmpty()) return@launch

        activeHabitsInFolder.forEach { item ->
            repository.unlogHabit(item.habit.id, date)
        }
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}