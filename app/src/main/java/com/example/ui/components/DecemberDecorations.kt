package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.EffectiveDateHelper
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Returns true when the effective date is in December.
 */
fun isDecemberDate(dateStr: String): Boolean {
    return try {
        LocalDate.parse(dateStr).monthValue == 12
    } catch (_: Exception) {
        EffectiveDateHelper.today().monthValue == 12
    }
}

private data class WinterFlakeSpec(
    val xFraction: Float,
    val startPhase: Float,
    val speed: Float,
    val radiusDp: Float,
    val swayDp: Float,
    val windSlope: Float,
    val alpha: Float,
    val layer: Int, // 0 = distant frost dust, 1 = crisp star crystal, 2 = soft bokeh orb
    val twinklePhase: Float
)

/**
 * Two-depth Nordic winter atmosphere: soft bokeh orbs, diagonal wind-drifting
 * frost dust, and gently twinkling crystalline stars across the Today backdrop.
 */
@Composable
fun DecemberSnowfallBackground(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val flakes = remember {
        val rng = Random(202612)
        List(30) { idx ->
            val layer = when {
                idx % 7 == 0 -> 2 // Foreground soft bokeh
                idx % 5 == 0 -> 1 // Crisp 6-point crystal
                else -> 0         // Distant twinkling dust
            }
            WinterFlakeSpec(
                xFraction = rng.nextFloat(),
                startPhase = rng.nextFloat(),
                speed = when (layer) {
                    2 -> 0.95f + rng.nextFloat() * 0.45f
                    1 -> 0.58f + rng.nextFloat() * 0.35f
                    else -> 0.38f + rng.nextFloat() * 0.30f
                },
                radiusDp = when (layer) {
                    2 -> 4.2f + rng.nextFloat() * 3.8f
                    1 -> 2.8f + rng.nextFloat() * 1.4f
                    else -> 1.0f + rng.nextFloat() * 1.2f
                },
                swayDp = 5f + rng.nextFloat() * 12f,
                windSlope = 0.04f + rng.nextFloat() * 0.06f,
                alpha = when (layer) {
                    2 -> 0.11f + rng.nextFloat() * 0.10f
                    1 -> 0.28f + rng.nextFloat() * 0.24f
                    else -> 0.18f + rng.nextFloat() * 0.24f
                },
                layer = layer,
                twinklePhase = rng.nextFloat() * (2f * PI).toFloat()
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "december_winter_atmosphere")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "winter_cycle"
    )
    val twinkle by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "winter_twinkle"
    )

    val coolTint = if (isDark) Color(0xFFE0F2FE) else Color(0xFF60A5FA)
    val warmTint = if (isDark) Color(0xFFFEF3C7) else Color(0xFFF59E0B)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("december_snowfall")
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        flakes.forEach { flake ->
            val rawY = (flake.startPhase + progress * flake.speed) % 1f
            val y = -28f + rawY * (h + 56f)
            val sway = sin((rawY * 2f * PI + flake.startPhase * 9f).toDouble()).toFloat() *
                flake.swayDp.dp.toPx()
            val windX = rawY * flake.windSlope * w
            val x = ((flake.xFraction * w + windX + sway) % w + w) % w

            val edgeFade = when {
                rawY < 0.08f -> rawY / 0.08f
                rawY > 0.88f -> (1f - rawY) / 0.12f
                else -> 1f
            }.coerceIn(0f, 1f)

            val shimmer = 0.72f + 0.28f * ((sin((twinkle + flake.twinklePhase).toDouble()).toFloat() + 1f) * 0.5f)
            val effectiveAlpha = flake.alpha * edgeFade * shimmer * (if (isDark) 1f else 0.70f)
            val r = flake.radiusDp.dp.toPx()
            val center = Offset(x, y)

            when (flake.layer) {
                2 -> {
                    // Soft blurred bokeh orb
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(coolTint.copy(alpha = effectiveAlpha), Color.Transparent),
                            center = center,
                            radius = r
                        ),
                        radius = r,
                        center = center
                    )
                }
                1 -> {
                    // Delicate 6-point crystalline star
                    drawSixPointCrystal(center, r, coolTint.copy(alpha = effectiveAlpha))
                }
                else -> {
                    // Tiny frost / warm starlight dust
                    val tint = if (flake.twinklePhase > PI) warmTint else coolTint
                    drawCircle(color = tint.copy(alpha = effectiveAlpha), radius = r, center = center)
                }
            }
        }
    }
}

