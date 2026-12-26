package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.FocusTimerManager
import com.example.data.Habit
import com.example.data.MilestoneReward
import com.example.ui.HabitIconMapping
import com.example.ui.HabitsViewModel
import com.example.ui.deleteHabit
import com.example.ui.deleteMilestoneReward
import com.example.ui.restartCurrentStoryCycle
import com.example.ui.toggleRedeemMilestoneReward
import com.example.ui.updateUserName
import com.example.ui.screens.profile.*
import com.example.ui.theme.*

@Composable
fun ProfileScreen(
    viewModel: HabitsViewModel,
    language: String,
    onSettingsClick: (String?) -> Unit,
    onOpenHabitDetail: ((Habit) -> Unit)? = null,
    listState: LazyListState = rememberLazyListState()
) {
    val habits by viewModel.allHabits.collectAsStateWithLifecycle()
    val allLogs by viewModel.allLogs.collectAsStateWithLifecycle()
    val profileStats by viewModel.profileStats.collectAsStateWithLifecycle()
    val perfectDaysState by viewModel.perfectDaysStats.collectAsStateWithLifecycle()
    val allMilestoneRewards by viewModel.allMilestoneRewards.collectAsStateWithLifecycle(initialValue = emptyList())
    val todayDateString by viewModel.todayDateString.collectAsStateWithLifecycle()

    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val profileImageUri by viewModel.profileImageUri.collectAsStateWithLifecycle()
    val accentColorName by viewModel.accentColorName.collectAsStateWithLifecycle()
    val disciplineSettings by viewModel.disciplineSettings.collectAsStateWithLifecycle()
    val pauseCreditState by viewModel.pauseCreditState.collectAsStateWithLifecycle()
    val storyProgress by viewModel.storyModeProgress.collectAsStateWithLifecycle()
    val accentColor = remember(accentColorName) { HabitIconMapping.getColor(accentColorName) }
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    var activeExplanation by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showStoryDetailsDialog by remember { mutableStateOf(false) }
    var selectedOrbitAchievementId by rememberSaveable { mutableStateOf<String?>(null) }
    var showOverviewSheet by remember { mutableStateOf(false) }
    var habitToDelete by remember { mutableStateOf<Habit?>(null) }
    var rewardToDelete by remember { mutableStateOf<MilestoneReward?>(null) }

    val backupFolderUri by viewModel.backupFolderUri.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
    val isTimerRunning by FocusTimerManager.isRunning.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val hasUsedTimer = remember(isTimerRunning) {
        isTimerRunning ||
            context.getSharedPreferences("${context.packageName}_preferences", android.content.Context.MODE_PRIVATE)
                .getBoolean("has_used_focus_timer", false)
    }
    val hasBackup = remember(backupFolderUri, syncStatus) {
        com.example.data.BackupArchiveHelper.isBackupSafeUnlocked(context, backupFolderUri)
    }

    val evaluationResult = remember(
        habits,
        allLogs,
        profileStats,
        perfectDaysState,
        allMilestoneRewards,
        language,
        todayDateString,
        hasUsedTimer,
        hasBackup,
        storyProgress.isStoryActive,
        storyProgress.isCompleted,
        storyProgress.totalXpDays
    ) {
        FrequencyEngine.evaluate(
            habits = habits,
            logs = allLogs,
            profileStats = profileStats,
            perfectDaysStats = perfectDaysState,
            milestoneRewards = allMilestoneRewards,
            language = language,
            todayDateString = todayDateString,
            hasUsedTimer = hasUsedTimer,
            hasBackup = hasBackup,
            isStoryModeActive = storyProgress.isStoryActive,
            storyModeCompleted = storyProgress.isCompleted,
            storyXpDays = storyProgress.totalXpDays
        )
    }

    val customAchievements = remember(evaluationResult.allAchievements) {
        evaluationResult.allAchievements.filter { it.category == FrequencyCategory.CUSTOM }
    }
    val masteredGoals = remember(habits) {
        habits.filter { it.isFinishable && it.isCompletedGoal }
    }

    val selectedSpotlightAchievement = remember(
        evaluationResult.allAchievements,
        selectedOrbitAchievementId
    ) {
        selectedOrbitAchievementId?.let { id ->
            evaluationResult.allAchievements.firstOrNull { it.id == id }
        }
    }

    val starMapState = rememberFrequencyStarMapState()
    val systemCategories = remember {
        listOf(
            FrequencyCategory.SIGNALS,
            FrequencyCategory.PERFECT_DAYS,
            FrequencyCategory.COMPLETIONS
        )
    }

    val requestDeleteAchievement: (FrequencyAchievement) -> Unit = { ach ->
        when {
            ach.milestoneReward != null -> rewardToDelete = ach.milestoneReward
            ach.finishableHabit != null && ach.finishableHabit.isCompletedGoal -> habitToDelete = ach.finishableHabit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvasBg)
    ) {
        // LAYER 1: Full-Screen Interactive Obsidian-Style Celestial Star Map Canvas
        FrequencyOrbitCanvas(
            allAchievements = evaluationResult.allAchievements,
            stats = evaluationResult.ringsStats,
            selectedAchievementId = selectedSpotlightAchievement?.id,
            onSelectAchievement = { ach -> selectedOrbitAchievementId = ach.id },
            onCenterSealClick = { _ -> showOverviewSheet = true },
            language = language,
            palette = palette,
            modifier = Modifier.fillMaxSize(),
            starMapState = starMapState,
            onDismissSpotlight = { selectedOrbitAchievementId = null }
        )

        // LAYER 2: Clean Floating Header Bar (matches Today & Stats breathing room)
        val topSafePadding = WindowInsets.statusBars
            .union(WindowInsets.displayCutout)
            .asPaddingValues()
            .calculateTopPadding()
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.canvasBg.copy(alpha = if (isEInk) 1.0f else 0.94f),
                            palette.canvasBg.copy(alpha = if (isEInk) 0.95f else 0.68f),
                            Color.Transparent
                        )
                    )
                )
                .padding(top = topSafePadding + 20.dp, start = 16.dp, end = 16.dp, bottom = 14.dp)
        ) {
            ProfileTopBar(
                language = language,
                accentColor = accentColor,
                subtitle = null,
                onModeStatusClick = { showStoryDetailsDialog = true },
                onOverviewClick = { showOverviewSheet = true },
                onSettingsClick = { onSettingsClick(null) }
            )
        }

        // LAYER 3: Floating Bottom HUD (Spotlight Card when a star is focused, else sleek Progress Capsule)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 92.dp, start = 16.dp, end = 16.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            AnimatedVisibility(
                visible = selectedSpotlightAchievement == null,
                enter = fadeIn(tween(140)) + slideInVertically(
                    animationSpec = tween(140),
                    initialOffsetY = { it / 4 }
                ),
                exit = fadeOut(tween(90)) + slideOutVertically(
                    animationSpec = tween(90),
                    targetOffsetY = { it / 4 }
                )
            ) {
                StoryModeXpBar(
                    storyProgress = storyProgress,
                    totalUnlockedAchievements = evaluationResult.ringsStats.totalUnlocked,
                    totalPossibleAchievements = evaluationResult.ringsStats.totalPossible,
                    language = language,
                    accentColor = accentColor,
                    palette = palette,
                    onClick = {
                        if (storyProgress.isStoryActive) {
                            showStoryDetailsDialog = true
                        } else {
                            showOverviewSheet = true
                        }
                    }
                )
            }

            AnimatedVisibility(
                visible = selectedSpotlightAchievement != null,
                enter = slideInVertically(
                    animationSpec = tween(115),
                    initialOffsetY = { it / 3 }
                ) + fadeIn(tween(105)),
                exit = slideOutVertically(
                    animationSpec = tween(90),
                    targetOffsetY = { it / 3 }
                ) + fadeOut(tween(80))
            ) {
                if (selectedSpotlightAchievement != null) {
                    FrequencyOrbitSpotlightCard(
                        achievement = selectedSpotlightAchievement,
                        language = language,
                        palette = palette,
                        onRedeemReward = { id, redeemed ->
                            viewModel.toggleRedeemMilestoneReward(id, redeemed)
                        },
                        onOpenHabit = onOpenHabitDetail?.let { open ->
                            { habitId -> habits.firstOrNull { h -> h.id == habitId }?.let(open) }
                        },
                        onDeleteAchievement = requestDeleteAchievement,
                        onDismiss = { selectedOrbitAchievementId = null }
                    )
                }
            }
        }

        // LAYER 4: Universe Progress, Streaks & Personal Goals Overview Sheet (Center Sun / Header tap)
        if (showOverviewSheet) {
            UniverseOverviewSheet(
                stats = evaluationResult.ringsStats,
                categories = systemCategories,
                comingUp = evaluationResult.comingUp,
                habitStreaks = profileStats.habitStreaks,
                allAchievements = evaluationResult.allAchievements,
                masteredGoals = masteredGoals,
                customAchievements = customAchievements,
                allMilestoneRewards = allMilestoneRewards,
                language = language,
                accentColor = accentColor,
                palette = palette,
                onSelectGalaxy = { galaxyId ->
                    showOverviewSheet = false
                    selectedOrbitAchievementId = null
                    starMapState.focusOnGalaxy(galaxyId)
                },
                onFocusAchievement = { ach ->
                    showOverviewSheet = false
                    starMapState.focusOnGalaxy(resolveTargetGalaxyId(ach))
                    selectedOrbitAchievementId = ach.id
                },
                onRedeemReward = { id, redeemed -> viewModel.toggleRedeemMilestoneReward(id, redeemed) },
                onDeleteReward = { reward -> rewardToDelete = reward },
                onViewHabitStats = { habit ->
                    showOverviewSheet = false
                    onOpenHabitDetail?.invoke(habit)
                },
                onDeleteMasteredGoal = { habit -> habitToDelete = habit },
                onDismiss = { showOverviewSheet = false },
                storyProgress = storyProgress,
                onOpenStoryDetails = {
                    showOverviewSheet = false
                    showStoryDetailsDialog = true
                }
            )
        }

        // LAYER 5: Dialogs & Overlays
        if (showStoryDetailsDialog) {
            StoryModeProgressDialog(
                storyProgress = storyProgress,
                language = language,
                accentColor = accentColor,
                disciplineSettings = disciplineSettings,
                pauseCreditState = pauseCreditState,
                onRestartCycle = if (storyProgress.needsRetry) {
                    { viewModel.restartCurrentStoryCycle() }
                } else null,
                onOpenSettings = {
                    showStoryDetailsDialog = false
                    onSettingsClick("behavior")
                },
                onDismiss = { showStoryDetailsDialog = false }
            )
        }

        ProfileDialogsOverlay(
            showEditNameDialog = false,
            userName = userName,
            profileImageUri = profileImageUri,
            language = language,
            onSaveName = { viewModel.updateUserName(it) },
            onChangePhoto = {},
            onDismissEditNameDialog = {},
            activeExplanation = activeExplanation,
            onDismissExplanation = { activeExplanation = null },
            showProfileShareDialog = false,
            onDismissProfileShareDialog = {},
            habits = habits,
            allLogs = allLogs,
            habitToDelete = habitToDelete,
            onConfirmDeleteHabit = { habit ->
                viewModel.deleteHabit(habit)
                if (selectedSpotlightAchievement?.habitId == habit.id) {
                    selectedOrbitAchievementId = null
                }
                habitToDelete = null
            },
            onDismissDeleteHabit = { habitToDelete = null },
            rewardToDelete = rewardToDelete,
            onConfirmDeleteReward = { reward ->
                viewModel.deleteMilestoneReward(reward)
                if (selectedSpotlightAchievement?.milestoneReward?.id == reward.id) {
                    selectedOrbitAchievementId = null
                }
                rewardToDelete = null
            },
            onDismissDeleteReward = { rewardToDelete = null },
            accentColor = accentColor
        )
    }
}
