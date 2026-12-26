package com.example.ui.screens.stats

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import com.example.tr
import com.example.ui.components.getStrengthLabel
import com.example.ui.theme.*

@Composable
fun StatsOverallCard(
    strength: Int,
    language: String,
    accentColor: Color = PrimaryViolet,
    onOverallClick: () -> Unit
) {
    var hasAnimatedTodayStrength by rememberSaveable { mutableStateOf(false) }
    val animStrength = remember { Animatable(if (hasAnimatedTodayStrength) strength.toFloat() else 0f) }

    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    LaunchedEffect(strength, isEInk) {
        if (isEInk) {
            animStrength.snapTo(strength.toFloat())
            hasAnimatedTodayStrength = true
        } else if (!hasAnimatedTodayStrength) {
            animStrength.snapTo(0f)
            animStrength.animateTo(
                targetValue = strength.toFloat(),
                animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing)
            )
            hasAnimatedTodayStrength = true
        } else {
            animStrength.animateTo(
                targetValue = strength.toFloat(),
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
            )
        }
    }
    val animatedStrength = animStrength.value
    val ringColor = remember(strength) {
        when {
            strength < 35 -> HabitRed
            strength < 70 -> HabitYellow
            else -> SuccessGreen
        }
    }
    val strengthLabel = remember(strength, language) { getStrengthLabel(strength, language) }

    val overallInteractionSource = remember { MutableInteractionSource() }
    val overallIsPressed by overallInteractionSource.collectIsPressedAsState()
    val overallArrowOffsetX by animateDpAsState(
        targetValue = if (overallIsPressed && !isEInk) 8.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "overall_arrow_offset"
    )
    val overallArrowScale by animateFloatAsState(
        targetValue = if (overallIsPressed && !isEInk) 1.25f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "overall_arrow_scale"
    )

    val effectiveAccent = accentColor
    val effectiveRingColor = if (isEInk && strength in 35..69) Color(0xFFD97706) else ringColor
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .frequencyGlowingBorder(
                glowColor = effectiveAccent,
                cornerRadius = FrequencyShapes.HeroCardRadius,
                borderWidth = 2.dp,
                isDark = palette.isDark
            )
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape,
                borderColor = Color.Transparent
            )
            .clip(FrequencyShapes.HeroCardShape)
            .clickable(
                interactionSource = overallInteractionSource,
                indication = ripple(),
                onClick = onOverallClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(effectiveAccent.copy(alpha = if (isEInk) 0.12f else 0.16f), CircleShape)
                            .border(
                                1.dp,
                                effectiveAccent.copy(alpha = if (isEInk) 0.65f else 0.30f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = "Strength",
                            tint = effectiveAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = tr(language, "GESAMT-STÄRKE", "საერთო სიძლიერე", "综合稳固度", "OVERALL STRENGTH", "FORCE GLOBALE"),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.85.sp,
                        color = palette.mutedMeta
                    )
                }

                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = "Details",
                    tint = if (overallIsPressed && !isEInk) palette.accentLuminous else palette.mutedMeta,
                    modifier = Modifier
                        .offset(x = overallArrowOffsetX)
                        .scale(overallArrowScale)
                        .size(24.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .padding(top = 8.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                val sweepHalfVal = (animatedStrength / 100f) * 180f
                val trackColor = if (isEInk) Color(0xFFE4E4E7) else palette.elevatedBg
                Canvas(
                    modifier = Modifier
                        .width(290.dp)
                        .height(150.dp)
                ) {
                    val strokeWidth = 17.dp.toPx()
                    val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    val arcRadius = minOf((size.width - strokeWidth) / 2f, size.height - strokeWidth / 2f)
                    val arcCenter = Offset(size.width / 2f, strokeWidth / 2f + arcRadius)
                    val topLeft = Offset(arcCenter.x - arcRadius, arcCenter.y - arcRadius)
                    val arcSize = Size(arcRadius * 2f, arcRadius * 2f)

                    // Subtle instrument scale tick marks inside the gauge
                    val tickInnerR = arcRadius - strokeWidth * 0.92f
                    val tickOuterR = arcRadius - strokeWidth * 0.65f
                    val tickCount = 12
                    for (i in 0..tickCount) {
                        val angleRad = PI + (i.toFloat() / tickCount.toFloat()) * PI
                        val p1 = Offset(
                            arcCenter.x + cos(angleRad).toFloat() * tickInnerR,
                            arcCenter.y + sin(angleRad).toFloat() * tickInnerR
                        )
                        val p2 = Offset(
                            arcCenter.x + cos(angleRad).toFloat() * tickOuterR,
                            arcCenter.y + sin(angleRad).toFloat() * tickOuterR
                        )
                        val isMajor = i % 3 == 0
                        drawLine(
                            color = if (isEInk) Color(0xFF111115).copy(alpha = if (isMajor) 0.5f else 0.22f)
                            else palette.border.copy(alpha = if (isMajor) 0.75f else 0.38f),
                            start = p1,
                            end = p2,
                            strokeWidth = if (isMajor) 1.5.dp.toPx() else 1.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    // Recessed track + subtle rim
                    drawArc(
                        color = trackColor,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = stroke
                    )
                    drawArc(
                        color = if (isEInk) Color(0xFF111115).copy(alpha = 0.25f) else palette.borderSubtle,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
                    )

                    if (sweepHalfVal > 0f) {
                        if (!isEInk) {
                            drawArc(
                                color = effectiveRingColor.copy(alpha = 0.26f),
                                startAngle = 180f,
                                sweepAngle = sweepHalfVal,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth + 8.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        drawArc(
                            brush = if (isEInk) {
                                Brush.horizontalGradient(listOf(effectiveRingColor, effectiveRingColor))
                            } else {
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        effectiveRingColor.copy(alpha = 0.85f),
                                        effectiveRingColor,
                                        lerp(effectiveRingColor, Color.White, 0.28f)
                                    )
                                )
                            },
                            startAngle = 180f,
                            sweepAngle = sweepHalfVal,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = stroke
                        )

                        // Luminous tip node along gauge path
                        if (!isEInk) {
                            val endRad = (180.0 + sweepHalfVal.toDouble()) * (PI / 180.0)
                            val tipCenter = Offset(
                                arcCenter.x + cos(endRad).toFloat() * arcRadius,
                                arcCenter.y + sin(endRad).toFloat() * arcRadius
                            )
                            drawCircle(
                                color = lerp(effectiveRingColor, Color.White, 0.65f),
                                radius = strokeWidth * 0.26f,
                                center = tipCenter
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Text(
                        text = "${animatedStrength.toInt()}",
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 36.sp,
                        letterSpacing = (-1.0).sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    if (strengthLabel.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = strengthLabel,
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = effectiveRingColor
                        )
                    }
                }
            }
        }
    }
}
