package com.example

import com.example.data.Habit
import com.example.data.HabitLog
import com.example.data.SICK_LOG_VALUE
import com.example.data.StoryModeEngine
import com.example.ui.HabitsViewModel
import com.example.ui.canSelectStoryModeInOnboarding
import com.example.ui.resetOnboarding
import com.example.ui.setGameMode
import com.example.ui.setOnboarded
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StoryModeEngineTest {

    private fun startMillis(date: LocalDate): Long =
        date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    @Test
    fun `unlogged missed days outside pending window lower success rate instead of staying 100 percent`() {
        val start = LocalDate.of(2026, 1, 1)
        val today = LocalDate.of(2026, 1, 20)
        val habit = Habit(
            id = 1,
            name = "Read",
            frequency = "DAILY",
            startDate = startMillis(start),
            createdAt = startMillis(start)
        )
        // Log only 10 out of 20 days; days 11..19 are unlogged (outside 1-day pending window)
        val logs = (0L until 10L).map { offset ->
            HabitLog(habitId = 1, date = start.plusDays(offset).toString(), value = 1f)
        }

        val progress = StoryModeEngine.calculateProgress(
            gameMode = "STORY",
            unlockedSlots = 1,
            isCompleted = false,
            hasExited = false,
            cycleStartDateStr = start.toString(),
            habits = listOf(habit),
            logs = logs,
            todayDateStr = today.toString(),
            targetSuccessRate = 85,
            pendingWindowDays = 1
        )

        assertEquals(20, progress.cycleDaysElapsed)
        assertEquals(20, progress.totalXpDays)
        assertEquals(10, progress.completedCount)
        assertEquals(9, progress.missedCount)
        assertEquals(1, progress.pendingCount)
        assertEquals(53, progress.roundedSuccessRate) // 10 / 19 ≈ 52.6%
        assertFalse(progress.isOnTrack)
    }

    @Test
    fun `sick days pause cycle clock without penalizing score`() {
        val start = LocalDate.of(2026, 2, 1)
        val today = LocalDate.of(2026, 2, 5)
        val habit = Habit(
            id = 2,
            name = "Run",
            frequency = "DAILY",
            startDate = startMillis(start),
            createdAt = startMillis(start)
        )
        val logs = listOf(
            HabitLog(habitId = 2, date = "2026-02-01", value = 1f),
            HabitLog(habitId = 2, date = "2026-02-02", value = SICK_LOG_VALUE, isPaused = true),
            HabitLog(habitId = 2, date = "2026-02-03", value = SICK_LOG_VALUE, isPaused = true),
            HabitLog(habitId = 2, date = "2026-02-04", value = 1f),
            HabitLog(habitId = 2, date = "2026-02-05", value = 1f)
        )

        val progress = StoryModeEngine.calculateProgress(
            gameMode = "STORY",
            unlockedSlots = 1,
            isCompleted = false,
            hasExited = false,
            cycleStartDateStr = start.toString(),
            habits = listOf(habit),
            logs = logs,
            todayDateStr = today.toString(),
            targetSuccessRate = 85,
            pendingWindowDays = 1
        )

        assertEquals(3, progress.cycleDaysElapsed)
        assertEquals(2, progress.sickOrPausedDayCount)
        assertEquals(3, progress.completedCount)
        assertEquals(0, progress.missedCount)
        assertEquals(100, progress.roundedSuccessRate)
    }

    @Test
    fun `chapter 1 unlocks slot 2 after 30 days at target rate and chapter 3 graduates at 90 XP`() {
        val start = LocalDate.of(2026, 3, 1)
        val day30 = start.plusDays(29)
        val habit = Habit(
            id = 3,
            name = "Meditate",
            frequency = "DAILY",
            startDate = startMillis(start),
            createdAt = startMillis(start)
        )
        val logs = (0L until 30L).map { offset ->
            HabitLog(habitId = 3, date = start.plusDays(offset).toString(), value = 1f)
        }

        val ch1Done = StoryModeEngine.calculateProgress(
            gameMode = "STORY",
            unlockedSlots = 1,
            isCompleted = false,
            hasExited = false,
            cycleStartDateStr = start.toString(),
            habits = listOf(habit),
            logs = logs,
            todayDateStr = day30.toString(),
            targetSuccessRate = 85,
            pendingWindowDays = 1
        )
        assertTrue(ch1Done.canAdvanceSlot)
        assertFalse(ch1Done.canGraduateToFreePlay)
        assertEquals(30, ch1Done.totalXpDays)

        val ch3Done = StoryModeEngine.calculateProgress(
            gameMode = "STORY",
            unlockedSlots = 3,
            isCompleted = false,
            hasExited = false,
            cycleStartDateStr = start.toString(),
            habits = listOf(habit),
            logs = logs,
            todayDateStr = day30.toString(),
            targetSuccessRate = 85,
            pendingWindowDays = 1
        )
        assertFalse(ch3Done.canAdvanceSlot)
        assertTrue(ch3Done.canGraduateToFreePlay)
        assertEquals(90, ch3Done.totalXpDays)
    }

    @Test
    fun `reaching 30 days below target rate triggers needsRetry instead of unlock`() {
        val start = LocalDate.of(2026, 4, 1)
        val day30 = start.plusDays(29)
        val habit = Habit(
            id = 4,
            name = "Stretch",
            frequency = "DAILY",
            startDate = startMillis(start),
            createdAt = startMillis(start)
        )
        // Only 20 completed out of 30 days = 67% < 85%
        val logs = (0L until 20L).map { offset ->
            HabitLog(habitId = 4, date = start.plusDays(offset).toString(), value = 1f)
        }

        val progress = StoryModeEngine.calculateProgress(
            gameMode = "STORY",
            unlockedSlots = 2,
            isCompleted = false,
            hasExited = false,
            cycleStartDateStr = start.toString(),
            habits = listOf(habit),
            logs = logs,
            todayDateStr = day30.toString(),
            targetSuccessRate = 85,
            pendingWindowDays = 1
        )

        assertFalse(progress.canAdvanceSlot)
        assertFalse(progress.canGraduateToFreePlay)
        assertTrue(progress.needsRetry)
        assertEquals(60, progress.totalXpDays) // chapter 2 completed 30/30
        assertEquals(1f, progress.chapterProgressFraction(1), 0.001f)
        assertEquals(1f, progress.chapterProgressFraction(2), 0.001f)
        assertEquals(0f, progress.chapterProgressFraction(3), 0.001f)
    }

    @Test
    fun `story mode cannot be re-entered by replaying onboarding from settings`() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        app.getSharedPreferences("habit_app_prefs", android.content.Context.MODE_PRIVATE).edit().clear().commit()
        app.getSharedPreferences("habits_settings", android.content.Context.MODE_PRIVATE).edit().clear().commit()

        val vm = HabitsViewModel(app)
        // Initial onboarding allows choosing freely between FREE and STORY
        assertTrue(vm.canSelectStoryModeInOnboarding())
        vm.setGameMode("STORY", allowFromOnboarding = true)
        assertEquals("STORY", vm.gameMode.value)
        vm.setGameMode("FREE", allowFromOnboarding = true)
        assertEquals("FREE", vm.gameMode.value)

        // Finish initial onboarding in FREE mode
        vm.setOnboarded(true)
        assertTrue(vm.hasCompletedInitialOnboarding.value)
        assertFalse(vm.canSelectStoryModeInOnboarding())

        // Replaying onboarding from Settings must NOT allow entering STORY
        vm.resetOnboarding()
        assertFalse(vm.hasOnboarded.value)
        assertTrue(vm.hasCompletedInitialOnboarding.value)
        assertFalse(vm.canSelectStoryModeInOnboarding())
        vm.setGameMode("STORY", allowFromOnboarding = true)
        assertEquals("FREE", vm.gameMode.value)
    }
}
