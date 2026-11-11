package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages device-local homescreen widget preferences such as scaling/size.
 * Allows tablet and E-Ink users (like Boox Note Mini C) to adjust text and icon sizing
 * independently from their phone.
 */
object WidgetPreferences {
    private const val PREFS_NAME = "habits_settings"
    private const val KEY_WIDGET_SCALE = "widget_scale"

    const val SCALE_STANDARD = 1.0f
    const val SCALE_LARGE = 1.2f
    const val SCALE_EXTRA_LARGE = 1.4f

    private val _widgetScaleState = MutableStateFlow(SCALE_STANDARD)
    val widgetScaleState: StateFlow<Float> = _widgetScaleState.asStateFlow()

    private var isInitialized = false

    fun init(context: Context) {
        if (!isInitialized) {
            val prefs = getPrefs(context)
            val scale = prefs.getFloat(KEY_WIDGET_SCALE, SCALE_STANDARD)
            _widgetScaleState.value = scale
            isInitialized = true
        }
    }

    fun getWidgetScale(context: Context): Float {
        if (!isInitialized) {
            init(context)
        }
        return _widgetScaleState.value
    }

    fun setWidgetScale(context: Context, scale: Float) {
        val clamped = scale.coerceIn(1.0f, 1.5f)
        getPrefs(context).edit().putFloat(KEY_WIDGET_SCALE, clamped).commit()
        try {
            context.getSharedPreferences("habit_prefs", Context.MODE_PRIVATE)
                .edit()
                .putFloat(KEY_WIDGET_SCALE, clamped)
                .commit()
        } catch (_: Exception) {}

        _widgetScaleState.value = clamped
    }

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
}
