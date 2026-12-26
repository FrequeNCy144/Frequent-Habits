package com.example.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Habit
import com.example.data.MilestoneReward
import com.example.data.ProfileHabitStreak
import com.example.data.StoryModeEngine
import com.example.data.StoryModeProgress
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun UniverseOverviewSheet(
    stats: FrequencyRingsStats,
    categories: List<FrequencyCategory>,
    comingUp: List<FrequencyComingUp>,
    habitStreaks: List<ProfileHabitStreak>,
    allAchievements: List<FrequencyAchievement>,
    masteredGoals: List<Habit>,
    customAchievements: List<FrequencyAchievement>,
    allMilestoneRewards: List<MilestoneReward>,
    language: String,
    accentColor: Color,
    palette: FrequencyPalette,
    onSelectGalaxy: (String) -> Unit,
    onFocusAchievement: (FrequencyAchievement) -> Unit,
    onRedeemReward: (Int, Boolean) -> Unit,
    onDeleteReward: (MilestoneReward) -> Unit,
    onViewHabitStats: (Habit) -> Unit,
    onDeleteMasteredGoal: (Habit) -> Unit,
    onDismiss: () -> Unit,
    storyProgress: StoryModeProgress? = null,
    onOpenStoryDetails: (() -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEInk = palette.isEInk
    val totalPct = if (stats.totalPossible > 0) {
        ((stats.totalUnlocked.toFloat() / stats.totalPossible.toFloat()) * 100f).toInt().coerceIn(0, 100)
    } else 0
    val totalFraction = if (stats.totalPossible > 0) {
        (stats.totalUnlocked.toFloat() / stats.totalPossible.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val goldAccent = if (isEInk) TextPrimary else if (palette.isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    val streakTiers = remember { listOf(7, 14, 30, 100, 365) }
    val sortedStreaks = remember(habitStreaks) {
        habitStreaks.sortedByDescending { it.longestStreak }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.cardBg,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
        ) {
            // Pinned Header Bar (drag handle / header still dismisses sheet; close button always visible)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr(
                        language,
                        "Universum-Übersicht",
                        "მიმოხილვა",
                        "星系总览",
                        "Universe Overview",
                        "Vue d'ensemble"
                    ),
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("overview_sheet_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = tr(language, "Schließen", "დახურვა", "关闭", "Close", "Fermer"),
                        tint = palette.mutedMeta,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Gesamt-Fortschritt Card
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
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr(
                                    language,
                                    "Gesamt-Fortschritt",
                                    "საერთო პროგრესი",
                                    "总进度",
                                    "Overall Progress",
                                    "Progression globale"
                                ),
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "${stats.totalUnlocked} / ${stats.totalPossible} ($totalPct%)",
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (totalPct >= 100) goldAccent else palette.accentLuminous
                            )
                        }
                        LinearProgressIndicator(
                            progress = { totalFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (totalPct >= 100) goldAccent else palette.accentLuminous,
                            trackColor = palette.elevatedBg
                        )
                    }
                }

                // 1b. Story-Modus Pfad (only when active or completed)
                if (storyProgress != null && (storyProgress.isStoryActive || storyProgress.isCompleted)) {
                    val isDone = storyProgress.isCompleted
                    val storyColor = when {
                        isDone -> goldAccent
                        !storyProgress.isOnTrack -> if (isEInk) TextPrimary else HabitOrange
                        else -> palette.accentLuminous
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .frequencyCardSurface(
                                palette = palette,
                                shape = FrequencyShapes.ControlShape,
                                accentTint = if (isDone) goldAccent else palette.accent,
                                tintStrength = if (isDone) 0.08f else 0.03f
                            )
                            .clip(FrequencyShapes.ControlShape)
                            .clickable(enabled = onOpenStoryDetails != null) { onOpenStoryDetails?.invoke() }
                            .testTag("overview_story_mode_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isDone) {
                                        tr(language, "🏆 Story-Modus gemeistert", "🏆 Story დასრულებულია", "🏆 故事模式已通关", "🏆 Story Mode Mastered", "🏆 Mode Histoire réussi")
                                    } else {
                                        tr(language, "Story-Modus · Kapitel ${storyProgress.currentChapter}/3", "Story · თავი ${storyProgress.currentChapter}/3", "故事模式 · 第 ${storyProgress.currentChapter}/3 章", "Story Mode · Chapter ${storyProgress.currentChapter}/3", "Mode Histoire · Ch. ${storyProgress.currentChapter}/3")
                                    },
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "${storyProgress.totalXpDays}/${StoryModeEngine.TOTAL_STORY_DAYS} " +
                                            tr(language, "Tage", "დღე", "天", "days", "j"),
                                        fontFamily = FrequencyDisplayFontFamily,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isEInk) TextPrimary else storyColor
                                    )
                                    if (onOpenStoryDetails != null) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = palette.mutedMeta,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            if (!isDone) {
                                Text(
                                    text = tr(
                                        language,
                                        "Zyklus: ${storyProgress.cycleDaysElapsed}/30 Tage · Quote: ${storyProgress.roundedSuccessRate}% (Ziel ≥ ${storyProgress.targetSuccessRate}%) · Slots: ${storyProgress.activeHabitCount}/${storyProgress.unlockedSlots}",
                                        "ციკლი: ${storyProgress.cycleDaysElapsed}/30 · ${storyProgress.roundedSuccessRate}% (≥${storyProgress.targetSuccessRate}%) · სლოტი: ${storyProgress.activeHabitCount}/${storyProgress.unlockedSlots}",
                                        "周期：${storyProgress.cycleDaysElapsed}/30 天 · 成功率 ${storyProgress.roundedSuccessRate}% (≥${storyProgress.targetSuccessRate}%) · 槽位 ${storyProgress.activeHabitCount}/${storyProgress.unlockedSlots}",
                                        "Cycle: ${storyProgress.cycleDaysElapsed}/30d · Score: ${storyProgress.roundedSuccessRate}% (≥${storyProgress.targetSuccessRate}%) · Slots: ${storyProgress.activeHabitCount}/${storyProgress.unlockedSlots}",
                                        "Cycle : ${storyProgress.cycleDaysElapsed}/30 j · ${storyProgress.roundedSuccessRate} % (≥${storyProgress.targetSuccessRate} %) · Slots : ${storyProgress.activeHabitCount}/${storyProgress.unlockedSlots}"
                                    ),
                                    fontFamily = FrequencyBodyFontFamily,
                                    fontSize = 11.5.sp,
                                    color = palette.mutedMeta
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (chapter in 1..StoryModeEngine.TOTAL_CHAPTERS) {
                                    val chFrac = storyProgress.chapterProgressFraction(chapter)
                                    val chDone = isDone || chapter < storyProgress.currentChapter
                                    val chBarColor = when {
                                        isEInk -> TextPrimary
                                        chDone -> if (isDone) goldAccent else SuccessGreen
                                        else -> storyColor
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(5.dp)
                                            .clip(CircleShape)
                                            .background(palette.elevatedBg)
                                    ) {
                                        if (chFrac > 0.01f) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(chFrac.coerceIn(0f, 1f))
                                                    .fillMaxHeight()
                                                    .clip(CircleShape)
                                                    .background(chBarColor)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Inner System Galaxies Breakdown (tap to fly straight into that System Galaxy)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = tr(
                            language,
                            "System-Galaxien",
                            "სისტემური გალაქტიკები",
                            "核心系统星系",
                            "System Galaxies",
                            "Galaxies système"
                        ),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )

                    categories.forEach { category ->
                        val (unlocked, possible) = when (category) {
                            FrequencyCategory.SIGNALS -> {
                                val orphanCustom = customAchievements.filter { it.habitId == null }
                                (stats.signalsUnlocked + orphanCustom.count { it.isUnlocked }) to
                                    (stats.signalsPossible + orphanCustom.size)
                            }
                            FrequencyCategory.PERFECT_DAYS -> stats.perfectDaysUnlocked to stats.perfectDaysPossible
                            FrequencyCategory.COMPLETIONS -> stats.completionsUnlocked to stats.completionsPossible
                            FrequencyCategory.STREAKS -> stats.streaksUnlocked to stats.streaksPossible
                            FrequencyCategory.CUSTOM -> stats.customUnlocked to stats.customPossible
                        }
                        val isGalDone = possible > 0 && unlocked >= possible
                        val catColor = when (category) {
                            FrequencyCategory.SIGNALS -> if (palette.isDark) Color(0xFFF59E0B) else Color(0xFFD97706)
                            FrequencyCategory.PERFECT_DAYS -> if (palette.isDark) Color(0xFFA855F7) else Color(0xFF9333EA)
                            FrequencyCategory.COMPLETIONS -> if (palette.isDark) Color(0xFF6366F1) else Color(0xFF4F46E5)
                            FrequencyCategory.STREAKS -> if (palette.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
                            FrequencyCategory.CUSTOM -> if (palette.isDark) Color(0xFF10B981) else Color(0xFF059669)
                        }
                        val label = when (category) {
                            FrequencyCategory.SIGNALS -> tr(language, "Impulse", "იმპულსები", "脉冲", "Impulses", "Impulsions")
                            FrequencyCategory.PERFECT_DAYS -> tr(language, "Perfekt", "სრულყოფილი", "完美日", "Perfect Days", "Parfaits")
                            FrequencyCategory.COMPLETIONS -> tr(language, "Abschlüsse", "შესრულებები", "打卡", "Completions", "Réussites")
                            FrequencyCategory.STREAKS -> tr(language, "Serien", "სერიები", "连续", "Streaks", "Séries")
                            FrequencyCategory.CUSTOM -> tr(language, "Ziele", "მიზნები", "目标", "Goals", "Objectifs")
                        }
                        val frac = if (possible > 0) (unlocked.toFloat() / possible.toFloat()).coerceIn(0f, 1f) else 0f
                        val galaxyId = "SYS_${category.name}"

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .frequencyCardSurface(
                                    palette = palette,
                                    shape = FrequencyShapes.ControlShape,
                                    accentTint = if (isGalDone) goldAccent else catColor,
                                    tintStrength = if (isGalDone) 0.08f else 0.02f
                                )
                                .clip(FrequencyShapes.ControlShape)
                                .clickable { onSelectGalaxy(galaxyId) }
                                .testTag("overview_galaxy_row_${category.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .background(if (isGalDone) goldAccent else catColor, CircleShape)
                                        )
                                        Text(
                                            text = label,
                                            fontFamily = FrequencyDisplayFontFamily,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (isGalDone) "$unlocked / $possible ✓" else "$unlocked / $possible",
                                            fontFamily = FrequencyDisplayFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isEInk) TextPrimary else if (isGalDone) goldAccent else catColor
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = palette.mutedMeta,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { frac },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = if (isGalDone && !isEInk) goldAccent else catColor,
                                    trackColor = palette.elevatedBg
                                )
                            }
                        }
                    }
                }

                // 3. Closest Upcoming Milestones (tap to inspect directly on the Star Map)
                if (comingUp.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = tr(
                                language,
                                "Nächste Meilensteine",
                                "შემდეგი ეტაპები",
                                "下一里程碑",
                                "Next Milestones",
                                "Prochains paliers"
                            ),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )

                        comingUp.forEach { item ->
                            val targetAch = allAchievements.firstOrNull { it.id == item.id }
                            val itemColor = item.habitColor?.takeIf { it.isNotBlank() }?.let { HabitIconMapping.getColor(it) }
                                ?: palette.accentLuminous
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .frequencyCardSurface(
                                        palette = palette,
                                        shape = FrequencyShapes.ControlShape
                                    )
                                    .clip(FrequencyShapes.ControlShape)
                                    .clickable(enabled = targetAch != null) {
                                        targetAch?.let(onFocusAchievement)
                                    }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = item.title,
                                            fontFamily = FrequencyDisplayFontFamily,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = palette.mutedMeta,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = item.progressLabel,
                                        fontFamily = FrequencyBodyFontFamily,
                                        fontSize = 11.5.sp,
                                        color = palette.mutedMeta,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    LinearProgressIndicator(
                                        progress = { item.progressFraction.coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.5.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = itemColor,
                                        trackColor = palette.elevatedBg
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Outer Habit Archipelago (Per-Habit Mini-Systems: Streaks + Goals/Rewards)
                if (sortedStreaks.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = tr(
                                language,
                                "Gewohnheiten-Archipel",
                                "ჩვევების არქიპელაგი",
                                "习惯群岛星系",
                                "Habit Archipelago",
                                "Archipel d'habitudes"
                            ),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )

                        sortedStreaks.forEach { info ->
                            val hColor = HabitIconMapping.getColor(info.habit.color)
                            val nextTarget = streakTiers.firstOrNull { it > info.longestStreak } ?: streakTiers.last()
                            val habitAchievements = allAchievements.filter {
                                it.habitId == info.habit.id &&
                                    (it.category == FrequencyCategory.STREAKS || it.category == FrequencyCategory.CUSTOM)
                            }
                            val unlockedCount = habitAchievements.count { it.isUnlocked }
                            val totalCount = habitAchievements.size.coerceAtLeast(streakTiers.size)
                            val frac = (info.longestStreak.toFloat() / nextTarget.toFloat()).coerceIn(0f, 1f)

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .frequencyCardSurface(
                                        palette = palette,
                                        shape = FrequencyShapes.ControlShape
                                    )
                                    .clip(FrequencyShapes.ControlShape)
                                    .clickable { onSelectGalaxy("HABIT_${info.habit.id}") }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .background(hColor, CircleShape)
                                            )
                                            Text(
                                                text = info.habit.name,
                                                fontFamily = FrequencyDisplayFontFamily,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "${info.longestStreak} / ${nextTarget}d · $unlockedCount/$totalCount",
                                            fontFamily = FrequencyDisplayFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isEInk) TextPrimary else hColor
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { frac },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.5.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = hColor,
                                        trackColor = palette.elevatedBg
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Personal Goals & Rewards Management (only shown when custom goals/rewards exist)
                if (customAchievements.isNotEmpty() || masteredGoals.isNotEmpty()) {
                    PersonalGoalsSection(
                        masteredGoals = masteredGoals,
                        customAchievements = customAchievements,
                        allMilestoneRewards = allMilestoneRewards,
                        language = language,
                        accentColor = accentColor,
                        onRedeemReward = onRedeemReward,
                        onDeleteReward = onDeleteReward,
                        onViewHabitStats = onViewHabitStats,
                        onDeleteMasteredGoal = onDeleteMasteredGoal
                    )
                }
            }
        }
    }
}
