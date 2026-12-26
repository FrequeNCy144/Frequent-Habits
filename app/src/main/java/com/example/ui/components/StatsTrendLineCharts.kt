package com.example.ui.components
import com.frequent.habits.R

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.res.painterResource

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.tr
import com.example.ui.theme.*




@Composable
fun HabitScoreTrendCard(
    habit: Habit,
    logs: List<HabitLog>,
    language: String,
    accentColor: Color = PrimaryViolet,
    onInfoClick: (String, String) -> Unit
) {
    var selectedTimeframeIndex by rememberSaveable(habit.id) { mutableIntStateOf(0) }

    val trendPoints = remember(habit, logs, selectedTimeframeIndex) {
        calculateHabitTrendPoints(habit, logs, selectedTimeframeIndex)
    }

    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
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
                        .background(effectiveAccent.copy(alpha = if (isEInk) 0.12f else 0.16f), CircleShape)
                        .border(
                            1.dp,
                            effectiveAccent.copy(alpha = if (isEInk) 0.65f else 0.30f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_trending_up),
                        contentDescription = "Score Trend",
                        tint = effectiveAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = tr(language, "HABIT SCORE TREND", "ჩვევების ქულის ტენდენცია", "习惯得分趋势", "HABIT SCORE TREND", "TENDANCE DU SCORE"),
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 0.85.sp,
                    color = palette.mutedMeta,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                InfoIconButton(
                    title = tr(language, "Habit Score Trend", "ჩვევების ქულის ტენდენცია", "习惯得分趋势", "Habit Score Trend", "Tendance du score"),
                    explanation = tr(language, "Zeigt die historische Entwicklung deines Gewohnheits-Scores (0–100) im gewählten Zeitraum.", "აჩვენებს შენი ჩვევის ქულის (0–100) ისტორიულ განვითარებას არჩეულ პერიოდში.", "显示所选时间段内习惯得分（0–100）的历史演变。", "Shows the historical progression of your habit strength score (0–100) over time.", "Affiche l'évolution historique du score de force de votre habitude (0–100) sur la période."),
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

            ScoreTrendLineChart(
                points = trendPoints,
                accentColor = accentColor,
                animationKey = selectedTimeframeIndex
            )
        }
    }
}


