package com.example.ui.screens.stats

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalendarGridCellData
import com.example.data.DailyNote
import com.example.data.Habit
import com.example.tr
import com.example.ui.*
import com.example.ui.components.InfoIconButton
import com.example.ui.dialogs.animatedGlowingBorder
import com.example.ui.theme.*
import java.time.LocalDate

@Composable
fun OverallActivityHeatmapCard(
    language: String,
    viewModel: HabitsViewModel,
    heatmapYearGridData: List<List<CalendarGridCellData>>,
    heatmapYearMonthLabels: List<Pair<Int, String>>,
    activeCell: CalendarGridCellData?,
    formattedDate: String,
    firstHabitDateStr: String?,
    allDailyNotes: List<DailyNote>,
    accentColor: Color = PrimaryViolet,
    onNavigateToToday: () -> Unit,
    onExplanationClick: (String, String) -> Unit
) {
    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else accentColor
    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(if (isEInk) 1.5.dp else 1.2.dp, if (isEInk) Color(0xFF111115) else AppBorder, RoundedCornerShape(20.dp))
    ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Header info row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(effectiveAccent.copy(alpha = if (isEInk) 0.12f else 0.18f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = "Calendar",
                                        tint = effectiveAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = tr(language, "AKTIVITÄTS-HEATMAP", "აქტივობა სითბოს რუკა", "打卡热力图", "ACTIVITY HEATMAP", "CARTE D'ACTIVITÉ"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                InfoIconButton(
                                    title = tr(language, "Aktivitäts-Heatmap", "აქტივობის სითბოს რუკა", "打卡热力图", "Activity Heatmap", "Carte d'activité"),
                                    explanation = tr(
                                        language,
                                        "Zeigt deinen täglichen Gewohnheitsfortschritt für den ausgewählten Zeitraum, ähnlich wie das GitHub-Beitragssystem. Dunklere grüne Felder stehen für eine höhere Anzahl an abgeschlossenen Gewohnheiten an dem Tag.",
                                        "აჩვენებს თქვენი ყოველდღიური ჩვევების დასრულების პროგრესს არჩეული დროის განმავლობაში, სტილიზებული GitHub-ის წვლილის დაფის მსგავსად. მუქი მწვანე კვადრატები წარმოადგენს იმ დღეს დასრულებული ჩვევების უფრო მაღალ თანაფარდობას.",
                                        "按所选时间段展示每日习惯完成进度（类似 GitHub 贡献图）。颜色越深的绿色方块代表当天完成习惯的比例越高。",
                                        "Shows your daily habit completion progress for the selected timeframe, styled like GitHub's contribution board. Darker green squares represent a higher ratio of completed habits on that day.",
                                        "Affiche votre progression quotidienne sur la période choisie. Les carrés vert foncé indiquent un taux plus élevé d'habitudes accomplies ce jour-là."
                                    ),
                                    onClick = { t, e -> onExplanationClick(t, e) }
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TouchApp,
                                        contentDescription = null,
                                        tint = TextSecondary.copy(alpha = 0.7f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = tr(language, "Interaktiv", "ინტერაქტიული", "交互式", "Interactive", "Interactif"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary.copy(alpha = 0.7f),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        // --- YEAR VIEW (Horizontal Scrollable 24-Weeks GitHub board, scaled up!) ---
                        val yearGridData = heatmapYearGridData
                        val yearMonthLabels = heatmapYearMonthLabels

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.Top
                        ) {
                            // 1. Fixed Weekday Labels Column on the left
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(top = 22.dp, end = 8.dp)
                            ) {
                                val weekdays = when (language) {
                                    "de" -> listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So")
                                    "fr" -> listOf("Lu", "Ma", "Me", "Je", "Ve", "Sa", "Di")
                                    "ka" -> listOf("ორ", "სა", "ოთ", "ხუ", "პა", "შა", "კვ")
                                    "zh" -> listOf("一", "二", "三", "四", "五", "六", "日")
                                    else -> listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                                }
                                weekdays.forEach { dayLabel ->
                                    Box(
                                        modifier = Modifier.height(18.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Text(
                                            text = dayLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // 2. Horizontally scrollable Content containing Month labels and Week columns
                            val scrollState = rememberScrollState()
                            
                            LaunchedEffect(yearGridData) {
                                scrollState.animateScrollTo(scrollState.maxValue)
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .horizontalScroll(scrollState)
                            ) {
                                // Month Labels Row
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.height(18.dp)
                                ) {
                                    for (index in 0 until 24) {
                                        val label = yearMonthLabels.firstOrNull { it.first == index }
                                        Box(
                                            modifier = Modifier.width(18.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            if (label != null) {
                                                Text(
                                                    text = label.second,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary,
                                                    fontSize = 10.sp,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    modifier = Modifier.wrapContentWidth(unbounded = true, align = Alignment.Start)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Weeks Columns Row
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    yearGridData.forEach { weekDays ->
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            weekDays.forEach { cell ->
                                                val firstHabitDate = firstHabitDateStr
                                                val isBeforeFirstHabit = firstHabitDate != null && cell.dateStr < firstHabitDate
                                                val hasNote = remember(allDailyNotes, cell.dateStr) {
                                                    allDailyNotes.any { it.date == cell.dateStr && it.content.isNotBlank() }
                                                }
                                                val ratio = if (cell.total > 0) cell.completed.toFloat() / cell.total.toFloat() else -1f
                                                val bgColor = if (isEInk) {
                                                    when {
                                                        cell.isOutOfRange -> Color.Transparent
                                                        isBeforeFirstHabit && !hasNote -> Color.Transparent
                                                        isBeforeFirstHabit && hasNote -> Color(0xFFE4E4E7)
                                                        cell.isFuture -> AppCard
                                                        ratio <= 0f -> Color(0xFFF4F4F5)
                                                        ratio <= 0.25f -> Color(0xFFD4D4D8)
                                                        ratio <= 0.5f -> Color(0xFFA1A1AA)
                                                        ratio <= 0.75f -> Color(0xFF52525B)
                                                        else -> Color(0xFF111115)
                                                    }
                                                } else {
                                                    when {
                                                        cell.isOutOfRange -> Color.Transparent
                                                        isBeforeFirstHabit && !hasNote -> Color.Transparent
                                                        isBeforeFirstHabit && hasNote -> ProgressTrack
                                                        cell.isFuture -> AppCard
                                                        ratio < 0f -> ProgressTrack
                                                        ratio == 0f -> ProgressTrack
                                                        ratio <= 0.25f -> accentColor.copy(alpha = 0.15f)
                                                        ratio <= 0.5f -> accentColor.copy(alpha = 0.40f)
                                                        ratio <= 0.75f -> accentColor.copy(alpha = 0.70f)
                                                        else -> accentColor
                                                    }
                                                }
                                                
                                                val isSelectedSquare = activeCell?.dateStr == cell.dateStr && (!isBeforeFirstHabit || hasNote)
                                                val isTodayBorder = cell.isToday && (!isBeforeFirstHabit || hasNote)
                                                val hasEInkSquareBorder = isEInk && !cell.isOutOfRange && (!isBeforeFirstHabit || hasNote)
                                                
                                                Box(
                                                    modifier = Modifier
                                                        .size(18.dp)
                                                        .background(bgColor, RoundedCornerShape(4.dp))
                                                        .then(
                                                            when {
                                                                isSelectedSquare -> Modifier.border(2.dp, effectiveAccent, RoundedCornerShape(4.dp))
                                                                isTodayBorder -> Modifier.border(1.2.dp, effectiveAccent.copy(alpha = if (isEInk) 1f else 0.5f), RoundedCornerShape(4.dp))
                                                                hasEInkSquareBorder -> Modifier.border(0.6.dp, Color(0xFF111115).copy(alpha = 0.35f), RoundedCornerShape(4.dp))
                                                                else -> Modifier
                                                            }
                                                        )
                                                        .clickable(enabled = !cell.isOutOfRange && (!isBeforeFirstHabit || hasNote)) {
                                                            viewModel.selectHeatmapCell(cell)
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (hasNote && !cell.isOutOfRange) {
                                                        Box(
                                                            modifier = Modifier
                                                                .align(Alignment.TopEnd)
                                                                .padding(top = 1.dp, end = 1.dp)
                                                                .size(5.dp)
                                                                .background(effectiveAccent, CircleShape)
                                                                .border(0.75.dp, AppCard, CircleShape)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Heatmap Horizontal Legend (GitHub-style + Note indicator)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(effectiveAccent, CircleShape)
                                        .border(0.75.dp, AppCard, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = tr(language, "Notiz", "ჩანაწერი", "便签", "Note", "Note"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr(language, "Weniger ", "ნაკლები", "少 ", "Less ", "Moins "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                                
                                val legendColors = if (isEInk) {
                                    listOf(
                                        Color(0xFFF4F4F5),
                                        Color(0xFFD4D4D8),
                                        Color(0xFFA1A1AA),
                                        Color(0xFF52525B),
                                        Color(0xFF111115)
                                    )
                                } else {
                                    listOf(
                                        ProgressTrack,
                                        accentColor.copy(alpha = 0.15f),
                                        accentColor.copy(alpha = 0.40f),
                                        accentColor.copy(alpha = 0.70f),
                                        accentColor
                                    )
                                }
                                legendColors.forEach { color ->
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 2.dp)
                                            .size(12.dp)
                                            .background(color, RoundedCornerShape(3.dp))
                                            .then(
                                                if (isEInk) Modifier.border(0.6.dp, Color(0xFF111115).copy(alpha = 0.45f), RoundedCornerShape(3.dp)) else Modifier
                                            )
                                    )
                                }
                                
                                Text(
                                    text = tr(language, " Mehr", "მეტი", " 更多", " More", " Plus"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Tapped cell details container
                        val cell = activeCell
                        if (cell != null) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(AppCard, RoundedCornerShape(12.dp))
                                    .border(if (isEInk) 1.2.dp else 1.dp, if (isEInk) Color(0xFF111115) else AppBorder, RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = formattedDate,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    val statusText = when {
                                        cell.isFuture -> {
                                            tr(language, "Zukünftiger Tag", "მომავლის დღე", "未来日期", "Future day", "Jour futur")
                                        }
                                        cell.total == 0 -> {
                                            tr(language, "Keine Gewohnheiten an diesem Tag", "არანაირი აქტიური ჩვევა ამ დღეს", "这一天没有活跃习惯", "No habits active on this day", "Aucune habitude active ce jour-là")
                                        }
                                        else -> {
                                            val pct = (cell.completed.toFloat() / cell.total.toFloat() * 100).toInt()
                                            tr(
                                                language,
                                                "${cell.completed} von ${cell.total} Gewohnheiten abgeschlossen ($pct%)",
                                                "${cell.completed} / ${cell.total} ჩვევა შესრულებულია ($pct%)",
                                                "已完成 ${cell.completed} / ${cell.total} 个习惯 ($pct%)",
                                                "${cell.completed} of ${cell.total} habits completed ($pct%)",
                                                "${cell.completed} sur ${cell.total} habitudes accomplies ($pct%)"
                                            )
                                        }
                                    }
                                    Text(
                                        text = statusText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (cell.total > 0 && cell.completed == cell.total && !isEInk) SuccessGreen else TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )

                                    val activeNote = remember(allDailyNotes, cell.dateStr) {
                                        allDailyNotes.firstOrNull { it.date == cell.dateStr && it.content.isNotBlank() }
                                    }
                                    if (activeNote != null) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.EditNote,
                                                contentDescription = null,
                                                tint = if (isEInk) Color(0xFF111115) else HabitYellow,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = activeNote.content,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                
                                if (!cell.isFuture) {
                                    val cellInteractionSource = remember { MutableInteractionSource() }
                                    val cellIsPressed by cellInteractionSource.collectIsPressedAsState()
                                    val cellArrowOffsetX by animateDpAsState(
                                        targetValue = if (cellIsPressed) 6.dp else 0.dp,
                                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                                        label = "cell_arrow_offset"
                                    )

                                    TextButton(
                                        onClick = {
                                            viewModel.selectDateAndSyncWeek(cell.dateStr)
                                            onNavigateToToday()
                                        },
                                        interactionSource = cellInteractionSource,
                                        colors = ButtonDefaults.textButtonColors(contentColor = effectiveAccent)
                                    ) {
                                        Text(
                                            text = tr(language, "Anzeigen", "ხედი", "查看", "View", "Voir"),
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = "Go to date",
                                            modifier = Modifier
                                                .offset(x = cellArrowOffsetX)
                                                .size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
}
