package com.example.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.LocalDarkMode
import com.frequent.habits.R
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Bundled 100%-offline Frequency typography families (no Downloadable Fonts).
 * Single FontWeight.Normal entries let Android synthesize bold/italic cleanly without OEM font-loader crashes.
 */
val FrequencyDisplayFontFamily = FontFamily(
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Normal,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.OptionalLocal
    )
)

val FrequencyBodyFontFamily = FontFamily(
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Normal,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.OptionalLocal
    )
)

val FrequencySerifFontFamily = FontFamily(
    Font(
        resId = R.font.lora,
        weight = FontWeight.Normal,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.OptionalLocal
    )
)

/**
 * Standardized Frequency corner & spacing geometry across all app areas.
 */
object FrequencyShapes {
    val CardRadius: Dp = 18.dp
    val HeroCardRadius: Dp = 22.dp
    val ControlRadius: Dp = 14.dp
    val PillRadius: Dp = 17.dp
    val ChipRadius: Dp = 13.dp
    val SheetRadius: Dp = 24.dp
    val DialogRadius: Dp = 24.dp
    val InputRadius: Dp = 14.dp

    val CardShape: RoundedCornerShape = RoundedCornerShape(CardRadius)
    val HeroCardShape: RoundedCornerShape = RoundedCornerShape(HeroCardRadius)
    val ControlShape: RoundedCornerShape = RoundedCornerShape(ControlRadius)
    val PillShape: RoundedCornerShape = RoundedCornerShape(PillRadius)
    val ChipShape: RoundedCornerShape = RoundedCornerShape(ChipRadius)
    val SheetShape: RoundedCornerShape = RoundedCornerShape(topStart = SheetRadius, topEnd = SheetRadius)
    val DialogShape: RoundedCornerShape = RoundedCornerShape(DialogRadius)
    val InputShape: RoundedCornerShape = RoundedCornerShape(InputRadius)
}

/**
 * Complete semantic surface, border, and tint palette dynamically derived from the user's
 * custom [accentColor] across Dark Mode, Light Mode, and crisp B&W E-Ink Mode.
 */
@Immutable
data class FrequencyPalette(
    val isDark: Boolean,
    val isEInk: Boolean,
    val accent: Color,
    val accentLuminous: Color,
    val canvasBg: Color,
    val cardBg: Color,
    val cardBgTop: Color,
    val elevatedBg: Color,
    val inputBg: Color,
    val border: Color,
    val borderSubtle: Color,
    val sectionTitle: Color,
    val sectionRuleStart: Color,
    val mutedMeta: Color,
    val navBg: Color,
    val navBorder: Color,
    val navActiveBg: Color,
    val navActiveBorder: Color,
    val navActiveContent: Color,
    val successBg: Color,
    val failedBg: Color,
    val pausedBg: Color
)