@Composable
fun ScoreTrendLineChart(
    points: List<TrendPoint>,
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet,
    animationKey: Any = points
) {
    if (points.isEmpty()) return

    var selectedPointIndex by remember(points) { mutableStateOf<Int?>(null) }
    val context = LocalContext.current
    val plusJakartaTypeface = remember(context) {
        try {
            ResourcesCompat.getFont(context, R.font.plus_jakarta_sans)
        } catch (_: Throwable) {
            null
        }
    }
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val luminousCurveColor = if (isEInk) effectiveAccent else lerp(effectiveAccent, Color.White, 0.28f)
    val textSecArgb = palette.mutedMeta.toArgb()
    val borderColor = if (isEInk) Color(0xFF111115).copy(alpha = 0.22f) else palette.border.copy(alpha = 0.55f)
    val baselineColor = if (isEInk) Color(0xFF111115).copy(alpha = 0.45f) else palette.border
    val appBgColor = palette.cardBg
    val selectedCollarColor = if (isEInk) Color.White else palette.elevatedBg

    val (hasEnteredViewport, viewportModifier) = rememberChartViewportVisibility()
    val revealAnim = remember(points, animationKey) { Animatable(if (isEInk) 1f else 0f) }
    LaunchedEffect(points, animationKey, isEInk, hasEnteredViewport) {
        if (isEInk) {
            revealAnim.snapTo(1f)
        } else if (!hasEnteredViewport) {
            revealAnim.snapTo(0f)
        } else {
            revealAnim.snapTo(0f)
            revealAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
            )
        }
    }
    val animProgress = revealAnim.value.coerceIn(0f, 1f)

    val isScrollable = points.size > 6
    val scrollState = rememberScrollState()
    LaunchedEffect(points.size, animationKey, isScrollable, scrollState.maxValue > 0) {
        if (isScrollable && scrollState.maxValue > 0) {
            scrollState.scrollTo(scrollState.maxValue)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp)
            .then(viewportModifier)
    ) {
        val yAxisWidth = 32.dp
        val viewportForScroll = (maxWidth - yAxisWidth).coerceAtLeast(120.dp)
        val canvasWidth = if (isScrollable) {
            maxOf(viewportForScroll, 38.dp + 54.dp * (points.size - 1))
        } else {
            maxWidth
        }
        val chartPaddingLeftDp = if (isScrollable) 16.dp else 32.dp
        val chartPaddingRightDp = if (isScrollable) 22.dp else 14.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isScrollable) {
                Canvas(
                    modifier = Modifier
                        .width(yAxisWidth)
                        .fillMaxHeight()
                ) {
                    val paddingTop = 24.dp.toPx()
                    val paddingBottom = 26.dp.toPx()
                    val graphHeight = size.height - paddingTop - paddingBottom
                    val yAxisPaint = android.graphics.Paint().apply {
                        color = textSecArgb
                        textSize = 9.5.sp.toPx()
                        textAlign = android.graphics.Paint.Align.RIGHT
                        isAntiAlias = true
                        if (plusJakartaTypeface != null) typeface = plusJakartaTypeface
                    }
                    val yLabels = listOf("100", "75", "50", "25", "0")
                    for (i in 0..4) {
                        val y = paddingTop + ((i / 4f) * graphHeight)
                        val label = yLabels[i]
                        val textBounds = android.graphics.Rect()
                        yAxisPaint.getTextBounds(label, 0, label.length, textBounds)
                        drawContext.canvas.nativeCanvas.drawText(
                            label,
                            size.width - 7.dp.toPx(),
                            y + (textBounds.height() / 2f),
                            yAxisPaint
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(if (isScrollable) Modifier.horizontalScroll(scrollState) else Modifier)
            ) {
        Canvas(
            modifier = Modifier
                .width(canvasWidth)
                .fillMaxHeight()
                .pointerInput(points, isScrollable) {
                    detectTapGestures { offset ->
                        val paddingLeft = chartPaddingLeftDp.toPx()
                        val paddingRight = chartPaddingRightDp.toPx()
                        val paddingTop = 24.dp.toPx()
                        val paddingBottom = 26.dp.toPx()
                        val graphWidth = size.width - paddingLeft - paddingRight
                        val graphHeight = size.height - paddingTop - paddingBottom
                        val stepX = if (points.size > 1) graphWidth / (points.size - 1) else graphWidth

                        val clickedIndex = points.mapIndexed { idx, pt ->
                            val x = paddingLeft + (idx * stepX)
                            val y = paddingTop + (1f - (pt.score.coerceIn(0f, 100f) / 100f)) * graphHeight
                            val distance = Math.hypot((offset.x - x).toDouble(), (offset.y - y).toDouble())
                            idx to distance
                        }.minByOrNull { it.second }

                        if (clickedIndex != null && clickedIndex.second < 44.dp.toPx()) {
                            selectedPointIndex = if (selectedPointIndex == clickedIndex.first) null else clickedIndex.first
                        } else {
                            selectedPointIndex = null
                        }
                    }
                }
        ) {
            val width = size.width
            val height = size.height
            val paddingLeft = chartPaddingLeftDp.toPx()
            val paddingRight = chartPaddingRightDp.toPx()
            val paddingTop = 24.dp.toPx()
            val paddingBottom = 26.dp.toPx()
            val graphWidth = width - paddingLeft - paddingRight
            val graphHeight = height - paddingTop - paddingBottom
            val baselineY = paddingTop + graphHeight

            val yAxisPaint = android.graphics.Paint().apply {
                color = textSecArgb
                textSize = 9.5.sp.toPx()
                textAlign = android.graphics.Paint.Align.RIGHT
                isAntiAlias = true
                if (plusJakartaTypeface != null) typeface = plusJakartaTypeface
            }

            val xAxisPaint = android.graphics.Paint().apply {
                color = textSecArgb
                textSize = 10.sp.toPx()
                textAlign = android.graphics.Paint.Align.CENTER
                isAntiAlias = true
                isFakeBoldText = true
                if (plusJakartaTypeface != null) typeface = plusJakartaTypeface
            }

            // 1. Grid Lines & Y-Axis Labels (100, 75, 50, 25, 0)
            val yLabels = listOf("100", "75", "50", "25", "0")
            for (i in 0..4) {
                val ratio = i / 4f
                val y = paddingTop + (ratio * graphHeight)
                val isBottomLine = i == 4

                drawLine(
                    color = if (isBottomLine) baselineColor else borderColor,
                    start = Offset(paddingLeft, y),
                    end = Offset(width - paddingRight, y),
                    strokeWidth = if (isBottomLine) 1.1.dp.toPx() else 0.9.dp.toPx(),
                    pathEffect = if (isBottomLine) null else PathEffect.dashPathEffect(floatArrayOf(6f, 7f), 0f)
                )

                if (!isScrollable) {
                    val label = yLabels[i]
                    val textBounds = android.graphics.Rect()
                    yAxisPaint.getTextBounds(label, 0, label.length, textBounds)
                    val textY = y + (textBounds.height() / 2f)
                    drawContext.canvas.nativeCanvas.drawText(
                        label,
                        paddingLeft - 7.dp.toPx(),
                        textY,
                        yAxisPaint
                    )
                }
            }

            // 2. Data Points Coordinates
            val stepX = if (points.size > 1) graphWidth / (points.size - 1) else graphWidth
            val pathPoints = points.mapIndexed { idx, pt ->
                val x = paddingLeft + (idx * stepX)
                val y = paddingTop + (1f - (pt.score.coerceIn(0f, 100f) / 100f)) * graphHeight
                Offset(x, y)
            }

            // 3. Smooth Frequency Wave Curve & Multi-Stop Radiant Fill (left-to-right animated clip)
            val clipRight = if (isEInk) width else (paddingLeft + animProgress * graphWidth + 4.dp.toPx()).coerceAtLeast(paddingLeft)
            clipRect(
                left = paddingLeft - 4.dp.toPx(),
                top = 0f,
                right = clipRight,
                bottom = baselineY + 6.dp.toPx()
            ) {
                if (pathPoints.size > 1) {
                    val linePath = Path().apply {
                        moveTo(pathPoints[0].x, pathPoints[0].y)
                        for (i in 1 until pathPoints.size) {
                            val prev = pathPoints[i - 1]
                            val curr = pathPoints[i]
                            val controlX1 = prev.x + (curr.x - prev.x) / 2f
                            val controlY1 = prev.y
                            val controlX2 = prev.x + (curr.x - prev.x) / 2f
                            val controlY2 = curr.y
                            cubicTo(controlX1, controlY1, controlX2, controlY2, curr.x, curr.y)
                        }
                    }

                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(pathPoints.last().x, baselineY)
                        lineTo(pathPoints.first().x, baselineY)
                        close()
                    }

                    if (!isEInk) {
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to effectiveAccent.copy(alpha = 0.34f),
                                    0.55f to effectiveAccent.copy(alpha = 0.12f),
                                    1.0f to Color.Transparent
                                ),
                                startY = paddingTop,
                                endY = baselineY
                            )
                        )
                        // Luminous outer harmonic glow pass
                        drawPath(
                            path = linePath,
                            color = effectiveAccent.copy(alpha = 0.24f),
                            style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                        )
                    } else {
                        drawPath(
                            path = fillPath,
                            color = effectiveAccent.copy(alpha = 0.10f)
                        )
                    }

                    drawPath(
                        path = linePath,
                        brush = if (isEInk) {
                            Brush.horizontalGradient(listOf(effectiveAccent, effectiveAccent))
                        } else {
                            Brush.horizontalGradient(
                                colors = listOf(effectiveAccent, luminousCurveColor, effectiveAccent)
                            )
                        },
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Selected vertical focus guide line
                selectedPointIndex?.let { selIdx ->
                    if (selIdx in pathPoints.indices) {
                        val selPt = pathPoints[selIdx]
                        drawLine(
                            color = luminousCurveColor.copy(alpha = if (isEInk) 0.65f else 0.45f),
                            start = Offset(selPt.x, selPt.y),
                            end = Offset(selPt.x, baselineY),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
                        )
                    }
                }
            }

            // 4. Luminous Point Nodes & X-Axis Labels
            pathPoints.forEachIndexed { idx, pt ->
                val isSelected = selectedPointIndex == idx
                val nodeThreshold = if (pathPoints.size > 1) idx.toFloat() / (pathPoints.size - 1) else 0f
                val nodeScale = if (isEInk) 1f else ((animProgress - nodeThreshold * 0.90f) / 0.14f).coerceIn(0f, 1f)
                if (nodeScale > 0.01f) {
                    if (!isEInk) {
                        drawCircle(
                            color = effectiveAccent.copy(alpha = if (isSelected) 0.35f else 0.18f),
                            radius = (if (isSelected) 9.5.dp.toPx() else 6.5.dp.toPx()) * nodeScale,
                            center = pt
                        )
                    }
                    drawCircle(
                        color = if (isSelected) selectedCollarColor else appBgColor,
                        radius = (if (isSelected) 6.dp.toPx() else 4.8.dp.toPx()) * nodeScale,
                        center = pt
                    )
                    drawCircle(
                        color = if (isSelected && !isEInk) luminousCurveColor else effectiveAccent,
                        radius = (if (isSelected) 3.8.dp.toPx() else 3.dp.toPx()) * nodeScale,
                        center = pt
                    )
                }

                if (idx in points.indices) {
                    val label = points[idx].label
                    val labelY = height - 4.dp.toPx()
                    drawContext.canvas.nativeCanvas.drawText(
                        label,
                        pt.x,
                        labelY,
                        xAxisPaint
                    )
                }
            }

            // 5. Interactive Frequency Tooltip on Tap
            selectedPointIndex?.let { idx ->
                if (idx in pathPoints.indices && idx in points.indices) {
                    val pt = pathPoints[idx]
                    val trendPoint = points[idx]
                    val text = "${trendPoint.score.toInt()}"

                    val tooltipTextPaint = android.graphics.Paint().apply {
                        color = if (effectiveAccent.luminance() > 0.58f) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                        textSize = 11.5.sp.toPx()
                        textAlign = android.graphics.Paint.Align.CENTER
                        isAntiAlias = true
                        isFakeBoldText = true
                        if (plusJakartaTypeface != null) typeface = plusJakartaTypeface
                    }
                    val tooltipBgPaint = android.graphics.Paint().apply {
                        color = effectiveAccent.toArgb()
                        isAntiAlias = true
                    }

                    val textBounds = android.graphics.Rect()
                    tooltipTextPaint.getTextBounds(text, 0, text.length, textBounds)

                    val tooltipWidth = textBounds.width() + 28f
                    val tooltipHeight = textBounds.height() + 18f
                    val clampedCenterX = pt.x.coerceIn(paddingLeft + tooltipWidth / 2f, width - paddingRight - tooltipWidth / 2f)

                    val rect = android.graphics.RectF(
                        clampedCenterX - tooltipWidth / 2f,
                        pt.y - tooltipHeight - 22f,
                        clampedCenterX + tooltipWidth / 2f,
                        pt.y - 8f
                    )

                    drawContext.canvas.nativeCanvas.drawRoundRect(
                        rect, 12f, 12f, tooltipBgPaint
                    )

                    val arrowPath = android.graphics.Path().apply {
                        moveTo(pt.x - 6f, pt.y - 9f)
                        lineTo(pt.x + 6f, pt.y - 9f)
                        lineTo(pt.x, pt.y - 3f)
                        close()
                    }
                    drawContext.canvas.nativeCanvas.drawPath(arrowPath, tooltipBgPaint)

                    drawContext.canvas.nativeCanvas.drawText(
                        text,
                        clampedCenterX,
                        rect.centerY() + (textBounds.height() / 2f) - 1f,
                        tooltipTextPaint
                    )
                }
            }
        }
            }
        }
    }
}


