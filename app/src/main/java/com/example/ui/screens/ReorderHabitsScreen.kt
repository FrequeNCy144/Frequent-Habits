package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.tr
import com.example.ui.HabitsViewModel
import com.example.ui.saveHabitsWithFoldersAndOrders
import com.example.ui.components.ModernBackButton
import com.example.ui.screens.reorder.ReorderFolderCard
import com.example.ui.screens.reorder.ReorderHabitRow
import com.example.ui.theme.*

sealed class TopLevelItem {
    abstract val key: String

    data class FolderItem(
        val folder: HabitFolder,
        val habits: List<Habit>
    ) : TopLevelItem() {
        override val key: String = "folder_${folder.id}"
    }

    data class LooseHabitItem(
        val rootHabit: Habit,
        val stackedChildren: List<Habit>
    ) : TopLevelItem() {
        override val key: String = "loose_${rootHabit.id}"
    }
}

fun buildTopLevelItems(
    folders: List<HabitFolder>,
    habits: List<Habit>
): List<TopLevelItem> {
    val validFolderIds = folders.map { it.id }.toSet()
    val folderHabitsMap = habits
        .filter { it.folderId != null && it.folderId in validFolderIds }
        .groupBy { it.folderId!! }

    val looseHabits = habits.filter { it.folderId == null || it.folderId !in validFolderIds }
    val looseRoots = looseHabits.filter { it.stackedOnHabitId == null }
    val looseOrphans = looseHabits.filter { child ->
        child.stackedOnHabitId != null && looseHabits.none { it.id == child.stackedOnHabitId }
    }
    val allLooseRoots = looseRoots + looseOrphans

    val itemsWithIndex = mutableListOf<Pair<Int, TopLevelItem>>()

    folders.forEach { folder ->
        val containedHabits = (folderHabitsMap[folder.id] ?: emptyList())
            .sortedWith(compareBy<Habit> { it.sortOrder }.thenByDescending { it.id })

        val pos = containedHabits.firstOrNull()?.let { habit ->
            val idx = habits.indexOfFirst { it.id == habit.id }
            if (idx != -1) idx else 10000 + folder.sortOrder
        } ?: (10000 + folder.sortOrder)

        itemsWithIndex.add(pos to TopLevelItem.FolderItem(folder, containedHabits))
    }

    allLooseRoots.forEach { root ->
        val stackedChildren = looseHabits
            .filter { it.stackedOnHabitId == root.id }
            .sortedWith(compareBy<Habit> { it.sortOrder }.thenByDescending { it.id })

        val idx = habits.indexOfFirst { it.id == root.id }
        val pos = if (idx != -1) idx else 99999
        itemsWithIndex.add(pos to TopLevelItem.LooseHabitItem(root, stackedChildren))
    }

    return itemsWithIndex
        .sortedWith(compareBy<Pair<Int, TopLevelItem>> { it.first })
        .map { it.second }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReorderHabitsScreen(
    viewModel: HabitsViewModel,
    language: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val allHabits by viewModel.allHabits.collectAsStateWithLifecycle()
    val allFolders by viewModel.allFolders.collectAsStateWithLifecycle()
    val accentColor by viewModel.accentColor.collectAsStateWithLifecycle()

    val initialActiveHabits = remember(allHabits) {
        allHabits.filter { !it.isArchived && !(it.isFinishable && it.isCompletedGoal) }
            .sortedWith(compareBy<Habit> { it.sortOrder }.thenByDescending { it.id })
    }

    val initialFolders = remember(allFolders) {
        allFolders.sortedWith(compareBy<HabitFolder> { it.sortOrder }.thenByDescending { it.id })
    }

    val initialTopLevelItems = remember(initialFolders, initialActiveHabits) {
        buildTopLevelItems(initialFolders, initialActiveHabits)
    }

    var topLevelItems by remember(initialTopLevelItems) { mutableStateOf(initialTopLevelItems) }
    var hasChanges by remember { mutableStateOf(false) }

    val onSaveAndExit = {
        if (hasChanges) {
            val outFolders = mutableListOf<HabitFolder>()
            val outHabits = mutableListOf<Habit>()

            topLevelItems.forEach { item ->
                when (item) {
                    is TopLevelItem.FolderItem -> {
                        outFolders.add(item.folder)
                        item.habits.forEach { habit ->
                            outHabits.add(habit.copy(folderId = item.folder.id))
                        }
                    }
                    is TopLevelItem.LooseHabitItem -> {
                        outHabits.add(item.rootHabit.copy(folderId = null))
                        item.stackedChildren.forEach { child ->
                            outHabits.add(child.copy(folderId = null))
                        }
                    }
                }
            }

            viewModel.saveFoldersOrder(outFolders)
            viewModel.saveHabitsWithFoldersAndOrders(outHabits)
            Toast.makeText(
                context,
                tr(language, "Reihenfolge gespeichert!", "თანმიმდევრობა შენახულია!", "排序已保存！", "Order saved!"),
                Toast.LENGTH_SHORT
            ).show()
        }
        onBack()
    }

    val onCancelAndExit = {
        onBack()
    }

    BackHandler {
        onCancelAndExit()
    }

    val listState = rememberLazyListState()

    fun moveTopLevelItemUp(index: Int) {
        if (index > 0) {
            val list = topLevelItems.toMutableList()
            val item = list.removeAt(index)
            list.add(index - 1, item)
            topLevelItems = list
            hasChanges = true
        }
    }

    fun moveTopLevelItemDown(index: Int) {
        if (index < topLevelItems.size - 1) {
            val list = topLevelItems.toMutableList()
            val item = list.removeAt(index)
            list.add(index + 1, item)
            topLevelItems = list
            hasChanges = true
        }
    }

    fun moveHabitInFolder(folderId: Int, habitId: Int, up: Boolean) {
        val list = topLevelItems.toMutableList()
        val folderIndex = list.indexOfFirst { it is TopLevelItem.FolderItem && it.folder.id == folderId }
        if (folderIndex == -1) return
        val folderItem = list[folderIndex] as TopLevelItem.FolderItem
        val folderHabits = folderItem.habits.toMutableList()
        val hIndex = folderHabits.indexOfFirst { it.id == habitId }
        if (hIndex == -1) return

        if (up && hIndex > 0) {
            val h = folderHabits.removeAt(hIndex)
            folderHabits.add(hIndex - 1, h)
            list[folderIndex] = folderItem.copy(habits = folderHabits)
            topLevelItems = list
            hasChanges = true
        } else if (!up && hIndex < folderHabits.size - 1) {
            val h = folderHabits.removeAt(hIndex)
            folderHabits.add(hIndex + 1, h)
            list[folderIndex] = folderItem.copy(habits = folderHabits)
            topLevelItems = list
            hasChanges = true
        }
    }

    fun moveChildHabitInStack(rootId: Int, childId: Int, up: Boolean) {
        val list = topLevelItems.toMutableList()
        val itemIndex = list.indexOfFirst { it is TopLevelItem.LooseHabitItem && it.rootHabit.id == rootId }
        if (itemIndex == -1) return
        val looseItem = list[itemIndex] as TopLevelItem.LooseHabitItem
        val children = looseItem.stackedChildren.toMutableList()
        val cIndex = children.indexOfFirst { it.id == childId }
        if (cIndex == -1) return

        if (up && cIndex > 0) {
            val c = children.removeAt(cIndex)
            children.add(cIndex - 1, c)
            list[itemIndex] = looseItem.copy(stackedChildren = children)
            topLevelItems = list
            hasChanges = true
        } else if (!up && cIndex < children.size - 1) {
            val c = children.removeAt(cIndex)
            children.add(cIndex + 1, c)
            list[itemIndex] = looseItem.copy(stackedChildren = children)
            topLevelItems = list
            hasChanges = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = tr(language, "Reihenfolge anpassen", "თანმიმდევრობის შეცვლა", "调整排序", "Reorder Habits"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    Box(modifier = Modifier.padding(start = 12.dp, end = 4.dp)) {
                        ModernBackButton(
                            onClick = onCancelAndExit,
                            testTag = "btn_cancel_reorder_top"
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = onSaveAndExit,
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .testTag("btn_save_reorder_top")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr(language, "Speichern", "შენახვა", "保存", "Save"),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppBg,
                    titleContentColor = TextPrimary,
                    navigationIconContentColor = TextPrimary
                )
            )
        },
        containerColor = AppBg
    ) { innerPadding ->
        if (topLevelItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = AppCard),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AppBorder))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(accentColor.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapVert,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = tr(language, "Keine Gewohnheiten vorhanden", "ჩვევები არ მოიძებნა", "暂无可调整的习惯", "No habits available"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = tr(
                                language,
                                "Erstelle zuerst Gewohnheiten, um deren Reihenfolge anzupassen.",
                                "ჯერ შექმენით ჩვევები, რათა შეცვალოთ მათი თანმიმდევრობა.",
                                "请先创建习惯，然后再调整排序。",
                                "Create habits first to customize their order."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 48.dp)
            ) {
                itemsIndexed(
                    items = topLevelItems,
                    key = { _, item -> item.key }
                ) { index, item ->
                    val isFirst = index == 0
                    val isLast = index == topLevelItems.size - 1

                    when (item) {
                        is TopLevelItem.FolderItem -> {
                            ReorderFolderCard(
                                folder = item.folder,
                                habits = item.habits,
                                isFirst = isFirst,
                                isLast = isLast,
                                accentColor = accentColor,
                                language = language,
                                onMoveFolderUp = { moveTopLevelItemUp(index) },
                                onMoveFolderDown = { moveTopLevelItemDown(index) },
                                onMoveHabitUp = { habitId -> moveHabitInFolder(item.folder.id, habitId, up = true) },
                                onMoveHabitDown = { habitId -> moveHabitInFolder(item.folder.id, habitId, up = false) }
                            )
                        }
                        is TopLevelItem.LooseHabitItem -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = AppCard),
                                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AppBorder))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ReorderHabitRow(
                                        habit = item.rootHabit,
                                        canMoveUp = !isFirst,
                                        canMoveDown = !isLast,
                                        language = language,
                                        accentColor = accentColor,
                                        isNested = false,
                                        onMoveUp = { moveTopLevelItemUp(index) },
                                        onMoveDown = { moveTopLevelItemDown(index) }
                                    )

                                    if (item.stackedChildren.isNotEmpty()) {
                                        item.stackedChildren.forEachIndexed { childIndex, childHabit ->
                                            val isChildFirst = childIndex == 0
                                            val isChildLast = childIndex == item.stackedChildren.size - 1
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Spacer(modifier = Modifier.width(20.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .width(2.dp)
                                                        .height(28.dp)
                                                        .background(accentColor.copy(alpha = 0.4f), RoundedCornerShape(1.dp))
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Box(modifier = Modifier.weight(1f)) {
                                                    ReorderHabitRow(
                                                        habit = childHabit,
                                                        canMoveUp = !isChildFirst,
                                                        canMoveDown = !isChildLast,
                                                        language = language,
                                                        accentColor = accentColor,
                                                        isNested = true,
                                                        onMoveUp = { moveChildHabitInStack(item.rootHabit.id, childHabit.id, up = true) },
                                                        onMoveDown = { moveChildHabitInStack(item.rootHabit.id, childHabit.id, up = false) }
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
        }
    }
}
