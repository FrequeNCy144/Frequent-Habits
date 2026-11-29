package com.example.ui

import androidx.lifecycle.viewModelScope
import com.example.HabitWidgetProvider
import com.example.data.EffectiveDateHelper
import com.example.widget.WidgetAlarmHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DayStartChangeImpact(
    val oldTodayStr: String,
    val newTodayStr: String,
    val isBackwardJump: Boolean,
    val affectedLogsAndNotesCount: Int,
    val affectedHabitsCount: Int
)

fun HabitsViewModel.startDayRolloverWatcher() {
    dayRolloverJob?.cancel()
    dayRolloverJob = viewModelScope.launch {
        while (isActive) {
            val waitMs = EffectiveDateHelper.millisUntilNextCutoffZoned()
            delay(waitMs + 250L)
            refreshEffectiveToday()
        }
    }
}

fun HabitsViewModel.onAppPaused() {
    isAppInForeground = false
}

fun HabitsViewModel.onAppResumed() {
    isAppInForeground = true
    val app = getApplication<android.app.Application>()
    EffectiveDateHelper.reload(app)
    val previousForegroundToday = lastForegroundEffectiveToday
    val currentToday = EffectiveDateHelper.todayString(app)

    if (_todayDateString.value != currentToday) {
        _todayDateString.value = currentToday
        HabitWidgetProvider.triggerUpdate(app, fullUpdate = true)
        WidgetAlarmHelper.scheduleNextMidnightAlarm(app)
    }

    if (previousForegroundToday != currentToday) {
        lastForegroundEffectiveToday = currentToday
        _selectedDate.value = currentToday
        syncWeekStartToDateStr(currentToday)
        _resumeToTodayEvent.value = System.currentTimeMillis()
    } else {
        adjustDateAndWeekIfOutOfRange()
    }
    startDayRolloverWatcher()
}

fun HabitsViewModel.refreshEffectiveToday() {
    val app = getApplication<android.app.Application>()
    EffectiveDateHelper.reload(app)
    val oldToday = _todayDateString.value
    val newToday = EffectiveDateHelper.todayString(app)
    if (oldToday != newToday) {
        _todayDateString.value = newToday
        if (_selectedDate.value == oldToday || _selectedDate.value > newToday) {
            _selectedDate.value = newToday
            syncWeekStartToDateStr(newToday)
        } else {
            adjustDateAndWeekIfOutOfRange()
        }
        if (isAppInForeground) {
            lastForegroundEffectiveToday = newToday
        }
        HabitWidgetProvider.triggerUpdate(app, fullUpdate = true)
        WidgetAlarmHelper.scheduleNextMidnightAlarm(app)
    }
}

suspend fun HabitsViewModel.previewDayStartHourChange(newHour: Int): DayStartChangeImpact {
    val app = getApplication<android.app.Application>()
    val oldTodayStr = EffectiveDateHelper.todayString(app)
    val newTodayStr = EffectiveDateHelper.computeEffectiveDateForHour(newHour).toString()
    if (newTodayStr < oldTodayStr) {
        val (logsAndNotesCount, habitsCount) = repository.countEntriesOnDate(oldTodayStr)
        return DayStartChangeImpact(
            oldTodayStr = oldTodayStr,
            newTodayStr = newTodayStr,
            isBackwardJump = true,
            affectedLogsAndNotesCount = logsAndNotesCount,
            affectedHabitsCount = habitsCount
        )
    }
    return DayStartChangeImpact(
        oldTodayStr = oldTodayStr,
        newTodayStr = newTodayStr,
        isBackwardJump = false,
        affectedLogsAndNotesCount = 0,
        affectedHabitsCount = 0
    )
}

fun HabitsViewModel.applyDayStartHour(
    newHour: Int,
    migrateAfterMidnightEntries: Boolean = false,
    onCompleted: (() -> Unit)? = null
) {
    viewModelScope.launch {
        try {
            val app = getApplication<android.app.Application>()
            val oldTodayStr = EffectiveDateHelper.todayString(app)
            val newTodayStr = EffectiveDateHelper.computeEffectiveDateForHour(newHour).toString()

            if (migrateAfterMidnightEntries && newTodayStr < oldTodayStr) {
                repository.migrateEntriesToDate(oldTodayStr, newTodayStr)
            }

            EffectiveDateHelper.setDayStartHour(app, newHour)
            _todayDateString.value = newTodayStr
            lastForegroundEffectiveToday = newTodayStr
            if (_selectedDate.value == oldTodayStr || _selectedDate.value > newTodayStr) {
                _selectedDate.value = newTodayStr
                syncWeekStartToDateStr(newTodayStr)
            } else {
                adjustDateAndWeekIfOutOfRange()
            }

            startDayRolloverWatcher()
            HabitWidgetProvider.triggerUpdate(app, fullUpdate = true)
            WidgetAlarmHelper.scheduleNextMidnightAlarm(app)
            com.example.data.sync.WebDavAutoSyncObserver.notifyChange(app)
        } finally {
            onCompleted?.invoke()
        }
    }
}

internal fun HabitsViewModel.syncWeekStartToDateStr(dateStr: String) {
    try {
        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateStr) ?: return
        val cal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            time = parsed
            val dayOfWeek = get(Calendar.DAY_OF_WEEK)
            val daysToSubtract = (dayOfWeek - Calendar.MONDAY + 7) % 7
            add(Calendar.DAY_OF_YEAR, -daysToSubtract)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        _currentWeekStart.value = cal
    } catch (_: Exception) {}
}
