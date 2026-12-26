package com.example

import com.example.data.*
import com.example.ui.HabitDetailStatsEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class ReviewCalculatorsTest {

    private fun epochNoon(dateStr: String): Long {
        return LocalDate.parse(dateStr).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() + 12 * 3600 * 1000L
    }

    @Test
    fun monthlyReview_excludesMoonRestDays_fromCompletionsAndSuccessRate() {
        val h = Habit(
            id = 1,
            name = "Sport",
            frequency = "TIMES_WEEKLY",
            specificDays = "3",
            startDate = epochNoon("2025-02-01"),
            createdAt = epochNoon("2025-02-01")
        )
        val logs = listOf(
            HabitLog(habitId = 1, date = "2025-02-01", value = 1f),
            HabitLog(habitId = 1, date = "2025-02-02", value = 1f),
            HabitLog(habitId = 1, date = "2025-02-03", value = 1f),
            HabitLog(habitId = 1, date = "2025-02-04", value = -1f), // Failed
            HabitLog(habitId = 1, date = "2025-02-05", value = -3f), // Moon/Rest
            HabitLog(habitId = 1, date = "2025-02-06", value = -3f)  // Moon/Rest
        )

        val data = calculateMonthlyReviewData(
            year = 2025,
            month = 2,
            allHabits = listOf(h),
            allLogs = logs,
            language = "de",
            pendingWindowDays = 0,
            todayOverrideStr = "2025-02-06"
        )

        assertEquals(3, data.totalCompletions)
        assertEquals(4, data.totalCheckIns) // 3 completions + 1 explicit fail, Moon excluded
        assertEquals(75, data.successRate) // 3 / (3 + 1) = 75% (Rest/Moon excluded)
        assertEquals(2, data.restDaysCount)
        assertEquals(3, data.activeDaysCount)
        assertEquals(50, data.activeDaysPercentage) // 3 active / 6 days = 50%
        assertEquals(1, data.mvpHabit?.id)
    }

    @Test
    fun monthlyReview_pendingDaysWithinWindowDoNotReduceSuccessRate() {
        val h = Habit(
            id = 2,
            name = "Lesen",
            frequency = "DAILY",
            startDate = epochNoon("2025-03-01"),
            createdAt = epochNoon("2025-03-01")
        )
        // Mar 1-3 completed, Mar 4-5 unlogged within 7-day pending window when today = 2025-03-06
        val logs = listOf(
            HabitLog(habitId = 2, date = "2025-03-01", value = 1f),
            HabitLog(habitId = 2, date = "2025-03-02", value = 1f),
            HabitLog(habitId = 2, date = "2025-03-03", value = 1f)
        )

        val data = calculateMonthlyReviewData(
            year = 2025,
            month = 3,
            allHabits = listOf(h),
            allLogs = logs,
            language = "de",
            pendingWindowDays = 7,
            todayOverrideStr = "2025-03-06"
        )

        assertEquals(3, data.totalCompletions)
        assertEquals(100, data.successRate)
    }

    @Test
    fun yearlyReview_usesLeapYearDaysAndSeparatesClimberFromFocus() {
        val hStrong = Habit(
            id = 10,
            name = "Meditation",
            frequency = "DAILY",
            startDate = epochNoon("2024-01-01"),
            createdAt = epochNoon("2024-01-01")
        )
        val hWeak = Habit(
            id = 11,
            name = "Dehnen",
            frequency = "DAILY",
            startDate = epochNoon("2024-01-01"),
            createdAt = epochNoon("2024-01-01")
        )

        // 2024 is a leap year (366 days). Give hStrong 183 days (50.0% of 366, whereas 183/365 would also be 50%)
        // Give 366 completed days on hStrong -> 100% (366/366), and only 5 completed days on hWeak
        val logs = mutableListOf<HabitLog>()
        var d = LocalDate.of(2024, 1, 1)
        while (d.year == 2024) {
            logs.add(HabitLog(habitId = 10, date = d.toString(), value = 1f))
            d = d.plusDays(1)
        }
        for (day in 1..5) {
            logs.add(HabitLog(habitId = 11, date = "2024-06-0$day", value = 1f))
        }

        val data = calculateYearlyReviewData(
            year = 2024,
            allHabits = listOf(hStrong, hWeak),
            allLogs = logs,
            language = "de",
            pendingWindowDays = 0,
            todayOverrideStr = "2025-01-02"
        )

        assertEquals(371, data.totalCompletions)
        assertEquals(366, data.activeDaysCount)
        assertEquals(100, data.activeDaysPercentage)
        assertEquals(10, data.topHabit?.id)
        // Biggest Climber (positive strength delta) should be hStrong, NOT the weak habit!
        assertEquals(10, data.growthHabit?.id)
        assertTrue(data.growthDelta > 0)
        // Focus Habit (lowest completion rate) should be hWeak!
        assertNotNull(data.focusHabit)
        assertEquals(11, data.focusHabit?.id)
        assertEquals(5, data.focusCompletions)
    }

    @Test
    fun monthlyReview_focusHabitIsNull_whenAllHabitsHit100Percent() {
        val h = Habit(
            id = 3,
            name = "Wasser",
            frequency = "TIMES_WEEKLY",
            specificDays = "3",
            startDate = epochNoon("2025-04-01"),
            createdAt = epochNoon("2025-04-01")
        )
        val logs = (1..15).map { HabitLog(habitId = 3, date = "2025-04-%02d".format(it), value = 1f) }

        val data = calculateMonthlyReviewData(
            year = 2025,
            month = 4,
            allHabits = listOf(h),
            allLogs = logs,
            language = "en",
            pendingWindowDays = 0,
            todayOverrideStr = "2025-05-05"
        )

        assertNull(data.focusHabit)
    }

    @Test
    fun weekdayFrequency_excludesRestDaysFromGridSuccessAndPercentages() {
        val monday = LocalDate.of(2025, 2, 3) // Monday
        val tuesday = LocalDate.of(2025, 2, 4) // Tuesday
        val h = Habit(
            id = 99,
            name = "Focus",
            frequency = "DAILY",
            startDate = epochNoon(monday.toString()),
            createdAt = epochNoon(monday.toString())
        )
        val logs = listOf(
            HabitLog(habitId = 99, date = monday.toString(), value = -3f), // Moon/Rest on Monday
            HabitLog(habitId = 99, date = tuesday.toString(), value = 1f)  // Success on Tuesday
        )

        val uiState = HabitDetailStatsEngine.calculateHabitDetailUiState(
            habitId = 99,
            habits = listOf(h),
            logs = logs,
            lang = "de",
            monthOffset = 0,
            pendingWindowDays = 0
        )

        assertNotNull(uiState)
        val monStat = uiState!!.weekdayStats[0] // Monday
        val tueStat = uiState.weekdayStats[1] // Tuesday
        assertEquals(0, monStat.second)
        assertEquals(0, monStat.third)
        assertEquals(1, tueStat.second)
    }
}
