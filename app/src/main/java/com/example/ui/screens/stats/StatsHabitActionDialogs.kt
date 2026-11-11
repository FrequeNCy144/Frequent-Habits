package com.example.ui.screens.stats

import androidx.compose.runtime.Composable
import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.ui.HabitsViewModel
import com.example.ui.togglePauseHabit
import com.example.ui.toggleMinimalViableHabit
import com.example.ui.updateHabit
import com.example.ui.screens.today.HabitActionBottomSheet
import com.example.ui.screens.today.TodayArchiveConfirmDialog
import com.example.ui.screens.today.TodayDeleteConfirmDialog

@Composable
fun StatsHabitActionDialogs(
    longPressedHabit: Habit?,
    showDeleteConfirmHabit: Habit?,
    showArchiveConfirmHabit: Habit?,
    allFolders: List<HabitFolder>,
    viewModel: HabitsViewModel,
    language: String,
    onDismissBottomSheet: () -> Unit,
    onEditHabit: ((Habit) -> Unit)?,
    onReorderClick: (() -> Unit)?,
    onDismissDeleteDialog: () -> Unit,
    onDismissArchiveDialog: () -> Unit,
    onRequestDelete: (Habit) -> Unit,
    onRequestArchive: (Habit) -> Unit
) {
    if (longPressedHabit != null) {
        HabitActionBottomSheet(
            habit = longPressedHabit,
            language = language,
            isPausedOnSelectedDate = false,
            isMinimalViableOnSelectedDate = false,
            onTogglePause = {
                viewModel.togglePauseHabit(longPressedHabit.id)
                onDismissBottomSheet()
            },
            onToggleMinimalViable = {
                viewModel.toggleMinimalViableHabit(longPressedHabit.id)
                onDismissBottomSheet()
            },
            onEditHabit = {
                val h = longPressedHabit
                onDismissBottomSheet()
                onEditHabit?.invoke(h)
            },
            onArchiveHabit = {
                val h = longPressedHabit
                onDismissBottomSheet()
                onRequestArchive(h)
            },
            onDeleteHabit = {
                val h = longPressedHabit
                onDismissBottomSheet()
                onRequestDelete(h)
            },
            allFolders = allFolders,
            onMoveToFolder = { newFolderId ->
                viewModel.updateHabit(longPressedHabit.copy(folderId = newFolderId))
                onDismissBottomSheet()
            },
            onStartReorder = {
                onDismissBottomSheet()
                onReorderClick?.invoke()
            },
            onDismiss = onDismissBottomSheet
        )
    }

    showDeleteConfirmHabit?.let { habitToDelete ->
        TodayDeleteConfirmDialog(
            habit = habitToDelete,
            viewModel = viewModel,
            language = language,
            onDismiss = onDismissDeleteDialog
        )
    }

    showArchiveConfirmHabit?.let { habitToArchive ->
        TodayArchiveConfirmDialog(
            habit = habitToArchive,
            viewModel = viewModel,
            language = language,
            onDismiss = onDismissArchiveDialog
        )
    }
}
