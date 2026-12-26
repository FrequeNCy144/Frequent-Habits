package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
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
import java.time.YearMonth

private enum class SwapCalendarStep {
    PICK_FROM,
    PICK_TO
}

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
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val isDark = palette.isDark
    val cardTier3 = if (isEInk) palette.cardBg else palette.elevatedBg
    val borderColor = palette.border
    val effectiveAccent = palette.accent
    val effectiveTeal = if (isEInk) Color(0xFF111115) else HabitTeal
    val effectiveYellow = if (isEInk) Color(0xFF111115) else HabitYellow
    val effectiveRed = if (isEInk) Color(0xFF3F3F46) else HabitRed

    val todayDate = remember { EffectiveDateHelper.today() }
    val todayStr = remember(todayDate) { todayDate.toString() }
    val initialLocalDate = remember(initialDate) {
        try { LocalDate.parse(initialDate) } catch (_: Exception) { todayDate }
    }

    var selectedHabitId by remember(fixedHabit?.id) { mutableStateOf(fixedHabit?.id) }
    val activeHabit = remember(selectedHabitId, allHabits, fixedHabit) {
        fixedHabit ?: allHabits.find { it.id == selectedHabitId }
    }

    val activeHabitLogs = remember(activeHabit?.id, allLogs) {
        if (activeHabit == null) emptyList() else allLogs.filter { it.habitId == activeHabit.id }
    }
    val completedDates = remember(activeHabit?.id, activeHabitLogs) {
        if (activeHabit == null) emptySet()
        else activeHabitLogs.asSequence()
            .filter { isLogCompleted(activeHabit, it) }
            .map { it.date }
            .toHashSet()
    }
    val activeStartDate = remember(activeHabit?.id, todayDate) {
        if (activeHabit == null) todayDate
        else habitStartLocalDate(activeHabit, todayDate)
    }

    val isFlexibleInterval = remember(activeHabit?.id, activeHabit?.frequency, activeHabit?.specificDays) {
        activeHabit != null && com.example.data.HabitSchedulePatternHelper.isFlexibleIntervalHabit(activeHabit)
    }

    fun isMovableScheduledDay(habit: Habit, d: LocalDate, dStr: String): Boolean {
        if (d.isBefore(habitStartLocalDate(habit, todayDate))) return false
        if (completedDates.contains(dStr)) return false
        if (HabitScheduleExceptionHelper.isSwappedOutOnDate(habit, dStr)) return false
        if (HabitScheduleExceptionHelper.isSwappedInOnDate(habit, dStr)) return false
        return isHabitActiveOnBaseSchedule(habit, dStr, activeHabitLogs)
    }

    fun isValidSwapTargetDay(habit: Habit, d: LocalDate, dStr: String, fromDateStr: String?): Boolean {
        if (d.isBefore(habitStartLocalDate(habit, todayDate))) return false
        if (dStr == fromDateStr) return false
        if (completedDates.contains(dStr)) return false
        if (HabitScheduleExceptionHelper.isSwappedInOnDate(habit, dStr)) return false
        if (HabitScheduleExceptionHelper.isSwappedOutOnDate(habit, dStr)) return false
        if (HabitScheduleExceptionHelper.isBonusOnDate(habit, dStr)) return false
        return if (isFlexibleInterval) {
            true
        } else {
            !isHabitActiveOnBaseSchedule(habit, dStr, activeHabitLogs)
        }
    }

    fun isValidBonusDay(habit: Habit, d: LocalDate, dStr: String): Boolean {
        if (d.isBefore(habitStartLocalDate(habit, todayDate))) return false
        if (completedDates.contains(dStr)) return false
        if (HabitScheduleExceptionHelper.isSwappedOutOnDate(habit, dStr)) return false
        if (HabitScheduleExceptionHelper.isBonusOnDate(habit, dStr)) return false
        return !isHabitActiveOnDate(habit, dStr, activeHabitLogs)
    }

    var selectedMode by remember { mutableStateOf(HabitScheduleExceptionHelper.TYPE_SWAP) }
    var swapFromDate by remember(activeHabit?.id, initialDate) { mutableStateOf<String?>(null) }
    var swapToDate by remember(activeHabit?.id, initialDate) { mutableStateOf<String?>(null) }
    var bonusDate by remember(activeHabit?.id, initialDate) { mutableStateOf<String?>(null) }
    var swapStep by remember(activeHabit?.id, initialDate) { mutableStateOf(SwapCalendarStep.PICK_TO) }
    var displayedMonth by remember(initialLocalDate) { mutableStateOf(YearMonth.from(initialLocalDate)) }

    LaunchedEffect(activeHabit?.id, initialDate, fixedHabit != null) {
        val h = activeHabit ?: return@LaunchedEffect
        if (fixedHabit != null) {
            val initMovable = isMovableScheduledDay(h, initialLocalDate, initialDate)
            val initFreeForBonus = isValidBonusDay(h, initialLocalDate, initialDate)
            if (initMovable) {
                swapFromDate = initialDate
                swapToDate = null
                swapStep = SwapCalendarStep.PICK_TO
                selectedMode = HabitScheduleExceptionHelper.TYPE_SWAP
            } else {
                swapToDate = if (!isHabitActiveOnDate(h, initialDate, activeHabitLogs)) initialDate else null
                swapFromDate = HabitScheduleExceptionHelper.findCandidateSwapDates(h, initialDate, activeHabitLogs, 1).firstOrNull()
                swapStep = if (swapToDate == null) SwapCalendarStep.PICK_TO else SwapCalendarStep.PICK_FROM
                selectedMode = HabitScheduleExceptionHelper.TYPE_SWAP
            }
            bonusDate = if (initFreeForBonus) initialDate else null
        } else {
            swapToDate = initialDate
            swapFromDate = HabitScheduleExceptionHelper.findCandidateSwapDates(h, initialDate, activeHabitLogs, 1).firstOrNull()
            swapStep = SwapCalendarStep.PICK_FROM
            bonusDate = initialDate
            selectedMode = if (swapFromDate != null) HabitScheduleExceptionHelper.TYPE_SWAP else HabitScheduleExceptionHelper.TYPE_BONUS
        }
        displayedMonth = YearMonth.from(initialLocalDate)
    }

    val existingExceptionsList = remember(allHabits, activeHabit?.id, initialDate, fixedHabit != null) {
        if (fixedHabit != null) {
            HabitScheduleExceptionHelper.parseExceptions(fixedHabit)
                .sortedBy { it.activeDate }
                .map { fixedHabit to it }
        } else {
            allHabits.filter { !it.isArchived }.mapNotNull { habit ->
                val ex = HabitScheduleExceptionHelper.parseExceptions(habit)
                    .firstOrNull { it.activeDate == initialDate || it.replacedDate == initialDate }
                if (ex != null) habit to ex else null
            }
        }
    }

    val eligibleHabitsForDay = remember(allHabits, allLogs, initialDate) {
        allHabits.filter { habit ->
            HabitScheduleExceptionHelper.supportsScheduleException(habit) &&
                !isHabitActiveOnDate(habit, initialDate, allLogs) &&
                !HabitScheduleExceptionHelper.isBonusOnDate(habit, initialDate) &&
                !HabitScheduleExceptionHelper.isSwappedOutOnDate(habit, initialDate)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = palette.cardBg,
        shape = FrequencyShapes.SheetShape,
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
                        .background(
                            if (isEInk) palette.elevatedBg else effectiveTeal.copy(alpha = 0.16f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = null,
                        tint = effectiveTeal,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(
                            language,
                            "Tag verschieben / Bonus-Tag",
                            "დღის გადატანა / ბონუსი",
                            "调整日期 / 奖励日",
                            "Move Day / Bonus Day",
                            "Déplacer / Jour bonus"
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = FrequencyDisplayFontFamily,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (fixedHabit != null) {
                            fixedHabit.name
                        } else {
                            HabitUiEngine.formatDisplayDate(initialDate, language) +
                                " (${HabitScheduleExceptionHelper.formatShortDateWithWeekday(initialDate, language)})"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FrequencyBodyFontFamily,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (existingExceptionsList.isNotEmpty()) {
                Text(
                    text = if (fixedHabit != null) {
                        tr(language, "Aktive Ausnahmen", "აქტიური გამონაკლისები", "当前例外", "Active Exceptions", "Exceptions actives")
                    } else {
                        tr(language, "Aktive Ausnahmen an diesem Tag", "აქტიური გამონაკლისები ამ დღეს", "当日已设例外", "Active Exceptions on This Day", "Exceptions actives ce jour")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FrequencyDisplayFontFamily,
                    color = palette.mutedMeta,
                    fontWeight = FontWeight.Bold
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    existingExceptionsList.forEach { (habit, ex) ->
                        val isSwap = ex.type == HabitScheduleExceptionHelper.TYPE_SWAP && !ex.replacedDate.isNullOrBlank()
                        val tint = if (isSwap) effectiveTeal else effectiveYellow
                        val desc = if (isSwap) {
                            val fromLabel = HabitScheduleExceptionHelper.formatShortDateWithWeekday(ex.replacedDate!!, language)
                            val toLabel = HabitScheduleExceptionHelper.formatShortDateWithWeekday(ex.activeDate, language)
                            "⇄ $fromLabel ➔ $toLabel"
                        } else {
                            "★ " + tr(language, "Bonus", "ბონუსი", "奖励日", "Bonus", "Bonus") +
                                " · " + HabitScheduleExceptionHelper.formatShortDateWithWeekday(ex.activeDate, language)
                        }
                        Surface(
                            color = cardTier3,
                            shape = FrequencyShapes.ControlShape,
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(if (isEInk) AppCard else tint.copy(alpha = 0.16f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isSwap) Icons.Default.SwapHoriz else Icons.Default.Star,
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (fixedHabit != null) desc else habit.name,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (fixedHabit == null) {
                                        Text(
                                            text = desc,
                                            color = TextSecondary,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { onRemoveException(habit.id, ex.activeDate) },
                                    shape = CircleShape,
                                    color = palette.cardBg,
                                    border = BorderStroke(1.dp, borderColor),
                                    modifier = Modifier
                                        .size(34.dp)
                                        .testTag("btn_undo_exception_${habit.id}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = tr(language, "Entfernen", "წაშლა", "移除", "Remove", "Supprimer"),
                                            tint = effectiveRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (fixedHabit == null) {
                Text(
                    text = tr(
                        language,
                        "Gewohnheit auswählen",
                        "აირჩიეთ ჩვევა",
                        "选择习惯",
                        "Choose Habit",
                        "Choisir une habitude"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FrequencyDisplayFontFamily,
                    color = palette.mutedMeta,
                    fontWeight = FontWeight.Bold
                )
                if (eligibleHabitsForDay.isEmpty()) {
                    Surface(
                        color = cardTier3,
                        shape = FrequencyShapes.ControlShape,
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = tr(
                                language,
                                "Alle passenden Gewohnheiten sind für diesen Tag bereits aktiv.",
                                "ყველა შესაფერისი ჩვევა უკვე აქტიურია ამ დღისთვის.",
                                "所有符合条件的习惯今天均已在计划中。",
                                "All eligible habits are already scheduled for this day.",
                                "Toutes les habitudes compatibles sont déjà prévues ce jour."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = FrequencyBodyFontFamily,
                            color = TextSecondary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        eligibleHabitsForDay.forEach { habit ->
                            val isSelected = habit.id == selectedHabitId
                            val hColor = if (isEInk) Color(0xFF111115) else HabitIconMapping.getColor(habit.color)
                            Surface(
                                onClick = { selectedHabitId = habit.id },
                                color = if (isSelected && !isEInk) hColor.copy(alpha = 0.16f) else cardTier3,
                                shape = FrequencyShapes.ControlShape,
                                border = BorderStroke(
                                    if (isSelected) 1.5.dp else 1.dp,
                                    if (isSelected) hColor else borderColor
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
                                            .background(
                                                if (isEInk) palette.cardBg else hColor.copy(alpha = 0.16f),
                                                CircleShape
                                            ),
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
                                        fontFamily = FrequencyDisplayFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = hColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (activeHabit != null) {
                HorizontalDivider(color = palette.borderSubtle)

                Text(
                    text = tr(language, "Art der Ausnahme", "გამონაკლისის ტიპი", "例外类型", "Exception Type", "Type d'exception"),
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FrequencyDisplayFontFamily,
                    color = palette.mutedMeta,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val swapSelected = selectedMode == HabitScheduleExceptionHelper.TYPE_SWAP
                    Surface(
                        onClick = { selectedMode = HabitScheduleExceptionHelper.TYPE_SWAP },
                        color = if (swapSelected && !isEInk) effectiveTeal.copy(alpha = 0.16f) else cardTier3,
                        shape = FrequencyShapes.CardShape,
                        border = BorderStroke(
                            if (swapSelected) 1.5.dp else 1.dp,
                            if (swapSelected) effectiveTeal else borderColor
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("btn_mode_swap")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = null,
                                    tint = effectiveTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = tr(language, "Tag tauschen", "დღის გაცვლა", "调换日期", "Swap Day", "Échanger"),
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = tr(
                                    language,
                                    "Termin auf anderen Tag legen (alter Tag wird grau)",
                                    "დღის გადატანა სხვა დღეს ჯარიმის გარეშე",
                                    "将原定日移至其他日期（原日变灰）",
                                    "Move a due day to another day (old day dims)",
                                    "Déplace un jour prévu (l'ancien jour est grisé)"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    val bonusSelected = selectedMode == HabitScheduleExceptionHelper.TYPE_BONUS
                    Surface(
                        onClick = { selectedMode = HabitScheduleExceptionHelper.TYPE_BONUS },
                        color = if (bonusSelected && !isEInk) effectiveYellow.copy(alpha = 0.16f) else cardTier3,
                        shape = FrequencyShapes.CardShape,
                        border = BorderStroke(
                            if (bonusSelected) 1.5.dp else 1.dp,
                            if (bonusSelected) effectiveYellow else borderColor
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("btn_mode_bonus")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = effectiveYellow,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = tr(language, "Bonus-Tag", "ბონუს დღე", "奖励日", "Bonus Day", "Jour bonus"),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = tr(
                                    language,
                                    "Extra-Tag für Stats, ohne Termin wegzunehmen",
                                    "დამატებითი დღე სტატისტიკისთვის",
                                    "额外打卡计入统计，不替代原计划",
                                    "Extra credit day without removing another day",
                                    "Jour bonus en plus sans retirer d'autre jour"
                                ),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }

                // Swap interactive From -> To selector pills (when fixedHabit != null)
                if (selectedMode == HabitScheduleExceptionHelper.TYPE_SWAP) {
                    if (fixedHabit != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isPickingFrom = swapStep == SwapCalendarStep.PICK_FROM
                            Surface(
                                onClick = { swapStep = SwapCalendarStep.PICK_FROM },
                                color = if (isPickingFrom && !isEInk) effectiveTeal.copy(alpha = 0.16f) else cardTier3,
                                shape = FrequencyShapes.ControlShape,
                                border = BorderStroke(
                                    if (isPickingFrom) 1.5.dp else 1.dp,
                                    if (isPickingFrom) effectiveTeal else borderColor
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_swap_pick_from")
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text(
                                        text = tr(language, "Von (wird frei)", "საიდან", "移出日期", "From (clears)", "De (libéré)"),
                                        fontFamily = FrequencyDisplayFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isPickingFrom) effectiveTeal else TextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = swapFromDate?.let {
                                            HabitScheduleExceptionHelper.formatShortDateWithWeekday(it, language)
                                        } ?: tr(language, "Tag wählen", "აირჩიეთ", "选择日期", "Pick day", "Choisir"),
                                        fontFamily = FrequencyDisplayFontFamily,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (swapFromDate != null) TextPrimary else TextSecondary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )

                            val isPickingTo = swapStep == SwapCalendarStep.PICK_TO
                            Surface(
                                onClick = { swapStep = SwapCalendarStep.PICK_TO },
                                color = if (isPickingTo && !isEInk) effectiveTeal.copy(alpha = 0.16f) else cardTier3,
                                shape = FrequencyShapes.ControlShape,
                                border = BorderStroke(
                                    if (isPickingTo) 1.5.dp else 1.dp,
                                    if (isPickingTo) effectiveTeal else borderColor
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_swap_pick_to")
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text(
                                        text = tr(language, "Nach (neuer Tag)", "სად", "移入日期", "To (new day)", "Vers (nouveau)"),
                                        fontFamily = FrequencyDisplayFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isPickingTo) effectiveTeal else TextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = swapToDate?.let {
                                            HabitScheduleExceptionHelper.formatShortDateWithWeekday(it, language)
                                        } ?: tr(language, "Im Kalender tippen", "შეეხეთ კალენდარს", "点击日历选择", "Tap calendar", "Toucher le calendrier"),
                                        fontFamily = FrequencyDisplayFontFamily,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (swapToDate != null) TextPrimary else TextSecondary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    } else {
                        // Opened from DayOverview: swapToDate is fixed to initialDate; pick swapFromDate on calendar
                        Text(
                            text = tr(
                                language,
                                "Welcher reguläre Termin wandert auf diesen Tag?",
                                "რომელი დაგეგმილი დღე გადმოვიდეს?",
                                "将哪个原定日期调换到这一天？",
                                "Which regular day should move onto this day?",
                                "Quel jour habituel déplacer vers ce jour ?"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Calendar for Swap
                    val activeAccentForCalendar = effectiveTeal
                    AppMonthCalendar(
                        displayedMonth = displayedMonth,
                        onMonthChange = { displayedMonth = it },
                        language = language,
                        todayDate = todayDate,
                        accentColor = activeAccentForCalendar,
                        minMonth = YearMonth.from(activeStartDate),
                        maxMonth = YearMonth.from(todayDate.plusMonths(3)),
                        dayStyleProvider = { d ->
                            val dStr = d.toString()
                            val isSelectedFrom = dStr == swapFromDate
                            val isSelectedTo = dStr == swapToDate
                            val isMovable = isMovableScheduledDay(activeHabit, d, dStr)
                            val isValidTarget = isValidSwapTargetDay(activeHabit, d, dStr, swapFromDate)
                            val isExistingSwappedOut = HabitScheduleExceptionHelper.isSwappedOutOnDate(activeHabit, dStr)
                            val isExistingSwappedIn = HabitScheduleExceptionHelper.isSwappedInOnDate(activeHabit, dStr)
                            val isExistingBonus = HabitScheduleExceptionHelper.isBonusOnDate(activeHabit, dStr)

                            val pickingFromNow = fixedHabit == null || swapStep == SwapCalendarStep.PICK_FROM
                            val enabled = if (pickingFromNow) {
                                isMovable && dStr != swapToDate
                            } else {
                                isValidTarget
                            }

                            when {
                                isSelectedTo -> AppCalendarDayStyle(
                                    fillColor = effectiveTeal,
                                    borderColor = effectiveTeal,
                                    textColor = if (isEInk || effectiveTeal.luminance() <= 0.58f) Color.White else Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    enabled = true
                                )
                                isSelectedFrom -> AppCalendarDayStyle(
                                    fillColor = if (isEInk) AppCard else effectiveTeal.copy(alpha = 0.2f),
                                    borderColor = effectiveTeal,
                                    isDashedBorder = true,
                                    textColor = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    enabled = true
                                )
                                isExistingSwappedOut -> AppCalendarDayStyle(
                                    fillColor = Color.Transparent,
                                    borderColor = TextSecondary.copy(alpha = 0.5f),
                                    isDashedBorder = true,
                                    textColor = TextSecondary,
                                    enabled = false
                                )
                                isExistingSwappedIn -> AppCalendarDayStyle(
                                    fillColor = if (isEInk) AppCard else effectiveTeal.copy(alpha = 0.14f),
                                    borderColor = effectiveTeal.copy(alpha = 0.55f),
                                    textColor = TextPrimary,
                                    badgeDotColor = effectiveTeal,
                                    enabled = false
                                )
                                isExistingBonus -> AppCalendarDayStyle(
                                    fillColor = if (isEInk) AppCard else effectiveYellow.copy(alpha = 0.14f),
                                    borderColor = effectiveYellow.copy(alpha = 0.55f),
                                    textColor = TextPrimary,
                                    badgeDotColor = effectiveYellow,
                                    enabled = false
                                )
                                isMovable -> AppCalendarDayStyle(
                                    fillColor = if (pickingFromNow && !isEInk) effectiveAccent.copy(alpha = 0.12f) else Color.Transparent,
                                    borderColor = if (pickingFromNow) effectiveTeal.copy(alpha = 0.7f) else AppBorder,
                                    textColor = TextPrimary,
                                    fontWeight = if (pickingFromNow) FontWeight.SemiBold else FontWeight.Medium,
                                    badgeDotColor = if (!pickingFromNow) effectiveAccent.copy(alpha = 0.7f) else null,
                                    enabled = enabled
                                )
                                else -> AppCalendarDayStyle(
                                    fillColor = Color.Transparent,
                                    borderColor = Color.Transparent,
                                    textColor = TextPrimary,
                                    enabled = enabled
                                )
                            }
                        },
                        onDayClick = { clicked ->
                            val dStr = clicked.toString()
                            if (fixedHabit == null || swapStep == SwapCalendarStep.PICK_FROM) {
                                swapFromDate = dStr
                                if (fixedHabit != null && swapToDate == null) {
                                    swapStep = SwapCalendarStep.PICK_TO
                                }
                            } else {
                                swapToDate = dStr
                            }
                        }
                    )
                } else {
                    // Bonus mode
                    if (fixedHabit != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = tr(
                                    language,
                                    "Freien Tag für Bonus wählen",
                                    "აირჩიეთ თავისუფალი დღე",
                                    "选择奖励日",
                                    "Pick a free day for Bonus",
                                    "Choisir un jour libre pour le bonus"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            if (bonusDate != null) {
                                Surface(
                                    color = if (isEInk) cardTier3 else effectiveYellow.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, effectiveYellow)
                                ) {
                                    Text(
                                        text = "★ " + HabitScheduleExceptionHelper.formatShortDateWithWeekday(bonusDate!!, language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isEInk || isDark) TextPrimary else Color(0xFF92400E),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        AppMonthCalendar(
                            displayedMonth = displayedMonth,
                            onMonthChange = { displayedMonth = it },
                            language = language,
                            todayDate = todayDate,
                            accentColor = effectiveYellow,
                            minMonth = YearMonth.from(activeStartDate),
                            maxMonth = YearMonth.from(todayDate.plusMonths(3)),
                            dayStyleProvider = { d ->
                                val dStr = d.toString()
                                val isSelectedBonus = dStr == bonusDate
                                val isValidBonus = isValidBonusDay(activeHabit, d, dStr)
                                val isScheduled = isHabitActiveOnDate(activeHabit, dStr, activeHabitLogs)
                                val isExistingBonus = HabitScheduleExceptionHelper.isBonusOnDate(activeHabit, dStr)
                                when {
                                    isSelectedBonus -> AppCalendarDayStyle(
                                        fillColor = effectiveYellow,
                                        borderColor = effectiveYellow,
                                        textColor = if (isEInk) Color.White else Color(0xFF111115),
                                        fontWeight = FontWeight.Bold,
                                        enabled = true
                                    )
                                    isExistingBonus -> AppCalendarDayStyle(
                                        fillColor = if (isEInk) AppCard else effectiveYellow.copy(alpha = 0.16f),
                                        borderColor = effectiveYellow.copy(alpha = 0.6f),
                                        textColor = TextPrimary,
                                        badgeDotColor = effectiveYellow,
                                        enabled = false
                                    )
                                    isScheduled -> AppCalendarDayStyle(
                                        fillColor = Color.Transparent,
                                        borderColor = AppBorder,
                                        textColor = TextSecondary,
                                        enabled = false
                                    )
                                    else -> AppCalendarDayStyle(
                                        fillColor = Color.Transparent,
                                        borderColor = Color.Transparent,
                                        textColor = TextPrimary,
                                        enabled = isValidBonus
                                    )
                                }
                            },
                            onDayClick = { clicked ->
                                bonusDate = clicked.toString()
                            }
                        )
                    }
                }

                // Compact calendar legend
                if (selectedMode == HabitScheduleExceptionHelper.TYPE_SWAP || fixedHabit != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(modifier = Modifier.size(6.dp).background(effectiveAccent, CircleShape))
                            Text(
                                text = tr(language, "Heute", "დღეს", "今天", "Today", "Aujourd'hui"),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(effectiveTeal.copy(alpha = 0.25f), CircleShape)
                            )
                            Text(
                                text = tr(language, "Geplant", "დაგეგმილი", "原计划日", "Scheduled", "Prévu"),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        if (selectedMode == HabitScheduleExceptionHelper.TYPE_SWAP) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(modifier = Modifier.size(10.dp).background(effectiveTeal, CircleShape))
                                Text(
                                    text = tr(language, "Neuer Tag", "ახალი დღე", "目标日", "Target", "Cible"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                val canConfirm = if (selectedMode == HabitScheduleExceptionHelper.TYPE_SWAP) {
                    !swapFromDate.isNullOrBlank() && !swapToDate.isNullOrBlank() && swapFromDate != swapToDate
                } else {
                    !bonusDate.isNullOrBlank()
                }

                val confirmBg = if (selectedMode == HabitScheduleExceptionHelper.TYPE_SWAP) effectiveTeal else effectiveAccent
                FrequencyPrimaryButton(
                    text = if (selectedMode == HabitScheduleExceptionHelper.TYPE_SWAP) {
                        if (swapFromDate != null && swapToDate != null) {
                            tr(language, "Tausch speichern", "გაცვლის შენახვა", "保存调换", "Save Swap", "Enregistrer l'échange") +
                                " (${HabitScheduleExceptionHelper.formatShortDateWithWeekday(swapFromDate!!, language)} ➔ ${HabitScheduleExceptionHelper.formatShortDateWithWeekday(swapToDate!!, language)})"
                        } else {
                            tr(language, "Zieltag im Kalender wählen", "აირჩიეთ დღე კალენდარში", "请在日历中选择日期", "Pick date in calendar", "Choisir dans le calendrier")
                        }
                    } else {
                        tr(language, "Als Bonus-Tag speichern", "ბონუს დღედ შენახვა", "保存奖励日", "Save Bonus Day", "Enregistrer jour bonus")
                    },
                    onClick = {
                        if (selectedMode == HabitScheduleExceptionHelper.TYPE_SWAP && swapFromDate != null && swapToDate != null) {
                            onAddSwap(activeHabit.id, swapToDate!!, swapFromDate!!)
                            onDismiss()
                        } else if (selectedMode == HabitScheduleExceptionHelper.TYPE_BONUS && bonusDate != null) {
                            onAddBonus(activeHabit.id, bonusDate!!)
                            onDismiss()
                        }
                    },
                    accentColor = accentColor,
                    containerColor = confirmBg,
                    enabled = canConfirm,
                    iconVector = if (selectedMode == HabitScheduleExceptionHelper.TYPE_SWAP) Icons.Default.SwapHoriz else Icons.Default.Star,
                    minHeight = 50.dp,
                    fontSize = 13.sp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "btn_confirm_schedule_exception"
                )
            }
        }
    }
}
