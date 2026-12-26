package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.components.AudioSoundscapeManager
import com.example.ui.theme.*
import com.frequent.habits.R
import java.io.File

@Composable
fun AudioItemCard(
    language: String,
    file: File,
    isPlaying: Boolean,
    accentColor: Color = PrimaryViolet,
    onTogglePlay: () -> Unit,
    onExport: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val iconTint = palette.accentLuminous
    val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White

    val selectedRim = if (isEInk) lerp(effectiveAccent, Color.Black, 0.35f) else lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)

    val sizeText = AudioSoundscapeManager.formatFileSize(file.length())
    val ext = file.extension.uppercase().ifEmpty { "AUDIO" }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape,
                accentTint = if (isPlaying) accentColor else null,
                tintStrength = if (isPlaying) 0.14f else 0f,
                borderColor = if (isPlaying) (if (isEInk) lerp(effectiveAccent, Color.Black, 0.30f) else effectiveAccent.copy(alpha = 0.72f)) else palette.border
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Play / Stop circular button
            Surface(
                onClick = onTogglePlay,
                shape = CircleShape,
                color = if (isPlaying) effectiveAccent else palette.elevatedBg,
                border = BorderStroke(
                    width = if (isEInk) 1.25.dp else 1.dp,
                    color = if (isPlaying) selectedRim else palette.border
                ),
                modifier = Modifier.size(42.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = if (isPlaying) painterResource(R.drawable.ic_pause) else painterResource(R.drawable.ic_play_arrow),
                        contentDescription = if (isPlaying) "Stop" else "Play",
                        tint = if (isPlaying) onAccentColor else iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Title & Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.nameWithoutExtension,
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = palette.elevatedBg,
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Text(
                            text = ext,
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = iconTint,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = sizeText,
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 11.sp,
                        color = palette.mutedMeta
                    )
                }
            }

            // Actions: Export, Rename, Delete
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onExport,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Download audio",
                        tint = TextPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }

                IconButton(
                    onClick = onRename,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Rename audio",
                        tint = TextPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete audio",
                        tint = if (isEInk) ErrorRed else ErrorRed.copy(alpha = 0.85f),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyAudiosCard(
    language: String,
    accentColor: Color = PrimaryViolet,
    onImportAudioClick: () -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(effectiveAccent.copy(alpha = 0.14f))
                    .border(
                        width = if (isEInk) 1.25.dp else 1.dp,
                        color = effectiveAccent.copy(alpha = if (isEInk) 0.70f else 0.45f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_music),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = tr(language, "Noch keine Sounds vorhanden", "ხმები არ არის", "尚未导入音频", "No sounds yet"),
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Text(
                text = tr(
                    language,
                    "Importiere eigene MP3-, WAV- oder M4A-Audios. Sie verbleiben auch dann in der App, wenn die Originale vom Handy gelöscht werden.",
                    "იმპორტირებული აუდიო ფაილები რჩება აპში.",
                    "导入 MP3、WAV 或 M4A 音频。即使删除了手机上的源文件，它们仍会保留在应用中。",
                    "Import your favorite MP3, WAV, or M4A audios. They remain in the app even if original files are removed from device storage."
                ),
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedMeta,
                lineHeight = 18.sp
            )

            FrequencyPrimaryButton(
                text = tr(language, "Audio importieren", "აუდიოს იმპორტი", "导入音频", "Import Audio"),
                onClick = onImportAudioClick,
                accentColor = accentColor,
                iconVector = Icons.Default.Add,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun NoSearchResultsCard(
    language: String,
    query: String,
    accentColor: Color = PrimaryViolet,
    onResetQuery: () -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val iconTint = palette.accentLuminous

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = tr(language, "Keine Treffer für '$query'", "შედეგი არ მოიძებნა", "未找到关于 '$query' 的结果", "No results for '$query'"),
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            FrequencyTextButton(
                text = tr(language, "Suche zurücksetzen", "ძებნის გასუფთავება", "重置搜索", "Clear search"),
                onClick = onResetQuery,
                accentColor = accentColor,
                color = iconTint
            )
        }
    }
}
