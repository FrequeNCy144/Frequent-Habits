package com.example.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.frequent.habits.R
import com.example.data.*
import com.example.tr
import com.example.ui.components.StandardSheetDragHandle
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewArchiveDialog(
    showReviewArchive: Boolean,
    availableYears: List<Int>,
    availableMonths: List<Pair<Int, Int>>,
    allHabits: List<Habit>,
    allLogs: List<HabitLog>,
    language: String,
    onShowReviewExplanation: () -> Unit,
    onSelectReviewMonth: (Pair<Int, Int>) -> Unit,
    onSelectReviewYear: (Int) -> Unit,
    onDismiss: () -> Unit,
    allMilestoneRewards: List<MilestoneReward> = emptyList(),
    pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays(),
    todayDateString: String = EffectiveDateHelper.todayString()
) {
    if (!showReviewArchive) return

    val palette = rememberFrequencyPalette()
    val isEInk = palette.isEInk
    var selectedTabIndex by remember { mutableIntStateOf(0) } // 0 = Monthly, 1 = Yearly
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val monthlyPreviews = remember(availableMonths, allHabits, allLogs, allMilestoneRewards, language, pendingWindowDays, todayDateString) {
        availableMonths.associateWith { (y, m) ->
            calculateMonthlyReviewData(
                year = y,
                month = m,
                allHabits = allHabits,
                allLogs = allLogs,
                allMilestoneRewards = allMilestoneRewards,
                language = language,
                pendingWindowDays = pendingWindowDays,
                todayOverrideStr = todayDateString
            )
        }
    }

    val yearlyPreviews = remember(availableYears, allHabits, allLogs, allMilestoneRewards, language, pendingWindowDays, todayDateString) {
        availableYears.associateWith { y ->
            calculateYearlyReviewData(
                year = y,
                allHabits = allHabits,
                allLogs = allLogs,
                allMilestoneRewards = allMilestoneRewards,
                language = language,
                pendingWindowDays = pendingWindowDays,
                todayOverrideStr = todayDateString
            )
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.cardBg,
        contentColor = TextPrimary,
        shape = FrequencyShapes.SheetShape,
        dragHandle = { StandardSheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            // Header: Title and Explanation Info Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr(language, "Deine Rückblicke", "თქვენი მიმოხილვები", "你的回顾", "Your Reviews", "Tes bilans"),
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 20.sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = onShowReviewExplanation,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("btn_review_archive_info")
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = tr(language, "Erklärung", "განმარტება", "说明", "Info", "Explication"),
                        tint = palette.accentLuminous,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Timeframe Segmented Chips (Frequency Design System)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(FrequencyShapes.PillShape)
                    .background(palette.elevatedBg)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val monthlyLabel = tr(
                    language,
                    "Monatlich (${availableMonths.size})",
                    "ყოველთვიური (${availableMonths.size})",
                    "月度回顾 (${availableMonths.size})",
                    "Monthly (${availableMonths.size})",
                    "Mensuels (${availableMonths.size})"
                )
                val yearlyLabel = tr(
                    language,
                    "Jährlich (${availableYears.size})",
                    "ყოველწლიური (${availableYears.size})",
                    "年度回顾 (${availableYears.size})",
                    "Yearly (${availableYears.size})",
                    "Annuels (${availableYears.size})"
                )

                ReviewTabPill(
                    label = monthlyLabel,
                    isSelected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    palette = palette,
                    modifier = Modifier.weight(1f),
                    testTag = "review_tab_monthly"
                )

                ReviewTabPill(
                    label = yearlyLabel,
                    isSelected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    palette = palette,
                    modifier = Modifier.weight(1f),
                    testTag = "review_tab_yearly"
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Review Cards List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedTabIndex == 0) {
                    if (availableMonths.isEmpty()) {
                        item {
                            EmptyReviewNotice(
                                text = tr(
                                    language,
                                    "Noch keine Monatsrückblicke verfügbar.",
                                    "ყოველთვიური მიმოხილვები ჯერ არ არის ხელმისაწვდომი.",
                                    "暂无月度回顾。",
                                    "No monthly reviews available yet.",
                                    "Aucun bilan mensuel disponible pour l'instant."
                                ),
                                palette = palette
                            )
                        }
                    } else {
                        items(availableMonths, key = { (y, m) -> "${y}_$m" }) { (y, m) ->
                            val data = monthlyPreviews[y to m]
                            val completions = data?.totalCompletions ?: 0
                            val successRate = data?.successRate ?: 0
                            val awardsCount = data?.unlockedAwards?.size ?: 0
                            val mName = getMonthNameLocalized(m, language)

                            MonthlyArchiveCard(
                                year = y,
                                month = m,
                                monthName = mName,
                                completions = completions,
                                successRate = successRate,
                                awardsCount = awardsCount,
                                palette = palette,
                                language = language,
                                onClick = { onSelectReviewMonth(y to m) }
                            )
                        }
                    }
                } else {
                    if (availableYears.isEmpty()) {
                        item {
                            EmptyReviewNotice(
                                text = tr(
                                    language,
                                    "Noch keine Jahresrückblicke verfügbar.",
                                    "ჯერ არ არის ხელმისაწვდომი წლიური მიმოხილვები.",
                                    "暂无年度回顾。",
                                    "No yearly reviews available yet.",
                                    "Aucun bilan annuel disponible pour l'instant."
                                ),
                                palette = palette
                            )
                        }
                    } else {
                        items(availableYears, key = { it }) { y ->
                            val data = yearlyPreviews[y]
                            val completions = data?.totalCompletions ?: 0
                            val activeDays = data?.activeDaysCount ?: 0
                            val awardsCount = data?.unlockedAwards?.size ?: 0

                            YearlyArchiveCard(
                                year = y,
                                completions = completions,
                                activeDays = activeDays,
                                awardsCount = awardsCount,
                                palette = palette,
                                language = language,
                                onClick = { onSelectReviewYear(y) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewTabPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    palette: FrequencyPalette,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val isEInk = palette.isEInk
    val bgColor = when {
        isSelected && isEInk -> TextPrimary
        isSelected -> palette.accentLuminous
        else -> Color.Transparent
    }
    val textColor = when {
        isSelected && isEInk -> Color.White
        isSelected -> if (palette.accentLuminous.isLightColor()) Color(0xFF0F172A) else Color.White
        else -> palette.mutedMeta
    }

    Box(
        modifier = modifier
            .clip(FrequencyShapes.PillShape)
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp, horizontal = 12.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = FrequencyDisplayFontFamily,
            fontSize = 13.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MonthlyArchiveCard(
    year: Int,
    month: Int,
    monthName: String,
    completions: Int,
    successRate: Int,
    awardsCount: Int,
    palette: FrequencyPalette,
    language: String,
    onClick: () -> Unit
) {
    val isEInk = palette.isEInk
    val accentTint = if (isEInk) TextPrimary else Color(0xFF059669)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape,
                accentTint = accentTint,
                tintStrength = 0.04f
            )
            .clip(FrequencyShapes.CardShape)
            .clickable(onClick = onClick)
            .testTag("review_archive_month_${year}_$month")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Icon Box
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (isEInk) AppCard else accentTint.copy(alpha = 0.15f))
                        .border(1.dp, if (isEInk) Color(0xFF111115) else accentTint.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_analytics),
                        contentDescription = null,
                        tint = accentTint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = tr(
                            language,
                            "Rückblick $monthName $year",
                            "მიმოხილვა $monthName $year",
                            "$year 年 $monthName 回顾",
                            "Review $monthName $year",
                            "Bilan $monthName $year"
                        ),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "$completions ${tr(language, "Abschlüsse", "დასრულება", "完成", "completions", "accomplis")} • $successRate% ${tr(language, "Quote", "წილი", "成功率", "rate", "taux")}",
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 12.sp,
                            color = palette.mutedMeta
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = tr(language, "Öffnen", "გახსნა", "打开", "Open", "Ouvrir"),
                tint = palette.mutedMeta,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun YearlyArchiveCard(
    year: Int,
    completions: Int,
    activeDays: Int,
    awardsCount: Int,
    palette: FrequencyPalette,
    language: String,
    onClick: () -> Unit
) {
    val isEInk = palette.isEInk
    val accentTint = if (isEInk) TextPrimary else Color(0xFF7C3AED)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape,
                accentTint = accentTint,
                tintStrength = 0.05f
            )
            .clip(FrequencyShapes.CardShape)
            .clickable(onClick = onClick)
            .testTag("review_archive_year_$year")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Icon Box
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (isEInk) AppCard else accentTint.copy(alpha = 0.15f))
                        .border(1.dp, if (isEInk) Color(0xFF111115) else accentTint.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_sparkle),
                        contentDescription = null,
                        tint = accentTint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = tr(
                            language,
                            "Jahresrückblick $year",
                            "$year წლის მიმოხილვა",
                            "$year 年度回顾",
                            "$year Year in Review",
                            "Bilan annuel $year"
                        ),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "$completions ${tr(language, "Abschlüsse", "დასრულება", "完成", "completions", "accomplis")} • $activeDays ${tr(language, "aktive Tage", "აქტიური დღე", "活跃天", "active days", "jours actifs")}",
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 12.sp,
                            color = palette.mutedMeta
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = tr(language, "Öffnen", "გახსნა", "打开", "Open", "Ouvrir"),
                tint = palette.mutedMeta,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun EmptyReviewNotice(
    text: String,
    palette: FrequencyPalette
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
            .frequencyCardSurface(palette = palette, shape = FrequencyShapes.CardShape)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = FrequencyBodyFontFamily,
            fontSize = 13.sp,
            color = palette.mutedMeta
        )
    }
}

private fun Color.isLightColor(): Boolean {
    val luminance = 0.299 * red + 0.587 * green + 0.114 * blue
    return luminance > 0.60
}
