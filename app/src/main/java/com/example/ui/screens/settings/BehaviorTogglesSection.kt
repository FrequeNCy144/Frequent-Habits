package com.example.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LowPriority
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tr
import com.example.ui.HabitsViewModel
import com.example.ui.setCatchUpInsightsEnabled
import com.example.ui.setInfoCardsEnabled
import com.example.ui.setMoveCompletedToBottom
import com.example.ui.setSmartInsightsInAppEnabled
import com.example.ui.setVibrationEnabled
import com.example.ui.theme.*

@Composable
fun BehaviorTogglesSection(
    isInfoCardsEnabled: Boolean,
    isVibrationEnabled: Boolean,
    language: String,
    accentColor: Color = PrimaryViolet,
    viewModel: HabitsViewModel
) {
    val smartInsightsInAppEnabled by viewModel.smartInsightsInAppEnabled.collectAsStateWithLifecycle()
    val catchUpInsightsEnabled by viewModel.catchUpInsightsEnabled.collectAsStateWithLifecycle()
    val moveCompletedToBottom by viewModel.moveCompletedToBottom.collectAsStateWithLifecycle()
    val disciplineSettings by viewModel.disciplineSettings.collectAsStateWithLifecycle()
    val pendingWindowDays = disciplineSettings.pendingWindowDays

    BehaviorSwitchCard(
        icon = Icons.Default.Vibration,
        title = tr(language, "Vibration beim Abhaken", "Haptic Feedback"),
        subtitle = tr(language, "Haptischer Impuls beim Erledigen von Aufgaben", "Short vibration pulse on task completion"),
        checked = isVibrationEnabled,
        onCheckedChange = { viewModel.setVibrationEnabled(it) },
        accentColor = accentColor
    )

    Spacer(modifier = Modifier.height(10.dp))

    BehaviorSwitchCard(
        icon = Icons.Default.Info,
        title = tr(language, "Infokarten & Hinweise", "Info Cards & Tips"),
        subtitle = tr(language, "Blendet Erklärungen und Info-Buttons ein", "Display explanatory cards and info icons"),
        checked = isInfoCardsEnabled,
        onCheckedChange = { viewModel.setInfoCardsEnabled(it) },
        accentColor = accentColor
    )

    Spacer(modifier = Modifier.height(10.dp))

    BehaviorSwitchCard(
        icon = Icons.Default.Lightbulb,
        title = tr(
            language,
            "Smart Insights (Heute-Seite)",
            "ჭკვიანი ინსაითები (მთავარ გვერდზე)",
            "智能洞察卡片（今日页面）",
            "Smart Insights (Today View)",
            "Smart Insights (page Aujourd'hui)"
        ),
        subtitle = tr(
            language,
            "Zeigt Smart-Insight-Karten oben auf der Heute-Seite an",
            "აჩვენებს ინსაით ბარათებს მთავარ გვერდზე",
            "在今日页面顶部显示智能洞察提醒卡片",
            "Shows Smart Insight cards on the Today screen",
            "Affiche les cartes Smart Insight sur l'écran Aujourd'hui"
        ),
        checked = smartInsightsInAppEnabled,
        onCheckedChange = { viewModel.setSmartInsightsInAppEnabled(it) },
        accentColor = accentColor,
        switchTestTag = "toggle_smart_insights_in_app"
    )

    Spacer(modifier = Modifier.height(10.dp))

    val catchUpSubtitle = when (pendingWindowDays) {
        1 -> tr(
            language,
            "Erinnert abends um 20:00 Uhr an noch offene Gewohnheiten, bevor sie verfallen",
            "საღამოს 20:00 საათზე გახსენებთ ღია ჩვევებს, სანამ ვადა ამოიწურება",
            "在 1 天严格模式下于每晚 20:00 提醒当日未完成习惯",
            "Reminds you at 8:00 PM about remaining habits before strict midnight cutoff",
            "Rappelle à 20 h les habitudes encore ouvertes avant minuit"
        )
        2 -> tr(
            language,
            "Erinnert 1 Tag vor Ablauf der Serie via Smart Insights & Push",
            "გახსენებთ სერიის ამოწურვამდე 1 დღით ადრე",
            "在连胜即将中断前 1 天通过洞察卡片和推送提醒",
            "Reminds you 1 day before your streak expires via Insights & push",
            "Rappelle 1 jour avant l'expiration via Smart Insights et push"
        )
        else -> tr(
            language,
            "Erinnert 2 Tage vor Ablauf der Serie via Smart Insights & Push",
            "გახსენებთ სერიის ამოწურვამდე 2 დღით ადრე",
            "在连胜即将中断前2天通过洞察卡片和推送提醒",
            "Reminds you 2 days before your streak expires via Insights & push",
            "Rappelle 2 jours avant l'expiration via Smart Insights et push"
        )
    }

    BehaviorSwitchCard(
        icon = Icons.Default.History,
        title = tr(
            language,
            "Nachtrage-Erinnerungen",
            "შევსების შეხსენებები",
            "待补录提醒",
            "Catch-Up Reminders",
            "Rappels de rattrapage"
        ),
        subtitle = catchUpSubtitle,
        checked = catchUpInsightsEnabled,
        onCheckedChange = { viewModel.setCatchUpInsightsEnabled(it) },
        accentColor = accentColor,
        switchTestTag = "toggle_catch_up_insights"
    )

    Spacer(modifier = Modifier.height(10.dp))

    BehaviorSwitchCard(
        icon = Icons.Default.LowPriority,
        title = tr(
            language,
            "Erledigte nach unten verschieben",
            "დასრულებულების ბოლოში გადატანა",
            "已完成的习惯移至底部",
            "Move Completed to Bottom",
            "Déplacer les terminées en bas"
        ),
        subtitle = tr(
            language,
            "Abgehakte Gewohnheiten & fertige Ordner wandern nach unten – deine manuelle Reihenfolge bleibt erhalten",
            "შესრულებული ჩვევები და საქაღალდეები ქვემოთ გადადის — ხელით დალაგება უცვლელი რჩება",
            "已打卡的习惯和已完成的文件夹会移到底部，同时完整保留你的手动排序",
            "Completed habits & finished folders sink to the bottom while preserving your manual order",
            "Les habitudes et dossiers terminés descendent tout en conservant votre ordre manuel"
        ),
        checked = moveCompletedToBottom,
        onCheckedChange = { viewModel.setMoveCompletedToBottom(it) },
        accentColor = accentColor,
        switchTestTag = "toggle_move_completed_to_bottom"
    )
}

@Composable
private fun BehaviorSwitchCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color = PrimaryViolet,
    switchTestTag: String? = null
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.padding(end = 8.dp)) {
                    Text(
                        text = title,
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedMeta
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = if (switchTestTag != null) Modifier.testTag(switchTestTag) else Modifier,
                colors = frequencySwitchColors(effectiveAccent)
            )
        }
    }
}
