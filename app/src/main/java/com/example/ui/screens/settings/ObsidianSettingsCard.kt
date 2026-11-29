package com.example.ui.screens.settings

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.obsidian.ObsidianDailyNotesManager
import com.example.tr
import com.example.ui.theme.*

@Composable
fun ObsidianSettingsCard(
    language: String,
    onOpenConfig: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEInk = LocalEInkMode.current
    val strokeWidth = if (isEInk) 1.5.dp else 1.dp
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder

    val isLinked = !ObsidianDailyNotesManager.getFolderUri(context).isNullOrBlank()

    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(strokeWidth, borderColor, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Obsidian Daily Notes",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = if (isLinked) SuccessGreen.copy(alpha = 0.15f) else ProgressTrack,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isLinked) {
                            tr(language, "Aktiv", "აქტიური", "已启用", "Active", "Actif")
                        } else {
                            tr(language, "Inaktiv", "არააქტიური", "未启用", "Inactive", "Inactif")
                        },
                        color = if (isLinked) SuccessGreen else TextSecondary,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = tr(
                    language,
                    "Schreibt deinen täglichen Gewohnheitsfortschritt, Callouts & Statistiken automatisch in dein Obsidian Daily Notes Vault. Läuft 100% lokal & offline.",
                    "ავტომატურად წერს ჩვევების მიმოხილვას Obsidian Daily Notes-ში. მუშაობს 100% ლოკალურად.",
                    "自动将每日习惯进度、Callout框与统计数据写入 Obsidian Daily Notes Vault。100% 本地离线运行。",
                    "Automatically exports daily habit progress, callout boxes & stats to your Obsidian Daily Notes vault. Works 100% locally & offline.",
                    "Exporte automatiquement le bilan dans votre coffre Obsidian Daily Notes. Fonctionne à 100% localement et hors ligne."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onOpenConfig,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("setup_obsidian_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr(
                        language,
                        "Obsidian einrichten & synchronisieren",
                        "Obsidian-ის გამართვა და სინქრონიზაცია",
                        "配置与同步 Obsidian",
                        "Configure & Sync Obsidian",
                        "Configurer et synchroniser Obsidian"
                    ),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
