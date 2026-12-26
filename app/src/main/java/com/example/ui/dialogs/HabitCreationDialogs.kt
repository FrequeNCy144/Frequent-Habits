package com.example.ui.dialogs
import com.frequent.habits.R

import androidx.compose.ui.res.painterResource

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import com.example.ui.screens.profile.AchievementBadge
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.tr
import com.example.ui.components.*
import com.example.ui.theme.*




data class StandardTrophyOption(
    val id: String,
    val type: String,
    val tier: String,
    val titleDe: String,
    val titleEn: String,
    val descDe: String,
    val descEn: String,
    val titleKa: String = titleEn,
    val descKa: String = descEn,
    val titleZh: String = titleEn,
    val descZh: String = descEn,
    val titleFr: String = titleEn,
    val descFr: String = descEn,
    val titleRu: String = titleEn,
    val descRu: String = descEn
) {
    fun getLocalizedTitle(language: String): String = when(language) {
        "de" -> titleDe
        "ka" -> titleKa
        "zh" -> titleZh
        "fr" -> titleFr
        "ru" -> titleRu
        else -> titleEn
    }
    fun getLocalizedDesc(language: String): String = when(language) {
        "de" -> descDe
        "ka" -> descKa
        "zh" -> descZh
        "fr" -> descFr
        "ru" -> descRu
        else -> descEn
    }
}

