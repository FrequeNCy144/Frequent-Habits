package com.example.ui.screens.today

import com.example.data.HabitFolder
import com.example.data.HabitUiItem

sealed class TodayDisplayItem {
    data class LooseHabit(val uiItem: HabitUiItem) : TodayDisplayItem()
    data class FolderGroup(
        val folder: HabitFolder,
        val containedHabits: List<HabitUiItem>,
        val progressPercent: Float,
        val completedCount: Int,
        val totalCount: Int,
        val optionalCount: Int = 0
    ) : TodayDisplayItem()
}

fun buildTodayDisplayItems(
    displayedHabits: List<HabitUiItem>,
    allFolders: List<HabitFolder>,
    isToday: Boolean = true,
    moveCompletedToBottom: Boolean = false
): List<TodayDisplayItem> {
    val validFolderIds = allFolders.map { it.id }.toSet()
    val habitsByFolder = displayedHabits
        .filter { it.habit.folderId != null && validFolderIds.contains(it.habit.folderId) }
        .groupBy { it.habit.folderId!! }

    val looseHabits = displayedHabits.filter { it.habit.folderId == null || !validFolderIds.contains(it.habit.folderId) }

    val visibleFolders = allFolders.filter { folder ->
        val contained = habitsByFolder[folder.id] ?: emptyList()
        contained.isNotEmpty() || isToday
    }

    val folderGroupItems = visibleFolders.map { folder ->
        val contained = habitsByFolder[folder.id] ?: emptyList()
        val required = contained.filter { !it.isPaused && !it.isPeriodicBufferOptional && !it.isSwappedOutDay }
        val optionalCount = contained.count { !it.isPaused && !it.isSwappedOutDay && it.isPeriodicBufferOptional }
        val total = required.size
        val completed = required.count {
            !it.isFailed && (it.isCompleted || it.isRest || it.isWeeklyTargetReached || it.isMonthlyTargetReached || it.isYearlyTargetReached || it.isCustomTargetReached)
        }
        val progress = if (total > 0) completed.toFloat() / total else 0f
        val pos = contained.firstOrNull()?.let { displayedHabits.indexOf(it) } ?: (10000 + folder.sortOrder)
        Pair(
            pos,
            TodayDisplayItem.FolderGroup(
                folder = folder,
                containedHabits = contained,
                progressPercent = progress,
                completedCount = completed,
                totalCount = total,
                optionalCount = optionalCount
            )
        )
    }

    val looseHabitItems = looseHabits.map { uiItem ->
        val pos = displayedHabits.indexOf(uiItem)
        Pair(pos, TodayDisplayItem.LooseHabit(uiItem))
    }

    val sorted = (folderGroupItems + looseHabitItems)
        .sortedWith(compareBy<Pair<Int, TodayDisplayItem>> { it.first })
        .map { it.second }

    return if (moveCompletedToBottom) {
        HabitDisplaySortHelper.sortTodayDisplayItemsCompletedLast(sorted)
    } else {
        sorted
    }
}

