package com.example.ui.screens.today

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Four independent, silky harmonic resonance strands flowing inside the solid-color
 * daily progress bar. Long, graceful wavelengths and coprime loop durations give an
 * organic, studio-grade braided acoustic feel without visual clutter behind the label.
 *
 * - [pulseVal] (1f -> 0f): softly energizes amplitude on each habit increment.
 * - [impactRecoil] (0f -> 1f): fires the instant the animated fill reaches the right edge
 *   (100%), sparking a right-cap contact bloom and sending a clean harmonic echo wave
 *   rebounding right-to-left while forward energy discharges into the streak chip.
 */
@Composable
fun TodayProgressWaveCanvas(
    displayFraction: Float,
    isAllDone: Boolean,
    pulseVal: Float,
    impactRecoil: Float,
    isEInk: Boolean,
    modifier: Modifier = Modifier
) {
    if (isEInk) return

    val transition = rememberInfiniteTransition(label = "multi_freq_waves")
    val twoPi = (2.0 * PI).toFloat()

    // Four coprime loop periods in opposing directions for seamless, non-repeating braiding
    val phaseCarrier by transition.animateFloat(
        initialValue = 0f,
        targetValue = twoPi,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3670, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveCarrier"
    )
    val phaseCounter by transition.animateFloat(
        initialValue = twoPi,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4790, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveCounter"
    )
    val phaseHarmonic by transition.animateFloat(
        initialValue = 0f,
        targetValue = twoPi,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2950, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveHarmonic"
    )
    val phaseSub by transition.animateFloat(
        initialValue = twoPi,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6410, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveSub"
    )

    // Pre-allocate Path & coordinate buffers across frames to avoid GC churn at 60fps
    val paths = remember {
        object {
            val carrier = Path()
            val counter = Path()
            val harmonic = Path()
            val sub = Path()
            val silkRibbon = Path()
            var ribbonXs = FloatArray(96)
            var ribbonYs = FloatArray(96)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (size.width <= 8f || size.height <= 4f) return@Canvas

        val w = size.width
        val h = size.height
        val midY = h * 0.5f

        val recoilActive = impactRecoil > 0.001f && impactRecoil < 0.999f
        // Echo crest ripples cleanly from RIGHT (1f) back to LEFT (0f) right after right-edge contact
        val recoilCrestX = 1f - impactRecoil
        val recoilFade = if (recoilActive) {
            val fade = 1f - impactRecoil
            fade * fade
        } else 0f

        // Smooth approaching charge as fill accelerates into 100%
        val approachingCharge = if (isAllDone && displayFraction < 0.995f) {
            ((displayFraction - 0.5f) / 0.5f).coerceIn(0f, 1f)
        } else 0f

        val baseAmp = h * (if (isAllDone) 0.165f else 0.175f)
        val surgeFactor = 1f + 0.38f * pulseVal + 0.34f * recoilFade + 0.22f * approachingCharge
        val step = 3.5f.coerceAtLeast(w / 72f)

        // Long, graceful wavelengths so the waves read as flowing silk rather than busy squiggles
        val wlCarrier = 92.dp.toPx()
        val wlCounter = 72.dp.toPx()
        val wlHarmonic = 50.dp.toPx()
        val wlSub = 136.dp.toPx()

        paths.carrier.reset()
        paths.counter.reset()
        paths.harmonic.reset()
        paths.sub.reset()
        paths.silkRibbon.reset()

        var count = 0
        var x = 0f
        var first = true
        while (true) {
            val cx = x.coerceAtMost(w)
            val norm = (cx / w).coerceIn(0f, 1f)

            // Smooth rounded-cap envelope so strands pinch gently near the left end
            val leftPinch = (norm / 0.12f).coerceIn(0f, 1f).let { it * it * (3f - 2f * it) }
            val rightPinch = if (displayFraction >= 0.992f) {
                ((1f - norm) / 0.10f).coerceIn(0f, 1f).let { it * it * (3f - 2f * it) }
            } else {
                // While filling, let the waves breathe right up into the advancing leading tip
                0.78f + 0.34f * norm
            }
            val endEnvelope = 0.28f + 0.72f * leftPinch * rightPinch

            // Local standing-wave swell trailing the right-to-left impact echo
            val localEcho = if (recoilActive) {
                val dist = abs(norm - recoilCrestX)
                val band = (1f - dist / 0.26f).coerceIn(0f, 1f)
                1f + 0.48f * band * band * (1f - impactRecoil * 0.65f)
            } else 1f

            // Slow, organic breathing modulation along the bar with strictly periodic whole-cycle phase offsets
            val breathA = 0.72f + 0.28f * sin(norm * twoPi * 0.75f + phaseSub)
            val breathB = 0.68f + 0.32f * cos(norm * twoPi * 0.95f - phaseCounter)
            val breathC = 0.58f + 0.42f * sin(norm * twoPi * 1.25f + phaseHarmonic)

            val rawCarrier = sin((cx / wlCarrier) * twoPi - phaseCarrier) * breathA
            val rawCounter = sin((cx / wlCounter) * twoPi - phaseCounter + 1.9f) * breathB
            val rawHarmonic = cos((cx / wlHarmonic) * twoPi - phaseHarmonic + 0.7f) * breathC
            val rawSub = sin((cx / wlSub) * twoPi - phaseSub + 2.6f)

            // Briefly align counter-braid into clean symmetry as the impact echo sweeps back
            val align = recoilFade * 0.48f
            val amp = baseAmp * surgeFactor * endEnvelope * localEcho

            val yCarrier = midY + rawCarrier * amp
            val yCounter = midY + (rawCounter * (1f - align) - rawCarrier * align) * (amp * 0.84f)
            val yHarmonic = midY + rawHarmonic * (amp * 0.52f)
            val ySub = midY + rawSub * (baseAmp * 0.92f) * endEnvelope * (1f + 0.18f * pulseVal)

            if (first) {
                paths.carrier.moveTo(cx, yCarrier)
                paths.counter.moveTo(cx, yCounter)
                paths.harmonic.moveTo(cx, yHarmonic)
                paths.sub.moveTo(cx, ySub)
                paths.silkRibbon.moveTo(cx, yCarrier)
                first = false
            } else {
                paths.carrier.lineTo(cx, yCarrier)
                paths.counter.lineTo(cx, yCounter)
                paths.harmonic.lineTo(cx, yHarmonic)
                paths.sub.lineTo(cx, ySub)
                paths.silkRibbon.lineTo(cx, yCarrier)
            }
            if (count >= paths.ribbonXs.size) {
                paths.ribbonXs = paths.ribbonXs.copyOf(paths.ribbonXs.size * 2)
                paths.ribbonYs = paths.ribbonYs.copyOf(paths.ribbonYs.size * 2)
            }
            paths.ribbonXs[count] = cx
            paths.ribbonYs[count] = yCounter
            count++

            if (cx >= w) break
            x += step
        }

        // Close delicate translucent ribbon between the primary carrier & opposing counter wave
        for (i in count - 1 downTo 0) {
            paths.silkRibbon.lineTo(paths.ribbonXs[i], paths.ribbonYs[i])
        }
        paths.silkRibbon.close()

        // Horizontal feathering keeps both ends clean and leaves the center progress label crisp
        fun waveBrush(peakAlpha: Float, rightBoost: Float = 1f): Brush {
            val clamped = peakAlpha.coerceIn(0f, 0.95f)
            val rightAlpha = (clamped * rightBoost).coerceIn(0f, 0.98f)
            return Brush.horizontalGradient(
                colorStops = arrayOf(
                    0.00f to Color.White.copy(alpha = clamped * 0.08f),
                    0.14f to Color.White.copy(alpha = clamped * 0.92f),
                    0.50f to Color.White.copy(alpha = clamped * 0.72f),
                    0.86f to Color.White.copy(alpha = rightAlpha),
                    1.00f to Color.White.copy(
                        alpha = if (displayFraction >= 0.992f) rightAlpha * 0.24f else rightAlpha
                    )
                ),
                startX = 0f,
                endX = w
            )
        }

        val rightTipBoost = 1f + 0.35f * approachingCharge + 0.30f * recoilFade

        // 1. Subtle silky interference band caught between carrier & counter strand
        drawPath(
            path = paths.silkRibbon,
            brush = waveBrush(0.065f + 0.035f * pulseVal + 0.055f * recoilFade, rightTipBoost)
        )

        // 2. Deep slow sub-harmonic whisper line
        drawPath(
            path = paths.sub,
            brush = waveBrush(0.11f + 0.06f * pulseVal + 0.08f * recoilFade),
            style = Stroke(width = 0.75.dp.toPx(), cap = StrokeCap.Round)
        )

        // 3. Delicate higher harmonic overtone
        drawPath(
            path = paths.harmonic,
            brush = waveBrush(0.14f + 0.09f * pulseVal + 0.11f * recoilFade, rightTipBoost),
            style = Stroke(width = 0.75.dp.toPx(), cap = StrokeCap.Round)
        )

        // 4. Opposing counter-braid strand (soft glow + crisp core)
        drawPath(
            path = paths.counter,
            brush = waveBrush(0.075f + 0.06f * pulseVal + 0.09f * recoilFade, rightTipBoost),
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = paths.counter,
            brush = waveBrush(0.24f + 0.13f * pulseVal + 0.18f * recoilFade, rightTipBoost),
            style = Stroke(width = 1.05.dp.toPx(), cap = StrokeCap.Round)
        )

        // 5. Primary luminous carrier strand (silky aura + razor-clean ribbon)
        drawPath(
            path = paths.carrier,
            brush = waveBrush(0.10f + 0.09f * pulseVal + 0.14f * recoilFade, rightTipBoost),
            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = paths.carrier,
            brush = waveBrush(0.35f + 0.18f * pulseVal + 0.24f * recoilFade, rightTipBoost),
            style = Stroke(width = 1.25.dp.toPx(), cap = StrokeCap.Round)
        )

        // 6. Subtle internal top glass highlight line for refined depth on flat solid fill
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.18f + 0.10f * recoilFade),
                    Color.Transparent
                )
            ),
            start = Offset(10.dp.toPx().coerceAtMost(w * 0.25f), 1.5.dp.toPx()),
            end = Offset((w - 10.dp.toPx()).coerceAtLeast(w * 0.75f), 1.5.dp.toPx()),
            strokeWidth = 0.9.dp.toPx(),
            cap = StrokeCap.Round
        )

        // 7. Right-edge contact bloom + smooth right-to-left rebound echo upon hitting 100%
        if (recoilActive) {
            val headX = w * recoilCrestX
            val echoSpan = (w * 0.28f).coerceAtLeast(32.dp.toPx())
            drawRect(
                brush = Brush.horizontalGradient(
                    colorStops = arrayOf(
                        0.00f to Color.Transparent,
                        0.50f to Color.White.copy(alpha = 0.28f * recoilFade),
                        1.00f to Color.Transparent
                    ),
                    startX = headX - echoSpan,
                    endX = headX + echoSpan * 0.55f
                )
            )

            // Crisp right-cap compression bloom during initial contact (hands off straight into overlay bridge)
            if (impactRecoil < 0.38f) {
                val sparkT = 1f - (impactRecoil / 0.38f)
                val sparkAlpha = sparkT * sparkT
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.88f * sparkAlpha),
                            Color.White.copy(alpha = 0.30f * sparkAlpha),
                            Color.Transparent
                        ),
                        center = Offset(w - 2.dp.toPx(), midY),
                        radius = (h * 0.82f) * (0.75f + 0.45f * (1f - sparkT))
                    ),
                    radius = h * 1.1f,
                    center = Offset(w - 2.dp.toPx(), midY)
                )
            }
        }

        // 8. Luminous leading energy node while the bar is filling (< 100%)
        if (displayFraction in 0.04f..0.992f) {
            val edgeX = w - 1.5.dp.toPx()
            val charge = (pulseVal * 0.65f + approachingCharge * 0.95f).coerceIn(0f, 1.2f)
            val leadSpan = (18.dp.toPx() + 14.dp.toPx() * approachingCharge).coerceAtMost(w)

            // Soft forward momentum glow behind the leading edge (intensifies right before 100% impact)
            if (charge > 0.04f) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = (0.28f * charge).coerceAtMost(0.42f))
                        ),
                        startX = (w - leadSpan).coerceAtLeast(0f),
                        endX = w
                    )
                )
            }

            // Crisp pinpoint photons at the center of both advancing major wave crests
            val tipY1 = midY + sin((w / wlCarrier) * twoPi - phaseCarrier) *
                baseAmp * (1f - approachingCharge * 0.72f)
            val tipY2 = midY + sin((w / wlCounter) * twoPi - phaseCounter + 1.9f) *
                (baseAmp * 0.84f) * (1f - approachingCharge * 0.72f)

            // Primary carrier wave node
            drawCircle(
                color = Color.White.copy(alpha = (0.34f + 0.36f * charge).coerceAtMost(0.75f)),
                radius = (4.2f + 2.6f * charge).dp.toPx(),
                center = Offset(edgeX, tipY1.coerceIn(5.dp.toPx(), h - 5.dp.toPx()))
            )
            drawCircle(
                color = Color.White.copy(alpha = (0.72f + 0.26f * charge).coerceAtMost(1f)),
                radius = (1.8f + 0.9f * charge).dp.toPx(),
                center = Offset(edgeX, tipY1.coerceIn(5.dp.toPx(), h - 5.dp.toPx()))
            )

            // Secondary counter wave node
            drawCircle(
                color = Color.White.copy(alpha = (0.30f + 0.32f * charge).coerceAtMost(0.70f)),
                radius = (3.8f + 2.4f * charge).dp.toPx(),
                center = Offset(edgeX, tipY2.coerceIn(5.dp.toPx(), h - 5.dp.toPx()))
            )
            drawCircle(
                color = Color.White.copy(alpha = (0.68f + 0.28f * charge).coerceAtMost(1f)),
                radius = (1.6f + 0.8f * charge).dp.toPx(),
                center = Offset(edgeX, tipY2.coerceIn(5.dp.toPx(), h - 5.dp.toPx()))
            )
        }
    }
}