val STANDARD_TROPHIES = listOf(
    StandardTrophyOption("COMP_10", "COMPLETIONS", "COMP_10", "10 Abschlüsse", "10 Completions", "Insgesamt 10 Gewohnheits-Abschlüsse erreichen", "Achieve 10 total completions", "10 დასრულება", "მიაღწიეთ 10 დასრულებას", "10 次完成", "累计达成 10 次习惯完成", "10 accomplissements", "Atteindre 10 accomplissements au total", "10 выполнений", "Достигнуть 10 выполнений всего"),
    StandardTrophyOption("COMP_50", "COMPLETIONS", "COMP_50", "50 Abschlüsse", "50 Completions", "Insgesamt 50 Gewohnheits-Abschlüsse erreichen", "Achieve 50 total completions", "50 დასრულება", "მიაღწიეთ 50 დასრულებას", "50 次完成", "累计达成 50 次习惯完成", "50 accomplissements", "Atteindre 50 accomplissements au total", "50 выполнений", "Достигнуть 50 выполнений всего"),
    StandardTrophyOption("COMP_200", "COMPLETIONS", "COMP_200", "200 Abschlüsse", "200 Completions", "Insgesamt 200 Gewohnheits-Abschlüsse erreichen", "Achieve 200 total completions", "200 დასრულება", "მიაღწიეთ 200 დასრულებას", "200 次完成", "累计达成 200 次习惯完成", "200 accomplissements", "Atteindre 200 accomplissements au total", "200 выполнений", "Достигнуть 200 выполнений всего"),
    StandardTrophyOption("COMP_500", "COMPLETIONS", "COMP_500", "500 Abschlüsse", "500 Completions", "Insgesamt 500 Gewohnheits-Abschlüsse erreichen", "Achieve 500 total completions", "500 დასრულება", "მიაღწიეთ 500 დასრულებას", "500 次完成", "累计达成 500 次习惯完成", "500 accomplissements", "Atteindre 500 accomplissements au total", "500 выполнений", "Достигнуть 500 выполнений всего"),
    StandardTrophyOption("COMP_1000", "COMPLETIONS", "COMP_1000", "1000 Abschlüsse", "1000 Completions", "Insgesamt 1000 Gewohnheits-Abschlüsse erreichen", "Achieve 1000 total completions", "1000 დასრულება", "მიაღწიეთ 1000 დასრულებას", "1000 次完成", "累计达成 1000 次习惯完成", "1000 accomplissements", "Atteindre 1000 accomplissements au total", "1000 выполнений", "Достигнуть 1000 выполнений всего"),
    StandardTrophyOption("WOOD", "STREAK", "WOOD", "7 Tage Serie (Holz)", "7-Day Streak (Wood)", "Eine 7-Tage-Serie erreichen", "Achieve a 7-day streak", "7-დღიანი სერია (ხე)", "მიაღწიეთ 7-დღიან სერიას", "7 天连续（木质）", "达成 7 天连续打卡", "Série de 7 jours (Bois)", "Atteindre une série de 7 jours", "Серия 7 дней (Дерево)", "Достигнуть серии из 7 дней"),
    StandardTrophyOption("BRONZE", "STREAK", "BRONZE", "14 Tage Serie (Bronze)", "14-Day Streak (Bronze)", "Eine 14-Tage-Serie erreichen", "Achieve a 14-day streak", "14-დღიანი სერია (ბრინჯაო)", "მიაღწიეთ 14-დღიან სერიას", "14 天连续（青铜）", "达成 14 天连续打卡", "Série de 14 jours (Bronze)", "Atteindre une série de 14 jours", "Серия 14 дней (Бронза)", "Достигнуть серии из 14 дней"),
    StandardTrophyOption("SILVER", "STREAK", "SILVER", "30 Tage Serie (Silber)", "30-Day Streak (Silver)", "Eine 30-Tage-Serie erreichen", "Achieve a 30-day streak", "30-დღიანი სერია (ვერცხლი)", "მიაღწიეთ 30-დღიან სერიას", "30 天连续（白银）", "达成 30 天连续打卡", "Série de 30 jours (Argent)", "Atteindre une série de 30 jours", "Серия 30 дней (Серебро)", "Достигнуть серии из 30 дней"),
    StandardTrophyOption("GOLD", "STREAK", "GOLD", "100 Tage Serie (Gold)", "100-Day Streak (Gold)", "Eine 100-Tage-Serie erreichen", "Achieve a 100-day streak", "100-დღიანი სერია (ოქრო)", "მიაღწიეთ 100-დღიან სერიას", "100 天连续（黄金）", "达成 100 天连续打卡", "Série de 100 jours (Or)", "Atteindre une série de 100 jours", "Серия 100 дней (Золото)", "Достигнуть серии из 100 дней"),
    StandardTrophyOption("DIAMOND", "STREAK", "DIAMOND", "365 Tage Serie (Diamant)", "365-Day Streak (Diamond)", "Eine 365-Tage-Serie erreichen", "Achieve a 365-day streak", "365-დღიანი სერია (ბრილიანტი)", "მიაღწიეთ 365-დღიან სერიას", "365 天连续（钻石）", "达成 365 天连续打卡", "Série de 365 jours (Diamant)", "Atteindre une série de 365 jours", "Серия 365 дней (Бриллиант)", "Достигнуть серии из 365 дней"),
    StandardTrophyOption("PERF_7", "PERFECT_DAYS", "PERF_7", "7 perfekte Tage", "7 Perfect Days", "7 perfekte Tage am Stück", "7 consecutive perfect days", "7 სრულყოფილი დღე", "7 სრულყოფილი დღე ზედიზედ", "7 个完美天", "连续达成 7 个完美天", "7 jours parfaits", "7 jours parfaits consécutifs", "7 идеальных дней", "7 идеальных дней подряд"),
    StandardTrophyOption("PERF_30", "PERFECT_DAYS", "PERF_30", "30 perfekte Tage", "30 Perfect Days", "30 perfekte Tage am Stück", "30 consecutive perfect days", "30 სრულყოფილი დღე", "30 სრულყოფილი დღე ზედიზედ", "30 个完美天", "连续达成 30 个完美天", "30 jours parfaits", "30 jours parfaits consécutifs", "30 идеальных дней", "30 идеальных дней подряд"),
    StandardTrophyOption("PERF_365", "PERFECT_DAYS", "PERF_365", "365 perfekte Tage", "365 Perfect Days", "365 perfekte Tage am Stück", "365 consecutive perfect days", "365 სრულყოფილი დღე", "365 სრულყოფილი დღე ზედიზედ", "365 个完美天", "连续达成 365 个完美天", "365 jours parfaits", "365 jours parfaits consécutifs", "365 идеальных дней", "365 идеальных дней подряд"),
    StandardTrophyOption("PERF_1000", "PERFECT_DAYS", "PERF_1000", "1000 perfekte Tage", "1000 Perfect Days", "1000 perfekte Tage am Stück", "1000 consecutive perfect days", "1000 სრულყოფილი დღე", "1000 სრულყოფილი დღე ზედიზედ", "1000 个完美天", "连续达成 1000 个完美天", "1000 jours parfaits", "1000 jours parfaits consécutifs", "1000 идеальных дней", "1000 идеальных дней подряд")
)

