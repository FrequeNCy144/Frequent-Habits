package com.example.ui.screens.settings

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.HabitsViewModel

/**
 * Settings section for App Appearance, E-Ink mode, Languages, Accent Colors, Widgets, and Folder Tinting.
 * Behavior/logic settings (Day Start, Game Mode, Haptics, Info Cards, Onboarding) live in BehaviorSettingsSection.
 */
fun LazyListScope.appearanceSettingsSection(
    language: String,
    themeMode: String,
    isDark: Boolean,
    coloredFolderCardsEnabled: Boolean = true,
    widgetOpacity: Float,
    accentColorName: String,
    viewModel: HabitsViewModel
) {
    // 1. Sprache & Region
    item {
        AppearanceLanguageCard(
            language = language,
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
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 3. E-Ink Modus (0ms Snap, reines Weiß, Konturen für Onyx Boox & E-Paper)
    item {
        AppearanceEInkCard(
            language = language,
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 4. Akzentfarbe (Material You / Feste Farben)
    item {
        AppearanceAccentColorCard(
            accentColorName = accentColorName,
            language = language,
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 5. Homescreen-Widget (Transparenz & Tablet/E-Ink Skalierung)
    item {
        AppearanceWidgetCard(
            widgetOpacity = widgetOpacity,
            language = language,
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 6. Gefärbte Ordner
    item {
        AppearanceColoredFoldersCard(
            coloredFolderCardsEnabled = coloredFolderCardsEnabled,
            language = language,
            viewModel = viewModel
        )
    }
}
