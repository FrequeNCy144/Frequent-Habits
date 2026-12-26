package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.SmartInsight
import com.example.SmartInsightIconType
import com.example.tr
import com.example.ui.theme.AppBg
import com.example.ui.theme.AppCard
import com.example.ui.theme.HabitCyan
import com.example.ui.theme.HabitGreen
import com.example.ui.theme.HabitOrange
import com.example.ui.theme.HabitRed
import com.example.ui.theme.HabitYellow
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.SecondaryViolet
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.frequent.habits.R
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
internal fun SwipeableInsightContainer(
    insightKey: String,
    isEInk: Boolean,
    onSwipedDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember(insightKey) { Animatable(0f) }
    var cardWidthPx by remember(insightKey) { mutableFloatStateOf(0f) }
    var isDismissed by remember(insightKey) { mutableStateOf(false) }
    val latestOnDismiss by rememberUpdatedState(onSwipedDismiss)

    val draggableState = rememberDraggableState { delta ->
        if (!isDismissed) {
            scope.launch {
                offsetX.snapTo(offsetX.value + delta)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { size ->
                cardWidthPx = size.width.toFloat()
            }
            .draggable(
                state = draggableState,
                orientation = Orientation.Horizontal,
                enabled = !isDismissed,
                onDragStopped = { velocity ->
                    if (isDismissed) return@draggable
                    val width = cardWidthPx.coerceAtLeast(320f)
                    val currentOffset = offsetX.value
                    val shouldDismiss = abs(currentOffset) > width * 0.28f ||
                        (abs(velocity) > 700f && abs(currentOffset) > width * 0.08f)

                    if (shouldDismiss) {
                        isDismissed = true
                        val direction = when {
                            abs(currentOffset) > 10f -> if (currentOffset >= 0f) 1f else -1f
                            velocity >= 0f -> 1f
                            else -> -1f
                        }
                        val target = direction * width * 1.15f
                        if (isEInk) {
                            offsetX.snapTo(target)
                        } else {
                            offsetX.animateTo(
                                targetValue = target,
                                animationSpec = tween(durationMillis = 160, easing = LinearOutSlowInEasing)
                            )
                        }
                        latestOnDismiss()
                    } else {
                        if (isEInk) {
                            offsetX.snapTo(0f)
                        } else {
                            offsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                    }
                }
            )
            .graphicsLayer {
                val tx = offsetX.value
                translationX = tx
                if (!isEInk && cardWidthPx > 0f) {
                    val fraction = (abs(tx) / (cardWidthPx * 0.9f)).coerceIn(0f, 1f)
                    alpha = 1f - fraction * 0.72f
                    rotationZ = (tx / cardWidthPx) * 4.5f
                }
            }
    ) {
        content()
    }
}

@Composable
internal fun PeekingStackCard(
    modifier: Modifier,
    accentColor: Color,
    isEInk: Boolean,
    isLightMode: Boolean,
    layerIndex: Int
) {
    val containerColor = when {
        isEInk -> AppBg
        isLightMode -> if (layerIndex == 1) AppCard else AppCard.copy(alpha = 0.92f)
        else -> if (layerIndex == 1) AppCard.copy(alpha = 0.84f) else AppCard.copy(alpha = 0.64f)
    }
    val borderColor = when {
        isEInk -> Color(0xFF111115).copy(alpha = if (layerIndex == 1) 0.7f else 0.45f)
        isLightMode -> accentColor.copy(alpha = if (layerIndex == 1) 0.24f else 0.14f)
        else -> accentColor.copy(alpha = if (layerIndex == 1) 0.26f else 0.15f)
    }
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .border(BorderStroke(1.dp, borderColor), shape)
    )
}

@Composable
internal fun SmartInsightFrontCard(
    insight: SmartInsight,
    language: String,
    iconPainter: Painter,
    iconColor: Color,
    isEInk: Boolean,
    isLightMode: Boolean,
    stackTotalCount: Int,
    isTopCard: Boolean,
    onCtaClick: (() -> Unit)?,
    onDismissClick: () -> Unit,
    cardTestTag: String = "smart_insight_card"
) {
    val remainingBehind = if (isTopCard) (stackTotalCount - 1).coerceAtLeast(0) else 0

    val borderColor = when {
        isEInk -> Color(0xFF111115)
        isLightMode -> iconColor.copy(alpha = 0.35f)
        else -> iconColor.copy(alpha = 0.34f)
    }
    val cardElevation = if (!isEInk && isLightMode && remainingBehind > 0) 2.dp else 0.dp
    val dismissLabel = tr(
        language,
        "Insight abhaken",
        "ინსაითის დასრულება",
        "完成此洞察",
        "Check off insight",
        "Valider cet aperçu"
    )

    val cardClickAction: (() -> Unit)? = if (onCtaClick != null) onCtaClick else null

    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = cardElevation),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(cardTestTag)
            .then(
                if (cardClickAction != null) {
                    Modifier.clickable { cardClickAction.invoke() }
                } else {
                    Modifier
                }
            )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 15.dp, end = 16.dp, bottom = 15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = if (isEInk) AppBg else iconColor.copy(alpha = 0.14f),
                            shape = CircleShape
                        )
                        .then(
                            if (isEInk) Modifier.border(1.dp, Color(0xFF111115), CircleShape) else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = iconPainter,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(
                            language,
                            "Smart Insight",
                            "ჭკვიანი ინსაითი",
                            "智能洞察",
                            "Smart Insight",
                            "Smart Insight"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = iconColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 36.dp)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val annotatedText = remember(insight.text) {
                        val parts = insight.text.split("**")
                        buildAnnotatedString {
                            parts.forEachIndexed { index, part ->
                                if (index % 2 == 1) {
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextPrimary)) {
                                        append(part)
                                    }
                                } else {
                                    append(part)
                                }
                            }
                        }
                    }

                    Text(
                        text = annotatedText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary.copy(alpha = 0.88f),
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(end = 12.dp)
                    )

                    if (insight.isCatchUpPrompt || insight.isReviewPrompt) {
                        Spacer(modifier = Modifier.height(6.dp))
                        val ctaText = if (insight.isCatchUpPrompt) {
                            tr(
                                language,
                                "Jetzt nachtragen →",
                                "ახლა შევსება →",
                                "立即补录 →",
                                "Catch up now →",
                                "Rattraper maintenant →"
                            )
                        } else {
                            tr(
                                language,
                                "Rückblick öffnen →",
                                "მიმოხილვის გახსნა →",
                                "打开回顾 →",
                                "Open review →",
                                "Ouvrir le bilan →"
                            )
                        }
                        Text(
                            text = ctaText,
                            style = MaterialTheme.typography.labelMedium,
                            color = iconColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .then(
                                    if (onCtaClick != null) {
                                        Modifier.clickable { onCtaClick.invoke() }
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(vertical = 2.dp, horizontal = 2.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.align(Alignment.TopEnd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .testTag(if (isTopCard) "smart_insight_dismiss_btn" else "smart_insight_dismiss_btn_${insight.id}")
                        .clickable(onClick = onDismissClick),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                if (isEInk) AppBg else iconColor.copy(alpha = if (isLightMode) 0.10f else 0.14f)
                            )
                            .border(
                                width = if (isEInk) 1.25.dp else 1.dp,
                                color = if (isEInk) Color(0xFF111115) else iconColor.copy(alpha = if (isLightMode) 0.45f else 0.42f),
                                shape = RoundedCornerShape(9.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = dismissLabel,
                            tint = if (isEInk) Color(0xFF111115) else iconColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

internal fun insightAccentColor(
    insight: SmartInsight,
    isEInk: Boolean,
    isLightMode: Boolean
): Color {
    if (isEInk) return Color(0xFF111115)
    val catchUpColor = if (isLightMode) Color(0xFFD97706) else HabitOrange
    return when (insight.iconType) {
        SmartInsightIconType.REVIEW -> PrimaryViolet
        SmartInsightIconType.COMPLETION -> SecondaryViolet
        SmartInsightIconType.BOLT -> PrimaryViolet
        SmartInsightIconType.TRENDING_UP -> SuccessGreen
        SmartInsightIconType.FIRE -> HabitOrange
        SmartInsightIconType.TARGET -> HabitCyan
        SmartInsightIconType.STAR -> if (isLightMode) Color(0xFFB45309) else HabitYellow
        SmartInsightIconType.SPARKLE -> PrimaryViolet
        SmartInsightIconType.LIGHTBULB -> catchUpColor
        SmartInsightIconType.TRENDING_DOWN -> HabitRed
        SmartInsightIconType.DATE_RANGE -> PrimaryViolet
        SmartInsightIconType.CHART -> SecondaryViolet
        SmartInsightIconType.ARROW_UP -> HabitGreen
        SmartInsightIconType.CATCH_UP -> catchUpColor
    }
}

@Composable
internal fun insightIconPainter(insight: SmartInsight): Painter = when (insight.iconType) {
    SmartInsightIconType.REVIEW -> painterResource(
        id = if (insight.reviewMonth != null) R.drawable.ic_timer else R.drawable.ic_sparkle
    )
    SmartInsightIconType.COMPLETION -> painterResource(id = R.drawable.ic_check_circle)
    SmartInsightIconType.BOLT -> painterResource(id = R.drawable.ic_bolt)
    SmartInsightIconType.TRENDING_UP -> painterResource(id = R.drawable.ic_trending_up)
    SmartInsightIconType.FIRE -> painterResource(id = R.drawable.ic_streak_habit_active)
    SmartInsightIconType.TARGET -> painterResource(id = R.drawable.ic_target)
    SmartInsightIconType.STAR -> painterResource(id = R.drawable.ic_star)
    SmartInsightIconType.SPARKLE -> painterResource(id = R.drawable.ic_sparkle)
    SmartInsightIconType.LIGHTBULB -> painterResource(id = R.drawable.ic_lightbulb)
    SmartInsightIconType.TRENDING_DOWN -> painterResource(id = R.drawable.ic_trending_down)
    SmartInsightIconType.DATE_RANGE -> painterResource(id = R.drawable.ic_calendar)
    SmartInsightIconType.CHART -> painterResource(id = R.drawable.ic_trending_up)
    SmartInsightIconType.ARROW_UP -> painterResource(id = R.drawable.ic_arrow_upward)
    SmartInsightIconType.CATCH_UP -> painterResource(id = R.drawable.ic_streak_habit_pending)
}