@Composable
fun rememberFrequencyPalette(
    accentColor: Color = PrimaryViolet
): FrequencyPalette {
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current && !isEInk

    return remember(accentColor, isDark, isEInk) {
        when {
            isEInk -> {
                val deepAccent = lerp(accentColor, Color(0xFF0F172A), 0.22f)
                val navOnAccent = if (accentColor.luminance() > 0.58f) Color.Black else Color.White
                FrequencyPalette(
                    isDark = false,
                    isEInk = true,
                    accent = accentColor,
                    accentLuminous = deepAccent,
                    canvasBg = Color(0xFFFFFFFF),
                    cardBg = Color(0xFFFFFFFF),
                    cardBgTop = Color(0xFFFFFFFF),
                    elevatedBg = Color(0xFFF3F4F6),
                    inputBg = Color(0xFFFFFFFF),
                    border = Color(0xFF111115),
                    borderSubtle = Color(0xFF111115).copy(alpha = 0.28f),
                    sectionTitle = deepAccent,
                    sectionRuleStart = accentColor.copy(alpha = 0.60f),
                    mutedMeta = Color(0xFF222226),
                    navBg = Color(0xFFFFFFFF),
                    navBorder = Color(0xFF111115),
                    navActiveBg = accentColor,
                    navActiveBorder = lerp(accentColor, Color.Black, 0.25f),
                    navActiveContent = navOnAccent,
                    successBg = Color(0xFFF0FDF4),
                    failedBg = Color(0xFFFEF2F2),
                    pausedBg = Color(0xFFFEFCE8)
                )
            }
            isDark -> {
                val baseCanvas = lerp(Color(0xFF05060C), accentColor, 0.055f)
                val baseCard = lerp(Color(0xFF0B0E18), accentColor, 0.06f)
                val cardTop = lerp(baseCard, accentColor, 0.045f)
                val elevated = lerp(Color(0xFF181F33), accentColor, 0.095f)
                val input = lerp(Color(0xFF101524), accentColor, 0.065f)
                val border = lerp(Color(0xFF2B3554), accentColor, 0.28f)
                val borderSubtle = lerp(Color(0xFF1D243A), accentColor, 0.16f)
                val luminous = lerp(accentColor, Color.White, 0.26f)
                FrequencyPalette(
                    isDark = true,
                    isEInk = false,
                    accent = accentColor,
                    accentLuminous = luminous,
                    canvasBg = baseCanvas,
                    cardBg = baseCard,
                    cardBgTop = cardTop,
                    elevatedBg = elevated,
                    inputBg = input,
                    border = border,
                    borderSubtle = borderSubtle,
                    sectionTitle = luminous,
                    sectionRuleStart = accentColor.copy(alpha = 0.48f),
                    mutedMeta = lerp(Color(0xFF8B92A8), accentColor, 0.28f),
                    navBg = lerp(Color(0xFF090C15), accentColor, 0.085f),
                    navBorder = lerp(Color(0xFF28334F), accentColor, 0.30f),
                    navActiveBg = accentColor.copy(alpha = 0.20f),
                    navActiveBorder = accentColor.copy(alpha = 0.52f),
                    navActiveContent = lerp(accentColor, Color.White, 0.34f),
                    successBg = lerp(Color(0xFF091412), SuccessGreen, 0.15f),
                    failedBg = lerp(Color(0xFF150A0E), FailedRed, 0.14f),
                    pausedBg = lerp(Color(0xFF150F09), HabitOrange, 0.14f)
                )
            }
            else -> {
                val baseCanvas = lerp(Color(0xFFF3F5FA), accentColor, 0.03f)
                val card = Color(0xFFFFFFFF)
                val cardTop = lerp(Color(0xFFFFFFFF), accentColor, 0.018f)
                val elevated = lerp(Color(0xFFE6EBF5), accentColor, 0.06f)
                val input = lerp(Color(0xFFF6F8FC), accentColor, 0.035f)
                val border = lerp(Color(0xFFC1CBE0), accentColor, 0.24f)
                val borderSubtle = lerp(Color(0xFFD6DDF0), accentColor, 0.13f)
                val deepAccent = lerp(accentColor, Color(0xFF0F172A), 0.18f)
                FrequencyPalette(
                    isDark = false,
                    isEInk = false,
                    accent = accentColor,
                    accentLuminous = deepAccent,
                    canvasBg = baseCanvas,
                    cardBg = card,
                    cardBgTop = cardTop,
                    elevatedBg = elevated,
                    inputBg = input,
                    border = border,
                    borderSubtle = borderSubtle,
                    sectionTitle = deepAccent,
                    sectionRuleStart = accentColor.copy(alpha = 0.42f),
                    mutedMeta = lerp(Color(0xFF64748B), accentColor, 0.22f),
                    navBg = Color(0xFFFFFFFF),
                    navBorder = lerp(Color(0xFFC1CBE0), accentColor, 0.25f),
                    navActiveBg = accentColor.copy(alpha = 0.13f),
                    navActiveBorder = accentColor.copy(alpha = 0.42f),
                    navActiveContent = deepAccent,
                    successBg = Color(0xFFDCFCE7),
                    failedBg = Color(0xFFFEE2E2),
                    pausedBg = Color(0xFFFEF3C7)
                )
            }
        }
    }
}

