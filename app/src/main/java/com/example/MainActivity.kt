package com.example
import com.example.ui.components.ClearFocusOnKeyboardDismiss
import com.example.ui.screens.stats.*
import com.example.ui.screens.profile.*
import com.example.ui.share.*

import com.example.ui.components.*
import com.example.ui.dialogs.*
import com.example.ui.screens.*
import com.example.tr

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.*
import com.example.ui.*
import com.example.ui.HabitIconMapping
import com.example.ui.HabitsViewModel
import com.example.ui.components.EmergencyRepairScreen
import com.example.ui.theme.*
import kotlinx.coroutines.launch

val LocalInfoCardsEnabled = androidx.compose.runtime.compositionLocalOf { true }
val LocalDarkMode = androidx.compose.runtime.compositionLocalOf { false }
val LocalHapticsEnabled = androidx.compose.runtime.compositionLocalOf { true }

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val crashPrefs = getSharedPreferences("crash_logs", Context.MODE_PRIVATE)
        val previousCrash = try { crashPrefs.getString("last_crash", null) } catch (_: Throwable) { null }

        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                android.util.Log.e("HabitsCrash", "Uncaught exception on thread ${thread.name}", throwable)
                val crashStr = "${throwable::class.java.simpleName}: ${throwable.message}\n${throwable.stackTraceToString().take(2000)}"
                crashPrefs.edit().putString("last_crash", crashStr).apply()
            } catch (_: Throwable) {}
            defaultHandler?.uncaughtException(thread, throwable)
        }

        try { com.example.ui.HabitIconMapping.initSystemAccentColor(this) } catch (_: Throwable) {}
        try { com.example.data.EInkPreferences.init(applicationContext) } catch (_: Throwable) {}
        try { com.example.data.EffectiveDateHelper.init(applicationContext) } catch (_: Throwable) {}
        val initialEInk = try { com.example.data.EInkPreferences.isEInkModeEnabled(applicationContext) } catch (_: Throwable) { false }
        val initialDark = if (initialEInk) false else {
            try {
                val p = getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
                val mode = try { p.getString("theme_mode", null) } catch (_: Throwable) { null }
                if (mode == "LIGHT") false else if (mode == "DARK") true else try { p.getBoolean("dark_mode_enabled", true) } catch (_: Throwable) { true }
            } catch (_: Throwable) {
                true
            }
        }
        try { com.example.ui.theme.updateThemeColors(initialDark, isEInk = initialEInk) } catch (_: Throwable) {}
        val isInitialLightBars = initialEInk || !initialDark
        try {
            val barStyle = if (isInitialLightBars) androidx.activity.SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) else androidx.activity.SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                window.isStatusBarContrastEnforced = false
                window.isNavigationBarContrastEnforced = false
            }
        } catch (_: Throwable) {
            try { enableEdgeToEdge() } catch (_: Throwable) {}
        }

        var initError: Throwable? = null
        val viewModel = try {
            androidx.lifecycle.ViewModelProvider(this)[HabitsViewModel::class.java]
        } catch (e: Throwable) {
            initError = e
            android.util.Log.e("HabitsCrash", "Primary viewModel init failed, attempting safe recovery", e)
            try {
                // Wipe any corrupted temporary preferences and retry
                val p = getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
                p.edit().remove("known_unlocked_achievement_ids").remove("dismissed_goal_dialog_ids").apply()
                AppDatabase.getDatabase(applicationContext)
                androidx.lifecycle.ViewModelProvider(this)[HabitsViewModel::class.java]
            } catch (e2: Throwable) {
                initError = e2
                null
            }
        }

        if (viewModel == null) {
            setContent {
                EmergencyRepairScreen(
                    errorMessage = initError?.message ?: previousCrash ?: "Initialisierungsfehler abgefangen",
                    stackTrace = initError?.stackTraceToString() ?: previousCrash ?: "",
                    onRepairAndRestart = {
                        try {
                            crashPrefs.edit().remove("last_crash").apply()
                        } catch (_: Throwable) {}
                        val cleanIntent = Intent(applicationContext, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(cleanIntent)
                        finish()
                    },
                    onResetPrefs = {
                        try {
                            getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE).edit().clear().apply()
                            crashPrefs.edit().remove("last_crash").apply()
                        } catch (_: Throwable) {}
                        val cleanIntent = Intent(applicationContext, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(cleanIntent)
                        finish()
                    }
                )
            }
            return
        }

        try { handleWidgetIntent(intent, viewModel) } catch (_: Throwable) {}
        try { handleReviewIntent(intent, viewModel) } catch (_: Throwable) {}

        setContent {
            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(2000)
                try { crashPrefs.edit().remove("last_crash").apply() } catch (_: Throwable) {}
            }
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val eInkEnabled by viewModel.eInkModeEnabled.collectAsStateWithLifecycle()
            val systemInDark = androidx.compose.foundation.isSystemInDarkTheme()
            val effectiveDarkMode = if (eInkEnabled) false else when (themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> systemInDark
            }
            LaunchedEffect(effectiveDarkMode, eInkEnabled) {
                com.example.ui.theme.updateThemeColors(effectiveDarkMode, isEInk = eInkEnabled)
                val isLightBars = eInkEnabled || !effectiveDarkMode
                try {
                    val barStyle = if (isLightBars) androidx.activity.SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) else androidx.activity.SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                        window.isStatusBarContrastEnforced = false
                        window.isNavigationBarContrastEnforced = false
                    }
                } catch (_: Throwable) {}
            }
            val accentColorName by viewModel.accentColorName.collectAsStateWithLifecycle()
            LaunchedEffect(accentColorName) {
                com.example.ui.theme.updateAccentColors(accentColorName)
            }
            val hapticsEnabled by viewModel.vibrationEnabled.collectAsStateWithLifecycle()
            val infoCardsEnabled by viewModel.infoCardsEnabled.collectAsStateWithLifecycle()
            CompositionLocalProvider(
                LocalDarkMode provides effectiveDarkMode,
                LocalEInkMode provides eInkEnabled,
                LocalHapticsEnabled provides hapticsEnabled,
                LocalInfoCardsEnabled provides infoCardsEnabled
            ) {
                MyApplicationTheme(
                    darkTheme = effectiveDarkMode,
                    isEInk = eInkEnabled,
                    dynamicColor = accentColorName.equals("SYSTEM", ignoreCase = true)
                ) {
                    MainAppScreen(viewModel = viewModel)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        try { com.example.data.EffectiveDateHelper.reload(applicationContext) } catch (_: Throwable) {}
        try { com.example.data.PendingWindowPreferences.reload(applicationContext) } catch (_: Throwable) {}
        try { androidx.lifecycle.ViewModelProvider(this)[HabitsViewModel::class.java].onAppResumed() } catch (_: Throwable) {}
        try {
            val stale = com.example.widget.WidgetAlarmHelper.isWidgetDateStale(applicationContext)
            HabitWidgetProvider.triggerUpdate(applicationContext, fullUpdate = stale)
        } catch (_: Throwable) {}
        try { com.example.data.sync.WebDavAutoSyncObserver.onAppForegrounded(applicationContext) } catch (_: Throwable) {}
    }

    override fun onPause() {
        try { androidx.lifecycle.ViewModelProvider(this)[HabitsViewModel::class.java].onAppPaused() } catch (_: Throwable) {}
        super.onPause()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        try {
            val viewModel = androidx.lifecycle.ViewModelProvider(this)[HabitsViewModel::class.java]
            handleWidgetIntent(intent, viewModel)
            handleReviewIntent(intent, viewModel)
        } catch (_: Throwable) {}
    }

    private fun handleWidgetIntent(intent: Intent?, viewModel: HabitsViewModel) {
        MainActivityIntentHelper.handleWidgetIntent(intent, viewModel)
    }

    private fun handleReviewIntent(intent: Intent?, viewModel: HabitsViewModel) {
        MainActivityIntentHelper.handleReviewIntent(intent, viewModel)
    }
}

