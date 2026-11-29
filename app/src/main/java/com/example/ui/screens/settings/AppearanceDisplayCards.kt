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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
fun AppearanceColoredFoldersCard(
    coloredFolderCardsEnabled: Boolean,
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
}
