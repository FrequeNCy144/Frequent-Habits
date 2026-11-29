package com.example.ui.screens.createhabit

import androidx.compose.runtime.Composable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color

@Composable
fun CreateHabitStepBasis(
    language: String,
    name: String,
    onNameChange: (String) -> Unit,
    nameError: Boolean,
    onNameErrorChange: (Boolean) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    nameFocusRequester: FocusRequester,
    selectedColor: String,
    onColorSelect: (String) -> Unit,
    selectedIcon: String,
    onIconSelect: (String) -> Unit,
    iconSearchQuery: String,
    onIconSearchQueryChange: (String) -> Unit,
    activeColor: Color,
    filteredIcons: List<Pair<String, Int>>,
    isNegative: Boolean,
    onNegativeChange: (Boolean) -> Unit,
    isEditMode: Boolean,
    hasDirectionChanged: Boolean,
    onShowInfoDialog: (String, String) -> Unit
) {
    // Step 1: Pure, uncluttered Habit Idea & Look (Icon, Name, Note, Color, Direction)
    HabitIdentityHeroCard(
        language = language,
        name = name,
        onNameChange = onNameChange,
        nameError = nameError,
        onNameErrorChange = onNameErrorChange,
        description = description,
        onDescriptionChange = onDescriptionChange,
        nameFocusRequester = nameFocusRequester,
        selectedColor = selectedColor,
        onColorSelect = onColorSelect,
        selectedIcon = selectedIcon,
        onIconSelect = onIconSelect,
        iconSearchQuery = iconSearchQuery,
        onIconSearchQueryChange = onIconSearchQueryChange,
        activeColor = activeColor,
        filteredIcons = filteredIcons,
        isNegative = isNegative,
        onNegativeChange = onNegativeChange,
        isEditMode = isEditMode,
        hasDirectionChanged = hasDirectionChanged,
        onShowInfoDialog = onShowInfoDialog
    )
}