@Composable
fun OverallScoreTrendCard(
    allHabits: List<Habit>,
    allLogs: List<HabitLog>,
    language: String,
    accentColor: Color = PrimaryViolet,
    onInfoClick: (String, String) -> Unit
) {
    var selectedTimeframeIndex by rememberSaveable { mutableIntStateOf(0) }

    val trendPoints = remember(allHabits, allLogs, selectedTimeframeIndex) {
        calculateOverallTrendPoints(allHabits, allLogs, selectedTimeframeIndex)
    }

    val palette = rememberFrequencyPalette(accentColor)
    val isEInkOverall = palette.isEInk
    val effectiveOverallAccent = accentColor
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
                        .background(effectiveOverallAccent.copy(alpha = if (isEInkOverall) 0.12f else 0.16f), CircleShape)
                        .border(
                            1.dp,
                            effectiveOverallAccent.copy(alpha = if (isEInkOverall) 0.65f else 0.30f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_trending_up),
                        contentDescription = "Score Trend",
                        tint = effectiveOverallAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = tr(language, "GESAMT SCORE TREND", "საერთო ქულის ტენდენცია", "综合得分趋势", "OVERALL SCORE TREND", "TENDANCE GLOBALE"),
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 0.85.sp,
                    color = palette.mutedMeta,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                InfoIconButton(
                    title = tr(language, "Gesamt Score Trend", "საერთო ქულის ტენდენცია", "综合得分趋势", "Overall Score Trend", "Tendance globale du score"),
                    explanation = tr(language, "Zeigt die historische Entwicklung deines Gesamt-Konto-Scores (0–100) über alle Gewohnheiten.", "აჩვენებს შენი საერთო ანგარიშის ქულის (0–100) ისტორიულ განვითარებას ყველა ჩვევაში.", "显示所有习惯的综合得分（0–100）的历史演变。", "Shows the historical progression of your overall account strength score (0–100) across all habits.", "Affiche l'évolution historique du score global de force sur toutes vos habitudes (0–100)."),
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

            ScoreTrendLineChart(
                points = trendPoints,
                accentColor = accentColor,
                animationKey = selectedTimeframeIndex
            )
        }
    }
}
