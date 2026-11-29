package com.example.ui.screens.habitdetail
import com.frequent.habits.R

import androidx.compose.ui.res.painterResource

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Habit
import com.example.tr
import com.example.ui.components.InfoIconButton
import com.example.ui.theme.*

@Composable
fun HabitDetailStreakCards(
    habit: Habit,
    currentStreak: Int,
    longestStreak: Int,
    language: String,
    onInfoClick: (String, String) -> Unit
) {
    val isEInk = LocalEInkMode.current
    val cardBorderWidth = if (isEInk) 1.5.dp else 1.2.dp
    val cardBorderColor = if (isEInk) Color(0xFF111115) else AppBorder

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val currentStreakText = tr(
            language,
            "$currentStreak ${if (currentStreak == 1) "Tag" else "Tage"}",
            "$currentStreak დღე",
            "$currentStreak 天",
            "$currentStreak ${if (currentStreak == 1) "Day" else "Days"}",
            "$currentStreak ${if (currentStreak == 1) "Jour" else "Jours"}"
        )
        val longestStreakText = tr(
            language,
            "$longestStreak ${if (longestStreak == 1) "Tag" else "Tage"}",
            "$longestStreak დღე",
            "$longestStreak 天",
            "$longestStreak ${if (longestStreak == 1) "Day" else "Days"}",
            "$longestStreak ${if (longestStreak == 1) "Jour" else "Jours"}"
        )

        val currentStreakExplanation = StreakExplanationHelper.buildCurrentStreakExplanation(habit, language)
        val longestStreakExplanation = StreakExplanationHelper.buildLongestStreakExplanation(habit, language)

        // Current streak card
        Card(
            colors = CardDefaults.cardColors(containerColor = AppCard),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .weight(1f)
                .border(cardBorderWidth, cardBorderColor, RoundedCornerShape(20.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Box(modifier = Modifier.align(Alignment.TopEnd)) {
                    InfoIconButton(
                        title = tr(language, "Aktueller Streak", "მიმდინარე სტრიქონი", "当前连续", "Current Streak", "Série actuelle"),
                        explanation = currentStreakExplanation,
                        onClick = onInfoClick
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(if (isEInk) Color(0xFF111115).copy(alpha = 0.08f) else ProgressTrack.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_fire),
                            contentDescription = "Current streak",
                            tint = when {
                                isEInk && currentStreak > 0 -> Color(0xFF111115)
                                isEInk -> Color(0xFF71717A)
                                currentStreak > 0 -> HabitStreakFlame
                                else -> TextSecondary.copy(alpha = 0.4f)
                            },
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Text(
                        text = tr(language, "Aktuelle Serie", "მიმდინარე სერია", "当前连续", "Current streak", "Série actuelle"),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = currentStreakText,
                        style = MaterialTheme.typography.headlineMedium,
                        fontSize = 22.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Best/longest streak card
        Card(
            colors = CardDefaults.cardColors(containerColor = AppCard),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .weight(1f)
                .border(cardBorderWidth, cardBorderColor, RoundedCornerShape(20.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Box(modifier = Modifier.align(Alignment.TopEnd)) {
                    InfoIconButton(
                        title = tr(language, "Bester Streak", "საუკეთესო სტრიქონი", "最佳连续", "Best Streak", "Meilleure série"),
                        explanation = longestStreakExplanation,
                        onClick = onInfoClick
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(if (isEInk) Color(0xFF111115).copy(alpha = 0.08f) else ProgressTrack.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_trophy),
                            contentDescription = "Best streak",
                            tint = when {
                                isEInk && longestStreak > 0 -> Color(0xFF111115)
                                isEInk -> Color(0xFF71717A)
                                longestStreak > 0 -> HabitStreakFlame
                                else -> TextSecondary.copy(alpha = 0.4f)
                            },
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Text(
                        text = tr(language, "Beste Serie", "საუკეთესო სერია", "最佳连续", "Best streak", "Meilleure série"),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = longestStreakText,
                        style = MaterialTheme.typography.headlineMedium,
                        fontSize = 22.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
