package com.example.ui.screens.settings

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.HabitsViewModel
import com.example.ui.theme.PrimaryViolet

/**
 * Settings section for App Appearance, E-Ink mode, Languages, Accent Colors, and Folder Tinting.
 * Behavior/logic settings (Day Start, Game Mode, Haptics, Info Cards, Onboarding) live in BehaviorSettingsSection.
 */
fun LazyListScope.appearanceSettingsSection(
    language: String,
    themeMode: String,
    isDark: Boolean,
    coloredFolderCardsEnabled: Boolean = true,
    christmasDecorEnabled: Boolean = true,
    showChristmasDecorSetting: Boolean = false,
    newYearsEveDecorEnabled: Boolean = true,
    showNewYearsEveDecorSetting: Boolean = false,
    accentColorName: String,
    accentColor: Color = PrimaryViolet,
    viewModel: HabitsViewModel
) {
    // 1. Sprache & Region
    item {
        AppearanceLanguageCard(
            language = language,
            accentColor = accentColor,
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 2. App Theme (Dunkel / Hell / System)
    item {
        AppearanceThemeCard(
            themeMode = themeMode,
            isDark = isDark,
            language = language,
            accentColor = accentColor,
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 3. E-Ink Modus (0ms Snap, reines Weiß, Konturen für Onyx Boox & E-Paper)
    item {
        AppearanceEInkCard(
            language = language,
            accentColor = accentColor,
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 4. Akzentfarbe (Material You / Feste Farben)
    item {
        AppearanceAccentColorCard(
            accentColorName = accentColorName,
            language = language,
            accentColor = accentColor,
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 5. Gefärbte Ordner
    item {
        AppearanceColoredFoldersCard(
            coloredFolderCardsEnabled = coloredFolderCardsEnabled,
            language = language,
            accentColor = accentColor,
            viewModel = viewModel
        )
    }

    // 6. Weihnachts-Deko (nur vom 1.–30. Dezember sichtbar)
    if (showChristmasDecorSetting) {
        item { Spacer(modifier = Modifier.height(10.dp)) }

        item {
            AppearanceChristmasDecorCard(
                christmasDecorEnabled = christmasDecorEnabled,
                language = language,
                accentColor = accentColor,
                viewModel = viewModel
            )
        }
    }

    // 7. Silvester- & Neujahrs-Feuerwerk (am 31. Dezember & 1. Januar sichtbar)
    if (showNewYearsEveDecorSetting) {
        item { Spacer(modifier = Modifier.height(10.dp)) }

        item {
            AppearanceNewYearsEveDecorCard(
                newYearsEveDecorEnabled = newYearsEveDecorEnabled,
                language = language,
                accentColor = accentColor,
                viewModel = viewModel
            )
        }
    }
}
