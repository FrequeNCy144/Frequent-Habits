package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.frequent.habits.R
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

/**
 * Flicker-free text that keeps its container dimensions stable across all languages.
 * Automatically shrinks font size down from [maxFontSize] to [minFontSize] and, when
 * [maxLines] > 1, enables automatic hyphenation ([Hyphens.Auto]) with tight line height.
 */
@Composable
fun AutoResizeText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign = TextAlign.Center,
    maxFontSize: TextUnit = if (style.fontSize != TextUnit.Unspecified) style.fontSize else 13.sp,
    minFontSize: TextUnit = 9.sp,
    maxLines: Int = 2,
    allowHyphenation: Boolean = maxLines > 1
) {
    val textMeasurer = rememberTextMeasurer()
    val mergedStyle = style.merge(
        TextStyle(
            fontWeight = fontWeight,
            textAlign = textAlign,
            hyphens = if (allowHyphenation && maxLines > 1) Hyphens.Auto else Hyphens.None,
            lineBreak = if (maxLines > 1) LineBreak.Simple else LineBreak.Heading
        )
    )

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = when (textAlign) {
            TextAlign.Start, TextAlign.Left -> Alignment.CenterStart
            TextAlign.End, TextAlign.Right -> Alignment.CenterEnd
            else -> Alignment.Center
        }
    ) {
        val maxWidthPx = if (constraints.hasBoundedWidth) constraints.maxWidth else Constraints.Infinity
        val fittedSize = remember(text, maxWidthPx, mergedStyle, maxFontSize, minFontSize, maxLines) {
            if (maxWidthPx == Constraints.Infinity || maxWidthPx <= 0) {
                maxFontSize
            } else {
                var candidate = maxFontSize.value
                val minVal = minFontSize.value.coerceAtMost(maxFontSize.value)
                var chosen = minVal.sp
                while (candidate >= minVal - 0.01f) {
                    val cSp = candidate.sp
                    val candidateStyle = mergedStyle.copy(
                        fontSize = cSp,
                        lineHeight = (candidate * 1.15f).sp
                    )
                    val result = textMeasurer.measure(
                        text = AnnotatedString(text),
                        style = candidateStyle,
                        maxLines = maxLines,
                        softWrap = maxLines > 1,
                        constraints = Constraints(maxWidth = maxWidthPx)
                    )
                    val fits = !result.hasVisualOverflow &&
                        !result.didOverflowWidth &&
                        !result.didOverflowHeight &&
                        result.lineCount <= maxLines
                    if (fits) {
                        chosen = cSp
                        break
                    }
                    candidate -= 0.5f
                }
                chosen
            }
        }

        Text(
            text = text,
            color = color,
            style = mergedStyle.copy(
                fontSize = fittedSize,
                lineHeight = (fittedSize.value * 1.15f).sp
            ),
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholderText: String? = null,
    labelText: String? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    supportingText: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    containerColor: Color = Color.Unspecified,
    accentColor: Color = PrimaryViolet,
    unfocusedBorderColor: Color = Color.Unspecified,
    focusedTextColor: Color = TextPrimary,
    unfocusedTextColor: Color = TextPrimary,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
    fillMaxWidth: Boolean = true,
    focusRequester: FocusRequester? = null,
    testTag: String? = null
) {
    val palette = rememberFrequencyPalette(accentColor)
    val resolvedContainerColor = if (containerColor != Color.Unspecified) containerColor else palette.inputBg
    val resolvedUnfocusedBorder = if (unfocusedBorderColor != Color.Unspecified) unfocusedBorderColor else palette.border

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = focusedTextColor,
        unfocusedTextColor = unfocusedTextColor,
        focusedBorderColor = if (palette.isEInk) palette.accent else accentColor,
        unfocusedBorderColor = resolvedUnfocusedBorder,
        errorBorderColor = FailedRed,
        errorCursorColor = FailedRed,
        errorSupportingTextColor = FailedRed,
        focusedContainerColor = resolvedContainerColor,
        unfocusedContainerColor = resolvedContainerColor,
        errorContainerColor = FailedRed.copy(alpha = 0.08f),
        focusedLabelColor = if (palette.isEInk) palette.accent else palette.accentLuminous,
        unfocusedLabelColor = if (accentColor == Color(0xFFF59E0B)) Color.White.copy(alpha = 0.6f) else palette.mutedMeta,
        cursorColor = if (palette.isEInk) palette.accent else accentColor
    )

    if (labelText != null) {
        Column(
            modifier = modifier.then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = labelText,
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isError) FailedRed else palette.mutedMeta,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 2.dp)
            )
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = placeholderText?.let {
                    {
                        Text(
                            it,
                            fontFamily = FrequencyBodyFontFamily,
                            color = if (accentColor == Color(0xFFF59E0B)) Color.White.copy(alpha = 0.4f) else palette.mutedMeta.copy(alpha = 0.7f)
                        )
                    }
                },
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                isError = isError,
                supportingText = supportingText,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                visualTransformation = visualTransformation,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                    .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
                colors = fieldColors,
                shape = FrequencyShapes.InputShape
            )
        }
    } else {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholderText?.let {
                {
                    Text(
                        it,
                        fontFamily = FrequencyBodyFontFamily,
                        color = if (accentColor == Color(0xFFF59E0B)) Color.White.copy(alpha = 0.4f) else palette.mutedMeta.copy(alpha = 0.7f)
                    )
                }
            },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            isError = isError,
            supportingText = supportingText,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            visualTransformation = visualTransformation,
            modifier = modifier
                .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
            colors = fieldColors,
            shape = FrequencyShapes.InputShape
        )
    }
}

