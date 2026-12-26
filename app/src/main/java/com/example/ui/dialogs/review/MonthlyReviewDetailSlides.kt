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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.LocalDarkMode
import com.example.data.MonthlyReviewData
import com.example.data.parseHabitColor
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.theme.*
import com.frequent.habits.R
import kotlin.math.roundToInt

@Composable
fun MonthlyReviewMVPSlide(year: Int, month: Int, language: String, reviewData: MonthlyReviewData) {
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    val textPrimary = reviewTextPrimary()
    val textSecondary = reviewTextSecondary()
    val purpleAccent = if (isEInk) TextPrimary else PrimaryViolet

    val animMvpCompletions = animatedReviewInt(reviewData.mvpCompletions, delayMs = 180, durationMs = 900)
    val animMvpStrength = animatedReviewInt(reviewData.mvpStrength, delayMs = 260, durationMs = 900)
    val animMvpStreak = animatedReviewInt(reviewData.mvpStreak, delayMs = 320, durationMs = 900)
    val animGlobalStreak = animatedReviewInt(reviewData.bestStreak, delayMs = 380, durationMs = 900)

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
                        painter = painterResource(id = R.drawable.ic_trophy),
                        contentDescription = null,
                        tint = if (isEInk) TextPrimary else purpleAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = tr(language, "GEWOHNHEITS-MVP", "ჩვევა MVP", "习惯 MVP", "HABIT MVP", "HABITUDE MVP"),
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
                    "Deine stärkste\nRoutine",
                    "თქვენი ყველაზე\nძლიერი რუტინა",
                    "你本月最稳固的\n日常习惯",
                    "Your Strongest\nRoutine",
                    "Ta routine\nla plus solide"
                ),
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 30.sp,
                lineHeight = 34.sp,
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

        if (reviewData.mvpHabit != null) {
            val h = reviewData.mvpHabit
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
                            text = animMvpCompletions.toString(),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 44.sp,
                            lineHeight = 46.sp,
                            letterSpacing = (-1.4).sp,
                            color = hColor,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = tr(
                                language,
                                "Abschlüsse im ${reviewData.monthName}",
                                "შესრულება ${reviewData.monthName}-ში",
                                "在 ${reviewData.monthName} 完成次数",
                                "completions in ${reviewData.monthName}",
                                "accomplissements en ${reviewData.monthName}"
                            ),
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 13.5.sp,
                            color = textSecondary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = hColor.copy(alpha = if (isEInk) 0.08f else if (isDark) 0.20f else 0.12f),
                                shape = FrequencyShapes.PillShape,
                                border = BorderStroke(1.dp, hColor.copy(alpha = if (isEInk) 0.85f else 0.35f))
                            ) {
                                Text(
                                    text = tr(
                                        language,
                                        "Stärke $animMvpStrength%",
                                        "ძალა $animMvpStrength%",
                                        "稳固度 $animMvpStrength%",
                                        "Strength $animMvpStrength%",
                                        "Force $animMvpStrength %"
                                    ),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 13.sp,
                                    color = textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }

                            if (reviewData.mvpStreak > 0) {
                                Surface(
                                    color = NormalStreakFlame.copy(alpha = if (isEInk) 0.10f else if (isDark) 0.22f else 0.14f),
                                    shape = FrequencyShapes.PillShape,
                                    border = BorderStroke(1.dp, NormalStreakFlame.copy(alpha = if (isEInk) 0.85f else 0.42f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_fire),
                                            contentDescription = null,
                                            tint = if (isEInk) Color(0xFFB45309) else NormalStreakFlame,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "$animMvpStreak " + tr(language, "Tage", "დღე", "天", "days", "jours"),
                                            fontFamily = FrequencyDisplayFontFamily,
                                            fontSize = 13.sp,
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
                                "Unfassbar beständig! Behalte diese Routine im nächsten Monat bei.",
                                "წარმოუდგენელი თანმიმდევრულობა! შეინარჩუნეთ ეს რუტინა.",
                                "令人惊叹的自律！下个月继续保持这份卓越。",
                                "Incredible consistency! Keep this routine strong next month.",
                                "Régularité incroyable ! Garde cette superbe routine."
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

            // Show separate note if another habit held the longest monthly streak
            val streakHabit = reviewData.bestStreakHabit
            if (streakHabit != null && streakHabit.id != h.id && reviewData.bestStreak > reviewData.mvpStreak) {
                Spacer(modifier = Modifier.height(10.dp))
                ReviewStaggeredEntrance(index = 3, modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = reviewCardBg(),
                        shape = RoundedCornerShape(16.dp),
                        border = reviewCardBorder()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_fire),
                                contentDescription = null,
                                tint = if (isEInk) Color(0xFFB45309) else NormalStreakFlame,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = tr(
                                    language,
                                    "Längste Monats-Serie: $animGlobalStreak Tage (${streakHabit.name})",
                                    "თვის გრძელი სერია: $animGlobalStreak დღე (${streakHabit.name})",
                                    "本月最长连胜：$animGlobalStreak 天（${streakHabit.name}）",
                                    "Longest monthly streak: $animGlobalStreak days (${streakHabit.name})",
                                    "Meilleure série du mois : $animGlobalStreak j (${streakHabit.name})"
                                ),
                                fontFamily = FrequencyBodyFontFamily,
                                fontSize = 13.sp,
                                color = textPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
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
                            "Noch keine ausreichenden Daten für diesen Monat.",
                            "ჩვევების მონაცემები ამ თვისთვის ჯერ არ არის ხელმისაწვდომი.",
                            "本月暂无可用的习惯数据。",
                            "No habit data available for this month yet.",
                            "Pas encore assez de données pour ce mois-ci."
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

@Composable
fun MonthlyReviewFocusSlide(year: Int, month: Int, language: String, reviewData: MonthlyReviewData) {
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    val textPrimary = reviewTextPrimary()
    val textSecondary = reviewTextSecondary()
    val amberAccent = if (isEInk) Color(0xFFD97706) else Color(0xFFF59E0B)

    val expected = reviewData.focusExpected.coerceAtLeast(1)
    val rawProgress = (reviewData.focusCompletions.toFloat() / expected.toFloat()).coerceIn(0f, 1f)
    val animProgress = animatedReviewFloat(rawProgress, delayMs = 260, durationMs = 1000)
    val animPct = animatedReviewInt((rawProgress * 100f).roundToInt(), delayMs = 240, durationMs = 950)
    val animFocusComp = animatedReviewInt(reviewData.focusCompletions, delayMs = 200, durationMs = 900)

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
                color = if (isEInk) AppCard else amberAccent.copy(alpha = if (isDark) 0.16f else 0.12f),
                shape = FrequencyShapes.PillShape,
                border = BorderStroke(1.dp, if (isEInk) Color(0xFF111115) else amberAccent.copy(alpha = 0.42f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_target),
                        contentDescription = null,
                        tint = if (isEInk) TextPrimary else amberAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = tr(language, "FOKUS-BEREICH", "ფოკუსის ზონა", "重点提升区", "FOCUS AREA", "AXE D'EFFORT"),
                        fontFamily = FrequencySerifFontFamily,
                        fontSize = 11.5.sp,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isEInk) TextPrimary else amberAccent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        ReviewStaggeredEntrance(index = 1) {
            Text(
                text = tr(
                    language,
                    "Dein größtes\nPotenzial",
                    "თქვენი მთავარი\nპოტენციალი",
                    "最具潜力的\n提升空间",
                    "Your Biggest\nOpportunity",
                    "Ton plus grand\npotentiel"
                ),
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 30.sp,
                lineHeight = 34.sp,
                letterSpacing = (-0.8).sp,
                color = textPrimary,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }

        FrequencyReviewWaveRibbons(
            accentColor = amberAccent,
            modifier = Modifier.padding(vertical = 12.dp),
            height = 24.dp,
            alpha = 0.40f
        )

        if (reviewData.focusHabit != null) {
            val h = reviewData.focusHabit

            ReviewStaggeredEntrance(index = 2, modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = reviewCardBg(),
                    shape = RoundedCornerShape(24.dp),
                    border = reviewCardBorder(amberAccent)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(78.dp)
                                .background(amberAccent.copy(alpha = if (isEInk) 0.10f else if (isDark) 0.22f else 0.12f), CircleShape)
                                .border(2.dp, amberAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = HabitIconMapping.getIcon(h.icon),
                                contentDescription = h.name,
                                tint = amberAccent,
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

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "$animPct%",
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 44.sp,
                            lineHeight = 46.sp,
                            letterSpacing = (-1.4).sp,
                            color = if (isEInk || !isDark) Color(0xFFB45309) else Color(0xFFFCD34D),
                            fontWeight = FontWeight.ExtraBold
                        )

                        Text(
                            text = tr(
                                language,
                                "$animFocusComp von ${reviewData.focusExpected} Einheiten erledigt",
                                "$animFocusComp / ${reviewData.focusExpected} ერთეული",
                                "已完成 $animFocusComp / ${reviewData.focusExpected} 个目标",
                                "$animFocusComp of ${reviewData.focusExpected} units completed",
                                "$animFocusComp sur ${reviewData.focusExpected} unités"
                            ),
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 13.5.sp,
                            color = textSecondary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        LinearProgressIndicator(
                            progress = { animProgress },
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .height(9.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = amberAccent,
                            trackColor = if (isEInk) ProgressTrack else if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFE2E8F0)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = tr(
                                language,
                                "Nimm dir für den nächsten Monat kleine Schritte vor – zum Beispiel direkt als ersten Punkt am Tag.",
                                "დაგეგმეთ მცირე ნაბიჯები მომდევნო თვისთვის — მაგალითად, დღის პირველ საქმედ.",
                                "下个月试着从更小的目标开始——例如安排在每天的第一件事。",
                                "Try smaller steps next month—for example, scheduling this habit first thing in the day.",
                                "Vise de petits pas le mois prochain, par exemple dès le début de ta journée."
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
                    shape = RoundedCornerShape(22.dp),
                    border = reviewCardBorder(if (isEInk) Color(0xFF047857) else SuccessGreen)
                ) {
                    Text(
                        text = if (reviewData.totalCompletions > 0) {
                            tr(
                                language,
                                "Du liegst bei allen deinen Gewohnheiten voll im Plan! Weiter so!",
                                "თქვენი ყველა ჩვევა სრულად გეგმაშია! ასე გააგრძელეთ!",
                                "你的所有习惯都在完美推进中！太棒了！",
                                "You are hitting your targets across all your habits! Great job!",
                                "Tu atteins tes objectifs sur toutes tes habitudes ! Bravo !"
                            )
                        } else {
                            tr(
                                language,
                                "Noch keine abgeschlossenen Einheiten in diesem Monat – jeder kleine Start zählt!",
                                "ამ თვეში დასრულებები ჯერ არ არის — ყოველი პატარა ნაბიჯი მნიშვნელოვანია!",
                                "本月暂无记录的完成次——每一个微小的开始都算数！",
                                "No completions recorded this month yet—every small start counts!",
                                "Aucune réussite enregistrée ce mois-ci — chaque petit départ compte !"
                            )
                        },
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = textPrimary,
                        modifier = Modifier.padding(26.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
