package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.FrequencyDisciplinePreferences
import com.example.data.FrequencyDisciplineSettings
import com.example.data.FrequencyPreset
import com.example.data.PauseMode
import com.example.data.PendingWindowPreferences
import com.example.tr
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun CustomPresetConfigDialog(
    initialSettings: FrequencyDisciplineSettings,
    language: String,
    accentColor: Color,
    onDismiss: () -> Unit,
    onSave: (
        customName: String,
        pendingWindowDays: Int,
        defaultCarryOverEnabled: Boolean,
        pauseMode: PauseMode,
        pauseDaysPerCredit: Int,
        pauseMaxCredits: Int,
        minimalViablePromptEnabled: Boolean,
        defaultChallengeSuccessRate: Int,
        requireWhyOnCreate: Boolean,
        tooManyHabitsThreshold: Int,
        defaultChallengeModeEnabled: Boolean
    ) -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = if (isEInk) palette.accentLuminous else accentColor

    val effectiveInitial = remember(initialSettings) {
        val snap = initialSettings.savedCustomSnapshot
        if (initialSettings.resolvedPreset != FrequencyPreset.CUSTOM && snap != null) {
            initialSettings.copy(
                customPresetName = snap.customPresetName,
                pendingWindowDays = snap.pendingWindowDays,
                defaultCarryOverEnabled = snap.defaultCarryOverEnabled,
                pauseMode = snap.pauseMode,
                pauseDaysPerCredit = snap.pauseDaysPerCredit,
                pauseMaxCredits = snap.pauseMaxCredits,
                minimalViablePromptEnabled = snap.minimalViablePromptEnabled,
                defaultChallengeSuccessRate = snap.defaultChallengeSuccessRate,
                requireWhyOnCreate = snap.requireWhyOnCreate,
                tooManyHabitsThreshold = snap.tooManyHabitsThreshold,
                defaultChallengeModeEnabled = snap.defaultChallengeModeEnabled
            )
        } else {
            initialSettings
        }
    }

    var customName by remember(effectiveInitial) { mutableStateOf(effectiveInitial.customPresetName) }
    var sliderDays by remember(effectiveInitial) {
        mutableFloatStateOf(
            effectiveInitial.pendingWindowDays
                .coerceIn(PendingWindowPreferences.MIN_WINDOW_DAYS, PendingWindowPreferences.MAX_WINDOW_DAYS)
                .toFloat()
        )
    }
    var carryOver by remember(effectiveInitial) { mutableStateOf(effectiveInitial.defaultCarryOverEnabled) }
    var minimalPrompt by remember(effectiveInitial) { mutableStateOf(effectiveInitial.minimalViablePromptEnabled) }
    var requireWhy by remember(effectiveInitial) { mutableStateOf(effectiveInitial.requireWhyOnCreate) }
    var defaultChallengeMode by remember(effectiveInitial) { mutableStateOf(effectiveInitial.defaultChallengeModeEnabled) }
    var tooManyThreshold by remember(effectiveInitial) { mutableIntStateOf(effectiveInitial.tooManyHabitsThreshold) }
    var isUnlimitedPauses by remember(effectiveInitial) { mutableStateOf(effectiveInitial.pauseMode == PauseMode.FREE) }
    var pauseDaysPerCredit by remember(effectiveInitial) { mutableIntStateOf(effectiveInitial.pauseDaysPerCredit) }
    var pauseMaxCredits by remember(effectiveInitial) { mutableIntStateOf(effectiveInitial.pauseMaxCredits) }
    var challengeRate by remember(effectiveInitial) { mutableIntStateOf(effectiveInitial.defaultChallengeSuccessRate) }

    val previewDays = sliderDays.roundToInt()
        .coerceIn(PendingWindowPreferences.MIN_WINDOW_DAYS, PendingWindowPreferences.MAX_WINDOW_DAYS)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            modifier = Modifier
                .fillMaxWidth(0.93f)
                .testTag("custom_preset_config_dialog")
        ) { _ ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = palette.accentLuminous,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(
                                language,
                                "Custom-Preset konfigurieren",
                                "Custom პრესეტის მორგება",
                                "配置自定义预设",
                                "Configure Custom Preset",
                                "Configurer votre préréglage"
                            ),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = tr(
                                language,
                                "Stelle dir deine eigene Frequency zusammen.",
                                "შექმენი შენი საკუთარი რეჟიმი.",
                                "自由定制专属你的节奏与规则。",
                                "Set up your own personalized Frequency rules.",
                                "Créez vos propres règles Frequency."
                            ),
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedMeta
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 430.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AppTextField(
                        value = customName,
                        onValueChange = { if (it.length <= 24) customName = it },
                        labelText = tr(
                            language,
                            "Name für dein Custom-Preset",
                            "Custom პრესეტის სახელი",
                            "自定义预设名称",
                            "Custom preset name",
                            "Nom du préréglage"
                        ),
                        placeholderText = tr(language, "z. B. Mein Flow", "მაგ. ჩემი რეჟიმი", "例如：我的节奏", "e.g. My Flow", "ex. Mon Flow"),
                        singleLine = true,
                        accentColor = accentColor,
                        testTag = "custom_preset_name_input"
                    )

                    // Catch-up window slider
                    Surface(
                        color = palette.elevatedBg,
                        shape = FrequencyShapes.ControlShape,
                        border = BorderStroke(if (isEInk) 1.25.dp else 1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr(language, "Nachholfenster", "შევსების ფანჯარა", "补录窗口", "Catch-up window", "Fenêtre de rattrapage"),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (previewDays == 1) {
                                        tr(language, "1 Tag (sofort)", "1 დღე", "1 天（严格）", "1 day (strict)", "1 jour")
                                    } else {
                                        tr(language, "$previewDays Tage", "$previewDays დღე", "$previewDays 天", "$previewDays days", "$previewDays jours")
                                    },
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accentLuminous
                                )
                            }
                            FrequencySlider(
                                value = sliderDays,
                                onValueChange = { sliderDays = it },
                                onValueChangeFinished = {
                                    sliderDays = previewDays.toFloat()
                                },
                                valueRange = PendingWindowPreferences.MIN_WINDOW_DAYS.toFloat()..PendingWindowPreferences.MAX_WINDOW_DAYS.toFloat(),
                                steps = (PendingWindowPreferences.MAX_WINDOW_DAYS - PendingWindowPreferences.MIN_WINDOW_DAYS) - 1,
                                accentColor = accentColor,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "custom_preset_window_slider"
                            )
                        }
                    }

                    // Pause system config
                    Surface(
                        color = palette.elevatedBg,
                        shape = FrequencyShapes.ControlShape,
                        border = BorderStroke(if (isEInk) 1.25.dp else 1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CustomConfigSwitchRow(
                                title = tr(language, "Unbegrenzte Pausen (∞)", "უსაზღვრო პაუზები (∞)", "无限暂停 (∞)", "Unlimited Pauses (∞)", "Pauses illimitées (∞)"),
                                subtitle = tr(language, "Ohne Limit pausieren statt Gutscheine sammeln", "პაუზა ლიმიტის გარეშე", "无需积累额度即可随时暂停", "Pause freely without earning credits", "Mettre en pause sans limite"),
                                checked = isUnlimitedPauses,
                                onCheckedChange = { isUnlimitedPauses = it },
                                accentColor = effectiveAccent,
                                palette = palette,
                                testTag = "custom_preset_unlimited_pauses_switch"
                            )

                            if (!isUnlimitedPauses) {
                                val daysOptions = FrequencyDisciplinePreferences.PAUSE_DAYS_PRESETS
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = tr(language, "Rhythmus (Perfect Days pro Gutschein)", "რიტმი (დღეები 1 კრედიტამდე)", "获取周期（完美日/次）", "Earn rate (Perfect Days per credit)", "Rythme (Perfect Days / crédit)"),
                                        fontFamily = FrequencyDisplayFontFamily,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                    AppSegmentedButton(
                                        options = daysOptions.map { "${it}d" },
                                        selectedIndex = daysOptions.indexOf(pauseDaysPerCredit).let { if (it < 0) 1 else it },
                                        onOptionSelected = { pauseDaysPerCredit = daysOptions[it] },
                                        accentColor = accentColor,
                                        testTagPrefix = "custom_preset_pause_days"
                                    )
                                }

                                val maxOptions = FrequencyDisciplinePreferences.PAUSE_MAX_PRESETS
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = tr(language, "Max. gespeicherte Gutscheine", "მაქს. კრედიტები", "最大可存储额度", "Max banked credits", "Crédits max stockés"),
                                        fontFamily = FrequencyDisplayFontFamily,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                    AppSegmentedButton(
                                        options = maxOptions.map { "$it" },
                                        selectedIndex = maxOptions.indexOf(pauseMaxCredits).let { if (it < 0) 1 else it },
                                        onOptionSelected = { pauseMaxCredits = maxOptions[it] },
                                        accentColor = accentColor,
                                        testTagPrefix = "custom_preset_pause_max"
                                    )
                                }
                            }
                        }
                    }

                    // Behavior & creation defaults switches
                    Surface(
                        color = palette.elevatedBg,
                        shape = FrequencyShapes.ControlShape,
                        border = BorderStroke(if (isEInk) 1.25.dp else 1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CustomConfigSwitchRow(
                                title = tr(language, "Roll-over standardmäßig an", "გადატანა ნაგულისხმევად", "默认开启顺延", "Roll-over enabled by default", "Report activé par défaut"),
                                subtitle = tr(language, "Für neue Gewohnheiten im Wizard", "ახალი ჩვევებისთვის", "用于新建习惯的默认值", "Applied to newly created habits", "Pour les nouvelles habitudes"),
                                checked = carryOver,
                                onCheckedChange = { carryOver = it },
                                accentColor = effectiveAccent,
                                palette = palette,
                                testTag = "custom_preset_carry_over_switch"
                            )
                            HorizontalDivider(color = palette.borderSubtle)
                            CustomConfigSwitchRow(
                                title = tr(language, "Standard-Challenge beim Erstellen", "სტანდარტული Challenge შექმნისას", "新建时默认开启 30 天挑战", "Default Challenge when creating", "Défi activé par défaut"),
                                subtitle = tr(language, "Wählt 30-Tage-Challenge mit Zielquote vor", "თავიდანვე ირჩევს 30-დღიან Challenge-ს", "创建习惯时默认开启 30 天成功率挑战", "Pre-selects 30-day success-rate challenge", "Pré-sélectionne un défi de 30 jours"),
                                checked = defaultChallengeMode,
                                onCheckedChange = { defaultChallengeMode = it },
                                accentColor = effectiveAccent,
                                palette = palette,
                                testTag = "custom_preset_challenge_mode_switch"
                            )
                            HorizontalDivider(color = palette.borderSubtle)
                            CustomConfigSwitchRow(
                                title = tr(language, "Fallback / Minimalziel vorschlagen", "მინიმალური ვერსიის შეთავაზება", "推荐保底目标", "Suggest Minimal Viable goal", "Suggérer l'objectif minimal"),
                                subtitle = tr(language, "Hebt die Notfall-Regel im Wizard hervor", "გამოყოფს მინ. ვერსიას", "在向导中突出保底版本提示", "Highlights fallback rule in wizard", "Met en avant le repli"),
                                checked = minimalPrompt,
                                onCheckedChange = { minimalPrompt = it },
                                accentColor = effectiveAccent,
                                palette = palette,
                                testTag = "custom_preset_minimal_switch"
                            )
                            HorizontalDivider(color = palette.borderSubtle)
                            CustomConfigSwitchRow(
                                title = tr(language, "„Warum?“ als Pflichtfeld", "„რატომ“ სავალდებულოა", "必填“为什么”", "Require 'Why' when creating", "« Pourquoi » obligatoire"),
                                subtitle = tr(language, "Beim Erstellen neuer Gewohnheiten", "ახალი ჩვევის შექმნისას", "新建习惯时必须填写动机", "Required when adding new habits", "Requis lors de la création"),
                                checked = requireWhy,
                                onCheckedChange = { requireWhy = it },
                                accentColor = effectiveAccent,
                                palette = palette,
                                testTag = "custom_preset_why_switch"
                            )
                        }
                    }

                    // Active habits warning threshold
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = tr(
                                language,
                                "Überlastungs-Warnung ab X Gewohnheiten",
                                "გაფრთხილება X ჩვევიდან",
                                "活跃习惯数量警告阈值",
                                "Overload warning at X active habits",
                                "Avertissement à partir de X habitudes"
                            ),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        val thresholds = FrequencyDisciplinePreferences.TOO_MANY_THRESHOLD_PRESETS
                        AppSegmentedButton(
                            options = thresholds.map { "$it" },
                            selectedIndex = thresholds.indexOf(tooManyThreshold).let { if (it < 0) 2 else it },
                            onOptionSelected = { tooManyThreshold = thresholds[it] },
                            accentColor = accentColor,
                            testTagPrefix = "custom_preset_too_many_threshold"
                        )
                    }

                    // Target success rate
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = tr(language, "Standard-Challenge- & Story-Zielquote", "მიზნის %", "默认挑战与故事目标成功率", "Default challenge & Story rate", "Objectif défi & Histoire"),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        val rates = FrequencyDisciplinePreferences.CHALLENGE_RATE_PRESETS
                        AppSegmentedButton(
                            options = rates.map { "$it%" },
                            selectedIndex = rates.indexOf(challengeRate).let { if (it < 0) 1 else it },
                            onOptionSelected = { challengeRate = rates[it] },
                            accentColor = accentColor,
                            testTagPrefix = "custom_preset_rate"
                        )
                    }
                }

                FrequencyDialogButtons(
                    dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                    confirmText = tr(language, "Übernehmen", "შენახვა", "应用", "Apply", "Appliquer"),
                    onDismiss = onDismiss,
                    onConfirm = {
                        onSave(
                            customName,
                            previewDays,
                            carryOver,
                            if (isUnlimitedPauses) PauseMode.FREE else PauseMode.EARNED,
                            pauseDaysPerCredit,
                            pauseMaxCredits,
                            minimalPrompt,
                            challengeRate,
                            requireWhy,
                            tooManyThreshold,
                            defaultChallengeMode
                        )
                    },
                    accentColor = accentColor
                )
            }
        }
    }
}

@Composable
private fun CustomConfigSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color,
    palette: FrequencyPalette,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = palette.mutedMeta
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = frequencySwitchColors(accentColor),
            modifier = Modifier.testTag(testTag)
        )
    }
}
