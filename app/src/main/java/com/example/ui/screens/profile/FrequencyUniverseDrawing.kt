package com.example.ui.screens.profile

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import com.example.ui.theme.FrequencyPalette
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.sin

internal fun DrawScope.drawObsidianGalaxyEdges(
    galaxy: LiveGalaxyNode,
    isActive: Boolean,
    zoomDetailBlend: Float,
    dimAlpha: Float,
    isDark: Boolean,
    isEInk: Boolean,
    density: Float,
    cache: UniverseDrawCache
) {
    val gCenter = Offset(galaxy.cx, galaxy.cy)
    val moons = galaxy.moons
    if (moons.isEmpty()) return

    val baseStroke = (if (isEInk) 1.15f else 1.0f) * density / (if (isActive) 1.0f else 1.15f)
    val edgeAlphaBoost = if (isActive) 0.62f + 0.38f * zoomDetailBlend else 0.50f

    for (i in moons.indices) {
        val m = moons[i]
        val mt = m.template
        val pIdx = mt.parentMoonLocalIndex
        if (pIdx < 0 && mt.achievement.category == FrequencyCategory.CUSTOM) {
            // Independent reward satellite in habit universe — orbits detached from the streak progression trail
            continue
        }
        val startOffset = if (pIdx in moons.indices) {
            Offset(moons[pIdx].mx, moons[pIdx].my)
        } else {
            gCenter
        }
        val endOffset = Offset(m.mx, m.my)

        val isParentUnlocked = pIdx !in moons.indices || moons[pIdx].template.achievement.isUnlocked
        val isUnlockedEdge = mt.achievement.isUnlocked && isParentUnlocked

        val lineColor = when {
            isUnlockedEdge -> mt.nodeColor.copy(alpha = (if (isEInk) 0.85f else 0.72f) * edgeAlphaBoost * dimAlpha)
            mt.isNextMilestone -> mt.nodeColor.copy(alpha = (if (isEInk) 0.65f else 0.50f) * edgeAlphaBoost * dimAlpha)
            else -> (if (isEInk) Color(0xFF475569) else if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8))
                .copy(alpha = (if (isEInk) 0.34f else 0.24f) * edgeAlphaBoost * dimAlpha)
        }

        drawLine(
            color = lineColor,
            start = startOffset,
            end = endOffset,
            strokeWidth = if (isUnlockedEdge) baseStroke * 1.28f else baseStroke * 0.9f,
            cap = StrokeCap.Round,
            pathEffect = if (isUnlockedEdge) null else cache.branchDashEffect
        )
    }
}

