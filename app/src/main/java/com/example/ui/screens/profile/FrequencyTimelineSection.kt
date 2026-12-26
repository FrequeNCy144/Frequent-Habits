package com.example.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.theme.*

@Composable
fun FrequencyTimelineSection(
    allAchievements: List<FrequencyAchievement>,
    timelineItems: List<FrequencyTimelineItem>,
    comingUpItems: List<FrequencyComingUp>,
    totalUnlocked: Int,
    totalPossible: Int,
    language: String,
    todayDateString: String,
    accentColor: Color = PrimaryViolet,
    onCatalogClick: () -> Unit,
    onRedeemCustomReward: (Int, Boolean) -> Unit = { _, _ -> }
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val isLightMode = !palette.isDark && !isEInk
    val effectiveAccent = accentColor
    var selectedChainDetail by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf<FrequencyAchievement?>(null)
    }

    val unlockedStreakChains = androidx.compose.runtime.remember(allAchievements) {
        allAchievements
            .filter { it.category == FrequencyCategory.STREAKS }
            .groupBy { it.habitId }
            .values
            .filter { chain -> chain.any { it.isUnlocked } }
            .sortedWith(
                compareByDescending<List<FrequencyAchievement>> { chain ->
                    chain.filter { it.isUnlocked }.maxOfOrNull { it.unlockTimestamp ?: 0L } ?: 0L
                }.thenByDescending { chain ->
                    chain.count { it.isUnlocked }
                }
            )
    }
    val completionChain = androidx.compose.runtime.remember(allAchievements) {
        allAchievements.filter { it.category == FrequencyCategory.COMPLETIONS }
            .takeIf { chain -> chain.any { it.isUnlocked } }
    }
    val perfectDaysChain = androidx.compose.runtime.remember(allAchievements) {
        allAchievements.filter { it.category == FrequencyCategory.PERFECT_DAYS }
            .takeIf { chain -> chain.any { it.isUnlocked } }
    }
    val unlockedImpulseItems = androidx.compose.runtime.remember(timelineItems) {
        timelineItems.filter { it.achievement.category == FrequencyCategory.SIGNALS }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = tr(language, "Serien, Impulse und mehr...", "სერიები, იმპულსები და სხვა...", "连续、脉冲与更多...", "Streaks, Impulses and more...", "Séries, impulsions et plus..."),
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "${timelineItems.size} " + tr(language, "freigeschaltet", "განბლოკილი", "已解锁", "unlocked", "débloqués"),
                fontFamily = FrequencyBodyFontFamily,
                fontSize = 12.sp,
                color = palette.mutedMeta
            )
        }

        // Empty state when no achievements have been unlocked yet
        if (timelineItems.isEmpty()) {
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
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = tr(language, "Noch keine Meilensteine freigeschaltet", "მიღწევები ჯერ არ არის", "尚未解锁任何里程碑", "No milestones unlocked yet", "Aucun jalon débloqué pour l'instant"),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 15.5.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = tr(
                            language,
                            "Erledige deine täglichen Gewohnheiten, um hier deine ersten Erfolge und Serien festzuhalten.",
                            "შეასრულეთ ყოველდღიური ჩვევები მიღწევების გასახსნელად.",
                            "坚持日常习惯打卡，点亮属于你的第一个连续天数与成就。",
                            "Complete your daily habits to record your first streaks and achievements here.",
                            "Validez vos habitudes quotidiennes pour enregistrer vos premières réussites ici."
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = palette.mutedMeta,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // 1. Unified Habit Streak Chains (matches Catalog 5-tier row per habit)
            unlockedStreakChains.forEach { habitAchievements ->
                val habitName = habitAchievements.firstOrNull()?.habitName.orEmpty()
                ChainRowCard(
                    title = habitName,
                    achievements = habitAchievements,
                    language = language,
                    palette = palette,
                    onAchievementClick = { selectedChainDetail = it }
                )
            }

            // 2. Unified Global Chains (Completions & Perfect Days when >= 1 tier unlocked)
            if (completionChain != null) {
                ChainRowCard(
                    title = tr(language, "Gesamt-Abschlüsse (10 ➔ 1000)", "სულ დასრულებები", "累计完成次数", "Total Completions (10 ➔ 1000)", "Total des réussites (10 ➔ 1000)"),
                    achievements = completionChain,
                    language = language,
                    palette = palette,
                    onAchievementClick = { selectedChainDetail = it }
                )
            }

            if (perfectDaysChain != null) {
                ChainRowCard(
                    title = tr(language, "Perfekte Tage (7 ➔ 1000 Tage)", "სრულყოფილი დღეები", "连续完美日", "Perfect Days (7 ➔ 1000 Days)", "Jours parfaits (7 ➔ 1000 jours)"),
                    achievements = perfectDaysChain,
                    language = language,
                    palette = palette,
                    onAchievementClick = { selectedChainDetail = it }
                )
            }

            // 3. Unlocked Feature & Method Impulses
            unlockedImpulseItems.forEach { item ->
                UnifiedAchievementCard(
                    item = item,
                    language = language,
                    palette = palette,
                    isEInk = isEInk,
                    isLightMode = isLightMode,
                    effectiveAccent = effectiveAccent,
                    onRedeemCustomReward = onRedeemCustomReward
                )
            }
        }
    }

    if (selectedChainDetail != null) {
        FrequencyAchievementDetailDialog(
            achievement = selectedChainDetail!!,
            language = language,
            palette = palette,
            onDismiss = { selectedChainDetail = null }
        )
    }
}

