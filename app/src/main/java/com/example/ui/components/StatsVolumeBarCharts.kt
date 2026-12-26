package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.data.PeriodicStreakCalculator
import com.example.tr
import com.example.ui.theme.*
import com.frequent.habits.R
import java.util.Locale

private fun formatChartNumber(value: Float): String {
    val roundedInt = kotlin.math.round(value)
    return if (kotlin.math.abs(value - roundedInt) < 0.05f) {
        roundedInt.toInt().toString()
    } else {
        String.format(Locale.getDefault(), "%.1f", value)
    }
}

@Composable
fun HabitVolumeProgressionCard(
    habit: Habit,
    logs: List<HabitLog>,
    language: String,
    accentColor: Color = PrimaryViolet,
    onInfoClick: (String, String) -> Unit
) {
    val initialTab = remember(habit.id, habit.frequency, habit.specificDays) {
        when (habit.frequency) {
            "TIMES_MONTHLY" -> 1
            "TIMES_YEARLY" -> 2
            com.example.data.HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> {
                when (com.example.data.HabitSchedulePackageCHelper.parseCustomPeriodicSpec(habit.specificDays).periodUnit) {
                    com.example.data.IntervalUnit.MONTH -> 1
                    com.example.data.IntervalUnit.YEAR -> 2
                    else -> 0
                }
            }
            else -> 0
        }
    }
    var selectedTimeframeIndex by rememberSaveable(habit.id, habit.frequency) { mutableIntStateOf(initialTab) }

    val volumeStats = remember(habit, logs, selectedTimeframeIndex) {
        calculateHabitVolumeStats(habit, logs, selectedTimeframeIndex)
    }

    val isPeriodic = PeriodicStreakCalculator.isPeriodicHabit(habit)
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val periodUnitWord = when (selectedTimeframeIndex) {
        0 -> tr(language, "Woche", "კვირა", "周", "week", "semaine")
        1 -> tr(language, "Monat", "თვე", "月", "month", "mois")
        else -> tr(language, "Jahr", "წელი", "年", "year", "an")
    }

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
                            accentColor.copy(alpha = if (isEInk) 0.12f else 0.16f),
                            CircleShape
                        )
                        .border(
                            1.dp,
                            accentColor.copy(alpha = if (isEInk) 0.65f else 0.30f),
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
                    text = if (isPeriodic) {
                        tr(language, "DURCHSCHNITT & ZIEL", "საშუალო და მიზანი", "均值与目标", "AVERAGE & GOAL", "MOYENNE & OBJECTIF")
                    } else {
                        tr(language, "ABSCHLUSS-VOLUMEN", "დასრულების მოცულობა", "完成量统计", "COMPLETION VOLUME", "VOLUME D'EXÉCUTION")
                    },
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 0.85.sp,
                    color = palette.mutedMeta,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                InfoIconButton(
                    title = if (isPeriodic) {
                        tr(language, "Durchschnitt & Periodenziel", "საშუალო და მიზანი", "均值与周期目标", "Average & Period Goal", "Moyenne et objectif")
                    } else {
                        tr(language, "Abschluss-Volumen", "დასრულების მოცულობა", "完成量统计", "Completion Volume", "Volume d'exécution")
                    },
                    explanation = tr(
                        language,
                        "Zeigt deinen Durchschnitt pro Zeitraum (nur aktive Zeiträume seit Startdatum) sowie die gestrichelte Ziel-Linie und erreichte Perioden.\n\nGezählt werden nur tatsächlich abgeschlossene Tage (bzw. aufsummierte Einheiten bei Summen-Gewohnheiten). Leere Ruhetage (Mond) und pausierte Tage werden nicht als Abschluss mitgezählt.",
                        "აჩვენებს საშუალო მაჩვენებელს პერიოდში (მხოლოდ აქტიური პერიოდები დაწყებიდან) და მიზნის ხაზს.\n\nითვლება მხოლოდ რეალურად შესრულებული დღეები (ან ჯამური ერთეულები). დასვენების (მთვარე) და პაუზის დღეები არ ემატება.",
                        "显示每个活跃周期的平均值、目标虚线和达标周期数。\n\n柱状图仅统计实际完成的天数（或累计数值习惯的总量），达标后的休息日（月亮）和暂停日不会计入。",
                        "Shows your average per active period since start date alongside the dashed target line and periods on target.\n\nOnly actual completed check-ins (or summed units for aggregate habits) are counted — empty rest days (moon) and paused days are excluded.",
                        "Affiche votre moyenne par période active depuis le début, la ligne d'objectif et les périodes réussies.\n\nSeules les validations réelles (ou unités cumulées) comptent : les jours de repos (lune) et de pause sont exclus."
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

            Spacer(modifier = Modifier.height(12.dp))

            // Summary Metrics: Average + Target/Hit Rate
            val avgStr = formatChartNumber(volumeStats.averagePerPeriod)
            val avgText = when {
                volumeStats.isAggregateSum && volumeStats.unitLabel.isNotBlank() ->
                    "Ø $avgStr ${volumeStats.unitLabel} / $periodUnitWord"
                volumeStats.isAggregateSum ->
                    "Ø $avgStr / $periodUnitWord"
                volumeStats.periodDenominator != null && selectedTimeframeIndex != 2 ->
                    "Ø $avgStr/${volumeStats.periodDenominator} ${tr(language, "pro", "/", "/", "per", "par")} $periodUnitWord"
                else ->
                    "Ø $avgStr / $periodUnitWord"
            }

            val isNegLimitMode = habit.isNegative && volumeStats.isAggregateSum
            val refTarget = volumeStats.referenceTarget
            val avgMeetsTarget = refTarget != null && volumeStats.totalActivePeriods > 0 && if (isNegLimitMode) {
                volumeStats.hitTargetPeriods == volumeStats.totalActivePeriods || volumeStats.averagePerPeriod <= refTarget
            } else {
                volumeStats.averagePerPeriod >= refTarget
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = accentColor.copy(alpha = if (isEInk) 0.10f else 0.12f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = if (isEInk) 0.60f else 0.28f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = avgText,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }

                if (refTarget != null) {
                    val targetStr = formatChartNumber(refTarget)
                    val goalWord = if (isNegLimitMode) {
                        tr(language, "Max", "მაქს.", "上限", "Max", "Max")
                    } else {
                        tr(language, "Ziel", "მიზანი", "目标", "Goal", "Obj.")
                    }
                    val targetLabel = if (volumeStats.isAggregateSum && volumeStats.unitLabel.isNotBlank()) {
                        "$goalWord: $targetStr ${volumeStats.unitLabel}"
                    } else if (!volumeStats.isAggregateSum && volumeStats.periodDenominator != null && selectedTimeframeIndex != 2) {
                        "$goalWord: $targetStr/${volumeStats.periodDenominator}"
                    } else {
                        "$goalWord: $targetStr"
                    }
                    val hitText = if (volumeStats.totalActivePeriods > 0) {
                        " · ${volumeStats.hitTargetPeriods}/${volumeStats.totalActivePeriods} ✓"
                    } else ""
                    val pillColor = when {
                        avgMeetsTarget -> SuccessGreen.copy(alpha = if (isEInk) 0.12f else 0.14f)
                        isEInk -> palette.cardBg
                        else -> palette.elevatedBg
                    }
                    val pillBorder = when {
                        avgMeetsTarget -> SuccessGreen.copy(alpha = if (isEInk) 0.72f else 0.4f)
                        else -> palette.border
                    }

                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = pillColor,
                        border = BorderStroke(1.dp, pillBorder)
                    ) {
                        Text(
                            text = targetLabel + hitText,
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (avgMeetsTarget) {
                                if (isEInk) Color(0xFF047857) else SuccessGreen
                            } else {
                                TextPrimary
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HabitAverageBarChart(
                stats = volumeStats,
                habit = habit,
                habitColor = accentColor,
                language = language,
                palette = palette,
                animationKey = selectedTimeframeIndex
            )
        }
    }
}

@Composable
private fun HabitAverageBarChart(
    stats: HabitVolumeStats,
    habit: Habit,
    habitColor: Color,
    language: String,
    palette: FrequencyPalette,
    modifier: Modifier = Modifier,
    animationKey: Any = stats
) {
    val isEInk = palette.isEInk
    val bars = stats.bars
    if (bars.isEmpty()) return

    val maxDataVal = bars.maxOfOrNull { it.value } ?: 1f
    val maxTargetVal = bars.mapNotNull { it.targetValue }.maxOrNull() ?: 0f
    val maxScale = maxOf(maxDataVal, maxTargetVal, 1f)
    val refTarget = stats.referenceTarget
    val isNegLimitMode = habit.isNegative && stats.isAggregateSum

    val (hasEnteredViewport, viewportModifier) = rememberChartViewportVisibility()
    val masterAnim = remember(bars, animationKey) { Animatable(if (isEInk) 1f else 0f) }
    LaunchedEffect(bars, animationKey, isEInk, hasEnteredViewport) {
        if (isEInk) {
            masterAnim.snapTo(1f)
        } else if (!hasEnteredViewport) {
            masterAnim.snapTo(0f)
        } else {
            masterAnim.snapTo(0f)
            val duration = (640 + bars.size * 48).coerceIn(820, 1150)
            masterAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = duration, easing = FastOutSlowInEasing)
            )
        }
    }
    val masterProgress = masterAnim.value

    val isScrollable = bars.size > 6
    val scrollState = rememberScrollState()
    LaunchedEffect(bars.size, animationKey, isScrollable, scrollState.maxValue > 0) {
        if (isScrollable && scrollState.maxValue > 0) {
            scrollState.scrollTo(scrollState.maxValue)
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        val plotHeight = 124.dp
        val containerHeight = 160.dp

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val contentWidth = if (isScrollable) {
                maxOf(maxWidth, 52.dp * bars.size)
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
                .height(containerHeight)
                .then(viewportModifier)
        ) {
            // Subtle Frequency grid baseline & mid-line behind bars
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(plotHeight)
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp)
            ) {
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

                if (refTarget != null && refTarget > 0f) {
                    val targetRatio = (refTarget / maxScale).coerceIn(0f, 1f)
                    val lineY = size.height * (1f - targetRatio)
                    drawLine(
                        color = when {
                            isNegLimitMode -> if (isEInk) ErrorRed else ErrorRed.copy(alpha = 0.78f)
                            isEInk -> Color(0xFF047857)
                            else -> SuccessGreen.copy(alpha = 0.78f)
                        },
                        start = Offset(0f, lineY),
                        end = Offset(size.width, lineY),
                        strokeWidth = 1.6.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val barShape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                val barCount = bars.size
                val barSpan = 0.45f
                val staggerSpan = 1f - barSpan

                bars.forEachIndexed { idx, bar ->
                    val startT = if (barCount > 1) (idx.toFloat() / (barCount - 1)) * staggerSpan else 0f
                    val rawBarT = if (isEInk) 1f else ((masterProgress - startT) / barSpan).coerceIn(0f, 1f)
                    val barT = FastOutSlowInEasing.transform(rawBarT)
                    val labelAlpha = if (isEInk) 1f else ((barT - 0.50f) / 0.50f).coerceIn(0f, 1f)

                    val ratio = if (bar.isActivePeriod) (bar.value / maxScale).coerceIn(0f, 1f) else 0f
                    val barHeight = (plotHeight - 4.dp) * ratio
                    val renderedBarHeight = (if (barHeight < 5.dp) 5.dp else barHeight) * barT
                    val hitsTarget = bar.targetValue != null && if (isNegLimitMode) {
                        bar.hasExplicitCheckIn && !bar.hasExplicitFail && bar.value <= bar.targetValue
                    } else {
                        bar.value >= bar.targetValue
                    }
                    val overLimit = bar.targetValue != null && isNegLimitMode && (bar.value > bar.targetValue || bar.hasExplicitFail)
                    val hasFillValue = bar.isActivePeriod && (bar.value > 0f || (isNegLimitMode && hitsTarget))
                    val barColor = when {
                        !bar.isActivePeriod -> if (isEInk) palette.elevatedBg else palette.elevatedBg.copy(alpha = 0.45f)
                        bar.value <= 0f && !(isNegLimitMode && hitsTarget) -> palette.elevatedBg
                        overLimit -> ErrorRed
                        hitsTarget -> habitColor
                        bar.targetValue != null -> if (isEInk) habitColor.copy(alpha = 0.62f) else habitColor.copy(alpha = 0.58f)
                        else -> habitColor
                    }
                    val barBrush = if (!isEInk && hasFillValue) {
                        Brush.verticalGradient(
                            colors = listOf(
                                lerp(barColor, Color.White, 0.22f),
                                barColor.copy(alpha = 0.88f)
                            )
                        )
                    } else {
                        SolidColor(barColor)
                    }
                    val barBorderColor = when {
                        isEInk && hasFillValue -> lerp(barColor, Color.Black, 0.25f)
                        isEInk -> palette.border
                        hasFillValue -> lerp(barColor, Color.White, 0.36f).copy(alpha = 0.45f)
                        else -> palette.borderSubtle
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        if (bar.isActivePeriod && (bar.value > 0f || (isNegLimitMode && bar.hasExplicitCheckIn))) {
                            Text(
                                text = formatChartNumber(bar.value),
                                fontFamily = FrequencyDisplayFontFamily,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                maxLines = 1,
                                modifier = Modifier.graphicsLayer { alpha = labelAlpha }
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.58f)
                                .height(renderedBarHeight)
                                .graphicsLayer { alpha = if (barT > 0.02f) 1f else 0f }
                                .clip(barShape)
                                .background(brush = barBrush, shape = barShape)
                                .border(
                                    width = if (isEInk) 0.8.dp else 0.75.dp,
                                    color = barBorderColor,
                                    shape = barShape
                                )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            bars.forEach { bar ->
                Text(
                    text = bar.label,
                    fontFamily = if (bar.isCurrentPeriod) FrequencyDisplayFontFamily else FrequencyBodyFontFamily,
                    color = when {
                        !bar.isActivePeriod -> palette.mutedMeta.copy(alpha = 0.45f)
                        bar.isCurrentPeriod -> palette.accentLuminous
                        else -> palette.mutedMeta
                    },
                    fontSize = 10.sp,
                    fontWeight = if (bar.isCurrentPeriod) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
            }
        }
            }
            }
        }

        if (refTarget != null && refTarget > 0f) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Canvas(modifier = Modifier.width(18.dp).height(4.dp)) {
                    drawLine(
                        color = when {
                            isNegLimitMode -> if (isEInk) ErrorRed else ErrorRed.copy(alpha = 0.8f)
                            isEInk -> Color(0xFF047857)
                            else -> SuccessGreen.copy(alpha = 0.8f)
                        },
                        start = Offset(0f, size.height / 2f),
                        end = Offset(size.width, size.height / 2f),
                        strokeWidth = 1.6.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()), 0f)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isNegLimitMode) {
                        tr(language, "Max. Limit", "მაქს. ლიმიტი", "上限线", "Max limit", "Limite max")
                    } else {
                        tr(language, "Ziel-Linie", "მიზნის ხაზი", "目标线", "Target line", "Ligne d'objectif")
                    },
                    fontFamily = FrequencyBodyFontFamily,
                    color = palette.mutedMeta,
                    fontSize = 10.sp
                )
            }
        }
    }
}