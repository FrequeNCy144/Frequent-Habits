package com.example.ui.screens.profile

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.hypot

internal const val UNIVERSE_MIN_SCALE = 0.16f
internal const val UNIVERSE_MAX_SCALE = 5.5f
internal const val UNIVERSE_HOME_SCALE = 0.95f
internal const val UNIVERSE_OVERVIEW_SCALE = 0.50f
internal const val UNIVERSE_DOUBLE_TAP_ZOOM_SCALE = 2.25f
internal const val UNIVERSE_GALAXY_FOCUS_SCALE = 2.50f

internal class OrbitPhaseHolder {
    var macroOrbitPhaseRad by mutableFloatStateOf(0f)
    var moonOrbitPhaseRad by mutableFloatStateOf(0f)
    var pulsePhaseRad by mutableFloatStateOf(0f)
    var beamTravelProgress by mutableFloatStateOf(0f)
    var coronaAngleDeg by mutableFloatStateOf(0f)
}

internal data class UniverseWorldBounds(
    val minX: Float,
    val maxX: Float,
    val minY: Float,
    val maxY: Float
)

internal fun clampUniversePan(
    panX: Float,
    panY: Float,
    scale: Float,
    viewportWidth: Float,
    viewportHeight: Float,
    universeCenter: Offset,
    worldBounds: UniverseWorldBounds
): Offset {
    if (viewportWidth <= 0f || viewportHeight <= 0f) {
        return Offset(panX, panY)
    }
    val s = scale.coerceAtLeast(0.01f)
    val maxPanX = -universeCenter.x - (worldBounds.minX - universeCenter.x) * s
    val minPanX = viewportWidth - universeCenter.x - (worldBounds.maxX - universeCenter.x) * s
    val maxPanY = -universeCenter.y - (worldBounds.minY - universeCenter.y) * s
    val minPanY = viewportHeight - universeCenter.y - (worldBounds.maxY - universeCenter.y) * s

    val clampedX = if (minPanX <= maxPanX) {
        panX.coerceIn(minPanX, maxPanX)
    } else {
        (minPanX + maxPanX) * 0.5f
    }
    val clampedY = if (minPanY <= maxPanY) {
        panY.coerceIn(minPanY, maxPanY)
    } else {
        (minPanY + maxPanY) * 0.5f
    }
    return Offset(clampedX, clampedY)
}

internal fun screenToWorld(screenOffset: Offset, center: Offset, pan: Offset, scale: Float): Offset {
    val s = scale.coerceAtLeast(0.01f)
    return Offset(
        x = (screenOffset.x - center.x - pan.x) / s + center.x,
        y = (screenOffset.y - center.y - pan.y) / s + center.y
    )
}

internal fun computeFocusPanForWorldPoint(
    worldPoint: Offset,
    universeCenter: Offset,
    desiredScreenPoint: Offset,
    targetScale: Float
): Offset {
    return Offset(
        x = desiredScreenPoint.x - universeCenter.x - (worldPoint.x - universeCenter.x) * targetScale,
        y = desiredScreenPoint.y - universeCenter.y - (worldPoint.y - universeCenter.y) * targetScale
    )
}

internal fun findNearestGalaxy(
    worldPoint: Offset,
    galaxies: List<LiveGalaxyNode>
): LiveGalaxyNode? {
    return galaxies.minByOrNull { g ->
        hypot(worldPoint.x - g.cx, worldPoint.y - g.cy)
    }
}

