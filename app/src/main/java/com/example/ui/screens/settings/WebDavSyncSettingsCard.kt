package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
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
    modifier: Modifier = Modifier,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val iconTint = palette.accentLuminous
    val emeraldEInk = Color(0xFF047857)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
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
                        tint = iconTint,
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
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = if (isConfigured) palette.successBg else palette.elevatedBg,
                    border = BorderStroke(
                        1.dp,
                        when {
                            isConfigured && isEInk -> emeraldEInk
                            isConfigured -> SuccessGreen.copy(alpha = 0.45f)
                            else -> palette.border
                        }
                    ),
                    shape = FrequencyShapes.ChipShape
                ) {
                    Text(
                        text = if (isConfigured) {
                            tr(lang, "Aktiv", "აქტიური", "已启用", "Active", "Actif")
                        } else {
                            tr(lang, "Inaktiv", "არააქტიური", "未启用", "Inactive", "Inactif")
                        },
                        fontFamily = FrequencyDisplayFontFamily,
                        color = when {
                            isConfigured && isEInk -> emeraldEInk
                            isConfigured -> SuccessGreen
                            else -> palette.mutedMeta
                        },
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
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedMeta
            )

            Spacer(modifier = Modifier.height(14.dp))

            FrequencyPrimaryButton(
                text = tr(
                    lang,
                    "WebDAV einrichten & synchronisieren",
                    "WebDAV-ის გამართვა და სინქრონიზაცია",
                    "配置与同步 WebDAV",
                    "Configure & Sync WebDAV",
                    "Configurer et synchroniser WebDAV"
                ),
                onClick = onOpenConfig,
                accentColor = accentColor,
                iconVector = Icons.Default.Settings,
                modifier = Modifier.fillMaxWidth(),
                testTag = "setup_webdav_button"
            )
        }
    }
}