/**
 * Full-bleed atmospheric top glow + delicate harmonic sine waves behind any Frequency canvas.
 * Completely disabled in E-Ink mode for crisp zero-ink-bleed rendering.
 */
fun Modifier.frequencyAmbientBackdrop(
    palette: FrequencyPalette,
    topInset: Dp = 0.dp
): Modifier = this.drawBehind {
    drawRect(color = palette.canvasBg)
    if (palette.isEInk || size.width <= 1f || size.height <= 1f) return@drawBehind

    val topInsetPx = topInset.toPx()
    val horizontalSpan = size.width.coerceAtLeast(1f)
    val verticalScale = minOf(size.width, size.height).coerceAtLeast(1f)
    val glowRadius = (horizontalSpan * 0.98f + topInsetPx * 1.1f).coerceAtLeast(1f)
    val glowCenter = Offset(x = size.width * 0.5f, y = -verticalScale * 0.08f)
    val glowAlpha = if (palette.isDark) 0.19f else 0.078f

    drawRect(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to palette.accent.copy(alpha = glowAlpha),
                0.38f to palette.accent.copy(alpha = glowAlpha * 0.48f),
                0.72f to palette.accent.copy(alpha = glowAlpha * 0.14f),
                1.0f to Color.Transparent
            ),
            center = glowCenter,
            radius = glowRadius
        )
    )

    // Two ultra-subtle harmonic wave ribbons across the full-bleed upper backdrop
    val waveBaseY = topInsetPx + 88.dp.toPx()
    val stepPx = 10f.coerceAtLeast(size.width / 72f)

    val primaryWave = Path()
    val secondaryWave = Path()
    var x = 0f
    var started = false
    while (x <= size.width + stepPx) {
        val t = (x / size.width.coerceAtLeast(1f))
        val envelope = sin(t * PI).toFloat().coerceIn(0f, 1f)
        val y1 = waveBaseY + sin(t * PI * 2.5).toFloat() * 18.dp.toPx() * (0.4f + 0.6f * envelope)
        val y2 = waveBaseY + 12.dp.toPx() + cos(t * PI * 3.2 + 0.6).toFloat() * 13.dp.toPx() * (0.35f + 0.65f * envelope)
        if (!started) {
            primaryWave.moveTo(x, y1)
            secondaryWave.moveTo(x, y2)
            started = true
        } else {
            primaryWave.lineTo(x, y1)
            secondaryWave.lineTo(x, y2)
        }
        x += stepPx
    }

    val waveAlpha1 = if (palette.isDark) 0.085f else 0.055f
    val waveAlpha2 = if (palette.isDark) 0.05f else 0.032f
    drawPath(
        path = primaryWave,
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                palette.accentLuminous.copy(alpha = waveAlpha1),
                palette.accent.copy(alpha = waveAlpha1 * 0.9f),
                Color.Transparent
            )
        ),
        style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
    )
    drawPath(
        path = secondaryWave,
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                palette.accent.copy(alpha = waveAlpha2),
                palette.accentLuminous.copy(alpha = waveAlpha2 * 1.1f),
                Color.Transparent
            )
        ),
        style = Stroke(width = 0.85.dp.toPx(), cap = StrokeCap.Round)
    )
}

/**
 * Reusable Frequency surface treatment for cards, stat modules, and grouped panels:
 * obsidian/clean-light depth, optional subtle accent tint, delicate top glass highlight,
 * and crisp hairline border (with clean B&W border in E-Ink mode).
 */
