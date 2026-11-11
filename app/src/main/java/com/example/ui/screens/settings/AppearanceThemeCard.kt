package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.HabitsViewModel
import com.example.ui.components.AppSegmentedButtonWithIcons
import com.example.ui.components.ColorPaletteSelector
import com.example.ui.setAccentColorName
import com.example.ui.setEInkModeEnabled
import com.example.ui.setThemeMode
import com.example.ui.theme.*

@Composable
fun AppearanceThemeCard(
    themeMode: String,
    isDark: Boolean,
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
                Icon(imageVector = Icons.Default.DarkMode, contentDescription = null, tint = PrimaryViolet, modifier = Modifier.size(20.dp))
                Text(
                    text = tr(language, "Erscheinungsbild", "App Theme"),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tr(language, "Wähle zwischen automatischer System-Anpassung, Dunkel oder Hell", "Choose between automatic system theme, dark, or light"),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            AppSegmentedButtonWithIcons(
                options = listOf(
                    tr(language, "Dunkel", "Dark") to Icons.Default.DarkMode,
                    tr(language, "Hell", "Light") to Icons.Default.LightMode,
                    tr(language, "System", "System") to Icons.Default.PhoneAndroid
                ),
                selectedIndex = when (themeMode) {
                    "DARK" -> 0
                    "LIGHT" -> 1
                    "SYSTEM" -> 2
                    else -> 0
                },
                onOptionSelected = { index ->
                    val mode = when (index) {
                        0 -> "DARK"
                        1 -> "LIGHT"
                        else -> "SYSTEM"
                    }
                    viewModel.setThemeMode(mode)
                },
                testTagPrefix = "app_theme_toggle"
            )
            if (themeMode == "SYSTEM") {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = tr(
                            language,
                            "Folgt dem Android-System (aktuell: ${if (isDark) "Dunkel" else "Hell"})",
                            "Follows Android system (currently: ${if (isDark) "Dark" else "Light"})"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryViolet,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun AppearanceEInkCard(
    language: String,
    viewModel: HabitsViewModel
) {
    val eInkEnabled by viewModel.eInkModeEnabled.collectAsStateWithLifecycle()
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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "E-Ink Mode",
                        tint = PrimaryViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = tr(language, "E-Ink Modus (E-Paper)", "E-Ink Mode (E-Paper)"),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (eInkEnabled) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(PrimaryViolet.copy(alpha = 0.15f))
                                        .border(1.dp, PrimaryViolet, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "0ms Snap",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                        color = PrimaryViolet
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tr(
                                language,
                                "Optimiert für E-Paper Displays (z. B. Onyx Boox): Deaktiviert Animationen (0 ms), forciert reines Weiß und schärft Konturen.",
                                "Optimized for e-paper displays (e.g. Onyx Boox): Disables all animations (0ms snap), forces pure paper white, and sharpens outlines."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = eInkEnabled,
                    onCheckedChange = { viewModel.setEInkModeEnabled(it) },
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
fun AppearanceAccentColorCard(
    accentColorName: String,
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
                Icon(imageVector = Icons.Default.Palette, contentDescription = null, tint = PrimaryViolet, modifier = Modifier.size(20.dp))
                Text(
                    text = tr(language, "Akzentfarbe", "Accent Color"),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tr(language, "Passe die Primärfarbe der App an dein Design an", "Customize the primary accent color of the app"),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))

            val isDynamicSelected = accentColorName.equals("SYSTEM", ignoreCase = true)
            val systemColor = remember { HabitIconMapping.systemAccentColor ?: Color(0xFF783CFA) }
            val isAndroid12Plus = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isDynamicSelected) systemColor.copy(alpha = 0.16f) else AppBg,
                border = BorderStroke(
                    if (isDynamicSelected) 1.5.dp else 1.dp,
                    if (isDynamicSelected) systemColor else AppBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.setAccentColorName("SYSTEM") }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(systemColor, CircleShape)
                                .border(1.5.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDynamicSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = tr(language, "Systemfarbe (Material You)", "System Color (Material You)"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                if (isAndroid12Plus) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(systemColor.copy(alpha = 0.2f))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "Auto",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                            color = systemColor
                                        )
                                    }
                                }
                            }
                            Text(
                                text = tr(
                                    language,
                                    "Farbe automatisch vom Handy-Hintergrundbild übernehmen",
                                    "Automatically adapt from phone wallpaper"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = tr(language, "Oder feste Farbe wählen:", "Or choose a preset color:"),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            ColorPaletteSelector(
                selectedColorKey = accentColorName,
                onColorSelected = { viewModel.setAccentColorName(it) },
                language = language
            )
        }
    }
}
