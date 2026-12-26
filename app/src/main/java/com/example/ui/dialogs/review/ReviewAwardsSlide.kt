package com.example.ui.dialogs.review

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.LocalDarkMode
import com.example.data.ReviewAwardItem
import com.example.data.ReviewAwardKind
import com.example.data.parseHabitColor
import com.example.tr
import com.example.ui.theme.*
import com.frequent.habits.R

@Composable
fun MonthlyReviewAwardsSlide(
    year: Int,
    month: Int,
    language: String,
    awards: List<ReviewAwardItem>,
    isActive: Boolean = true
) {
    ReviewAwardsSlide(
        isYearly = false,
        year = year,
        month = month,
        language = language,
        awards = awards,
        isActive = isActive
    )
}

@Composable
fun YearlyReviewAwardsSlide(
    year: Int,
    language: String,
    awards: List<ReviewAwardItem>,
    isActive: Boolean = true
) {
    ReviewAwardsSlide(
        isYearly = true,
        year = year,
        month = 1,
        language = language,
        awards = awards,
        isActive = isActive
    )
}

@Composable
internal fun ReviewAwardsSlide(
    isYearly: Boolean,
    year: Int,
    month: Int,
    language: String,
    awards: List<ReviewAwardItem>,
    isActive: Boolean = true
) {
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    val goldColor = when {
        isEInk -> TextPrimary
        !isDark -> Color(0xFFB45309)
        else -> Color(0xFFFBBF24)
    }
    val cardBg = reviewCardBg()
    val textPrimary = reviewTextPrimary()
    val textSecondary = reviewTextSecondary()

    // Slide-level reveal state lives ABOVE LazyColumn so scrolling never re-triggers entrances.
    var headerRevealed by remember { mutableStateOf(isEInk) }
    var revealedCount by remember { mutableIntStateOf(if (isEInk) awards.size else 0) }
    var hasStartedReveal by remember { mutableStateOf(isEInk) }

    LaunchedEffect(isActive, isEInk, awards.size) {
        if (isEInk) {
            headerRevealed = true
            revealedCount = awards.size
            hasStartedReveal = true
        } else if (isActive && !hasStartedReveal) {
            hasStartedReveal = true
            headerRevealed = true
            delay(180L)
            for (i in 1..awards.size) {
                revealedCount = i
                if (i <= 10) delay(90L)
            }
        }
    }

    val animAwardCount = if (headerRevealed) {
        animatedReviewInt(awards.size, delayMs = 100, durationMs = 700)
    } else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp)
            .testTag(if (isYearly) "yearly_review_awards_slide" else "monthly_review_awards_slide"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Kicker Pill
        ReviewStaggeredEntrance(index = 0) {
            Surface(
                color = if (isEInk) AppCard else goldColor.copy(alpha = if (isDark) 0.16f else 0.12f),
                shape = FrequencyShapes.PillShape,
                border = BorderStroke(
                    1.dp,
                    if (isEInk) Color(0xFF111115) else goldColor.copy(alpha = 0.42f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_trophy),
                        contentDescription = null,
                        tint = goldColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (isYearly) {
                            tr(language, "JAHRES-TRIUMPHE", "წლის ტრიუმფი", "年度荣耀", "YEAR TRIUMPHS", "TRIOMPHES $year")
                        } else {
                            tr(language, "MONATS-TRIUMPHE", "თვის ტრიუმფი", "月度荣耀", "MONTH TRIUMPHS", "TRIOMPHES DU MOIS")
                        },
                        fontFamily = FrequencySerifFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = goldColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Main Title
        ReviewStaggeredEntrance(index = 1) {
            Text(
                text = tr(
                    language,
                    "Erfolge & Meilensteine",
                    "მიღწევები და ეტაპები",
                    "成就与里程碑",
                    "Achievements & Milestones",
                    "Succès et jalons"
                ),
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 27.sp,
                lineHeight = 31.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                color = textPrimary,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        ReviewStaggeredEntrance(index = 2) {
            Text(
                text = if (isYearly) {
                    tr(
                        language,
                        "In $year freigeschaltete Trophäen & Belohnungen",
                        "$year წელს განბლოკილი ტროფეები და ჯილდოები",
                        "$year 年内解锁的奖杯与里程碑",
                        "Trophies & rewards unlocked in $year",
                        "Trophées et récompenses débloqués en $year"
                    )
                } else {
                    tr(
                        language,
                        "In diesem Monat freigeschaltete Trophäen & Belohnungen",
                        "ამ თვეში განბლოკილი ტროფეები და ჯილდოები",
                        "本月内解锁的奖杯与里程碑",
                        "Trophies & rewards unlocked this month",
                        "Trophées et récompenses débloqués ce mois-ci"
                    )
                },
                fontFamily = FrequencyBodyFontFamily,
                fontSize = 13.5.sp,
                color = textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (awards.isEmpty()) {
            // Empty State — Surface ensures rounded border never gets clipped
            ReviewStaggeredEntrance(index = 3, modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = cardBg,
                    border = reviewCardBorder()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 34.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .background(
                                    if (isEInk) AppCard else Color(0xFF38BDF8).copy(alpha = if (isDark) 0.16f else 0.12f),
                                    CircleShape
                                )
                                .border(
                                    1.2.dp,
                                    if (isEInk) Color(0xFF111115) else Color(0xFF38BDF8).copy(alpha = 0.45f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_sparkle),
                                contentDescription = null,
                                tint = if (isEInk) TextPrimary else Color(0xFF0284C7),
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Text(
                            text = tr(
                                language,
                                "Das Fundament ist gelegt",
                                "საფუძველი ჩაყრილია",
                                "根基已稳",
                                "The Foundation is Set",
                                "Les bases sont posées"
                            ),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = tr(
                                language,
                                "In diesem Zeitraum wurden keine neuen Meilenstein-Stufen abgeschlossen. Jeder einzelne Tag bringt dich der nächsten Auszeichnung näher!",
                                "ამ პერიოდში ახალი ეტაპები არ დასრულებულა. ყოველი დღე გაახლოებთ ახალ აღიარებასთან!",
                                "在此期间未达成新的里程碑阶梯。每一天的坚持都在为你铸就下一个星辉！",
                                "No new milestone tiers completed during this period. Every single day brings you closer to your next honor!",
                                "Aucun nouveau palier n'a été franchi durant cette période. Chaque jour vous rapproche de votre prochaine distinction !"
                            ),
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 13.5.sp,
                            color = textSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        } else {
            // Animated Count Header Card
            ReviewStaggeredEntrance(index = 3, modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isEInk) AppCard else goldColor.copy(alpha = if (isDark) 0.12f else 0.10f),
                    border = BorderStroke(
                        1.dp,
                        if (isEInk) Color(0xFF111115) else goldColor.copy(alpha = 0.34f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = animAwardCount.toString(),
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = goldColor
                            )
                            Text(
                                text = if (awards.size == 1) {
                                    tr(language, "Auszeichnung", "ჯილდო", "项荣誉", "Award", "Distinction")
                                } else {
                                    tr(language, "Auszeichnungen", "ჯილდო", "项荣誉", "Awards", "Distinctions")
                                },
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }

                        Text(
                            text = tr(
                                language,
                                "Stark erkämpft",
                                "შესანიშნავი!",
                                "实至名归",
                                "Well earned",
                                "Bien mérité"
                            ),
                            fontFamily = FrequencySerifFontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Scrollable Awards List — alternates sliding from LEFT / RIGHT once on page entry, never re-triggers on scroll
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 2.dp, bottom = 16.dp)
            ) {
                itemsIndexed(awards, key = { _, it -> it.id }) { idx, award ->
                    val isVisible = isEInk || idx < revealedCount
                    val fromLeft = idx % 2 == 0
                    val progress by animateFloatAsState(
                        targetValue = if (isVisible) 1f else 0f,
                        animationSpec = if (isEInk) {
                            spring(stiffness = Spring.StiffnessHigh)
                        } else {
                            spring(
                                dampingRatio = 0.78f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        },
                        label = "awardSlide_${award.id}"
                    )
                    Box(
                        modifier = Modifier.graphicsLayer {
                            if (!isEInk) {
                                alpha = progress.coerceIn(0f, 1f)
                                val shift = (1f - progress) * 68.dp.toPx()
                                translationX = if (fromLeft) -shift else shift
                                val scale = 0.95f + 0.05f * progress
                                scaleX = scale
                                scaleY = scale
                            }
                        }
                    ) {
                        AwardItemCard(
                            award = award,
                            isEInk = isEInk,
                            isDark = isDark,
                            cardBg = cardBg,
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            goldColor = goldColor,
                            language = language
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AwardItemCard(
    award: ReviewAwardItem,
    isEInk: Boolean,
    isDark: Boolean,
    cardBg: Color,
    textPrimary: Color,
    textSecondary: Color,
    goldColor: Color,
    language: String
) {
    val rawHabitColor = award.habitColor?.takeIf { it.isNotBlank() }?.let { parseHabitColor(it) }
    val baseAccent = when (award.kind) {
        ReviewAwardKind.COMPLETIONS -> Color(0xFF6366F1)
        ReviewAwardKind.PERFECT_DAYS -> Color(0xFFA855F7)
        ReviewAwardKind.STREAK -> rawHabitColor ?: Color(0xFF0EA5E9)
        ReviewAwardKind.SIGNAL -> Color(0xFFD97706)
        ReviewAwardKind.PERSONAL_GOAL -> Color(0xFF059669)
        ReviewAwardKind.MILESTONE_REWARD -> Color(0xFF059669)
    }
    val accentTint = when {
        isEInk -> if (baseAccent.luminance() > 0.62f) Color(0xFFB45309) else lerp(baseAccent, Color(0xFF0F172A), 0.25f)
        !isDark && baseAccent.luminance() > 0.58f -> lerp(baseAccent, Color(0xFF0F172A), 0.28f)
        else -> baseAccent
    }
    val isTopTier = award.rarityKey == "LEGENDARY" || award.rarityKey == "CUSTOM"
    val borderHighlight = if (isTopTier) goldColor else accentTint

    val iconRes = when (award.iconKey) {
        "fire" -> R.drawable.ic_fire
        "fire_perfect" -> R.drawable.ic_streak_perfect_active
        "target" -> R.drawable.ic_target
        "gift" -> R.drawable.ic_gift
        "sparkle" -> R.drawable.ic_sparkle
        "calendar" -> R.drawable.ic_calendar
        "plus" -> R.drawable.ic_add_circle
        "moon" -> R.drawable.ic_moon
        "sun" -> R.drawable.ic_star
        else -> R.drawable.ic_trophy
    }

    val cardShape = RoundedCornerShape(18.dp)

    // Surface draws the rounded border strictly along `cardShape` — zero corner clipping!
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("review_award_item_${award.id}"),
        shape = cardShape,
        color = cardBg,
        border = reviewCardBorder(highlightColor = borderHighlight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Circular Icon Medallion
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        if (isEInk) AppCard else accentTint.copy(alpha = if (isDark) 0.20f else 0.14f),
                        CircleShape
                    )
                    .border(
                        1.2.dp,
                        if (isEInk) Color(0xFF111115) else accentTint.copy(alpha = 0.48f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = if (isEInk) TextPrimary else accentTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Text info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = award.title,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    // Category Pill
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isEInk) AppCard else accentTint.copy(alpha = if (isDark) 0.18f else 0.12f),
                        border = BorderStroke(
                            0.8.dp,
                            if (isEInk) Color(0xFF111115) else accentTint.copy(alpha = 0.36f)
                        )
                    ) {
                        Text(
                            text = award.categoryLabel,
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isEInk) TextPrimary else accentTint,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = award.subtitle,
                    fontFamily = FrequencyBodyFontFamily,
                    fontSize = 12.5.sp,
                    color = textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp
                )

                val shortDate = formatReviewShortDate(award.unlockedDateStr, language)
                val reward = award.rewardText?.takeIf { it.isNotBlank() }
                if (reward != null || shortDate.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (reward != null) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_gift),
                                    contentDescription = null,
                                    tint = if (isEInk) TextPrimary else goldColor,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = reward,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isEInk) TextPrimary else goldColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }

                        if (shortDate.isNotBlank()) {
                            Text(
                                text = shortDate,
                                fontFamily = FrequencyBodyFontFamily,
                                fontSize = 11.sp,
                                color = textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
