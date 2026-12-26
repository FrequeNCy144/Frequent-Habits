package com.example.ui.screens.profile

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.Habit
import com.example.tr
import com.example.ui.components.Achievement
import com.example.ui.theme.*
import com.frequent.habits.R

fun LazyListScope.achievementsTabSection(
    displayedHabitStreaks: List<Triple<Habit, Int, Pair<Color, String>>>,
    displayedCompletions: List<Achievement>,
    displayedPerfectDays: List<Achievement>,
    language: String,
    onShowExplanation: (String, String) -> Unit
) {
    if (displayedHabitStreaks.isEmpty() && displayedCompletions.isEmpty() && displayedPerfectDays.isEmpty()) {
        item {
            val palette = rememberFrequencyPalette()
            val isEInk = palette.isEInk
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .frequencyCardSurface(
                        palette = palette,
                        shape = FrequencyShapes.CardShape
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_trophy),
                        contentDescription = null,
                        tint = if (isEInk) Color(0xFFD97706) else HabitYellow.copy(alpha = 0.65f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = tr(language, "Noch keine Erfolge", "მიღწევები ჯერ არ არის", "暂无成就", "No Achievements Yet", "Aucun succès pour le moment"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tr(
                            language,
                            "Arbeite an deinen Gewohnheiten, um deinen ersten Meilenstein freizuschalten!",
                            "იმუშავეთ თქვენს ჩვევებზე, რათა გახსნათ თქვენი პირველი ეტაპი!",
                            "坚持你的习惯，解锁你的第一个成就里程碑吧！",
                            "Work on your habits to unlock your first milestone!",
                            "Travaillez sur vos habitudes pour débloquer votre premier palier !"
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.mutedMeta,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    } else {
        // CATEGORY 1: HABIT STREAKS
        if (displayedHabitStreaks.isNotEmpty()) {
            item {
                val explanationTitle = tr(language, "Gewohnheiten-Serien", "ჩვევების ზოლები", "习惯连续记录", "Habit Streaks", "Séries d'habitudes")
                val explanationText = AchievementExplanations.habitStreaksText(language)
                CategoryHeader(
                    title = explanationTitle,
                    icon = painterResource(id = R.drawable.ic_streak_habit_active),
                    color = HabitStreakFlame,
                    explanationTitle = explanationTitle,
                    explanationText = explanationText,
                    onInfoClick = { t, e -> onShowExplanation(t, e) }
                )
            }
            items(displayedHabitStreaks, key = { (habit, _, _) -> habit.id }) { (habit, longestStreak, style) ->
                HabitStreakAchievementCard(
                    habitId = habit.id,
                    habitName = habit.name,
                    habitColor = style.first,
                    habitIcon = style.second,
                    longestStreak = longestStreak,
                    language = language
                )
            }
        }

        // CATEGORY 3: COMPLETIONS
        if (displayedCompletions.isNotEmpty()) {
            item {
                if (displayedHabitStreaks.isNotEmpty()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = AppBorder,
                        thickness = 1.dp
                    )
                }
                val explanationTitle = tr(language, "Gesamt-Abschlüsse", "სულ დასრულებები", "累计完成次数", "Total Completions", "Total des réussites")
                val explanationText = AchievementExplanations.completionsText(language)
                CategoryHeader(
                    title = explanationTitle,
                    icon = painterResource(id = R.drawable.ic_trophy),
                    color = HabitYellow,
                    explanationTitle = explanationTitle,
                    explanationText = explanationText,
                    onInfoClick = { t, e -> onShowExplanation(t, e) }
                )
            }
            items(displayedCompletions, key = { it.tier }) { achievement ->
                GlobalAchievementCard(
                    type = achievement.type,
                    tier = achievement.tier,
                    title = achievement.title,
                    description = achievement.description,
                    targetValue = achievement.targetValue,
                    currentValue = achievement.currentValue,
                    isUnlocked = achievement.isUnlocked,
                    language = language
                )
            }
        }

        // CATEGORY 4: PERFECT DAYS
        if (displayedPerfectDays.isNotEmpty()) {
            item {
                if (displayedHabitStreaks.isNotEmpty() || displayedCompletions.isNotEmpty()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = AppBorder,
                        thickness = 1.dp
                    )
                }
                val explanationTitle = tr(language, "Perfekte Tage", "იდეალური დღეები", "完美日", "Perfect Days", "Jours parfaits")
                val explanationText = AchievementExplanations.perfectDaysText(language)
                CategoryHeader(
                    title = explanationTitle,
                    icon = painterResource(id = R.drawable.ic_streak_perfect_active),
                    color = PerfectStreakFlame,
                    explanationTitle = explanationTitle,
                    explanationText = explanationText,
                    onInfoClick = { t, e -> onShowExplanation(t, e) }
                )
            }
            items(displayedPerfectDays, key = { it.tier }) { achievement ->
                GlobalAchievementCard(
                    type = achievement.type,
                    tier = achievement.tier,
                    title = achievement.title,
                    description = achievement.description,
                    targetValue = achievement.targetValue,
                    currentValue = achievement.currentValue,
                    isUnlocked = achievement.isUnlocked,
                    language = language
                )
            }
        }
    }
}
