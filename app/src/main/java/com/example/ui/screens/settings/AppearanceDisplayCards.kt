package com.example.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.*
import com.example.ui.theme.*

@Composable
fun AppearanceLanguageCard(
    language: String,
    accentColor: Color = PrimaryViolet,
    viewModel: HabitsViewModel
) {
    val palette = rememberFrequencyPalette(accentColor)
    val iconTint = palette.accentLuminous

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = tr(language, "Sprache & Region", "Language & Region"),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            LanguageDropdown(
                currentLanguage = language,
                onLanguageSelected = { viewModel.setLanguage(it) },
                accentColor = accentColor,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun AppearanceColoredFoldersCard(
    coloredFolderCardsEnabled: Boolean,
    language: String,
    accentColor: Color = PrimaryViolet,
    viewModel: HabitsViewModel
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val iconTint = palette.accentLuminous
    val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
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
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = tr(language, "Gefärbte Ordner", "ფერადი საქაღალდეები", "彩色文件夹", "Colored Folders"),
                            fontFamily = FrequencyDisplayFontFamily,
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
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedMeta
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = coloredFolderCardsEnabled,
                    onCheckedChange = { viewModel.setColoredFolderCardsEnabled(it) },
                    colors = frequencySwitchColors(effectiveAccent)
                )
            }
        }
    }
}

@Composable
fun AppearanceChristmasDecorCard(
    christmasDecorEnabled: Boolean,
    language: String,
    accentColor: Color = PrimaryViolet,
    viewModel: HabitsViewModel
) {
    val palette = rememberFrequencyPalette(accentColor)
    val effectiveAccent = accentColor
    val iconTint = palette.accentLuminous

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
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
                        imageVector = Icons.Default.AcUnit,
                        contentDescription = "Christmas Decoration",
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = tr(
                                language,
                                "Weihnachts-Deko",
                                "საახალწლო დეკორი",
                                "圣诞冬日装饰",
                                "Holiday Decorations",
                                "Décorations de Noël"
                            ),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tr(
                                language,
                                "Polarlicht, Sternenband, Schneegestöber & Frost-Details vom 1.–30. Dez. (auf E-Ink automatisch aus)",
                                "ჩრდილოეთის ციალი, ვარსკვლავები და თოვლი 1–30 დეკემბერს",
                                "12月1日至30日显示极光、星光链、分层飘雪与霜光细节（墨水屏自动关闭）",
                                "Aurora glow, starlight garland, layered snow & frost details Dec 1–30 (auto-off on E-Ink)",
                                "Aurore, guirlande d'étoiles, neige et givre du 1er au 30 déc. (désactivé sur E-Ink)"
                            ),
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedMeta
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = christmasDecorEnabled,
                    onCheckedChange = { viewModel.setChristmasDecorEnabled(it) },
                    colors = frequencySwitchColors(effectiveAccent)
                )
            }
        }
    }
}

@Composable
fun AppearanceNewYearsEveDecorCard(
    newYearsEveDecorEnabled: Boolean,
    language: String,
    accentColor: Color = PrimaryViolet,
    viewModel: HabitsViewModel
) {
    val palette = rememberFrequencyPalette(accentColor)
    val effectiveAccent = accentColor
    val iconTint = palette.accentLuminous

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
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
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "New Year's Eve Fireworks",
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = tr(
                                language,
                                "Silvester- & Neujahrs-Feuerwerk",
                                "საახალწლო ფოიერვერკი",
                                "跨年与新年烟花",
                                "New Year Fireworks",
                                "Feu d'artifice du Nouvel An"
                            ),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tr(
                                language,
                                "Funkelnde Raketen im Header am 31. Dezember & 1. Januar (auf E-Ink automatisch aus)",
                                "ფოიერვერკები ზედა ზოლში 31 დეკემბერსა და 1 იანვარს (E-Ink-ზე ავტომატურად გამორთულია)",
                                "12月31日与1月1日在顶部标题栏绽放烟花（墨水屏自动关闭）",
                                "Sparkling rockets in the Today header on December 31 & January 1 (auto-off on E-Ink)",
                                "Fusées scintillantes dans l'en-tête les 31 déc. et 1er janv. (désactivé sur E-Ink)"
                            ),
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedMeta
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = newYearsEveDecorEnabled,
                    onCheckedChange = { viewModel.setNewYearsEveDecorEnabled(it) },
                    colors = frequencySwitchColors(effectiveAccent)
                )
            }
        }
    }
}
