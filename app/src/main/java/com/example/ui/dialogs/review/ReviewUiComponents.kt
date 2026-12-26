package com.example.ui.dialogs.review

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.view.Window
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.LocalDarkMode
import com.example.tr
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private tailrec fun Context.findActivityWindow(): Window? = when (this) {
    is Activity -> window
    is ContextWrapper -> baseContext.findActivityWindow()
    else -> null
}

/**
 * Temporarily enforces legible status/navigation bar icon colors (white icons over dark review
 * gradients, dark icons in E-Ink/light mode) on the host Activity window and restores the app's
 * normal theme appearance when the full-screen review overlay is dismissed.
 */
@Composable
fun ReviewSystemBarsEffect(isEInk: Boolean) {
    val view = LocalView.current
    val isDarkMode = LocalDarkMode.current
    DisposableEffect(view, isEInk, isDarkMode) {
        val window = view.context.findActivityWindow()
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        val prevContrastEnforced = if (window != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced
        } else null

        if (window != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        val useLightBars = isEInk || !isDarkMode
        controller?.isAppearanceLightStatusBars = useLightBars
        controller?.isAppearanceLightNavigationBars = useLightBars

        onDispose {
            val restoreLight = isEInk || !isDarkMode
            controller?.isAppearanceLightStatusBars = restoreLight
            controller?.isAppearanceLightNavigationBars = restoreLight
            if (window != null && prevContrastEnforced != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = prevContrastEnforced
            }
        }
    }
}

@Composable
fun reviewTextPrimary(): Color = if (LocalEInkMode.current || !LocalDarkMode.current) TextPrimary else Color.White

@Composable
fun reviewTextSecondary(): Color = if (LocalEInkMode.current || !LocalDarkMode.current) TextSecondary else Color.White.copy(alpha = 0.78f)

@Composable
fun reviewCardBg(): Color = when {
    LocalEInkMode.current -> AppCard
    !LocalDarkMode.current -> Color.White.copy(alpha = 0.88f)
    else -> Color.White.copy(alpha = 0.08f)
}

@Composable
fun reviewCardBorder(highlightColor: Color? = null): BorderStroke {
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    return when {
        isEInk && highlightColor != null -> BorderStroke(1.5.dp, highlightColor)
        isEInk -> BorderStroke(1.5.dp, Color(0xFF111115))
        !isDark && highlightColor != null -> BorderStroke(1.3.dp, highlightColor.copy(alpha = 0.65f))
        !isDark -> BorderStroke(1.dp, Color(0xFFCBD5E1).copy(alpha = 0.90f))
        highlightColor != null -> BorderStroke(1.4.dp, highlightColor.copy(alpha = 0.68f))
        else -> BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
    }
}

/**
 * Counts an integer smoothly up from 0 (supports negative targets as well) with optional delay.
 * Instant in E-Ink mode.
 */
@Composable
fun animatedReviewInt(
    target: Int,
    delayMs: Int = 0,
    durationMs: Int = 850
): Int {
    val isEInk = LocalEInkMode.current
    val anim = remember(target, isEInk) { Animatable(if (isEInk) target.toFloat() else 0f) }
    LaunchedEffect(target, isEInk, delayMs) {
        if (isEInk) {
            anim.snapTo(target.toFloat())
        } else {
            anim.snapTo(0f)
            if (delayMs > 0) delay(delayMs.toLong())
            anim.animateTo(
                targetValue = target.toFloat(),
                animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
            )
        }
    }
    return anim.value.roundToInt()
}

/**
 * Smoothly animates a float progress value (e.g. 0f..1f for bars or rings) with optional delay.
 * Instant in E-Ink mode.
 */
@Composable
fun animatedReviewFloat(
    target: Float,
    delayMs: Int = 120,
    durationMs: Int = 900
): Float {
    val isEInk = LocalEInkMode.current
    val anim = remember(target, isEInk) { Animatable(if (isEInk) target else 0f) }
    LaunchedEffect(target, isEInk, delayMs) {
        if (isEInk) {
            anim.snapTo(target)
        } else {
            anim.snapTo(0f)
            if (delayMs > 0) delay(delayMs.toLong())
            anim.animateTo(
                targetValue = target,
                animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
            )
        }
    }
    return anim.value
}

/**
 * Wrapped-style staggered entrance container: gently fades, slides, and scales into view.
 * Instant and crisp in E-Ink mode.
 */
@Composable
fun ReviewStaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    slideFromX: Boolean = false,
    baseDelayMs: Int = 65,
    content: @Composable () -> Unit
) {
    val isEInk = LocalEInkMode.current
    var visible by remember { mutableStateOf(isEInk) }

    LaunchedEffect(isEInk) {
        if (!isEInk) {
            val wait = (index.coerceIn(0, 10) * baseDelayMs).toLong()
            if (wait > 0L) delay(wait)
            visible = true
        } else {
            visible = true
        }
    }

    if (isEInk) {
        Box(modifier = modifier) { content() }
        return
    }

    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "reviewEntrance_$index"
    )

    Box(
        modifier = modifier.graphicsLayer {
            alpha = progress.coerceIn(0f, 1f)
            val offsetPx = (1f - progress) * (if (slideFromX) 38.dp.toPx() else 26.dp.toPx())
            if (slideFromX) {
                translationX = offsetPx
            } else {
                translationY = offsetPx
            }
            val s = 0.96f + 0.04f * progress
            scaleX = s
            scaleY = s
        }
    ) {
        content()
    }
}

