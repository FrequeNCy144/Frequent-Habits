package com.example

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.ui.HabitsViewModel
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OnboardingCrashAndUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `full onboarding flow traverses all 6 pages without crash`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = HabitsViewModel(app)

        composeTestRule.setContent {
            MyApplicationTheme {
                OnboardingScreen(
                    viewModel = vm,
                    language = "de",
                    onFinish = {}
                )
            }
        }

        // Page 0: Welcome -> Next to Page 1: Personalize
        composeTestRule.mainClock.advanceTimeBy(800)
        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()

        // Page 1: Personalize -> Next to Page 2: Personal Message
        composeTestRule.mainClock.advanceTimeBy(800)
        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()

        // Page 2: Personal Message -> advance animations & click card
        composeTestRule.mainClock.advanceTimeBy(500)
        composeTestRule.onNodeWithTag("onboarding_personal_message_page").assertExists()
        composeTestRule.mainClock.advanceTimeBy(1500)
        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()

        // Page 3: Mode & Presets -> switch modes & presets
        composeTestRule.mainClock.advanceTimeBy(800)
        composeTestRule.onNodeWithTag("onboarding_mode_story").performClick()
        composeTestRule.mainClock.advanceTimeBy(400)
        composeTestRule.onNodeWithTag("onboarding_mode_free").performClick()
        composeTestRule.mainClock.advanceTimeBy(400)
        composeTestRule.onNodeWithTag("onboarding_preset_focused").performClick()
        composeTestRule.mainClock.advanceTimeBy(400)
        composeTestRule.onNodeWithTag("onboarding_preset_locked_in").performClick()
        composeTestRule.mainClock.advanceTimeBy(400)
        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()

        // Page 4: Feature Highlights -> Next to Page 5
        composeTestRule.mainClock.advanceTimeBy(1000)
        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()

        // Page 5: Ready to Start
        composeTestRule.mainClock.advanceTimeBy(1000)
        composeTestRule.onNodeWithTag("onboarding_finish_button").assertExists()
    }
}
