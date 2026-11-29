package com.example.ui.screens.settings

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.theme.*
import com.frequent.habits.R

data class SettingsMenuCategory(
    val key: String,
    val title: String,
    val subtitle: String,
    val icon: Painter,
    val tintColor: Color
)

fun LazyListScope.settingsMainMenu(
    language: String,
    userName: String,
    dayStartHour: Int,
    importedAudiosCount: Int,
    accentColor: Color,
    context: Context,
    uriHandler: UriHandler,
    onSelectSubpage: (String) -> Unit
) {
    val dayStartBadgeText = String.format(java.util.Locale.US, "%02d:00", dayStartHour)

    item {
        val categories = listOf(
            SettingsMenuCategory(
                key = "profile",
                title = tr(language, "Profil & Konto", "პროფილი და ანგარიში", "个人资料与账户", "Profile & Account", "Profil et compte"),
                subtitle = if (userName.isNotBlank()) userName else tr(
                    language,
                    "Profilbild & Nutzername bearbeiten",
                    "პროფილის ფოტო და სახელი",
                    "编辑头像与用户名",
                    "Edit profile picture & name",
                    "Modifier la photo et le nom"
                ),
                icon = painterResource(id = R.drawable.ic_person),
                tintColor = Color(0xFF22C55E)
            ),
            SettingsMenuCategory(
                key = "appearance",
                title = tr(language, "Erscheinungsbild & Sprache", "გარეგნობა და ენა", "外观与语言", "Appearance & Language", "Apparence et langue"),
                subtitle = tr(
                    language,
                    "Sprache, Theme, E-Ink, Akzentfarbe & Widget",
                    "ენა, თემა, E-Ink და ვიჯეტი",
                    "语言、主题、墨水屏、主题色与小组件",
                    "Language, Theme, E-Ink, Accent & Widget",
                    "Langue, thème, E-Ink, couleur et widget"
                ),
                icon = painterResource(id = R.drawable.ic_palette),
                tintColor = HabitOrange
            ),
            SettingsMenuCategory(
                key = "behavior",
                title = tr(language, "Tracking & Tageslogik", "ტრეკინგი და დღის ლოგიკა", "追踪与每日逻辑", "Tracking & Day Logic", "Suivi et logique du jour"),
                subtitle = tr(
                    language,
                    "Tagesbeginn ($dayStartBadgeText), Spielmodus, Haptik & Legende",
                    "დღის დასაწყისი ($dayStartBadgeText), რეჟიმი, ჰაპტიკა და ლეგენდა",
                    "每日起始 ($dayStartBadgeText)、模式、触感与符号说明",
                    "Day start ($dayStartBadgeText), Game Mode, Haptics & Legend",
                    "Début du jour ($dayStartBadgeText), mode, haptique et légende"
                ),
                icon = painterResource(id = R.drawable.ic_clock),
                tintColor = PrimaryViolet
            ),
            SettingsMenuCategory(
                key = "notifications",
                title = tr(language, "Push-Benachrichtigungen", "შეტყობინებები", "消息推送通知", "Push Notifications", "Notifications push"),
                subtitle = tr(
                    language,
                    "Erinnerungen, Smart Insights & Rückblicke",
                    "შეხსენებები, ანალიტიკა და მიმოხილვები",
                    "习惯提醒、智能洞察与回顾",
                    "Reminders, Smart Insights & Reviews",
                    "Rappels, aperçus intelligents et bilans"
                ),
                icon = painterResource(id = R.drawable.ic_bell),
                tintColor = Color(0xFF10B981)
            ),
            SettingsMenuCategory(
                key = "audio",
                title = tr(language, "Töne & Entspannung", "ხმები და რელაქსაცია", "音频与白噪音", "Audio & Soundscapes", "Audio et paysages sonores"),
                subtitle = tr(
                    language,
                    "$importedAudiosCount Soundscapes & Fokus-Audio",
                    "$importedAudiosCount აუდიო და ფოკუს-ხმები",
                    "$importedAudiosCount 个白噪音与专注音频",
                    "$importedAudiosCount soundscapes & focus audio",
                    "$importedAudiosCount ambiances et audio de concentration"
                ),
                icon = painterResource(id = R.drawable.ic_music),
                tintColor = Color(0xFF00B4D8)
            ),
            SettingsMenuCategory(
                key = "data",
                title = tr(language, "Daten, Sync & Archiv", "მონაცემები, სინქი და არქივი", "数据、同步与归档", "Data, Sync & Archive", "Données, synchro et archive"),
                subtitle = tr(
                    language,
                    "WebDAV, Obsidian, Backup, Import & Archiv",
                    "WebDAV, Obsidian, სარეზერვო ასლი და არქივი",
                    "WebDAV、Obsidian、备份、导入与归档",
                    "WebDAV, Obsidian, Backup, Import & Archive",
                    "WebDAV, Obsidian, sauvegarde, import et archive"
                ),
                icon = painterResource(id = R.drawable.ic_backup),
                tintColor = ErrorRed
            )
        )

        SettingsCategoryGroupCard(
            categories = categories,
            onSelectSubpage = onSelectSubpage
        )
    }

    item {
        SupportFeedbackCard(
            language = language,
            context = context,
            uriHandler = uriHandler,
            accentColor = accentColor
        )
    }
}

@Composable
private fun SettingsCategoryGroupCard(
    categories: List<SettingsMenuCategory>,
    onSelectSubpage: (String) -> Unit
) {
    val isEInk = LocalEInkMode.current
    val strokeWidth = if (isEInk) 1.5.dp else 1.dp
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder

    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(strokeWidth, borderColor, RoundedCornerShape(20.dp))
    ) {
        Column {
            categories.forEachIndexed { index, cat ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectSubpage(cat.key) }
                        .padding(horizontal = 16.dp, vertical = 11.dp)
                        .testTag("settings_category_${cat.key}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(cat.tintColor.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = cat.icon,
                                contentDescription = cat.title,
                                tint = cat.tintColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.padding(end = 8.dp)) {
                            Text(
                                text = cat.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = cat.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (index < categories.size - 1) {
                    HorizontalDivider(
                        color = borderColor,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}
