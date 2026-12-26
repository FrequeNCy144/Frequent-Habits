package com.example.ui.dialogs.review

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.data.YearlyReviewData
import com.example.tr
import com.example.ui.theme.*
import com.frequent.habits.R

@Composable
fun YearlyReviewCoverSlide(year: Int, language: String, reviewData: YearlyReviewData) {
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    val textPrimary = reviewTextPrimary()
    val textSecondary = reviewTextSecondary()
    val accentTint = if (isEInk) Color(0xFF5B21B6) else PrimaryViolet
    val goldColor = when {
        isEInk -> Color(0xFFB45309)
        !isDark -> Color(0xFFD97706)
        else -> Color(0xFFFBBF24)
    }

    val animCompletions = animatedReviewInt(reviewData.totalCompletions, delayMs = 200, durationMs = 1000)
    val animActiveDays = animatedReviewInt(reviewData.activeDaysCount, delayMs = 280, durationMs = 950)
    val animSuccessRate = animatedReviewInt(reviewData.successRate, delayMs = 340, durationMs = 950)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 6.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ReviewStaggeredEntrance(index = 0) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .background(
                        goldColor.copy(alpha = if (isEInk) 0.10f else if (isDark) 0.20f else 0.12f),
                        CircleShape
                    )
                    .border(
                        1.5.dp,
                        goldColor.copy(alpha = if (isEInk) 0.78f else 0.58f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_sparkle),
                    contentDescription = "Year Review",
                    tint = goldColor,
                    modifier = Modifier.size(46.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        ReviewStaggeredEntrance(index = 1) {
            Surface(
                color = accentTint.copy(alpha = if (isEInk) 0.08f else if (isDark) 0.22f else 0.10f),
                shape = FrequencyShapes.PillShape,
                border = reviewCardBorder(accentTint)
            ) {
                Text(
                    text = tr(
                        language,
                        "DEIN JAHRESRÜCKBLICK",
                        "წლის შეჯამება",
                        "年度频率回顾",
                        "YOUR YEAR IN REVIEW",
                        "TON BILAN ANNUEL"
                    ),
                    fontFamily = FrequencySerifFontFamily,
                    fontSize = 11.5.sp,
                    letterSpacing = 1.6.sp,
                    color = if (isEInk || !isDark) accentTint else Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Giant Editorial Year Numeral
        ReviewStaggeredEntrance(index = 2) {
            Text(
                text = year.toString(),
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 58.sp,
                lineHeight = 60.sp,
                letterSpacing = (-2.0).sp,
                color = textPrimary,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }

        FrequencyReviewWaveRibbons(
            accentColor = goldColor,
            modifier = Modifier.padding(vertical = 10.dp),
            height = 24.dp,
            alpha = 0.42f
        )

        ReviewStaggeredEntrance(index = 3) {
            Text(
                text = tr(
                    language,
                    "Ein Jahr voller Gewohnheiten, Erfolge und persönlichem Wachstum.",
                    "ჩვევების, მიღწევებისა და პიროვნული ზრდის წელიწადი.",
                    "充满自律、成就与个人成长的一年。",
                    "A year of habits, achievements, and personal growth.",
                    "Une année d'habitudes, de réussites et de progrès personnels."
                ),
                fontFamily = FrequencyBodyFontFamily,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 14.dp)
            )
        }

        if (reviewData.totalCompletions > 0 || reviewData.activeDaysCount > 0) {
            Spacer(modifier = Modifier.height(26.dp))
            ReviewStaggeredEntrance(index = 4, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CoverHeroStatTile(
                        value = animCompletions.toString(),
                        label = tr(language, "Abschlüsse", "შესრულდა", "完成次数", "Done", "Accomplis"),
                        accentColor = goldColor,
                        modifier = Modifier.weight(1f)
                    )
                    CoverHeroStatTile(
                        value = animActiveDays.toString(),
                        label = tr(language, "Aktive Tage", "აქტ. დღე", "活跃天", "Active Days", "Jours actifs"),
                        accentColor = if (isEInk) Color(0xFF047857) else SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                    CoverHeroStatTile(
                        value = "$animSuccessRate%",
                        label = tr(language, "Quote", "წილი", "成功率", "Rate", "Taux"),
                        accentColor = accentTint,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun YearlyReviewVolumeSlide(year: Int, language: String, reviewData: YearlyReviewData) {
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    val textPrimary = reviewTextPrimary()
    val textSecondary = reviewTextSecondary()
    val greenAccent = if (isEInk) Color(0xFF047857) else SuccessGreen

    val animCompletions = animatedReviewInt(reviewData.totalCompletions, delayMs = 80, durationMs = 1000)
    val animGrowth = animatedReviewInt(reviewData.growthPercentage, delayMs = 200, durationMs = 950)
    val animSuccessRate = animatedReviewInt(reviewData.successRate, delayMs = 180, durationMs = 950)
    val animCheckIns = animatedReviewInt(reviewData.totalCheckIns, delayMs = 220, durationMs = 950)
    val animActiveDays = animatedReviewInt(reviewData.activeDaysCount, delayMs = 260, durationMs = 950)
    val animActivePct = animatedReviewInt(reviewData.activeDaysPercentage, delayMs = 300, durationMs = 950)
    val animPerfectDays = animatedReviewInt(reviewData.perfectDaysCount, delayMs = 320, durationMs = 950)
    val animRestDays = animatedReviewInt(reviewData.restDaysCount, delayMs = 360, durationMs = 900)
    val animStartScore = animatedReviewInt(reviewData.startScore, delayMs = 380, durationMs = 900)
    val animEndScore = animatedReviewInt(reviewData.endScore, delayMs = 420, durationMs = 950)
    val animScoreDelta = animatedReviewInt(reviewData.scoreDelta, delayMs = 440, durationMs = 950)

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
                    "DEIN EINSATZ $year",
                    "თავდადება $year",
                    "$year 全情投入",
                    "YOUR $year DEDICATION",
                    "TON ENGAGEMENT $year"
                ),
                fontFamily = FrequencySerifFontFamily,
                fontSize = 11.5.sp,
                letterSpacing = 1.6.sp,
                fontWeight = FontWeight.Bold,
                color = if (isEInk || !isDark) greenAccent else Color(0xFF34D399)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        ReviewStaggeredEntrance(index = 1) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = animCompletions.toString(),
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 50.sp,
                    lineHeight = 52.sp,
                    letterSpacing = (-1.6).sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textPrimary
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
                    fontSize = 14.sp,
                    color = textSecondary
                )
                if (reviewData.prevYearCompletions > 0) {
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
                                "$sign$animGrowth% vs. ${year - 1} (${reviewData.prevYearCompletions})",
                                "$sign$animGrowth% vs. ${year - 1} (${reviewData.prevYearCompletions})",
                                "较 ${year - 1} 年 $sign$animGrowth%（${reviewData.prevYearCompletions}）",
                                "$sign$animGrowth% vs. ${year - 1} (${reviewData.prevYearCompletions})",
                                "$sign$animGrowth % vs. ${year - 1} (${reviewData.prevYearCompletions})"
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

        // 2x2 KPI Grid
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
                        "$animCheckIns Check-ins",
                        "$animCheckIns ჩექინი",
                        "$animCheckIns 次打卡",
                        "$animCheckIns check-ins",
                        "$animCheckIns check-ins"
                    ),
                    modifier = Modifier.weight(1f)
                )
                ReviewKpiMetricCard(
                    iconRes = R.drawable.ic_calendar,
                    iconTint = if (isEInk) Color(0xFF6D28D9) else Color(0xFFA78BFA),
                    value = animActiveDays.toString(),
                    label = tr(language, "Aktive Tage", "აქტ. დღე", "活跃天数", "Active Days", "Jours actifs"),
                    subtext = tr(
                        language,
                        "$animActivePct% des Jahres",
                        "წლის $animActivePct%",
                        "占全年 $animActivePct%",
                        "$animActivePct% of year",
                        "$animActivePct % de l'année"
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        ReviewStaggeredEntrance(index = 3, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReviewKpiMetricCard(
                    iconRes = R.drawable.ic_sparkle,
                    iconTint = if (isEInk) Color(0xFFB45309) else Color(0xFFFBBF24),
                    value = animPerfectDays.toString(),
                    label = tr(language, "Perfekte Tage", "იდ. დღე", "完美日", "Perfect Days", "Jours parfaits"),
                    subtext = tr(
                        language,
                        "100% abgeschlossen",
                        "100% შესრულდა",
                        "全部任务达成",
                        "Every habit done",
                        "Tout accompli"
                    ),
                    modifier = Modifier.weight(1f)
                )
                ReviewKpiMetricCard(
                    iconRes = R.drawable.ic_moon,
                    iconTint = if (isEInk) Color(0xFF1D4ED8) else Color(0xFF60A5FA),
                    value = animRestDays.toString(),
                    label = tr(language, "Ruhetage", "დასვენება", "休息日", "Rest Days", "Jours de repos"),
                    subtext = tr(
                        language,
                        "Serie geschützt",
                        "სერია დაცულია",
                        "连胜保护生效",
                        "Streaks protected",
                        "Séries protégées"
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (reviewData.startScore > 0 || reviewData.endScore > 0) {
            Spacer(modifier = Modifier.height(10.dp))
            ReviewStaggeredEntrance(index = 4, modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = reviewCardBg(),
                    shape = RoundedCornerShape(18.dp),
                    border = reviewCardBorder()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = tr(language, "Account-Stärke", "ანგარიშის სიძლიერე", "账号稳固度", "Account Strength", "Force du compte"),
                                fontFamily = FrequencyBodyFontFamily,
                                fontSize = 12.sp,
                                color = textSecondary
                            )
                            Text(
                                text = "$animStartScore  →  $animEndScore",
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = textPrimary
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
        }
    }
}