private fun DrawScope.drawSixPointCrystal(center: Offset, radius: Float, color: Color) {
    val strokeW = (radius * 0.24f).coerceAtLeast(0.85f)
    for (i in 0 until 3) {
        val angle = i * (PI / 3.0)
        val dx = (cos(angle) * radius).toFloat()
        val dy = (sin(angle) * radius).toFloat()
        drawLine(
            color = color,
            start = Offset(center.x - dx, center.y - dy),
            end = Offset(center.x + dx, center.y + dy),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawFourPointStar(
    center: Offset,
    outerRadius: Float,
    color: Color
) {
    val inner = outerRadius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - outerRadius)
        quadraticTo(center.x + inner, center.y - inner, center.x + outerRadius, center.y)
        quadraticTo(center.x + inner, center.y + inner, center.x, center.y + outerRadius)
        quadraticTo(center.x - inner, center.y + inner, center.x - outerRadius, center.y)
        quadraticTo(center.x - inner, center.y - inner, center.x, center.y - outerRadius)
        close()
    }
    drawPath(path = path, color = color)
}

/**
 * Original Frequency Nordic winter header: a whisper-soft animated aurora glow
 * paired with a fine champagne-gold wire holding minimalist 4-point North Stars
 * and pearlescent micro-orbs.
 */
@Composable
fun DecemberFairyLightsOverlay(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val starColors = remember {
        listOf(
            Color(0xFFFDE68A), // Champagne gold
            Color(0xFFE0F2FE), // Glacial frost
            Color(0xFF6EE7B7), // Pine aurora mint
            Color(0xFFFECDD3), // Soft winter rose
            Color(0xFFFDE68A)  // Champagne gold
        )
    }

    val transition = rememberInfiniteTransition(label = "december_aurora_garland")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora_phase"
    )

    val wireColor = if (isDark) Color(0xFFFDE68A).copy(alpha = 0.28f) else Color(0xFF94A3B8).copy(alpha = 0.36f)
    val auroraTeal = Color(0xFF2DD4BF)
    val auroraIndigo = Color(0xFF818CF8)
    val auroraGold = Color(0xFFFDE68A)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .testTag("december_fairy_lights")
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f) return@Canvas

        // 1. Subtle breathing aurora ribbon along the top edge
        val drift1 = sin(phase.toDouble()).toFloat() * w * 0.08f
        val drift2 = cos((phase * 0.8f).toDouble()).toFloat() * w * 0.09f
        val auroraAlpha = if (isDark) 0.16f else 0.10f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(auroraTeal.copy(alpha = auroraAlpha), Color.Transparent),
                center = Offset(w * 0.24f + drift1, 0f),
                radius = w * 0.38f
            ),
            radius = w * 0.38f,
            center = Offset(w * 0.24f + drift1, 0f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(auroraIndigo.copy(alpha = auroraAlpha * 0.9f), Color.Transparent),
                center = Offset(w * 0.62f + drift2, -2.dp.toPx()),
                radius = w * 0.34f
            ),
            radius = w * 0.34f,
            center = Offset(w * 0.62f + drift2, -2.dp.toPx())
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(auroraGold.copy(alpha = auroraAlpha * 0.65f), Color.Transparent),
                center = Offset(w * 0.85f - drift1 * 0.6f, 0f),
                radius = w * 0.26f
            ),
            radius = w * 0.26f,
            center = Offset(w * 0.85f - drift1 * 0.6f, 0f)
        )

        // 2. Single graceful catenary gold filament across the full width
        val sagY = h * 0.56f
        val cordPath = Path().apply {
            moveTo(-6f, h * 0.14f)
            quadraticTo(w * 0.5f, sagY, w + 6f, h * 0.14f)
        }
        drawPath(
            path = cordPath,
            color = wireColor,
            style = Stroke(width = 0.95.dp.toPx(), cap = StrokeCap.Round)
        )

        // 3. Minimalist hanging 4-point North Stars & pearlescent micro-orbs
        val ornamentCount = 7
        for (i in 0 until ornamentCount) {
            val t = (i + 0.5f) / ornamentCount
            val oneMinus = 1f - t
            val x = w * t
            val cordY = oneMinus * oneMinus * (h * 0.14f) +
                2f * oneMinus * t * sagY +
                t * t * (h * 0.14f)

            val isStar = i % 2 == 1
            val dropLen = (if (isStar) 8.5.dp else 5.dp).toPx()
            val ornamentY = cordY + dropLen
            val accent = starColors[i % starColors.size]
            val pulse = 0.64f + 0.36f * ((sin((phase + i * 1.15f).toDouble()).toFloat() + 1f) * 0.5f)

            // Fine vertical drop thread
            drawLine(
                color = wireColor,
                start = Offset(x, cordY),
                end = Offset(x, ornamentY),
                strokeWidth = 0.75.dp.toPx()
            )

            val glowR = (if (isStar) 11.dp else 7.dp).toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = (if (isDark) 0.42f else 0.28f) * pulse),
                        Color.Transparent
                    ),
                    center = Offset(x, ornamentY),
                    radius = glowR
                ),
                radius = glowR,
                center = Offset(x, ornamentY)
            )

            if (isStar) {
                val starR = (4.8.dp * (0.94f + 0.08f * pulse)).toPx()
                drawFourPointStar(
                    center = Offset(x, ornamentY),
                    outerRadius = starR,
                    color = accent.copy(alpha = 0.90f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f * pulse),
                    radius = 1.dp.toPx(),
                    center = Offset(x, ornamentY)
                )
            } else {
                val orbR = 2.4.dp.toPx()
                drawCircle(
                    color = accent.copy(alpha = 0.82f + 0.18f * pulse),
                    radius = orbR,
                    center = Offset(x, ornamentY)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.78f * pulse),
                    radius = 0.75.dp.toPx(),
                    center = Offset(x - orbR * 0.28f, ornamentY - orbR * 0.28f)
                )
            }
        }
    }
}

