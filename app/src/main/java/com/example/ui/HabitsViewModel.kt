package com.example.ui

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.HabitWidgetProvider
import com.example.data.*
import com.example.ui.theme.updateAccentColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

open class HabitsViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        const val CURRENT_ONBOARDING_VERSION = 2
        const val PREF_ONBOARDING_VERSION = "onboarding_version_completed"
    }

    internal val sharedPrefs: SharedPreferences =
        application.getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)

    private val database = AppDatabase.getDatabase(application)
    internal val repository = HabitRepository(database.habitDao(), application)

    // User / Profile
    internal val avatarFile = File(application.filesDir, "profile_avatar.jpg")
    internal val _userName = MutableStateFlow(
        sharedPrefs.safeGetString("user_name", "").let { if (it == "Inlitx") "" else it }
    )
    val userName: StateFlow<String> = _userName.asStateFlow()

    internal val _profileImageUri = MutableStateFlow(
        when {
            avatarFile.exists() && avatarFile.length() > 0 -> Uri.fromFile(avatarFile).toString()
            else -> {
                val pUri = sharedPrefs.safeGetString("profile_image_uri", "")
                if (pUri.startsWith("file://")) {
                    val f = File(pUri.removePrefix("file://"))
                    if (f.exists() && f.length() > 0) pUri else ""
                } else pUri
            }
        }
    )
    val profileImageUri: StateFlow<String> = _profileImageUri.asStateFlow()

    internal val _pendingWidgetHabitId = MutableStateFlow<Int?>(null)
    val pendingWidgetHabitId: StateFlow<Int?> = _pendingWidgetHabitId.asStateFlow()

    internal val _smartInsightDismissedDate = MutableStateFlow(
        sharedPrefs.safeGetString("smart_insight_dismissed_date", "")
    )
    val smartInsightDismissedDate: StateFlow<String> = _smartInsightDismissedDate.asStateFlow()

    internal val _dismissedGoalIds = MutableStateFlow(
        sharedPrefs.safeGetStringSet("dismissed_goal_dialog_ids", emptySet())
            .mapNotNull { it.toIntOrNull() }.toSet()
    )
    val dismissedGoalIds: StateFlow<Set<Int>> = _dismissedGoalIds.asStateFlow()

    // Achievement Notification State
    internal val _newlyUnlockedAchievement = MutableStateFlow<com.example.data.UnlockedAchievementInfo?>(null)
    val newlyUnlockedAchievement: StateFlow<com.example.data.UnlockedAchievementInfo?> = _newlyUnlockedAchievement.asStateFlow()
    internal val achievementQueue = MutableStateFlow<List<com.example.data.UnlockedAchievementInfo>>(emptyList())
    internal var knownUnlockedAchievementIds: MutableSet<String>? = null

    internal val _justCompletedHabitEvent = MutableStateFlow<Pair<Int, Long>?>(null)
    val justCompletedHabitEvent: StateFlow<Pair<Int, Long>?> = _justCompletedHabitEvent.asStateFlow()

    // Preferences
    internal val _language = MutableStateFlow(sharedPrefs.safeGetString("language", "en"))
    val language: StateFlow<String> = _language.asStateFlow()

    internal val _accentColorName = MutableStateFlow(sharedPrefs.safeGetString("accent_color_name", "PURPLE"))
    val accentColorName: StateFlow<String> = _accentColorName.asStateFlow()

    internal val _themeMode = MutableStateFlow(
        try {
            sharedPrefs.getString("theme_mode", null) ?: if (sharedPrefs.contains("dark_mode_enabled")) {
                if (sharedPrefs.safeGetBoolean("dark_mode_enabled", true)) "DARK" else "LIGHT"
            } else {
                "DARK"
            }
        } catch (_: Throwable) {
            "DARK"
        }
    )
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    internal val _darkModeEnabled = MutableStateFlow(sharedPrefs.safeGetBoolean("dark_mode_enabled", true))
    val darkModeEnabled: StateFlow<Boolean> = _darkModeEnabled.asStateFlow()

    internal val _eInkModeEnabled = MutableStateFlow(
        com.example.data.EInkPreferences.isEInkModeEnabled(application)
    )
    val eInkModeEnabled: StateFlow<Boolean> = _eInkModeEnabled.asStateFlow()

    internal val _widgetOpacity = MutableStateFlow(sharedPrefs.safeGetFloat("widget_opacity", 0.9f))
    val widgetOpacity: StateFlow<Float> = _widgetOpacity.asStateFlow()

    internal val _vibrationEnabled = MutableStateFlow(sharedPrefs.safeGetBoolean("vibration_enabled", true))
    val vibrationEnabled: StateFlow<Boolean> = _vibrationEnabled.asStateFlow()

    internal val _infoCardsEnabled = MutableStateFlow(sharedPrefs.safeGetBoolean("info_cards_enabled", true))
    val infoCardsEnabled: StateFlow<Boolean> = _infoCardsEnabled.asStateFlow()

    val isSyncing: StateFlow<Boolean> = com.example.data.sync.WebDavSyncManager.isSyncing

    internal val _isWebDavConfigured = MutableStateFlow(
        com.example.data.sync.WebDavSyncPreferences.isConfigured(application)
    )
    val isWebDavConfigured: StateFlow<Boolean> = _isWebDavConfigured.asStateFlow()

    internal val _syncErrorLog = MutableStateFlow<String?>(null)
    val syncErrorLog: StateFlow<String?> = _syncErrorLog.asStateFlow()

    fun dismissSyncErrorLog() {
        _syncErrorLog.value = null
    }

    fun refreshWebDavConfigured() {
        _isWebDavConfigured.value = com.example.data.sync.WebDavSyncPreferences.isConfigured(getApplication())
    }

    internal val _coloredFolderCardsEnabled = MutableStateFlow(sharedPrefs.safeGetBoolean("colored_folder_cards_enabled", true))
    val coloredFolderCardsEnabled: StateFlow<Boolean> = _coloredFolderCardsEnabled.asStateFlow()

    internal val _christmasDecorEnabled = MutableStateFlow(sharedPrefs.safeGetBoolean("christmas_decor_enabled", true))
    val christmasDecorEnabled: StateFlow<Boolean> = _christmasDecorEnabled.asStateFlow()

    internal val _newYearsEveDecorEnabled = MutableStateFlow(sharedPrefs.safeGetBoolean("new_years_eve_decor_enabled", true))
    val newYearsEveDecorEnabled: StateFlow<Boolean> = _newYearsEveDecorEnabled.asStateFlow()

    internal val _moveCompletedToBottom = MutableStateFlow(sharedPrefs.safeGetBoolean("move_completed_to_bottom", false))
    val moveCompletedToBottom: StateFlow<Boolean> = _moveCompletedToBottom.asStateFlow()

    internal val _reviewNotificationsEnabled = MutableStateFlow(sharedPrefs.safeGetBoolean("notifications_enabled", true))
    val reviewNotificationsEnabled: StateFlow<Boolean> = _reviewNotificationsEnabled.asStateFlow()

    internal val _dismissedReviews = MutableStateFlow<Set<String>>(
        sharedPrefs.safeGetStringSet("dismissed_reviews", emptySet())
    )
    val dismissedReviews: StateFlow<Set<String>> = _dismissedReviews.asStateFlow()

    internal val _insightNotificationsEnabled = MutableStateFlow(sharedPrefs.safeGetBoolean("insight_notifications_enabled", true))
    val insightNotificationsEnabled: StateFlow<Boolean> = _insightNotificationsEnabled.asStateFlow()

    internal val _smartInsightsInAppEnabled = MutableStateFlow(sharedPrefs.safeGetBoolean("smart_insights_in_app_enabled", true))
    val smartInsightsInAppEnabled: StateFlow<Boolean> = _smartInsightsInAppEnabled.asStateFlow()

    internal val _catchUpInsightsEnabled = MutableStateFlow(sharedPrefs.safeGetBoolean("catch_up_insights_enabled", true))
    val catchUpInsightsEnabled: StateFlow<Boolean> = _catchUpInsightsEnabled.asStateFlow()

    internal val _monthlyReviewEnabled = MutableStateFlow(sharedPrefs.safeGetBoolean("monthly_review_enabled", true))
    val monthlyReviewEnabled: StateFlow<Boolean> = _monthlyReviewEnabled.asStateFlow()

    internal val _yearlyReviewEnabled = MutableStateFlow(sharedPrefs.safeGetBoolean("yearly_review_enabled", true))
    val yearlyReviewEnabled: StateFlow<Boolean> = _yearlyReviewEnabled.asStateFlow()

    internal val _deepLinkReviewMonth = MutableStateFlow<Pair<Int, Int>?>(null)
    val deepLinkReviewMonth: StateFlow<Pair<Int, Int>?> = _deepLinkReviewMonth.asStateFlow()

    internal val _deepLinkReviewYear = MutableStateFlow<Int?>(null)
    val deepLinkReviewYear: StateFlow<Int?> = _deepLinkReviewYear.asStateFlow()

    internal val _hasOnboarded = MutableStateFlow(
        sharedPrefs.safeGetBoolean("has_onboarded", false) &&
            sharedPrefs.safeGetInt(PREF_ONBOARDING_VERSION, 0) >= CURRENT_ONBOARDING_VERSION
    )
    val hasOnboarded: StateFlow<Boolean> = _hasOnboarded.asStateFlow()

    internal val _hasCompletedInitialOnboarding = MutableStateFlow(
        sharedPrefs.safeGetBoolean("has_completed_initial_onboarding", false) ||
            sharedPrefs.safeGetBoolean("has_onboarded", false)
    )
    val hasCompletedInitialOnboarding: StateFlow<Boolean> = _hasCompletedInitialOnboarding.asStateFlow()

    internal val _showFirstHabitSymbolLegend = MutableStateFlow(false)
    val showFirstHabitSymbolLegend: StateFlow<Boolean> = _showFirstHabitSymbolLegend.asStateFlow()

    internal val _showFirstMissedDayGuide = MutableStateFlow(false)
    val showFirstMissedDayGuide: StateFlow<Boolean> = _showFirstMissedDayGuide.asStateFlow()

    internal val _openCatchUpSheetEvent = MutableStateFlow(0)
    val openCatchUpSheetEvent: StateFlow<Int> = _openCatchUpSheetEvent.asStateFlow()

    internal val _backupFolderUri = MutableStateFlow(sharedPrefs.safeGetString("backup_folder_uri", ""))
    val backupFolderUri: StateFlow<String> = _backupFolderUri.asStateFlow()

    internal val _syncStatus = MutableStateFlow<String?>(null)
    val syncStatus: StateFlow<String?> = _syncStatus.asStateFlow()

    internal val _csvPreviewState = MutableStateFlow<CsvImportPreview?>(null)
    val csvPreviewState: StateFlow<CsvImportPreview?> = _csvPreviewState.asStateFlow()

    internal val _isAnalyzingCsv = MutableStateFlow(false)
    val isAnalyzingCsv: StateFlow<Boolean> = _isAnalyzingCsv.asStateFlow()

    internal val _gameMode = MutableStateFlow(sharedPrefs.safeGetString("game_mode", "FREE"))
    val gameMode: StateFlow<String> = _gameMode.asStateFlow()

    internal val _unlockedStorySlots = MutableStateFlow(sharedPrefs.safeGetInt("unlocked_story_slots", 1))
    val unlockedStorySlots: StateFlow<Int> = _unlockedStorySlots.asStateFlow()

    internal val _storyModeCompleted = MutableStateFlow(sharedPrefs.safeGetBoolean("story_mode_completed", false))
    val storyModeCompleted: StateFlow<Boolean> = _storyModeCompleted.asStateFlow()

    internal val _storyModeExited = MutableStateFlow(
        sharedPrefs.safeGetBoolean(StoryModeEngine.PREF_STORY_EXITED, false) ||
            sharedPrefs.safeGetBoolean("story_mode_completed", false)
    )
    val storyModeExited: StateFlow<Boolean> = _storyModeExited.asStateFlow()

    internal val _storyCycleStartDate = MutableStateFlow(
        sharedPrefs.safeGetString(StoryModeEngine.PREF_CYCLE_START_DATE, "")
    )
    val storyCycleStartDate: StateFlow<String> = _storyCycleStartDate.asStateFlow()

    internal val _storyMilestoneEvent = MutableStateFlow<StoryMilestoneEvent?>(null)
    val storyMilestoneEvent: StateFlow<StoryMilestoneEvent?> = _storyMilestoneEvent.asStateFlow()

    internal val _suppressTooManyHabitsWarning = MutableStateFlow(
        sharedPrefs.safeGetBoolean("suppress_too_many_habits_warning", false)
    )
    val suppressTooManyHabitsWarning: StateFlow<Boolean> = _suppressTooManyHabitsWarning.asStateFlow()

    internal val _notificationsEnabled = MutableStateFlow(sharedPrefs.safeGetBoolean("reminder_enabled", false))
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    private val _editingHabit = MutableStateFlow<Habit?>(null)
    val editingHabit: StateFlow<Habit?> = _editingHabit.asStateFlow()

    fun setEditingHabit(habit: Habit?) {
        _editingHabit.value = habit
    }

    internal val _notificationsHour = MutableStateFlow(sharedPrefs.safeGetInt("reminder_hour", 18))
    val notificationsHour: StateFlow<Int> = _notificationsHour.asStateFlow()

    internal val _notificationsMinute = MutableStateFlow(sharedPrefs.safeGetInt("reminder_minute", 0))
    val notificationsMinute: StateFlow<Int> = _notificationsMinute.asStateFlow()

    internal val _isSaskiaUnlocked = MutableStateFlow(sharedPrefs.safeGetBoolean("is_saskia_unlocked", false))
    val isSaskiaUnlocked: StateFlow<Boolean> = _isSaskiaUnlocked.asStateFlow()

    // Selected habit for detail screen view
    internal val _selectedHabitIdForDetail = MutableStateFlow<Int?>(null)
    val selectedHabitIdForDetail: StateFlow<Int?> = _selectedHabitIdForDetail.asStateFlow()

    internal val _calendarMonthOffset = MutableStateFlow(0)
    val calendarMonthOffset: StateFlow<Int> = _calendarMonthOffset.asStateFlow()

    val dayStartHour: StateFlow<Int> = com.example.data.EffectiveDateHelper.dayStartHourState
    val pendingWindowDays: StateFlow<Int> = com.example.data.PendingWindowPreferences.windowDaysState
    val disciplineSettings: StateFlow<com.example.data.FrequencyDisciplineSettings> =
        com.example.data.FrequencyDisciplinePreferences.settingsState
    internal var dayRolloverJob: kotlinx.coroutines.Job? = null
    internal val _todayDateString = MutableStateFlow(
        com.example.data.EffectiveDateHelper.todayString(application)
    )
    val todayDateString: StateFlow<String> = _todayDateString.asStateFlow()
    internal var lastForegroundEffectiveToday: String = _todayDateString.value
    internal var isAppInForeground: Boolean = true
    internal val _resumeToTodayEvent = MutableStateFlow(0L)
    val resumeToTodayEvent: StateFlow<Long> = _resumeToTodayEvent.asStateFlow()

    // Selected date & week navigation
    internal val _currentWeekStart = MutableStateFlow(
        com.example.data.EffectiveDateHelper.todayCalendar(application).apply {
            firstDayOfWeek = Calendar.MONDAY
            val dayOfWeek = get(Calendar.DAY_OF_WEEK)
            val daysToSubtract = (dayOfWeek - Calendar.MONDAY + 7) % 7
            add(Calendar.DAY_OF_YEAR, -daysToSubtract)
        }
    )
    val currentWeekStart: StateFlow<Calendar> = _currentWeekStart.asStateFlow()

    internal val _selectedDate = MutableStateFlow(
        com.example.data.EffectiveDateHelper.todayString(application)
    )
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Heatmap state
    internal val _heatmapMonthOffset = MutableStateFlow(0)
    val heatmapMonthOffset: StateFlow<Int> = _heatmapMonthOffset.asStateFlow()

    internal val _selectedHeatmapCell = MutableStateFlow<CalendarGridCellData?>(null)
    val selectedHeatmapCell: StateFlow<CalendarGridCellData?> = _selectedHeatmapCell.asStateFlow()

    internal val _heatmapViewMode = MutableStateFlow("month")
    val heatmapViewMode: StateFlow<String> = _heatmapViewMode.asStateFlow()

    // Core Data Flows
    internal val _allFolders = MutableStateFlow<List<HabitFolder>>(
        com.example.data.FolderStorageHelper.loadFolders(application)
    )
    val allFolders: StateFlow<List<HabitFolder>> = _allFolders.asStateFlow()

    val allMilestoneRewards: StateFlow<List<MilestoneReward>> = repository.allMilestoneRewards
        .catch { e -> android.util.Log.e("HabitsVM", "Rewards flow error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val loadedHabitsFlow: StateFlow<Pair<Boolean, List<Habit>>> = repository.allHabits
        .map { true to it }
        .catch { e ->
            android.util.Log.e("HabitsVM", "Habits flow error", e)
            emit(true to emptyList())
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, false to emptyList())

    private val loadedLogsFlow: StateFlow<Pair<Boolean, List<HabitLog>>> = repository.allLogs
        .map { true to it }
        .catch { e ->
            android.util.Log.e("HabitsVM", "Logs flow error", e)
            emit(true to emptyList())
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, false to emptyList())

    val allHabits: StateFlow<List<Habit>> = loadedHabitsFlow
        .map { it.second }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val archivedHabits: StateFlow<List<Habit>> = allHabits.map { habits -> habits.filter { it.isArchived } }
        .catch { e -> android.util.Log.e("HabitsVM", "Archived flow error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDailyNotes: StateFlow<List<DailyNote>> = repository.allDailyNotes
        .catch { e -> android.util.Log.e("HabitsVM", "Notes flow error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLogs: StateFlow<List<HabitLog>> = loadedLogsFlow
        .map { it.second }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val minWeekStartMillis: StateFlow<Long> = combine(allHabits, archivedHabits, allLogs, todayDateString) { habits, arch, logs, _ ->
        HabitUiEngine.calculateMinWeekStartMillis(habits, arch, logs)
    }.catch { e -> android.util.Log.e("HabitsVM", "minWeekStartMillis error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EffectiveDateHelper.todayEpochMillisNoon(application))

    val minDateStrFlow: StateFlow<String> = combine(allHabits, archivedHabits, allLogs, todayDateString) { habits, arch, logs, _ ->
        HabitUiEngine.calculateMinDateStr(habits, arch, logs)
    }.catch { e -> android.util.Log.e("HabitsVM", "minDateStr error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EffectiveDateHelper.todayString(application))

    val minDateStr: StateFlow<String> = minDateStrFlow

    val canPrevWeek: StateFlow<Boolean> = combine(currentWeekStart, minWeekStartMillis) { cur, min -> cur.timeInMillis > min }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val canNextWeek: StateFlow<Boolean> = combine(currentWeekStart, todayDateString) { cur, _ ->
        val maxCal = com.example.data.EffectiveDateHelper.todayCalendar(getApplication()).apply {
            firstDayOfWeek = Calendar.MONDAY
            val d = (get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
            add(Calendar.DAY_OF_YEAR, -d)
        }
        cur.timeInMillis < maxCal.timeInMillis
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val currentWeekDaysData: StateFlow<List<Pair<String, Pair<String, String>>>> = combine(currentWeekStart, language) { s, l ->
        HabitUiEngine.calculateCurrentWeekDays(s, l)
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val formattedDisplayDate: StateFlow<String> = combine(selectedDate, language, todayDateString) { d, l, _ ->
        HabitUiEngine.formatDisplayDate(d, l)
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val todayProgress: StateFlow<Pair<Int, Int>> = combine(allHabits, allLogs, selectedDate, todayDateString) { habits, logs, date, _ ->
        HabitUiEngine.calculateTodayProgress(habits, logs, date)
    }.catch { e -> android.util.Log.e("HabitsVM", "todayProgress error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0 to 0)

    val activeHabitsForSelectedDate: StateFlow<List<Habit>> = combine(allHabits, allLogs, selectedDate, todayDateString) { habits, logs, date, _ ->
        val loggedIds = logs.filter { it.date == date }.map { it.habitId }.toSet()
        habits.filter {
            isHabitActiveOnDate(it, date, logs) ||
                HabitScheduleExceptionHelper.isBonusOnDate(it, date) ||
                loggedIds.contains(it.id)
        }
    }.catch { e -> android.util.Log.e("HabitsVM", "activeHabits error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayDisplayReadyState: StateFlow<Pair<Boolean, List<HabitUiItem>>> = combine(
        combine(loadedHabitsFlow, loadedLogsFlow) { h, l ->
            Triple(h.first && l.first, h.second, l.second)
        },
        selectedDate,
        todayDateString,
        pendingWindowDays
    ) { (ready, habits, logs), date, _, winDays ->
        val items = if (ready) {
            HabitUiEngine.calculateActiveHabitUiItems(habits, logs, date, winDays)
        } else {
            emptyList()
        }
        ready to items
    }.catch { e ->
        android.util.Log.e("HabitsVM", "todayDisplayReadyState error", e)
        emit(true to emptyList())
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.Eagerly, false to emptyList())

    val activeHabitUiItemsForSelectedDate: StateFlow<List<HabitUiItem>> = todayDisplayReadyState
        .map { it.second }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val masteredGoals: StateFlow<List<Habit>> = allHabits.map { habits ->
        habits.filter { it.isFinishable && it.isCompletedGoal }.sortedByDescending { it.completedAt ?: it.createdAt }
    }.catch { e -> android.util.Log.e("HabitsVM", "masteredGoals error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habitLogsByHabitId: StateFlow<Map<Int, HabitLog>> = combine(allLogs, selectedDate) { logs, date ->
        logs.filter { it.date == date }.associateBy { it.habitId }
    }.catch { e -> android.util.Log.e("HabitsVM", "habitLogsByHabitId error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val totalStrength: StateFlow<Int> = combine(allHabits, allLogs, todayDateString, pendingWindowDays) { h, l, _, winDays ->
        HabitCalculationEngine.calculateTotalStrength(h, l, winDays)
    }.catch { e -> android.util.Log.e("HabitsVM", "totalStrength error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val longestStreakOfAll: StateFlow<Int> = combine(allHabits, allLogs, todayDateString, pendingWindowDays) { h, l, _, winDays ->
        h.map { HabitCalculationEngine.calculateStreak(it, l, pendingWindowDays = winDays).second }.maxOrNull() ?: 0
    }.catch { e -> android.util.Log.e("HabitsVM", "longestStreakOfAll error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val perfectDaysStats: StateFlow<PerfectDaysStats> = combine(allHabits, allLogs, todayDateString, pendingWindowDays) { h, l, todayStr, winDays ->
        HabitCalculationEngine.calculatePerfectDaysStats(h, l, targetDateStr = todayStr, pendingWindowDays = winDays)
    }.onEach { stats ->
        try {
            com.example.data.FrequencyDisciplinePreferences.syncPerfectStreak(getApplication(), stats.currentStreak)
        } catch (_: Throwable) {}
    }.catch { e -> android.util.Log.e("HabitsVM", "perfectDaysStats error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PerfectDaysStats())

    val pauseCreditState: StateFlow<PauseCreditState> = combine(disciplineSettings, perfectDaysStats) { settings, stats ->
        com.example.data.FrequencyDisciplinePreferences.calculatePauseCreditState(settings, stats.currentStreak)
    }.flowOn(Dispatchers.Default).stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        PauseCreditState()
    )

    val storyModeProgress: StateFlow<StoryModeProgress> = combine(
        combine(gameMode, unlockedStorySlots, storyModeCompleted, storyModeExited, storyCycleStartDate) { gm, slots, done, exited, start ->
            Triple(Triple(gm, slots, done), exited, start)
        },
        combine(allHabits, allLogs, todayDateString, disciplineSettings, pendingWindowDays) { habits, logs, todayStr, discipline, winDays ->
            Triple(Triple(habits, logs, todayStr), discipline.defaultChallengeSuccessRate, winDays)
        }
    ) { (meta, exited, startDateStr), (data, targetRate, winDays) ->
        val (gm, slots, done) = meta
        val (habits, logs, todayStr) = data
        StoryModeEngine.calculateProgress(
            gameMode = gm,
            unlockedSlots = slots,
            isCompleted = done,
            hasExited = exited,
            cycleStartDateStr = startDateStr,
            habits = habits,
            logs = logs,
            todayDateStr = todayStr,
            targetSuccessRate = targetRate,
            pendingWindowDays = winDays
        )
    }.onEach { progress ->
        if (progress.gameMode == "STORY" && !progress.isCompleted && progress.activeHabitCount > 0) {
            if (_storyCycleStartDate.value.isBlank() && progress.cycleStartDateStr.isNotBlank()) {
                _storyCycleStartDate.value = progress.cycleStartDateStr
                mirrorSettingsWrite { putString(StoryModeEngine.PREF_CYCLE_START_DATE, progress.cycleStartDateStr) }
            }
            when {
                progress.canGraduateToFreePlay -> {
                    graduateStoryModeToFreePlay(emitEvent = true)
                }
                progress.canAdvanceSlot -> {
                    advanceStoryModeSlot(emitEvent = true)
                }
            }
        }
    }.catch { e -> android.util.Log.e("HabitsVM", "storyModeProgress error", e) }
        .flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            StoryModeProgress(
                gameMode = _gameMode.value,
                isCompleted = _storyModeCompleted.value,
                hasExited = _storyModeExited.value,
                unlockedSlots = _unlockedStorySlots.value
            )
        )

    val pendingCatchUpSummary: StateFlow<PendingCatchUpSummary> = combine(allHabits, allLogs, todayDateString, pendingWindowDays) { h, l, todayStr, winDays ->
        PendingCatchUpCalculator.calculate(h, l, todayStr, winDays)
    }.catch { e -> android.util.Log.e("HabitsVM", "pendingCatchUpSummary error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PendingCatchUpSummary())

    val pendingPastDates: StateFlow<Set<String>> = pendingCatchUpSummary.map { summary ->
        summary.pastEntries.mapTo(mutableSetOf()) { it.dateStr }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val profileStats: StateFlow<ProfileStats> = combine(allHabits, allLogs, perfectDaysStats, pendingWindowDays) { h, l, p, winDays ->
        HabitUiEngine.calculateProfileStats(h, l, p, winDays)
    }.catch { e -> android.util.Log.e("HabitsVM", "profileStats error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileStats())

    init {
        com.example.data.EffectiveDateHelper.init(getApplication())
        com.example.data.PendingWindowPreferences.init(getApplication())
        com.example.data.FrequencyDisciplinePreferences.init(getApplication())
        try {
            HabitIconMapping.initSystemAccentColor(getApplication())
            updateAccentColors(_accentColorName.value)
        } catch (_: Exception) {}
        initAchievementObserver()
        repository.onDataChanged = {
            com.example.data.sync.WebDavAutoSyncObserver.notifyChange(getApplication())
        }
        try {
            com.example.data.sync.WebDavAutoSyncObserver.syncImmediatelyIfPending(getApplication())
        } catch (_: Exception) {}
        viewModelScope.launch {
            com.example.data.sync.WebDavSyncManager.remoteSyncEvents.collect {
                reloadSettingsFromPrefs()
            }
        }
        try { initObsidianSync() } catch (_: Exception) {}
        startDayRolloverWatcher()
        viewModelScope.launch {
            combine(hasOnboarded, pendingCatchUpSummary, showFirstHabitSymbolLegend) { onboarded, summary, legendVisible ->
                onboarded && !legendVisible && summary.pastPendingCount > 0
            }.collect { shouldShow ->
                if (shouldShow) {
                    triggerFirstMissedDayGuideIfNeeded()
                }
            }
        }
    }

    val overallCalendarData: StateFlow<OverallCalendarData> = combine(allHabits, allLogs, todayDateString, pendingWindowDays) { h, l, todayStr, winDays ->
        HabitStatsEngine.calculateOverallCalendar(h, l, winDays, todayStr)
    }.catch { e -> android.util.Log.e("HabitsVM", "overallCalendarData error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OverallCalendarData())

    val baseHeatmapCalendar: StateFlow<Calendar> = selectedDate.map { dateStr ->
        val cal = com.example.data.EffectiveDateHelper.todayCalendar(application)
        try { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateStr)?.let { cal.time = it } } catch (e: Exception) {}
        cal
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.example.data.EffectiveDateHelper.todayCalendar(application))

    val heatmapMonthCalendar: StateFlow<Calendar> = combine(baseHeatmapCalendar, _heatmapMonthOffset) { base, offset ->
        (base.clone() as Calendar).apply { add(Calendar.MONTH, offset) }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.example.data.EffectiveDateHelper.todayCalendar(application))

    val heatmapCanPrevMonth: StateFlow<Boolean> = combine(heatmapMonthCalendar, allHabits, archivedHabits, allLogs) { m, h, a, l ->
        HabitUiEngine.calculateHeatmapCanPrevMonth(m, h, a, l)
    }.catch { e -> android.util.Log.e("HabitsVM", "heatmapCanPrevMonth error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val heatmapCanNextMonth: StateFlow<Boolean> = combine(heatmapMonthCalendar, todayDateString) { m, _ ->
        val today = com.example.data.EffectiveDateHelper.todayCalendar(getApplication())
        (m.get(Calendar.MONTH) + m.get(Calendar.YEAR) * 12) < (today.get(Calendar.MONTH) + today.get(Calendar.YEAR) * 12)
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val heatmapMonthNameAndYear: StateFlow<String> = combine(heatmapMonthCalendar, language) { m, lang ->
        val loc = when (lang) { "de" -> Locale.GERMANY; "zh" -> Locale.SIMPLIFIED_CHINESE; "fr" -> Locale.FRANCE; "ru" -> Locale.forLanguageTag("ru"); else -> Locale.US }
        SimpleDateFormat("MMMM yyyy", loc).format(m.time)
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val heatmapMonthGridData: StateFlow<List<List<CalendarGridCellData?>>> = combine(heatmapMonthCalendar, overallCalendarData, allHabits, minDateStr) { m, o, h, min ->
        HabitHeatmapEngine.calculateMonthGridData(m, o, h, min)
    }.catch { e -> android.util.Log.e("HabitsVM", "heatmapMonthGridData error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val heatmapYearGridData: StateFlow<List<List<CalendarGridCellData>>> = combine(overallCalendarData, allHabits, minDateStr, todayDateString) { o, h, min, _ ->
        HabitHeatmapEngine.calculateYearGridData(o, h, min)
    }.catch { e -> android.util.Log.e("HabitsVM", "heatmapYearGridData error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val heatmapYearMonthLabels: StateFlow<List<Pair<Int, String>>> = combine(heatmapYearGridData, language) { g, l ->
        HabitHeatmapEngine.calculateYearMonthLabels(g, l)
    }.catch { e -> android.util.Log.e("HabitsVM", "heatmapYearMonthLabels error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val firstHabitDateStr: StateFlow<String?> = combine(allHabits, archivedHabits, allLogs, todayDateString) { h, a, l, _ ->
        HabitUiEngine.calculateMinDateStr(h, a, l)
    }.catch { e -> android.util.Log.e("HabitsVM", "firstHabitDateStr error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeHeatmapCell: StateFlow<CalendarGridCellData?> = combine(_selectedHeatmapCell, heatmapMonthGridData, heatmapYearGridData, heatmapViewMode, firstHabitDateStr) { sel, mGrid, yGrid, mode, firstDate ->
        if (sel != null) {
            if (firstDate != null && sel.dateStr < firstDate) null else sel
        } else {
            val todayStr = todayDateString.value
            if (firstDate != null && todayStr < firstDate) null
            else if (mode == "month") mGrid.flatten().filterNotNull().find { it.isToday } ?: mGrid.flatten().filterNotNull().lastOrNull()
            else yGrid.flatten().find { it.isToday } ?: yGrid.flatten().lastOrNull()
        }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val formattedActiveCellDate: StateFlow<String> = combine(activeHeatmapCell, language) { cell, lang ->
        if (cell == null) ""
        else try {
            val loc = when (lang) { "de" -> Locale.GERMANY; "zh" -> Locale.SIMPLIFIED_CHINESE; "fr" -> Locale.FRANCE; "ru" -> Locale.forLanguageTag("ru"); else -> Locale.US }
            val pat = if (lang == "ru") "d MMMM yyyy" else "d. MMMM yyyy"
            java.time.LocalDate.parse(cell.dateStr).format(java.time.format.DateTimeFormatter.ofPattern(pat, loc))
        } catch (e: Exception) { cell.dateStr }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val statsDayNamesAndNumbers: StateFlow<List<Pair<String, String>>> = combine(language, todayDateString) { l, _ ->
        HabitUiEngine.calculateStatsDayNamesAndNumbers(l)
    }.catch { e -> android.util.Log.e("HabitsVM", "statsDayNamesAndNumbers error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val statsScreenData: StateFlow<List<HabitStatModel>> = combine(
        combine(allHabits, allLogs, heatmapMonthCalendar) { h, l, m -> Triple(h, l, m) },
        combine(language, allFolders, todayDateString, pendingWindowDays) { lang, f, _, win -> Triple(lang, f, win) }
    ) { (h, l, m), (lang, f, win) ->
        HabitStatsEngine.calculateStatsScreenData(h, l, m, lang, f, win)
    }.catch { e -> android.util.Log.e("HabitsVM", "statsScreenData error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedHabitDetailState: StateFlow<HabitDetailUiState?> = combine(
        combine(_selectedHabitIdForDetail, allHabits, allLogs) { id, h, l -> Triple(id, h, l) },
        combine(language, _calendarMonthOffset, todayDateString, pendingWindowDays) { lang, off, _, win -> Triple(lang, off, win) }
    ) { (id, h, l), (lang, off, win) ->
        HabitDetailStatsEngine.calculateHabitDetailUiState(id, h, l, lang, off, win)
    }.catch { e -> android.util.Log.e("HabitsVM", "selectedHabitDetailState error", e) }
        .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Flow Aliases
    val habits: StateFlow<List<Habit>> get() = allHabits
    val logs: StateFlow<List<HabitLog>> get() = allLogs
    val milestoneRewards: StateFlow<List<MilestoneReward>> get() = allMilestoneRewards
    val todayProgressTuple: StateFlow<Pair<Int, Int>> get() = todayProgress
    val justCompletedEvent: StateFlow<Pair<Int, Long>?> get() = justCompletedHabitEvent
    val weekStartCalendar: StateFlow<Calendar> get() = currentWeekStart
    val earliestHabitDateStr: StateFlow<String> get() = minDateStr
    val habitsWithStats: StateFlow<List<HabitStatModel>> get() = statsScreenData
    val accentColor: StateFlow<androidx.compose.ui.graphics.Color> = accentColorName.map {
        HabitIconMapping.getColor(it)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), androidx.compose.ui.graphics.Color(0xFF8B5CF6))

    // Calculation helper delegates
    fun calculateStreak(habit: Habit, logs: List<HabitLog>, targetDateStr: String? = null): Pair<Int, Int> = HabitCalculationEngine.calculateStreak(habit, logs, targetDateStr)
    fun calculateTotalAchievedValue(habit: Habit, logs: List<HabitLog>): Float = HabitCalculationEngine.calculateTotalAchievedValue(habit, logs)
    fun calculateTotalStrength(habits: List<Habit>, logs: List<HabitLog>): Int = HabitCalculationEngine.calculateTotalStrength(habits, logs)
    fun calculateHabitStrength(habit: Habit, logs: List<HabitLog>, todayStr: String? = null): Int = HabitCalculationEngine.calculateHabitStrength(habit, logs, todayStr)
    fun calculateCompletionRate(habit: Habit, logs: List<HabitLog>, todayStr: String? = null): Int = HabitCalculationEngine.calculateCompletionRate(habit, logs, todayStr)
    fun getCompletedLogsCount(habit: Habit, logs: List<HabitLog>, period: String, referenceTimeMs: Long? = null): Int = HabitCalculationEngine.getCompletedLogsCount(habit, logs, period, referenceTimeMs)
    fun calculatePerfectDaysStats(habits: List<Habit>, logs: List<HabitLog>, targetDateStr: String? = null): PerfectDaysStats = HabitCalculationEngine.calculatePerfectDaysStats(habits, logs, targetDateStr)
}
