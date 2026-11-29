package com.example.ui.screens.onboarding

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.theme.*

@Composable
fun OnboardingStepAndMuchMore(language: String) {
    val isEInk = LocalEInkMode.current
    val strokeWidth = if (isEInk) 1.5.dp else 1.dp
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Text(
            text = tr(
                language,
                "Highlights im Überblick",
                "მთავარი შესაძლებლობები",
                "核心亮点功能",
                "Feature Highlights",
                "Fonctionnalités clés"
            ),
            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 26.sp, lineHeight = 32.sp),
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = tr(
                language,
                "Ein Auszug der wichtigsten Werkzeuge für deinen Alltag:",
                "რჩეული ინსტრუმენტები შენი ყოველდღიური პროგრესისთვის:",
                "助你每日成长与掌控数据的核心工具精选：",
                "A selection of the core tools built for your daily routine:",
                "Une sélection des outils essentiels pour votre quotidien :"
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Compact non-scrollable 3x2 highlight grid
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Row 1: Flexible Tracking & Deep Statistics
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeatureTile(
                    icon = Icons.Default.Tune,
                    title = tr(language, "Flexible Ziele", "მოქნილი მიზნები", "灵活目标打卡", "Flexible Tracking", "Objectifs flexibles"),
                    subtitle = tr(language, "Rollierende Zeitfenster & Ordner", "მოქნილი პერიოდები და საქაღალდეები", "滚动时间窗口与颜色分类", "Rolling windows & folders", "Fenêtres glissantes et dossiers"),
                    color = PrimaryViolet,
                    strokeWidth = strokeWidth,
                    borderColor = borderColor,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                FeatureTile(
                    icon = Icons.Default.BarChart,
                    title = tr(language, "Tiefe Statistiken", "დეტალური სტატისტიკა", "深度数据统计", "Rich Statistics", "Statistiques détaillées"),
                    subtitle = tr(language, "Heatmaps, Scores & Trends", "სითბური რუკა და ტენდენციები", "年度热力图、得分与趋势", "Heatmaps, scores & trends", "Cartes thermiques et tendances"),
                    color = HabitBlue,
                    strokeWidth = strokeWidth,
                    borderColor = borderColor,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            // Row 2: Obsidian Daily Notes & WebDAV Sync
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeatureTile(
                    icon = Icons.Default.Description,
                    title = tr(language, "Obsidian Notes", "Obsidian-ის ნოტები", "Obsidian 每日笔记", "Obsidian Notes", "Notes Obsidian"),
                    subtitle = tr(language, "Auto-Export ins Daily Vault", "ავტო-ექსპორტი Vault-ში", "自动同步 Callouts 与统计", "Auto-export to Daily Vault", "Export auto vers votre coffre"),
                    color = Color(0xFF8B5CF6),
                    strokeWidth = strokeWidth,
                    borderColor = borderColor,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                FeatureTile(
                    icon = Icons.Default.CloudSync,
                    title = tr(language, "WebDAV Sync", "WebDAV სინქრონიზაცია", "WebDAV 云端同步", "WebDAV Sync", "Synchro WebDAV"),
                    subtitle = tr(language, "Privat via Nextcloud oder NAS", "სინქრონიზაცია Nextcloud/NAS-ით", "Nextcloud 或 NAS 私有同步", "Private via Nextcloud / NAS", "Privé via Nextcloud / NAS"),
                    color = HabitCyan,
                    strokeWidth = strokeWidth,
                    borderColor = borderColor,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            // Row 3: Milestone Rewards & Smart Insights
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeatureTile(
                    icon = Icons.Default.EmojiEvents,
                    title = tr(language, "Meilensteine", "მიღწევები", "里程碑与奖励", "Milestone Rewards", "Récompenses"),
                    subtitle = tr(language, "Badges & eigene Belohnungen", "ბეჯები და პერსონალური ჯილდოები", "连胜徽章与自定义奖励", "Badges & custom rewards", "Badges et récompenses"),
                    color = HabitYellow,
                    strokeWidth = strokeWidth,
                    borderColor = borderColor,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                FeatureTile(
                    icon = Icons.Default.Lightbulb,
                    title = tr(language, "Smart Insights", "სმარტ ინსაიტები", "智能洞察", "Smart Insights", "Aperçus intelligents"),
                    subtitle = tr(language, "Verhaltensmuster & Rückblicke", "ქცევის პატერნები და მიმოხილვა", "规律分析与回顾总结", "Behavior patterns & reviews", "Tendances et bilans"),
                    color = HabitOrange,
                    strokeWidth = strokeWidth,
                    borderColor = borderColor,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Compact "And much more" summary footer
        Surface(
            color = PrimaryViolet.copy(alpha = if (isEInk) 0.06f else 0.08f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(strokeWidth, if (isEInk) borderColor else PrimaryViolet.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(PrimaryViolet.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(
                            language,
                            "Und noch vieles mehr …",
                            "და კიდევ ბევრი რამ …",
                            "以及更多实用功能 …",
                            "And much more …",
                            "Et bien plus encore …"
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = tr(
                            language,
                            "Fokus-Timer & Audio, Widgets, Zeitkapsel, E-Ink & AMOLED, 1-Klick-Import & JSON-Backups.",
                            "ფოკუს ტაიმერი, ვიჯეტები, დროის კაფსულა, E-Ink & AMOLED თემები და JSON ბექაპი.",
                            "专注计时器、桌面小组件、时间胶囊、墨水屏主题、一键导入与 JSON 备份。",
                            "Focus timer & soundscapes, home widgets, time capsule, E-Ink & AMOLED themes, 1-click import & JSON backup.",
                            "Minuteur focus, widgets, capsule temporelle, thèmes E-Ink & AMOLED, import et sauvegarde JSON."
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(lineHeight = 15.sp),
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    strokeWidth: androidx.compose.ui.unit.Dp,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = AppCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(strokeWidth, borderColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.Top
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(color.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 14.sp),
                color = TextSecondary,
                maxLines = 2
            )
        }
    }
}

// FINAL LAUNCH PAGE (Manifest & Versprechen)
@Composable
fun OnboardingStepFinalLaunch(
    language: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = tr(
                language,
                "Deine Gewohnheiten.\nDeine Daten.\nDeine Zukunft.",
                "შენი ჩვევები.\nშენი მონაცემები.\nშენი მომავალი.",
                "你的习惯。\n你的数据。\n你的未来。",
                "Your habits.\nYour data.\nYour future.",
                "Vos habitudes.\nVos données.\nVotre avenir."
            ),
            style = MaterialTheme.typography.displaySmall.copy(fontSize = 36.sp, lineHeight = 44.sp),
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ManifestoBulletPoint(
                    icon = Icons.Default.CheckCircle,
                    color = SuccessGreen,
                    title = tr(language, "Kein Tracking, keine Werbung", "არანაირი თვალთვალი, არანაირი რეკლამა", "无追踪，零广告", "No tracking, no advertisements", "Pas de traçage, pas de publicité"),
                    description = tr(language, "Absolut werbefrei und ohne versteckte Analysedienste.", "სრულიად ურეკლამო, ფარული თვალთვალის სერვისების გარეშე.", "完全无广告，且无任何隐藏追踪服务。", "Completely ad-free without hidden tracking services.", "Totalement sans publicité ni services d'analyse cachés.")
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                ManifestoBulletPoint(
                    icon = Icons.Default.Security,
                    color = PrimaryViolet,
                    title = tr(language, "Local-First Architektur", "Local-First არქიტექტურა", "Local-First 架构", "Local-First Architecture", "Architecture Local-First"),
                    description = tr(
                        language,
                        "Deine Daten gehören dir. 100% offline auf deinem Gerät, mit optionalem privaten WebDAV & Obsidian Sync.",
                        "შენი მონაცემები შენია. 100% ოფლაინში, WebDAV & Obsidian-ის ოფციური სინქრონიზაციით.",
                        "你的数据完全归你所有。默认 100% 本地离线，支持可选的 WebDAV 与 Obsidian 私有同步。",
                        "Your data belongs to you. 100% offline by default, with optional private WebDAV & Obsidian sync.",
                        "Vos données vous appartiennent. 100% hors ligne par défaut, avec synchronisation optionnelle WebDAV & Obsidian."
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                ManifestoBulletPoint(
                    icon = Icons.Default.VerifiedUser,
                    color = HabitBlue,
                    title = tr(language, "Keine Registrierung erforderlich", "რეგისტრაცია არ არის საჭირო", "无需注册任何账号", "No registration needed", "Aucune inscription requise"),
                    description = tr(language, "Sofort loslegen – ganz ohne Konto oder Passwort.", "დაიწყეთ დაუყოვნებლივ - არ არის საჭირო ანგარიში ან შესვლა.", "即开即用——无需账户或繁琐密码。", "Start immediately — no account or login required.", "Commencez immédiatement — aucun compte ou mot de passe requis.")
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "created with ",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "❤️",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = " by ",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "FrequNCy",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun ManifestoBulletPoint(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    title: String,
    description: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(color.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )
        }
    }
}