/**
 * Refined crystalline frost rim & slow starlight shimmer along the top edge of
 * the Today progress card (replaces lumpy snow caps).
 */
@Composable
fun DecemberCardSnowCaps(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "december_frost_shimmer")
    val shimmerPos by transition.animateFloat(
        initialValue = -0.25f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "frost_shimmer_x"
    )

    val frostLine = if (isDark) Color(0xFFE0F2FE) else Color(0xFF93C5FD)
    val starGold = if (isDark) Color(0xFFFDE68A) else Color(0xFFD97706)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f) return@Canvas

        val y = h * 0.50f
        // Delicate frosted top hairline catching a traveling shimmer
        drawLine(
            brush = Brush.horizontalGradient(
                colorStops = arrayOf(
                    0f to Color.Transparent,
                    (shimmerPos - 0.18f).coerceIn(0f, 1f) to frostLine.copy(alpha = 0.12f),
                    shimmerPos.coerceIn(0f, 1f) to frostLine.copy(alpha = if (isDark) 0.75f else 0.55f),
                    (shimmerPos + 0.18f).coerceIn(0f, 1f) to frostLine.copy(alpha = 0.12f),
                    1f to Color.Transparent
                )
            ),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1.3.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Two subtle anchored North-Star micro-glints along the upper rim
        val leftX = w * 0.12f
        val rightX = w * 0.84f
        drawFourPointStar(Offset(leftX, y), 3.1.dp.toPx(), frostLine.copy(alpha = if (isDark) 0.72f else 0.52f))
        drawFourPointStar(Offset(rightX, y), 2.5.dp.toPx(), starGold.copy(alpha = if (isDark) 0.78f else 0.62f))
    }
}

/**
 * Kept as a zero-height spacer for compatibility; peeking figures have been removed.
 */
@Composable
fun DecemberPeekingCharacter(
    modifier: Modifier = Modifier
) {
    Spacer(modifier = modifier.height(0.dp))
}

/**
 * Minimalist Nordic geometric pine silhouette crowned with a warm champagne-gold
 * 4-point star for the progress card corner.
 */
@Composable
fun DecemberHollyCorner(
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(26.dp)
            .testTag("december_holly_corner")
    ) {
        val cx = size.width * 0.52f
        val w = size.width
        val h = size.height

        // Soft warm aura behind the star crest
        val starCenter = Offset(cx, h * 0.20f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFDE68A).copy(alpha = 0.42f), Color.Transparent),
                center = starCenter,
                radius = 7.dp.toPx()
            ),
            radius = 7.dp.toPx(),
            center = starCenter
        )

        // Layered geometric pine triangles (deep evergreen to frosted sage)
        val tier1 = Path().apply {
            moveTo(cx, h * 0.28f)
            lineTo(cx - w * 0.22f, h * 0.55f)
            lineTo(cx + w * 0.22f, h * 0.55f)
            close()
        }
        val tier2 = Path().apply {
            moveTo(cx, h * 0.42f)
            lineTo(cx - w * 0.30f, h * 0.74f)
            lineTo(cx + w * 0.30f, h * 0.74f)
            close()
        }
        val tier3 = Path().apply {
            moveTo(cx, h * 0.57f)
            lineTo(cx - w * 0.36f, h * 0.90f)
            lineTo(cx + w * 0.36f, h * 0.90f)
            close()
        }

        drawPath(tier3, Color(0xFF065F46))
        drawPath(tier2, Color(0xFF047857))
        drawPath(tier1, Color(0xFF10B981))

        // Subtle gold garland diagonal highlights
        drawLine(
            color = Color(0xFFFDE68A).copy(alpha = 0.65f),
            start = Offset(cx - w * 0.14f, h * 0.49f),
            end = Offset(cx + w * 0.18f, h * 0.56f),
            strokeWidth = 0.9.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFFFDE68A).copy(alpha = 0.55f),
            start = Offset(cx - w * 0.22f, h * 0.70f),
            end = Offset(cx + w * 0.24f, h * 0.78f),
            strokeWidth = 0.9.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Warm champagne-gold North Star topper
        drawFourPointStar(starCenter, 4.2.dp.toPx(), Color(0xFFFDE68A))
        drawCircle(Color.White.copy(alpha = 0.9f), 0.9.dp.toPx(), starCenter)
    }
}
