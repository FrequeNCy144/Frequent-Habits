package com.example.ui.screens.today

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.sp
import com.example.data.PerfectDaysStats
import com.example.ui.components.DecemberHollyCorner
import com.example.ui.components.StreakFlameIcon
import com.example.ui.theme.*
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TodayProgressSummaryCard(
    selectedDate: String,
    todayDateString: String,
    todayProgressTuple: Pair<Int, Int>,
    perfectDaysStats: PerfectDaysStats,
    progressGlowColor: Color,
    language: String,
    accentColor: Color = PrimaryViolet,
    onStreakChipClick: (() -> Unit)? = null,
    showDecemberDecor: Boolean = false,
    onClick: () -> Unit
) {
    val (completed, total) = todayProgressTuple
    val fraction = remember(todayProgressTuple) {
        if (total > 0) completed.toFloat() / total else 0f
    }
    val progressText = remember(completed, total) { "$completed/$total" }
    var hasAnimatedTodayProgress by rememberSaveable { mutableStateOf(false) }
    val animFraction = remember { Animatable(if (hasAnimatedTodayProgress) fraction else 0f) }
    val wavePulse = remember { Animatable(0f) }
    var previousFraction by remember { mutableStateOf(fraction) }

    LaunchedEffect(fraction) {
        val increased = fraction > previousFraction + 0.001f
        previousFraction = fraction
        if (!hasAnimatedTodayProgress) {
            hasAnimatedTodayProgress = true
            launch {
                wavePulse.snapTo(0.7f)
                wavePulse.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
                )
            }
            animFraction.animateTo(
                targetValue = fraction,
                animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
            )
        } else {
            if (increased) {
                launch {
                    wavePulse.snapTo(1f)
                    wavePulse.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
                    )
                }
            }
            val hittingFull = increased && fraction >= 1.0f && total > 0
            animFraction.animateTo(
                targetValue = fraction,
                animationSpec = if (hittingFull) {
                    // Snappy momentum curve so the bar hits the right edge crisply before handing off energy
                    tween(durationMillis = 420, easing = CubicBezierEasing(0.24f, 0.04f, 0.14f, 1.0f))
                } else {
                    tween(durationMillis = 480, easing = FastOutSlowInEasing)
                }
            )
        }
    }

    val isAllDone = fraction >= 1.0f && total > 0
    val isEInk = LocalEInkMode.current
    val animatedFraction = animFraction.value
    val impactRecoil = remember { Animatable(0f) }
    val energyAnim = remember { Animatable(0f) }
    val streakScale = remember { Animatable(1f) }
    val flameScale = remember { Animatable(1f) }
    val chipFlash = remember { Animatable(0f) }
    val chipNudgeX = remember { Animatable(0f) }
    val cardPopScale = remember { Animatable(1f) }
    var streakBeforeCompletion by remember(selectedDate) { mutableStateOf(perfectDaysStats.currentStreak) }
    var displayedStreak by remember(selectedDate) { mutableStateOf(perfectDaysStats.currentStreak) }
    var hasAnimatedStreak by rememberSaveable(selectedDate) { mutableStateOf(fraction >= 1f && total > 0) }
    val latestCurrentStreak by rememberUpdatedState(perfectDaysStats.currentStreak)

    val parentCoordinatesHolder = remember { object { var coords: LayoutCoordinates? = null } }
    var progressBarPos by remember { mutableStateOf<Pair<Offset, Size>?>(null) }
    var streakChipPos by remember { mutableStateOf<Pair<Offset, Size>?>(null) }

    LaunchedEffect(perfectDaysStats.currentStreak, isAllDone, hasAnimatedStreak, isEInk) {
        if (!isAllDone) {
            streakBeforeCompletion = perfectDaysStats.currentStreak
            displayedStreak = perfectDaysStats.currentStreak
        } else if (hasAnimatedStreak || isEInk) {
            displayedStreak = perfectDaysStats.currentStreak
        } else {
            // Keep pre-completion streak steady until the direct energy arc hits the chip
            displayedStreak = streakBeforeCompletion
        }
    }

    LaunchedEffect(isAllDone, selectedDate, isEInk) {
        if (isAllDone) {
            if (isEInk) {
                hasAnimatedStreak = true
                displayedStreak = latestCurrentStreak
                return@LaunchedEffect
            }
            if (!hasAnimatedStreak) {
                // Trigger the exact millisecond the animated bar visually touches the right wall (zero delay!)
                snapshotFlow { animFraction.value }.first { it >= 0.985f }

                impactRecoil.snapTo(0f)
                energyAnim.snapTo(0f)
                chipFlash.snapTo(0f)
                chipNudgeX.snapTo(0f)

                // Direct kinetic discharge straight from bar's right tip -> streak chip
                launch {
                    energyAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 760, easing = LinearEasing)
                    )
                    energyAnim.snapTo(0f)
                }

                // Right-edge contact bloom + harmonic rebound wave rippling backward through the full bar
                launch {
                    impactRecoil.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
                    )
                    impactRecoil.snapTo(0f)
                }

                // Exact docking impact (energyVal ≈ 0.18 -> ~138ms): chip catches momentum & streak rolls up
                launch {
                    kotlinx.coroutines.delay(138)
                    displayedStreak = latestCurrentStreak
                    hasAnimatedStreak = true

                    launch {
                        cardPopScale.animateTo(
                            targetValue = 1.014f,
                            animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
                        )
                        cardPopScale.animateTo(
                            targetValue = 1.0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                    launch {
                        chipFlash.snapTo(0.48f)
                        chipFlash.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 440, easing = FastOutSlowInEasing)
                        )
                    }
                    // Subtle rightward kinetic nudge when the beam lands from the left
                    launch {
                        chipNudgeX.animateTo(
                            targetValue = 2.6f,
                            animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing)
                        )
                        chipNudgeX.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                    launch {
                        streakScale.snapTo(1.0f)
                        streakScale.animateTo(
                            targetValue = 1.14f,
                            animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
                        )
                        streakScale.animateTo(
                            targetValue = 1.0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                    launch {
                        flameScale.snapTo(1.0f)
                        flameScale.animateTo(
                            targetValue = 1.28f,
                            animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
                        )
                        flameScale.animateTo(
                            targetValue = 1.0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        )
                    }
                }
            }
        } else {
            hasAnimatedStreak = false
            impactRecoil.snapTo(0f)
            energyAnim.snapTo(0f)
            chipFlash.snapTo(0f)
            chipNudgeX.snapTo(0f)
            streakScale.snapTo(1.0f)
            flameScale.snapTo(1.0f)
            cardPopScale.snapTo(1.0f)
        }
    }

    val isDark = com.example.LocalDarkMode.current
    val palette = rememberTodayFrequencyPalette(accentColor)

    val glowTargetColor = if (isAllDone) SuccessGreen else accentColor
    val animatedGlowColor by animateColorAsState(
        targetValue = glowTargetColor,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "progressCardGlow"
    )

    val cardBgColor by animateColorAsState(
        targetValue = when {
            isEInk -> Color.White
            isAllDone && isDark -> lerp(palette.cardBg, SuccessGreen, 0.20f)
            isAllDone -> lerp(Color.White, SuccessGreen, 0.10f)
            else -> palette.cardBg
        },
        animationSpec = tween(durationMillis = 480),
        label = "progressCardBg"
    )

    val showDecor = showDecemberDecor && !isEInk
    val cardTopPad = 6.dp
    val cardShape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = cardTopPad, bottom = 6.dp)
                .scale(if (isEInk) 1f else cardPopScale.value)
                .frequencyGlowingBorder(
                    glowColor = animatedGlowColor,
                    cornerRadius = 22.dp,
                    borderWidth = if (isAllDone) 2.3.dp else 1.9.dp,
                    boosted = isAllDone,
                    isDark = isDark
                )
                .clip(cardShape)
                .background(cardBgColor)
                .combinedClickable(
                    onClick = { onClick() },
                    onLongClick = { onClick() }
                )
                .testTag("today_progress_card")
        ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { parentCoordinatesHolder.coords = it }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val trackBackground = palette.elevatedBg
                    val trackBorder = if (isEInk) Color(0xFF111115) else palette.borderSubtle
                    val displayFraction = if (isEInk) fraction else animatedFraction
                    val activeFillColor by animateColorAsState(
                        targetValue = when {
                            isAllDone -> if (!isDark) Color(0xFF22C55E) else SuccessGreen
                            else -> accentColor
                        },
                        animationSpec = if (isEInk) snap() else tween(durationMillis = 480, easing = FastOutSlowInEasing),
                        label = "progressSolidFillColor"
                    )

                    val pulseVal = if (isEInk) 0f else wavePulse.value
                    val recoilVal = if (isEInk) 0f else impactRecoil.value
                    val progressTextColor = when {
                        isEInk && displayFraction >= 0.55f -> if (activeFillColor.luminance() > 0.58f) Color.Black else Color.White
                        isEInk -> Color(0xFF000000)
                        !isDark && displayFraction < 0.45f -> Color(0xFF0F172A)
                        else -> Color.White
                    }
                    val progressTextShadow = if (!isEInk && (isDark || displayFraction >= 0.45f)) {
                        Shadow(
                            color = Color.Black.copy(alpha = 0.34f),
                            offset = Offset(0f, 1f),
                            blurRadius = 6f
                        )
                    } else null

                    // Progress Bar: single solid flat color with 4 independent intertwined harmonic waves
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .onGloballyPositioned { coords ->
                                val pCoords = parentCoordinatesHolder.coords
                                if (pCoords != null && pCoords.isAttached && coords.isAttached) {
                                    val newPair = pCoords.localPositionOf(coords, Offset.Zero) to coords.size.toSize()
                                    if (progressBarPos != newPair) {
                                        progressBarPos = newPair
                                    }
                                }
                            }
                            .clip(RoundedCornerShape(17.dp))
                            .background(trackBackground)
                            .border(if (isEInk) 1.4.dp else 0.9.dp, trackBorder, RoundedCornerShape(17.dp)),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (displayFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(displayFraction.coerceIn(0f, 1f))
                                    .clip(RoundedCornerShape(17.dp))
                                    .background(activeFillColor)
                            ) {
                                TodayProgressWaveCanvas(
                                    displayFraction = displayFraction,
                                    isAllDone = isAllDone,
                                    pulseVal = pulseVal,
                                    impactRecoil = recoilVal,
                                    isEInk = isEInk
                                )
                            }
                        }

                        // Clean vertical odometer transition when daily progress count changes
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            val percentInt = (fraction * 100).toInt()
                            if (isEInk) {
                                Text(
                                    text = "$progressText  ·  $percentInt%",
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 13.sp,
                                    letterSpacing = 0.3.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = progressTextColor
                                )
                            } else {
                                AnimatedContent(
                                    targetState = Triple(completed, total, percentInt),
                                    transitionSpec = {
                                        val movingUp = targetState.first >= initialState.first
                                        val slideIn = slideInVertically(
                                            animationSpec = tween(240, easing = FastOutSlowInEasing)
                                        ) { h -> if (movingUp) h / 2 else -h / 2 } + fadeIn(tween(200))
                                        val slideOut = slideOutVertically(
                                            animationSpec = tween(200, easing = FastOutSlowInEasing)
                                        ) { h -> if (movingUp) -h / 2 else h / 2 } + fadeOut(tween(160))
                                        slideIn.togetherWith(slideOut)
                                    },
                                    label = "progressLabelOdometer"
                                ) { (c, t, pct) ->
                                    Text(
                                        text = "$c/$t  ·  $pct%",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = FrequencyDisplayFontFamily,
                                            fontSize = 13.sp,
                                            letterSpacing = 0.3.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = progressTextColor,
                                            shadow = progressTextShadow
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Perfect Days Streak Counter Chip with warm lock-in flash & clean odometer roll
                    val hasPendingPastDays = perfectDaysStats.hasPendingPastDays
                    val flashVal = if (isEInk) 0f else chipFlash.value
                    val baseChipBg = when {
                        isEInk && (displayedStreak >= 1 || hasPendingPastDays) -> lerp(Color.White, HabitStreakFlame, 0.08f)
                        isEInk -> Color.White
                        displayedStreak >= 1 || hasPendingPastDays ->
                            lerp(palette.elevatedBg, HabitStreakFlame, if (isDark) 0.12f else 0.08f)
                        else -> palette.elevatedBg
                    }
                    val chipBgWithFlash = if (flashVal > 0.005f) {
                        lerp(baseChipBg, HabitStreakFlame, (flashVal * 0.72f).coerceIn(0f, 1f))
                    } else {
                        baseChipBg
                    }
                    val chipBorderColor = when {
                        flashVal > 0.02f -> lerp(HabitStreakFlame, Color(0xFFFF8C42), (flashVal * 1.3f).coerceIn(0f, 1f))
                        hasPendingPastDays -> HabitStreakFlame.copy(alpha = if (isEInk) 0.95f else 0.85f)
                        displayedStreak >= 1 -> HabitStreakFlame.copy(alpha = if (isEInk) 0.85f else 0.65f)
                        isEInk -> Color(0xFF111115)
                        else -> palette.borderSubtle
                    }

                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .onGloballyPositioned { coords ->
                                val pCoords = parentCoordinatesHolder.coords
                                if (pCoords != null && pCoords.isAttached && coords.isAttached) {
                                    val newPair = pCoords.localPositionOf(coords, Offset.Zero) to coords.size.toSize()
                                    if (streakChipPos != newPair) {
                                        streakChipPos = newPair
                                    }
                                }
                            }
                            .graphicsLayer {
                                if (!isEInk) {
                                    translationX = chipNudgeX.value * density
                                    scaleX = streakScale.value
                                    scaleY = streakScale.value
                                }
                            }
                            .clip(RoundedCornerShape(13.dp))
                            .background(chipBgWithFlash)
                            .border(
                                width = if (displayedStreak >= 1 || hasPendingPastDays || flashVal > 0.02f) 1.25.dp else 0.9.dp,
                                color = chipBorderColor,
                                shape = RoundedCornerShape(13.dp)
                            )
                            .then(
                                if (hasPendingPastDays && onStreakChipClick != null) {
                                    Modifier.clickable(onClick = onStreakChipClick)
                                } else Modifier
                            )
                            .padding(horizontal = 10.dp)
                            .testTag("today_perfect_streak_chip"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            StreakFlameIcon(
                                streak = displayedStreak,
                                hasPendingPastDays = hasPendingPastDays,
                                isPerfectDay = true,
                                contentDescription = "Perfect Days Streak",
                                size = 18.dp,
                                modifier = Modifier.scale(if (isEInk) 1f else flameScale.value)
                            )
                            if (isEInk) {
                                Text(
                                    text = "${displayedStreak}d",
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            } else {
                                AnimatedContent(
                                    targetState = displayedStreak,
                                    transitionSpec = {
                                        val rising = targetState >= initialState
                                        val enter = slideInVertically(
                                            animationSpec = tween(280, easing = FastOutSlowInEasing)
                                        ) { h -> if (rising) h else -h } + fadeIn(tween(220))
                                        val exit = slideOutVertically(
                                            animationSpec = tween(220, easing = FastOutSlowInEasing)
                                        ) { h -> if (rising) -h else h } + fadeOut(tween(160))
                                        enter.togetherWith(exit)
                                    },
                                    label = "streakOdometer"
                                ) { value ->
                                    Text(
                                        text = "${value}d",
                                        fontFamily = FrequencyDisplayFontFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Harmonic Frequency Resonance Transfer Overlay (Progress Bar -> Streak Chip)
            TodayProgressEnergyOverlay(
                energyVal = energyAnim.value,
                progressBarPos = progressBarPos,
                streakChipPos = streakChipPos,
                accentColor = accentColor,
                isEInk = isEInk,
                modifier = Modifier.matchParentSize()
            )
        }
        }
        if (showDecor) {
            DecemberHollyCorner(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-2).dp, y = (-4).dp)
            )
        }
    }
}
