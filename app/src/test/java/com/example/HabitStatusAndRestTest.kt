package com.example

import com.example.data.*
import com.example.ui.HabitAnalyticsEngine
import com.example.ui.HabitDetailStatsEngine
import com.example.ui.HabitUiEngine
import com.example.ui.components.calculateHabitVolumeStats
import com.example.ui.screens.stats.calculateHabitSuccessStatsForPeriod
import org.junit.Assert.*
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

class HabitStatusAndRestTest {

    private fun millisFor(date: LocalDate): Long =
        date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    @Test
    fun negativeHabit_startsPending_andRequiresExplicitConfirmation() {
        val today = EffectiveDateHelper.today()
        val yesterday = today.minusDays(1)
        val startDate = today.minusDays(3)
        val startMs = millisFor(startDate)

        val quitHabit = Habit(
            id = 10,
            name = "No Sugar",
            type = "BINARY",
            isNegative = true,
            frequency = "DAILY",
            startDate = startMs,
            createdAt = startMs
        )

        // Unlogged today -> PENDING, not completed
        assertFalse(isLogCompleted(quitHabit, null))
        assertEquals(
            "PENDING",
            getLogStatus(quitHabit, null, today.toString(), startDate.toString(), today.toString())
        )
        // Unlogged past day -> FAILED (since user never confirmed)
        assertEquals(
            "FAILED",
            getLogStatus(quitHabit, null, yesterday.toString(), startDate.toString(), today.toString())
        )

        // Today progress with 0 logs -> 0/1 (not 1/1!)
        assertEquals(0 to 1, HabitUiEngine.calculateTodayProgress(listOf(quitHabit), emptyList(), today.toString()))
        val uiPending = HabitUiEngine.calculateActiveHabitUiItems(listOf(quitHabit), emptyList(), today.toString()).single()
        assertFalse(uiPending.isCompleted)
        assertFalse(uiPending.isFailed)
        assertFalse(uiPending.isRest)

        // Explicitly confirmed clean (-2f) on yesterday + today -> streak 2, 100% rate
        val cleanLogs = listOf(
            HabitLog(habitId = 10, date = startDate.toString(), value = -2f),
            HabitLog(habitId = 10, date = startDate.plusDays(1).toString(), value = -2f),
            HabitLog(habitId = 10, date = yesterday.toString(), value = -2f),
            HabitLog(habitId = 10, date = today.toString(), value = -2f)
        )
        assertTrue(isLogCompleted(quitHabit, cleanLogs.last()))
        assertEquals(1 to 1, HabitUiEngine.calculateTodayProgress(listOf(quitHabit), cleanLogs, today.toString()))
        val (curStreak, longestStreak) = HabitCalculationEngine.calculateStreak(quitHabit, cleanLogs, today.toString())
        assertEquals(4, curStreak)
        assertEquals(4, longestStreak)
        assertEquals(100, HabitCalculationEngine.calculateCompletionRate(quitHabit, cleanLogs, today.toString()))
        assertTrue(ChallengeCalculationEngine.isNegativeDayClean(quitHabit, cleanLogs.last()))
        assertFalse(ChallengeCalculationEngine.isNegativeDayClean(quitHabit, null))

        // Relapse (-1f) on today -> FAILED, streak stays at previous 3 only until day closes or resets to 0 when failed today
        val failedLogs = cleanLogs.dropLast(1) + HabitLog(habitId = 10, date = today.toString(), value = -1f)
        val uiFailed = HabitUiEngine.calculateActiveHabitUiItems(listOf(quitHabit), failedLogs, today.toString()).single()
        assertTrue(uiFailed.isFailed)
        assertFalse(uiFailed.isCompleted)
        assertEquals(0 to 1, HabitUiEngine.calculateTodayProgress(listOf(quitHabit), failedLogs, today.toString()))
    }

    @Test
    fun negativeNumericHabit_requiresConfirmation_andRespectsLimit() {
        val today = EffectiveDateHelper.today()
        val startMs = millisFor(today.minusDays(2))
        val limitHabit = Habit(
            id = 11,
            name = "Screen time",
            type = "NUMBER",
            targetValue = 30f,
            isNegative = true,
            frequency = "DAILY",
            startDate = startMs,
            createdAt = startMs
        )

        assertFalse(isLogCompleted(limitHabit, null))
        assertTrue(isLogCompleted(limitHabit, HabitLog(habitId = 11, date = today.toString(), value = -2f)))
        assertTrue(isLogCompleted(limitHabit, HabitLog(habitId = 11, date = today.toString(), value = 20f)))
        assertFalse(isLogCompleted(limitHabit, HabitLog(habitId = 11, date = today.toString(), value = 45f)))
        assertFalse(isLogCompleted(limitHabit, HabitLog(habitId = 11, date = today.toString(), value = -1f)))
    }

