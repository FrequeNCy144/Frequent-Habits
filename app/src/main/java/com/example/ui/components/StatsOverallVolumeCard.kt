package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return
    val isEInk = LocalEInkMode.current
    val maxCount = remember(points) { (points.maxOfOrNull { it.completions } ?: 1).coerceAtLeast(1) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .padding(top = 10.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEach { pt ->
                val ratio = pt.completions.toFloat() / maxCount.toFloat()
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (pt.completions > 0) {
                        Text(
                            text = "${pt.completions}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .fillMaxHeight(ratio.coerceAtLeast(0.05f))
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(
                                when {
                                    pt.completions > 0 && isEInk -> Color(0xFF111115)
                                    pt.completions > 0 -> habitColor
                                    isEInk -> Color(0xFFE4E4E7)
                                    else -> ProgressTrack
                                }
                            )
                            .then(
                                if (isEInk) {
                                    Modifier.border(
                                        1.dp,
                                        Color(0xFF111115),
                                        RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                                    )
                                } else Modifier
                            )
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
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

    val isEInkOverall = LocalEInkMode.current
    val effectiveAccent = if (isEInkOverall) Color(0xFF111115) else accentColor
    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                if (isEInkOverall) 1.5.dp else 1.2.dp,
                if (isEInkOverall) Color(0xFF111115) else AppBorder,
                RoundedCornerShape(20.dp)
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(
                            if (isEInkOverall) Color(0xFF111115).copy(alpha = 0.08f) else accentColor.copy(alpha = 0.18f),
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
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr(language, "GESAMT-VOLUMEN", "მთლიანი მოცულობის პროგრესი", "累计完成量走势", "TOTAL VOLUME PROGRESSION", "VOLUME TOTAL"),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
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
                habitColor = accentColor
            )
        }
    }
}
