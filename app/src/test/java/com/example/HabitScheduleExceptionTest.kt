package com.example

import com.example.data.*
import com.example.ui.HabitDetailStatsEngine
import com.example.ui.HabitUiEngine
import org.junit.Assert.*
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

class HabitScheduleExceptionTest {

    private fun millisFor(date: LocalDate): Long =
        date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    @Test
    fun swapException_movesActiveDay_withoutPenaltyOnReplacedDay() {
        // Anchor 2 full weeks in the past so no date ever exceeds EffectiveDateHelper.today()
        val week1Mon = EffectiveDateHelper.today()
            .minusWeeks(2)
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val week1Tue = week1Mon.plusDays(1)
        val week1Thu = week1Mon.plusDays(3)
        val week2Tue = week1Mon.plusDays(8)
        val week2Wed = week1Mon.plusDays(9)
        val week2Thu = week1Mon.plusDays(10)
        val week2Fri = week1Mon.plusDays(11)

        val startMs = millisFor(week1Mon)
        val baseHabit = Habit(
            id = 1,
            name = "Gym",
            frequency = "SPECIFIC",
            specificDays = "2,4", // Tue & Thu
            startDate = startMs,
            createdAt = startMs
        )
        // Swap Thu of week 2 onto Wed of week 2
        val swappedHabit = HabitScheduleExceptionHelper.withAddedSwap(
            habit = baseHabit,
            activeDate = week2Wed.toString(),
            replacedDate = week2Thu.toString()
        )

        assertTrue(isHabitActiveOnDate(swappedHabit, week2Wed.toString()))
        assertFalse(isHabitActiveOnDate(swappedHabit, week2Thu.toString()))
        assertTrue(HabitScheduleExceptionHelper.isSwappedInOnDate(swappedHabit, week2Wed.toString()))
        assertTrue(HabitScheduleExceptionHelper.isSwappedOutOnDate(swappedHabit, week2Thu.toString()))

        val logs = listOf(
            HabitLog(habitId = 1, date = week1Tue.toString(), value = 1f),
            HabitLog(habitId = 1, date = week1Thu.toString(), value = 1f),
            HabitLog(habitId = 1, date = week2Tue.toString(), value = 1f),
            HabitLog(habitId = 1, date = week2Wed.toString(), value = 1f)
        )

        val statusThu = getLogStatus(
            habit = swappedHabit,
            log = null,
            dateStr = week2Thu.toString(),
            startSdfStr = week1Mon.toString(),
            todayStr = week2Fri.toString()
        )
        assertEquals("INACTIVE", statusThu)

        val (curStreak, longestStreak) = HabitCalculationEngine.calculateStreak(
            habit = swappedHabit,
            logs = logs,
            targetDateStr = week2Fri.toString()
        )
        assertEquals(4, curStreak)
        assertEquals(4, longestStreak)

        val rate = HabitCompletionCalculators.calculateCompletionRate(
            habit = swappedHabit,
            logs = logs,
            todayStr = week2Fri.toString()
        )
        assertEquals(100, rate)
    }

