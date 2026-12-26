package com.example.ui.screens.profile

import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.components.InfoIconButton
import com.example.ui.theme.*

@Composable
fun CategoryHeader(
    title: String,
    icon: Painter,
    color: Color,
    explanationTitle: String? = null,
    explanationText: String? = null,
    onInfoClick: ((String, String) -> Unit)? = null
) {
    val palette = rememberFrequencyPalette()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 8.dp)
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = if (!palette.isDark && color == HabitYellow) Color(0xFFD97706) else color,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            fontFamily = FrequencySerifFontFamily,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
            fontSize = 16.sp,
            color = palette.sectionTitle,
            fontWeight = FontWeight.SemiBold
        )
        if (explanationTitle != null && explanationText != null && onInfoClick != null) {
            Spacer(modifier = Modifier.width(6.dp))
            InfoIconButton(
                title = explanationTitle,
                explanation = explanationText,
                onClick = onInfoClick
            )
        }
    }
}

@Composable
fun HabitStreakAchievementCard(
    habitId: Int = 0,
    habitName: String,
    habitColor: Color,
    habitIcon: String,
    longestStreak: Int,
    language: String
) {
    val context = LocalContext.current
    val targets = listOf(7, 14, 30, 100, 365)
    val tiers = listOf("WOOD", "BRONZE", "SILVER", "GOLD", "DIAMOND")
    val tierNamesDe = listOf("Holz-Serie", "Bronze-Serie", "Silber-Serie", "Gold-Serie", "Diamant-Serie")
    val tierNamesKa = listOf("ხის სერია", "ბრინჯაოს სერია", "ვერცხლის სერია", "ოქროს სერია", "ბრილიანტის სერია")
    val tierNamesZh = listOf("木质连续", "青铜连续", "白银连续", "黄金连续", "钻石连续")
    val tierNamesEn = listOf("Wood Streak", "Bronze Streak", "Silver Streak", "Gold Streak", "Diamond Streak")
    val tierNamesFr = listOf("Série Bois", "Série Bronze", "Série Argent", "Série Or", "Série Diamant")

    val palette = rememberFrequencyPalette()
    val isEInk = palette.isEInk
    val effectiveHabitColor = habitColor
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
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(effectiveHabitColor.copy(alpha = if (isEInk) 0.12f else 0.15f), CircleShape)
                        .border(1.dp, effectiveHabitColor.copy(alpha = if (isEInk) 0.72f else 0.34f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = HabitIconMapping.getIcon(habitIcon),
                        contentDescription = null,
                        tint = effectiveHabitColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = habitName,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 16.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(
                            language,
                            "Längste Serie: $longestStreak Tage",
                            "უგრძელესი სერია: $longestStreak დღე",
                            "最长连续：$longestStreak 天",
                            "Longest Streak: $longestStreak Days",
                            "Plus longue série : $longestStreak jours"
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 12.5.sp,
                        color = palette.mutedMeta
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val nextTargetIndex = when {
                longestStreak < 7 -> 0
                longestStreak < 14 -> 1
                longestStreak < 30 -> 2
                longestStreak < 100 -> 3
                longestStreak < 365 -> 4
                else -> -1
            }

            val (labelText, progressFraction) = if (nextTargetIndex != -1) {
                val prevTarget = if (nextTargetIndex == 0) 0 else targets[nextTargetIndex - 1]
                val nextTarget = targets[nextTargetIndex]
                val targetName = tr(
                    language,
                    tierNamesDe[nextTargetIndex],
                    tierNamesKa[nextTargetIndex],
                    tierNamesZh[nextTargetIndex],
                    tierNamesEn[nextTargetIndex],
                    tierNamesFr[nextTargetIndex]
                )
                
                val range = nextTarget - prevTarget
                val earned = longestStreak - prevTarget
                val fraction = (earned.toFloat() / range.toFloat()).coerceIn(0f, 1f)
                
                val label = tr(
                    language,
                    "Weg zur $targetName ($longestStreak/$nextTarget Tage)",
                    "გზა $targetName -მდე ($longestStreak / $nextTarget დღე)",
                    "距离$targetName（$longestStreak/$nextTarget 天）",
                    "Path to $targetName ($longestStreak/$nextTarget Days)",
                    "En route vers $targetName ($longestStreak/$nextTarget j)"
                )
                label to fraction
            } else {
                val label = tr(
                    language,
                    "Diamant-Serie meisterhaft erreicht! 🎉",
                    "ბრილიანტის სერია დაეუფლა! 🎉",
                    "钻石连续完美达成！🎉",
                    "Diamond Streak mastered! 🎉",
                    "Série Diamant maîtrisée ! 🎉"
                )
                label to 1f
            }

            var hasAnimatedStreakProgress by rememberSaveable(habitId, habitName) { mutableStateOf(false) }
            val animStreakFraction = remember { Animatable(if (hasAnimatedStreakProgress) progressFraction else 0f) }

            LaunchedEffect(progressFraction, isEInk) {
                if (isEInk) {
                    animStreakFraction.snapTo(progressFraction)
                    hasAnimatedStreakProgress = true
                } else if (!hasAnimatedStreakProgress) {
                    animStreakFraction.snapTo(0f)
                    animStreakFraction.animateTo(
                        targetValue = progressFraction,
                        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
                    )
                    hasAnimatedStreakProgress = true
                } else {
                    animStreakFraction.animateTo(
                        targetValue = progressFraction,
                        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                    )
                }
            }

            val animatedStreakFraction = animStreakFraction.value

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = labelText,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = "${(animatedStreakFraction * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            LinearProgressIndicator(
                progress = { animatedStreakFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = habitColor,
                trackColor = palette.elevatedBg
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                targets.forEachIndexed { idx, target ->
                    val isUnlocked = longestStreak >= target
                    val tierStr = tiers[idx]
                    val badgeTitle = tr(language, tierNamesDe[idx], tierNamesKa[idx], tierNamesZh[idx], tierNamesEn[idx], tierNamesFr[idx])

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                if (isUnlocked) {
                                    Toast.makeText(
                                        context,
                                        tr(
                                            language,
                                            "Freigeschaltet: $badgeTitle ($target Tage)!",
                                            "განბლოკილია: $badgeTitle ($target დღე)!",
                                            "已解锁：$badgeTitle（达成 $target 天）！",
                                            "Unlocked: $badgeTitle ($target days)!",
                                            "Débloqué : $badgeTitle ($target jours) !"
                                        ),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        context,
                                        tr(
                                            language,
                                            "Noch gesperrt: $badgeTitle ($target Tage benötigt, aktuell: $longestStreak)",
                                            "ჩაკეტილი: $badgeTitle (საჭიროა $target დღე, მიმდინარე: $longestStreak)",
                                            "未解锁：$badgeTitle（需达成 $target 天，当前：$longestStreak 天）",
                                            "Locked: $badgeTitle ($target days required, current: $longestStreak)",
                                            "Verrouillé : $badgeTitle ($target j requis, actuel : $longestStreak)"
                                        ),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AchievementBadge(
                                type = "STREAK",
                                tier = tierStr,
                                isUnlocked = isUnlocked,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (!isUnlocked) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .background(AppCard, CircleShape)
                                        .border(1.dp, TextSecondary.copy(alpha = 0.4f), CircleShape)
                                        .align(Alignment.BottomEnd),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Locked",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(9.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tr(language, "$target Tage", "$target დღე", "$target 天", "$target Days", "$target j"),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isUnlocked) TextPrimary else TextSecondary.copy(alpha = 0.6f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GlobalAchievementCard(
    type: String, // "COMPLETIONS" or "PERFECT_DAYS"
    tier: String, // "COMP_10", etc.
    title: String,
    description: String,
    targetValue: Int,
    currentValue: Int,
    isUnlocked: Boolean,
    language: String
) {
    val borderTint = when (tier) {
        "COMP_10" -> Color(0xFF4CAF50)
        "COMP_50" -> Color(0xFF2196F3)
        "COMP_200" -> Color(0xFF9C27B0)
        "COMP_500" -> Color(0xFFFF5722)
        "COMP_1000" -> Color(0xFFF44336)
        "PERF_7" -> Color(0xFF00BCD4)
        "PERF_30" -> Color(0xFFE91E63)
        "PERF_100" -> Color(0xFFAB47BC)
        "PERF_365" -> Color(0xFFFF9800)
        "PERF_1000" -> Color(0xFFFFD700)
        else -> Color(0xFFFFD700)
    }

    val palette = rememberFrequencyPalette()
    val isEInk = palette.isEInk
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape,
                borderColor = if (isUnlocked) borderTint.copy(alpha = if (isEInk) 0.72f else 0.52f) else palette.border
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AchievementBadge(
                type = type,
                tier = tier,
                isUnlocked = isUnlocked,
                modifier = Modifier.size(52.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 15.5.sp,
                        color = if (isUnlocked) TextPrimary else TextPrimary.copy(alpha = 0.65f),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (isUnlocked) {
                        Text(
                            text = tr(language, "Freigeschaltet", "განბლოკილია", "已解锁", "Unlocked", "Débloqué"),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 11.sp,
                            color = if (isEInk) Color(0xFF047857) else SuccessGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    fontFamily = FrequencyBodyFontFamily,
                    fontSize = 13.5.sp,
                    color = if (isUnlocked) palette.mutedMeta else palette.mutedMeta.copy(alpha = 0.65f)
                )

                if (!isUnlocked) {
                    Spacer(modifier = Modifier.height(10.dp))

                    val progressFraction = if (targetValue > 0) {
                        (currentValue.toFloat() / targetValue).coerceIn(0f, 1f)
                    } else 0f

                    var hasAnimatedAchieveProgress by rememberSaveable(title) { mutableStateOf(false) }
                    val animAchieveFraction = remember { Animatable(if (hasAnimatedAchieveProgress) progressFraction else 0f) }

                    LaunchedEffect(progressFraction, isEInk) {
                        if (isEInk) {
                            animAchieveFraction.snapTo(progressFraction)
                            hasAnimatedAchieveProgress = true
                        } else if (!hasAnimatedAchieveProgress) {
                            animAchieveFraction.snapTo(0f)
                            animAchieveFraction.animateTo(
                                targetValue = progressFraction,
                                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
                            )
                            hasAnimatedAchieveProgress = true
                        } else {
                            animAchieveFraction.animateTo(
                                targetValue = progressFraction,
                                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                            )
                        }
                    }

                    val animatedAchieveFraction = animAchieveFraction.value

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr(
                                language,
                                "Fortschritt: $currentValue / $targetValue",
                                "პროგრესი: $currentValue / $targetValue",
                                "进度：$currentValue / $targetValue",
                                "Progress: $currentValue / $targetValue",
                                "Progrès : $currentValue / $targetValue"
                            ),
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 12.sp,
                            color = palette.mutedMeta
                        )
                        Text(
                            text = "${(animatedAchieveFraction * 100).toInt()}%",
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 12.sp,
                            color = palette.mutedMeta,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { animatedAchieveFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = borderTint.copy(alpha = if (isEInk) 0.90f else 0.72f),
                        trackColor = palette.elevatedBg
                    )
                }
            }
        }
    }
}

@Composable
fun UnlockedMilestoneRewardCard(
    rewardTitle: String,
    streakTarget: Int,
    unlockedAt: Long,
    habitName: String?,
    language: String
) {
    val dateStr = remember(unlockedAt, language) {
        val pat = if (language == "ru") "dd MMM yyyy" else "dd. MMM yyyy"
        val sdf = java.text.SimpleDateFormat(pat, when (language) {
            "de" -> java.util.Locale.GERMAN
            "fr" -> java.util.Locale.FRENCH
            "zh" -> java.util.Locale.SIMPLIFIED_CHINESE
            "ru" -> java.util.Locale.forLanguageTag("ru")
            else -> java.util.Locale.US
        })
        sdf.format(java.util.Date(unlockedAt))
    }

    val palette = rememberFrequencyPalette()
    val isEInk = palette.isEInk
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape,
                borderColor = palette.accent.copy(alpha = if (isEInk) 0.68f else 0.42f)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(palette.accent.copy(alpha = if (isEInk) 0.12f else 0.15f), CircleShape)
                    .border(1.dp, palette.accent.copy(alpha = if (isEInk) 0.72f else 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🎁", fontSize = 24.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = rewardTitle,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 15.5.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "🏆 $streakTarget " + tr(language, "Tage", "დღე", "天", "Days", "jours"),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 11.sp,
                        color = palette.accentLuminous,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = if (!habitName.isNullOrBlank()) "$habitName • $dateStr" else dateStr,
                    fontFamily = FrequencyBodyFontFamily,
                    fontSize = 12.5.sp,
                    color = palette.mutedMeta
                )
            }
        }
    }
}
