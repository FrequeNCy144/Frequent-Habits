package com.example.ui.screens.habitdetail
import com.frequent.habits.R

import androidx.compose.ui.res.painterResource

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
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
import com.example.ui.components.StreakFlameIcon
import com.example.ui.theme.*

@Composable
fun HabitDetailStreakCards(
    habit: Habit,
    currentStreak: Int,
    longestStreak: Int,
    language: String,
    accentColor: Color = PrimaryViolet,
    hasPendingPastDays: Boolean = false,
    onPendingFlameClick: (() -> Unit)? = null,
    onInfoClick: (String, String) -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk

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
        Box(
            modifier = Modifier
                .weight(1f)
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.CardShape
                )
                .then(
                    if (hasPendingPastDays && onPendingFlameClick != null) {
                        Modifier.clickable(onClick = onPendingFlameClick)
                    } else Modifier
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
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
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(palette.elevatedBg, CircleShape)
                            .border(
                                width = if (isEInk) 1.2.dp else 1.dp,
                                color = if (isEInk) palette.border else palette.borderSubtle,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        StreakFlameIcon(
                            streak = currentStreak,
                            hasPendingPastDays = hasPendingPastDays,
                            isPerfectDay = false,
                            contentDescription = "Current streak",
                            size = 24.dp
                        )
                    }

                    Text(
                        text = tr(language, "Aktuelle Serie", "მიმდინარე სერია", "当前连续", "Current streak", "Série actuelle"),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 12.sp,
                        color = palette.mutedMeta,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = currentStreakText,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 22.sp,
                        letterSpacing = (-0.5).sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Best/longest streak card
        Box(
            modifier = Modifier
                .weight(1f)
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.CardShape
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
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
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(palette.elevatedBg, CircleShape)
                            .border(
                                width = if (isEInk) 1.2.dp else 1.dp,
                                color = if (isEInk) palette.border else palette.borderSubtle,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_trophy),
                            contentDescription = "Best streak",
                            tint = when {
                                longestStreak > 0 -> HabitStreakFlame
                                isEInk -> palette.mutedMeta.copy(alpha = 0.45f)
                                else -> palette.mutedMeta.copy(alpha = 0.4f)
                            },
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Text(
                        text = tr(language, "Beste Serie", "საუკეთესო სერია", "最佳连续", "Best streak", "Meilleure série"),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 12.sp,
                        color = palette.mutedMeta,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = longestStreakText,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 22.sp,
                        letterSpacing = (-0.5).sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
