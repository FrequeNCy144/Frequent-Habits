package com.example.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.HabitIconMapping
import com.example.ui.theme.*

@Composable
fun CategorySubheading(
    title: String,
    count: String,
    palette: FrequencyPalette
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = FrequencyDisplayFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = count,
            fontFamily = FrequencyDisplayFontFamily,
            fontSize = 12.sp,
            color = palette.accentLuminous,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ChainRowCard(
    title: String,
    achievements: List<FrequencyAchievement>,
    language: String,
    palette: FrequencyPalette,
    highlightedRarity: FrequencyRarity? = null,
    onAchievementClick: (FrequencyAchievement) -> Unit
) {
    val isEInk = palette.isEInk
    val isLightSurface = !palette.isDark
    val unlockedCount = achievements.count { it.isUnlocked }
    val totalCount = achievements.size
    val allUnlocked = totalCount > 0 && unlockedCount == totalCount

    val firstHabitColor = achievements.firstOrNull()?.habitColor
    val habitAccent = if (!firstHabitColor.isNullOrBlank()) {
        HabitIconMapping.getColor(firstHabitColor)
    } else {
        palette.accent
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape
            )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (!firstHabitColor.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(habitAccent)
                        )
                    }
                    Text(
                        text = title,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 14.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$unlockedCount / $totalCount",
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        allUnlocked && isEInk -> Color(0xFF047857)
                        allUnlocked -> SuccessGreen
                        unlockedCount > 0 -> palette.accentLuminous
                        else -> palette.mutedMeta
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Skill-Tree progression row: horizontal tree connectors behind 5 medallions
            Box(modifier = Modifier.fillMaxWidth()) {
                if (achievements.size > 1) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp) // 5.dp item top padding + 19.dp half of 38.dp seal
                            .height(4.dp)
                    ) {
                        val nodeCount = achievements.size
                        val nodeCentersX = List(nodeCount) { idx ->
                            val edgeInset = 28.dp.toPx()
                            val usableW = (size.width - edgeInset * 2f).coerceAtLeast(1f)
                            edgeInset + usableW * (idx.toFloat() / (nodeCount - 1).toFloat())
                        }
                        val y = size.height / 2f
                        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)

                        for (i in 0 until nodeCount - 1) {
                            val startX = nodeCentersX[i] + 20.dp.toPx()
                            val endX = nodeCentersX[i + 1] - 20.dp.toPx()
                            if (endX > startX) {
                                val bothUnlocked = achievements[i].isUnlocked && achievements[i + 1].isUnlocked
                                val leftUnlocked = achievements[i].isUnlocked
                                if (bothUnlocked) {
                                    drawLine(
                                        color = habitAccent.copy(alpha = if (isEInk) 0.90f else 0.78f),
                                        start = Offset(startX, y),
                                        end = Offset(endX, y),
                                        strokeWidth = 2.4.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                } else {
                                    drawLine(
                                        color = palette.mutedMeta.copy(alpha = if (isEInk) 0.42f else 0.28f),
                                        start = Offset(startX, y),
                                        end = Offset(endX, y),
                                        strokeWidth = 1.6.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        pathEffect = dashEffect
                                    )
                                    if (leftUnlocked) {
                                        val nextFrac = (achievements[i + 1].currentValue.toFloat() /
                                            achievements[i + 1].targetValue.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                                        if (nextFrac > 0.05f) {
                                            val progEndX = startX + (endX - startX) * nextFrac
                                            drawLine(
                                                color = habitAccent.copy(alpha = if (isEInk) 0.75f else 0.65f),
                                                start = Offset(startX, y),
                                                end = Offset(progEndX, y),
                                                strokeWidth = 2.2.dp.toPx(),
                                                cap = StrokeCap.Round
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    achievements.forEach { ach ->
                        val fraction = (ach.currentValue.toFloat() / ach.targetValue.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                        val (rLabel, rColor) = rarityDisplayMeta(ach.rarity, language, isLightSurface)
                        val matchesFilter = highlightedRarity == null || highlightedRarity == ach.rarity
                        val baseAlpha = when {
                            ach.isUnlocked -> 1f
                            fraction > 0f -> if (isEInk) 0.56f else 0.52f
                            else -> if (isEInk) 0.42f else 0.34f
                        }
                        val finalAlpha = if (matchesFilter) baseAlpha else baseAlpha * 0.30f

                        val itemBg = if (ach.isUnlocked) {
                            if (isEInk) lerp(Color.White, rColor, 0.08f) else rColor.copy(alpha = if (palette.isDark) 0.10f else 0.08f)
                        } else {
                            Color.Transparent
                        }
                        val itemBorder = if (ach.isUnlocked) {
                            if (isEInk) rColor.copy(alpha = 0.55f) else rColor.copy(alpha = 0.30f)
                        } else {
                            Color.Transparent
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(itemBg, RoundedCornerShape(10.dp))
                                .border(
                                    width = if (ach.isUnlocked) (if (isEInk) 1.dp else 0.75.dp) else 0.dp,
                                    color = itemBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onAchievementClick(ach) }
                                .alpha(finalAlpha)
                                .padding(vertical = 5.dp, horizontal = 2.dp)
                        ) {
                            FrequencySealBadge(
                                rarity = ach.rarity,
                                iconKey = ach.iconKey,
                                isUnlocked = ach.isUnlocked,
                                size = 38.dp,
                                habitColor = ach.habitColor,
                                progressFraction = if (!ach.isUnlocked && fraction > 0f) fraction else null
                            )

                            Spacer(modifier = Modifier.height(5.dp))

                            Text(
                                text = "${ach.targetValue}",
                                fontFamily = FrequencyDisplayFontFamily,
                                color = if (ach.isUnlocked) TextPrimary else palette.mutedMeta,
                                fontWeight = if (ach.isUnlocked) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = rLabel,
                                fontFamily = FrequencyDisplayFontFamily,
                                color = if (ach.isUnlocked) rColor else palette.mutedMeta,
                                fontWeight = if (ach.isUnlocked) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 8.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ImpulseGridCard(
    achievement: FrequencyAchievement,
    language: String,
    palette: FrequencyPalette,
    onClick: () -> Unit
) {
    val isEInk = palette.isEInk
    val isLightMode = !palette.isDark && !isEInk
    val (_, rarityColor) = rarityDisplayMeta(achievement.rarity, language, isLightMode || isEInk)

    val cardBg = when {
        achievement.isUnlocked && isEInk -> lerp(Color.White, rarityColor, 0.06f)
        achievement.isUnlocked -> lerp(palette.cardBg, rarityColor, if (palette.isDark) 0.09f else 0.06f)
        isEInk -> Color(0xFFF3F4F6)
        palette.isDark -> Color(0xFF0C0F18)
        else -> Color(0xFFEAECEF)
    }
    val cardBorder = when {
        achievement.isUnlocked && isEInk -> rarityColor.copy(alpha = 0.80f)
        achievement.isUnlocked -> rarityColor.copy(alpha = 0.45f)
        isEInk -> Color(0xFFCBD5E1)
        else -> palette.borderSubtle
    }
    val contentAlpha = if (achievement.isUnlocked) 1f else if (isEInk) 0.48f else 0.40f

    Surface(
        onClick = onClick,
        shape = FrequencyShapes.ControlShape,
        color = cardBg,
        border = BorderStroke(
            width = if (achievement.isUnlocked && isEInk) 1.4.dp else 1.dp,
            color = cardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(126.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .alpha(contentAlpha)
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            FrequencySealBadge(
                rarity = achievement.rarity,
                iconKey = achievement.iconKey,
                isUnlocked = achievement.isUnlocked,
                size = 36.dp
            )

            Text(
                text = if (!achievement.isUnlocked && achievement.isSecret) "???" else achievement.title,
                fontFamily = FrequencyDisplayFontFamily,
                color = if (achievement.isUnlocked) TextPrimary else palette.mutedMeta,
                fontWeight = if (achievement.isUnlocked) FontWeight.Bold else FontWeight.Medium,
                textAlign = TextAlign.Center,
                fontSize = 11.sp,
                lineHeight = 13.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            RarityPill(
                rarity = achievement.rarity,
                language = language,
                isEInk = isEInk,
                isLightMode = isLightMode,
                compact = true
            )
        }
    }
}
