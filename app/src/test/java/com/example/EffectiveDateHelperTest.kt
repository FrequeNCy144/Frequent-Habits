package com.example

import com.example.data.EffectiveDateHelper
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.data.HabitScheduleExceptionHelper
import com.example.data.PeriodicStreakCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

class EffectiveDateHelperTest {

    private val berlinZone: ZoneId = ZoneId.of("Europe/Berlin")

    @Test
    fun `computeEffectiveDateForHour shifts late night completions to previous day`() {
        val beforeMidnight = LocalDateTime.of(2026, 5, 10, 23, 59)
        val afterMidnightInsideWindow = LocalDateTime.of(2026, 5, 11, 3, 59)
        val exactCutoff = LocalDateTime.of(2026, 5, 11, 4, 0)

        assertEquals(LocalDate.of(2026, 5, 10), EffectiveDateHelper.computeEffectiveDateForHour(4, beforeMidnight))
        assertEquals(LocalDate.of(2026, 5, 10), EffectiveDateHelper.computeEffectiveDateForHour(4, afterMidnightInsideWindow))
        assertEquals(LocalDate.of(2026, 5, 11), EffectiveDateHelper.computeEffectiveDateForHour(4, exactCutoff))
    }

    @Test
    fun `computeEffectiveDateForHour handles year month and leap year rollbacks`() {
        val newYearsNight = LocalDateTime.of(2026, 1, 1, 2, 30)
        assertEquals(LocalDate.of(2025, 12, 31), EffectiveDateHelper.computeEffectiveDateForHour(4, newYearsNight))

        val leapNight = LocalDateTime.of(2024, 3, 1, 2, 15)
        assertEquals(LocalDate.of(2024, 2, 29), EffectiveDateHelper.computeEffectiveDateForHour(4, leapNight))

        val nonLeapNight = LocalDateTime.of(2025, 3, 1, 2, 15)
        assertEquals(LocalDate.of(2025, 2, 28), EffectiveDateHelper.computeEffectiveDateForHour(4, nonLeapNight))
    }

    @Test
    fun `computeEffectiveDateForHour clamps out of bounds offsets to 0 and 16`() {
        val twoAm = LocalDateTime.of(2026, 6, 15, 2, 0)
        val fivePm = LocalDateTime.of(2026, 6, 15, 17, 0)
        val threePm = LocalDateTime.of(2026, 6, 15, 15, 59)

        assertEquals(LocalDate.of(2026, 6, 15), EffectiveDateHelper.computeEffectiveDateForHour(-3, twoAm))
        assertEquals(LocalDate.of(2026, 6, 14), EffectiveDateHelper.computeEffectiveDateForHour(24, threePm))
        assertEquals(LocalDate.of(2026, 6, 15), EffectiveDateHelper.computeEffectiveDateForHour(24, fivePm))
    }

    @Test
    fun `millisUntilNextCutoffZoned computes exact duration across DST spring forward`() {
        // Europe/Berlin 2026-03-29: 01:59+01:00 jumps straight to 03:00+02:00 (23h day)
        val beforeJump = ZonedDateTime.of(2026, 3, 29, 1, 30, 0, 0, berlinZone)
        // With day start 04:00: real elapsed time from 01:30+01:00 to 04:00+02:00 is 1h 30m (90 min)
        assertEquals(90L * 60_000L, EffectiveDateHelper.millisUntilNextCutoffZoned(beforeJump, offsetHours = 4))

        // With day start 02:00 (skipped hour resolves to 03:00+02:00): real elapsed time is 30m
        assertEquals(30L * 60_000L, EffectiveDateHelper.millisUntilNextCutoffZoned(beforeJump, offsetHours = 2))

        // Day before spring-forward at 10:00 -> next 04:00 cutoff is 17 hours away (not 18h)
        val previousMorning = ZonedDateTime.of(2026, 3, 28, 10, 0, 0, 0, berlinZone)
        assertEquals(17L * 3_600_000L, EffectiveDateHelper.millisUntilNextCutoffZoned(previousMorning, offsetHours = 4))
    }

    @Test
    fun `millisUntilNextCutoffZoned computes exact duration across DST fall back`() {
        // Europe/Berlin 2026-10-25: 02:00..02:59 occurs twice (25h day)
        val beforeFallBackCutoff = ZonedDateTime.of(2026, 10, 25, 1, 30, 0, 0, berlinZone)
        // With day start 04:00: real elapsed time from 01:30+02:00 to 04:00+01:00 is 3h 30m (210 min)
        assertEquals(210L * 60_000L, EffectiveDateHelper.millisUntilNextCutoffZoned(beforeFallBackCutoff, offsetHours = 4))

        // Day before fall-back at 10:00 -> next 04:00 cutoff is 19 hours away (not 18h)
        val previousMorning = ZonedDateTime.of(2026, 10, 24, 10, 0, 0, 0, berlinZone)
        assertEquals(19L * 3_600_000L, EffectiveDateHelper.millisUntilNextCutoffZoned(previousMorning, offsetHours = 4))
    }

    @Test
    fun `millisUntilNextCutoffZoned schedules next day once exact cutoff is reached`() {
        val exactFourAm = ZonedDateTime.of(2026, 5, 11, 4, 0, 0, 0, berlinZone)
        assertEquals(24L * 3_600_000L, EffectiveDateHelper.millisUntilNextCutoffZoned(exactFourAm, offsetHours = 4))
    }

    @Test
    fun `late night Monday 01_30 with 04_00 day start belongs to Sunday ISO week`() {
        val mondayLateNight = LocalDateTime.of(2026, 11, 30, 1, 30) // Monday early AM -> Sunday 2026-11-29
        val effectiveDate = EffectiveDateHelper.computeEffectiveDateForHour(4, mondayLateNight)
        assertEquals("2026-11-29", effectiveDate.toString())

        val startMillis = EffectiveDateHelper.dateToEpochMillisNoon(LocalDate.of(2026, 11, 23))
        val habit = Habit(
            id = 42,
            name = "Weekly Reading",
            icon = "book",
            color = "purple",
            frequency = "TIMES_WEEKLY",
            specificDays = "2",
            startDate = startMillis,
            createdAt = startMillis
        )
        val logs = listOf(
            HabitLog(habitId = 42, date = "2026-11-25", value = 1f),
            HabitLog(habitId = 42, date = effectiveDate.toString(), value = 1f)
        )
        assertTrue(PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, effectiveDate.toString(), logs))

        val exAdded = HabitScheduleExceptionHelper.withAddedSwap(habit, "2026-11-29", "2026-12-01")
        assertTrue(HabitScheduleExceptionHelper.isSwappedInOnDate(exAdded, "2026-11-29"))
        assertFalse(HabitScheduleExceptionHelper.isSwappedInOnDate(exAdded, "2026-11-30"))
    }
}
