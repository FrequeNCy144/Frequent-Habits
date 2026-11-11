package com.example.ui.screens.createhabit

import androidx.compose.runtime.Composable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import com.example.data.HabitFolder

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
    allFolders: List<HabitFolder>,
    selectedFolderId: Int?,
    onFolderSelected: (Int?) -> Unit,
    onCreateFolder: ((name: String, icon: String, color: String) -> Int)?
) {
    HabitBasicInfoCard(
        language = language,
        name = name,
        onNameChange = onNameChange,
        nameError = nameError,
        onNameErrorChange = onNameErrorChange,
        description = description,
        onDescriptionChange = onDescriptionChange,
        nameFocusRequester = nameFocusRequester
    )

    HabitAppearanceCard(
        language = language,
        selectedColor = selectedColor,
        onColorSelect = onColorSelect,
        selectedIcon = selectedIcon,
        onIconSelect = onIconSelect,
        iconSearchQuery = iconSearchQuery,
        onIconSearchQueryChange = onIconSearchQueryChange,
        activeColor = activeColor,
        filteredIcons = filteredIcons
    )

    HabitFolderSelectionCard(
        allFolders = allFolders,
        selectedFolderId = selectedFolderId,
        onFolderSelected = onFolderSelected,
        language = language,
        accentColor = activeColor,
        onCreateFolder = onCreateFolder
    )
}
