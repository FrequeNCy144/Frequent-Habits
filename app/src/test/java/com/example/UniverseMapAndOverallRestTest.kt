package com.example

import androidx.compose.ui.geometry.Offset
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.ui.screens.profile.UNIVERSE_HOME_SCALE
import com.example.ui.screens.profile.UNIVERSE_MIN_SCALE
import com.example.ui.screens.profile.UniverseWorldBounds
import com.example.ui.screens.profile.clampUniversePan
import com.example.ui.screens.profile.generateStarField
import com.example.ui.screens.profile.screenToWorld
import com.example.ui.screens.stats.calculateHabitSuccessStatsForPeriod
import com.example.ui.screens.stats.calculateOverallSuccessStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

class UniverseMapAndOverallRestTest {

    private fun millisAtStartOfDay(date: LocalDate): Long =
        date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    @Test
    fun clampUniversePan_keepsViewportInsideStarfieldBoundsAcrossAllScales() {
        val stars = generateStarField(count = 240)
        val w = 1080f
        val h = 1920f
        val center = Offset(w / 2f, h / 2f)
        val bounds = UniverseWorldBounds(
            minX = stars.minOf { it.xNorm } * w,
            maxX = stars.maxOf { it.xNorm } * w,
            minY = stars.minOf { it.yNorm } * h,
            maxY = stars.maxOf { it.yNorm } * h
        )

        assertTrue(bounds.minX < -3f * w && bounds.maxX > 4f * w)
        assertTrue(bounds.minY < -3f * h && bounds.maxY > 4f * h)

        val scales = listOf(UNIVERSE_MIN_SCALE, UNIVERSE_HOME_SCALE, 2.5f)
        scales.forEach { s ->
            val extremePans = listOf(
                Offset(50_000f, 50_000f),
                Offset(-50_000f, -50_000f),
                Offset(50_000f, -50_000f),
                Offset(-50_000f, 50_000f),
                Offset.Zero
            )
            extremePans.forEach { rawPan ->
                val clamped = clampUniversePan(
                    panX = rawPan.x,
                    panY = rawPan.y,
                    scale = s,
                    viewportWidth = w,
                    viewportHeight = h,
                    universeCenter = center,
                    worldBounds = bounds
                )
                val topLeftWorld = screenToWorld(Offset.Zero, center, clamped, s)
                val bottomRightWorld = screenToWorld(Offset(w, h), center, clamped, s)

                assertTrue("topLeft.x >= minX at scale $s", topLeftWorld.x >= bounds.minX - 0.1f)
                assertTrue("topLeft.y >= minY at scale $s", topLeftWorld.y >= bounds.minY - 0.1f)
                assertTrue("bottomRight.x <= maxX at scale $s", bottomRightWorld.x <= bounds.maxX + 0.1f)
                assertTrue("bottomRight.y <= maxY at scale $s", bottomRightWorld.y <= bounds.maxY + 0.1f)
            }
        }
    }

    @Test
    fun overallSuccessStats_neverMarksUnloggedOrPendingDaysAsRestMoon() {
        val wednesday = LocalDate.of(2026, 6, 17)
        val monday = wednesday.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val prevWeekFri = monday.minusDays(3)
        val startMs = millisAtStartOfDay(prevWeekFri.minusDays(7))

        // 1. Rolling periodic habit: target met from prevWeekFri log, 0 check-ins this week
        val rollingHabit = Habit(
            id = 501,
            name = "Gym Rolling",
            type = "BINARY",
            frequency = "TIMES_WEEKLY",
            specificDays = "1:rolling",
            startDate = startMs,
            createdAt = startMs
        )
        val rollingLogs = listOf(
            HabitLog(habitId = 501, date = prevWeekFri.toString(), value = 1f)
        )
        val rollingWeekStats = calculateHabitSuccessStatsForPeriod(
            habit = rollingHabit,
            logs = rollingLogs,
            periodIndex = 0, // Week
            todayStr = wednesday.toString()
        )
        assertEquals(0, rollingWeekStats.restCount)
        assertEquals(0, rollingWeekStats.doneCount)
        assertEquals(0, rollingWeekStats.missedCount)

        // 2. Calendar periodic habit: completed on Monday, unlogged Tuesday & Wednesday
        val calendarHabit = Habit(
            id = 502,
            name = "Meditate Weekly",
            type = "BINARY",
            frequency = "TIMES_WEEKLY",
            specificDays = "1:calendar",
            startDate = startMs,
            createdAt = startMs
        )
        val calendarUnlogged = listOf(
            HabitLog(habitId = 502, date = monday.toString(), value = 1f)
        )
        val calStatsNoRest = calculateOverallSuccessStats(
            allHabits = listOf(rollingHabit, calendarHabit),
            allLogs = rollingLogs + calendarUnlogged,
            periodIndex = 0,
            todayStr = wednesday.toString()
        )
        assertEquals(1, calStatsNoRest.doneCount)
        assertEquals(0, calStatsNoRest.missedCount)
        assertEquals(0, calStatsNoRest.restCount)

        // 3. Explicit Rest log (-3f) SHOULD be counted as Rest
        val calendarWithExplicitRest = calendarUnlogged + HabitLog(
            habitId = 502,
            date = wednesday.minusDays(1).toString(),
            value = -3f
        )
        val calStatsWithRest = calculateHabitSuccessStatsForPeriod(
            habit = calendarHabit,
            logs = calendarWithExplicitRest,
            periodIndex = 0,
            todayStr = wednesday.toString()
        )
        assertEquals(1, calStatsWithRest.doneCount)
        assertEquals(1, calStatsWithRest.restCount)
        assertEquals(0, calStatsWithRest.missedCount)
    }
}
