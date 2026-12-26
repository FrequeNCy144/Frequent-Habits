package com.example.ui.screens.today

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HabitStreakFlame
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.SuccessGreen
import kotlin.math.PI
import kotlin.math.sin

/**
 * Direct kinetic energy handoff triggered the exact instant the daily progress bar reaches its
 * right edge (100%):
 *
 * - Phase 1 (0.00 -> 0.36): Impact flash right on the progress bar's right cap morphs immediately
 *   into 3 tight braided frequency filaments that pour out of the green bar tip and smoothly
 *   shift from emerald green into the streak badge's orange-red BEFORE touching the badge.
 * - Phase 2 (0.18 -> 0.76): Dual symmetric orange-red comet traces race around the top & bottom
 *   of the chip's 13.dp rounded frame, colliding cleanly at its right edge.
 * - Phase 3 (0.50 -> 1.00): Two razor-clean expanding rounded-rect resonance echoes in the streak
 *   badge's orange-red color radiate outward from the chip's exact silhouette.
 */
@Composable
fun TodayProgressEnergyOverlay(
    energyVal: Float,
    progressBarPos: Pair<Offset, Size>?,
    streakChipPos: Pair<Offset, Size>?,
    accentColor: Color = PrimaryViolet,
    isEInk: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (isEInk || energyVal <= 0f || energyVal >= 1f) return

    val reusable = remember {
        object {
            val strandA = Path()
            val strandB = Path()
            val strandC = Path()
            val topFull = Path()
            val bottomFull = Path()
            val topSeg = Path()
            val bottomSeg = Path()
            val topMeasure = PathMeasure()
            val bottomMeasure = PathMeasure()
        }
    }

    Canvas(modifier = modifier) {
        val pBar = progressBarPos ?: return@Canvas
        val sChip = streakChipPos ?: return@Canvas
        if (size.width <= 1f || size.height <= 1f) return@Canvas

        // Start slightly inside the bar's right cap so the wave visibly pours out of the bar
        val barRightEdgeX = pBar.first.x + pBar.second.width
        val startX = barRightEdgeX - 10.dp.toPx()
        val pCenterY = pBar.first.y + pBar.second.height * 0.5f

        val sLeft = sChip.first.x
        val sRight = sChip.first.x + sChip.second.width
        val sTop = sChip.first.y
        val sBottom = sChip.first.y + sChip.second.height
        val sWidth = sChip.second.width
        val sHeight = sChip.second.height
        val sCenterY = sTop + sHeight * 0.5f

        val dockX = sLeft + 2.dp.toPx()
        val dx = dockX - startX
        if (dx <= 1f) return@Canvas

        val emeraldBright = lerp(SuccessGreen, Color.White, 0.24f)
        val midBridgeOrange = lerp(emeraldBright, HabitStreakFlame, 0.55f)
        val flameCore = HabitStreakFlame // #FF5E00 badge orange-red
        val flameDeepOrangeRed = lerp(HabitStreakFlame, Color(0xFFFF2E00), 0.35f)
        val flameHotCore = lerp(HabitStreakFlame, Color(0xFFFFA552), 0.42f)

        val masterFade = if (energyVal <= 0.80f) {
            1f
        } else {
            val t = ((energyVal - 0.80f) / 0.20f).coerceIn(0f, 1f)
            1f - t * t
        }

        // Phase 0: Immediate departure spark right at the progress bar's right edge (0.00 -> 0.16)
        if (energyVal <= 0.16f) {
            val t = (energyVal / 0.16f).coerceIn(0f, 1f)
            val sparkAlpha = (1f - t) * (1f - t) * masterFade
            val radius = (6.dp.toPx() + 9.dp.toPx() * t)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.92f * sparkAlpha),
                        emeraldBright.copy(alpha = 0.55f * sparkAlpha),
                        Color.Transparent
                    ),
                    center = Offset(barRightEdgeX, pCenterY),
                    radius = radius
                ),
                radius = radius,
                center = Offset(barRightEdgeX, pCenterY)
            )
        }

        // Phase 1: Direct braided energy transfer from bar tip -> streak chip (0.00 -> 0.36)
        // Gradient is anchored strictly to [startX .. dockX] so energy shifts Green -> Orange-Red
        // across the gap and arrives at the streak badge ALREADY pure orange-red.
        if (energyVal <= 0.36f) {
            val headT = (energyVal / 0.19f).coerceIn(0f, 1f)
            val easedHead = 1f - (1f - headT) * (1f - headT) * (1f - headT)
            val tailT = ((energyVal - 0.10f) / 0.26f).coerceIn(0f, 1f)
            val easedTail = tailT * tailT

            if (easedHead > easedTail + 0.01f) {
                val segStartX = startX + dx * easedTail
                val segEndX = startX + dx * easedHead
                val bridgeAlpha = (1f - ((energyVal - 0.24f) / 0.12f).coerceIn(0f, 1f)) * masterFade

                val steps = 18
                val ampPx = 4.2.dp.toPx()
                val spin = energyVal * 8.5f * PI.toFloat()

                reusable.strandA.reset()
                reusable.strandB.reset()
                reusable.strandC.reset()

                for (i in 0..steps) {
                    val f = i.toFloat() / steps
                    val u = easedTail + (easedHead - easedTail) * f
                    val x = startX + dx * u
                    val baseY = pCenterY + (sCenterY - pCenterY) * u
                    val pinch = sin(u * PI).toFloat().coerceIn(0f, 1f)
                    val angle = u * 2.0f * PI.toFloat() - spin
                    val yA = baseY + sin(angle) * ampPx * pinch
                    val yB = baseY + sin(angle + (2f * PI.toFloat() / 3f)) * ampPx * pinch
                    val yC = baseY + sin(angle + (4f * PI.toFloat() / 3f)) * ampPx * 0.65f * pinch

                    if (i == 0) {
                        reusable.strandA.moveTo(x, yA)
                        reusable.strandB.moveTo(x, yB)
                        reusable.strandC.moveTo(x, yC)
                    } else {
                        reusable.strandA.lineTo(x, yA)
                        reusable.strandB.lineTo(x, yB)
                        reusable.strandC.lineTo(x, yC)
                    }
                }

                val bridgeEndX = dockX.coerceAtLeast(startX + 1f)
                val coreBrush = Brush.horizontalGradient(
                    colorStops = arrayOf(
                        0.00f to emeraldBright.copy(alpha = 0.72f * bridgeAlpha),
                        0.28f to emeraldBright.copy(alpha = 0.90f * bridgeAlpha),
                        0.52f to midBridgeOrange.copy(alpha = 0.95f * bridgeAlpha),
                        0.74f to flameCore.copy(alpha = 0.98f * bridgeAlpha),
                        0.92f to flameDeepOrangeRed.copy(alpha = bridgeAlpha),
                        1.00f to lerp(flameCore, Color.White, 0.30f).copy(alpha = bridgeAlpha)
                    ),
                    startX = startX,
                    endX = bridgeEndX
                )
                val haloBrush = Brush.horizontalGradient(
                    colorStops = arrayOf(
                        0.00f to Color.Transparent,
                        0.26f to emeraldBright.copy(alpha = 0.32f * bridgeAlpha),
                        0.55f to midBridgeOrange.copy(alpha = 0.38f * bridgeAlpha),
                        0.80f to flameCore.copy(alpha = 0.50f * bridgeAlpha),
                        1.00f to flameDeepOrangeRed.copy(alpha = 0.52f * bridgeAlpha)
                    ),
                    startX = startX,
                    endX = bridgeEndX
                )

                drawLine(
                    brush = haloBrush,
                    start = Offset(segStartX, pCenterY),
                    end = Offset(segEndX, pCenterY + (sCenterY - pCenterY) * easedHead),
                    strokeWidth = 6.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawPath(reusable.strandA, haloBrush, style = Stroke(3.8.dp.toPx(), cap = StrokeCap.Round))
                drawPath(reusable.strandB, haloBrush, style = Stroke(3.2.dp.toPx(), cap = StrokeCap.Round))
                drawPath(reusable.strandC, coreBrush, style = Stroke(0.95.dp.toPx(), cap = StrokeCap.Round))
                drawPath(reusable.strandB, coreBrush, style = Stroke(1.3.dp.toPx(), cap = StrokeCap.Round))
                drawPath(reusable.strandA, coreBrush, style = Stroke(1.65.dp.toPx(), cap = StrokeCap.Round))

                // Bright leading photon dot: turns badge orange-red BEFORE reaching the streak chip
                if (headT < 0.98f) {
                    val tipY = pCenterY + (sCenterY - pCenterY) * easedHead
                    val tipProgressToFlame = (easedHead / 0.72f).coerceIn(0f, 1f)
                    val tipColor = lerp(emeraldBright, flameCore, tipProgressToFlame)
                    drawCircle(
                        color = tipColor.copy(alpha = 0.58f * bridgeAlpha),
                        radius = 5.5.dp.toPx(),
                        center = Offset(segEndX, tipY)
                    )
                    drawCircle(
                        color = lerp(tipColor, Color.White, 0.55f).copy(alpha = 0.98f * bridgeAlpha),
                        radius = 2.2.dp.toPx(),
                        center = Offset(segEndX, tipY)
                    )
                }
            }
        }

        // Docking entry spark at the left edge of the streak chip (0.17 -> 0.34) — pure badge orange-red
        if (energyVal in 0.17f..0.34f) {
            val dt = ((energyVal - 0.17f) / 0.17f).coerceIn(0f, 1f)
            val alpha = (1f - dt) * (1f - dt) * masterFade
            val radius = 5.dp.toPx() + 9.dp.toPx() * dt
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        lerp(flameCore, Color.White, 0.45f).copy(alpha = 0.95f * alpha),
                        flameCore.copy(alpha = 0.72f * alpha),
                        Color.Transparent
                    ),
                    center = Offset(sLeft + 1.dp.toPx(), sCenterY),
                    radius = radius
                ),
                radius = radius,
                center = Offset(sLeft + 1.dp.toPx(), sCenterY)
            )
        }

        // Phase 2: Dual symmetric orange-red comet traces splitting around top & bottom chip frame (0.18 -> 0.76)
        if (energyVal in 0.18f..0.76f) {
            val rawT = ((energyVal - 0.18f) / 0.56f).coerceIn(0f, 1f)
            val headFrac = (rawT * 1.32f).coerceIn(0f, 1f).let { 1f - (1f - it) * (1f - it) }
            val tailFrac = ((rawT - 0.22f) / 0.78f).coerceIn(0f, 1f).let { it * it }

            if (headFrac > tailFrac + 0.005f) {
                val r = 13.dp.toPx().coerceAtMost(sHeight * 0.5f)
                val inset = 0.6.dp.toPx()
                val l = sLeft + inset
                val ri = sRight - inset
                val t = sTop + inset
                val b = sBottom - inset

                reusable.topFull.reset()
                reusable.topFull.apply {
                    moveTo(l, sCenterY)
                    lineTo(l, t + r)
                    quadraticTo(l, t, l + r, t)
                    lineTo(ri - r, t)
                    quadraticTo(ri, t, ri, t + r)
                    lineTo(ri, sCenterY)
                }
                reusable.bottomFull.reset()
                reusable.bottomFull.apply {
                    moveTo(l, sCenterY)
                    lineTo(l, b - r)
                    quadraticTo(l, b, l + r, b)
                    lineTo(ri - r, b)
                    quadraticTo(ri, b, ri, b - r)
                    lineTo(ri, sCenterY)
                }

                reusable.topMeasure.setPath(reusable.topFull, false)
                reusable.bottomMeasure.setPath(reusable.bottomFull, false)

                val topLen = reusable.topMeasure.length
                val botLen = reusable.bottomMeasure.length
                reusable.topSeg.reset()
                reusable.bottomSeg.reset()
                reusable.topMeasure.getSegment(topLen * tailFrac, topLen * headFrac, reusable.topSeg, true)
                reusable.bottomMeasure.getSegment(botLen * tailFrac, botLen * headFrac, reusable.bottomSeg, true)

                val cometAlpha = (1f - ((rawT - 0.78f) / 0.22f).coerceIn(0f, 1f)) * masterFade
                val cometBrush = Brush.horizontalGradient(
                    colorStops = arrayOf(
                        0.00f to flameDeepOrangeRed.copy(alpha = 0.68f * cometAlpha),
                        0.38f to flameCore.copy(alpha = 0.96f * cometAlpha),
                        0.78f to flameHotCore.copy(alpha = 0.98f * cometAlpha),
                        1.00f to Color.White.copy(alpha = 0.95f * cometAlpha)
                    ),
                    startX = l,
                    endX = ri.coerceAtLeast(l + 1f)
                )
                val cometHalo = Brush.horizontalGradient(
                    colors = listOf(
                        flameDeepOrangeRed.copy(alpha = 0.34f * cometAlpha),
                        flameCore.copy(alpha = 0.44f * cometAlpha),
                        flameHotCore.copy(alpha = 0.46f * cometAlpha)
                    ),
                    startX = l,
                    endX = ri.coerceAtLeast(l + 1f)
                )

                drawPath(reusable.topSeg, cometHalo, style = Stroke(4.4.dp.toPx(), cap = StrokeCap.Round))
                drawPath(reusable.bottomSeg, cometHalo, style = Stroke(4.4.dp.toPx(), cap = StrokeCap.Round))
                drawPath(reusable.topSeg, cometBrush, style = Stroke(1.9.dp.toPx(), cap = StrokeCap.Round))
                drawPath(reusable.bottomSeg, cometBrush, style = Stroke(1.9.dp.toPx(), cap = StrokeCap.Round))

                if (headFrac in 0.03f..0.97f) {
                    val topTip = reusable.topMeasure.getPosition(topLen * headFrac)
                    val botTip = reusable.bottomMeasure.getPosition(botLen * headFrac)
                    for (tip in listOf(topTip, botTip)) {
                        drawCircle(
                            color = flameCore.copy(alpha = 0.56f * cometAlpha),
                            radius = 4.2.dp.toPx(),
                            center = tip
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.96f * cometAlpha),
                            radius = 1.85.dp.toPx(),
                            center = tip
                        )
                    }
                }
            }
        }

        // Crisp collision shimmer when the dual comets meet at the chip's right edge (0.54 -> 0.72)
        if (energyVal in 0.54f..0.72f) {
            val ct = ((energyVal - 0.54f) / 0.18f).coerceIn(0f, 1f)
            val cAlpha = sin(ct * PI).toFloat().coerceIn(0f, 1f) * masterFade
            val radius = 4.dp.toPx() + 6.dp.toPx() * ct
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        lerp(flameCore, Color.White, 0.45f).copy(alpha = 0.90f * cAlpha),
                        flameCore.copy(alpha = 0.55f * cAlpha),
                        Color.Transparent
                    ),
                    center = Offset(sRight, sCenterY),
                    radius = radius
                ),
                radius = radius,
                center = Offset(sRight, sCenterY)
            )
        }

        // Phase 3: Clean silhouette-matched expanding rounded-rect resonance echoes around the chip (0.50 -> 1.00)
        // Both expanding pulse rings match the streak badge's orange-red color.
        if (energyVal >= 0.50f) {
            val echoT = ((energyVal - 0.50f) / 0.50f).coerceIn(0f, 1f)
            val eased = 1f - (1f - echoT) * (1f - echoT) * (1f - echoT)
            val cornerBase = 13.dp.toPx()

            val spread1 = eased * 11.5.dp.toPx()
            val alpha1 = (1f - eased) * 0.86f * masterFade
            drawRoundRect(
                color = flameCore.copy(alpha = alpha1),
                topLeft = Offset(sLeft - spread1, sTop - spread1),
                size = Size(sWidth + spread1 * 2f, sHeight + spread1 * 2f),
                cornerRadius = CornerRadius(cornerBase + spread1 * 0.85f, cornerBase + spread1 * 0.85f),
                style = Stroke(width = (1.8f * (1f - eased * 0.45f)).dp.toPx())
            )

            if (echoT > 0.16f) {
                val echo2T = ((echoT - 0.16f) / 0.84f).coerceIn(0f, 1f)
                val eased2 = 1f - (1f - echo2T) * (1f - echo2T)
                val spread2 = eased2 * 6.8.dp.toPx()
                val alpha2 = (1f - eased2) * 0.68f * masterFade
                drawRoundRect(
                    color = flameDeepOrangeRed.copy(alpha = alpha2),
                    topLeft = Offset(sLeft - spread2, sTop - spread2),
                    size = Size(sWidth + spread2 * 2f, sHeight + spread2 * 2f),
                    cornerRadius = CornerRadius(cornerBase + spread2 * 0.85f, cornerBase + spread2 * 0.85f),
                    style = Stroke(width = 1.15.dp.toPx())
                )
            }
        }
    }
}
