package com.example.ui.screens.today

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.*
import com.example.ui.components.ScheduleExceptionSheet
import com.example.ui.components.WidgetAddValueDialog
import com.example.ui.dialogs.DailyNoteDialog
import com.example.ui.dialogs.MasterGoalDialog

@Composable
fun TodayDialogs(
    viewModel: HabitsViewModel,
    language: String,
    selectedDate: String,
    currentNote: String,
    accentColor: Color,
    activeHabitUiItemsForSelectedDate: List<HabitUiItem>,
    allMilestoneRewards: List<MilestoneReward>,
    allArePaused: Boolean,
    showDailyNoteDialog: Boolean,
    onDismissDailyNoteDialog: () -> Unit,
    showFolderDialog: Boolean,
    editingFolder: HabitFolder?,
    onDismissFolderDialog: () -> Unit,
    onRequestCreateFolder: (() -> Unit)? = null,
    showDayOverviewSheet: Boolean,
    onDismissDayOverviewSheet: () -> Unit,
    pendingCatchUpCount: Int = 0,
    pendingCatchUpDaysCount: Int = 0,
    onOpenCatchUp: (() -> Unit)? = null,
    onStartReorder: () -> Unit,
    longPressedHabit: Habit?,
    onDismissLongPressAction: () -> Unit,
    onEditHabit: (Habit) -> Unit,
    showDeleteConfirmHabit: Habit?,
    onDismissDeleteConfirm: () -> Unit,
    showArchiveConfirmHabit: Habit?,
    onDismissArchiveConfirm: () -> Unit,
    manualAddValueHabitId: Int?,
    onDismissManualAddValue: () -> Unit,
    showSaskiaDialog: Boolean,
    onDismissSaskiaDialog: () -> Unit,
    goalToMaster: Pair<Habit, Float>?,
    onDismissGoalDialog: (Int?) -> Unit,
    onRequestArchiveHabit: (Habit) -> Unit,
    onRequestDeleteHabit: (Habit) -> Unit
) {
    val allFolders by viewModel.allFolders.collectAsState()
    val allHabits by viewModel.allHabits.collectAsStateWithLifecycle()
    val allLogs by viewModel.allLogs.collectAsStateWithLifecycle()
    val pauseCreditState by viewModel.pauseCreditState.collectAsStateWithLifecycle()
    var showScheduleExceptionSheet by remember { mutableStateOf(false) }
    var exceptionSheetTargetHabit by remember { mutableStateOf<Habit?>(null) }

    val activeExceptionsCountOnDay = remember(allHabits, selectedDate) {
        allHabits.count { !it.isArchived && HabitScheduleExceptionHelper.hasAnyExceptionOnDate(it, selectedDate) }
    }
    val hasAnyPausedHabitOnSelectedDate = remember(allLogs, selectedDate) {
        allLogs.any { it.date == selectedDate && it.isPaused && !it.isSick }
    }

    if (showDayOverviewSheet) {
        val eligibleMvHabits = activeHabitUiItemsForSelectedDate.filter {
            !it.isSwappedOutDay &&
                ((it.habit.minimalViableValue != null && it.habit.minimalViableValue > 0f) || it.habit.minimalViableText.isNotBlank())
        }
        val hasMinimalViableHabits = eligibleMvHabits.isNotEmpty()
        val allAreMinimalViable = hasMinimalViableHabits && eligibleMvHabits.all { it.isMinimalViable }
        val actionableHabits = activeHabitUiItemsForSelectedDate.filter { !it.isSwappedOutDay }
        val allAreSick = actionableHabits.isNotEmpty() && actionableHabits.all { it.isSick }
        val unpausedHabitIdsForSelectedDate = actionableHabits
            .filter { !it.isPaused && !it.isSick }
            .map { it.habit.id }

        DayOverviewBottomSheet(
            language = language,
            selectedDate = selectedDate,
            allArePaused = allArePaused,
            hasMinimalViableHabits = hasMinimalViableHabits,
            allAreMinimalViable = allAreMinimalViable,
            onTogglePauseAll = {
                viewModel.togglePauseAllHabitsForSelectedDate()
                onDismissDayOverviewSheet()
            },
            onToggleMinimalViableDay = {
                viewModel.toggleMinimalViableAllHabitsForSelectedDate()
                onDismissDayOverviewSheet()
            },
            onStartReorder = {
                onDismissDayOverviewSheet()
                onStartReorder()
            },
            activeExceptionsCountOnDay = activeExceptionsCountOnDay,
            onOpenScheduleExceptions = {
                onDismissDayOverviewSheet()
                exceptionSheetTargetHabit = null
                showScheduleExceptionSheet = true
            },
            pendingCatchUpCount = pendingCatchUpCount,
            pendingCatchUpDaysCount = pendingCatchUpDaysCount,
            onOpenCatchUp = if (onOpenCatchUp != null) {
                {
                    onDismissDayOverviewSheet()
                    onOpenCatchUp()
                }
            } else null,
            pauseCreditState = pauseCreditState,
            hasAnyPausedHabitOnSelectedDate = hasAnyPausedHabitOnSelectedDate,
            unpausedHabitIdsForSelectedDate = unpausedHabitIdsForSelectedDate,
            allAreSick = allAreSick,
            onToggleSickDay = {
                viewModel.toggleSickDayAllHabitsForSelectedDate()
                onDismissDayOverviewSheet()
            },
            accentColor = accentColor,
            onDismiss = onDismissDayOverviewSheet
        )
    }

    if (showScheduleExceptionSheet) {
        val liveTargetHabit = exceptionSheetTargetHabit?.let { target ->
            allHabits.find { it.id == target.id } ?: target
        }
        ScheduleExceptionSheet(
            language = language,
            accentColor = accentColor,
            allHabits = allHabits,
            allLogs = allLogs,
            initialDate = selectedDate,
            fixedHabit = liveTargetHabit,
            onAddSwap = { habitId, activeDate, replacedDate ->
                viewModel.addSwapException(habitId, activeDate, replacedDate)
            },
            onAddBonus = { habitId, activeDate ->
                viewModel.addBonusException(habitId, activeDate)
            },
            onRemoveException = { habitId, dateStr ->
                viewModel.removeScheduleException(habitId, dateStr)
            },
            onDismiss = {
                showScheduleExceptionSheet = false
                exceptionSheetTargetHabit = null
            }
        )
    }

    if (longPressedHabit != null) {
        val habit = longPressedHabit
        val currentUiItem = activeHabitUiItemsForSelectedDate.find { it.habit.id == habit.id }
        val isPausedOnSelectedDate = currentUiItem?.isPaused == true
        val isSickOnSelectedDate = currentUiItem?.isSick == true
        val isMinimalViableOnSelectedDate = currentUiItem?.isMinimalViable == true
        val isSwappedOutOnSelectedDate = HabitScheduleExceptionHelper.isSwappedOutOnDate(habit, selectedDate)
        val isExceptionOnSelectedDate = HabitScheduleExceptionHelper.hasAnyExceptionOnDate(habit, selectedDate)
        val isBonusExceptionOnSelectedDate = HabitScheduleExceptionHelper.isBonusOnDate(habit, selectedDate)

        HabitActionBottomSheet(
            habit = habit,
            language = language,
            isPausedOnSelectedDate = isPausedOnSelectedDate,
            isMinimalViableOnSelectedDate = isMinimalViableOnSelectedDate,
            onTogglePause = {
                viewModel.togglePauseHabit(habit.id)
                onDismissLongPressAction()
            },
            onToggleMinimalViable = {
                viewModel.toggleMinimalViableHabit(habit.id)
                onDismissLongPressAction()
            },
            onEditHabit = {
                onDismissLongPressAction()
                onEditHabit(habit)
            },
            onArchiveHabit = {
                onDismissLongPressAction()
                onRequestArchiveHabit(habit)
            },
            onDeleteHabit = {
                onDismissLongPressAction()
                onRequestDeleteHabit(habit)
            },
            onStartReorder = onStartReorder,
            allFolders = allFolders,
            onMoveToFolder = { newFolderId ->
                viewModel.updateHabit(habit.copy(folderId = newFolderId))
            },
            onCreateFolderAndMove = onRequestCreateFolder,
            isExceptionOnSelectedDate = isExceptionOnSelectedDate,
            isBonusExceptionOnSelectedDate = isBonusExceptionOnSelectedDate,
            isSwappedOutOnSelectedDate = isSwappedOutOnSelectedDate,
            onRemoveExceptionForDate = if (isExceptionOnSelectedDate) {
                {
                    viewModel.removeScheduleException(habit.id, selectedDate)
                    onDismissLongPressAction()
                }
            } else null,
            onOpenScheduleException = if (HabitScheduleExceptionHelper.supportsScheduleException(habit)) {
                {
                    onDismissLongPressAction()
                    exceptionSheetTargetHabit = habit
                    showScheduleExceptionSheet = true
                }
            } else null,
            pauseCreditState = pauseCreditState,
            selectedDateStr = selectedDate,
            hasAnyPausedHabitOnSelectedDate = hasAnyPausedHabitOnSelectedDate,
            isSickOnSelectedDate = isSickOnSelectedDate,
            accentColor = accentColor,
            onDismiss = onDismissLongPressAction
        )
    }

    showDeleteConfirmHabit?.let { habitToDelete ->
        TodayDeleteConfirmDialog(
            habit = habitToDelete,
            viewModel = viewModel,
            language = language,
            accentColor = accentColor,
            onDismiss = onDismissDeleteConfirm
        )
    }

    showArchiveConfirmHabit?.let { habitToArchive ->
        TodayArchiveConfirmDialog(
            habit = habitToArchive,
            viewModel = viewModel,
            language = language,
            accentColor = accentColor,
            onDismiss = onDismissArchiveConfirm
        )
    }

    if (manualAddValueHabitId != null) {
        WidgetAddValueDialog(
            habitId = manualAddValueHabitId,
            viewModel = viewModel,
            language = language,
            accentColor = accentColor,
            onDismiss = onDismissManualAddValue
        )
    }

    if (showSaskiaDialog) {
        TodaySaskiaUnlockDialog(
            language = language,
            accentColor = accentColor,
            onDismiss = onDismissSaskiaDialog
        )
    }

    if (showDailyNoteDialog) {
        DailyNoteDialog(
            currentNote = currentNote,
            language = language,
            accentColor = accentColor,
            onDismiss = onDismissDailyNoteDialog,
            onSave = { noteText ->
                viewModel.saveDailyNote(selectedDate, noteText)
                onDismissDailyNoteDialog()
            }
        )
    }

    goalToMaster?.let { (habit, totalAchieved) ->
        val habitRewards = allMilestoneRewards.filter { it.habitId == habit.id }
        val matchingReward = habitRewards.firstOrNull { !it.isRedeemed } ?: habitRewards.firstOrNull()
        MasterGoalDialog(
            habit = habit,
            totalAchievedValue = totalAchieved,
            rewardTitle = matchingReward?.rewardText,
            language = language,
            accentColor = accentColor,
            onDismiss = {
                onDismissGoalDialog(goalToMaster.first.id)
            },
            onConfirmMastered = { note, claimReward ->
                val hId = habit.id
                viewModel.completeFinishableGoal(hId, note, claimReward = claimReward)
                onDismissGoalDialog(hId)
            }
        )
    }

    if (showFolderDialog) {
        TodayFolderDialog(
            folder = editingFolder,
            language = language,
            accentColor = accentColor,
            onDismiss = onDismissFolderDialog,
            onSave = { name, icon, color ->
                if (editingFolder == null) {
                    viewModel.addFolder(name, icon, color)
                } else {
                    viewModel.updateFolder(
                        editingFolder.copy(
                            name = name,
                            icon = icon,
                            color = color
                        )
                    )
                }
                onDismissFolderDialog()
            },
            onDelete = if (editingFolder != null) {
                {
                    viewModel.deleteFolder(editingFolder)
                    onDismissFolderDialog()
                }
            } else null
        )
    }
}
