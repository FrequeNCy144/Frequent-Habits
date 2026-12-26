package com.example.ui.dialogs
import com.frequent.habits.R

import androidx.compose.ui.res.painterResource

import com.example.ui.screens.profile.AchievementBadge

import com.example.tr
import com.example.ui.components.*

import android.content.Intent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.*
import com.example.ui.HabitsViewModel
import com.example.ui.components.AppSegmentedButton
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardsOverviewSheet(
    viewModel: HabitsViewModel,
    language: String,
    accentColor: Color = PrimaryViolet,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val allRewards by viewModel.allMilestoneRewards.collectAsStateWithLifecycle(initialValue = emptyList())
    val allHabits by viewModel.allHabits.collectAsStateWithLifecycle(initialValue = emptyList())
    val profileStats by viewModel.profileStats.collectAsStateWithLifecycle(initialValue = ProfileStats())
    
    var selectedTabIndex by remember { mutableStateOf(0) }
    
    val activeRewards = allRewards.filter { it.unlockedAt == 0L }
    val achievedRewards = allRewards.filter { it.unlockedAt > 0L }.sortedByDescending { it.unlockedAt }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun openWebUrl(rawUrl: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(rawUrl))
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun extractUrl(text: String): String? {
        if (text.isBlank()) return null
        val pattern = java.util.regex.Pattern.compile("(https?://[\\w-]+(\\.[\\w-]+)+[/#?]?.*|www\\.[\\w-]+(\\.[\\w-]+)+[/#?]?.*)", java.util.regex.Pattern.CASE_INSENSITIVE)
        val matcher = pattern.matcher(text)
        if (matcher.find()) {
            var url = matcher.group(0) ?: ""
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://$url"
            }
            return url
        }
        return null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.cardBg,
        contentColor = TextPrimary,
        shape = FrequencyShapes.SheetShape,
        dragHandle = { StandardSheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = tr(language, "Meilenstein-Belohnungen", "ეტაპობრივი ჯილდოები", "里程碑奖励", "Milestone Rewards"),
                style = MaterialTheme.typography.titleLarge,
                fontFamily = FrequencyDisplayFontFamily,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            val unredeemedCount = achievedRewards.count { !it.isRedeemed }

            TimeframeSelectorPills(
                selectedTimeframeIndex = selectedTabIndex,
                onTimeframeSelected = { selectedTabIndex = it },
                language = language,
                customLabels = listOf(
                    tr(language, "Aktiv (${activeRewards.size})", "აქტიური (${activeRewards.size})", "进行中 (${activeRewards.size})", "Active (${activeRewards.size})"),
                    tr(language, "Freigeschaltet (${achievedRewards.size})", "მიღწეული (${achievedRewards.size})", "已解锁 (${achievedRewards.size})", "Unlocked (${achievedRewards.size})")
                ),
                badges = listOf(0, unredeemedCount),
                accentColor = accentColor
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                    if (selectedTabIndex == 0) {
                        if (activeRewards.isEmpty()) {
                            item {
                                Text(
                                    text = tr(language, "Keine aktiven Belohnungen festgelegt. Du kannst beim Bearbeiten oder Erstellen einer Gewohnheit Meilensteine und Belohnungen hinzufügen.", "არ არის განსაზღვრული აქტიური ჯილდოები.", "尚未设定进行中的奖励。你可以在创建或编辑习惯时添加里程碑与专属奖励。", "No active rewards set. You can add milestone rewards when creating or editing a habit."),
                                    color = TextSecondary,
                                    modifier = Modifier.padding(vertical = 16.dp)
                                )
                            }
                        } else {
                            items(activeRewards) { reward ->
                                val habitStat = profileStats.habitStreaks.find { it.habit.id == reward.habitId }
                                val trophy = if (reward.conditionType == "TROPHY_COUPLED") STANDARD_TROPHIES.find { it.id == reward.trophyId } else null
                                
                                val (currentValue, targetValue) = when (reward.conditionType) {
                                    "STREAK" -> (habitStat?.longestStreak ?: 0) to reward.conditionValue.coerceAtLeast(1)
                                    "COMPLETIONS" -> (habitStat?.totalCompletions ?: 0) to reward.conditionValue.coerceAtLeast(1)
                                    "TROPHY_COUPLED" -> {
                                        val streak = habitStat?.longestStreak ?: 0
                                        when (reward.trophyId) {
                                            "WOOD" -> streak to 7
                                            "BRONZE" -> streak to 14
                                            "SILVER" -> streak to 30
                                            "GOLD" -> streak to 100
                                            "DIAMOND" -> streak to 365
                                            "COMP_10" -> profileStats.totalGlobalCompletions to 10
                                            "COMP_50" -> profileStats.totalGlobalCompletions to 50
                                            "COMP_200" -> profileStats.totalGlobalCompletions to 200
                                            "COMP_500" -> profileStats.totalGlobalCompletions to 500
                                            "COMP_1000" -> profileStats.totalGlobalCompletions to 1000
                                            "PERF_7" -> profileStats.perfectDaysStreak to 7
                                            "PERF_30" -> profileStats.perfectDaysStreak to 30
                                            "PERF_100" -> profileStats.perfectDaysStreak to 100
                                            "PERF_365" -> profileStats.perfectDaysStreak to 365
                                            "PERF_1000" -> profileStats.perfectDaysStreak to 1000
                                            else -> 0 to 1
                                        }
                                    }
                                    else -> 0 to 1
                                }
                                val progress = (currentValue.toFloat() / targetValue.toFloat()).coerceIn(0f, 1f)
                                val extractedUrl = extractUrl("${reward.rewardText} ${reward.description}")

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = if (isEInk) palette.cardBg else palette.elevatedBg),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = FrequencyShapes.CardShape,
                                    border = BorderStroke(if (isEInk) 1.5.dp else 1.dp, if (isEInk) palette.accentLuminous else palette.accent.copy(alpha = 0.35f))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .background(
                                                        palette.accent.copy(alpha = if (isEInk) 0.12f else 0.15f),
                                                        CircleShape
                                                    )
                                                    .border(
                                                        1.dp,
                                                        palette.accent.copy(alpha = if (isEInk) 0.70f else 0.5f),
                                                        CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (trophy != null) {
                                                    AchievementBadge(
                                                        type = trophy.type,
                                                        tier = trophy.tier,
                                                        isUnlocked = false,
                                                        modifier = Modifier.size(28.dp)
                                                    )
                                                } else {
                                                    Text(text = "🎁", fontSize = 24.sp)
                                                }
                                            }

                                            Spacer(modifier = Modifier.width(14.dp))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = reward.rewardText,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontFamily = FrequencyDisplayFontFamily,
                                                        color = TextPrimary,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = when (reward.conditionType) {
                                                            "TROPHY_COUPLED" -> if (trophy != null) trophy.getLocalizedTitle(language) else reward.trophyId
                                                            "COMPLETIONS" -> "🏆 $targetValue " + tr(language, "Mal", "ჯერ", "次", "Times", "Fois")
                                                            else -> "🏆 $targetValue " + tr(language, "Tage", "დღე", "天", "Days", "Jours")
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontFamily = FrequencyDisplayFontFamily,
                                                        color = palette.accentLuminous,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }

                                                val habit = allHabits.find { it.id == reward.habitId }
                                                if (habit != null) {
                                                    Spacer(modifier = Modifier.height(3.dp))
                                                    Text(
                                                        text = habit.name,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontFamily = FrequencyBodyFontFamily,
                                                        color = TextSecondary
                                                    )
                                                }
                                            }
                                        }

                                        if (reward.description.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = reward.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontFamily = FrequencyBodyFontFamily,
                                                color = TextSecondary
                                            )
                                        }

                                        if (extractedUrl != null) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            FrequencySecondaryButton(
                                                text = tr(language, "Link öffnen 🔗", "ბმულის გახსნა 🔗", "打开链接 🔗", "Open Link 🔗"),
                                                onClick = { openWebUrl(extractedUrl) },
                                                accentColor = accentColor,
                                                textColor = palette.accentLuminous,
                                                iconPainter = painterResource(id = R.drawable.ic_open_in_new),
                                                iconTint = palette.accentLuminous,
                                                borderColor = palette.accent.copy(alpha = if (isEInk) 0.70f else 0.5f),
                                                minHeight = 36.dp,
                                                fontSize = 12.sp,
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                        
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(
                                                text = tr(language, "Fortschritt", "პროგრესი", "进度", "Progress"),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                            Text(
                                                text = "$currentValue / $targetValue",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                            color = if (isEInk) palette.accentLuminous else palette.accent,
                                            trackColor = palette.border
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        if (achievedRewards.isEmpty()) {
                            item {
                                Text(
                                    text = tr(language, "Noch keine Belohnungen freigeschaltet.", "ჯერ არ არის მიღებული ჯილდო.", "尚未解锁任何奖励。", "No rewards unlocked yet."),
                                    color = TextSecondary,
                                    modifier = Modifier.padding(vertical = 16.dp)
                                )
                            }
                        } else {
                            items(achievedRewards) { reward ->
                                val trophy = if (reward.conditionType == "TROPHY_COUPLED") STANDARD_TROPHIES.find { it.id == reward.trophyId } else null
                                val extractedUrl = extractUrl("${reward.rewardText} ${reward.description}")
                                val isRedeemed = reward.isRedeemed
                                val dateStr = remember(reward.unlockedAt, language) {
                                    if (reward.unlockedAt > 0L) {
                                        val loc = when (language) {
                                            "de" -> Locale.GERMANY
                                            "fr" -> Locale.FRANCE
                                            "zh" -> Locale.SIMPLIFIED_CHINESE
                                            "ru" -> Locale.forLanguageTag("ru")
                                            else -> Locale.US
                                        }
                                        val pat = if (language == "ru") "d MMM yyyy" else "d. MMM yyyy"
                                        val sdf = SimpleDateFormat(pat, loc)
                                        sdf.format(Date(reward.unlockedAt))
                                    } else ""
                                }
                                val habit = allHabits.find { it.id == reward.habitId }

                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = when {
                                            isEInk -> palette.cardBg
                                            isRedeemed -> palette.elevatedBg.copy(alpha = 0.65f)
                                            else -> palette.elevatedBg
                                        }
                                    ),
                                    border = BorderStroke(if (isEInk) 1.5.dp else 1.dp, if (isRedeemed) palette.border else palette.accent.copy(alpha = if (isEInk) 0.70f else 0.5f)),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = FrequencyShapes.CardShape
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .background(
                                                        when {
                                                            isRedeemed -> TextSecondary.copy(alpha = 0.1f)
                                                            else -> palette.accent.copy(alpha = if (isEInk) 0.12f else 0.15f)
                                                        },
                                                        CircleShape
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (isRedeemed) palette.border else palette.accent.copy(alpha = if (isEInk) 0.70f else 0.5f),
                                                        CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (trophy != null) {
                                                    AchievementBadge(
                                                        type = trophy.type,
                                                        tier = trophy.tier,
                                                        isUnlocked = true,
                                                        modifier = Modifier.size(28.dp)
                                                    )
                                                } else {
                                                    Text(text = "🎁", fontSize = 24.sp)
                                                }
                                            }

                                            Spacer(modifier = Modifier.width(14.dp))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = reward.rewardText,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontFamily = FrequencyDisplayFontFamily,
                                                        color = if (isRedeemed) TextSecondary else TextPrimary,
                                                        fontWeight = FontWeight.Bold,
                                                        textDecoration = if (isRedeemed) TextDecoration.LineThrough else null,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = when (reward.conditionType) {
                                                            "TROPHY_COUPLED" -> if (trophy != null) trophy.getLocalizedTitle(language) else reward.trophyId
                                                            "COMPLETIONS" -> "🏆 ${reward.conditionValue} " + tr(language, "Mal", "ჯერ", "次", "Times", "Fois")
                                                            else -> "🏆 ${reward.conditionValue} " + tr(language, "Tage", "დღე", "天", "Days", "Jours")
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontFamily = FrequencyDisplayFontFamily,
                                                        color = when {
                                                            isRedeemed -> TextSecondary
                                                            else -> palette.accentLuminous
                                                        },
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }

                                                Spacer(modifier = Modifier.height(2.dp))

                                                val habitName = habit?.name
                                                Text(
                                                    text = if (!habitName.isNullOrBlank() && dateStr.isNotBlank()) "$habitName • $dateStr" else if (!habitName.isNullOrBlank()) habitName else dateStr,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontFamily = FrequencyBodyFontFamily,
                                                    color = TextSecondary
                                                )
                                            }
                                        }

                                        if (reward.description.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = reward.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontFamily = FrequencyBodyFontFamily,
                                                color = TextSecondary,
                                                textDecoration = if (isRedeemed) TextDecoration.LineThrough else null
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (extractedUrl != null) {
                                                FrequencySecondaryButton(
                                                    text = tr(language, "Link öffnen 🔗", "ბმულის გახსნა 🔗", "打开链接 🔗", "Open Link 🔗"),
                                                    onClick = { openWebUrl(extractedUrl) },
                                                    accentColor = accentColor,
                                                    textColor = palette.accentLuminous,
                                                    iconPainter = painterResource(id = R.drawable.ic_open_in_new),
                                                    iconTint = palette.accentLuminous,
                                                    borderColor = palette.accent.copy(alpha = if (isEInk) 0.70f else 0.6f),
                                                    minHeight = 36.dp,
                                                    fontSize = 12.sp,
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            } else {
                                                Spacer(modifier = Modifier.width(1.dp))
                                            }

                                            if (!isRedeemed) {
                                                FrequencyPrimaryButton(
                                                    text = tr(language, "Als eingelöst markieren ✓", "გამოისყიდე", "标记为已兑换", "Mark as Redeemed ✓"),
                                                    onClick = { viewModel.toggleRedeemMilestoneReward(reward.id, true) },
                                                    accentColor = accentColor,
                                                    iconVector = Icons.Default.Check,
                                                    minHeight = 40.dp,
                                                    fontSize = 12.sp,
                                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                                )
                                            } else {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    val redeemedBadgeColor = if (isEInk) Color(0xFF047857) else Color(0xFF10B981)
                                                    Surface(
                                                        color = if (isEInk) palette.successBg else redeemedBadgeColor.copy(alpha = 0.2f),
                                                        shape = FrequencyShapes.ChipShape,
                                                        border = BorderStroke(1.dp, redeemedBadgeColor.copy(alpha = if (isEInk) 0.70f else 0.5f))
                                                    ) {
                                                        Text(
                                                            text = tr(language, "Eingelöst ✓", "გამოისყიდა ✓", "已兑换 ✓", "Redeemed ✓"),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontFamily = FrequencyDisplayFontFamily,
                                                            color = redeemedBadgeColor,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    FrequencyTextButton(
                                                        text = tr(language, "Rückgängig", "გაუქმება", "撤销", "Undo"),
                                                        onClick = { viewModel.toggleRedeemMilestoneReward(reward.id, false) },
                                                        accentColor = accentColor,
                                                        color = palette.mutedMeta,
                                                        minHeight = 36.dp,
                                                        fontSize = 12.sp,
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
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
