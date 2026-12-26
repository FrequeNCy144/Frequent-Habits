package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.data.PendingWindowPreferences
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SmartInsightEngineTest {

    private lateinit var context: Context

    private fun millisFor(date: LocalDate): Long =
        date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE).edit().clear().commit()
        PendingWindowPreferences.setWindowDaysForTest(1)
    }

    @After
    fun tearDown() {
        PendingWindowPreferences.setWindowDaysForTest(PendingWindowPreferences.DEFAULT_WINDOW_DAYS)
    }

    @Test
    fun ordinaryQuietDay_producesZeroRegularInsights() {
        val today = LocalDate.of(2026, 6, 18) // mid-month, no scheduled review
        val start = today.minusDays(19)
        val habit = Habit(
            id = 1,
            name = "Lesen",
            frequency = "DAILY",
            startDate = millisFor(start),
            createdAt = millisFor(start)
        )
        // Steady 4 completions last week + 4 this week + 4 before = 12 total (no milestone, no streak >= 3, no surge)
        val completedOffsets = listOf(0L, 2L, 4L, 6L, 7L, 9L, 11L, 13L, 14L, 16L, 18L)
        val logs = (0L..19L).map { off ->
            HabitLog(
                habitId = 1,
                date = today.minusDays(off).toString(),
                value = if (off in completedOffsets) 1f else -1f
            )
        }

        val insights = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = listOf(habit),
            allLogs = logs,
            language = "de",
            todayDateString = today.toString(),
            currentStreak = 1,
            longestStreak = 2,
            completionRate = 55,
            checkCooldowns = true
        )

        assertTrue("Expected zero filler insights on a quiet day, got: ${insights.map { it.type }}", insights.isEmpty())
    }

    @Test
    fun totalCompletionsMilestone_triggersOnceAndNextMilestoneStillTriggers() {
        val today = LocalDate.of(2026, 6, 20)
        val start = today.minusDays(30)
        val h1 = Habit(id = 1, name = "A", startDate = millisFor(start), createdAt = millisFor(start))
        val h2 = Habit(id = 2, name = "B", startDate = millisFor(start), createdAt = millisFor(start))

        // 25 completions each = 50 total, crossing 50 today
        val logs = mutableListOf<HabitLog>()
        for (i in 0L until 25L) {
            logs.add(HabitLog(habitId = 1, date = today.minusDays(i).toString(), value = 1f))
            logs.add(HabitLog(habitId = 2, date = today.minusDays(i).toString(), value = 1f))
        }

        val insights = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = listOf(h1, h2),
            allLogs = logs,
            language = "de",
            todayDateString = today.toString(),
            checkCooldowns = true
        )
        val milestone = insights.find { it.type == "TOTAL_COMPLETIONS" }
        assertTrue("Expected TOTAL_COMPLETIONS 50 milestone", milestone != null && milestone.id == "TOTAL_COMPLETIONS_50")

        // Dismiss the 50 milestone -> stays dismissed permanently
        SmartInsightEngine.dismissInsight(context, milestone!!, today.toString())
        assertTrue(SmartInsightEngine.isInsightDismissed(context, milestone, today.toString()))
        assertTrue(SmartInsightEngine.isInsightDismissed(context, milestone, today.plusDays(1).toString()))

        val nextDayLogs = logs + HabitLog(habitId = 1, date = today.plusDays(1).toString(), value = 1f)
        val nextDayInsights = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = listOf(h1, h2),
            allLogs = nextDayLogs,
            language = "de",
            todayDateString = today.plusDays(1).toString(),
            checkCooldowns = true
        )
        assertTrue(nextDayInsights.none { it.id == "TOTAL_COMPLETIONS_50" })
    }

    @Test
    fun numericMilestone_triggersAt100KmAndRespectsUnitScale() {
        val today = LocalDate.of(2026, 6, 20)
        val start = today.minusDays(25)
        val running = Habit(
            id = 10,
            name = "Laufen",
            type = "NUMBER",
            unit = "km",
            targetValue = 5f,
            startDate = millisFor(start),
            createdAt = millisFor(start)
        )
        // 20 days * 5 km = 100 km crossed today!
        val logs = (0L until 20L).map { off ->
            HabitLog(habitId = 10, date = today.minusDays(off).toString(), value = 5f)
        }

        val insights = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = listOf(running),
            allLogs = logs,
            language = "de",
            todayDateString = today.toString(),
            checkCooldowns = false
        )
        val numInsight = insights.find { it.type == "NUMERIC_MILESTONE" }
        assertTrue("Expected 100 km numeric milestone", numInsight != null && numInsight.id == "NUMERIC_MILESTONE_10_100")
        assertTrue(numInsight!!.cleanText.contains("100 km"))
    }

    @Test
    fun weekdayRateComparison_ignoresUnscheduledDaysForSpecificDayHabits() {
        val today = LocalDate.of(2026, 6, 21) // Sunday
        val start = today.minusDays(60)
        // Scheduled ONLY on Mon, Wed, Fri
        val mwfHabit = Habit(
            id = 20,
            name = "Krafttraining",
            frequency = "SPECIFIC",
            specificDays = "week:1,3,5",
            startDate = millisFor(start),
            createdAt = millisFor(start)
        )
        // Completed 100% of every scheduled Mon/Wed/Fri!
        val logs = (0L..60L).mapNotNull { off ->
            val d = today.minusDays(off)
            if (d.dayOfWeek in setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)) {
                HabitLog(habitId = 20, date = d.toString(), value = 1f)
            } else null
        }

        val insights = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = listOf(mwfHabit),
            allLogs = logs,
            language = "de",
            todayDateString = today.toString(),
            checkCooldowns = false
        )
        assertTrue("Should NOT flag unscheduled days as weakest weekday", insights.none { it.type == "LEAST_ACTIVE_DAY" })
        assertTrue("Should NOT flag weekday disparity when all scheduled days are 100%", insights.none { it.type == "MOST_ACTIVE_DAY" })
        assertTrue("Should NOT emit weekend vs weekday without weekend samples", insights.none { it.type == "WEEKEND_VS_WEEKDAY" })
    }

    @Test
    fun monthOverMonth_doesNotCompareDay2AgainstFullLastMonth() {
        val day2 = LocalDate.of(2026, 7, 2)
        val start = LocalDate.of(2026, 5, 1)
        val habit = Habit(id = 30, name = "Journal", startDate = millisFor(start), createdAt = millisFor(start))
        val logs = mutableListOf<HabitLog>()
        // 25 completions in June, 1 completion on July 1
        for (d in 1..25) {
            logs.add(HabitLog(habitId = 30, date = LocalDate.of(2026, 6, d).toString(), value = 1f))
        }
        logs.add(HabitLog(habitId = 30, date = LocalDate.of(2026, 7, 1).toString(), value = 1f))

        val insights = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = listOf(habit),
            allLogs = logs,
            language = "de",
            todayDateString = day2.toString(),
            checkCooldowns = false
        )
        assertTrue(insights.none { it.type == "MONTH_OVER_MONTH" || it.type == "BEAT_LAST_MONTH" })
    }

    @Test
    fun beatLastMonthEarly_triggersWhenCurrentMonthExceedsPreviousTotal() {
        val midMonth = LocalDate.of(2026, 7, 20)
        val start = LocalDate.of(2026, 5, 1)
        val h1 = Habit(id = 31, name = "Meditation", startDate = millisFor(start), createdAt = millisFor(start))
        val logs = mutableListOf<HabitLog>()
        // 11 completions in all of June
        for (d in 1..11) {
            logs.add(HabitLog(habitId = 31, date = LocalDate.of(2026, 6, d).toString(), value = 1f))
        }
        // 15 completions by July 20 -> already beat June's entire total!
        for (d in 1..15) {
            logs.add(HabitLog(habitId = 31, date = LocalDate.of(2026, 7, d).toString(), value = 1f))
        }

        val insights = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = listOf(h1),
            allLogs = logs,
            language = "de",
            todayDateString = midMonth.toString(),
            checkCooldowns = false
        )
        assertTrue(insights.any { it.type == "BEAT_LAST_MONTH" && it.id == "BEAT_LAST_MONTH_2026_7" })
    }

    @Test
    fun comebackInsight_triggersAfterDrySpellAndTwoStraightSuccesses() {
        val today = LocalDate.of(2026, 6, 20)
        val start = today.minusDays(25)
        val habit = Habit(id = 40, name = "Dehnen", startDate = millisFor(start), createdAt = millisFor(start))
        val logs = mutableListOf<HabitLog>()
        // Older completions (days 10..18 ago) to unlock 7-day rule
        for (off in 10L..18L) {
            logs.add(HabitLog(habitId = 40, date = today.minusDays(off).toString(), value = 1f))
        }
        // 6 missed days (2..7 days ago)
        for (off in 2L..7L) {
            logs.add(HabitLog(habitId = 40, date = today.minusDays(off).toString(), value = -1f))
        }
        // Fresh 2-day comeback (yesterday + today)
        logs.add(HabitLog(habitId = 40, date = today.minusDays(1).toString(), value = 1f))
        logs.add(HabitLog(habitId = 40, date = today.toString(), value = 1f))

        val insights = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = listOf(habit),
            allLogs = logs,
            language = "de",
            todayDateString = today.toString(),
            checkCooldowns = false
        )
        val comeback = insights.find { it.type == "COMEBACK" }
        assertTrue("Expected COMEBACK insight after dry spell", comeback != null)
        assertTrue(comeback!!.cleanText.contains("Dehnen"))
    }

    @Test
    fun habitSynergy_detectsStrongRealCorrelation() {
        val today = LocalDate.of(2026, 6, 25)
        val start = today.minusDays(40)
        val anchor = Habit(id = 50, name = "Früh aufstehen", startDate = millisFor(start), createdAt = millisFor(start))
        val target = Habit(id = 51, name = "Sport", startDate = millisFor(start), createdAt = millisFor(start))
        val logs = mutableListOf<HabitLog>()

        // 24 evaluated days: 14 where anchor succeeds (13/14 target succeeds = 93%), 10 where anchor fails (2/10 target succeeds = 20%)
        for (i in 1..24) {
            val d = today.minusDays(i.toLong()).toString()
            val anchorOk = i <= 14
            val targetOk = if (anchorOk) i <= 13 else i >= 23
            logs.add(HabitLog(habitId = 50, date = d, value = if (anchorOk) 1f else -1f))
            logs.add(HabitLog(habitId = 51, date = d, value = if (targetOk) 1f else -1f))
        }

        val insights = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = listOf(anchor, target),
            allLogs = logs,
            language = "de",
            todayDateString = today.toString(),
            checkCooldowns = false
        )
        val synergy = insights.find { it.type == "HABIT_SYNERGY" }
        assertTrue("Expected HABIT_SYNERGY insight", synergy != null)
        assertTrue(synergy!!.cleanText.contains("Früh aufstehen") && synergy.cleanText.contains("Sport"))
    }

    @Test
    fun stackPriorityAndPerInsightDismiss_revealsNextCardWithoutHidingRest() {
        val jan3 = LocalDate.of(2027, 1, 3)
        val start = LocalDate.of(2026, 12, 1)
        val habit = Habit(id = 60, name = "Wasser", startDate = millisFor(start), createdAt = millisFor(start))
        val logs = (1..25).map { d ->
            HabitLog(habitId = 60, date = LocalDate.of(2026, 12, d).toString(), value = 1f)
        }

        val raw = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = listOf(habit),
            allLogs = logs,
            language = "de",
            todayDateString = jan3.toString(),
            currentStreak = 7,
            longestStreak = 7,
            checkCooldowns = true,
            pendingCatchUpCount = 2,
            pendingCatchUpDaysCount = 1,
            pendingMinDaysUntilExpiry = 1,
            includeCatchUpInsight = true
        )
        val queue = SmartInsightEngine.prioritizeInsights(raw, jan3.toString())

        // Both yearly and monthly review stack independently on Jan 3, followed by Catch-Up, followed by 7-day streak milestone
        assertTrue(queue.size >= 4)
        assertEquals("REVIEW_yearly_2026", queue[0].id)
        assertEquals("REVIEW_monthly_2026_12", queue[1].id)
        assertEquals("CATCH_UP_PENDING", queue[2].id)
        assertEquals("PERFECT_DAYS_STREAK_7", queue[3].id)

        // Dismiss top card only -> remaining 3 stay visible!
        SmartInsightEngine.dismissInsight(context, queue[0], jan3.toString())
        val afterFirstDismiss = queue.filterNot { SmartInsightEngine.isInsightDismissed(context, it, jan3.toString()) }
        assertEquals("REVIEW_monthly_2026_12", afterFirstDismiss.first().id)
        assertEquals(queue.size - 1, afterFirstDismiss.size)

        // Dismiss Catch-Up for today -> gone today, returns tomorrow if still expiring!
        SmartInsightEngine.dismissInsight(context, queue[2], jan3.toString())
        assertTrue(SmartInsightEngine.isInsightDismissed(context, queue[2], jan3.toString()))
        assertFalse(SmartInsightEngine.isInsightDismissed(context, queue[2], jan3.plusDays(1).toString()))
    }

    @Test
    fun habitStreak66Days_emitsSpecialFormationMessageAndDoesNotBlockHigherMilestone() {
        val today = LocalDate.of(2026, 8, 10)
        val start = today.minusDays(70)
        val habit = Habit(id = 70, name = "Meditation", startDate = millisFor(start), createdAt = millisFor(start))
        val logs = (0L until 66L).map { off ->
            HabitLog(habitId = 70, date = today.minusDays(off).toString(), value = 1f)
        }

        val insights = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = listOf(habit),
            allLogs = logs,
            language = "de",
            todayDateString = today.toString(),
            checkCooldowns = true
        )
        val streak66 = insights.find { it.type == "HABIT_STREAK_MILESTONE" }
        assertTrue("Expected 66-day streak milestone", streak66 != null && streak66.id == "HABIT_STREAK_70_66")
        assertTrue(streak66!!.cleanText.contains("66"))

        // Dismissing 66-day milestone keeps it hidden next day if still at 66
        SmartInsightEngine.dismissInsight(context, streak66, today.toString())
        assertTrue(SmartInsightEngine.isInsightDismissed(context, streak66, today.plusDays(1).toString()))

        // Reaching 75 days 9 days later is a distinct milestone id and STILL triggers!
        val day75 = today.plusDays(9)
        val logs75 = (0L until 75L).map { off ->
            HabitLog(habitId = 70, date = day75.minusDays(off).toString(), value = 1f)
        }
        val insights75 = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = listOf(habit),
            allLogs = logs75,
            language = "de",
            todayDateString = day75.toString(),
            checkCooldowns = true
        )
        assertTrue(insights75.any { it.id == "HABIT_STREAK_70_75" })
    }
}
