package com.example

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.EffectiveDateHelper
import com.example.data.FolderStorageHelper
import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.data.HabitUiItem
import com.example.ui.screens.today.buildTodayDisplayItems
import com.example.widget.RecentWidgetTaps
import com.example.widget.WidgetConfigPreferences
import com.example.widget.WidgetHiddenStatus
import com.example.widget.WidgetHiddenStatus.COMPLETED
import com.example.widget.WidgetHiddenStatus.FAILED
import com.example.widget.WidgetHiddenStatus.PAUSED
import com.example.widget.WidgetInstanceConfig
import com.example.widget.WidgetListBuilder
import com.example.widget.WidgetSortOverride
import com.frequent.habits.R
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WidgetStatusFilterTest {

    private val folder = HabitFolder(id = 100, name = "Folder", sortOrder = 0)

    private fun item(
        id: Int,
        folderId: Int? = null,
        stackedOn: Int? = null,
        completed: Boolean = false,
        failed: Boolean = false,
        paused: Boolean = false,
        rest: Boolean = false,
        weeklyReached: Boolean = false,
        optional: Boolean = false
    ) = HabitUiItem(
        habit = Habit(id = id, name = "H$id", sortOrder = id, folderId = folderId, stackedOnHabitId = stackedOn),
        currentValue = 0f,
        isCompleted = completed,
        isFailed = failed,
        isPaused = paused,
        hasLog = completed || failed || paused || rest,
        isRest = rest,
        isWeeklyTargetReached = weeklyReached,
        isPeriodicBufferOptional = optional
    )

    private fun build(
        items: List<HabitUiItem>,
        hidden: Set<WidgetHiddenStatus>,
        folders: List<HabitFolder> = listOf(folder),
        keepVisible: Set<Int> = emptySet()
    ) = WidgetListBuilder.build(buildTodayDisplayItems(items, folders, isToday = false), hidden, keepVisible)

    private fun habitIds(rows: List<WidgetListItem>) =
        rows.filterIsInstance<WidgetListItem.HabitItem>().map { it.uiItem.habit.id }

    /** Habit names on the widget, read through a new factory as Android may recreate it between taps. */
    private fun shownNames(context: Context, widgetId: Int): List<String> {
        val factory = HabitWidgetFactory(
            context, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
        )
        factory.onDataSetChanged()
        return (0 until factory.count).mapNotNull {
            factory.getViewAt(it)!!.apply(context, FrameLayout(context))
                .findViewById<TextView>(R.id.widget_habit_name)?.text?.toString()
        }
    }

    @Test
    fun eachStatusIsHiddenIndependently() {
        val items = listOf(
            item(1),
            item(2, completed = true),
            item(3, rest = true),
            item(4, weeklyReached = true),
            item(5, failed = true),
            item(6, paused = true),
            item(7, weeklyReached = true, failed = true)
        )
        assertEquals(listOf(1, 2, 3, 4, 5, 6, 7), habitIds(build(items, emptySet())))
        assertEquals(listOf(1, 5, 6, 7), habitIds(build(items, setOf(COMPLETED))))
        assertEquals(listOf(1, 2, 3, 4, 6), habitIds(build(items, setOf(FAILED))))
        assertEquals(listOf(1, 2, 3, 4, 5, 7), habitIds(build(items, setOf(PAUSED))))
        assertEquals(listOf(1), habitIds(build(items, WidgetHiddenStatus.entries.toSet())))
    }

    @Test
    fun limitHabitStaysVisibleUntilLimitIsExceeded() {
        val base = item(1, completed = true)
        val limit = base.copy(habit = base.habit.copy(type = "NUMBER", isNegative = true, targetValue = 3f))
        assertFalse(WidgetListBuilder.isHidden(limit, setOf(COMPLETED, FAILED)))
        assertTrue(WidgetListBuilder.isHidden(limit.copy(isCompleted = false, isFailed = true), setOf(FAILED)))

        val avoid = base.copy(habit = base.habit.copy(type = "BINARY", isNegative = true))
        assertTrue(WidgetListBuilder.isHidden(avoid, setOf(COMPLETED)))
    }

    @Test
    fun folderKeepsFullCountsAndMarksLastVisibleHabit() {
        val rows = build(
            listOf(item(1, 100, completed = true), item(2, 100), item(3, 100, completed = true)),
            setOf(COMPLETED)
        )
        val header = rows.first() as WidgetListItem.FolderHeader
        assertEquals(2, header.completedCount)
        assertEquals(3, header.totalCount)
        assertEquals(listOf(2), habitIds(rows))
        assertTrue((rows.last() as WidgetListItem.HabitItem).isLastInFolder)
    }

    @Test
    fun folderWithOnlyHiddenHabitsIsLeftOut() {
        val items = listOf(item(1, 100, completed = true), item(2, 100, failed = true))
        assertTrue(build(items, setOf(COMPLETED, FAILED)).isEmpty())
        assertTrue(build(items, setOf(COMPLETED, FAILED), listOf(folder.copy(isCollapsed = true))).isEmpty())
    }

    @Test
    fun hiddenFailedHabitsStillDecideFolderState() {
        val rows = build(
            listOf(item(1, 100, completed = true), item(2, 100, failed = true), item(3, 100, optional = true)),
            setOf(COMPLETED, FAILED)
        )
        assertFalse((rows.first() as WidgetListItem.FolderHeader).isAllFailed)
        assertEquals(listOf(3), habitIds(rows))
    }

    @Test
    fun stackedHabitStaysVisibleWhenItsAnchorIsHidden() {
        val items = listOf(item(1, completed = true), item(2, stackedOn = 1))
        assertEquals(listOf(2), habitIds(build(items, setOf(COMPLETED))))
    }

    @Test
    fun justTappedHabitsStayVisible() {
        val items = listOf(item(1, completed = true), item(2, completed = true), item(3, 100, completed = true))
        assertEquals(listOf(1), habitIds(build(items, setOf(COMPLETED), keepVisible = setOf(1))))

        val folderRows = build(items, setOf(COMPLETED), keepVisible = setOf(3))
        assertTrue(folderRows.first() is WidgetListItem.FolderHeader)
        assertEquals(listOf(3), habitIds(folderRows))
    }

    @Test
    fun everyTapRestartsTheWait() = runTest {
        var refreshes = 0
        RecentWidgetTaps.record(listOf(1), emptyList(), backgroundScope) { refreshes++ }
        advanceTimeBy(RecentWidgetTaps.KEEP_VISIBLE_MS - 1)
        RecentWidgetTaps.record(listOf(2), emptyList(), backgroundScope) { refreshes++ }
        advanceTimeBy(RecentWidgetTaps.KEEP_VISIBLE_MS - 1)
        assertEquals(setOf(1, 2), RecentWidgetTaps.current().keys)
        assertEquals(0, refreshes)

        advanceTimeBy(2)
        assertEquals(emptySet<Int>(), RecentWidgetTaps.current().keys)
        assertEquals(1, refreshes)
    }

    @Test
    fun tappedHabitCanBeMarkedFailedBeforeItIsHidden() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val widgetId = shadowOf(AppWidgetManager.getInstance(context))
            .createWidget(HabitWidgetProvider::class.java, R.layout.habit_widget)
        val dao = AppDatabase.getDatabase(context).habitDao()
        val habitId = dao.insertHabit(Habit(name = "Tapped")).toInt()
        val today = EffectiveDateHelper.todayString(context)
        fun showsHabit() = "Tapped" in shownNames(context, widgetId)

        // Without a status filter there is nothing to wait for
        HabitWidgetActions.performToggleHabit(context, habitId)
        assertEquals(emptySet<Int>(), RecentWidgetTaps.current().keys)
        dao.deleteLogsForHabitOnDate(habitId, today)

        WidgetConfigPreferences.saveWidgetConfig(
            context, WidgetInstanceConfig(widgetId = widgetId, hiddenStatuses = setOf(COMPLETED, FAILED))
        )
        HabitWidgetActions.performToggleHabit(context, habitId)
        assertEquals(-2f, dao.getLogsForHabitOnDate(habitId, today).single().value)
        assertTrue(showsHabit())
        HabitWidgetActions.performToggleHabit(context, habitId)
        assertEquals(-1f, dao.getLogsForHabitOnDate(habitId, today).single().value)
        assertTrue(showsHabit())

        // Replace the real 5 second wait with one on the test clock
        RecentWidgetTaps.record(emptyList(), emptyList(), backgroundScope) {}
        advanceTimeBy(RecentWidgetTaps.KEEP_VISIBLE_MS + 1)
        assertFalse(showsHabit())
    }

    @Test
    fun tappedHabitsKeepTheirPlaceUntilTheWaitEnds() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val widgetId = shadowOf(AppWidgetManager.getInstance(context))
            .createWidget(HabitWidgetProvider::class.java, R.layout.habit_widget)
        WidgetConfigPreferences.saveWidgetConfig(
            context,
            WidgetInstanceConfig(widgetId, sortCompletedToBottom = WidgetSortOverride.ON, hiddenStatuses = setOf(FAILED))
        )
        val folder = HabitFolder(id = 100, name = "Folder", sortOrder = 0)
        FolderStorageHelper.saveFolders(context, listOf(folder))
        val dao = AppDatabase.getDatabase(context).habitDao()
        val ids = listOf("A" to null, "B" to null, "C" to 100, "D" to 100).mapIndexed { index, (name, folderId) ->
            dao.insertHabit(Habit(name = name, sortOrder = index, folderId = folderId)).toInt()
        }
        // Other test classes may leave habits in the shared database
        fun shownNames() = shownNames(context, widgetId).filter { it in setOf("A", "B", "C", "D") }
        fun endWait() {
            RecentWidgetTaps.record(emptyList(), emptyList(), backgroundScope) {}
            advanceTimeBy(RecentWidgetTaps.KEEP_VISIBLE_MS + 1)
        }

        HabitWidgetActions.performToggleHabit(context, ids[0])
        HabitWidgetActions.performToggleHabit(context, ids[2])
        assertEquals(listOf("A", "B", "C", "D"), shownNames())
        endWait()
        assertEquals(listOf("B", "D", "C", "A"), shownNames())

        // Already at the bottom: marking it failed must not move it up before it is hidden
        HabitWidgetActions.performToggleHabit(context, ids[0])
        assertEquals(listOf("B", "D", "C", "A"), shownNames())
        endWait()
        assertEquals(listOf("B", "D", "C"), shownNames())
    }

    @Test
    fun hiddenStatusesPersistPerWidgetAndSurviveBackup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WidgetConfigPreferences.saveWidgetConfig(
            context, WidgetInstanceConfig(widgetId = 1, hiddenStatuses = setOf(COMPLETED, PAUSED))
        )
        WidgetConfigPreferences.saveWidgetConfig(context, WidgetInstanceConfig(widgetId = 2))
        fun hidden(id: Int) = WidgetConfigPreferences.getWidgetConfig(context, id).hiddenStatuses

        assertEquals(setOf(COMPLETED, PAUSED), hidden(1))
        assertEquals(emptySet<WidgetHiddenStatus>(), hidden(2))

        val backup = WidgetConfigPreferences.exportToJsonArray(context).toString()
        WidgetConfigPreferences.removeWidgetConfig(context, 1)
        assertEquals(emptySet<WidgetHiddenStatus>(), hidden(1))
        WidgetConfigPreferences.restoreFromJsonArray(context, JSONArray(backup))
        assertEquals(setOf(COMPLETED, PAUSED), hidden(1))

        // Backups made before this option existed restore with nothing hidden
        WidgetConfigPreferences.restoreFromJsonArray(context, JSONArray("""[{"widgetId":1}]"""))
        assertEquals(emptySet<WidgetHiddenStatus>(), hidden(1))
    }
}
