package com.example.ui.screens.profile

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

internal class UniverseBrushCache {
    // Zero-centered radial brushes reused via Canvas withTransform(translate/rotate/scale)
    // -> ZERO Shader/Brush/List allocations per frame during 60fps animation & pan/zoom!
    private val keyCache = HashMap<Long, Brush>(48)

    fun getZeroCenteredRadialBrush(
        radius: Float,
        centerColor: Color,
        midColor: Color? = null,
        keySalt: Int = 0
    ): Brush {
        val safeR = radius.coerceAtLeast(1f)
        val key = (safeR.toBits().toLong() shl 32) xor
            (centerColor.value.toLong() shl 7) xor
            ((midColor?.value?.toLong() ?: 0L) shl 19) xor
            keySalt.toLong()
        return keyCache.getOrPut(key) {
            if (midColor != null) {
                Brush.radialGradient(
                    colors = listOf(centerColor, midColor, Color.Transparent),
                    center = Offset.Zero,
                    radius = safeR
                )
            } else {
                Brush.radialGradient(
                    colors = listOf(centerColor, Color.Transparent),
                    center = Offset.Zero,
                    radius = safeR
                )
            }
        }
    }
}