fun Modifier.frequencyCardSurface(
    palette: FrequencyPalette,
    shape: Shape = FrequencyShapes.CardShape,
    accentTint: Color? = null,
    tintStrength: Float = 0f,
    borderColor: Color? = null,
    borderWidth: Dp? = null
): Modifier {
    val resolvedBg = when {
        palette.isEInk && accentTint != null && tintStrength > 0f ->
            lerp(Color.White, accentTint, (tintStrength * 0.45f).coerceAtMost(0.065f))
        palette.isEInk -> palette.cardBg
        accentTint != null && tintStrength > 0f -> lerp(palette.cardBg, accentTint, tintStrength)
        else -> palette.cardBg
    }
    val resolvedTopSheen = when {
        palette.isEInk -> null
        accentTint != null && tintStrength > 0f -> lerp(resolvedBg, accentTint, 0.08f)
        else -> palette.cardBgTop
    }
    val resolvedBorder = when {
        borderColor != null -> borderColor
        palette.isEInk && accentTint != null && tintStrength > 0f ->
            lerp(palette.border, accentTint, (tintStrength * 2.4f).coerceIn(0.45f, 0.85f))
        palette.isEInk -> palette.border
        accentTint != null && tintStrength > 0f ->
            lerp(palette.border, accentTint, (tintStrength * 2.2f).coerceIn(0.18f, 0.55f))
        else -> palette.border
    }
    val resolvedWidth = borderWidth ?: if (palette.isEInk) 1.5.dp else 1.dp
    val applyBorder = resolvedBorder != Color.Transparent && resolvedWidth > 0.dp

    return this
        .clip(shape)
        .background(
            brush = if (resolvedTopSheen != null) {
                Brush.verticalGradient(colors = listOf(resolvedTopSheen, resolvedBg))
            } else {
                Brush.verticalGradient(colors = listOf(resolvedBg, resolvedBg))
            },
            shape = shape
        )
        .then(
            if (applyBorder) {
                Modifier.border(width = resolvedWidth, color = resolvedBorder, shape = shape)
            } else {
                Modifier
            }
        )
}

/**
 * Scroll-activated top dissolve mask (`BlendMode.DstIn`) so scrollable content glides smoothly
 * under the transparent status bar without harsh clipping or dark system bars.
 */
fun Modifier.frequencyTopScrollFade(
    listState: LazyListState,
    topSafePadding: Dp,
    isEInk: Boolean,
    extraFade: Dp = 18.dp
): Modifier = composed {
    if (isEInk || topSafePadding <= 0.dp) return@composed this
    val density = LocalDensity.current
    val fadeRampPx = with(density) { 24.dp.toPx() }.coerceAtLeast(1f)
    val topFadeStrength by remember(listState, fadeRampPx) {
        derivedStateOf {
            when {
                listState.firstVisibleItemIndex > 0 -> 1f
                listState.firstVisibleItemScrollOffset > 0 ->
                    (listState.firstVisibleItemScrollOffset / fadeRampPx).coerceIn(0f, 1f)
                else -> 0f
            }
        }
    }

    this
        .graphicsLayer {
            compositingStrategy = if (topFadeStrength > 0f) {
                CompositingStrategy.Offscreen
            } else {
                CompositingStrategy.Auto
            }
        }
        .drawWithContent {
            drawContent()
            val strength = topFadeStrength
            if (strength <= 0f) return@drawWithContent
            val fadeEndPx = (topSafePadding.toPx() + extraFade.toPx())
                .coerceAtMost(size.height * 0.25f)
            if (fadeEndPx <= 1f) return@drawWithContent
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Black.copy(alpha = 1f - strength),
                        0.22f to Color.Black.copy(alpha = 1f - strength * 0.96f),
                        0.65f to Color.Black.copy(alpha = 1f - strength * 0.48f),
                        1.0f to Color.Black
                    ),
                    startY = 0f,
                    endY = fadeEndPx
                ),
                size = Size(size.width, fadeEndPx),
                blendMode = BlendMode.DstIn
            )
        }
}

/**
 * Radiant Frequency pulsing glow border with multi-layer neon aura and dual orbiting
 * harmonic light crests. Renders as a crisp static 1.5dp black border in E-Ink mode.
 */
