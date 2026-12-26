package com.example.ui.screens.habitdetail

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Habit
import com.example.data.getPeriodicMultiplier
import com.example.data.isCalendarPeriodicMode
import com.example.tr
import com.example.ui.components.InfoIconButton
import com.example.ui.components.getStrengthLabel
import com.example.ui.theme.*
import com.frequent.habits.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HabitDetailStrengthCard(
    habit: Habit,
    strength: Int,
    language: String,
    accentColor: Color = PrimaryViolet,
    onInfoClick: (String, String) -> Unit
) {
    var hasAnimatedDetailStrength by rememberSaveable(habit.id) { mutableStateOf(false) }
    val animStrength = remember(habit.id) { Animatable(if (hasAnimatedDetailStrength) strength.toFloat() else 0f) }

    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    LaunchedEffect(strength, habit.id, isEInk) {
        if (isEInk) {
            animStrength.snapTo(strength.toFloat())
            hasAnimatedDetailStrength = true
        } else if (!hasAnimatedDetailStrength) {
            animStrength.snapTo(0f)
            animStrength.animateTo(
                targetValue = strength.toFloat(),
                animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing)
            )
            hasAnimatedDetailStrength = true
        } else {
            animStrength.animateTo(
                targetValue = strength.toFloat(),
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
            )
        }
    }
    val animatedStrength = animStrength.value
    val sweepAngleVal = (animatedStrength / 100f) * 360f
    val strengthText = "${animatedStrength.toInt()}"
    val strengthLabel = remember(strength, language) { getStrengthLabel(strength, language) }
    val strengthColor = remember(strength) {
        when {
            strength < 35 -> HabitRed
            strength < 70 -> HabitYellow
            else -> SuccessGreen
        }
    }
    val effectiveStrengthColor = if (isEInk && strength in 35..69) Color(0xFFD97706) else strengthColor
    val effectiveBadgeAccent = accentColor
    val cardBorderColor = strengthColor.copy(alpha = if (isEInk) 0.85f else 0.78f)
    val cardBorderWidth = 1.5.dp
    val trackColor = palette.elevatedBg
    val trackBorderColor = palette.borderSubtle
    val startDateStr = remember(habit.startDate, language) {
        try {
            val date = java.util.Date(habit.startDate)
            val format = java.text.SimpleDateFormat(
                when (language) {
                    "de" -> "dd.MM.yyyy"
                    "fr" -> "dd/MM/yyyy"
                    "ka" -> "dd.MM.yyyy"
                    "zh" -> "yyyy/MM/dd"
                    "ru" -> "dd.MM.yyyy"
                    else -> "MMM d, yyyy"
                },
                when (language) {
                    "de" -> java.util.Locale.GERMAN
                    "fr" -> java.util.Locale.FRENCH
                    "ka" -> java.util.Locale.forLanguageTag("ka")
                    "zh" -> java.util.Locale.CHINESE
                    "ru" -> java.util.Locale.forLanguageTag("ru")
                    else -> java.util.Locale.ENGLISH
                }
            )
            format.format(date)
        } catch (e: Exception) { "" }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape,
                borderColor = cardBorderColor,
                borderWidth = cardBorderWidth
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card Header Row matching OverallStatsScreen
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(effectiveBadgeAccent.copy(alpha = if (isEInk) 0.12f else 0.16f), CircleShape)
                            .border(
                                1.dp,
                                effectiveBadgeAccent.copy(alpha = if (isEInk) 0.65f else 0.30f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_trending_up),
                            contentDescription = "Habit Strength",
                            tint = effectiveBadgeAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = tr(language, "GEWOHNHEITS-STÄRKE", "ჩვევის სიძლიერე", "习惯稳固度", "HABIT STRENGTH", "FORCE DE L'HABITUDE"),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 11.sp,
                        letterSpacing = 0.85.sp,
                        color = palette.mutedMeta,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    InfoIconButton(
                        title = tr(language, "Stärke-Wert", "სიძლიერის ქულა", "稳固度评分", "Strength Score", "Score de force"),
                        explanation = tr(language, "Die gewichtete Stärke dieser Gewohnheit (0-100) basierend auf den letzten 30 Tagen. Neuere Einträge werden etwas stärker gewichtet, sodass sich dein Score schneller erholen kann. Ausstehende Aufgaben für den heutigen Tag reduzieren den Score nicht, solange sie unmarkiert bleiben.", "ამ ჩვევის შეწონილი სიძლიერე (0-100) ბოლო 30 დღის მიხედვით. ბოლო ჩანაწერებს მეტი წონა აქვთ. დღევანდელი მომლოდინე დავალებები არ ამცირებს ქულას.", "该习惯基于过去30天的加权强度（0-100）。较新的记录权重略高。今天待办的任务只要未标记就不会降低得分。", "The strength score of this habit (0-100) based on the last 30 days. Recent entries carry slightly more weight, allowing your score to recover faster. Pending tasks for today do not reduce your score as long as they remain unmarked.", "Le score de force de cette habitude (0-100) basé sur les 30 derniers jours. Les entrées récentes pèsent un peu plus lourd. Les tâches en attente pour aujourd'hui ne réduisent pas votre score tant qu'elles restent non marquées."),
                        onClick = onInfoClick
                    )
                }
            }

            // Instrument Circular Dial Gauge
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(124.dp)
                    .drawWithCache {
                        val strokeWidth = 11.dp.toPx()
                        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        val glowStroke = Stroke(width = strokeWidth + 7.dp.toPx(), cap = StrokeCap.Round)
                        val rimStroke = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
                        val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        val arcCenter = Offset(size.width / 2f, size.height / 2f)
                        val arcRadius = (size.width - strokeWidth) / 2f
                        val tickInnerR = arcRadius - strokeWidth * 1.05f
                        val tickOuterR = arcRadius - strokeWidth * 0.72f
                        val tickMajorColor = if (isEInk) Color(0xFF111115).copy(alpha = 0.45f) else palette.border.copy(alpha = 0.72f)
                        val tickMinorColor = if (isEInk) Color(0xFF111115).copy(alpha = 0.22f) else palette.border.copy(alpha = 0.36f)
                        val sweepBrush = if (isEInk) {
                            Brush.linearGradient(listOf(effectiveStrengthColor, effectiveStrengthColor))
                        } else {
                            Brush.linearGradient(
                                colors = listOf(
                                    effectiveStrengthColor.copy(alpha = 0.85f),
                                    effectiveStrengthColor,
                                    lerp(effectiveStrengthColor, Color.White, 0.26f)
                                )
                            )
                        }
                        onDrawBehind {
                            for (i in 0 until 16) {
                                val angleRad = -PI / 2.0 + (i.toDouble() / 16.0) * (2.0 * PI)
                                val isMajor = i % 4 == 0
                                drawLine(
                                    color = if (isMajor) tickMajorColor else tickMinorColor,
                                    start = Offset(
                                        arcCenter.x + cos(angleRad).toFloat() * tickInnerR,
                                        arcCenter.y + sin(angleRad).toFloat() * tickInnerR
                                    ),
                                    end = Offset(
                                        arcCenter.x + cos(angleRad).toFloat() * tickOuterR,
                                        arcCenter.y + sin(angleRad).toFloat() * tickOuterR
                                    ),
                                    strokeWidth = if (isMajor) 1.5.dp.toPx() else 1.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }

                            drawArc(
                                color = trackColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = stroke
                            )
                            drawArc(
                                color = trackBorderColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = rimStroke
                            )

                            if (sweepAngleVal > 0f) {
                                if (!isEInk) {
                                    drawArc(
                                        color = effectiveStrengthColor.copy(alpha = 0.24f),
                                        startAngle = -90f,
                                        sweepAngle = sweepAngleVal,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = glowStroke
                                    )
                                }
                                drawArc(
                                    brush = sweepBrush,
                                    startAngle = -90f,
                                    sweepAngle = sweepAngleVal,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = stroke
                                )
                                if (!isEInk) {
                                    val endRad = (-90.0 + sweepAngleVal.toDouble()) * (PI / 180.0)
                                    drawCircle(
                                        color = lerp(effectiveStrengthColor, Color.White, 0.65f),
                                        radius = strokeWidth * 0.25f,
                                        center = Offset(
                                            arcCenter.x + cos(endRad).toFloat() * arcRadius,
                                            arcCenter.y + sin(endRad).toFloat() * arcRadius
                                        )
                                    )
                                }
                            }
                        }
                    }
            ) {
                Text(
                    text = strengthText,
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 32.sp,
                    letterSpacing = (-1.0).sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (strengthLabel.isNotBlank()) {
                    Text(
                        text = strengthLabel,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 16.sp,
                        color = effectiveStrengthColor,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                val hasWindowTag = com.example.data.PeriodicStreakCalculator.isPeriodicHabit(habit)
                if (startDateStr.isNotBlank() || hasWindowTag) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (startDateStr.isNotBlank()) {
                            Text(
                                text = tr(language, "Aktiv seit: $startDateStr", "აქტიურია: $startDateStr-დან", "自 $startDateStr 起激活", "Active since: $startDateStr", "Actif depuis : $startDateStr"),
                                fontFamily = FrequencyBodyFontFamily,
                                fontSize = 12.sp,
                                color = palette.mutedMeta,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (hasWindowTag) {
                            val isRolling = !habit.isCalendarPeriodicMode()
                            val mult = habit.getPeriodicMultiplier().coerceIn(1, 12)
                            Box(
                                modifier = Modifier
                                    .background(palette.elevatedBg, FrequencyShapes.ChipShape)
                                    .border(
                                        width = if (isEInk) 1.dp else 0.8.dp,
                                        color = if (isEInk) palette.border else palette.borderSubtle,
                                        shape = FrequencyShapes.ChipShape
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                val windowText = when (habit.frequency) {
                                    "TIMES_WEEKLY" -> if (isRolling) {
                                        val days = 7 * mult
                                        tr(language, "Rollierendes ${days}T-Fenster", "მცოცავი $days დღე", "滚动${days}天窗口", "Rolling ${days}d window", "Fenêtre glissante ${days}j")
                                    } else {
                                        if (mult == 1) {
                                            tr(language, "Kalenderwoche", "კალენდარული კვირა", "自然周", "Calendar week", "Semaine calendaire")
                                        } else {
                                            tr(language, "$mult-Wochen-Block", "$mult-კვირიანი ბლოკი", "${mult}周周期", "$mult-week block", "Bloc $mult sem.")
                                        }
                                    }
                                    "TIMES_MONTHLY" -> if (isRolling) {
                                        val days = 30 * mult
                                        tr(language, "Rollierendes ${days}T-Fenster", "მცოცავი $days დღე", "滚动${days}天窗口", "Rolling ${days}d window", "Fenêtre glissante ${days}j")
                                    } else {
                                        when {
                                            mult == 1 -> tr(language, "Kalendermonat", "კალენდარული თვე", "自然月", "Calendar month", "Mois calendaire")
                                            mult == 3 -> tr(language, "Quartal (3 Mon.)", "კვარტალი (3 თვე)", "季度（3个月）", "Quarter (3 mo.)", "Trimestre (3 m.)")
                                            else -> tr(language, "$mult-Monats-Block", "$mult-თვიანი ბლოკი", "${mult}个月周期", "$mult-month block", "Bloc $mult mois")
                                        }
                                    }
                                    com.example.data.HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> {
                                        val cSpec = com.example.data.HabitSchedulePackageCHelper.parseCustomPeriodicSpec(habit.specificDays)
                                        com.example.data.HabitSchedulePackageCHelper.formatCustomPeriodBadge(cSpec, language)
                                    }
                                    else -> if (isRolling) {
                                        val days = 365 * mult
                                        tr(language, "Rollierendes ${days}T-Fenster", "მცოცავი $days დღე", "滚动${days}天窗口", "Rolling ${days}d window", "Fenêtre glissante ${days}j")
                                    } else {
                                        if (mult == 1) {
                                            tr(language, "Kalenderjahr", "კალენდარული წელი", "自然年", "Calendar year", "Année calendaire")
                                        } else {
                                            tr(language, "$mult-Jahres-Block", "$mult-წლიანი ბლოკი", "${mult}年周期", "$mult-year block", "Bloc $mult ans")
                                        }
                                    }
                                }
                                Text(
                                    text = windowText,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.mutedMeta
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

