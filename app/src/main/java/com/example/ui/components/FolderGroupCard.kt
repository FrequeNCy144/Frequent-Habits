package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.data.HabitUiItem
import com.example.tr
import com.example.ui.HabitIconMapping
import androidx.compose.ui.graphics.lerp
import com.example.ui.screens.today.FrequencyDisplayFontFamily
import com.example.ui.screens.today.TodayHabitRowItem
import com.example.ui.screens.today.rememberTodayFrequencyPalette
import com.example.ui.theme.*
import com.frequent.habits.R

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderGroupCard(
    folder: HabitFolder,
    containedHabits: List<HabitUiItem>,
    completedCount: Int,
    totalCount: Int,
    optionalCount: Int = 0,
    progressPercent: Float,
    language: String,
    displayedHabits: List<HabitUiItem>,
    justCompletedEvent: Pair<Int, Long>?,
    selectedDate: String,
    vibrationEnabled: Boolean,
    isReorderMode: Boolean,
    listState: LazyListState,
    coloredFolderCards: Boolean = true,
    onToggleCollapse: () -> Unit,
    onToggleFolderCompletion: () -> Unit,
    onEditFolder: () -> Unit,
    onMoveFolderUp: () -> Unit,
    onMoveFolderDown: () -> Unit,
    onToggleHabit: (habitId: Int, hasLog: Boolean) -> Unit,
    onManualAddValue: (habitId: Int) -> Unit,
    onAddQuantity: (habitId: Int, currentVal: Float, diff: Float) -> Unit,
    onHabitLongClick: (Habit) -> Unit,
    onCompleteGoal: (Habit) -> Unit,
    onMoveNestedHabitUp: (habitId: Int) -> Unit,
    onMoveNestedHabitDown: (habitId: Int) -> Unit,
    isPastDate: Boolean = false,
    pendingHabitCountInFolder: Int = 0,
    onPendingFolderClick: (() -> Unit)? = null,
    onPendingFlameClick: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val themeColor = HabitIconMapping.getColor(folder.color)
    val isCollapsed = folder.isCollapsed

    val hasAnyHabits = containedHabits.isNotEmpty()
    val isOnlyOptional = totalCount == 0 && optionalCount > 0
    val isEInk = LocalEInkMode.current
    val isLightMode = !isEInk && AppBg.red > 0.5f
    val palette = rememberTodayFrequencyPalette(PrimaryViolet)
    val pastPendingAmber = when {
        isLightMode || isEInk -> Color(0xFFD97706)
        else -> Color(0xFFFACC15)
    }
    val pendingOnSelectedDateCount = containedHabits.count { it.isPendingHighlight }
    val nonSwappedHabits = containedHabits.filter { !it.isSwappedOutDay }
    val isAllDone = completedCount == totalCount && totalCount > 0
    val isAllFailed = nonSwappedHabits.isNotEmpty() && nonSwappedHabits.all { it.isFailed }
    val isPartiallyDone = completedCount > 0 && !isAllDone
    val isPastPendingFolder = isPastDate && !isAllDone && !isAllFailed && !isOnlyOptional && totalCount > 0

    val targetBgColor = when {
        isEInk -> when {
            isAllDone -> lerp(Color.White, SuccessGreen, 0.08f)
            isAllFailed -> lerp(Color.White, FailedRed, 0.07f)
            coloredFolderCards -> lerp(Color.White, themeColor, if (!isCollapsed) 0.07f else 0.05f)
            else -> Color.White
        }
        coloredFolderCards -> when {
            isAllDone -> palette.successBg
            isAllFailed -> palette.failedBg
            !isCollapsed -> lerp(palette.cardBg, themeColor, if (isLightMode) 0.11f else 0.16f)
            else -> lerp(palette.cardBg, themeColor, if (isLightMode) 0.08f else 0.12f)
        }
        else -> when {
            isAllDone -> palette.successBg
            isAllFailed -> palette.failedBg
            else -> palette.cardBg
        }
    }

    val targetBorderColor = when {
        isEInk -> when {
            isAllDone -> SuccessGreen
            isAllFailed -> FailedRed
            coloredFolderCards -> themeColor
            else -> Color(0xFF111115)
        }
        coloredFolderCards -> when {
            isAllDone -> SuccessGreen.copy(alpha = 0.78f)
            isAllFailed -> FailedRed.copy(alpha = 0.78f)
            !isCollapsed -> themeColor.copy(alpha = 0.65f)
            isPartiallyDone -> themeColor.copy(alpha = 0.52f)
            else -> themeColor.copy(alpha = 0.36f)
        }
        else -> when {
            isAllDone -> SuccessGreen.copy(alpha = 0.78f)
            isAllFailed -> FailedRed.copy(alpha = 0.78f)
            !isCollapsed -> themeColor.copy(alpha = 0.48f)
            isPartiallyDone -> themeColor.copy(alpha = 0.34f)
            else -> palette.border
        }
    }

    val animatedBgColor by animateColorAsState(
        targetValue = targetBgColor,
        animationSpec = if (isEInk) snap() else tween(160),
        label = "folderBgColor"
    )
    val animatedBorderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = if (isEInk) snap() else tween(160),
        label = "folderBorderColor"
    )

    Card(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = animatedBgColor),
        border = BorderStroke(
            width = when {
                isEInk -> 1.6.dp
                !isCollapsed -> 1.25.dp
                else -> 1.dp
            },
            color = animatedBorderColor
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Folder Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = onToggleCollapse,
                        onLongClick = onEditFolder
                    )
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Icon (48dp circle matching habit icon container)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            if (coloredFolderCards) themeColor.copy(alpha = 0.28f) else themeColor.copy(alpha = 0.15f),
                            CircleShape
                        )
                        .border(
                            if (coloredFolderCards) 1.5.dp else 1.dp,
                            if (coloredFolderCards) themeColor else themeColor.copy(alpha = 0.5f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = HabitIconMapping.getIcon(folder.icon),
                        contentDescription = folder.name,
                        tint = themeColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Middle Info Column
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = folder.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!hasAnyHabits) {
                            Text(
                                text = if (pendingHabitCountInFolder > 0) {
                                    tr(language, "Heute frei", "დღეს თავისუფალი", "今日休息", "Off today", "Libre aujourd'hui")
                                } else {
                                    tr(language, "Keine Gewohnheiten", "ცარიელი", "无习惯", "No habits", "Aucune habitude")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary.copy(alpha = 0.7f)
                            )
                        } else if (isOnlyOptional) {
                            Canvas(modifier = Modifier.size(13.dp)) {
                                drawArc(
                                    color = TextSecondary.copy(alpha = 0.75f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(
                                        width = 1.6.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.5.dp.toPx(), 2.2.dp.toPx()), 0f)
                                    )
                                )
                            }
                            Text(
                                text = "$optionalCount " + tr(language, "optional", "არასავალდებულო", "可选", "optional", "optionnel"),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else if (totalCount == 0) {
                            val allSwappedOut = containedHabits.isNotEmpty() && containedHabits.all { it.isSwappedOutDay }
                            Text(
                                text = if (allSwappedOut) {
                                    tr(language, "Verschoben", "გადატანილი", "已调出", "Moved", "Déplacé")
                                } else {
                                    tr(language, "Pausiert", "დაპაუზებულია", "已暂停", "Paused", "En pause")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (allSwappedOut) TextSecondary else HabitOrange
                            )
                        } else {
                            Text(
                                text = "$completedCount/$totalCount",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                color = when {
                                    isAllDone -> SuccessGreen
                                    isAllFailed -> FailedRed
                                    isPartiallyDone -> themeColor
                                    else -> TextSecondary
                                }
                            )
                        }

                        if (isPastDate && pendingOnSelectedDateCount > 0 && !isAllDone) {
                            FolderPendingCatchUpBadge(
                                folderId = folder.id,
                                pendingCount = pendingOnSelectedDateCount,
                                amberTint = pastPendingAmber,
                                isLightMode = isLightMode,
                                language = language,
                                onClick = onPendingFolderClick
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Right side: Expand/Collapse Arrow + Status Checkbox / Reorder Controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isReorderMode) {
                        // Move Up Button matching HabitRowReorderControls
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PrimaryViolet.copy(alpha = 0.12f))
                                .border(1.dp, PrimaryViolet.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                .clickable { onMoveFolderUp() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowUp,
                                contentDescription = "Move Up",
                                tint = PrimaryViolet,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // Move Down Button matching HabitRowReorderControls
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PrimaryViolet.copy(alpha = 0.12f))
                                .border(1.dp, PrimaryViolet.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                .clickable { onMoveFolderDown() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Move Down",
                                tint = PrimaryViolet,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    } else {
                        // Chevron Expand/Collapse button with smooth rotation
                        val chevronRotation by animateFloatAsState(
                            targetValue = if (isCollapsed) 0f else 180f,
                            animationSpec = if (isEInk) snap() else tween(220, easing = FastOutSlowInEasing),
                            label = "folderChevronRotation"
                        )
                        IconButton(
                            onClick = onToggleCollapse,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isCollapsed) "Expand" else "Collapse",
                                tint = TextSecondary,
                                modifier = Modifier
                                    .size(24.dp)
                                    .graphicsLayer { rotationZ = chevronRotation }
                            )
                        }

                        // Checkbox matching habit row checkbox
                        val isEmptyFolder = !hasAnyHabits
                        val checkboxScale by animateFloatAsState(
                            targetValue = if (!isEmptyFolder && (isAllDone || isAllFailed)) 1.05f else 1.0f,
                            animationSpec = if (isEInk) snap() else tween(100),
                            label = "checkboxScale"
                        )

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .graphicsLayer {
                                    scaleX = checkboxScale
                                    scaleY = checkboxScale
                                }
                                .drawBehind {
                                    if (!isEmptyFolder && !isAllDone && !isAllFailed && totalCount > 0 && progressPercent > 0f) {
                                        val strokeWidthPx = 3.dp.toPx()
                                        val inset = strokeWidthPx / 2f
                                        val arcSize = Size(size.width - strokeWidthPx, size.height - strokeWidthPx)

                                        // Track ring
                                        drawArc(
                                            color = themeColor.copy(alpha = 0.25f),
                                            startAngle = 0f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            topLeft = Offset(inset, inset),
                                            size = arcSize,
                                            style = Stroke(width = strokeWidthPx)
                                        )

                                        // Progress arc
                                        drawArc(
                                            color = themeColor,
                                            startAngle = -90f,
                                            sweepAngle = 360f * progressPercent.coerceIn(0f, 1f),
                                            useCenter = false,
                                            topLeft = Offset(inset, inset),
                                            size = arcSize,
                                            style = Stroke(
                                                width = strokeWidthPx,
                                                cap = StrokeCap.Round
                                            )
                                        )
                                    } else if (isOnlyOptional) {
                                        val strokeWidthPx = 2.dp.toPx()
                                        val inset = strokeWidthPx / 2f
                                        drawArc(
                                            color = TextSecondary.copy(alpha = 0.65f),
                                            startAngle = 0f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            topLeft = Offset(inset, inset),
                                            size = Size(size.width - strokeWidthPx, size.height - strokeWidthPx),
                                            style = Stroke(
                                                width = strokeWidthPx,
                                                cap = StrokeCap.Round,
                                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)
                                            )
                                        )
                                    }
                                }
                                .background(
                                    when {
                                        isEmptyFolder -> Color.Transparent
                                        isAllDone -> SuccessGreen
                                        isAllFailed -> FailedRed
                                        isPartiallyDone -> themeColor.copy(alpha = 0.12f)
                                        isPastPendingFolder -> pastPendingAmber.copy(alpha = 0.14f)
                                        else -> Color.Transparent
                                    },
                                    CircleShape
                                )
                                .border(
                                    width = if (isEmptyFolder) 1.5.dp else 2.dp,
                                    color = when {
                                        isEmptyFolder -> TextSecondary.copy(alpha = 0.22f)
                                        isAllDone -> SuccessGreen
                                        isAllFailed -> FailedRed
                                        isOnlyOptional -> Color.Transparent
                                        isPastPendingFolder -> pastPendingAmber
                                        else -> TextSecondary.copy(alpha = 0.45f)
                                    },
                                    shape = CircleShape
                                )
                                .clickable(
                                    enabled = !isEmptyFolder,
                                    onClick = { onToggleFolderCompletion() }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isEmptyFolder) {
                                // Subtly grayed-out dash to visually clarify that this empty folder is inactive
                                Text(
                                    text = "—",
                                    color = TextSecondary.copy(alpha = 0.35f),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else if (isAllDone) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "All habits completed",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else if (isAllFailed) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "All habits failed",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Contained Nested Habits (animated expand/collapse)
            AnimatedVisibility(
                visible = !isCollapsed,
                enter = if (isEInk) {
                    EnterTransition.None
                } else {
                    expandVertically(
                        animationSpec = tween(240, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(180))
                },
                exit = if (isEInk) {
                    ExitTransition.None
                } else {
                    shrinkVertically(
                        animationSpec = tween(200, easing = FastOutSlowInEasing)
                    ) + fadeOut(animationSpec = tween(140))
                }
            ) {
                if (containedHabits.isNotEmpty()) {
                    // Subtle nesting container inside the folder card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 10.dp, bottom = 10.dp)
                            .background(
                                color = if (isEInk) Color.White else palette.canvasBg.copy(alpha = if (isLightMode) 0.65f else 0.55f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .border(
                                width = if (isEInk) 1.dp else 0.85.dp,
                                color = if (coloredFolderCards) {
                                    themeColor.copy(alpha = if (isEInk) 0.6f else 0.24f)
                                } else {
                                    palette.borderSubtle
                                },
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            containedHabits.forEach { habitUiItem ->
                                key(habitUiItem.habit.id) {
                                    TodayHabitRowItem(
                                        uiItem = habitUiItem,
                                        displayedHabits = displayedHabits,
                                        justCompletedEvent = justCompletedEvent,
                                        isNested = false,
                                        isReorderMode = isReorderMode,
                                        isBeingDragged = false,
                                        dragTranslationY = 0f,
                                        listState = listState,
                                        selectedDate = selectedDate,
                                        language = language,
                                        vibrationEnabled = vibrationEnabled,
                                        onToggle = onToggleHabit,
                                        onManualAddValue = onManualAddValue,
                                        onAddQuantity = onAddQuantity,
                                        onLongClick = onHabitLongClick,
                                        onCompleteGoal = onCompleteGoal,
                                        onMoveUp = { onMoveNestedHabitUp(habitUiItem.habit.id) },
                                        onMoveDown = { onMoveNestedHabitDown(habitUiItem.habit.id) },
                                        isPastDate = isPastDate,
                                        onPendingFlameClick = onPendingFlameClick
                                    )
                                }
                            }
                        }
                    }
                } else {
                    FolderEmptyBodyCard(
                        themeColor = themeColor,
                        coloredFolderCards = coloredFolderCards,
                        language = language
                    )
                }
            }
        }
    }
}
