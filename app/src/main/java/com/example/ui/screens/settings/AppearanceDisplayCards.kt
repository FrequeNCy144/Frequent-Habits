package com.example.ui.screens.settings

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tr
import com.example.ui.*
import com.example.ui.components.AppSegmentedButtonWithIcons
import com.example.ui.theme.*

@Composable
fun AppearanceLanguageCard(
    language: String,
    viewModel: HabitsViewModel
) {
    val isEInk = LocalEInkMode.current
    val strokeWidth = if (isEInk) 1.5.dp else 1.dp
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder

    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(strokeWidth, borderColor, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = PrimaryViolet, modifier = Modifier.size(20.dp))
                Text(
                    text = tr(language, "Sprache & Region", "Language & Region"),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            LanguageDropdown(
                currentLanguage = language,
                onLanguageSelected = { viewModel.setLanguage(it) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun AppearanceWidgetCard(
    widgetOpacity: Float,
    language: String,
    viewModel: HabitsViewModel
) {
    val widgetScale by viewModel.widgetScale.collectAsStateWithLifecycle()
    val isEInk = LocalEInkMode.current
    val strokeWidth = if (isEInk) 1.5.dp else 1.dp
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder

    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(strokeWidth, borderColor, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Widgets,
                    contentDescription = null,
                    tint = PrimaryViolet,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = tr(language, "Homescreen-Widget", "Homescreen Widget"),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tr(
                    language,
                    "Passe Transparenz und Skalierung für Smartphones und Tablets (z. B. Boox) an.",
                    "Customize opacity and scale for phones and tablets (e.g. Boox)."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = tr(language, "Hintergrund-Transparenz", "Background Opacity"),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    text = "${(widgetOpacity * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = PrimaryViolet,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Slider(
                value = widgetOpacity,
                onValueChange = { newOpacity ->
                    viewModel.setWidgetOpacity(newOpacity)
                },
                valueRange = 0.0f..1.0f,
                colors = SliderDefaults.colors(
                    thumbColor = PrimaryViolet,
                    activeTrackColor = PrimaryViolet,
                    inactiveTrackColor = ProgressTrack
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = tr(language, "Widget-Größe & Skalierung (Tablet / E-Ink):", "Widget Size & Scaling (Tablet / E-Ink):"),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            AppSegmentedButtonWithIcons(
                options = listOf(
                    tr(language, "100%", "100%") to Icons.Default.Smartphone,
                    tr(language, "120%", "120%") to Icons.Default.Tablet,
                    tr(language, "140%", "140%") to Icons.Default.TabletAndroid
                ),
                selectedIndex = when {
                    widgetScale >= 1.35f -> 2
                    widgetScale >= 1.15f -> 1
                    else -> 0
                },
                onOptionSelected = { index ->
                    val scale = when (index) {
                        0 -> com.example.data.WidgetPreferences.SCALE_STANDARD
                        1 -> com.example.data.WidgetPreferences.SCALE_LARGE
                        else -> com.example.data.WidgetPreferences.SCALE_EXTRA_LARGE
                    }
                    viewModel.setWidgetScale(scale)
                },
                testTagPrefix = "widget_scale_toggle"
            )
        }
    }
}

@Composable
fun AppearanceFeedbackAndCardsSection(
    isInfoCardsEnabled: Boolean,
    coloredFolderCardsEnabled: Boolean,
    isVibrationEnabled: Boolean,
    language: String,
    viewModel: HabitsViewModel
) {
    val isEInk = LocalEInkMode.current
    val strokeWidth = if (isEInk) 1.5.dp else 1.dp
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder

    // Card 1: Infokarten
    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(strokeWidth, borderColor, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Info Cards",
                        tint = PrimaryViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = tr(language, "Infokarten & Hinweise", "Info Cards & Tips"),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tr(language, "Blendet Erklärungen und Info-Buttons ein", "Display explanatory cards and info icons"),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Switch(
                    checked = isInfoCardsEnabled,
                    onCheckedChange = { viewModel.setInfoCardsEnabled(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = PrimaryViolet,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = ProgressTrack
                    )
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Card 2: Gefärbte Ordner
    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(strokeWidth, borderColor, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderSpecial,
                        contentDescription = "Colored Folders",
                        tint = PrimaryViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = tr(language, "Gefärbte Ordner", "ფერადი საქაღალდეები", "彩色文件夹", "Colored Folders"),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tr(
                                language,
                                "Ordnerhintergrund in der gewählten Ordnerfarbe einfärben",
                                "Tint folder background in its assigned folder color"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Switch(
                    checked = coloredFolderCardsEnabled,
                    onCheckedChange = { viewModel.setColoredFolderCardsEnabled(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = PrimaryViolet,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = ProgressTrack
                    )
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Card 3: Vibration
    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(strokeWidth, borderColor, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Vibration,
                        contentDescription = "Vibration",
                        tint = PrimaryViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = tr(language, "Vibration beim Abhaken", "Haptic Feedback"),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tr(language, "Haptischer Impuls beim Erledigen von Aufgaben", "Short vibration pulse on task completion"),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Switch(
                    checked = isVibrationEnabled,
                    onCheckedChange = { viewModel.setVibrationEnabled(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = PrimaryViolet,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = ProgressTrack
                    )
                )
            }
        }
    }
}

@Composable
fun AppearanceOnboardingAndGameModeCard(
    language: String,
    viewModel: HabitsViewModel
) {
    val isEInk = LocalEInkMode.current
    val strokeWidth = if (isEInk) 1.5.dp else 1.dp
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder

    val gameMode by viewModel.gameMode.collectAsStateWithLifecycle()
    val unlockedSlots by viewModel.unlockedStorySlots.collectAsStateWithLifecycle()
    val allHabitsList by viewModel.allHabits.collectAsStateWithLifecycle()
    val activeCount = remember(allHabitsList) { allHabitsList.filter { !it.isArchived }.size }

    // Einführung
    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(strokeWidth, borderColor, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.RestartAlt, contentDescription = null, tint = PrimaryViolet, modifier = Modifier.size(20.dp))
                Text(
                    text = tr(language, "Einführung & Onboarding", "Introduction & Onboarding"),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tr(language, "Starte die Einführung erneut, um alle App-Tipps zu sehen.", "Restart the introduction to review all app tips."),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Button(
                onClick = { viewModel.resetOnboarding() },
                colors = ButtonDefaults.buttonColors(containerColor = ProgressTrack),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("btn_restart_onboarding")
            ) {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr(language, "Einführung neu starten", "Restart Introduction"),
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Spielmodus
    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(strokeWidth, borderColor, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.VideogameAsset, contentDescription = null, tint = PrimaryViolet, modifier = Modifier.size(20.dp))
                Text(
                    text = tr(language, "App-Spielmodus", "Game Mode"),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tr(
                    language,
                    "Wähle zwischen dem schrittweisen Story-Modus (30-Tage Challenge für Slot-Freischaltungen) und dem Freien Spiel (unbegrenzte Gewohnheiten).",
                    "Choose between Story Mode (30-day challenges to unlock slots) and Free Play (unlimited habits)."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = gameMode == "STORY",
                    onClick = { viewModel.setGameMode("STORY", activeCount) },
                    label = {
                        Text(text = tr(language, "🎮 Story-Modus", "🎮 Story Mode"))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryViolet.copy(alpha = 0.2f),
                        selectedLabelColor = PrimaryViolet
                    ),
                    modifier = Modifier.weight(1f)
                )

                FilterChip(
                    selected = gameMode == "FREE",
                    onClick = { viewModel.setGameMode("FREE", activeCount) },
                    label = {
                        Text(text = tr(language, "🔓 Freies Spiel", "🔓 Free Play"))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryViolet.copy(alpha = 0.2f),
                        selectedLabelColor = PrimaryViolet
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            if (gameMode == "STORY") {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = PrimaryViolet.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = tr(language, "Status: $activeCount / $unlockedSlots Slots belegt", "Status: $activeCount / $unlockedSlots Slots occupied"),
                            style = MaterialTheme.typography.labelMedium,
                            color = PrimaryViolet,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tr(
                                language,
                                "Bestehende Gewohnheiten bleiben vollständig erhalten. Deine Freischaltungen passen sich automatisch an deinen aktuellen Stand an.",
                                "Existing habits are fully preserved. Your unlocked slots automatically adjust to your current habit count."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}