internal fun DrawScope.drawSolarUniverseScene(
    buffer: LiveUniverseBuffer,
    stats: FrequencyRingsStats,
    activeGalaxyId: String?,
    selectedMoon: LiveMoonNode?,
    beamProgress: Float,
    pulsePhase: Float,
    coronaAngleDeg: Float,
    beamTravelProgress: Float,
    backgroundStars: List<StarFieldParticle>,
    nebulaWisps: List<GalacticWisp>,
    currentScale: Float,
    palette: FrequencyPalette,
    density: Float,
    cache: UniverseDrawCache,
    brushCache: UniverseBrushCache
) {
    val isEInk = palette.isEInk
    val center = buffer.universeCenter
    val zoomDetailBlend = ((currentScale - 0.88f) / 0.55f).coerceIn(0f, 1f)
    val labelVisibilityAlpha = ((currentScale - 0.19f) / 0.18f).coerceIn(0f, 1f)
    val isMasterAllUnlocked = stats.totalPossible > 0 && stats.totalUnlocked >= stats.totalPossible
    val hasAnyCompletedGalaxy = buffer.galaxies.any {
        it.template.data.totalCount > 0 && it.template.data.unlockedCount >= it.template.data.totalCount
    }
    val goldColor = if (palette.isDark) Color(0xFFFBBF24) else Color(0xFFD97706)

    // 0. World-Space Deep Space Backdrop + Central Solar Corona
    drawDeepSpaceBackdrop(
        center = center,
        backgroundStars = backgroundStars,
        nebulaWisps = nebulaWisps,
        pulsePhase = pulsePhase,
        currentScale = currentScale,
        isDark = palette.isDark,
        isEInk = isEInk,
        density = density,
        brushCache = brushCache
    )

    val activeAccent = activeGalaxyId?.let { gid ->
        buffer.galaxies.firstOrNull { it.template.data.id == gid }?.template?.data?.accentColor
    } ?: palette.accent
    drawCentralSunCorona(
        center = center,
        accentColor = activeAccent,
        isMasterAllUnlocked = isMasterAllUnlocked,
        hasAnyCompletedGalaxy = hasAnyCompletedGalaxy,
        pulsePhase = pulsePhase,
        coronaAngleDeg = coronaAngleDeg,
        isDark = palette.isDark,
        isEInk = isEInk,
        density = density,
        brushCache = brushCache
    )

    // 1. Deduplicated Zone Orbital Belts (Inner System Core Track + Outer Habit Archipelago Belt)
    val drawnOrbitKeys = HashSet<Int>(8)
    for (gIdx in buffer.galaxies.indices) {
        val gt = buffer.galaxies[gIdx].template
        val rKey = (gt.orbitRadius / (4f * density)).toInt()
        if (!drawnOrbitKeys.add(rKey)) continue

        val isOuterArchipelago = gt.data.isHabitGalaxy
        val beltColor = if (isOuterArchipelago) {
            if (isEInk) Color(0xFF334155) else palette.accent
        } else {
            gt.data.accentColor
        }
        val beltAlpha = when {
            isEInk -> if (isOuterArchipelago) 0.24f else 0.18f
            zoomDetailBlend > 0.5f -> 0.09f
            isOuterArchipelago -> 0.17f
            else -> 0.15f
        }
        drawCircle(
            color = beltColor.copy(alpha = beltAlpha),
            radius = gt.orbitRadius,
            center = center,
            style = Stroke(
                width = (if (isOuterArchipelago) 1.05f else 0.85f) * density,
                pathEffect = cache.macroDashEffect
            )
        )
    }

    // 2. Radial Connections from Central Sun to System Galaxies & Habit Mini-Systems
    for (gIdx in buffer.galaxies.indices) {
        val galaxy = buffer.galaxies[gIdx]
        val gt = galaxy.template
        val gCenter = Offset(galaxy.cx, galaxy.cy)
        val isGalActive = activeGalaxyId == gt.data.id
        val isGalDone = gt.data.totalCount > 0 && gt.data.unlockedCount >= gt.data.totalCount
        val ratio = if (gt.data.totalCount > 0) {
            (gt.data.unlockedCount.toFloat() / gt.data.totalCount.toFloat()).coerceIn(0f, 1f)
        } else 0f

        val rayColor = if (isGalDone) lerp(gt.data.accentColor, goldColor, 0.45f) else gt.data.accentColor
        if (isGalDone || isMasterAllUnlocked) {
            val energizedColor = if (isMasterAllUnlocked) goldColor else rayColor
            if (!isEInk) {
                drawLine(
                    color = energizedColor.copy(alpha = if (palette.isDark) 0.22f else 0.13f),
                    start = center,
                    end = gCenter,
                    strokeWidth = 4.6f * density,
                    cap = StrokeCap.Round
                )
            }
            drawLine(
                color = energizedColor.copy(alpha = if (isEInk) 0.90f else 0.88f),
                start = center,
                end = gCenter,
                strokeWidth = 1.9f * density,
                cap = StrokeCap.Round
            )
            if (!isEInk) {
                val t = (beamTravelProgress + gIdx * 0.17f) % 1f
                val fade = sin(t * PI).toFloat().coerceIn(0f, 1f)
                val px = center.x + (gCenter.x - center.x) * t
                val py = center.y + (gCenter.y - center.y) * t
                drawCircle(
                    color = Color.White.copy(alpha = 0.82f * fade),
                    radius = 2.2f * density / currentScale.coerceIn(0.55f, 2f),
                    center = Offset(px, py)
                )
            }
        } else {
            val baseTetherAlpha = if (gt.data.isHabitGalaxy) {
                if (isGalActive) 0.30f else 0.085f + ratio * 0.09f
            } else {
                if (isGalActive) 0.34f else 0.14f + ratio * 0.12f
            }
            drawLine(
                color = rayColor.copy(alpha = baseTetherAlpha * (if (isEInk) 1.5f else 1f)),
                start = center,
                end = gCenter,
                strokeWidth = (if (isGalActive) 1.25f else 0.72f) * density,
                pathEffect = cache.macroDashEffect
            )
        }
    }

    val textPrimaryColor = if (isEInk) Color.Black else if (palette.isDark) Color.White else Color(0xFF0F172A)
    val labelScaleClamp = currentScale.coerceIn(0.45f, 2.8f)
    val moonSizeDivisor = currentScale.coerceIn(0.80f, 2.4f)

    // 3. Galaxies, Nebula Planes, LOD Sub-Rings/Moons, and Always-Legible Galaxy Titles
    for (gIdx in buffer.galaxies.indices) {
        val galaxy = buffer.galaxies[gIdx]
        val gt = galaxy.template
        val gCenter = Offset(galaxy.cx, galaxy.cy)
        val isGalActive = activeGalaxyId == gt.data.id
        val isGalDone = gt.data.totalCount > 0 && gt.data.unlockedCount >= gt.data.totalCount
        val galaxyDim = when {
            activeGalaxyId == null -> 1.0f
            isGalActive -> 1.0f
            else -> 0.54f
        }
        val moonDetailAlpha = if (isGalActive) {
            1.0f
        } else {
            ((currentScale - 0.56f) / 0.42f).coerceIn(0f, 1f)
        } * galaxyDim

        drawGalaxySpiralSchlieren(
            galaxy = galaxy,
            isActive = isGalActive,
            dimAlpha = galaxyDim,
            isDark = palette.isDark,
            isEInk = isEInk,
            brushCache = brushCache
        )

        if (moonDetailAlpha > 0.03f) {
            val ringDetailAlpha = if (isGalActive) maxOf(0.42f, zoomDetailBlend) else 0.22f
            for (rIdx in gt.subRingRadiiPx.indices) {
                val subR = gt.subRingRadiiPx[rIdx]
                drawCircle(
                    color = gt.data.accentColor.copy(
                        alpha = ((if (isEInk) 0.26f else 0.18f) * ringDetailAlpha + 0.05f) * moonDetailAlpha
                    ),
                    radius = subR,
                    center = gCenter,
                    style = Stroke(width = (if (isGalActive) 0.9f else 0.55f) * density)
                )
            }

            drawObsidianGalaxyEdges(
                galaxy = galaxy,
                isActive = isGalActive,
                zoomDetailBlend = zoomDetailBlend,
                dimAlpha = moonDetailAlpha,
                isDark = palette.isDark,
                isEInk = isEInk,
                density = density,
                cache = cache
            )
        }

        drawGalaxyNucleus(
            galaxy = galaxy,
            isActive = isGalActive,
            dimAlpha = galaxyDim,
            pulsePhase = pulsePhase,
            isDark = palette.isDark,
            isEInk = isEInk,
            density = density,
            brushCache = brushCache
        )

        if (labelVisibilityAlpha > 0.04f) {
            val titleTextPx = (12.4f * density) / labelScaleClamp.coerceAtLeast(0.60f)
            val countTextPx = (10.0f * density) / labelScaleClamp.coerceAtLeast(0.60f)
            val labelYOffset = gCenter.y + gt.coreRadiusPx + (14f * density / labelScaleClamp.coerceAtLeast(0.60f))
            val badgeAccent = if (isGalDone) goldColor else gt.data.accentColor
            val rawLabel = gt.data.label
            val shownLabel = if (rawLabel.length > 16) rawLabel.take(15) + "…" else rawLabel
            val badgeText = if (isGalDone) "${gt.data.unlockedCount}/${gt.data.totalCount} ✓" else "${gt.data.unlockedCount}/${gt.data.totalCount}"

            cache.drawText(
                scope = this,
                text = shownLabel,
                x = gCenter.x,
                y = labelYOffset,
                textSizePx = titleTextPx,
                colorArgb = textPrimaryColor.copy(alpha = 0.96f * galaxyDim * labelVisibilityAlpha).toArgb(),
                bold = true
            )
            cache.drawText(
                scope = this,
                text = badgeText,
                x = gCenter.x,
                y = labelYOffset + titleTextPx * 1.12f,
                textSizePx = countTextPx,
                colorArgb = badgeAccent.copy(alpha = 0.96f * galaxyDim * labelVisibilityAlpha).toArgb(),
                bold = isGalDone
            )
        }

        if (moonDetailAlpha > 0.04f) {
            for (mIdx in galaxy.moons.indices) {
                val moon = galaxy.moons[mIdx]
                val mt = moon.template
                val isSel = selectedMoon?.template?.achievement?.id == mt.achievement.id
                val baseMoonR = when {
                    mt.achievement.isUnlocked -> if (isSel) 6.4f else 5.0f
                    mt.isNextMilestone -> if (isSel) 5.8f else 4.4f
                    else -> if (isSel) 5.2f else 3.8f
                } * density
                val drawnMoonR = (baseMoonR / moonSizeDivisor) * (1f + 0.32f * zoomDetailBlend)

                drawOrbMoon(
                    moon = moon,
                    radiusPx = drawnMoonR,
                    isSelected = isSel,
                    dimAlpha = moonDetailAlpha,
                    isDark = palette.isDark,
                    isEInk = isEInk,
                    density = density / moonSizeDivisor
                )

                if ((isGalActive || currentScale >= 1.50f) && zoomDetailBlend > 0.16f) {
                    val labelRaw = mt.shortBadgeLabel
                    val shortTitle = if (labelRaw.length > 15) labelRaw.take(14) + "…" else labelRaw
                    val mTextSize = (9.2f * density / moonSizeDivisor) * 1.08f
                    val mAlpha = ((zoomDetailBlend - 0.16f) / 0.84f).coerceIn(0f, 1f) *
                        when {
                            mt.achievement.isUnlocked || isSel -> 0.96f
                            mt.isNextMilestone -> 0.90f
                            else -> 0.64f
                        } * moonDetailAlpha
                    val textY = moon.my + drawnMoonR + mTextSize * 1.12f
                    cache.drawText(
                        scope = this,
                        text = shortTitle,
                        x = moon.mx,
                        y = textY,
                        textSizePx = mTextSize,
                        colorArgb = textPrimaryColor.copy(alpha = mAlpha).toArgb(),
                        bold = isSel || mt.isNextMilestone
                    )

                    val ach = mt.achievement
                    if (!ach.isUnlocked && !ach.isSecret && ach.currentValue > 0 && ach.targetValue > 1 && !shortTitle.contains("/")) {
                        cache.drawText(
                            scope = this,
                            text = "${ach.currentValue}/${ach.targetValue}",
                            x = moon.mx,
                            y = textY + mTextSize * 1.05f,
                            textSizePx = mTextSize * 0.86f,
                            colorArgb = mt.nodeColor.copy(alpha = (mAlpha * 0.95f).coerceIn(0f, 1f)).toArgb(),
                            bold = true
                        )
                    }
                }
            }
        }
    }

    // 4. Oscillating Frequency Beam from Galaxy/Habit Nucleus to Selected Moon Sphere
    if (selectedMoon != null && beamProgress > 0.01f) {
        val parentGalaxy = buffer.galaxies.getOrNull(selectedMoon.template.galaxyIndex)
        val beamStart = parentGalaxy?.let { Offset(it.cx, it.cy) } ?: center
        val targetX = beamStart.x + (selectedMoon.mx - beamStart.x) * beamProgress
        val targetY = beamStart.y + (selectedMoon.my - beamStart.y) * beamProgress

        val activeColor = selectedMoon.template.nodeColor
        val dx = targetX - beamStart.x
        val dy = targetY - beamStart.y
        val dist = hypot(dx, dy).coerceAtLeast(1f)
        val ux = dx / dist
        val uy = dy / dist
        val nx = -uy
        val ny = ux
        val wavePath = cache.wavePath
        wavePath.rewind()
        val samples = 22
        val maxAmp = (if (isEInk) 1.4f else 2.2f) * density / currentScale.coerceIn(0.85f, 2f)
        for (i in 0..samples) {
            val t = i.toFloat() / samples
            val env = sin(t * PI).toFloat()
            val osc = sin(t * PI * 3.0 - pulsePhase.toDouble()).toFloat() * maxAmp * env
            val d = dist * t
            val px = beamStart.x + ux * d + nx * osc
            val py = beamStart.y + uy * d + ny * osc
            if (i == 0) wavePath.moveTo(px, py) else wavePath.lineTo(px, py)
        }
        drawPath(
            path = wavePath,
            color = activeColor.copy(alpha = if (isEInk) 0.92f else 0.88f),
            style = Stroke(
                width = (1.9f * density) / currentScale.coerceIn(0.85f, 2f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        val reticleR = (10.5f * density) / currentScale.coerceIn(0.85f, 2f)
        drawCircle(
            color = activeColor,
            radius = reticleR,
            center = Offset(selectedMoon.mx, selectedMoon.my),
            style = Stroke(width = (1.8f * density) / currentScale.coerceIn(0.85f, 2f))
        )
    }
}
