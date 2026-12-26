package com.example

import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.data.HabitUiItem
import com.example.ui.screens.today.HabitDisplaySortHelper
import com.example.ui.screens.today.TodayDisplayItem
import com.example.ui.screens.today.buildTodayDisplayItems
import com.example.widget.WidgetSortOverride
import com.example.widget.WidgetThemeOverride
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CompletedAtBottomSortTest {

    private fun habit(
        id: Int,
        name: String,
        sortOrder: Int = id,
        folderId: Int? = null,
        stackedOnHabitId: Int? = null
    ) = Habit(
        id = id,
        name = name,
        sortOrder = sortOrder,
        folderId = folderId,
        stackedOnHabitId = stackedOnHabitId
    )

    private fun item(
        habit: Habit,
        isCompleted: Boolean = false,
        isFailed: Boolean = false,
        isPaused: Boolean = false,
        isRest: Boolean = false,
        isWeeklyReached: Boolean = false
    ) = HabitUiItem(
        habit = habit,
        currentValue = if (isCompleted) 1f else 0f,
        isCompleted = isCompleted,
        isFailed = isFailed,
        isPaused = isPaused,
        hasLog = isCompleted || isFailed || isRest,
        isRest = isRest,
        isWeeklyTargetReached = isWeeklyReached
    )

    @Test
    fun sortHabitItemsCompletedLast_preservesManualOrderWithinSections() {
        val h1 = item(habit(1, "A-Done", sortOrder = 0), isCompleted = true)
        val h2 = item(habit(2, "B-Open", sortOrder = 1), isCompleted = false)
        val h3 = item(habit(3, "C-RestDone", sortOrder = 2), isRest = true)
        val h4 = item(habit(4, "D-Open", sortOrder = 3), isCompleted = false)
        val h5 = item(habit(5, "E-WeeklyDone", sortOrder = 4), isWeeklyReached = true)

        val sorted = HabitDisplaySortHelper.sortHabitItemsCompletedLast(listOf(h1, h2, h3, h4, h5))
        assertEquals(listOf(2, 4, 1, 3, 5), sorted.map { it.habit.id })
    }

    @Test
    fun sortHabitItemsCompletedLast_keepsPausedAndFailedInUpperSection() {
        val done = item(habit(1, "Done", sortOrder = 0), isCompleted = true)
        val failed = item(habit(2, "Failed", sortOrder = 1), isFailed = true)
        val paused = item(habit(3, "Paused", sortOrder = 2), isPaused = true)
        val open = item(habit(4, "Open", sortOrder = 3), isCompleted = false)

        val sorted = HabitDisplaySortHelper.sortHabitItemsCompletedLast(listOf(done, failed, paused, open))
        assertEquals(listOf(2, 3, 4, 1), sorted.map { it.habit.id })
    }

    @Test
    fun sortHabitItemsCompletedLast_keepsStackTogetherUntilEntireStackIsDone() {
        val anchorDone = item(habit(10, "Anchor", sortOrder = 0), isCompleted = true)
        val childOpen = item(habit(11, "ChildOpen", sortOrder = 1, stackedOnHabitId = 10), isCompleted = false)
        val standaloneOpen = item(habit(12, "Standalone", sortOrder = 2), isCompleted = false)

        // Stack has an open child -> whole stack stays in open section in original position
        val partialStackSorted = HabitDisplaySortHelper.sortHabitItemsCompletedLast(
            listOf(anchorDone, childOpen, standaloneOpen)
        )
        assertEquals(listOf(10, 11, 12), partialStackSorted.map { it.habit.id })

        // Once child is also completed -> entire stack sinks below standaloneOpen
        val childDone = childOpen.copy(isCompleted = true, currentValue = 1f)
        val fullStackSorted = HabitDisplaySortHelper.sortHabitItemsCompletedLast(
            listOf(anchorDone, childDone, standaloneOpen)
        )
        assertEquals(listOf(12, 10, 11), fullStackSorted.map { it.habit.id })
    }

    @Test
    fun buildTodayDisplayItems_movesCompletedFoldersAndInsideFolderHabitsToBottom() {
        val folderDone = HabitFolder(id = 100, name = "Morning", sortOrder = 0)
        val folderPartial = HabitFolder(id = 200, name = "Evening", sortOrder = 1)

        val m1 = item(habit(1, "M1", sortOrder = 0, folderId = 100), isCompleted = true)
        val m2 = item(habit(2, "M2", sortOrder = 1, folderId = 100), isCompleted = true)
        val e1 = item(habit(3, "E1-Done", sortOrder = 2, folderId = 200), isCompleted = true)
        val e2 = item(habit(4, "E2-Open", sortOrder = 3, folderId = 200), isCompleted = false)
        val looseDone = item(habit(5, "LooseDone", sortOrder = 4), isCompleted = true)
        val looseOpen = item(habit(6, "LooseOpen", sortOrder = 5), isCompleted = false)

        val result = buildTodayDisplayItems(
            displayedHabits = listOf(m1, m2, e1, e2, looseDone, looseOpen),
            allFolders = listOf(folderDone, folderPartial),
            isToday = true,
            moveCompletedToBottom = true
        )

        // Expected top-level order: folderPartial (still open), looseOpen, folderDone (all done), looseDone
        assertEquals(4, result.size)
        assertTrue(result[0] is TodayDisplayItem.FolderGroup)
        val partialGroup = result[0] as TodayDisplayItem.FolderGroup
        assertEquals(200, partialGroup.folder.id)
        // Inside folderPartial, open habit E2 moves ahead of completed habit E1
        assertEquals(listOf(4, 3), partialGroup.containedHabits.map { it.habit.id })

        assertTrue(result[1] is TodayDisplayItem.LooseHabit)
        assertEquals(6, (result[1] as TodayDisplayItem.LooseHabit).uiItem.habit.id)

        assertTrue(result[2] is TodayDisplayItem.FolderGroup)
        assertEquals(100, (result[2] as TodayDisplayItem.FolderGroup).folder.id)

        assertTrue(result[3] is TodayDisplayItem.LooseHabit)
        assertEquals(5, (result[3] as TodayDisplayItem.LooseHabit).uiItem.habit.id)
    }

    @Test
    fun widgetConfigEnums_parseKeysSafely() {
        assertEquals(WidgetThemeOverride.DARK, WidgetThemeOverride.fromKey("DARK"))
        assertEquals(WidgetThemeOverride.E_INK, WidgetThemeOverride.fromKey("E_INK"))
        assertEquals(WidgetThemeOverride.FOLLOW_APP, WidgetThemeOverride.fromKey("UNKNOWN"))
        assertEquals(WidgetThemeOverride.FOLLOW_APP, WidgetThemeOverride.fromKey(null))

        assertEquals(WidgetSortOverride.ON, WidgetSortOverride.fromKey("ON"))
        assertEquals(WidgetSortOverride.OFF, WidgetSortOverride.fromKey("OFF"))
        assertEquals(WidgetSortOverride.FOLLOW_APP, WidgetSortOverride.fromKey("INVALID"))
        assertFalse(WidgetSortOverride.OFF == WidgetSortOverride.ON)
    }

    @Test
    fun buildTodayDisplayItems_restHabitInFolderCountsTowardCompletionAndBottomSort() {
        val restFolder = HabitFolder(id = 300, name = "RestFolder", sortOrder = 0)
        val openHabit = item(habit(10, "LooseOpen", sortOrder = 1), isCompleted = false)
        val r1 = item(habit(11, "R1-Done", sortOrder = 0, folderId = 300), isCompleted = true)
        val r2 = item(habit(12, "R2-Rest", sortOrder = 1, folderId = 300), isRest = true)

        val result = buildTodayDisplayItems(
            displayedHabits = listOf(r1, r2, openHabit),
            allFolders = listOf(restFolder),
            isToday = true,
            moveCompletedToBottom = true
        )

        assertEquals(2, result.size)
        assertTrue(result[0] is TodayDisplayItem.LooseHabit)
        assertEquals(10, (result[0] as TodayDisplayItem.LooseHabit).uiItem.habit.id)
        assertTrue(result[1] is TodayDisplayItem.FolderGroup)
        val group = result[1] as TodayDisplayItem.FolderGroup
        assertEquals(2, group.completedCount)
        assertEquals(2, group.totalCount)
    }
}
