package com.example.ui.screens.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.ui.theme.*
import com.frequent.habits.R

@Composable
internal fun LegendSwipeCard(
    entry: LegendEntry,
    isEInk: Boolean,
    borderColor: Color
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = AppCard,
        border = BorderStroke(if (isEInk) 1.5.dp else 1.dp, borderColor),
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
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
                    shape = RoundedCornerShape(999.dp),
                    color = if (isEInk) AppCard else ProgressTrack,
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Text(
                        text = entry.badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(4.dp))
            }

            LegendSymbolGlyph(
                type = entry.type,
                isEInk = isEInk,
                size = 52.dp
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = entry.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
            }

            if (entry.tapSteps.isNotEmpty() || !entry.hint.isNullOrBlank()) {
                HorizontalDivider(
                    color = if (isEInk) Color(0xFF111115).copy(alpha = 0.25f) else AppBorder.copy(alpha = 0.7f)
                )
            }

            if (entry.tapSteps.isNotEmpty()) {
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
                                size = 18.dp
                            )
                            Text(
                                text = step.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 11.sp,
                                fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Medium,
                                color = if (idx == 0) TextPrimary else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (idx < entry.tapSteps.lastIndex) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = TextSecondary.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .padding(horizontal = 6.dp)
                                    .size(12.dp)
                            )
                        }
                    }
                }
            } else if (!entry.hint.isNullOrBlank()) {
                Text(
                    text = entry.hint,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    color = TextSecondary,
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
    size: Dp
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
                val fg = if (isEInk) Color(0xFF111115) else SuccessGreen
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(if (isEInk) AppCard else SuccessGreen.copy(alpha = 0.15f), CircleShape)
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
                val fg = if (isEInk) Color(0xFF111115) else SuccessGreen
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(if (isEInk) AppCard else SuccessGreen.copy(alpha = 0.15f), CircleShape)
                        .border(borderStroke, fg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_moon),
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(size * 0.48f)
                    )
                }
            }
            LegendSymbolType.COMPLETED_TODAY -> {
                val bg = if (isEInk) Color(0xFF111115) else SuccessGreen
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(bg, CircleShape)
                        .border(borderStroke, bg, CircleShape),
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
                val bg = if (isEInk) Color(0xFF3F3F46) else FailedRed
                val borderCol = if (isEInk) Color(0xFF111115) else FailedRed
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
                val bg = if (isEInk) Color(0xFFA1A1AA) else HabitOrange
                val borderCol = if (isEInk) Color(0xFF111115) else HabitOrange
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
                        tint = if (isEInk) Color(0xFF111115) else Color.White,
                        modifier = Modifier.size(size * 0.48f)
                    )
                }
            }
            LegendSymbolType.NUMERIC_RING -> {
                val ringAccent = if (isEInk) Color(0xFF111115) else PrimaryViolet
                val ringStroke = (3f * scaleFactor).coerceAtLeast(1.8f).dp
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ringAccent.copy(alpha = if (isEInk) 0.08f else 0.12f), CircleShape),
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
        }
    }
}
