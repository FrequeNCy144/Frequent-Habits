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
import com.example.data.getPeriodicTargetCount
import com.example.data.isCalendarPeriodicMode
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
        val habit: Habit,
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
                val allHabits = db.habitDao().getAllHabitsRaw()
                allLogsList = db.habitDao().getAllLogsRaw()

                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val todayStr = sdf.format(Date())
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
                        val completedCount = contained.count { it.isCompleted }
                        val isAllCompleted = completedCount == contained.size && contained.isNotEmpty()
                        val isAllFailed = contained.isNotEmpty() && contained.all { it.isFailed }

                        items.add(
                            WidgetListItem.FolderHeader(
                                folder = folder,
                                totalCount = contained.size,
                                completedCount = completedCount,
                                isAllCompleted = isAllCompleted,
                                isAllFailed = isAllFailed
                            )
                        )

                        if (!folder.isCollapsed) {
                            contained.forEach { uiItem ->
                                items.add(
                                    WidgetListItem.HabitItem(
                                        habit = uiItem.habit,
                                        isNested = true,
                                        folderColor = folder.color
                                    )
                                )
                            }
                        }
                    } else {
                        val uiItem = payload as com.example.data.HabitUiItem
                        items.add(WidgetListItem.HabitItem(habit = uiItem.habit, isNested = false))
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
                is WidgetListItem.HabitItem -> renderHabitItem(item.habit, item.isNested, item.folderColor, isDark, isEInk)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    private fun renderFolderHeader(item: WidgetListItem.FolderHeader, isDark: Boolean, isEInk: Boolean = false): RemoteViews {
        val views = RemoteViews(context.packageName, if (isDark) R.layout.widget_folder_item else R.layout.widget_folder_item_light)
        val folder = item.folder

        val folderColorInt = getColorInt(folder.color)
        val iconResId = com.example.ui.HabitIconMapping.getIconDrawableId(folder.icon)
        views.setImageViewResource(R.id.widget_folder_icon, iconResId)
        views.setInt(R.id.widget_folder_icon, "setColorFilter", folderColorInt)

        views.setTextViewText(R.id.widget_folder_name, folder.name)
        val widgetScale = com.example.data.WidgetPreferences.getWidgetScale(context)
        views.setTextViewTextSize(R.id.widget_folder_name, android.util.TypedValue.COMPLEX_UNIT_SP, 14f * widgetScale)
        views.setTextColor(R.id.widget_folder_name, if (isEInk) 0xFF000000.toInt() else if (isDark) 0xFFE4E3EC.toInt() else 0xFF111115.toInt())

        val fPadV = dpToPx((6 * widgetScale).toInt().coerceAtLeast(4))
        val fPadH = dpToPx((10 * widgetScale).toInt().coerceAtLeast(8))
        views.setViewPadding(R.id.widget_folder_layout, fPadH, fPadV, fPadH, fPadV)

        val chevronResId = if (folder.isCollapsed) R.drawable.ic_arrow_drop_down else R.drawable.ic_arrow_drop_up
        views.setImageViewResource(R.id.widget_folder_chevron, chevronResId)
        views.setInt(R.id.widget_folder_chevron, "setColorFilter", if (isEInk) 0xFF000000.toInt() else if (isDark) 0xFF9E9E9E.toInt() else 0xFF757575.toInt())

        val checkResId = when {
            item.isAllCompleted && item.totalCount > 0 -> R.drawable.ic_widget_circle_checked
            item.isAllFailed -> R.drawable.ic_widget_failed_cross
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
        habit: Habit,
        isNested: Boolean,
        folderColor: String?,
        isDark: Boolean,
        isEInk: Boolean = false
    ): RemoteViews {
        val log = logsMap[habit.id]
        val views = RemoteViews(context.packageName, if (isDark) R.layout.widget_habit_item else R.layout.widget_habit_item_light)

        val widgetScale = com.example.data.WidgetPreferences.getWidgetScale(context)
        val padV = dpToPx((8 * widgetScale).toInt().coerceAtLeast(6))
        val padH = dpToPx((10 * widgetScale).toInt().coerceAtLeast(8))
        val padLeft = if (isNested) dpToPx((16 * widgetScale).toInt().coerceAtLeast(14)) else padH

        if (isNested) {
            views.setViewVisibility(R.id.widget_folder_indicator, android.view.View.VISIBLE)
            val fColorInt = getColorInt(folderColor ?: "purple")
            views.setInt(R.id.widget_folder_indicator, "setBackgroundColor", fColorInt)
        } else {
            views.setViewVisibility(R.id.widget_folder_indicator, android.view.View.GONE)
        }
        views.setViewPadding(R.id.widget_habit_layout, padLeft, padV, padH, padV)

        var isPeriodicTargetReached = false
        var weeklySumVal = 0f
        var monthlySumVal = 0f
        var weeklyCountVal = 0
        var monthlyCountVal = 0
        var weeklyTargetVal = 0
        var monthlyTargetVal = 0

        if (habit.frequency == "TIMES_WEEKLY") {
            val isCalendar = habit.isCalendarPeriodicMode()
            val weeklyTarget = habit.getPeriodicTargetCount(3)
            weeklyTargetVal = weeklyTarget
            val curDate = try { java.time.LocalDate.parse(selectedDate) } catch (e: Exception) { java.time.LocalDate.now() }
            val startOfWindow = if (isCalendar) {
                curDate.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
            } else {
                curDate.minusDays(6)
            }
            val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
            val habitStartDate = try {
                java.time.Instant.ofEpochMilli(validStartMillis.coerceAtLeast(946684800000L)).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            } catch (e: Exception) { curDate }

            val effectiveStart = if (startOfWindow.isBefore(habitStartDate)) habitStartDate else startOfWindow
            val daysInWindow = (java.time.temporal.ChronoUnit.DAYS.between(effectiveStart, curDate) + 1).toInt().coerceIn(1, 7)

            if (habit.type == "NUMBER" && habit.isAggregateSum) {
                val startStr = effectiveStart.toString()
                val endStr = curDate.toString()
                val habitLogsInWindow = allLogsList.filter { l ->
                    l.habitId == habit.id && l.date >= startStr && l.date <= endStr
                }
                weeklySumVal = habitLogsInWindow.filter { !it.isPaused }.sumOf { it.value.toDouble() }.toFloat()
                val effectiveTarget = habit.targetValue
                isPeriodicTargetReached = if (habit.isNegative) {
                    weeklySumVal <= effectiveTarget
                } else {
                    weeklySumVal >= effectiveTarget
                }
            } else {
                val effectiveTarget = weeklyTarget
                weeklyTargetVal = effectiveTarget
                if (habit.isNegative) {
                    val habitLogsMap = allLogsList.filter { it.habitId == habit.id }.associateBy { it.date }
                    var cleanInWindow = 0
                    var pausedInWindow = 0
                    var dDate = effectiveStart
                    while (!dDate.isAfter(curDate)) {
                        val l = habitLogsMap[dDate.toString()]
                        if (l?.isPaused == true) pausedInWindow++
                        else if (l == null || com.example.data.isLogCompleted(habit, l)) cleanInWindow++
                        dDate = dDate.plusDays(1)
                    }
                    weeklyCountVal = cleanInWindow
                    val adjustedTarget = (effectiveTarget - pausedInWindow).coerceAtLeast(1)
                    isPeriodicTargetReached = cleanInWindow >= adjustedTarget
                } else {
                    val startStr = effectiveStart.toString()
                    val endStr = curDate.toString()
                    val habitLogsInWindow = allLogsList.filter { l ->
                        l.habitId == habit.id && l.date >= startStr && l.date <= endStr
                    }
                    val pausedInWindow = habitLogsInWindow.count { it.isPaused }
                    weeklyCountVal = habitLogsInWindow.count { !it.isPaused && com.example.data.isLogCompleted(habit, it) }
                    val adjustedTarget = (effectiveTarget - pausedInWindow).coerceAtLeast(1)
                    isPeriodicTargetReached = weeklyCountVal >= adjustedTarget
                }
            }
        } else if (habit.frequency == "TIMES_MONTHLY") {
            val isCalendar = habit.isCalendarPeriodicMode()
            val monthlyTarget = habit.getPeriodicTargetCount(15)
            monthlyTargetVal = monthlyTarget
            val curDate = try { java.time.LocalDate.parse(selectedDate) } catch (e: Exception) { java.time.LocalDate.now() }
            val startOfWindow = if (isCalendar) {
                curDate.withDayOfMonth(1)
            } else {
                curDate.minusDays(29)
            }
            val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
            val habitStartDate = try {
                java.time.Instant.ofEpochMilli(validStartMillis.coerceAtLeast(946684800000L)).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            } catch (e: Exception) { curDate }

            val effectiveStart = if (startOfWindow.isBefore(habitStartDate)) habitStartDate else startOfWindow
            val daysInWindow = (java.time.temporal.ChronoUnit.DAYS.between(effectiveStart, curDate) + 1).toInt().coerceIn(1, 30)

            if (habit.type == "NUMBER" && habit.isAggregateSum) {
                val startStr = effectiveStart.toString()
                val endStr = curDate.toString()
                val habitLogsInWindow = allLogsList.filter { l ->
                    l.habitId == habit.id && l.date >= startStr && l.date <= endStr
                }
                monthlySumVal = habitLogsInWindow.filter { !it.isPaused }.sumOf { it.value.toDouble() }.toFloat()
                val effectiveTarget = habit.targetValue
                isPeriodicTargetReached = if (habit.isNegative) {
                    monthlySumVal <= effectiveTarget
                } else {
                    monthlySumVal >= effectiveTarget
                }
            } else {
                val effectiveTarget = monthlyTarget
                monthlyTargetVal = effectiveTarget
                if (habit.isNegative) {
                    val habitLogsMap = allLogsList.filter { it.habitId == habit.id }.associateBy { it.date }
                    var cleanInWindow = 0
                    var pausedInWindow = 0
                    var dDate = effectiveStart
                    while (!dDate.isAfter(curDate)) {
                        val l = habitLogsMap[dDate.toString()]
                        if (l?.isPaused == true) pausedInWindow++
                        else if (l == null || com.example.data.isLogCompleted(habit, l)) cleanInWindow++
                        dDate = dDate.plusDays(1)
                    }
                    monthlyCountVal = cleanInWindow
                    val adjustedTarget = (effectiveTarget - pausedInWindow).coerceAtLeast(1)
                    isPeriodicTargetReached = cleanInWindow >= adjustedTarget
                } else {
                    val startStr = effectiveStart.toString()
                    val endStr = curDate.toString()
                    val habitLogsInWindow = allLogsList.filter { l ->
                        l.habitId == habit.id && l.date >= startStr && l.date <= endStr
                    }
                    val pausedInWindow = habitLogsInWindow.count { it.isPaused }
                    monthlyCountVal = habitLogsInWindow.count { !it.isPaused && com.example.data.isLogCompleted(habit, it) }
                    val adjustedTarget = (effectiveTarget - pausedInWindow).coerceAtLeast(1)
                    isPeriodicTargetReached = monthlyCountVal >= adjustedTarget
                }
            }
        } else if (habit.frequency == "TIMES_YEARLY") {
            val isCalendar = habit.isCalendarPeriodicMode()
            val yearlyTarget = habit.getPeriodicTargetCount(50)
            val curDate = try { java.time.LocalDate.parse(selectedDate) } catch (e: Exception) { java.time.LocalDate.now() }
            val startOfWindow = if (isCalendar) curDate.withDayOfYear(1) else curDate.minusDays(364)
            val startStr = startOfWindow.toString()
            val endStr = curDate.toString()
            val habitLogsInWindow = allLogsList.filter { l ->
                l.habitId == habit.id && l.date >= startStr && l.date <= endStr
            }
            if (habit.type == "NUMBER" && habit.isAggregateSum) {
                val sumVal = habitLogsInWindow.filter { !it.isPaused }.sumOf { it.value.toDouble() }.toFloat()
                isPeriodicTargetReached = if (habit.isNegative) sumVal <= habit.targetValue else sumVal >= habit.targetValue
            } else {
                val pausedInWindow = habitLogsInWindow.count { it.isPaused }
                val completedCount = habitLogsInWindow.count { !it.isPaused && com.example.data.isLogCompleted(habit, it) }
                val adjustedTarget = (yearlyTarget - pausedInWindow).coerceAtLeast(1)
                isPeriodicTargetReached = completedCount >= adjustedTarget
            }
        }

        val status = com.example.data.getLogStatus(habit, log, selectedDate, "1970-01-01", selectedDate, isPeriodicTargetReached)
        val isTodayCompleted = log != null && com.example.data.isLogCompleted(habit, log)
        val isPeriodicFrequency = habit.frequency == "TIMES_WEEKLY" || habit.frequency == "TIMES_MONTHLY" || habit.frequency == "TIMES_YEARLY"
        val isPeriodicTargetOnly = isPeriodicFrequency && isPeriodicTargetReached && !isTodayCompleted

        val bgRes = when {
            isEInk && isTodayCompleted -> R.drawable.widget_item_completed_bg_eink
            isEInk -> R.drawable.widget_item_normal_bg_eink
            status == "PAUSED" -> if (isDark) R.drawable.widget_item_paused_bg else R.drawable.widget_item_paused_bg_light
            isTodayCompleted -> if (isDark) R.drawable.widget_item_completed_bg else R.drawable.widget_item_completed_bg_light
            status == "FAILED" -> if (isDark) R.drawable.widget_item_failed_bg else R.drawable.widget_item_failed_bg_light
            else -> if (isDark) R.drawable.widget_item_normal_bg else R.drawable.widget_item_normal_bg_light
        }
        views.setInt(R.id.widget_habit_layout, "setBackgroundResource", bgRes)

        val habitColorInt = if (status == "PAUSED") {
            getColorInt("orange")
        } else {
            getColorInt(habit.color)
        }
        val iconResId = com.example.ui.HabitIconMapping.getIconDrawableId(habit.icon)
        views.setImageViewResource(R.id.widget_habit_icon, iconResId)
        views.setInt(R.id.widget_habit_icon, "setColorFilter", habitColorInt)
        views.setViewVisibility(R.id.widget_habit_icon, android.view.View.VISIBLE)

        val currentVal = when (log?.value) {
            null -> 0f
            -1f -> 0f
            -2f -> habit.targetValue
            else -> log.value
        }

        val isNumerical = (habit.type == "NUMBER" || habit.type == "NUMERICAL")

        val nameText = habit.name
        views.setTextViewText(R.id.widget_habit_name, nameText)
        views.setTextViewTextSize(R.id.widget_habit_name, android.util.TypedValue.COMPLEX_UNIT_SP, 14f * widgetScale)
        views.setTextColor(R.id.widget_habit_name, if (isEInk) 0xFF000000.toInt() else if (isDark) 0xFFE4E3EC.toInt() else 0xFF111115.toInt())

        val isLimitFailed = habit.isNegative && isNumerical && (
            (habit.frequency == "TIMES_WEEKLY" && weeklySumVal > habit.targetValue) ||
            (habit.frequency == "TIMES_MONTHLY" && monthlySumVal > habit.targetValue) ||
            (habit.frequency != "TIMES_YEARLY" && habit.frequency != "TIMES_WEEKLY" && habit.frequency != "TIMES_MONTHLY" && currentVal > habit.targetValue)
        )

        val checkIcon = when {
            status == "PAUSED" -> R.drawable.ic_widget_circle_paused
            status == "FAILED" || isLimitFailed -> R.drawable.ic_widget_failed_cross
            isTodayCompleted -> R.drawable.ic_widget_circle_checked
            isPeriodicTargetOnly -> if (isNumerical) R.drawable.ic_widget_circle_plus_checked else R.drawable.ic_widget_circle_weekly_done
            isNumerical -> R.drawable.ic_widget_circle_plus
            else -> R.drawable.ic_widget_circle_unchecked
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
            is WidgetListItem.HabitItem -> item.habit.id.toLong()
        }
    }

    override fun hasStableIds(): Boolean = true

    private fun getColorInt(colorName: String): Int {
        return com.example.widget.WidgetBitmapUtils.getColorInt(colorName)
    }
}