    @Test
    fun periodicHabit_restDayLifecycle_andStatsConsistency() {
        // Anchor a completed week 2 weeks ago so all days Mon..Sun are in the past or relative to week1Sun
        val weekMon = EffectiveDateHelper.today()
            .minusWeeks(2)
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekTue = weekMon.plusDays(1)
        val weekWed = weekMon.plusDays(2)
        val weekThu = weekMon.plusDays(3)
        val weekFri = weekMon.plusDays(4)
        val startMs = millisFor(weekMon)

        val periodicHabit = Habit(
            id = 20,
            name = "Workout",
            type = "BINARY",
            isNegative = false,
            frequency = "TIMES_WEEKLY",
            specificDays = "3:calendar",
            startDate = startMs,
            createdAt = startMs
        )

        val baseLogs = listOf(
            HabitLog(habitId = 20, date = weekMon.toString(), value = -2f),
            HabitLog(habitId = 20, date = weekTue.toString(), value = -2f),
            HabitLog(habitId = 20, date = weekWed.toString(), value = -2f)
        )

        // Without Thu's log, 3/3 weekly target is already satisfied
        assertTrue(PeriodicStreakCalculator.isPeriodicTargetSatisfiedWithoutDate(periodicHabit, weekThu.toString(), baseLogs))

        // Step 0: Thu has log == null -> target reached in UI, today progress is 1/1;
        // on today itself it remains PENDING until answered, while once Thu is in the past it renders as REST
        val uiStart = HabitUiEngine.calculateActiveHabitUiItems(listOf(periodicHabit), baseLogs, weekThu.toString()).single()
        assertTrue(uiStart.isWeeklyTargetReached)
        assertFalse(uiStart.isCompleted)
        assertFalse(uiStart.isRest)
        assertFalse(uiStart.isPeriodicBufferOptional)
        assertEquals(3, uiStart.weeklyLoggedCount)
        assertEquals(1 to 1, HabitUiEngine.calculateTodayProgress(listOf(periodicHabit), baseLogs, weekThu.toString()))
        assertEquals(
            "PENDING",
            getLogStatus(periodicHabit, null, weekThu.toString(), weekMon.toString(), weekThu.toString(), isWeeklyTargetReached = true, logs = baseLogs)
        )
        assertEquals(
            "REST",
            getLogStatus(periodicHabit, null, weekThu.toString(), weekMon.toString(), weekFri.toString(), isWeeklyTargetReached = true, logs = baseLogs)
        )

        // Step 1: Bonus tap (-2f) -> SUCCESS, count increments to 4/3
        val bonusLogs = baseLogs + HabitLog(habitId = 20, date = weekThu.toString(), value = -2f)
        val uiBonus = HabitUiEngine.calculateActiveHabitUiItems(listOf(periodicHabit), bonusLogs, weekThu.toString()).single()
        assertTrue(uiBonus.isCompleted)
        assertFalse(uiBonus.isRest)
        assertEquals(4, uiBonus.weeklyLoggedCount)

        // Step 2: Rest day tap (-3f) -> REST, count stays 3/3, progress stays 1/1 (100%), not failed!
        val restLogs = baseLogs + HabitLog(habitId = 20, date = weekThu.toString(), value = -3f)
        val uiRest = HabitUiEngine.calculateActiveHabitUiItems(listOf(periodicHabit), restLogs, weekThu.toString()).single()
        assertTrue(uiRest.isRest)
        assertFalse(uiRest.isCompleted)
        assertFalse(uiRest.isFailed)
        assertFalse(uiRest.isPeriodicBufferOptional)
        assertEquals(3, uiRest.weeklyLoggedCount)
        assertEquals(1 to 1, HabitUiEngine.calculateTodayProgress(listOf(periodicHabit), restLogs, weekThu.toString()))
        assertEquals(
            "REST",
            getLogStatus(periodicHabit, restLogs.last(), weekThu.toString(), weekMon.toString(), weekThu.toString(), isWeeklyTargetReached = true, logs = restLogs)
        )

        // Streak & Completion Rate keep 100% with REST day
        val (curStreak, _) = HabitCalculationEngine.calculateStreak(periodicHabit, restLogs, weekThu.toString())
        assertEquals(4, curStreak)
        assertEquals(100, HabitCalculationEngine.calculateCompletionRate(periodicHabit, restLogs, weekThu.toString()))

        // Step 3: Unchecking Monday drops weekly count to 2/3 -> stale -3f on Thu automatically degrades back to PENDING (Today)
        val droppedMonLogs = restLogs.filterNot { it.date == weekMon.toString() }
        assertFalse(PeriodicStreakCalculator.isPeriodicTargetSatisfiedWithoutDate(periodicHabit, weekThu.toString(), droppedMonLogs))
        val uiDegraded = HabitUiEngine.calculateActiveHabitUiItems(listOf(periodicHabit), droppedMonLogs, weekThu.toString()).single()
        assertFalse(uiDegraded.isWeeklyTargetReached)
        assertFalse(uiDegraded.isRest)
        assertFalse(uiDegraded.isCompleted)
        assertEquals(
            "PENDING",
            getLogStatus(periodicHabit, uiDegraded.let { droppedMonLogs.last() }, weekThu.toString(), weekMon.toString(), weekThu.toString(), isWeeklyTargetReached = false, logs = droppedMonLogs)
        )
        assertEquals(
            "INACTIVE",
            getLogStatus(periodicHabit, droppedMonLogs.last(), weekThu.toString(), weekMon.toString(), weekFri.toString(), isWeeklyTargetReached = false, logs = droppedMonLogs)
        )

        // Detail stats: weekdayStats and calculateHabitSuccessStatsForPeriod both exclude REST from denominator
        val detail = HabitDetailStatsEngine.calculateHabitDetailUiState(
            habitId = 20,
            habits = listOf(periodicHabit),
            logs = restLogs,
            lang = "de",
            monthOffset = 0
        )
        assertNotNull(detail)
        val thuStat = detail!!.weekdayStats.first { it.first == 3 } // Thursday = index 3
        assertEquals(0, thuStat.second) // Not counted as completion occurrence on Thursday
        assertEquals(0, thuStat.third)

        val periodRateStats = calculateHabitSuccessStatsForPeriod(periodicHabit, restLogs, periodIndex = 3)
        assertEquals(0, periodRateStats.missedCount)
        assertEquals(3, periodRateStats.doneCount) // Mon, Tue, Wed (SUCCESS)
        assertEquals(0, periodRateStats.skippedCount)
        assertTrue(periodRateStats.pendingCount in 0..1) // Only today can be pending depending on weekday
        // REST days (weekThu..weekSun) must NOT be counted in totalCount (otherwise totalCount would be >= 7)
        assertEquals(3 + periodRateStats.pendingCount, periodRateStats.totalCount)

        val analyticsWeek = HabitAnalyticsEngine.calculateAnalyticsUiState(
            habitId = 20,
            habits = listOf(periodicHabit),
            logs = restLogs,
            filter = "WEEK",
            lang = "de",
            verlaufOffset = -2
        )
        assertNotNull(analyticsWeek)
        // Mon, Tue, Wed = 1.0f; Thu (REST) = 0.0f
        assertEquals(1f, analyticsWeek!!.barData[0].second, 0.001f)
        assertEquals(1f, analyticsWeek.barData[1].second, 0.001f)
        assertEquals(1f, analyticsWeek.barData[2].second, 0.001f)
        assertEquals(0f, analyticsWeek.barData[3].second, 0.001f)
    }