fun Modifier.frequencyGlowingBorder(
    glowColor: Color,
    cornerRadius: Dp = 22.dp,
    borderWidth: Dp = 2.dp,
    boosted: Boolean = false,
    isDark: Boolean = true
): Modifier = composed {
    val isEInk = LocalEInkMode.current
    if (isEInk) {
        return@composed this.border(
            width = borderWidth.coerceAtLeast(1.8.dp),
            color = glowColor,
            shape = RoundedCornerShape(cornerRadius)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "freq_glow_border")
    val pulse by infiniteTransition.animateFloat(
        initialValue = if (boosted) 0.72f else 0.56f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (boosted) 1650 else 2150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "freq_glow_pulse"
    )
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (boosted) 3400 else 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "freq_glow_sweep"
    )

    val intensity = (if (boosted) 1.32f else 0.96f) * (if (isDark) 1.0f else 0.65f)
    val brightCrest = lerp(glowColor, Color.White, if (boosted) 0.58f else 0.44f)

    this
        .drawBehind {
            if (size.width <= 1f || size.height <= 1f) return@drawBehind
            val r = cornerRadius.toPx()
            val layers = listOf(
                22.dp.toPx() to 0.085f,
                15.dp.toPx() to 0.145f,
                9.dp.toPx() to 0.23f,
                4.5.dp.toPx() to 0.36f,
                2.dp.toPx() to 0.50f
            )
            layers.forEach { (spread, baseAlpha) ->
                val half = spread / 2f
                val alpha = (baseAlpha * pulse * intensity).coerceIn(0f, 0.85f)
                drawRoundRect(
                    color = glowColor.copy(alpha = alpha),
                    topLeft = Offset(-half, -half),
                    size = Size(size.width + spread, size.height + spread),
                    cornerRadius = CornerRadius(r + half, r + half)
                )
            }
        }
        .drawWithContent {
            drawContent()
            if (size.width <= 1f || size.height <= 1f) return@drawWithContent
            val r = cornerRadius.toPx()
            val strokePx = borderWidth.toPx()
            val inset = strokePx / 2f
            val rectSize = Size(size.width - strokePx, size.height - strokePx)
            val rectCorner = CornerRadius((r - inset).coerceAtLeast(0f), (r - inset).coerceAtLeast(0f))

            drawRoundRect(
                color = glowColor.copy(alpha = (if (boosted) 0.96f else 0.82f) * (0.85f + 0.15f * pulse)),
                topLeft = Offset(inset, inset),
                size = rectSize,
                cornerRadius = rectCorner,
                style = Stroke(width = strokePx)
            )

            val startOffset = (sweepAngle / 360f) % 1f
            val orbitingColors = List(24) { idx ->
                val pos = idx / 24f
                val d1 = abs(((pos - startOffset + 1.5f) % 1f) - 0.5f)
                val d2 = abs(((pos - ((startOffset + 0.5f) % 1f) + 1.5f) % 1f) - 0.5f)
                val dist = minOf(d1, d2)
                val crest = (1f - (dist / 0.13f)).coerceIn(0f, 1f)
                val smoothCrest = crest * crest * (3f - 2f * crest)
                if (smoothCrest <= 0.01f) {
                    Color.Transparent
                } else {
                    lerp(brightCrest, Color.White, smoothCrest * (if (boosted) 0.68f else 0.5f))
                        .copy(alpha = smoothCrest * (if (boosted) 0.92f else 0.70f) * pulse)
                }
            }
            val closedOrbit = orbitingColors + orbitingColors.first()
            drawRoundRect(
                brush = Brush.sweepGradient(
                    colors = closedOrbit,
                    center = Offset(size.width / 2f, size.height / 2f)
                ),
                topLeft = Offset(inset, inset),
                size = rectSize,
                cornerRadius = rectCorner,
                style = Stroke(width = strokePx * 1.05f)
            )
        }
}
