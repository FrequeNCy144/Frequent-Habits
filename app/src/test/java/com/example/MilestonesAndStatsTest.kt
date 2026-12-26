package com.example

import com.example.data.*
import com.example.ui.HabitDetailStatsEngine
import com.example.ui.HabitUiEngine
import com.example.ui.components.calculateOverallVolumePoints
import com.example.ui.screens.stats.calculateHabitSuccessStatsForPeriod
import org.junit.Assert.*
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

class MilestonesAndStatsTest {

    private fun millisFor(date: LocalDate): Long =
        date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    @Test
    fun periodicCalendarWeekly_countsActualCompletionsOnly_whileStreakAndPerfectDaysCoverFullWeek() {
        val prevWeekMon = EffectiveDateHelper.today()
            .minusWeeks(2)
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val prevWeekTue = prevWeekMon.plusDays(1)
        val prevWeekWed = prevWeekMon.plusDays(2)
        val prevWeekThu = prevWeekMon.plusDays(3)
        val prevWeekSun = prevWeekMon.plusDays(6)
        val startMs = millisFor(prevWeekMon)

        val weeklyHabit = Habit(
            id = 100,
            name = "Gym",
            type = "BINARY",
            frequency = "TIMES_WEEKLY",
            specificDays = "3:calendar",
            startDate = startMs,
            createdAt = startMs
        )

        val logs = listOf(
            HabitLog(habitId = 100, date = prevWeekMon.toString(), value = -2f),
            HabitLog(habitId = 100, date = prevWeekTue.toString(), value = -2f),
            HabitLog(habitId = 100, date = prevWeekWed.toString(), value = -2f),
            HabitLog(habitId = 100, date = prevWeekThu.toString(), value = -3f)
        )

        // Total Completions & Overall Volume only count the 3 actual check-ins (not Rest/Moon days)
        assertEquals(3, HabitCompletionCalculators.getCompletedLogsCount(weeklyHabit, logs, "ALL"))
        val volumeBars = calculateOverallVolumePoints(listOf(weeklyHabit), logs, timeframeIndex = 0)
        assertEquals(3, volumeBars.sumOf { it.completions })

        // Habit Streak in Calendar mode counts all 7 active days of the completed week
        val (streakAtSun, longestAtSun) = HabitCalculationEngine.calculateStreak(
            weeklyHabit,
            logs,
            targetDateStr = prevWeekSun.toString()
        )
        assertEquals(7, streakAtSun)
        assertEquals(7, longestAtSun)

        // Perfect Days covers all 7 days once weekly goal is satisfied (Mon..Wed done, Thu..Sun rest)
        val perfectAtSun = StreakCalculator.calculate(
            listOf(weeklyHabit),
            logs,
            targetDateStr = prevWeekSun.toString()
        )
        assertEquals(7, perfectAtSun.totalPerfectDays)
        assertEquals(7, perfectAtSun.perfectDaysStreak)
        assertEquals(7, perfectAtSun.currentStreak)

        // ProfileStats & AchievementEvaluator align with those exact counts
        val profile = HabitUiEngine.calculateProfileStats(listOf(weeklyHabit), logs, perfectAtSun)
        assertEquals(3, profile.totalGlobalCompletions)
        assertEquals(7, profile.perfectDaysStreak)
        assertEquals(1, profile.unlockedPerfectDays)
        assertEquals(1, profile.unlockedHabitStreaks)

        val unlockedIds = AchievementEvaluator.calculateUnlockedAchievementsList(profile, "de").map { it.id }.toSet()
        assertTrue(unlockedIds.contains("PERF_7"))
        assertTrue(unlockedIds.contains("STREAK_100_7"))
        assertFalse(unlockedIds.contains("COMP_10"))
    }

