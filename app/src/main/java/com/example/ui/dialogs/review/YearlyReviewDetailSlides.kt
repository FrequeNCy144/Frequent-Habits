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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.LocalDarkMode
import com.example.data.YearlyReviewData
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.theme.*
import com.frequent.habits.R
import kotlin.math.roundToInt

@Composable
fun YearlyReviewGrowthSlide(year: Int, language: String, reviewData: YearlyReviewData) {
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    val textPrimary = reviewTextPrimary()
    val textSecondary = reviewTextSecondary()
    val greenAccent = if (isEInk) Color(0xFF047857) else SuccessGreen
    val amberAccent = if (isEInk) Color(0xFFD97706) else Color(0xFFF59E0B)

    val hasClimber = reviewData.growthHabit != null && reviewData.growthDelta > 0
    val hasFocus = reviewData.focusHabit != null

    val animGrowthDelta = animatedReviewInt(reviewData.growthDelta, delayMs = 200, durationMs = 950)
    val animGrowthComps = animatedReviewInt(reviewData.growthHabitCompletions, delayMs = 260, durationMs = 900)

    val focusExp = reviewData.focusExpected.coerceAtLeast(1)
    val rawFocusProg = (reviewData.focusCompletions.toFloat() / focusExp.toFloat()).coerceIn(0f, 1f)
    val animFocusProg = animatedReviewFloat(rawFocusProg, delayMs = 300, durationMs = 1000)
    val animFocusPct = animatedReviewInt((rawFocusProg * 100f).roundToInt(), delayMs = 280, durationMs = 950)
    val animFocusComps = animatedReviewInt(reviewData.focusCompletions, delayMs = 260, durationMs = 900)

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
                color = if (isEInk) AppCard else greenAccent.copy(alpha = if (isDark) 0.16f else 0.12f),
                shape = FrequencyShapes.PillShape,
                border = BorderStroke(1.dp, if (isEInk) Color(0xFF111115) else greenAccent.copy(alpha = 0.42f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_trending_up),
                        contentDescription = null,
                        tint = if (isEInk) TextPrimary else greenAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = tr(language, "WACHSTUM & FOKUS", "ზრდა და ფოკუსი", "成长与聚焦", "GROWTH & FOCUS", "PROGRÈS & AXE"),
                        fontFamily = FrequencySerifFontFamily,
                        fontSize = 11.5.sp,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isEInk) TextPrimary else greenAccent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        ReviewStaggeredEntrance(index = 1) {
            Text(
                text = tr(
                    language,
                    "Dein Aufstieg\nin $year",
                    "თქვენი პროგრესი\n$year-ში",
                    "$year 年的\n突破与焦点",
                    "Your Climb\nin $year",
                    "Ta progression\nen $year"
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
            accentColor = greenAccent,
            modifier = Modifier.padding(vertical = 12.dp),
            height = 24.dp,
            alpha = 0.40f
        )

        if (hasClimber) {
            val climber = reviewData.growthHabit!!
            ReviewStaggeredEntrance(index = 2, modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = reviewCardBg(),
                    shape = RoundedCornerShape(22.dp),
                    border = reviewCardBorder(greenAccent)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(greenAccent.copy(alpha = if (isEInk) 0.10f else if (isDark) 0.22f else 0.12f), CircleShape)
                                    .border(1.5.dp, greenAccent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = HabitIconMapping.getIcon(climber.icon),
                                    contentDescription = climber.name,
                                    tint = greenAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr(language, "GRÖSSTER AUFSTEIGER", "ყველაზე დიდი ზრდა", "年度最大进步", "BIGGEST CLIMBER", "PLUS FORTE HAUSSE"),
                                    fontFamily = FrequencySerifFontFamily,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.sp,
                                    color = if (isEInk || !isDark) greenAccent else Color(0xFF34D399),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = climber.name,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 19.sp,
                                    color = textPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "+$animGrowthDelta%",
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 26.sp,
                                letterSpacing = (-0.8).sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isEInk || !isDark) greenAccent else Color(0xFF34D399)
                            )
                        }
                        Text(
                            text = tr(
                                language,
                                "Stärke-Zuwachs in $year bei $animGrowthComps Abschlüssen.",
                                "ძალის ზრდა $year-ში $animGrowthComps შესრულებით.",
                                "$year 年稳固度跃升，共完成 $animGrowthComps 次。",
                                "Strength gained in $year across $animGrowthComps completions.",
                                "Force gagnée en $year sur $animGrowthComps accomplissements."
                            ),
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 13.sp,
                            color = textSecondary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (hasFocus) {
            val focus = reviewData.focusHabit!!
            ReviewStaggeredEntrance(index = 3, modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = reviewCardBg(),
                    shape = RoundedCornerShape(22.dp),
                    border = reviewCardBorder(amberAccent)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(amberAccent.copy(alpha = if (isEInk) 0.10f else if (isDark) 0.22f else 0.12f), CircleShape)
                                    .border(1.5.dp, amberAccent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = HabitIconMapping.getIcon(focus.icon),
                                    contentDescription = focus.name,
                                    tint = amberAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr(language, "FOKUS FÜR ${year + 1}", "ფოკუსი ${year + 1}", "${year + 1} 年度焦点", "FOCUS FOR ${year + 1}", "AXE POUR ${year + 1}"),
                                    fontFamily = FrequencySerifFontFamily,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.sp,
                                    color = if (isEInk || !isDark) Color(0xFFB45309) else Color(0xFFFCD34D),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = focus.name,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 19.sp,
                                    color = textPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "$animFocusPct%",
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 24.sp,
                                letterSpacing = (-0.6).sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isEInk || !isDark) Color(0xFFB45309) else Color(0xFFFCD34D)
                            )
                        }

                        LinearProgressIndicator(
                            progress = { animFocusProg },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = amberAccent,
                            trackColor = if (isEInk) ProgressTrack else if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFE2E8F0)
                        )

                        Text(
                            text = tr(
                                language,
                                "$animFocusComps von ${reviewData.focusExpected} Einheiten in $year erreicht.",
                                "$animFocusComps / ${reviewData.focusExpected} ერთეული $year-ში.",
                                "$year 年已完成 $animFocusComps / ${reviewData.focusExpected} 个目标。",
                                "$animFocusComps of ${reviewData.focusExpected} units reached in $year.",
                                "$animFocusComps sur ${reviewData.focusExpected} unités atteintes en $year."
                            ),
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 13.sp,
                            color = textSecondary
                        )
                    }
                }
            }
        }

        if (!hasClimber && !hasFocus) {
            ReviewStaggeredEntrance(index = 2, modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = reviewCardBg(),
                    shape = RoundedCornerShape(22.dp),
                    border = reviewCardBorder()
                ) {
                    Text(
                        text = tr(
                            language,
                            "Alle Gewohnheiten wurden in $year gleichmäßig gepflegt! Weiter so im neuen Jahr!",
                            "$year-ში ყველა ჩვევა თანაბრად ვითარდებოდა! ასე გააგრძელეთ ახალ წელს!",
                            "$year 年所有习惯推进平稳均衡！新的一年继续保持！",
                            "All habits were developed consistently throughout $year! Keep it up next year!",
                            "Toutes tes habitudes ont progressé de manière constante en $year ! Continue ainsi !"
                        ),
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

@Composable
fun YearlyReviewPeakMomentsSlide(year: Int, language: String, reviewData: YearlyReviewData) {
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    val textPrimary = reviewTextPrimary()
    val textSecondary = reviewTextSecondary()
    val cyanAccent = if (isEInk) Color(0xFF0E7490) else Color(0xFF06B6D4)
    val indigoAccent = if (isEInk) Color(0xFF4338CA) else Color(0xFF6366F1)
    val flameAccent = if (isEInk) Color(0xFFB45309) else NormalStreakFlame

    val animBestMonth = animatedReviewInt(reviewData.bestMonthCompletions, delayMs = 160, durationMs = 900)
    val animBestWeekday = animatedReviewInt(reviewData.bestDayOfWeekCompletions, delayMs = 220, durationMs = 900)
    val animLongestStreak = animatedReviewInt(reviewData.longestStreak, delayMs = 280, durationMs = 950)
    val animBestDayCount = animatedReviewInt(reviewData.bestDayCompletions, delayMs = 340, durationMs = 850)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 4.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ReviewStaggeredEntrance(index = 0) {
            Text(
                text = tr(
                    language,
                    "HÖHEPUNKTE & RHYTHMUS",
                    "პიკის მომენტები",
                    "高光时刻与节律",
                    "PEAKS & RHYTHM",
                    "TEMPS FORTS"
                ),
                fontFamily = FrequencySerifFontFamily,
                fontSize = 11.5.sp,
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isEInk || !isDark) cyanAccent else Color(0xFF22D3EE)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        ReviewStaggeredEntrance(index = 1) {
            Text(
                text = tr(
                    language,
                    "Dein Takt in $year",
                    "თქვენი რიტმი $year-ში",
                    "$year 年度节奏",
                    "Your Tempo in $year",
                    "Ton rythme en $year"
                ),
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 28.sp,
                letterSpacing = (-0.7).sp,
                color = textPrimary,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 12-Month Frequency Rhythm Bar Chart
        if (reviewData.monthlyBreakdown.any { it > 0 }) {
            val peakMonthIdx = reviewData.monthlyBreakdown.indices.maxByOrNull { reviewData.monthlyBreakdown[it] } ?: 0
            ReviewStaggeredEntrance(index = 2, modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = reviewCardBg(),
                    shape = RoundedCornerShape(20.dp),
                    border = reviewCardBorder(cyanAccent)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = tr(language, "Stärkster Monat", "საუკეთესო თვე", "最佳月份", "Peak Month", "Meilleur mois"),
                                    fontFamily = FrequencyBodyFontFamily,
                                    fontSize = 11.5.sp,
                                    color = textSecondary
                                )
                                Text(
                                    text = reviewData.bestMonthName,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = textPrimary
                                )
                            }
                            Text(
                                text = "$animBestMonth×",
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isEInk || !isDark) cyanAccent else Color(0xFF22D3EE)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        FrequencyMiniRhythmChart(
                            values = reviewData.monthlyBreakdown,
                            labels = localizedShortMonths(language),
                            accentColor = cyanAccent,
                            highlightIndex = peakMonthIdx,
                            barMaxHeight = 64.dp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // 2-Column Highlight Cards: Best Weekday & Best Single Day
        ReviewStaggeredEntrance(index = 3, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReviewKpiMetricCard(
                    iconRes = R.drawable.ic_calendar,
                    iconTint = if (isEInk || !isDark) indigoAccent else Color(0xFF818CF8),
                    value = reviewData.bestDayOfWeekName,
                    label = tr(language, "Stärkster Tag", "საუკეთესო დღე", "最佳星期", "Power Weekday", "Meilleur jour"),
                    subtext = tr(
                        language,
                        "$animBestWeekday Abschlüsse",
                        "$animBestWeekday შესრულება",
                        "$animBestWeekday 次完成",
                        "$animBestWeekday completions",
                        "$animBestWeekday réussites"
                    ),
                    modifier = Modifier.weight(1f)
                )

                val peakDateText = if (reviewData.bestDayDateStr != null) {
                    formatReviewShortDate(reviewData.bestDayDateStr, language)
                } else "—"
                ReviewKpiMetricCard(
                    iconRes = R.drawable.ic_bolt,
                    iconTint = if (isEInk || !isDark) Color(0xFFB45309) else Color(0xFFFBBF24),
                    value = if (reviewData.bestDayCompletions > 0) "${animBestDayCount}×" else "—",
                    label = tr(language, "Spitzentag", "პიკის დღე", "最佳单日", "Peak Day", "Jour record"),
                    subtext = peakDateText,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Longest Streak Card
        ReviewStaggeredEntrance(index = 4, modifier = Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = reviewCardBg(),
                shape = RoundedCornerShape(18.dp),
                border = reviewCardBorder(if (reviewData.longestStreak > 0) flameAccent else null)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                flameAccent.copy(alpha = if (isEInk) 0.10f else if (isDark) 0.24f else 0.14f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_fire),
                            contentDescription = "Longest Streak",
                            tint = flameAccent,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(language, "Längste Serie in $year", "ყველაზე გრძელი სერია $year-ში", "$year 年最长连胜", "Longest Streak in $year", "Plus longue série en $year"),
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                        val streakHabitName = reviewData.longestStreakHabit?.name.orEmpty()
                        if (streakHabitName.isNotEmpty()) {
                            Text(
                                text = streakHabitName,
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 16.sp,
                                color = textPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = animLongestStreak.toString(),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 26.sp,
                            letterSpacing = (-0.8).sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = flameAccent
                        )
                        Text(
                            text = tr(language, "Tage", "დღე", "天", "days", "jours"),
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 11.sp,
                            color = textSecondary
                        )
                    }
                }
            }
        }
    }
}
