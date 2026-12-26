package com.example.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Standardized 44.dp square-rounded Frequency action button (`14.dp` corners, hairline border)
 * matching TodayHeader controls across Dark, Light, and E-Ink modes.
 */
@Composable
fun FrequencyIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    accentColor: Color = PrimaryViolet,
    isHighlighted: Boolean = false,
    testTag: String = "",
    content: @Composable BoxScope.(tint: Color) -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !palette.isEInk) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "freq_icon_btn_scale"
    )
    val tint = when {
        isPressed || isHighlighted -> palette.accentLuminous
        else -> TextPrimary
    }
    val borderColor = when {
        isHighlighted || isPressed -> accentColor.copy(alpha = if (palette.isEInk) 0.9f else 0.72f)
        else -> palette.border
    }

    Box(
        modifier = modifier
            .scale(scale)
            .size(size)
            .clip(FrequencyShapes.ControlShape)
            .background(if (palette.isEInk) palette.cardBg else palette.elevatedBg, FrequencyShapes.ControlShape)
            .border(
                width = if (palette.isEInk) 1.5.dp else 1.dp,
                color = borderColor,
                shape = FrequencyShapes.ControlShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        content(tint)
    }
}

/**
 * Centered Frequency header matching TodayHeader's geometric Plus Jakarta Sans typography
 * and subtle fading accent underline, with symmetric left/right action slots.
 */
@Composable
fun FrequencySubpageHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    accentColor: Color = PrimaryViolet,
    showResonanceRule: Boolean = true,
    isMainTabTitle: Boolean = false,
    topSafePadding: Dp = 0.dp,
    leadingContent: @Composable (BoxScope.() -> Unit)? = null,
    trailingContent: @Composable (BoxScope.() -> Unit)? = null
) {
    val palette = rememberFrequencyPalette(accentColor)
    val titleFontSize = if (isMainTabTitle) 27.sp else 22.sp
    val titleLineHeight = if (isMainTabTitle) 32.sp else 27.sp
    val titleLetterSpacing = if (isMainTabTitle) (-0.5).sp else (-0.4).sp
    val ruleWidth = if (isMainTabTitle) 26.dp else 24.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = topSafePadding)
            .defaultMinSize(minHeight = 46.dp)
    ) {
        if (leadingContent != null) {
            Box(
                modifier = Modifier.align(Alignment.CenterStart),
                contentAlignment = Alignment.CenterStart,
                content = leadingContent
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(
                    horizontal = if (isMainTabTitle) 54.dp else 54.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = titleFontSize,
                lineHeight = titleLineHeight,
                letterSpacing = titleLetterSpacing,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontFamily = FrequencyBodyFontFamily,
                    fontSize = 11.5.sp,
                    color = palette.mutedMeta,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (showResonanceRule) {
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .width(ruleWidth)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(
                            if (palette.isEInk) {
                                SolidColor(palette.accentLuminous)
                            } else {
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        palette.accentLuminous.copy(alpha = 0.85f),
                                        Color.Transparent
                                    )
                                )
                            }
                        )
                )
            }
        }

        if (trailingContent != null) {
            Box(
                modifier = Modifier.align(Alignment.CenterEnd),
                contentAlignment = Alignment.CenterEnd,
                content = trailingContent
            )
        }
    }
}

/**
 * Reusable Frequency card surface container matching Today habit & overview cards.
 */
@Composable
fun FrequencyCard(
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet,
    tintColor: Color? = null,
    tintStrength: Float = 0f,
    borderColor: Color? = null,
    shape: Shape = FrequencyShapes.CardShape,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.(FrequencyPalette) -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = shape,
                accentTint = tintColor,
                tintStrength = tintStrength,
                borderColor = borderColor
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        content(palette)
    }
}

/**
 * Tactile primary CTA button styled in the Frequency Design Language (`14.dp` corners,
 * luminance-safe label contrast, crisp luminous rim).
 */