    @Test
    fun periodicRollingWeekly_countsActualCompletionsOnly_andRollingStreakPerDay() {
        val today = EffectiveDateHelper.today()
        val startDate = today.minusDays(8)
        val startMs = millisFor(startDate)

        val rollingHabit = Habit(
            id = 101,
            name = "Reading",
            type = "BINARY",
            frequency = "TIMES_WEEKLY",
            specificDays = "3", // rolling 7-day window
            startDate = startMs,
            createdAt = startMs
        )

        val logs = listOf(
            HabitLog(habitId = 101, date = startDate.toString(), value = -2f),
            HabitLog(habitId = 101, date = startDate.plusDays(1).toString(), value = -2f),
            HabitLog(habitId = 101, date = startDate.plusDays(2).toString(), value = -2f)
        )

        assertEquals(3, HabitCompletionCalculators.getCompletedLogsCount(rollingHabit, logs, "ALL"))

        // At startDate + 6 (7-day window still includes startDate..startDate+2): streak = 5 days (+2..+6)
        val (curStreak, longestStreak) = HabitCalculationEngine.calculateStreak(
            rollingHabit,
            logs,
            targetDateStr = startDate.plusDays(6).toString()
        )
        assertEquals(5, curStreak)
        assertEquals(5, longestStreak)
    }

    @Test
    fun positiveAggregatePeriodic_countsFulfilledPeriod_andPastPartialDaysShowSuccessNotFailed() {
        val today = EffectiveDateHelper.today()
        val prevWeekMon = today.minusWeeks(2).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val prevWeekWed = prevWeekMon.plusDays(2)
        val prevWeekFri = prevWeekMon.plusDays(4)
        val prevWeekSun = prevWeekMon.plusDays(6)
        val startMs = millisFor(prevWeekMon)

        val runHabit = Habit(
            id = 102,
            name = "Run 15km",
            type = "NUMBER",
            unit = "km",
            targetValue = 15f,
            isAggregateSum = true,
            frequency = "TIMES_WEEKLY",
            specificDays = "3:calendar",
            startDate = startMs,
            createdAt = startMs
        )

        val logs = listOf(
            HabitLog(habitId = 102, date = prevWeekMon.toString(), value = 5f),
            HabitLog(habitId = 102, date = prevWeekWed.toString(), value = 5f),
            HabitLog(habitId = 102, date = prevWeekFri.toString(), value = 5f)
        )

        // Fulfilled weekly aggregate sum counts as +1 completion across Milestones & Overall Volume
        assertEquals(1, HabitCompletionCalculators.getCompletedLogsCount(runHabit, logs, "ALL"))
        val volumeBars = calculateOverallVolumePoints(listOf(runHabit), logs, timeframeIndex = 0)
        assertEquals(1, volumeBars.sumOf { it.completions })

        // Past partial check-ins in that fulfilled week show SUCCESS (not FAILED!)
        assertEquals(
            "SUCCESS",
            getLogStatus(runHabit, logs[0], prevWeekMon.toString(), prevWeekMon.toString(), today.toString(), logs = logs)
        )
        assertEquals(
            "SUCCESS",
            getLogStatus(runHabit, logs[1], prevWeekWed.toString(), prevWeekMon.toString(), today.toString(), logs = logs)
        )
        assertEquals(
            "REST",
            getLogStatus(runHabit, null, prevWeekSun.toString(), prevWeekMon.toString(), today.toString(), logs = logs)
        )

        val rateStats = calculateHabitSuccessStatsForPeriod(runHabit, logs, periodIndex = 3, todayStr = prevWeekSun.toString())
        assertEquals(3, rateStats.doneCount)
        assertEquals(0, rateStats.missedCount)

        val rateStatsAtToday = calculateHabitSuccessStatsForPeriod(runHabit, logs, periodIndex = 3)
        assertEquals(3, rateStatsAtToday.doneCount)
        assertTrue(rateStatsAtToday.missedCount > 0)

        // Perfect Days at end of that fulfilled week succeeds cleanly
        val perfectAtSun = StreakCalculator.calculate(listOf(runHabit), logs, targetDateStr = prevWeekSun.toString())
        assertTrue(perfectAtSun.perfectDaysStreak > 0)

        // Open current week partial check-in stays PENDING (never FAILED while week is still open)
        val curWeekMon = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val curLogs = logs + HabitLog(habitId = 102, date = curWeekMon.toString(), value = 4f)
        assertEquals(
            "PENDING",
            getLogStatus(runHabit, curLogs.last(), curWeekMon.toString(), prevWeekMon.toString(), today.toString(), logs = curLogs)
        )
    }