@Composable
fun AppSegmentedButton(
    options: List<String>,
    selectedIndex: Int,
    onOptionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet,
    testTagPrefix: String? = null
) {
    val palette = rememberFrequencyPalette(accentColor)
    val effectiveAccent = accentColor
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (palette.isEInk) {
        lerp(effectiveAccent, Color.Black, 0.28f)
    } else {
        lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    }
    val unselectedContent = if (palette.isEInk) TextPrimary else TextPrimary.copy(alpha = 0.84f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(FrequencyShapes.ControlShape)
            .background(palette.inputBg)
            .border(if (palette.isEInk) 1.5.dp else 1.dp, palette.border, FrequencyShapes.ControlShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) effectiveAccent else Color.Transparent)
                    .then(
                        if (isSelected) {
                            Modifier.border(
                                width = if (palette.isEInk) 1.5.dp else 1.dp,
                                color = selectedRim,
                                shape = RoundedCornerShape(10.dp)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onOptionSelected(index) }
                    .padding(vertical = 8.dp)
                    .then(
                        if (testTagPrefix != null) Modifier.testTag("${testTagPrefix}_$index") else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                AutoResizeText(
                    text = option,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = FrequencyDisplayFontFamily),
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isSelected) onAccent else unselectedContent,
                    maxFontSize = 13.sp,
                    minFontSize = 8.5.sp,
                    maxLines = 2,
                    allowHyphenation = true,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
fun AppSegmentedButtonWithIcons(
    options: List<Pair<String, Any?>>,
    selectedIndex: Int,
    onOptionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet,
    testTagPrefix: String? = null
) {
    val palette = rememberFrequencyPalette(accentColor)
    val effectiveAccent = accentColor
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (palette.isEInk) {
        lerp(effectiveAccent, Color.Black, 0.28f)
    } else {
        lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    }
    val unselectedContent = if (palette.isEInk) TextPrimary else TextPrimary.copy(alpha = 0.84f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(FrequencyShapes.ControlShape)
            .background(palette.inputBg)
            .border(if (palette.isEInk) 1.5.dp else 1.dp, palette.border, FrequencyShapes.ControlShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEachIndexed { index, (label, icon) ->
            val isSelected = index == selectedIndex
            val contentColor = if (isSelected) onAccent else unselectedContent
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) effectiveAccent else Color.Transparent)
                    .then(
                        if (isSelected) {
                            Modifier.border(
                                width = if (palette.isEInk) 1.5.dp else 1.dp,
                                color = selectedRim,
                                shape = RoundedCornerShape(10.dp)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onOptionSelected(index) }
                    .padding(vertical = 8.dp)
                    .then(
                        if (testTagPrefix != null) Modifier.testTag("${testTagPrefix}_$index") else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    if (icon != null) {
                        when (icon) {
                            is ImageVector -> Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = contentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            is Painter -> Icon(
                                painter = icon,
                                contentDescription = label,
                                tint = contentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            is Int -> Icon(
                                painter = painterResource(id = icon),
                                contentDescription = label,
                                tint = contentColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    AutoResizeText(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = FrequencyDisplayFontFamily),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        color = contentColor,
                        maxFontSize = 13.sp,
                        minFontSize = 9.sp,
                        maxLines = 2,
                        allowHyphenation = true,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }
        }
    }
}

@Composable
fun ModernBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val offsetX by animateDpAsState(
        targetValue = if (isPressed && !palette.isEInk) (-5).dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "back_arrow_offset"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !palette.isEInk) 1.12f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "back_arrow_scale"
    )

    Box(
        modifier = modifier
            .size(42.dp)
            .clip(FrequencyShapes.ControlShape)
            .background(if (palette.isEInk) palette.cardBg else palette.elevatedBg)
            .border(
                width = if (palette.isEInk) 1.5.dp else 1.dp,
                color = if (isPressed) palette.accent.copy(alpha = if (palette.isEInk) 0.9f else 0.72f) else palette.border,
                shape = FrequencyShapes.ControlShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_chevron_left),
            contentDescription = "Back",
            tint = if (isPressed) palette.accentLuminous else TextPrimary,
            modifier = Modifier
                .offset(x = offsetX)
                .scale(scale)
                .size(22.dp)
        )
    }
}
