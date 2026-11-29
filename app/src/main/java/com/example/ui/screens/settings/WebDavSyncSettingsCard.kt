package com.example.ui.screens.settings

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.theme.*

@Composable
fun WebDavSyncSettingsCard(
    lang: String,
    isConfigured: Boolean,
    onOpenConfig: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEInk = LocalEInkMode.current
    val strokeWidth = if (isEInk) 1.5.dp else 1.dp
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(strokeWidth, borderColor, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppCard)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudSync,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = tr(
                            lang,
                            "WebDAV Cloud-Synchronisation",
                            "WebDAV სინქრონიზაცია",
                            "WebDAV 云端同步",
                            "WebDAV Cloud Sync",
                            "Synchronisation WebDAV"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = if (isConfigured) SuccessGreen.copy(alpha = 0.15f) else ProgressTrack,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isConfigured) {
                            tr(lang, "Aktiv", "აქტიური", "已启用", "Active", "Actif")
                        } else {
                            tr(lang, "Inaktiv", "არააქტიური", "未启用", "Inactive", "Inactif")
                        },
                        color = if (isConfigured) SuccessGreen else TextSecondary,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = tr(
                    lang,
                    "Synchronisiere deine Gewohnheiten und Einstellungen optional mit deinem eigenen WebDAV-Server (Nextcloud, NAS). Im Offline-Modus findet kein Netzwerkverkehr statt.",
                    "სურვილისამებრ დაასინქრონეთ მონაცემები საკუთარ WebDAV სერვერთან (Nextcloud, NAS). ოფლაინში ქსელი არ გამოიყენება.",
                    "可选通过自建 WebDAV 服务器（Nextcloud、NAS）多端同步习惯与设置。离线状态下零后台联网。",
                    "Optionally sync habits and settings with your own WebDAV server (Nextcloud, NAS). Zero network traffic when offline.",
                    "Synchronisez facultativement vos données via votre serveur WebDAV (Nextcloud, NAS). Aucun trafic hors ligne."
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
                    .testTag("setup_webdav_button")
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
                        lang,
                        "WebDAV einrichten & synchronisieren",
                        "WebDAV-ის გამართვა და სინქრონიზაცია",
                        "配置与同步 WebDAV",
                        "Configure & Sync WebDAV",
                        "Configurer et synchroniser WebDAV"
                    ),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
