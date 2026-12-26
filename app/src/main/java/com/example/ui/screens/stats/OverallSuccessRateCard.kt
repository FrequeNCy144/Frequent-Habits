package com.example.ui.screens.stats

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.tr
import com.example.ui.components.InfoIconButton
import com.example.ui.components.TimeframeSelectorPills
import com.example.ui.components.rememberChartViewportVisibility
import com.example.ui.theme.*
import java.util.Locale
import kotlin.math.roundToInt

import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.frequent.habits.R

@Composable
fun SuccessRateCard(
    title: String,
    doneCount: Int,
    missedCount: Int,
    skippedCount: Int,
    restCount: Int,
    language: String,
    infoTitle: String,
    infoExplanation: String,
    onInfoClick: (String, String) -> Unit,
    showTimeframeSelector: Boolean = false,
    selectedTimeframeIndex: Int = 0,
    accentColor: Color = PrimaryViolet,
    showRest: Boolean = true,
    onTimeframeSelected: (Int) -> Unit = {}
) {
    val effectiveRestCount = if (showRest) restCount else 0
    val totalCount = doneCount + missedCount + skippedCount + effectiveRestCount
    val evaluatedCount = doneCount + missedCount
    val successRatePct = if (evaluatedCount > 0) ((doneCount.toFloat() / evaluatedCount.toFloat()) * 100f).roundToInt() else 0
    val donePct = if (totalCount > 0) ((doneCount.toFloat() / totalCount.toFloat()) * 100f).roundToInt() else 0
    val missedPct = if (totalCount > 0) ((missedCount.toFloat() / totalCount.toFloat()) * 100f).roundToInt() else 0
    val skippedPct = if (totalCount > 0) ((skippedCount.toFloat() / totalCount.toFloat()) * 100f).roundToInt() else 0
    val restPct = if (totalCount > 0) ((effectiveRestCount.toFloat() / totalCount.toFloat()) * 100f).roundToInt() else 0

    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val effectiveSuccessColor = if (isEInk) Color(0xFF047857) else SuccessGreen
    val (hasEnteredViewport, viewportModifier) = rememberChartViewportVisibility()
    val animProgress = remember(doneCount, missedCount, skippedCount, effectiveRestCount, selectedTimeframeIndex, isEInk) {
        Animatable(if (isEInk) 1f else 0f)
    }
    LaunchedEffect(animProgress, isEInk, hasEnteredViewport) {
        if (isEInk) {
            animProgress.snapTo(1f)
        } else if (!hasEnteredViewport) {
            animProgress.snapTo(0f)
        } else {
            animProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing)
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("success_rate_card")
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(effectiveAccent.copy(alpha = if (isEInk) 0.12f else 0.16f), CircleShape)
                            .border(
                                1.dp,
                                effectiveAccent.copy(alpha = if (isEInk) 0.60f else 0.30f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Success Rate",
                            tint = effectiveAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = title.uppercase(Locale.getDefault()),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 11.sp,
                        letterSpacing = 0.85.sp,
                        color = palette.mutedMeta,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    InfoIconButton(
                        title = infoTitle,
                        explanation = infoExplanation,
                        onClick = onInfoClick
                    )
                }
            }

            // Timeframe Selector Row (if enabled)
            if (showTimeframeSelector) {
                Spacer(modifier = Modifier.height(14.dp))
                TimeframeSelectorPills(
                    selectedTimeframeIndex = selectedTimeframeIndex,
                    onTimeframeSelected = onTimeframeSelected,
                    language = language,
                    accentColor = accentColor
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Ring Canvas + Center Content
            val isLightSurface = !palette.isDark
            val doneColor = SuccessGreen
            val doneTextColor = if (isEInk) Color(0xFF047857) else SuccessGreen
            val missedColor = HabitRed
            val skippedColor = if (isEInk) Color(0xFFD97706) else Color(0xFFF97316)
            val restColor = if (isLightSurface) RestBlueLight else RestBlue
            val restTextColor = if (isLightSurface) RestBlueLight else RestBlue

            Box(
                modifier = Modifier
                    .size(180.dp)
                    .then(viewportModifier),
                contentAlignment = Alignment.Center
            ) {
                val ringTrackColor = if (isEInk) Color(0xFFE4E4E7) else palette.elevatedBg

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val animatedFactor = animProgress.value
                    val strokeWidth = 15.dp.toPx()
                    val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)

                    // Recessed ring base track + delicate border
                    drawArc(
                        color = ringTrackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = stroke
                    )
                    drawArc(
                        color = if (isEInk) Color(0xFF111115).copy(alpha = 0.25f) else palette.borderSubtle,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = 1.dp.toPx())
                    )

                    if (totalCount > 0) {
                        val activeValues = buildList {
                            if (doneCount > 0) add(doneCount to doneColor)
                            if (missedCount > 0) add(missedCount to missedColor)
                            if (skippedCount > 0) add(skippedCount to skippedColor)
                            if (showRest && effectiveRestCount > 0) add(effectiveRestCount to restColor)
                        }

                        val activeCount = activeValues.size
                        val gapAngle = if (activeCount > 1) 7f else 0f
                        val totalGapAngle = activeCount * gapAngle
                        val availableAngle = (360f - totalGapAngle) * animatedFactor

                        var currentStartAngle = -90f

                        activeValues.forEach { (count, color) ->
                            val sweep = (count.toFloat() / totalCount.toFloat()) * availableAngle
                            if (sweep > 0f) {
                                if (!isEInk) {
                                    drawArc(
                                        color = color.copy(alpha = 0.22f),
                                        startAngle = currentStartAngle,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeWidth + 7.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                                drawArc(
                                    color = color,
                                    startAngle = currentStartAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = stroke
                                )
                                currentStartAngle += sweep + gapAngle
                            }
                        }
                    }
                }

                // Center Information
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(effectiveSuccessColor.copy(alpha = if (isEInk) 0.12f else 0.16f), CircleShape)
                            .border(
                                1.dp,
                                effectiveSuccessColor.copy(alpha = if (isEInk) 0.60f else 0.35f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Success",
                            tint = effectiveSuccessColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${(successRatePct * animProgress.value).roundToInt()}%",
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 27.sp,
                        letterSpacing = (-0.6).sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tr(
                            language,
                            "$doneCount von $evaluatedCount",
                            "$doneCount $evaluatedCount -დან",
                            "$doneCount / $evaluatedCount",
                            "$doneCount of $evaluatedCount",
                            "$doneCount sur $evaluatedCount"
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.mutedMeta
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Summary Metrics Cards at the bottom (symmetrical 2x2 grid when Rest is shown, or 3 balanced columns otherwise)
            if (showRest) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricPillBox(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.CheckCircle,
                            iconTint = doneTextColor,
                            bgColor = doneColor.copy(alpha = if (isLightSurface) 0.14f else 0.18f),
                            textColor = doneTextColor,
                            value = "$donePct%",
                            count = doneCount,
                            label = tr(language, "Erreicht", "შესრულებულია", "完成", "Done", "Terminé"),
                            accentColor = accentColor
                        )
                        MetricPillBox(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Close,
                            iconTint = missedColor,
                            bgColor = missedColor.copy(alpha = if (isLightSurface) 0.14f else 0.18f),
                            textColor = missedColor,
                            value = "$missedPct%",
                            count = missedCount,
                            label = tr(language, "Gescheitert", "გაუშვა", "未达成", "Missed", "Échoué"),
                            accentColor = accentColor
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricPillBox(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.FastForward,
                            iconTint = skippedColor,
                            bgColor = skippedColor.copy(alpha = if (isLightSurface) 0.14f else 0.18f),
                            textColor = skippedColor,
                            value = "$skippedPct%",
                            count = skippedCount,
                            label = tr(language, "Skipped", "გამოტოვებული", "已跳过", "Skipped", "Ignoré"),
                            accentColor = accentColor
                        )
                        MetricPillBox(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("success_rate_rest_tile"),
                            iconRes = R.drawable.ic_moon,
                            iconTint = restTextColor,
                            bgColor = restColor.copy(alpha = if (isLightSurface) 0.16f else 0.18f),
                            textColor = restTextColor,
                            value = "$restPct%",
                            count = effectiveRestCount,
                            label = tr(language, "Ruhetag", "დასვენება", "休息日", "Rest", "Repos"),
                            accentColor = accentColor
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricPillBox(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.CheckCircle,
                        iconTint = doneTextColor,
                        bgColor = doneColor.copy(alpha = if (isLightSurface) 0.14f else 0.18f),
                        textColor = doneTextColor,
                        value = "$donePct%",
                        count = doneCount,
                        label = tr(language, "Erreicht", "შესრულებულია", "完成", "Done", "Terminé"),
                        accentColor = accentColor
                    )
                    MetricPillBox(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Close,
                        iconTint = missedColor,
                        bgColor = missedColor.copy(alpha = if (isLightSurface) 0.14f else 0.18f),
                        textColor = missedColor,
                        value = "$missedPct%",
                        count = missedCount,
                        label = tr(language, "Gescheitert", "გაუშვა", "未达成", "Missed", "Échoué"),
                        accentColor = accentColor
                    )
                    MetricPillBox(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.FastForward,
                        iconTint = skippedColor,
                        bgColor = skippedColor.copy(alpha = if (isLightSurface) 0.14f else 0.18f),
                        textColor = skippedColor,
                        value = "$skippedPct%",
                        count = skippedCount,
                        label = tr(language, "Skipped", "გამოტოვებული", "已跳过", "Skipped", "Ignoré"),
                        accentColor = accentColor
                    )
                }
            }
        }
    }
}

@Composable
fun MetricPillBox(
    modifier: Modifier = Modifier,
    iconTint: Color,
    bgColor: Color,
    value: String,
    count: Int,
    label: String,
    textColor: Color = iconTint,
    tileBorderAccent: Color? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    iconRes: Int? = null,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val isLightMode = !palette.isDark && !isEInk
    val accentForSurface = textColor
    val effectiveBorderAccent = tileBorderAccent ?: accentForSurface
    val tileSurfaceColor = when {
        isEInk -> lerp(palette.cardBg, accentForSurface, 0.05f)
        isLightMode -> lerp(palette.elevatedBg, accentForSurface, 0.06f)
        else -> lerp(palette.elevatedBg, accentForSurface, 0.09f)
    }
    val tileBorderColor = when {
        tileBorderAccent != null -> tileBorderAccent.copy(alpha = if (!palette.isDark) 0.72f else 0.60f)
        else -> lerp(palette.border, effectiveBorderAccent, if (isEInk) 0.45f else 0.30f)
    }

    Surface(
        modifier = modifier,
        color = tileSurfaceColor,
        shape = FrequencyShapes.ControlShape,
        border = BorderStroke(if (isEInk) 1.2.dp else if (tileBorderAccent != null) 1.2.dp else 1.dp, tileBorderColor)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(bgColor, CircleShape)
                    .border(
                        width = if (isEInk) 1.dp else 0.8.dp,
                        color = accentForSurface.copy(alpha = if (isEInk) 0.65f else 0.35f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    icon != null -> Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = iconTint,
                        modifier = Modifier.size(14.dp)
                    )
                    iconRes != null -> Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = label,
                        tint = iconTint,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$count",
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Text(
                text = value,
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontFamily = FrequencyBodyFontFamily,
                fontSize = 11.sp,
                color = palette.mutedMeta,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
