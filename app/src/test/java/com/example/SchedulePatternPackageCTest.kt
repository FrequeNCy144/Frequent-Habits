package com.example

import com.example.data.CustomPeriodicSpec
import com.example.data.Habit
import com.example.data.HabitCalculationEngine
import com.example.data.HabitCarryOverHelper
import com.example.data.HabitCompletionCalculators
import com.example.data.HabitFlexibleIntervalHelper
import com.example.data.HabitLog
import com.example.data.HabitSchedulePackageCHelper
import com.example.data.HabitSchedulePatternHelper
import com.example.data.IntervalSpec
import com.example.data.IntervalUnit
import com.example.data.MonthOrdinal
import com.example.data.MonthSpecificSpec
import com.example.data.MonthWeekdayRule
import com.example.data.PeriodicStreakCalculator
import com.example.data.isHabitActiveOnDate
import com.example.ui.HabitUiEngine
import com.example.ui.components.calculateHabitVolumeStats
import com.example.ui.screens.createhabit.CreateHabitScheduleStateHelper
import com.example.ui.screens.habitdetail.StreakExplanationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class SchedulePatternPackageCTest {

    private fun epochNoon(date: LocalDate): Long {
        return date.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    private fun containsCyrillic(text: String): Boolean =
        text.any { it in '\u0400'..'\u04FF' }

    @Test
    fun carryOver_weg1Lifecycle_shiftsHidesIntermediatesRestoresCadenceAndExpires() {
        // Weekly specific: Mondays (1) and Fridays (5) with |carry
        // Start Mon 2025-03-03 -> D1 = 2025-03-03 (Mon), D2 = 2025-03-07 (Fri), D3 = 2025-03-10 (Mon)
        val start = LocalDate.of(2025, 3, 3)
        val habit = Habit(
            id = 501,
            name = "Pay Bills / Workout",
            frequency = "SPECIFIC",
            specificDays = HabitSchedulePackageCHelper.withCarryOver("1,5", enabled = true),
            startDate = epochNoon(start),
            createdAt = epochNoon(start)
        )
        assertTrue(HabitSchedulePackageCHelper.isCarryOverHabit(habit))

        // Scenario A: Today is Wed 2025-03-05, D1 (2025-03-03) was missed.
        val wedStr = "2025-03-05"
        val originEval = HabitCarryOverHelper.evaluateDate(habit, LocalDate.of(2025, 3, 3), emptyList(), start, LocalDate.of(2025, 3, 5))
        assertFalse(originEval.isActive)
        assertTrue(originEval.isOriginShiftedOut)
        assertEquals(wedStr, originEval.shiftedToDate)

        // Intermediate Tuesday 2025-03-04 is completely inactive/hidden
        assertFalse(isHabitActiveOnDate(habit, "2025-03-04", emptyList(), wedStr))
        assertFalse(HabitCarryOverHelper.evaluateDate(habit, LocalDate.of(2025, 3, 4), emptyList(), start, LocalDate.of(2025, 3, 5)).isOriginShiftedOut)

        // Today (Wed 2025-03-05) carries D1 with originDueDate == 2025-03-03
        val wedEval = HabitCarryOverHelper.evaluateDate(habit, LocalDate.of(2025, 3, 5), emptyList(), start, LocalDate.of(2025, 3, 5))
        assertTrue(wedEval.isActive)
        assertTrue(wedEval.isShiftedTarget)
        assertEquals("2025-03-03", wedEval.originDueDate)

        val wedUi = HabitUiEngine.calculateActiveHabitUiItems(listOf(habit), emptyList(), wedStr, todayStr = wedStr).single()
        assertTrue(wedUi.isSwappedDay)
        assertTrue(wedUi.isAutoDeferred)
        assertEquals("2025-03-03", wedUi.swapReplacedDate)

        // Scenario B: Completed late on Wed 2025-03-05; now we inspect on Fri 2025-03-07
        val lateLogs = listOf(HabitLog(habitId = 501, date = wedStr, value = 1f))
        val fri = LocalDate.of(2025, 3, 7)
        val evalTueAfterDone = HabitCarryOverHelper.evaluateDate(habit, LocalDate.of(2025, 3, 4), lateLogs, start, fri)
        assertFalse(evalTueAfterDone.isActive)
        val evalWedAfterDone = HabitCarryOverHelper.evaluateDate(habit, LocalDate.of(2025, 3, 5), lateLogs, start, fri)
        assertTrue(evalWedAfterDone.isActive)
        assertEquals("2025-03-03", evalWedAfterDone.originDueDate)
        // Fixed cadence preserved: D2 = Fri 2025-03-07 is active as normal
        val evalFri = HabitCarryOverHelper.evaluateDate(habit, fri, lateLogs, start, fri)
        assertTrue(evalFri.isActive)
        assertFalse(evalFri.isShiftedTarget)

        // Scenario C: Never completed before D2 (Fri 2025-03-07) arrives -> D1 expires back to D1!
        val evalMonExpired = HabitCarryOverHelper.evaluateDate(habit, start, emptyList(), start, fri)
        assertTrue(evalMonExpired.isActive)
        assertFalse(evalMonExpired.isOriginShiftedOut)
        val monExpiredUi = HabitUiEngine.calculateActiveHabitUiItems(listOf(habit), emptyList(), start.toString(), pendingWindowDays = 0, todayStr = fri.toString()).single()
        assertTrue(monExpiredUi.isFailed)

        // Scenario D: Explicit pause or fail on D1 stays on D1 and never carries forward
        val pausedLogs = listOf(HabitLog(habitId = 501, date = start.toString(), value = 0f, isPaused = true))
        val pausedEvalOnWed = HabitCarryOverHelper.evaluateDate(habit, LocalDate.of(2025, 3, 5), pausedLogs, start, LocalDate.of(2025, 3, 5))
        assertFalse(pausedEvalOnWed.isActive)
        val failedLogs = listOf(HabitLog(habitId = 501, date = start.toString(), value = -1f))
        val failedEvalOnWed = HabitCarryOverHelper.evaluateDate(habit, LocalDate.of(2025, 3, 5), failedLogs, start, LocalDate.of(2025, 3, 5))
        assertFalse(failedEvalOnWed.isActive)
    }

    @Test
    fun carryOver_intervalModes_appliesOnlyToFixedAndActiveRest() {
        val start = LocalDate.of(2025, 4, 1)
        val fixedEveryHabit = Habit(
            id = 502,
            name = "Fixed 5d Carry",
            frequency = "INTERVAL",
            specificDays = HabitSchedulePackageCHelper.withCarryOver("5:D:alternate", enabled = true),
            startDate = epochNoon(start),
            createdAt = epochNoon(start)
        )
        assertTrue(HabitSchedulePackageCHelper.isCarryOverHabit(fixedEveryHabit))
        // D1 = Apr 1, D2 = Apr 6 -> On Apr 3 (Apr 1 unlogged), carries to Apr 3; Apr 2 hidden
        assertFalse(isHabitActiveOnDate(fixedEveryHabit, "2025-04-02", emptyList(), "2025-04-03"))
        assertTrue(isHabitActiveOnDate(fixedEveryHabit, "2025-04-03", emptyList(), "2025-04-03"))

        val cycleHabit = Habit(
            id = 503,
            name = "Cycle 2/3 Carry",
            frequency = "INTERVAL",
            specificDays = HabitSchedulePackageCHelper.withCarryOver("cycle:2:3", enabled = true),
            startDate = epochNoon(start),
            createdAt = epochNoon(start)
        )
        assertTrue(HabitSchedulePackageCHelper.isCarryOverHabit(cycleHabit))
        // Active days: Apr 1 (D1), Apr 2 (D2). If Apr 2 missed & today = Apr 3 (rest day), Apr 2 carries onto Apr 3!
        val apr1Log = listOf(HabitLog(habitId = 503, date = "2025-04-01", value = 1f))
        val apr3Carry = HabitCarryOverHelper.evaluateDate(cycleHabit, LocalDate.of(2025, 4, 3), apr1Log, start, LocalDate.of(2025, 4, 3))
        assertTrue(apr3Carry.isActive)
        assertTrue(apr3Carry.isShiftedTarget)
        assertEquals("2025-04-02", apr3Carry.originDueDate)

        // Flexible Interval never triggers carry-over helper
        val flexHabit = Habit(
            id = 504,
            name = "Flex",
            frequency = "INTERVAL",
            specificDays = "5:D:flexible|carry",
            startDate = epochNoon(start),
            createdAt = epochNoon(start)
        )
        assertFalse(HabitSchedulePackageCHelper.isCarryOverHabit(flexHabit))
    }

    @Test
    fun customTimeframe_rollingAndCalendarWindowsUiMetricsAndStreaks() {
        val rollingSpec = CustomPeriodicSpec(targetCount = 50, periodAmount = 70, periodUnit = IntervalUnit.DAY, isCalendar = false)
        val rollingRaw = HabitSchedulePackageCHelper.serializeCustomPeriodicSpec(rollingSpec)
        assertEquals("50:70:D:rolling", rollingRaw)
        assertEquals(rollingSpec, HabitSchedulePackageCHelper.parseCustomPeriodicSpec(rollingRaw))
        assertEquals(14, HabitSchedulePackageCHelper.maxTargetDays(2, IntervalUnit.WEEK))
        assertEquals(90, HabitSchedulePackageCHelper.maxTargetDays(3, IntervalUnit.MONTH))
        assertEquals(730, HabitSchedulePackageCHelper.maxTargetDays(2, IntervalUnit.YEAR))

        val start = LocalDate.of(2025, 1, 1)
        val customHabit = Habit(
            id = 601,
            name = "Read 5x in 10d",
            frequency = HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM,
            specificDays = "5:10:D:rolling",
            startDate = epochNoon(start),
            createdAt = epochNoon(start)
        )
        val logs = (0..4).map { offset ->
            HabitLog(habitId = 601, date = start.plusDays(offset.toLong() * 2L).toString(), value = 1f)
        }
        val today = LocalDate.of(2025, 1, 10)
        assertTrue(PeriodicStreakCalculator.isPeriodicTargetSatisfied(customHabit, today.toString(), logs, today.toString()))
        val ui = HabitUiEngine.calculateActiveHabitUiItems(listOf(customHabit), logs, today.toString(), todayStr = today.toString()).single()
        assertEquals(5, ui.customLoggedCount)
        assertEquals(5, ui.customTargetCount)
        assertTrue(ui.isCustomTargetReached)
        assertEquals(100, HabitCompletionCalculators.calculateCompletionRate(customHabit, logs, today.toString()))

        // Fixed calendar 2-week block: Jan 6..19 (Mon..Sun), target 3x
        val calStart = LocalDate.of(2025, 1, 6)
        val calHabit = Habit(
            id = 602,
            name = "Swim 3x / 2w block",
            frequency = HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM,
            specificDays = "3:2:W:calendar",
            startDate = epochNoon(calStart),
            createdAt = epochNoon(calStart)
        )
        val block1Win = HabitSchedulePackageCHelper.calculateCustomWindow(
            HabitSchedulePackageCHelper.parseCustomPeriodicSpec(calHabit.specificDays),
            curDate = LocalDate.of(2025, 1, 12),
            habitStartDate = calStart,
            todayDate = LocalDate.of(2025, 1, 19)
        )
        assertEquals(LocalDate.of(2025, 1, 6), block1Win.windowStart)
        assertEquals(LocalDate.of(2025, 1, 19), block1Win.periodEnd)

        val calLogs = listOf(
            HabitLog(habitId = 602, date = "2025-01-06", value = 1f),
            HabitLog(habitId = 602, date = "2025-01-13", value = 1f),
            HabitLog(habitId = 602, date = "2025-01-18", value = 1f)
        )
        assertTrue(PeriodicStreakCalculator.isPeriodicTargetSatisfied(calHabit, "2025-01-10", calLogs, "2025-01-19"))
        assertFalse(PeriodicStreakCalculator.isPeriodicTargetSatisfied(calHabit, "2025-01-21", calLogs, "2025-01-21"))
        assertTrue(PeriodicStreakCalculator.isPeriodicBufferDay(calHabit, "2025-01-21", calLogs, "2025-01-21"))
    }

    @Test
    fun multiMonthCombinedAndIntervalSubDays_parseMatchAndFlexibleSnap() {
        // C3a: Every 3 months + combined calendar (15, Last) + weekday rule (1st Mon)
        val mSpec = MonthSpecificSpec(
            calendarDays = setOf(15, 32),
            weekdayRules = listOf(MonthWeekdayRule(MonthOrdinal.FIRST, 1)),
            intervalMonths = 3
        )
        val serializedMonth = HabitSchedulePatternHelper.serializeMonthSpecificSpec(
            calendarDays = mSpec.calendarDays,
            weekdayRules = mSpec.weekdayRules,
            intervalMonths = mSpec.intervalMonths
        )
        assertEquals("month:every:3:15,32,w:1:1", serializedMonth)
        val parsedMonth = HabitSchedulePatternHelper.parseMonthSpecificSpec(serializedMonth)
        assertEquals(mSpec, parsedMonth)

        val start = LocalDate.of(2025, 1, 1) // Month 0 = Jan, next = Apr, Jul, Oct
        assertTrue(parsedMonth.matches(start, LocalDate.of(2025, 1, 6)))   // 1st Mon of Jan
        assertTrue(parsedMonth.matches(start, LocalDate.of(2025, 1, 15)))  // Jan 15
        assertTrue(parsedMonth.matches(start, LocalDate.of(2025, 1, 31)))  // Last of Jan
        assertFalse(parsedMonth.matches(start, LocalDate.of(2025, 2, 15))) // Skipped (month diff 1)
        assertFalse(parsedMonth.matches(start, LocalDate.of(2025, 3, 15))) // Skipped (month diff 2)
        assertTrue(parsedMonth.matches(start, LocalDate.of(2025, 4, 7)))   // 1st Mon of Apr
        assertTrue(parsedMonth.matches(start, LocalDate.of(2025, 4, 15)))  // Apr 15
        assertTrue(parsedMonth.matches(start, LocalDate.of(2025, 4, 30)))  // Last of Apr

        // C3b: Interval Every 2 weeks on Mon & Thu (alternate)
        val biWeekSubRaw = HabitSchedulePatternHelper.serializeIntervalSpec(
            IntervalSpec.Every(amount = 2, unit = IntervalUnit.WEEK, isFlexible = false, weekdays = setOf(1, 4))
        )
        assertEquals("2:W:alternate;wd=1,4", biWeekSubRaw)
        val biWeekHabit = Habit(
            id = 701,
            name = "Team Sync",
            frequency = "INTERVAL",
            specificDays = biWeekSubRaw,
            startDate = epochNoon(LocalDate.of(2025, 1, 6)), // Monday
            createdAt = epochNoon(LocalDate.of(2025, 1, 6))
        )
        assertTrue(isHabitActiveOnDate(biWeekHabit, "2025-01-06", emptyList(), "2025-01-31"))  // W0 Mon
        assertTrue(isHabitActiveOnDate(biWeekHabit, "2025-01-09", emptyList(), "2025-01-31"))  // W0 Thu
        assertFalse(isHabitActiveOnDate(biWeekHabit, "2025-01-13", emptyList(), "2025-01-31")) // W1 Mon skipped
        assertTrue(isHabitActiveOnDate(biWeekHabit, "2025-01-20", emptyList(), "2025-01-31"))  // W2 Mon

        // C3c: Interval Every 2 months with sub-month rule (1st Mon OR 15th) in FLEXIBLE mode
        val flexMonthSubSpec = IntervalSpec.Every(
            amount = 2,
            unit = IntervalUnit.MONTH,
            isFlexible = true,
            monthSpec = MonthSpecificSpec(calendarDays = setOf(15), weekdayRules = listOf(MonthWeekdayRule(MonthOrdinal.FIRST, 1)))
        )
        val flexMonthRaw = HabitSchedulePatternHelper.serializeIntervalSpec(flexMonthSubSpec)
        assertEquals("2:M:flexible;ms=15,w:1:1", flexMonthRaw)
        val flexParsed = HabitSchedulePatternHelper.parseIntervalSpec(flexMonthRaw) as IntervalSpec.Every
        assertEquals(setOf(15), flexParsed.monthSpec?.calendarDays)

        val flexHabit = Habit(
            id = 702,
            name = "Deep Clean",
            frequency = "INTERVAL",
            specificDays = flexMonthRaw,
            startDate = epochNoon(LocalDate.of(2025, 1, 1)),
            createdAt = epochNoon(LocalDate.of(2025, 1, 1))
        )
        // First due in Jan is 1st Mon = 2025-01-06. Completed on 2025-01-10 -> +2 months = 2025-03-10 -> next matching (15 or 1st Mon) >= 2025-03-10 is 2025-03-15
        val flexLogs = listOf(HabitLog(habitId = 702, date = "2025-01-10", value = 1f))
        val evalMar15 = HabitFlexibleIntervalHelper.evaluateDate(flexHabit, LocalDate.of(2025, 3, 15), flexLogs, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 3, 15))
        assertTrue(evalMar15.isActive)
        assertFalse(HabitFlexibleIntervalHelper.evaluateDate(flexHabit, LocalDate.of(2025, 3, 10), flexLogs, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 3, 15)).isActive)
    }

    @Test
    fun stateExtractionAndRussianTranslations_coverPackageC() {
        val stateHabit = Habit(
            id = 801,
            name = "State",
            frequency = "SPECIFIC",
            specificDays = "month:every:4:10,w:2:3|carry"
        )
        val extracted = CreateHabitScheduleStateHelper.extractInitialState(stateHabit)
        assertEquals("MONTH", extracted.specificType)
        assertEquals(4, extracted.monthInterval)
        assertTrue(extracted.carryOverEnabled)
        assertEquals(setOf(10), extracted.selectedMonthDays)
        assertEquals(listOf("w:2:3"), extracted.selectedMonthWeekdayRuleTokens)

        val customHabit = Habit(
            id = 802,
            name = "CustomRu",
            frequency = HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM,
            specificDays = "50:70:D:rolling"
        )
        val extractedCustom = CreateHabitScheduleStateHelper.extractInitialState(customHabit)
        assertEquals(HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM, extractedCustom.frequency)
        assertEquals("CUSTOM", extractedCustom.periodType)
        assertEquals(50, extractedCustom.customPeriodTarget)
        assertEquals(70, extractedCustom.customPeriodAmount)
        assertEquals("D", extractedCustom.customPeriodUnitCode)

        // Russian UI & dynamic coverage
        assertEquals("Свой", tr("ru", "Frei", "", "", "Custom", ""))
        assertEquals("Свой период", tr("ru", "Freier Zeitraum", "", "", "Custom period", ""))
        assertEquals("Переносить до выполнения", tr("ru", "Offen bleiben bis erledigt (Übertrag)", "", "", "Roll over until done (Carry-over)", ""))
        assertEquals("Каждые 3 месяца", tr("ru", "Alle 3 Monate", "", "", "Every 3 months", ""))
        assertEquals("Активных дней за 14 дней", tr("ru", "Aktive Tage / 14 Tage", "", "", "Active days per 14 days", ""))

        val labelCustomRu = HabitSchedulePatternHelper.formatFrequencyLabel(customHabit, "ru")
        assertTrue(containsCyrillic(labelCustomRu))
        assertTrue(labelCustomRu.contains("50×"))

        val explCarryRu = StreakExplanationHelper.buildCurrentStreakExplanation(stateHabit, "ru")
        assertTrue(containsCyrillic(explCarryRu))
        assertTrue(explCarryRu.contains("⇄"))

        val explCustomCalRu = StreakExplanationHelper.buildCurrentStreakExplanation(
            customHabit.copy(specificDays = "5:2:W:calendar"),
            "ru"
        )
        assertTrue(containsCyrillic(explCustomCalRu))
        assertTrue(explCustomCalRu.contains("блок"))
    }

    @Test
    fun carryOver_inwardManualSwapFromFuture_resolvesCarryTargetProperly() {
        // Mondays with |carry, start Mon 2025-03-03. Next Mon 2025-03-10 swapped inward to Tue 2025-03-04.
        // On Wed 2025-03-05, D2 = 2025-03-04 already sits between 2025-03-03 and today (2025-03-05),
        // so 2025-03-04 carries onto 2025-03-05 while 2025-03-03 stays expired.
        val start = LocalDate.of(2025, 3, 3)
        val habit = Habit(
            id = 803,
            name = "CarrySwap",
            frequency = "SPECIFIC",
            specificDays = HabitSchedulePackageCHelper.withCarryOver("1", enabled = true),
            scheduleExceptions = "SWAP:2025-03-04>2025-03-10",
            startDate = epochNoon(start),
            createdAt = epochNoon(start)
        )
        val wedToday = LocalDate.of(2025, 3, 5)
        val wedEval = HabitCarryOverHelper.evaluateDate(habit, wedToday, emptyList(), start, wedToday)
        assertTrue(wedEval.isActive)
        assertTrue(wedEval.isShiftedTarget)
        assertEquals("2025-03-04", wedEval.originDueDate)
    }

    @Test
    fun customTimeframe_volumeStatsCalculatesExpectedTarget() {
        val today = com.example.data.EffectiveDateHelper.today()
        val weekStart = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
        val customHabit = Habit(
            id = 804,
            name = "CustomVolume",
            type = "NUMBER",
            targetValue = 100f,
            isAggregateSum = true,
            frequency = HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM,
            specificDays = "3:14:D:rolling",
            startDate = epochNoon(weekStart.minusWeeks(2)),
            createdAt = epochNoon(weekStart.minusWeeks(2))
        )
        val logs = listOf(HabitLog(habitId = 804, date = today.toString(), value = 60f))
        val stats = calculateHabitVolumeStats(customHabit, logs, timeframeIndex = 0)
        assertTrue(stats.isAggregateSum)
        // 7-day bar in a 14-day 100-unit goal scales to 50f
        assertEquals(50f, stats.referenceTarget ?: 0f, 0.01f)
        assertEquals(60f, stats.bars.last().value, 0.01f)
        assertEquals(1, stats.hitTargetPeriods)
    }

    @Test
    fun carryOver_quitHabitRelapse_staysFailedAndDoesNotCarryForward() {
        val start = LocalDate.of(2025, 3, 3) // Mon
        val wed = LocalDate.of(2025, 3, 5)
        val thu = LocalDate.of(2025, 3, 6)

        val quitBinary = Habit(
            id = 805,
            name = "No Smoking",
            type = "BINARY",
            isNegative = true,
            frequency = "SPECIFIC",
            specificDays = HabitSchedulePackageCHelper.withCarryOver("1", enabled = true),
            startDate = epochNoon(start),
            createdAt = epochNoon(start)
        )
        val binaryRelapse = listOf(HabitLog(habitId = 805, date = start.toString(), value = 1f))
        val evalMon = HabitCarryOverHelper.evaluateDate(quitBinary, start, binaryRelapse, start, wed)
        assertTrue(evalMon.isActive)
        assertFalse(evalMon.isOriginShiftedOut)
        assertFalse(HabitCarryOverHelper.evaluateDate(quitBinary, wed, binaryRelapse, start, wed).isActive)

        val quitNumeric = Habit(
            id = 806,
            name = "Max 2 Coffees",
            type = "NUMBER",
            targetValue = 2f,
            isNegative = true,
            frequency = "SPECIFIC",
            specificDays = HabitSchedulePackageCHelper.withCarryOver("1", enabled = true),
            startDate = epochNoon(start),
            createdAt = epochNoon(start)
        )
        // Relapsed directly on carried-over Wednesday (3 > 2) -> Wednesday stays FAILED, Thursday stays inactive
        val wedRelapse = listOf(HabitLog(habitId = 806, date = wed.toString(), value = 3f))
        val wedUi = HabitUiEngine.calculateActiveHabitUiItems(listOf(quitNumeric), wedRelapse, wed.toString(), todayStr = thu.toString()).single()
        assertTrue(wedUi.isFailed)
        assertFalse(HabitCarryOverHelper.evaluateDate(quitNumeric, thu, wedRelapse, start, thu).isActive)
    }

    @Test
    fun carryOver_pausedOrSickOnCarriedToday_staysPausedOnTodayAndNeverResurrects() {
        val start = LocalDate.of(2025, 3, 3) // Mon
        val wed = LocalDate.of(2025, 3, 5)
        val thu = LocalDate.of(2025, 3, 6)
        val habit = Habit(
            id = 807,
            name = "Desk Cleanup",
            frequency = "SPECIFIC",
            specificDays = HabitSchedulePackageCHelper.withCarryOver("1", enabled = true),
            startDate = epochNoon(start),
            createdAt = epochNoon(start)
        )
        val sickOnCarriedWed = listOf(HabitLog(habitId = 807, date = wed.toString(), value = com.example.data.SICK_LOG_VALUE, isPaused = true))

        // On Thursday, Wednesday stays visible as PAUSED/SICK (origin Mon), Mon stays SWAPPED_OUT, Thu does NOT resurrect it
        val wedUi = HabitUiEngine.calculateActiveHabitUiItems(listOf(habit), sickOnCarriedWed, wed.toString(), todayStr = thu.toString()).single()
        assertTrue(wedUi.isPaused)
        assertTrue(wedUi.isSick)
        assertTrue(wedUi.isSwappedDay)
        assertEquals(start.toString(), wedUi.swapReplacedDate)
        assertFalse(HabitCarryOverHelper.evaluateDate(habit, thu, sickOnCarriedWed, start, thu).isActive)
    }

    @Test
    fun carryOver_positiveNumericPartialAccumulation_carriesOverAndCompletes() {
        val start = LocalDate.of(2025, 3, 3) // Mon
        val wed = LocalDate.of(2025, 3, 5)
        val fri = LocalDate.of(2025, 3, 7)
        val habit = Habit(
            id = 808,
            name = "Run 10km",
            type = "NUMBER",
            targetValue = 10f,
            frequency = "SPECIFIC",
            specificDays = HabitSchedulePackageCHelper.withCarryOver("1,5", enabled = true),
            startDate = epochNoon(start),
            createdAt = epochNoon(start)
        )
        val partialMon = listOf(HabitLog(habitId = 808, date = start.toString(), value = 4f))

        // On Wed before completing remainder: displays 4f carried offset, not yet completed
        val wedPendingUi = HabitUiEngine.calculateActiveHabitUiItems(listOf(habit), partialMon, wed.toString(), todayStr = wed.toString()).single()
        assertEquals(0f, wedPendingUi.currentValue, 0.001f)
        assertEquals(4f, wedPendingUi.carriedProgressOffset, 0.001f)
        assertFalse(wedPendingUi.isCompleted)

        // Log remaining 6f on Wed -> 4 + 6 = 10f -> SUCCESS, counts toward completion rate & streak
        val completedWed = partialMon + HabitLog(habitId = 808, date = wed.toString(), value = 6f)
        val wedDoneUi = HabitUiEngine.calculateActiveHabitUiItems(listOf(habit), completedWed, wed.toString(), todayStr = fri.toString()).single()
        assertTrue(wedDoneUi.isCompleted)
        assertEquals(4f, wedDoneUi.carriedProgressOffset, 0.001f)
        assertEquals(6f, wedDoneUi.currentValue, 0.001f)
        assertEquals(100, HabitCompletionCalculators.calculateCompletionRate(habit, completedWed, wed.toString()))
    }

    @Test
    fun carryOver_manualSwapFromPastPlusCarryOver_preventsDoubleFailure() {
        // Mon 2025-03-03 swapped to Tue 2025-03-04. On Wed 2025-03-05, Tue carries onto Wed; Mon is swapped out.
        val start = LocalDate.of(2025, 3, 3)
        val tue = LocalDate.of(2025, 3, 4)
        val wed = LocalDate.of(2025, 3, 5)
        val fri = LocalDate.of(2025, 3, 7)
        val habit = Habit(
            id = 809,
            name = "ManualSwapCarry",
            frequency = "SPECIFIC",
            specificDays = HabitSchedulePackageCHelper.withCarryOver("1", enabled = true),
            scheduleExceptions = "SWAP:2025-03-04>2025-03-03",
            startDate = epochNoon(start),
            createdAt = epochNoon(start)
        )
        assertFalse(isHabitActiveOnDate(habit, start.toString(), emptyList(), wed.toString()))
        assertFalse(isHabitActiveOnDate(habit, tue.toString(), emptyList(), wed.toString()))
        val wedEval = HabitCarryOverHelper.evaluateDate(habit, wed, emptyList(), start, wed)
        assertTrue(wedEval.isActive)
        assertTrue(wedEval.isShiftedTarget)
        assertEquals(tue.toString(), wedEval.originDueDate)

        // When next week arrives (or before next Mon), Mon stays swapped out and doesn't double-fail alongside Tue
        assertFalse(isHabitActiveOnDate(habit, start.toString(), emptyList(), fri.toString()))
    }
}
