package com.example.ui.screens.settings

import android.content.Context
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.HabitsViewModel

/**
 * Settings section for App Appearance, E-Ink mode, Languages, Widgets, and Display options.
 * Composed of clean, modular cards adhering to Rule 3 (<600 lines per file).
 */
fun LazyListScope.appearanceSettingsSection(
    language: String,
    themeMode: String,
    isDark: Boolean,
    isVibrationEnabled: Boolean,
    isInfoCardsEnabled: Boolean,
    coloredFolderCardsEnabled: Boolean = true,
    widgetOpacity: Float,
    accentColorName: String,
    viewModel: HabitsViewModel,
    context: Context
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

    // 6. Infokarten, Gefärbte Ordner & Haptik
    item {
        AppearanceFeedbackAndCardsSection(
            isInfoCardsEnabled = isInfoCardsEnabled,
            coloredFolderCardsEnabled = coloredFolderCardsEnabled,
            isVibrationEnabled = isVibrationEnabled,
            language = language,
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 7. Einführung & Spielmodus
    item {
        AppearanceOnboardingAndGameModeCard(
            language = language,
            viewModel = viewModel
        )
    }
}
