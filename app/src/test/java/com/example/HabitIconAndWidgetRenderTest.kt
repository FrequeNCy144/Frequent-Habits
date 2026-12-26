package com.example

import android.content.Context
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.ui.HabitIconMapping
import com.example.ui.HabitMaterialIcons
import com.example.widget.WidgetBitmapUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HabitIconAndWidgetRenderTest {

    @Test
    fun allSelectableIcons_areDistinctOfficialMaterialIcons_andRenderInWidget() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val keys = HabitIconMapping.iconList.map { it.first }
        assertEquals("Duplicate icon keys found in iconList", keys.size, keys.toSet().size)

        val seenVectors = mutableMapOf<String, String>()
        for (key in keys) {
            val vector = HabitMaterialIcons.get(key)
            val prevKey = seenVectors.putIfAbsent(vector.name, key)
            assertTrue(
                "Duplicate Material icon '${vector.name}' shared by '$prevKey' and '$key'",
                prevKey == null
            )

            // Verify Home Screen Widget bitmap rendering draws visible pixels
            val bitmap = WidgetBitmapUtils.drawIconToBitmap(context, key, Color.WHITE)
            var nonTransparentPixels = 0
            for (y in 0 until bitmap.height) {
                for (x in 0 until bitmap.width) {
                    if (Color.alpha(bitmap.getPixel(x, y)) > 0) {
                        nonTransparentPixels++
                    }
                }
            }
            assertTrue(
                "Widget icon '$key' (${vector.name}) rendered zero visible pixels!",
                nonTransparentPixels > 10
            )
        }
    }

    @Test
    fun categoriesAndLegacyFallbackKeys_resolveCleanly() {
        val selectableKeys = HabitIconMapping.iconList.map { it.first }.toSet()
        HabitIconMapping.categories
            .filter { it.id != "all" }
            .forEach { category ->
                category.keys.forEach { key ->
                    assertTrue(
                        "Category '${category.id}' references '$key' which is missing from iconList",
                        key in selectableKeys
                    )
                }
            }

        val context = ApplicationProvider.getApplicationContext<Context>()
        listOf("eco_leaf", "water_drop", "notification", "apple", "fruit", "folder").forEach { legacyKey ->
            val badge = WidgetBitmapUtils.drawFrequencyIconBadgeBitmap(
                context = context,
                iconName = legacyKey,
                colorInt = Color.BLUE,
                isDark = true
            )
            assertEquals(72, badge.width)
            assertEquals(72, badge.height)
        }
    }
}