class FrequencyStarMapState(
    val coroutineScope: CoroutineScope
) {
    var scale by mutableFloatStateOf(UNIVERSE_HOME_SCALE)
        private set
    var panX by mutableFloatStateOf(0f)
        private set
    var panY by mutableFloatStateOf(0f)
        private set

    val pan: Offset get() = Offset(panX, panY)

    var focusedGalaxyId by mutableStateOf<String?>(null)
        internal set

    internal var pendingFocusGalaxyId by mutableStateOf<String?>(null)
    internal var focusRequestSeq by mutableIntStateOf(0)

    private var activeAnimJob: Job? = null
    private var viewportWidthPx: Float = 0f
    private var viewportHeightPx: Float = 0f
    private var boundCenter: Offset = Offset.Zero
    private var worldBounds: UniverseWorldBounds? = null

    internal fun updateViewportBounds(
        viewportWidth: Float,
        viewportHeight: Float,
        universeCenter: Offset,
        bounds: UniverseWorldBounds
    ) {
        viewportWidthPx = viewportWidth
        viewportHeightPx = viewportHeight
        boundCenter = universeCenter
        worldBounds = bounds
        val clamped = clampPanForScale(scale, panX, panY)
        panX = clamped.x
        panY = clamped.y
    }

    private fun clampPanForScale(targetScale: Float, candidatePanX: Float, candidatePanY: Float): Offset {
        val bounds = worldBounds ?: return Offset(candidatePanX, candidatePanY)
        return clampUniversePan(
            panX = candidatePanX,
            panY = candidatePanY,
            scale = targetScale,
            viewportWidth = viewportWidthPx,
            viewportHeight = viewportHeightPx,
            universeCenter = boundCenter,
            worldBounds = bounds
        )
    }

    /**
     * Zero-allocation synchronous touch pan/zoom update: cancels any ongoing fly-to animation
     * and writes directly to Draw/Layer-only floats with zero coroutine spawns.
     */
    internal fun snapPanZoomImmediate(newScale: Float, newPanX: Float, newPanY: Float) {
        activeAnimJob?.cancel()
        activeAnimJob = null
        val clampedScale = newScale.coerceIn(UNIVERSE_MIN_SCALE, UNIVERSE_MAX_SCALE)
        val clampedPan = clampPanForScale(clampedScale, newPanX, newPanY)
        scale = clampedScale
        panX = clampedPan.x
        panY = clampedPan.y
    }

    fun recenter() {
        focusedGalaxyId = null
        pendingFocusGalaxyId = null
        animatePanZoomTo(UNIVERSE_HOME_SCALE, 0f, 0f)
    }

    /**
     * Photo-gallery style double tap toggle:
     * - If already zoomed in (scale >= 1.35f), zooms back out to home view (0.95f).
     * - If zoomed far out (< 0.75f), zooms back in to home view (0.95f).
     * - From starting/home scale (0.75f..1.35f), zooms in (2.25f) centered on the tapped point.
     */
    fun toggleDoubleTapZoom(
        tapScreenOffset: Offset = Offset.Zero,
        universeCenter: Offset = Offset.Zero
    ) {
        focusedGalaxyId = null
        pendingFocusGalaxyId = null
        when {
            scale >= 1.35f -> animatePanZoomTo(UNIVERSE_HOME_SCALE, 0f, 0f)
            scale < 0.75f -> animatePanZoomTo(UNIVERSE_HOME_SCALE, 0f, 0f)
            else -> {
                val worldTap = screenToWorld(
                    screenOffset = tapScreenOffset,
                    center = universeCenter,
                    pan = Offset(panX, panY),
                    scale = scale
                )
                animateToWorldTarget(
                    worldPoint = worldTap,
                    universeCenter = universeCenter,
                    desiredScreenPoint = tapScreenOffset,
                    targetScale = UNIVERSE_DOUBLE_TAP_ZOOM_SCALE
                )
            }
        }
    }

    fun focusOnGalaxy(galaxyId: String) {
        focusedGalaxyId = galaxyId
        pendingFocusGalaxyId = galaxyId
        focusRequestSeq++
    }

    internal fun animateToWorldTarget(
        worldPoint: Offset,
        universeCenter: Offset,
        desiredScreenPoint: Offset,
        targetScale: Float
    ) {
        val targetPan = computeFocusPanForWorldPoint(
            worldPoint = worldPoint,
            universeCenter = universeCenter,
            desiredScreenPoint = desiredScreenPoint,
            targetScale = targetScale
        )
        animatePanZoomTo(targetScale, targetPan.x, targetPan.y)
    }

    private fun animatePanZoomTo(targetScale: Float, targetPanX: Float, targetPanY: Float) {
        activeAnimJob?.cancel()
        val startScale = scale
        val startPanX = panX
        val startPanY = panY
        val clampedTargetScale = targetScale.coerceIn(UNIVERSE_MIN_SCALE, UNIVERSE_MAX_SCALE)
        val clampedTargetPan = clampPanForScale(clampedTargetScale, targetPanX, targetPanY)
        activeAnimJob = coroutineScope.launch {
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow)
            ) { t, _ ->
                val curScale = startScale + (clampedTargetScale - startScale) * t
                val curPan = clampPanForScale(
                    curScale,
                    startPanX + (clampedTargetPan.x - startPanX) * t,
                    startPanY + (clampedTargetPan.y - startPanY) * t
                )
                scale = curScale
                panX = curPan.x
                panY = curPan.y
            }
        }
    }
}

@Composable
fun rememberFrequencyStarMapState(): FrequencyStarMapState {
    val coroutineScope = rememberCoroutineScope()
    return remember(coroutineScope) {
        FrequencyStarMapState(coroutineScope = coroutineScope)
    }
}