@Composable
fun MainAppScreen(viewModel: HabitsViewModel) {
    val context = LocalContext.current
    val activity = context as? Activity
    
    ClearFocusOnKeyboardDismiss()

    var selectedTab by remember { mutableStateOf("TODAY") }
    val navController = rememberNavController()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val infoCardsEnabled by viewModel.infoCardsEnabled.collectAsStateWithLifecycle()

    val todayListState = rememberLazyListState()
    val statsListState = rememberLazyListState()
    val profileListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val mainTabRoutes = remember { setOf("TODAY", "STATS", "PROFILE") }
    var previousRoute by remember { mutableStateOf<String?>(null) }

    CompositionLocalProvider(LocalInfoCardsEnabled provides infoCardsEnabled) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val pendingWidgetHabitId by viewModel.pendingWidgetHabitId.collectAsStateWithLifecycle()
    val newlyUnlockedAchievement by viewModel.newlyUnlockedAchievement.collectAsStateWithLifecycle()
    val hasOnboarded by viewModel.hasOnboarded.collectAsStateWithLifecycle()
    val hasCompletedInitialOnboarding by viewModel.hasCompletedInitialOnboarding.collectAsStateWithLifecycle()
    var showCreateFirstHabitHint by remember { mutableStateOf(false) }
    var showOnboardingCelebration by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try { FeedbackHelper.init(context.applicationContext) } catch (_: Throwable) {}
    }

    if (!hasOnboarded) {
        OnboardingScreen(
            viewModel = viewModel,
            language = language,
            onFinish = {
                val isFirstTime = !hasCompletedInitialOnboarding
                viewModel.setOnboarded(true)
                if (isFirstTime) {
                    showOnboardingCelebration = true
                    showCreateFirstHabitHint = true
                }
            }
        )
        return@CompositionLocalProvider
    }

    LaunchedEffect(pendingWidgetHabitId) {
        if (pendingWidgetHabitId != null) {
            if (currentRoute != "TODAY" && currentRoute != null) {
                navController.navigate("TODAY") {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    }

    val editingHabit by viewModel.editingHabit.collectAsStateWithLifecycle()

    val allHabitsForPopup by viewModel.allHabits.collectAsStateWithLifecycle()
    val allLogsForPopup by viewModel.allLogs.collectAsStateWithLifecycle()

    val nyPrefs = context.getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
    val isNYPopupWindow = remember { isNewYearPopupPeriod(context) }
    val todayForPopup = remember { com.example.data.EffectiveDateHelper.today(context) }
    val currentYearVal = todayForPopup.year
    val reviewYearVal = remember(todayForPopup) { if (todayForPopup.monthValue == 1) currentYearVal - 1 else currentYearVal }
    val nyPopupKey = "has_seen_ny_popup_$reviewYearVal"

    var showNewYearPopup by remember {
        mutableStateOf(
            isNYPopupWindow && try { !nyPrefs.getBoolean(nyPopupKey, false) } catch (_: Throwable) { false }
        )
    }
    var popupReviewYearState by remember { mutableStateOf<Int?>(null) }

    val deepLinkReviewMonth by viewModel.deepLinkReviewMonth.collectAsStateWithLifecycle()
    val deepLinkReviewYear by viewModel.deepLinkReviewYear.collectAsStateWithLifecycle()
    val resumeToTodayEvent by viewModel.resumeToTodayEvent.collectAsStateWithLifecycle()
    LaunchedEffect(resumeToTodayEvent) {
        if (resumeToTodayEvent > 0L && pendingWidgetHabitId == null && deepLinkReviewMonth == null && deepLinkReviewYear == null) {
            selectedTab = "TODAY"
            if (currentRoute != "TODAY") {
                navController.navigate("TODAY") {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = false }
                    launchSingleTop = true
                }
            }
            todayListState.scrollToItem(0, 0)
        }
    }

    var activeMonthlyReviewState by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    LaunchedEffect(deepLinkReviewMonth) {
        deepLinkReviewMonth?.let {
            activeMonthlyReviewState = it
            viewModel.setDeepLinkReviewMonth(null)
        }
    }

    LaunchedEffect(deepLinkReviewYear) {
        deepLinkReviewYear?.let {
            popupReviewYearState = it
            viewModel.setDeepLinkReviewYear(null)
        }
    }

    if (showNewYearPopup) {
        NewYearReviewPopupDialog(
            reviewYear = reviewYearVal,
            language = language,
            onStartReview = {
                showNewYearPopup = false
                nyPrefs.edit().putBoolean(nyPopupKey, true).apply()
                popupReviewYearState = reviewYearVal
            },
            onDismiss = {
                showNewYearPopup = false
                nyPrefs.edit().putBoolean(nyPopupKey, true).apply()
            }
        )
    }

    val accentColorName by viewModel.accentColorName.collectAsStateWithLifecycle()
    val accentColor = remember(accentColorName) { HabitIconMapping.getColor(accentColorName) }

    // Keep tab selected state in synchronization if user navigates & scroll to top when switching main tabs
    LaunchedEffect(currentRoute) {
        if (currentRoute != null) {
            if (mainTabRoutes.contains(currentRoute)) {
                if (selectedTab != currentRoute) {
                    selectedTab = currentRoute
                }
                if (previousRoute != null && mainTabRoutes.contains(previousRoute) && previousRoute != currentRoute) {
                    when (currentRoute) {
                        "TODAY" -> todayListState.scrollToItem(0, 0)
                        "STATS" -> statsListState.scrollToItem(0, 0)
                        "PROFILE" -> profileListState.scrollToItem(0, 0)
                    }
                }
            }
            previousRoute = currentRoute
        }
        if (currentRoute != "CREATE") {
            viewModel.setEditingHabit(null)
        }
    }
    val gameMode by viewModel.gameMode.collectAsStateWithLifecycle()
    val unlockedStorySlots by viewModel.unlockedStorySlots.collectAsStateWithLifecycle()
    val suppressTooManyHabitsWarning by viewModel.suppressTooManyHabitsWarning.collectAsStateWithLifecycle()
    val disciplineSettings by viewModel.disciplineSettings.collectAsStateWithLifecycle()
    var showStorySlotLockedDialog by remember { mutableStateOf(false) }
    var showTooManyHabitsDialog by remember { mutableStateOf(false) }

    val navigateToCreateHabit: () -> Unit = {
        viewModel.setEditingHabit(null)
        navController.navigate("CREATE") {
            launchSingleTop = true
        }
    }

    val handleAddHabit: () -> Unit = {
        val activeCount = allHabitsForPopup.filter { !it.isArchived }.size
        when {
            gameMode == "STORY" && activeCount >= unlockedStorySlots -> {
                showStorySlotLockedDialog = true
            }
            activeCount >= disciplineSettings.tooManyHabitsThreshold && !suppressTooManyHabitsWarning -> {
                showTooManyHabitsDialog = true
            }
            else -> {
                navigateToCreateHabit()
            }
        }
    }

    StorySlotLockedDialog(
        show = showStorySlotLockedDialog,
        onDismiss = { showStorySlotLockedDialog = false },
        onNavigateToSettings = {
            showStorySlotLockedDialog = false
            navController.navigate("MORE?subpage=behavior") {
                launchSingleTop = true
            }
        },
        accentColor = accentColor,
        activeCount = allHabitsForPopup.count { !it.isArchived },
        unlockedStorySlots = unlockedStorySlots,
        language = language,
        targetSuccessRate = disciplineSettings.defaultChallengeSuccessRate
    )

    TooManyHabitsWarningDialog(
        show = showTooManyHabitsDialog,
        activeCount = allHabitsForPopup.count { !it.isArchived },
        threshold = disciplineSettings.tooManyHabitsThreshold,
        accentColor = accentColor,
        language = language,
        onDismiss = { showTooManyHabitsDialog = false },
        onContinue = { dontShowAgain ->
            if (dontShowAgain) {
                viewModel.setSuppressTooManyHabitsWarning(true)
            }
            showTooManyHabitsDialog = false
            navigateToCreateHabit()
        }
    )

    val storyMilestoneEvent by viewModel.storyMilestoneEvent.collectAsStateWithLifecycle()
    storyMilestoneEvent?.let { event ->
        val (dialogTitle, dialogBody) = when (event) {
            is com.example.data.StoryMilestoneEvent.SlotUnlocked -> {
                tr(
                    language,
                    "Neuer Slot freigeschaltet!",
                    "ახალი სლოტი გაიხსნა!",
                    "新槽位已解锁！",
                    "New Slot Unlocked!",
                    "Nouvel emplacement débloqué !"
                ) to tr(
                    language,
                    "Stark durchgezogen! Du hast Kapitel ${event.completedChapter} erfolgreich abgeschlossen.\n\nAb sofort hast du ${event.newSlotCount} Gewohnheits-Slots frei — starte jetzt deine nächste Routine.",
                    "შესანიშნავია! თავი ${event.completedChapter} დასრულებულია — ახლა ${event.newSlotCount} სლოტი გაქვს.",
                    "干得漂亮！你已成功完成第 ${event.completedChapter} 章。\n\n现在已解锁 ${event.newSlotCount} 个习惯槽位，可以开始你的下一个习惯了。",
                    "Awesome consistency! You completed Chapter ${event.completedChapter}.\n\nYou now have ${event.newSlotCount} habit slots unlocked — ready for your next routine.",
                    "Bravo ! Chapitre ${event.completedChapter} terminé.\n\nVous avez maintenant ${event.newSlotCount} emplacements débloqués."
                )
            }
            com.example.data.StoryMilestoneEvent.GraduatedToFreePlay -> {
                tr(
                    language,
                    "Story-Modus gemeistert!",
                    "Story რეჟიმი დასრულებულია!",
                    "故事模式已通关！",
                    "Story Mode Mastered!",
                    "Mode Histoire réussi !"
                ) to tr(
                    language,
                    "Herzlichen Glückwunsch! Du hast alle 3 Story-Kapitel (90/90 Tage) erfolgreich abgeschlossen.\n\nDas Freie Spiel ist ab sofort dauerhaft freigeschaltet — wachse jetzt ohne Slot-Limit weiter.",
                    "გილოცავთ! 3-ვე თავი დასრულებულია. თავისუფალი თამაში გახსნილია ლიმიტის გარეშე.",
                    "恭喜你！你已完成全部 3 个故事章节（90 天）。\n\n自由模式现已永久解锁，可以无限制培养习惯。",
                    "Congratulations! You completed all 3 Story chapters (90/90 days).\n\nFree Play is now permanently unlocked — grow without slot limits.",
                    "Félicitations ! Vous avez terminé les 3 chapitres (90/90 jours).\n\nLe Jeu libre est désormais débloqué sans limite."
                )
            }
        }
        com.example.ui.dialogs.ExplanationDialog(
            title = dialogTitle,
            explanation = dialogBody,
            language = language,
            accentColor = accentColor,
            onDismiss = { viewModel.dismissStoryMilestoneEvent() }
        )
    }

    val isTodayRoute = currentRoute == "TODAY" || (currentRoute == null && selectedTab == "TODAY")
    val isFrequencyFullBleedRoute = isTodayRoute ||
        currentRoute == "STATS" ||
        currentRoute == "OVERALL_STATS" ||
        currentRoute == "PROFILE" ||
        currentRoute?.startsWith("DETAIL") == true ||
        currentRoute == "CREATE" ||
        currentRoute == "REORDER" ||
        currentRoute?.startsWith("MORE") == true
    val frequencyPalette = rememberFrequencyPalette(accentColor)
    val rootCanvasBg = if (isFrequencyFullBleedRoute) frequencyPalette.canvasBg else AppBg
    val topSafePadding = WindowInsets.statusBars
        .union(WindowInsets.displayCutout)
        .asPaddingValues()
        .calculateTopPadding()

    Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (currentRoute != null && !currentRoute.startsWith("DETAIL") && currentRoute != "CREATE" && currentRoute != "OVERALL_STATS" && currentRoute != "REORDER" && !currentRoute.startsWith("MORE") && editingHabit == null) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.widthIn(max = 680.dp)) {
                        val navMilestoneRewards by viewModel.allMilestoneRewards.collectAsStateWithLifecycle(initialValue = emptyList())
                        val redeemableRewardsCount = remember(navMilestoneRewards) {
                            navMilestoneRewards.count { it.unlockedAt > 0L && !it.isRedeemed }
                        }
                        HabitBottomNavigation(
                            selectedTab = selectedTab,
                            onTabSelected = { tab ->
                                if (tab == "STATS" && allHabitsForPopup.none { !it.isArchived }) {
                                    Toast.makeText(
                                        context,
                                        tr(language, "Erstelle zuerst eine Gewohnheit, um Statistiken zu sehen.", "შექმენით ჩვევა ჯერ სტატისტიკის სანახავად.", "请先创建一个习惯以查看统计数据。", "Create a habit first to view statistics.", "Créez d'abord une habitude pour voir les statistiques."),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    val targetState = when (tab) {
                                        "TODAY" -> todayListState
                                        "STATS" -> statsListState
                                        "PROFILE" -> profileListState
                                        else -> null
                                    }
                                    val isSameTab = selectedTab == tab
                                    selectedTab = tab
                                    if (isSameTab) {
                                        coroutineScope.launch {
                                            targetState?.scrollToItem(0, 0)
                                        }
                                    } else {
                                        navController.navigate(tab) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            },
                            onAddClick = handleAddHabit,
                            language = language,
                            redeemableRewardsCount = redeemableRewardsCount
                        )
                    }
                }
            }
        },
        containerColor = rootCanvasBg,
        contentWindowInsets = WindowInsets.systemBars
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isFrequencyFullBleedRoute) {
                        Modifier.frequencyAmbientBackdrop(
                            palette = frequencyPalette,
                            topInset = topSafePadding
                        )
                    } else {
                        Modifier.background(AppBg)
                    }
                )
                .padding(top = if (isFrequencyFullBleedRoute) 0.dp else innerPadding.calculateTopPadding()),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) {
                com.example.ui.navigation.MainNavHost(
                    navController = navController,
                    viewModel = viewModel,
                    language = language,
                    profileListState = profileListState,
                    todayListState = todayListState,
                    statsListState = statsListState,
                    editingHabit = editingHabit,
                    onSetEditingHabit = { viewModel.setEditingHabit(it) },
                    showCreateFirstHabitHint = showCreateFirstHabitHint,
                    onSetShowCreateFirstHabitHint = { showCreateFirstHabitHint = it },
                    handleAddHabit = handleAddHabit,
                    allHabitsForPopup = allHabitsForPopup,
                    innerPadding = innerPadding,
                    coroutineScope = coroutineScope
                )
            }

            // Fading overlay at the bottom so content beautifully fades out behind the floating nav bar
            if (currentRoute != null && !currentRoute.startsWith("DETAIL") && currentRoute != "CREATE" && currentRoute != "OVERALL_STATS" && currentRoute != "REORDER" && !currentRoute.startsWith("MORE") && editingHabit == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    rootCanvasBg.copy(alpha = 0.85f),
                                    rootCanvasBg
                                )
                            )
                        )
                )
            }
        }
    }

    MainRootOverlays(
        pendingWidgetHabitId = pendingWidgetHabitId,
        newlyUnlockedAchievement = newlyUnlockedAchievement,
        showOnboardingCelebration = showOnboardingCelebration,
        onDismissOnboardingCelebration = { showOnboardingCelebration = false },
        viewModel = viewModel,
        language = language
    )

    if (activeMonthlyReviewState != null) {
        val (year, month) = activeMonthlyReviewState!!
        MonthlyReviewDialog(
            year = year,
            month = month,
            allHabits = allHabitsForPopup,
            allLogs = allLogsForPopup,
            language = language,
            viewModel = viewModel,
            onDismiss = {
                viewModel.dismissReview("monthly_${year}_${month}")
                activeMonthlyReviewState = null
            }
        )
    }

    if (popupReviewYearState != null) {
        val year = popupReviewYearState!!
        YearlyReviewDialog(
            year = year,
            allHabits = allHabitsForPopup,
            allLogs = allLogsForPopup,
            language = language,
            viewModel = viewModel,
            onDismiss = {
                viewModel.dismissReview("yearly_${year}")
                popupReviewYearState = null
            }
        )
    }
    }
    }
}
