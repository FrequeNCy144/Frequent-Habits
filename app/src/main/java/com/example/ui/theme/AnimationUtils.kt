package com.example.ui.theme

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/**
 * CompositionLocal providing whether the app is currently in E-Ink mode.
 * When true, animations are disabled (0ms snap) and high-contrast borders are rendered.
 */
val LocalEInkMode = compositionLocalOf { false }

/**
 * Returns a 0ms snap() animation spec when E-Ink mode is active,
 * preventing ghosting and excessive screen refreshes on e-paper screens like Onyx Boox.
 */
@Composable
fun <T> einkAnimationSpec(standardDurationMs: Int = 250): AnimationSpec<T> {
    return if (LocalEInkMode.current) {
        snap(0)
    } else {
        tween(standardDurationMs)
    }
}

fun <T> einkAnimationSpec(isEInk: Boolean, standardDurationMs: Int = 250): AnimationSpec<T> {
    return if (isEInk) {
        snap(0)
    } else {
        tween(standardDurationMs)
    }
}

@Composable
fun rememberResumeAnimationTrigger(): Int {
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var trigger by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                trigger++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    return trigger
}