@Composable
fun FrequencyPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet,
    enabled: Boolean = true,
    iconPainter: Painter? = null,
    iconVector: ImageVector? = null,
    trailingIconVector: ImageVector? = null,
    containerColor: Color? = null,
    contentColor: Color? = null,
    minHeight: Dp = 48.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    fontSize: TextUnit = 14.sp,
    maxLines: Int = 1,
    isLoading: Boolean = false,
    testTag: String = ""
) {
    val palette = rememberFrequencyPalette(accentColor)
    val resolvedBg = when {
        palette.isEInk && !enabled -> Color(0xFFE5E7EB)
        else -> containerColor ?: accentColor
    }
    val resolvedFg = contentColor ?: when {
        palette.isEInk && !enabled -> Color(0xFF4B5563)
        resolvedBg.luminance() > 0.58f -> Color.Black
        else -> Color.White
    }

    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = FrequencyShapes.ControlShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = resolvedBg,
            contentColor = resolvedFg,
            disabledContainerColor = if (palette.isEInk) Color(0xFFE5E7EB) else palette.elevatedBg,
            disabledContentColor = palette.mutedMeta
        ),
        border = when {
            palette.isEInk && enabled -> BorderStroke(1.25.dp, lerp(resolvedBg, Color.Black, 0.28f))
            !palette.isEInk && enabled -> BorderStroke(1.dp, lerp(resolvedBg, Color.White, 0.25f).copy(alpha = 0.45f))
            else -> null
        },
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        contentPadding = contentPadding,
        modifier = modifier
            .defaultMinSize(minHeight = minHeight)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = resolvedFg
            )
            Spacer(modifier = Modifier.width(8.dp))
        } else if (iconPainter != null) {
            Icon(
                painter = iconPainter,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        } else if (iconVector != null) {
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            fontFamily = FrequencyDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
        if (trailingIconVector != null && !isLoading) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = trailingIconVector,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Tactile secondary button styled in the Frequency Design Language (`14.dp` corners,
 * elevated container, hairline border).
 */
@Composable
fun FrequencySecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet,
    enabled: Boolean = true,
    textColor: Color? = null,
    iconPainter: Painter? = null,
    iconVector: ImageVector? = null,
    iconTint: Color? = null,
    trailingIconVector: ImageVector? = null,
    containerColor: Color? = null,
    borderColor: Color? = null,
    minHeight: Dp = 48.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    fontSize: TextUnit = 14.sp,
    maxLines: Int = 1,
    isLoading: Boolean = false,
    testTag: String = ""
) {
    val palette = rememberFrequencyPalette(accentColor)
    val resolvedContainer = containerColor ?: if (palette.isEInk) palette.cardBg else palette.elevatedBg
    val resolvedBorder = borderColor ?: palette.border
    val resolvedFg = textColor ?: TextPrimary
    val resolvedIconTint = iconTint ?: resolvedFg

    OutlinedButton(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = FrequencyShapes.ControlShape,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = resolvedContainer,
            contentColor = resolvedFg,
            disabledContainerColor = palette.elevatedBg.copy(alpha = 0.65f),
            disabledContentColor = palette.mutedMeta
        ),
        border = BorderStroke(
            width = if (palette.isEInk) 1.5.dp else 1.dp,
            color = resolvedBorder
        ),
        contentPadding = contentPadding,
        modifier = modifier
            .defaultMinSize(minHeight = minHeight)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = resolvedIconTint
            )
            Spacer(modifier = Modifier.width(8.dp))
        } else if (iconPainter != null) {
            Icon(
                painter = iconPainter,
                contentDescription = null,
                tint = resolvedIconTint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        } else if (iconVector != null) {
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                tint = resolvedIconTint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            fontFamily = FrequencyDisplayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = fontSize,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
        if (trailingIconVector != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = trailingIconVector,
                contentDescription = null,
                tint = resolvedIconTint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Subtle inline / tertiary Frequency text button (`14.dp` corners, Plus Jakarta Sans).
 */
@Composable
fun FrequencyTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet,
    enabled: Boolean = true,
    color: Color? = null,
    iconVector: ImageVector? = null,
    minHeight: Dp = 44.dp,
    fontSize: TextUnit = 14.sp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    testTag: String = ""
) {
    val palette = rememberFrequencyPalette(accentColor)
    val resolvedColor = color ?: palette.accentLuminous
    TextButton(
        onClick = onClick,
        enabled = enabled,
        shape = FrequencyShapes.ControlShape,
        colors = ButtonDefaults.textButtonColors(
            contentColor = resolvedColor,
            disabledContentColor = palette.mutedMeta
        ),
        contentPadding = contentPadding,
        modifier = modifier
            .defaultMinSize(minHeight = minHeight)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        if (iconVector != null) {
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            fontFamily = FrequencyDisplayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = fontSize,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Standardized equal-height dialog action bar pairing [FrequencySecondaryButton] and [FrequencyPrimaryButton].
 */
@Composable
fun FrequencyDialogButtons(
    dismissText: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet,
    confirmContainerColor: Color? = null,
    confirmIconVector: ImageVector? = null,
    confirmEnabled: Boolean = true,
    dismissEnabled: Boolean = true,
    dismissTestTag: String = "",
    confirmTestTag: String = ""
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FrequencySecondaryButton(
            text = dismissText,
            onClick = onDismiss,
            accentColor = accentColor,
            enabled = dismissEnabled,
            modifier = Modifier.weight(1f),
            testTag = dismissTestTag
        )
        FrequencyPrimaryButton(
            text = confirmText,
            onClick = onConfirm,
            accentColor = accentColor,
            containerColor = confirmContainerColor,
            iconVector = confirmIconVector,
            enabled = confirmEnabled,
            modifier = Modifier.weight(1f),
            testTag = confirmTestTag
        )
    }
}

/**
 * Shared Frequency precision slider thumb (`22.dp` ring with inner core dot, E-Ink safe).
 */
@Composable
fun FrequencySliderThumb(
    palette: FrequencyPalette,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val activeAccent = when {
        !enabled -> palette.mutedMeta
        else -> palette.accent
    }
    val thumbBg = if (palette.isEInk) Color.White else palette.elevatedBg
    val innerDotColor = when {
        !enabled -> palette.mutedMeta
        else -> palette.accentLuminous
    }
    Box(
        modifier = modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(thumbBg, CircleShape)
            .border(
                width = 2.5.dp,
                color = activeAccent,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(innerDotColor, CircleShape)
        )
    }
}

/**
 * Unified Frequency Slider (`6.dp` capsule track without M3 tick dots + [FrequencySliderThumb]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FrequencySlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onValueChangeFinished: (() -> Unit)? = null,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    accentColor: Color = PrimaryViolet,
    testTag: String = ""
) {
    val palette = rememberFrequencyPalette(accentColor)
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val activeAccent = when {
        !enabled -> palette.mutedMeta.copy(alpha = 0.5f)
        else -> accentColor
    }
    val inactiveTrackBg = if (palette.isEInk) Color(0xFFE5E7EB) else palette.elevatedBg
    val trackBorder = if (palette.isEInk) Color(0xFF111115) else palette.border

    Slider(
        value = value,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        valueRange = valueRange,
        steps = steps,
        enabled = enabled,
        thumb = {
            FrequencySliderThumb(palette = palette, enabled = enabled)
        },
        track = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(inactiveTrackBg, CircleShape)
                    .border(
                        width = if (palette.isEInk) 1.25.dp else 1.dp,
                        color = trackBorder,
                        shape = CircleShape
                    )
            ) {
                if (fraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(
                                brush = if (palette.isEInk || !enabled) {
                                    SolidColor(activeAccent)
                                } else {
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            activeAccent,
                                            palette.accentLuminous
                                        )
                                    )
                                }
                            )
                    )
                }
            }
        },
        modifier = modifier.then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    )
}

/**
 * Shared modal dialog surface styled with the Frequency obsidian/light glass border & depth.
 */
@Composable
fun FrequencyDialogSurface(
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet,
    shape: Shape = FrequencyShapes.DialogShape,
    content: @Composable (FrequencyPalette) -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    Surface(
        modifier = modifier,
        shape = shape,
        color = palette.cardBg,
        border = BorderStroke(if (palette.isEInk) 1.5.dp else 1.dp, palette.border),
        shadowElevation = if (palette.isEInk) 0.dp else 16.dp,
        tonalElevation = 0.dp
    ) {
        content(palette)
    }
}

/**
 * Unified Switch color tokens across Wizard, Submenus, and Settings so every switch uses
 * the exact same recessed `inputBg` unchecked track and crisp `border` outline across Light,
 * Dark, and E-Ink themes.
 */
@Composable
fun frequencySwitchColors(
    accentColor: Color = PrimaryViolet
): androidx.compose.material3.SwitchColors {
    val palette = rememberFrequencyPalette(accentColor)
    val onAccentColor = if (accentColor.luminance() > 0.58f) Color.Black else Color.White
    return androidx.compose.material3.SwitchDefaults.colors(
        checkedThumbColor = onAccentColor,
        checkedTrackColor = accentColor,
        uncheckedThumbColor = if (palette.isEInk) Color(0xFF111115) else palette.mutedMeta,
        uncheckedTrackColor = palette.inputBg,
        uncheckedBorderColor = palette.border
    )
}