    @Test
    fun negativePeriodicHabit_behavesConsistently_withRestDays() {
        val weekMon = EffectiveDateHelper.today()
            .minusWeeks(2)
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekTue = weekMon.plusDays(1)
        val weekWed = weekMon.plusDays(2)
        val weekThu = weekMon.plusDays(3)
        val startMs = millisFor(weekMon)

        val negPeriodic = Habit(
            id = 21,
            name = "Alcohol-free days",
            type = "BINARY",
            isNegative = true,
            frequency = "TIMES_WEEKLY",
            specificDays = "3:calendar",
            startDate = startMs,
            createdAt = startMs
        )

        val logs = listOf(
            HabitLog(habitId = 21, date = weekMon.toString(), value = -2f),
            HabitLog(habitId = 21, date = weekTue.toString(), value = -2f),
            HabitLog(habitId = 21, date = weekWed.toString(), value = -2f),
            HabitLog(habitId = 21, date = weekThu.toString(), value = -3f)
        )

        val uiThu = HabitUiEngine.calculateActiveHabitUiItems(listOf(negPeriodic), logs, weekThu.toString()).single()
        assertTrue(uiThu.isWeeklyTargetReached)
        assertTrue(uiThu.isRest)
        assertFalse(uiThu.isFailed)
        assertFalse(uiThu.isCompleted)
        assertEquals(3, uiThu.weeklyLoggedCount)
        assertEquals(1 to 1, HabitUiEngine.calculateTodayProgress(listOf(negPeriodic), logs, weekThu.toString()))
    }

