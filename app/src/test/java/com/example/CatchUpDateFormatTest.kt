package com.example

import com.example.ui.dialogs.formatCatchUpDate
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CatchUpDateFormatTest {

    @Test
    fun formatCatchUpDate_showsExactDateAndRelativeInParentheses_forAllFiveLanguages() {
        val today = LocalDate.of(2026, 12, 12)
        val twoDaysAgo = "2026-12-10"
        val yesterday = "2026-12-11"

        val deTwoDays = formatCatchUpDate(twoDaysAgo, today, "de")
        assertTrue("Expected exact date + '(vor 2 Tagen)' in '$deTwoDays'", deTwoDays.contains("10.") && deTwoDays.contains("(vor 2 Tagen)"))

        val enTwoDays = formatCatchUpDate(twoDaysAgo, today, "en")
        assertTrue("Expected exact date + '(2 days ago)' in '$enTwoDays'", enTwoDays.contains("10") && enTwoDays.contains("2026") && enTwoDays.contains("(2 days ago)"))

        val frYesterday = formatCatchUpDate(yesterday, today, "fr")
        assertTrue("Expected exact date + '(Hier)' in '$frYesterday'", frYesterday.contains("11") && frYesterday.contains("(Hier)"))

        val kaTwoDays = formatCatchUpDate(twoDaysAgo, today, "ka")
        assertTrue("Expected exact date + '(2 დღის წინ)' in '$kaTwoDays'", kaTwoDays.contains("10") && kaTwoDays.contains("(2 დღის წინ)"))

        val zhTwoDays = formatCatchUpDate(twoDaysAgo, today, "zh")
        assertTrue("Expected exact date + '(2天前)' in '$zhTwoDays'", zhTwoDays.contains("2026年12月10日") && zhTwoDays.contains("(2天前)"))

        val ruTwoDays = formatCatchUpDate(twoDaysAgo, today, "ru")
        assertTrue("Expected exact date + '(2 дня назад)' in '$ruTwoDays'", ruTwoDays.contains("10") && ruTwoDays.contains("2026") && ruTwoDays.contains("(2 дня назад)"))
    }
}
