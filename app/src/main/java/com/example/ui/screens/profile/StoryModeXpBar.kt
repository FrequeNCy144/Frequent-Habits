package com.example.ui.screens.profile

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryModeEngine
import com.example.data.StoryModeProgress
import com.example.tr
import com.example.ui.theme.*
import com.frequent.habits.R

/**
 * Sleek floating cosmic HUD capsule positioned cleanly at the bottom of the star map
 * above the navigation bar (auto-hides when an achievement spotlight card is open).
 * Leaves the top header open and uncluttered while keeping progress visible at a glance.
 */
@Composable
internal fun StoryModeXpBar(
    storyProgress: StoryModeProgress,
    totalUnlockedAchievements: Int,
    totalPossibleAchievements: Int,
    language: String,
    accentColor: Color,
    palette: FrequencyPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEInk = palette.isEInk
    val isStory = storyProgress.isStoryActive
    val isCompleted = storyProgress.isCompleted
    val goldColor = if (isEInk) TextPrimary else if (palette.isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    val barAccent = when {
        isStory && !storyProgress.isOnTrack -> if (isEInk) TextPrimary else HabitOrange
        isCompleted && !isStory -> goldColor
        else -> palette.accentLuminous
    }
    val borderColor = when {
        isEInk -> palette.border
        isStory && !storyProgress.isOnTrack -> HabitOrange.copy(alpha = 0.45f)
        isCompleted && !isStory -> goldColor.copy(alpha = 0.40f)
        else -> palette.border.copy(alpha = 0.85f)
    }

    val capsuleShape = RoundedCornerShape(22.dp)

    Surface(
        shape = capsuleShape,
        color = if (isEInk) palette.cardBg else palette.cardBg.copy(alpha = 0.84f),
        border = BorderStroke(if (isEInk) 1.25.dp else 1.dp, borderColor),
        shadowElevation = if (isEInk) 0.dp else 6.dp,
        modifier = modifier
            .widthIn(max = 360.dp)
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(capsuleShape)
            .clickable(onClick = onClick)
            .testTag("profile_story_xp_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(
                            color = if (isEInk) palette.elevatedBg else barAccent.copy(alpha = 0.16f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(
                            id = when {
                                isStory -> R.drawable.ic_gamepad
                                isCompleted -> R.drawable.ic_trophy
                                else -> R.drawable.ic_star
                            }
                        ),
                        contentDescription = null,
                        tint = if (isEInk) TextPrimary else barAccent,
                        modifier = Modifier.size(12.dp)
                    )
                }

                Text(
                    text = if (isStory) {
                        tr(
                            language,
                            "Story · Kap. ${storyProgress.currentChapter}/3",
                            "Story · თავი ${storyProgress.currentChapter}/3",
                            "故事 · 第 ${storyProgress.currentChapter}/3 章",
                            "Story · Ch. ${storyProgress.currentChapter}/3",
                            "Histoire · Ch. ${storyProgress.currentChapter}/3"
                        )
                    } else {
                        tr(
                            language,
                            "Freies Spiel",
                            "თავისუფალი თამაში",
                            "自由模式",
                            "Free Play",
                            "Jeu libre"
                        )
                    },
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = if (isStory) {
                        "${storyProgress.cycleDaysElapsed}/${storyProgress.cycleTargetDays} " +
                            tr(language, "Tage", "დღე", "天", "d", "j") +
                            " · ${storyProgress.roundedSuccessRate}%"
                    } else {
                        "$totalUnlockedAchievements/$totalPossibleAchievements"
                    },
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.5.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.Bold,
                    color = if (isEInk) TextPrimary else barAccent,
                    maxLines = 1
                )

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = palette.mutedMeta,
                    modifier = Modifier.size(14.dp)
                )
            }

            if (isStory) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (chapter in 1..StoryModeEngine.TOTAL_CHAPTERS) {
                        val rawFraction = storyProgress.chapterProgressFraction(chapter)
                        val animatedFraction by animateFloatAsState(
                            targetValue = rawFraction,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "story_ch_$chapter"
                        )
                        val chapterDone = chapter < storyProgress.currentChapter
                        val segFillBrush = when {
                            isEInk -> Brush.horizontalGradient(listOf(TextPrimary, TextPrimary))
                            chapterDone -> Brush.horizontalGradient(listOf(SuccessGreen, Color(0xFF34D399)))
                            !storyProgress.isOnTrack -> Brush.horizontalGradient(listOf(HabitOrange, Color(0xFFFDBA74)))
                            else -> Brush.horizontalGradient(listOf(palette.accent, palette.accentLuminous))
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(palette.borderSubtle.copy(alpha = if (isEInk) 0.55f else 0.85f))
                        ) {
                            if (animatedFraction > 0.01f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedFraction.coerceIn(0f, 1f))
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(segFillBrush)
                                )
                            }
                        }
                    }
                }
            } else {
                val targetFraction = if (totalPossibleAchievements > 0) {
                    (totalUnlockedAchievements.toFloat() / totalPossibleAchievements.toFloat()).coerceIn(0f, 1f)
                } else 0f
                val animatedFraction by animateFloatAsState(
                    targetValue = targetFraction,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "free_play_progress_fraction"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(palette.borderSubtle.copy(alpha = if (isEInk) 0.55f else 0.85f))
                ) {
                    if (animatedFraction > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedFraction.coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(
                                    if (isEInk) Brush.horizontalGradient(listOf(TextPrimary, TextPrimary))
                                    else Brush.horizontalGradient(listOf(palette.accent, barAccent))
                                )
                        )
                    }
                }
            }
        }
    }
}
