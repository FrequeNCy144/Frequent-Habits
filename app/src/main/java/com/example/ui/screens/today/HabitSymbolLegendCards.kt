package com.example.ui.screens.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.StreakFlameIcon
import com.example.ui.theme.*
import com.frequent.habits.R

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LegendSwipeCard(
    entry: LegendEntry,
    palette: FrequencyPalette
) {
    val isEInk = palette.isEInk
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
            .heightIn(min = 212.dp)
            .testTag("legend_card_${entry.type.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!entry.badge.isNullOrBlank()) {
                Surface(
                    shape = FrequencyShapes.ChipShape,
                    color = palette.accent.copy(alpha = if (isEInk) 0.12f else 0.16f),
                    border = BorderStroke(
                        if (isEInk) 1.5.dp else 1.dp,
                        palette.accent.copy(alpha = if (isEInk) 0.65f else 0.45f)
                    )
                ) {
                    Text(
                        text = entry.badge,
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accentLuminous,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(4.dp))
            }

            LegendSymbolGlyph(
                type = entry.type,
                isEInk = isEInk,
                size = 52.dp,
                palette = palette
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = entry.title,
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = entry.description,
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedMeta,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
            }

            if (entry.tapSteps.isNotEmpty() || !entry.hint.isNullOrBlank()) {
                HorizontalDivider(
                    color = palette.borderSubtle
                )
            }

            if (entry.tapSteps.isNotEmpty()) {
                if (entry.showStepArrows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        entry.tapSteps.forEachIndexed { idx, step ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                LegendSymbolGlyph(
                                    type = step.symbol,
                                    isEInk = isEInk,
                                    size = 18.dp,
                                    palette = palette
                                )
                                Text(
                                    text = step.label,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 11.sp,
                                    fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Medium,
                                    color = if (idx == 0) TextPrimary else palette.mutedMeta,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (idx < entry.tapSteps.lastIndex) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = palette.mutedMeta.copy(alpha = 0.65f),
                                    modifier = Modifier
                                        .padding(horizontal = 6.dp)
                                        .size(12.dp)
                                )
                            }
                        }
                    }
                } else {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        entry.tapSteps.forEach { step ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                LegendSymbolGlyph(
                                    type = step.symbol,
                                    isEInk = isEInk,
                                    size = 17.dp,
                                    palette = palette
                                )
                                Text(
                                    text = step.label,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            } else if (!entry.hint.isNullOrBlank()) {
                Text(
                    text = entry.hint,
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    color = palette.mutedMeta,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
internal fun LegendSymbolGlyph(
    type: LegendSymbolType,
    isEInk: Boolean,
    size: Dp,
    palette: FrequencyPalette = rememberFrequencyPalette()
) {
    val scaleFactor = size.value / 36f
    val borderStroke = (2f * scaleFactor).coerceAtLeast(1.3f).dp
    val dashStrokeColor = if (isEInk) Color(0xFF111115).copy(alpha = 0.85f) else TextSecondary.copy(alpha = 0.78f)
    val dashSeg = (4.5f * scaleFactor).coerceAtLeast(2.2f).dp
    val dashGap = (3.5f * scaleFactor).coerceAtLeast(1.8f).dp

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        when (type) {
            LegendSymbolType.REQUIRED_OPEN -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(borderStroke, if (isEInk) Color(0xFF111115) else TextSecondary.copy(alpha = 0.6f), CircleShape)
                )
            }
            LegendSymbolType.PAST_PENDING -> {
                val isLightMode = !isEInk && AppBg.red > 0.5f
                val amber = if (isEInk || isLightMode) Color(0xFFD97706) else Color(0xFFFACC15)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(amber.copy(alpha = 0.16f), CircleShape)
                        .border(borderStroke, amber, CircleShape)
                )
            }
            LegendSymbolType.OPTIONAL_BUFFER -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = borderStroke.toPx()
                    val inset = strokePx / 2f
                    drawArc(
                        color = dashStrokeColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(this.size.width - strokePx, this.size.height - strokePx),
                        style = Stroke(
                            width = strokePx,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashSeg.toPx(), dashGap.toPx()), 0f)
                        )
                    )
                }
            }
            LegendSymbolType.PERIOD_TARGET_REACHED -> {
                val fg = if (isEInk) Color(0xFF047857) else SuccessGreen
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SuccessGreen.copy(alpha = 0.15f), CircleShape)
                        .border(borderStroke, fg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(size * 0.52f)
                    )
                }
            }
            LegendSymbolType.PERIOD_REST_DAY -> {
                val isLightMode = !isEInk && AppBg.red > 0.5f
                val moonBlue = if (isEInk || isLightMode) RestBlueLight else RestBlue
                val borderCol = if (isEInk) Color(0xFF047857) else SuccessGreen
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(moonBlue.copy(alpha = 0.15f), CircleShape)
                        .border(borderStroke, borderCol, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_moon),
                        contentDescription = null,
                        tint = moonBlue,
                        modifier = Modifier.size(size * 0.48f)
                    )
                }
            }
            LegendSymbolType.COMPLETED_TODAY -> {
                val bg = SuccessGreen
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(bg, CircleShape)
                        .border(borderStroke, if (isEInk) Color(0xFF047857) else bg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(size * 0.52f)
                    )
                }
            }
            LegendSymbolType.FAILED_TODAY -> {
                val bg = FailedRed
                val borderCol = if (isEInk) Color(0xFFB91C1C) else FailedRed
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(bg, CircleShape)
                        .border(borderStroke, borderCol, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(size * 0.48f)
                    )
                }
            }
            LegendSymbolType.PAUSED -> {
                val bg = HabitOrange
                val borderCol = if (isEInk) Color(0xFFC2410C) else HabitOrange
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(bg, CircleShape)
                        .border(borderStroke, borderCol, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_pause),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(size * 0.48f)
                    )
                }
            }
            LegendSymbolType.NUMERIC_RING -> {
                val ringAccent = palette.accent
                val ringStroke = (3f * scaleFactor).coerceAtLeast(1.8f).dp
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ringAccent.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = ringStroke.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
                        drawArc(
                            color = ringAccent.copy(alpha = if (isEInk) 0.55f else 0.4f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(
                                width = strokePx,
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashSeg.toPx(), dashGap.toPx()), 0f)
                            )
                        )
                        drawArc(
                            color = ringAccent,
                            startAngle = -90f,
                            sweepAngle = 220f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = ringAccent,
                        modifier = Modifier.size(size * 0.5f)
                    )
                }
            }
            LegendSymbolType.STREAK_HABIT -> {
                StreakFlameIcon(
                    streak = 5,
                    hasPendingPastDays = false,
                    isPerfectDay = false,
                    contentDescription = null,
                    size = size * 0.86f
                )
            }
            LegendSymbolType.STREAK_HABIT_PENDING -> {
                StreakFlameIcon(
                    streak = 5,
                    hasPendingPastDays = true,
                    isPerfectDay = false,
                    contentDescription = null,
                    size = size * 0.86f
                )
            }
            LegendSymbolType.STREAK_PERFECT -> {
                StreakFlameIcon(
                    streak = 5,
                    hasPendingPastDays = false,
                    isPerfectDay = true,
                    contentDescription = null,
                    size = size * 0.86f
                )
            }
            LegendSymbolType.STREAK_PERFECT_PENDING -> {
                StreakFlameIcon(
                    streak = 5,
                    hasPendingPastDays = true,
                    isPerfectDay = true,
                    contentDescription = null,
                    size = size * 0.86f
                )
            }
        }
    }
}
