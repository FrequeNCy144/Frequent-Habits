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
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
    onTogglePlay: () -> Unit,
    onExport: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val sizeText = AudioSoundscapeManager.formatFileSize(file.length())
    val ext = file.extension.uppercase().ifEmpty { "AUDIO" }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isPlaying) Color(0xFF1F1B35) else AppCard,
        border = BorderStroke(1.dp, if (isPlaying) PrimaryViolet else AppBorder),
        modifier = Modifier.fillMaxWidth()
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
                color = if (isPlaying) PrimaryViolet else PrimaryViolet.copy(alpha = 0.15f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = if (isPlaying) painterResource(R.drawable.ic_pause) else painterResource(R.drawable.ic_play_arrow),
                        contentDescription = if (isPlaying) "Stop" else "Play",
                        tint = if (isPlaying) Color.White else PrimaryViolet,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Title & Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.nameWithoutExtension,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ProgressTrack,
                        border = BorderStroke(1.dp, AppBorder)
                    ) {
                        Text(
                            text = ext,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryViolet,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = sizeText,
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }

            // Actions: Export, Rename, Delete
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Download Button
                IconButton(
                    onClick = onExport,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Download audio",
                        tint = TextSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                }

                // Rename Button
                IconButton(
                    onClick = onRename,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Rename audio",
                        tint = TextSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                }

                // Delete Button
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete audio",
                        tint = ErrorRed.copy(alpha = 0.8f),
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
    onImportAudioClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AppBorder, RoundedCornerShape(16.dp))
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
                    .background(PrimaryViolet.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_music),
                    contentDescription = null,
                    tint = PrimaryViolet,
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = tr(language, "Noch keine Sounds vorhanden", "ხმები არ არის", "尚未导入音频", "No sounds yet"),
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
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                lineHeight = 18.sp
            )

            Button(
                onClick = onImportAudioClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tr(language, "Audio importieren", "აუდიოს იმპორტი", "导入音频", "Import Audio"),
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun NoSearchResultsCard(
    language: String,
    query: String,
    onResetQuery: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AppBorder, RoundedCornerShape(16.dp))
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
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            TextButton(onClick = onResetQuery) {
                Text(
                    text = tr(language, "Suche zurücksetzen", "ძებნის გასუფთავება", "重置搜索", "Clear search"),
                    color = PrimaryViolet,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
