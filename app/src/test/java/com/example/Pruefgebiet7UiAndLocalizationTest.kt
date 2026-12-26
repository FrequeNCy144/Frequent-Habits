package com.example

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.getEncouragementText
import com.example.ui.components.getStrengthLabel
import com.example.ui.dialogs.STANDARD_TROPHIES
import com.example.ui.share.renderProfileShareBitmap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Pruefgebiet7UiAndLocalizationTest {

    @Test
    fun `getConfiguredLanguage resolves app prefs, legacy prefs, and default en`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appPrefs = context.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
        val legacyPrefs = context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)

        appPrefs.edit().clear().commit()
        legacyPrefs.edit().clear().commit()
        assertEquals("en", getConfiguredLanguage(context))

        legacyPrefs.edit().putString("language", "fr").commit()
        assertEquals("fr", getConfiguredLanguage(context))

        appPrefs.edit().putString("language", "ka").commit()
        assertEquals("ka", getConfiguredLanguage(context))
    }

    @Test
    fun `getLocalizedUnit covers all 5 languages including French inputs`() {
        val languages = listOf("de", "en", "fr", "ka", "zh")
        val inputs = listOf("minutes", "heures", "verres", "jours", "pas", "pages")
        for (input in inputs) {
            for (lang in languages) {
                val localized = getLocalizedUnit(input, lang)
                assertTrue("Unit '$input' for '$lang' must not be blank", localized.isNotBlank())
            }
        }
        assertEquals("Minutes", getLocalizedUnit("Minuten", "fr"))
        assertEquals("Verres", getLocalizedUnit("Gläser", "fr"))
        assertEquals("Jours", getLocalizedUnit("Tage", "fr"))
        assertEquals("Pas", getLocalizedUnit("Schritte", "fr"))
        assertEquals("Минуты", getLocalizedUnit("minutes", "ru"))
        assertEquals("Минуты", getLocalizedUnit("минут", "ru"))
        assertEquals("წუთი", getLocalizedUnit("minutes", "ka"))
        assertEquals("分钟", getLocalizedUnit("minutes", "zh"))
    }

    @Test
    fun `french map and 6-arg tr resolve clean translations without colons`() {
        val checkInsFr = tr("fr", "Check-ins insgesamt", "Total Check-ins")
        assertEquals("Enregistrements totaux", checkInsFr)
        assertFalse(checkInsFr.endsWith(":"))

        val localStorageFr = tr("fr", "Rein lokale Datenspeicherung", "Strictly local storage")
        assertEquals("Stockage strictement local", localStorageFr)

        val checkInsRu = tr("ru", "Check-ins insgesamt", "Total Check-ins")
        assertEquals("Всего отметок", checkInsRu)

        val languages = listOf("de", "en", "fr", "ka", "zh", "ru")
        val labels = languages.map { lang ->
            tr(
                lang,
                "Erinnerungen aktivieren",
                "შეხსენებების ჩართვა",
                "开启提醒",
                "Enable reminders",
                "Activer les rappels"
            )
        }
        assertEquals(6, labels.distinct().size)
    }

    @Test
    fun `standard trophies and strength labels are localized in all 6 languages`() {
        val languages = listOf("de", "en", "fr", "ka", "zh", "ru")
        assertTrue(STANDARD_TROPHIES.isNotEmpty())
        for (trophy in STANDARD_TROPHIES) {
            for (lang in languages) {
                val title = trophy.getLocalizedTitle(lang)
                val desc = trophy.getLocalizedDesc(lang)
                assertTrue("Trophy ${trophy.id} title missing for $lang", title.isNotBlank())
                assertTrue("Trophy ${trophy.id} desc missing for $lang", desc.isNotBlank())
                if (lang != "en") {
                    assertNotEquals("Trophy ${trophy.id} title fell back to EN for $lang", trophy.titleEn, title)
                    assertNotEquals("Trophy ${trophy.id} desc fell back to EN for $lang", trophy.descEn, desc)
                }
            }
        }

        for (strength in listOf(0, 15, 45, 70, 95)) {
            val localized = languages.map { lang -> getStrengthLabel(strength, lang) }
            assertEquals(6, localized.distinct().size)
            for (lang in languages) {
                assertTrue(getEncouragementText(0, 0, lang).isNotBlank())
                assertTrue(getEncouragementText(1, 4, lang).isNotBlank())
            }
        }
    }

    @Test
    fun `renderProfileShareBitmap succeeds for all 6 languages and dark E-Ink accent`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val languages = listOf("de", "en", "fr", "ka", "zh", "ru")
        for (lang in languages) {
            val bitmap = renderProfileShareBitmap(
                context = context,
                userName = "Alexandrine-Charlotte",
                profileImageUri = "",
                totalCompletions = 142,
                totalCheckIns = 210,
                activeHabits = 6,
                longestStreak = 48,
                accentColor = Color(0xFF111115),
                language = lang
            )
            assertEquals(1080, bitmap.width)
            assertEquals(1350, bitmap.height)
            bitmap.recycle()
        }
    }
}
