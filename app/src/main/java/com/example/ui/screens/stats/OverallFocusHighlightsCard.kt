package com.example.ui.screens.stats

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Habit
import com.example.data.HabitStatModel
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.components.InfoIconButton
import com.example.ui.dialogs.animatedGlowingBorder
import com.example.ui.theme.*

@Composable
fun OverallFocusHighlightsCard(
    habitsWithStats: List<HabitStatModel>,
    language: String,
    onExplanationClick: (String, String) -> Unit
) {
    val bottomHabits = remember(habitsWithStats) {
        val lowStrength = habitsWithStats.filter { it.strength < 60 }.sortedBy { it.strength }
        if (lowStrength.isNotEmpty()) {
            lowStrength.take(2)
        } else if (habitsWithStats.size > 2) {
            habitsWithStats.filter { it.strength < 100 }.sortedBy { it.strength }.take(2)
        } else {
            emptyList()
        }
    }
    val topHabits = remember(habitsWithStats, bottomHabits) {
        val bottomIds = bottomHabits.map { it.habit.id }.toSet()
        habitsWithStats
            .filter { it.habit.id !in bottomIds }
            .sortedByDescending { it.strength }
            .take(2)
    }
    val isEInk = LocalEInkMode.current
    val greatAccent = if (isEInk) Color(0xFF111115) else SuccessGreen
    val focusAccent = if (isEInk) Color(0xFF3F3F46) else ErrorRed
    val greatBorderColor = if (isEInk) Color(0xFF111115) else SuccessGreen.copy(alpha = 0.7f)
    val focusBorderColor = if (isEInk) Color(0xFF111115) else ErrorRed.copy(alpha = 0.7f)
    val cardBorderWidth = if (isEInk) 1.5.dp else 1.2.dp

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // "Läuft super" card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = AppCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .border(cardBorderWidth, greatBorderColor, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(greatAccent.copy(alpha = if (isEInk) 0.12f else 0.18f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TrendingUp,
                                        contentDescription = "Great performance",
                                        tint = greatAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = tr(language, "Läuft super", "მშვენივრად აკეთებს", "表现出色", "Doing great", "Très bien"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                InfoIconButton(
                                    title = tr(language, "Läuft super", "მშვენივრად აკეთებს", "表现出色", "Doing great", "Très bien"),
                                    explanation = tr(
                                        language,
                                        "Deine 2 Gewohnheiten mit der höchsten historischen Erfolgsquote (Stärke).",
                                        "თქვენი 2 ჩვევა უმაღლესი ისტორიული დასრულების სიძლიერით.",
                                        "您历史上完成率（稳固度）最高的 2 个习惯。",
                                        "Your 2 habits with the highest historical completion strength.",
                                        "Vos 2 habitudes avec le score de régularité historique le plus élevé."
                                    ),
                                    onClick = { t, e -> onExplanationClick(t, e) }
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            if (topHabits.isEmpty()) {
                                Text(
                                    text = tr(language, "Keine Daten", "მონაცემები არ არის", "暂无数据", "No data", "Aucune donnée"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    topHabits.forEach { stat ->
                                        val habitColor = remember(stat.habit.color) { HabitIconMapping.getColor(stat.habit.color) }
                                        val displayHabitColor = if (isEInk) Color(0xFF111115) else habitColor
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .background(displayHabitColor.copy(alpha = if (isEInk) 0.1f else 0.2f), CircleShape)
                                                    .border(1.dp, displayHabitColor, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = HabitIconMapping.getIcon(stat.habit.icon),
                                                    contentDescription = null,
                                                    tint = displayHabitColor,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = stat.habit.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "${stat.strength}%",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = greatAccent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // "Braucht Fokus" card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = AppCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .border(cardBorderWidth, focusBorderColor, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(focusAccent.copy(alpha = if (isEInk) 0.12f else 0.18f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TrendingDown,
                                        contentDescription = "Needs focus",
                                        tint = focusAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = tr(language, "Braucht Fokus", "ფოკუსირება სჭირდება", "需要关注", "Needs focus", "À surveiller"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                InfoIconButton(
                                    title = tr(language, "Braucht Fokus", "ფოკუსირება სჭირდება", "需要关注", "Needs focus", "À surveiller"),
                                    explanation = tr(
                                        language,
                                        "Deine Gewohnheiten unter 100%, die noch Aufmerksamkeit benötigen.",
                                        "თქვენი ჩვევები 100%-ზე ნაკლებია, რომლებსაც ყურადღება სჭირდებათ.",
                                        "尚未达到 100%、仍需重点关注的习惯。",
                                        "Your habits below 100% completion that need attention.",
                                        "Vos habitudes sous les 100 % qui demandent de l'attention."
                                    ),
                                    onClick = { t, e -> onExplanationClick(t, e) }
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            if (bottomHabits.isEmpty()) {
                                Text(
                                    text = tr(language, "Alles im grünen Bereich! 🎉", "ყველა გზაზეა! 🎉", "一切尽在掌握！🎉", "All on track! 🎉", "Tout est sur la bonne voie ! 🎉"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    bottomHabits.forEach { stat ->
                                        val habitColor = remember(stat.habit.color) { HabitIconMapping.getColor(stat.habit.color) }
                                        val displayHabitColor = if (isEInk) Color(0xFF111115) else habitColor
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .background(displayHabitColor.copy(alpha = if (isEInk) 0.1f else 0.2f), CircleShape)
                                                    .border(1.dp, displayHabitColor, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = HabitIconMapping.getIcon(stat.habit.icon),
                                                    contentDescription = null,
                                                    tint = displayHabitColor,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = stat.habit.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "${stat.strength}%",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = focusAccent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
}
