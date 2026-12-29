package com.example.widget

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

enum class WidgetThemeOverride(val key: String) {
    FOLLOW_APP("FOLLOW_APP"),
    DARK("DARK"),
    LIGHT("LIGHT"),
    SYSTEM("SYSTEM"),
    E_INK("E_INK");

    companion object {
        fun fromKey(raw: String?): WidgetThemeOverride =
            entries.firstOrNull { it.key == raw } ?: FOLLOW_APP
    }
}

enum class WidgetSortOverride(val key: String) {
    FOLLOW_APP("FOLLOW_APP"),
    ON("ON"),
    OFF("OFF");

    companion object {
        fun fromKey(raw: String?): WidgetSortOverride =
            entries.firstOrNull { it.key == raw } ?: FOLLOW_APP
    }
}

/** Habit statuses that a single widget can hide from its list. */
enum class WidgetHiddenStatus(val key: String) {
    COMPLETED("COMPLETED"),
    FAILED("FAILED"),
    PAUSED("PAUSED");

    companion object {
        fun fromKeys(raw: String?): Set<WidgetHiddenStatus> {
            val keys = raw.orEmpty().split(",")
            return entries.filter { it.key in keys }.toSet()
        }

        fun toKeys(statuses: Set<WidgetHiddenStatus>): String =
            entries.filter { it in statuses }.joinToString(",") { it.key }
    }
}

data class WidgetInstanceConfig(
    val widgetId: Int,
    val themeMode: WidgetThemeOverride = WidgetThemeOverride.FOLLOW_APP,
    val opacity: Float? = null,
    val sortCompletedToBottom: WidgetSortOverride = WidgetSortOverride.FOLLOW_APP,
    val hiddenStatuses: Set<WidgetHiddenStatus> = emptySet()
)

object WidgetConfigPreferences {

    private const val PREFS_SETTINGS = "habits_settings"
    private const val PREFS_APP = "habit_app_prefs"
    private const val KEY_PREFIX_THEME = "widget_cfg_theme_"
    private const val KEY_PREFIX_OPACITY = "widget_cfg_opacity_"
    private const val KEY_PREFIX_SORT = "widget_cfg_sort_"
    private const val KEY_PREFIX_HIDDEN = "widget_cfg_hidden_"
    private const val KEY_WIDGET_IDS = "widget_cfg_known_ids"

    fun getWidgetConfig(context: Context, widgetId: Int): WidgetInstanceConfig {
        if (widgetId <= 0) return WidgetInstanceConfig(widgetId)
        val prefs = context.getSharedPreferences(PREFS_SETTINGS, Context.MODE_PRIVATE)
        val theme = WidgetThemeOverride.fromKey(prefs.getString("$KEY_PREFIX_THEME$widgetId", null))
        val opacity = if (prefs.contains("$KEY_PREFIX_OPACITY$widgetId")) {
            prefs.getFloat("$KEY_PREFIX_OPACITY$widgetId", 1.0f).coerceIn(0f, 1f)
        } else {
            null
        }
        val sort = WidgetSortOverride.fromKey(prefs.getString("$KEY_PREFIX_SORT$widgetId", null))
        return WidgetInstanceConfig(
            widgetId = widgetId,
            themeMode = theme,
            opacity = opacity,
            sortCompletedToBottom = sort,
            hiddenStatuses = WidgetHiddenStatus.fromKeys(prefs.getString("$KEY_PREFIX_HIDDEN$widgetId", null))
        )
    }

    fun saveWidgetConfig(context: Context, config: WidgetInstanceConfig) {
        if (config.widgetId <= 0) return
        val prefs = context.getSharedPreferences(PREFS_SETTINGS, Context.MODE_PRIVATE)
        val ids = (prefs.getStringSet(KEY_WIDGET_IDS, emptySet()) ?: emptySet()).toMutableSet()
        ids.add(config.widgetId.toString())

        prefs.edit().apply {
            putStringSet(KEY_WIDGET_IDS, ids)
            putString("$KEY_PREFIX_THEME${config.widgetId}", config.themeMode.key)
            if (config.opacity != null) {
                putFloat("$KEY_PREFIX_OPACITY${config.widgetId}", config.opacity.coerceIn(0f, 1f))
            } else {
                remove("$KEY_PREFIX_OPACITY${config.widgetId}")
            }
            putString("$KEY_PREFIX_SORT${config.widgetId}", config.sortCompletedToBottom.key)
            putString("$KEY_PREFIX_HIDDEN${config.widgetId}", WidgetHiddenStatus.toKeys(config.hiddenStatuses))
            commit()
        }
    }

    fun removeWidgetConfig(context: Context, widgetId: Int) {
        if (widgetId <= 0) return
        val prefs = context.getSharedPreferences(PREFS_SETTINGS, Context.MODE_PRIVATE)
        val ids = (prefs.getStringSet(KEY_WIDGET_IDS, emptySet()) ?: emptySet()).toMutableSet()
        ids.remove(widgetId.toString())
        prefs.edit().apply {
            putStringSet(KEY_WIDGET_IDS, ids)
            remove("$KEY_PREFIX_THEME$widgetId")
            remove("$KEY_PREFIX_OPACITY$widgetId")
            remove("$KEY_PREFIX_SORT$widgetId")
            remove("$KEY_PREFIX_HIDDEN$widgetId")
            apply()
        }
    }

