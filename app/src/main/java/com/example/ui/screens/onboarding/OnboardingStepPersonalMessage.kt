package com.example.ui.screens.onboarding

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun OnboardingStepPersonalMessage(
    accentColor: Color,
    isActivePage: Boolean = true
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = if (isEInk) TextPrimary else palette.accentLuminous
    val scrollState = rememberScrollState()

    var revealed by remember(isEInk) { mutableStateOf(isEInk) }
    var skipToEnd by remember(isEInk) { mutableStateOf(isEInk) }
    LaunchedEffect(isActivePage, isEInk) {
        if (isActivePage || isEInk) revealed = true
    }

    val instant = isEInk || skipToEnd

    val cardProgress = rememberLetterBlockProgress(revealed, instant, delayMs = 0, durationMs = 460)
    val greetingProgress = rememberLetterBlockProgress(revealed, instant, delayMs = 90)
    val para1Progress = rememberLetterBlockProgress(revealed, instant, delayMs = 200)
    val para2Progress = rememberLetterBlockProgress(revealed, instant, delayMs = 340)
    val para3Progress = rememberLetterBlockProgress(revealed, instant, delayMs = 480)
    val signatureProgress = rememberLetterBlockProgress(revealed, instant, delayMs = 610, durationMs = 560)
    val flourishProgress = rememberLetterBlockProgress(revealed, instant, delayMs = 740, durationMs = 640)
    val psProgress = rememberLetterBlockProgress(revealed, instant, delayMs = 820, durationMs = 520)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 16.dp)
            .testTag("onboarding_personal_message_page")
    ) {
        OnboardingPageHeader(
            title = "Personal Message",
            subtitle = "Please take a moment to read this",
            palette = palette,
            titleTestTag = "onboarding_personal_message_title"
        )

        Spacer(modifier = Modifier.height(18.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    if (!instant) {
                        alpha = cardProgress
                        translationY = (1f - cardProgress) * 16.dp.toPx()
                        val s = 0.985f + 0.015f * cardProgress
                        scaleX = s
                        scaleY = s
                    }
                }
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.HeroCardShape
                )
                .clickable(
                    enabled = !instant && psProgress < 1f,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    skipToEnd = true
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Hey,",
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.letterRevealMotion(greetingProgress, instant)
                )

                Text(
                    text = buildAnnotatedString {
                        append("I just wanted to welcome you personally. I'm ")
                        withStyle(
                            SpanStyle(
                                color = effectiveAccent,
                                fontFamily = FrequencySerifFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.5.sp
                            )
                        ) {
                            append("FrequeNCy")
                        }
                        append(", the person behind this app. I built it after searching high and low — and testing more habit trackers than I can count — to find one that actually clicks with me. As you can probably guess, I never found one. So here we are!")
                    },
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.5.sp,
                        lineHeight = 23.sp
                    ),
                    color = TextPrimary,
                    modifier = Modifier.letterRevealMotion(para1Progress, instant)
                )

                Text(
                    text = "My goal was simple: build something that actually makes showing up easier. A lot of it comes from years of learning from books like Atomic Habits, science voices like Andrew Huberman, and even spiritual teachers. I don't know what it is — the ultra-clean design, the deep statistics, or the science-based features — but this just works for me. Maybe for you too!",
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.5.sp,
                        lineHeight = 23.sp
                    ),
                    color = TextPrimary,
                    modifier = Modifier.letterRevealMotion(para2Progress, instant)
                )

                Text(
                    text = "You still have to take the steps yourself, of course — but I'm rooting for you. Take a moment on the next pages and shape this app into the habit tracker that works for you.",
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.5.sp,
                        lineHeight = 23.sp
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    modifier = Modifier.letterRevealMotion(para3Progress, instant)
                )

                Spacer(modifier = Modifier.height(2.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.letterRevealMotion(signatureProgress, instant)
                ) {
                    Text(
                        text = "Thanks for reading,",
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp),
                        color = TextPrimary
                    )
                    Text(
                        text = "FrequeNCy",
                        fontFamily = FrequencySerifFontFamily,
                        fontStyle = FontStyle.Italic,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 23.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = effectiveAccent
                    )
                    // Delicate drawn frequency signature flourish
                    Canvas(
                        modifier = Modifier
                            .width(106.dp)
                            .height(10.dp)
                    ) {
                        val drawFrac = if (instant) 1f else flourishProgress
                        if (size.width > 1f && drawFrac > 0.01f) {
                            val steps = 36
                            val maxSteps = (steps * drawFrac).toInt().coerceAtLeast(1)
                            val path = Path()
                            for (i in 0..maxSteps) {
                                val t = i.toFloat() / steps
                                val x = size.width * t
                                val wave = sin(t * PI * 2.2).toFloat() * (1f - t * 0.4f) * (size.height * 0.28f)
                                val y = size.height * 0.45f - wave
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawPath(
                                path = path,
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        effectiveAccent.copy(alpha = if (isEInk) 0.9f else 0.85f),
                                        effectiveAccent.copy(alpha = if (isEInk) 0.4f else 0.22f)
                                    )
                                ),
                                style = Stroke(
                                    width = 1.6.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = palette.borderSubtle,
                    modifier = Modifier.graphicsLayer {
                        if (!instant) {
                            alpha = psProgress
                            scaleX = 0.25f + 0.75f * psProgress
                        }
                    }
                )

                Text(
                    text = "P.S. If you ever feel like reaching out — feedback, ideas, or just a quick hello — I'd genuinely love to hear from you. You can find me anytime in Settings under Project & Feedback.",
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        fontStyle = FontStyle.Italic
                    ),
                    color = palette.mutedMeta,
                    modifier = Modifier.letterRevealMotion(psProgress, instant)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun rememberLetterBlockProgress(
    revealed: Boolean,
    instant: Boolean,
    delayMs: Int,
    durationMs: Int = 520
): Float {
    val progress by animateFloatAsState(
        targetValue = if (revealed || instant) 1f else 0f,
        animationSpec = if (instant) tween(0) else tween(
            durationMillis = durationMs,
            delayMillis = delayMs,
            easing = FastOutSlowInEasing
        ),
        label = "letter_block_$delayMs"
    )
    return progress.coerceIn(0f, 1f)
}

private fun Modifier.letterRevealMotion(
    progress: Float,
    instant: Boolean
): Modifier = graphicsLayer {
    if (!instant) {
        alpha = progress.coerceIn(0f, 1f)
        translationY = (1f - progress) * 10.dp.toPx()
    }
}

/**
 * Shared top heading block used across onboarding pages so every page title
 * sits at the exact same vertical height (even when an info icon is beside it).
 */
@Composable
internal fun OnboardingPageHeader(
    title: String,
    subtitle: String,
    palette: FrequencyPalette,
    modifier: Modifier = Modifier,
    titleTestTag: String? = null,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 26.sp,
                        lineHeight = 32.sp,
                        letterSpacing = (-0.4).sp
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .then(if (titleTestTag != null) Modifier.testTag(titleTestTag) else Modifier)
                )
                if (trailingAction != null) {
                    Spacer(modifier = Modifier.width(2.dp))
                    trailingAction()
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = subtitle,
            fontFamily = FrequencyBodyFontFamily,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                lineHeight = 18.sp
            ),
            color = palette.mutedMeta,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