    @Test
    fun negativeAggregatePeriodic_exceedingWeeklyLimit_breaksPerfectDays_andNeverCountsCompletion() {
        val today = EffectiveDateHelper.today()
        val prevWeekMon = today.minusWeeks(2).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val prevWeekTue = prevWeekMon.plusDays(1)
        val startMs = millisFor(prevWeekMon)

        val coffeeLimitHabit = Habit(
            id = 103,
            name = "Max 5 coffees",
            type = "NUMBER",
            targetValue = 5f,
            isAggregateSum = true,
            isNegative = true,
            frequency = "TIMES_WEEKLY",
            specificDays = "3:calendar",
            startDate = startMs,
            createdAt = startMs
        )

        // Each single day (3f) <= 5f, but weekly sum = 6f > 5f!
        val overLimitLogs = listOf(
            HabitLog(habitId = 103, date = prevWeekMon.toString(), value = 3f),
            HabitLog(habitId = 103, date = prevWeekTue.toString(), value = 3f)
        )

        assertEquals(0, HabitCompletionCalculators.getCompletedLogsCount(coffeeLimitHabit, overLimitLogs, "ALL"))
        val volumeBars = calculateOverallVolumePoints(listOf(coffeeLimitHabit), overLimitLogs, timeframeIndex = 0)
        assertEquals(0, volumeBars.sumOf { it.completions })

        val perfectOnTue = StreakCalculator.calculate(
            listOf(coffeeLimitHabit),
            overLimitLogs,
            targetDateStr = prevWeekTue.toString()
        )
        assertEquals(0, perfectOnTue.currentStreak)
    }

    @Test
    fun futureLogs_pausedDays_andArchivedBonusHabits_areExcludedFromMilestonesAndPerfectDays() {
        val today = EffectiveDateHelper.today()
        val yesterday = today.minusDays(1)
        val tomorrow = today.plusDays(1)
        val startMs = millisFor(yesterday)

        val dailyHabit = Habit(
            id = 104,
            name = "Meditate",
            type = "BINARY",
            frequency = "DAILY",
            startDate = startMs,
            createdAt = startMs
        )

        val logs = listOf(
            HabitLog(habitId = 104, date = yesterday.toString(), value = -2f, isPaused = true),
            HabitLog(habitId = 104, date = today.toString(), value = -2f),
            HabitLog(habitId = 104, date = tomorrow.toString(), value = -2f) // future log must be ignored
        )

        assertEquals(1, HabitCompletionCalculators.getCompletedLogsCount(dailyHabit, logs, "ALL"))
        val volumeBars = calculateOverallVolumePoints(listOf(dailyHabit), logs, timeframeIndex = 0)
        assertEquals(1, volumeBars.sumOf { it.completions })

        val detailState = HabitDetailStatsEngine.calculateHabitDetailUiState(104, listOf(dailyHabit), logs, "de", 0)
        assertNotNull(detailState)
        assertEquals(1, detailState!!.totalCount)

        // Archived habit with bonus day must never create Perfect Days or completions inside StreakCalculator
        val archivedBonusHabit = Habit(
            id = 105,
            name = "Old Bonus Habit",
            type = "BINARY",
            frequency = "SPECIFIC",
            specificDays = "week:1",
            scheduleExceptions = HabitScheduleExceptionHelper.serializeExceptions(
                listOf(HabitScheduleException(type = HabitScheduleExceptionHelper.TYPE_BONUS, activeDate = yesterday.toString()))
            ),
            isArchived = true,
            startDate = millisFor(today.minusDays(7)),
            createdAt = millisFor(today.minusDays(7))
        )
        val archivedPerfect = StreakCalculator.calculate(
            listOf(archivedBonusHabit),
            listOf(HabitLog(habitId = 105, date = yesterday.toString(), value = -2f)),
            targetDateStr = today.toString()
        )
        assertEquals(0, archivedPerfect.totalPerfectDays)
        assertEquals(0, archivedPerfect.perfectDaysStreak)
    }
}
