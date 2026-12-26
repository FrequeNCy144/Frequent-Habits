package com.example

import com.example.data.EffectiveDateHelper
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.ui.HabitUiEngine
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class WidgetMorningResetTest {

    @Test
    fun `daily progress resets cleanly to zero on morning cutoff rollover`() {
        val startMillis = EffectiveDateHelper.dateToEpochMillisNoon(LocalDate.of(2026, 6, 1))
        val dailyBinary = Habit(
            id = 7,
            name = "Morning Meditation",
            icon = "star",
            color = "cyan",
            type = "BINARY",
            frequency = "DAILY",
            startDate = startMillis,
            createdAt = startMillis
        )
        val dailyNumeric = Habit(
            id = 8,
            name = "Water",
            icon = "water",
            color = "blue",
            type = "NUMBER",
            frequency = "DAILY",
            targetValue = 2000f,
            startDate = startMillis,
            createdAt = startMillis
        )

        val logs = listOf(
            HabitLog(habitId = 7, date = "2026-06-14", value = 1f),
            HabitLog(habitId = 8, date = "2026-06-14", value = 2000f)
        )

        val beforeCutoffEffectiveDate = EffectiveDateHelper.computeEffectiveDateForHour(
            offsetHours = 4,
            now = LocalDateTime.of(2026, 6, 15, 3, 59)
        ).toString()
        assertEquals("2026-06-14", beforeCutoffEffectiveDate)

        val beforeCutoffProgress = HabitUiEngine.calculateTodayProgress(
            habits = listOf(dailyBinary, dailyNumeric),
            logs = logs,
            date = beforeCutoffEffectiveDate
        )
        assertEquals(2 to 2, beforeCutoffProgress)

        val afterCutoffEffectiveDate = EffectiveDateHelper.computeEffectiveDateForHour(
            offsetHours = 4,
            now = LocalDateTime.of(2026, 6, 15, 4, 0)
        ).toString()
        assertEquals("2026-06-15", afterCutoffEffectiveDate)

        val morningProgress = HabitUiEngine.calculateTodayProgress(
            habits = listOf(dailyBinary, dailyNumeric),
            logs = logs,
            date = afterCutoffEffectiveDate
        )
        assertEquals(0 to 2, morningProgress)
    }

    @Test
    fun `periodic habit target remains satisfied into new morning without stale daily logs`() {
        val startMillis = EffectiveDateHelper.dateToEpochMillisNoon(LocalDate.of(2026, 6, 8)) // Monday
        val weeklyHabit = Habit(
            id = 9,
            name = "Workout",
            icon = "fitness",
            color = "green",
            type = "BINARY",
            frequency = "TIMES_WEEKLY",
            specificDays = "2:calendar",
            startDate = startMillis,
            createdAt = startMillis
        )
        val logs = listOf(
            HabitLog(habitId = 9, date = "2026-06-09", value = 1f),
            HabitLog(habitId = 9, date = "2026-06-11", value = 1f)
        )

        // On Friday morning (same ISO week, 2/2 reached), progress counts 1/1 as weekly goal is satisfied
        val fridayProgress = HabitUiEngine.calculateTodayProgress(
            habits = listOf(weeklyHabit),
            logs = logs,
            date = "2026-06-12"
        )
        assertEquals(1 to 1, fridayProgress)

        // On next Saturday morning (new ISO week, buffer exhausted with 0 completions), resets to 0/1
        val nextSaturdayProgress = HabitUiEngine.calculateTodayProgress(
            habits = listOf(weeklyHabit),
            logs = logs,
            date = "2026-06-20"
        )
        assertEquals(0 to 1, nextSaturdayProgress)
    }
}
