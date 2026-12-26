package com.example

import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.ui.HabitStatsEngine
import org.junit.Assert.assertEquals
import org.junit.Test

class StatsOrderConsistencyTest {

    @Test
    fun sortHabitsLikeTodayOrder_keepsLooseHabitsAboveFolderWhenLooseSortOrderIsLower() {
        val folderA = HabitFolder(id = 1, name = "Morning", sortOrder = 0)
        val looseTop = Habit(id = 10, name = "Drink Water", sortOrder = 0, folderId = null)
        val folderFirst = Habit(id = 20, name = "Meditate", sortOrder = 1, folderId = 1)
        val looseBottom = Habit(id = 30, name = "Read", sortOrder = 2, folderId = null)
        val folderSecond = Habit(id = 40, name = "Stretch", sortOrder = 3, folderId = 1)

        val result = HabitStatsEngine.sortHabitsLikeTodayOrder(
            habits = listOf(folderSecond, looseBottom, folderFirst, looseTop),
            folders = listOf(folderA)
        )

        // Expected: looseTop (0), then folderA anchored at index 1 with its habits ordered (20, 40), then looseBottom (2)
        assertEquals(listOf(10, 20, 40, 30), result.map { it.id })
    }

    @Test
    fun sortHabitsLikeTodayOrder_treatsOrphanFolderIdAsLooseHabit() {
        val existingFolder = HabitFolder(id = 1, name = "Focus", sortOrder = 0)
        val orphan = Habit(id = 1, name = "Orphan", sortOrder = 0, folderId = 99)
        val inFolder = Habit(id = 2, name = "Deep Work", sortOrder = 1, folderId = 1)
        val loose = Habit(id = 3, name = "Journal", sortOrder = 2, folderId = null)

        val result = HabitStatsEngine.sortHabitsLikeTodayOrder(
            habits = listOf(loose, inFolder, orphan),
            folders = listOf(existingFolder)
        )

        assertEquals(listOf(1, 2, 3), result.map { it.id })
    }
}
