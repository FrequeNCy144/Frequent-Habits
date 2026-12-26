package com.example.ui.screens.today

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.screens.profile.BoldPlusIcon
import com.example.ui.screens.profile.ZettelMitStiftIcon
import com.example.ui.theme.FrequencyIconButton
import com.example.ui.theme.FrequencyShapes
import com.example.ui.theme.LocalEInkMode
import com.example.ui.theme.TextPrimary
import com.frequent.habits.R

@Composable
fun TodayHeader(
    formattedDisplayDate: String,
    hasDailyNote: Boolean,
    accentColor: Color,
    language: String,
    onOpenDailyNote: () -> Unit,
    onTitleClick: () -> Unit,
    onAddHabit: () -> Unit,
    onAddFolder: () -> Unit = {},
    isExpanded: Boolean = false,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onMenuBoundsChanged: ((Rect?) -> Unit)? = null,
    isMonthExpanded: Boolean = false,
    onToggleMonth: () -> Unit = {},
    onDismissMonth: () -> Unit = {},
    onHeaderBottomChanged: ((Float) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var internalExpanded by remember { mutableStateOf(false) }
    val expanded = if (onExpandedChange != null) isExpanded else internalExpanded
    val setExpanded: (Boolean) -> Unit = { newExp ->
        if (onExpandedChange != null) {
            onExpandedChange(newExp)
        } else {
            internalExpanded = newExp
        }
    }

    BackHandler(enabled = expanded) {
        setExpanded(false)
    }

    val isEInk = LocalEInkMode.current
    val palette = rememberTodayFrequencyPalette(accentColor)

    val rotationAngle by animateFloatAsState(
        targetValue = if (expanded) 45f else 0f,
        animationSpec = if (isEInk) snap() else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "plus_rotation"
    )

    val crossIconColor by animateColorAsState(
        targetValue = if (expanded) Color(0xFFEF4444) else accentColor,
        animationSpec = if (isEInk) snap() else tween(220),
        label = "cross_icon_color"
    )

    val centerTitleAlpha by animateFloatAsState(
        targetValue = if (expanded) 0f else 1f,
        animationSpec = if (isEInk) snap() else tween(180),
        label = "center_title_alpha"
    )

    val menuBorderColor by animateColorAsState(
        targetValue = if (expanded) accentColor.copy(alpha = if (isEInk) 0.9f else 0.72f) else palette.border,
        animationSpec = if (isEInk) snap() else tween(200),
        label = "menu_border_color"
    )

    val menuShadowElevation by animateDpAsState(
        targetValue = if (expanded && !isEInk) 10.dp else 0.dp,
        animationSpec = if (isEInk) snap() else tween(200),
        label = "menu_shadow_elevation"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .defaultMinSize(minHeight = 46.dp)
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    onHeaderBottomChanged?.invoke(coords.boundsInRoot().bottom)
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (expanded) setExpanded(false)
            }
    ) {
        // Top Left: Daily Note Button matching FrequencyIconButton styling across tabs
        Box(modifier = Modifier.align(Alignment.CenterStart)) {
            FrequencyIconButton(
                onClick = {
                    if (expanded) setExpanded(false)
                    if (isMonthExpanded) onDismissMonth()
                    onOpenDailyNote()
                },
                accentColor = accentColor,
                isHighlighted = hasDailyNote,
                testTag = "btn_daily_note"
            ) { _ ->
                ZettelMitStiftIcon(
                    modifier = Modifier.size(20.dp),
                    color = palette.accentLuminous
                )
                if (hasDailyNote) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 6.dp, end = 6.dp)
                            .size(6.dp)
                            .background(palette.accentLuminous, CircleShape)
                    )
                }
            }
        }

        // Center Title: Clean Date Header matching FrequencySubpageHeader main tab typography & height
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 54.dp)
                .graphicsLayer { alpha = centerTitleAlpha },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = formattedDisplayDate,
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 27.sp,
                lineHeight = 32.sp,
                letterSpacing = (-0.5).sp,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (expanded) setExpanded(false)
                        onTitleClick()
                    }
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .width(26.dp)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(
                        if (isEInk) {
                            androidx.compose.ui.graphics.SolidColor(palette.accentLuminous)
                        } else {
                            androidx.compose.ui.graphics.Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    palette.accentLuminous.copy(alpha = 0.85f),
                                    Color.Transparent
                                )
                            )
                        }
                    )
            )
        }

        // Top Right: Single expanding pill container whose border stays closed while extending leftward
        Surface(
            shape = FrequencyShapes.ControlShape,
            color = if (isEInk) palette.cardBg else palette.elevatedBg,
            border = BorderStroke(
                width = if (isEInk) 1.5.dp else 1.dp,
                color = menuBorderColor
            ),
            shadowElevation = menuShadowElevation,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .height(44.dp)
                .onGloballyPositioned { coords ->
                    if (coords.isAttached) {
                        onMenuBoundsChanged?.invoke(coords.boundsInRoot())
                    }
                }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                AnimatedVisibility(
                    visible = expanded,
                    enter = if (isEInk) {
                        EnterTransition.None
                    } else {
                        expandHorizontally(
                            expandFrom = Alignment.End,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) + fadeIn(animationSpec = tween(durationMillis = 180, delayMillis = 40))
                    },
                    exit = if (isEInk) {
                        ExitTransition.None
                    } else {
                        shrinkHorizontally(
                            shrinkTowards = Alignment.End,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) + fadeOut(animationSpec = tween(durationMillis = 120))
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxHeight(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Option 1: Neuer Ordner
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    setExpanded(false)
                                    onAddFolder()
                                }
                                .padding(horizontal = 10.dp)
                                .testTag("menu_item_add_folder")
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_folder),
                                contentDescription = null,
                                tint = palette.accentLuminous,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = tr(language, "Ordner", "საქაღალდე", "文件夹", "Folder", "Dossier"),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        // Subtle Divider between Ordner and Gewohnheit
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(18.dp)
                                .background(palette.borderSubtle)
                        )

                        // Option 2: Neue Gewohnheit
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    setExpanded(false)
                                    onAddHabit()
                                }
                                .padding(horizontal = 10.dp)
                                .testTag("menu_item_add_habit")
                        ) {
                            BoldPlusIcon(
                                modifier = Modifier.size(13.dp),
                                color = palette.accentLuminous
                            )
                            Text(
                                text = tr(language, "Gewohnheit", "ჩვევა", "新习惯", "Habit", "Habitude"),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        // Subtle Divider before close cross
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(18.dp)
                                .background(palette.borderSubtle)
                        )
                    }
                }

                // Morphing Action: The Plus Icon rotating into red Cross '✕' (NO separate border, fixed position!)
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            if (isMonthExpanded) onDismissMonth()
                            setExpanded(!expanded)
                        }
                        .testTag("btn_add_habit"),
                    contentAlignment = Alignment.Center
                ) {
                    BoldPlusIcon(
                        modifier = Modifier
                            .size(17.dp)
                            .graphicsLayer { rotationZ = rotationAngle },
                        color = if (expanded) crossIconColor else palette.accentLuminous
                    )
                }
            }
        }
    }
}
