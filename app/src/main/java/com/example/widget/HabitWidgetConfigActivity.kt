package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LowPriority
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.HabitWidgetProvider
import com.example.LocalDarkMode
import com.example.data.EInkPreferences
import com.example.getConfiguredLanguage
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.theme.*
import kotlinx.coroutines.launch

class HabitWidgetConfigActivity : ComponentActivity() {

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Default to CANCELED if the user backs out while adding a new widget
        setResult(RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        try { HabitIconMapping.initSystemAccentColor(this) } catch (_: Throwable) {}
        try { EInkPreferences.init(applicationContext) } catch (_: Throwable) {}

        val appPrefs = getSharedPreferences("habit_app_prefs", Context.MODE_PRIVATE)
        val settingsPrefs = getSharedPreferences("habits_settings", Context.MODE_PRIVATE)
        val habitPrefs = getSharedPreferences("habit_prefs", Context.MODE_PRIVATE)

        val language = getConfiguredLanguage(this)
        val isAppEInk = EInkPreferences.isEInkModeEnabled(applicationContext)
        val savedThemeMode = appPrefs.getString("theme_mode", null)
            ?: settingsPrefs.getString("theme_mode", null)
            ?: habitPrefs.getString("theme_mode", null)
        val fallbackDark = when {
            appPrefs.contains("dark_mode_enabled") -> appPrefs.getBoolean("dark_mode_enabled", true)
            settingsPrefs.contains("dark_mode_enabled") -> settingsPrefs.getBoolean("dark_mode_enabled", true)
            else -> true
        }
        val accentColorName = appPrefs.getString("accent_color_name", null)
            ?: settingsPrefs.getString("accent_color_name", null)
            ?: habitPrefs.getString("accent_color_name", "PURPLE")
            ?: "PURPLE"
        val accentColor = HabitIconMapping.getColor(accentColorName)
        updateAccentColors(accentColorName)

        val existingConfig = WidgetConfigPreferences.getWidgetConfig(applicationContext, appWidgetId)
        val globalDefaultOpacity = WidgetConfigPreferences.getGlobalDefaultOpacity(applicationContext)
        val globalMoveCompletedToBottom = WidgetConfigPreferences.getGlobalMoveCompletedToBottom(applicationContext)

        setContent {
            val systemDark = isSystemInDarkTheme()
            val effectiveAppDark = if (isAppEInk) false else when (savedThemeMode) {
                "DARK" -> true
                "LIGHT" -> false
                "SYSTEM" -> systemDark
                else -> fallbackDark
            }

            LaunchedEffect(effectiveAppDark, isAppEInk, accentColorName) {
                updateThemeColors(effectiveAppDark, isEInk = isAppEInk)
                updateAccentColors(accentColorName)
                val isLightBars = isAppEInk || !effectiveAppDark
                try {
                    val barStyle = if (isLightBars) {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    }
                    enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
                } catch (_: Throwable) {}
            }

            CompositionLocalProvider(
                LocalDarkMode provides effectiveAppDark,
                LocalEInkMode provides isAppEInk
            ) {
                MyApplicationTheme(
                    darkTheme = effectiveAppDark,
                    isEInk = isAppEInk,
                    dynamicColor = accentColorName.equals("SYSTEM", ignoreCase = true)
                ) {
                    WidgetConfigScreen(
                        widgetId = appWidgetId,
                        initialConfig = existingConfig,
                        globalDefaultOpacity = globalDefaultOpacity,
                        globalMoveCompletedToBottom = globalMoveCompletedToBottom,
                        appDarkMode = effectiveAppDark,
                        appEInkMode = isAppEInk,
                        accentColor = accentColor,
                        language = language,
                        onCancel = {
                            setResult(RESULT_CANCELED)
                            finish()
                        },
                        onSave = { newConfig ->
                            saveAndFinish(newConfig)
                        }
                    )
                }
            }
        }
    }

    private fun saveAndFinish(config: WidgetInstanceConfig) {
        WidgetConfigPreferences.saveWidgetConfig(applicationContext, config)
        lifecycleScope.launch {
            try {
                HabitWidgetProvider.refreshSingleWidgetNow(applicationContext, appWidgetId)
            } catch (_: Throwable) {
                HabitWidgetProvider.triggerUpdate(applicationContext, fullUpdate = true)
            }
            val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            setResult(RESULT_OK, resultValue)
            finish()
        }
    }
}

