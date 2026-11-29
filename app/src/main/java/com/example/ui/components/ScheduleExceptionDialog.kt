package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.HabitUiEngine
import com.example.ui.theme.*
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleExceptionSheet(
    language: String,
    accentColor: Color,
    allHabits: List<Habit>,
    allLogs: List<HabitLog>,
    initialDate: String,
    fixedHabit: Habit? = null,
    onAddSwap: (habitId: Int, activeDate: String, replacedDate: String) -> Unit,
    onAddBonus: (habitId: Int, activeDate: String) -> Unit,
    onRemoveException: (habitId: Int, dateStr: String) -> Unit,
    onDismiss: () -> Unit
) {
    val isEInk = LocalEInkMode.current
    val todayStr = remember { EffectiveDateHelper.todayString() }

    val selectableDatesForFixedHabit = remember(fixedHabit, allLogs, initialDate) {
        if (fixedHabit == null) emptyList()
        else {
            val today = try { LocalDate.parse(todayStr) } catch (_: Exception) { EffectiveDateHelper.today() }
            val result = mutableListOf<String>()
            for (offset in -3..13) {
                val dStr = today.plusDays(offset.toLong()).toString()
                val activeBase = isHabitActiveOnBaseSchedule(fixedHabit, dStr, allLogs)
                val swappedOut = HabitScheduleExceptionHelper.isSwappedOutOnDate(fixedHabit, dStr)
                val swappedIn = HabitScheduleExceptionHelper.isSwappedInOnDate(fixedHabit, dStr)
                val bonus = HabitScheduleExceptionHelper.isBonusOnDate(fixedHabit, dStr)
                if (!activeBase || swappedOut || swappedIn || bonus || dStr == initialDate) {
                    result.add(dStr)
                }
            }
            if (result.isEmpty()) listOf(initialDate) else result
        }
    }

    var targetDate by remember(fixedHabit?.id, initialDate) {
        mutableStateOf(
            if (fixedHabit != null) {
                val todayOffDay = !isHabitActiveOnDate(fixedHabit, todayStr, allLogs) &&
                    !HabitScheduleExceptionHelper.isBonusOnDate(fixedHabit, todayStr)
                if (todayOffDay) todayStr else selectableDatesForFixedHabit.firstOrNull { !isHabitActiveOnDate(fixedHabit, it, allLogs) } ?: initialDate
            } else {
                initialDate
            }
        )
    }

    var selectedHabitId by remember(fixedHabit?.id) { mutableStateOf(fixedHabit?.id) }
    var selectedMode by remember { mutableStateOf(HabitScheduleExceptionHelper.TYPE_SWAP) }
    var selectedSwapDate by remember { mutableStateOf<String?>(null) }

    val existingOnTargetDate = remember(allHabits, targetDate) {
        allHabits.filter { !it.isArchived }.mapNotNull { habit ->
            val ex = HabitScheduleExceptionHelper.parseExceptions(habit)
                .firstOrNull { it.activeDate == targetDate || it.replacedDate == targetDate }
            if (ex != null) habit to ex else null
        }
    }

    val eligibleHabitsForDay = remember(allHabits, allLogs, targetDate) {
        allHabits.filter { habit ->
            !habit.isArchived &&
                !(habit.isFinishable && habit.isCompletedGoal) &&
                !isHabitActiveOnDate(habit, targetDate, allLogs) &&
                !HabitScheduleExceptionHelper.isBonusOnDate(habit, targetDate) &&
                !HabitScheduleExceptionHelper.isSwappedOutOnDate(habit, targetDate)
        }
    }

    val activeHabit = remember(selectedHabitId, allHabits, fixedHabit) {
        fixedHabit ?: allHabits.find { it.id == selectedHabitId }
    }

    val candidateSwapDates = remember(activeHabit, targetDate, allLogs) {
        if (activeHabit == null) emptyList()
        else HabitScheduleExceptionHelper.findCandidateSwapDates(activeHabit, targetDate, allLogs)
    }

    LaunchedEffect(activeHabit?.id, targetDate, candidateSwapDates) {
        selectedSwapDate = candidateSwapDates.firstOrNull()
        selectedMode = if (candidateSwapDates.isNotEmpty()) {
            HabitScheduleExceptionHelper.TYPE_SWAP
        } else {
            HabitScheduleExceptionHelper.TYPE_BONUS
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = AppCard,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { StandardSheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(accentColor.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(
                            language,
                            "Ausnahme planen",
                            "გამონაკლისის დაგეგმვა",
                            "安排例外日期",
                            "Schedule Exception",
                            "Planifier une exception"
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (fixedHabit != null) {
                            fixedHabit.name
                        } else {
                            HabitUiEngine.formatDisplayDate(targetDate, language) +
                                " (${HabitScheduleExceptionHelper.formatShortDateWithWeekday(targetDate, language)})"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (fixedHabit != null && selectableDatesForFixedHabit.isNotEmpty()) {
                Text(
                    text = tr(language, "Zieltag wählen", "აირჩიეთ დღე", "选择目标日期", "Select target day", "Choisir le jour"),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selectableDatesForFixedHabit.forEach { dStr ->
                        val isSelected = dStr == targetDate
                        val chipLabel = if (dStr == todayStr) {
                            tr(language, "Heute", "დღეს", "今天", "Today", "Aujourd'hui") +
                                " · " + HabitScheduleExceptionHelper.formatShortDateWithWeekday(dStr, language)
                        } else {
                            HabitScheduleExceptionHelper.formatShortDateWithWeekday(dStr, language)
                        }
                        FilterChip(
                            selected = isSelected,
                            onClick = { targetDate = dStr },
                            label = { Text(chipLabel, fontSize = 12.sp) },
                            modifier = Modifier.testTag("exception_date_chip_$dStr")
                        )
                    }
                }
            }

            if (existingOnTargetDate.isNotEmpty() && (fixedHabit == null || existingOnTargetDate.any { it.first.id == fixedHabit.id })) {
                val filteredExisting = if (fixedHabit != null) existingOnTargetDate.filter { it.first.id == fixedHabit.id } else existingOnTargetDate
                Text(
                    text = tr(language, "Aktive Ausnahmen an diesem Tag", "აქტიური გამონაკლისები ამ დღეს", "当日已设例外", "Active exceptions on this day", "Exceptions actives ce jour"),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
                filteredExisting.forEach { (habit, ex) ->
                    val desc = if (ex.type == HabitScheduleExceptionHelper.TYPE_SWAP && !ex.replacedDate.isNullOrBlank()) {
                        val activeLabel = HabitScheduleExceptionHelper.formatShortDateWithWeekday(ex.activeDate, language)
                        val replacedLabel = HabitScheduleExceptionHelper.formatShortDateWithWeekday(ex.replacedDate, language)
                        "⇄ $activeLabel ↔ $replacedLabel"
                    } else {
                        "★ " + tr(language, "Bonus-Tag", "ბონუს დღე", "奖励日", "Bonus Day", "Jour bonus")
                    }
                    Surface(
                        color = if (isEInk) AppBg else ProgressTrack.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (isEInk) Color(0xFF111115) else AppBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = HabitIconMapping.getIcon(habit.icon),
                                contentDescription = null,
                                tint = HabitIconMapping.getColor(habit.color),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(habit.name, color = TextPrimary, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                Text(desc, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                            }
                            IconButton(
                                onClick = { onRemoveException(habit.id, ex.activeDate) },
                                modifier = Modifier.testTag("btn_undo_exception_${habit.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = tr(language, "Entfernen", "წაშლა", "移除", "Remove", "Supprimer"),
                                    tint = HabitRed
                                )
                            }
                        }
                    }
                }
            }

            if (fixedHabit == null) {
                Text(
                    text = tr(
                        language,
                        "Gewohnheit auswählen (heute nicht eingeplant)",
                        "აირჩიეთ ჩვევა (დღეს არ არის დაგეგმილი)",
                        "选择未在今天计划内的习惯",
                        "Choose an unscheduled habit",
                        "Choisir une habitude non prévue"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
                if (eligibleHabitsForDay.isEmpty()) {
                    Surface(
                        color = ProgressTrack.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = tr(
                                language,
                                "Alle Gewohnheiten sind für diesen Tag bereits aktiv.",
                                "ყველა ჩვევა უკვე აქტიურია ამ დღისთვის.",
                                "所有习惯今天均已在计划中。",
                                "All habits are already scheduled for this day.",
                                "Toutes les habitudes sont déjà prévues ce jour-là."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    eligibleHabitsForDay.forEach { habit ->
                        val isSelected = habit.id == selectedHabitId
                        val hColor = HabitIconMapping.getColor(habit.color)
                        Surface(
                            onClick = { selectedHabitId = habit.id },
                            color = if (isSelected) hColor.copy(alpha = 0.14f) else AppBg,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                if (isSelected) 1.5.dp else 1.dp,
                                if (isSelected) hColor else if (isEInk) Color(0xFF111115) else AppBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("exception_habit_option_${habit.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(hColor.copy(alpha = 0.16f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = HabitIconMapping.getIcon(habit.icon),
                                        contentDescription = null,
                                        tint = hColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = habit.name,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isSelected) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = hColor, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (activeHabit != null) {
                val isAlreadyRegularOrBonusOnTarget =
                    isHabitActiveOnDate(activeHabit, targetDate, allLogs) ||
                        HabitScheduleExceptionHelper.isBonusOnDate(activeHabit, targetDate)

                if (!isAlreadyRegularOrBonusOnTarget) {
                    HorizontalDivider(color = AppBorder)
                    Text(
                        text = tr(language, "Art der Ausnahme", "გამონაკლისის ტიპი", "例外类型", "Exception type", "Type d'exception"),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val swapSelected = selectedMode == HabitScheduleExceptionHelper.TYPE_SWAP
                        Surface(
                            onClick = { if (candidateSwapDates.isNotEmpty()) selectedMode = HabitScheduleExceptionHelper.TYPE_SWAP },
                            enabled = candidateSwapDates.isNotEmpty(),
                            color = if (swapSelected) HabitTeal.copy(alpha = 0.16f) else AppBg,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                if (swapSelected) 1.5.dp else 1.dp,
                                if (swapSelected) HabitTeal else if (isEInk) Color(0xFF111115) else AppBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_mode_swap")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = if (candidateSwapDates.isNotEmpty()) HabitTeal else TextSecondary, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = tr(language, "Tag tauschen", "დღის გაცვლა", "调换日期", "Swap Day", "Échanger"),
                                        fontWeight = FontWeight.Bold,
                                        color = if (candidateSwapDates.isNotEmpty()) TextPrimary else TextSecondary,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = tr(language, "Ersetzt einen regulären Tag ohne Strafe", "ცვლის დაგეგმილ დღეს ჯარიმის გარეშე", "替换一个计划日且不扣分", "Moves a regular day without penalty", "Déplace un jour prévu sans pénalité"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        val bonusSelected = selectedMode == HabitScheduleExceptionHelper.TYPE_BONUS
                        Surface(
                            onClick = { selectedMode = HabitScheduleExceptionHelper.TYPE_BONUS },
                            color = if (bonusSelected) HabitYellow.copy(alpha = 0.16f) else AppBg,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                if (bonusSelected) 1.5.dp else 1.dp,
                                if (bonusSelected) HabitYellow else if (isEInk) Color(0xFF111115) else AppBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_mode_bonus")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = HabitYellow, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = tr(language, "Bonus-Tag", "ბონუს დღე", "额外奖励日", "Bonus Day", "Jour bonus"),
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = tr(language, "Zählt positiv für Stats, nie als Fehlschlag", "პლუსი სტატისტიკაში, არასდროს ჯარიმა", "完成后计入统计，未完成不扣分", "Counts toward stats, never penalized", "Compte en positif, jamais pénalisé"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    if (selectedMode == HabitScheduleExceptionHelper.TYPE_SWAP && candidateSwapDates.isNotEmpty()) {
                        Text(
                            text = tr(language, "Welcher reguläre Tag fällt dafür weg?", "რომელი დღე გათავისუფლდეს?", "替换哪一个原定日期？", "Which regular day should be replaced?", "Quel jour habituel remplacer ?"),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            candidateSwapDates.forEach { candDate ->
                                val isChosen = candDate == selectedSwapDate
                                val label = tr(language, "statt ", "ნაცვლად ", "代替 ", "instead of ", "au lieu de ") +
                                    HabitScheduleExceptionHelper.formatShortDateWithWeekday(candDate, language)
                                FilterChip(
                                    selected = isChosen,
                                    onClick = { selectedSwapDate = candDate },
                                    label = { Text(label, fontSize = 12.sp) },
                                    modifier = Modifier.testTag("swap_candidate_chip_$candDate")
                                )
                            }
                        }
                    }

                    val canConfirm = if (selectedMode == HabitScheduleExceptionHelper.TYPE_SWAP) {
                        selectedSwapDate != null
                    } else true

                    Button(
                        onClick = {
                            if (selectedMode == HabitScheduleExceptionHelper.TYPE_SWAP && selectedSwapDate != null) {
                                onAddSwap(activeHabit.id, targetDate, selectedSwapDate!!)
                            } else {
                                onAddBonus(activeHabit.id, targetDate)
                            }
                            onDismiss()
                        },
                        enabled = canConfirm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_confirm_schedule_exception")
                    ) {
                        Icon(
                            imageVector = if (selectedMode == HabitScheduleExceptionHelper.TYPE_SWAP) Icons.Default.SwapHoriz else Icons.Default.Star,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (selectedMode == HabitScheduleExceptionHelper.TYPE_SWAP) {
                                tr(language, "Tag-Tausch speichern", "გაცვლის შენახვა", "保存日期调换", "Save Day Swap", "Enregistrer l'échange")
                            } else {
                                tr(language, "Als Bonus-Tag hinzufügen", "ბონუს დღედ დამატება", "添加为奖励日", "Add Bonus Day", "Ajouter comme jour bonus")
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

