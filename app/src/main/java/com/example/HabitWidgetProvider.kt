package com.example

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.BroadcastReceiver
import android.graphics.Color
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import com.example.data.AppDatabase
import com.frequent.habits.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.*
import java.util.concurrent.ConcurrentHashMap

class HabitWidgetProvider : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        com.example.widget.WidgetAlarmHelper.scheduleNextMidnightAlarm(context)
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        com.example.widget.WidgetAlarmHelper.scheduleNextMidnightAlarm(context)
        val pendingResult = goAsync()
        updateAllWidgets(context, appWidgetManager, appWidgetIds, pendingResult)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        appWidgetIds.forEach {
            initializedWidgetLayouts.remove(it)
            com.example.widget.WidgetConfigPreferences.removeWidgetConfig(context, it)
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        initializedWidgetLayouts.clear()
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        val pendingResult = goAsync()
        updateAllWidgets(context, appWidgetManager, intArrayOf(appWidgetId), pendingResult, isFullUpdate = true)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)

        if (action == ACTION_UPDATE_HABITS) {
            com.example.data.EffectiveDateHelper.reload(context)
            com.example.data.PendingWindowPreferences.reload(context)
            com.example.widget.WidgetAlarmHelper.scheduleNextMidnightAlarm(context)
            val pendingResult = goAsync()
            val todayStr = com.example.data.EffectiveDateHelper.todayString(context)
            val stale = com.example.widget.WidgetAlarmHelper.isWidgetDateStale(context, todayStr)
            val fullUpdate = intent.getBooleanExtra(EXTRA_FULL_UPDATE, false) || stale
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, HabitWidgetProvider::class.java)
            val ids = appWidgetManager.getAppWidgetIds(componentName)
            updateAllWidgets(context, appWidgetManager, ids, pendingResult, isFullUpdate = fullUpdate)
        } else if (action in listOf(
                Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED,
                Intent.ACTION_BOOT_COMPLETED, "android.intent.action.MY_PACKAGE_REPLACED",
                "android.intent.action.QUICKBOOT_POWERON", "com.htc.intent.action.QUICKBOOT_POWERON",
                "android.intent.action.LOCKED_BOOT_COMPLETED", "android.intent.action.TIME_SET"
            )) {
            
            com.example.widget.WidgetAlarmHelper.scheduleNextMidnightAlarm(context)
            if (action == Intent.ACTION_BOOT_COMPLETED || action == "android.intent.action.MY_PACKAGE_REPLACED") {
                com.example.NotificationHelper.scheduleSmartInsightNotifications(context)
                com.example.NotificationHelper.scheduleReviewNotifications(context)
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    try {
                        val db = com.example.data.AppDatabase.getDatabase(context).habitDao()
                        val habits = db.getAllHabitsRaw()
                        habits.forEach { habit ->
                            com.example.NotificationHelper.scheduleAllHabitReminders(context, habit)
                        }
                    } catch (e: Exception) { e.printStackTrace() }
                }
            }
            val pendingResult = goAsync()
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, HabitWidgetProvider::class.java)
            val ids = appWidgetManager.getAppWidgetIds(componentName)
            updateAllWidgets(context, appWidgetManager, ids, pendingResult, isFullUpdate = true)
        } else if (action == ACTION_TOGGLE_BINARY_HABIT) {
            val habitId = intent.getIntExtra(EXTRA_HABIT_ID, -1)
            if (habitId != -1) {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        HabitWidgetActions.performToggleHabit(context, habitId)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        } else if (action == ACTION_WIDGET_ADD_VALUE_DIRECT) {
            val habitId = intent.getIntExtra(EXTRA_HABIT_ID, -1)
            val delta = intent.getFloatExtra(EXTRA_DELTA, 0f)
            if (habitId != -1 && delta != 0f) {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        HabitWidgetActions.performDeltaHabit(context, habitId, delta)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        } else if (action == ACTION_WIDGET_ITEM_CLICK) {
            val itemAction = intent.getStringExtra("WIDGET_ACTION")
            val habitId = intent.getIntExtra(EXTRA_HABIT_ID, -1)
            val delta = intent.getFloatExtra(EXTRA_DELTA, 0f)

            if (itemAction == "TOGGLE" || itemAction == "DELTA") {
                val now = System.currentTimeMillis()
                if (habitId == lastClickedHabitId && (now - lastClickTime) < 350L) {
                    return
                }
                lastClickedHabitId = habitId
                lastClickTime = now
            }

            if (itemAction == "TOGGLE" && habitId != -1) {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        HabitWidgetActions.performToggleHabit(context, habitId)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    } finally {
                        pendingResult.finish()
                    }
                }
            } else if (itemAction == "DELTA" && habitId != -1 && delta != 0f) {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        HabitWidgetActions.performDeltaHabit(context, habitId, delta)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    } finally {
                        pendingResult.finish()
                    }
                }
            } else if (itemAction == "TOGGLE_FOLDER_COLLAPSE") {
                val folderId = intent.getIntExtra(EXTRA_FOLDER_ID, -1)
                if (folderId != -1) {
                    val pendingResult = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            com.example.data.FolderStorageHelper.toggleFolderCollapse(context, folderId)
                            val appWidgetManager = AppWidgetManager.getInstance(context)
                            val componentName = ComponentName(context, HabitWidgetProvider::class.java)
                            val ids = appWidgetManager.getAppWidgetIds(componentName)
                            ids.forEach { wId ->
                                appWidgetManager.notifyAppWidgetViewDataChanged(wId, R.id.widget_habits_list)
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
            } else if (itemAction == "TOGGLE_FOLDER_COMPLETION") {
                val folderId = intent.getIntExtra(EXTRA_FOLDER_ID, -1)
                if (folderId != -1) {
                    val pendingResult = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            HabitWidgetActions.performToggleFolderCompletion(context, folderId)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
            } else if (itemAction == "OPEN_APP" && habitId != -1) {
                val db = AppDatabase.getDatabase(context)
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val habit = db.habitDao().getHabitByIdSuspend(habitId)
                        if (habit != null) {
                            val isNumerical = habit.type == "NUMBER" || habit.type == "NUMERICAL" || (habit.targetValue > 1f && habit.type != "BINARY")
                            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                                if (isNumerical) {
                                    setAction(ACTION_WIDGET_ADD_VALUE)
                                    putExtra(EXTRA_HABIT_ID, habitId)
                                }
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            }
                            context.startActivity(openAppIntent)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    private fun updateAllWidgets(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
        pendingResult: BroadcastReceiver.PendingResult? = null,
        isFullUpdate: Boolean = true
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateAllWidgetsSuspend(context, appWidgetManager, appWidgetIds, isFullUpdate)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                try { pendingResult?.finish() } catch (e: Exception) {}
            }
        }
    }

    private suspend fun updateAllWidgetsSuspend(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
        isFullUpdate: Boolean = true
    ) {
        updateMutex.withLock {
            updateAllWidgetsSuspendInternal(context, appWidgetManager, appWidgetIds, isFullUpdate)
        }
    }

    private suspend fun updateAllWidgetsSuspendInternal(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
        isFullUpdate: Boolean
    ) {
        com.example.data.EffectiveDateHelper.reload(context)
        com.example.data.PendingWindowPreferences.reload(context)
        val todayStr = com.example.data.EffectiveDateHelper.todayString(context)
        val db = AppDatabase.getDatabase(context)
        val allHabits = db.habitDao().getAllHabitsRaw()
        val allLogs = db.habitDao().getAllLogsRaw()

        // Detect morning/midnight rollover BEFORE marking today as rendered
        val dateRolledOver = com.example.widget.WidgetAlarmHelper.isWidgetDateStale(context, todayStr)
        // Mark rendered synchronously BEFORE notifying views to prevent redundant triggers in onDataSetChanged
        com.example.widget.WidgetAlarmHelper.markWidgetRendered(context, todayStr)

        val (completed, nonPausedCount) = com.example.ui.HabitUiEngine.calculateTodayProgress(allHabits, allLogs, todayStr)
        val progressPercent = if (nonPausedCount > 0) (completed.toFloat() / nonPausedCount * 100).toInt() else 0
        val isCompleted = progressPercent >= 100 && nonPausedCount > 0

        val sharedPrefs = context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
        val appPrefs = context.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
        val habitPrefs = context.getSharedPreferences("habit_prefs", Context.MODE_PRIVATE)

        val accentColorName = sharedPrefs.getString("accent_color_name", null)
            ?: appPrefs.getString("accent_color_name", null)
            ?: habitPrefs.getString("accent_color_name", "PURPLE")
            ?: "PURPLE"
        val accentColorInt = com.example.ui.HabitIconMapping.getColor(accentColorName).toArgb()

        val perfectStats = com.example.data.StreakCalculator.calculate(allHabits, allLogs, targetDateStr = todayStr)
        val currentStreak = perfectStats.currentStreak
        sharedPrefs.edit().putInt("current_perfect_streak", currentStreak).apply()

        val displayMetrics = context.resources.displayMetrics
        val density = displayMetrics.density
        val densityDpi = displayMetrics.densityDpi
        val isPortrait = context.resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_PORTRAIT

        appWidgetIds.forEach { widgetId ->
            val isDark = com.example.widget.WidgetThemeHelper.isWidgetInDarkMode(context, widgetId)
            val isEInk = com.example.widget.WidgetThemeHelper.isEInkMode(context, widgetId)

            val options = appWidgetManager.getAppWidgetOptions(widgetId)
            val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
            val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
            val maxW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0)
            val maxH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0)

            val curWidthDp = if (isPortrait) (if (minW > 0) minW else maxW) else (if (maxW > 0) maxW else minW)
            val curHeightDp = if (isPortrait) (if (maxH > 0) maxH else minH) else (if (minH > 0) minH else maxH)

            val horizontalContainerPadDp = when {
                curHeightDp in 1..115 -> if (curWidthDp in 1..120) 6 else 10
                else -> if (curWidthDp in 1..120) 8 else 12
            } * 2
            val effectiveWidgetWidthDp = if (curWidthDp > 0) curWidthDp else 280
            val estimatedStreakAndGapDp = 62
            val progressWidthDp = (effectiveWidgetWidthDp - horizontalContainerPadDp - estimatedStreakAndGapDp).coerceIn(60, 520)
            val progressWidthPx = (progressWidthDp * density).toInt().coerceIn(120, 1400)
            val progressHeightPx = (24f * density + 0.5f).toInt().coerceIn(24, 160)

            val widgetOpacity = com.example.widget.WidgetConfigPreferences.getEffectiveOpacity(context, widgetId)
            val cardAlphaInt = com.example.widget.WidgetBitmapUtils.resolveCardAlphaInt(widgetOpacity, isDark, isEInk)
            val hasActiveStreakVisual = currentStreak >= 1 || perfectStats.hasPendingPastDays
            val streakBgRes = when {
                isEInk && hasActiveStreakVisual -> R.drawable.widget_streak_bg_eink_active
                isEInk -> R.drawable.widget_streak_bg_eink
                hasActiveStreakVisual -> if (isDark) R.drawable.widget_streak_bg_active else R.drawable.widget_streak_bg_light_active
                else -> if (isDark) R.drawable.widget_streak_bg else R.drawable.widget_streak_bg_light
            }
            val progressBitmap = com.example.widget.WidgetBitmapUtils.drawProgressBarBitmap(
                progressPercent = progressPercent,
                completedCount = completed,
                totalCount = nonPausedCount,
                isCompleted = isCompleted,
                accentColorInt = accentColorInt,
                isDark = isDark,
                isEInk = isEInk,
                targetWidthPx = progressWidthPx,
                targetHeightPx = progressHeightPx,
                density = density,
                densityDpi = densityDpi,
                opacity = widgetOpacity
            )
            val streakTextColor = when {
                isEInk -> Color.BLACK
                isDark -> Color.parseColor("#F1F5F9")
                else -> Color.parseColor("#0F172A")
            }
            val flameColor = when {
                hasActiveStreakVisual -> Color.parseColor("#FF5E00")
                isEInk -> Color.parseColor("#71717A")
                isDark -> Color.parseColor("#475569")
                else -> Color.parseColor("#94A3B8")
            }

            val layoutId = if (isDark) R.layout.habit_widget else R.layout.habit_widget_light
            val needsFullUpdate = isFullUpdate || dateRolledOver || initializedWidgetLayouts[widgetId] != layoutId

            if (needsFullUpdate) {
                val views = RemoteViews(context.packageName, layoutId)
                views.setImageViewResource(R.id.widget_streak_bg, streakBgRes)
                views.setInt(R.id.widget_streak_bg, "setImageAlpha", cardAlphaInt)
                views.setImageViewBitmap(R.id.widget_progress_bar, progressBitmap)
                views.setTextViewText(R.id.widget_streak_text, "${currentStreak}d")
                views.setTextViewTextSize(R.id.widget_streak_text, android.util.TypedValue.COMPLEX_UNIT_SP, 12f)
                views.setTextColor(R.id.widget_streak_text, streakTextColor)
                val streakIconRes = if (perfectStats.hasPendingPastDays) {
                    R.drawable.ic_streak_perfect_pending
                } else {
                    R.drawable.ic_streak_perfect_active
                }
                views.setImageViewResource(R.id.widget_streak_icon, streakIconRes)
                views.setInt(R.id.widget_streak_icon, "setColorFilter", flameColor)

                if (curHeightDp in 1..75) {
                    views.setViewVisibility(R.id.widget_header_container, android.view.View.VISIBLE)
                    views.setViewVisibility(R.id.widget_habits_list, android.view.View.GONE)
                    views.setViewPadding(R.id.widget_main_container, dpToPx(context, if (curWidthDp in 1..120) 6 else 10), dpToPx(context, 4), dpToPx(context, if (curWidthDp in 1..120) 6 else 10), dpToPx(context, 4))
                } else if (curHeightDp in 76..115) {
                    views.setViewVisibility(R.id.widget_header_container, android.view.View.VISIBLE)
                    views.setViewVisibility(R.id.widget_habits_list, android.view.View.VISIBLE)
                    views.setViewPadding(R.id.widget_main_container, dpToPx(context, if (curWidthDp in 1..120) 6 else 10), dpToPx(context, 6), dpToPx(context, if (curWidthDp in 1..120) 6 else 10), dpToPx(context, 6))
                } else {
                    views.setViewVisibility(R.id.widget_header_container, android.view.View.VISIBLE)
                    views.setViewVisibility(R.id.widget_habits_list, android.view.View.VISIBLE)
                    views.setViewPadding(R.id.widget_main_container, dpToPx(context, if (curWidthDp in 1..120) 8 else 12), dpToPx(context, 10), dpToPx(context, if (curWidthDp in 1..120) 8 else 12), dpToPx(context, 10))
                }

                val rawW = ((if (curWidthDp > 0) curWidthDp else 400) * density).toInt().coerceAtLeast(100)
                val rawH = ((if (curHeightDp > 0) curHeightDp else 400) * density).toInt().coerceAtLeast(100)
                val scaleDown = 420f / maxOf(rawW, rawH).coerceAtLeast(420).toFloat()
                val targetWidthPx = (rawW * scaleDown).toInt().coerceIn(80, 420)
                val targetHeightPx = (rawH * scaleDown).toInt().coerceIn(50, 420)
                val bgBitmap = com.example.widget.WidgetBitmapUtils.drawWidgetBackgroundBitmapStatic(
                    isDark = isDark,
                    opacity = widgetOpacity,
                    isEInk = isEInk,
                    targetWidthPx = targetWidthPx,
                    targetHeightPx = targetHeightPx,
                    accentColorInt = accentColorInt
                )
                views.setImageViewBitmap(R.id.widget_bg_image, bgBitmap)

                val openAppInt = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val pendingInt = PendingIntent.getActivity(
                    context, widgetId * 5000, openAppInt,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_progress_bar, pendingInt)
                views.setOnClickPendingIntent(R.id.widget_streak_container, pendingInt)

                val serviceIntent = Intent(context, HabitWidgetService::class.java).apply {
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    data = android.net.Uri.parse("custom://widget/habits_list/$widgetId")
                }
                views.setRemoteAdapter(R.id.widget_habits_list, serviceIntent)

                val clickIntent = Intent(context, HabitWidgetProvider::class.java).apply {
                    action = ACTION_WIDGET_ITEM_CLICK
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                }
                val clickPIntent = PendingIntent.getBroadcast(
                    context, widgetId * 1000 + 5, clickIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                )
                views.setPendingIntentTemplate(R.id.widget_habits_list, clickPIntent)

                appWidgetManager.updateAppWidget(widgetId, views)
                initializedWidgetLayouts[widgetId] = layoutId
            } else {
                val partialViews = RemoteViews(context.packageName, layoutId)
                partialViews.setImageViewResource(R.id.widget_streak_bg, streakBgRes)
                partialViews.setInt(R.id.widget_streak_bg, "setImageAlpha", cardAlphaInt)
                partialViews.setImageViewBitmap(R.id.widget_progress_bar, progressBitmap)
                partialViews.setTextViewText(R.id.widget_streak_text, "${currentStreak}d")
                partialViews.setTextViewTextSize(R.id.widget_streak_text, android.util.TypedValue.COMPLEX_UNIT_SP, 12f)
                partialViews.setTextColor(R.id.widget_streak_text, streakTextColor)
                val streakIconRes = if (perfectStats.hasPendingPastDays) {
                    R.drawable.ic_streak_perfect_pending
                } else {
                    R.drawable.ic_streak_perfect_active
                }
                partialViews.setImageViewResource(R.id.widget_streak_icon, streakIconRes)
                partialViews.setInt(R.id.widget_streak_icon, "setColorFilter", flameColor)
                appWidgetManager.partiallyUpdateAppWidget(widgetId, partialViews)
            }

            appWidgetManager.notifyAppWidgetViewDataChanged(widgetId, R.id.widget_habits_list)
        }
    }

    private fun dpToPx(context: Context, dp: Int): Int {
        return (dp * context.resources.displayMetrics.density).toInt()
    }

    companion object {
        const val ACTION_UPDATE_HABITS = "com.example.widget.ACTION_UPDATE_HABITS"
        const val ACTION_TOGGLE_BINARY_HABIT = "com.example.widget.ACTION_TOGGLE_BINARY_HABIT"
        const val ACTION_WIDGET_ADD_VALUE = "com.example.widget.ACTION_WIDGET_ADD_VALUE"
        const val ACTION_WIDGET_ADD_VALUE_DIRECT = "com.example.widget.ACTION_WIDGET_ADD_VALUE_DIRECT"
        const val ACTION_WIDGET_ITEM_CLICK = "com.example.widget.ACTION_WIDGET_ITEM_CLICK"
        const val EXTRA_HABIT_ID = "com.example.widget.EXTRA_HABIT_ID"
        const val EXTRA_DELTA = "com.example.widget.EXTRA_DELTA"
        const val EXTRA_FOLDER_ID = "com.example.widget.EXTRA_FOLDER_ID"
        const val EXTRA_FULL_UPDATE = "com.example.widget.EXTRA_FULL_UPDATE"

        internal val updateMutex = Mutex()
        private val initializedWidgetLayouts = ConcurrentHashMap<Int, Int>()
        private val widgetScope = CoroutineScope(kotlinx.coroutines.SupervisorJob() + Dispatchers.IO)

        @Volatile private var lastClickTime = 0L
        @Volatile private var lastClickedHabitId = -1
        @Volatile private var debounceUpdateJob: kotlinx.coroutines.Job? = null
        private val debounceMutex = Mutex()
        private var pendingFullUpdate = false

        internal suspend fun refreshAfterActionLocked(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            HabitWidgetProvider().updateAllWidgetsSuspendInternal(
                context = context,
                appWidgetManager = appWidgetManager,
                appWidgetIds = appWidgetIds,
                isFullUpdate = false
            )
        }

        /** Keeps tapped habits in place on widgets that hide by status, then refreshes. Call before changing logs. */
        internal suspend fun keepVisibleAfterTap(context: Context, appWidgetIds: IntArray, habitIds: List<Int>, date: String) {
            val hidesByStatus = appWidgetIds.any {
                com.example.widget.WidgetConfigPreferences.getWidgetConfig(context, it).hiddenStatuses.isNotEmpty()
            }
            if (!hidesByStatus) return
            val appContext = context.applicationContext
            val dayLogs = AppDatabase.getDatabase(context).habitDao().getLogsForDateRaw(date)
            // Runs in widgetScope: waiting inside the broadcast would hold up the next tap
            com.example.widget.RecentWidgetTaps.record(habitIds, dayLogs, widgetScope) { triggerUpdate(appContext) }
        }

        fun triggerUpdate(context: Context, fullUpdate: Boolean = false) {
            val appContext = context.applicationContext
            widgetScope.launch {
                debounceMutex.withLock {
                    if (fullUpdate) pendingFullUpdate = true
                    debounceUpdateJob?.cancel()
                    debounceUpdateJob = widgetScope.launch {
                        kotlinx.coroutines.delay(25L)
                        val useFull = debounceMutex.withLock {
                            val v = pendingFullUpdate
                            pendingFullUpdate = false
                            v
                        }
                        kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
                            try {
                                val mgr = AppWidgetManager.getInstance(appContext)
                                val ids = mgr.getAppWidgetIds(ComponentName(appContext, HabitWidgetProvider::class.java))
                                if (ids.isNotEmpty()) {
                                    HabitWidgetProvider().updateAllWidgetsSuspend(appContext, mgr, ids, isFullUpdate = useFull)
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }
                }
            }
        }

        internal suspend fun refreshWidgetsNowSuspend(context: Context) {
            val appContext = context.applicationContext
            val mgr = AppWidgetManager.getInstance(appContext)
            val ids = mgr.getAppWidgetIds(ComponentName(appContext, HabitWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                HabitWidgetProvider().updateAllWidgetsSuspend(appContext, mgr, ids, isFullUpdate = true)
            }
        }

        internal suspend fun refreshSingleWidgetNow(context: Context, widgetId: Int) {
            val appContext = context.applicationContext
            val mgr = AppWidgetManager.getInstance(appContext)
            HabitWidgetProvider().updateAllWidgetsSuspend(appContext, mgr, intArrayOf(widgetId), isFullUpdate = true)
        }
    }
}
