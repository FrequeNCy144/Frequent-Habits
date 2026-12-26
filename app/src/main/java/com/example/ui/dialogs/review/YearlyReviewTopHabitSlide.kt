package com.example.ui.dialogs.review

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.LocalDarkMode
import com.example.data.YearlyReviewData
import com.example.data.parseHabitColor
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.theme.*
import com.frequent.habits.R

@Composable
fun YearlyReviewTopHabitSlide(year: Int, language: String, reviewData: YearlyReviewData) {
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    val textPrimary = reviewTextPrimary()
    val textSecondary = reviewTextSecondary()
    val purpleAccent = if (isEInk) TextPrimary else PrimaryViolet

    val animTopCompletions = animatedReviewInt(reviewData.topHabitCompletions, delayMs = 180, durationMs = 950)
    val animTopRate = animatedReviewInt(reviewData.topHabitSuccessRate, delayMs = 260, durationMs = 900)
    val animTopStreak = animatedReviewInt(reviewData.topHabitStreak, delayMs = 320, durationMs = 900)
    val animTopStrength = animatedReviewInt(reviewData.topHabitStrength, delayMs = 380, durationMs = 900)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 6.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ReviewStaggeredEntrance(index = 0) {
            Surface(
                color = if (isEInk) AppCard else purpleAccent.copy(alpha = if (isDark) 0.18f else 0.12f),
                shape = FrequencyShapes.PillShape,
                border = BorderStroke(1.dp, if (isEInk) Color(0xFF111115) else purpleAccent.copy(alpha = 0.42f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_star),
                        contentDescription = null,
                        tint = if (isEInk) TextPrimary else purpleAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = tr(language, "STAR-GEWOHNHEIT $year", "ვარსკვლავი ჩვევა $year", "$year 明星习惯", "STAR HABIT $year", "HABITUDE PHARE $year"),
                        fontFamily = FrequencySerifFontFamily,
                        fontSize = 11.5.sp,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isEInk) TextPrimary else purpleAccent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        ReviewStaggeredEntrance(index = 1) {
            Text(
                text = tr(
                    language,
                    "Dein verlässlichster\nBegleiter",
                    "თქვენი ყველაზე\nსანდო ჩვევა",
                    "全年陪伴你最久的\n王牌习惯",
                    "Your Most Consistent\nCompanion",
                    "Ton habitude la plus\nrégulière"
                ),
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 29.sp,
                lineHeight = 33.sp,
                letterSpacing = (-0.8).sp,
                color = textPrimary,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }

        FrequencyReviewWaveRibbons(
            accentColor = purpleAccent,
            modifier = Modifier.padding(vertical = 12.dp),
            height = 24.dp,
            alpha = 0.40f
        )

        if (reviewData.topHabit != null) {
            val h = reviewData.topHabit
            val rawColor = parseHabitColor(h.color)
            val hColor = when {
                !isEInk -> if (!isDark && rawColor.luminance() > 0.62f) lerp(rawColor, Color(0xFF0F172A), 0.28f) else rawColor
                rawColor.luminance() > 0.62f -> Color(0xFFD97706)
                else -> lerp(rawColor, Color(0xFF0F172A), 0.18f)
            }

            ReviewStaggeredEntrance(index = 2, modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = reviewCardBg(),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.8.dp, hColor.copy(alpha = if (isEInk) 1f else 0.72f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(78.dp)
                                .background(hColor.copy(alpha = if (isEInk) 0.10f else if (isDark) 0.24f else 0.14f), CircleShape)
                                .border(2.dp, hColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = HabitIconMapping.getIcon(h.icon),
                                contentDescription = h.name,
                                tint = hColor,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = h.name,
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 22.sp,
                            letterSpacing = (-0.4).sp,
                            color = textPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = animTopCompletions.toString(),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 46.sp,
                            lineHeight = 48.sp,
                            letterSpacing = (-1.5).sp,
                            color = hColor,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = tr(
                                language,
                                "Abschlüsse in $year",
                                "დასრულება $year-ში",
                                "$year 年累计完成",
                                "completions in $year",
                                "accomplissements en $year"
                            ),
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 13.5.sp,
                            color = textSecondary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Per-habit accurate stat pills (NOT global account metrics!)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = hColor.copy(alpha = if (isEInk) 0.08f else if (isDark) 0.20f else 0.12f),
                                shape = FrequencyShapes.PillShape,
                                border = BorderStroke(1.dp, hColor.copy(alpha = if (isEInk) 0.85f else 0.35f))
                            ) {
                                Text(
                                    text = "$animTopRate% ${tr(language, "Quote", "წილი", "完成率", "Rate", "Taux")}",
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 12.5.sp,
                                    color = textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }

                            Surface(
                                color = hColor.copy(alpha = if (isEInk) 0.08f else if (isDark) 0.16f else 0.10f),
                                shape = FrequencyShapes.PillShape,
                                border = BorderStroke(1.dp, hColor.copy(alpha = if (isEInk) 0.85f else 0.30f))
                            ) {
                                Text(
                                    text = tr(language, "Stärke $animTopStrength%", "ძალა $animTopStrength%", "稳固 $animTopStrength%", "Str. $animTopStrength%", "Force $animTopStrength %"),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 12.5.sp,
                                    color = textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }

                            if (reviewData.topHabitStreak > 0) {
                                Surface(
                                    color = NormalStreakFlame.copy(alpha = if (isEInk) 0.10f else if (isDark) 0.22f else 0.14f),
                                    shape = FrequencyShapes.PillShape,
                                    border = BorderStroke(1.dp, NormalStreakFlame.copy(alpha = if (isEInk) 0.85f else 0.42f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_fire),
                                            contentDescription = null,
                                            tint = if (isEInk) Color(0xFFB45309) else NormalStreakFlame,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "${animTopStreak}d",
                                            fontFamily = FrequencyDisplayFontFamily,
                                            fontSize = 12.5.sp,
                                            color = textPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = tr(
                                language,
                                "Ein echtes Fundament deines Alltags. Diese Gewohnheit hat dich durch das gesamte Jahr getragen!",
                                "თქვენი ყოველდღიურობის ნამდვილი საძირკველი.",
                                "真正构筑起你日常生活的坚固基石。",
                                "A true pillar of your daily life. This habit carried you through the year!",
                                "Un véritable pilier de ton quotidien tout au long de l'année !"
                            ),
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 13.5.sp,
                            color = textSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 19.sp
                        )
                    }
                }
            }
        } else {
            ReviewStaggeredEntrance(index = 2, modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = reviewCardBg(),
                    shape = RoundedCornerShape(20.dp),
                    border = reviewCardBorder()
                ) {
                    Text(
                        text = tr(
                            language,
                            "Keine ausreichenden Daten für eine Star-Gewohnheit in $year.",
                            "$year-ში ვარსკვლავის ჩვევისთვის საკმარისი მონაცემები არ არის.",
                            "$year 年暂无足够的明星习惯数据。",
                            "Not enough data for a star habit in $year.",
                            "Pas assez de données pour une habitude phare en $year."
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 15.sp,
                        color = textPrimary,
                        modifier = Modifier.padding(24.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
