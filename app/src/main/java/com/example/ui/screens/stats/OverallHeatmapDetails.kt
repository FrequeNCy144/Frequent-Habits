package com.example.ui.screens.stats

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyNote
import com.example.data.DayRingBreakdown
import com.example.tr
import com.example.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun HeatmapLegendRow(
    language: String,
    palette: FrequencyPalette,
    isEInk: Boolean,
    isLightMode: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeatmapLegendDot(
            color = SuccessGreen,
            label = tr(language, "Erreicht", "შესრულდა", "完成", "Done", "Terminé"),
            palette = palette
        )
        HeatmapLegendDot(
            color = FailedRed,
            label = tr(language, "Verfehlt", "ვერ მოხერხდა", "未完成", "Missed", "Échoué"),
            palette = palette
        )
        HeatmapLegendDot(
            color = if (isLightMode || isEInk) RestBlueLight else RestBlue,
            label = tr(language, "Ruhetag", "დასვენება", "休息日", "Rest", "Repos"),
            palette = palette
        )
        HeatmapLegendDot(
            color = if (isLightMode || isEInk) Color(0xFFD97706) else Color(0xFFFACC15),
            label = tr(language, "Offen", "ღია", "待补录", "Open", "Ouvert"),
            palette = palette,
            isDashed = true
        )
        HeatmapLegendDot(
            color = if (isEInk) Color(0xFFD97706) else HabitYellow,
            label = tr(language, "Notiz", "ჩანაწერი", "便签", "Note", "Note"),
            palette = palette
        )
    }
}

