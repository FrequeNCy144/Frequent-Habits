package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.sync.WebDavSyncManager
import com.example.ui.theme.ErrorRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PullToRefreshSyncContainer(
    isSyncing: Boolean,
    isEInk: Boolean,
    accentColor: Color,
    vibrationEnabled: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    indicatorTopOffset: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val thresholdDp = 72.dp
    val maxPullDp = 110.dp
    val restingDp = 60.dp

    val thresholdPx = with(density) { thresholdDp.toPx() }
    val maxPullPx = with(density) { maxPullDp.toPx() }
    val restingPx = with(density) { restingDp.toPx() }

    val pullOffset = remember { Animatable(0f) }
    var isUserPulling by remember { mutableStateOf(false) }
    var isManualRefreshActive by remember { mutableStateOf(false) }
    var isManualOffline by remember { mutableStateOf(false) }
    var hasTriggeredHaptic by remember { mutableStateOf(false) }
    var syncJustFinished by remember { mutableStateOf(false) }

    LaunchedEffect(isSyncing) {
        if (!isSyncing) {
            if (isManualRefreshActive) {
                syncJustFinished = true
                delay(800)
                syncJustFinished = false
                pullOffset.animateTo(0f, animationSpec = tween(280, easing = FastOutSlowInEasing))
                isManualRefreshActive = false
            }
            isUserPulling = false
        }
    }

    val nestedScrollConnection = remember(enabled, isSyncing, isEInk) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!enabled) return Offset.Zero
                if (available.y < 0f && pullOffset.value > 0f) {
                    val newOffset = (pullOffset.value + available.y).coerceAtLeast(0f)
                    val consumed = newOffset - pullOffset.value
                    scope.launch { pullOffset.snapTo(newOffset) }
                    return Offset(0f, consumed)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (!enabled) return Offset.Zero
                // Ignore fling momentum from fast list scrolling - require active finger touch drag
                if (source != NestedScrollSource.UserInput) return Offset.Zero

                if (available.y > 0f && !isManualRefreshActive) {
                    isUserPulling = true
                    val dampening = if (isEInk) 0.35f else 0.45f
                    val target = (pullOffset.value + available.y * dampening).coerceAtMost(maxPullPx)
                    scope.launch { pullOffset.snapTo(target) }

                    if (target >= thresholdPx && !hasTriggeredHaptic) {
                        hasTriggeredHaptic = true
                        if (vibrationEnabled) {
                            try { haptic.performHapticFeedback(HapticFeedbackType.LongPress) } catch (_: Exception) {}
                        }
                    } else if (target < thresholdPx && hasTriggeredHaptic) {
                        hasTriggeredHaptic = false
                    }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (pullOffset.value > 0f && !isManualRefreshActive) {
                    if (pullOffset.value >= thresholdPx) {
                        val isOnline = WebDavSyncManager.isNetworkAvailable(context)
                        if (!isOnline) {
                            isManualOffline = true
                            isManualRefreshActive = true
                            if (vibrationEnabled) {
                                try { haptic.performHapticFeedback(HapticFeedbackType.LongPress) } catch (_: Exception) {}
                            }
                            pullOffset.animateTo(restingPx, animationSpec = tween(200))
                            scope.launch {
                                delay(1200)
                                pullOffset.animateTo(0f, animationSpec = tween(280, easing = FastOutSlowInEasing))
                                isManualRefreshActive = false
                                isManualOffline = false
                                isUserPulling = false
                            }
                        } else {
                            isManualOffline = false
                            isManualRefreshActive = true
                            isUserPulling = true
                            pullOffset.animateTo(restingPx, animationSpec = tween(200))
                            onRefresh()
                        }
                    } else {
                        isUserPulling = false
                        pullOffset.animateTo(0f, animationSpec = tween(200))
                    }
                    hasTriggeredHaptic = false
                    return available
                }
                return Velocity.Zero
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection)
    ) {
        // Main content: only offset when the user manually pulls
        val contentYOffset = if (isEInk) 0.dp else with(density) { (pullOffset.value * 0.8f).toDp() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = contentYOffset)
        ) {
            content()
        }

        // Pull-to-refresh Indicator Badge: ONLY visible when actively pulling or completing manual refresh
        val showIndicator = (pullOffset.value > 4f) || isManualRefreshActive
        if (showIndicator) {
            val progress = (pullOffset.value / thresholdPx).coerceIn(0f, 1f)
            val indicatorTop = if (isEInk) {
                8.dp
            } else {
                with(density) { ((pullOffset.value * 0.8f) - 40f).coerceAtLeast(8f).toDp() }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = indicatorTopOffset + indicatorTop)
            ) {
                if (isEInk) {
                    EInkSyncIndicator(
                        isSyncing = isSyncing && isManualRefreshActive && !isManualOffline,
                        isFinished = syncJustFinished,
                        isOffline = isManualOffline,
                        progress = progress
                    )
                } else {
                    NormalSyncIndicator(
                        isSyncing = isSyncing && isManualRefreshActive && !isManualOffline,
                        isFinished = syncJustFinished,
                        isOffline = isManualOffline,
                        progress = progress,
                        accentColor = accentColor
                    )
                }
            }
        }
    }
}

@Composable
private fun NormalSyncIndicator(
    isSyncing: Boolean,
    isFinished: Boolean,
    isOffline: Boolean,
    progress: Float,
    accentColor: Color
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sync_rotate")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shadowElevation = 6.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isOffline) ErrorRed.copy(alpha = 0.5f) else accentColor.copy(alpha = 0.35f)),
        modifier = Modifier.wrapContentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            if (isOffline) {
                Icon(
                    imageVector = Icons.Default.CloudOff,
                    contentDescription = null,
                    tint = ErrorRed,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Offline (Flugmodus)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ErrorRed
                )
            } else if (isFinished) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Synchronisiert",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else if (isSyncing) {
                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier
                        .size(18.dp)
                        .rotate(rotation)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Synchronisiere...",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                val iconRotation = progress * 360f
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = if (progress >= 1f) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(18.dp)
                        .rotate(iconRotation)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (progress >= 1f) "Loslassen zum Sync" else "Ziehen zum Sync",
                    fontSize = 13.sp,
                    fontWeight = if (progress >= 1f) FontWeight.SemiBold else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/**
 * E-Ink Optimized Indicator:
 * High contrast, 1.5dp crisp border, discrete step updates, static page behind.
 */
@Composable
private fun EInkSyncIndicator(
    isSyncing: Boolean,
    isFinished: Boolean,
    isOffline: Boolean,
    progress: Float
) {
    var stepPhase by remember { mutableIntStateOf(0) }
    LaunchedEffect(isSyncing) {
        if (isSyncing) {
            while (true) {
                delay(600)
                stepPhase = (stepPhase + 1) % 4
            }
        }
    }

    val stepRotation = if (isSyncing) (stepPhase * 90f) else (progress * 180f)

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color.Black),
        shadowElevation = 0.dp,
        modifier = Modifier.wrapContentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        ) {
            if (isOffline) {
                Icon(
                    imageVector = Icons.Default.CloudOff,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "[ Offline (Flugmodus) ]",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            } else if (isFinished) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "[ Synchronisiert ]",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            } else if (isSyncing) {
                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier
                        .size(16.dp)
                        .rotate(stepRotation)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "[ Synchronisiere... ]",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier
                        .size(16.dp)
                        .rotate(stepRotation)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (progress >= 1f) "[ Loslassen zum Sync ]" else "[ Ziehen zum Sync ]",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        }
    }
}