    @Test
    fun negativeAggregateNumericPeriodic_neutralStart_streak_rest_andOverLimitFail() {
        val weekMon = EffectiveDateHelper.today()
            .minusWeeks(2)
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekTue = weekMon.plusDays(1)
        val weekWed = weekMon.plusDays(2)
        val startMs = millisFor(weekMon)

        val aggLimitHabit = Habit(
            id = 22,
            name = "Weekly Coffee Limit",
            type = "NUMBER",
            targetValue = 5f,
            isAggregateSum = true,
            isNegative = true,
            frequency = "TIMES_WEEKLY",
            specificDays = "3:calendar",
            startDate = startMs,
            createdAt = startMs
        )

        // Neutral start: no logs -> target NOT satisfied, PENDING on Tue
        assertFalse(PeriodicStreakCalculator.isPeriodicTargetSatisfied(aggLimitHabit, weekTue.toString(), emptyList()))
        assertEquals("PENDING", getLogStatus(aggLimitHabit, null, weekTue.toString(), weekMon.toString(), weekTue.toString(), logs = emptyList()))

        // Explicit clean (-2f) on Mon + 2f on Tue -> under limit 5f, target satisfied
        val underLimitLogs = listOf(
            HabitLog(habitId = 22, date = weekMon.toString(), value = -2f),
            HabitLog(habitId = 22, date = weekTue.toString(), value = 2f)
        )
        assertTrue(PeriodicStreakCalculator.isPeriodicTargetSatisfied(aggLimitHabit, weekTue.toString(), underLimitLogs))
        val (curStreak, _) = HabitCalculationEngine.calculateStreak(aggLimitHabit, underLimitLogs, weekTue.toString())
        assertEquals(2, curStreak)

        // Explicit REST (-3f) on Wed keeps period satisfied without breaking streak
        val restLogs = underLimitLogs + HabitLog(habitId = 22, date = weekWed.toString(), value = -3f)
        val uiWed = HabitUiEngine.calculateActiveHabitUiItems(listOf(aggLimitHabit), restLogs, weekWed.toString()).single()
        assertTrue(uiWed.isWeeklyTargetReached)
        assertTrue(uiWed.isRest)
        assertFalse(uiWed.isFailed)
        assertEquals(2f, uiWed.weeklySum, 0.001f)

        // Exceeding target (2f + 4f = 6f > 5f) fails the period and zeroes streak
        val overLimitLogs = underLimitLogs + HabitLog(habitId = 22, date = weekWed.toString(), value = 4f)
        assertFalse(PeriodicStreakCalculator.isPeriodicTargetSatisfied(aggLimitHabit, weekWed.toString(), overLimitLogs))
        val (failedStreak, _) = HabitCalculationEngine.calculateStreak(aggLimitHabit, overLimitLogs, weekWed.toString())
        assertEquals(0, failedStreak)
        val uiOver = HabitUiEngine.calculateActiveHabitUiItems(listOf(aggLimitHabit), overLimitLogs, weekWed.toString()).single()
        assertFalse(uiOver.isWeeklyTargetReached)
    }

    @Test
    fun smartInsightEngine_countsExplicitCheckIns_andExcludesRestAndPaused() {
        val today = EffectiveDateHelper.today()
        val logs = listOf(
            HabitLog(habitId = 30, date = today.minusDays(6).toString(), value = -2f),
            HabitLog(habitId = 30, date = today.minusDays(5).toString(), value = -2f),
            HabitLog(habitId = 30, date = today.minusDays(4).toString(), value = -1f),
            HabitLog(habitId = 30, date = today.minusDays(3).toString(), value = -3f), // REST -> excluded
            HabitLog(habitId = 30, date = today.minusDays(2).toString(), value = -2f, isPaused = true), // Paused -> excluded
            HabitLog(habitId = 30, date = today.minusDays(1).toString(), value = 0f), // Neutral -> excluded
            HabitLog(habitId = 30, date = today.toString(), value = 1f)
        )
        // Only days -6, -5, -4, and today count as unique logged days = 4
        assertEquals(4, SmartInsightEngine.getUniqueLoggedDaysCount(logs))
    }