@Composable
private fun HeatmapLegendDot(
    color: Color,
    label: String,
    palette: FrequencyPalette,
    isDashed: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color, CircleShape)
                .then(
                    if (isDashed) {
                        Modifier.border(0.8.dp, color, CircleShape)
                    } else {
                        Modifier
                    }
                )
        )
        Text(
            text = label,
            fontFamily = FrequencyBodyFontFamily,
            fontSize = 10.sp,
            color = palette.mutedMeta,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
internal fun HeatmapSelectedDayDetailsCard(
    selectedDayStr: String,
    todayDateString: String,
    todayDate: LocalDate,
    dayProgress: Pair<Int, Int>?,
    allDailyNotes: List<DailyNote>,
    language: String,
    locale: Locale,
    accentColor: Color,
    effectiveAccent: Color,
    palette: FrequencyPalette,
    isEInk: Boolean,
    onJumpToDay: () -> Unit,
    modifier: Modifier = Modifier,
    dayStatus: String = "INACTIVE",
    dayBreakdown: DayRingBreakdown? = null,
    hasPastPending: Boolean = false,
    isLightMode: Boolean = false
) {
    val activeDateObj = remember(selectedDayStr) {
        try { LocalDate.parse(selectedDayStr) } catch (_: Exception) { todayDate }
    }
    val activeFormattedDate = remember(activeDateObj, locale, language, selectedDayStr) {
        try {
            val pattern = when (language) {
                "de" -> "EEEE, d. MMMM yyyy"
                "fr" -> "EEEE d MMMM yyyy"
                "zh" -> "yyyy年M月d日 EEEE"
                "ka" -> "EEEE, d MMMM, yyyy"
                "ru" -> "EEEE, d MMMM yyyy"
                else -> "EEEE, MMMM d, yyyy"
            }
            activeDateObj.format(DateTimeFormatter.ofPattern(pattern, locale))
        } catch (_: Exception) {
            selectedDayStr
        }
    }

    val isFutureSelected = selectedDayStr > todayDateString
    val isToday = selectedDayStr == todayDateString
    val activeNote = remember(allDailyNotes, selectedDayStr) {
        allDailyNotes.firstOrNull { it.date == selectedDayStr && it.content.isNotBlank() }
    }
    val hasHabits = !isFutureSelected && dayProgress != null && dayProgress.second > 0
    val completed = dayProgress?.first ?: 0
    val total = dayProgress?.second ?: 0
    val progressFraction = if (hasHabits) (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    val pct = (progressFraction * 100f).toInt()
    val isAllCompleted = hasHabits && completed == total &&
        (dayBreakdown == null || (dayBreakdown.failedCount == 0 && dayBreakdown.pendingCount == 0))
    val ringColor = when {
        isAllCompleted -> if (isEInk) Color(0xFF047857) else SuccessGreen
        hasHabits -> effectiveAccent
        else -> palette.mutedMeta.copy(alpha = 0.55f)
    }

    // Exact same multi-segment status ring breakdown as OverallHeatmapMatrix
    val effectiveDoneUnits: Float
    val effectiveFailedUnits: Float
    val effectivePausedUnits: Float
    val effectivePendingUnits: Float
    if (dayBreakdown != null && (dayBreakdown.totalActiveCount > 0 || dayBreakdown.pausedCount > 0 || hasPastPending)) {
        val rawDone = (dayBreakdown.completedCount.toFloat() + dayBreakdown.partialCreditSum).coerceAtLeast(0f)
        val rawFailed = dayBreakdown.failedCount.toFloat().coerceAtLeast(0f)
        val rawPaused = dayBreakdown.pausedCount.toFloat().coerceAtLeast(0f)
        val rawPendingBase = (dayBreakdown.pendingCount.toFloat() - dayBreakdown.partialCreditSum).coerceAtLeast(0f)
        val rawPending = if (hasPastPending && rawPendingBase <= 0.001f) 1f else rawPendingBase

        effectiveDoneUnits = rawDone
        effectiveFailedUnits = rawFailed
        effectivePausedUnits = rawPaused
        effectivePendingUnits = rawPending
    } else {
        val isPastPendingFallback = hasPastPending || (dayStatus == "PENDING" && !isToday && !isFutureSelected)
        effectiveDoneUnits = if (dayStatus == "SUCCESS") 1f else 0f
        effectiveFailedUnits = if (dayStatus == "FAILED") 1f else 0f
        effectivePausedUnits = if (dayStatus == "PAUSED") 1f else 0f
        effectivePendingUnits = if (isPastPendingFallback || (isToday && (dayStatus == "PENDING" || dayStatus == "INACTIVE"))) 1f else 0f
    }
    val totalUnits = effectiveDoneUnits + effectiveFailedUnits + effectivePausedUnits + effectivePendingUnits
    val showStatusRing = !isFutureSelected && totalUnits > 0.001f

    val doneRatio = if (totalUnits > 0f) (effectiveDoneUnits / totalUnits).coerceIn(0f, 1f) else 0f
    val nonDoneTotal = effectiveFailedUnits + effectivePausedUnits + effectivePendingUnits
    val remainingRatio = (1f - doneRatio).coerceAtLeast(0f)
    val failedRatio = if (nonDoneTotal > 0f) remainingRatio * (effectiveFailedUnits / nonDoneTotal) else 0f
    val pausedRatio = if (nonDoneTotal > 0f) remainingRatio * (effectivePausedUnits / nonDoneTotal) else 0f
    val pendingRatio = if (nonDoneTotal > 0f) remainingRatio * (effectivePendingUnits / nonDoneTotal) else 0f

    val successColor = SuccessGreen
    val failedColor = FailedRed
    val pausedColor = if (isLightMode || isEInk) RestBlueLight else RestBlue
    val pendingColor = when {
        !isToday -> if (isLightMode || isEInk) Color(0xFFD97706) else Color(0xFFFACC15)
        else -> accentColor.copy(alpha = if (isEInk) 0.78f else 0.65f)
    }

    val surfaceBorder = if (isAllCompleted && !isEInk) {
        SuccessGreen.copy(alpha = 0.35f)
    } else if (isEInk) {
        palette.border
    } else {
        palette.borderSubtle
    }

    val cardShape = RoundedCornerShape(16.dp)
    Surface(
        shape = cardShape,
        color = palette.elevatedBg,
        border = BorderStroke(if (isEInk) 1.25.dp else 1.dp, surfaceBorder),
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .then(
                if (!isFutureSelected) {
                    Modifier.clickable(role = Role.Button, onClick = onJumpToDay)
                } else {
                    Modifier
                }
            )
            .testTag("stats_selected_day_details")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Multi-segment status ring mirroring the Calendar History matrix
                Box(
                    modifier = Modifier.size(42.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (showStatusRing) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 3.2.dp.toPx()
                            val inset = strokeW / 2f
                            val radius = (size.minDimension - strokeW) / 2f
                            val arcSize = Size(size.width - strokeW, size.height - strokeW)
                            val topLeft = Offset(inset, inset)

                            data class RingSegment(val ratio: Float, val color: Color, val dashed: Boolean)
                            val segments = buildList {
                                if (doneRatio > 0.008f) add(RingSegment(doneRatio, successColor, dashed = false))
                                if (failedRatio > 0.008f) add(RingSegment(failedRatio, failedColor, dashed = false))
                                if (pausedRatio > 0.008f) add(RingSegment(pausedRatio, pausedColor, dashed = false))
                                if (pendingRatio > 0.008f) add(RingSegment(pendingRatio, pendingColor, dashed = true))
                            }

                            if (segments.size == 1) {
                                val seg = segments.first()
                                val stroke = if (seg.dashed) {
                                    Stroke(
                                        width = strokeW,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.8.dp.toPx(), 3.0.dp.toPx()), 0f)
                                    )
                                } else {
                                    Stroke(width = strokeW)
                                }
                                drawCircle(color = seg.color, radius = radius, style = stroke)
                            } else if (segments.size > 1) {
                                val gapAngle = 10f
                                val totalGap = gapAngle * segments.size
                                val usableSweep = (360f - totalGap).coerceAtLeast(180f)
                                var currentStart = -90f

                                segments.forEach { seg ->
                                    val sweep = (seg.ratio * usableSweep).coerceAtLeast(4f)
                                    val stroke = if (seg.dashed) {
                                        Stroke(
                                            width = strokeW,
                                            cap = StrokeCap.Round,
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.4.dp.toPx(), 2.8.dp.toPx()), 0f)
                                        )
                                    } else {
                                        Stroke(width = strokeW, cap = StrokeCap.Round)
                                    }
                                    drawArc(
                                        color = seg.color,
                                        startAngle = currentStart,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = stroke
                                    )
                                    currentStart += sweep + gapAngle
                                }
                            }
                        }
                        if (hasHabits) {
                            Text(
                                text = "$pct%",
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isAllCompleted) ringColor else TextPrimary,
                                maxLines = 1
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.EventAvailable,
                                contentDescription = null,
                                tint = palette.mutedMeta,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    color = palette.cardBg,
                                    shape = CircleShape
                                )
                                .border(
                                    width = 1.dp,
                                    color = palette.borderSubtle,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EventAvailable,
                                contentDescription = null,
                                tint = palette.mutedMeta,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = activeFormattedDate,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 13.5.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val statusText = when {
                        isFutureSelected -> {
                            tr(language, "Zukünftiger Tag", "მომავლის დღე", "未来日期", "Future day", "Jour futur")
                        }
                        !hasHabits -> {
                            tr(language, "Keine aktiven Gewohnheiten", "არანაირი აქტიური ჩვევა", "这一天没有活跃习惯", "No active habits", "Aucune habitude active")
                        }
                        else -> {
                            tr(
                                language,
                                "$completed von $total erledigt",
                                "$completed / $total შესრულებულია",
                                "已完成 $completed / $total",
                                "$completed of $total completed",
                                "$completed sur $total accomplies"
                            )
                        }
                    }

                    Text(
                        text = statusText,
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 12.sp,
                        color = if (isAllCompleted) ringColor else palette.mutedMeta,
                        fontWeight = if (isAllCompleted) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (!isFutureSelected) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = tr(language, "Anzeigen", "ხედი", "查看", "View", "Voir"),
                        tint = palette.mutedMeta,
                        modifier = Modifier
                            .size(24.dp)
                            .testTag("stats_selected_day_view_button")
                    )
                }
            }

            if (activeNote != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.cardBg,
                    border = BorderStroke(
                        width = if (isEInk) 1.dp else 0.75.dp,
                        color = (if (isEInk) Color(0xFFD97706) else HabitYellow).copy(alpha = if (isEInk) 0.65f else 0.30f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = null,
                            tint = if (isEInk) Color(0xFFD97706) else HabitYellow,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = activeNote.content,
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 12.sp,
                            color = palette.mutedMeta,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
