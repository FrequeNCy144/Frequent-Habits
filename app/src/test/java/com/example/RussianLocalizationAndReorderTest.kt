package com.example

import com.example.data.BackupRestoreValidator
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.data.HabitScheduleExceptionHelper
import com.example.data.HabitUiItem
import com.example.data.PerfectDaysStats
import com.example.data.ProfileStats
import com.example.data.getDayOfWeekNameLocalized
import com.example.data.getMonthNameLocalized
import com.example.data.obsidian.ObsidianDateFormatter
import com.example.ui.HabitIconMapping
import com.example.ui.HabitUiEngine
import com.example.ui.components.getEncouragementText
import com.example.ui.components.getStrengthLabel
import com.example.ui.dialogs.STANDARD_TROPHIES
import com.example.ui.dialogs.formatCatchUpDate
import com.example.ui.screens.profile.FrequencyEngine
import com.example.ui.screens.today.HabitReorderHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.util.Calendar
import java.util.Locale

class RussianLocalizationAndReorderTest {

    private fun containsCyrillic(text: String): Boolean =
        text.any { it in '\u0400'..'\u04FF' }

    @Test
    fun staticTranslations_andContextDisambiguation_workInRussian() {
        assertEquals("Привычки", tr("ru", "Gewohnheiten", "Habits"))
        assertEquals("Настройки", tr("ru", "Einstellungen", "Settings"))
        assertEquals("Отмена", tr("ru", "Abbrechen", "Cancel"))
        assertEquals("Сохранить", tr("ru", "Speichern", "Save"))
        assertEquals("Папка Obsidian не выбрана.", tr("ru", "Kein Obsidian-Ordner ausgewählt.", "No Obsidian folder selected."))

        // Context disambiguation pairs
        assertEquals("Архив", tr("ru", "Archiv", "Archive"))
        assertEquals("В архив", tr("ru", "Archivieren", "Archive"))
        assertEquals("Открыто", tr("ru", "Offen", "Open"))
        assertEquals("Открыть", tr("ru", "Öffnen", "Open"))
        assertEquals("Свой формат", tr("ru", "Eigenes Format", "Custom"))
        assertEquals("Своё значение", tr("ru", "Freier Wert", "Custom"))
        assertEquals("Выполнено", tr("ru", "Erledigt", "Done"))
        assertEquals("Достигнуто", tr("ru", "Erreicht", "Done"))
        assertEquals("Готово", tr("ru", "Fertig", "Done"))
        assertEquals("Оформление приложения", tr("ru", "App-Design", "App Theme"))
        assertEquals("Внешний вид", tr("ru", "Erscheinungsbild", "App Theme"))
    }

    @Test
    fun longConcatenatedExplanations_resolveInRussian() {
        val streaks = tr(
            "ru",
            "Gewohnheits-Streaks belohnen deine Konstanz bei jeder einzelnen Gewohnheit!\n\n" +
                "Je nach deiner längsten Serie aller Zeiten erhältst du diese Abzeichen:\n\n" +
                "• 🪵 Holz-Streak: 7 Tage\n" +
                "• 🥉 Bronze-Streak: 14 Tage\n" +
                "• 🥈 Silber-Streak: 30 Tage\n" +
                "• 🥇 Gold-Streak: 100 Tage\n" +
                "• 💎 Diamant-Streak: 365 Tage\n\n" +
                "Klicke auf die Badges in deiner Gewohnheitskarte, um Details zu sehen!",
            "Habit Streaks reward your consistency on every individual habit!\n\n" +
                "Based on your all-time longest streak, you earn these badges:\n\n" +
                "• 🪵 Wood Streak: 7 days\n" +
                "• 🥉 Bronze Streak: 14 days\n" +
                "• 🥈 Silver Streak: 30 days\n" +
                "• 🥇 Gold Streak: 100 days\n" +
                "• 💎 Diamond Streak: 365 days\n\n" +
                "Tap on the badges in each habit card to see more details!"
        )
        assertTrue(containsCyrillic(streaks))
        assertTrue(streaks.contains("Серии привычек"))

        val storyMode = tr(
            "ru",
            "🎯 Was ist der Story-Modus?",
            "🎯 What is Story Mode?\nStory Mode prevents habit burnout: You begin with limited slots and expand step-by-step as you build lasting consistency.\n\n🔓 Unlocking New Slots:\nComplete 30 active tracking days with a success rate of at least 85%. Once achieved, you permanently unlock another habit slot (+1).\n\n🎮 Free Play:\nWant to track habits without slot limits? You can switch anytime in Settings under 'Appearance' to Free Play."
        )
        assertTrue(containsCyrillic(storyMode))
        assertTrue(storyMode.contains("Сюжетный режим"))
    }

