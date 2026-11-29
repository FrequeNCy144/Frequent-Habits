package com.example.ui.screens.habitdetail
import com.frequent.habits.R

import androidx.compose.ui.res.painterResource

import androidx.compose.animation.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.tr
import com.example.ui.components.InfoIconButton
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun WeekdayFrequencySection(
    weekdayStats: List<Triple<Int, Int, Int>>,
    gridData: List<List<Pair<java.time.LocalDate, String>>>,
    weeksWithMonthLabels: List<String>,
    language: String,
    isPeriodicHabit: Boolean = false,
    onInfoClick: (String, String) -> Unit
) {
    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else PrimaryViolet
    val daysAbbr = when (language) {
        "de" -> listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So")
        "fr" -> listOf("Lu", "Ma", "Me", "Je", "Ve", "Sa", "Di")
        "ka" -> listOf("ორ", "სა", "ოთ", "ხუ", "პა", "შა", "კვ")
        "zh" -> listOf("一", "二", "三", "四", "五", "六", "日")
        else -> listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                if (isEInk) 1.5.dp else 1.dp,
                if (isEInk) Color(0xFF111115) else AppBorder,
                RoundedCornerShape(20.dp)
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(effectiveAccent.copy(alpha = if (isEInk) 0.12f else 0.18f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_bar_chart),
                        contentDescription = "Frequency",
                        tint = effectiveAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr(language, "WOCHENTAGS-FREQUENZ", "კვირის სიხშირე", "星期频率统计", "WEEKDAY FREQUENCY", "FRÉQUENCE PAR JOUR"),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                InfoIconButton(
                    title = tr(language, "Wochentags-Frequenz", "სამუშაო დღეების სიხშირე", "星期频率统计", "Weekday Frequency", "Fréquence par jour"),
                    explanation = tr(
                        language,
                        "Zeigt, an welchen Wochentagen du diese Gewohnheit historisch am häufigsten abgeschlossen hast. Je heller der Kreis, desto höher die Erfolgsquote.",
                        "აჩვენებს, კვირის რომელ დღეებში ასრულებდით ამ ჩვევას ყველაზე ხშირად. რაც უფრო მკვეთრია წრე, მით მაღალია წარმატების მაჩვენებელი.",
                        "显示您在历史上最常完成此习惯的星期几。圆圈越亮，完成率越高。",
                        "Shows on which weekdays you have historically completed this habit most often. The brighter the circle, the higher your completion rate.",
                        "Indique les jours de la semaine où vous avez le plus souvent accompli cette habitude. Plus le cercle est lumineux, plus le taux de réussite est élevé."
                    ),
                    onClick = onInfoClick
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Horizontal circles for each of the 7 weekdays
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                weekdayStats.forEach { (index, _, pct) ->
                    val dayName = daysAbbr[index]
                    val circleBgColor = if (isEInk) {
                        when {
                            pct == 0 -> AppCard
                            pct <= 25 -> Color(0xFFE4E4E7)
                            pct <= 50 -> Color(0xFFA1A1AA)
                            pct <= 75 -> Color(0xFF52525B)
                            else -> Color(0xFF111115)
                        }
                    } else {
                        when {
                            pct == 0 -> ProgressTrack
                            pct <= 25 -> PrimaryViolet.copy(alpha = 0.15f)
                            pct <= 50 -> PrimaryViolet.copy(alpha = 0.40f)
                            pct <= 75 -> PrimaryViolet.copy(alpha = 0.70f)
                            else -> PrimaryViolet
                        }
                    }
                    val textColor = if (isEInk) {
                        if (pct > 50) Color.White else Color(0xFF111115)
                    } else {
                        if (pct > 50) Color.White else TextPrimary
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(circleBgColor)
                                .border(
                                    if (isEInk) 1.2.dp else 1.dp,
                                    if (isEInk) Color(0xFF111115) else if (pct == 0) AppBorder else PrimaryViolet.copy(alpha = 0.5f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayName.take(2),
                                style = MaterialTheme.typography.labelSmall,
                                color = textColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. Git-style Weekly Heatmap (Last 15 Weeks)
            Text(
                text = tr(language, "AKTIVITÄT (LETZTE 15 WOCHEN)", "აქტივობა (ბოლო 15 კვირა)", "近期活动（最近 15 周）", "ACTIVITY (LAST 15 WEEKS)", "ACTIVITÉ (15 DERNIÈRES SEMAINES)"),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                // 7 weekday rows with background line and evenly spaced circles
                for (dayIndex in 0 until 7) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            // Subtle background line for track
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(AppBorder.copy(alpha = 0.4f))
                            )

                            // Row of circles for each week
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                gridData.forEach { weekDays ->
                                    val cell = weekDays[dayIndex]
                                    val status = cell.second

                                    val isSuccess = status == "SUCCESS"
                                    val isRest = status == "REST"
                                    val size = when {
                                        isSuccess -> 14.dp
                                        isRest -> 11.dp
                                        else -> 4.dp
                                    }
                                    val color = when {
                                        isSuccess -> if (isEInk) Color(0xFF111115) else PrimaryViolet
                                        isRest -> if (isEInk) AppCard else SuccessGreen.copy(alpha = 0.15f)
                                        status == "FAILED" -> if (isEInk) Color(0xFF71717A) else ProgressTrack
                                        else -> ProgressTrack.copy(alpha = if (isEInk) 0.55f else 0.3f)
                                    }
                                    val restBorderColor = if (isEInk) Color(0xFF111115) else SuccessGreen

                                    Box(
                                        modifier = Modifier.size(14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(size)
                                                .background(color, CircleShape)
                                                .then(
                                                    if (isRest) Modifier.border(1.5.dp, restBorderColor, CircleShape)
                                                    else Modifier
                                                )
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Weekday label on the right side
                        Box(
                            modifier = Modifier.width(28.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Text(
                                text = daysAbbr[dayIndex].take(2),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3. Month labels row aligned beautifully with the week columns above
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        gridData.forEachIndexed { index, _ ->
                            val label = weeksWithMonthLabels[index]
                            Box(
                                modifier = Modifier.width(14.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (label.isNotEmpty()) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.wrapContentWidth(unbounded = true, align = Alignment.Start)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(40.dp)) // Matches 12.dp spacer + 28.dp label
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 4. Compact activity dot legend (Ruhetag only shown for periodic habits)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(if (isEInk) Color(0xFF111115) else PrimaryViolet, CircleShape)
                        )
                        Text(
                            text = tr(language, "Erreicht", "შესრულებული", "已完成", "Completed", "Terminé"),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                    }
                    if (isPeriodicHabit) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(if (isEInk) AppCard else SuccessGreen.copy(alpha = 0.15f), CircleShape)
                                    .border(1.5.dp, if (isEInk) Color(0xFF111115) else SuccessGreen, CircleShape)
                            )
                            Text(
                                text = tr(language, "Ruhetag", "დასვენება", "休息日", "Rest day", "Repos"),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(if (isEInk) Color(0xFF71717A) else ProgressTrack, CircleShape)
                        )
                        Text(
                            text = tr(language, "Verpasst / Offen", "გამოტოვებული / ღია", "未达成 / 待办", "Missed / Open", "Manqué / Ouvert"),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HabitTargetSection(
    state: HabitDetailUiState?,
    language: String,
    onInfoClick: (String, String) -> Unit = { _, _ -> }
) {
    val stats = state?.targetStats ?: return
    val habit = state.habit

    val isEInk = LocalEInkMode.current
    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                if (isEInk) 1.5.dp else 1.dp,
                if (isEInk) Color(0xFF111115) else AppBorder,
                RoundedCornerShape(20.dp)
            )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            val effectiveAccent = if (isEInk) Color(0xFF111115) else PrimaryViolet
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(effectiveAccent.copy(alpha = if (isEInk) 0.12f else 0.18f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_target),
                        contentDescription = "Target",
                        tint = effectiveAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr(language, "ZIELERFÜLLUNG (ZIEL)", "მიზნობრივი შესრულება", "目标达成表现", "TARGET PERFORMANCE", "OBJECTIF ATTEINT"),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                InfoIconButton(
                    title = tr(language, "Zielerfüllung", "მიზნობრივი შესრულება", "目标达成表现", "Target Performance", "Objectif atteint"),
                    explanation = tr(language, "Zeigt deinen Fortschritt im Verhältnis zum festgelegten Zielwert für heute, diese Woche, diesen Monat und dieses Jahr.", "აჩვენებს შენს პროგრესს დასახულ მიზანთან შედარებით დღეს, ამ კვირაში, ამ თვესა და ამ წელს.", "显示今天、本周、本月和本年相对于设置目标值的进度。", "Shows your progress relative to your set target value for today, this week, this month, and this year.", "Affiche votre progression par rapport à l'objectif fixé pour aujourd'hui, cette semaine, ce mois-ci et cette année."),
                    onClick = { t, e -> onInfoClick(t, e) }
                )
            }

            // Today, Week, Month, Year rows (omit Quarter)
            val periodLabels = listOf(
                tr(language, "Heute", "დღეს", "今天", "Today", "Aujourd'hui"),
                tr(language, "Woche", "კვირა", "本周", "Week", "Semaine"),
                tr(language, "Monat", "თვე", "本月", "Month", "Mois"),
                tr(language, "Jahr", "წელი", "本年", "Year", "Année")
            )

            val periodStatsList = listOf(
                stats.today,
                stats.week,
                stats.month,
                stats.year
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                periodLabels.zip(periodStatsList).forEach { (label, periodStat) ->
                    TargetProgressRow(
                        label = label,
                        actual = periodStat.actualValue,
                        target = periodStat.targetValue,
                        isNumerical = periodStat.isNumerical,
                        isNegative = habit.isNegative,
                        unit = habit.unit,
                        language = language
                    )
                }
            }
        }
    }
}

@Composable
fun TargetProgressRow(
    label: String,
    actual: Float,
    target: Float,
    isNumerical: Boolean,
    isNegative: Boolean = false,
    unit: String,
    language: String
) {
    val isEInk = LocalEInkMode.current
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        val progressFraction = remember(actual, target) {
            if (target > 0f) (actual / target).coerceIn(0f, 1f) else 0f
        }
        var hasAnimatedTargetRow by rememberSaveable(actual, target) { mutableStateOf(false) }
        val animFraction = remember { androidx.compose.animation.core.Animatable(if (hasAnimatedTargetRow) progressFraction else 0f) }

        LaunchedEffect(progressFraction, isEInk) {
            if (isEInk) {
                animFraction.snapTo(progressFraction)
                hasAnimatedTargetRow = true
            } else if (!hasAnimatedTargetRow) {
                animFraction.snapTo(0f)
                animFraction.animateTo(
                    targetValue = progressFraction,
                    animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
                )
                hasAnimatedTargetRow = true
            } else {
                animFraction.animateTo(
                    targetValue = progressFraction,
                    animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                )
            }
        }
        val animatedProgressFraction = animFraction.value
        val hasExceeded = remember(actual, target) {
            target > 0f && actual > target
        }

        val formattedActual = remember(actual) {
            if (actual % 1f == 0f) actual.toInt().toString() else String.format(Locale.US, "%.1f", actual)
        }
        val formattedTarget = remember(target) {
            if (target % 1f == 0f) target.toInt().toString() else String.format(Locale.US, "%.1f", target)
        }
        val unitSuffix = remember(isNumerical, unit) {
            if (isNumerical && unit.isNotEmpty()) " $unit" else ""
        }

        // Row 1: Period label and Value text
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Period label (e.g. Heute, Woche, etc.)
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                fontWeight = FontWeight.Bold
            )

            // Value text
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$formattedActual$unitSuffix",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                if (target > 0f) {
                    val formattedDiff = remember(actual, target) {
                        val diff = actual - target
                        if (diff % 1f == 0f) diff.toInt().toString() else String.format(Locale.US, "%.1f", diff)
                    }
                    val targetLabel = remember(language, formattedTarget, unitSuffix, isNegative) {
                        if (isNegative) {
                            tr(language, " / Max: $formattedTarget$unitSuffix", " / მაქს: $formattedTarget $unitSuffix", " / 上限：$formattedTarget$unitSuffix", " / Max: $formattedTarget$unitSuffix", " / Max : $formattedTarget$unitSuffix")
                        } else {
                            tr(language, " / Ziel: $formattedTarget$unitSuffix", "/ სამიზნე: $formattedTarget $unitSuffix", " / 目标：$formattedTarget$unitSuffix", " / Target: $formattedTarget$unitSuffix", " / Objectif : $formattedTarget$unitSuffix")
                        }
                    }
                    val diffColor = when {
                        isEInk -> TextPrimary
                        isNegative -> ErrorRed
                        else -> Color(0xFF4ADE80)
                    }

                    Text(
                        text = buildAnnotatedString {
                            append(targetLabel)
                            if (hasExceeded) {
                                withStyle(style = SpanStyle(color = diffColor, fontWeight = FontWeight.Bold)) {
                                    append(" (+$formattedDiff$unitSuffix)")
                                }
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                } else {
                    Text(
                        text = tr(language, " (Kein Ziel)", "(სამიზნე არ არის)", "（无目标）", " (No Target)", " (Sans objectif)"),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Row 2: Progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(ProgressTrack)
        ) {
            val barBrush = when {
                isEInk -> SolidColor(if (hasExceeded && isNegative) Color(0xFF52525B) else Color(0xFF111115))
                hasExceeded && isNegative -> SolidColor(ErrorRed)
                hasExceeded -> Brush.horizontalGradient(colors = listOf(PrimaryViolet, SuccessGreen))
                else -> SolidColor(PrimaryViolet)
            }
            // Progress bar (colored portion)
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(if (animatedProgressFraction > 0f) animatedProgressFraction else 0.001f)
                    .clip(RoundedCornerShape(5.dp))
                    .background(barBrush)
            )
        }
    }
}

