package com.example.ui.screens.habitdetail
import com.frequent.habits.R

import androidx.compose.ui.res.painterResource

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
    onDayClick: (String) -> Unit,
    onInfoClick: (String, String) -> Unit
) {
    val isEInk = LocalEInkMode.current
    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                if (isEInk) 1.5.dp else 1.dp,
                if (isEInk) Color(0xFF111115) else AppBorder,
                RoundedCornerShape(20.dp)
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                val effectiveAccent = if (isEInk) Color(0xFF111115) else accentColor
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(effectiveAccent.copy(alpha = if (isEInk) 0.12f else 0.18f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_calendar),
                        contentDescription = "Kalender",
                        tint = effectiveAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr(language, "KALENDER-VERLAUF", "კალენდრის ისტორია", "日历历史记录", "CALENDAR HISTORY", "HISTORIQUE DU CALENDRIER"),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                InfoIconButton(
                    title = tr(language, "Monatskalender", "თვის კალენდარი", "月历", "Monthly Calendar", "Calendrier mensuel"),
                    explanation = tr(
                        language,
                        if (habit.isNegative) "Zeigt deinen Monatsverlauf. Tippe auf einen Tag, um den Status direkt zu ändern (Ausstehend -> Erfolgreich (Clean) -> Rückfall)." else "Zeigt deinen Monatsverlauf. Tippe auf einen Tag, um den Status direkt zu ändern (Ausstehend -> Erreicht -> Gescheitert).",
                        "აჩვენებს თქვენი თვის ისტორიას. შეეხეთ დღეს სტატუსის შესაცვლელად.",
                        "显示您的月度记录。轻触某一天可直接切换状态。",
                        if (habit.isNegative) "Shows your monthly history. Tap any day to cycle status (Pending -> Clean -> Relapse)." else "Shows your monthly history. Tap any day to cycle status (Pending -> Completed -> Failed).",
                        if (habit.isNegative) "Affiche votre historique mensuel. Touchez un jour pour changer son statut (En attente -> Réussi -> Rechute)." else "Affiche votre historique mensuel. Touchez un jour pour changer son statut (En attente -> Terminé -> Échoué)."
                    ),
                    onClick = onInfoClick
                )
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_touch_app),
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

            Spacer(modifier = Modifier.height(14.dp))

            // Month navigation row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPrevMonth,
                    enabled = canPrevMonth
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_left),
                        contentDescription = "Previous Month",
                        tint = if (canPrevMonth) TextSecondary else TextSecondary.copy(alpha = 0.3f)
                    )
                }
                Text(
                    text = monthName,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onNextMonth,
                    enabled = canNextMonth
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_right),
                        contentDescription = "Next Month",
                        tint = if (canNextMonth) TextSecondary else TextSecondary.copy(alpha = 0.3f)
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
                    else -> listOf("MO", "TU", "WE", "TH", "FR", "SA", "SU")
                }
                shortDayNames.forEach {
                    key(it) {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Grid Rows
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
                                    onCellClick = if (cell.id.isNotBlank()) { { onDayClick(cell.id) } } else null,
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
                        badgeBg = if (isEInk) Color(0xFF111115) else SuccessGreen,
                        badgeBorder = null,
                        iconVector = Icons.Default.Check,
                        iconTint = Color.White,
                        label = if (habit.isNegative) {
                            tr(language, "Erfolgreich (Clean)", "წარმატებული", "成功戒除", "Clean", "Réussi")
                        } else {
                            tr(language, "Erreicht", "დასრულებული", "已完成", "Completed", "Terminé")
                        }
                    )
                    CalendarLegendItem(
                        modifier = Modifier.weight(1f),
                        badgeBg = if (isEInk) Color(0xFF3F3F46) else ErrorRed,
                        badgeBorder = if (isEInk) Color(0xFF111115) else null,
                        iconVector = Icons.Default.Close,
                        iconTint = Color.White,
                        label = if (habit.isNegative) {
                            tr(language, "Rückfall", "ჩავარდნა", "破戒", "Relapse", "Rechute")
                        } else {
                            tr(language, "Gescheitert", "ვერ მოხერხდა", "未达成", "Failed", "Échoué")
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CalendarLegendItem(
                        modifier = Modifier.weight(1f),
                        badgeBg = if (isEInk) Color(0xFFE4E4E7) else HabitYellow,
                        badgeBorder = if (isEInk) Color(0xFF111115) else null,
                        iconVector = Icons.Default.Schedule,
                        iconTint = Color(0xFF111115),
                        label = tr(language, "Ausstehend", "მომლოდინე", "待完成", "Pending", "En attente")
                    )
                    CalendarLegendItem(
                        modifier = Modifier.weight(1f),
                        badgeBg = if (isEInk) Color(0xFFA1A1AA) else HabitOrange,
                        badgeBorder = if (isEInk) Color(0xFF111115) else null,
                        iconVector = Icons.Default.FastForward,
                        iconTint = if (isEInk) Color(0xFF111115) else Color.White,
                        label = tr(language, "Pausiert / Skipped", "გამოტოვებული", "已暂停/跳过", "Paused / Skipped", "En pause / Ignoré")
                    )
                }

                if (com.example.data.PeriodicStreakCalculator.isPeriodicHabit(habit)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CalendarLegendItem(
                            badgeBg = if (isEInk) AppCard else SuccessGreen.copy(alpha = 0.14f),
                            badgeBorder = if (isEInk) Color(0xFF111115) else SuccessGreen,
                            iconRes = R.drawable.ic_moon,
                            iconTint = if (isEInk) Color(0xFF111115) else SuccessGreen,
                            label = tr(language, "Ruhetag", "დასვენების დღე", "休息日", "Rest day", "Jour de repos")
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
    iconRes: Int? = null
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
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}
