package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PauseCircleOutline
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FrequencyDisciplinePreferences
import com.example.data.FrequencyPreset
import com.example.data.PauseMode
import com.example.tr
import com.example.ui.*
import com.example.ui.components.AppSegmentedButton
import com.example.ui.components.AppTextField
import com.example.ui.components.InfoIconButton
import com.example.ui.dialogs.ExplanationDialog
import com.example.ui.theme.*

@Composable
internal fun PresetBreakConfirmDialog(
    currentPresetName: String,
    settingLabel: String,
    language: String,
    accentColor: Color,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("preset_break_confirm_dialog")
        ) { palette ->
            val warnTint = if (palette.isEInk) TextPrimary else HabitOrange
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WarningAmber,
                        contentDescription = null,
                        tint = warnTint,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = tr(
                            language,
                            "Preset wird verlassen",
                            "პრესეტი იცვლება",
                            "预设将被切换",
                            "Leaving Preset",
                            "Sortie du préréglage"
                        ),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = tr(
                        language,
                        "Wenn du „$settingLabel“ manuell änderst, bricht dein aktuelles Preset „$currentPresetName“ zusammen und wechselt auf dein eigenes Custom-Preset.\n\nDu kannst ihm danach einen eigenen Namen geben.",
                        "„$settingLabel“-ის შეცვლით „$currentPresetName“ პრესეტი გადაერთვება Custom რეჟიმზე.",
                        "手动修改「$settingLabel」后，当前「$currentPresetName」预设将切换为自定义（Custom）模式。\n\n你之后可以为其设置自定义名称。",
                        "Changing \"$settingLabel\" manually breaks your current \"$currentPresetName\" preset and switches to Custom.\n\nYou can give your Custom preset its own name right after.",
                        "Modifier « $settingLabel » quitte le préréglage « $currentPresetName » pour passer en mode Personnalisé (Custom)."
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = FrequencyShapes.ControlShape,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("preset_break_cancel_btn")
                    ) {
                        Text(
                            text = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = onConfirm,
                        shape = FrequencyShapes.ControlShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (palette.isEInk) Color.Black else accentColor,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("preset_break_confirm_btn")
                    ) {
                        Text(
                            text = tr(language, "Zu Custom", "Custom-ზე", "切换为自定义", "Use Custom", "Vers Custom"),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BehaviorFrequencyPresetCard(
    language: String,
    accentColor: Color = PrimaryViolet,
    viewModel: HabitsViewModel
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = if (isEInk) palette.accentLuminous else accentColor
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val iconTint = palette.accentLuminous
    val focusManager = LocalFocusManager.current

    val settings by viewModel.disciplineSettings.collectAsStateWithLifecycle()
    val allHabits by viewModel.allHabits.collectAsStateWithLifecycle()
    val activeHabitsCount = remember(allHabits) { allHabits.count { !it.isArchived } }
    val resolved = settings.resolvedPreset
    var showInfoDialog by remember { mutableStateOf(false) }
    var showApplyScopeDialog by remember { mutableStateOf(false) }
    var pendingPresetBreak by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }

    var customNameDraft by remember(settings.customPresetName) { mutableStateOf(settings.customPresetName) }

    fun guardPresetChange(settingLabel: String, action: () -> Unit) {
        if (resolved != FrequencyPreset.CUSTOM) {
            pendingPresetBreak = settingLabel to action
        } else {
            action()
        }
    }

    val infoTitle = tr(
        language,
        "Frequency-Presets",
        "Frequency პრესეტები",
        "频率预设",
        "Frequency Presets",
        "Préréglages Frequency"
    )
    val infoExplanation = tr(
        language,
        "Presets setzen globale Regeln & Wizard-Vorgaben auf einmal:\n\n• Harmonic (sanft): 14 Tage Fenster, Roll-over an, ∞ Pausen, Minimalziel empfohlen, 75% Quote, „Warum“ optional, Limit ab 6 Habits.\n• Focused (ausgewogen): 7 Tage Fenster, Roll-over aus, 5=1 Pausen (max. 3), Minimalziel empfohlen, 85% Quote, Limit ab 5 Habits.\n• Locked-In (strikt): 1 Tag (sofort), Roll-over aus, 7=1 Pausen (max. 3), 30-Tage-Challenge als Standard, 95% Quote, „Warum“ Pflichtfeld, Limit ab 3 Habits.\n• Custom: Alles frei konfigurierbar inkl. eigenem Namen — deine Custom-Werte bleiben gespeichert, auch wenn du kurz auf ein anderes Preset wechselst.\n\nSofort global aktiv:\nNachholfenster, Pause-Gutscheine, Pflicht-„Warum?“, Minimalziel-Hinweis & Gewohnheiten-Limit.\n\nVorgaben für neue Gewohnheiten:\nRoll-over, Standard-Challenge & Zielquote (beim Preset-Wechsel optional auch auf bestehende Gewohnheiten übertragbar).",
        "პრესეტები აყენებს გლობალურ წესებს და ახალი ჩვევების საწყის მნიშვნელობებს. Custom რეჟიმი ინახავს შენს კონფიგურაციას.",
        "预设可一次性配置全局规则与新建默认值：\n\n• Harmonic：14天补录，顺延开启，无限暂停（∞），75% 目标，上限提醒 6 个。\n• Focused：7天补录，顺延关闭，5=1 奖励暂停（最多3），85% 目标，上限提醒 5 个。\n• Locked-In：1天严格窗口，顺延关闭，7=1 奖励暂停（最多3），默认开启 30 天挑战，95% 目标，“为什么”必填，上限提醒 3 个。\n• Custom：支持完全自定义并独立保存方案。\n\n立即全局生效：补录窗口、暂停额度、必填“为什么”、保底提示与过载阈值。\n新建默认项：顺延、30天挑战、目标成功率（切换预设时可选择同步到现有习惯）。",
        "Presets configure global rules & creation defaults together:\n\n• Harmonic: 14-day window, roll-over on, unlimited pauses (∞), fallback highlighted, 75% rate, 'Why' optional, overload limit 6.\n• Focused: 7-day window, roll-over off, 5=1 earned pauses (max 3), fallback highlighted, 85% rate, overload limit 5.\n• Locked-In: 1-day strict window, roll-over off, 7=1 earned pauses (max 3), 30-day Challenge default, 95% rate, 'Why' required, overload limit 3.\n• Custom: Fully customizable with your own name — your saved Custom rules are preserved when switching presets.\n\nImmediate global rules:\nCatch-up window, pause credits, required 'Why', fallback highlight & habit limit.\n\nNew-habit defaults:\nRoll-over, Challenge mode & target rate (optionally applicable to existing active habits when switching).",
        "Les préréglages définissent règles globales et valeurs par défaut. Vos réglages Custom restent sauvegardés même si vous testez un autre préréglage."
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = infoTitle,
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (resolved == FrequencyPreset.CUSTOM) {
                        Surface(
                            shape = FrequencyShapes.ChipShape,
                            color = palette.elevatedBg,
                            border = BorderStroke(
                                width = if (isEInk) 1.25.dp else 1.dp,
                                color = effectiveAccent.copy(alpha = 0.65f)
                            )
                        ) {
                            Text(
                                text = settings.displayPresetName(
                                    tr(language, "Custom", "Custom", "自定义", "Custom", "Custom")
                                ),
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.accentLuminous,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("settings_preset_custom_badge")
                            )
                        }
                    }

                    InfoIconButton(
                        title = infoTitle,
                        explanation = infoExplanation,
                        onClick = { _, _ -> showInfoDialog = true },
                        accentColor = effectiveAccent,
                        modifier = Modifier.testTag("settings_frequency_preset_info_btn")
                    )
                }
            }

            Text(
                text = tr(
                    language,
                    "Wähle dein Grundprofil. Jede Abweichung von einem Preset wechselt nach kurzer Bestätigung auf Custom.",
                    "აირჩიე საბაზისო პროფილი. ცვლილებისას პრესეტი გადავა Custom-ზე.",
                    "选择你的基础模式。偏离预设时会自动提示并切换为 Custom。",
                    "Choose your base profile. Tweaking any setting switches to Custom after confirmation.",
                    "Choisissez votre profil. Toute modification manuelle bascule vers Custom."
                ),
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedMeta
            )

            // 2x2 Preset Grid: Harmonic, Focused, Locked-In, Custom
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val rows = FrequencyPreset.selectablePresets.chunked(2)
                rows.forEach { rowPresets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowPresets.forEach { preset ->
                            val isSelected = resolved == preset
                            val (label, subtitle, icon) = when (preset) {
                                FrequencyPreset.HARMONIC -> Triple(
                                    "Harmonic",
                                    tr(language, "Sanft · ∞ Pausen", "მსუბუქი · ∞", "柔和 · ∞", "Gentle · ∞", "Doux · ∞"),
                                    Icons.Default.Waves
                                )
                                FrequencyPreset.FOCUSED -> Triple(
                                    "Focused",
                                    tr(language, "Balance · 5=1", "ბალანსი · 5=1", "均衡 · 5=1", "Balanced · 5=1", "Équilibré · 5=1"),
                                    Icons.Default.CenterFocusStrong
                                )
                                FrequencyPreset.LOCKED_IN -> Triple(
                                    "Locked-In",
                                    tr(language, "Strikt · 7=1", "მკაცრი · 7=1", "严格 · 7=1", "Strict · 7=1", "Strict · 7=1"),
                                    Icons.Default.Lock
                                )
                                FrequencyPreset.CUSTOM -> Triple(
                                    settings.customPresetName.trim().ifBlank { "Custom" },
                                    tr(language, "Frei anpassbar", "მორგებული", "自由定制", "Fully custom", "Personnalisé"),
                                    Icons.Default.Tune
                                )
                            }
                            Surface(
                                shape = FrequencyShapes.ControlShape,
                                color = when {
                                    isSelected && isEInk -> effectiveAccent
                                    isSelected -> accentColor.copy(alpha = 0.16f)
                                    else -> palette.elevatedBg
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else (if (isEInk) 1.25.dp else 1.dp),
                                    color = if (isSelected) effectiveAccent else palette.border
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 58.dp)
                                    .clickable {
                                            if (preset == FrequencyPreset.CUSTOM) {
                                                if (resolved != FrequencyPreset.CUSTOM) {
                                                    viewModel.selectCustomPreset()
                                                }
                                            } else {
                                                viewModel.applyFrequencyPreset(preset)
                                            }
                                    }
                                    .testTag("settings_preset_${preset.id.lowercase()}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = when {
                                            isSelected && isEInk -> onAccent
                                            isSelected -> palette.accentLuminous
                                            else -> palette.mutedMeta
                                        },
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = label,
                                            fontFamily = FrequencyDisplayFontFamily,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected && isEInk) onAccent else TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = subtitle,
                                            fontFamily = FrequencyBodyFontFamily,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                            color = if (isSelected && isEInk) onAccent.copy(alpha = 0.85f) else palette.mutedMeta,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (resolved == FrequencyPreset.CUSTOM) {
                val hasUnsavedName = customNameDraft.trim() != settings.customPresetName.trim()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppTextField(
                        value = customNameDraft,
                        onValueChange = { if (it.length <= 24) customNameDraft = it },
                        labelText = tr(
                            language,
                            "Name für dein Custom-Preset",
                            "Custom პრესეტის სახელი",
                            "自定义模式名称",
                            "Custom preset name",
                            "Nom du préréglage Custom"
                        ),
                        placeholderText = tr(language, "z. B. Mein Flow", "მაგ. ჩემი რეჟიმი", "例如：我的节奏", "e.g. My Flow", "ex. Mon Flow"),
                        singleLine = true,
                        accentColor = accentColor,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                viewModel.setCustomPresetName(customNameDraft)
                                focusManager.clearFocus()
                            }
                        ),
                        modifier = Modifier.weight(1f),
                        testTag = "settings_custom_preset_name_input"
                    )
                    FilledTonalIconButton(
                        onClick = {
                            viewModel.setCustomPresetName(customNameDraft)
                            focusManager.clearFocus()
                        },
                        enabled = hasUnsavedName,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (hasUnsavedName) effectiveAccent else palette.elevatedBg,
                            contentColor = if (hasUnsavedName) onAccent else palette.mutedMeta
                        ),
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("settings_custom_preset_name_save_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = tr(language, "Namen speichern", "შენახვა", "保存名称", "Save name", "Enregistrer le nom")
                        )
                    }
                }

            }

            if (activeHabitsCount > 0) {
                TextButton(
                    onClick = { showApplyScopeDialog = true },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                    modifier = Modifier
                        .align(Alignment.Start)
                        .heightIn(min = 48.dp)
                        .testTag("settings_apply_preset_existing_link")
                ) {
                    Text(
                        text = tr(
                            language,
                            "Auch auf bestehende anwenden ($activeHabitsCount)…",
                            "არსებულ ჩვევებზეც გადატანა ($activeHabitsCount)…",
                            "同步到现有习惯（$activeHabitsCount）…",
                            "Also apply to existing habits ($activeHabitsCount)…",
                            "Appliquer aussi aux habitudes existantes ($activeHabitsCount)…"
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = if (isEInk) TextPrimary else palette.accentLuminous
                    )
                }
            }

            HorizontalDivider(color = palette.borderSubtle)

            val rollOverLabel = tr(language, "Roll-over standardmäßig an", "გადატანა ნაგულისხმევად", "新建习惯默认开启顺延", "Roll-over enabled by default", "Report activé par défaut")
            DisciplineToggleRow(
                title = rollOverLabel,
                subtitle = tr(language, "Gilt für neue Gewohnheiten im Wizard", "ვრცელდება მხოლოდ ახალ ჩვევებზე", "仅用于新创建的习惯", "Applies to newly created habits", "S'applique aux nouvelles habitudes"),
                checked = settings.defaultCarryOverEnabled,
                onCheckedChange = { newVal ->
                    if (newVal != settings.defaultCarryOverEnabled) {
                        guardPresetChange(rollOverLabel) { viewModel.setDefaultCarryOverEnabled(newVal) }
                    }
                },
                accentColor = accentColor,
                testTag = "settings_default_carry_over_switch"
            )

            val fallbackLabel = tr(language, "Fallback / Minimalziel vorschlagen", "მინიმალური ვერსიის შეთავაზება", "向导推荐保底目标", "Suggest Minimal Viable goal", "Suggérer l'objectif minimal")
            DisciplineToggleRow(
                title = fallbackLabel,
                subtitle = tr(language, "Hebt die Notfall-Regel im Wizard hervor", "გამოყოფს მინ. ვერსიას", "在创建向导中突出提示", "Highlights the fallback rule in the wizard", "Met en avant la règle minimale"),
                checked = settings.minimalViablePromptEnabled,
                onCheckedChange = { newVal ->
                    if (newVal != settings.minimalViablePromptEnabled) {
                        guardPresetChange(fallbackLabel) { viewModel.setMinimalViablePromptEnabled(newVal) }
                    }
                },
                accentColor = accentColor,
                testTag = "settings_minimal_prompt_switch"
            )

            val whyLabel = tr(language, "„Warum?“ als Pflichtfeld", "„რატომ“ სავალდებულოა", "创建时必填“为什么”", "Require 'Why' when creating", "« Pourquoi » obligatoire")
            DisciplineToggleRow(
                title = whyLabel,
                subtitle = tr(language, "Muss beim Erstellen neuer Gewohnheiten ausgefüllt werden", "ახალი ჩვევის შექმნისას", "新建习惯时必须填写动机", "Must be filled in when creating new habits", "Requis lors de la création d'une habitude"),
                checked = settings.requireWhyOnCreate,
                onCheckedChange = { newVal ->
                    if (newVal != settings.requireWhyOnCreate) {
                        guardPresetChange(whyLabel) { viewModel.setRequireWhyOnCreate(newVal) }
                    }
                },
                accentColor = accentColor,
                testTag = "settings_require_why_switch"
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val rateLabel = tr(language, "Standard-Challenge- & Story-Zielquote", "სტანდარტული მიზნის %", "默认挑战与故事模式目标成功率", "Default challenge & Story rate", "Taux de défi & Histoire")
                Text(
                    text = rateLabel,
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                val rates = FrequencyDisciplinePreferences.CHALLENGE_RATE_PRESETS
                val selectedIdx = rates.indexOf(settings.defaultChallengeSuccessRate)
                AppSegmentedButton(
                    options = rates.map { "$it%" },
                    selectedIndex = selectedIdx,
                    onOptionSelected = { idx ->
                        val targetRate = rates[idx]
                        if (targetRate != settings.defaultChallengeSuccessRate) {
                            guardPresetChange(rateLabel) { viewModel.setDefaultChallengeSuccessRate(targetRate) }
                        }
                    },
                    accentColor = accentColor,
                    testTagPrefix = "settings_challenge_rate"
                )
            }

            val challengeModeLabel = tr(
                language,
                "Standard-Challenge beim Erstellen",
                "სტანდარტული Challenge შექმნისას",
                "新建习惯默认开启 30 天挑战",
                "Default Challenge when creating",
                "Défi par défaut à la création"
            )
            DisciplineToggleRow(
                title = challengeModeLabel,
                subtitle = tr(
                    language,
                    "Wählt 30-Tage-Challenge mit Zielquote für neue Gewohnheiten vor",
                    "ახალი ჩვევისთვის თავიდანვე ირჩევს Challenge რეჟიმს",
                    "新建习惯时预选 30 天成功率挑战",
                    "Pre-selects 30-day success-rate challenge on new habits",
                    "Pré-sélectionne un défi de 30 jours pour les nouvelles habitudes"
                ),
                checked = settings.defaultChallengeModeEnabled,
                onCheckedChange = { newVal ->
                    if (newVal != settings.defaultChallengeModeEnabled) {
                        guardPresetChange(challengeModeLabel) { viewModel.setDefaultChallengeModeEnabled(newVal) }
                    }
                },
                accentColor = accentColor,
                testTag = "settings_default_challenge_mode_switch"
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val thresholdLabel = tr(
                    language,
                    "Überlastungs-Warnung ab X Gewohnheiten",
                    "გაფრთხილება X ჩვევიდან",
                    "活跃习惯数量警告阈值",
                    "Overload warning at X active habits",
                    "Avertissement dès X habitudes actives"
                )
                Text(
                    text = thresholdLabel,
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                val thresholds = FrequencyDisciplinePreferences.TOO_MANY_THRESHOLD_PRESETS
                val selectedThresholdIdx = thresholds.indexOf(settings.tooManyHabitsThreshold)
                AppSegmentedButton(
                    options = thresholds.map { "$it" },
                    selectedIndex = selectedThresholdIdx,
                    onOptionSelected = { idx ->
                        val targetThreshold = thresholds[idx]
                        if (targetThreshold != settings.tooManyHabitsThreshold) {
                            guardPresetChange(thresholdLabel) { viewModel.setTooManyHabitsThreshold(targetThreshold) }
                        }
                    },
                    accentColor = accentColor,
                    testTagPrefix = "settings_too_many_threshold"
                )
            }
        }
    }

    pendingPresetBreak?.let { (settingLabel, action) ->
        PresetBreakConfirmDialog(
            currentPresetName = settings.displayPresetName(),
            settingLabel = settingLabel,
            language = language,
            accentColor = accentColor,
            onDismiss = { pendingPresetBreak = null },
            onConfirm = {
                pendingPresetBreak = null
                action()
            }
        )
    }

    if (showApplyScopeDialog) {
        ApplyPresetScopeDialog(
            presetName = settings.displayPresetName(),
            activeHabitsCount = activeHabitsCount,
            defaultCarryOverEnabled = settings.defaultCarryOverEnabled,
            defaultChallengeModeEnabled = settings.defaultChallengeModeEnabled,
            defaultChallengeSuccessRate = settings.defaultChallengeSuccessRate,
            language = language,
            accentColor = accentColor,
            onDismiss = { showApplyScopeDialog = false },
            onApplyToExisting = { applyCarryOver, applyChallengeMode, applyChallengeRate ->
                viewModel.applyFrequencyDefaultsToExistingHabits(
                    applyCarryOver = applyCarryOver,
                    applyChallengeRate = applyChallengeRate,
                    applyChallengeMode = applyChallengeMode
                )
                showApplyScopeDialog = false
            }
        )
    }

    if (showInfoDialog) {
        ExplanationDialog(
            title = infoTitle,
            explanation = infoExplanation,
            language = language,
            accentColor = accentColor,
            onDismiss = { showInfoDialog = false }
        )
    }
}

@Composable
private fun ApplyPresetScopeDialog(
    presetName: String,
    activeHabitsCount: Int,
    defaultCarryOverEnabled: Boolean,
    defaultChallengeModeEnabled: Boolean,
    defaultChallengeSuccessRate: Int,
    language: String,
    accentColor: Color,
    onDismiss: () -> Unit,
    onApplyToExisting: (
        applyCarryOver: Boolean,
        applyChallengeMode: Boolean,
        applyChallengeRate: Boolean
    ) -> Unit
) {
    var applyCarryOver by remember(presetName) { mutableStateOf(false) }
    var applyChallengeMode by remember(presetName) { mutableStateOf(false) }
    var applyChallengeRate by remember(presetName) { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("apply_preset_scope_dialog")
        ) { palette ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = tr(
                        language,
                        "Vorgaben auf $activeHabitsCount bestehende Gewohnheiten anwenden?",
                        "გავავრცელოთ პარამეტრები არსებულ $activeHabitsCount ჩვევაზე?",
                        "是否将「$presetName」规则同步到现有 $activeHabitsCount 个习惯？",
                        "Apply '$presetName' defaults to $activeHabitsCount active habits?",
                        "Appliquer « $presetName » aux $activeHabitsCount habitudes actives ?"
                    ),
                    fontFamily = FrequencyDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )

                Text(
                    text = tr(
                        language,
                        "Globale Regeln (Fenster, Pausen, Limit) sind bereits aktiv. Wähle, welche Wizard-Vorgaben auch bestehende Gewohnheiten übernehmen sollen:",
                        "გლობალური წესები უკვე მოქმედებს. აირჩიე, რა გადავიდეს არსებულ ჩვევებზე:",
                        "全局规则（窗口期、暂停额度、限制）已立即生效。你也可以选择将以下默认值更新到现有习惯：",
                        "Global rules (window, pauses, limit) are already active. Choose which defaults to copy to existing habits:",
                        "Les règles globales sont déjà actives. Choisissez quoi appliquer aux habitudes existantes :"
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedMeta
                )

                ScopeCheckboxRow(
                    title = tr(
                        language,
                        "Roll-over: ${if (defaultCarryOverEnabled) "An" else "Aus"}",
                        "გადატანა: ${if (defaultCarryOverEnabled) "ჩართ." else "გამორთ."}",
                        "顺延默认：${if (defaultCarryOverEnabled) "开启" else "关闭"}",
                        "Roll-over: ${if (defaultCarryOverEnabled) "On" else "Off"}",
                        "Report : ${if (defaultCarryOverEnabled) "Activé" else "Désactivé"}"
                    ),
                    checked = applyCarryOver,
                    onCheckedChange = { applyCarryOver = it },
                    palette = palette,
                    testTag = "apply_scope_carry_over"
                )
                ScopeCheckboxRow(
                    title = tr(
                        language,
                        "Zielquote: $defaultChallengeSuccessRate%",
                        "სამიზნე %: $defaultChallengeSuccessRate%",
                        "目标成功率：$defaultChallengeSuccessRate%",
                        "Challenge success rate: $defaultChallengeSuccessRate%",
                        "Taux cible : $defaultChallengeSuccessRate%"
                    ),
                    checked = applyChallengeRate,
                    onCheckedChange = { applyChallengeRate = it },
                    palette = palette,
                    testTag = "apply_scope_challenge_rate"
                )
                ScopeCheckboxRow(
                    title = tr(
                        language,
                        if (defaultChallengeModeEnabled) "Standard-Challenge (30 Tage) aktivieren" else "Als fortlaufende Gewohnheiten führen",
                        if (defaultChallengeModeEnabled) "30-დღიანი Challenge ჩართვა" else "მუდმივ ჩვევებად დაყენება",
                        if (defaultChallengeModeEnabled) "开启 30 天挑战模式" else "设为持续习惯模式",
                        if (defaultChallengeModeEnabled) "Enable 30-day Challenge mode" else "Set as ongoing habits",
                        if (defaultChallengeModeEnabled) "Activer le défi 30 jours" else "Passer en habitudes continues"
                    ),
                    checked = applyChallengeMode,
                    onCheckedChange = { applyChallengeMode = it },
                    palette = palette,
                    testTag = "apply_scope_challenge_mode"
                )

                val anyChecked = applyCarryOver || applyChallengeRate || applyChallengeMode
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = FrequencyShapes.ControlShape,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("apply_preset_only_new_btn")
                    ) {
                        Text(
                            text = tr(language, "Nur für neue", "მხოლოდ ახლისთვის", "仅用于新建", "New only", "Nouvelles seulem."),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = { onApplyToExisting(applyCarryOver, applyChallengeMode, applyChallengeRate) },
                        enabled = anyChecked,
                        shape = FrequencyShapes.ControlShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (palette.isEInk) Color.Black else accentColor,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("apply_preset_existing_btn")
                    ) {
                        Text(
                            text = tr(language, "Übernehmen", "გადატანა", "应用到现有", "Apply", "Appliquer"),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScopeCheckboxRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    palette: FrequencyPalette,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = palette.accent,
                checkmarkColor = Color.White,
                uncheckedColor = palette.mutedMeta
            )
        )
        Text(
            text = title,
            fontFamily = FrequencyBodyFontFamily,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )
    }
}

@Composable
private fun DisciplineToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color,
    testTag: String
) {
    val palette = rememberFrequencyPalette(accentColor)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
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
        val effectiveAccent = if (palette.isEInk) palette.accentLuminous else accentColor
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = frequencySwitchColors(effectiveAccent),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
fun BehaviorPauseSystemCard(
    language: String,
    accentColor: Color = PrimaryViolet,
    viewModel: HabitsViewModel
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val iconTint = palette.accentLuminous
    val creditColor = if (isEInk) Color(0xFFB45309) else HabitOrange

    val settings by viewModel.disciplineSettings.collectAsStateWithLifecycle()
    val resolved = settings.resolvedPreset
    val creditState by viewModel.pauseCreditState.collectAsStateWithLifecycle()
    val isUnlimited = creditState.isUnlimited
    var showInfoDialog by remember { mutableStateOf(false) }
    var pendingPresetBreak by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }

    fun guardPresetChange(settingLabel: String, action: () -> Unit) {
        if (resolved != FrequencyPreset.CUSTOM) {
            pendingPresetBreak = settingLabel to action
        } else {
            action()
        }
    }

    val infoTitle = tr(language, "Pause-Gutscheine", "პაუზის სისტემა", "暂停额度", "Pause Credits", "Crédits de pause")
    val infoExplanation = tr(
        language,
        "• Skip / Pause (⏸): Wenn du dich mal nicht fühlst, pausierst du eine einzelne Gewohnheit. Im verdienten Modus kostet das 1 Gutschein pro pausierter Gewohnheit.\n• Unbegrenzt (∞): Schalte das Limit komplett aus, um jederzeit ohne Gutscheine zu pausieren.\n• Verdient: Für je ${creditState.daysPerCredit} Perfect Days erhältst du 1 Gutschein (max. ${creditState.maxCredits} gespeichert).\n• Krankheitstag (nur im Tagesfortschrittsbalken): Eigener kostenloser Modus für den ganzen Tag (alle täglichen & periodischen Gewohnheiten) — schützt deine Serie und kostet 0 Gutscheine.\n• Mond-Ruhetag: Erscheint nur automatisch bei periodischen Gewohnheiten (z. B. 3×/Woche), sobald das Ziel für den Zeitraum erreicht ist.",
        "• პაუზა: იხარჯება 1 კრედიტი თითო ჩვევაზე.\n• უსაზღვრო (∞): პაუზა ლიმიტის გარეშე.\n• ავადმყოფობის დღე: ყოველთვის უფასოა მთელი დღისთვის.",
        "• 暂停（Skip）：每暂停 1 个习惯消耗 1 次额度。\n• 无限（∞）：关闭次数限制，随时自由暂停。\n• 奖励制：每 ${creditState.daysPerCredit} 个完美日获得 1 次额度（最多存储 ${creditState.maxCredits} 次）。\n• 病假模式（仅限今日进度条）：适用于全天所有习惯（含每日习惯），永远免费，保护连胜。\n• 月亮休息日：仅在周期习惯达成目标后自动显示。",
        "• Skip / Pause (⏸): Costs 1 credit per paused habit when in Earned mode.\n• Unlimited (∞): Toggle unlimited pauses to skip freely without limits.\n• Earned: Every ${creditState.daysPerCredit} Perfect Days grants 1 credit (max ${creditState.maxCredits} banked).\n• Sick Day (day progress bar only): Dedicated free mode for the entire day (daily & periodic habits) — protects streaks with 0 credits.\n• Moon Rest Day: Only applies automatically to periodic habits (e.g. 3×/week) once the period goal is reached.",
        "• Pause (⏸) : coûte 1 crédit par habitude en mode Mérité.\n• Illimité (∞) : désactive la limite.\n• Maladie (barre de progression du jour) : mode gratuit dédié pour toute la journée.\n• Lune : repos automatique (périodiques uniquement)."
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                        imageVector = Icons.Default.PauseCircleOutline,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = infoTitle,
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = FrequencyShapes.ChipShape,
                        color = palette.elevatedBg,
                        border = BorderStroke(if (isEInk) 1.25.dp else 1.dp, creditColor.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = creditState.badgeText,
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = creditColor,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .testTag("settings_pause_credits_count")
                        )
                    }
                    InfoIconButton(
                        title = infoTitle,
                        explanation = infoExplanation,
                        onClick = { _, _ -> showInfoDialog = true },
                        accentColor = accentColor,
                        modifier = Modifier.testTag("settings_pause_mode_info_btn")
                    )
                }
            }

            val unlimitedLabel = tr(
                language,
                "Unbegrenzte Pausen (∞)",
                "უსაზღვრო პაუზები (∞)",
                "无限暂停 (∞)",
                "Unlimited Pauses (∞)",
                "Pauses illimitées (∞)"
            )
            DisciplineToggleRow(
                title = unlimitedLabel,
                subtitle = tr(
                    language,
                    "Hebt das Limit auf und zeigt ∞ statt eines Zählers an",
                    "აჩვენებს ∞ სიმბოლოს",
                    "开启后显示 ∞，可随时自由暂停",
                    "Disables limits and shows ∞ instead of a counter",
                    "Désactive la limite et affiche ∞"
                ),
                checked = isUnlimited,
                onCheckedChange = { enableUnlimited ->
                    val targetMode = if (enableUnlimited) PauseMode.FREE else PauseMode.EARNED
                    if (targetMode != settings.pauseMode) {
                        guardPresetChange(unlimitedLabel) { viewModel.setPauseMode(targetMode) }
                    }
                },
                accentColor = accentColor,
                testTag = "settings_unlimited_pauses_switch"
            )

            if (!isUnlimited) {
                Surface(
                    color = palette.elevatedBg,
                    shape = FrequencyShapes.ControlShape,
                    border = BorderStroke(
                        if (isEInk) 1.25.dp else 1.dp,
                        palette.border
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr(
                                    language,
                                    "Aktuelle Gutscheine",
                                    "ხელმისაწვდომი პაუზები",
                                    "当前可用额度",
                                    "Available Credits",
                                    "Crédits disponibles"
                                ),
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(creditState.maxCredits.coerceAtMost(8)) { index ->
                                    val filled = index < creditState.availableCredits
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (filled) creditColor else palette.border.copy(alpha = 0.55f)
                                            )
                                    )
                                }
                            }
                        }

                        val progressFraction = (creditState.progressDaysInCycle.toFloat() / creditState.daysPerCredit.toFloat())
                            .coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = creditColor,
                            trackColor = palette.borderSubtle
                        )

                        val progressText = if (creditState.availableCredits >= creditState.maxCredits) {
                            tr(
                                language,
                                "Maximum gespeichert (${creditState.maxCredits}/${creditState.maxCredits})",
                                "მაქსიმუმი შენახულია (${creditState.maxCredits}/${creditState.maxCredits})",
                                "已达上限（${creditState.maxCredits}/${creditState.maxCredits}）",
                                "Banked maximum reached (${creditState.maxCredits}/${creditState.maxCredits})",
                                "Maximum atteint (${creditState.maxCredits}/${creditState.maxCredits})"
                            )
                        } else {
                            tr(
                                language,
                                "${creditState.progressDaysInCycle}/${creditState.daysPerCredit} Perfect Days bis zum nächsten Gutschein",
                                "${creditState.progressDaysInCycle}/${creditState.daysPerCredit} Perfect Day შემდეგ კრედიტამდე",
                                "距离下次额度：${creditState.progressDaysInCycle}/${creditState.daysPerCredit} 完美日",
                                "${creditState.progressDaysInCycle}/${creditState.daysPerCredit} Perfect Days until next credit",
                                "${creditState.progressDaysInCycle}/${creditState.daysPerCredit} Perfect Days avant le prochain crédit"
                            )
                        }

                        Text(
                            text = progressText,
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedMeta,
                            fontSize = 12.sp
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val rhythmLabel = tr(
                        language,
                        "Rhythmus (Perfect Days pro Gutschein)",
                        "რიტმი (დღეები 1 კრედიტამდე)",
                        "获取周期（完美日/次）",
                        "Earn rate (Perfect Days per credit)",
                        "Rythme (Perfect Days par crédit)"
                    )
                    Text(
                        text = rhythmLabel,
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    val daysPresets = FrequencyDisciplinePreferences.PAUSE_DAYS_PRESETS
                    AppSegmentedButton(
                        options = daysPresets.map { "${it}d" },
                        selectedIndex = daysPresets.indexOf(settings.pauseDaysPerCredit),
                        onOptionSelected = { idx ->
                            val targetDays = daysPresets[idx]
                            if (targetDays != settings.pauseDaysPerCredit) {
                                guardPresetChange(rhythmLabel) { viewModel.setPauseDaysPerCredit(targetDays) }
                            }
                        },
                        accentColor = accentColor,
                        testTagPrefix = "settings_pause_days"
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val maxLabel = tr(
                        language,
                        "Max. gespeicherte Gutscheine",
                        "მაქს. შენახული კრედიტები",
                        "最大可存储额度",
                        "Max banked credits",
                        "Crédits max stockés"
                    )
                    Text(
                        text = maxLabel,
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    val maxPresets = FrequencyDisciplinePreferences.PAUSE_MAX_PRESETS
                    AppSegmentedButton(
                        options = maxPresets.map { "$it" },
                        selectedIndex = maxPresets.indexOf(settings.pauseMaxCredits),
                        onOptionSelected = { idx ->
                            val targetMax = maxPresets[idx]
                            if (targetMax != settings.pauseMaxCredits) {
                                guardPresetChange(maxLabel) { viewModel.setPauseMaxCredits(targetMax) }
                            }
                        },
                        accentColor = accentColor,
                        testTagPrefix = "settings_pause_max"
                    )
                }
            }

            Surface(
                color = palette.elevatedBg,
                shape = FrequencyShapes.ControlShape,
                border = BorderStroke(if (isEInk) 1.dp else 0.75.dp, palette.borderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = tr(
                        language,
                        "1 Gutschein = 1 Pause/Skip (einzelne Gewohnheit). Der Krankheitstag (nur im Tagesfortschrittsbalken) gilt kostenlos für den ganzen Tag. Der Mond ist nur der automatische Ruhetag bei periodischen Gewohnheiten.",
                        "1 კრედიტი = 1 პაუზა. ავადმყოფობის დღე ყოველთვის უფასოა მთელი დღისთვის.",
                        "1 次额度 = 1 次暂停/跳过（单个习惯）。病假模式（仅限今日进度条）对全天所有习惯免费；月亮仅用于周期习惯达标后的休息日。",
                        "1 credit = 1 pause/skip (single habit). Sick Day (day progress bar only) is always free for the whole day. The moon is only automatic rest on periodic habits.",
                        "1 crédit = 1 pause (habitude unique). Le jour maladie (barre du jour uniquement) est toujours gratuit pour toute la journée. La lune ne concerne que les habitudes périodiques."
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mutedMeta,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
        }
    }

    pendingPresetBreak?.let { (settingLabel, action) ->
        PresetBreakConfirmDialog(
            currentPresetName = settings.displayPresetName(),
            settingLabel = settingLabel,
            language = language,
            accentColor = accentColor,
            onDismiss = { pendingPresetBreak = null },
            onConfirm = {
                pendingPresetBreak = null
                action()
            }
        )
    }

    if (showInfoDialog) {
        ExplanationDialog(
            title = infoTitle,
            explanation = infoExplanation,
            language = language,
            accentColor = accentColor,
            onDismiss = { showInfoDialog = false }
        )
    }
}
