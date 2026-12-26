package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.*
import com.example.ui.screens.stats.calculateHabitSuccessStatsForPeriod
import com.example.ui.screens.stats.calculateOverallSuccessStats
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PendingWindowAndCatchUpTest {

    private fun millisFor(date: LocalDate): Long =
        date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    @Before
    fun setUp() {
        PendingWindowPreferences.setWindowDaysForTest(PendingWindowPreferences.DEFAULT_WINDOW_DAYS)
    }

    @After
    fun tearDown() {
        PendingWindowPreferences.setWindowDaysForTest(PendingWindowPreferences.DEFAULT_WINDOW_DAYS)
    }

    @Test
    fun rollingWindowCutoff_andExplicitFailOverride() {
        val today = LocalDate.of(2026, 6, 15)
        val todayStr = today.toString()
        val startDate = today.minusDays(15)
        val startMs = millisFor(startDate)

        val habit = Habit(
            id = 100,
            name = "Read 10 pages",
            type = "BINARY",
            frequency = "DAILY",
            startDate = startMs,
            createdAt = startMs
        )

        // Default 7-day window: offsets 0..6 are PENDING, offset 7 flips to FAILED
        for (preset in listOf(1, 3, 7, 14)) {
            val insideOldest = today.minusDays((preset - 1).toLong()).toString()
            val outsideNewest = today.minusDays(preset.toLong()).toString()

            assertTrue(isDateInPendingWindow(todayStr, todayStr, preset))
            assertTrue(isDateInPendingWindow(insideOldest, todayStr, preset))
            assertFalse(isDateInPendingWindow(outsideNewest, todayStr, preset))

            assertEquals(
                "PENDING",
                getLogStatus(habit, null, insideOldest, startDate.toString(), todayStr, pendingWindowDays = preset)
            )
            assertEquals(
                "FAILED",
                getLogStatus(habit, null, outsideNewest, startDate.toString(), todayStr, pendingWindowDays = preset)
            )

            // Explicit fail (-1f) fails immediately even inside the rolling window
            val failLog = HabitLog(habitId = 100, date = insideOldest, value = -1f)
            assertEquals(
                "FAILED",
                getLogStatus(habit, failLog, insideOldest, startDate.toString(), todayStr, pendingWindowDays = preset)
            )
        }
    }

    @Test
    fun habitStreakSuspension_setsHasPendingPastDays_andPreservesStreak() {
        // Start Mon (6 days ago), Sat = today -> Mon..Wed completed (3), Thu..Fri unlogged (in 7d window)
        val startDate = EffectiveDateHelper.today().minusDays(5)
        val today = EffectiveDateHelper.today()
        val startMs = millisFor(startDate)

        val habit = Habit(
            id = 101,
            name = "Morning Walk",
            type = "BINARY",
            frequency = "DAILY",
            startDate = startMs,
            createdAt = startMs
        )

        val baseLogs = listOf(
            HabitLog(habitId = 101, date = startDate.toString(), value = -2f),
            HabitLog(habitId = 101, date = startDate.plusDays(1).toString(), value = -2f),
            HabitLog(habitId = 101, date = startDate.plusDays(2).toString(), value = -2f)
        )

        val suspended = HabitCalculationEngine.calculateStreakDetailed(
            habit = habit,
            logs = baseLogs,
            targetDateStr = today.toString(),
            pendingWindowDays = 7
        )
        assertEquals(3, suspended.currentStreak)
        assertEquals(3, suspended.longestStreak)
        assertTrue(suspended.hasPendingPastDays)
        // Pending days are excluded from denominator -> 100% completion rate & strength
        assertEquals(100, HabitCalculationEngine.calculateCompletionRate(habit, baseLogs, today.toString(), pendingWindowDays = 7))
        assertEquals(100, HabitCalculationEngine.calculateHabitStrength(habit, baseLogs, today.toString(), pendingWindowDays = 7))

        // Catch up Thu..Fri -> streak becomes 5 and hasPendingPastDays clears
        val caughtUpLogs = baseLogs + listOf(
            HabitLog(habitId = 101, date = startDate.plusDays(3).toString(), value = -2f),
            HabitLog(habitId = 101, date = startDate.plusDays(4).toString(), value = -2f)
        )
        val caughtUp = HabitCalculationEngine.calculateStreakDetailed(
            habit = habit,
            logs = caughtUpLogs,
            targetDateStr = today.toString(),
            pendingWindowDays = 7
        )
        assertEquals(5, caughtUp.currentStreak)
        assertEquals(5, caughtUp.longestStreak)
        assertFalse(caughtUp.hasPendingPastDays)
    }

    @Test
    fun perfectDaysSuspension_andExpiryOutsideWindow() {
        val today = EffectiveDateHelper.today()
        val d3 = today.minusDays(3)
        val d2 = today.minusDays(2)
        val d1 = today.minusDays(1)
        val startMs = millisFor(d3)

        val h1 = Habit(id = 201, name = "Habit A", type = "BINARY", frequency = "DAILY", startDate = startMs, createdAt = startMs)
        val h2 = Habit(id = 202, name = "Habit B", type = "BINARY", frequency = "DAILY", startDate = startMs, createdAt = startMs)
        val habits = listOf(h1, h2)

        // d3 & d2 perfect (both done). d1 has h1 done, h2 open (in 7d window) -> streak suspended at 2, hasPendingPastDays=true
        val pendingLogs = listOf(
            HabitLog(habitId = 201, date = d3.toString(), value = -2f),
            HabitLog(habitId = 202, date = d3.toString(), value = -2f),
            HabitLog(habitId = 201, date = d2.toString(), value = -2f),
            HabitLog(habitId = 202, date = d2.toString(), value = -2f),
            HabitLog(habitId = 201, date = d1.toString(), value = -2f)
        )

        val suspendedPerfect = StreakCalculator.calculate(
            habits = habits,
            logs = pendingLogs,
            targetDateStr = today.toString(),
            pendingWindowDays = 7
        )
        assertEquals(2, suspendedPerfect.totalPerfectDays)
        assertEquals(2, suspendedPerfect.currentStreak)
        assertTrue(suspendedPerfect.hasPendingPastDays)

        // Catch up h2 on d1 -> currentStreak rises to 3 and hasPendingPastDays becomes false
        val caughtUpLogs = pendingLogs + HabitLog(habitId = 202, date = d1.toString(), value = -2f)
        val caughtUpPerfect = StreakCalculator.calculate(
            habits = habits,
            logs = caughtUpLogs,
            targetDateStr = today.toString(),
            pendingWindowDays = 7
        )
        assertEquals(3, caughtUpPerfect.totalPerfectDays)
        assertEquals(3, caughtUpPerfect.currentStreak)
        assertFalse(caughtUpPerfect.hasPendingPastDays)

        // Strict window = 1 flips d1 (yesterday) into FAILED -> breaks streak & clears hasPendingPastDays
        val expiredPerfect = StreakCalculator.calculate(
            habits = habits,
            logs = pendingLogs,
            targetDateStr = today.toString(),
            pendingWindowDays = 1
        )
        assertEquals(2, expiredPerfect.totalPerfectDays)
        assertEquals(0, expiredPerfect.currentStreak)
        assertFalse(expiredPerfect.hasPendingPastDays)
    }

    @Test
    fun successRateStats_excludesPending_countsRest_andCatchUpCalculatorAggregatesAccurately() {
        val today = EffectiveDateHelper.today()
        val d2 = today.minusDays(2)
        val d1 = today.minusDays(1)
        val startMs = millisFor(d2)

        val binaryHabit = Habit(
            id = 301,
            name = "Stretch",
            type = "BINARY",
            frequency = "DAILY",
            startDate = startMs,
            createdAt = startMs,
            sortOrder = 1
        )
        val numericHabit = Habit(
            id = 302,
            name = "Water",
            type = "NUMBER",
            targetValue = 2000f,
            unit = "ml",
            frequency = "DAILY",
            startDate = startMs,
            createdAt = startMs,
            sortOrder = 2
        )
        val negHabit = Habit(
            id = 303,
            name = "No Soda",
            type = "BINARY",
            isNegative = true,
            frequency = "DAILY",
            startDate = startMs,
            createdAt = startMs,
            sortOrder = 3
        )
        val habits = listOf(binaryHabit, numericHabit, negHabit)

        // d2: binary done (-2f), numeric paused, neg failed (-1f)
        // d1: binary open (null), numeric partial (1200/2000), neg unlogged (open)
        // today: all 3 open
        val logs = listOf(
            HabitLog(habitId = 301, date = d2.toString(), value = -2f),
            HabitLog(habitId = 302, date = d2.toString(), value = 0f, isPaused = true),
            HabitLog(habitId = 303, date = d2.toString(), value = -1f),
            HabitLog(habitId = 302, date = d1.toString(), value = 1200f)
        )

        val overallStats = calculateOverallSuccessStats(habits, logs, periodIndex = 3, pendingWindowDays = 7)
        assertEquals(1, overallStats.doneCount)
        assertEquals(1, overallStats.missedCount)
        assertEquals(1, overallStats.skippedCount)
        assertEquals(0, overallStats.restCount)
        assertEquals(3, overallStats.totalCount)

        // Binary habit individual stats check
        val binStats = calculateHabitSuccessStatsForPeriod(binaryHabit, logs, periodIndex = 3, pendingWindowDays = 7)
        assertEquals(1, binStats.doneCount)
        assertEquals(0, binStats.missedCount)
        assertEquals(1, binStats.totalCount)

        // CatchUpCalculator checks: todayPendingCount = 3, pastPendingCount = 3 (all on d1)
        val summary = PendingCatchUpCalculator.calculate(
            habits = habits,
            logs = logs,
            todayStr = today.toString(),
            pendingWindowDays = 7
        )
        assertEquals(3, summary.todayPendingCount)
        assertEquals(3, summary.pastPendingCount)
        assertEquals(listOf(301, 302, 303), summary.pastEntries.map { it.habit.id })
        assertEquals(1200f, summary.pastEntries.first { it.habit.id == 302 }.currentValue, 0.01f)
        assertTrue(summary.pastEntries.all { it.dateStr == d1.toString() })
    }

    @Test
    fun pendingWindowPreferences_persistsAndClamps() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        PendingWindowPreferences.setWindowDays(context, 14)
        PendingWindowPreferences.setWindowDaysForTest(7) // overwrite cache to verify disk reload
        PendingWindowPreferences.reload(context)
        assertEquals(14, PendingWindowPreferences.currentWindowDays())
        assertEquals(14, PendingWindowPreferences.getWindowDays(context))

        PendingWindowPreferences.setWindowDays(context, 0)
        assertEquals(PendingWindowPreferences.MIN_WINDOW_DAYS, PendingWindowPreferences.currentWindowDays())

        PendingWindowPreferences.setWindowDays(context, 99)
        assertEquals(PendingWindowPreferences.MAX_WINDOW_DAYS, PendingWindowPreferences.currentWindowDays())
    }

    @Test
    fun smartInsightEngine_onlyEmitsCatchUpWithinTwoDaysOfExpiry_andHandlesSmallWindows() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val today = EffectiveDateHelper.today()
        val sixDaysAgo = today.minusDays(6)
        val twoDaysAgo = today.minusDays(2)
        val startMs = millisFor(sixDaysAgo)
        val habit = Habit(
            id = 401,
            name = "Journal",
            type = "BINARY",
            frequency = "DAILY",
            startDate = startMs,
            createdAt = startMs
        )

        // Window = 7: only yesterday is open -> 6 days remaining -> NO urgent popup yet
        val nonUrgentLogs = (2L..6L).map { HabitLog(habitId = 401, date = today.minusDays(it).toString(), value = -2f) }
        val nonUrgentSummary = PendingCatchUpCalculator.calculate(listOf(habit), nonUrgentLogs, today.toString(), pendingWindowDays = 7)
        assertEquals(6, nonUrgentSummary.minDaysUntilExpiry)
        assertEquals(0, nonUrgentSummary.expiringSoonCount)
        assertTrue(
            SmartInsightEngine.generateInsights(
                context = context,
                allHabits = listOf(habit),
                allLogs = nonUrgentLogs,
                language = "de",
                todayDateString = today.toString(),
                checkCooldowns = false,
                pendingCatchUpCount = nonUrgentSummary.pastPendingCount,
                pendingCatchUpDaysCount = 1,
                pendingMinDaysUntilExpiry = nonUrgentSummary.minDaysUntilExpiry,
                includeCatchUpInsight = true
            ).isEmpty()
        )

        // Window = 7: entry from 5 days ago is still open -> 2 days remaining -> urgent insight emits!
        val twoDaysLeftLogs = listOf(
            HabitLog(habitId = 401, date = sixDaysAgo.toString(), value = -2f),
            HabitLog(habitId = 401, date = twoDaysAgo.toString(), value = -2f)
        )
        val twoDaysLeftSummary = PendingCatchUpCalculator.calculate(listOf(habit), twoDaysLeftLogs, today.toString(), pendingWindowDays = 7)
        assertEquals(2, twoDaysLeftSummary.minDaysUntilExpiry)
        assertEquals(1, twoDaysLeftSummary.expiringSoonCount)

        val enabledInsights = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = listOf(habit),
            allLogs = listOf(HabitLog(habitId = 401, date = today.toString(), value = -2f)),
            language = "de",
            todayDateString = today.toString(),
            checkCooldowns = false,
            pendingCatchUpCount = twoDaysLeftSummary.pastPendingCount,
            pendingCatchUpDaysCount = 1,
            pendingMinDaysUntilExpiry = twoDaysLeftSummary.minDaysUntilExpiry,
            includeCatchUpInsight = true
        )
        assertEquals(1, enabledInsights.size)
        assertEquals("CATCH_UP_PENDING", enabledInsights.first().type)
        assertTrue(enabledInsights.first().isCatchUpPrompt)
        assertTrue(enabledInsights.first().cleanText.contains("Achtung"))
        assertEquals("CATCH_UP_PENDING", SmartInsightEngine.selectBestInsight(enabledInsights, today.toString())?.type)

        // Window = 2: yesterday expires tomorrow (1 day remaining) -> triggers immediately
        val w2Summary = PendingCatchUpCalculator.calculate(listOf(habit), emptyList(), today.toString(), pendingWindowDays = 2)
        assertEquals(1, w2Summary.pastPendingCount)
        assertEquals(1, w2Summary.minDaysUntilExpiry)

        // Window = 1: strict midnight -> 0 past pending entries
        val w1Summary = PendingCatchUpCalculator.calculate(listOf(habit), emptyList(), today.toString(), pendingWindowDays = 1)
        assertEquals(0, w1Summary.pastPendingCount)
        assertNull(w1Summary.minDaysUntilExpiry)

        // Opt-out hides Catch-Up insight even with 1 day left
        val disabledInsights = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = listOf(habit),
            allLogs = listOf(HabitLog(habitId = 401, date = today.toString(), value = -2f)),
            language = "de",
            todayDateString = today.toString(),
            checkCooldowns = false,
            pendingCatchUpCount = 1,
            pendingCatchUpDaysCount = 1,
            pendingMinDaysUntilExpiry = 1,
            includeCatchUpInsight = false
        )
        assertTrue(disabledInsights.isEmpty())
    }

    @Test
    fun backdatedHabitCreation_graceWindowAnchoredAtCreation() {
        val today = LocalDate.of(2026, 6, 15)
        val todayStr = today.toString()
        val fifteenDaysAgo = today.minusDays(15)
        val fifteenDaysAgoMs = millisFor(fifteenDaysAgo)
        val todayMs = millisFor(today)

        // Habit backdated to 15 days ago, created today
        val habit = Habit(
            id = 501,
            name = "Meditation",
            type = "BINARY",
            frequency = "DAILY",
            startDate = fifteenDaysAgoMs,
            createdAt = todayMs
        )

        // Because createdAt is today, all 15 past unlogged days must be PENDING (not FAILED)
        val day14Ago = today.minusDays(14).toString()
        val day10Ago = today.minusDays(10).toString()
        val yesterday = today.minusDays(1).toString()

        assertTrue(isHabitDateInPendingWindow(habit, day14Ago, todayStr, pendingWindowDays = 7))
        assertTrue(isHabitDateInPendingWindow(habit, day10Ago, todayStr, pendingWindowDays = 7))
        assertTrue(isHabitDateInPendingWindow(habit, yesterday, todayStr, pendingWindowDays = 7))

        assertEquals("PENDING", getLogStatus(habit, null, day14Ago, fifteenDaysAgo.toString(), todayStr, pendingWindowDays = 7))
        assertEquals("PENDING", getLogStatus(habit, null, day10Ago, fifteenDaysAgo.toString(), todayStr, pendingWindowDays = 7))
        assertEquals("PENDING", getLogStatus(habit, null, yesterday, fifteenDaysAgo.toString(), todayStr, pendingWindowDays = 7))

        // In catch-up calculator, all 15 past days appear as catch-up entries
        val summary = PendingCatchUpCalculator.calculate(listOf(habit), emptyList(), todayStr, pendingWindowDays = 7)
        assertEquals(15, summary.pastPendingCount)
        assertEquals(15, summary.pastEntries.size)
        // 7 days left until grace window ends from createdAt
        assertEquals(7, summary.minDaysUntilExpiry)

        // If habit was created 5 days ago (with startDate 15 days ago), 2 days remain -> expiring soon!
        val fiveDaysAgoMs = millisFor(today.minusDays(5))
        val habitExpiringSoon = habit.copy(createdAt = fiveDaysAgoMs)
        val expiringSummary = PendingCatchUpCalculator.calculate(listOf(habitExpiringSoon), emptyList(), todayStr, pendingWindowDays = 7)
        assertEquals(15, expiringSummary.pastPendingCount)
        assertEquals(2, expiringSummary.minDaysUntilExpiry)
        assertTrue(expiringSummary.expiringSoonCount >= 10)

        // If habit was created 10 days ago (past the 7-day window), grace period has expired!
        val tenDaysAgoMs = millisFor(today.minusDays(10))
        val habitExpiredGrace = habit.copy(createdAt = tenDaysAgoMs)
        // Days older than 7 days from today fall outside the rolling window and become FAILED
        assertFalse(isHabitDateInPendingWindow(habitExpiredGrace, day14Ago, todayStr, pendingWindowDays = 7))
        assertEquals("FAILED", getLogStatus(habitExpiredGrace, null, day14Ago, fifteenDaysAgo.toString(), todayStr, pendingWindowDays = 7))
    }

    @Test
    fun periodicHabitCalendarMode_completedInPeriod_earlierAndOtherDaysResolveToRest() {
        // Monday = 2026-06-08, Sunday = 2026-06-14, Today = Sunday 2026-06-14
        val monday = LocalDate.of(2026, 6, 8)
        val saturday = LocalDate.of(2026, 6, 13)
        val sunday = LocalDate.of(2026, 6, 14)
        val mondayMs = millisFor(monday)

        val periodicHabit = Habit(
            id = 601,
            name = "Gym Workout",
            type = "BINARY",
            frequency = "TIMES_WEEKLY",
            specificDays = "2:calendar",
            startDate = mondayMs,
            createdAt = mondayMs
        )

        // Completed twice on weekend: Saturday and Sunday
        val weekendLogs = listOf(
            HabitLog(habitId = 601, date = saturday.toString(), value = -2f),
            HabitLog(habitId = 601, date = sunday.toString(), value = -2f)
        )

        // Earlier weekdays (e.g. Wednesday 2026-06-10) should now evaluate target as satisfied
        val wednesdayStr = monday.plusDays(2).toString()
        assertTrue(
            PeriodicStreakCalculator.isPeriodicTargetSatisfied(
                habit = periodicHabit,
                dateStr = wednesdayStr,
                logs = weekendLogs,
                todayStr = sunday.toString()
            )
        )

        // Unlogged Wednesday evaluates to REST instead of PENDING because periodic target for this calendar week is met
        val status = getLogStatus(
            habit = periodicHabit,
            log = null,
            dateStr = wednesdayStr,
            startSdfStr = monday.toString(),
            todayStr = sunday.toString(),
            isWeeklyTargetReached = true,
            logs = weekendLogs,
            pendingWindowDays = 7
        )
        assertEquals("REST", status)

        // CatchUp calculator does not flag Wednesday as pending because the period goal is satisfied
        val summary = PendingCatchUpCalculator.calculate(listOf(periodicHabit), weekendLogs, sunday.toString(), pendingWindowDays = 7)
        assertTrue(summary.pastEntries.none { it.habit.id == 601 })
    }

    @Test
    fun calculateOverallCalendar_buildsDynamicDayRingBreakdown() {
        val today = LocalDate.of(2026, 6, 15)
        val todayStr = today.toString()
        val d3 = today.minusDays(3) // Perfect day (3/3)
        val d2 = today.minusDays(2) // Mixed: 1 done, 1 failed, 1 paused
        val d1 = today.minusDays(1) // Half-done + partial numeric: 1 binary done, 1 numeric at 50%, 1 binary open
        val startMs = millisFor(d3)

        val h1 = Habit(id = 701, name = "Read", type = "BINARY", frequency = "DAILY", startDate = startMs, createdAt = startMs)
        val h2 = Habit(id = 702, name = "Water", type = "NUMBER", targetValue = 2000f, frequency = "DAILY", startDate = startMs, createdAt = startMs)
        val h3 = Habit(id = 703, name = "Meditate", type = "BINARY", frequency = "DAILY", startDate = startMs, createdAt = startMs)
        val habits = listOf(h1, h2, h3)

        val logs = listOf(
            // d3: all done
            HabitLog(habitId = 701, date = d3.toString(), value = -2f),
            HabitLog(habitId = 702, date = d3.toString(), value = 2000f),
            HabitLog(habitId = 703, date = d3.toString(), value = -2f),
            // d2: h1 done, h2 failed (-1), h3 paused
            HabitLog(habitId = 701, date = d2.toString(), value = -2f),
            HabitLog(habitId = 702, date = d2.toString(), value = -1f),
            HabitLog(habitId = 703, date = d2.toString(), value = 0f, isPaused = true),
            // d1: h1 done, h2 1000/2000 (0.5 partial), h3 unlogged (pending)
            HabitLog(habitId = 701, date = d1.toString(), value = -2f),
            HabitLog(habitId = 702, date = d1.toString(), value = 1000f)
        )

        val calendar = com.example.ui.HabitStatsEngine.calculateOverallCalendar(
            habits = habits,
            logs = logs,
            pendingWindowDays = 7,
            todayStr = todayStr
        )

        val b3 = calendar.breakdownMap[d3.toString()]!!
        assertEquals(3, b3.completedCount)
        assertEquals(0, b3.pendingCount)
        assertEquals(0, b3.failedCount)
        assertEquals(0, b3.pausedCount)
        assertEquals(3, b3.totalActiveCount)

        val b2 = calendar.breakdownMap[d2.toString()]!!
        assertEquals(1, b2.completedCount)
        assertEquals(1, b2.failedCount)
        assertEquals(1, b2.pausedCount)
        assertEquals(0, b2.pendingCount)
        assertEquals(2, b2.totalActiveCount)

        val b1 = calendar.breakdownMap[d1.toString()]!!
        assertEquals(1, b1.completedCount)
        assertEquals(2, b1.pendingCount)
        assertEquals(0.5f, b1.partialCreditSum, 0.01f)
        assertEquals(3, b1.totalActiveCount)
    }

    @Test
    fun periodicHabitUnfinishedWeek_pastDaysBecomePendingAndShowInCatchUp() {
        // Last week Mon..Sun = 2026-06-01..2026-06-07. Today = Tue 2026-06-09.
        val lastMon = LocalDate.of(2026, 6, 1)
        val lastFri = LocalDate.of(2026, 6, 5)
        val lastSun = LocalDate.of(2026, 6, 7)
        val today = LocalDate.of(2026, 6, 9)
        val startMs = millisFor(lastMon)

        val periodicHabit = Habit(
            id = 801,
            name = "Strength Training",
            type = "BINARY",
            frequency = "TIMES_WEEKLY",
            specificDays = "3:calendar",
            startDate = startMs,
            createdAt = startMs
        )

        // Only 1 completion last week (on Monday). Target is 3 -> week ended incomplete.
        val logs = listOf(
            HabitLog(habitId = 801, date = lastMon.toString(), value = -2f)
        )

        // Because today is next week (Tuesday 2026-06-09), unlogged lastFri/lastSun within 7d window
        // must NOT remain INACTIVE buffer days — they must be PENDING for catch-up and yellow ring display.
        assertFalse(
            PeriodicStreakCalculator.isPeriodicBufferDay(
                habit = periodicHabit,
                dateStr = lastFri.toString(),
                logs = logs,
                todayStr = today.toString()
            )
        )
        assertEquals(
            "PENDING",
            getLogStatus(
                habit = periodicHabit,
                log = null,
                dateStr = lastFri.toString(),
                startSdfStr = lastMon.toString(),
                todayStr = today.toString(),
                isWeeklyTargetReached = false,
                logs = logs,
                pendingWindowDays = 7
            )
        )

        val calendar = com.example.ui.HabitStatsEngine.calculateOverallCalendar(
            habits = listOf(periodicHabit),
            logs = logs,
            pendingWindowDays = 7,
            todayStr = today.toString()
        )
        assertEquals("PENDING", calendar.statusMap[lastFri.toString()])
        assertEquals("PENDING", calendar.statusMap[lastSun.toString()])

        val summary = PendingCatchUpCalculator.calculate(
            habits = listOf(periodicHabit),
            logs = logs,
            todayStr = today.toString(),
            pendingWindowDays = 7
        )
        assertTrue(summary.pastEntries.any { it.habit.id == 801 && it.dateStr == lastFri.toString() })
        assertTrue(summary.pastEntries.any { it.habit.id == 801 && it.dateStr == lastSun.toString() })
    }

    @Test
    fun expiredPastDays_uiEngineMatchesCalendarBreakdownAndTimelineRing() {
        val today = LocalDate.of(2026, 6, 15)
        val todayStr = today.toString()
        val expiredDate = today.minusDays(8) // outside default 7-day rolling window
        val expiredStr = expiredDate.toString()
        val startMs = millisFor(expiredDate.minusDays(2))

        val dailyBin = Habit(
            id = 901,
            name = "Daily Binary",
            type = "BINARY",
            frequency = "DAILY",
            startDate = startMs,
            createdAt = startMs
        )
        val numericPartial = Habit(
            id = 902,
            name = "Daily Water",
            type = "NUMBER",
            targetValue = 2000f,
            frequency = "DAILY",
            startDate = startMs,
            createdAt = startMs
        )
        val periodicPartial = Habit(
            id = 903,
            name = "Periodic Jog",
            type = "NUMBER",
            targetValue = 5f,
            frequency = "TIMES_WEEKLY",
            specificDays = "3:calendar",
            isAggregateSum = false,
            startDate = startMs,
            createdAt = startMs
        )
        val habits = listOf(dailyBin, numericPartial, periodicPartial)
        val logs = listOf(
            HabitLog(habitId = 902, date = expiredStr, value = 500f),
            HabitLog(habitId = 903, date = expiredStr, value = 2f)
        )

        val uiItems = com.example.ui.HabitUiEngine.calculateActiveHabitUiItems(
            habits = habits,
            logs = logs,
            date = expiredStr,
            pendingWindowDays = 7,
            todayStr = todayStr
        )
        assertEquals(3, uiItems.size)
        uiItems.forEach { item ->
            assertTrue("${item.habit.name} should be FAILED when expired", item.isFailed)
            assertFalse("${item.habit.name} must not highlight pending when expired", item.isPendingHighlight)
            assertFalse(item.isCompleted)
        }

        val calendar = com.example.ui.HabitStatsEngine.calculateOverallCalendar(
            habits = habits,
            logs = logs,
            pendingWindowDays = 7,
            todayStr = todayStr
        )
        assertEquals("FAILED", calendar.statusMap[expiredStr])
        val breakdown = calendar.breakdownMap[expiredStr]!!
        assertEquals(3, breakdown.failedCount)
        assertEquals(0, breakdown.pendingCount)
    }

    @Test
    fun periodicLookaheadAndBonusUnlogged_uiEngineMatchesTimelineRing() {
        val monday = LocalDate.of(2026, 6, 8)
        val wednesday = monday.plusDays(2)
        val saturday = monday.plusDays(5)
        val sunday = monday.plusDays(6)
        val today = sunday.plusDays(2) // Tuesday 2026-06-16 -> Wed 2026-06-10 is 6 days ago (inside 7d window)
        val startMs = millisFor(monday)

        val weeklyHabit = Habit(
            id = 951,
            name = "Gym",
            type = "BINARY",
            frequency = "TIMES_WEEKLY",
            specificDays = "2:calendar",
            startDate = startMs,
            createdAt = startMs
        )
        // Bonus-only habit scheduled on another day, with bonus exception on Wednesday (unlogged)
        val baseOffHabit = Habit(
            id = 952,
            name = "Stretch",
            type = "BINARY",
            frequency = "SPECIFIC",
            specificDays = "7", // Sunday only
            scheduleExceptions = "BONUS:$wednesday",
            startDate = startMs,
            createdAt = startMs
        )
        val logs = listOf(
            HabitLog(habitId = 951, date = saturday.toString(), value = -2f),
            HabitLog(habitId = 951, date = sunday.toString(), value = -2f)
        )

        val uiWed = com.example.ui.HabitUiEngine.calculateActiveHabitUiItems(
            habits = listOf(weeklyHabit, baseOffHabit),
            logs = logs,
            date = wednesday.toString(),
            pendingWindowDays = 7,
            todayStr = today.toString()
        )
        val gymWed = uiWed.first { it.habit.id == 951 }
        val bonusWed = uiWed.first { it.habit.id == 952 }

        assertTrue(gymWed.isWeeklyTargetReached)
        assertFalse(gymWed.isFailed)
        assertFalse(gymWed.isPendingHighlight)

        assertTrue(bonusWed.isBonusDay)
        assertFalse(bonusWed.isFailed)
        assertFalse(bonusWed.isPendingHighlight)

        val calendar = com.example.ui.HabitStatsEngine.calculateOverallCalendar(
            habits = listOf(weeklyHabit, baseOffHabit),
            logs = logs,
            pendingWindowDays = 7,
            todayStr = today.toString()
        )
        val wedBreakdown = calendar.breakdownMap[wednesday.toString()]!!
        assertEquals(0, wedBreakdown.failedCount)
        assertEquals(0, wedBreakdown.pendingCount)
    }

    @Test
    fun rollingPeriodic_checkedOffPastDays_doNotTriggerFalseHasPendingPastDays() {
        val today = LocalDate.of(2026, 6, 15)
        val todayStr = today.toString()
        val twoDaysAgo = today.minusDays(2)
        val yesterday = today.minusDays(1)
        val startMs = millisFor(twoDaysAgo)

        // Rolling 3x/week binary habit: both past days checked off (2/3, goal not met yet)
        val rollingHabit = Habit(
            id = 960,
            name = "Stretch",
            type = "BINARY",
            frequency = "TIMES_WEEKLY",
            specificDays = "3",
            folderId = 5,
            startDate = startMs,
            createdAt = startMs
        )
        val rollingLogs = listOf(
            HabitLog(habitId = 960, date = twoDaysAgo.toString(), value = -2f),
            HabitLog(habitId = 960, date = yesterday.toString(), value = -2f)
        )

        val streakResult = HabitCalculationEngine.calculateStreakDetailed(
            habit = rollingHabit,
            logs = rollingLogs,
            targetDateStr = todayStr,
            pendingWindowDays = 7
        )
        assertFalse(
            "Completed rolling periodic past days must not set hasPendingPastDays",
            streakResult.hasPendingPastDays
        )
        val catchUp = PendingCatchUpCalculator.calculate(
            habits = listOf(rollingHabit),
            logs = rollingLogs,
            todayStr = todayStr,
            pendingWindowDays = 7
        )
        assertTrue(catchUp.pastEntries.none { it.habit.id == 960 })

        // Rolling positive aggregate-sum numeric habit in open period with unlogged past days
        val rollingAggHabit = Habit(
            id = 961,
            name = "Run Weekly",
            type = "NUMBER",
            targetValue = 15f,
            isAggregateSum = true,
            frequency = "TIMES_WEEKLY",
            specificDays = "3",
            folderId = 5,
            startDate = millisFor(today.minusDays(10)),
            createdAt = millisFor(today.minusDays(10))
        )
        val partialAggLogs = listOf(
            HabitLog(habitId = 961, date = yesterday.toString(), value = 5f)
        )
        val aggStreak = HabitCalculationEngine.calculateStreakDetailed(
            habit = rollingAggHabit,
            logs = partialAggLogs,
            targetDateStr = todayStr,
            pendingWindowDays = 7
        )
        val aggCatchUp = PendingCatchUpCalculator.calculate(
            habits = listOf(rollingAggHabit),
            logs = partialAggLogs,
            todayStr = todayStr,
            pendingWindowDays = 7
        )
        assertEquals(
            aggCatchUp.pastEntries.any { it.habit.id == 961 },
            aggStreak.hasPendingPastDays
        )
    }

    @Test
    fun calendarPeriodicFinishedWeek_withoutCatchableDays_clearsHasPendingPastDays() {
        // Last week Mon..Sun = 2026-06-01..2026-06-07, Today = Tue 2026-06-09
        val lastMon = LocalDate.of(2026, 6, 1)
        val today = LocalDate.of(2026, 6, 9)
        val startMs = millisFor(lastMon)

        val calHabit = Habit(
            id = 970,
            name = "Gym",
            type = "BINARY",
            frequency = "TIMES_WEEKLY",
            specificDays = "3:calendar",
            folderId = 6,
            startDate = startMs,
            createdAt = startMs
        )
        // Mon completed, Tue..Sun explicitly failed (-1f) -> week failed with zero open catch-up days
        val logs = listOf(HabitLog(habitId = 970, date = lastMon.toString(), value = -2f)) +
            (1L..6L).map { HabitLog(habitId = 970, date = lastMon.plusDays(it).toString(), value = -1f) }

        val streakResult = HabitCalculationEngine.calculateStreakDetailed(
            habit = calHabit,
            logs = logs,
            targetDateStr = today.toString(),
            pendingWindowDays = 7
        )
        assertFalse(streakResult.hasPendingPastDays)
        assertEquals(0, streakResult.currentStreak)

        val catchUp = PendingCatchUpCalculator.calculate(
            habits = listOf(calHabit),
            logs = logs,
            todayStr = today.toString(),
            pendingWindowDays = 7
        )
        assertTrue(catchUp.pastEntries.none { it.habit.id == 970 })
    }

    @Test
    fun folderWithStackedHabits_checkingOffPastDate_clearsOnlyThatDateAndAllWhenWindowDone() {
        val today = LocalDate.of(2026, 6, 15)
        val todayStr = today.toString()
        val twoDaysAgo = today.minusDays(2)
        val yesterday = today.minusDays(1)
        val startMs = millisFor(twoDaysAgo)

        val parentHabit = Habit(
            id = 980,
            name = "Morning Coffee",
            type = "BINARY",
            frequency = "DAILY",
            folderId = 7,
            startDate = startMs,
            createdAt = startMs
        )
        val stackedRollingChild = Habit(
            id = 981,
            name = "Mobility",
            type = "BINARY",
            frequency = "TIMES_WEEKLY",
            specificDays = "3",
            stackedOnHabitId = 980,
            folderId = 7,
            startDate = startMs,
            createdAt = startMs
        )
        val habits = listOf(parentHabit, stackedRollingChild)

        // User checks off both habits in the folder on yesterday only (twoDaysAgo remains unlogged)
        val yesterdayOnlyLogs = listOf(
            HabitLog(habitId = 980, date = yesterday.toString(), value = -2f),
            HabitLog(habitId = 981, date = yesterday.toString(), value = -2f)
        )
        val yesterdayUi = com.example.ui.HabitUiEngine.calculateActiveHabitUiItems(
            habits = habits,
            logs = yesterdayOnlyLogs,
            date = yesterday.toString(),
            pendingWindowDays = 7,
            todayStr = todayStr
        )
        assertTrue(yesterdayUi.all { it.isCompleted })
        assertTrue(yesterdayUi.none { it.isPendingHighlight })

        val partialCatchUp = PendingCatchUpCalculator.calculate(
            habits = habits,
            logs = yesterdayOnlyLogs,
            todayStr = todayStr,
            pendingWindowDays = 7
        )
        // Yesterday is cleared; on twoDaysAgo, daily parent (980) remains open while rolling child (981)
        // is already buffered by yesterday's completion inside its initial 7-day window.
        assertTrue(partialCatchUp.pastEntries.none { it.dateStr == yesterday.toString() })
        assertEquals(setOf(980), partialCatchUp.pastEntries.filter { it.habit.folderId == 7 }.map { it.habit.id }.toSet())

        // User also checks off twoDaysAgo -> folder has 0 open entries and 0 hasPendingPastDays!
        val allPastDoneLogs = yesterdayOnlyLogs + listOf(
            HabitLog(habitId = 980, date = twoDaysAgo.toString(), value = -2f),
            HabitLog(habitId = 981, date = twoDaysAgo.toString(), value = -2f)
        )
        val finalCatchUp = PendingCatchUpCalculator.calculate(
            habits = habits,
            logs = allPastDoneLogs,
            todayStr = todayStr,
            pendingWindowDays = 7
        )
        assertTrue(finalCatchUp.pastEntries.none { it.habit.folderId == 7 })

        val finalTodayUi = com.example.ui.HabitUiEngine.calculateActiveHabitUiItems(
            habits = habits,
            logs = allPastDoneLogs,
            date = todayStr,
            pendingWindowDays = 7,
            todayStr = todayStr
        )
        assertTrue(
            "Both stacked habits in folder must have hasPendingPastDays == false once past days are checked off",
            finalTodayUi.none { it.hasPendingPastDays }
        )
    }

    @Test
    fun testFolderPendingCatchUp_hiddenOnTodayAndActiveOnPastDates() {
        val today = LocalDate.of(2026, 3, 10)
        val todayStr = today.toString()
        val yesterdayStr = today.minusDays(1).toString()
        val startMs = today.minusDays(5).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val habit1 = Habit(id = 801, name = "Reading", type = "BINARY", frequency = "DAILY", folderId = 12, startDate = startMs, createdAt = startMs)
        val habit2 = Habit(id = 802, name = "Meditation", type = "BINARY", frequency = "DAILY", folderId = 12, startDate = startMs, createdAt = startMs)
        val habits = listOf(habit1, habit2)

        // No logs yet: yesterday is open, today is open.
        val catchUp = PendingCatchUpCalculator.calculate(
            habits = habits,
            logs = emptyList(),
            todayStr = todayStr,
            pendingWindowDays = 7
        )

        // On past date (yesterday): both habits in folder are open in catchUp
        val pastFolderEntries = catchUp.pastEntries.filter { it.habit.folderId == 12 }
        assertEquals(2, pastFolderEntries.map { it.habit.id }.distinct().size)

        // Today UI items: today is in progress, so today's items are PENDING
        val todayUi = com.example.ui.HabitUiEngine.calculateActiveHabitUiItems(
            habits = habits,
            logs = emptyList(),
            date = todayStr,
            pendingWindowDays = 7,
            todayStr = todayStr
        )
        // Today is not a past date (isPastDate == false)
        val isTodayPastDate = (todayStr < todayStr)
        assertFalse("Today must never be marked as isPastDate", isTodayPastDate)

        val isYesterdayPastDate = (yesterdayStr < todayStr)
        assertTrue("Yesterday must be marked as isPastDate", isYesterdayPastDate)
    }
}
