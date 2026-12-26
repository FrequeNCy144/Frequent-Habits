package com.example.ui.screens.profile

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal class UniverseDrawCache(density: Float) {
    val wavePath = Path()
    val macroDashEffect = PathEffect.dashPathEffect(floatArrayOf(5f * density, 6f * density), 0f)
    val branchDashEffect = PathEffect.dashPathEffect(floatArrayOf(4f * density, 4f * density), 0f)

    val textPaintNormal = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT
    }
    val textPaintBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    fun drawText(
        scope: DrawScope,
        text: String,
        x: Float,
        y: Float,
        textSizePx: Float,
        colorArgb: Int,
        bold: Boolean = false
    ) {
        val paint = if (bold) textPaintBold else textPaintNormal
        paint.color = colorArgb
        paint.textSize = textSizePx
        scope.drawContext.canvas.nativeCanvas.drawText(text, x, y, paint)
    }
}

internal fun DrawScope.drawGalaxyNucleus(
    galaxy: LiveGalaxyNode,
    isActive: Boolean,
    dimAlpha: Float,
    pulsePhase: Float,
    isDark: Boolean,
    isEInk: Boolean,
    density: Float,
    brushCache: UniverseBrushCache
) {
    val gTemplate = galaxy.template
    val color = gTemplate.data.accentColor
    val gCenter = Offset(galaxy.cx, galaxy.cy)
    val coreR = gTemplate.coreRadiusPx * (if (isActive) 1.08f else 1.0f)
    val total = gTemplate.data.totalCount
    val unlocked = gTemplate.data.unlockedCount
    val is100Percent = total > 0 && unlocked >= total
    val ratio = if (total > 0) (unlocked.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    val masterGold = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    val smoothBreath = 0.5f + 0.5f * sin(pulsePhase.toDouble()).toFloat()

    if (is100Percent && !isEInk) {
        val radiantR = (coreR * 3.4f).coerceAtLeast(1f)
        val haloColor = lerp(color, masterGold, 0.52f)
        val cachedBrush = brushCache.getZeroCenteredRadialBrush(
            radius = radiantR,
            centerColor = haloColor.copy(alpha = (0.50f * dimAlpha).coerceIn(0f, 1f)),
            midColor = haloColor.copy(alpha = (0.22f * dimAlpha).coerceIn(0f, 1f)),
            keySalt = gTemplate.data.orbitIndex * 101 + 7
        )
        withTransform({ translate(left = gCenter.x, top = gCenter.y) }) {
            drawCircle(brush = cachedBrush, radius = radiantR, center = Offset.Zero)
        }

        val rayCount = 8
        val rayLen = coreR * (2.4f + 0.25f * smoothBreath)
        val rayColor = masterGold.copy(alpha = (0.48f + 0.16f * smoothBreath) * dimAlpha)
        for (i in 0 until rayCount) {
            val rayAngle = (2.0 * PI * i / rayCount)
            drawLine(
                color = rayColor,
                start = gCenter,
                end = Offset(
                    gCenter.x + (rayLen * cos(rayAngle)).toFloat(),
                    gCenter.y + (rayLen * sin(rayAngle)).toFloat()
                ),
                strokeWidth = 1.4f * density,
                cap = StrokeCap.Round
            )
        }
    } else if (ratio > 0f && !isEInk) {
        val glowR = (coreR * (1.6f + ratio * 0.8f)).coerceAtLeast(1f)
        val cachedBrush = brushCache.getZeroCenteredRadialBrush(
            radius = glowR,
            centerColor = color.copy(alpha = ((0.09f + ratio * 0.18f) * dimAlpha).coerceIn(0f, 1f)),
            keySalt = gTemplate.data.orbitIndex * 101 + 3
        )
        withTransform({ translate(left = gCenter.x, top = gCenter.y) }) {
            drawCircle(brush = cachedBrush, radius = glowR, center = Offset.Zero)
        }
    }

    val coreFill = when {
        isEInk -> Color.White
        is100Percent -> if (isDark) Color(0xFF1E1B4B) else Color(0xFFFEF3C7)
        isDark -> Color(0xFF0C101A)
        else -> Color(0xFFF1F5F9)
    }

    drawCircle(
        color = coreFill.copy(alpha = 0.95f * dimAlpha),
        radius = coreR,
        center = gCenter
    )

    val rimColor = if (is100Percent) masterGold else color
    val rimAlpha = when {
        is100Percent -> 0.96f
        isActive -> 0.58f
        isEInk -> 0.42f
        else -> 0.28f
    }
    drawCircle(
        color = rimColor.copy(alpha = rimAlpha * dimAlpha),
        radius = coreR,
        center = gCenter,
        style = Stroke(width = (if (is100Percent) 2.4f else 1.4f) * density)
    )

    if (ratio > 0f) {
        drawArc(
            color = (if (is100Percent) masterGold else color).copy(alpha = (if (isEInk) 0.95f else 0.92f) * dimAlpha),
            startAngle = -90f,
            sweepAngle = 360f * ratio,
            useCenter = false,
            topLeft = Offset(gCenter.x - coreR, gCenter.y - coreR),
            size = Size(coreR * 2f, coreR * 2f),
            style = Stroke(width = (if (is100Percent) 3.0f else 2.2f) * density, cap = StrokeCap.Round)
        )
    }

    val innerPearlColor = if (is100Percent) masterGold else color
    val innerPearlAlpha = when {
        is100Percent -> 0.98f
        ratio > 0f -> 0.40f + 0.45f * ratio
        else -> 0.20f
    }
    drawCircle(
        color = innerPearlColor.copy(alpha = innerPearlAlpha * dimAlpha),
        radius = coreR * (if (is100Percent) 0.48f else 0.34f),
        center = gCenter
    )

    if (is100Percent && !isEInk) {
        drawCircle(
            color = Color.White.copy(alpha = 0.88f * dimAlpha),
            radius = coreR * 0.20f,
            center = gCenter
        )
    }
}

internal fun DrawScope.drawOrbMoon(
    moon: LiveMoonNode,
    radiusPx: Float,
    isSelected: Boolean,
    dimAlpha: Float,
    isDark: Boolean,
    isEInk: Boolean,
    density: Float
) {
    val mt = moon.template
    val ach = mt.achievement
    val nColor = mt.nodeColor
    val mCenter = Offset(moon.mx, moon.my)
    val fraction = (ach.currentValue.toFloat() / ach.targetValue.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    if (ach.isUnlocked) {
        if (!isEInk) {
            val bloomR = radiusPx * (if (isSelected) 2.5f else 2.0f)
            drawCircle(
                color = nColor.copy(alpha = (if (isSelected) 0.44f else 0.26f) * dimAlpha),
                radius = bloomR,
                center = mCenter
            )
        }
        drawCircle(
            color = nColor.copy(alpha = dimAlpha),
            radius = radiusPx,
            center = mCenter
        )
        drawCircle(
            color = (if (isEInk) Color.Black else Color.White).copy(alpha = (if (isEInk) 0.55f else 0.78f) * dimAlpha),
            radius = radiusPx,
            center = mCenter,
            style = Stroke(width = (if (isSelected) 1.3f else 0.9f) * density)
        )
        if (!isEInk) {
            drawCircle(
                color = Color.White.copy(alpha = 0.78f * dimAlpha),
                radius = radiusPx * 0.33f,
                center = Offset(mCenter.x - radiusPx * 0.28f, mCenter.y - radiusPx * 0.28f)
            )
        }
    } else {
        val hollowFill = if (isEInk) Color.White else if (isDark) Color(0xFF070B14) else Color(0xFFF1F5F9)
        drawCircle(
            color = hollowFill.copy(alpha = 0.94f * dimAlpha),
            radius = radiusPx,
            center = mCenter
        )

        val rimColor = when {
            mt.isNextMilestone -> nColor.copy(alpha = (if (isEInk) 0.85f else 0.74f) * dimAlpha)
            fraction > 0f -> nColor.copy(alpha = 0.50f * dimAlpha)
            isEInk -> Color(0xFF64748B).copy(alpha = dimAlpha)
            isDark -> Color(0xFF334155).copy(alpha = 0.72f * dimAlpha)
            else -> Color(0xFF94A3B8).copy(alpha = 0.65f * dimAlpha)
        }
        drawCircle(
            color = rimColor,
            radius = radiusPx,
            center = mCenter,
            style = Stroke(width = (if (isSelected || mt.isNextMilestone) 1.4f else 0.95f) * density)
        )

        if (mt.isNextMilestone && !isEInk) {
            drawCircle(
                color = nColor.copy(alpha = 0.34f * dimAlpha),
                radius = radiusPx * 1.48f,
                center = mCenter,
                style = Stroke(width = 0.8f * density)
            )
        }

        if (fraction > 0f) {
            val arcR = radiusPx + 1.2f * density
            drawArc(
                color = nColor.copy(alpha = 0.92f * dimAlpha),
                startAngle = -90f,
                sweepAngle = 360f * fraction,
                useCenter = false,
                topLeft = Offset(mCenter.x - arcR, mCenter.y - arcR),
                size = Size(arcR * 2f, arcR * 2f),
                style = Stroke(width = 1.3f * density, cap = StrokeCap.Round)
            )
        }
    }
}

internal fun DrawScope.drawDeepSpaceBackdrop(
    center: Offset,
    backgroundStars: List<StarFieldParticle>,
    nebulaWisps: List<GalacticWisp>,
    pulsePhase: Float,
    currentScale: Float,
    isDark: Boolean,
    isEInk: Boolean,
    density: Float,
    brushCache: UniverseBrushCache
) {
    if (isEInk || size.width <= 1f || size.height <= 1f) return

    // 1. Wide Deep-Space Atmospheric Wash (fades seamlessly even at 0.18x zoom-out)
    val cosmosWashR = (maxOf(size.width, size.height) * 2.8f).coerceAtLeast(1f)
    val washColorCore = if (isDark) Color(0xFF131B3A) else Color(0xFF6366F1)
    val washColorOuter = if (isDark) Color(0xFF0A0F24) else Color(0xFF0284C7)
    val washBrush = brushCache.getZeroCenteredRadialBrush(
        radius = cosmosWashR,
        centerColor = washColorCore.copy(alpha = if (isDark) 0.40f else 0.045f),
        midColor = washColorOuter.copy(alpha = if (isDark) 0.18f else 0.022f),
        keySalt = 7001
    )
    withTransform({ translate(left = center.x, top = center.y) }) {
        drawCircle(brush = washBrush, radius = cosmosWashR, center = Offset.Zero)
    }

    // 2. Broad Seamless Cosmic Nebula Mist in World Space (never forms isolated patches in a row)
    val wispAlphaScale = if (isDark) 0.90f else 0.38f
    for (i in nebulaWisps.indices) {
        val wisp = nebulaWisps[i]
        val wx = wisp.xNorm * size.width
        val wy = wisp.yNorm * size.height
        val cloudR = (wisp.widthNorm * size.width * 0.56f).coerceAtLeast(1f)
        val aspectY = (wisp.heightNorm * size.height / (cloudR * 2f)).coerceIn(0.35f, 0.95f)
        val baseTint = if (isDark) wisp.tintColor else lerp(wisp.tintColor, Color(0xFF4F46E5), 0.25f)
        val coreAlpha = (wisp.alpha * 1.15f * wispAlphaScale).coerceIn(0f, 0.18f)
        val haloAlpha = (wisp.alpha * 0.45f * wispAlphaScale).coerceIn(0f, 0.10f)

        val cachedWispBrush = brushCache.getZeroCenteredRadialBrush(
            radius = cloudR,
            centerColor = baseTint.copy(alpha = coreAlpha),
            midColor = baseTint.copy(alpha = haloAlpha),
            keySalt = 7100 + i
        )
        withTransform({
            translate(left = wx, top = wy)
            rotate(degrees = wisp.rotationDeg, pivot = Offset.Zero)
            scale(scaleX = 1f, scaleY = aspectY, pivot = Offset.Zero)
        }) {
            drawCircle(brush = cachedWispBrush, radius = cloudR, center = Offset.Zero)
        }
    }

    // 3. Multi-Tier Twinkling World-Space Starfield (moves & zooms naturally with the cosmos)
    val starRadiusScale = (1f / currentScale.coerceIn(0.28f, 1.45f)).coerceAtMost(2.5f)
    val lightInkStar = Color(0xFF334155)
    for (i in backgroundStars.indices) {
        val star = backgroundStars[i]
        val px = star.xNorm * size.width
        val py = star.yNorm * size.height
        val starCenter = Offset(px, py)
        val twinkle = 0.72f + 0.28f * sin((pulsePhase + star.twinklePhase).toDouble()).toFloat()
        val baseR = star.radiusDp * density
        val r = baseR * starRadiusScale
        val resolvedColor = if (isDark) {
            star.colorTint
        } else {
            lerp(star.colorTint, lightInkStar, 0.76f)
        }
        val alpha = (star.baseAlpha * twinkle * (if (isDark) 0.92f else 0.52f)).coerceIn(0.03f, 0.96f)

        when (star.tier) {
            2 -> {
                val baseGlowR = (baseR * 3.6f).coerceAtLeast(1f)
                val cachedStarBrush = brushCache.getZeroCenteredRadialBrush(
                    radius = baseGlowR,
                    centerColor = resolvedColor.copy(alpha = (star.baseAlpha * 0.38f).coerceIn(0f, 0.9f)),
                    midColor = resolvedColor.copy(alpha = (star.baseAlpha * 0.11f).coerceIn(0f, 0.5f)),
                    keySalt = 7300 + i
                )
                withTransform({
                    translate(left = px, top = py)
                    scale(scaleX = starRadiusScale, scaleY = starRadiusScale, pivot = Offset.Zero)
                }) {
                    drawCircle(brush = cachedStarBrush, radius = baseGlowR, center = Offset.Zero)
                }

                val crossArm = r * 3.1f * twinkle
                val crossStroke = (0.62f * density * starRadiusScale).coerceAtLeast(0.5f)
                drawLine(
                    color = resolvedColor.copy(alpha = alpha * 0.72f),
                    start = Offset(px - crossArm, py),
                    end = Offset(px + crossArm, py),
                    strokeWidth = crossStroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = resolvedColor.copy(alpha = alpha * 0.72f),
                    start = Offset(px, py - crossArm),
                    end = Offset(px, py + crossArm),
                    strokeWidth = crossStroke,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = resolvedColor.copy(alpha = alpha),
                    radius = r * 1.15f,
                    center = starCenter
                )
            }
            1 -> {
                drawCircle(
                    color = resolvedColor.copy(alpha = alpha * 0.20f),
                    radius = r * 2.15f,
                    center = starCenter
                )
                drawCircle(
                    color = resolvedColor.copy(alpha = alpha),
                    radius = r,
                    center = starCenter
                )
            }
            else -> {
                drawCircle(
                    color = resolvedColor.copy(alpha = alpha),
                    radius = r,
                    center = starCenter
                )
            }
        }
    }
}

internal fun DrawScope.drawCentralSunCorona(
    center: Offset,
    accentColor: Color,
    isMasterAllUnlocked: Boolean,
    hasAnyCompletedGalaxy: Boolean,
    pulsePhase: Float,
    coronaAngleDeg: Float,
    isDark: Boolean,
    isEInk: Boolean,
    density: Float,
    brushCache: UniverseBrushCache
) {
    if (isEInk) return
    val breath = 0.5f + 0.5f * sin(pulsePhase.toDouble()).toFloat()
    val goldColor = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    val primaryTint = if (isMasterAllUnlocked) goldColor else if (hasAnyCompletedGalaxy) lerp(accentColor, goldColor, 0.30f) else accentColor
    val secondaryTint = if (isMasterAllUnlocked) Color(0xFFF59E0B) else lerp(primaryTint, Color(0xFF38BDF8), 0.35f)
    val coronaR = ((if (isMasterAllUnlocked) 124f else 90f) * density).coerceAtLeast(1f)
    val intensity = when {
        isMasterAllUnlocked -> if (isDark) 0.54f else 0.30f
        hasAnyCompletedGalaxy -> if (isDark) 0.28f else 0.15f
        isDark -> 0.24f
        else -> 0.12f
    }

    val sunBrush = brushCache.getZeroCenteredRadialBrush(
        radius = coronaR,
        centerColor = primaryTint.copy(alpha = intensity.coerceIn(0f, 1f)),
        midColor = secondaryTint.copy(alpha = (intensity * 0.42f).coerceIn(0f, 1f)),
        keySalt = 9001 + (if (isMasterAllUnlocked) 2 else if (hasAnyCompletedGalaxy) 1 else 0)
    )
    withTransform({ translate(left = center.x, top = center.y) }) {
        drawCircle(brush = sunBrush, radius = coronaR, center = Offset.Zero)
    }

    // Smooth continuous elliptical solar corona wings (coronaAngleDeg wraps seamlessly 0..360 -> never snaps!)
    val flareR = (66f * density).coerceAtLeast(1f)
    val wingBrush1 = brushCache.getZeroCenteredRadialBrush(
        radius = flareR,
        centerColor = primaryTint.copy(alpha = (intensity * 0.70f).coerceIn(0f, 1f)),
        keySalt = 9101 + (if (isMasterAllUnlocked) 2 else 0)
    )
    val wingBrush2 = brushCache.getZeroCenteredRadialBrush(
        radius = (flareR * 0.88f).coerceAtLeast(1f),
        centerColor = secondaryTint.copy(alpha = (intensity * 0.56f).coerceIn(0f, 1f)),
        keySalt = 9102 + (if (isMasterAllUnlocked) 2 else 0)
    )

    withTransform({
        translate(left = center.x, top = center.y)
        rotate(degrees = coronaAngleDeg, pivot = Offset.Zero)
        scale(scaleX = 1f, scaleY = 0.38f, pivot = Offset.Zero)
    }) {
        drawCircle(brush = wingBrush1, radius = flareR, center = Offset.Zero)
    }
    withTransform({
        translate(left = center.x, top = center.y)
        rotate(degrees = -coronaAngleDeg + 62f, pivot = Offset.Zero)
        scale(scaleX = 1f, scaleY = 0.34f, pivot = Offset.Zero)
    }) {
        drawCircle(brush = wingBrush2, radius = (flareR * 0.88f).coerceAtLeast(1f), center = Offset.Zero)
    }

    if (isMasterAllUnlocked) {
        val outerRingR = (50f + 4f * breath) * density
        drawCircle(
            color = goldColor.copy(alpha = (0.38f + 0.24f * breath)),
            radius = outerRingR,
            center = center,
            style = Stroke(width = 1.8f * density)
        )
    }
}

internal fun DrawScope.drawGalaxySpiralSchlieren(
    galaxy: LiveGalaxyNode,
    isActive: Boolean,
    dimAlpha: Float,
    isDark: Boolean,
    isEInk: Boolean,
    brushCache: UniverseBrushCache
) {
    if (isEInk) return
    val gt = galaxy.template
    val gCenter = Offset(galaxy.cx, galaxy.cy)
    val accent = gt.data.accentColor
    val total = gt.data.totalCount
    val unlocked = gt.data.unlockedCount
    val ratio = if (total > 0) (unlocked.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    val is100Percent = total > 0 && unlocked >= total

    val wispSpanR = maxOf(gt.outerMoonRadiusPx * 1.32f, gt.coreRadiusPx * 4.4f).coerceAtLeast(1f)
    val goldColor = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    val nebulaColor = if (is100Percent) lerp(accent, goldColor, 0.38f) else accent
    val baseStrength = when {
        is100Percent -> if (isDark) 0.26f else 0.14f
        isActive -> if (isDark) 0.18f + ratio * 0.08f else 0.10f + ratio * 0.05f
        else -> if (isDark) 0.10f + ratio * 0.08f else 0.055f + ratio * 0.04f
    } * dimAlpha

    // 1. Soft spherical galactic haze (cached)
    val hazeBrush = brushCache.getZeroCenteredRadialBrush(
        radius = wispSpanR,
        centerColor = nebulaColor.copy(alpha = baseStrength.coerceIn(0f, 0.45f)),
        midColor = nebulaColor.copy(alpha = (baseStrength * 0.35f).coerceIn(0f, 0.25f)),
        keySalt = gt.data.orbitIndex * 401 + (if (is100Percent) 17 else 3)
    )
    withTransform({ translate(left = gCenter.x, top = gCenter.y) }) {
        drawCircle(brush = hazeBrush, radius = wispSpanR, center = Offset.Zero)
    }

    // 2. Two tilted elliptical dust planes following galaxy's real orbit angle (ZERO rotating drawArc sticks / ZERO snap-back!)
    val baseSpinDeg = Math.toDegrees(galaxy.orbitAngleRad).toFloat()
    val armTint = lerp(nebulaColor, if (isDark) Color.White else Color(0xFF4F46E5), 0.18f)
    for (arm in 0..1) {
        val tiltDeg = baseSpinDeg + arm * 58f
        val armRadius = (wispSpanR * (if (arm == 0) 0.94f else 0.72f)).coerceAtLeast(1f)
        val armBrush = brushCache.getZeroCenteredRadialBrush(
            radius = armRadius,
            centerColor = armTint.copy(alpha = (baseStrength * 0.82f).coerceIn(0f, 0.40f)),
            midColor = nebulaColor.copy(alpha = (baseStrength * 0.32f).coerceIn(0f, 0.20f)),
            keySalt = gt.data.orbitIndex * 401 + 20 + arm + (if (is100Percent) 100 else 0)
        )
        withTransform({
            translate(left = gCenter.x, top = gCenter.y)
            rotate(degrees = tiltDeg, pivot = Offset.Zero)
            scale(scaleX = 1f, scaleY = if (arm == 0) 0.42f else 0.32f, pivot = Offset.Zero)
        }) {
            drawCircle(brush = armBrush, radius = armRadius, center = Offset.Zero)
        }
    }
}
