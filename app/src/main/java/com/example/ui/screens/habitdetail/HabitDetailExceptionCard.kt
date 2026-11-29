package com.example.ui.screens.habitdetail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.tr
import com.example.ui.components.InfoIconButton
import com.example.ui.components.ScheduleExceptionSheet
import com.example.ui.theme.*

@Composable
fun HabitDetailExceptionCard(
    habit: Habit,
    allHabits: List<Habit>,
    logs: List<HabitLog>,
    accentColor: Color,
    language: String,
    onAddSwap: (habitId: Int, activeDate: String, replacedDate: String) -> Unit,
    onAddBonus: (habitId: Int, activeDate: String) -> Unit,
    onRemoveException: (habitId: Int, dateStr: String) -> Unit,
    onInfoClick: (String, String) -> Unit
) {
    val exceptions = remember(habit.scheduleExceptions) {
        HabitScheduleExceptionHelper.parseExceptions(habit).sortedByDescending { it.activeDate }
    }
    if (!HabitScheduleExceptionHelper.supportsScheduleException(habit) && exceptions.isEmpty()) {
        return
    }

    val isEInk = LocalEInkMode.current
    val todayStr = remember { EffectiveDateHelper.todayString() }
    val isTodayOffDay = remember(habit, logs, todayStr) {
        !isHabitActiveOnDate(habit, todayStr, logs) &&
            !HabitScheduleExceptionHelper.isBonusOnDate(habit, todayStr)
    }

    var showExceptionSheet by remember { mutableStateOf(false) }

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
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(accentColor.copy(alpha = 0.18f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr(
                        language,
                        "AUSNAHMEN (TAUSCH & BONUS)",
                        "გამონაკლისები (გაცვლა და ბონუსი)",
                        "日程例外（调换与奖励日）",
                        "EXCEPTIONS (SWAP & BONUS)",
                        "EXCEPTIONS (ÉCHANGE & BONUS)"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                InfoIconButton(
                    title = tr(language, "Ausnahme-Regeln", "გამონაკლისის წესები", "例外规则", "Schedule Exceptions", "Règles d'exception"),
                    explanation = tr(
                        language,
                        "Tag-Tausch verschiebt einen regulären Termin auf einen freien Tag ohne Strafe. Ein Bonus-Tag zählt extra für deine Streak & Statistik, bricht bei Auslassen aber nie deine Serie.",
                        "დღის გაცვლა გადააქვს დაგეგმილ დღეს ჯარიმის გარეშე. ბონუს დღე დადებითად მოქმედებს სტატისტიკაზე და არასდროს წყვეტს სერიას.",
                        "调换日期可将原定计划移到其他空闲日且无扣分；奖励日计入连胜和统计，即使未完成也不会中断连胜。",
                        "Swapping moves a scheduled day onto a free day without penalty. A Bonus day counts positively toward streaks & stats, and never penalizes if left undone.",
                        "L'échange déplace un jour prévu sur un autre jour sans pénalité. Un jour bonus compte en positif sans jamais pénaliser s'il reste non fait."
                    ),
                    onClick = onInfoClick
                )
            }

            if (exceptions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    exceptions.take(5).forEach { ex ->
                        val isSwap = ex.type == HabitScheduleExceptionHelper.TYPE_SWAP && !ex.replacedDate.isNullOrBlank()
                        val tint = if (isSwap) HabitTeal else HabitYellow
                        val label = if (isSwap) {
                            tr(language, "Tausch: ", "გაცვლა: ", "调换：", "Swap: ", "Échange : ") +
                                HabitScheduleExceptionHelper.formatShortDateWithWeekday(ex.activeDate, language) +
                                " ↔ " +
                                HabitScheduleExceptionHelper.formatShortDateWithWeekday(ex.replacedDate!!, language)
                        } else {
                            tr(language, "Bonus: ", "ბონუსი: ", "奖励：", "Bonus: ", "Bonus : ") +
                                HabitScheduleExceptionHelper.formatShortDateWithWeekday(ex.activeDate, language)
                        }

                        Surface(
                            color = if (isEInk) AppBg else tint.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (isEInk) Color(0xFF111115) else tint.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isSwap) Icons.Default.SwapHoriz else Icons.Default.Star,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onRemoveException(habit.id, ex.activeDate) },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("btn_detail_remove_exception_${ex.activeDate}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = tr(language, "Entfernen", "წაშლა", "移除", "Remove", "Supprimer"),
                                        tint = TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = tr(
                        language,
                        "Möchtest du an einem eigentlich freien Tag aktiv sein oder einen Tag verschieben?",
                        "გსურთ თავისუფალ დღეს ვარჯიში ან დღის გადატანა?",
                        "想在休息日额外打卡或调整某天日程吗？",
                        "Want to train on an off-day or swap a scheduled day?",
                        "Envie de pratiquer un jour libre ou d'échanger un jour ?"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            if (HabitScheduleExceptionHelper.supportsScheduleException(habit)) {
                OutlinedButton(
                    onClick = { showExceptionSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (isEInk) Color(0xFF111115) else accentColor.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_detail_schedule_exception")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = if (isEInk) TextPrimary else accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isTodayOffDay) {
                            tr(language, "Für heute einplanen (Tausch / Bonus)", "დღეისთვის დაგეგმვა (გაცვლა / ბონუსი)", "安排到今天（调换 / 奖励）", "Schedule for today (Swap / Bonus)", "Planifier pour aujourd'hui (Échange / Bonus)")
                        } else {
                            tr(language, "Ausnahme planen (Tausch / Bonus)", "გამონაკლისის დაგეგმვა", "安排例外（调换 / 奖励）", "Schedule Exception (Swap / Bonus)", "Planifier une exception (Échange / Bonus)")
                        },
                        color = if (isEInk) TextPrimary else accentColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }

    if (showExceptionSheet) {
        ScheduleExceptionSheet(
            language = language,
            accentColor = accentColor,
            allHabits = allHabits,
            allLogs = logs,
            initialDate = todayStr,
            fixedHabit = habit,
            onAddSwap = onAddSwap,
            onAddBonus = onAddBonus,
            onRemoveException = onRemoveException,
            onDismiss = { showExceptionSheet = false }
        )
    }
}