    @Test
    fun bonusException_rewardsCompletion_andNeverPenalizesWhenMissed() {
        val week1Mon = EffectiveDateHelper.today()
            .minusWeeks(2)
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val week1Tue = week1Mon.plusDays(1)
        val week1Thu = week1Mon.plusDays(3)
        val week2Mon = week1Mon.plusDays(7)
        val week2Tue = week1Mon.plusDays(8)
        val week2Wed = week1Mon.plusDays(9)
        val week2Thu = week1Mon.plusDays(10)

        val startMs = millisFor(week1Mon)
        val baseHabit = Habit(
            id = 2,
            name = "Running",
            frequency = "SPECIFIC",
            specificDays = "2,4", // Tue & Thu
            startDate = startMs,
            createdAt = startMs
        )
        // Bonus added on week2Mon (completed) and week2Wed (left uncompleted)
        var bonusHabit = HabitScheduleExceptionHelper.withAddedBonus(baseHabit, week2Mon.toString())
        bonusHabit = HabitScheduleExceptionHelper.withAddedBonus(bonusHabit, week2Wed.toString())

        val logs = listOf(
            HabitLog(habitId = 2, date = week1Tue.toString(), value = 1f),
            HabitLog(habitId = 2, date = week1Thu.toString(), value = 1f),
            HabitLog(habitId = 2, date = week2Mon.toString(), value = 1f), // Completed bonus
            HabitLog(habitId = 2, date = week2Tue.toString(), value = 1f),
            HabitLog(habitId = 2, date = week2Thu.toString(), value = 1f)
            // week2Wed left uncompleted
        )

        // Past uncompleted bonus should be INACTIVE, never FAILED
        val statusMissedBonus = getLogStatus(
            habit = bonusHabit,
            log = null,
            dateStr = week2Wed.toString(),
            startSdfStr = week1Mon.toString(),
            todayStr = week2Thu.toString()
        )
        assertEquals("INACTIVE", statusMissedBonus)

        // Today's uncompleted bonus is PENDING so it shows up on TodayScreen
        val statusTodayBonus = getLogStatus(
            habit = bonusHabit,
            log = null,
            dateStr = week2Wed.toString(),
            startSdfStr = week1Mon.toString(),
            todayStr = week2Wed.toString()
        )
        assertEquals("PENDING", statusTodayBonus)

        // Uncompleted bonus on Today should not lower today's progress denominator
        val progressWithOpenBonus = HabitUiEngine.calculateTodayProgress(
            habits = listOf(bonusHabit),
            logs = logs,
            date = week2Wed.toString()
        )
        assertEquals(0 to 0, progressWithOpenBonus)

        // Completed bonus adds +1 to streak (4 regular + 1 completed bonus = 5)
        val (curStreak, longestStreak) = HabitCalculationEngine.calculateStreak(
            habit = bonusHabit,
            logs = logs,
            targetDateStr = week2Thu.toString()
        )
        assertEquals(5, curStreak)
        assertEquals(5, longestStreak)

        // 100% completion rate despite uncompleted week2Wed bonus
        val rate = HabitCompletionCalculators.calculateCompletionRate(
            habit = bonusHabit,
            logs = logs,
            todayStr = week2Thu.toString()
        )
        assertEquals(100, rate)

        // Strength should be 100
        val strength = calculateHabitStrength(bonusHabit, logs, todayStr = week2Thu.toString())
        assertEquals(100, strength)

        // Perfect days should count 5 days and 100% rate
        val perfectStats = StreakCalculator.calculate(
            habits = listOf(bonusHabit),
            logs = logs,
            targetDateStr = week2Thu.toString()
        )
        assertEquals(5, perfectStats.totalPerfectDays)
        assertEquals(100, perfectStats.totalCompletionRate)

        val detail = HabitDetailStatsEngine.calculateHabitDetailUiState(
            habitId = 2,
            habits = listOf(bonusHabit),
            logs = logs,
            lang = "de",
            monthOffset = 0
        )
        assertNotNull(detail)
        val mondayStat = detail!!.weekdayStats.first { it.first == 0 }
        assertEquals(1, mondayStat.second) // 1 completed occurrence on Monday
        assertEquals(100, mondayStat.third) // 100% on Monday

        val itemsWed = HabitUiEngine.calculateActiveHabitUiItems(listOf(bonusHabit), logs, week2Wed.toString())
        assertEquals(1, itemsWed.size)
        assertTrue(itemsWed.first().isBonusDay)
        assertFalse(itemsWed.first().isSwappedDay)
        assertFalse(itemsWed.first().isSwappedOutDay)
    }

    @Test
    fun swapException_emitsSwappedOutUiItemOnReplacedDay_withoutAffectingProgress() {
        val week1Mon = EffectiveDateHelper.today()
            .minusWeeks(2)
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val week2Wed = week1Mon.plusDays(9)
        val week2Thu = week1Mon.plusDays(10)
        val startMs = millisFor(week1Mon)

        val baseHabit = Habit(
            id = 3,
            name = "Yoga",
            frequency = "SPECIFIC",
            specificDays = "2,4",
            startDate = startMs,
            createdAt = startMs
        )
        val swappedHabit = HabitScheduleExceptionHelper.withAddedSwap(
            habit = baseHabit,
            activeDate = week2Wed.toString(),
            replacedDate = week2Thu.toString()
        )

        val itemsOnWed = HabitUiEngine.calculateActiveHabitUiItems(listOf(swappedHabit), emptyList(), week2Wed.toString())
        assertEquals(1, itemsOnWed.size)
        assertTrue(itemsOnWed.first().isSwappedDay)
        assertFalse(itemsOnWed.first().isSwappedOutDay)
        assertEquals(week2Thu.toString(), itemsOnWed.first().swapReplacedDate)

        val itemsOnThu = HabitUiEngine.calculateActiveHabitUiItems(listOf(swappedHabit), emptyList(), week2Thu.toString())
        assertEquals(1, itemsOnThu.size)
        assertTrue(itemsOnThu.first().isSwappedOutDay)
        assertFalse(itemsOnThu.first().isSwappedDay)
        assertFalse(itemsOnThu.first().isFailed)
        assertFalse(itemsOnThu.first().isCompleted)
        assertFalse(itemsOnThu.first().isPaused)
        assertFalse(itemsOnThu.first().isPendingHighlight)
        assertEquals(week2Wed.toString(), itemsOnThu.first().swappedToDate)

        // Swapped-out day should NOT count toward Today's progress denominator
        val progressOnThu = HabitUiEngine.calculateTodayProgress(
            habits = listOf(swappedHabit),
            logs = emptyList(),
            date = week2Thu.toString()
        )
        assertEquals(0 to 0, progressOnThu)
    }
}
