package com.example.ui.screens.createhabit

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.data.MilestoneReward
import com.example.tr

@Composable
fun CreateHabitStepDetails(
    language: String,
    remindersList: List<String>,
    onAddReminderClick: () -> Unit,
    onRemoveReminder: (Int) -> Unit,
    onEditReminder: (Int, String) -> Unit,
    stackedOnHabitId: Int?,
    onSelectStackedHabit: (Habit?) -> Unit,
    activeHabits: List<Habit>,
    allFolders: List<HabitFolder>,
    placeholderWhy: String,
    onMotivationWhyChange: (String) -> Unit,
    milestoneRewards: List<MilestoneReward>,
    onAddRewardClick: () -> Unit,
    onRemoveReward: (MilestoneReward) -> Unit,
    type: String,
    minimalViableValueStr: String,
    minimalViableText: String,
    onMinimalViableRuleChange: (String) -> Unit,
    unit: String,
    activeColor: Color,
    onShowInfoDialog: (String, String) -> Unit
) {
    HabitRemindersCard(
        language = language,
        reminders = remindersList,
        onAddReminderClick = onAddReminderClick,
        onRemoveReminder = onRemoveReminder,
        onEditReminder = onEditReminder,
        activeColor = activeColor
    )

    HabitStackingCard(
        language = language,
        selectedStackedHabit = activeHabits.find { it.id == stackedOnHabitId },
        onSelectStackedHabit = onSelectStackedHabit,
        activeHabits = activeHabits,
        allFolders = allFolders,
        accentColor = activeColor,
        onShowInfoDialog = onShowInfoDialog
    )

    HabitMotivationCard(
        language = language,
        motivationWhy = placeholderWhy,
        onMotivationWhyChange = onMotivationWhyChange,
        accentColor = activeColor,
        onShowInfoDialog = onShowInfoDialog
    )

    HabitMilestoneRewardsCard(
        language = language,
        milestoneRewards = milestoneRewards,
        onAddRewardClick = onAddRewardClick,
        onRemoveReward = onRemoveReward,
        onShowInfoDialog = {
            onShowInfoDialog(
                tr(language, "Meilenstein-Belohnungen", "Milestone ჯილდოები", "里程碑奖励", "Milestone Rewards"),
                tr(language, "Verknüpfe Belohnungen direkt mit Erfolgen (z.B. 30 Tage Streak = Massage oder neues Buch). Sobald du den Meilenstein erreichst, wird dir die Belohnung freigeschaltet!", "დააკავშირეთ ჯილდოები მიღწევებთან. როდესაც მიაღწევთ ეტაპს, ჯილდო განბლოკილია!", "将奖励直接与成就关联（如达到 30 天连续打卡 = 奖励自己一次按摩或一本新书）。一旦达到里程碑，奖励即刻解锁！", "Link rewards directly to milestones (e.g., 30-day streak = get a massage or buy a book). Once you hit the milestone, your reward is unlocked!")
            )
        }
    )

    HabitMinimalViableCard(
        language = language,
        minimalViableRule = if (type == "NUMBER") minimalViableValueStr else minimalViableText,
        onMinimalViableRuleChange = onMinimalViableRuleChange,
        isNumeric = type == "NUMBER",
        unit = unit,
        accentColor = activeColor,
        onShowInfoDialog = onShowInfoDialog
    )
}
