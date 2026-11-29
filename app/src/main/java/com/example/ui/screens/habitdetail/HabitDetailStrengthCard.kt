package com.example.ui.screens.habitdetail

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Habit
import com.example.data.isCalendarPeriodicMode
import com.example.tr
import com.example.ui.components.InfoIconButton
import com.example.ui.components.getStrengthLabel
import com.example.ui.theme.*

@Composable
fun HabitDetailStrengthCard(
    habit: Habit,
    strength: Int,
    language: String,
    onInfoClick: (String, String) -> Unit
) {
    var hasAnimatedDetailStrength by rememberSaveable(habit.id) { mutableStateOf(false) }
    val animStrength = remember(habit.id) { Animatable(if (hasAnimatedDetailStrength) strength.toFloat() else 0f) }

    val isEInk = LocalEInkMode.current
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
    val effectiveStrengthColor = if (isEInk) Color(0xFF111115) else strengthColor
    val cardBorderColor = if (isEInk) Color(0xFF111115) else strengthColor.copy(alpha = 0.85f)
    val cardBorderWidth = 2.dp
    val startDateStr = remember(habit.startDate, language) {
        try {
            val date = java.util.Date(habit.startDate)
            val format = java.text.SimpleDateFormat(
                when (language) {
                    "de" -> "dd.MM.yyyy"
                    "fr" -> "dd/MM/yyyy"
                    "ka" -> "dd.MM.yyyy"
                    "zh" -> "yyyy/MM/dd"
                    else -> "MMM d, yyyy"
                },
                when (language) {
                    "de" -> java.util.Locale.GERMAN
                    "fr" -> java.util.Locale.FRENCH
                    "ka" -> java.util.Locale.forLanguageTag("ka")
                    "zh" -> java.util.Locale.CHINESE
                    else -> java.util.Locale.ENGLISH
                }
            )
            format.format(date)
        } catch (e: Exception) { "" }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(width = cardBorderWidth, color = cardBorderColor, shape = RoundedCornerShape(20.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Box(modifier = Modifier.align(Alignment.TopEnd)) {
                InfoIconButton(
                    title = tr(language, "Stärke-Wert", "სიძლიერის ქულა", "稳固度评分", "Strength Score", "Score de force"),
                    explanation = tr(language, "Die gewichtete Stärke dieser Gewohnheit (0-100) basierend auf den letzten 30 Tagen. Neuere Einträge werden etwas stärker gewichtet, sodass sich dein Score schneller erholen kann. Ausstehende Aufgaben für den heutigen Tag reduzieren den Score nicht, solange sie unmarkiert bleiben.", "ამ ჩვევის შეწონილი სიძლიერე (0-100) ბოლო 30 დღის მიხედვით. ბოლო ჩანაწერებს მეტი წონა აქვთ. დღევანდელი მომლოდინე დავალებები არ ამცირებს ქულას.", "该习惯基于过去30天的加权强度（0-100）。较新的记录权重略高。今天待办的任务只要未标记就不会降低得分。", "The strength score of this habit (0-100) based on the last 30 days. Recent entries carry slightly more weight, allowing your score to recover faster. Pending tasks for today do not reduce your score as long as they remain unmarked.", "Le score de force de cette habitude (0-100) basé sur les 30 derniers jours. Les entrées récentes pèsent un peu plus lourd. Les tâches en attente pour aujourd'hui ne réduisent pas votre score tant qu'elles restent non marquées."),
                    onClick = onInfoClick
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Circular Gauge
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(84.dp)
                        .drawWithCache {
                            val strokeWidth = 8.dp.toPx()
                            val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            onDrawBehind {
                                drawArc(
                                    color = ProgressTrack,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = stroke
                                )
                                drawArc(
                                    color = effectiveStrengthColor,
                                    startAngle = -90f,
                                    sweepAngle = sweepAngleVal,
                                    useCenter = false,
                                    style = stroke
                                )
                            }
                        }
                ) {
                    Text(
                        text = strengthText,
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = 24.sp,
                        color = TextPrimary,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = tr(language, "GEWOHNHEITS-STÄRKE", "ჩვევის სიძლიერე", "习惯稳固度", "HABIT STRENGTH", "FORCE DE L'HABITUDE"),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = strengthLabel,
                        style = MaterialTheme.typography.bodyLarge,
                        color = effectiveStrengthColor,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold
                    )
                    val hasWindowTag = habit.frequency == "TIMES_WEEKLY" || habit.frequency == "TIMES_MONTHLY" || habit.frequency == "TIMES_YEARLY"
                    if (startDateStr.isNotBlank() || hasWindowTag) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (startDateStr.isNotBlank()) {
                                Text(
                                    text = tr(language, "Aktiv seit: $startDateStr", "აქტიურია: $startDateStr-დან", "自 $startDateStr 起激活", "Active since: $startDateStr", "Actif depuis : $startDateStr"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                                )
                            }
                            if (hasWindowTag) {
                                val isRolling = !habit.isCalendarPeriodicMode()
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isEInk) AppCard else ProgressTrack.copy(alpha = 0.7f),
                                    border = BorderStroke(1.dp, if (isEInk) Color(0xFF111115) else AppBorder.copy(alpha = 0.6f))
                                ) {
                                    val windowText = when (habit.frequency) {
                                        "TIMES_WEEKLY" -> if (isRolling) {
                                            tr(language, "Rollierendes 7T-Fenster", "მცოცავი 7 დღე", "滚动7天窗口", "Rolling 7d window", "Fenêtre glissante 7j")
                                        } else {
                                            tr(language, "Kalenderwoche", "კალენდარული კვირა", "自然周", "Calendar week", "Semaine calendaire")
                                        }
                                        "TIMES_MONTHLY" -> if (isRolling) {
                                            tr(language, "Rollierendes 30T-Fenster", "მცოცავი 30 დღე", "滚动30天窗口", "Rolling 30d window", "Fenêtre glissante 30j")
                                        } else {
                                            tr(language, "Kalendermonat", "კალენდარული თვე", "自然月", "Calendar month", "Mois calendaire")
                                        }
                                        else -> if (isRolling) {
                                            tr(language, "Rollierendes 365T-Fenster", "მცოცავი 365 დღე", "滚动365天窗口", "Rolling 365d window", "Fenêtre glissante 365j")
                                        } else {
                                            tr(language, "Kalenderjahr", "კალენდარული წელი", "自然年", "Calendar year", "Année calendaire")
                                        }
                                    }
                                    Text(
                                        text = windowText,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 11.sp,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                        color = TextSecondary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