@Composable
private fun UnifiedAchievementCard(
    item: FrequencyTimelineItem,
    language: String,
    palette: FrequencyPalette,
    isEInk: Boolean,
    isLightMode: Boolean,
    effectiveAccent: Color,
    onRedeemCustomReward: (Int, Boolean) -> Unit
) {
    val ach = item.achievement
    val reward = ach.milestoneReward
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (isEInk) {
        lerp(effectiveAccent, Color.Black, 0.25f)
    } else {
        lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    }
    val dateFormatted = "${item.dayNumber}. ${item.monthName} ${item.year}"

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
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                FrequencySealBadge(
                    rarity = ach.rarity,
                    iconKey = ach.iconKey,
                    isUnlocked = true,
                    size = 46.dp,
                    habitColor = ach.habitColor
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = ach.title,
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 15.sp,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        RarityPill(rarity = ach.rarity, language = language, isEInk = isEInk, isLightMode = isLightMode)
                    }

                    Text(
                        text = ach.triggerDetail.ifBlank { ach.description },
                        fontFamily = FrequencyBodyFontFamily,
                        color = palette.mutedMeta,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(SuccessGreen, CircleShape)
                        )
                        Text(
                            text = tr(language, "Erreicht am", "მიღწეულია", "达成于", "Achieved on", "Obtenu le") + " $dateFormatted",
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.mutedMeta
                        )
                    }
                }
            }

            // Embedded Custom Milestone Reward Row if applicable
            if (reward != null) {
                val redeemedTextColor = if (isLightMode || isEInk) Color(0xFF047857) else SuccessGreen
                Surface(
                    shape = FrequencyShapes.ControlShape,
                    color = palette.elevatedBg,
                    border = BorderStroke(if (isEInk) 1.25.dp else 1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = "🎁", fontSize = 16.sp)
                            Column {
                                Text(
                                    text = tr(language, "Belohnung freigeschaltet", "ჯილდო განბლოკილია", "已解锁奖励", "Reward Unlocked", "Récompense débloquée"),
                                    fontFamily = FrequencyBodyFontFamily,
                                    fontSize = 10.5.sp,
                                    color = palette.mutedMeta,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = reward.rewardText,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 13.sp,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        if (reward.isRedeemed) {
                            Surface(
                                onClick = { onRedeemCustomReward(reward.id, false) },
                                shape = FrequencyShapes.ChipShape,
                                color = if (isEInk) lerp(Color.White, SuccessGreen, 0.12f) else SuccessGreen.copy(alpha = 0.14f),
                                border = BorderStroke(
                                    width = if (isEInk) 1.4.dp else 1.dp,
                                    color = if (isEInk) redeemedTextColor else SuccessGreen.copy(alpha = 0.45f)
                                )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = redeemedTextColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = tr(language, "Eingelöst ✓", "გამოყენებული ✓", "已兑现 ✓", "Redeemed ✓", "Utilisé ✓"),
                                        fontFamily = FrequencyDisplayFontFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = redeemedTextColor
                                    )
                                }
                            }
                        } else {
                            Surface(
                                onClick = { onRedeemCustomReward(reward.id, true) },
                                shape = FrequencyShapes.ChipShape,
                                color = effectiveAccent,
                                border = BorderStroke(
                                    width = if (isEInk) 1.5.dp else 1.dp,
                                    color = selectedRim
                                )
                            ) {
                                Text(
                                    text = tr(language, "Jetzt einlösen", "გამოყენება", "立即兑现", "Redeem now", "Utiliser"),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = onAccent,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun rarityDisplayMeta(
    rarity: FrequencyRarity,
    language: String,
    isLightMode: Boolean
): Pair<String, Color> = when (rarity) {
    FrequencyRarity.COMMON -> tr(language, "Häufig", "ჩვეულებრივი", "常规", "Common", "Commun") to (if (isLightMode) Color(0xFF0284C7) else Color(0xFF38BDF8))
    FrequencyRarity.RARE -> tr(language, "Selten", "იშვიათი", "稀有", "Rare", "Rare") to (if (isLightMode) Color(0xFF0891B2) else Color(0xFF22D3EE))
    FrequencyRarity.EPIC -> tr(language, "Episch", "ეპიკური", "史诗", "Epic", "Épique") to (if (isLightMode) Color(0xFF7E22CE) else Color(0xFFA855F7))
    FrequencyRarity.LEGENDARY -> tr(language, "Legendär", "ლეგენდარული", "传说", "Legendary", "Légendaire") to (if (isLightMode) Color(0xFFD97706) else Color(0xFFFBBF24))
    FrequencyRarity.CUSTOM -> tr(language, "Persönlich", "საკუთარი", "自定义", "Personal", "Personnel") to (if (isLightMode) Color(0xFF059669) else Color(0xFF10B981))
}

@Composable
fun RarityPill(
    rarity: FrequencyRarity,
    language: String,
    isEInk: Boolean,
    isLightMode: Boolean = !isEInk && AppBg.red > 0.5f,
    compact: Boolean = false
) {
    val (label, color) = rarityDisplayMeta(rarity, language, isLightMode || isEInk)

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(if (compact) 6.dp else 8.dp))
            .background(if (isEInk) lerp(Color.White, color, 0.12f) else color.copy(alpha = 0.14f))
            .border(
                width = if (isEInk) 1.dp else 0.8.dp,
                color = if (isEInk) color.copy(alpha = 0.72f) else color.copy(alpha = 0.38f),
                shape = RoundedCornerShape(if (compact) 6.dp else 8.dp)
            )
            .padding(horizontal = if (compact) 6.dp else 8.dp, vertical = if (compact) 2.dp else 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = FrequencyDisplayFontFamily,
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = if (compact) 8.5.sp else 10.sp,
            lineHeight = if (compact) 10.sp else 12.sp,
            maxLines = 1
        )
    }
}
