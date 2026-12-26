package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.FrequencyDisciplinePreferences
import com.example.data.FrequencyDisciplineSettings
import com.example.data.FrequencyPreset
import com.example.data.PauseMode
import com.example.data.PendingWindowPreferences
import com.example.data.isSick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FrequencyDisciplineAndPauseCreditsTest {

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        PendingWindowPreferences.reload(context)
        FrequencyDisciplinePreferences.reload(context)
    }

    @Test
    fun presetApplicationSetsAllDefaultsAccurately() {
        FrequencyDisciplinePreferences.applyPreset(context, FrequencyPreset.HARMONIC)
        var s = FrequencyDisciplinePreferences.currentSettings()
        assertEquals(14, s.pendingWindowDays)
        assertEquals(14, PendingWindowPreferences.currentWindowDays())
        assertTrue(s.defaultCarryOverEnabled)
        assertEquals(PauseMode.FREE, s.pauseMode)
        assertTrue(s.minimalViablePromptEnabled)
        assertEquals(75, s.defaultChallengeSuccessRate)
        assertFalse(s.requireWhyOnCreate)
        assertEquals(6, s.tooManyHabitsThreshold)
        assertFalse(s.defaultChallengeModeEnabled)
        assertEquals(FrequencyPreset.HARMONIC, s.resolvedPreset)
        assertEquals("Harmonic", s.displayPresetName())

        FrequencyDisciplinePreferences.applyPreset(context, FrequencyPreset.FOCUSED)
        s = FrequencyDisciplinePreferences.currentSettings()
        assertEquals(7, s.pendingWindowDays)
        assertFalse(s.defaultCarryOverEnabled)
        assertEquals(PauseMode.EARNED, s.pauseMode)
        assertEquals(5, s.pauseDaysPerCredit)
        assertEquals(3, s.pauseMaxCredits)
        assertTrue(s.minimalViablePromptEnabled)
        assertEquals(85, s.defaultChallengeSuccessRate)
        assertFalse(s.requireWhyOnCreate)
        assertEquals(5, s.tooManyHabitsThreshold)
        assertFalse(s.defaultChallengeModeEnabled)
        assertEquals(FrequencyPreset.FOCUSED, s.resolvedPreset)
        assertEquals("Focused", s.displayPresetName())

        FrequencyDisciplinePreferences.applyPreset(context, FrequencyPreset.LOCKED_IN)
        s = FrequencyDisciplinePreferences.currentSettings()
        assertEquals(1, s.pendingWindowDays)
        assertEquals(1, PendingWindowPreferences.currentWindowDays())
        assertFalse(s.defaultCarryOverEnabled)
        assertEquals(PauseMode.EARNED, s.pauseMode)
        assertEquals(7, s.pauseDaysPerCredit)
        assertEquals(3, s.pauseMaxCredits)
        assertFalse(s.minimalViablePromptEnabled)
        assertEquals(95, s.defaultChallengeSuccessRate)
        assertTrue(s.requireWhyOnCreate)
        assertEquals(3, s.tooManyHabitsThreshold)
        assertTrue(s.defaultChallengeModeEnabled)
        assertEquals(FrequencyPreset.LOCKED_IN, s.resolvedPreset)
        assertEquals("Locked-In", s.displayPresetName())
    }

    @Test
    fun overridingAnySingleSettingFlipsPresetToCustom() {
        // Pending window override
        FrequencyDisciplinePreferences.applyPreset(context, FrequencyPreset.FOCUSED)
        PendingWindowPreferences.setWindowDays(context, 10)
        FrequencyDisciplinePreferences.syncPendingWindowDays(context, 10)
        assertEquals(FrequencyPreset.CUSTOM, FrequencyDisciplinePreferences.currentSettings().resolvedPreset)

        // Carry-over override
        FrequencyDisciplinePreferences.applyPreset(context, FrequencyPreset.FOCUSED)
        FrequencyDisciplinePreferences.setDefaultCarryOverEnabled(context, true)
        assertEquals(FrequencyPreset.CUSTOM, FrequencyDisciplinePreferences.currentSettings().resolvedPreset)

        // Pause mode override (unlimited toggle)
        FrequencyDisciplinePreferences.applyPreset(context, FrequencyPreset.FOCUSED)
        FrequencyDisciplinePreferences.setPauseMode(context, PauseMode.FREE)
        assertEquals(FrequencyPreset.CUSTOM, FrequencyDisciplinePreferences.currentSettings().resolvedPreset)

        // Pause rhythm override
        FrequencyDisciplinePreferences.applyPreset(context, FrequencyPreset.FOCUSED)
        FrequencyDisciplinePreferences.setPauseDaysPerCredit(context, 3)
        assertEquals(FrequencyPreset.CUSTOM, FrequencyDisciplinePreferences.currentSettings().resolvedPreset)

        // Pause max override
        FrequencyDisciplinePreferences.applyPreset(context, FrequencyPreset.FOCUSED)
        FrequencyDisciplinePreferences.setPauseMaxCredits(context, 5)
        assertEquals(FrequencyPreset.CUSTOM, FrequencyDisciplinePreferences.currentSettings().resolvedPreset)

        // Minimal viable prompt override
        FrequencyDisciplinePreferences.applyPreset(context, FrequencyPreset.FOCUSED)
        FrequencyDisciplinePreferences.setMinimalViablePromptEnabled(context, false)
        assertEquals(FrequencyPreset.CUSTOM, FrequencyDisciplinePreferences.currentSettings().resolvedPreset)

        // Challenge success rate override
        FrequencyDisciplinePreferences.applyPreset(context, FrequencyPreset.FOCUSED)
        FrequencyDisciplinePreferences.setDefaultChallengeSuccessRate(context, 95)
        assertEquals(FrequencyPreset.CUSTOM, FrequencyDisciplinePreferences.currentSettings().resolvedPreset)

        // Require Why override
        FrequencyDisciplinePreferences.applyPreset(context, FrequencyPreset.FOCUSED)
        FrequencyDisciplinePreferences.setRequireWhyOnCreate(context, true)
        assertEquals(FrequencyPreset.CUSTOM, FrequencyDisciplinePreferences.currentSettings().resolvedPreset)
    }

    @Test
    fun customPresetSelectionAndNamePersistProperly() {
        FrequencyDisciplinePreferences.applyPreset(context, FrequencyPreset.FOCUSED)
        FrequencyDisciplinePreferences.selectCustomPreset(context)
        assertEquals(FrequencyPreset.CUSTOM, FrequencyDisciplinePreferences.currentSettings().resolvedPreset)
        assertEquals("Custom", FrequencyDisciplinePreferences.currentSettings().displayPresetName())

        FrequencyDisciplinePreferences.setCustomPresetName(context, "  Mein Flow\nModus ")
        FrequencyDisciplinePreferences.reload(context)
        val reloaded = FrequencyDisciplinePreferences.currentSettings()
        assertEquals(FrequencyPreset.CUSTOM, reloaded.resolvedPreset)
        assertEquals("Mein Flow Modus", reloaded.displayPresetName())
    }

    @Test
    fun earnedPauseCreditsScaleAndCapAccordingToConfig() {
        val base = FrequencyDisciplineSettings(
            pauseMode = PauseMode.EARNED,
            pauseDaysPerCredit = 5,
            pauseMaxCredits = 3
        )

        assertEquals(0, FrequencyDisciplinePreferences.calculatePauseCreditState(base, 0).availableCredits)
        assertEquals(4, FrequencyDisciplinePreferences.calculatePauseCreditState(base, 4).progressDaysInCycle)
        assertEquals(1, FrequencyDisciplinePreferences.calculatePauseCreditState(base, 4).daysUntilNextCredit)

        assertEquals(1, FrequencyDisciplinePreferences.calculatePauseCreditState(base, 5).availableCredits)
        assertEquals("1/3", FrequencyDisciplinePreferences.calculatePauseCreditState(base, 5).badgeText)
        assertEquals(2, FrequencyDisciplinePreferences.calculatePauseCreditState(base, 10).availableCredits)
        assertEquals(3, FrequencyDisciplinePreferences.calculatePauseCreditState(base, 15).availableCredits)
        assertEquals(3, FrequencyDisciplinePreferences.calculatePauseCreditState(base, 25).availableCredits)

        val locked = FrequencyDisciplineSettings(
            pauseMode = PauseMode.EARNED,
            pauseDaysPerCredit = 7,
            pauseMaxCredits = 3
        )
        assertEquals(0, FrequencyDisciplinePreferences.calculatePauseCreditState(locked, 6).availableCredits)
        assertEquals(1, FrequencyDisciplinePreferences.calculatePauseCreditState(locked, 7).availableCredits)
        assertEquals(2, FrequencyDisciplinePreferences.calculatePauseCreditState(locked, 14).availableCredits)
        assertEquals(3, FrequencyDisciplinePreferences.calculatePauseCreditState(locked, 21).availableCredits)
    }

    @Test
    fun perHabitPauseCreditsChargeAndRefundIndependently() {
        FrequencyDisciplinePreferences.applyPreset(context, FrequencyPreset.FOCUSED) // 5 days = 1 credit, max 3

        // Streak 4 -> 0 credits
        assertFalse(FrequencyDisciplinePreferences.consumePauseForHabit(context, "2026-12-10", 1, 4))

        // Streak 10 -> 2 credits earned
        FrequencyDisciplinePreferences.syncPerfectStreak(context, 10)
        assertEquals(2, FrequencyDisciplinePreferences.currentSettings().bankedEarnedPauses)

        // Pausing habit 1 consumes 1 credit
        assertTrue(FrequencyDisciplinePreferences.consumePauseForHabit(context, "2026-12-10", 1, 10))
        assertEquals(1, FrequencyDisciplinePreferences.currentSettings().bankedEarnedPauses)

        // Re-pausing habit 1 on same date is idempotent
        assertTrue(FrequencyDisciplinePreferences.consumePauseForHabit(context, "2026-12-10", 1, 10))
        assertEquals(1, FrequencyDisciplinePreferences.currentSettings().bankedEarnedPauses)

        // Pausing habit 2 on same date consumes the 2nd credit
        assertTrue(FrequencyDisciplinePreferences.consumePauseForHabit(context, "2026-12-10", 2, 10))
        assertEquals(0, FrequencyDisciplinePreferences.currentSettings().bankedEarnedPauses)

        // Pausing habit 3 fails with 0 remaining credits
        assertFalse(FrequencyDisciplinePreferences.consumePauseForHabit(context, "2026-12-10", 3, 10))

        // Refunding habit 1 returns 1 credit while habit 2 stays charged
        FrequencyDisciplinePreferences.refundPauseForHabit(context, "2026-12-10", 1)
        assertEquals(1, FrequencyDisciplinePreferences.currentSettings().bankedEarnedPauses)
        val stateAfterRefund = FrequencyDisciplinePreferences.calculatePauseCreditState(
            FrequencyDisciplinePreferences.currentSettings(),
            10
        )
        assertTrue(stateAfterRefund.isHabitCharged("2026-12-10", 2))
        assertFalse(stateAfterRefund.isHabitCharged("2026-12-10", 1))
        assertEquals(2, stateAfterRefund.creditsNeededForHabits("2026-12-10", listOf(1, 3)))
        assertFalse(stateAfterRefund.canPauseHabits("2026-12-10", listOf(1, 3)))

        // Atomic bulk consume fails without partial deduction if insufficient credits
        assertFalse(FrequencyDisciplinePreferences.consumePausesForHabits(context, "2026-12-10", listOf(1, 3), 10))
        assertEquals(1, FrequencyDisciplinePreferences.currentSettings().bankedEarnedPauses)

        // Atomic bulk consume succeeds for 1 habit
        assertTrue(FrequencyDisciplinePreferences.consumePausesForHabits(context, "2026-12-10", listOf(3), 10))
        assertEquals(0, FrequencyDisciplinePreferences.currentSettings().bankedEarnedPauses)
    }

    @Test
    fun freeModeShowsInfinityAndAlwaysAllowsPausing() {
        FrequencyDisciplinePreferences.applyPreset(context, FrequencyPreset.HARMONIC)
        assertTrue(FrequencyDisciplinePreferences.consumePauseForHabit(context, "2026-12-10", 1, 0))
        val state = FrequencyDisciplinePreferences.calculatePauseCreditState(
            FrequencyDisciplinePreferences.currentSettings(),
            0
        )
        assertTrue(state.isUnlimited)
        assertEquals("∞", state.badgeText)
        assertTrue(state.canPauseHabit("2026-12-10", 99))
        assertTrue(state.canPauseHabits("2026-12-10", listOf(1, 2, 3, 4, 5)))
        assertEquals(0, state.creditsNeededForHabits("2026-12-10", listOf(1, 2, 3)))
    }

    @Test
    fun sickDayExcusesDailyHabitDistinctFromPeriodicMoonRest() {
        val dec1Millis = java.time.LocalDate.of(2026, 12, 1)
            .atStartOfDay(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val dailyHabit = com.example.data.Habit(
            id = 1,
            name = "Lesen",
            icon = "book",
            color = "blue",
            type = "BINARY",
            frequency = "DAILY",
            startDate = dec1Millis,
            createdAt = dec1Millis
        )
        val sickLog = com.example.data.HabitLog(
            habitId = 1,
            date = "2026-12-10",
            value = com.example.data.SICK_LOG_VALUE,
            isPaused = true
        )
        val moonRestLog = com.example.data.HabitLog(
            habitId = 1,
            date = "2026-12-10",
            value = -3f,
            isPaused = false
        )

        assertTrue(sickLog.isSick)
        assertFalse(moonRestLog.isSick)
        assertEquals(
            "PAUSED",
            com.example.data.getLogStatus(dailyHabit, sickLog, "2026-12-10", "2026-12-01", "2026-12-10")
        )
        // Moon (-3f) is NOT rest on daily habits — it stays PENDING
        assertEquals(
            "PENDING",
            com.example.data.getLogStatus(dailyHabit, moonRestLog, "2026-12-10", "2026-12-01", "2026-12-10")
        )
    }

    @Test
    fun applyCustomSettingsStoresNameAndAllCustomRulesAtomically() {
        FrequencyDisciplinePreferences.applyCustomSettings(
            context = context,
            customName = "  Mein Fokus\nPlan ",
            pendingWindowDays = 12,
            defaultCarryOverEnabled = true,
            minimalViablePromptEnabled = false,
            defaultChallengeSuccessRate = 75,
            requireWhyOnCreate = true,
            pauseMode = PauseMode.EARNED,
            pauseDaysPerCredit = 3,
            pauseMaxCredits = 5,
            tooManyHabitsThreshold = 8,
            defaultChallengeModeEnabled = true
        )
        FrequencyDisciplinePreferences.reload(context)
        val settings = FrequencyDisciplinePreferences.currentSettings()
        assertEquals(FrequencyPreset.CUSTOM, settings.resolvedPreset)
        assertEquals("Mein Fokus Plan", settings.displayPresetName())
        assertEquals(12, settings.pendingWindowDays)
        assertEquals(12, PendingWindowPreferences.currentWindowDays())
        assertTrue(settings.defaultCarryOverEnabled)
        assertFalse(settings.minimalViablePromptEnabled)
        assertEquals(75, settings.defaultChallengeSuccessRate)
        assertTrue(settings.requireWhyOnCreate)
        assertEquals(PauseMode.EARNED, settings.pauseMode)
        assertEquals(3, settings.pauseDaysPerCredit)
        assertEquals(5, settings.pauseMaxCredits)
        assertEquals(8, settings.tooManyHabitsThreshold)
        assertTrue(settings.defaultChallengeModeEnabled)
    }

    @Test
    fun switchingPresetsPreservesSavedCustomSnapshotAcrossReload() {
        FrequencyDisciplinePreferences.applyCustomSettings(
            context = context,
            customName = "Deep Focus",
            pendingWindowDays = 9,
            defaultCarryOverEnabled = true,
            pauseMode = PauseMode.EARNED,
            pauseDaysPerCredit = 10,
            pauseMaxCredits = 2,
            minimalViablePromptEnabled = false,
            defaultChallengeSuccessRate = 95,
            requireWhyOnCreate = true,
            tooManyHabitsThreshold = 4,
            defaultChallengeModeEnabled = true
        )

        // Switch away to Harmonic and reload
        FrequencyDisciplinePreferences.applyPreset(context, FrequencyPreset.HARMONIC)
        FrequencyDisciplinePreferences.reload(context)
        val harmonic = FrequencyDisciplinePreferences.currentSettings()
        assertEquals(FrequencyPreset.HARMONIC, harmonic.resolvedPreset)
        assertEquals(14, harmonic.pendingWindowDays)
        assertEquals(PauseMode.FREE, harmonic.pauseMode)
        assertEquals(6, harmonic.tooManyHabitsThreshold)

        // Switch back to Custom -> saved snapshot should be restored completely
        FrequencyDisciplinePreferences.selectCustomPreset(context)
        FrequencyDisciplinePreferences.reload(context)
        val restored = FrequencyDisciplinePreferences.currentSettings()
        assertEquals(FrequencyPreset.CUSTOM, restored.resolvedPreset)
        assertEquals("Deep Focus", restored.displayPresetName())
        assertEquals(9, restored.pendingWindowDays)
        assertEquals(9, PendingWindowPreferences.currentWindowDays())
        assertTrue(restored.defaultCarryOverEnabled)
        assertEquals(PauseMode.EARNED, restored.pauseMode)
        assertEquals(10, restored.pauseDaysPerCredit)
        assertEquals(2, restored.pauseMaxCredits)
        assertFalse(restored.minimalViablePromptEnabled)
        assertEquals(95, restored.defaultChallengeSuccessRate)
        assertTrue(restored.requireWhyOnCreate)
        assertEquals(4, restored.tooManyHabitsThreshold)
        assertTrue(restored.defaultChallengeModeEnabled)
    }

    @Test
    fun strictOneDayEveningReminderEmitsOnlyWhenEveningAndHabitsOpen() {
        val dec1Millis = java.time.LocalDate.of(2026, 12, 1)
            .atStartOfDay(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val habit = com.example.data.Habit(
            id = 1,
            name = "Deep Work",
            icon = "bolt",
            color = "purple",
            type = "BINARY",
            frequency = "DAILY",
            startDate = dec1Millis,
            createdAt = dec1Millis
        )

        // Daytime or disabled -> no strict same-day insight
        val daytime = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = listOf(habit),
            allLogs = emptyList(),
            language = "de",
            todayDateString = "2026-12-10",
            pendingCatchUpCount = 0,
            pendingTodayCount = 1,
            allowStrictSameDayCatchUp = false
        )
        assertTrue(daytime.none { it.id == "STRICT_TODAY_REMINDER" })

        // Evening with 0 open habits -> no strict same-day insight
        val allDone = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = listOf(habit),
            allLogs = emptyList(),
            language = "de",
            todayDateString = "2026-12-10",
            pendingCatchUpCount = 0,
            pendingTodayCount = 0,
            allowStrictSameDayCatchUp = true
        )
        assertTrue(allDone.none { it.id == "STRICT_TODAY_REMINDER" })

        // Evening with 1+ open habits -> emits STRICT_TODAY_REMINDER even before 7-day unlock
        val evening = SmartInsightEngine.generateInsights(
            context = context,
            allHabits = listOf(habit),
            allLogs = emptyList(),
            language = "de",
            todayDateString = "2026-12-10",
            pendingCatchUpCount = 0,
            pendingTodayCount = 2,
            allowStrictSameDayCatchUp = true
        )
        val reminder = evening.firstOrNull { it.id == "STRICT_TODAY_REMINDER" }
        assertTrue(reminder != null)
        assertTrue(reminder!!.isCatchUpPrompt)
        assertTrue(reminder.cleanText.contains("2 Gewohnheiten"))
    }
}
