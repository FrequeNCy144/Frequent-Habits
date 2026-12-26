package com.example

import com.example.data.EffectiveDateHelper
import com.example.data.Habit
import com.example.data.HabitCalculationEngine
import com.example.data.HabitFlexibleIntervalHelper
import com.example.data.HabitLog
import com.example.data.HabitScheduleExceptionHelper
import com.example.data.HabitSchedulePatternHelper
import com.example.data.IntervalSpec
import com.example.data.IntervalUnit
import com.example.data.MonthOrdinal
import com.example.data.MonthWeekdayRule
import com.example.data.PendingCatchUpCalculator
import com.example.data.isHabitActiveOnDate
import com.example.ui.HabitUiEngine
import com.example.ui.screens.habitdetail.StreakExplanationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class SchedulePatternPackageATest {

    private fun epochNoon(date: LocalDate): Long {
        return date.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    private fun containsCyrillic(text: String): Boolean =
        text.any { it in '\u0400'..'\u04FF' }

    @Test
    fun relativeMonthWeekdays_serializeParseAndMatchCorrectly() {
        val rule1stMon = MonthWeekdayRule(MonthOrdinal.FIRST, 1)
        val rule5thMon = MonthWeekdayRule(MonthOrdinal.FIFTH, 1)
        val ruleLastSat = MonthWeekdayRule(MonthOrdinal.LAST, 6)

        val serialized = HabitSchedulePatternHelper.serializeMonthSpecificSpec(
            calendarDays = emptySet(),
            weekdayRules = listOf(rule5thMon, rule1stMon, ruleLastSat)
        )
        assertEquals("month:w:1:1,w:5:1,w:L:6", serialized)

        val parsed = HabitSchedulePatternHelper.parseMonthSpecificSpec(serialized)
        assertTrue(parsed.isWeekdayModePreferred)
        assertEquals(listOf(rule1stMon, rule5thMon, ruleLastSat), parsed.weekdayRules)

        val start = LocalDate.of(2025, 1, 1)
        val habit = Habit(
            id = 1,
            name = "Deep Clean",
            frequency = "SPECIFIC",
            specificDays = serialized,
            startDate = epochNoon(start),
            createdAt = epochNoon(start)
        )

        // March 2025 has 5 Mondays: 3, 10, 17, 24, 31
        assertTrue(isHabitActiveOnDate(habit, "2025-03-03", emptyList(), "2025-03-31")) // 1st Mon
        assertTrue(isHabitActiveOnDate(habit, "2025-03-31", emptyList(), "2025-03-31")) // 5th Mon
        assertFalse(isHabitActiveOnDate(habit, "2025-03-10", emptyList(), "2025-03-31"))

        // February 2025 has NO 5th Monday; Last Sat in leap Feb 2024 is Feb 24
        assertFalse(isHabitActiveOnDate(habit, "2025-02-24", emptyList(), "2025-03-31"))
        val leapHabit = habit.copy(startDate = epochNoon(LocalDate.of(2024, 1, 1)), createdAt = epochNoon(LocalDate.of(2024, 1, 1)))
        assertTrue(isHabitActiveOnDate(leapHabit, "2024-02-24", emptyList(), "2024-02-29")) // Last Sat of Feb 2024
        assertFalse(isHabitActiveOnDate(leapHabit, "2024-02-17", emptyList(), "2024-02-29"))
    }

    @Test
    fun extendedIntervalUnits_monthEndClamping_withoutDrift() {
        val anchorJan31 = LocalDate.of(2025, 1, 31)
        assertEquals(LocalDate.of(2025, 2, 28), HabitSchedulePatternHelper.addInterval(anchorJan31, 1, 1, IntervalUnit.MONTH))
        assertEquals(LocalDate.of(2025, 3, 31), HabitSchedulePatternHelper.addInterval(anchorJan31, 2, 1, IntervalUnit.MONTH))
        assertEquals(LocalDate.of(2025, 4, 30), HabitSchedulePatternHelper.addInterval(anchorJan31, 3, 1, IntervalUnit.MONTH))

        val leapAnchor = LocalDate.of(2024, 2, 29)
        assertEquals(LocalDate.of(2025, 2, 28), HabitSchedulePatternHelper.addInterval(leapAnchor, 1, 1, IntervalUnit.YEAR))
        assertEquals(LocalDate.of(2028, 2, 29), HabitSchedulePatternHelper.addInterval(leapAnchor, 4, 1, IntervalUnit.YEAR))

        val serialized = HabitSchedulePatternHelper.serializeIntervalSpec(
            IntervalSpec.Every(amount = 2, unit = IntervalUnit.WEEK, isFlexible = false)
        )
        assertEquals("2:W:alternate", serialized)
        val parsed = HabitSchedulePatternHelper.parseIntervalSpec(serialized)
        assertEquals(IntervalSpec.Every(2, IntervalUnit.WEEK, isFlexible = false), parsed)

        assertTrue(HabitSchedulePatternHelper.matchesFixedInterval(anchorJan31, LocalDate.of(2025, 2, 28), 1, IntervalUnit.MONTH))
        assertTrue(HabitSchedulePatternHelper.matchesFixedInterval(anchorJan31, LocalDate.of(2025, 3, 31), 1, IntervalUnit.MONTH))
        assertFalse(HabitSchedulePatternHelper.matchesFixedInterval(anchorJan31, LocalDate.of(2025, 3, 28), 1, IntervalUnit.MONTH))
    }

    @Test
    fun activeRestCycle_skipsRestDaysNeutrally_andAllowsSwapTarget() {
        val today = EffectiveDateHelper.today()
        val start = today.minusDays(9) // cycle length = 5 (3 active, 2 rest): days 0,1,2 active; 3,4 rest; 5,6,7 active; 8,9 rest
        val rawSpec = HabitSchedulePatternHelper.serializeIntervalSpec(IntervalSpec.ActiveRest(activeDays = 3, restDays = 2))
        assertEquals("cycle:3:2", rawSpec)

        val habit = Habit(
            id = 2,
            name = "Split Training",
            frequency = "INTERVAL",
            specificDays = rawSpec,
            startDate = epochNoon(start),
            createdAt = epochNoon(start)
        )

        assertFalse(HabitSchedulePatternHelper.isFlexibleIntervalHabit(habit))
        assertTrue(isHabitActiveOnDate(habit, start.toString(), emptyList(), today.toString()))
        assertTrue(isHabitActiveOnDate(habit, start.plusDays(2).toString(), emptyList(), today.toString()))
        assertFalse(isHabitActiveOnDate(habit, start.plusDays(3).toString(), emptyList(), today.toString()))
        assertFalse(isHabitActiveOnDate(habit, start.plusDays(4).toString(), emptyList(), today.toString()))
        assertTrue(isHabitActiveOnDate(habit, start.plusDays(5).toString(), emptyList(), today.toString()))

        val completedDays = listOf(0L, 1L, 2L, 5L, 6L, 7L).map { offset ->
            HabitLog(habitId = 2, date = start.plusDays(offset).toString(), value = 1f)
        }
        val (currentStreak, longestStreak) = HabitCalculationEngine.calculateStreak(
            habit = habit,
            logs = completedDays,
            targetDateStr = today.toString(),
            pendingWindowDays = 7
        )
        assertEquals(6, currentStreak)
        assertEquals(6, longestStreak)

        val restDayStr = start.plusDays(3).toString()
        val candidates = HabitScheduleExceptionHelper.findCandidateSwapDates(
            habit = habit,
            targetDateStr = restDayStr,
            logs = emptyList()
        )
        assertTrue(candidates.contains(start.plusDays(2).toString()))
    }

    @Test
    fun flexibleIntervalAutoDeferral_movesDueDateToToday_preservesStreak_andSupportsBackdating() {
        val today = EffectiveDateHelper.today()
        val startSun = today.minusDays(3) // Sun
        val mon = startSun.plusDays(1)
        val tue = startSun.plusDays(2)

        val habit = Habit(
            id = 3,
            name = "Water Plants",
            frequency = "INTERVAL",
            specificDays = "7:flexible",
            startDate = epochNoon(startSun),
            createdAt = epochNoon(startSun)
        )

        // With stale uncompleted placeholder logs on Mon/Tue, intermediate days must still stay hidden
        val staleLogs = listOf(
            HabitLog(habitId = 3, date = mon.toString(), value = 0f),
            HabitLog(habitId = 3, date = tue.toString(), value = -3f)
        )

        val sunUi = HabitUiEngine.calculateActiveHabitUiItems(
            habits = listOf(habit),
            logs = staleLogs,
            date = startSun.toString(),
            pendingWindowDays = 1,
            todayStr = today.toString()
        ).firstOrNull()
        assertNotNull(sunUi)
        val sunItem = sunUi!!
        assertFalse(sunItem.isCompleted)
        assertFalse(sunItem.isFailed)
        assertTrue(sunItem.isSwappedOutDay)
        assertTrue(sunItem.isAutoDeferred)
        assertEquals(today.toString(), sunItem.swappedToDate)

        // Mon & Tue invisible
        assertFalse(isHabitActiveOnDate(habit, mon.toString(), staleLogs, today.toString()))
        assertTrue(
            HabitUiEngine.calculateActiveHabitUiItems(
                habits = listOf(habit),
                logs = staleLogs,
                date = mon.toString(),
                todayStr = today.toString()
            ).isEmpty()
        )
        assertTrue(
            HabitUiEngine.calculateActiveHabitUiItems(
                habits = listOf(habit),
                logs = staleLogs,
                date = tue.toString(),
                todayStr = today.toString()
            ).isEmpty()
        )

        // Today is PENDING, marked as auto-deferred from startSun
        val todayUi = HabitUiEngine.calculateActiveHabitUiItems(
            habits = listOf(habit),
            logs = staleLogs,
            date = today.toString(),
            todayStr = today.toString()
        ).firstOrNull()
        assertNotNull(todayUi)
        val todayItem = todayUi!!
        assertFalse(todayItem.isCompleted)
        assertFalse(todayItem.isFailed)
        assertFalse(todayItem.isPaused)
        assertTrue(todayItem.isSwappedDay)
        assertTrue(todayItem.isAutoDeferred)
        assertEquals(startSun.toString(), todayItem.swapReplacedDate)

        // PendingCatchUpCalculator does NOT nag for past auto-deferred origin when window=1
        val catchUp = PendingCatchUpCalculator.calculate(
            habits = listOf(habit),
            logs = staleLogs,
            todayStr = today.toString(),
            pendingWindowDays = 1
        )
        assertEquals(0, catchUp.pastPendingCount)
        assertEquals(1, catchUp.todayPendingCount)

        // 1) Completed on Wed (today): streak = 1, next due = today + 7
        val doneTodayLogs = listOf(HabitLog(habitId = 3, date = today.toString(), value = 1f))
        val streakToday = HabitCalculationEngine.calculateStreakDetailed(
            habit = habit,
            logs = doneTodayLogs,
            targetDateStr = today.toString(),
            pendingWindowDays = 1
        )
        assertEquals(1, streakToday.currentStreak)
        assertFalse(streakToday.hasPendingPastDays)
        val nextDue = today.plusDays(7)
        assertTrue(
            HabitFlexibleIntervalHelper.evaluateDate(
                habit = habit,
                targetDate = nextDue,
                logs = doneTodayLogs,
                startLocalDate = startSun,
                todayDate = nextDue
            ).isActive
        )

        // 2) Backdated completion on Sun: Sun becomes COMPLETED, Mon/Tue/Wed disappear
        val backdatedLogs = listOf(HabitLog(habitId = 3, date = startSun.toString(), value = 1f))
        val backdatedSunUi = HabitUiEngine.calculateActiveHabitUiItems(
            habits = listOf(habit),
            logs = backdatedLogs,
            date = startSun.toString(),
            todayStr = today.toString()
        ).firstOrNull()
        assertNotNull(backdatedSunUi)
        assertTrue(backdatedSunUi!!.isCompleted)
        assertFalse(backdatedSunUi.isSwappedOutDay)
        assertTrue(
            HabitUiEngine.calculateActiveHabitUiItems(
                habits = listOf(habit),
                logs = backdatedLogs,
                date = today.toString(),
                todayStr = today.toString()
            ).isEmpty()
        )
        val backdatedStreak = HabitCalculationEngine.calculateStreak(
            habit = habit,
            logs = backdatedLogs,
            targetDateStr = today.toString(),
            pendingWindowDays = 1
        )
        assertEquals(1, backdatedStreak.first)

        // 3) Explicit pause on Sun stays PAUSED and does NOT auto-defer as SWAPPED_OUT
        val pausedLogs = listOf(HabitLog(habitId = 3, date = startSun.toString(), value = 0f, isPaused = true))
        val pausedSunUi = HabitUiEngine.calculateActiveHabitUiItems(
            habits = listOf(habit),
            logs = pausedLogs,
            date = startSun.toString(),
            todayStr = today.toString()
        ).firstOrNull()
        assertNotNull(pausedSunUi)
        assertTrue(pausedSunUi!!.isPaused)
        assertFalse(pausedSunUi.isSwappedOutDay)
    }

    @Test
    fun russianLocalization_coversPackageAPatterns() {
        val monthRuleText = HabitSchedulePatternHelper.formatMonthWeekdayRule(
            MonthWeekdayRule(MonthOrdinal.LAST, 5),
            "ru"
        )
        assertTrue(containsCyrillic(monthRuleText))
        assertTrue(monthRuleText.contains("Последний"))

        val everyWeeks = HabitSchedulePatternHelper.formatIntervalSummary(
            IntervalSpec.Every(2, IntervalUnit.WEEK, true),
            "ru"
        )
        assertTrue(containsCyrillic(everyWeeks))
        assertTrue(everyWeeks.contains("нед"))

        val activeRest = HabitSchedulePatternHelper.formatIntervalSummary(
            IntervalSpec.ActiveRest(5, 2),
            "ru"
        )
        assertTrue(containsCyrillic(activeRest))
        assertTrue(activeRest.contains("отдых"))

        assertEquals("С", tr("ru", "Von", "დან", "自", "From", "Depuis"))

        val cycleHabit = Habit(id = 10, name = "Cycle", frequency = "INTERVAL", specificDays = "cycle:4:2")
        val cycleExpl = StreakExplanationHelper.buildCurrentStreakExplanation(cycleHabit, "ru")
        assertTrue(containsCyrillic(cycleExpl))
        assertTrue(cycleExpl.contains("цикл"))

        val flexMonthHabit = Habit(id = 11, name = "Dentist", frequency = "INTERVAL", specificDays = "6:M:flexible")
        val flexExpl = StreakExplanationHelper.buildCurrentStreakExplanation(flexMonthHabit, "ru")
        assertTrue(containsCyrillic(flexExpl))
        assertTrue(flexExpl.contains("гибкий интервал"))
    }

    @Test
    fun flexibleMonthlyInterval_5thWeekdayRule_resolvesAcrossLongMonthGaps() {
        // April & May 2025 have no 5th Monday; the first 5th Monday after 2025-04-01 is 2025-06-30 (~90 days out)
        val start = LocalDate.of(2025, 4, 1)
        val habit = Habit(
            id = 12,
            name = "Fifth Monday Flex",
            frequency = "INTERVAL",
            specificDays = "2:M:flexible;ms=w:5:1",
            startDate = epochNoon(start),
            createdAt = epochNoon(start)
        )
        assertFalse(
            HabitFlexibleIntervalHelper.evaluateDate(
                habit = habit,
                targetDate = start,
                logs = emptyList(),
                startLocalDate = start,
                todayDate = LocalDate.of(2025, 6, 30)
            ).isActive
        )
        assertTrue(
            HabitFlexibleIntervalHelper.evaluateDate(
                habit = habit,
                targetDate = LocalDate.of(2025, 6, 30),
                logs = emptyList(),
                startLocalDate = start,
                todayDate = LocalDate.of(2025, 6, 30)
            ).isActive
        )
    }

    @Test
    fun flexibleInterval_pauseFailQuitRelapseAndNumericPartial_advanceProperly() {
        val start = LocalDate.of(2025, 3, 1)
        val mar03 = LocalDate.of(2025, 3, 3)
        val mar04 = LocalDate.of(2025, 3, 4)

        val flexHabit = Habit(
            id = 20,
            name = "Flex Edge",
            frequency = "INTERVAL",
            specificDays = "7:D:flexible",
            startDate = epochNoon(start),
            createdAt = epochNoon(start)
        )
        // Paused on carried-over Mar 03 -> stays PAUSED on Mar 03, does not reappear on Mar 04, next due Mar 10
        val pausedMar03 = listOf(HabitLog(habitId = 20, date = mar03.toString(), value = 0f, isPaused = true))
        val mar03Ui = HabitUiEngine.calculateActiveHabitUiItems(listOf(flexHabit), pausedMar03, mar03.toString(), todayStr = mar04.toString()).single()
        assertTrue(mar03Ui.isPaused)
        assertTrue(mar03Ui.isSwappedDay)
        assertEquals(start.toString(), mar03Ui.swapReplacedDate)
        assertFalse(HabitFlexibleIntervalHelper.evaluateDate(flexHabit, mar04, pausedMar03, start, mar04).isActive)
        assertTrue(HabitFlexibleIntervalHelper.evaluateDate(flexHabit, mar03.plusDays(7), pausedMar03, start, mar03.plusDays(7)).isActive)

        // Explicit fail (-1f) on start -> stays FAILED on start, inactive on Mar 04, next due Mar 08
        val failedStart = listOf(HabitLog(habitId = 20, date = start.toString(), value = -1f))
        assertFalse(HabitFlexibleIntervalHelper.evaluateDate(flexHabit, mar04, failedStart, start, mar04).isActive)
        assertTrue(HabitFlexibleIntervalHelper.evaluateDate(flexHabit, start.plusDays(7), failedStart, start, start.plusDays(7)).isActive)

        // Quit habit relapse (isNegative = true, value = 1f) on start -> does not stick onto Mar 04, next due Mar 08
        val quitFlex = flexHabit.copy(id = 21, isNegative = true)
        val quitRelapse = listOf(HabitLog(habitId = 21, date = start.toString(), value = 1f))
        assertFalse(HabitFlexibleIntervalHelper.evaluateDate(quitFlex, mar04, quitRelapse, start, mar04).isActive)
        assertTrue(HabitFlexibleIntervalHelper.evaluateDate(quitFlex, start.plusDays(7), quitRelapse, start, start.plusDays(7)).isActive)

        // Positive numeric partial accumulation across days: 4f on Mar 01 + 6f on Mar 03 (target 10f)
        val numericFlex = flexHabit.copy(id = 22, type = "NUMBER", targetValue = 10f)
        val partialLogs = listOf(
            HabitLog(habitId = 22, date = start.toString(), value = 4f),
            HabitLog(habitId = 22, date = mar03.toString(), value = 6f)
        )
        val mar03NumUi = HabitUiEngine.calculateActiveHabitUiItems(listOf(numericFlex), partialLogs, mar03.toString(), todayStr = mar04.toString()).single()
        assertTrue(mar03NumUi.isCompleted)
        assertEquals(4f, mar03NumUi.carriedProgressOffset, 0.001f)
        assertFalse(HabitFlexibleIntervalHelper.evaluateDate(numericFlex, mar04, partialLogs, start, mar04).isActive)
        assertTrue(HabitFlexibleIntervalHelper.evaluateDate(numericFlex, mar03.plusDays(7), partialLogs, start, mar03.plusDays(7)).isActive)
    }
}
