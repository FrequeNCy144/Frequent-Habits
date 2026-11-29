package com.example.ui.screens.createhabit

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.data.MilestoneReward
import com.example.tr
import com.example.ui.theme.LocalEInkMode
import com.example.ui.theme.TextSecondary

@Composable
fun CreateHabitStepExtras(
    language: String,
    activeColor: Color,
    // Preview summary
    name: String,
    selectedIcon: String,
    frequency: String,
    timesWeekly: Int,
    targetDaysPerMonth: Int,
    targetDaysPerYear: Int,
    specificType: String,
    specificDaysSet: Set<Int>,
    selectedMonthDays: Set<Int>,
    selectedYearDays: Set<String>,
    intervalDays: Int,
    unit: String,
    // Reminders
    remindersList: List<String>,
    onAddReminderClick: () -> Unit,
    onRemoveReminder: (Int) -> Unit,
    onEditReminder: (Int, String) -> Unit,
    // Folder & Start Date summary
    allFolders: List<HabitFolder>,
    selectedFolderId: Int?,
    onFolderSelected: (Int?) -> Unit,
    onCreateFolder: ((name: String, icon: String, color: String) -> Int)?,
    startDateStr: String,
    // Mindset: Motivation + Minimal Viable
    type: String,
    placeholderWhy: String,
    onMotivationWhyChange: (String) -> Unit,
    minimalViableValueStr: String,
    minimalViableText: String,
    onMinimalViableRuleChange: (String) -> Unit,
    // Stacking
    stackedOnHabitId: Int?,
    onSelectStackedHabit: (Habit?) -> Unit,
    activeHabits: List<Habit>,
    // Challenge & Rewards
    isNegative: Boolean,
    targetValueStr: String,
    isFinishable: Boolean,
    onFinishableChange: (Boolean) -> Unit,
    totalTargetValueStr: String,
    onTotalTargetValueChange: (String) -> Unit,
    difficulty: String,
    onDifficultyChange: (String) -> Unit,
    challengeMode: String,
    onChallengeModeChange: (String) -> Unit,
    challengeSuccessRate: Int,
    onChallengeSuccessRateChange: (Int) -> Unit,
    milestoneRewards: List<MilestoneReward>,
    onAddRewardClick: () -> Unit,
    onRemoveReward: (MilestoneReward) -> Unit,
    onShowInfoDialog: (String, String) -> Unit
) {
    val isEInk = LocalEInkMode.current
    val selectedFolder = allFolders.find { it.id == selectedFolderId }
    val selectedStackedHabit = activeHabits.find { it.id == stackedOnHabitId }
    val minimalRuleValue = if (type == "NUMBER") minimalViableValueStr else minimalViableText

    // Top Summary Preview of the habit before creating
    HabitWizardSummaryCard(
        language = language,
        name = name,
        selectedIcon = selectedIcon,
        activeColor = activeColor,
        isNegative = isNegative,
        type = type,
        targetValueStr = targetValueStr,
        unit = unit,
        frequency = frequency,
        timesWeekly = timesWeekly,
        targetDaysPerMonth = targetDaysPerMonth,
        targetDaysPerYear = targetDaysPerYear,
        specificType = specificType,
        specificDaysSet = specificDaysSet,
        selectedMonthDays = selectedMonthDays,
        selectedYearDays = selectedYearDays,
        intervalDays = intervalDays,
        startDateStr = startDateStr
    )

    Text(
        text = tr(
            language,
            "Alle Extras sind optional – passe bei Bedarf Erinnerungen, Ordner oder Ziele an.",
            "ყველა დამატებითი პარამეტრი არჩევითია.",
            "以下进阶选项均为可选——可按需设置提醒、文件夹或目标。",
            "Everything here is optional — customize reminders, folders, or goals as needed.",
            "Tout ici est optionnel — personnalisez rappels, dossiers ou objectifs si besoin."
        ),
        style = MaterialTheme.typography.bodySmall,
        color = TextSecondary,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
    )

    // 1. Reminders
    ExtraAccordionCard(
        title = tr(language, "Erinnerungen", "შეხსენებები", "提醒通知", "Reminders", "Rappels"),
        summaryText = if (remindersList.isEmpty()) {
            tr(language, "Keine", "გამორთულია", "无提醒", "None", "Aucun")
        } else {
            remindersList.joinToString(", ")
        },
        hasActiveValue = remindersList.isNotEmpty(),
        icon = Icons.Default.Notifications,
        activeColor = activeColor,
        initiallyExpanded = remindersList.isNotEmpty()
    ) {
        HabitRemindersSectionBody(
            language = language,
            activeColor = activeColor,
            reminders = remindersList,
            onAddReminderClick = onAddReminderClick,
            onRemoveReminder = onRemoveReminder,
            onEditReminder = onEditReminder
        )
    }

    // 2. Folder
    val folderSummary = selectedFolder?.name
        ?: tr(language, "Kein Ordner", "საქაღალდის გარეშე", "无文件夹", "No folder", "Sans dossier")
    ExtraAccordionCard(
        title = tr(language, "Ordner", "საქაღალდე", "文件夹", "Folder", "Dossier"),
        summaryText = folderSummary,
        hasActiveValue = selectedFolder != null,
        icon = Icons.Default.FolderOpen,
        activeColor = activeColor,
        initiallyExpanded = selectedFolder != null
    ) {
        HabitFolderAndStartBody(
            language = language,
            activeColor = activeColor,
            allFolders = allFolders,
            selectedFolderId = selectedFolderId,
            onFolderSelected = onFolderSelected,
            onCreateFolder = onCreateFolder
        )
    }

    // 3. Mindset: Motivation & Minimal Viable Rule
    val hasMindset = placeholderWhy.isNotBlank() || minimalRuleValue.isNotBlank()
    ExtraAccordionCard(
        title = tr(language, "Motivation & Notfall-Regel", "მოტივაცია და მინ. ვერსია", "动机与保底规则", "Motivation & Fallback", "Motivation et repli"),
        summaryText = when {
            placeholderWhy.isNotBlank() -> placeholderWhy
            minimalRuleValue.isNotBlank() -> minimalRuleValue
            else -> tr(language, "Optional", "არჩევითი", "可选", "Optional", "Optionnel")
        },
        hasActiveValue = hasMindset,
        icon = Icons.Default.Psychology,
        activeColor = activeColor,
        initiallyExpanded = hasMindset
    ) {
        HabitMindsetSectionBody(
            language = language,
            activeColor = activeColor,
            isNumeric = type == "NUMBER",
            unit = unit,
            motivationWhy = placeholderWhy,
            onMotivationWhyChange = onMotivationWhyChange,
            minimalViableRule = minimalRuleValue,
            onMinimalViableRuleChange = onMinimalViableRuleChange,
            onShowInfoDialog = onShowInfoDialog
        )
    }

    // 4. Routine Anchor (Habit Stacking)
    ExtraAccordionCard(
        title = tr(language, "Routine-Anker (Stacking)", "ჩვევების დაწყობა", "习惯叠加锚点", "Routine Anchor", "Ancrage (Stacking)"),
        summaryText = selectedStackedHabit?.name ?: tr(language, "Optional", "არჩევითი", "可选", "Optional", "Optionnel"),
        hasActiveValue = selectedStackedHabit != null,
        icon = Icons.Default.Layers,
        activeColor = activeColor,
        initiallyExpanded = selectedStackedHabit != null
    ) {
        HabitStackingSectionBody(
            language = language,
            activeColor = activeColor,
            selectedStackedHabit = selectedStackedHabit,
            onSelectStackedHabit = onSelectStackedHabit,
            activeHabits = activeHabits,
            allFolders = allFolders,
            onShowInfoDialog = onShowInfoDialog
        )
    }

    // 5. Challenge Goal & Milestone Rewards
    val hasGoalExtras = isFinishable || milestoneRewards.isNotEmpty()
    val challengeSummary = when {
        isFinishable && milestoneRewards.isNotEmpty() -> tr(
            language,
            "Challenge · ${milestoneRewards.size} Belohnungen",
            "გამოწვევა · ${milestoneRewards.size} ჯილდო",
            "挑战目标 · ${milestoneRewards.size} 项奖励",
            "Challenge · ${milestoneRewards.size} rewards",
            "Défi · ${milestoneRewards.size} récompenses"
        )
        isFinishable -> tr(language, "Challenge aktiv", "გამოწვევა ჩართულია", "挑战模式已开启", "Challenge active", "Défi actif")
        milestoneRewards.isNotEmpty() -> tr(
            language,
            "${milestoneRewards.size} Belohnung(en)",
            "${milestoneRewards.size} ჯილდო",
            "${milestoneRewards.size} 项奖励",
            "${milestoneRewards.size} reward(s)",
            "${milestoneRewards.size} récompense(s)"
        )
        else -> tr(language, "Dauerhafte Routine", "მუდმივი ჩვევა", "持续日常习惯", "Ongoing routine", "Routine continue")
    }

    ExtraAccordionCard(
        title = tr(language, "Challenge & Belohnungen", "გამოწვევა და ჯილდოები", "挑战与里程碑奖励", "Challenge & Rewards", "Défi et récompenses"),
        summaryText = challengeSummary,
        hasActiveValue = hasGoalExtras,
        icon = Icons.Default.EmojiEvents,
        activeColor = activeColor,
        initiallyExpanded = hasGoalExtras
    ) {
        HabitChallengeAndRewardsSectionBody(
            language = language,
            activeColor = activeColor,
            isEInk = isEInk,
            isNumeric = type == "NUMBER",
            isNegative = isNegative,
            unit = unit,
            targetValue = targetValueStr,
            isFinishable = isFinishable,
            onFinishableChange = onFinishableChange,
            totalTargetValue = totalTargetValueStr,
            onTotalTargetValueChange = onTotalTargetValueChange,
            difficulty = difficulty,
            onDifficultyChange = onDifficultyChange,
            challengeMode = challengeMode,
            onChallengeModeChange = onChallengeModeChange,
            challengeSuccessRate = challengeSuccessRate,
            onChallengeSuccessRateChange = onChallengeSuccessRateChange,
            milestoneRewards = milestoneRewards,
            onAddRewardClick = onAddRewardClick,
            onRemoveReward = onRemoveReward,
            onShowInfoDialog = onShowInfoDialog
        )
    }
}
