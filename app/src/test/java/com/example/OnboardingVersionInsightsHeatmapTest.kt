package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.Habit
import com.example.ui.HabitsViewModel
import com.example.ui.components.SmartInsightFrontCard
import com.example.ui.screens.stats.OverallActivityHeatmapCard
import com.example.ui.screens.stats.resolveHeatmapEarliestAllowedDate
import com.example.ui.setGameMode
import com.example.ui.setOnboarded
import com.example.ui.theme.HabitCyan
import com.example.ui.theme.MyApplicationTheme
import com.frequent.habits.R
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OnboardingVersionInsightsHeatmapTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `updating user from legacy onboarding sees new onboarding once`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val legacyPrefs = app.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
        legacyPrefs.edit().clear().putBoolean("has_onboarded", true).commit()
        app.getSharedPreferences("habits_settings", Context.MODE_PRIVATE).edit().clear().commit()

        val vm = HabitsViewModel(app)
        assertFalse(vm.hasOnboarded.value)
        assertTrue(vm.hasCompletedInitialOnboarding.value)

        vm.setOnboarded(true)
        assertTrue(vm.hasOnboarded.value)
        assertEquals(
            HabitsViewModel.CURRENT_ONBOARDING_VERSION,
            legacyPrefs.getInt(HabitsViewModel.PREF_ONBOARDING_VERSION, 0)
        )

        val vmAfterRestart = HabitsViewModel(app)
        assertTrue(vmAfterRestart.hasOnboarded.value)
    }

    @Test
    fun `mode cannot be switched during onboarding when habits already exist`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        app.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE).edit().clear()
            .putString("game_mode", "STORY")
            .commit()
        app.getSharedPreferences("habits_settings", Context.MODE_PRIVATE).edit().clear().commit()

        val db = AppDatabase.getDatabase(app)
        db.habitDao().getAllHabitsRaw().forEach { db.habitDao().deleteHabitById(it.id) }
        val insertedId = db.habitDao().insertHabit(
            Habit(
                name = "Meditate",
                frequency = "DAILY",
                startDate = System.currentTimeMillis(),
                createdAt = System.currentTimeMillis()
            )
        ).toInt()

        val vm = HabitsViewModel(app)
        val deadline = System.currentTimeMillis() + 3_000L
        while (vm.allHabits.value.isEmpty() && System.currentTimeMillis() < deadline) {
            kotlinx.coroutines.delay(25)
        }
        assertTrue(vm.allHabits.value.isNotEmpty())

        // Story user with habits cannot switch to FREE during onboarding
        vm.setGameMode("FREE", allowFromOnboarding = true)
        assertEquals("STORY", vm.gameMode.value)

        // FREE user with habits cannot switch to STORY during onboarding
        app.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE).edit()
            .putString("game_mode", "FREE")
            .commit()
        val vmFree = HabitsViewModel(app)
        val deadlineFree = System.currentTimeMillis() + 3_000L
        while (vmFree.allHabits.value.isEmpty() && System.currentTimeMillis() < deadlineFree) {
            kotlinx.coroutines.delay(25)
        }
        vmFree.setGameMode("STORY", allowFromOnboarding = true)
        assertEquals("FREE", vmFree.gameMode.value)

        db.habitDao().deleteHabitById(insertedId)
    }

    @Test
    fun `smart insight card does not show numeric stack badge next to checkmark`() {
        val insight = SmartInsight(
            type = "MILESTONE",
            text = "Great consistency this week!",
            cleanText = "Great consistency this week!",
            iconType = SmartInsightIconType.SPARKLE,
            id = "TEST_INSIGHT",
            priority = 1
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                SmartInsightFrontCard(
                    insight = insight,
                    language = "de",
                    iconPainter = painterResource(id = R.drawable.ic_sparkle),
                    iconColor = HabitCyan,
                    isEInk = false,
                    isLightMode = false,
                    stackTotalCount = 4,
                    isTopCard = true,
                    onCtaClick = null,
                    onDismissClick = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("smart_insight_dismiss_btn").assertExists()
        composeTestRule.onNodeWithTag("smart_insight_stack_badge").assertDoesNotExist()
        composeTestRule.onNodeWithText("+3").assertDoesNotExist()
    }

    @Test
    fun `heatmap earliest allowed date blocks days before first habit`() {
        val today = LocalDate.of(2026, 12, 23)
        val firstHabit = LocalDate.of(2026, 12, 20)

        assertEquals(firstHabit, resolveHeatmapEarliestAllowedDate(firstHabit, today))
        assertEquals(today, resolveHeatmapEarliestAllowedDate(null, today))
        assertEquals(today, resolveHeatmapEarliestAllowedDate(LocalDate.of(2026, 12, 28), today))
    }

    @Test
    fun `heatmap disables cells before first habit date`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = HabitsViewModel(app)

        composeTestRule.setContent {
            MyApplicationTheme {
                OverallActivityHeatmapCard(
                    language = "de",
                    viewModel = vm,
                    todayDateString = "2026-12-23",
                    firstHabitDateStr = "2026-12-20"
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("heatmap_day_2026-12-19").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("heatmap_day_2026-12-20").assertExists()
    }
}