@Composable
fun AddMilestoneRewardDialog(
    language: String,
    accentColor: Color = PrimaryViolet,
    availableHabits: List<Habit> = emptyList(),
    isFinishableHabit: Boolean = false,
    onDismiss: () -> Unit,
    onAdd: (com.example.data.MilestoneReward) -> Unit
) {
    val isGlobalMode = availableHabits.isNotEmpty()
    val selectableHabits = remember(availableHabits) {
        availableHabits.filter { !it.isArchived && !it.isCompletedGoal }
            .ifEmpty { availableHabits.filter { !it.isCompletedGoal } }
    }
    var selectedHabitId by remember(selectableHabits) {
        mutableIntStateOf(selectableHabits.firstOrNull()?.id ?: 0)
    }
    val selectedHabit = selectableHabits.find { it.id == selectedHabitId }
    val effectiveIsFinishable = isFinishableHabit || (selectedHabit?.isFinishable == true)

    var rewardText by remember { mutableStateOf("") }
    var rewardDesc by remember { mutableStateOf("") }
    var conditionType by remember { mutableStateOf("STREAK") }
    var conditionValueStr by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(if (effectiveIsFinishable) "GOAL_COMPLETE" else "TROPHY") }
    var selectedTrophyId by remember { mutableStateOf("WOOD") }
    val scrollState = rememberScrollState()

    LaunchedEffect(effectiveIsFinishable) {
        if (effectiveIsFinishable) {
            mode = "GOAL_COMPLETE"
        } else if (mode == "GOAL_COMPLETE") {
            mode = "TROPHY"
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(16.dp)
        ) { palette ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 640.dp)
                    .padding(22.dp)
            ) {
                Text(
                    text = tr(language, "Eigene Belohnung festlegen", "ჯილდოს დამატება", "设置奖励", "Set Reward", "Définir la récompense"),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = FrequencyDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(scrollState)
                ) {
                    if (isGlobalMode) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = tr(language, "Für welche Gewohnheit?", "რომელი ჩვევისთვის?", "关联习惯：", "For which habit?", "Pour quelle habitude ?"),
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (selectableHabits.isEmpty()) {
                                Surface(
                                    color = palette.elevatedBg,
                                    shape = FrequencyShapes.ControlShape,
                                    border = BorderStroke(1.dp, palette.border),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = tr(language, "Erstelle zuerst eine aktive Gewohnheit, um eine Belohnung zu verknüpfen.", "ჯერ შექმენით ჩვევა.", "请先创建一个活跃习惯再关联奖励。", "Create an active habit first to attach a reward.", "Créez d'abord une habitude active."),
                                        fontFamily = FrequencyBodyFontFamily,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.mutedMeta,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    selectableHabits.forEach { habit ->
                                        val isSelected = habit.id == selectedHabitId
                                        val rawHabitCol = com.example.ui.HabitIconMapping.getColor(habit.color)
                                        val habitCol = when {
                                            !palette.isEInk -> rawHabitCol
                                            rawHabitCol.luminance() > 0.62f -> Color(0xFFD97706)
                                            else -> lerp(rawHabitCol, Color(0xFF0F172A), 0.18f)
                                        }
                                        Surface(
                                            onClick = { selectedHabitId = habit.id },
                                            shape = FrequencyShapes.ChipShape,
                                            color = when {
                                                isSelected -> habitCol.copy(alpha = if (palette.isEInk) 0.12f else 0.18f)
                                                else -> palette.elevatedBg
                                            },
                                            border = BorderStroke(
                                                if (isSelected) 1.5.dp else 1.dp,
                                                if (isSelected) habitCol else palette.border
                                            )
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = com.example.ui.HabitIconMapping.getIcon(habit.icon),
                                                    contentDescription = null,
                                                    tint = habitCol,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = habit.name,
                                                    fontFamily = FrequencyDisplayFontFamily,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = TextPrimary,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AppTextField(
                        value = rewardText,
                        onValueChange = { rewardText = it },
                        labelText = tr(
                            language,
                            "Name der Belohnung (z.B. Kino Abend)",
                            "ჯილდოს სახელი (მაგ. კინოს საღამო)",
                            "奖励名称（如：看场电影）",
                            "Reward Name (e.g. Cinema Night)",
                            "Nom de la récompense (ex. Soirée ciné)"
                        ),
                        accentColor = accentColor,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    AppTextField(
                        value = rewardDesc,
                        onValueChange = { rewardDesc = it },
                        labelText = tr(
                            language,
                            "Details / Link (optional, z.B. https://...)",
                            "დეტალები / ბმული (არასავალდებულო)",
                            "详情 / 链接（可选，如 https://...）",
                            "Details / Link (optional, e.g. https://...)",
                            "Détails / Lien (optionnel, ex. https://...)"
                        ),
                        placeholderText = "https://...",
                        accentColor = accentColor,
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3,
                        singleLine = false
                    )

                    if (effectiveIsFinishable) {
                        AppSegmentedButton(
                            options = listOf(
                                tr(language, "Zielabschluss", "მიზანი", "目标达成", "Goal End", "Fin d'objectif"),
                                tr(language, "Meilenstein", "ეტაპი", "里程碑", "Milestone", "Étape"),
                                tr(language, "Freier Wert", "საკუთარი", "自定义", "Custom", "Libre")
                            ),
                            selectedIndex = when (mode) {
                                "GOAL_COMPLETE" -> 0
                                "TROPHY" -> 1
                                else -> 2
                            },
                            onOptionSelected = { index ->
                                mode = when (index) {
                                    0 -> "GOAL_COMPLETE"
                                    1 -> "TROPHY"
                                    else -> "CUSTOM"
                                }
                            },
                            accentColor = accentColor,
                            testTagPrefix = "reward_mode_switch"
                        )
                    } else {
                        AppSegmentedButton(
                            options = listOf(
                                tr(language, "Meilenstein", "ეტაპი", "里程碑", "Milestone", "Étape"),
                                tr(language, "Freier Wert", "საკუთარი", "自定义", "Custom Value", "Valeur libre")
                            ),
                            selectedIndex = if (mode == "TROPHY") 0 else 1,
                            onOptionSelected = { index -> mode = if (index == 0) "TROPHY" else "CUSTOM" },
                            accentColor = accentColor,
                            testTagPrefix = "reward_mode_switch"
                        )
                    }

                    if (mode == "GOAL_COMPLETE") {
                        Surface(
                            color = palette.accent.copy(alpha = if (palette.isEInk) 0.10f else 0.12f),
                            border = BorderStroke(1.dp, palette.accent.copy(alpha = if (palette.isEInk) 0.65f else 0.35f)),
                            shape = FrequencyShapes.ControlShape,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(text = "🎯", fontSize = 20.sp)
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = tr(language, "Bei 100 % Zielabschluss", "მიზნის 100%-ით შესრულებისას", "达成 100% 目标时解锁", "At 100% Goal Completion", "À 100% de l'objectif"),
                                        fontFamily = FrequencyDisplayFontFamily,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = tr(language, "Wird automatisch freigeschaltet, sobald du dein festes Ziel vollständig gemeistert hast.", "ავტომატურად განიბლოკება მიზნის მიღწევისას.", "目标达成并封存至成就页面时自动解锁。", "Automatically unlocked as soon as you complete your finishable goal.", "Débloqué automatiquement dès que l'objectif est atteint."),
                                        fontFamily = FrequencyBodyFontFamily,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    } else if (mode == "CUSTOM") {
                        Text(
                            text = tr(language, "Bedingung:", "პირობა:", "达成条件：", "Condition:", "Condition :"),
                            fontFamily = FrequencyDisplayFontFamily,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        AppSegmentedButton(
                            options = listOf(
                                tr(language, "Streak (Tage)", "სერია (დღე)", "连续天数", "Streak (Days)", "Série (jours)"),
                                tr(language, "Gesamt (Mal)", "სულ (ჯერ)", "累计次数", "Total (Times)", "Total (fois)")
                            ),
                            selectedIndex = if (conditionType == "STREAK") 0 else 1,
                            onOptionSelected = { index -> conditionType = if (index == 0) "STREAK" else "COMPLETIONS" },
                            accentColor = palette.accent,
                            testTagPrefix = "reward_condition_switch"
                        )

                        AppTextField(
                            value = conditionValueStr,
                            onValueChange = { conditionValueStr = it.filter { ch -> ch.isDigit() } },
                            labelText = tr(language, "Ziel-Wert", "სამიზნე მნიშვნელობა", "目标数值", "Target Value", "Valeur cible"),
                            accentColor = accentColor,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    } else {
                        Text(
                            text = tr(language, "Verknüpfen mit Meilenstein:", "დაკავშირება ეტაპთან:", "关联里程碑：", "Link to milestone:", "Lier à une étape :"),
                            fontFamily = FrequencyDisplayFontFamily,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            STANDARD_TROPHIES.filter { it.type == "STREAK" }.forEach { trophy ->
                                val isSelected = selectedTrophyId == trophy.id
                                Surface(
                                    color = when {
                                        isSelected -> palette.accent.copy(alpha = if (palette.isEInk) 0.12f else 0.16f)
                                        else -> palette.elevatedBg
                                    },
                                    border = BorderStroke(
                                        if (isSelected) 1.5.dp else 1.dp,
                                        if (isSelected) palette.accent else palette.border
                                    ),
                                    shape = FrequencyShapes.ControlShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedTrophyId = trophy.id }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AchievementBadge(
                                            type = trophy.type,
                                            tier = trophy.tier,
                                            isUnlocked = true,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = trophy.getLocalizedTitle(language),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontFamily = FrequencyDisplayFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = trophy.getLocalizedDesc(language),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontFamily = FrequencyBodyFontFamily,
                                                color = TextSecondary
                                            )
                                        }
                                        if (isSelected) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_check_circle),
                                                contentDescription = "Selected",
                                                tint = palette.accentLuminous,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                FrequencyDialogButtons(
                    dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                    confirmText = tr(language, "Belohnung speichern", "შენახვა", "保存奖励", "Save Reward", "Enregistrer"),
                    onDismiss = onDismiss,
                    onConfirm = {
                        if (rewardText.isNotBlank() && (!isGlobalMode || selectedHabitId > 0)) {
                            when {
                                mode == "GOAL_COMPLETE" -> {
                                    onAdd(
                                        com.example.data.MilestoneReward(
                                            habitId = selectedHabitId,
                                            rewardText = rewardText.trim(),
                                            description = rewardDesc.trim(),
                                            conditionType = "GOAL_COMPLETE",
                                            conditionValue = 100
                                        )
                                    )
                                }
                                mode == "CUSTOM" && conditionValueStr.isNotBlank() -> {
                                    val condVal = conditionValueStr.toIntOrNull() ?: 1
                                    onAdd(
                                        com.example.data.MilestoneReward(
                                            habitId = selectedHabitId,
                                            rewardText = rewardText.trim(),
                                            description = rewardDesc.trim(),
                                            conditionType = conditionType,
                                            conditionValue = condVal
                                        )
                                    )
                                }
                                mode == "TROPHY" -> {
                                    onAdd(
                                        com.example.data.MilestoneReward(
                                            habitId = selectedHabitId,
                                            rewardText = rewardText.trim(),
                                            description = rewardDesc.trim(),
                                            conditionType = "TROPHY_COUPLED",
                                            conditionValue = 0,
                                            trophyId = selectedTrophyId
                                        )
                                    )
                                }
                            }
                        }
                    },
                    accentColor = accentColor,
                    confirmEnabled = rewardText.isNotBlank() &&
                        (!isGlobalMode || selectedHabitId > 0) &&
                        (mode != "CUSTOM" || conditionValueStr.isNotBlank())
                )
            }
        }
    }
}

@Composable
fun AddCustomReminderDialog(
    language: String,
    initialTime: String? = null,
    accentColor: Color = PrimaryViolet,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)

    val initialHour = initialTime?.split(":")?.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23)
    val initialMin = initialTime?.split(":")?.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59)

    var hourStr by remember { mutableStateOf(initialHour?.toString()?.padStart(2, '0') ?: "") }
    var minuteStr by remember { mutableStateOf(initialMin?.toString()?.padStart(2, '0') ?: "") }

    val hourFocusRequester = remember { FocusRequester() }
    val minuteFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(100)
        hourFocusRequester.requestFocus()
    }

    val dialogTitle = if (initialTime != null) {
        tr(language, "Erinnerung bearbeiten", "შეხსენების რედაქტირება", "编辑提醒", "Edit Reminder", "Modifier le rappel")
    } else {
        tr(language, "Erinnerung hinzufügen", "დაამატეთ შეხსენება", "添加提醒", "Add Reminder", "Ajouter un rappel")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnClickOutside = false,
            dismissOnBackPress = true,
            usePlatformDefaultWidth = false
        )
    ) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(16.dp)
        ) { _ ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                palette.accent.copy(alpha = if (palette.isEInk) 0.12f else 0.16f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_bell),
                            contentDescription = null,
                            tint = palette.accentLuminous,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = dialogTitle,
                        color = TextPrimary,
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = tr(
                        language,
                        "Gib die gewünschte Uhrzeit direkt ein (24-Stunden-Format)",
                        "შეიყვანეთ დრო (24-საათიანი ფორმატი)",
                        "直接输入所需时间（24小时制）",
                        "Enter the desired time (24-hour format)",
                        "Entrez l'heure souhaitée (format 24h)"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FrequencyBodyFontFamily,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(96.dp)
                    ) {
                        OutlinedTextField(
                            value = hourStr,
                            onValueChange = { input ->
                                val filtered = input.filter { it.isDigit() }.take(2)
                                hourStr = filtered
                                if (filtered.length == 2) {
                                    val h = filtered.toIntOrNull() ?: 0
                                    if (h > 23) hourStr = "23"
                                    minuteFocusRequester.requestFocus()
                                }
                            },
                            placeholder = {
                                Text(
                                    text = "08",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = FrequencyDisplayFontFamily,
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    ),
                                    color = TextSecondary.copy(alpha = 0.35f),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            textStyle = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = TextPrimary
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { minuteFocusRequester.requestFocus() }
                            ),
                            shape = FrequencyShapes.InputShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = palette.inputBg,
                                unfocusedContainerColor = palette.inputBg,
                                focusedBorderColor = palette.accent,
                                unfocusedBorderColor = palette.border,
                                cursorColor = palette.accent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(hourFocusRequester)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = tr(language, "Stunde (00-23)", "საათი (00-23)", "小时 (00-23)", "Hour (00-23)", "Heure (00-23)"),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FrequencyDisplayFontFamily,
                            color = palette.mutedMeta,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Text(
                        text = ":",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accentLuminous
                        ),
                        modifier = Modifier
                            .padding(horizontal = 10.dp)
                            .offset(y = (-10).dp)
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(96.dp)
                    ) {
                        OutlinedTextField(
                            value = minuteStr,
                            onValueChange = { input ->
                                val filtered = input.filter { it.isDigit() }.take(2)
                                minuteStr = filtered
                                if (filtered.length == 2) {
                                    val m = filtered.toIntOrNull() ?: 0
                                    if (m > 59) minuteStr = "59"
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                }
                            },
                            placeholder = {
                                Text(
                                    text = "00",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = FrequencyDisplayFontFamily,
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    ),
                                    color = TextSecondary.copy(alpha = 0.35f),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            textStyle = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = TextPrimary
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                }
                            ),
                            shape = FrequencyShapes.InputShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = palette.inputBg,
                                unfocusedContainerColor = palette.inputBg,
                                focusedBorderColor = palette.accent,
                                unfocusedBorderColor = palette.border,
                                cursorColor = palette.accent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(minuteFocusRequester)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = tr(language, "Minute (00-59)", "წუთი (00-59)", "分钟 (00-59)", "Minute (00-59)", "Minute (00-59)"),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FrequencyDisplayFontFamily,
                            color = palette.mutedMeta,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                FrequencyDialogButtons(
                    dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                    confirmText = tr(language, "Speichern", "შენახვა", "保存", "Save", "Enregistrer"),
                    onDismiss = onDismiss,
                    onConfirm = {
                        val finalHour = (hourStr.toIntOrNull() ?: initialHour ?: 8).coerceIn(0, 23)
                        val finalMin = (minuteStr.toIntOrNull() ?: initialMin ?: 0).coerceIn(0, 59)
                        onConfirm(finalHour, finalMin)
                    },
                    accentColor = accentColor
                )
            }
        }
    }
}
