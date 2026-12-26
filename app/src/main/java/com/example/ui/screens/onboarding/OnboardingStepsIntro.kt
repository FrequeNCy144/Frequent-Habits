package com.example.ui.screens.onboarding

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.frequent.habits.R
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.*
import com.example.ui.LanguageDropdown
import com.example.ui.components.AutoResizeText
import com.example.ui.components.ColorPaletteSelector
import com.example.ui.theme.*

@Composable
fun OnboardingStepWelcome(
    language: String,
    accentColor: Color = PrimaryViolet,
    isActivePage: Boolean = true
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk

    var revealed by remember(isEInk) { mutableStateOf(isEInk) }
    LaunchedEffect(isActivePage, isEInk) {
        if (isActivePage || isEInk) revealed = true
    }

    val logoAlpha by animateFloatAsState(
        targetValue = if (revealed || isEInk) 1f else 0f,
        animationSpec = if (isEInk) tween(0) else tween(500, easing = FastOutSlowInEasing),
        label = "welcome_logo_alpha"
    )
    val logoScale by animateFloatAsState(
        targetValue = if (revealed || isEInk) 1f else 0.84f,
        animationSpec = if (isEInk) tween(0) else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "welcome_logo_scale"
    )
    val floatOffsetDp = if (!isEInk) {
        val infiniteTransition = rememberInfiniteTransition(label = "welcome_logo_float")
        val offset by infiniteTransition.animateFloat(
            initialValue = -4f,
            targetValue = 4f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "welcome_float_y"
        )
        offset
    } else 0f

    val titleProgress by animateFloatAsState(
        targetValue = if (revealed || isEInk) 1f else 0f,
        animationSpec = if (isEInk) tween(0) else tween(480, delayMillis = 120, easing = FastOutSlowInEasing),
        label = "welcome_title_reveal"
    )
    val subtitleProgress by animateFloatAsState(
        targetValue = if (revealed || isEInk) 1f else 0f,
        animationSpec = if (isEInk) tween(0) else tween(480, delayMillis = 230, easing = FastOutSlowInEasing),
        label = "welcome_subtitle_reveal"
    )
    val taglineProgress by animateFloatAsState(
        targetValue = if (revealed || isEInk) 1f else 0f,
        animationSpec = if (isEInk) tween(0) else tween(460, delayMillis = 360, easing = FastOutSlowInEasing),
        label = "welcome_tagline_reveal"
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = "Frequent Habits Logo",
                modifier = Modifier
                    .size(210.dp)
                    .graphicsLayer {
                        if (!isEInk) {
                            alpha = logoAlpha
                            scaleX = logoScale
                            scaleY = logoScale
                            translationY = floatOffsetDp.dp.toPx()
                        }
                    }
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = tr(language, "Willkommen", "მოგესალმებით", "欢迎", "Welcome", "Bienvenue"),
                fontFamily = FrequencySerifFontFamily,
                fontStyle = FontStyle.Italic,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 52.sp),
                color = palette.accentLuminous,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    if (!isEInk) {
                        alpha = titleProgress
                        translationY = (1f - titleProgress) * 18.dp.toPx()
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = tr(language, "bei Frequent Habits", "Frequent Habits-ში", "来到 Frequent Habits", "to Frequent Habits", "dans Frequent Habits"),
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 31.sp),
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    if (!isEInk) {
                        alpha = subtitleProgress
                        translationY = (1f - subtitleProgress) * 16.dp.toPx()
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Frequent Habits. Steady growth.",
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.titleMedium,
                color = palette.mutedMeta,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    if (!isEInk) {
                        alpha = taglineProgress
                        translationY = (1f - taglineProgress) * 12.dp.toPx()
                    }
                }
            )
        }
    }
}

