package com.example.ui.dialogs.review

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.LocalDarkMode
import com.example.data.MonthlyReviewData
import com.example.tr
import com.example.ui.theme.*
import com.frequent.habits.R
import java.util.Locale

@Composable
fun MonthlyReviewCoverSlide(year: Int, month: Int, language: String, reviewData: MonthlyReviewData) {
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    val textPrimary = reviewTextPrimary()
    val textSecondary = reviewTextSecondary()
    val accentTint = if (isEInk) Color(0xFF5B21B6) else PrimaryViolet
    val animCompletions = animatedReviewInt(reviewData.totalCompletions, delayMs = 200, durationMs = 950)
    val animSuccessRate = animatedReviewInt(reviewData.successRate, delayMs = 280, durationMs = 950)
    val animActiveDays = animatedReviewInt(reviewData.activeDaysCount, delayMs = 340, durationMs = 900)

    val loc = when (language) {
        "de" -> Locale.GERMANY
        "fr" -> Locale.FRANCE
        "ka" -> Locale.forLanguageTag("ka")
        "zh" -> Locale.SIMPLIFIED_CHINESE
        "ru" -> Locale.forLanguageTag("ru")
        else -> Locale.US
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 6.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Editorial Emblem
        ReviewStaggeredEntrance(index = 0) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .background(
                        accentTint.copy(alpha = if (isEInk) 0.10f else if (isDark) 0.22f else 0.14f),
                        CircleShape
                    )
                    .border(
                        1.5.dp,
                        accentTint.copy(alpha = if (isEInk) 0.78f else 0.55f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_calendar),
                    contentDescription = "Calendar",
                    tint = if (isEInk || !isDark) accentTint else Color.White,
                    modifier = Modifier.size(46.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Serif Kicker Pill
        ReviewStaggeredEntrance(index = 1) {
            Surface(
                color = accentTint.copy(alpha = if (isEInk) 0.08f else if (isDark) 0.22f else 0.10f),
                shape = FrequencyShapes.PillShape,
                border = reviewCardBorder(accentTint)
            ) {
                Text(
                    text = "${reviewData.monthName.uppercase(loc)} $year",
                    fontFamily = FrequencySerifFontFamily,
                    fontSize = 12.sp,
                    letterSpacing = 1.6.sp,
                    color = if (isEInk || !isDark) accentTint else Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Display Headline
        ReviewStaggeredEntrance(index = 2) {
            Text(
                text = tr(
                    language,
                    "Dein Monats-\nrückblick",
                    "თქვენი თვის\nმიმოხილვა",
                    "你的月度\n频率回顾",
                    "Your Monthly\nReview",
                    "Ton bilan\nmensuel"
                ),
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 36.sp,
                lineHeight = 40.sp,
                letterSpacing = (-1.0).sp,
                color = textPrimary,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }

        FrequencyReviewWaveRibbons(
            accentColor = accentTint,
            modifier = Modifier.padding(vertical = 12.dp),
            height = 24.dp,
            alpha = 0.42f
        )

        ReviewStaggeredEntrance(index = 3) {
            Text(
                text = tr(
                    language,
                    "Deine Routine, deine Gewohnheiten und dein Fortschritt im ${reviewData.monthName}.",
                    "თქვენი რუტინა, ჩვევები და პროგრესი ${reviewData.monthName}-ში.",
                    "在 ${reviewData.monthName} 中你的日常、习惯与成长轨迹。",
                    "Your routine, your habits, and your progress in ${reviewData.monthName}.",
                    "Ta routine, tes habitudes et tes progrès en ${reviewData.monthName}."
                ),
                fontFamily = FrequencyBodyFontFamily,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        if (reviewData.totalCompletions > 0 || reviewData.successRate > 0) {
            Spacer(modifier = Modifier.height(26.dp))
            ReviewStaggeredEntrance(index = 4, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CoverHeroStatTile(
                        value = animCompletions.toString(),
                        label = tr(language, "Abschlüsse", "შესრულდა", "完成次数", "Done", "Accomplis"),
                        accentColor = accentTint,
                        modifier = Modifier.weight(1f)
                    )
                    CoverHeroStatTile(
                        value = "$animSuccessRate%",
                        label = tr(language, "Quote", "წილი", "成功率", "Rate", "Taux"),
                        accentColor = if (isEInk) Color(0xFF047857) else SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                    CoverHeroStatTile(
                        value = animActiveDays.toString(),
                        label = tr(language, "Aktive Tage", "აქტ. დღე", "活跃天", "Active Days", "Jours actifs"),
                        accentColor = if (isEInk) Color(0xFF1D4ED8) else Color(0xFF38BDF8),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
internal fun CoverHeroStatTile(
    value: String,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val isEInk = LocalEInkMode.current
    val textPrimary = reviewTextPrimary()
    val textSecondary = reviewTextSecondary()
    Surface(
        modifier = modifier,
        color = reviewCardBg(),
        shape = RoundedCornerShape(18.dp),
        border = reviewCardBorder(if (isEInk) accentColor else null)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                color = textPrimary,
                maxLines = 1
            )
            Text(
                text = label,
                fontFamily = FrequencyBodyFontFamily,
                fontSize = 11.5.sp,
                color = textSecondary,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun MonthlyReviewVolumeSlide(year: Int, month: Int, language: String, reviewData: MonthlyReviewData) {
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    val textPrimary = reviewTextPrimary()
    val textSecondary = reviewTextSecondary()
    val greenAccent = if (isEInk) Color(0xFF047857) else SuccessGreen
    val violetAccent = if (isEInk) Color(0xFF6D28D9) else PrimaryViolet
    val blueAccent = if (isEInk) Color(0xFF1D4ED8) else Color(0xFF3B82F6)

    val animCompletions = animatedReviewInt(reviewData.totalCompletions, delayMs = 80, durationMs = 950)
    val animGrowth = animatedReviewInt(reviewData.growthPercentage, delayMs = 200, durationMs = 900)
    val animSuccessRate = animatedReviewInt(reviewData.successRate, delayMs = 180, durationMs = 900)
    val animActiveDays = animatedReviewInt(reviewData.activeDaysCount, delayMs = 240, durationMs = 900)
    val animActivePct = animatedReviewInt(reviewData.activeDaysPercentage, delayMs = 280, durationMs = 900)
    val animCheckIns = animatedReviewInt(reviewData.totalCheckIns, delayMs = 280, durationMs = 900)
    val animRestDays = animatedReviewInt(reviewData.restDaysCount, delayMs = 320, durationMs = 850)
    val animStartScore = animatedReviewInt(reviewData.startScore, delayMs = 340, durationMs = 850)
    val animEndScore = animatedReviewInt(reviewData.endScore, delayMs = 380, durationMs = 950)
    val animScoreDelta = animatedReviewInt(reviewData.scoreDelta, delayMs = 420, durationMs = 900)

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
                    "DEIN EINSATZ",
                    "თქვენი თავდადება",
                    "全情投入",
                    "YOUR DEDICATION",
                    "TON ENGAGEMENT"
                ),
                fontFamily = FrequencySerifFontFamily,
                fontSize = 11.5.sp,
                letterSpacing = 1.6.sp,
                fontWeight = FontWeight.Bold,
                color = if (isEInk || !isDark) greenAccent else Color(0xFF34D399)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Hero Big Number
        ReviewStaggeredEntrance(index = 1) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = animCompletions.toString(),
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 48.sp,
                    lineHeight = 50.sp,
                    letterSpacing = (-1.5).sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textPrimary
                )
                Text(
                    text = tr(
                        language,
                        "Abschlüsse im ${reviewData.monthName}",
                        "დასრულება ${reviewData.monthName}-ში",
                        "${reviewData.monthName} 累计完成",
                        "completions in ${reviewData.monthName}",
                        "accomplissements en ${reviewData.monthName}"
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    fontSize = 14.sp,
                    color = textSecondary
                )
                if (reviewData.prevMonthCompletions > 0) {
                    val sign = if (reviewData.growthPercentage >= 0) "+" else ""
                    val deltaTint = when {
                        isEInk -> textPrimary
                        reviewData.growthPercentage >= 0 -> Color(0xFF10B981)
                        else -> Color(0xFFEF4444)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = if (isEInk) AppCard else deltaTint.copy(alpha = if (isDark) 0.18f else 0.12f),
                        shape = FrequencyShapes.PillShape,
                        border = BorderStroke(1.dp, if (isEInk) Color(0xFF111115) else deltaTint.copy(alpha = 0.42f))
                    ) {
                        Text(
                            text = tr(
                                language,
                                "$sign$animGrowth% vs. Vormonat (${reviewData.prevMonthCompletions})",
                                "$sign$animGrowth% წინა თვესთან (${reviewData.prevMonthCompletions})",
                                "较上月 $sign$animGrowth%（${reviewData.prevMonthCompletions}）",
                                "$sign$animGrowth% vs. last month (${reviewData.prevMonthCompletions})",
                                "$sign$animGrowth % vs. mois préc. (${reviewData.prevMonthCompletions})"
                            ),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = deltaTint,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2-Column Compact KPI Grid
        ReviewStaggeredEntrance(index = 2, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReviewKpiMetricCard(
                    iconRes = R.drawable.ic_fire,
                    iconTint = if (isEInk) Color(0xFF047857) else Color(0xFF34D399),
                    value = "$animSuccessRate%",
                    label = tr(language, "Erfolgsquote", "წარმატება", "成功率", "Success Rate", "Réussite"),
                    subtext = tr(
                        language,
                        "$animActiveDays aktiv ($animActivePct%)",
                        "$animActiveDays აქტ. ($animActivePct%)",
                        "活跃 $animActiveDays 天 ($animActivePct%)",
                        "$animActiveDays active ($animActivePct%)",
                        "$animActiveDays j ($animActivePct %)"
                    ),
                    modifier = Modifier.weight(1f)
                )
                ReviewKpiMetricCard(
                    iconRes = R.drawable.ic_task,
                    iconTint = if (isEInk) Color(0xFF1D4ED8) else Color(0xFF60A5FA),
                    value = animCheckIns.toString(),
                    label = tr(language, "Check-ins", "ჩექინები", "打卡次数", "Check-ins", "Check-ins"),
                    subtext = if (reviewData.restDaysCount > 0) {
                        tr(
                            language,
                            "$animRestDays Ruhetage",
                            "$animRestDays დასვენება",
                            "$animRestDays 个休息日",
                            "$animRestDays rest days",
                            "$animRestDays j de repos"
                        )
                    } else {
                        tr(
                            language,
                            "${reviewData.perfectDaysCount} perfekte Tage",
                            "${reviewData.perfectDaysCount} იდ. დღე",
                            "${reviewData.perfectDaysCount} 完美日",
                            "${reviewData.perfectDaysCount} perfect days",
                            "${reviewData.perfectDaysCount} j parfaits"
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Account Score Card
        ReviewStaggeredEntrance(index = 3, modifier = Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = reviewCardBg(),
                shape = RoundedCornerShape(18.dp),
                border = reviewCardBorder()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                greenAccent.copy(alpha = if (isEInk) 0.10f else if (isDark) 0.22f else 0.12f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Account Score",
                            tint = greenAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(language, "Account-Stärke", "ანგარიშის სიძლიერე", "账号稳固度", "Account Strength", "Force du compte"),
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                        Text(
                            text = "$animStartScore  →  $animEndScore",
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 20.sp,
                            letterSpacing = (-0.4).sp,
                            color = textPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    val sign = if (reviewData.scoreDelta >= 0) "+" else ""
                    val deltaColor = when {
                        isEInk -> textPrimary
                        reviewData.scoreDelta >= 0 -> Color(0xFF10B981)
                        else -> Color(0xFFEF4444)
                    }
                    Surface(
                        color = if (isEInk) AppCard else deltaColor.copy(alpha = if (isDark) 0.18f else 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (isEInk) Color(0xFF111115) else deltaColor.copy(alpha = 0.42f))
                    ) {
                        Text(
                            text = "$sign$animScoreDelta",
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = deltaColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // Weekday Frequency Rhythm Chart
        if (reviewData.weekdayBreakdown.any { it > 0 }) {
            Spacer(modifier = Modifier.height(10.dp))
            val peakIdx = reviewData.weekdayBreakdown.indices.maxByOrNull { reviewData.weekdayBreakdown[it] } ?: 0
            ReviewStaggeredEntrance(index = 4, modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = reviewCardBg(),
                    shape = RoundedCornerShape(18.dp),
                    border = reviewCardBorder()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr(language, "Wochenrhythmus", "კვირის რიტმი", "周度节律", "Weekly Rhythm", "Rythme hebdo"),
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = reviewData.bestDayOfWeekName,
                                fontFamily = FrequencySerifFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isEInk || !isDark) violetAccent else Color(0xFFA78BFA)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        FrequencyMiniRhythmChart(
                            values = reviewData.weekdayBreakdown,
                            labels = localizedShortWeekdays(language),
                            accentColor = blueAccent,
                            highlightIndex = peakIdx,
                            barMaxHeight = 56.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ReviewKpiMetricCard(
    iconRes: Int,
    iconTint: Color,
    value: String,
    label: String,
    subtext: String,
    modifier: Modifier = Modifier
) {
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    val textPrimary = reviewTextPrimary()
    val textSecondary = reviewTextSecondary()

    Surface(
        modifier = modifier,
        color = reviewCardBg(),
        shape = RoundedCornerShape(18.dp),
        border = reviewCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(
                        iconTint.copy(alpha = if (isEInk) 0.10f else if (isDark) 0.22f else 0.12f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = value,
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.6).sp,
                color = textPrimary,
                maxLines = 1
            )
            Text(
                text = label,
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary,
                maxLines = 1
            )
            Text(
                text = subtext,
                fontFamily = FrequencyBodyFontFamily,
                fontSize = 11.5.sp,
                color = textSecondary,
                maxLines = 1
            )
        }
    }
}
