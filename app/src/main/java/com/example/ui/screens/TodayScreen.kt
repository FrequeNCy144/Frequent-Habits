package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.ui.*
import com.example.ui.components.CreateFirstHabitArrowHint
import com.example.ui.components.DecemberFairyLightsOverlay
import com.example.ui.components.DecemberSnowfallBackground
import com.example.ui.components.NewYearsEveHeaderFireworks
import com.example.ui.components.isChristmasDecorDate
import com.example.ui.components.isNewYearsEveDate
import com.example.ui.dialogs.PendingCatchUpSheet
import com.example.ui.screens.today.*

@Composable
fun TodayScreen(
    viewModel: HabitsViewModel,
    language: String,
    onAddClick: () -> Unit,
    onEditHabit: (Habit) -> Unit,
    onOpenSettings: (String) -> Unit,
    showCreateFirstHabitHint: Boolean,
    onDismissFirstHabitHint: () -> Unit,
    onNavigateToReorder: (() -> Unit)? = null,
    isReorderMode: Boolean = false,
    onReorderModeChange: (Boolean) -> Unit = {},
    listState: androidx.compose.foundation.lazy.LazyListState = rememberLazyListState()
) {
    val todayDisplayReadyState by viewModel.todayDisplayReadyState.collectAsStateWithLifecycle()
    val isTodayDataLoaded = todayDisplayReadyState.first
    val activeHabitUiItemsForSelectedDate = todayDisplayReadyState.second
    val allFolders by viewModel.allFolders.collectAsStateWithLifecycle()
    val todayProgressTuple by viewModel.todayProgressTuple.collectAsStateWithLifecycle()
    val justCompletedEvent by viewModel.justCompletedEvent.collectAsStateWithLifecycle()
    val allHabits by viewModel.habits.collectAsStateWithLifecycle()
    val allLogs by viewModel.logs.collectAsStateWithLifecycle()
    val gameMode by viewModel.gameMode.collectAsStateWithLifecycle()
    val unlockedStorySlots by viewModel.unlockedStorySlots.collectAsStateWithLifecycle()
    val smartInsightsInAppEnabled by viewModel.smartInsightsInAppEnabled.collectAsStateWithLifecycle()
    val smartInsightDismissedDate by viewModel.smartInsightDismissedDate.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val perfectDaysStats by viewModel.perfectDaysStats.collectAsStateWithLifecycle()
    val habitsWithStats by viewModel.habitsWithStats.collectAsStateWithLifecycle()
    val dismissedReviews by viewModel.dismissedReviews.collectAsStateWithLifecycle()
    val allMilestoneRewards by viewModel.milestoneRewards.collectAsStateWithLifecycle()
    val todayDateString by viewModel.todayDateString.collectAsStateWithLifecycle()
    val minWeekStartMillis by viewModel.minWeekStartMillis.collectAsStateWithLifecycle()
    val weekStartCalendar by viewModel.weekStartCalendar.collectAsStateWithLifecycle()
    val minDateStr by viewModel.minDateStr.collectAsStateWithLifecycle()
    val earliestHabitDateStr by viewModel.earliestHabitDateStr.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val vibrationEnabled by viewModel.vibrationEnabled.collectAsStateWithLifecycle()
    val accentColor by viewModel.accentColor.collectAsStateWithLifecycle()
    val formattedDisplayDate by viewModel.formattedDisplayDate.collectAsStateWithLifecycle()
    val allDailyNotes by viewModel.allDailyNotes.collectAsStateWithLifecycle()
    val dismissedGoalIds by viewModel.dismissedGoalIds.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val isEInk by viewModel.eInkModeEnabled.collectAsStateWithLifecycle()
    val isWebDavConfigured by viewModel.isWebDavConfigured.collectAsStateWithLifecycle()
    val syncErrorLog by viewModel.syncErrorLog.collectAsStateWithLifecycle()
    val pendingPastDates by viewModel.pendingPastDates.collectAsStateWithLifecycle()
    val pendingCatchUpSummary by viewModel.pendingCatchUpSummary.collectAsStateWithLifecycle()
    val catchUpInsightsEnabled by viewModel.catchUpInsightsEnabled.collectAsStateWithLifecycle()
    val overallCalendarData by viewModel.overallCalendarData.collectAsStateWithLifecycle()
    val moveCompletedToBottom by viewModel.moveCompletedToBottom.collectAsStateWithLifecycle()
    val christmasDecorEnabled by viewModel.christmasDecorEnabled.collectAsStateWithLifecycle()
    val newYearsEveDecorEnabled by viewModel.newYearsEveDecorEnabled.collectAsStateWithLifecycle()
    val disciplineSettings by viewModel.disciplineSettings.collectAsStateWithLifecycle()
    val pauseCreditState by viewModel.pauseCreditState.collectAsStateWithLifecycle()
    val showDecemberDecor = remember(christmasDecorEnabled, isEInk, todayDateString) {
        christmasDecorEnabled && !isEInk && isChristmasDecorDate(todayDateString)
    }
    val showNewYearsEveDecor = remember(newYearsEveDecorEnabled, isEInk, todayDateString) {
        newYearsEveDecorEnabled && !isEInk && isNewYearsEveDate(todayDateString)
    }
    var showStoryGraduationDialog by remember { mutableStateOf(false) }
    val isDark = com.example.LocalDarkMode.current

    LaunchedEffect(Unit) {
        viewModel.refreshWebDavConfigured()
    }

    var showDayOverviewSheet by remember { mutableStateOf(false) }
    var longPressedHabit by remember { mutableStateOf<Habit?>(null) }
    var showDeleteConfirmHabit by remember { mutableStateOf<Habit?>(null) }
    var showArchiveConfirmHabit by remember { mutableStateOf<Habit?>(null) }
    var manualAddValueHabitId by remember { mutableStateOf<Int?>(null) }
    var showSaskiaDialog by remember { mutableStateOf(false) }
    var todayClickCount by remember { mutableIntStateOf(0) }
    var isMonthCalendarExpanded by rememberSaveable { mutableStateOf(false) }
    var showFolderDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = isMonthCalendarExpanded) {
        isMonthCalendarExpanded = false
    }

    LaunchedEffect(isReorderMode) {
        if (isReorderMode) {
            isMonthCalendarExpanded = false
        }
    }
    var editingFolder by remember { mutableStateOf<HabitFolder?>(null) }
    var longPressedFolder by remember { mutableStateOf<HabitFolder?>(null) }
    var showCatchUpSheet by remember { mutableStateOf(false) }
    var catchUpFilterHabitId by remember { mutableStateOf<Int?>(null) }
    var catchUpFilterFolder by remember { mutableStateOf<HabitFolder?>(null) }
    val openCatchUpSheetEvent by viewModel.openCatchUpSheetEvent.collectAsStateWithLifecycle()
    LaunchedEffect(openCatchUpSheetEvent) {
        if (openCatchUpSheetEvent > 0) {
            catchUpFilterHabitId = null
            catchUpFilterFolder = null
            showCatchUpSheet = true
        }
    }

    val reorderState = rememberTodayReorderState(
        viewModel = viewModel,
        listState = listState,
        onReorderModeChange = onReorderModeChange
    )
    var goalToMaster by remember { mutableStateOf<Pair<Habit, Float>?>(null) }

    val displayedHabits = if (isReorderMode && reorderState.localReorderList != null) {
        reorderState.localReorderList!!
    } else {
        activeHabitUiItemsForSelectedDate
    }
    val displayItems = remember(isTodayDataLoaded, displayedHabits, allFolders, selectedDate, todayDateString, moveCompletedToBottom, isReorderMode) {
        if (!isTodayDataLoaded) {
            emptyList()
        } else {
            buildTodayDisplayItems(
                displayedHabits = displayedHabits,
                allFolders = allFolders,
                isToday = (selectedDate == todayDateString),
                moveCompletedToBottom = moveCompletedToBottom && !isReorderMode
            )
        }
    }

    LaunchedEffect(activeHabitUiItemsForSelectedDate, dismissedGoalIds) {
        val readyGoal = activeHabitUiItemsForSelectedDate.firstOrNull {
            it.isGoalTargetReached && !it.habit.isCompletedGoal && it.habit.id !in dismissedGoalIds
        }
        if (readyGoal != null && goalToMaster == null) {
            goalToMaster = readyGoal.habit to readyGoal.totalAchievedValue
        }
    }

    LaunchedEffect(isReorderMode, activeHabitUiItemsForSelectedDate, allHabits) {
        reorderState.syncWithLiveItems(
            isReorderMode = isReorderMode,
            activeItems = activeHabitUiItemsForSelectedDate,
            allHabits = allHabits
        )
    }

    LaunchedEffect(reorderState.currentlyDraggedHabitId) {
        val draggedId = reorderState.currentlyDraggedHabitId
        if (draggedId != null) {
            while (reorderState.currentlyDraggedHabitId == draggedId) {
                val visibleInfo = listState.layoutInfo.visibleItemsInfo
                val item = visibleInfo.find { it.key == "loose_$draggedId" || it.key == draggedId }
                if (item != null) {
                    val currentVisualTop = item.offset + reorderState.dragTranslationAnim.value
                    val viewportStart = listState.layoutInfo.viewportStartOffset
                    val viewportEnd = listState.layoutInfo.viewportEndOffset
                    val scrollZone = 120f

                    if (currentVisualTop < viewportStart + scrollZone) {
                        val ratio = ((viewportStart + scrollZone - currentVisualTop) / scrollZone).coerceIn(0f, 1f)
                        val speed = -15f * ratio
                        listState.dispatchRawDelta(speed)
                        reorderState.dragStartLayoutOffset = (reorderState.dragStartLayoutOffset - speed).toInt()
                    } else if (currentVisualTop + item.size > viewportEnd - scrollZone) {
                        val ratio = ((currentVisualTop + item.size - (viewportEnd - scrollZone)) / scrollZone).coerceIn(0f, 1f)
                        val speed = 15f * ratio
                        listState.dispatchRawDelta(speed)
                        reorderState.dragStartLayoutOffset = (reorderState.dragStartLayoutOffset - speed).toInt()
                    }
                }
                kotlinx.coroutines.delay(16L)
            }
        }
    }

    val allArePaused = remember(activeHabitUiItemsForSelectedDate) {
        val actionable = activeHabitUiItemsForSelectedDate.filter { !it.isSwappedOutDay && !it.isSick }
        actionable.isNotEmpty() && actionable.all { it.isPaused }
    }
    val currentNote = remember(allDailyNotes, selectedDate) {
        allDailyNotes.find { it.date == selectedDate }?.content ?: ""
    }
    var showDailyNoteDialog by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var isAddMenuExpanded by remember { mutableStateOf(false) }
    var addMenuBounds by remember { mutableStateOf<Rect?>(null) }
    var containerRootCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress && isAddMenuExpanded) {
            isAddMenuExpanded = false
        }
    }

    BackHandler(enabled = isAddMenuExpanded) {
        isAddMenuExpanded = false
    }

    BackHandler(enabled = isReorderMode && !isAddMenuExpanded) {
        reorderState.cancelReorder()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    containerRootCoords = coords
                }
            }
            .pointerInput(isAddMenuExpanded) {
                if (!isAddMenuExpanded) return@pointerInput
                val touchPaddingPx = 8.dp.toPx()
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val down = event.changes.firstOrNull { it.changedToDownIgnoreConsumed() }
                        if (down != null) {
                            val coords = containerRootCoords
                            val menuRect = addMenuBounds
                            val isInsideMenu = if (coords != null && coords.isAttached && menuRect != null) {
                                val downInRoot = coords.localToRoot(down.position)
                                menuRect.inflate(touchPaddingPx).contains(downInRoot)
                            } else {
                                true
                            }
                            if (!isInsideMenu) {
                                isAddMenuExpanded = false
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                })
            }
    ) {
        val todayTopSafePadding = WindowInsets.statusBars
            .union(WindowInsets.displayCutout)
            .asPaddingValues()
            .calculateTopPadding()
        if (showDecemberDecor) {
            DecemberSnowfallBackground(
                isDark = isDark,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (showNewYearsEveDecor) {
            NewYearsEveHeaderFireworks(
                isDark = isDark,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(todayTopSafePadding + 168.dp)
            )
        }
        com.example.ui.components.PullToRefreshSyncContainer(
            isSyncing = isSyncing,
            isEInk = isEInk,
            accentColor = accentColor,
            vibrationEnabled = vibrationEnabled,
            enabled = isWebDavConfigured && !isReorderMode,
            indicatorTopOffset = todayTopSafePadding,
            onRefresh = {
                viewModel.triggerManualSync()
            }
        ) {
            TodayHabitsLazyList(
                listState = listState,
                formattedDisplayDate = formattedDisplayDate,
                hasDailyNote = currentNote.isNotEmpty(),
                accentColor = accentColor,
                language = language,
                todayDateString = todayDateString,
                minWeekStartMillis = minWeekStartMillis,
                weekStartCalendar = weekStartCalendar,
                selectedDate = selectedDate,
                minDateStr = minDateStr,
                earliestHabitDateStr = earliestHabitDateStr,
                todayProgressTuple = todayProgressTuple,
                perfectDaysStats = perfectDaysStats,
                progressGlowColor = accentColor,
                gameMode = gameMode,
                unlockedStorySlots = unlockedStorySlots,
                allHabits = allHabits,
                allLogs = allLogs,
                smartInsightsInAppEnabled = smartInsightsInAppEnabled,
                userName = userName,
                smartInsightDismissedDate = smartInsightDismissedDate,
                habitsWithStats = habitsWithStats,
                dismissedReviews = dismissedReviews,
                isReorderMode = isReorderMode,
                isTodayDataLoaded = isTodayDataLoaded,
                displayItems = displayItems,
                displayedHabits = displayedHabits,
                currentlyDraggedHabitId = reorderState.currentlyDraggedHabitId,
                dragTranslationY = reorderState.dragTranslationAnim.value,
                justCompletedEvent = justCompletedEvent,
                vibrationEnabled = vibrationEnabled,
                viewModel = viewModel,
                onOpenDailyNote = { showDailyNoteDialog = true },
                onTitleClick = {
                    if (selectedDate == todayDateString) {
                        todayClickCount++
                        if (todayClickCount >= 10) {
                            viewModel.unlockSaskia()
                            showSaskiaDialog = true
                        }
                    }
                },
                onAddHabit = {
                    onDismissFirstHabitHint()
                    onAddClick()
                },
                onAddFolder = {
                    editingFolder = null
                    showFolderDialog = true
                },
                onSelectDay = { viewModel.selectDate(it) },
                onOpenDayOverview = { showDayOverviewSheet = true },
                onOpenSettings = onOpenSettings,
                onCancelReorder = { reorderState.cancelReorder() },
                onDoneReorder = { reorderState.doneReorder() },
                onHabitLongClick = { habit -> longPressedHabit = habit },
                onManualAddValue = { habitId -> manualAddValueHabitId = habitId },
                onGoalMastered = { habit, achievedVal -> goalToMaster = habit to achievedVal },
                onMoveHabitUp = { habitId -> reorderState.moveHabit(habitId, up = true, activeHabitUiItemsForSelectedDate) },
                onMoveHabitDown = { habitId -> reorderState.moveHabit(habitId, up = false, activeHabitUiItemsForSelectedDate) },
                onMoveFolderUp = { folderId -> reorderState.moveFolder(folderId, up = true, activeHabitUiItemsForSelectedDate) },
                onMoveFolderDown = { folderId -> reorderState.moveFolder(folderId, up = false, activeHabitUiItemsForSelectedDate) },
                onDragStart = { habitId -> reorderState.onDragStart(habitId) },
                onDragDelta = { dragDelta -> reorderState.onDragDelta(dragDelta, displayedHabits) },
                onDragEnd = { reorderState.onDragEnd() },
                onEditFolder = { folder ->
                    longPressedFolder = folder
                },
                pendingPastDates = pendingPastDates,
                pendingCatchUpSummary = pendingCatchUpSummary,
                catchUpInsightsEnabled = catchUpInsightsEnabled,
                onOpenCatchUpForHabit = { filterHabitId ->
                    val relevantEntries = if (filterHabitId != null) {
                        pendingCatchUpSummary.pastEntries.filter { it.habit.id == filterHabitId }
                    } else {
                        pendingCatchUpSummary.pastEntries
                    }
                    val distinctDates = relevantEntries.map { it.dateStr }.distinct()
                    if (distinctDates.size == 1 && distinctDates.first() != selectedDate) {
                        viewModel.selectDateAndSyncWeek(distinctDates.first())
                    } else {
                        catchUpFilterHabitId = filterHabitId
                        catchUpFilterFolder = null
                        showCatchUpSheet = true
                    }
                },
                onOpenCatchUpForFolder = { folder ->
                    val folderEntries = pendingCatchUpSummary.pastEntries.filter { it.habit.folderId == folder.id }
                    val distinctDates = folderEntries.map { it.dateStr }.distinct()
                    if (distinctDates.size == 1 && distinctDates.first() != selectedDate) {
                        viewModel.selectDateAndSyncWeek(distinctDates.first())
                    } else {
                        val distinctHabitIds = folderEntries.map { it.habit.id }.distinct()
                        if (distinctHabitIds.size == 1) {
                            catchUpFilterHabitId = distinctHabitIds.first()
                            catchUpFilterFolder = null
                        } else {
                            catchUpFilterHabitId = null
                            catchUpFilterFolder = folder
                        }
                        showCatchUpSheet = true
                    }
                },
                statusMap = overallCalendarData.statusMap,
                breakdownMap = overallCalendarData.breakdownMap,
                isAddMenuExpanded = isAddMenuExpanded,
                onAddMenuExpandedChange = { isAddMenuExpanded = it },
                onAddMenuBoundsChanged = { addMenuBounds = it },
                isMonthCalendarExpanded = isMonthCalendarExpanded,
                onMonthCalendarExpandedChange = { isMonthCalendarExpanded = it },
                showDecemberDecor = showDecemberDecor,
                storyTargetSuccessRate = disciplineSettings.defaultChallengeSuccessRate,
                onGraduateStoryMode = {
                    viewModel.graduateStoryModeToFreePlay()
                    showStoryGraduationDialog = true
                }
            )
        }

        if (showDecemberDecor) {
            DecemberFairyLightsOverlay(
                isDark = isDark,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = (todayTopSafePadding - 2.dp).coerceAtLeast(0.dp))
            )
        }

        if (isTodayDataLoaded && showCreateFirstHabitHint && activeHabitUiItemsForSelectedDate.isEmpty() && !isAddMenuExpanded && !isMonthCalendarExpanded) {
            val density = androidx.compose.ui.platform.LocalDensity.current
            val rootCoords = containerRootCoords
            val menuRect = addMenuBounds
            val (anchorBottomDp, anchorCenterFromEndDp) = if (rootCoords != null && rootCoords.isAttached && menuRect != null) {
                val rootRect = rootCoords.localToRoot(androidx.compose.ui.geometry.Offset.Zero)
                val containerRight = rootRect.x + rootCoords.size.width
                val bottomDp = with(density) { (menuRect.bottom - rootRect.y).toDp() }
                val centerFromEndDp = with(density) { (containerRight - (menuRect.left + menuRect.right) / 2f).toDp() }
                bottomDp to centerFromEndDp
            } else {
                (todayTopSafePadding + 68.dp) to 38.dp
            }
            CreateFirstHabitArrowHint(
                language = language,
                onDismiss = onDismissFirstHabitHint,
                anchorBottomDp = anchorBottomDp,
                anchorCenterFromEndDp = anchorCenterFromEndDp
            )
        }

        TodayDialogs(
            viewModel = viewModel,
            language = language,
            selectedDate = selectedDate,
            currentNote = currentNote,
            accentColor = accentColor,
            activeHabitUiItemsForSelectedDate = activeHabitUiItemsForSelectedDate,
            allMilestoneRewards = allMilestoneRewards,
            allArePaused = allArePaused,
            showDailyNoteDialog = showDailyNoteDialog,
            onDismissDailyNoteDialog = { showDailyNoteDialog = false },
            showFolderDialog = showFolderDialog,
            editingFolder = editingFolder,
            onDismissFolderDialog = { showFolderDialog = false },
            onRequestCreateFolder = {
                editingFolder = null
                showFolderDialog = true
            },
            showDayOverviewSheet = showDayOverviewSheet,
            onDismissDayOverviewSheet = { showDayOverviewSheet = false },
            pendingCatchUpCount = pendingCatchUpSummary.pastPendingCount,
            pendingCatchUpDaysCount = pendingCatchUpSummary.pastEntries.map { it.dateStr }.distinct().size,
            onOpenCatchUp = {
                catchUpFilterHabitId = null
                catchUpFilterFolder = null
                showCatchUpSheet = true
            },
            onStartReorder = {
                showDayOverviewSheet = false
                longPressedHabit = null
                longPressedFolder = null
                if (onNavigateToReorder != null) {
                    onNavigateToReorder.invoke()
                } else {
                    reorderState.startReorder(allHabits, allFolders, activeHabitUiItemsForSelectedDate)
                }
            },
            longPressedHabit = longPressedHabit,
            onDismissLongPressAction = { longPressedHabit = null },
            onEditHabit = onEditHabit,
            showDeleteConfirmHabit = showDeleteConfirmHabit,
            onDismissDeleteConfirm = { showDeleteConfirmHabit = null },
            showArchiveConfirmHabit = showArchiveConfirmHabit,
            onDismissArchiveConfirm = { showArchiveConfirmHabit = null },
            manualAddValueHabitId = manualAddValueHabitId,
            onDismissManualAddValue = { manualAddValueHabitId = null },
            showSaskiaDialog = showSaskiaDialog,
            onDismissSaskiaDialog = { showSaskiaDialog = false },
            goalToMaster = goalToMaster,
            onDismissGoalDialog = { habitId ->
                if (habitId != null) {
                    viewModel.dismissGoalDialog(habitId)
                }
                goalToMaster = null
            },
            onRequestArchiveHabit = { habitToArchive -> showArchiveConfirmHabit = habitToArchive },
            onRequestDeleteHabit = { habitToDelete -> showDeleteConfirmHabit = habitToDelete }
        )

        if (longPressedFolder != null) {
            val folderId = longPressedFolder!!.id
            val folderHabits = activeHabitUiItemsForSelectedDate.filter { it.habit.folderId == folderId && !it.isSwappedOutDay }
            val eligibleHabits = folderHabits.filter {
                (it.habit.minimalViableValue != null && it.habit.minimalViableValue > 0f) || it.habit.minimalViableText.isNotBlank()
            }
            val hasFolderMVConfig = eligibleHabits.isNotEmpty()
            val isFolderMVActive = hasFolderMVConfig && eligibleHabits.all { it.isMinimalViable }

            FolderActionBottomSheet(
                folder = longPressedFolder!!,
                language = language,
                hasMinimalViableConfig = hasFolderMVConfig,
                isMinimalViableActive = isFolderMVActive,
                onToggleMinimalViable = {
                    viewModel.toggleMinimalViableFolder(folderId)
                    longPressedFolder = null
                },
                onEditFolder = {
                    editingFolder = longPressedFolder
                    showFolderDialog = true
                    longPressedFolder = null
                },
                onReorder = {
                    longPressedFolder = null
                    showDayOverviewSheet = false
                    if (onNavigateToReorder != null) {
                        onNavigateToReorder.invoke()
                    } else {
                        reorderState.startReorder(allHabits, allFolders, activeHabitUiItemsForSelectedDate)
                    }
                },
                onDeleteFolder = {
                    viewModel.deleteFolder(longPressedFolder!!)
                    longPressedFolder = null
                },
                onDismiss = {
                    longPressedFolder = null
                }
            )
        }

        if (syncErrorLog != null) {
            com.example.ui.components.SyncErrorDialog(
                errorLog = syncErrorLog!!,
                isEInk = isEInk,
                onDismiss = { viewModel.dismissSyncErrorLog() }
            )
        }

        if (showCatchUpSheet) {
            PendingCatchUpSheet(
                summary = pendingCatchUpSummary,
                allLogs = allLogs,
                language = language,
                accentColor = accentColor,
                initialFilterHabitId = catchUpFilterHabitId,
                initialFilterFolder = catchUpFilterFolder,
                todayDateString = todayDateString,
                pauseCreditState = pauseCreditState,
                onDismiss = { showCatchUpSheet = false },
                onComplete = { viewModel.completePendingEntry(it) },
                onFail = { viewModel.failPendingEntry(it) },
                onPause = { viewModel.pausePendingEntry(it) },
                onRest = { viewModel.restPendingEntry(it) },
                onLogNumeric = { entry, value -> viewModel.logPendingNumericEntry(entry, value) },
                onNavigateToDate = { dateStr ->
                    showCatchUpSheet = false
                    viewModel.selectDateAndSyncWeek(dateStr)
                }
            )
        }

        if (showStoryGraduationDialog) {
            com.example.ui.dialogs.ExplanationDialog(
                title = com.example.tr(
                    language,
                    "Freies Spiel freigeschaltet!",
                    "თავისუფალი რეჟიმი გაიხსნა!",
                    "自由模式已解锁！",
                    "Free Play Unlocked!",
                    "Jeu libre débloqué !"
                ),
                explanation = com.example.tr(
                    language,
                    "Stark durchgezogen! Du hast alle 3 Story-Zyklen erfolgreich abgeschlossen und deine ersten Gewohnheiten stabil aufgebaut.\n\nAb sofort bist du im Freien Spiel — du kannst jetzt ohne Slot-Limit weiterwachsen.",
                    "შესანიშნავია! 3-ვე Story ციკლი წარმატებით დაასრულე. ახლა თავისუფალ რეჟიმში ხარ ლიმიტის გარეშე.",
                    "太棒了！你已成功完成全部 3 个故事周期，现在正式进入无槽位限制的自由模式。",
                    "Amazing consistency! You completed all 3 Story cycles and built a strong foundation.\n\nYou're now in Free Play — grow without slot limits.",
                    "Bravo ! Vous avez complété les 3 cycles Histoire. Vous êtes désormais en mode Jeu libre sans limite."
                ),
                language = language,
                accentColor = accentColor,
                onDismiss = { showStoryGraduationDialog = false }
            )
        }
    }
}