/**
 * Full-screen atmospheric harmonic frequency waves drifting subtly behind review slides.
 * Responds to HorizontalPager offset for a tactile layered parallax feel. Disabled in E-Ink mode.
 */
@Composable
fun FrequencyReviewBackgroundWaves(
    accentColor: Color,
    secondaryColor: Color,
    pageOffset: Float = 0f,
    modifier: Modifier = Modifier
) {
    val isEInk = LocalEInkMode.current
    if (isEInk) return

    val isDark = LocalDarkMode.current
    val infiniteTransition = rememberInfiniteTransition(label = "freqBgWaves")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    val baseAlpha = if (isDark) 0.19f else 0.14f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas

        val step = (w / 56f).coerceAtLeast(8f)

        fun drawWave(
            yFraction: Float,
            ampFraction: Float,
            freqCycles: Float,
            speedMult: Float,
            phaseShift: Float,
            parallax: Float,
            color: Color,
            alphaMult: Float,
            strokeDp: Float
        ) {
            val path = Path()
            val baseY = h * yFraction
            val amp = h * ampFraction
            var x = 0f
            var first = true
            while (x <= w + step) {
                val t = (x / w).coerceIn(0f, 1f)
                val envelope = 0.35f + 0.65f * sin(t * PI).toFloat()
                val angle = (t * PI * freqCycles).toFloat() + phase * speedMult + phaseShift + pageOffset * parallax
                val y = baseY + sin(angle) * amp * envelope
                if (first) {
                    path.moveTo(x, y)
                    first = false
                } else {
                    path.lineTo(x, y)
                }
                x += step
            }
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        color.copy(alpha = baseAlpha * alphaMult),
                        color.copy(alpha = baseAlpha * alphaMult * 1.15f),
                        Color.Transparent
                    )
                ),
                style = Stroke(width = strokeDp.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Upper harmonic cluster
        drawWave(0.16f, 0.032f, 2.1f, 1f, 0.2f, 0.55f, accentColor, 0.90f, 1.5f)
        drawWave(0.19f, 0.024f, 2.9f, -1f, 1.1f, 0.80f, secondaryColor, 0.65f, 1.0f)

        // Subtle mid-field resonance lines
        drawWave(0.46f, 0.040f, 1.8f, 1f, 2.3f, 0.35f, accentColor, 0.42f, 1.2f)
        drawWave(0.51f, 0.028f, 2.6f, -1f, 0.7f, 0.60f, secondaryColor, 0.36f, 0.9f)

        // Lower anchoring wave cluster
        drawWave(0.81f, 0.036f, 2.4f, -1f, 1.6f, 0.70f, accentColor, 0.85f, 1.5f)
        drawWave(0.85f, 0.026f, 3.3f, 1f, 2.8f, 0.45f, secondaryColor, 0.62f, 1.0f)
    }
}

/**
 * Compact animated Frequency bar chart for Monthly (Mon..Sun) and Yearly (Jan..Dec) rhythm highlights.
 */
