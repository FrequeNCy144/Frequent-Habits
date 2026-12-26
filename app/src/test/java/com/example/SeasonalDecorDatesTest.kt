package com.example

import com.example.ui.components.isChristmasDecorDate
import com.example.ui.components.isNewYearsEveDate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SeasonalDecorDatesTest {

    @Test
    fun christmasDecor_activeDec1ThroughDec30Only() {
        assertTrue(isChristmasDecorDate("2026-12-01"))
        assertTrue(isChristmasDecorDate("2026-12-24"))
        assertTrue(isChristmasDecorDate("2026-12-30"))

        assertFalse(isChristmasDecorDate("2026-11-30"))
        assertFalse(isChristmasDecorDate("2026-12-31"))
        assertFalse(isChristmasDecorDate("2027-01-01"))
        assertFalse(isChristmasDecorDate("2026-04-15"))
    }

    @Test
    fun newYearsEveDecor_activeDec31AndJan1Only() {
        assertTrue(isNewYearsEveDate("2026-12-31"))
        assertTrue(isNewYearsEveDate("2024-12-31"))
        assertTrue(isNewYearsEveDate("2026-01-01"))
        assertTrue(isNewYearsEveDate("2027-01-01"))

        assertFalse(isNewYearsEveDate("2026-12-01"))
        assertFalse(isNewYearsEveDate("2026-12-24"))
        assertFalse(isNewYearsEveDate("2026-12-30"))
        assertFalse(isNewYearsEveDate("2027-01-02"))
        assertFalse(isNewYearsEveDate("2026-04-15"))
    }

    @Test
    fun christmasAndNewYearsEve_areMutuallyExclusiveAcrossFullYear() {
        var date = java.time.LocalDate.of(2026, 1, 1)
        val end = java.time.LocalDate.of(2026, 12, 31)
        var christmasDays = 0
        var nyeDays = 0
        while (!date.isAfter(end)) {
            val dateStr = date.toString()
            val isChristmas = isChristmasDecorDate(dateStr)
            val isNye = isNewYearsEveDate(dateStr)
            assertFalse("Both active on $dateStr", isChristmas && isNye)
            if (isChristmas) christmasDays++
            if (isNye) nyeDays++
            date = date.plusDays(1)
        }
        assertTrue("Expected 30 Christmas days, got $christmasDays", christmasDays == 30)
        assertTrue("Expected 2 New Year days (Jan 1 & Dec 31), got $nyeDays", nyeDays == 2)
    }
}
