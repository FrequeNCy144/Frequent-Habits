package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import kotlin.math.max
import kotlin.math.min

/**
 * Tracks when a chart composable enters the visible window viewport so scroll-below-the-fold
 * chart animations only trigger once the user actually scrolls to them.
 */
@Composable
fun rememberChartViewportVisibility(
    vararg keys: Any?,
    minVisibleFraction: Float = 0.35f
): Pair<Boolean, Modifier> {
    val rootView = LocalView.current
    var hasEnteredViewport by remember(*keys) { mutableStateOf(false) }

    val trackerModifier = Modifier.onGloballyPositioned { coords ->
        if (hasEnteredViewport || !coords.isAttached) return@onGloballyPositioned
        val viewHeight = rootView.height.toFloat()
        val viewWidth = rootView.width.toFloat()
        if (viewHeight <= 0f || viewWidth <= 0f) return@onGloballyPositioned

        val bounds = coords.boundsInWindow()
        val boxHeight = bounds.height
        val boxWidth = bounds.width
        if (boxHeight <= 0f || boxWidth <= 0f) return@onGloballyPositioned

        val visibleTop = max(bounds.top, 0f)
        val visibleBottom = min(bounds.bottom, viewHeight)
        val visibleHeight = (visibleBottom - visibleTop).coerceAtLeast(0f)

        val visibleLeft = max(bounds.left, 0f)
        val visibleRight = min(bounds.right, viewWidth)
        val visibleWidth = (visibleRight - visibleLeft).coerceAtLeast(0f)

        val verticalRatio = visibleHeight / boxHeight
        val horizontalRatio = visibleWidth / boxWidth
        if (verticalRatio >= minVisibleFraction && horizontalRatio >= 0.5f) {
            hasEnteredViewport = true
        }
    }

    return hasEnteredViewport to trackerModifier
}
