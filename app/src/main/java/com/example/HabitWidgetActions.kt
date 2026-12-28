package com.example

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import com.example.data.AppDatabase
import kotlinx.coroutines.sync.withLock

internal object HabitWidgetActions {

    suspend fun performToggleHabit(context: Context, habitId: Int) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val componentName = ComponentName(context, HabitWidgetProvider::class.java)
        val ids = appWidgetManager.getAppWidgetIds(componentName)

        HabitWidgetProvider.updateMutex.withLock {
            val db = AppDatabase.getDatabase(context)
            val habit = db.habitDao().getHabitByIdSuspend(habitId) ?: return@withLock
            val todayStr = com.example.data.EffectiveDateHelper.todayString(context)
            val allLogs = db.habitDao().getAllLogsRaw()
            val isPeriodicWithoutToday = com.example.data.PeriodicStreakCalculator.isPeriodicTargetSatisfiedWithoutDate(
                habit = habit,
                dateStr = todayStr,
                logs = allLogs
            )

            HabitWidgetProvider.keepVisibleAfterTap(context, ids, listOf(habitId), todayStr)
            db.habitDao().toggleHabitTransaction(
                habitId = habitId,
                selectedDate = todayStr,
                isNegative = habit.isNegative,
                type = habit.type,
                targetValue = habit.targetValue,
                isPeriodicTargetSatisfiedWithoutToday = isPeriodicWithoutToday,
                minimalViableValue = habit.minimalViableValue
            )

            val updatedLogs = db.habitDao().getLogsForHabitOnDate(habitId, todayStr)
            val updatedLog = updatedLogs.firstOrNull()
            val uuid = habit.syncUuid
            if (updatedLog == null || (updatedLog.value == 0f && !updatedLog.isPaused && !updatedLog.isMinimalViable)) {
                if (uuid.isNotBlank()) com.example.data.sync.SyncTombstoneManager.recordLogTombstone(context, uuid, todayStr)
                com.example.data.sync.SyncTombstoneManager.recordLogTombstone(context, habitId.toString(), todayStr)
            } else {
                if (uuid.isNotBlank()) com.example.data.sync.SyncTombstoneManager.removeTombstone(context, "LOG", "${uuid}_${todayStr}")
                com.example.data.sync.SyncTombstoneManager.removeTombstone(context, "LOG", "${habitId}_${todayStr}")
            }

            HabitWidgetProvider.refreshAfterActionLocked(context, appWidgetManager, ids)
            com.example.data.sync.WebDavAutoSyncObserver.notifyChange(context, immediateFromWidget = true)
        }
    }

    suspend fun performDeltaHabit(context: Context, habitId: Int, delta: Float) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val componentName = ComponentName(context, HabitWidgetProvider::class.java)
        val ids = appWidgetManager.getAppWidgetIds(componentName)

        HabitWidgetProvider.updateMutex.withLock {
            val db = AppDatabase.getDatabase(context)
            val habit = db.habitDao().getHabitByIdSuspend(habitId) ?: return@withLock
            val todayStr = com.example.data.EffectiveDateHelper.todayString(context)
            HabitWidgetProvider.keepVisibleAfterTap(context, ids, listOf(habitId), todayStr)
            db.habitDao().deltaHabitTransaction(
                habitId = habitId,
                selectedDate = todayStr,
                delta = delta,
                targetValue = habit.targetValue,
                isNegative = habit.isNegative
            )

            val updatedLogs = db.habitDao().getLogsForHabitOnDate(habitId, todayStr)
            val updatedLog = updatedLogs.firstOrNull()
            val uuid = habit.syncUuid
            if (updatedLog == null || (updatedLog.value == 0f && !updatedLog.isPaused && !updatedLog.isMinimalViable)) {
                if (uuid.isNotBlank()) com.example.data.sync.SyncTombstoneManager.recordLogTombstone(context, uuid, todayStr)
                com.example.data.sync.SyncTombstoneManager.recordLogTombstone(context, habitId.toString(), todayStr)
            } else {
                if (uuid.isNotBlank()) com.example.data.sync.SyncTombstoneManager.removeTombstone(context, "LOG", "${uuid}_${todayStr}")
                com.example.data.sync.SyncTombstoneManager.removeTombstone(context, "LOG", "${habitId}_${todayStr}")
            }

            HabitWidgetProvider.refreshAfterActionLocked(context, appWidgetManager, ids)
            com.example.data.sync.WebDavAutoSyncObserver.notifyChange(context, immediateFromWidget = true)
        }
    }

    suspend fun performToggleFolderCompletion(context: Context, folderId: Int) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val componentName = ComponentName(context, HabitWidgetProvider::class.java)
        val ids = appWidgetManager.getAppWidgetIds(componentName)

        HabitWidgetProvider.updateMutex.withLock {
            val db = AppDatabase.getDatabase(context)
            val allHabits = db.habitDao().getAllHabitsRaw()
            val habits = allHabits.filter { it.folderId == folderId && !it.isArchived }
            if (habits.isEmpty()) return@withLock
            val todayStr = com.example.data.EffectiveDateHelper.todayString(context)
            val allLogs = db.habitDao().getAllLogsRaw()
            val logs = db.habitDao().getLogsForDateRaw(todayStr).associateBy { it.habitId }

            val activeUiItems = com.example.ui.HabitUiEngine.calculateActiveHabitUiItems(habits, allLogs, todayStr)
                .filter { !it.isPaused && !it.isSwappedOutDay }
            if (activeUiItems.isEmpty()) return@withLock

            val activeHabits = activeUiItems.map { it.habit }
            HabitWidgetProvider.keepVisibleAfterTap(context, ids, activeHabits.map { it.id }, todayStr)
            val allCompleted = activeUiItems.all {
                !it.isFailed && (it.isCompleted || it.isRest || it.isWeeklyTargetReached || it.isMonthlyTargetReached || it.isYearlyTargetReached || it.isCustomTargetReached)
            }

            val allFailed = activeUiItems.all { it.isFailed }

            if (allCompleted) {
                // Stage 2: Mark all as failed (-1f)
                activeHabits.forEach { habit ->
                    val isMinViable = logs[habit.id]?.isMinimalViable == true
                    db.habitDao().deleteLogsForHabitOnDate(habit.id, todayStr)
                    db.habitDao().insertLog(com.example.data.HabitLog(
                        habitId = habit.id,
                        date = todayStr,
                        value = -1f,
                        isMinimalViable = isMinViable,
                        timestamp = System.currentTimeMillis()
                    ))
                    if (habit.syncUuid.isNotBlank()) com.example.data.sync.SyncTombstoneManager.removeTombstone(context, "LOG", "${habit.syncUuid}_${todayStr}")
                    com.example.data.sync.SyncTombstoneManager.removeTombstone(context, "LOG", "${habit.id}_${todayStr}")
                }
            } else if (allFailed) {
                // Stage 3: Reset all to pending
                activeHabits.forEach { habit ->
                    db.habitDao().deleteLogsForHabitOnDate(habit.id, todayStr)
                    if (habit.syncUuid.isNotBlank()) com.example.data.sync.SyncTombstoneManager.recordLogTombstone(context, habit.syncUuid, todayStr)
                    com.example.data.sync.SyncTombstoneManager.recordLogTombstone(context, habit.id.toString(), todayStr)
                }
            } else {
                // Stage 1: Mark all as completed
                activeHabits.forEach { habit ->
                    val isMinViable = logs[habit.id]?.isMinimalViable == true
                    val effectiveTarget = if (isMinViable && habit.minimalViableValue != null) habit.minimalViableValue else habit.targetValue
                    db.habitDao().deleteLogsForHabitOnDate(habit.id, todayStr)
                    val valueToLog = if (habit.type == "BINARY" || habit.isNegative) -2f else effectiveTarget
                    db.habitDao().insertLog(com.example.data.HabitLog(
                        habitId = habit.id,
                        date = todayStr,
                        value = valueToLog,
                        isMinimalViable = isMinViable,
                        timestamp = System.currentTimeMillis()
                    ))
                    if (habit.syncUuid.isNotBlank()) com.example.data.sync.SyncTombstoneManager.removeTombstone(context, "LOG", "${habit.syncUuid}_${todayStr}")
                    com.example.data.sync.SyncTombstoneManager.removeTombstone(context, "LOG", "${habit.id}_${todayStr}")
                }
            }

            HabitWidgetProvider.refreshAfterActionLocked(context, appWidgetManager, ids)
            com.example.data.sync.WebDavAutoSyncObserver.notifyChange(context, immediateFromWidget = true)
        }
    }
}