// 2. PERSONALISIERUNG (Language, Theme, Notifications & Audio/Auto Backup)
@Composable
fun OnboardingStepPersonalize(language: String, viewModel: HabitsViewModel) {
    val accentColorName by viewModel.accentColorName.collectAsStateWithLifecycle()
    val accentColor = remember(accentColorName) { HabitIconMapping.getColor(accentColorName) }
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (isEInk) palette.accentLuminous else lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    val successDisplayColor = if (isEInk) Color(0xFF047857) else SuccessGreen

    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val backupFolderUri by viewModel.backupFolderUri.collectAsStateWithLifecycle()
    val isBackupConfigured = !backupFolderUri.isNullOrEmpty()
    val context = LocalContext.current

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
        if (isGranted) {
            viewModel.setReviewNotificationsEnabled(true)
            viewModel.setInsightNotificationsEnabled(true)
        }
    }

    val folderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            try {
                val takeFlags: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(uri, takeFlags)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            viewModel.saveBackupFolderUri(uri.toString())
        }
    }

    val restoreFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    viewModel.triggerManualRestoreFromStream(stream)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val scrollState = rememberScrollState()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 16.dp)
    ) {
        OnboardingPageHeader(
            title = tr(language, "App personalisieren", "პერსონალიზაცია", "个性化应用", "Personalize App", "Personnaliser l'application"),
            subtitle = tr(
                language,
                "Passe Design, Sprache und Backups an.",
                "მოარგეთ დიზაინი, ენა და ასლები თქვენს გემოვნებას.",
                "自定义设计、语言与备份。",
                "Customize look, language, and backups.",
                "Personnalisez l'apparence, la langue et les sauvegardes."
            ),
            palette = palette
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Language block (Full Width)
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = tr(language, "SPRACHE", "ენა", "语言", "LANGUAGE", "LANGUE"),
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 0.8.sp,
                color = palette.mutedMeta,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            LanguageDropdown(
                currentLanguage = language,
                onLanguageSelected = { viewModel.setLanguage(it) },
                accentColor = accentColor,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Theme block (Side-by-side, 1 compact row)
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = tr(language, "THEME", "თემა", "主题", "THEME", "THÈME"),
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 0.8.sp,
                color = palette.mutedMeta,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            val themeOptions = listOf(
                Triple("DARK", tr(language, "Dunkel", "ბნელი", "深色", "Dark", "Sombre"), Icons.Default.DarkMode),
                Triple("LIGHT", tr(language, "Hell", "ღია", "浅色", "Light", "Clair"), Icons.Default.LightMode),
                Triple("SYSTEM", tr(language, "System", "სისტემა", "系统", "System", "Système"), Icons.Default.PhoneAndroid)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                themeOptions.forEach { (mode, label, icon) ->
                    val isSelected = themeMode == mode
                    val containerColor = when {
                        isSelected -> effectiveAccent
                        isEInk -> palette.cardBg
                        else -> palette.elevatedBg
                    }
                    val borderCol = when {
                        isSelected -> selectedRim
                        else -> palette.border
                    }
                    val contentCol = when {
                        isSelected -> onAccentColor
                        else -> TextPrimary
                    }

                    Surface(
                        shape = FrequencyShapes.ControlShape,
                        color = containerColor,
                        border = BorderStroke(
                            width = if (isSelected || isEInk) 1.5.dp else 1.dp,
                            color = borderCol
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(FrequencyShapes.ControlShape)
                            .clickable { viewModel.setThemeMode(mode) }
                            .testTag("customizer_theme_row_$mode")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = contentCol,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            AutoResizeText(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FrequencyDisplayFontFamily),
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = contentCol,
                                maxFontSize = 13.sp,
                                minFontSize = 9.5.sp,
                                maxLines = 1,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Row 2: Accent Color
        Text(
            text = tr(language, "AKZENTFARBE", "აქცენტი ფერი", "强调配色", "ACCENT COLOR", "COULEUR D'ACCENT"),
            fontFamily = FrequencyDisplayFontFamily,
            style = MaterialTheme.typography.labelMedium,
            letterSpacing = 0.8.sp,
            color = palette.mutedMeta,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))
        ColorPaletteSelector(
            selectedColorKey = accentColorName,
            onColorSelected = { viewModel.setAccentColorName(it) },
            language = language
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Row 3: Notifications Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.CardShape
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            accentColor.copy(alpha = if (isEInk) 0.12f else 0.15f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = palette.accentLuminous,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(language, "Tägliche Erinnerungen", "შეხსენებები", "每日提醒", "Daily Reminders", "Rappels quotidiens"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (hasNotificationPermission) {
                            tr(language, "Aktiviert ✓", "ჩართულია ✓", "已开启 ✓", "Enabled ✓", "Activé ✓")
                        } else {
                            tr(language, "Push-Nachrichten & Insights", "შეტყობინებები", "推送提醒与洞察", "Push alerts & insights", "Alertes & aperçus")
                        },
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = if (hasNotificationPermission) {
                            successDisplayColor
                        } else palette.mutedMeta,
                        maxLines = 1
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                if (!hasNotificationPermission) {
                    FrequencyPrimaryButton(
                        text = tr(language, "Aktivieren", "ჩართვა", "开启", "Enable", "Activer"),
                        onClick = {
                            if (android.os.Build.VERSION.SDK_INT >= 33) {
                                notificationLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                viewModel.setReviewNotificationsEnabled(true)
                                viewModel.setInsightNotificationsEnabled(true)
                                hasNotificationPermission = true
                            }
                        },
                        accentColor = accentColor,
                        minHeight = 38.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 12.sp,
                        modifier = Modifier.widthIn(min = 84.dp)
                    )
                } else {
                    Surface(
                        color = palette.successBg,
                        shape = FrequencyShapes.ChipShape,
                        border = BorderStroke(
                            1.dp,
                            successDisplayColor.copy(alpha = if (isEInk) 0.70f else 0.35f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = successDisplayColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            AutoResizeText(
                                text = tr(language, "Aktiv", "აქტიური", "已开启", "Active", "Actif"),
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = FrequencyDisplayFontFamily),
                                fontWeight = FontWeight.Bold,
                                color = successDisplayColor,
                                maxFontSize = 12.sp,
                                minFontSize = 9.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Row 4: Audio- & Auto-Backup Card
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
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(
                                accentColor.copy(alpha = if (isEInk) 0.12f else 0.15f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Backup,
                            contentDescription = null,
                            tint = palette.accentLuminous,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(language, "Audio- & Daten-Backup", "აუდიო და სარეზერვო ასლი", "音频与数据备份", "Audio & Data Backup", "Sauvegarde audio & données"),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isBackupConfigured) {
                                tr(language, "Tägliches Auto-Backup aktiv ✓", "ყოველდღიური ასლი აქტიურია ✓", "每日自动备份已启用 ✓", "Daily auto-backup active ✓", "Sauvegarde quotidienne active ✓")
                            } else {
                                tr(language, "Gewohnheiten & Sounds automatisch sichern", "ჩვევების და ხმების დაცვა", "自动保存习惯与音频", "Auto-save habits & custom sounds", "Sauvegarder habitudes & sons")
                            },
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = if (isBackupConfigured) {
                                successDisplayColor
                            } else palette.mutedMeta,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isBackupConfigured) {
                        FrequencySecondaryButton(
                            text = tr(language, "Ordner aktiv", "აქტიურია", "已设置", "Folder set", "Actif"),
                            onClick = { folderLauncher.launch(null) },
                            accentColor = accentColor,
                            iconVector = Icons.Default.CheckCircle,
                            iconTint = successDisplayColor,
                            textColor = successDisplayColor,
                            containerColor = palette.successBg,
                            borderColor = successDisplayColor.copy(alpha = if (isEInk) 0.70f else 0.5f),
                            minHeight = 44.dp,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        FrequencyPrimaryButton(
                            text = tr(language, "Ordner wählen", "არჩევა", "选择文件夹", "Select folder", "Choisir dossier"),
                            onClick = { folderLauncher.launch(null) },
                            accentColor = accentColor,
                            iconVector = Icons.Default.Folder,
                            minHeight = 44.dp,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    FrequencySecondaryButton(
                        text = tr(language, "Wiederherstellen", "აღდგენა", "恢复备份", "Restore", "Restaurer"),
                        onClick = { restoreFileLauncher.launch("*/*") },
                        accentColor = accentColor,
                        iconVector = Icons.Default.Restore,
                        minHeight = 44.dp,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}



// 3. TRANSITION PAGE (Typografisches Statement)
