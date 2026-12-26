package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.tr
import com.example.ui.theme.*
import com.frequent.habits.R

@Composable
fun CompletionsBarChart(
    points: List<TrendPoint>,
    habitColor: Color,
    modifier: Modifier = Modifier,
    language: String = "de",
    animationKey: Any = points
) {
    val displayPoints = remember(points) {
        if (points.isNotEmpty()) points else List(6) { TrendPoint("-", 0f, 0) }
    }
    val hasAnyActivity = remember(points) {
        points.any { it.completions > 0 }
    }
    val palette = rememberFrequencyPalette(habitColor)
    val isEInk = palette.isEInk
    val maxCount = remember(displayPoints) { (displayPoints.maxOfOrNull { it.completions } ?: 1).coerceAtLeast(1) }

    val (hasEnteredViewport, viewportModifier) = rememberChartViewportVisibility()
    val masterAnim = remember(points, animationKey) { Animatable(if (isEInk) 1f else 0f) }
    LaunchedEffect(points, animationKey, isEInk, hasEnteredViewport) {
        if (isEInk) {
            masterAnim.snapTo(1f)
        } else if (!hasEnteredViewport) {
            masterAnim.snapTo(0f)
        } else {
            masterAnim.snapTo(0f)
            val duration = (640 + displayPoints.size * 48).coerceIn(820, 1150)
            masterAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = duration, easing = FastOutSlowInEasing)
            )
        }
    }
    val masterProgress = masterAnim.value

    val isScrollable = displayPoints.size > 6
    val scrollState = rememberScrollState()
    LaunchedEffect(displayPoints.size, animationKey, isScrollable, scrollState.maxValue > 0) {
        if (isScrollable && scrollState.maxValue > 0) {
            scrollState.scrollTo(scrollState.maxValue)
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val contentWidth = if (isScrollable) {
            maxOf(maxWidth, 52.dp * displayPoints.size)
        } else {
            maxWidth
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isScrollable) Modifier.horizontalScroll(scrollState) else Modifier)
        ) {
        Column(modifier = Modifier.width(contentWidth)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .then(viewportModifier)
                .padding(top = 10.dp, bottom = 4.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val midY = size.height * 0.5f
                val baseY = size.height
                drawLine(
                    color = if (isEInk) Color(0xFF111115).copy(alpha = 0.22f) else palette.borderSubtle,
                    start = Offset(0f, midY),
                    end = Offset(size.width, midY),
                    strokeWidth = 0.8.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                )
                drawLine(
                    color = if (isEInk) Color(0xFF111115).copy(alpha = 0.45f) else palette.border,
                    start = Offset(0f, baseY),
                    end = Offset(size.width, baseY),
                    strokeWidth = 1.dp.toPx()
                )
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val barShape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                val barCount = displayPoints.size
                val barSpan = 0.45f
                val staggerSpan = 1f - barSpan

                displayPoints.forEachIndexed { idx, pt ->
                    val ratio = pt.completions.toFloat() / maxCount.toFloat()
                    val isFilled = pt.completions > 0
                    val startT = if (barCount > 1) (idx.toFloat() / (barCount - 1)) * staggerSpan else 0f
                    val rawBarT = if (isEInk) 1f else ((masterProgress - startT) / barSpan).coerceIn(0f, 1f)
                    val barT = FastOutSlowInEasing.transform(rawBarT)
                    val animatedHeightFraction = (ratio.coerceAtLeast(0.05f) * barT).coerceIn(0f, 1f)
                    val labelAlpha = if (isEInk) 1f else ((barT - 0.50f) / 0.50f).coerceIn(0f, 1f)

                    val barBrush = when {
                        isFilled && isEInk -> SolidColor(habitColor)
                        isFilled -> Brush.verticalGradient(
                            colors = listOf(
                                lerp(habitColor, Color.White, 0.22f),
                                habitColor.copy(alpha = 0.88f)
                            )
                        )
                        isEInk -> SolidColor(palette.elevatedBg)
                        else -> SolidColor(palette.elevatedBg)
                    }
                    val barBorderColor = when {
                        isEInk && isFilled -> lerp(habitColor, Color.Black, 0.22f)
                        isEInk -> palette.border
                        isFilled -> lerp(habitColor, Color.White, 0.36f).copy(alpha = 0.48f)
                        else -> palette.borderSubtle
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        if (isFilled) {
                            Text(
                                text = "${pt.completions}",
                                fontFamily = FrequencyDisplayFontFamily,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.graphicsLayer { alpha = labelAlpha }
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.56f)
                                .fillMaxHeight(animatedHeightFraction)
                                .graphicsLayer { alpha = if (barT > 0.02f) 1f else 0f }
                                .clip(barShape)
                                .background(brush = barBrush, shape = barShape)
                                .border(
                                    width = if (isEInk) 1.dp else 0.8.dp,
                                    color = barBorderColor,
                                    shape = barShape
                                )
                        )
                    }
                }
            }

            if (!hasAnyActivity) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(FrequencyShapes.ChipShape)
                        .background(palette.elevatedBg.copy(alpha = 0.92f))
                        .border(1.dp, palette.borderSubtle, FrequencyShapes.ChipShape)
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = tr(
                            language,
                            "Noch keine Aktivität im Zeitraum",
                            "ამ პერიოდში აქტივობა არ არის",
                            "该时间段暂无活动",
                            "No activity in this period",
                            "Aucune activité sur cette période"
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 11.5.sp,
                        color = palette.mutedMeta
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            displayPoints.forEach { pt ->
                Text(
                    text = pt.label,
                    fontFamily = FrequencyBodyFontFamily,
                    color = palette.mutedMeta,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        }
        }
    }
}

@Composable
fun OverallVolumeProgressionCard(
    allHabits: List<Habit>,
    allLogs: List<HabitLog>,
    language: String,
    accentColor: Color = PrimaryViolet,
    onInfoClick: (String, String) -> Unit
) {
    var selectedTimeframeIndex by rememberSaveable { mutableIntStateOf(0) }

    val volumePoints = remember(allHabits, allLogs, selectedTimeframeIndex) {
        calculateOverallVolumePoints(allHabits, allLogs, selectedTimeframeIndex)
    }

    val palette = rememberFrequencyPalette(accentColor)
    val isEInkOverall = palette.isEInk
    val effectiveAccent = accentColor
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(
                            accentColor.copy(alpha = if (isEInkOverall) 0.12f else 0.16f),
                            CircleShape
                        )
                        .border(
                            1.dp,
                            accentColor.copy(alpha = if (isEInkOverall) 0.65f else 0.30f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_bar_chart),
                        contentDescription = "Volume",
                        tint = effectiveAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = tr(language, "GESAMT-VOLUMEN", "მთლიანი მოცულობის პროგრესი", "累计完成量走势", "TOTAL VOLUME PROGRESSION", "VOLUME TOTAL"),
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 0.85.sp,
                    color = palette.mutedMeta,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                InfoIconButton(
                    title = tr(language, "Gesamt-Volumen", "მთლიანი მოცულობის პროგრესი", "累计完成量走势", "Total Volume Progression", "Volume total"),
                    explanation = tr(
                        language,
                        "Zeigt die Anzahl aller tatsächlich erfolgreich abgeschlossenen Ziele im jeweiligen Zeitraum (bei Summen-Gewohnheiten pro erfülltem Ziel-Zeitraum). Leere Ruhetage (Mond) und pausierte Tage werden nicht mitgezählt.",
                        "აჩვენებს არჩეულ პერიოდში რეალურად შესრულებული მიზნების რაოდენობას (დასვენების და პაუზის დღეების გარეშე).",
                        "显示每个时间段内实际完成的习惯次数（累计目标按达标周期计）。达标后的休息日（月亮）和暂停日不会计入。",
                        "Shows the count of actual completed habit check-ins (or completed goal periods for aggregate habits) per period. Empty rest days (moon) and paused days are excluded.",
                        "Affiche le nombre réel de validations réussies (ou de périodes d'objectif atteintes) par période, sans compter les jours de repos (lune) ni de pause."
                    ),
                    onClick = onInfoClick
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            TimeframeSelectorPills(
                selectedTimeframeIndex = selectedTimeframeIndex,
                onTimeframeSelected = { selectedTimeframeIndex = it },
                language = language,
                customLabels = listOf(
                    tr(language, "Wöchentlich", "ყოველკვირეული", "每周", "Weekly", "Hebdo"),
                    tr(language, "Monatlich", "ყოველთვიური", "每月", "Monthly", "Mensuel"),
                    tr(language, "Jährlich", "ყოველწლიური", "每年", "Yearly", "Annuel")
                ),
                accentColor = accentColor
            )

            Spacer(modifier = Modifier.height(16.dp))

            CompletionsBarChart(
                points = volumePoints,
                habitColor = accentColor,
                language = language,
                animationKey = selectedTimeframeIndex
            )
        }
    }
}
