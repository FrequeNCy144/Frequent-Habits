package com.example.ui

import androidx.lifecycle.viewModelScope
import com.example.HabitWidgetProvider
import com.example.data.HabitScheduleExceptionHelper
import kotlinx.coroutines.launch

fun HabitsViewModel.addSwapException(habitId: Int, activeDate: String, replacedDate: String) {
    viewModelScope.launch {
        try {
            val habit = repository.getHabitByIdSuspend(habitId) ?: return@launch
            val updated = HabitScheduleExceptionHelper.withAddedSwap(habit, activeDate, replacedDate)
            repository.updateHabit(updated)
            HabitWidgetProvider.triggerUpdate(getApplication())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

fun HabitsViewModel.addBonusException(habitId: Int, activeDate: String) {
    viewModelScope.launch {
        try {
            val habit = repository.getHabitByIdSuspend(habitId) ?: return@launch
            val updated = HabitScheduleExceptionHelper.withAddedBonus(habit, activeDate)
            repository.updateHabit(updated)
            HabitWidgetProvider.triggerUpdate(getApplication())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

fun HabitsViewModel.removeScheduleException(habitId: Int, dateStr: String) {
    viewModelScope.launch {
        try {
            val habit = repository.getHabitByIdSuspend(habitId) ?: return@launch
            val updated = HabitScheduleExceptionHelper.withoutExceptionOnDate(habit, dateStr)
            repository.updateHabit(updated)
            HabitWidgetProvider.triggerUpdate(getApplication())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
