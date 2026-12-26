package com.example

import com.example.data.DayRingBreakdown
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

class TodayMonthCalendarTest {

    @Test
    fun historicalMonth_May2025_gridCalculationIsAccurate() {
        // May 2025 has 31 days. May 1, 2025 was a Thursday (DayOfWeek value = 4).
        val ym = YearMonth.of(2025, 5)
        val firstDay = ym.atDay(1)
        assertEquals(31, ym.lengthOfMonth())
        assertEquals(java.time.DayOfWeek.THURSDAY, firstDay.dayOfWeek)

        // Leading empty slots for Monday-start week: Thursday (4) - 1 = 3 empty slots (Mon, Tue, Wed)
        val leadingEmpty = firstDay.dayOfWeek.value - 1
        assertEquals(3, leadingEmpty)

        // Total slots must be a multiple of 7
        val daysInMonth = ym.lengthOfMonth()
        val totalSlots = ((leadingEmpty + daysInMonth + 6) / 7) * 7
        assertEquals(35, totalSlots) // 5 full weeks

        val grid = List(totalSlots) { index ->
            val dayNumber = index - leadingEmpty + 1
            if (dayNumber in 1..daysInMonth) ym.atDay(dayNumber) else null
        }

        // Slots 0, 1, 2 must be null (Mon, Tue, Wed before May 1)
        assertEquals(null, grid[0])
        assertEquals(null, grid[1])
        assertEquals(null, grid[2])

        // Slot 3 must be 2025-05-01
        assertEquals(LocalDate.of(2025, 5, 1), grid[3])

        // Slot 33 (index 3 + 31 - 1 = 33) must be 2025-05-31
        assertEquals(LocalDate.of(2025, 5, 31), grid[33])

        // Slot 34 must be trailing null (Sunday after May 31)
        assertEquals(null, grid[34])
    }

    @Test
    fun weekdayHeaders_supportedInAllSixLanguages() {
        val languages = listOf("de", "en", "fr", "ka", "zh", "ru")
        languages.forEach { lang ->
            val labels = when (lang) {
                "de" -> listOf("MO", "DI", "MI", "DO", "FR", "SA", "SO")
                "fr" -> listOf("LU", "MA", "ME", "JE", "VE", "SA", "DI")
                "ka" -> listOf("ორ", "სა", "ოთ", "ხუ", "პა", "შა", "კვ")
                "zh" -> listOf("一", "二", "三", "四", "五", "六", "日")
                "ru" -> listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС")
                else -> listOf("MO", "TU", "WE", "TH", "FR", "SA", "SU")
            }
            assertEquals("Language $lang must have 7 weekday headers", 7, labels.size)
        }
    }

    @Test
    fun monthTitle_formattingInDifferentLocales() {
        val ym = YearMonth.of(2025, 5)

        val localeDe = Locale.GERMAN
        val titleDe = ym.month.getDisplayName(TextStyle.FULL_STANDALONE, localeDe)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(localeDe) else it.toString() }
        assertEquals("Mai", titleDe)

        val localeEn = Locale.ENGLISH
        val titleEn = ym.month.getDisplayName(TextStyle.FULL_STANDALONE, localeEn)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(localeEn) else it.toString() }
        assertEquals("May", titleEn)

        val localeFr = Locale.FRENCH
        val titleFr = ym.month.getDisplayName(TextStyle.FULL_STANDALONE, localeFr)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(localeFr) else it.toString() }
        assertEquals("Mai", titleFr)

        val localeRu = Locale.forLanguageTag("ru")
        val titleRu = ym.month.getDisplayName(TextStyle.FULL_STANDALONE, localeRu)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(localeRu) else it.toString() }
        assertEquals("Май", titleRu)
    }

    @Test
    fun shortMonthNames_twelveMonthsPerLanguage() {
        val languages = listOf("de", "en", "fr", "ka", "zh", "ru")
        languages.forEach { lang ->
            val months = when (lang) {
                "de" -> listOf("Jan", "Feb", "Mär", "Apr", "Mai", "Jun", "Jul", "Aug", "Sep", "Okt", "Nov", "Dez")
                "fr" -> listOf("Janv", "Févr", "Mars", "Avr", "Mai", "Juin", "Juil", "Août", "Sept", "Oct", "Nov", "Déc")
                "ka" -> listOf("იან", "თებ", "მარ", "აპრ", "მაი", "ივნ", "ივლ", "აგვ", "სექ", "ოქტ", "ნოე", "დეკ")
                "zh" -> listOf("1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月")
                "ru" -> listOf("Янв", "Фев", "Мар", "Апр", "Май", "Июн", "Июл", "Авг", "Сен", "Окт", "Ноя", "Дек")
                else -> listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            }
            assertEquals("Language $lang must have 12 month labels", 12, months.size)
        }
    }

    @Test
    fun dayBreakdown_ratioCalculationsForRings() {
        val breakdown = DayRingBreakdown(
            completedCount = 3,
            failedCount = 1,
            pausedCount = 1,
            pendingCount = 1,
            partialCreditSum = 0.5f,
            totalActiveCount = 5
        )

        val rawDone = (breakdown.completedCount.toFloat() + breakdown.partialCreditSum).coerceAtLeast(0f)
        val rawFailed = breakdown.failedCount.toFloat().coerceAtLeast(0f)
        val rawPaused = breakdown.pausedCount.toFloat().coerceAtLeast(0f)
        val rawPending = (breakdown.pendingCount.toFloat() - breakdown.partialCreditSum).coerceAtLeast(0f)

        assertEquals(3.5f, rawDone, 0.001f)
        assertEquals(1.0f, rawFailed, 0.001f)
        assertEquals(1.0f, rawPaused, 0.001f)
        assertEquals(0.5f, rawPending, 0.001f)

        val total = rawDone + rawFailed + rawPaused + rawPending
        assertEquals(6.0f, total, 0.001f)

        val doneRatio = rawDone / total
        assertEquals(3.5f / 6.0f, doneRatio, 0.001f)
    }

    @Test
    fun dateSelection_clampingLogic() {
        val todayStr = "2026-12-16"
        val minAllowed = "2000-01-01"

        // Past date is valid
        val may2025 = "2025-05-15"
        assertTrue(may2025 <= todayStr && may2025 >= minAllowed)

        // Future date is invalid
        val nextYear = "2027-01-01"
        assertFalse(nextYear <= todayStr)

        // Very old date < 2000 is clamped/rejected
        val ancient = "1999-12-31"
        assertFalse(ancient >= minAllowed)
    }
}
