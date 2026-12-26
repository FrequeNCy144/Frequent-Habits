package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import com.example.ui.saveFoldersOrder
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
    val moveCompletedToBottom by viewModel.moveCompletedToBottom.collectAsStateWithLifecycle()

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
                tr(language, "Reihenfolge gespeichert!", "თანმიმდევრობა შენახულია!", "排序已保存！", "Order saved!", "Ordre enregistré !"),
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
    var pendingScrollTarget by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    LaunchedEffect(topLevelItems) {
        val target = pendingScrollTarget
        if (target != null) {
            pendingScrollTarget = null
            listState.scrollToItem(target.first, target.second)
        }
    }

    fun moveTopLevelItemUp(index: Int) {
        if (index > 0) {
            val hintOffset = if (moveCompletedToBottom) 1 else 0
            val newLazyIndex = hintOffset + (index - 1)
            val firstVisible = listState.firstVisibleItemIndex
            if (newLazyIndex <= firstVisible) {
                pendingScrollTarget = if (index == 1 && firstVisible == 0) {
                    0 to 0
                } else {
                    newLazyIndex to 0
                }
            }
            val list = topLevelItems.toMutableList()
            val item = list.removeAt(index)
            list.add(index - 1, item)
            topLevelItems = list
            hasChanges = true
        }
    }

    fun moveTopLevelItemDown(index: Int) {
        if (index < topLevelItems.size - 1) {
            val hintOffset = if (moveCompletedToBottom) 1 else 0
            val oldLazyIndex = hintOffset + index
            val firstVisible = listState.firstVisibleItemIndex
            if (oldLazyIndex == firstVisible || (index == 0 && firstVisible <= hintOffset)) {
                pendingScrollTarget = if (index == 0 && firstVisible == 0) {
                    0 to 0
                } else {
                    oldLazyIndex to 0
                }
            }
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

    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val density = LocalDensity.current
    val topSafePadding = WindowInsets.statusBars
        .union(WindowInsets.displayCutout)
        .asPaddingValues()
        .calculateTopPadding()
    val headerScrimRampPx = with(density) { 28.dp.toPx() }.coerceAtLeast(1f)
    val headerScrimAlpha by remember(listState, headerScrimRampPx) {
        derivedStateOf {
            when {
                listState.firstVisibleItemIndex > 0 -> 1f
                listState.firstVisibleItemScrollOffset > 0 ->
                    (listState.firstVisibleItemScrollOffset / headerScrimRampPx).coerceIn(0f, 1f)
                else -> 0f
            }
        }
    }
    val onAccentColor = if (accentColor.luminance() > 0.58f) Color.Black else Color.White
    var measuredHeaderHeightPx by remember { mutableIntStateOf(0) }
    val measuredHeaderHeightDp = with(density) { measuredHeaderHeightPx.toDp() }
    val listTopContentPadding = maxOf(topSafePadding + 88.dp, measuredHeaderHeightDp + 4.dp)

    Box(modifier = Modifier.fillMaxSize()) {
        if (topLevelItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = listTopContentPadding, start = 24.dp, end = 24.dp, bottom = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .frequencyCardSurface(
                            palette = palette,
                            shape = FrequencyShapes.HeroCardShape
                        )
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
                                .background(
                                    accentColor.copy(alpha = if (isEInk) 0.12f else 0.15f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapVert,
                                contentDescription = null,
                                tint = palette.accentLuminous,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = tr(language, "Keine Gewohnheiten vorhanden", "ჩვევები არ მოიძებნა", "暂无可调整的习惯", "No habits available"),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 16.sp,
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
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 14.sp,
                            color = palette.mutedMeta,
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
                    .frequencyTopScrollFade(
                        listState = listState,
                        topSafePadding = topSafePadding,
                        isEInk = isEInk,
                        extraFade = 68.dp
                    )
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = listTopContentPadding, bottom = 48.dp)
            ) {
                if (moveCompletedToBottom) {
                    item(key = "reorder_completed_bottom_hint") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .frequencyCardSurface(
                                    palette = palette,
                                    shape = FrequencyShapes.ControlShape
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LowPriority,
                                    contentDescription = null,
                                    tint = palette.accentLuminous,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = tr(
                                        language,
                                        "Erledigte werden nur zur Anzeige nach unten sortiert — deine Basis-Reihenfolge hier bleibt exakt erhalten.",
                                        "დასრულებულები მხოლოდ ჩვენებისას გადადის ქვემოთ — აქ არსებული ძირითადი თანმიმდევრობა უცვლელია.",
                                        "“已完成移至底部”仅用于显示分组，你在这里设定的基础顺序会完整保留。",
                                        "Completed items sink only for display — your base order here stays intact.",
                                        "Les éléments terminés descendent uniquement à l'affichage — votre ordre de base reste intact."
                                    ),
                                    fontFamily = FrequencyBodyFontFamily,
                                    fontSize = 12.sp,
                                    color = palette.mutedMeta
                                )
                            }
                        }
                    }
                }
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
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .frequencyCardSurface(
                                        palette = palette,
                                        shape = FrequencyShapes.CardShape
                                    )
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
                                                        .background(
                                                            if (isEInk) palette.accentLuminous else accentColor.copy(alpha = 0.45f),
                                                            RoundedCornerShape(1.dp)
                                                        )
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

        // Floating Frequency Header Overlay with smooth scroll scrim
        val effectiveScrimAlpha = if (isEInk) 1f else headerScrimAlpha
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { measuredHeaderHeightPx = it.height }
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.canvasBg.copy(alpha = 0.96f * effectiveScrimAlpha),
                            palette.canvasBg.copy(alpha = 0.84f * effectiveScrimAlpha),
                            palette.canvasBg.copy(alpha = 0.38f * effectiveScrimAlpha),
                            Color.Transparent
                        )
                    )
                )
                .align(Alignment.TopCenter)
                .padding(start = 16.dp, top = topSafePadding + 20.dp, end = 16.dp, bottom = 14.dp)
        ) {
            FrequencySubpageHeader(
                title = tr(language, "Reihenfolge anpassen", "თანმიმდევრობის შეცვლა", "调整排序", "Reorder Habits", "Réorganiser"),
                accentColor = accentColor,
                leadingContent = {
                    ModernBackButton(
                        onClick = onCancelAndExit,
                        testTag = "btn_cancel_reorder_top",
                        accentColor = accentColor
                    )
                },
                trailingContent = {
                    Surface(
                        onClick = onSaveAndExit,
                        color = accentColor,
                        shape = FrequencyShapes.ControlShape,
                        border = if (isEInk) {
                            BorderStroke(1.2.dp, palette.accentLuminous)
                        } else {
                            BorderStroke(0.75.dp, androidx.compose.ui.graphics.lerp(accentColor, Color.White, 0.25f).copy(alpha = 0.45f))
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 42.dp)
                            .testTag("btn_save_reorder_top")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = onAccentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = tr(language, "Speichern", "შენახვა", "保存", "Save", "Enregistrer"),
                                fontFamily = FrequencyDisplayFontFamily,
                                color = onAccentColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            )
        }
    }
}