    fun getGlobalDefaultOpacity(context: Context): Float {
        val appPrefs = context.getSharedPreferences(PREFS_APP, Context.MODE_PRIVATE)
        if (appPrefs.contains("widget_opacity")) {
            return try { appPrefs.getFloat("widget_opacity", 1.0f).coerceIn(0f, 1f) } catch (_: Throwable) { 1.0f }
        }
        val prefs = context.getSharedPreferences(PREFS_SETTINGS, Context.MODE_PRIVATE)
        return try { prefs.getFloat("widget_opacity", 1.0f).coerceIn(0f, 1f) } catch (_: Throwable) { 1.0f }
    }

    fun getEffectiveOpacity(context: Context, widgetId: Int): Float {
        val cfg = getWidgetConfig(context, widgetId)
        return cfg.opacity ?: getGlobalDefaultOpacity(context)
    }

    fun getGlobalMoveCompletedToBottom(context: Context): Boolean {
        val appPrefs = context.getSharedPreferences(PREFS_APP, Context.MODE_PRIVATE)
        if (appPrefs.contains("move_completed_to_bottom")) {
            return try { appPrefs.getBoolean("move_completed_to_bottom", false) } catch (_: Throwable) { false }
        }
        val prefs = context.getSharedPreferences(PREFS_SETTINGS, Context.MODE_PRIVATE)
        return try { prefs.getBoolean("move_completed_to_bottom", false) } catch (_: Throwable) { false }
    }

    fun shouldMoveCompletedToBottom(context: Context, widgetId: Int): Boolean {
        return when (getWidgetConfig(context, widgetId).sortCompletedToBottom) {
            WidgetSortOverride.ON -> true
            WidgetSortOverride.OFF -> false
            WidgetSortOverride.FOLLOW_APP -> getGlobalMoveCompletedToBottom(context)
        }
    }

    fun exportToJsonArray(context: Context): JSONArray {
        val arr = JSONArray()
        val prefs = context.getSharedPreferences(PREFS_SETTINGS, Context.MODE_PRIVATE)
        val ids = (prefs.getStringSet(KEY_WIDGET_IDS, emptySet()) ?: emptySet())
            .mapNotNull { it.toIntOrNull() }
            .sorted()
        ids.forEach { wId ->
            val cfg = getWidgetConfig(context, wId)
            val obj = JSONObject().apply {
                put("widgetId", cfg.widgetId)
                put("themeMode", cfg.themeMode.key)
                if (cfg.opacity != null) {
                    put("opacity", cfg.opacity.toDouble())
                }
                put("sortCompletedToBottom", cfg.sortCompletedToBottom.key)
                put("hiddenStatuses", WidgetHiddenStatus.toKeys(cfg.hiddenStatuses))
            }
            arr.put(obj)
        }
        return arr
    }

    fun restoreFromJsonArray(context: Context, array: JSONArray?) {
        if (array == null) return
        val prefs = context.getSharedPreferences(PREFS_SETTINGS, Context.MODE_PRIVATE)
        val existingIds = (prefs.getStringSet(KEY_WIDGET_IDS, emptySet()) ?: emptySet()).toList()
        val editor = prefs.edit()
        existingIds.forEach { idStr ->
            editor.remove("$KEY_PREFIX_THEME$idStr")
            editor.remove("$KEY_PREFIX_OPACITY$idStr")
            editor.remove("$KEY_PREFIX_SORT$idStr")
            editor.remove("$KEY_PREFIX_HIDDEN$idStr")
        }
        val newIds = mutableSetOf<String>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val wId = obj.optInt("widgetId", -1)
            if (wId <= 0) continue
            newIds.add(wId.toString())
            val theme = WidgetThemeOverride.fromKey(obj.optString("themeMode", "FOLLOW_APP"))
            val sort = WidgetSortOverride.fromKey(obj.optString("sortCompletedToBottom", "FOLLOW_APP"))
            editor.putString("$KEY_PREFIX_THEME$wId", theme.key)
            if (obj.has("opacity") && !obj.isNull("opacity")) {
                editor.putFloat("$KEY_PREFIX_OPACITY$wId", obj.optDouble("opacity", 1.0).toFloat().coerceIn(0f, 1f))
            }
            editor.putString("$KEY_PREFIX_SORT$wId", sort.key)
            val hidden = WidgetHiddenStatus.fromKeys(obj.optString("hiddenStatuses", ""))
            editor.putString("$KEY_PREFIX_HIDDEN$wId", WidgetHiddenStatus.toKeys(hidden))
        }
        editor.putStringSet(KEY_WIDGET_IDS, newIds)
        editor.commit()
    }
}
