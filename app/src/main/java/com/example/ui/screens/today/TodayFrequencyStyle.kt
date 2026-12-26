package com.example.ui.screens.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.frequencyAmbientBackdrop as sharedFrequencyAmbientBackdrop
import com.example.ui.theme.frequencyGlowingBorder as sharedFrequencyGlowingBorder

// Re-export the centralized Frequency Design System tokens & modifiers for Today callers
// so Today remains the canonical prototype backed by a single app-wide source of truth.
val FrequencyDisplayFontFamily = com.example.ui.theme.FrequencyDisplayFontFamily
val FrequencyBodyFontFamily = com.example.ui.theme.FrequencyBodyFontFamily
val FrequencySerifFontFamily = com.example.ui.theme.FrequencySerifFontFamily

typealias TodayFrequencyPalette = com.example.ui.theme.FrequencyPalette

@Composable
fun rememberTodayFrequencyPalette(
    accentColor: Color = PrimaryViolet
): TodayFrequencyPalette = com.example.ui.theme.rememberFrequencyPalette(accentColor)

@Composable
fun FrequencySectionHeader(
    title: String,
    palette: TodayFrequencyPalette,
    trailingMeta: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = FrequencySerifFontFamily,
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.5.sp,
            letterSpacing = 0.15.sp,
            color = palette.sectionTitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    brush = if (palette.isEInk) {
                        Brush.horizontalGradient(
                            listOf(palette.sectionRuleStart, palette.sectionRuleStart)
                        )
                    } else {
                        Brush.horizontalGradient(
                            colors = listOf(
                                palette.sectionRuleStart,
                                palette.accent.copy(alpha = if (palette.isDark) 0.14f else 0.10f),
                                Color.Transparent
                            )
                        )
                    }
                )
        )

        if (!trailingMeta.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = trailingMeta.uppercase(),
                fontFamily = FrequencyBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                letterSpacing = 1.15.sp,
                color = palette.mutedMeta,
                maxLines = 1
            )
        }
    }
}

fun Modifier.frequencyAmbientBackdrop(
    palette: TodayFrequencyPalette,
    topInset: Dp = 0.dp
): Modifier = sharedFrequencyAmbientBackdrop(palette, topInset)

fun Modifier.frequencyGlowingBorder(
    glowColor: Color,
    cornerRadius: Dp = 22.dp,
    borderWidth: Dp = 2.dp,
    boosted: Boolean = false,
    isDark: Boolean = true
): Modifier = sharedFrequencyGlowingBorder(
    glowColor = glowColor,
    cornerRadius = cornerRadius,
    borderWidth = borderWidth,
    boosted = boosted,
    isDark = isDark
)
