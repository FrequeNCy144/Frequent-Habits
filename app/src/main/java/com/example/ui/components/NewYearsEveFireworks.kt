package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.EffectiveDateHelper
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Returns true for December 1–30 (Christmas / winter atmosphere yields to New Year's Eve on Dec 31).
 */
fun isChristmasDecorDate(dateStr: String): Boolean {
    val date = try {
        LocalDate.parse(dateStr)
    } catch (_: Exception) {
        EffectiveDateHelper.today()
    }
    return date.monthValue == 12 && date.dayOfMonth < 31
}

/**
 * Returns true on December 31 (last day of the year) and January 1 (first day of the year).
 */
fun isNewYearsEveDate(dateStr: String): Boolean {
    val date = try {
        LocalDate.parse(dateStr)
    } catch (_: Exception) {
        EffectiveDateHelper.today()
    }
    return (date.monthValue == 12 && date.dayOfMonth == 31) ||
        (date.monthValue == 1 && date.dayOfMonth == 1)
}

private data class FireworkSparkSpec(
    val angleRad: Float,
    val speedFactor: Float,
    val isInnerRing: Boolean,
    val twinkleOffset: Float,
    val sizeDp: Float
)

private data class FireworkRocketSpec(
    val startPhase: Float,
    val launchXFrac: Float,
    val burstXFrac: Float,
    val burstYFrac: Float,
    val radiusFrac: Float,
    val paletteIndex: Int,
    val sparks: List<FireworkSparkSpec>
)

/**
 * Festive New Year's Eve header fireworks: staggered rockets launch upward with
 * sparkling trails and bloom into soft radial bursts behind the Today header.
 */
@Composable
fun NewYearsEveHeaderFireworks(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val rockets = remember {
        val rng = Random(20261231)
        val presets = listOf(
            Triple(0.14f, 0.19f, 0.34f),
            Triple(0.84f, 0.78f, 0.30f),
            Triple(0.32f, 0.36f, 0.25f),
            Triple(0.66f, 0.61f, 0.38f),
            Triple(0.50f, 0.49f, 0.22f),
            Triple(0.20f, 0.26f, 0.44f),
            Triple(0.78f, 0.72f, 0.40f)
        )
        presets.mapIndexed { idx, (launchX, burstX, burstY) ->
            val sparkCount = 20
            val sparks = List(sparkCount) { sIdx ->
                val isInner = sIdx >= 12
                val baseAngle = if (isInner) {
                    (sIdx - 12).toFloat() / 8f * (2f * PI.toFloat()) + 0.2f
                } else {
                    sIdx.toFloat() / 12f * (2f * PI.toFloat())
                }
                FireworkSparkSpec(
                    angleRad = baseAngle + (rng.nextFloat() - 0.5f) * 0.22f,
                    speedFactor = if (isInner) {
                        0.48f + rng.nextFloat() * 0.18f
                    } else {
                        0.82f + rng.nextFloat() * 0.28f
                    },
                    isInnerRing = isInner,
                    twinkleOffset = rng.nextFloat() * (2f * PI.toFloat()),
                    sizeDp = if (isInner) 1.5f + rng.nextFloat() * 0.7f else 1.8f + rng.nextFloat() * 1.1f
                )
            }
            FireworkRocketSpec(
                startPhase = (idx * 0.143f) % 1f,
                launchXFrac = launchX,
                burstXFrac = burstX,
                burstYFrac = burstY,
                radiusFrac = 0.28f + rng.nextFloat() * 0.08f,
                paletteIndex = idx % 5,
                sparks = sparks
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "new_years_eve_fireworks")
    val clock by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fireworks_clock"
    )

    val palettes = if (isDark) {
        listOf(
            Color(0xFFFDE68A) to Color(0xFFF59E0B), // Champagne gold
            Color(0xFFA78BFA) to Color(0xFFEC4899), // Violet / magenta
            Color(0xFF67E8F9) to Color(0xFF38BDF8), // Ice cyan
            Color(0xFFFDA4AF) to Color(0xFFFBBF24), // Rose gold
            Color(0xFFE0E7FF) to Color(0xFF8B5CF6)  // Starlight indigo
        )
    } else {
        listOf(
            Color(0xFFD97706) to Color(0xFFB45309), // Burnished gold
            Color(0xFF7C3AED) to Color(0xFFDB2777), // Deep violet / rose
            Color(0xFF0891B2) to Color(0xFF0284C7), // Rich cyan
            Color(0xFFE11D48) to Color(0xFFD97706), // Crimson gold
            Color(0xFF4F46E5) to Color(0xFF7C3AED)  // Deep indigo
        )
    }
    val modeAlphaScale = if (isDark) 0.92f else 0.68f
    val coreFlashColor = if (isDark) Color(0xFFFFFBEB) else Color(0xFFF59E0B)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .testTag("new_years_eve_fireworks")
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Very subtle celebratory glow behind top header
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to (if (isDark) Color(0xFF1E1B4B).copy(alpha = 0.28f) else Color(0xFFFEF3C7).copy(alpha = 0.22f)),
                    0.65f to Color.Transparent,
                    1.0f to Color.Transparent
                )
            )
        )

        rockets.forEach { rocket ->
            // Each rocket completes its cycle in ~0.46 of the global loop
            val rawCycle = ((clock - rocket.startPhase) % 1f + 1f) % 1f
            val cycleWindow = 0.48f
            if (rawCycle > cycleWindow) return@forEach
            val localT = (rawCycle / cycleWindow).coerceIn(0f, 1f)

            val launchX = rocket.launchXFrac * w
            val burstX = rocket.burstXFrac * w
            val burstY = rocket.burstYFrac * h
            val startY = h * 0.92f
            val maxRadius = h * rocket.radiusFrac
            val (primaryColor, secondaryColor) = palettes[rocket.paletteIndex]

            if (localT < 0.26f) {
                // Launch phase: ascending rocket with tapered sparkling tail
                val p = (localT / 0.26f).coerceIn(0f, 1f)
                val eased = 1f - (1f - p) * (1f - p)
                val headX = launchX + (burstX - launchX) * eased
                val headY = startY + (burstY - startY) * eased

                val tailP = (p - 0.28f).coerceAtLeast(0f)
                val tailEased = 1f - (1f - tailP) * (1f - tailP)
                val tailX = launchX + (burstX - launchX) * tailEased
                val tailY = startY + (burstY - startY) * tailEased

                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            primaryColor.copy(alpha = 0.72f * modeAlphaScale)
                        ),
                        start = Offset(tailX, tailY),
                        end = Offset(headX, headY)
                    ),
                    start = Offset(tailX, tailY),
                    end = Offset(headX, headY),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Soft glowing rocket tip
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            coreFlashColor.copy(alpha = 0.85f * modeAlphaScale),
                            primaryColor.copy(alpha = 0.35f * modeAlphaScale),
                            Color.Transparent
                        ),
                        center = Offset(headX, headY),
                        radius = 7.dp.toPx()
                    ),
                    radius = 7.dp.toPx(),
                    center = Offset(headX, headY)
                )
            } else {
                // Burst phase: flash bloom + radial decelerating sparks with gentle gravity
                val bt = ((localT - 0.26f) / 0.74f).coerceIn(0f, 1f)
                val easeOut = 1f - (1f - bt) * (1f - bt) * (1f - bt)
                val fadeOut = ((1f - bt) * 1.18f).coerceIn(0f, 1f)
                val gravityPx = 22.dp.toPx() * bt * bt

                // Initial core burst halo
                if (bt < 0.42f) {
                    val flashT = (1f - bt / 0.42f).coerceIn(0f, 1f)
                    val flashRadius = maxRadius * (0.28f + 0.62f * (1f - flashT))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                coreFlashColor.copy(alpha = 0.46f * flashT * modeAlphaScale),
                                primaryColor.copy(alpha = 0.22f * flashT * modeAlphaScale),
                                Color.Transparent
                            ),
                            center = Offset(burstX, burstY),
                            radius = flashRadius
                        ),
                        radius = flashRadius,
                        center = Offset(burstX, burstY)
                    )
                }

                rocket.sparks.forEach { spark ->
                    val dist = maxRadius * spark.speedFactor * easeOut
                    val dx = cos(spark.angleRad) * dist
                    val dy = sin(spark.angleRad) * dist
                    val tipX = burstX + dx
                    val tipY = burstY + dy + gravityPx

                    val tailBt = (bt - 0.14f).coerceAtLeast(0f)
                    val tailEase = 1f - (1f - tailBt) * (1f - tailBt) * (1f - tailBt)
                    val tailDist = maxRadius * spark.speedFactor * tailEase
                    val tailX = burstX + cos(spark.angleRad) * tailDist
                    val tailY = burstY + sin(spark.angleRad) * tailDist + 22.dp.toPx() * tailBt * tailBt

                    val sparkColor = if (spark.isInnerRing) secondaryColor else primaryColor
                    val crackle = if (bt > 0.45f) {
                        0.55f + 0.45f * ((sin((bt * 24f + spark.twinkleOffset).toDouble()).toFloat() + 1f) * 0.5f)
                    } else {
                        1f
                    }
                    val alpha = fadeOut * crackle * modeAlphaScale * (if (spark.isInnerRing) 0.85f else 1f)
                    val strokeW = spark.sizeDp.dp.toPx() * (0.7f + 0.3f * fadeOut)

                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                sparkColor.copy(alpha = alpha * 0.82f)
                            ),
                            start = Offset(tailX, tailY),
                            end = Offset(tipX, tipY)
                        ),
                        start = Offset(tailX, tailY),
                        end = Offset(tipX, tipY),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )

                    drawCircle(
                        color = (if (bt < 0.25f) coreFlashColor else sparkColor).copy(alpha = alpha),
                        radius = (strokeW * 0.72f).coerceAtLeast(1.dp.toPx()),
                        center = Offset(tipX, tipY)
                    )
                }
            }
        }
    }
}
