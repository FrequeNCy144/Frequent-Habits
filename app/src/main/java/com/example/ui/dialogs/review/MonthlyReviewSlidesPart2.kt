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
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.LocalDarkMode
import com.example.data.MonthlyReviewData
import com.example.data.parseHabitColor
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.theme.*

@Composable
fun MonthlyReviewSummarySlide(
    year: Int,
    month: Int,
    language: String,
    reviewData: MonthlyReviewData,
    onDismiss: () -> Unit,
    accentColor: Color = PrimaryViolet
) {
    var showShareDialog by remember { mutableStateOf(false) }
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    val textPrimary = reviewTextPrimary()
    val textSecondary = reviewTextSecondary()
    val buttonColor = accentColor

    val animCompletions = animatedReviewInt(reviewData.totalCompletions, delayMs = 120, durationMs = 900)
    val animSuccessRate = animatedReviewInt(reviewData.successRate, delayMs = 180, durationMs = 900)
    val animPerfectDays = animatedReviewInt(reviewData.perfectDaysCount, delayMs = 240, durationMs = 900)
    val animEndScore = animatedReviewInt(reviewData.endScore, delayMs = 300, durationMs = 900)
    val animScoreDelta = animatedReviewInt(reviewData.scoreDelta, delayMs = 320, durationMs = 900)
    val animAwards = animatedReviewInt(reviewData.unlockedAwards.size, delayMs = 360, durationMs = 800)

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
                    .background(buttonColor.copy(alpha = if (isEInk) 0.10f else if (isDark) 0.24f else 0.12f), CircleShape)
                    .border(1.5.dp, buttonColor.copy(alpha = if (isEInk) 0.85f else 0.50f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Summary",
                    tint = if (isEInk || !isDark) buttonColor else Color(0xFF60A5FA),
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        ReviewStaggeredEntrance(index = 1) {
            Text(
                text = tr(
                    language,
                    "Zusammenfassung\n${reviewData.monthName}",
                    "${reviewData.monthName}\nშეჯამება",
                    "${reviewData.monthName}\n月度总结",
                    "${reviewData.monthName}\nSummary",
                    "Résumé de\n${reviewData.monthName}"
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
            accentColor = buttonColor,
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryStatRow(
                        label = tr(language, "Gesamt-Abschlüsse", "სულ დასრულება", "累计完成", "Total Completions", "Total accomplis"),
                        value = animCompletions.toString(),
                        textPrimary = textPrimary,
                        textSecondary = textSecondary
                    )

                    SummaryStatRow(
                        label = tr(language, "Erfolgsquote", "წარმატების წილი", "成功率", "Success Rate", "Taux de réussite"),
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
                        label = tr(language, "Account-Score", "ანგარიშის ქულა", "账号得分", "Account Score", "Score du compte"),
                        value = "$animEndScore (${if (reviewData.scoreDelta >= 0) "+" else ""}$animScoreDelta)",
                        textPrimary = textPrimary,
                        textSecondary = textSecondary
                    )

                    if (reviewData.bestDayDateStr != null && reviewData.bestDayCompletions > 0) {
                        val peakDateLabel = formatReviewShortDate(reviewData.bestDayDateStr, language)
                        SummaryStatRow(
                            label = tr(language, "Spitzentag", "პიკის დღე", "最佳单日", "Peak Day", "Jour record"),
                            value = "$peakDateLabel (${reviewData.bestDayCompletions}×)",
                            textPrimary = textPrimary,
                            textSecondary = textSecondary
                        )
                    }

                    if (reviewData.unlockedAwards.isNotEmpty()) {
                        SummaryStatRow(
                            label = tr(language, "Auszeichnungen", "ჯილდოები", "解锁荣誉", "Awards", "Distinctions"),
                            value = animAwards.toString(),
                            textPrimary = textPrimary,
                            textSecondary = textSecondary
                        )
                    }

                    if (reviewData.mvpHabit != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr(language, "Habit MVP", "ჩვევა MVP", "习惯 MVP", "Habit MVP", "Habitude MVP"),
                                color = textSecondary,
                                fontFamily = FrequencyBodyFontFamily,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                val rawMvpColor = parseHabitColor(reviewData.mvpHabit.color)
                                val mvpColor = when {
                                    !isEInk -> rawMvpColor
                                    rawMvpColor.luminance() > 0.62f -> Color(0xFFD97706)
                                    else -> lerp(rawMvpColor, Color(0xFF0F172A), 0.18f)
                                }
                                Icon(
                                    imageVector = HabitIconMapping.getIcon(reviewData.mvpHabit.icon),
                                    contentDescription = null,
                                    tint = mvpColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = reviewData.mvpHabit.name,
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
                        label = tr(language, "Stärkster Wochentag", "ყველაზე ძლიერი დღე", "最佳星期", "Power Day", "Meilleur jour"),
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
                text = tr(language, "Rückblick teilen", "მიმოხილვის გაზიარება", "分享回顾", "Share Review", "Partager le bilan"),
                onClick = { showShareDialog = true },
                accentColor = accentColor,
                iconVector = Icons.Default.Share,
                minHeight = 50.dp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "btn_share_monthly_review"
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        ReviewStaggeredEntrance(index = 4) {
            Text(
                text = tr(
                    language,
                    "Großartige Arbeit! Jeder Tag ist eine neue Chance zu wachsen.",
                    "დიდი სამუშაო! ყოველი დღე ზრდის ახალი შანსია.",
                    "做得很棒！每一天都是成长的新契机。",
                    "Great job! Every day is a new chance to grow.",
                    "Super travail ! Chaque jour est une nouvelle chance de progresser."
                ),
                fontFamily = FrequencySerifFontFamily,
                fontSize = 14.sp,
                color = textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        if (showShareDialog) {
            com.example.ui.share.MonthlyReviewShareDialog(
                year = year,
                reviewData = reviewData,
                language = language,
                onDismiss = { showShareDialog = false },
                accentColor = accentColor
            )
        }
    }
}

@Composable
internal fun SummaryStatRow(
    label: String,
    value: String,
    textPrimary: Color,
    textSecondary: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = textSecondary,
            fontFamily = FrequencyBodyFontFamily,
            fontSize = 14.sp
        )
        Text(
            text = value,
            color = textPrimary,
            fontWeight = FontWeight.Bold,
            fontFamily = FrequencyDisplayFontFamily,
            fontSize = 15.sp,
            letterSpacing = (-0.2).sp
        )
    }
}
