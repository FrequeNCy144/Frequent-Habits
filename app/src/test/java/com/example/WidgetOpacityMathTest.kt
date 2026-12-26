package com.example

import com.example.widget.WidgetBitmapUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class WidgetOpacityMathTest {

    @Test
    fun einkModeAlwaysKeepsCardsFullyOpaque() {
        listOf(0f, 0.25f, 0.5f, 0.9f, 1f).forEach { opacity ->
            assertEquals(
                1f,
                WidgetBitmapUtils.resolveCardOpacityFraction(opacity, isDark = false, isEInk = true),
                0.0001f
            )
            assertEquals(
                255,
                WidgetBitmapUtils.resolveCardAlphaInt(opacity, isDark = false, isEInk = true)
            )
        }
    }

    @Test
    fun darkAndLightCardsRemainLegibleAndMonotonicAcrossOpacityRange() {
        val zeroDark = WidgetBitmapUtils.resolveCardOpacityFraction(0f, isDark = true, isEInk = false)
        val halfDark = WidgetBitmapUtils.resolveCardOpacityFraction(0.5f, isDark = true, isEInk = false)
        val fullDark = WidgetBitmapUtils.resolveCardOpacityFraction(1f, isDark = true, isEInk = false)

        assertTrue(zeroDark in 0.25f..0.35f)
        assertTrue(halfDark > zeroDark)
        assertTrue(fullDark > halfDark)
        assertEquals(1f, fullDark, 0.0001f)

        val zeroLight = WidgetBitmapUtils.resolveCardOpacityFraction(0f, isDark = false, isEInk = false)
        val halfLight = WidgetBitmapUtils.resolveCardOpacityFraction(0.5f, isDark = false, isEInk = false)
        val fullLight = WidgetBitmapUtils.resolveCardOpacityFraction(1f, isDark = false, isEInk = false)

        assertTrue(zeroLight > zeroDark)
        assertTrue(halfLight > zeroLight)
        assertEquals(1f, fullLight, 0.0001f)
    }

    @Test
    fun layerListAlphaCompensatesTwoStackedOpaqueLayers() {
        assertEquals(255, WidgetBitmapUtils.resolveLayerListAlphaInt(1f))
        assertEquals(0, WidgetBitmapUtils.resolveLayerListAlphaInt(0f))

        val target = 0.64f
        val singleLayerAlpha = WidgetBitmapUtils.resolveLayerListAlphaInt(target) / 255f
        val combinedAlpha = 1f - (1f - singleLayerAlpha) * (1f - singleLayerAlpha)
        assertTrue(abs(combinedAlpha - target) < 0.015f)
    }
}