    @Test
    fun dynamicTranslations_andRuPlural_areGrammaticallyCorrect() {
        assertEquals("день", ruPlural(1, "день", "дня", "дней"))
        assertEquals("дня", ruPlural(2, "день", "дня", "дней"))
        assertEquals("дней", ruPlural(5, "день", "дня", "дней"))
        assertEquals("дней", ruPlural(11, "день", "дня", "дней"))
        assertEquals("день", ruPlural(21, "день", "дня", "дней"))

        assertEquals("21 день назад", tr("ru", "vor 21 Tagen", "21 days ago"))
        assertEquals("2 дня назад", tr("ru", "vor 2 Tagen", "2 days ago"))
        assertEquals("5 дней назад", tr("ru", "vor 5 Tagen", "5 days ago"))

        val obsidianOk = tr("ru", "Notiz '2026-12-12.md' erfolgreich aktualisiert.", "Note '2026-12-12.md' updated successfully.")
        assertTrue(obsidianOk.contains("2026-12-12.md") && obsidianOk.contains("успешно обновлена"))

        val obsidianUpToDate = tr("ru", "Notiz 'daily.md' ist bereits auf dem neuesten Stand.", "Note 'daily.md' is already up to date. (Syncthing protection)")
        assertTrue(obsidianUpToDate.contains("daily.md") && obsidianUpToDate.contains("уже актуальна"))
    }

    @Test
    fun localizedUnits_roundTripForRussianInputsAndOutputs() {
        assertEquals("Минуты", getLocalizedUnit("Minuten", "ru"))
        assertEquals("Минуты", getLocalizedUnit("минуты", "ru"))
        assertEquals("Minutes", getLocalizedUnit("мин", "en"))
        assertEquals("Литры", getLocalizedUnit("Liter", "ru"))
        assertEquals("Шаги", getLocalizedUnit("steps", "ru"))
        assertEquals("Страницы", getLocalizedUnit("pages", "ru"))
        assertEquals("Дни", getLocalizedUnit("days", "ru"))
    }

    @Test
    fun smartInsights_helpers_trophies_icons_validators_workInRussian() {
        val catchUp1 = SmartInsightTexts.catchUp("ru", "Привет, ", 1)
        val milestone21 = SmartInsightTexts.perfectStreakMilestone("ru", "", 21, true)
        assertTrue(containsCyrillic(catchUp1) && catchUp1.contains("Последний шанс"))
        assertTrue(milestone21.contains("21 идеальный день"))

        assertTrue(containsCyrillic(getStrengthLabel(0, "ru")))
        assertTrue(containsCyrillic(getStrengthLabel(95, "ru")))
        assertTrue(containsCyrillic(getEncouragementText(0, 0, "ru")))
        assertTrue(containsCyrillic(getEncouragementText(3, 3, "ru")))

        assertEquals(14, STANDARD_TROPHIES.size)
        STANDARD_TROPHIES.forEach { trophy ->
            assertTrue("Missing Russian title for ${trophy.id}", containsCyrillic(trophy.getLocalizedTitle("ru")))
            assertTrue("Missing Russian desc for ${trophy.id}", containsCyrillic(trophy.getLocalizedDesc("ru")))
        }

        HabitIconMapping.categories.forEach { cat ->
            assertTrue("Missing Russian category name for ${cat.id}", containsCyrillic(cat.getLocalizedName("ru")))
        }

        listOf("EMPTY_FILE", "SQLITE_DB", "LOOP_ZIP_IMPORT", "NOT_A_BACKUP", "OUT_OF_MEMORY", "JSON_TOO_LARGE", "CORRUPTED_DATA", "UNKNOWN")
            .forEach { code ->
                assertTrue("Missing Russian backup error for $code", containsCyrillic(BackupRestoreValidator.localizedError("ru", code, "err")))
            }
    }

