package com.example.ui.screens.today

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.*
import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.data.HabitUiItem
import com.example.ui.HabitsViewModel
import com.example.ui.moveFolder
import com.example.ui.revertFolderOrders
import com.example.ui.revertHabitOrders
import com.example.ui.saveNewHabitOrder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Stable
class TodayReorderState(
    private val viewModel: HabitsViewModel,
    private val listState: LazyListState,
    private val coroutineScope: CoroutineScope,
    private val onReorderModeChange: (Boolean) -> Unit
) {
    var currentlyDraggedHabitId by mutableStateOf<Int?>(null)
    var originalSortOrders by mutableStateOf<Map<Int, Int>?>(null)
    var originalFolderOrders by mutableStateOf<Map<Int, Int>?>(null)
    var localReorderList by mutableStateOf<List<HabitUiItem>?>(null)
    var totalDragDeltaY by mutableFloatStateOf(0f)
    var dragStartLayoutOffset by mutableIntStateOf(0)
    val dragTranslationAnim: Animatable<Float, AnimationVector1D> = Animatable(0f)

    fun startReorder(
        allHabits: List<Habit>,
        allFolders: List<HabitFolder>,
        activeItems: List<HabitUiItem>
    ) {
        val allActive = allHabits.filter { !it.isArchived && !(it.isFinishable && it.isCompletedGoal) }
        originalSortOrders = allActive.associate { it.id to it.sortOrder }
        originalFolderOrders = allFolders.associate { it.id to it.sortOrder }
        val activeMap = activeItems.associateBy { it.habit.id }
        localReorderList = allActive.map { habit ->
            activeMap[habit.id] ?: HabitUiItem(
                habit = habit,
                currentValue = 0f,
                isCompleted = false,
                isFailed = false,
                isPaused = false,
                hasLog = false,
                isMinimalViable = false
            )
        }
        onReorderModeChange(true)
    }

    fun syncWithLiveItems(
        isReorderMode: Boolean,
        activeItems: List<HabitUiItem>,
        allHabits: List<Habit>
    ) {
        if (!isReorderMode) {
            localReorderList = null
            currentlyDraggedHabitId = null
            return
        }
        val allActive = allHabits.filter { !it.isArchived && !(it.isFinishable && it.isCompletedGoal) }
        val activeMap = activeItems.associateBy { it.habit.id }
        val fullList = allActive.map { habit ->
            activeMap[habit.id] ?: HabitUiItem(
                habit = habit,
                currentValue = 0f,
                isCompleted = false,
                isFailed = false,
                isPaused = false,
                hasLog = false,
                isMinimalViable = false
            )
        }
        val currentOrder = localReorderList
        if (currentOrder == null) {
            localReorderList = fullList
        } else if (currentlyDraggedHabitId == null) {
            val fullMap = fullList.associateBy { it.habit.id }
            val updatedList = currentOrder.mapNotNull { item ->
                fullMap[item.habit.id]?.copy(habit = item.habit) ?: item
            }
            val existingIds = updatedList.map { it.habit.id }.toSet()
            val newItems = fullList.filter { it.habit.id !in existingIds }
            localReorderList = updatedList + newItems
        }
    }

    fun cancelReorder() {
        originalSortOrders?.let { viewModel.revertHabitOrders(it) }
        originalFolderOrders?.let { viewModel.revertFolderOrders(it) }
        onReorderModeChange(false)
        localReorderList = null
        currentlyDraggedHabitId = null
    }

    fun doneReorder() {
        localReorderList?.let { list ->
            viewModel.saveNewHabitOrder(list.map { it.habit.id })
        }
        onReorderModeChange(false)
        localReorderList = null
        currentlyDraggedHabitId = null
    }

    fun moveHabit(habitId: Int, up: Boolean, fallbackItems: List<HabitUiItem>) {
        val currentList = localReorderList ?: fallbackItems
        val updated = HabitReorderHelper.moveHabitInList(currentList, habitId, moveUp = up)
        localReorderList = updated
        viewModel.saveNewHabitOrder(updated.map { it.habit.id })
    }

    fun moveFolder(folderId: Int, up: Boolean, fallbackItems: List<HabitUiItem>) {
        val currentList = localReorderList ?: fallbackItems
        val updated = HabitReorderHelper.moveFolderInList(currentList, folderId, moveUp = up)
        localReorderList = updated
        viewModel.saveNewHabitOrder(updated.map { it.habit.id })
        viewModel.moveFolder(folderId, up = up)
    }

    fun onDragStart(habitId: Int) {
        currentlyDraggedHabitId = habitId
        totalDragDeltaY = 0f
        val item = listState.layoutInfo.visibleItemsInfo.find { it.key == "loose_$habitId" || it.key == habitId }
        dragStartLayoutOffset = item?.offset ?: 0
        coroutineScope.launch { dragTranslationAnim.snapTo(0f) }
    }

    fun onDragDelta(dragDelta: Float, displayedHabits: List<HabitUiItem>) {
        totalDragDeltaY += dragDelta
        coroutineScope.launch { dragTranslationAnim.snapTo(totalDragDeltaY) }
        val draggedId = currentlyDraggedHabitId ?: return
        val currentList = localReorderList ?: displayedHabits
        val (reordered, remainingDelta) = HabitReorderHelper.moveHabitByDragDelta(
            currentList = currentList,
            habitId = draggedId,
            accumulatedDeltaY = totalDragDeltaY,
            stepThresholdPx = 72f
        )
        if (reordered != currentList) {
            localReorderList = reordered
            totalDragDeltaY = remainingDelta
            coroutineScope.launch { dragTranslationAnim.snapTo(totalDragDeltaY) }
        }
    }

    fun onDragEnd() {
        currentlyDraggedHabitId = null
        coroutineScope.launch { dragTranslationAnim.animateTo(0f) }
        localReorderList?.let { list ->
            viewModel.saveNewHabitOrder(list.map { it.habit.id })
        }
    }
}

@Composable
fun rememberTodayReorderState(
    viewModel: HabitsViewModel,
    listState: LazyListState,
    onReorderModeChange: (Boolean) -> Unit
): TodayReorderState {
    val coroutineScope = rememberCoroutineScope()
    return remember(viewModel, listState) {
        TodayReorderState(
            viewModel = viewModel,
            listState = listState,
            coroutineScope = coroutineScope,
            onReorderModeChange = onReorderModeChange
        )
    }
}
