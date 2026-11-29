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
import com.example.data.MilestoneReward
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
    initialMilestoneRewards: List<MilestoneReward> = emptyList(),
    initialStackedHabitId: Int? = null,
    activeHabits: List<Habit> = emptyList(),
    allFolders: List<HabitFolder> = emptyList(),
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
    var selectedColor by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.color ?: "purple") }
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

    var frequency by rememberSaveable(inputs = arrayOf(editingHabit?.id)) {
        val initialFreq = when (editingHabit?.frequency) { "EVERYDAY", null -> "DAILY"; else -> editingHabit.frequency }
        mutableStateOf(initialFreq)
    }
    var specificDaysSet by rememberSaveable(inputs = arrayOf(editingHabit?.id), stateSaver = intSetSaver) {
        val rawDays = editingHabit?.specificDays
        val days = rawDays?.split(",")?.mapNotNull { it.trim().toIntOrNull() }?.toSet()
        mutableStateOf(if (!days.isNullOrEmpty()) days else setOf(1, 2, 3, 4, 5))
    }
    var timesWeekly by rememberSaveable(inputs = arrayOf(editingHabit?.id)) {
        val raw = editingHabit?.specificDays ?: ""
        val num = (if (raw.contains(":")) raw.substringBefore(":") else raw).toIntOrNull() ?: 3
        mutableIntStateOf(if (editingHabit?.frequency == "TIMES_WEEKLY") num else 3)
    }
    var targetDaysPerMonth by rememberSaveable(inputs = arrayOf(editingHabit?.id)) {
        val raw = editingHabit?.specificDays ?: ""
        val num = (if (raw.contains(":")) raw.substringBefore(":") else raw).toIntOrNull() ?: 15
        mutableIntStateOf(if (editingHabit?.frequency == "TIMES_MONTHLY") num else 15)
    }
    var targetDaysPerYear by rememberSaveable(inputs = arrayOf(editingHabit?.id)) {
        val raw = editingHabit?.specificDays ?: ""
        val num = (if (raw.contains(":")) raw.substringBefore(":") else raw).toIntOrNull() ?: 50
        mutableIntStateOf(if (editingHabit?.frequency == "TIMES_YEARLY") num else 50)
    }
    var periodicMode by rememberSaveable(inputs = arrayOf(editingHabit?.id)) {
        val raw = editingHabit?.specificDays ?: ""
        val mode = if (raw.contains(":calendar")) "CALENDAR" else if (raw.contains(":rolling")) "ROLLING" else null
        mutableStateOf(if (editingHabit != null && editingHabit.frequency in listOf("TIMES_WEEKLY", "TIMES_MONTHLY", "TIMES_YEARLY")) (mode ?: "ROLLING") else "ROLLING")
    }
    var periodType by rememberSaveable(inputs = arrayOf(editingHabit?.id)) {
        mutableStateOf(
            when (editingHabit?.frequency) {
                "TIMES_MONTHLY" -> "MONTH"
                "TIMES_YEARLY" -> "YEAR"
                else -> "WEEK"
            }
        )
    }
    var specificType by rememberSaveable(inputs = arrayOf(editingHabit?.id)) {
        val raw = editingHabit?.specificDays ?: ""
        mutableStateOf(
            when {
                raw.startsWith("month:") -> "MONTH"
                raw.startsWith("year:") -> "YEAR"
                else -> "WEEK"
            }
        )
    }
    var selectedMonthDays by rememberSaveable(inputs = arrayOf(editingHabit?.id), stateSaver = intSetSaver) {
        val raw = editingHabit?.specificDays ?: ""
        if (raw.startsWith("month:")) {
            val set = raw.removePrefix("month:").split(",").mapNotNull {
                if (it == "L" || it == "last" || it == "32") 32 else it.trim().toIntOrNull()
            }.toSet()
            mutableStateOf(if (set.isNotEmpty()) set else setOf(1, 15))
        } else {
            mutableStateOf(setOf(1, 15))
        }
    }
    var selectedYearDays by rememberSaveable(inputs = arrayOf(editingHabit?.id), stateSaver = stringListSaver) {
        val raw = editingHabit?.specificDays ?: ""
        if (raw.startsWith("year:")) {
            val list = raw.removePrefix("year:").split(",").map { it.trim() }.filter { it.isNotBlank() }
            mutableStateOf(list)
        } else {
            mutableStateOf(emptyList())
        }
    }
    var intervalDays by rememberSaveable(inputs = arrayOf(editingHabit?.id)) {
        val raw = editingHabit?.specificDays ?: ""
        val daysPart = if (raw.contains(":")) raw.substringBefore(":") else raw
        mutableIntStateOf(if (editingHabit?.frequency == "INTERVAL") daysPart.toIntOrNull() ?: 2 else 2)
    }
    var isFlexibleInterval by rememberSaveable(inputs = arrayOf(editingHabit?.id)) {
        val raw = editingHabit?.specificDays ?: ""
        val isAlternate = raw.contains(":alternate")
        mutableStateOf(!isAlternate)
    }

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

    var isFinishable by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.isFinishable ?: false) }
    var difficulty by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.difficulty ?: "MEDIUM") }
    var challengeMode by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.challengeMode ?: "ACCUMULATE") }
    var challengeSuccessRate by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableIntStateOf(editingHabit?.challengeSuccessRate ?: 90) }
    var totalTargetValueStr by rememberSaveable(inputs = arrayOf(editingHabit?.id)) {
        mutableStateOf(
            if (editingHabit != null && editingHabit.totalTargetValue != null) {
                if (editingHabit.totalTargetValue % 1f == 0f) editingHabit.totalTargetValue.toInt().toString() else editingHabit.totalTargetValue.toString()
            } else ""
        )
    }
    var isAggregateSum by rememberSaveable(inputs = arrayOf(editingHabit?.id)) { mutableStateOf(editingHabit?.isAggregateSum ?: false) }

    var milestoneRewards by rememberSaveable(inputs = arrayOf(editingHabit?.id), stateSaver = milestoneRewardSaver) {
        mutableStateOf(if (initialMilestoneRewards.isNotEmpty()) initialMilestoneRewards else emptyList())
    }
    var showAddRewardDialog by rememberSaveable { mutableStateOf(false) }
    var activeExplanation by remember { mutableStateOf<Pair<String, String>?>(null) }

    val nameFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var currentStep by rememberSaveable { mutableIntStateOf(1) }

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

    val activeColor = HabitIconMapping.getColor(selectedColor)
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
        } else {
            CreateHabitSaveHandler.buildSaveParamsAndSave(
                name = name, targetValueStr = targetValueStr, clickIncrementStr = clickIncrementStr, longPressIncrementStr = longPressIncrementStr,
                frequency = frequency, specificDaysSet = specificDaysSet, timesWeekly = timesWeekly,
                targetDaysPerMonth = targetDaysPerMonth, targetDaysPerYear = targetDaysPerYear,
                intervalDays = intervalDays, isFlexibleInterval = effectiveFlexibleInterval,
                periodicMode = effectivePeriodicMode,
                specificType = specificType, selectedMonthDays = selectedMonthDays, selectedYearDays = selectedYearDays.toSet(),
                remindersList = remindersList, type = type, minimalViableValueStr = minimalViableValueStr,
                minimalViableText = minimalViableText, isFinishable = isFinishable, totalTargetValueStr = totalTargetValueStr,
                unit = unit, isNegative = isNegative, category = category, selectedIcon = selectedIcon,
                selectedColor = selectedColor, startDateMillis = startDateMillis, reminderEnabled = reminderEnabled,
                description = description, milestoneRewards = milestoneRewards, placeholderWhy = placeholderWhy,
                stackedOnHabitId = stackedOnHabitId, difficulty = difficulty, folderId = selectedFolderId,
                challengeMode = challengeMode, challengeSuccessRate = challengeSuccessRate,
                isAggregateSum = isAggregateSum, onSave = onSave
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

    Box(modifier = Modifier.fillMaxSize().background(AppBg)) {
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
                                filteredIcons = filteredIcons,
                                isNegative = isNegative,
                                onNegativeChange = { isNegative = it },
                                isEditMode = isEditMode,
                                hasDirectionChanged = isEditMode && originalIsNegative != isNegative,
                                onShowInfoDialog = { title, explanation -> activeExplanation = title to explanation }
                            )
                            2 -> CreateHabitStepSchedule(
                                language = language,
                                activeColor = activeColor,
                                isNegative = isNegative,
                                isEditMode = isEditMode,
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
                                onPeriodTypeChange = { periodType = it },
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
                                        if (selectedMonthDays.size > 1) selectedMonthDays - day else selectedMonthDays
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
                                onShowInfoDialog = { title, explanation -> activeExplanation = title to explanation }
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
                                onMotivationWhyChange = { placeholderWhy = it },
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
                                onRemoveReward = { reward -> milestoneRewards = milestoneRewards.filter { it.id != reward.id } },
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
            showAddRewardDialog = showAddRewardDialog, onAddReward = { newReward -> milestoneRewards = milestoneRewards + newReward; showAddRewardDialog = false },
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
            language = language
        )
    }
}
