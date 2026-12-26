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
        val isAllFailed: Boolean = false,
        val hasVisibleChildren: Boolean = false
    ) : WidgetListItem()

    data class HabitItem(
        val uiItem: HabitUiItem,
        val isNested: Boolean,
        val isLastInFolder: Boolean = false,
        val folderAllCompleted: Boolean = false,
        val folderAllFailed: Boolean = false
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
    private var currentWidgetOpacity: Float = 1f

    override fun onCreate() {
        // No-op
    }

    override fun onDataSetChanged() {
        runBlocking {
            try {
                com.example.data.EffectiveDateHelper.reload(context)
                com.example.data.PendingWindowPreferences.reload(context)
                currentWidgetOpacity = com.example.widget.WidgetConfigPreferences.getEffectiveOpacity(context, widgetId)
                val db = AppDatabase.getDatabase(context)
                val allHabits = db.habitDao().getAllHabitsRaw().filter { !it.isArchived }
                allLogsList = db.habitDao().getAllLogsRaw()

                val todayStr = com.example.data.EffectiveDateHelper.todayString(context)
                selectedDate = todayStr

                if (com.example.widget.WidgetAlarmHelper.isWidgetDateStale(context, todayStr)) {
                    HabitWidgetProvider.triggerUpdate(context, fullUpdate = true)
                }

                val widgetLogs = db.habitDao().getLogsForDateRaw(selectedDate)
                logsMap = widgetLogs.associateBy { it.habitId }

                val activeUiItems = com.example.ui.HabitUiEngine.calculateActiveHabitUiItems(allHabits, allLogsList, selectedDate)
                    .filter { !it.isSwappedOutDay }

                val allFolders = FolderStorageHelper.loadFolders(context)
                val nonEmptyFolderIds = activeUiItems.mapNotNull { it.habit.folderId }.toSet()
                val visibleFolders = allFolders.filter { it.id in nonEmptyFolderIds }
                val moveCompletedToBottom = com.example.widget.WidgetConfigPreferences.shouldMoveCompletedToBottom(context, widgetId)

                val displayItems = com.example.ui.screens.today.buildTodayDisplayItems(
                    displayedHabits = activeUiItems,
                    allFolders = visibleFolders,
                    isToday = false,
                    moveCompletedToBottom = moveCompletedToBottom
                )

                val items = mutableListOf<WidgetListItem>()

                displayItems.forEach { displayItem ->
                    when (displayItem) {
                        is com.example.ui.screens.today.TodayDisplayItem.FolderGroup -> {
                            val folder = displayItem.folder
                            val contained = displayItem.containedHabits
                            val required = contained.filter { !it.isPaused && !it.isPeriodicBufferOptional }
                            val isAllCompleted = displayItem.totalCount > 0 && displayItem.completedCount == displayItem.totalCount
                            val isAllFailed = displayItem.totalCount > 0 && required.all { it.isFailed }

                            val hasVisibleChildren = !folder.isCollapsed && contained.isNotEmpty()
                            items.add(
                                WidgetListItem.FolderHeader(
                                    folder = folder,
                                    totalCount = displayItem.totalCount,
                                    completedCount = displayItem.completedCount,
                                    isAllCompleted = isAllCompleted,
                                    isAllFailed = isAllFailed,
                                    hasVisibleChildren = hasVisibleChildren
                                )
                            )

                            if (hasVisibleChildren) {
                                contained.forEachIndexed { index, uiItem ->
                                    items.add(
                                        WidgetListItem.HabitItem(
                                            uiItem = uiItem,
                                            isNested = true,
                                            isLastInFolder = (index == contained.lastIndex),
                                            folderAllCompleted = isAllCompleted,
                                            folderAllFailed = isAllFailed
                                        )
                                    )
                                }
                            }
                        }
                        is com.example.ui.screens.today.TodayDisplayItem.LooseHabit -> {
                            items.add(WidgetListItem.HabitItem(uiItem = displayItem.uiItem, isNested = false))
                        }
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
            val isDark = com.example.widget.WidgetThemeHelper.isWidgetInDarkMode(context, widgetId)
            val isEInk = com.example.widget.WidgetThemeHelper.isEInkMode(context, widgetId)
            val cardFraction = com.example.widget.WidgetBitmapUtils.resolveCardOpacityFraction(
                widgetOpacity = currentWidgetOpacity,
                isDark = isDark,
                isEInk = isEInk
            )

            return when (val item = widgetItems[position]) {
                is WidgetListItem.FolderHeader -> renderFolderHeader(item, isDark, isEInk, cardFraction)
                is WidgetListItem.HabitItem -> renderHabitItem(item, isDark, isEInk, cardFraction)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    private fun renderFolderHeader(
        item: WidgetListItem.FolderHeader,
        isDark: Boolean,
        isEInk: Boolean = false,
        cardFraction: Float = 1f
    ): RemoteViews {
        val views = RemoteViews(context.packageName, if (isDark) R.layout.widget_folder_item else R.layout.widget_folder_item_light)
        val folder = item.folder

        val folderColorInt = getColorInt(folder.color)
        val folderBadgeBitmap = com.example.widget.WidgetBitmapUtils.drawFrequencyIconBadgeBitmap(
            context = context,
            iconName = folder.icon,
            colorInt = folderColorInt,
            isDark = isDark,
            isEInk = isEInk
        )
        views.setImageViewBitmap(R.id.widget_folder_icon, folderBadgeBitmap)
        views.setInt(R.id.widget_folder_icon, "setColorFilter", 0)

        views.setTextViewText(R.id.widget_folder_name, folder.name)
        views.setTextViewTextSize(R.id.widget_folder_name, android.util.TypedValue.COMPLEX_UNIT_SP, 14f)
        views.setTextColor(
            R.id.widget_folder_name,
            if (isEInk) 0xFF000000.toInt() else if (isDark) 0xFFF1F5F9.toInt() else 0xFF0F172A.toInt()
        )

        views.setTextViewText(R.id.widget_folder_count, "${item.completedCount}/${item.totalCount}")
        val countColor = when {
            item.isAllCompleted && item.totalCount > 0 -> if (isEInk) 0xFF047857.toInt() else 0xFF10B981.toInt()
            item.isAllFailed -> if (isEInk) 0xFFDC2626.toInt() else 0xFFEF4444.toInt()
            isEInk -> 0xFF222226.toInt()
            isDark -> 0xFF94A3B8.toInt()
            else -> 0xFF64748B.toInt()
        }
        views.setTextColor(R.id.widget_folder_count, countColor)

        val padH = dpToPx(10)
        val padTop = dpToPx(8)
        val padBottom = if (item.hasVisibleChildren) dpToPx(6) else dpToPx(8)
        views.setViewPadding(R.id.widget_folder_outer, 0, 0, 0, if (item.hasVisibleChildren) 0 else dpToPx(7))
        views.setViewPadding(R.id.widget_folder_layout, padH, padTop, padH, padBottom)

        val folderBgRes = if (item.hasVisibleChildren) {
            when {
                isEInk && item.isAllCompleted && item.totalCount > 0 -> R.drawable.widget_folder_top_completed_bg_eink
                isEInk && item.isAllFailed -> R.drawable.widget_folder_top_failed_bg_eink
                isEInk -> R.drawable.widget_folder_top_normal_bg_eink
                item.isAllCompleted && item.totalCount > 0 -> if (isDark) R.drawable.widget_folder_top_completed_bg else R.drawable.widget_folder_top_completed_bg_light
                item.isAllFailed -> if (isDark) R.drawable.widget_folder_top_failed_bg else R.drawable.widget_folder_top_failed_bg_light
                else -> if (isDark) R.drawable.widget_folder_top_normal_bg else R.drawable.widget_folder_top_normal_bg_light
            }
        } else {
            when {
                isEInk && item.isAllCompleted && item.totalCount > 0 -> R.drawable.widget_item_completed_bg_eink
                isEInk && item.isAllFailed -> R.drawable.widget_item_failed_bg_eink
                isEInk -> R.drawable.widget_item_normal_bg_eink
                item.isAllCompleted && item.totalCount > 0 -> if (isDark) R.drawable.widget_item_completed_bg else R.drawable.widget_item_completed_bg_light
                item.isAllFailed -> if (isDark) R.drawable.widget_item_failed_bg else R.drawable.widget_item_failed_bg_light
                else -> if (isDark) R.drawable.widget_item_normal_bg else R.drawable.widget_item_normal_bg_light
            }
        }
        val folderAlphaInt = when {
            isEInk -> 255
            item.hasVisibleChildren -> com.example.widget.WidgetBitmapUtils.resolveLayerListAlphaInt(cardFraction * 0.92f)
            else -> (cardFraction * 255f).toInt().coerceIn(0, 255)
        }
        views.setImageViewResource(R.id.widget_folder_bg, folderBgRes)
        views.setInt(R.id.widget_folder_bg, "setImageAlpha", folderAlphaInt)

        val chevronResId = if (folder.isCollapsed) R.drawable.ic_arrow_drop_down else R.drawable.ic_arrow_drop_up
        views.setImageViewResource(R.id.widget_folder_chevron, chevronResId)
        views.setInt(
            R.id.widget_folder_chevron,
            "setColorFilter",
            if (isEInk) 0xFF111115.toInt() else if (isDark) 0xFF94A3B8.toInt() else 0xFF64748B.toInt()
        )

        val checkResId = when {
            item.isAllCompleted && item.totalCount > 0 -> R.drawable.ic_widget_circle_checked
            item.isAllFailed -> R.drawable.ic_widget_failed_cross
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
        views.setOnClickFillInIntent(R.id.widget_folder_count, collapseIntent)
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
        item: WidgetListItem.HabitItem,
        isDark: Boolean,
        isEInk: Boolean = false,
        cardFraction: Float = 1f
    ): RemoteViews {
        val uiItem = item.uiItem
        val habit = uiItem.habit
        val log = logsMap[habit.id]
        val views = RemoteViews(context.packageName, if (isDark) R.layout.widget_habit_item else R.layout.widget_habit_item_light)

        val outerBottomGap = if (!item.isNested || item.isLastInFolder) dpToPx(7) else 0
        views.setViewPadding(R.id.widget_habit_outer, 0, 0, 0, outerBottomGap)

        val cardAlphaInt = if (isEInk) 255 else (cardFraction * 255f).toInt().coerceIn(0, 255)

        if (item.isNested) {
            val groupBgRes = if (item.isLastInFolder) {
                when {
                    isEInk && item.folderAllCompleted -> R.drawable.widget_folder_last_completed_bg_eink
                    isEInk && item.folderAllFailed -> R.drawable.widget_folder_last_failed_bg_eink
                    isEInk -> R.drawable.widget_folder_last_normal_bg_eink
                    item.folderAllCompleted -> if (isDark) R.drawable.widget_folder_last_completed_bg else R.drawable.widget_folder_last_completed_bg_light
                    item.folderAllFailed -> if (isDark) R.drawable.widget_folder_last_failed_bg else R.drawable.widget_folder_last_failed_bg_light
                    else -> if (isDark) R.drawable.widget_folder_last_normal_bg else R.drawable.widget_folder_last_normal_bg_light
                }
            } else {
                when {
                    isEInk && item.folderAllCompleted -> R.drawable.widget_folder_mid_completed_bg_eink
                    isEInk && item.folderAllFailed -> R.drawable.widget_folder_mid_failed_bg_eink
                    isEInk -> R.drawable.widget_folder_mid_normal_bg_eink
                    item.folderAllCompleted -> if (isDark) R.drawable.widget_folder_mid_completed_bg else R.drawable.widget_folder_mid_completed_bg_light
                    item.folderAllFailed -> if (isDark) R.drawable.widget_folder_mid_failed_bg else R.drawable.widget_folder_mid_failed_bg_light
                    else -> if (isDark) R.drawable.widget_folder_mid_normal_bg else R.drawable.widget_folder_mid_normal_bg_light
                }
            }
            val shellAlphaInt = if (isEInk) 255 else com.example.widget.WidgetBitmapUtils.resolveLayerListAlphaInt(cardFraction * 0.88f)
            views.setViewVisibility(R.id.widget_habit_group_bg, android.view.View.VISIBLE)
            views.setImageViewResource(R.id.widget_habit_group_bg, groupBgRes)
            views.setInt(R.id.widget_habit_group_bg, "setImageAlpha", shellAlphaInt)
            views.setViewPadding(
                R.id.widget_habit_card_box,
                dpToPx(4),
                0,
                dpToPx(4),
                if (item.isLastInFolder) dpToPx(5) else dpToPx(4)
            )
            views.setViewPadding(R.id.widget_habit_layout, dpToPx(8), dpToPx(7), dpToPx(8), dpToPx(7))
        } else {
            views.setViewVisibility(R.id.widget_habit_group_bg, android.view.View.GONE)
            views.setImageViewResource(R.id.widget_habit_group_bg, 0)
            views.setViewPadding(R.id.widget_habit_card_box, 0, 0, 0, 0)
            views.setViewPadding(R.id.widget_habit_layout, dpToPx(10), dpToPx(8), dpToPx(10), dpToPx(8))
        }

        val isPeriodicFrequency = com.example.data.PeriodicStreakCalculator.isPeriodicHabit(habit)
        val isPeriodicTargetReached = uiItem.isWeeklyTargetReached || uiItem.isMonthlyTargetReached || uiItem.isYearlyTargetReached || uiItem.isCustomTargetReached
        val isTodayCompleted = uiItem.isCompleted
        val isPeriodicTargetOnly = isPeriodicFrequency && isPeriodicTargetReached && !isTodayCompleted && !uiItem.isRest
        val isPeriodicBufferOptional = uiItem.isPeriodicBufferOptional

        val bgRes = if (item.isNested) {
            when {
                isEInk && uiItem.isPaused -> R.drawable.widget_nested_item_paused_bg_eink
                isEInk && isTodayCompleted -> R.drawable.widget_nested_item_completed_bg_eink
                isEInk && uiItem.isRest -> R.drawable.widget_nested_item_rest_bg_eink
                isEInk && uiItem.isFailed -> R.drawable.widget_nested_item_failed_bg_eink
                isEInk -> R.drawable.widget_nested_item_normal_bg_eink
                uiItem.isPaused -> if (isDark) R.drawable.widget_nested_item_paused_bg else R.drawable.widget_nested_item_paused_bg_light
                isTodayCompleted -> if (isDark) R.drawable.widget_nested_item_completed_bg else R.drawable.widget_nested_item_completed_bg_light
                uiItem.isRest -> if (isDark) R.drawable.widget_nested_item_rest_bg else R.drawable.widget_nested_item_rest_bg_light
                uiItem.isFailed -> if (isDark) R.drawable.widget_nested_item_failed_bg else R.drawable.widget_nested_item_failed_bg_light
                else -> if (isDark) R.drawable.widget_nested_item_normal_bg else R.drawable.widget_nested_item_normal_bg_light
            }
        } else {
            when {
                isEInk && uiItem.isPaused -> R.drawable.widget_item_paused_bg_eink
                isEInk && isTodayCompleted -> R.drawable.widget_item_completed_bg_eink
                isEInk && uiItem.isRest -> R.drawable.widget_item_rest_bg_eink
                isEInk && uiItem.isFailed -> R.drawable.widget_item_failed_bg_eink
                isEInk -> R.drawable.widget_item_normal_bg_eink
                uiItem.isPaused -> if (isDark) R.drawable.widget_item_paused_bg else R.drawable.widget_item_paused_bg_light
                isTodayCompleted -> if (isDark) R.drawable.widget_item_completed_bg else R.drawable.widget_item_completed_bg_light
                uiItem.isRest -> if (isDark) R.drawable.widget_item_rest_bg else R.drawable.widget_item_rest_bg_light
                uiItem.isFailed -> if (isDark) R.drawable.widget_item_failed_bg else R.drawable.widget_item_failed_bg_light
                else -> if (isDark) R.drawable.widget_item_normal_bg else R.drawable.widget_item_normal_bg_light
            }
        }
        views.setImageViewResource(R.id.widget_habit_bg, bgRes)
        views.setInt(R.id.widget_habit_bg, "setImageAlpha", cardAlphaInt)

        val habitColorInt = if (uiItem.isPaused) {
            getColorInt("orange")
        } else {
            getColorInt(habit.color)
        }
        val habitBadgeBitmap = com.example.widget.WidgetBitmapUtils.drawFrequencyIconBadgeBitmap(
            context = context,
            iconName = habit.icon,
            colorInt = habitColorInt,
            isDark = isDark,
            isEInk = isEInk
        )
        views.setImageViewBitmap(R.id.widget_habit_icon, habitBadgeBitmap)
        views.setInt(R.id.widget_habit_icon, "setColorFilter", 0)
        views.setViewVisibility(R.id.widget_habit_icon, android.view.View.VISIBLE)

        val isNumerical = (habit.type == "NUMBER" || habit.type == "NUMERICAL" || (habit.targetValue > 1f && habit.type != "BINARY"))

        val suffix = when {
            uiItem.isBonusDay -> " ★"
            uiItem.isSwappedDay -> " ⇄"
            else -> ""
        }
        val nameText = "${habit.name}$suffix"
        views.setTextViewText(R.id.widget_habit_name, nameText)
        views.setTextViewTextSize(R.id.widget_habit_name, android.util.TypedValue.COMPLEX_UNIT_SP, 14f)
        views.setTextColor(
            R.id.widget_habit_name,
            if (isEInk) 0xFF000000.toInt() else if (isDark) 0xFFF1F5F9.toInt() else 0xFF0F172A.toInt()
        )

        val subtitleParts = mutableListOf<String>()
        if (isNumerical) {
            val currentVal = if (uiItem.isFailed && !habit.isNegative) {
                0f
            } else {
                (log?.value?.takeIf { it > 0f } ?: 0f) + uiItem.carriedProgressOffset
            }
            val effectiveTarget = if (log?.isMinimalViable == true && habit.minimalViableValue != null) {
                habit.minimalViableValue
            } else {
                habit.targetValue
            }
            val unitSuffix = if (habit.unit.isNotBlank()) " ${habit.unit.trim()}" else ""
            subtitleParts.add("${formatCompactWidgetNumber(currentVal)} / ${formatCompactWidgetNumber(effectiveTarget)}$unitSuffix")
        }
        val subtitleText = subtitleParts.joinToString(" · ")
        if (subtitleText.isNotEmpty()) {
            views.setViewVisibility(R.id.widget_habit_subtitle, android.view.View.VISIBLE)
            views.setTextViewText(R.id.widget_habit_subtitle, subtitleText)
            val subtitleColor = when {
                isEInk && (isTodayCompleted || uiItem.isRest) -> 0xFF047857.toInt()
                isEInk && uiItem.isFailed -> 0xFFDC2626.toInt()
                isEInk && uiItem.isPaused -> 0xFFD97706.toInt()
                isEInk -> 0xFF222226.toInt()
                isDark && (isTodayCompleted || uiItem.isRest) -> 0xFF6EE7B7.toInt()
                isDark && uiItem.isFailed -> 0xFFFCA5A5.toInt()
                isDark -> 0xFF94A3B8.toInt()
                isTodayCompleted || uiItem.isRest -> 0xFF047857.toInt()
                uiItem.isFailed -> 0xFFDC2626.toInt()
                else -> 0xFF64748B.toInt()
            }
            views.setTextColor(R.id.widget_habit_subtitle, subtitleColor)
        } else {
            views.setViewVisibility(R.id.widget_habit_subtitle, android.view.View.GONE)
        }

        val optionalIcon = when {
            isEInk && isNumerical -> R.drawable.ic_widget_circle_plus_optional_eink
            isEInk -> R.drawable.ic_widget_circle_optional_eink
            isNumerical -> R.drawable.ic_widget_circle_plus_optional
            else -> R.drawable.ic_widget_circle_optional
        }

        val checkIcon = when {
            uiItem.isPaused -> R.drawable.ic_widget_circle_paused
            uiItem.isFailed -> R.drawable.ic_widget_failed_cross
            uiItem.isRest -> R.drawable.ic_widget_circle_rest
            isTodayCompleted -> R.drawable.ic_widget_circle_checked
            isPeriodicTargetOnly -> if (isNumerical) R.drawable.ic_widget_circle_plus_checked else R.drawable.ic_widget_circle_weekly_done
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
        views.setOnClickFillInIntent(R.id.widget_habit_subtitle, openAppIntent)
        views.setOnClickFillInIntent(R.id.widget_habit_layout, openAppIntent)

        return views
    }

    private fun formatCompactWidgetNumber(value: Float): String {
        val rounded = value.toLong()
        return if (kotlin.math.abs(value - rounded.toFloat()) < 0.01f) {
            rounded.toString()
        } else {
            String.format(Locale.US, "%.1f", value).trimEnd('0').trimEnd('.')
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * context.resources.displayMetrics.density).toInt()
    }

    override fun getLoadingView(): RemoteViews? = null

    override fun getViewTypeCount(): Int = 4

    override fun getItemId(position: Int): Long = position.toLong()

    override fun hasStableIds(): Boolean = false

    private fun getColorInt(colorName: String): Int {
        return com.example.widget.WidgetBitmapUtils.getColorInt(colorName)
    }
}

