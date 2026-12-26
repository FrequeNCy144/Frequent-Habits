package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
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
    accentColor: Color = PrimaryViolet,
    onOpenConfig: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val iconTint = palette.accentLuminous
    val emeraldEInk = Color(0xFF047857)

    val isLinked = !ObsidianDailyNotesManager.getFolderUri(context).isNullOrBlank()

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
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Obsidian Daily Notes",
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = if (isLinked) palette.successBg else palette.elevatedBg,
                    border = BorderStroke(
                        1.dp,
                        when {
                            isLinked && isEInk -> emeraldEInk
                            isLinked -> SuccessGreen.copy(alpha = 0.45f)
                            else -> palette.border
                        }
                    ),
                    shape = FrequencyShapes.ChipShape
                ) {
                    Text(
                        text = if (isLinked) {
                            tr(language, "Aktiv", "აქტიური", "已启用", "Active", "Actif")
                        } else {
                            tr(language, "Inaktiv", "არააქტიური", "未启用", "Inactive", "Inactif")
                        },
                        fontFamily = FrequencyDisplayFontFamily,
                        color = when {
                            isLinked && isEInk -> emeraldEInk
                            isLinked -> SuccessGreen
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
                    language,
                    "Schreibt deinen täglichen Gewohnheitsfortschritt, Callouts & Statistiken automatisch in dein Obsidian Daily Notes Vault. Läuft 100% lokal & offline.",
                    "ავტომატურად წერს ჩვევების მიმოხილვას Obsidian Daily Notes-ში. მუშაობს 100% ლოკალურად.",
                    "自动将每日习惯进度、Callout框与统计数据写入 Obsidian Daily Notes Vault。100% 本地离线运行。",
                    "Automatically exports daily habit progress, callout boxes & stats to your Obsidian Daily Notes vault. Works 100% locally & offline.",
                    "Exporte automatiquement le bilan dans votre coffre Obsidian Daily Notes. Fonctionne à 100% localement et hors ligne."
                ),
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedMeta
            )

            Spacer(modifier = Modifier.height(14.dp))

            FrequencyPrimaryButton(
                text = tr(
                    language,
                    "Obsidian einrichten & synchronisieren",
                    "Obsidian-ის გამართვა და სინქრონიზაცია",
                    "配置与同步 Obsidian",
                    "Configure & Sync Obsidian",
                    "Configurer et synchroniser Obsidian"
                ),
                onClick = onOpenConfig,
                accentColor = accentColor,
                iconVector = Icons.Default.Settings,
                modifier = Modifier.fillMaxWidth(),
                testTag = "setup_obsidian_button"
            )
        }
    }
}
