package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.example.data.EffectiveDateHelper
import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.data.IntervalUnit
import com.example.data.MilestoneReward
import com.example.data.MonthOrdinal
import com.example.data.MonthWeekdayRule
import com.example.ui.HabitIconMapping
import com.example.ui.screens.createhabit.*
import com.example.ui.theme.*
import java.util.*
import kotlinx.coroutines.launch

private val intSetSaver = Saver<Set<Int>, ArrayList<Int>>(save = { ArrayList(it) }, restore = { it.toSet() })
private val stringListSaver = Saver<List<String>, ArrayList<String>>(save = { ArrayList(it) }, restore = { it.toList() })
private val milestoneRewardSaver = Saver<List<MilestoneReward>, ArrayList<MilestoneReward>>(save = { ArrayList(it) }, restore = { it.toList() })

@Composable
fun CreateHabitScreen(
    editingHabit: Habit? = null,
    appAccentColorName: String = "purple",
    initialMilestoneRewards: List<MilestoneReward> = emptyList(),
    initialStackedHabitId: Int? = null,
    activeHabits: List<Habit> = emptyList(),
    allFolders: List<HabitFolder> = emptyList(),
    defaultCarryOverEnabled: Boolean = false,
    minimalViablePromptEnabled: Boolean = true,
    defaultChallengeSuccessRate: Int = 85,
    defaultChallengeModeEnabled: Boolean = false,
    requireWhyOnCreate: Boolean = false,
    language: String,
    onCreateFolder: ((name: String, icon: String, color: String) -> Int)? = null,
    onDismiss: () -> Unit,
    onSave: (
        name: String, isNegative: Boolean, category: String, icon: String, color: String,
        type: String, unit: String, targetValue: Float, clickIncrement: Float, longPressIncrement: Float?, frequency: String,
        startDateMillis: Long, specificDays: String, reminderEnabled: Boolean, reminderHour: Int, reminderMinute: Int,
        customReminders: String, description: String, milestoneRewards: List<MilestoneReward>,
        minimalViableValue: Float?, minimalViableText: String, placeholderWhy: String, stackedOnHabitId: Int?,
        isFinishable: Boolean, totalTargetValue: Float?, difficulty: String, folderId: Int?, challengeMode: String, challengeSuccessRate: Int, isAggregateSum: Boolean
    ) -> Unit
) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val isEditMode = editingHabit != null
    val editingHabitId = editingHabit?.id ?: -1
    val originalIsNegative = editingHabit?.isNegative
    val originalType = editingHabit?.type
    val originalStartDateMillis = editingHabit?.startDate

    var name by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.name ?: "") }
    var nameError by rememberSaveable { mutableStateOf(false) }
    var description by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.description ?: "") }
    var isNegative by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.isNegative ?: false) }
    var selectedColor by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.color ?: appAccentColorName) }
    var selectedIcon by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.icon ?: "fitness_center") }
    var iconSearchQuery by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.category ?: "Sonstiges") }
    var selectedFolderId by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf<Int?>(editingHabit?.folderId) }

    var type by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.type ?: "BINARY") }
    var unit by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.unit ?: "") }

    var targetValueStr by rememberSaveable(inputs = arrayOf(editingHabit?.id)) {
        mutableStateOf(
            if (editingHabit != null && editingHabit.targetValue > 0f) {
                if (editingHabit.targetValue % 1f == 0f) editingHabit.targetValue.toInt().toString() else editingHabit.targetValue.toString()
            } else "1"
        )
    }

    var clickIncrementStr by rememberSaveable(inputs = arrayOf(editingHabit?.id)) {
        mutableStateOf(
            if (editingHabit != null && editingHabit.clickIncrement > 0f) {
                if (editingHabit.clickIncrement % 1f == 0f) editingHabit.clickIncrement.toInt().toString() else editingHabit.clickIncrement.toString()
            } else "1"
        )
    }

    var longPressIncrementStr by rememberSaveable(inputs = arrayOf(editingHabit?.id)) {
        val lp = editingHabit?.longPressIncrement
        mutableStateOf(
            if (lp != null && lp > 0f) {
                if (lp % 1f == 0f) lp.toInt().toString() else lp.toString()
            } else ""
        )
    }

    val initSched = remember(editingHabit?.id, defaultCarryOverEnabled) {
        CreateHabitScheduleStateHelper.extractInitialState(
            editingHabit = editingHabit,
            defaultCarryOverEnabled = defaultCarryOverEnabled
        )
    }
    val packageCState = rememberSchedulePackageCState(editingHabit?.id, initSched)
    var frequency by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(initSched.frequency) }
    var specificDaysSet by rememberSaveable(inputs = arrayOf(editingHabit?.id), stateSaver = intSetSaver) {
        mutableStateOf(initSched.specificDaysSet)
    }
    var timesWeekly by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableIntStateOf(initSched.timesWeekly) }
    var targetDaysPerMonth by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableIntStateOf(initSched.targetDaysPerMonth) }
    var targetDaysPerYear by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableIntStateOf(initSched.targetDaysPerYear) }
    var periodicMode by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(initSched.periodicMode) }
    var periodType by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(initSched.periodType) }
    var specificType by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(initSched.specificType) }
    var monthSubMode by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(initSched.monthSubMode) }
    var selectedMonthDays by rememberSaveable(inputs = arrayOf(editingHabit?.id), stateSaver = intSetSaver) {
        mutableStateOf(initSched.selectedMonthDays)
    }
    var selectedMonthWeekdayRules by rememberSaveable(
        inputs = arrayOf(editingHabit?.id),
        stateSaver = CreateHabitScheduleStateHelper.monthRuleListSaver
    ) {
        mutableStateOf(initSched.selectedMonthWeekdayRuleTokens.mapNotNull { MonthWeekdayRule.parseToken(it) })
    }
    var selectedYearDays by rememberSaveable(inputs = arrayOf(editingHabit?.id), stateSaver = stringListSaver) {
        mutableStateOf(initSched.selectedYearDays)
    }
    var weekInterval by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableIntStateOf(initSched.weekInterval) }
    var periodMultiplier by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableIntStateOf(initSched.periodMultiplier) }
    var yearSubMode by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(initSched.yearSubMode) }
    var selectedYearRelativeRules by rememberSaveable(
        inputs = arrayOf(editingHabit?.id),
        stateSaver = CreateHabitScheduleStateHelper.yearRelativeRuleListSaver
    ) {
        val parsed = initSched.selectedYearRelativeRuleTokens.mapNotNull {
            com.example.data.YearRelativeRule.parseToken(it)
        }
        mutableStateOf(parsed)
    }
    var intervalSubMode by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(initSched.intervalSubMode) }
    var intervalDays by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableIntStateOf(initSched.intervalAmount) }
    var intervalUnitCode by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(initSched.intervalUnitCode) }
    val intervalUnit = IntervalUnit.fromCode(intervalUnitCode)
    var isFlexibleInterval by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(initSched.isFlexibleInterval) }
    var cycleActiveDays by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableIntStateOf(initSched.cycleActiveDays) }
    var cycleRestDays by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableIntStateOf(initSched.cycleRestDays) }

    var startDateMillis by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableLongStateOf(editingHabit?.startDate ?: EffectiveDateHelper.defaultHabitStartMillis()) }
    var showStartDatePicker by rememberSaveable { mutableStateOf(false) }
    var showStartDateWarningDialog by rememberSaveable { mutableStateOf(false) }
    var showTypeChangeWarningDialog by rememberSaveable { mutableStateOf(false) }

    var reminderEnabled by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.reminderEnabled ?: false) }
    var remindersList by rememberSaveable(inputs = arrayOf(editingHabit?.id), stateSaver = stringListSaver) {
        if (editingHabit == null) mutableStateOf<List<String>>(emptyList())
        else {
            val list = mutableListOf<String>()
            if (editingHabit.reminderEnabled) list.add(String.format(Locale.US, "%02d:%02d", editingHabit.reminderHour, editingHabit.reminderMinute))
            if (editingHabit.customReminders.isNotBlank()) list.addAll(editingHabit.customReminders.split(",").map { it.trim() }.filter { it.isNotBlank() })
            mutableStateOf(list.distinct().sorted())
        }
    }
    var showAddCustomDialog by rememberSaveable { mutableStateOf(false) }
    var reminderToEditTime by rememberSaveable { mutableStateOf<String?>(null) }

    var minimalViableValueStr by rememberSaveable(inputs = arrayOf(editingHabit?.id)) {
        mutableStateOf(
            if (editingHabit != null && editingHabit.minimalViableValue != null) {
                if (editingHabit.minimalViableValue % 1f == 0f) editingHabit.minimalViableValue.toInt().toString() else editingHabit.minimalViableValue.toString()
            } else ""
        )
    }
    var minimalViableText by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.minimalViableText ?: "") }
    var placeholderWhy by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.why ?: "") }
    var stackedOnHabitId by rememberSaveable(inputs = arrayOf(editingHabit?.id, initialStackedHabitId)) { mutableStateOf(editingHabit?.stackedOnHabitId ?: initialStackedHabitId) }

    var isFinishable by rememberSaveable(inputs = arrayOf(editingHabit?.id, defaultChallengeModeEnabled)) {
        mutableStateOf(editingHabit?.isFinishable ?: defaultChallengeModeEnabled)
    }
    var difficulty by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.difficulty ?: "MEDIUM") }
    var challengeMode by rememberSaveable(inputs = arrayOf(editingHabit?.id, defaultChallengeModeEnabled)) {
        mutableStateOf(editingHabit?.challengeMode ?: if (defaultChallengeModeEnabled) "SUCCESS_RATE" else "ACCUMULATE")
    }
    var challengeSuccessRate by rememberSaveable(inputs = arrayOf(editingHabit?.id)) {
        mutableIntStateOf(editingHabit?.challengeSuccessRate ?: defaultChallengeSuccessRate)
    }
    var totalTargetValueStr by rememberSaveable(inputs = arrayOf(editingHabit?.id, defaultChallengeModeEnabled)) {
        mutableStateOf(
            when {
                editingHabit != null && editingHabit.totalTargetValue != null -> {
                    if (editingHabit.totalTargetValue % 1f == 0f) editingHabit.totalTargetValue.toInt().toString() else editingHabit.totalTargetValue.toString()
                }
                editingHabit == null && defaultChallengeModeEnabled -> "30"
                else -> ""
            }
        )
    }
    var isAggregateSum by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.isAggregateSum ?: false) }

    var milestoneRewards by rememberSaveable(inputs = arrayOf(editingHabit?.id), stateSaver = milestoneRewardSaver) {
        mutableStateOf(if (initialMilestoneRewards.isNotEmpty()) initialMilestoneRewards else emptyList())
    }
    var hasModifiedRewards by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(false) }
    var showAddRewardDialog by rememberSaveable { mutableStateOf(false) }
    var activeExplanation by remember { mutableStateOf<Pair<String, String>?>(null) }
    var whyError by remember { mutableStateOf(false) }
    val isWhyRequired = requireWhyOnCreate && !isEditMode

    val nameFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var currentStep by rememberSaveable { mutableIntStateOf(1) }

    LaunchedEffect(editingHabit?.id, initialMilestoneRewards) {
        if (editingHabit != null && !hasModifiedRewards && milestoneRewards.isEmpty() && initialMilestoneRewards.isNotEmpty()) {
            milestoneRewards = initialMilestoneRewards
        }
    }

    LaunchedEffect(editingHabit?.id, initialStackedHabitId) {
        stackedOnHabitId = editingHabit?.stackedOnHabitId ?: initialStackedHabitId
        selectedFolderId = editingHabit?.folderId
        if (editingHabit == null) {
            currentStep = 1
            kotlinx.coroutines.delay(200)
            try { nameFocusRequester.requestFocus(); keyboardController?.show() } catch (_: Exception) {}
        }
    }

    BackHandler(enabled = currentStep > 1) {
        currentStep = (currentStep - 1).coerceAtLeast(1)
        coroutineScope.launch { scrollState.scrollTo(0) }
    }

    val activeColor = HabitIconMapping.getColor(appAccentColorName)
    val habitPreviewColor = HabitIconMapping.getColor(selectedColor)
    val allIcons = remember { HabitIconMapping.iconList }
    val filteredIcons = remember(iconSearchQuery) {
        if (iconSearchQuery.isBlank()) allIcons else allIcons.filter { it.first.contains(iconSearchQuery, ignoreCase = true) }
    }

    val selectedStartDate = remember(startDateMillis) { java.time.Instant.ofEpochMilli(startDateMillis).atZone(java.time.ZoneId.systemDefault()).toLocalDate() }
    val startDateStr = "${selectedStartDate.dayOfMonth.toString().padStart(2, '0')}.${selectedStartDate.monthValue.toString().padStart(2, '0')}.${selectedStartDate.year}"

    val executeSave = {
        val effectivePeriodicMode = periodicMode
        val effectiveFlexibleInterval = isFlexibleInterval

        if (name.isBlank()) {
            nameError = true
            if (currentStep != 1) currentStep = 1
            coroutineScope.launch {
                scrollState.animateScrollTo(0)
                kotlinx.coroutines.delay(100)
                try { nameFocusRequester.requestFocus(); keyboardController?.show() } catch (_: Exception) {}
            }
        } else if (isWhyRequired && placeholderWhy.isBlank()) {
            whyError = true
            if (currentStep != 3) currentStep = 3
            coroutineScope.launch {
                kotlinx.coroutines.delay(120)
                scrollState.animateScrollTo((scrollState.maxValue * 0.45f).toInt())
            }
        } else {
            CreateHabitSaveHandler.buildSaveParamsAndSave(
                name = name, targetValueStr = targetValueStr, clickIncrementStr = clickIncrementStr, longPressIncrementStr = longPressIncrementStr,
                frequency = frequency, specificDaysSet = specificDaysSet, timesWeekly = timesWeekly,
                targetDaysPerMonth = targetDaysPerMonth, targetDaysPerYear = targetDaysPerYear,
                intervalDays = intervalDays, isFlexibleInterval = effectiveFlexibleInterval,
                periodicMode = effectivePeriodicMode,
                specificType = specificType, selectedMonthDays = selectedMonthDays, selectedYearDays = selectedYearDays.toSet(),
                monthSubMode = monthSubMode, selectedMonthWeekdayRules = selectedMonthWeekdayRules,
                intervalSubMode = intervalSubMode, intervalUnit = intervalUnit,
                cycleActiveDays = cycleActiveDays, cycleRestDays = cycleRestDays,
                weekInterval = weekInterval, periodMultiplier = periodMultiplier,
                yearSubMode = yearSubMode, selectedYearRelativeRules = selectedYearRelativeRules,
                remindersList = remindersList, type = type, minimalViableValueStr = minimalViableValueStr,
                minimalViableText = minimalViableText, isFinishable = isFinishable, totalTargetValueStr = totalTargetValueStr,
                unit = unit, isNegative = isNegative, category = category, selectedIcon = selectedIcon,
                selectedColor = selectedColor, startDateMillis = startDateMillis, reminderEnabled = reminderEnabled,
                description = description, milestoneRewards = milestoneRewards, placeholderWhy = placeholderWhy,
                stackedOnHabitId = stackedOnHabitId, difficulty = difficulty, folderId = selectedFolderId,
                challengeMode = challengeMode, challengeSuccessRate = challengeSuccessRate,
                isAggregateSum = isAggregateSum, packageCState = packageCState, onSave = onSave
            )
        }
    }

    val performSave = {
        if (isEditMode && originalType != null && originalIsNegative != null && originalStartDateMillis != null) {
            val hasTypeOrDirectionChange = originalType != type || originalIsNegative != isNegative
            val oldStartDate = java.time.Instant.ofEpochMilli(originalStartDateMillis).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            val newStartDate = java.time.Instant.ofEpochMilli(startDateMillis).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            val hasStartDateForward = newStartDate.isAfter(oldStartDate)
            when {
                hasTypeOrDirectionChange -> showTypeChangeWarningDialog = true
                hasStartDateForward -> showStartDateWarningDialog = true
                else -> executeSave()
            }
        } else executeSave()
    }

    val onStepSelected: (Int) -> Unit = { targetStep ->
        val clamped = targetStep.coerceIn(1, 3)
        if (clamped > 1 && name.isBlank()) {
            nameError = true
            currentStep = 1
            coroutineScope.launch {
                scrollState.animateScrollTo(0)
                kotlinx.coroutines.delay(80)
                try { nameFocusRequester.requestFocus(); keyboardController?.show() } catch (_: Exception) {}
            }
        } else if (clamped != currentStep) {
            keyboardController?.hide()
            currentStep = clamped
            coroutineScope.launch { scrollState.scrollTo(0) }
        }
    }

    val palette = rememberFrequencyPalette(activeColor)
    val topSafePadding = WindowInsets.statusBars
        .union(WindowInsets.displayCutout)
        .asPaddingValues()
        .calculateTopPadding()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Sticky Header + 100% Symmetrical 3-Step Stepper
            CreateHabitHeaderOverlay(
                isEditing = isEditMode,
                language = language,
                onDismiss = onDismiss,
                accentColor = activeColor,
                onSaveClick = if (isEditMode) { { performSave() } } else null,
                topSafePadding = topSafePadding,
                stepperContent = {
                    HabitWizardStepper(
                        currentStep = currentStep,
                        activeColor = activeColor,
                        language = language,
                        onStepSelected = onStepSelected
                    )
                }
            )

            // Middle Scrollable Wizard Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally { width -> width / 3 } + fadeIn()).togetherWith(slideOutHorizontally { width -> -width / 3 } + fadeOut())
                        } else {
                            (slideInHorizontally { width -> -width / 3 } + fadeIn()).togetherWith(slideOutHorizontally { width -> width / 3 } + fadeOut())
                        }
                    },
                    label = "wizard_step_transition"
                ) { step ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        when (step) {
                            1 -> CreateHabitStepBasis(
                                language = language,
                                name = name,
                                onNameChange = { name = it },
                                nameError = nameError,
                                onNameErrorChange = { nameError = it },
                                description = description,
                                onDescriptionChange = { description = it },
                                nameFocusRequester = nameFocusRequester,
                                selectedColor = selectedColor,
                                onColorSelect = { selectedColor = it },
                                selectedIcon = selectedIcon,
                                onIconSelect = { selectedIcon = it },
                                iconSearchQuery = iconSearchQuery,
                                onIconSearchQueryChange = { iconSearchQuery = it },
                                activeColor = activeColor,
                                habitPreviewColor = habitPreviewColor,
                                filteredIcons = filteredIcons
                            )
                            2 -> CreateHabitStepSchedule(
                                language = language,
                                activeColor = activeColor,
                                isNegative = isNegative,
                                onNegativeChange = { isNegative = it },
                                isEditMode = isEditMode,
                                hasDirectionChanged = isEditMode && originalIsNegative != isNegative,
                                hasTypeChanged = isEditMode && originalType != type,
                                type = type,
                                onTypeChange = { type = it },
                                targetValueStr = targetValueStr,
                                onTargetValueChange = { targetValueStr = it },
                                clickIncrementStr = clickIncrementStr,
                                onClickIncrementChange = { clickIncrementStr = it },
                                longPressIncrementStr = longPressIncrementStr,
                                onLongPressIncrementChange = { longPressIncrementStr = it },
                                unit = unit,
                                onUnitChange = { unit = it },
                                frequency = frequency,
                                onFrequencyChange = {
                                    frequency = it
                                },
                                periodType = periodType,
                                onPeriodTypeChange = { newPeriodType ->
                                    periodType = newPeriodType
                                    if (newPeriodType == "YEAR") {
                                        periodMultiplier = periodMultiplier.coerceIn(1, 5)
                                    }
                                },
                                timesWeekly = timesWeekly,
                                onTimesWeeklyChange = { timesWeekly = it },
                                targetDaysPerMonth = targetDaysPerMonth,
                                onTargetDaysPerMonthChange = { targetDaysPerMonth = it },
                                targetDaysPerYear = targetDaysPerYear,
                                onTargetDaysPerYearChange = { targetDaysPerYear = it },
                                periodicMode = periodicMode,
                                onPeriodicModeChange = { periodicMode = it },
                                isAggregateSum = isAggregateSum,
                                onIsAggregateSumChange = { isAggregateSum = it },
                                specificType = specificType,
                                onSpecificTypeChange = { specificType = it },
                                specificDaysSet = specificDaysSet,
                                onToggleWeekday = { day ->
                                    specificDaysSet = if (day in specificDaysSet) {
                                        if (specificDaysSet.size > 1) specificDaysSet - day else specificDaysSet
                                    } else specificDaysSet + day
                                },
                                selectedMonthDays = selectedMonthDays,
                                onToggleMonthDay = { day ->
                                    selectedMonthDays = if (day in selectedMonthDays) {
                                        if (selectedMonthDays.size + selectedMonthWeekdayRules.size > 1) selectedMonthDays - day else selectedMonthDays
                                    } else selectedMonthDays + day
                                },
                                selectedYearDays = selectedYearDays.toSet(),
                                onAddYearDay = { dateStr -> if (dateStr !in selectedYearDays) selectedYearDays = selectedYearDays + dateStr },
                                onRemoveYearDay = { dateStr -> selectedYearDays = selectedYearDays - dateStr },
                                intervalDays = intervalDays,
                                onIntervalDaysChange = { intervalDays = it },
                                isFlexibleInterval = isFlexibleInterval,
                                onIsFlexibleIntervalChange = { isFlexibleInterval = it },
                                startDateMillis = startDateMillis,
                                startDateStr = startDateStr,
                                onStartDateClick = { showStartDatePicker = true },
                                onShowInfoDialog = { title, explanation -> activeExplanation = title to explanation },
                                monthSubMode = monthSubMode,
                                onMonthSubModeChange = { monthSubMode = it },
                                selectedMonthWeekdayRules = selectedMonthWeekdayRules,
                                onToggleMonthWeekdayRule = { rule ->
                                    selectedMonthWeekdayRules = if (rule in selectedMonthWeekdayRules) {
                                        if (selectedMonthDays.size + selectedMonthWeekdayRules.size > 1) selectedMonthWeekdayRules - rule else selectedMonthWeekdayRules
                                    } else {
                                        selectedMonthWeekdayRules + rule
                                    }
                                },
                                intervalSubMode = intervalSubMode,
                                onIntervalSubModeChange = { intervalSubMode = it },
                                intervalUnit = intervalUnit,
                                onIntervalUnitChange = { newUnit ->
                                    intervalUnitCode = newUnit.code
                                    intervalDays = intervalDays.coerceIn(1, newUnit.maxAmount)
                                },
                                cycleActiveDays = cycleActiveDays,
                                onCycleActiveDaysChange = { cycleActiveDays = it },
                                cycleRestDays = cycleRestDays,
                                onCycleRestDaysChange = { cycleRestDays = it },
                                weekInterval = weekInterval,
                                onWeekIntervalChange = { weekInterval = it.coerceIn(1, 12) },
                                periodMultiplier = periodMultiplier,
                                onPeriodMultiplierChange = { newMult ->
                                    val maxM = if (periodType == "YEAR") 5 else 12
                                    val clampedM = newMult.coerceIn(1, maxM)
                                    periodMultiplier = clampedM
                                    timesWeekly = timesWeekly.coerceIn(1, 7 * clampedM)
                                    targetDaysPerMonth = targetDaysPerMonth.coerceIn(1, 30 * clampedM)
                                    targetDaysPerYear = targetDaysPerYear.coerceIn(1, 365 * clampedM)
                                },
                                yearSubMode = yearSubMode,
                                onYearSubModeChange = { yearSubMode = it },
                                selectedYearRelativeRules = selectedYearRelativeRules,
                                onAddYearRelativeRule = { rule ->
                                    if (selectedYearRelativeRules.none { it.toToken() == rule.toToken() }) {
                                        selectedYearRelativeRules = selectedYearRelativeRules + rule
                                    }
                                },
                                onRemoveYearRelativeRule = { rule ->
                                    selectedYearRelativeRules = selectedYearRelativeRules.filter { it.toToken() != rule.toToken() }
                                },
                                packageCState = packageCState
                            )
                            else -> CreateHabitStepExtras(
                                language = language,
                                activeColor = activeColor,
                                name = name,
                                selectedIcon = selectedIcon,
                                frequency = frequency,
                                timesWeekly = timesWeekly,
                                targetDaysPerMonth = targetDaysPerMonth,
                                targetDaysPerYear = targetDaysPerYear,
                                specificType = specificType,
                                specificDaysSet = specificDaysSet,
                                selectedMonthDays = selectedMonthDays,
                                selectedYearDays = selectedYearDays.toSet(),
                                intervalDays = intervalDays,
                                unit = unit,
                                remindersList = remindersList,
                                onAddReminderClick = { reminderToEditTime = null; showAddCustomDialog = true },
                                onRemoveReminder = { index ->
                                    remindersList.getOrNull(index)?.let { item ->
                                        remindersList = remindersList - item
                                        if (remindersList.isEmpty()) reminderEnabled = false
                                    }
                                },
                                onEditReminder = { _, time -> reminderToEditTime = time; showAddCustomDialog = true },
                                allFolders = allFolders,
                                selectedFolderId = selectedFolderId,
                                onFolderSelected = { selectedFolderId = it },
                                onCreateFolder = onCreateFolder,
                                startDateStr = startDateStr,
                                type = type,
                                placeholderWhy = placeholderWhy,
                                onMotivationWhyChange = {
                                    placeholderWhy = it
                                    if (it.isNotBlank()) whyError = false
                                },
                                minimalViableValueStr = minimalViableValueStr,
                                minimalViableText = minimalViableText,
                                onMinimalViableRuleChange = { input ->
                                    if (type == "NUMBER") {
                                        if (input.isEmpty() || input.matches(Regex("""^\d*([.,]\d*)?$"""))) minimalViableValueStr = input
                                    } else minimalViableText = input
                                },
                                stackedOnHabitId = stackedOnHabitId,
                                onSelectStackedHabit = { habit -> stackedOnHabitId = habit?.id },
                                activeHabits = activeHabits.filter { it.id != editingHabitId },
                                isNegative = isNegative,
                                targetValueStr = targetValueStr,
                                isFinishable = isFinishable,
                                onFinishableChange = { isFinishable = it },
                                totalTargetValueStr = totalTargetValueStr,
                                onTotalTargetValueChange = { totalTargetValueStr = it },
                                difficulty = difficulty,
                                onDifficultyChange = { difficulty = it },
                                challengeMode = challengeMode,
                                onChallengeModeChange = { challengeMode = it },
                                challengeSuccessRate = challengeSuccessRate,
                                onChallengeSuccessRateChange = { challengeSuccessRate = it },
                                milestoneRewards = milestoneRewards,
                                onAddRewardClick = { showAddRewardDialog = true },
                                onRemoveReward = { reward ->
                                    hasModifiedRewards = true
                                    val removeIdx = if (reward.id != 0) {
                                        milestoneRewards.indexOfFirst { it.id == reward.id }
                                    } else {
                                        val refIdx = milestoneRewards.indexOfFirst { it === reward }
                                        if (refIdx >= 0) refIdx else milestoneRewards.indexOfFirst { it == reward }
                                    }
                                    if (removeIdx >= 0) {
                                        milestoneRewards = milestoneRewards.filterIndexed { idx, _ -> idx != removeIdx }
                                    }
                                },
                                highlightMinimalViablePrompt = minimalViablePromptEnabled,
                                isWhyRequired = isWhyRequired,
                                whyError = whyError,
                                onShowInfoDialog = { title, explanation -> activeExplanation = title to explanation }
                            )
                        }
                    }
                }
            }

            // Symmetrical Docked Bottom Action Bar (Next -> Next -> Create)
            CreateHabitNavigationButtons(
                currentStep = currentStep,
                totalSteps = 3,
                isEditing = isEditMode,
                language = language,
                activeColor = activeColor,
                onDismiss = onDismiss,
                onBackStep = { onStepSelected(currentStep - 1) },
                onNextStep = { onStepSelected(currentStep + 1) },
                onPerformSave = { performSave() }
            )
        }

        CreateHabitDialogsOverlay(
            showStartDatePicker = showStartDatePicker, startDateMillis = startDateMillis,
            onStartDateSelected = { startDateMillis = it; showStartDatePicker = false }, onDismissStartDatePicker = { showStartDatePicker = false },
            showAddRewardDialog = showAddRewardDialog, onAddReward = { newReward -> hasModifiedRewards = true; milestoneRewards = milestoneRewards + newReward; showAddRewardDialog = false },
            onDismissRewardDialog = { showAddRewardDialog = false }, activeExplanation = activeExplanation, onDismissExplanation = { activeExplanation = null },
            showAddCustomDialog = showAddCustomDialog, reminderToEditTime = reminderToEditTime,
            onConfirmReminder = { hour, min ->
                val formatted = String.format(Locale.US, "%02d:%02d", hour, min)
                remindersList = if (reminderToEditTime != null) (remindersList.filter { it != reminderToEditTime } + formatted).distinct().sorted() else (remindersList + formatted).distinct().sorted()
                reminderToEditTime = null; showAddCustomDialog = false; reminderEnabled = true
            },
            onDismissReminderDialog = { showAddCustomDialog = false; reminderToEditTime = null; if (remindersList.isEmpty()) reminderEnabled = false },
            showStartDateWarningDialog = showStartDateWarningDialog, onConfirmStartDateWarning = { showStartDateWarningDialog = false; executeSave() },
            onDismissStartDateWarning = { showStartDateWarningDialog = false },
            showTypeChangeWarningDialog = showTypeChangeWarningDialog,
            onConfirmTypeChangeWarning = {
                showTypeChangeWarningDialog = false
                val oldStartDate = originalStartDateMillis?.let { java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.systemDefault()).toLocalDate() }
                val newStartDate = java.time.Instant.ofEpochMilli(startDateMillis).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                if (oldStartDate != null && newStartDate.isAfter(oldStartDate)) {
                    showStartDateWarningDialog = true
                } else {
                    executeSave()
                }
            },
            onDismissTypeChangeWarning = { showTypeChangeWarningDialog = false },
            accentColor = activeColor,
            isFinishableHabit = isFinishable,
            language = language
        )
    }
}
