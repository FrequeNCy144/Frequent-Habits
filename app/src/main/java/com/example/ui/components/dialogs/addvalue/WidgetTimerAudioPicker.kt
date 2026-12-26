package com.example.ui.components.dialogs.addvalue

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AudioSoundscapeManager
import com.example.FocusTimerManager
import com.example.tr
import com.example.ui.theme.*
import com.frequent.habits.R
import java.io.File

@Composable
fun WidgetTimerAudioPicker(
    context: Context,
    language: String,
    importedAudios: List<File>,
    selectedAudioFile: File?,
    onSelectAudio: (File?) -> Unit,
    onLaunchAudioPicker: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = if (isEInk) Color.Black else palette.accent
    val iconTint = if (isEInk) TextPrimary else palette.accentLuminous
    val onAccentFg = when {
        isEInk -> Color.White
        effectiveAccent.luminance() > 0.58f -> Color.Black
        else -> Color.White
    }
    val selectedRim = if (isEInk) Color.Black else lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    var isAudioDropdownOpen by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = tr(language, "Hintergrund-Audio", "ფონური აუდიო", "背景白噪音", "Background Audio", "Audio d'ambiance"),
            fontFamily = FrequencyDisplayFontFamily,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = palette.mutedMeta
        )

        if (selectedAudioFile != null) {
            Surface(
                shape = FrequencyShapes.ControlShape,
                color = palette.elevatedBg,
                border = BorderStroke(
                    if (isEInk) 1.5.dp else 1.dp,
                    if (isEInk) palette.border else effectiveAccent.copy(alpha = 0.55f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_volume_up),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedAudioFile.nameWithoutExtension,
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = tr(language, "Aktiver Timer-Sound", "აქტიური ტაიმერის ხმა", "当前计时器背景音", "Active Timer Sound", "Son du minuteur actif"),
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp
                            ),
                            color = palette.mutedMeta
                        )
                    }
                    IconButton(
                        onClick = {
                            onSelectAudio(null)
                            AudioSoundscapeManager.setLastSelectedAudio(context, "")
                            FocusTimerManager.updateAudio(context, null)
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove audio",
                            tint = if (isEInk) TextPrimary else FailedRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                Surface(
                    onClick = { isAudioDropdownOpen = true },
                    shape = FrequencyShapes.ControlShape,
                    color = palette.elevatedBg,
                    border = BorderStroke(if (isEInk) 1.5.dp else 1.dp, palette.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = TextPrimary.copy(alpha = 0.80f),
                                modifier = Modifier.size(18.dp)
                            )
                            val audioDisplayName = selectedAudioFile?.nameWithoutExtension
                            Text(
                                text = audioDisplayName ?: tr(language, "Sound suchen...", "ხმის ძებნა...", "搜索背景音...", "Search sound...", "Chercher un son..."),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (audioDisplayName != null) TextPrimary else TextPrimary.copy(alpha = 0.75f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = isAudioDropdownOpen,
                    onDismissRequest = { isAudioDropdownOpen = false },
                    modifier = Modifier
                        .background(palette.cardBg)
                        .border(if (isEInk) 1.5.dp else 1.dp, palette.border, FrequencyShapes.ControlShape)
                ) {
                    if (importedAudios.isEmpty()) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = tr(
                                        language,
                                        "Keine Sounds importiert (+ tippen)",
                                        "ხმები არ არის (დააჭირეთ +)",
                                        "暂无导入声音（点击 + 添加）",
                                        "No sounds imported (tap +)",
                                        "Aucun son importé (appuyez sur +)"
                                    ),
                                    fontFamily = FrequencyBodyFontFamily,
                                    color = palette.mutedMeta,
                                    fontSize = 13.sp
                                )
                            },
                            onClick = {
                                isAudioDropdownOpen = false
                                onLaunchAudioPicker()
                            }
                        )
                    } else {
                        importedAudios.forEach { file ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = file.nameWithoutExtension,
                                        fontFamily = FrequencyDisplayFontFamily,
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_music),
                                        contentDescription = null,
                                        tint = iconTint,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = {
                                    onSelectAudio(file)
                                    AudioSoundscapeManager.setLastSelectedAudio(context, file.name)
                                    FocusTimerManager.updateAudio(context, file)
                                    isAudioDropdownOpen = false
                                }
                            )
                        }
                    }
                }
            }

            Surface(
                onClick = onLaunchAudioPicker,
                shape = FrequencyShapes.ControlShape,
                color = effectiveAccent,
                border = BorderStroke(if (isEInk) 1.5.dp else 1.dp, selectedRim),
                modifier = Modifier.size(48.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add audio",
                        tint = onAccentFg,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
