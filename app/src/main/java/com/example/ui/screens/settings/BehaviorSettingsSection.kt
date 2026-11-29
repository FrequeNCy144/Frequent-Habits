package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tr
import com.example.ui.HabitsViewModel
import com.example.ui.resetOnboarding
import com.example.ui.screens.today.HabitSymbolLegendDialog
import com.example.ui.setGameMode
import com.example.ui.setInfoCardsEnabled
import com.example.ui.setVibrationEnabled
import com.example.ui.theme.*

fun LazyListScope.behaviorSettingsSection(
    language: String,
    isVibrationEnabled: Boolean,
    isInfoCardsEnabled: Boolean,
    viewModel: HabitsViewModel
) {
    // 1. Tagesbeginn (Nachteulen-Modus 0..16 Uhr)
    item {
        DayStartSettingsCard(
            language = language,
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 2. App-Spielmodus (Story-Modus vs Freies Spiel)
    item {
        BehaviorGameModeCard(
            language = language,
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 3. Vibration & Infokarten
    item {
        BehaviorTogglesSection(
            isInfoCardsEnabled = isInfoCardsEnabled,
            isVibrationEnabled = isVibrationEnabled,
            language = language,
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 4. Einführung & Onboarding
    item {
        BehaviorOnboardingRestartCard(
            language = language,
            viewModel = viewModel
        )
    }
}

@Composable
fun BehaviorGameModeCard(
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
                    imageVector = Icons.Default.VideogameAsset,
                    contentDescription = null,
                    tint = PrimaryViolet,
                    modifier = Modifier.size(20.dp)
                )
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

@Composable
fun BehaviorTogglesSection(
    isInfoCardsEnabled: Boolean,
    isVibrationEnabled: Boolean,
    language: String,
    viewModel: HabitsViewModel
) {
    val isEInk = LocalEInkMode.current
    val strokeWidth = if (isEInk) 1.5.dp else 1.dp
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder

    // Card 1: Vibration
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

    Spacer(modifier = Modifier.height(10.dp))

    // Card 2: Infokarten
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
}

@Composable
fun BehaviorOnboardingRestartCard(
    language: String,
    viewModel: HabitsViewModel
) {
    val isEInk = LocalEInkMode.current
    val strokeWidth = if (isEInk) 1.5.dp else 1.dp
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder
    var showSymbolLegend by remember { mutableStateOf(false) }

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
                    imageVector = Icons.Default.HelpOutline,
                    contentDescription = null,
                    tint = PrimaryViolet,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = tr(
                        language,
                        "Einführung & Symbol-Legende",
                        "შესავალი და სიმბოლოების ლეგენდა",
                        "新手引导与符号说明",
                        "Introduction & Symbol Legend",
                        "Introduction et légende"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tr(
                    language,
                    "Starte die Einführung erneut oder schaue dir jederzeit die Bedeutung aller Status-Symbole an.",
                    "ხელახლა გაუშვით გაცნობა ან ნებისმიერ დროს ნახეთ სტატუსის სიმბოლოების მნიშვნელობა.",
                    "重新查看应用引导，或随时查阅所有习惯状态符号的含义。",
                    "Restart the introduction or review what every habit status symbol means at any time.",
                    "Relancez la présentation ou consultez à tout moment la signification des symboles d'état."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.resetOnboarding() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isEInk) AppCard else ProgressTrack
                    ),
                    border = if (isEInk) BorderStroke(1.2.dp, borderColor) else null,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_restart_onboarding")
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(
                            language,
                            "Einführung neu starten",
                            "გაცნობის ხელახლა გაშვება",
                            "重新开始新手引导",
                            "Restart Introduction",
                            "Relancer l'introduction"
                        ),
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = { showSymbolLegend = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isEInk) AppCard else ProgressTrack
                    ),
                    border = if (isEInk) BorderStroke(1.2.dp, borderColor) else null,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_open_symbol_legend_settings")
                ) {
                    Icon(
                        imageVector = Icons.Default.HelpOutline,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(
                            language,
                            "Symbol-Legende anzeigen",
                            "სიმბოლოების ლეგენდის ნახვა",
                            "查看符号说明",
                            "Show Symbol Legend",
                            "Afficher la légende"
                        ),
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showSymbolLegend) {
        HabitSymbolLegendDialog(
            language = language,
            isFirstHabitIntro = false,
            onDismiss = { showSymbolLegend = false }
        )
    }
}