    @Test
    fun challengeCalculationEngine_skipsPeriodicBufferDays_andCountsCleanDays() {
        val weekMon = EffectiveDateHelper.today()
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val today = EffectiveDateHelper.today()
        val startDate = weekMon.minusWeeks(1)
        val startMs = millisFor(startDate)

        val periodicChallenge = Habit(
            id = 40,
            name = "Workout Challenge",
            type = "BINARY",
            isFinishable = true,
            totalTargetValue = 6f,
            challengeMode = "COUNT",
            frequency = "TIMES_WEEKLY",
            specificDays = "3:calendar",
            startDate = startMs,
            createdAt = startMs
        )

        // Full 3 completions in the previous week (Mon, Tue, Wed) + explicit REST on Thu + no logs on Fri..Sun;
        // plus keep the current week on-pace for past days before today so the test stays deterministic on any weekday.
        val currentWeekPastLogs = (0 until minOf(3, (today.dayOfWeek.value - 1).coerceAtLeast(0))).map { offset ->
            HabitLog(habitId = 40, date = weekMon.plusDays(offset.toLong()).toString(), value = -2f)
        }
        val logs = listOf(
            HabitLog(habitId = 40, date = startDate.toString(), value = -2f),
            HabitLog(habitId = 40, date = startDate.plusDays(1).toString(), value = -2f),
            HabitLog(habitId = 40, date = startDate.plusDays(2).toString(), value = -2f),
            HabitLog(habitId = 40, date = startDate.plusDays(3).toString(), value = -3f)
        ) + currentWeekPastLogs
        val stats = ChallengeCalculationEngine.getChallengeStats(periodicChallenge, logs)
        assertEquals(0, stats.failedDays)
        assertEquals(100, stats.currentRatePercent)

        // Compare against positive daily challenge with same frequency: no REST skips
        val negDailyChallenge = Habit(
            id = 41,
            name = "No Junk",
            type = "BINARY",
            isNegative = true,
            isFinishable = true,
            totalTargetValue = 5f,
            challengeMode = "COUNT",
            frequency = "DAILY",
            startDate = millisFor(today.minusDays(1)),
            createdAt = millisFor(today.minusDays(1))
        )
        val dailyLogs = listOf(
            HabitLog(habitId = 41, date = today.minusDays(1).toString(), value = -2f),
            HabitLog(habitId = 41, date = today.toString(), value = -1f)
        )
        val dailyStats = ChallengeCalculationEngine.getChallengeStats(negDailyChallenge, dailyLogs)
        assertEquals(1, dailyStats.cleanDays)
        assertEquals(1, dailyStats.failedDays)
        assertEquals(50, dailyStats.currentRatePercent)
    }

    @Test
    fun volumeStats_negativeAggregate_requiresExplicitCheckIn_andRejectsExplicitFail() {
        val today = EffectiveDateHelper.today()
        val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val prevWeekStart = weekStart.minusWeeks(1)
        val startMs = millisFor(prevWeekStart)

        val aggNegHabit = Habit(
            id = 50,
            name = "Sugar Grams",
            type = "NUMBER",
            unit = "g",
            targetValue = 50f,
            isAggregateSum = true,
            isNegative = true,
            frequency = "TIMES_WEEKLY",
            specificDays = "3:calendar",
            startDate = startMs,
            createdAt = startMs
        )

        // Previous week has explicit check-in under target (20g <= 50g); current week has NO logs yet (0 check-ins)
        val logsPrevOnly = listOf(
            HabitLog(habitId = 50, date = prevWeekStart.toString(), value = 20f)
        )
        val statsPrevOnly = calculateHabitVolumeStats(aggNegHabit, logsPrevOnly, timeframeIndex = 0)
        assertEquals(1, statsPrevOnly.hitTargetPeriods)

        // Adding an explicit fail (-1f) to current week must NOT count current week as hit even with value 0 <= 50
        val logsWithFail = logsPrevOnly + HabitLog(habitId = 50, date = weekStart.toString(), value = -1f)
        val statsWithFail = calculateHabitVolumeStats(aggNegHabit, logsWithFail, timeframeIndex = 0)
        assertEquals(1, statsWithFail.hitTargetPeriods)
        assertTrue(statsWithFail.bars.last().hasExplicitFail)
    }
}
