package com.example

import com.example.ui.screens.stats.resolveHeatmapEarliestAllowedDate
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class HeatmapEarliestDateTest {

    @Test
    fun `heatmap earliest allowed date blocks days before first habit`() {
        val today = LocalDate.of(2026, 12, 23)
        val firstHabit = LocalDate.of(2026, 12, 20)

        assertEquals(firstHabit, resolveHeatmapEarliestAllowedDate(firstHabit, today))
        assertEquals(today, resolveHeatmapEarliestAllowedDate(null, today))
        assertEquals(today, resolveHeatmapEarliestAllowedDate(LocalDate.of(2026, 12, 28), today))
        assertEquals(
            LocalDate.of(2000, 1, 1),
            resolveHeatmapEarliestAllowedDate(LocalDate.of(1995, 5, 10), today)
        )
    }
}