@Composable
fun FrequencyMiniRhythmChart(
    values: List<Int>,
    labels: List<String>,
    accentColor: Color,
    highlightIndex: Int,
    modifier: Modifier = Modifier,
    barMaxHeight: Dp = 62.dp
) {
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    val textPrimary = reviewTextPrimary()
    val textSecondary = reviewTextSecondary()
    val maxVal = (values.maxOrNull() ?: 0).coerceAtLeast(1)
    val growProgress = animatedReviewFloat(1f, delayMs = 220, durationMs = 950)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(if (values.size > 8) 3.dp else 6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        values.forEachIndexed { idx, value ->
            val ratio = (value.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
            val animatedHeight = barMaxHeight * (0.08f + 0.92f * ratio * growProgress).coerceIn(0.08f, 1f)
            val isPeak = idx == highlightIndex && value > 0
            val barColor = when {
                isPeak -> accentColor
                isEInk -> Color(0xFF94A3B8)
                isDark -> Color.White.copy(alpha = 0.24f)
                else -> accentColor.copy(alpha = 0.26f)
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(barMaxHeight),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (values.size > 8) 0.78f else 0.62f)
                            .height(if (value == 0) 4.dp else animatedHeight)
                            .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                            .background(barColor)
                            .then(
                                if (isEInk && isPeak) Modifier.border(1.dp, Color(0xFF111115), RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                                else Modifier
                            )
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = labels.getOrNull(idx).orEmpty(),
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = if (values.size > 8) 9.sp else 10.5.sp,
                    fontWeight = if (isPeak) FontWeight.ExtraBold else FontWeight.Medium,
                    color = if (isPeak) textPrimary else textSecondary,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

fun formatReviewShortDate(dateStr: String?, language: String): String {
    if (dateStr.isNullOrBlank()) return ""
    return try {
        val date = LocalDate.parse(dateStr)
        val locale = when (language) {
            "de" -> Locale.GERMANY
            "fr" -> Locale.FRANCE
            "ka" -> Locale.forLanguageTag("ka")
            "zh" -> Locale.SIMPLIFIED_CHINESE
            "ru" -> Locale.forLanguageTag("ru")
            else -> Locale.US
        }
        val pattern = when (language) {
            "de" -> "d. MMM"
            "zh" -> "M月d日"
            else -> "MMM d"
        }
        date.format(DateTimeFormatter.ofPattern(pattern, locale))
    } catch (_: Exception) {
        dateStr
    }
}

fun localizedShortWeekdays(language: String): List<String> = when (language) {
    "de" -> listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So")
    "fr" -> listOf("Lu", "Ma", "Me", "Je", "Ve", "Sa", "Di")
    "ka" -> listOf("ორ", "სა", "ოთ", "ხუ", "პა", "შა", "კვ")
    "zh" -> listOf("一", "二", "三", "四", "五", "六", "日")
    "ru" -> listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
    else -> listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")
}

fun localizedShortMonths(language: String): List<String> = when (language) {
    "de" -> listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")
    "fr" -> listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")
    "zh" -> listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12")
    else -> listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")
}

@Composable
fun ReviewDialogTopBar(
    currentPage: Int,
    pageCount: Int,
    language: String,
    onJumpToPage: (Int) -> Unit,
    onDismiss: () -> Unit,
    accentColor: Color = PrimaryViolet
) {
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    val isLight = !isDark && !isEInk
    val activeSegColor = when {
        isEInk -> lerp(accentColor, Color(0xFF0F172A), 0.22f)
        isLight -> accentColor
        else -> Color.White
    }
    val inactiveSegColor = when {
        isEInk -> Color(0xFFD4D4D8)
        isLight -> Color(0xFFCBD5E1)
        else -> Color.White.copy(alpha = 0.24f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until pageCount) {
                val fillProgress by animateFloatAsState(
                    targetValue = if (i <= currentPage) 1f else 0f,
                    animationSpec = if (isEInk) tween(0) else tween(320, easing = FastOutSlowInEasing),
                    label = "seg_$i"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onJumpToPage(i) }
                        .testTag("review_step_$i"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(inactiveSegColor)
                    ) {
                        if (fillProgress > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(fillProgress)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(activeSegColor)
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "${currentPage + 1}/$pageCount",
            fontFamily = FrequencyDisplayFontFamily,
            color = reviewTextSecondary(),
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .size(48.dp)
                .testTag("review_close_btn")
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        when {
                            isEInk -> AppCard
                            isLight -> Color(0xFFE2E8F0)
                            else -> Color.White.copy(alpha = 0.14f)
                        },
                        CircleShape
                    )
                    .then(
                        if (isEInk) Modifier.border(1.2.dp, Color(0xFF111115), CircleShape) else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = tr(language, "Schließen", "დახურვა", "关闭", "Close", "Fermer"),
                    tint = reviewTextPrimary(),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun ReviewDialogBottomBar(
    currentPage: Int,
    pageCount: Int,
    language: String,
    onPrevious: () -> Unit,
    onNextOrFinish: () -> Unit,
    accentColor: Color = PrimaryViolet
) {
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    val isLight = !isDark && !isEInk
    val isLastPage = currentPage == pageCount - 1
    val primaryContainer = when {
        isLastPage && isEInk -> Color(0xFF047857)
        isLastPage -> SuccessGreen
        else -> accentColor
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (currentPage > 0) {
            FrequencySecondaryButton(
                text = tr(language, "Zurück", "უკან", "上一步", "Back", "Retour"),
                onClick = onPrevious,
                accentColor = accentColor,
                textColor = reviewTextPrimary(),
                iconVector = Icons.AutoMirrored.Filled.ArrowBack,
                iconTint = reviewTextPrimary(),
                containerColor = when {
                    isEInk -> AppCard
                    isLight -> Color(0xFFE2E8F0)
                    else -> Color.White.copy(alpha = 0.12f)
                },
                borderColor = when {
                    isEInk -> Color(0xFF111115)
                    isLight -> Color(0xFFCBD5E1)
                    else -> Color.White.copy(alpha = 0.28f)
                },
                minHeight = 52.dp,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                testTag = "review_prev_btn"
            )
        }

        FrequencyPrimaryButton(
            text = if (isLastPage) {
                tr(language, "Fertig", "დასრულება", "完成", "Finish", "Terminer")
            } else {
                tr(language, "Weiter", "შემდეგი", "下一步", "Next", "Suivant")
            },
            onClick = onNextOrFinish,
            accentColor = accentColor,
            containerColor = primaryContainer,
            contentColor = if (primaryContainer.luminance() > 0.58f) Color.Black else Color.White,
            trailingIconVector = if (isLastPage) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
            minHeight = 52.dp,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f),
            testTag = "review_next_btn"
        )
    }
}

/**
 * Harmonic sine wave ribbons characteristic of the Frequency Design System.
 * Renders subtle animated undulating resonance lines that react to the theme's accent color.
 */
@Composable
fun FrequencyReviewWaveRibbons(
    accentColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 28.dp,
    alpha: Float = 0.45f
) {
    val isEInk = LocalEInkMode.current
    if (isEInk) return

    val isDark = LocalDarkMode.current
    val infiniteTransition = rememberInfiniteTransition(label = "freqRibbon")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ribbonPhase"
    )

    val strokeColor1 = if (isDark) accentColor.copy(alpha = alpha * 0.80f) else accentColor.copy(alpha = alpha * 0.50f)
    val strokeColor2 = if (isDark) accentColor.copy(alpha = alpha * 0.48f) else accentColor.copy(alpha = alpha * 0.28f)
    val strokeColor3 = if (isDark) Color(0xFF60A5FA).copy(alpha = alpha * 0.36f) else Color(0xFF3B82F6).copy(alpha = alpha * 0.22f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas

        val midY = h * 0.5f
        val step = 6f.coerceAtLeast(w / 60f)

        val p1 = Path()
        val p2 = Path()
        val p3 = Path()

        var x = 0f
        var first = true
        while (x <= w + step) {
            val t = x / w.coerceAtLeast(1f)
            val envelope = sin(t * PI).toFloat().coerceIn(0f, 1f)
            val y1 = midY + sin(t * PI * 2.2 + phase).toFloat() * (h * 0.36f) * (0.28f + 0.72f * envelope)
            val y2 = midY + cos(t * PI * 3.1 + 0.5 - phase).toFloat() * (h * 0.28f) * (0.22f + 0.78f * envelope)
            val y3 = midY + sin(t * PI * 1.8 - 0.7 + phase * 0.8).toFloat() * (h * 0.22f) * (0.18f + 0.82f * envelope)

            if (first) {
                p1.moveTo(x, y1)
                p2.moveTo(x, y2)
                p3.moveTo(x, y3)
                first = false
            } else {
                p1.lineTo(x, y1)
                p2.lineTo(x, y2)
                p3.lineTo(x, y3)
            }
            x += step
        }

        drawPath(
            path = p1,
            brush = Brush.horizontalGradient(listOf(Color.Transparent, strokeColor1, Color.Transparent)),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = p2,
            brush = Brush.horizontalGradient(listOf(Color.Transparent, strokeColor2, Color.Transparent)),
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = p3,
            brush = Brush.horizontalGradient(listOf(Color.Transparent, strokeColor3, Color.Transparent)),
            style = Stroke(width = 1.0.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
