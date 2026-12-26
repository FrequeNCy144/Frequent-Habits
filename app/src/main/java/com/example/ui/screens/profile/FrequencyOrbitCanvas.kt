package com.example.ui.screens.profile

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FrequencyDisplayFontFamily
import com.example.ui.theme.FrequencyPalette
import com.example.ui.theme.TextPrimary
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot

@Composable
internal fun FrequencyOrbitCanvas(
    allAchievements: List<FrequencyAchievement>,
    stats: FrequencyRingsStats,
    selectedAchievementId: String?,
    onSelectAchievement: (FrequencyAchievement) -> Unit,
    onCenterSealClick: (FrequencyAchievement) -> Unit,
    language: String,
    palette: FrequencyPalette,
    modifier: Modifier = Modifier,
    starMapState: FrequencyStarMapState = rememberFrequencyStarMapState(),
    onDismissSpotlight: (() -> Unit)? = null
) {
    val isEInk = palette.isEInk
    val isLightSurface = !palette.isDark
    val density = LocalDensity.current
    val densityPx = density.density

    val clusters = remember(allAchievements, stats, language, isLightSurface) {
        buildGalaxyClusters(
            allAchievements = allAchievements,
            stats = stats,
            language = language,
            isLightSurface = isLightSurface
        )
    }

    val backgroundStars = remember { generateStarField(count = 240) }
    val starBoundsNorm = remember(backgroundStars) {
        UniverseWorldBounds(
            minX = backgroundStars.minOfOrNull { it.xNorm } ?: -3.6f,
            maxX = backgroundStars.maxOfOrNull { it.xNorm } ?: 4.6f,
            minY = backgroundStars.minOfOrNull { it.yNorm } ?: -3.6f,
            maxY = backgroundStars.maxOfOrNull { it.yNorm } ?: 4.6f
        )
    }
    val nebulaWisps = remember { generateNebulaField() }
    val drawCache = remember(densityPx) { UniverseDrawCache(densityPx) }
    val brushCache = remember(palette.isDark, densityPx) { UniverseBrushCache() }
    val phaseHolder = remember { OrbitPhaseHolder() }

    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var isTouching by remember { mutableStateOf(false) }

    val blueprint = remember(boxSize, clusters, densityPx) {
        buildUniverseBlueprint(
            canvasSize = boxSize,
            density = densityPx,
            clusters = clusters
        )
    }
    val universeBuffer = remember(blueprint) {
        blueprint?.let { LiveUniverseBuffer(it) }
    }

    LaunchedEffect(boxSize, blueprint, starBoundsNorm) {
        if (boxSize.width > 0 && boxSize.height > 0) {
            val w = boxSize.width.toFloat()
            val h = boxSize.height.toFloat()
            val uCenter = blueprint?.universeCenter ?: Offset(w / 2f, h / 2f)
            starMapState.updateViewportBounds(
                viewportWidth = w,
                viewportHeight = h,
                universeCenter = uCenter,
                bounds = UniverseWorldBounds(
                    minX = starBoundsNorm.minX * w,
                    maxX = starBoundsNorm.maxX * w,
                    minY = starBoundsNorm.minY * h,
                    maxY = starBoundsNorm.maxY * h
                )
            )
        }
    }

    // Single lightweight animation clock: drives orbits, continuous corona rotation, sin() breath, and beam orbs
    val latestIsTouching by rememberUpdatedState(isTouching)
    val latestSelectedId by rememberUpdatedState(selectedAchievementId)
    LaunchedEffect(isEInk) {
        if (isEInk) return@LaunchedEffect
        var lastNanos = 0L
        var macroSpeed = 0.024f
        var moonSpeed = 0.11f
        val twoPi = (2.0 * PI).toFloat()

        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    val scaleNow = starMapState.scale
                    val shouldFreezeMacro = latestIsTouching ||
                        starMapState.focusedGalaxyId != null ||
                        scaleNow >= 1.10f
                    val shouldFreezeMoons = latestIsTouching ||
                        scaleNow >= 1.40f ||
                        latestSelectedId != null

                    val targetMacro = if (shouldFreezeMacro) 0f else 0.024f
                    val targetMoon = if (shouldFreezeMoons) 0f else 0.11f
                    val blend = (dt * 6.0f).coerceIn(0f, 1f)

                    macroSpeed += (targetMacro - macroSpeed) * blend
                    moonSpeed += (targetMoon - moonSpeed) * blend

                    if (macroSpeed > 0.0005f) {
                        phaseHolder.macroOrbitPhaseRad = (phaseHolder.macroOrbitPhaseRad + macroSpeed * dt) % twoPi
                    }
                    if (moonSpeed > 0.0005f) {
                        phaseHolder.moonOrbitPhaseRad = (phaseHolder.moonOrbitPhaseRad + moonSpeed * dt) % twoPi
                    }
                    phaseHolder.pulsePhaseRad = (phaseHolder.pulsePhaseRad + 1.55f * dt) % twoPi
                    phaseHolder.beamTravelProgress = (phaseHolder.beamTravelProgress + 0.34f * dt) % 1f
                    phaseHolder.coronaAngleDeg = (phaseHolder.coronaAngleDeg + 7.5f * dt) % 360f
                }
                lastNanos = frameNanos
            }
        }
    }

    // Respond to Overview / Habit Archipelago / System Galaxy focus requests
    LaunchedEffect(starMapState.focusRequestSeq) {
        val targetId = starMapState.pendingFocusGalaxyId ?: return@LaunchedEffect
        val buffer = universeBuffer ?: return@LaunchedEffect
        buffer.updateInPlace(phaseHolder.macroOrbitPhaseRad, phaseHolder.moonOrbitPhaseRad)
        val targetGalaxy = buffer.galaxies.firstOrNull { it.template.data.id == targetId } ?: return@LaunchedEffect
        val desiredScreen = Offset(boxSize.width / 2f, boxSize.height * 0.40f)
        starMapState.animateToWorldTarget(
            worldPoint = Offset(targetGalaxy.cx, targetGalaxy.cy),
            universeCenter = buffer.universeCenter,
            desiredScreenPoint = desiredScreen,
            targetScale = UNIVERSE_GALAXY_FOCUS_SCALE
        )
    }

    val beamProgressAnim = remember { Animatable(0f) }
    LaunchedEffect(selectedAchievementId, isEInk) {
        if (selectedAchievementId == null) {
            beamProgressAnim.snapTo(0f)
        } else if (isEInk) {
            beamProgressAnim.snapTo(1f)
        } else {
            beamProgressAnim.snapTo(0.25f)
            beamProgressAnim.animateTo(1f, tween(durationMillis = 105))
        }
    }

    val centerDisplayAchievement = remember(allAchievements, selectedAchievementId) {
        selectedAchievementId?.let { id -> allAchievements.firstOrNull { it.id == id } }
            ?: allAchievements.firstOrNull { it.isUnlocked }
            ?: allAchievements.firstOrNull()
    }

    val latestBuffer by rememberUpdatedState(universeBuffer)
    val latestBoxSize by rememberUpdatedState(boxSize)
    val latestSelectedAchId by rememberUpdatedState(selectedAchievementId)
    val latestCenterAchievement by rememberUpdatedState(centerDisplayAchievement)

    val centerHubRadiusPx = with(density) { 40.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { boxSize = it }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { tapScreenOffset ->
                        val buffer = latestBuffer
                        val uCenter = buffer?.universeCenter ?: Offset(latestBoxSize.width / 2f, latestBoxSize.height / 2f)
                        starMapState.toggleDoubleTapZoom(
                            tapScreenOffset = tapScreenOffset,
                            universeCenter = uCenter
                        )
                    },
                    onTap = { tapScreenOffset ->
                        val buffer = latestBuffer ?: return@detectTapGestures
                        buffer.updateInPlace(phaseHolder.macroOrbitPhaseRad, phaseHolder.moonOrbitPhaseRad)

                        val scaleNow = starMapState.scale
                        val panNow = Offset(starMapState.panX, starMapState.panY)
                        val worldTap = screenToWorld(
                            screenOffset = tapScreenOffset,
                            center = buffer.universeCenter,
                            pan = panNow,
                            scale = scaleNow
                        )

                        // 1. Tapped Central Sun Core
                        if (hypot(worldTap.x - buffer.universeCenter.x, worldTap.y - buffer.universeCenter.y) <= centerHubRadiusPx) {
                            latestCenterAchievement?.let(onCenterSealClick)
                            return@detectTapGestures
                        }

                        // 2. Check Moon Sphere hits first whenever zoomed enough or focused on a galaxy/habit
                        val moonHitRadius = (26f * densityPx / scaleNow).coerceIn(12f * densityPx, 38f * densityPx)
                        if (scaleNow >= 0.90f || starMapState.focusedGalaxyId != null) {
                            var bestMoon: LiveMoonNode? = null
                            var bestDist = Float.MAX_VALUE
                            val moons = buffer.allMoons
                            for (i in moons.indices) {
                                val m = moons[i]
                                val d = hypot(worldTap.x - m.mx, worldTap.y - m.my)
                                if (d < bestDist) {
                                    bestDist = d
                                    bestMoon = m
                                }
                            }
                            if (bestMoon != null && bestDist <= moonHitRadius) {
                                val gId = buffer.galaxies.getOrNull(bestMoon.template.galaxyIndex)?.template?.data?.id
                                if (gId != null) starMapState.focusedGalaxyId = gId
                                onSelectAchievement(bestMoon.template.achievement)
                                return@detectTapGestures
                            }
                        }

                        // 3. Tapped a System Galaxy or Habit Mini-System -> Smoothly focus it
                        val tappedGalaxy = buffer.galaxies
                            .filter { g ->
                                val dist = hypot(worldTap.x - g.cx, worldTap.y - g.cy)
                                val hitR = if (scaleNow < 1.25f) {
                                    g.template.outerMoonRadiusPx + 20f * densityPx
                                } else {
                                    g.template.coreRadiusPx + 18f * densityPx
                                }
                                dist <= hitR
                            }
                            .minByOrNull { g -> hypot(worldTap.x - g.cx, worldTap.y - g.cy) }

                        if (tappedGalaxy != null) {
                            val gId = tappedGalaxy.template.data.id
                            val alreadyZoomedHere = starMapState.focusedGalaxyId == gId && scaleNow >= 1.95f
                            if (alreadyZoomedHere) {
                                val pick = tappedGalaxy.moons.firstOrNull { it.template.isNextMilestone }?.template?.achievement
                                    ?: tappedGalaxy.moons.firstOrNull { it.template.achievement.isUnlocked }?.template?.achievement
                                    ?: tappedGalaxy.moons.firstOrNull()?.template?.achievement
                                if (pick != null) onSelectAchievement(pick)
                            } else {
                                onDismissSpotlight?.invoke()
                                starMapState.focusedGalaxyId = gId
                                starMapState.animateToWorldTarget(
                                    worldPoint = Offset(tappedGalaxy.cx, tappedGalaxy.cy),
                                    universeCenter = buffer.universeCenter,
                                    desiredScreenPoint = Offset(latestBoxSize.width / 2f, latestBoxSize.height * 0.40f),
                                    targetScale = UNIVERSE_GALAXY_FOCUS_SCALE
                                )
                            }
                            return@detectTapGestures
                        }

                        // 4. Tapped empty space -> dismiss floating spotlight card
                        if (latestSelectedAchId != null) {
                            onDismissSpotlight?.invoke()
                        }
                    }
                )
            }
            // Synchronous 0-allocation pan & pinch-to-zoom (0.16x .. 5.5x)
            .pointerInput(Unit) {
                val touchSlop = viewConfiguration.touchSlop
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    isTouching = true
                    var zoom = 1f
                    var pan = Offset.Zero
                    var pastTouchSlop = false

                    do {
                        val event = awaitPointerEvent()
                        val canceled = event.changes.any { it.isConsumed }
                        if (!canceled) {
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val centroid = event.calculateCentroid(useCurrent = false)

                            if (!pastTouchSlop) {
                                zoom *= zoomChange
                                pan += panChange
                                val centroidSize = event.calculateCentroidSize(useCurrent = false)
                                if (abs(1f - zoom) * centroidSize > touchSlop || pan.getDistance() > touchSlop) {
                                    pastTouchSlop = true
                                }
                            }

                            if (pastTouchSlop && (zoomChange != 1f || panChange != Offset.Zero)) {
                                val buffer = latestBuffer
                                val oldScale = starMapState.scale
                                val newScale = (oldScale * zoomChange).coerceIn(UNIVERSE_MIN_SCALE, UNIVERSE_MAX_SCALE)
                                val ratio = newScale / oldScale
                                val uCenter = buffer?.universeCenter ?: Offset(size.width / 2f, size.height / 2f)
                                val focusPt = if (centroid != Offset.Unspecified) centroid else uCenter
                                val newPanX = (focusPt.x - uCenter.x) * (1f - ratio) + starMapState.panX * ratio + panChange.x
                                val newPanY = (focusPt.y - uCenter.y) * (1f - ratio) + starMapState.panY * ratio + panChange.y

                                starMapState.snapPanZoomImmediate(newScale, newPanX, newPanY)

                                if (newScale < 1.05f) {
                                    starMapState.focusedGalaxyId = null
                                } else if (buffer != null) {
                                    buffer.updateInPlace(phaseHolder.macroOrbitPhaseRad, phaseHolder.moonOrbitPhaseRad)
                                    val viewCenterWorld = screenToWorld(
                                        Offset(size.width / 2f, size.height * 0.40f),
                                        uCenter,
                                        starMapState.pan,
                                        starMapState.scale
                                    )
                                    val nearest = findNearestGalaxy(viewCenterWorld, buffer.galaxies)
                                    if (nearest != null) {
                                        starMapState.focusedGalaxyId = nearest.template.data.id
                                    }
                                }
                                event.changes.forEach { if (it.pressed) it.consume() }
                            }
                        }
                    } while (event.changes.any { it.pressed })

                    isTouching = false
                }
            }
            .testTag("frequency_orbit_canvas")
    ) {
        // Transformed Celestial Universe Layer — World-Space Milky Way, Stars, Galaxies, Habit Systems & Sun
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = starMapState.scale
                    scaleX = s
                    scaleY = s
                    translationX = starMapState.panX
                    translationY = starMapState.panY
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val buffer = universeBuffer ?: return@Canvas
                buffer.updateInPlace(phaseHolder.macroOrbitPhaseRad, phaseHolder.moonOrbitPhaseRad)

                val scaleNow = starMapState.scale
                val panNow = Offset(starMapState.panX, starMapState.panY)
                val activeGId = starMapState.focusedGalaxyId ?: if (scaleNow >= 1.15f) {
                    val viewCenterWorld = screenToWorld(
                        screenOffset = Offset(size.width / 2f, size.height * 0.40f),
                        center = buffer.universeCenter,
                        pan = panNow,
                        scale = scaleNow
                    )
                    findNearestGalaxy(viewCenterWorld, buffer.galaxies)?.template?.data?.id
                } else {
                    null
                }
                val selMoon = selectedAchievementId?.let { buffer.moonByAchievementId[it] }

                drawSolarUniverseScene(
                    buffer = buffer,
                    stats = stats,
                    activeGalaxyId = activeGId,
                    selectedMoon = selMoon,
                    beamProgress = beamProgressAnim.value,
                    pulsePhase = phaseHolder.pulsePhaseRad,
                    coronaAngleDeg = phaseHolder.coronaAngleDeg,
                    beamTravelProgress = phaseHolder.beamTravelProgress,
                    backgroundStars = backgroundStars,
                    nebulaWisps = nebulaWisps,
                    currentScale = scaleNow,
                    palette = palette,
                    density = densityPx,
                    cache = drawCache,
                    brushCache = brushCache
                )
            }

            // Central Sun Medallion Hub — 100% Centered at Universe Origin
            val centerSeal = centerDisplayAchievement
            if (centerSeal != null) {
                val isMasterDone = stats.totalPossible > 0 && stats.totalUnlocked >= stats.totalPossible
                val masterGold = if (palette.isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
                val sunBorderColor = if (isMasterDone) {
                    masterGold
                } else {
                    starMapState.focusedGalaxyId?.let { gid ->
                        clusters.firstOrNull { it.id == gid }?.accentColor
                    } ?: palette.accent
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(if (isEInk) Color.White else palette.cardBg, CircleShape)
                        .border(
                            width = if (isMasterDone) 2.6.dp else (if (isEInk) 1.5.dp else 1.2.dp),
                            color = sunBorderColor.copy(alpha = if (isMasterDone) 0.98f else (if (isEInk) 0.80f else 0.50f)),
                            shape = CircleShape
                        )
                        .clickable { onCenterSealClick(centerSeal) }
                        .testTag("orbit_center_medallion"),
                    contentAlignment = Alignment.Center
                ) {
                    FrequencySealBadge(
                        rarity = centerSeal.rarity,
                        iconKey = centerSeal.iconKey,
                        isUnlocked = centerSeal.isUnlocked,
                        size = 54.dp,
                        habitColor = centerSeal.habitColor
                    )
                }

                val pillShape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = 54.dp)
                        .clip(pillShape)
                        .background(
                            color = if (isEInk) Color.White else palette.cardBg.copy(alpha = 0.88f),
                            shape = pillShape
                        )
                        .border(
                            width = if (isEInk) 1.5.dp else 1.dp,
                            color = sunBorderColor.copy(alpha = if (isEInk) 0.82f else 0.48f),
                            shape = pillShape
                        )
                        .clickable { onCenterSealClick(centerSeal) }
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                        .testTag("orbit_center_counter_pill"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${stats.totalUnlocked} / ${stats.totalPossible}",
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isMasterDone && !isEInk) {
                            masterGold
                        } else if (isEInk) {
                            Color.Black
                        } else {
                            TextPrimary
                        }
                    )
                }
            }
        }
    }
}
