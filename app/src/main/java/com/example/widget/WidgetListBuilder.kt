package com.example.widget

import com.example.WidgetListItem
import com.example.data.HabitUiItem
import com.example.ui.screens.today.HabitDisplaySortHelper
import com.example.ui.screens.today.TodayDisplayItem

/** Flattens display items into widget rows, leaving out habits whose status the widget hides. */
object WidgetListBuilder {

    fun isHidden(item: HabitUiItem, hiddenStatuses: Set<WidgetHiddenStatus>): Boolean = when {
        item.isPaused -> WidgetHiddenStatus.PAUSED in hiddenStatuses
        item.isFailed -> WidgetHiddenStatus.FAILED in hiddenStatuses
        // A limit habit counts as completed while it is within its limit, but more can still be logged.
        item.habit.isNegative && item.habit.type != "BINARY" -> false
        HabitDisplaySortHelper.isHabitItemDoneForSort(item) -> WidgetHiddenStatus.COMPLETED in hiddenStatuses
        else -> false
    }

    /** Returns [items] arranged like [order], including the habits inside folders. */
    fun inOrderOf(items: List<TodayDisplayItem>, order: List<TodayDisplayItem>): List<TodayDisplayItem> {
        val habitPositions = order.flatMap { entry ->
            when (entry) {
                is TodayDisplayItem.FolderGroup -> entry.containedHabits
                is TodayDisplayItem.LooseHabit -> listOf(entry.uiItem)
            }
        }.withIndex().associate { (index, item) -> item.habit.id to index }
        fun position(item: HabitUiItem) = habitPositions[item.habit.id] ?: Int.MAX_VALUE

        return items.map { entry ->
            when (entry) {
                is TodayDisplayItem.FolderGroup -> entry.copy(containedHabits = entry.containedHabits.sortedBy(::position))
                is TodayDisplayItem.LooseHabit -> entry
            }
        }.sortedBy { entry ->
            when (entry) {
                is TodayDisplayItem.FolderGroup -> entry.containedHabits.minOfOrNull(::position) ?: Int.MAX_VALUE
                is TodayDisplayItem.LooseHabit -> position(entry.uiItem)
            }
        }
    }

    /**
     * Folder counts and states always cover every habit in the folder, including hidden ones.
     * A folder is left out once all of its habits are hidden.
     * Habits in [keepVisibleIds] are shown whatever their status.
     */
    fun build(
        displayItems: List<TodayDisplayItem>,
        hiddenStatuses: Set<WidgetHiddenStatus>,
        keepVisibleIds: Set<Int> = emptySet()
    ): List<WidgetListItem> {
        fun isShown(item: HabitUiItem) = item.habit.id in keepVisibleIds || !isHidden(item, hiddenStatuses)

        val items = mutableListOf<WidgetListItem>()

        displayItems.forEach { displayItem ->
            when (displayItem) {
                is TodayDisplayItem.FolderGroup -> {
                    val folder = displayItem.folder
                    val contained = displayItem.containedHabits
                    val visible = contained.filter { isShown(it) }
                    if (visible.isEmpty() && contained.isNotEmpty()) return@forEach

                    val required = contained.filter { !it.isPaused && !it.isPeriodicBufferOptional }
                    val isAllCompleted = displayItem.totalCount > 0 && displayItem.completedCount == displayItem.totalCount
                    val isAllFailed = displayItem.totalCount > 0 && required.all { it.isFailed }

                    val hasVisibleChildren = !folder.isCollapsed && visible.isNotEmpty()
                    items.add(
                        WidgetListItem.FolderHeader(
                            folder = folder,
                            totalCount = displayItem.totalCount,
                            completedCount = displayItem.completedCount,
                            isAllCompleted = isAllCompleted,
                            isAllFailed = isAllFailed,
                            hasVisibleChildren = hasVisibleChildren
                        )
                    )

                    if (hasVisibleChildren) {
                        visible.forEachIndexed { index, uiItem ->
                            items.add(
                                WidgetListItem.HabitItem(
                                    uiItem = uiItem,
                                    isNested = true,
                                    isLastInFolder = (index == visible.lastIndex),
                                    folderAllCompleted = isAllCompleted,
                                    folderAllFailed = isAllFailed
                                )
                            )
                        }
                    }
                }
                is TodayDisplayItem.LooseHabit -> {
                    if (isShown(displayItem.uiItem)) {
                        items.add(WidgetListItem.HabitItem(uiItem = displayItem.uiItem, isNested = false))
                    }
                }
            }
        }

        return items
    }
}