    @Test
    fun calendars_reviews_obsidian_andFrequencyEngine_workInRussian() {
        val weekday = HabitScheduleExceptionHelper.formatShortDateWithWeekday("2026-12-14", "ru")
        assertTrue("Expected Пн, 14.12. but got $weekday", weekday.startsWith("Пн, 14.12."))

        assertEquals("Декабрь", getMonthNameLocalized(12, "ru"))
        assertEquals("Понедельник", getDayOfWeekNameLocalized(Calendar.MONDAY, "ru"))

        val displayDec = HabitUiEngine.formatDisplayDate("2025-05-09", "ru")
        assertTrue(containsCyrillic(displayDec) && displayDec.contains("9"))

        val statsDays = HabitUiEngine.calculateStatsDayNamesAndNumbers("ru")
        assertEquals(7, statsDays.size)
        assertTrue(statsDays.all { containsCyrillic(it.second) })

        val obsDate = ObsidianDateFormatter.format("dddd, MMMM Do YYYY", LocalDate.of(2026, 12, 14), Locale.forLanguageTag("ru"))
        assertTrue("Expected '14-е 2026' and Cyrillic in '$obsDate'", containsCyrillic(obsDate) && obsDate.contains("14-е 2026"))

        val catchUp = formatCatchUpDate("2026-12-11", LocalDate.of(2026, 12, 12), "ru")
        assertTrue(containsCyrillic(catchUp))

        val habit = Habit(id = 1, name = "Чтение", frequency = "DAILY", startDate = 1700000000000L, createdAt = 1700000000000L)
        val eval = FrequencyEngine.evaluate(
            habits = listOf(habit),
            logs = listOf(HabitLog(id = 1, habitId = 1, date = "2026-12-14", value = 1f)),
            profileStats = ProfileStats(totalGlobalCompletions = 5, totalPossibleCount = 10),
            perfectDaysStats = PerfectDaysStats(totalPerfectDays = 1, perfectDaysStreak = 1, currentStreak = 1),
            milestoneRewards = emptyList(),
            language = "ru",
            todayDateString = "2026-12-14",
            hasUsedTimer = false,
            hasBackup = false
        )
        assertTrue(eval.allAchievements.isNotEmpty())
        assertTrue(eval.allAchievements.all { containsCyrillic(it.title) && containsCyrillic(it.description) })
        assertTrue(eval.comingUp.isNotEmpty())
        assertTrue(eval.comingUp.all { containsCyrillic(it.title) })
    }

    private fun uiItem(id: Int, sortOrder: Int, folderId: Int? = null, stackedOnId: Int? = null): HabitUiItem {
        return HabitUiItem(
            habit = Habit(
                id = id,
                name = "H$id",
                sortOrder = sortOrder,
                folderId = folderId,
                stackedOnHabitId = stackedOnId
            ),
            currentValue = 0f,
            isCompleted = false,
            isFailed = false,
            isPaused = false,
            hasLog = false
        )
    }

    @Test
    fun reorderHelper_movesFoldersAndLooseHabitsCleanlyWithoutSplittingBlocks() {
        // Folder 10 (habits 1, 2), Folder 20 (habits 3, 4), Loose habit 5
        val initial = listOf(
            uiItem(id = 1, sortOrder = 0, folderId = 10),
            uiItem(id = 2, sortOrder = 1, folderId = 10),
            uiItem(id = 3, sortOrder = 2, folderId = 20),
            uiItem(id = 4, sortOrder = 3, folderId = 20),
            uiItem(id = 5, sortOrder = 4, folderId = null)
        )

        // Move folder 20 up past folder 10 -> [3, 4, 1, 2, 5]
        val afterFolderUp = HabitReorderHelper.moveFolderInList(initial, folderId = 20, moveUp = true)
        assertEquals(listOf(3, 4, 1, 2, 5), afterFolderUp.map { it.habit.id })
        assertEquals(listOf(0, 1, 2, 3, 4), afterFolderUp.map { it.habit.sortOrder })

        // Move loose habit 5 up by drag delta over folder 10 -> jumps cleanly over whole Folder 10 -> [3, 4, 5, 1, 2]
        val (afterDrag, remainder) = HabitReorderHelper.moveHabitByDragDelta(
            currentList = afterFolderUp,
            habitId = 5,
            accumulatedDeltaY = -80f,
            stepThresholdPx = 72f
        )
        assertEquals(listOf(3, 4, 5, 1, 2), afterDrag.map { it.habit.id })
        assertNotEquals(afterFolderUp.map { it.habit.id }, afterDrag.map { it.habit.id })
        assertFalse(remainder <= -72f)

        // Reorder habit 2 inside folder 10 up -> swaps only with sibling 1 inside same folder -> [3, 4, 5, 2, 1]
        val afterInFolder = HabitReorderHelper.moveHabitInList(afterDrag, habitId = 2, moveUp = true)
        assertEquals(listOf(3, 4, 5, 2, 1), afterInFolder.map { it.habit.id })
    }
}
