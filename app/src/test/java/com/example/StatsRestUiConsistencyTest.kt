package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.example.ui.screens.stats.CalendarDayCell
import com.example.ui.screens.stats.SuccessRateCard
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class StatsRestUiConsistencyTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `SuccessRateCard hides Ruhetag tile for daily habits when showRest is false`() {
        composeTestRule.setContent {
            MyApplicationTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    SuccessRateCard(
                        title = "Erfolgsquote",
                        doneCount = 5,
                        missedCount = 1,
                        skippedCount = 1,
                        restCount = 0,
                        language = "de",
                        infoTitle = "Info",
                        infoExplanation = "Explanation",
                        onInfoClick = { _, _ -> },
                        showRest = false
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Erreicht").assertIsDisplayed()
        composeTestRule.onNodeWithText("Gescheitert").assertIsDisplayed()
        composeTestRule.onNodeWithText("Skipped").assertIsDisplayed()
        composeTestRule.onNodeWithTag("success_rate_rest_tile").assertDoesNotExist()
        composeTestRule.onNodeWithText("Ruhetag").assertDoesNotExist()
    }

    @Test
    fun `SuccessRateCard shows Ruhetag tile for periodic habits when showRest is true`() {
        composeTestRule.setContent {
            MyApplicationTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    SuccessRateCard(
                        title = "Erfolgsquote",
                        doneCount = 3,
                        missedCount = 0,
                        skippedCount = 0,
                        restCount = 2,
                        language = "de",
                        infoTitle = "Info",
                        infoExplanation = "Explanation",
                        onInfoClick = { _, _ -> },
                        showRest = true
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("success_rate_rest_tile").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ruhetag").assertIsDisplayed()
    }

    @Test
    fun `CalendarDayCell for REST renders day number uniformly without moon icon`() {
        composeTestRule.setContent {
            MyApplicationTheme {
                CalendarDayCell(
                    dayNum = "14",
                    status = "REST",
                    habitColor = Color(0xFF8B5CF6)
                )
            }
        }

        composeTestRule.onNodeWithText("14").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Rest day").assertDoesNotExist()
    }
}
