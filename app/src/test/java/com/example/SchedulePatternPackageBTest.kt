package com.example

import com.example.data.Habit
import com.example.data.HabitCalculationEngine
import com.example.data.HabitCompletionCalculators
import com.example.data.HabitLog
import com.example.data.HabitSchedulePackageBHelper
import com.example.data.HabitSchedulePatternHelper
import com.example.data.MonthOrdinal
import com.example.data.PeriodicSpec
import com.example.data.PeriodicStreakCalculator
import com.example.data.WeekSpecificSpec
import com.example.data.YearRelativeRule
import com.example.data.isHabitActiveOnDate
import com.example.ui.HabitUiEngine
import com.example.ui.components.calculateHabitVolumeStats
import com.example.ui.screens.createhabit.CreateHabitSaveHandler
import com.example.ui.screens.createhabit.CreateHabitScheduleStateHelper
import com.example.ui.screens.habitdetail.StreakExplanationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class SchedulePatternPackageBTest {

    private fun epochNoon(date: LocalDate): Long {
        return date.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    private fun containsCyrillic(text: String): Boolean =
        text.any { it in '\u0400'..'\u04FF' }

    @Test
    fun multiWeekSpecific_serializeParseMatchAndStreak() {
        val singleWeek = HabitSchedulePackageBHelper.serializeWeekSpecificSpec(
            WeekSpecificSpec(intervalWeeks = 1, days = setOf(1, 3, 5))
        )
        assertEquals("1,3,5", singleWeek)
        assertEquals(WeekSpecificSpec(1, setOf(1, 3, 5)), HabitSchedulePackageBHelper.parseWeekSpecificSpec(singleWeek))

        val biWeekly = HabitSchedulePackageBHelper.serializeWeekSpecificSpec(
            WeekSpecificSpec(intervalWeeks = 2, days = setOf(2, 4)) // Tue & Thu every 2 weeks
        )
        assertEquals("week:2:2,4", biWeekly)
        assertEquals(WeekSpecificSpec(2, setOf(2, 4)), HabitSchedulePackageBHelper.parseWeekSpecificSpec(biWeekly))

        // Start on Wed 2025-01-08 (week 0: Jan 6..Jan 12).
        // Tue Jan 7 is before startDate -> inactive. Thu Jan 9 -> active.
        // Week 1 (Jan 13..19) -> Tue Jan 14 & Thu Jan 16 inactive.
        // Week 2 (Jan 20..26) -> Tue Jan 21 & Thu Jan 23 active.
        val start = LocalDate.of(2025, 1, 8)
        val habit = Habit(
            id = 101,
            name = "Bi-weekly Trash",
            frequency = "SPECIFIC",
            specificDays = biWeekly,
            startDate = epochNoon(start),
            createdAt = epochNoon(start)
        )

        assertFalse(isHabitActiveOnDate(habit, "2025-01-07", emptyList(), "2025-01-23"))
        assertTrue(isHabitActiveOnDate(habit, "2025-01-09", emptyList(), "2025-01-23"))
        assertFalse(isHabitActiveOnDate(habit, "2025-01-14", emptyList(), "2025-01-23"))
        assertFalse(isHabitActiveOnDate(habit, "2025-01-16", emptyList(), "2025-01-23"))
        assertTrue(isHabitActiveOnDate(habit, "2025-01-21", emptyList(), "2025-01-23"))
        assertTrue(isHabitActiveOnDate(habit, "2025-01-23", emptyList(), "2025-01-23"))

        val logs = listOf(
            HabitLog(habitId = 101, date = "2025-01-09", value = 1f),
            HabitLog(habitId = 101, date = "2025-01-21", value = 1f),
            HabitLog(habitId = 101, date = "2025-01-23", value = 1f)
        )
        val (curStreak, bestStreak) = HabitCalculationEngine.calculateStreak(
            habit = habit,
            logs = logs,
            targetDateStr = "2025-01-23",
            pendingWindowDays = 7
        )
        assertEquals(3, curStreak)
        assertEquals(3, bestStreak)
    }

    @Test
    fun multiPeriodTarget_rollingAndCalendarWindowsAndCompletionRate() {
        // Legacy roundtrips
        assertEquals("3:rolling", HabitSchedulePackageBHelper.serializePeriodicSpec(3, 1, false))
        assertEquals("4:calendar", HabitSchedulePackageBHelper.serializePeriodicSpec(4, 1, true))
        assertEquals(PeriodicSpec(3, 1, false), HabitSchedulePackageBHelper.parsePeriodicSpec("3:rolling"))

        // Multi-period roundtrips
        val rollingBiWeeklyStr = HabitSchedulePackageBHelper.serializePeriodicSpec(5, 2, false)
        assertEquals("5:2:rolling", rollingBiWeeklyStr)
        assertEquals(PeriodicSpec(5, 2, false), HabitSchedulePackageBHelper.parsePeriodicSpec(rollingBiWeeklyStr))

        val quarterCalStr = HabitSchedulePackageBHelper.serializePeriodicSpec(2, 3, true)
        assertEquals("2:3:calendar", quarterCalStr)
        assertEquals(PeriodicSpec(2, 3, true), HabitSchedulePackageBHelper.parsePeriodicSpec(quarterCalStr))

        // Rolling 14-day window (5x every 2 weeks)
        val start = LocalDate.of(2025, 2, 1)
        val rollingHabit = Habit(
            id = 201,
            name = "Gym 5x/2w",
            frequency = "TIMES_WEEKLY",
            specificDays = rollingBiWeeklyStr,
            startDate = epochNoon(start),
            createdAt = epochNoon(start)
        )
        val todayRolling = LocalDate.of(2025, 2, 14) // 14 days elapsed (1..14)
        val rollingLogs = listOf(
            HabitLog(habitId = 201, date = "2025-02-01", value = 1f),
            HabitLog(habitId = 201, date = "2025-02-04", value = 1f),
            HabitLog(habitId = 201, date = "2025-02-07", value = 1f),
            HabitLog(habitId = 201, date = "2025-02-10", value = 1f),
            HabitLog(habitId = 201, date = "2025-02-14", value = 1f)
        )
        assertTrue(PeriodicStreakCalculator.isPeriodicTargetSatisfied(rollingHabit, todayRolling.toString(), rollingLogs, todayRolling.toString()))
        val uiItem = HabitUiEngine.calculateActiveHabitUiItems(
            habits = listOf(rollingHabit),
            logs = rollingLogs,
            date = todayRolling.toString(),
            todayStr = todayRolling.toString()
        ).firstOrNull()
        assertNotNull(uiItem)
        assertEquals(5, uiItem!!.weeklyLoggedCount)
        assertEquals(5, uiItem.weeklyTargetCount)
        assertEquals(100, HabitCompletionCalculators.calculateCompletionRate(rollingHabit, rollingLogs, todayRolling.toString()))

        // Calendar Quarter (2x every 3 months)
        val qStart = LocalDate.of(2025, 1, 1)
        val quarterHabit = Habit(
            id = 202,
            name = "Dentist / Checkup",
            frequency = "TIMES_MONTHLY",
            specificDays = quarterCalStr,
            startDate = epochNoon(qStart),
            createdAt = epochNoon(qStart)
        )
        val q1Logs = listOf(
            HabitLog(habitId = 202, date = "2025-01-15", value = 1f),
            HabitLog(habitId = 202, date = "2025-03-10", value = 1f)
        )
        val q1End = LocalDate.of(2025, 3, 31)
        assertTrue(PeriodicStreakCalculator.isPeriodicTargetSatisfied(quarterHabit, "2025-02-15", q1Logs, q1End.toString()))
        val q2Mid = LocalDate.of(2025, 4, 15)
        assertFalse(PeriodicStreakCalculator.isPeriodicTargetSatisfied(quarterHabit, q2Mid.toString(), q1Logs, q2Mid.toString()))
        // Buffer day in Q2 while target still reachable
        assertTrue(PeriodicStreakCalculator.isPeriodicBufferDay(quarterHabit, q2Mid.toString(), q1Logs, q2Mid.toString()))

        val winQ2 = HabitSchedulePackageBHelper.calculatePeriodicWindow(
            frequency = "TIMES_MONTHLY",
            periodMultiplier = 3,
            curDate = LocalDate.of(2025, 5, 10),
            habitStartDate = qStart,
            isCalendar = true,
            todayDate = LocalDate.of(2025, 5, 10)
        )
        assertEquals(LocalDate.of(2025, 4, 1), winQ2.windowStart)
        assertEquals(LocalDate.of(2025, 6, 30), winQ2.periodEnd)
    }

    @Test
    fun relativeYearDates_serializeParseAndMatchAcrossYears() {
        val mothersDay = YearRelativeRule(month = 5, ordinal = MonthOrdinal.SECOND, isoWeekday = 7) // 2nd Sun in May
        val dstEnd = YearRelativeRule(month = 10, ordinal = MonthOrdinal.LAST, isoWeekday = 7) // Last Sun in Oct

        val rawRel = HabitSchedulePackageBHelper.serializeYearSpecificSpec(
            fixedDates = emptySet(),
            relativeRules = listOf(dstEnd, mothersDay)
        )
        assertEquals("year:r:5:2:7,r:10:L:7", rawRel)

        val parsed = HabitSchedulePackageBHelper.parseYearSpecificSpec(rawRel)
        assertTrue(parsed.isRelativeOnly)
        assertEquals(listOf(mothersDay, dstEnd), parsed.relativeRules)

        val habit = Habit(
            id = 301,
            name = "Annual Relative",
            frequency = "SPECIFIC",
            specificDays = rawRel,
            startDate = epochNoon(LocalDate.of(2024, 1, 1)),
            createdAt = epochNoon(LocalDate.of(2024, 1, 1))
        )

        // May 2025: May 1 is Thu -> 1st Sun = May 4, 2nd Sun = May 11
        assertTrue(isHabitActiveOnDate(habit, "2025-05-11", emptyList(), "2025-12-31"))
        assertFalse(isHabitActiveOnDate(habit, "2025-05-04", emptyList(), "2025-12-31"))
        // May 2026: May 1 is Fri -> 1st Sun = May 3, 2nd Sun = May 10
        assertTrue(isHabitActiveOnDate(habit, "2026-05-10", emptyList(), "2026-12-31"))
        // Oct 2025: Oct 26 is Last Sunday
        assertTrue(isHabitActiveOnDate(habit, "2025-10-26", emptyList(), "2025-12-31"))
        assertFalse(isHabitActiveOnDate(habit, "2025-10-19", emptyList(), "2025-12-31"))

        // Mixed fixed + relative spec
        val mixedRaw = HabitSchedulePackageBHelper.serializeYearSpecificSpec(
            fixedDates = setOf("02-29"),
            relativeRules = listOf(mothersDay)
        )
        val mixedParsed = HabitSchedulePackageBHelper.parseYearSpecificSpec(mixedRaw)
        assertTrue(mixedParsed.matches(LocalDate.of(2025, 2, 28))) // non-leap 02-29 fallback
        assertTrue(mixedParsed.matches(LocalDate.of(2025, 5, 11)))
    }

    @Test
    fun scheduleStateHelper_extractsPackageBFieldsCleanly() {
        val biWeekHabit = Habit(id = 1, name = "A", frequency = "SPECIFIC", specificDays = "week:3:1,5")
        val biWeekState = CreateHabitScheduleStateHelper.extractInitialState(biWeekHabit)
        assertEquals("SPECIFIC", biWeekState.frequency)
        assertEquals("WEEK", biWeekState.specificType)
        assertEquals(3, biWeekState.weekInterval)
        assertEquals(setOf(1, 5), biWeekState.specificDaysSet)

        val quarterHabit = Habit(id = 2, name = "B", frequency = "TIMES_MONTHLY", specificDays = "2:3:calendar")
        val quarterState = CreateHabitScheduleStateHelper.extractInitialState(quarterHabit)
        assertEquals("TIMES_MONTHLY", quarterState.frequency)
        assertEquals("MONTH", quarterState.periodType)
        assertEquals(2, quarterState.targetDaysPerMonth)
        assertEquals(3, quarterState.periodMultiplier)
        assertEquals("CALENDAR", quarterState.periodicMode)

        val relYearHabit = Habit(id = 3, name = "C", frequency = "SPECIFIC", specificDays = "year:r:5:2:7")
        val relYearState = CreateHabitScheduleStateHelper.extractInitialState(relYearHabit)
        assertEquals("SPECIFIC", relYearState.frequency)
        assertEquals("YEAR", relYearState.specificType)
        assertEquals("RELATIVE", relYearState.yearSubMode)
        assertEquals(listOf("r:5:2:7"), relYearState.selectedYearRelativeRuleTokens)
    }

    @Test
    fun russianLocalization_coversPackageBStringsAndExplanations() {
        val weekSummaryRu = HabitSchedulePatternHelper.formatFrequencyLabel(
            Habit(id = 1, name = "W", frequency = "SPECIFIC", specificDays = "week:2:1,3"),
            "ru"
        )
        assertTrue(containsCyrillic(weekSummaryRu))
        assertTrue(weekSummaryRu.contains("Каждые 2"))

        val quarterLabelRu = HabitSchedulePatternHelper.formatFrequencyLabel(
            Habit(id = 2, name = "Q", frequency = "TIMES_MONTHLY", specificDays = "2:3:calendar"),
            "ru"
        )
        assertTrue(containsCyrillic(quarterLabelRu))
        assertTrue(quarterLabelRu.contains("квартал"))

        val relYearLabelRu = HabitSchedulePatternHelper.formatFrequencyLabel(
            Habit(id = 3, name = "Y", frequency = "SPECIFIC", specificDays = "year:r:5:2:7"),
            "ru"
        )
        assertTrue(containsCyrillic(relYearLabelRu))
        assertTrue(relYearLabelRu.contains("мая"))

        // UI strings via tr("ru", ...)
        assertEquals("Фиксированные даты", tr("ru", "Feste Daten", "", "", "Fixed Dates", ""))
        assertEquals("Относительные даты", tr("ru", "Relative Jahrestage", "", "", "Relative Dates", ""))
        assertEquals("Квартал (3 мес.)", tr("ru", "Quartal (3 Mon.)", "", "", "Quarter (3 mo.)", ""))
        assertEquals("Каждые 2 недели", tr("ru", "Alle 2 Wochen", "", "", "Every 2 weeks", ""))
        assertEquals("Скользящее окно 14 дн.", tr("ru", "Rollierendes 14T-Fenster", "", "", "Rolling 14d window", ""))
        assertEquals("Блок: 3 месяца", tr("ru", "3-Monats-Block", "", "", "3-month block", ""))

        // StreakExplanationHelper for quarter calendar & 14d rolling
        val quarterHabit = Habit(id = 4, name = "Q", frequency = "TIMES_MONTHLY", specificDays = "2:3:calendar")
        val quarterExpl = StreakExplanationHelper.buildCurrentStreakExplanation(quarterHabit, "ru")
        assertTrue(containsCyrillic(quarterExpl))
        assertTrue(quarterExpl.contains("квартал"))

        val biWeeklyRolling = Habit(id = 5, name = "R", frequency = "TIMES_WEEKLY", specificDays = "5:2:rolling")
        val rollExpl = StreakExplanationHelper.buildCurrentStreakExplanation(biWeeklyRolling, "ru")
        assertTrue(containsCyrillic(rollExpl))
        assertTrue(rollExpl.contains("14"))
    }

    @Test
    fun volumeStats_guardsNonPeriodicAggregateFlag_andSkipsFullyPausedPeriods() {
        val today = com.example.data.EffectiveDateHelper.today()
        val weekStart = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))

        val lastWeekStart = weekStart.minusWeeks(1)
        val dailyStaleAgg = Habit(
            id = 401,
            name = "Pages Daily",
            type = "NUMBER",
            targetValue = 20f,
            frequency = "DAILY",
            isAggregateSum = true,
            startDate = epochNoon(lastWeekStart),
            createdAt = epochNoon(lastWeekStart)
        )
        val pausedWeekLogs = (0L..6L).map { offset ->
            HabitLog(habitId = 401, date = lastWeekStart.plusDays(offset).toString(), value = 0f, isPaused = true)
        }
        val stats = calculateHabitVolumeStats(dailyStaleAgg, pausedWeekLogs, timeframeIndex = 0)
        assertFalse(stats.isAggregateSum)
        // Fully paused week should have null adjusted target rather than clamped 1f fail
        assertNull(stats.bars[stats.bars.size - 2].targetValue)

        // CreateHabitSaveHandler clears stale isAggregateSum on DAILY and anchors empty YEAR RELATIVE to startDate
        var savedAgg = true
        var savedSpec = ""
        val anchorDate = LocalDate.of(2025, 5, 11) // 2nd Sunday in May
        CreateHabitSaveHandler.buildSaveParamsAndSave(
            name = "Audit",
            targetValueStr = "10",
            clickIncrementStr = "1",
            longPressIncrementStr = "",
            frequency = "DAILY",
            specificDaysSet = setOf(1),
            timesWeekly = 3,
            targetDaysPerMonth = 10,
            intervalDays = 2,
            remindersList = emptyList(),
            type = "NUMBER",
            minimalViableValueStr = "",
            minimalViableText = "",
            isFinishable = false,
            totalTargetValueStr = "",
            unit = "p",
            isNegative = false,
            category = "Other",
            selectedIcon = "book",
            selectedColor = "purple",
            startDateMillis = epochNoon(anchorDate),
            reminderEnabled = false,
            description = "",
            milestoneRewards = emptyList(),
            placeholderWhy = "",
            stackedOnHabitId = null,
            difficulty = "MEDIUM",
            folderId = null,
            challengeMode = "ACCUMULATE",
            challengeSuccessRate = 90,
            isAggregateSum = true
        ) { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, agg ->
            savedAgg = agg
        }
        assertFalse(savedAgg)

        CreateHabitSaveHandler.buildSaveParamsAndSave(
            name = "RelYearFallback",
            targetValueStr = "1",
            clickIncrementStr = "1",
            longPressIncrementStr = "",
            frequency = "SPECIFIC",
            specificType = "YEAR",
            yearSubMode = "RELATIVE",
            selectedYearRelativeRules = emptyList(),
            specificDaysSet = setOf(1),
            timesWeekly = 3,
            targetDaysPerMonth = 10,
            intervalDays = 2,
            remindersList = emptyList(),
            type = "BINARY",
            minimalViableValueStr = "",
            minimalViableText = "",
            isFinishable = false,
            totalTargetValueStr = "",
            unit = "",
            isNegative = false,
            category = "Other",
            selectedIcon = "book",
            selectedColor = "purple",
            startDateMillis = epochNoon(anchorDate),
            reminderEnabled = false,
            description = "",
            milestoneRewards = emptyList(),
            placeholderWhy = "",
            stackedOnHabitId = null,
            difficulty = "MEDIUM",
            folderId = null,
            challengeMode = "ACCUMULATE",
            challengeSuccessRate = 90,
            isAggregateSum = false
        ) { _, _, _, _, _, _, _, _, _, _, _, _, specDays, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ ->
            savedSpec = specDays
        }
        assertEquals("year:r:5:2:7", savedSpec)
    }
}
