package com.example.ui.dialogs.review

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
fun YearlyReviewSummarySlide(
    year: Int,
    language: String,
    reviewData: YearlyReviewData,
    onDismiss: () -> Unit,
    accentColor: Color = PrimaryViolet
) {
    var showShareDialog by remember { mutableStateOf(false) }
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    val textPrimary = reviewTextPrimary()
    val textSecondary = reviewTextSecondary()
    val summaryGreen = if (isEInk) Color(0xFF047857) else SuccessGreen

    val animCompletions = animatedReviewInt(reviewData.totalCompletions, delayMs = 120, durationMs = 950)
    val animActiveDays = animatedReviewInt(reviewData.activeDaysCount, delayMs = 170, durationMs = 900)
    val animActivePct = animatedReviewInt(reviewData.activeDaysPercentage, delayMs = 200, durationMs = 900)
    val animSuccessRate = animatedReviewInt(reviewData.successRate, delayMs = 230, durationMs = 900)
    val animPerfectDays = animatedReviewInt(reviewData.perfectDaysCount, delayMs = 260, durationMs = 900)
    val animLongestStreak = animatedReviewInt(reviewData.longestStreak, delayMs = 300, durationMs = 950)
    val animAwards = animatedReviewInt(reviewData.unlockedAwards.size, delayMs = 340, durationMs = 800)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 6.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ReviewStaggeredEntrance(index = 0) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .background(summaryGreen.copy(alpha = if (isEInk) 0.10f else if (isDark) 0.22f else 0.12f), CircleShape)
                    .border(1.5.dp, summaryGreen.copy(alpha = if (isEInk) 0.85f else 0.50f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_sparkle),
                    contentDescription = "Summary",
                    tint = summaryGreen,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        ReviewStaggeredEntrance(index = 1) {
            Text(
                text = tr(
                    language,
                    "Dein Jahr $year\nauf einen Blick",
                    "თქვენი $year წელი\nერთი შეხედვით",
                    "$year 年度\n核心成果",
                    "Your $year\nat a Glance",
                    "Ton année $year\nen un coup d'œil"
                ),
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 28.sp,
                lineHeight = 32.sp,
                letterSpacing = (-0.7).sp,
                color = textPrimary,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }

        FrequencyReviewWaveRibbons(
            accentColor = summaryGreen,
            modifier = Modifier.padding(vertical = 10.dp),
            height = 22.dp,
            alpha = 0.36f
        )

        ReviewStaggeredEntrance(index = 2, modifier = Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = reviewCardBg(),
                shape = RoundedCornerShape(22.dp),
                border = reviewCardBorder()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    SummaryStatRow(
                        label = tr(language, "Gesamt-Abschlüsse", "სულ დასრულება", "全年累计完成", "Total Completions", "Total accomplis"),
                        value = animCompletions.toString(),
                        textPrimary = textPrimary,
                        textSecondary = textSecondary
                    )

                    SummaryStatRow(
                        label = tr(language, "Aktive Tage", "აქტიური დღეები", "全年活跃天数", "Active Days", "Jours actifs"),
                        value = "$animActiveDays ($animActivePct%)",
                        textPrimary = textPrimary,
                        textSecondary = textSecondary
                    )

                    SummaryStatRow(
                        label = tr(language, "Erfolgsquote", "წარმატების წილი", "整体成功率", "Success Rate", "Taux de réussite"),
                        value = "$animSuccessRate%",
                        textPrimary = textPrimary,
                        textSecondary = textSecondary
                    )

                    SummaryStatRow(
                        label = tr(language, "Perfekte Tage", "იდეალური დღეები", "完美天数", "Perfect Days", "Jours parfaits"),
                        value = animPerfectDays.toString(),
                        textPrimary = textPrimary,
                        textSecondary = textSecondary
                    )

                    SummaryStatRow(
                        label = tr(language, "Längste Serie", "ყველაზე გრძელი სერია", "最长连续记录", "Longest Streak", "Plus longue série"),
                        value = "$animLongestStreak " + tr(language, "Tage", "დღე", "天", "days", "jours"),
                        textPrimary = textPrimary,
                        textSecondary = textSecondary
                    )

                    if (reviewData.bestDayDateStr != null && reviewData.bestDayCompletions > 0) {
                        val peakDate = formatReviewShortDate(reviewData.bestDayDateStr, language)
                        SummaryStatRow(
                            label = tr(language, "Spitzentag", "პიკის დღე", "最佳单日", "Peak Day", "Jour record"),
                            value = "$peakDate (${reviewData.bestDayCompletions}×)",
                            textPrimary = textPrimary,
                            textSecondary = textSecondary
                        )
                    }

                    if (reviewData.unlockedAwards.isNotEmpty()) {
                        SummaryStatRow(
                            label = tr(language, "Auszeichnungen", "წლის ჯილდოები", "年度解锁荣誉", "Yearly Awards", "Distinctions"),
                            value = animAwards.toString(),
                            textPrimary = textPrimary,
                            textSecondary = textSecondary
                        )
                    }

                    if (reviewData.topHabit != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr(language, "Star-Gewohnheit", "ვარსკვლავი ჩვევა", "年度明星习惯", "Top Habit", "Habitude phare"),
                                color = textSecondary,
                                fontFamily = FrequencyBodyFontFamily,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                val rawTopColor = parseHabitColor(reviewData.topHabit.color)
                                val topColor = when {
                                    !isEInk -> rawTopColor
                                    rawTopColor.luminance() > 0.62f -> Color(0xFFD97706)
                                    else -> lerp(rawTopColor, Color(0xFF0F172A), 0.18f)
                                }
                                Icon(
                                    imageVector = HabitIconMapping.getIcon(reviewData.topHabit.icon),
                                    contentDescription = null,
                                    tint = topColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = reviewData.topHabit.name,
                                    color = textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    SummaryStatRow(
                        label = tr(language, "Bester Monat", "საუკეთესო თვე", "最佳月份", "Best Month", "Meilleur mois"),
                        value = reviewData.bestMonthName,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary
                    )

                    SummaryStatRow(
                        label = tr(language, "Bester Wochentag", "საუკეთესო დღე", "最佳星期", "Best Day", "Meilleur jour"),
                        value = reviewData.bestDayOfWeekName,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ReviewStaggeredEntrance(index = 3, modifier = Modifier.fillMaxWidth()) {
            FrequencyPrimaryButton(
                text = tr(language, "Jahresrückblick teilen", "წლის მიმოხილვის გაზიარება", "分享年度回顾", "Share Yearly Review", "Partager le bilan annuel"),
                onClick = { showShareDialog = true },
                accentColor = accentColor,
                iconVector = Icons.Default.Share,
                minHeight = 50.dp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "btn_share_yearly_review"
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        ReviewStaggeredEntrance(index = 4) {
            Text(
                text = tr(
                    language,
                    "Ein ganzes Jahr Disziplin und Beständigkeit! Auf ein fantastisches neues Jahr!",
                    "მთელი წლის დისციპლინა და თანმიმდევრულობა! ფანტასტიკურ ახალ წელს გისურვებთ!",
                    "整整一年的自律与坚守！愿新的一年更加精彩！",
                    "A whole year of discipline and consistency! Here's to an amazing new year!",
                    "Une année entière de discipline et de régularité ! Place à une superbe année !"
                ),
                fontFamily = FrequencySerifFontFamily,
                fontSize = 14.sp,
                color = textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        if (showShareDialog) {
            com.example.ui.share.YearlyReviewShareDialog(
                year = year,
                reviewData = reviewData,
                language = language,
                onDismiss = { showShareDialog = false },
                accentColor = accentColor
            )
        }
    }
}
