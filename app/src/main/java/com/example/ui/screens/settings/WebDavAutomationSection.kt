package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.theme.*

@Composable
fun WebDavAutomationSection(
    lang: String,
    autoSyncOnChange: Boolean,
    onAutoSyncOnChangeChange: (Boolean) -> Unit,
    syncOnAppStart: Boolean,
    onSyncOnAppStartChange: (Boolean) -> Unit,
    wifiOnly: Boolean,
    onWifiOnlyChange: (Boolean) -> Unit,
    syncAudioFiles: Boolean = false,
    onSyncAudioFilesChange: (Boolean) -> Unit = {},
    intervalMinutes: Int,
    onIntervalMinutesChange: (Int) -> Unit,
    scheduledSyncEnabled: Boolean = false,
    onScheduledSyncEnabledChange: (Boolean) -> Unit = {},
    scheduledSyncTimes: List<Pair<Int, Int>> = emptyList(),
    onScheduledSyncTimesChange: (List<Pair<Int, Int>>) -> Unit = {},
    switchColors: SwitchColors,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (isEInk) lerp(effectiveAccent, Color.Black, 0.35f) else lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    val iconTint = palette.accentLuminous
    val strokeWidth = if (isEInk) 1.5.dp else 1.dp

    HorizontalDivider(color = palette.borderSubtle, thickness = 1.dp)

    // Section 2: Lautloser Hintergrund-Sync
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = tr(lang, "Lautloser Hintergrund-Sync", "უხმო ფონური სინქრონიზაცია", "静默后台自动同步", "Silent Background Sync", "Synchro silencieuse en arrière-plan"),
            fontFamily = FrequencyDisplayFontFamily,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = iconTint
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = tr(
                lang,
                "Läuft völlig unbemerkt im Hintergrund ohne störende Animationen. Bei Flugmodus oder fehlender Verbindung automatisch pausiert.",
                "ფონური რეჟიმი მუშაობს ეკრანის ანიმაციის გარეშე. ოფლაინ რეჟიმში ავტომატურად ჩერდება.",
                "后台全静默运行，无弹窗与画面位移。飞行模式或离线时自动暂停。",
                "Runs completely silently in the background without screen shifts. Automatically paused in airplane mode.",
                "S'exécute silencieusement sans animations. Mis en pause automatiquement en mode avion."
            ),
            fontFamily = FrequencyBodyFontFamily,
            style = MaterialTheme.typography.bodySmall,
            color = palette.mutedMeta,
            fontSize = 12.sp
        )
    }

    // Switch 1: Auto Sync on Change
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = tr(lang, "Hintergrund-Sync bei Änderung", "ავტომატური სინქრონიზაცია ცვლილებისას", "数据变动静默同步 (3秒防抖)", "Silent sync on change", "Synchro silencieuse lors de modification"),
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = tr(lang, "Debounce: ca. 3s nach letzter Eingabe (lautlos)", "დაყოვნება 3 წამი (უხმო)", "变动后等待 3 秒静默上传", "Uploads silently 3s after last edit", "Téléversement silencieux 3s après édition"),
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedMeta
            )
        }
        Switch(
            checked = autoSyncOnChange,
            onCheckedChange = onAutoSyncOnChangeChange,
            colors = switchColors,
            modifier = Modifier.testTag("auto_sync_on_change_switch")
        )
    }

    // Switch 2: Sync on App Start
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = tr(lang, "Hintergrund-Sync beim App-Start", "აპის გაშვებისას სინქრონიზაცია", "启动时静默拉取更新", "Silent sync on app launch", "Synchro silencieuse au démarrage"),
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = tr(lang, "Aktualisiert leise beim Öffnen (im Flugmodus übersprungen)", "მონაცემების ჩატვირთვა გახსნისას", "打开应用时静默拉取（飞行模式跳过）", "Silently fetches updates (skipped in flight mode)", "Récupère silencieusement les mises à jour"),
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedMeta
            )
        }
        Switch(
            checked = syncOnAppStart,
            onCheckedChange = onSyncOnAppStartChange,
            colors = switchColors,
            modifier = Modifier.testTag("sync_on_app_start_switch")
        )
    }

    // Switch 3: Wi-Fi Only
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = tr(lang, "Nur im WLAN synchronisieren", "მხოლოდ Wi-Fi-ით", "仅在 Wi-Fi 下同步", "Sync on Wi-Fi only", "Synchro Wi-Fi uniquement"),
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = tr(lang, "Schont das mobile Datenvolumen", "მობილური ინტერნეტის დაზოგვა", "节省移动蜂窝数据流量", "Conserves cellular data", "Économise les données mobiles"),
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedMeta
            )
        }
        Switch(
            checked = wifiOnly,
            onCheckedChange = onWifiOnlyChange,
            colors = switchColors,
            modifier = Modifier.testTag("wifi_only_switch")
        )
    }

    // Switch 4: Audio Soundscape Sync
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = tr(lang, "Audiodateien (Soundscapes) einbeziehen", "აუდიო ფაილების სინქრონიზაცია", "同步音频文件 (白噪音)", "Include audio files (soundscapes)", "Inclure les fichiers audio"),
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = tr(
                    lang,
                    "Deaktiviert lassen bei Cloudflare-Proxys (100 MB Limit). Gewohnheiten & Notizen synchronisieren blitzschnell (~50 KB).",
                    "გამორთული (რეკომენდებულია): მონაცემები სინქრონიზდება მყისიერად (~50 KB).",
                    "关闭（推荐）：避免触发 Cloudflare 100MB 限制，习惯数据仅约 50KB 极速同步。",
                    "Keep off for Cloudflare proxies (100 MB limit). Habits & notes sync instantly (~50 KB).",
                    "Garder désactivé pour Cloudflare (limite 100 Mo). Synchronisation instantanée (~50 Ko)."
                ),
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedMeta
            )
        }
        Switch(
            checked = syncAudioFiles,
            onCheckedChange = onSyncAudioFilesChange,
            colors = switchColors,
            modifier = Modifier.testTag("sync_audio_files_switch")
        )
    }

    HorizontalDivider(color = palette.borderSubtle, thickness = 1.dp)

    // Section 3: Hintergrund-Intervall (WorkManager)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = tr(lang, "Hintergrund-Intervall (WorkManager):", "ფონური ინტერვალი:", "后台定时同步间隔 (WorkManager)：", "Background interval (WorkManager):", "Intervalle en arrière-plan :"),
            fontFamily = FrequencyDisplayFontFamily,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = iconTint
        )
        Text(
            text = tr(lang, "Regelmäßiger Abgleich im Hintergrund auch bei geschlossener App.", "რეგულარული ფონური სინქრონიზაცია.", "即使关闭应用，也在后台按计划定时同步。", "Periodic background sync even when app is closed.", "Synchronisation périodique même quand l'app est fermée."),
            fontFamily = FrequencyBodyFontFamily,
            style = MaterialTheme.typography.bodySmall,
            color = palette.mutedMeta
        )

        val intervals = listOf(
            0 to tr(lang, "Aus", "გამორთ.", "关闭", "Off", "Désactivé"),
            15 to tr(lang, "15 Min", "15 წთ", "15分钟", "15 min", "15 min"),
            60 to tr(lang, "1 Std", "1 სთ", "1小时", "1 hour", "1 heure"),
            360 to tr(lang, "6 Std", "6 სთ", "6小时", "6 hours", "6 heures"),
            1440 to tr(lang, "Täglich", "დღეში 1", "每天", "Daily", "Quotidien")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            intervals.forEach { (mins, label) ->
                val isSelected = intervalMinutes == mins
                val chipBg = if (isSelected) effectiveAccent else palette.elevatedBg
                val chipBorder = if (isSelected) selectedRim else palette.border
                val chipTextColor = if (isSelected) onAccentColor else TextPrimary
                Surface(
                    shape = FrequencyShapes.ChipShape,
                    color = chipBg,
                    border = BorderStroke(if (isSelected || isEInk) 1.5.dp else strokeWidth, chipBorder),
                    modifier = Modifier
                        .clip(FrequencyShapes.ChipShape)
                        .clickable { onIntervalMinutesChange(mins) }
                        .testTag("interval_chip_$mins")
                ) {
                    Text(
                        text = label,
                        fontFamily = FrequencyDisplayFontFamily,
                        color = chipTextColor,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }

    HorizontalDivider(color = palette.borderSubtle, thickness = 1.dp)

    WebDavScheduledTimesSection(
        lang = lang,
        enabled = scheduledSyncEnabled,
        onEnabledChange = onScheduledSyncEnabledChange,
        times = scheduledSyncTimes,
        onTimesChange = onScheduledSyncTimesChange,
        switchColors = switchColors,
        accentColor = accentColor
    )
}
