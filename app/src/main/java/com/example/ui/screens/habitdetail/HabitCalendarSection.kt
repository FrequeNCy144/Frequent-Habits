package com.example.ui.screens.habitdetail
import com.frequent.habits.R

import androidx.compose.ui.res.painterResource

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalendarCellState
import com.example.data.EffectiveDateHelper
import com.example.data.Habit
import com.example.tr
import com.example.ui.components.InfoIconButton
import com.example.ui.screens.stats.CalendarDayCell
import com.example.ui.theme.*

@Composable
fun HabitCalendarCard(
    habit: Habit,
    gridRows: List<List<CalendarCellState?>>,
    monthName: String,
    habitColor: Color,
    accentColor: Color,
    language: String,
    canPrevMonth: Boolean,
    canNextMonth: Boolean,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onInfoClick: (String, String) -> Unit,
    todayDateString: String = EffectiveDateHelper.todayString()
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val isLightMode = !palette.isDark && !isEInk
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                val effectiveAccent = accentColor
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(effectiveAccent.copy(alpha = if (isEInk) 0.12f else 0.16f), CircleShape)
                        .border(
                            1.dp,
                            effectiveAccent.copy(alpha = if (isEInk) 0.65f else 0.30f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_calendar),
                        contentDescription = "Kalender",
                        tint = effectiveAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = tr(language, "KALENDER-VERLAUF", "კალენდრის ისტორია", "日历历史记录", "CALENDAR HISTORY", "HISTORIQUE DU CALENDRIER"),
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 0.85.sp,
                    color = palette.mutedMeta,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                InfoIconButton(
                    title = tr(language, "Monatskalender", "თვის კალენდარი", "月历", "Monthly Calendar", "Calendrier mensuel"),
                    explanation = tr(
                        language,
                        "Zeigt deinen Monatsverlauf auf einen Blick. Statusänderungen kannst du direkt auf der Heute-Seite vornehmen.",
                        "აჩვენებს თქვენი თვის ისტორიას ერთი შეხედვით. სტატუსის შეცვლა შეგიძლიათ მთავარ (დღეს) გვერდზე.",
                        "一目了然地展示您的月度记录。您可以在“今日”页面直接修改打卡状态。",
                        "Shows your monthly history at a glance. To change a day's status, use the Today screen.",
                        "Affiche votre historique mensuel en un coup d'œil. Pour modifier le statut d'un jour, utilisez la page Aujourd'hui."
                    ),
                    onClick = onInfoClick
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Month navigation row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(FrequencyShapes.ControlShape)
                        .background(palette.elevatedBg, FrequencyShapes.ControlShape)
                        .border(
                            width = if (isEInk) 1.2.dp else 1.dp,
                            color = if (isEInk) palette.border else palette.borderSubtle,
                            shape = FrequencyShapes.ControlShape
                        )
                        .then(
                            if (canPrevMonth) Modifier.clickable(onClick = onPrevMonth)
                            else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_left),
                        contentDescription = "Previous Month",
                        tint = if (canPrevMonth) TextPrimary else palette.mutedMeta.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = monthName,
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 16.sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(FrequencyShapes.ControlShape)
                        .background(palette.elevatedBg, FrequencyShapes.ControlShape)
                        .border(
                            width = if (isEInk) 1.2.dp else 1.dp,
                            color = if (isEInk) palette.border else palette.borderSubtle,
                            shape = FrequencyShapes.ControlShape
                        )
                        .then(
                            if (canNextMonth) Modifier.clickable(onClick = onNextMonth)
                            else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_right),
                        contentDescription = "Next Month",
                        tint = if (canNextMonth) TextPrimary else palette.mutedMeta.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Weekday Headers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val shortDayNames = when (language) {
                    "de" -> listOf("MO", "DI", "MI", "DO", "FR", "SA", "SO")
                    "fr" -> listOf("LU", "MA", "ME", "JE", "VE", "SA", "DI")
                    "ka" -> listOf("ორშ", "სამ", "ოთხ", "ხუთ", "პარ", "შაბ", "კვი")
                    "zh" -> listOf("一", "二", "三", "四", "五", "六", "日")
                    "ru" -> listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС")
                    else -> listOf("MO", "TU", "WE", "TH", "FR", "SA", "SU")
                }
                shortDayNames.forEach {
                    key(it) {
                        Text(
                            text = it,
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 11.sp,
                            color = palette.mutedMeta,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Grid Rows (read-only)
            val todayStr = todayDateString
            gridRows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (c in 0 until 7) {
                        val cell = if (c < row.size) row[c] else null
                        if (cell != null) {
                            key(cell.id) {
                                CalendarDayCell(
                                    dayNum = cell.dayNum,
                                    status = cell.status,
                                    habitColor = habitColor,
                                    isPastDate = cell.id.isNotBlank() && cell.id < todayStr,
                                    onCellClick = null,
                                    modifier = Modifier.weight(1f).aspectRatio(1f)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Legende mit kleinen Icons (Erreicht, Gescheitert, Ausstehend, Pausiert, optional Ruhetag)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CalendarLegendItem(
                        modifier = Modifier.weight(1f),
                        badgeBg = SuccessGreen,
                        badgeBorder = if (isEInk) Color(0xFF047857) else null,
                        iconVector = Icons.Default.Check,
                        iconTint = Color.White,
                        label = if (habit.isNegative) {
                            tr(language, "Erfolgreich (Clean)", "წარმატებული", "成功戒除", "Clean", "Réussi")
                        } else {
                            tr(language, "Erreicht", "დასრულებული", "已完成", "Completed", "Terminé")
                        },
                        mutedColor = palette.mutedMeta
                    )
                    CalendarLegendItem(
                        modifier = Modifier.weight(1f),
                        badgeBg = ErrorRed,
                        badgeBorder = if (isEInk) Color(0xFFB91C1C) else null,
                        iconVector = Icons.Default.Close,
                        iconTint = Color.White,
                        label = if (habit.isNegative) {
                            tr(language, "Rückfall", "ჩავარდნა", "破戒", "Relapse", "Rechute")
                        } else {
                            tr(language, "Gescheitert", "ვერ მოხერხდა", "未达成", "Failed", "Échoué")
                        },
                        mutedColor = palette.mutedMeta
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val pastPendingAmber = if (isLightMode || isEInk) Color(0xFFD97706) else Color(0xFFFACC15)
                    CalendarLegendItem(
                        modifier = Modifier.weight(1f),
                        badgeBg = pastPendingAmber.copy(alpha = if (isEInk) 0.16f else 0.22f),
                        badgeBorder = pastPendingAmber,
                        iconVector = Icons.Default.Schedule,
                        iconTint = pastPendingAmber,
                        label = tr(language, "Offen (Nachtragen)", "ღია (შევსება)", "待补录", "Open (Catch up)", "Ouvert (Rattrapage)"),
                        mutedColor = palette.mutedMeta
                    )
                    CalendarLegendItem(
                        modifier = Modifier.weight(1f),
                        badgeBg = HabitOrange,
                        badgeBorder = if (isEInk) Color(0xFFC2410C) else null,
                        iconVector = Icons.Default.FastForward,
                        iconTint = Color.White,
                        label = tr(language, "Pausiert / Skipped", "გამოტოვებული", "已暂停/跳过", "Paused / Skipped", "En pause / Ignoré"),
                        mutedColor = palette.mutedMeta
                    )
                }

                if (com.example.data.PeriodicStreakCalculator.isPeriodicHabit(habit)) {
                    val restBlue = if (isLightMode || isEInk) RestBlueLight else RestBlue
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CalendarLegendItem(
                            badgeBg = if (isEInk) palette.cardBg else restBlue.copy(alpha = 0.18f),
                            badgeBorder = restBlue,
                            iconRes = R.drawable.ic_moon,
                            iconTint = restBlue,
                            label = tr(language, "Ruhetag", "დასვენების დღე", "休息日", "Rest day", "Jour de repos"),
                            mutedColor = palette.mutedMeta
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarLegendItem(
    badgeBg: Color,
    badgeBorder: Color?,
    iconTint: Color,
    label: String,
    modifier: Modifier = Modifier,
    iconVector: ImageVector? = null,
    iconRes: Int? = null,
    mutedColor: Color = TextSecondary
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(badgeBg)
                .then(
                    if (badgeBorder != null) Modifier.border(1.2.dp, badgeBorder, CircleShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                iconVector != null -> Icon(
                    imageVector = iconVector,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(11.dp)
                )
                iconRes != null -> Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontFamily = FrequencyBodyFontFamily,
            fontSize = 11.sp,
            color = mutedColor
        )
    }
}