@Composable
private fun WidgetConfigScreen(
    widgetId: Int,
    initialConfig: WidgetInstanceConfig,
    globalDefaultOpacity: Float,
    globalMoveCompletedToBottom: Boolean,
    appDarkMode: Boolean,
    appEInkMode: Boolean,
    accentColor: Color,
    language: String,
    onCancel: () -> Unit,
    onSave: (WidgetInstanceConfig) -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    var selectedTheme by remember { mutableStateOf(initialConfig.themeMode) }
    var useCustomOpacity by remember { mutableStateOf(initialConfig.opacity != null) }
    var customOpacity by remember { mutableFloatStateOf(initialConfig.opacity ?: globalDefaultOpacity) }
    var selectedSort by remember { mutableStateOf(initialConfig.sortCompletedToBottom) }
    var hiddenStatuses by remember { mutableStateOf(initialConfig.hiddenStatuses) }
    var isSaving by remember { mutableStateOf(false) }

    val effectiveOpacity = if (useCustomOpacity) customOpacity else globalDefaultOpacity
    val effectiveSortBottom = when (selectedSort) {
        WidgetSortOverride.ON -> true
        WidgetSortOverride.OFF -> false
        WidgetSortOverride.FOLLOW_APP -> globalMoveCompletedToBottom
    }

    val topSafe = WindowInsets.statusBars.union(WindowInsets.displayCutout).asPaddingValues().calculateTopPadding()
    val bottomSafe = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvasBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .padding(top = topSafe + 14.dp, bottom = bottomSafe + 16.dp, start = 16.dp, end = 16.dp)
        ) {
            FrequencySubpageHeader(
                title = tr(
                    language,
                    "Widget anpassen",
                    "ვიჯეტის მორგება",
                    "配置桌面微件",
                    "Configure Widget",
                    "Configurer le widget"
                ),
                subtitle = "#$widgetId",
                accentColor = accentColor,
                leadingContent = {
                    FrequencyIconButton(
                        onClick = onCancel,
                        accentColor = accentColor,
                        testTag = "btn_widget_cfg_cancel"
                    ) { tint ->
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                WidgetConfigPreviewCard(
                    themeMode = selectedTheme,
                    effectiveOpacity = effectiveOpacity,
                    sortCompletedToBottom = effectiveSortBottom,
                    hideCompleted = WidgetHiddenStatus.COMPLETED in hiddenStatuses,
                    appDarkMode = appDarkMode,
                    appEInkMode = appEInkMode,
                    accentColor = accentColor,
                    palette = palette,
                    language = language
                )

                // Theme Override Section
                FrequencyCard(accentColor = accentColor, shape = FrequencyShapes.HeroCardShape) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = null,
                                tint = palette.accentLuminous,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = tr(language, "Farbmodus dieses Widgets", "ვიჯეტის ფერის რეჟიმი", "此微件配色模式", "Widget Color Mode", "Mode couleur du widget"),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = tr(
                                        language,
                                        "Legt unabhängig von der App fest, wie dieses Widget aussieht",
                                        "განსაზღვრავს ვიჯეტის იერს აპისგან დამოუკიდებლად",
                                        "独立于应用设置此微件的外观配色",
                                        "Sets this widget's appearance independently from the app",
                                        "Définit l'apparence de ce widget indépendamment de l'app"
                                    ),
                                    fontFamily = FrequencyBodyFontFamily,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.mutedMeta
                                )
                            }
                        }

                        WidgetOptionChipGrid(
                            options = listOf(
                                WidgetThemeOverride.FOLLOW_APP to tr(language, "App-Design", "აპის თემა", "跟随应用", "App Theme", "Thème app"),
                                WidgetThemeOverride.DARK to tr(language, "Dunkel", "მუქი", "深色", "Dark", "Sombre"),
                                WidgetThemeOverride.LIGHT to tr(language, "Hell", "ღია", "浅色", "Light", "Clair"),
                                WidgetThemeOverride.SYSTEM to tr(language, "System", "სისტემა", "跟随系统", "System", "Système"),
                                WidgetThemeOverride.E_INK to tr(language, "Color E-Ink", "Color E-Ink", "彩色墨水屏", "Color E-Ink", "E-Ink Couleur")
                            ),
                            selected = setOf(selectedTheme),
                            onSelect = { selectedTheme = it },
                            accentColor = accentColor,
                            palette = palette,
                            testTagPrefix = "widget_cfg_theme_"
                        )
                    }
                }

                // Opacity Override Section
                FrequencyCard(accentColor = accentColor, shape = FrequencyShapes.HeroCardShape) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Opacity,
                                    contentDescription = null,
                                    tint = palette.accentLuminous,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = tr(language, "Eigene Transparenz", "ინდივიდუალური გამჭვირვალობა", "自定义透明度", "Custom Opacity", "Opacité personnalisée"),
                                        fontFamily = FrequencyDisplayFontFamily,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = if (useCustomOpacity) {
                                            "${(customOpacity * 100).toInt()}%"
                                        } else {
                                            tr(
                                                language,
                                                "App-Standard (${(globalDefaultOpacity * 100).toInt()}%)",
                                                "აპის სტანდარტი (${(globalDefaultOpacity * 100).toInt()}%)",
                                                "应用默认 (${(globalDefaultOpacity * 100).toInt()}%)",
                                                "App Default (${(globalDefaultOpacity * 100).toInt()}%)",
                                                "Défaut app (${(globalDefaultOpacity * 100).toInt()}%)"
                                            )
                                        },
                                        fontFamily = FrequencyBodyFontFamily,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.accentLuminous
                                    )
                                }
                            }
                            Switch(
                                checked = useCustomOpacity,
                                onCheckedChange = { enabled ->
                                    useCustomOpacity = enabled
                                    if (enabled && initialConfig.opacity == null) {
                                        customOpacity = globalDefaultOpacity
                                    }
                                },
                                modifier = Modifier.testTag("widget_cfg_custom_opacity_switch"),
                                colors = frequencySwitchColors(accentColor)
                            )
                        }

                        FrequencySlider(
                            value = effectiveOpacity,
                            onValueChange = {
                                useCustomOpacity = true
                                customOpacity = it.coerceIn(0f, 1f)
                            },
                            enabled = selectedTheme != WidgetThemeOverride.E_INK && !(selectedTheme == WidgetThemeOverride.FOLLOW_APP && appEInkMode),
                            valueRange = 0f..1f,
                            accentColor = accentColor,
                            testTag = "widget_cfg_opacity_slider"
                        )
                    }
                }

                // Completed Sorting Override Section
                FrequencyCard(accentColor = accentColor, shape = FrequencyShapes.HeroCardShape) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LowPriority,
                                contentDescription = null,
                                tint = palette.accentLuminous,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = tr(
                                        language,
                                        "Erledigte nach unten",
                                        "დასრულებულები ბოლოში",
                                        "已完成移至底部",
                                        "Move Completed to Bottom",
                                        "Terminées en bas"
                                    ),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = tr(
                                        language,
                                        "Sortiert abgehakte Gewohnheiten nur in diesem Widget nach unten",
                                        "შესრულებულ ჩვევებს მხოლოდ ამ ვიჯეტში გადაიტანს ქვემოთ",
                                        "仅在此微件中将已打卡习惯移至底部",
                                        "Moves checked habits to the bottom in this widget only",
                                        "Descend les habitudes cochées uniquement dans ce widget"
                                    ),
                                    fontFamily = FrequencyBodyFontFamily,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.mutedMeta
                                )
                            }
                        }

                        WidgetOptionChipGrid(
                            options = listOf(
                                WidgetSortOverride.FOLLOW_APP to tr(
                                    language,
                                    if (globalMoveCompletedToBottom) "App (An)" else "App (Aus)",
                                    if (globalMoveCompletedToBottom) "აპი (ჩართ.)" else "აპი (გამორთ.)",
                                    if (globalMoveCompletedToBottom) "应用 (开启)" else "应用 (关闭)",
                                    if (globalMoveCompletedToBottom) "App (On)" else "App (Off)",
                                    if (globalMoveCompletedToBottom) "App (Oui)" else "App (Non)"
                                ),
                                WidgetSortOverride.ON to tr(language, "An", "ჩართ.", "开启", "On", "Oui"),
                                WidgetSortOverride.OFF to tr(language, "Aus", "გამორთ.", "关闭", "Off", "Non")
                            ),
                            selected = setOf(selectedSort),
                            onSelect = { selectedSort = it },
                            accentColor = accentColor,
                            palette = palette,
                            testTagPrefix = "widget_cfg_sort_"
                        )
                    }
                }

                // Status Filter Section
                FrequencyCard(accentColor = accentColor, shape = FrequencyShapes.HeroCardShape) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VisibilityOff,
                                contentDescription = null,
                                tint = palette.accentLuminous,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = tr(
                                        language,
                                        "Nach Status ausblenden",
                                        "დამალვა სტატუსით",
                                        "按状态隐藏",
                                        "Hide by Status",
                                        "Masquer par statut"
                                    ),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = tr(
                                        language,
                                        "Blendet Gewohnheiten mit diesem Status nur in diesem Widget aus",
                                        "მალავს ამ სტატუსის ჩვევებს მხოლოდ ამ ვიჯეტში",
                                        "仅在此微件中隐藏处于这些状态的习惯",
                                        "Hides habits with these statuses in this widget only",
                                        "Masque les habitudes ayant ces statuts uniquement dans ce widget"
                                    ),
                                    fontFamily = FrequencyBodyFontFamily,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.mutedMeta
                                )
                            }
                        }

                        WidgetOptionChipGrid(
                            options = listOf(
                                WidgetHiddenStatus.COMPLETED to tr(language, "Erledigt", "დასრულებული", "已完成", "Completed", "Terminées"),
                                WidgetHiddenStatus.FAILED to tr(language, "Fehlgeschlagen", "ჩაშლილი", "失败", "Failed", "Échouées"),
                                WidgetHiddenStatus.PAUSED to tr(language, "Pausiert", "დაპაუზებული", "已暂停", "Paused", "En pause")
                            ),
                            selected = hiddenStatuses,
                            onSelect = {
                                hiddenStatuses = if (it in hiddenStatuses) hiddenStatuses - it else hiddenStatuses + it
                            },
                            accentColor = accentColor,
                            palette = palette,
                            testTagPrefix = "widget_cfg_hide_"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            FrequencyPrimaryButton(
                text = tr(language, "Übernehmen", "გამოყენება", "应用", "Apply", "Appliquer"),
                onClick = {
                    isSaving = true
                    onSave(
                        WidgetInstanceConfig(
                            widgetId = widgetId,
                            themeMode = selectedTheme,
                            opacity = if (useCustomOpacity) customOpacity.coerceIn(0f, 1f) else null,
                            sortCompletedToBottom = selectedSort,
                            hiddenStatuses = hiddenStatuses
                        )
                    )
                },
                iconVector = Icons.Default.Check,
                isLoading = isSaving,
                accentColor = accentColor,
                modifier = Modifier.fillMaxWidth(),
                testTag = "btn_widget_cfg_apply"
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T : Enum<T>> WidgetOptionChipGrid(
    options: List<Pair<T, String>>,
    selected: Set<T>,
    onSelect: (T) -> Unit,
    accentColor: Color,
    palette: FrequencyPalette,
    testTagPrefix: String
) {
    val onAccent = if (accentColor.luminance() > 0.58f) Color.Black else Color.White
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (value, label) ->
            val isSelected = value in selected
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(FrequencyShapes.ChipShape)
                    .clickable { onSelect(value) }
                    .testTag("$testTagPrefix${value.name.lowercase()}"),
                shape = FrequencyShapes.ChipShape,
                color = when {
                    isSelected -> accentColor
                    palette.isEInk -> Color.White
                    else -> palette.elevatedBg
                },
                border = BorderStroke(
                    width = if (palette.isEInk) 1.5.dp else 1.dp,
                    color = if (isSelected) accentColor else palette.border
                )
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isSelected) onAccent else TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
