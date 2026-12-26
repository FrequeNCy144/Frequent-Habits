package com.example.ui.components

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.UnlockedAchievementInfo
import com.example.ui.*
import com.example.ui.screens.profile.AchievementUnlockedOverlay
import com.example.ui.screens.profile.FullScreensCelebrationConfetti
import com.example.ui.screens.today.HabitSymbolLegendDialog
import com.example.ui.screens.today.MissedDayGuideDialog

@Composable
fun MainRootOverlays(
    pendingWidgetHabitId: Int?,
    newlyUnlockedAchievement: UnlockedAchievementInfo?,
    showOnboardingCelebration: Boolean,
    onDismissOnboardingCelebration: () -> Unit,
    viewModel: HabitsViewModel,
    language: String
) {
    val showFirstHabitSymbolLegend by viewModel.showFirstHabitSymbolLegend.collectAsStateWithLifecycle()
    val showFirstMissedDayGuide by viewModel.showFirstMissedDayGuide.collectAsStateWithLifecycle()
    val pendingWindowDays by viewModel.pendingWindowDays.collectAsStateWithLifecycle()
    val accentColor by viewModel.accentColor.collectAsStateWithLifecycle()

    if (pendingWidgetHabitId != null) {
        WidgetAddValueDialog(
            habitId = pendingWidgetHabitId,
            viewModel = viewModel,
            language = language,
            accentColor = accentColor,
            onDismiss = { viewModel.clearPendingWidgetHabitId() }
        )
    }

    if (newlyUnlockedAchievement != null) {
        AchievementUnlockedOverlay(
            achievement = newlyUnlockedAchievement,
            language = language,
            onDismiss = { viewModel.dismissUnlockedAchievement() },
            onClaimReward = { rewardId ->
                if (rewardId != null) {
                    viewModel.redeemMilestoneReward(rewardId)
                }
                viewModel.dismissUnlockedAchievement()
            },
            accentColor = accentColor
        )
    }

    if (showOnboardingCelebration) {
        FullScreensCelebrationConfetti(
            onFinished = onDismissOnboardingCelebration
        )
    }

    if (showFirstHabitSymbolLegend) {
        HabitSymbolLegendDialog(
            language = language,
            isFirstHabitIntro = true,
            accentColor = accentColor,
            onDismiss = { viewModel.dismissFirstHabitSymbolLegend() }
        )
    } else if (showFirstMissedDayGuide) {
        MissedDayGuideDialog(
            language = language,
            pendingWindowDays = pendingWindowDays,
            isFirstMissedIntro = true,
            accentColor = accentColor,
            onOpenCatchUp = {
                viewModel.dismissFirstMissedDayGuide()
                viewModel.requestOpenCatchUpSheet()
            },
            onDismiss = { viewModel.dismissFirstMissedDayGuide() }
        )
    }
}
