package com.example.widget

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.theme.FrequencyBodyFontFamily
import com.example.ui.theme.FrequencyDisplayFontFamily
import com.example.ui.theme.FrequencyPalette
import com.example.ui.theme.FrequencyShapes
import com.frequent.habits.R

@Composable
fun WidgetConfigPreviewCard(
    themeMode: WidgetThemeOverride,
    effectiveOpacity: Float,
    sortCompletedToBottom: Boolean,
    hideCompleted: Boolean,
    appDarkMode: Boolean,
    appEInkMode: Boolean,
    accentColor: Color,
    palette: FrequencyPalette,
    language: String,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val systemDark = (configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    val previewEInk = when (themeMode) {
        WidgetThemeOverride.E_INK -> true
        WidgetThemeOverride.DARK,
        WidgetThemeOverride.LIGHT,
        WidgetThemeOverride.SYSTEM -> false
        WidgetThemeOverride.FOLLOW_APP -> appEInkMode
    }
    val previewDark = when (themeMode) {
        WidgetThemeOverride.DARK -> true
        WidgetThemeOverride.LIGHT -> false
        WidgetThemeOverride.E_INK -> false
        WidgetThemeOverride.SYSTEM -> systemDark
        WidgetThemeOverride.FOLLOW_APP -> if (appEInkMode) false else appDarkMode
    }

    val clampedOpacity = effectiveOpacity.coerceIn(0f, 1f)
    val cardOpacity = WidgetBitmapUtils.resolveCardOpacityFraction(
        widgetOpacity = clampedOpacity,
        isDark = previewDark,
        isEInk = previewEInk
    )

    val widgetBgBase = when {
        previewEInk -> Color.White
        previewDark -> lerp(Color(0xFF05060C), accentColor, 0.055f)
        else -> lerp(Color(0xFFEBEEF6), accentColor, 0.03f)
    }
    val widgetBgColor = if (previewEInk) {
        Color.White
    } else {
        widgetBgBase.copy(alpha = clampedOpacity)
    }
    val widgetBorderColor = when {
        previewEInk -> Color(0xFF111115)
        clampedOpacity <= 0.1f -> Color.Transparent
        previewDark -> lerp(Color(0xFF2B3554), accentColor, 0.26f).copy(alpha = (clampedOpacity * 0.9f).coerceIn(0f, 1f))
        else -> lerp(Color(0xFFC1CBE0), accentColor, 0.24f).copy(alpha = (clampedOpacity * 0.9f).coerceIn(0f, 1f))
    }
    val primaryText = when {
        previewEInk -> Color.Black
        previewDark -> Color(0xFFF1F5F9)
        else -> Color(0xFF0F172A)
    }
    val secondaryText = when {
        previewEInk -> Color(0xFF222226)
        previewDark -> Color(0xFF94A3B8)
        else -> Color(0xFF64748B)
    }
    val itemNormalTop = when {
        previewEInk -> Color.White
        previewDark -> Color(0xFF242B40).copy(alpha = cardOpacity)
        else -> Color.White.copy(alpha = cardOpacity)
    }
    val itemNormalBottom = when {
        previewEInk -> Color.White
        previewDark -> Color(0xFF1B2030).copy(alpha = cardOpacity)
        else -> Color.White.copy(alpha = cardOpacity)
    }
    val itemCompletedTop = when {
        previewEInk -> Color(0xFFF0FDF4)
        previewDark -> Color(0xFF1A4234).copy(alpha = cardOpacity)
        else -> Color(0xFFECFDF5).copy(alpha = cardOpacity)
    }
    val itemCompletedBottom = when {
        previewEInk -> Color(0xFFF0FDF4)
        previewDark -> Color(0xFF133127).copy(alpha = cardOpacity)
        else -> Color(0xFFECFDF5).copy(alpha = cardOpacity)
    }
    val itemBorder = when {
        previewEInk -> Color(0xFF111115)
        previewDark -> Color(0xFF394566).copy(alpha = cardOpacity)
        else -> Color(0xFFC1CBE0).copy(alpha = cardOpacity)
    }
    val itemCompletedBorder = when {
        previewEInk -> Color(0xFF047857)
        else -> Color(0xFF10B981).copy(alpha = cardOpacity)
    }
    val progressTrackColor = when {
        previewEInk -> Color(0xFFF3F4F6)
        previewDark -> lerp(Color(0xFF1B2030), accentColor, 0.12f).copy(alpha = cardOpacity)
        else -> lerp(Color(0xFFE6EBF5), accentColor, 0.08f).copy(alpha = cardOpacity)
    }
    val progressTrackBorder = when {
        previewEInk -> Color(0xFF111115)
        previewDark -> lerp(Color(0xFF394566), accentColor, 0.28f).copy(alpha = cardOpacity)
        else -> lerp(Color(0xFFC1CBE0), accentColor, 0.26f).copy(alpha = cardOpacity)
    }
    val streakBgBrush = when {
        previewEInk -> Brush.verticalGradient(listOf(Color.White, Color.White))
        previewDark -> Brush.verticalGradient(
            listOf(
                Color(0xFF38272D).copy(alpha = cardOpacity),
                Color(0xFF2B1E23).copy(alpha = cardOpacity)
            )
        )
        else -> Brush.verticalGradient(
            listOf(
                Color(0xFFFFF2EB).copy(alpha = cardOpacity),
                Color(0xFFFFF2EB).copy(alpha = cardOpacity)
            )
        )
    }

    val openHabit = PreviewHabitSample(
        name = tr(language, "10 Min. Lesen", "10 წთ კითხვა", "阅读10分钟", "Read 10 min", "Lire 10 min"),
        subtitle = null,
        accent = Color(0xFF3B82F6),
        isDone = false
    )
    val doneHabit = PreviewHabitSample(
        name = tr(language, "Wasser trinken", "წყლის დალევა", "多喝水", "Drink water", "Boire de l'eau"),
        subtitle = null,
        accent = Color(0xFF10B981),
        isDone = true
    )
    val previewRows = when {
        hideCompleted -> listOf(openHabit)
        sortCompletedToBottom -> listOf(openHabit, doneHabit)
        else -> listOf(doneHabit, openHabit)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = tr(language, "VORSCHAU", "წინასწარი ხედი", "实时预览", "PREVIEW", "APERÇU"),
            fontFamily = FrequencyDisplayFontFamily,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = palette.sectionTitle,
            letterSpacing = 0.8.sp
        )

        // Subtle wallpaper-like backdrop so widget transparency is clearly visible
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(FrequencyShapes.HeroCardShape)
                .background(
                    if (palette.isEInk) {
                        Brush.linearGradient(listOf(Color(0xFFF3F4F6), Color(0xFFE5E7EB)))
                    } else {
                        Brush.linearGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.32f),
                                Color(0xFF1E293B).copy(alpha = 0.72f),
                                Color(0xFF0F172A).copy(alpha = 0.88f)
                            )
                        )
                    }
                )
                .border(
                    width = if (palette.isEInk) 1.5.dp else 1.dp,
                    color = palette.border,
                    shape = FrequencyShapes.HeroCardShape
                )
                .padding(14.dp)
        ) {
            if (!palette.isEInk) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        color = accentColor.copy(alpha = 0.25f),
                        radius = size.minDimension * 0.42f,
                        center = Offset(size.width * 0.82f, size.height * 0.24f)
                    )
                    drawCircle(
                        color = Color(0xFF00E5FF).copy(alpha = 0.16f),
                        radius = size.minDimension * 0.30f,
                        center = Offset(size.width * 0.18f, size.height * 0.78f)
                    )
                }
            }

            // Widget container preview
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = widgetBgColor,
                border = BorderStroke(if (previewEInk) 1.5.dp else 1.dp, widgetBorderColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Header row: Progress bar pill on the left, Streak badge on the right
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .background(progressTrackColor)
                                .border(
                                    width = if (previewEInk) 1.5.dp else 1.dp,
                                    color = progressTrackBorder,
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.5f)
                                    .fillMaxHeight()
                                    .background(accentColor)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .background(brush = streakBgBrush)
                                .border(
                                    width = if (previewEInk) 1.5.dp else 1.2.dp,
                                    color = if (previewEInk) {
                                        com.example.ui.theme.HabitStreakFlame
                                    } else {
                                        com.example.ui.theme.HabitStreakFlame.copy(alpha = 0.70f * cardOpacity)
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .padding(horizontal = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_streak_perfect_active),
                                    contentDescription = null,
                                    tint = com.example.ui.theme.HabitStreakFlame,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "7d",
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryText
                                )
                            }
                        }
                    }

                    // Sample rows
                    previewRows.forEach { sample ->
                        val cardShape = RoundedCornerShape(14.dp)
                        val cardBrush = if (sample.isDone) {
                            Brush.verticalGradient(listOf(itemCompletedTop, itemCompletedBottom))
                        } else {
                            Brush.verticalGradient(listOf(itemNormalTop, itemNormalBottom))
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(cardShape)
                                .background(brush = cardBrush)
                                .border(
                                    width = if (previewEInk) 1.2.dp else 1.dp,
                                    color = if (sample.isDone) itemCompletedBorder else itemBorder,
                                    shape = cardShape
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(sample.accent.copy(alpha = if (previewEInk) 0.14f else 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(sample.accent)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = sample.name,
                                        fontFamily = FrequencyDisplayFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = primaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!sample.subtitle.isNullOrBlank()) {
                                        Text(
                                            text = sample.subtitle,
                                            fontFamily = FrequencyBodyFontFamily,
                                            fontSize = 10.5.sp,
                                            color = if (sample.isDone) Color(0xFF10B981) else secondaryText,
                                            maxLines = 1
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (sample.isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (sample.isDone) Color(0xFF10B981) else secondaryText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class PreviewHabitSample(
    val name: String,
    val subtitle: String?,
    val accent: Color,
    val isDone: Boolean
)
