package com.example.ui.screens.today

import com.example.data.HabitUiItem

object HabitDisplaySortHelper {

    fun isHabitItemDoneForSort(item: HabitUiItem): Boolean {
        if (item.isFailed || item.isPaused || item.isSwappedOutDay) return false
        return item.isCompleted ||
            item.isRest ||
            item.isWeeklyTargetReached ||
            item.isMonthlyTargetReached ||
            item.isYearlyTargetReached ||
            item.isCustomTargetReached
    }

    /**
     * Moves completed habit stacks to the bottom while keeping manual sortOrder intact within
     * both open and completed groups, and never splitting a stacked child from its anchor habit.
     */
    fun sortHabitItemsCompletedLast(items: List<HabitUiItem>): List<HabitUiItem> {
        if (items.size <= 1) return items
        val itemsById = items.associateBy { it.habit.id }
        val blocks = groupIntoHabitBlocks(items, itemsById)
        val openBlocks = mutableListOf<List<HabitUiItem>>()
        val doneBlocks = mutableListOf<List<HabitUiItem>>()
        for (block in blocks) {
            if (block.all { isHabitItemDoneForSort(it) }) {
                doneBlocks.add(block)
            } else {
                openBlocks.add(block)
            }
        }
        return buildList(items.size) {
            openBlocks.forEach { addAll(it) }
            doneBlocks.forEach { addAll(it) }
        }
    }

    /**
     * Sorts TodayDisplayItems (loose habit stacks and folders) so completed items and
     * fully completed folders appear at the bottom while preserving relative manual sortOrder.
     * Also sorts habits inside each FolderGroup.
     */
    fun sortTodayDisplayItemsCompletedLast(items: List<TodayDisplayItem>): List<TodayDisplayItem> {
        if (items.isEmpty()) return items

        val updatedItems = items.map { displayItem ->
            when (displayItem) {
                is TodayDisplayItem.LooseHabit -> displayItem
                is TodayDisplayItem.FolderGroup -> {
                    val sortedContained = sortHabitItemsCompletedLast(displayItem.containedHabits)
                    displayItem.copy(containedHabits = sortedContained)
                }
            }
        }

        val looseHabitItemsById = updatedItems
            .filterIsInstance<TodayDisplayItem.LooseHabit>()
            .associate { it.uiItem.habit.id to it.uiItem }

        val topBlocks = mutableListOf<Pair<Boolean, List<TodayDisplayItem>>>()
        val consumedLooseIds = mutableSetOf<Int>()

        for (entry in updatedItems) {
            when (entry) {
                is TodayDisplayItem.FolderGroup -> {
                    val hasFailed = entry.containedHabits.any { it.isFailed }
                    val isFolderDone = entry.totalCount > 0 && entry.completedCount == entry.totalCount && !hasFailed
                    topBlocks.add(isFolderDone to listOf(entry))
                }
                is TodayDisplayItem.LooseHabit -> {
                    val h = entry.uiItem.habit
                    if (h.id in consumedLooseIds) continue
                    val anchorId = h.stackedOnHabitId
                    if (anchorId != null && looseHabitItemsById.containsKey(anchorId)) {
                        // Attached when visiting its anchor, unless anchor already skipped (safety)
                        continue
                    }
                    val blockEntries = mutableListOf<TodayDisplayItem>()
                    consumedLooseIds.add(h.id)
                    blockEntries.add(entry)
                    collectLooseChildren(h.id, updatedItems, consumedLooseIds, blockEntries)
                    val isBlockDone = blockEntries.all {
                        it is TodayDisplayItem.LooseHabit && isHabitItemDoneForSort(it.uiItem)
                    }
                    topBlocks.add(isBlockDone to blockEntries)
                }
            }
        }

        // Catch any edge-case loose habits not added via anchor traversal
        for (entry in updatedItems) {
            if (entry is TodayDisplayItem.LooseHabit && entry.uiItem.habit.id !in consumedLooseIds) {
                consumedLooseIds.add(entry.uiItem.habit.id)
                topBlocks.add(isHabitItemDoneForSort(entry.uiItem) to listOf(entry))
            }
        }

        val openResult = mutableListOf<TodayDisplayItem>()
        val doneResult = mutableListOf<TodayDisplayItem>()
        for ((isDone, block) in topBlocks) {
            if (isDone) doneResult.addAll(block) else openResult.addAll(block)
        }
        return openResult + doneResult
    }

    private fun groupIntoHabitBlocks(
        items: List<HabitUiItem>,
        itemsById: Map<Int, HabitUiItem>
    ): List<List<HabitUiItem>> {
        val childrenMap = items
            .filter { it.habit.stackedOnHabitId != null && itemsById.containsKey(it.habit.stackedOnHabitId) }
            .groupBy { it.habit.stackedOnHabitId!! }
        val visited = mutableSetOf<Int>()
        val blocks = mutableListOf<List<HabitUiItem>>()

        fun collectBlock(item: HabitUiItem, out: MutableList<HabitUiItem>) {
            if (!visited.add(item.habit.id)) return
            out.add(item)
            childrenMap[item.habit.id]?.forEach { child -> collectBlock(child, out) }
        }

        for (item in items) {
            val anchorId = item.habit.stackedOnHabitId
            if (anchorId == null || !itemsById.containsKey(anchorId)) {
                val block = mutableListOf<HabitUiItem>()
                collectBlock(item, block)
                if (block.isNotEmpty()) blocks.add(block)
            }
        }
        for (item in items) {
            if (item.habit.id !in visited) {
                val block = mutableListOf<HabitUiItem>()
                collectBlock(item, block)
                if (block.isNotEmpty()) blocks.add(block)
            }
        }
        return blocks
    }

    private fun collectLooseChildren(
        parentId: Int,
        allDisplayItems: List<TodayDisplayItem>,
        consumed: MutableSet<Int>,
        out: MutableList<TodayDisplayItem>
    ) {
        for (candidate in allDisplayItems) {
            if (candidate is TodayDisplayItem.LooseHabit &&
                candidate.uiItem.habit.stackedOnHabitId == parentId &&
                consumed.add(candidate.uiItem.habit.id)
            ) {
                out.add(candidate)
                collectLooseChildren(candidate.uiItem.habit.id, allDisplayItems, consumed, out)
            }
        }
    }
}
