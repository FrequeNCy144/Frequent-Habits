package com.example

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.example.data.AppDatabase
import com.example.data.FolderStorageHelper
import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.data.HabitLog
import com.example.data.HabitUiItem
import com.frequent.habits.R
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.runBlocking

sealed class WidgetListItem {
    data class FolderHeader(
        val folder: HabitFolder,
        val totalCount: Int,
        val completedCount: Int,
        val isAllCompleted: Boolean,
        val isAllFailed: Boolean = false
    ) : WidgetListItem()

    data class HabitItem(
        val uiItem: HabitUiItem,
        val isNested: Boolean,
        val folderColor: String? = null
    ) : WidgetListItem()
}

class HabitWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return HabitWidgetFactory(applicationContext, intent)
    }
}

class HabitWidgetFactory(private val context: Context, intent: Intent) : RemoteViewsService.RemoteViewsFactory {
    private val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
    private var widgetItems = listOf<WidgetListItem>()
    private var logsMap = mapOf<Int, HabitLog>()
    private var allLogsList = listOf<HabitLog>()
    private var selectedDate = ""

    override fun onCreate() {
        // No-op
    }

    override fun onDataSetChanged() {
        runBlocking {
            try {
                val db = AppDatabase.getDatabase(context)
                val allHabits = db.habitDao().getAllHabitsRaw().filter { !it.isArchived }
                allLogsList = db.habitDao().getAllLogsRaw()

                val todayStr = com.example.data.EffectiveDateHelper.todayString(context)
                selectedDate = todayStr

                val widgetLogs = db.habitDao().getLogsForDateRaw(selectedDate)
                logsMap = widgetLogs.associateBy { it.habitId }

                val activeUiItems = com.example.ui.HabitUiEngine.calculateActiveHabitUiItems(allHabits, allLogsList, selectedDate)

                val allFolders = FolderStorageHelper.loadFolders(context)
                val validFolderIds = allFolders.map { it.id }.toSet()
                val habitsByFolder = activeUiItems
                    .filter { it.habit.folderId != null && validFolderIds.contains(it.habit.folderId) }
                    .groupBy { it.habit.folderId!! }

                val looseHabits = activeUiItems.filter { it.habit.folderId == null || !validFolderIds.contains(it.habit.folderId) }

                val visibleFolders = allFolders.filter { folder ->
                    val contained = habitsByFolder[folder.id] ?: emptyList()
                    contained.isNotEmpty()
                }

                val folderGroupItems = visibleFolders.map { folder ->
                    val contained = habitsByFolder[folder.id] ?: emptyList()
                    val pos = contained.firstOrNull()?.let { activeUiItems.indexOf(it) } ?: (10000 + folder.sortOrder)
                    pos to (folder to contained)
                }

                val looseHabitItems = looseHabits.map { uiItem ->
                    val pos = activeUiItems.indexOf(uiItem)
                    pos to uiItem
                }

                val sortedDisplayItems = (folderGroupItems.map { it.first to (true to it.second) } +
                        looseHabitItems.map { it.first to (false to it.second) })
                    .sortedBy { it.first }

                val items = mutableListOf<WidgetListItem>()

                sortedDisplayItems.forEach { pair ->
                    val isFolder = pair.second.first
                    val payload = pair.second.second
                    if (isFolder) {
                        @Suppress("UNCHECKED_CAST")
                        val folderPair = payload as Pair<HabitFolder, List<com.example.data.HabitUiItem>>
                        val folder = folderPair.first
                        val contained = folderPair.second
                        val required = contained.filter { !it.isPaused && !it.isPeriodicBufferOptional }
                        val total = required.size
                        val completedCount = required.count {
                            !it.isFailed && (it.isCompleted || it.isWeeklyTargetReached || it.isMonthlyTargetReached || it.isYearlyTargetReached)
                        }
                        val isAllCompleted = total > 0 && completedCount == total
                        val isAllFailed = total > 0 && required.all { it.isFailed }

                        items.add(
                            WidgetListItem.FolderHeader(
                                folder = folder,
                                totalCount = total,
                                completedCount = completedCount,
                                isAllCompleted = isAllCompleted,
                                isAllFailed = isAllFailed
                            )
                        )

                        if (!folder.isCollapsed) {
                            contained.forEach { uiItem ->
                                items.add(
                                    WidgetListItem.HabitItem(
                                        uiItem = uiItem,
                                        isNested = true,
                                        folderColor = folder.color
                                    )
                                )
                            }
                        }
                    } else {
                        val uiItem = payload as com.example.data.HabitUiItem
                        items.add(WidgetListItem.HabitItem(uiItem = uiItem, isNested = false))
                    }
                }

                widgetItems = items
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onDestroy() {
        widgetItems = emptyList()
    }

    override fun getCount(): Int = widgetItems.size

    override fun getViewAt(position: Int): RemoteViews? {
        if (position < 0 || position >= widgetItems.size) return null

        try {
            val isDark = com.example.widget.WidgetThemeHelper.isWidgetInDarkMode(context)
            val isEInk = com.example.widget.WidgetThemeHelper.isEInkMode(context)

            return when (val item = widgetItems[position]) {
                is WidgetListItem.FolderHeader -> renderFolderHeader(item, isDark, isEInk)
                is WidgetListItem.HabitItem -> renderHabitItem(item.uiItem, item.isNested, item.folderColor, isDark, isEInk)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    private fun renderFolderHeader(item: WidgetListItem.FolderHeader, isDark: Boolean, isEInk: Boolean = false): RemoteViews {
        val views = RemoteViews(context.packageName, if (isDark) R.layout.widget_folder_item else R.layout.widget_folder_item_light)
        val folder = item.folder

        val folderColorInt = if (isEInk) 0xFF111115.toInt() else getColorInt(folder.color)
        val iconResId = com.example.ui.HabitIconMapping.getIconDrawableId(folder.icon)
        views.setImageViewResource(R.id.widget_folder_icon, iconResId)
        views.setInt(R.id.widget_folder_icon, "setColorFilter", folderColorInt)

        views.setTextViewText(R.id.widget_folder_name, folder.name)
        val widgetScale = com.example.data.WidgetPreferences.getWidgetScale(context)
        views.setTextViewTextSize(R.id.widget_folder_name, android.util.TypedValue.COMPLEX_UNIT_SP, 14f * widgetScale)
        views.setTextColor(R.id.widget_folder_name, if (isEInk) 0xFF000000.toInt() else if (isDark) 0xFFE4E3EC.toInt() else 0xFF111115.toInt())

        val fPadVDp = (6 * widgetScale).toInt().coerceAtLeast(4)
        val fPadHDp = (10 * widgetScale).toInt().coerceAtLeast(8)
        val fPadV = dpToPx(fPadVDp)
        val fPadH = dpToPx(fPadHDp)
        views.setViewPadding(R.id.widget_folder_layout, fPadH, fPadV, fPadH, fPadV)

        val density = context.resources.displayMetrics.density
        val contentWidthDp = try {
            val mgr = AppWidgetManager.getInstance(context)
            val opts = mgr.getAppWidgetOptions(widgetId)
            val minW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
            val maxW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0)
            val isPortrait = context.resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_PORTRAIT
            val wDp = if (isPortrait) (if (minW > 0) minW else maxW) else (if (maxW > 0) maxW else minW)
            if (wDp > 32) wDp - 24 else 280
        } catch (_: Exception) { 280 }
        val rawWidthPx = (contentWidthDp * density).toInt().coerceAtLeast(200)
        val rawHeightPx = ((28 + 2 * fPadVDp) * density).toInt().coerceAtLeast(60)
        val scaleDown = if (rawWidthPx > 960) 960f / rawWidthPx.toFloat() else 1f
        val folderBgBitmap = com.example.widget.WidgetBitmapUtils.drawFolderCardBgBitmap(
            folderColorInt = folderColorInt,
            isDark = isDark,
            isEInk = isEInk,
            targetWidthPx = (rawWidthPx * scaleDown).toInt().coerceAtLeast(160),
            targetHeightPx = (rawHeightPx * scaleDown).toInt().coerceAtLeast(48),
            density = density * scaleDown
        )
        views.setImageViewBitmap(R.id.widget_folder_bg, folderBgBitmap)

        val chevronResId = if (folder.isCollapsed) R.drawable.ic_arrow_drop_down else R.drawable.ic_arrow_drop_up
        views.setImageViewResource(R.id.widget_folder_chevron, chevronResId)
        views.setInt(R.id.widget_folder_chevron, "setColorFilter", if (isEInk) 0xFF000000.toInt() else if (isDark) 0xFF9E9E9E.toInt() else 0xFF757575.toInt())

        val checkResId = when {
            item.isAllCompleted && item.totalCount > 0 -> if (isEInk) R.drawable.ic_widget_circle_checked_eink else R.drawable.ic_widget_circle_checked
            item.isAllFailed -> if (isEInk) R.drawable.ic_widget_failed_cross_eink else R.drawable.ic_widget_failed_cross
            isEInk -> R.drawable.ic_widget_circle_unchecked_eink
            else -> R.drawable.ic_widget_circle_unchecked
        }
        views.setImageViewResource(R.id.widget_folder_check, checkResId)
        views.setInt(R.id.widget_folder_check, "setColorFilter", 0)

        val collapseIntent = Intent().apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            putExtra(HabitWidgetProvider.EXTRA_FOLDER_ID, folder.id)
            putExtra("WIDGET_ACTION", "TOGGLE_FOLDER_COLLAPSE")
        }
        views.setOnClickFillInIntent(R.id.widget_folder_chevron, collapseIntent)
        views.setOnClickFillInIntent(R.id.widget_folder_name, collapseIntent)
        views.setOnClickFillInIntent(R.id.widget_folder_icon, collapseIntent)
        views.setOnClickFillInIntent(R.id.widget_folder_layout, collapseIntent)

        val completionIntent = Intent().apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            putExtra(HabitWidgetProvider.EXTRA_FOLDER_ID, folder.id)
            putExtra("WIDGET_ACTION", "TOGGLE_FOLDER_COMPLETION")
        }
        views.setOnClickFillInIntent(R.id.widget_folder_check, completionIntent)

        return views
    }

    private fun renderHabitItem(
        uiItem: HabitUiItem,
        isNested: Boolean,
        folderColor: String?,
        isDark: Boolean,
        isEInk: Boolean = false
    ): RemoteViews {
        val habit = uiItem.habit
        val log = logsMap[habit.id]
        val views = RemoteViews(context.packageName, if (isDark) R.layout.widget_habit_item else R.layout.widget_habit_item_light)

        val widgetScale = com.example.data.WidgetPreferences.getWidgetScale(context)
        val padV = dpToPx((8 * widgetScale).toInt().coerceAtLeast(6))
        val padH = dpToPx((10 * widgetScale).toInt().coerceAtLeast(8))
        val padLeft = if (isNested) dpToPx((16 * widgetScale).toInt().coerceAtLeast(14)) else padH

        if (isNested) {
            views.setViewVisibility(R.id.widget_folder_indicator, android.view.View.VISIBLE)
            val fColorInt = if (isEInk) 0xFF111115.toInt() else getColorInt(folderColor ?: "purple")
            views.setInt(R.id.widget_folder_indicator, "setBackgroundColor", fColorInt)
        } else {
            views.setViewVisibility(R.id.widget_folder_indicator, android.view.View.GONE)
        }
        views.setViewPadding(R.id.widget_habit_layout, padLeft, padV, padH, padV)

        val isPeriodicFrequency = com.example.data.PeriodicStreakCalculator.isPeriodicHabit(habit)
        val isPeriodicTargetReached = uiItem.isWeeklyTargetReached || uiItem.isMonthlyTargetReached || uiItem.isYearlyTargetReached
        val isTodayCompleted = log != null && com.example.data.isLogCompleted(habit, log)
        val isPeriodicTargetOnly = isPeriodicFrequency && isPeriodicTargetReached && !isTodayCompleted && !uiItem.isRest
        val isPeriodicBufferOptional = uiItem.isPeriodicBufferOptional

        val bgRes = when {
            isEInk && (isTodayCompleted || uiItem.isRest) -> R.drawable.widget_item_completed_bg_eink
            isEInk -> R.drawable.widget_item_normal_bg_eink
            uiItem.isPaused -> if (isDark) R.drawable.widget_item_paused_bg else R.drawable.widget_item_paused_bg_light
            isTodayCompleted -> if (isDark) R.drawable.widget_item_completed_bg else R.drawable.widget_item_completed_bg_light
            uiItem.isRest -> if (isDark) R.drawable.widget_item_rest_bg else R.drawable.widget_item_rest_bg_light
            uiItem.isFailed -> if (isDark) R.drawable.widget_item_failed_bg else R.drawable.widget_item_failed_bg_light
            else -> if (isDark) R.drawable.widget_item_normal_bg else R.drawable.widget_item_normal_bg_light
        }
        views.setInt(R.id.widget_habit_layout, "setBackgroundResource", bgRes)

        val habitColorInt = when {
            isEInk && uiItem.isPaused -> 0xFF71717A.toInt()
            isEInk -> 0xFF111115.toInt()
            uiItem.isPaused -> getColorInt("orange")
            else -> getColorInt(habit.color)
        }
        val iconResId = com.example.ui.HabitIconMapping.getIconDrawableId(habit.icon)
        views.setImageViewResource(R.id.widget_habit_icon, iconResId)
        views.setInt(R.id.widget_habit_icon, "setColorFilter", habitColorInt)
        views.setViewVisibility(R.id.widget_habit_icon, android.view.View.VISIBLE)

        val isNumerical = (habit.type == "NUMBER" || habit.type == "NUMERICAL" || (habit.targetValue > 1f && habit.type != "BINARY"))

        val suffix = when {
            uiItem.isBonusDay -> " ★"
            uiItem.isSwappedDay -> " ⇄"
            else -> ""
        }
        val nameText = "${habit.name}$suffix"
        views.setTextViewText(R.id.widget_habit_name, nameText)
        views.setTextViewTextSize(R.id.widget_habit_name, android.util.TypedValue.COMPLEX_UNIT_SP, 14f * widgetScale)
        views.setTextColor(R.id.widget_habit_name, if (isEInk) 0xFF000000.toInt() else if (isDark) 0xFFE4E3EC.toInt() else 0xFF111115.toInt())

        val optionalIcon = when {
            isEInk && isNumerical -> R.drawable.ic_widget_circle_plus_optional_eink
            isEInk -> R.drawable.ic_widget_circle_optional_eink
            isNumerical -> R.drawable.ic_widget_circle_plus_optional
            else -> R.drawable.ic_widget_circle_optional
        }

        val checkIcon = when {
            uiItem.isPaused -> if (isEInk) R.drawable.ic_widget_circle_paused_eink else R.drawable.ic_widget_circle_paused
            uiItem.isFailed -> if (isEInk) R.drawable.ic_widget_failed_cross_eink else R.drawable.ic_widget_failed_cross
            uiItem.isRest -> if (isEInk) R.drawable.ic_widget_circle_rest_eink else R.drawable.ic_widget_circle_rest
            isTodayCompleted -> if (isEInk) R.drawable.ic_widget_circle_checked_eink else R.drawable.ic_widget_circle_checked
            isPeriodicTargetOnly -> if (isNumerical) {
                if (isEInk) R.drawable.ic_widget_circle_plus_checked_eink else R.drawable.ic_widget_circle_plus_checked
            } else {
                if (isEInk) R.drawable.ic_widget_circle_weekly_done_eink else R.drawable.ic_widget_circle_weekly_done
            }
            isPeriodicBufferOptional -> optionalIcon
            isNumerical -> if (isEInk) R.drawable.ic_widget_circle_plus_eink else R.drawable.ic_widget_circle_plus
            else -> if (isEInk) R.drawable.ic_widget_circle_unchecked_eink else R.drawable.ic_widget_circle_unchecked
        }
        views.setImageViewResource(R.id.widget_habit_check, checkIcon)
        views.setInt(R.id.widget_habit_check, "setColorFilter", 0)

        val toggleIntent = Intent().apply {
            putExtra(HabitWidgetProvider.EXTRA_HABIT_ID, habit.id)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            putExtra("WIDGET_ACTION", "TOGGLE")
        }

        val openAppIntent = Intent().apply {
            putExtra(HabitWidgetProvider.EXTRA_HABIT_ID, habit.id)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            putExtra("WIDGET_ACTION", "OPEN_APP")
        }

        if (isNumerical) {
            val step = if (habit.clickIncrement > 0f) habit.clickIncrement else 1f
            val deltaIntent = Intent().apply {
                putExtra(HabitWidgetProvider.EXTRA_HABIT_ID, habit.id)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                putExtra(HabitWidgetProvider.EXTRA_DELTA, step)
                putExtra("WIDGET_ACTION", "DELTA")
            }

            views.setOnClickFillInIntent(R.id.widget_habit_check, deltaIntent)
        } else {
            views.setOnClickFillInIntent(R.id.widget_habit_check, toggleIntent)
        }

        views.setOnClickFillInIntent(R.id.widget_habit_icon, openAppIntent)
        views.setOnClickFillInIntent(R.id.widget_habit_name, openAppIntent)
        views.setOnClickFillInIntent(R.id.widget_habit_layout, openAppIntent)
        views.setOnClickFillInIntent(R.id.widget_folder_indicator, openAppIntent)

        return views
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * context.resources.displayMetrics.density).toInt()
    }

    override fun getLoadingView(): RemoteViews? = null

    override fun getViewTypeCount(): Int = 2

    override fun getItemId(position: Int): Long {
        if (position < 0 || position >= widgetItems.size) return position.toLong()
        return when (val item = widgetItems[position]) {
            is WidgetListItem.FolderHeader -> -(item.folder.id.toLong() + 100000L)
            is WidgetListItem.HabitItem -> item.uiItem.habit.id.toLong()
        }
    }

    override fun hasStableIds(): Boolean = true

    private fun getColorInt(colorName: String): Int {
        return com.example.widget.WidgetBitmapUtils.getColorInt(colorName)
    }
}

