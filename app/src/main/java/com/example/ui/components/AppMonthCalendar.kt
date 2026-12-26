package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EffectiveDateHelper
import com.example.tr
import com.example.ui.theme.*
import com.frequent.habits.R
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

data class AppCalendarDayStyle(
    val fillColor: Color = Color.Transparent,
    val borderColor: Color = Color.Transparent,
    val isDashedBorder: Boolean = false,
    val textColor: Color = TextPrimary,
    val fontWeight: FontWeight = FontWeight.Medium,
    val badgeDotColor: Color? = null,
    val enabled: Boolean = true
)

@Composable
fun AppMonthCalendar(
    displayedMonth: YearMonth,
    onMonthChange: (YearMonth) -> Unit,
    language: String,
    todayDate: LocalDate = EffectiveDateHelper.today(),
    accentColor: Color = PrimaryViolet,
    minMonth: YearMonth? = null,
    maxMonth: YearMonth? = null,
    dayStyleProvider: (LocalDate) -> AppCalendarDayStyle,
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = rememberFrequencyPalette(accentColor)
    val effectiveAccent = palette.accent
    val containerColor = palette.cardBg
    val borderColor = palette.border
    val navButtonBg = palette.elevatedBg
    val navButtonBorderColor = if (palette.isEInk) palette.border else palette.borderSubtle
    val navButtonBorderWidth = if (palette.isEInk) 1.2.dp else 1.dp

    val canGoPrev = minMonth == null || displayedMonth.isAfter(minMonth)
    val canGoNext = maxMonth == null || displayedMonth.isBefore(maxMonth)

    val monthTitle = remember(displayedMonth, language) {
        val locale = when (language) {
            "de" -> Locale.GERMAN
            "fr" -> Locale.FRENCH
            "zh" -> Locale.CHINESE
            "ka" -> Locale.forLanguageTag("ka")
            "ru" -> Locale.forLanguageTag("ru")
            else -> Locale.ENGLISH
        }
        val monthName = displayedMonth.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
        "$monthName ${displayedMonth.year}"
    }

    val weekdayLabels = remember(language) {
        when (language) {
            "de" -> listOf("MO", "DI", "MI", "DO", "FR", "SA", "SO")
            "fr" -> listOf("LU", "MA", "ME", "JE", "VE", "SA", "DI")
            "ka" -> listOf("ორ", "სა", "ოთ", "ხუ", "პა", "შა", "კვ")
            "zh" -> listOf("一", "二", "三", "四", "五", "六", "日")
            "ru" -> listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС")
            else -> listOf("MO", "TU", "WE", "TH", "FR", "SA", "SU")
        }
    }

    val gridCells = remember(displayedMonth) {
        val firstDay = displayedMonth.atDay(1)
        val leadingEmpty = (firstDay.dayOfWeek.value - 1).coerceIn(0, 6)
        val daysInMonth = displayedMonth.lengthOfMonth()
        val totalSlots = ((leadingEmpty + daysInMonth + 6) / 7) * 7
        List(totalSlots) { index ->
            val dayNumber = index - leadingEmpty + 1
            if (dayNumber in 1..daysInMonth) displayedMonth.atDay(dayNumber) else null
        }
    }

    Surface(
        color = containerColor,
        shape = FrequencyShapes.CardShape,
        border = BorderStroke(if (palette.isEInk) 1.5.dp else 1.dp, borderColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(FrequencyShapes.ControlShape)
                        .background(navButtonBg, FrequencyShapes.ControlShape)
                        .border(
                            width = navButtonBorderWidth,
                            color = navButtonBorderColor,
                            shape = FrequencyShapes.ControlShape
                        )
                        .then(
                            if (canGoPrev) Modifier.clickable { onMonthChange(displayedMonth.minusMonths(1)) }
                            else Modifier
                        )
                        .testTag("btn_calendar_prev_month"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_left),
                        contentDescription = tr(language, "Vorheriger Monat", "წინა თვე", "上个月", "Previous Month", "Mois précédent"),
                        tint = if (canGoPrev) TextPrimary else palette.mutedMeta.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 15.sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(FrequencyShapes.ControlShape)
                        .background(navButtonBg, FrequencyShapes.ControlShape)
                        .border(
                            width = navButtonBorderWidth,
                            color = navButtonBorderColor,
                            shape = FrequencyShapes.ControlShape
                        )
                        .then(
                            if (canGoNext) Modifier.clickable { onMonthChange(displayedMonth.plusMonths(1)) }
                            else Modifier
                        )
                        .testTag("btn_calendar_next_month"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_right),
                        contentDescription = tr(language, "Nächster Monat", "შემდეგი თვე", "下个月", "Next Month", "Mois suivant"),
                        tint = if (canGoNext) TextPrimary else palette.mutedMeta.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                weekdayLabels.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.mutedMeta,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                gridCells.chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        week.forEach { date ->
                            if (date == null) {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
                            } else {
                                val style = dayStyleProvider(date)
                                val isToday = date == todayDate
                                val hasSolidFill = style.fillColor != Color.Transparent && style.fillColor.alpha > 0.7f
                                val todayDotColor = when {
                                    hasSolidFill && style.fillColor.luminance() > 0.58f -> Color.Black
                                    hasSolidFill -> Color.White
                                    else -> effectiveAccent
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(style.fillColor)
                                        .then(
                                            if (style.borderColor != Color.Transparent) {
                                                if (style.isDashedBorder) {
                                                    Modifier.drawBehind {
                                                        drawRoundRect(
                                                            color = style.borderColor,
                                                            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                                                            style = Stroke(
                                                                width = 1.4.dp.toPx(),
                                                                pathEffect = PathEffect.dashPathEffect(
                                                                    floatArrayOf(4.dp.toPx(), 3.dp.toPx()),
                                                                    0f
                                                                )
                                                            )
                                                        )
                                                    }
                                                } else {
                                                    Modifier.border(
                                                        width = 1.5.dp,
                                                        color = style.borderColor,
                                                        shape = RoundedCornerShape(12.dp)
                                                    )
                                                }
                                            } else Modifier
                                        )
                                        .clickable(enabled = style.enabled) { onDayClick(date) }
                                        .testTag("calendar_day_${date}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = date.dayOfMonth.toString(),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = FrequencyDisplayFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = if (isToday) FontWeight.ExtraBold else style.fontWeight,
                                        color = if (style.enabled) style.textColor else style.textColor.copy(alpha = 0.32f)
                                    )

                                    if (isToday) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 4.dp)
                                                .size(5.dp)
                                                .background(todayDotColor, CircleShape)
                                        )
                                    } else if (style.badgeDotColor != null) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 4.dp)
                                                .size(4.dp)
                                                .background(style.badgeDotColor, CircleShape)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
