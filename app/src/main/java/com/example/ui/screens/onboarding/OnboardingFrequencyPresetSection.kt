package com.example.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FrequencyPreset
import com.example.data.PauseMode
import com.example.tr
import com.example.ui.HabitsViewModel
import com.example.ui.applyCustomFrequencySettings
import com.example.ui.applyFrequencyPreset
import com.example.ui.components.AutoResizeText
import com.example.ui.components.CustomPresetConfigDialog
import com.example.ui.components.InfoIconButton
import com.example.ui.dialogs.ExplanationDialog
import com.example.ui.selectCustomPreset
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.sin

private data class PresetVisualMeta(
    val title: String,
    val tagline: String,
    val icon: ImageVector,
    val waveCycles: Float,
    val waveAmplitudeRatio: Float,
    val secondaryOvertone: Float
)

@Composable
internal fun OnboardingFrequencyPresetSection(
    language: String,
    accentColor: Color,
    viewModel: HabitsViewModel
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = if (isEInk) palette.accentLuminous else accentColor
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White

    val settings by viewModel.disciplineSettings.collectAsStateWithLifecycle()
    val resolvedPreset = settings.resolvedPreset
    var showCustomDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }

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
        "Presets legen deinen Start-Rhythmus fest — du kannst jeden Wert später in den Einstellungen anpassen:\n\n• Harmonic (sanft): 14 Tage Nachholfenster, unbegrenzte Pausen (∞), Roll-over standardmäßig an, 75% Zielquote, Fokus-Hinweis ab 6 Habits.\n• Focused (ausgewogen): 7 Tage Nachholfenster, 5 Perfect Days = 1 Pause (max. 3), Roll-over aus, 85% Zielquote, Fokus-Hinweis ab 5 Habits.\n• Locked-In (strikt): 1 Tag (sofort), 7 Perfect Days = 1 Pause (max. 3), Roll-over aus, 30-Tage-Challenge als Standard, 95% Zielquote, „Warum?“ Pflichtfeld, Fokus-Hinweis ab 3 Habits.\n• Custom: Stelle alle Regeln frei nach deinem Alltag zusammen.",
        "პრესეტები განსაზღვრავს საწყის რიტმს — შეცვლა ნებისმიერ დროს შეგიძლიათ პარამეტრებში:\n\n• Harmonic: 14 დღე, უსაზღვრო პაუზები, 75% მიზანი.\n• Focused: 7 დღე, 5=1 პაუზები, 85% მიზანი.\n• Locked-In: 1 დღე, 7=1 პაუზები, 95% მიზანი.\n• Custom: სრულად მორგებული წესები.",
        "预设决定你的起始节奏，之后随时可在设置中微调：\n\n• Harmonic（柔和）：14天补录，无限暂停（∞），默认开启顺延，75%目标率，6个习惯提示。\n• Focused（均衡）：7天补录，5=1暂停（最多3），顺延关闭，85%目标率，5个习惯提示。\n• Locked-In（严格）：1天即时结算，7=1暂停（最多3），默认开启30天挑战，95%目标率，必填“为什么”，3个习惯提示。\n• Custom：按你的习惯自由定制全部规则。",
        "Presets set your starting rhythm — you can adjust every setting anytime later:\n\n• Harmonic (gentle): 14-day catch-up window, unlimited pauses (∞), roll-over on, 75% target rate, focus reminder at 6 habits.\n• Focused (balanced): 7-day window, 5 Perfect Days = 1 pause (max 3), roll-over off, 85% target rate, focus reminder at 5 habits.\n• Locked-In (strict): 1-day strict window, 7 Perfect Days = 1 pause (max 3), roll-over off, 30-day Challenge default, 95% target rate, 'Why' required, focus reminder at 3 habits.\n• Custom: Configure every rule freely to fit your routine.",
        "Les préréglages définissent votre rythme de départ et restent modifiables à tout moment :\n\n• Harmonic : 14 jours, pauses illimitées (∞), 75%.\n• Focused : 7 jours, 5=1 pauses (max 3), 85%.\n• Locked-In : 1 jour, 7=1 pauses (max 3), 95%.\n• Custom : entièrement personnalisable."
    )

    val activeMeta = when (resolvedPreset) {
        FrequencyPreset.HARMONIC -> PresetVisualMeta(
            title = "Harmonic",
            tagline = tr(language, "Sanft & druckfrei", "მსუბუქი და მშვიდი", "柔和无压", "Gentle & calm", "Doux & serein"),
            icon = Icons.Default.Waves,
            waveCycles = 1.55f,
            waveAmplitudeRatio = 0.28f,
            secondaryOvertone = 0.08f
        )
        FrequencyPreset.FOCUSED -> PresetVisualMeta(
            title = "Focused",
            tagline = tr(language, "Strukturiert & fair", "დაბალანსებული", "均衡稳步", "Balanced & steady", "Équilibré"),
            icon = Icons.Default.CenterFocusStrong,
            waveCycles = 2.65f,
            waveAmplitudeRatio = 0.34f,
            secondaryOvertone = 0.22f
        )
        FrequencyPreset.LOCKED_IN -> PresetVisualMeta(
            title = "Locked-In",
            tagline = tr(language, "Strikt & präzise", "მკაცრი და ზუსტი", "严格自律", "Strict & sharp", "Strict & précis"),
            icon = Icons.Default.Lock,
            waveCycles = 4.15f,
            waveAmplitudeRatio = 0.42f,
            secondaryOvertone = 0.34f
        )
        FrequencyPreset.CUSTOM -> PresetVisualMeta(
            title = settings.customPresetName.trim().ifBlank { "Custom" },
            tagline = tr(language, "Eigene Regeln", "მორგებული", "自由定制", "Your own rules", "Sur mesure"),
            icon = Icons.Default.Tune,
            waveCycles = 2.25f,
            waveAmplitudeRatio = 0.32f,
            secondaryOvertone = 0.26f
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr(
                        language,
                        "Wähle deine Frequency",
                        "აირჩიე შენი Frequency",
                        "选择你的频率预设",
                        "Choose Your Frequency",
                        "Choisissez votre Frequency"
                    ),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tr(
                        language,
                        "Jederzeit später in den Einstellungen änderbar",
                        "შეცვლა ნებისმიერ დროს შეგიძლიათ",
                        "之后随时可在设置中更改",
                        "Adjustable anytime later in Settings",
                        "Modifiable à tout moment dans les paramètres"
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = palette.mutedMeta,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            InfoIconButton(
                title = infoTitle,
                explanation = infoExplanation,
                onClick = { _, _ -> showInfoDialog = true },
                accentColor = accentColor,
                modifier = Modifier.testTag("onboarding_frequency_info_icon")
            )
        }

        // Sleek 4-Stop Horizontal Frequency Selector Dock
        Surface(
            shape = FrequencyShapes.CardShape,
            color = if (isEInk) palette.cardBg else palette.elevatedBg,
            border = BorderStroke(if (isEInk) 1.5.dp else 1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FrequencyPreset.selectablePresets.forEach { preset ->
                    val isSelected = resolvedPreset == preset
                    val (label, icon) = when (preset) {
                        FrequencyPreset.HARMONIC -> "Harmonic" to Icons.Default.Waves
                        FrequencyPreset.FOCUSED -> "Focused" to Icons.Default.CenterFocusStrong
                        FrequencyPreset.LOCKED_IN -> "Locked-In" to Icons.Default.Lock
                        FrequencyPreset.CUSTOM -> settings.customPresetName.trim().ifBlank { "Custom" } to Icons.Default.Tune
                    }

                    Surface(
                        shape = FrequencyShapes.ControlShape,
                        color = when {
                            isSelected && isEInk -> effectiveAccent
                            isSelected -> accentColor.copy(alpha = 0.19f)
                            else -> Color.Transparent
                        },
                        border = if (isSelected && !isEInk) {
                            BorderStroke(1.2.dp, effectiveAccent.copy(alpha = 0.65f))
                        } else null,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                            .clip(FrequencyShapes.ControlShape)
                            .clickable {
                                if (preset == FrequencyPreset.CUSTOM) {
                                    viewModel.selectCustomPreset()
                                    showCustomDialog = true
                                } else {
                                    viewModel.applyFrequencyPreset(preset)
                                }
                            }
                            .testTag("onboarding_preset_${preset.id.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = when {
                                    isSelected && isEInk -> onAccent
                                    isSelected -> palette.accentLuminous
                                    else -> palette.mutedMeta
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            AutoResizeText(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FrequencyDisplayFontFamily
                                ),
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = when {
                                    isSelected && isEInk -> onAccent
                                    isSelected -> TextPrimary
                                    else -> palette.mutedMeta
                                },
                                textAlign = TextAlign.Center,
                                maxFontSize = 11.5.sp,
                                minFontSize = 9.sp,
                                maxLines = 1,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // Living Frequency Wave + 2x2 Compact Stat Grid Card
        val windowValue = if (settings.pendingWindowDays == 1) {
            tr(language, "1 Tag", "1 დღე", "1 天", "1 day", "1 jour")
        } else {
            tr(
                language,
                "{n} Tage",
                "{n} დღე",
                "{n} 天",
                "{n} days",
                "{n} jours"
            ).replace("{n}", settings.pendingWindowDays.toString())
        }
        val skipValue = if (settings.pauseMode == PauseMode.EARNED) {
            "${settings.pauseDaysPerCredit}d → 1 (${settings.pauseMaxCredits} max)"
        } else {
            tr(language, "Unbegrenzt (∞)", "უსაზღვრო (∞)", "无限 (∞)", "Unlimited (∞)", "Illimité (∞)")
        }
        val goalValue = "${settings.defaultChallengeSuccessRate}%"
        val limitValue = tr(
            language,
            "ab {n} Habits",
            "{n}-დან",
            "满 {n} 个",
            "at {n} habits",
            "dès {n}"
        ).replace("{n}", settings.tooManyHabitsThreshold.toString())

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.HeroCardShape,
                    accentTint = accentColor,
                    tintStrength = if (isEInk) 0.04f else 0.06f
                )
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Frequency Wave Visualizer Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                ) {
                    FrequencyPresetWaveCanvas(
                        targetCycles = activeMeta.waveCycles,
                        targetAmplitudeRatio = activeMeta.waveAmplitudeRatio,
                        targetOvertone = activeMeta.secondaryOvertone,
                        accentColor = effectiveAccent,
                        isEInk = isEInk,
                        modifier = Modifier.fillMaxSize()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = activeMeta.title,
                                fontFamily = FrequencyDisplayFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = activeMeta.tagline,
                                fontFamily = FrequencySerifFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = effectiveAccent
                            )
                        }
                        Surface(
                            shape = FrequencyShapes.PillShape,
                            color = if (isEInk) palette.cardBg else palette.elevatedBg.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Icon(
                                imageVector = activeMeta.icon,
                                contentDescription = null,
                                tint = effectiveAccent,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(18.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = if (isEInk) palette.border else palette.borderSubtle)

                // Clean 2x2 Scannable Metric Tiles (avoid IntrinsicSize with AutoResizeText/SubcomposeLayout)
                val renderGrid = @Composable {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PresetStatCell(
                                value = windowValue,
                                label = tr(language, "Nachholfenster", "ფანჯარა", "补录窗口", "Catch-up window", "Rattrapage"),
                                palette = palette,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(if (isEInk) palette.border else palette.borderSubtle)
                            )
                            PresetStatCell(
                                value = skipValue,
                                label = tr(language, "Pausen-Gutscheine", "პაუზა", "暂停额度", "Pause credits", "Crédits pause"),
                                palette = palette,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                        HorizontalDivider(color = if (isEInk) palette.border else palette.borderSubtle)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PresetStatCell(
                                value = goalValue,
                                label = tr(language, "Zielquote", "მიზანი", "目标率", "Target rate", "Taux cible"),
                                palette = palette,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(if (isEInk) palette.border else palette.borderSubtle)
                            )
                            PresetStatCell(
                                value = limitValue,
                                label = tr(language, "Fokus-Hinweis", "ლიმიტი", "过载提示", "Focus reminder", "Rappel focus"),
                                palette = palette,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }

                if (isEInk) {
                    renderGrid()
                } else {
                    AnimatedContent(
                        targetState = listOf(windowValue, skipValue, goalValue, limitValue),
                        transitionSpec = {
                            fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                        },
                        label = "preset_metrics_transition"
                    ) { _ ->
                        renderGrid()
                    }
                }

                if (resolvedPreset == FrequencyPreset.CUSTOM) {
                    HorizontalDivider(color = if (isEInk) palette.border else palette.borderSubtle)
                    Box(modifier = Modifier.padding(12.dp)) {
                        FrequencySecondaryButton(
                            text = tr(
                                language,
                                "Custom-Werte & Namen anpassen",
                                "Custom პარამეტრების შეცვლა",
                                "编辑自定义规则与名称",
                                "Customize rules & name",
                                "Personnaliser règles et nom"
                            ),
                            onClick = { showCustomDialog = true },
                            accentColor = accentColor,
                            iconVector = Icons.Default.Tune,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "onboarding_custom_configure_btn"
                        )
                    }
                }
            }
        }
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

    if (showCustomDialog) {
        CustomPresetConfigDialog(
            initialSettings = settings,
            language = language,
            accentColor = accentColor,
            onDismiss = { showCustomDialog = false },
            onSave = { name, windowDays, carryOver, pauseMode, daysPerCredit, maxCredits, minimalPrompt, challengeRate, requireWhy, tooManyThreshold, defaultChallengeMode ->
                viewModel.applyCustomFrequencySettings(
                    customName = name,
                    pendingWindowDays = windowDays,
                    defaultCarryOverEnabled = carryOver,
                    pauseMode = pauseMode,
                    pauseDaysPerCredit = daysPerCredit,
                    pauseMaxCredits = maxCredits,
                    minimalViablePromptEnabled = minimalPrompt,
                    defaultChallengeSuccessRate = challengeRate,
                    requireWhyOnCreate = requireWhy,
                    tooManyHabitsThreshold = tooManyThreshold,
                    defaultChallengeModeEnabled = defaultChallengeMode
                )
                showCustomDialog = false
            }
        )
    }
}

@Composable
private fun FrequencyPresetWaveCanvas(
    targetCycles: Float,
    targetAmplitudeRatio: Float,
    targetOvertone: Float,
    accentColor: Color,
    isEInk: Boolean,
    modifier: Modifier = Modifier
) {
    val cycles by animateFloatAsState(
        targetValue = targetCycles,
        animationSpec = if (isEInk) tween(0) else tween(480, easing = FastOutSlowInEasing),
        label = "preset_wave_cycles"
    )
    val ampRatio by animateFloatAsState(
        targetValue = targetAmplitudeRatio,
        animationSpec = if (isEInk) tween(0) else tween(480, easing = FastOutSlowInEasing),
        label = "preset_wave_amp"
    )
    val overtone by animateFloatAsState(
        targetValue = targetOvertone,
        animationSpec = if (isEInk) tween(0) else tween(480, easing = FastOutSlowInEasing),
        label = "preset_wave_overtone"
    )

    val phase = if (!isEInk) {
        val infiniteTransition = rememberInfiniteTransition(label = "preset_wave_flow")
        val p by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "preset_wave_phase"
        )
        p
    } else 0.6f

    Canvas(modifier = modifier) {
        val midY = size.height * 0.56f
        val amp = size.height * ampRatio
        val step = (size.width / 72f).coerceAtLeast(4f)
        val primaryPath = Path()
        val secondaryPath = Path()

        var x = 0f
        while (x <= size.width + step) {
            val normX = (x / size.width).coerceIn(0f, 1f)
            val edgeFade = sin(normX * PI).toFloat()
            val rightBias = (0.35f + 0.65f * normX).coerceIn(0f, 1f)
            val wave1 = sin(normX * cycles * 2.0 * PI + phase).toFloat()
            val wave2 = sin(normX * cycles * 4.0 * PI - phase * 1.4f).toFloat() * overtone
            val yPrimary = midY + (wave1 + wave2) * amp * edgeFade * rightBias
            val ySecondary = midY + sin(normX * cycles * 1.5 * PI - phase * 0.7f).toFloat() * amp * 0.6f * edgeFade * rightBias
            if (x == 0f) {
                primaryPath.moveTo(x, yPrimary)
                secondaryPath.moveTo(x, ySecondary)
            } else {
                primaryPath.lineTo(x, yPrimary)
                secondaryPath.lineTo(x, ySecondary)
            }
            x += step
        }

        val strokeAlpha = if (isEInk) 0.22f else 0.28f
        drawPath(
            path = secondaryPath,
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    accentColor.copy(alpha = strokeAlpha * 0.55f),
                    accentColor.copy(alpha = strokeAlpha * 0.35f)
                )
            ),
            style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = primaryPath,
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    accentColor.copy(alpha = strokeAlpha),
                    accentColor.copy(alpha = strokeAlpha * 0.85f)
                )
            ),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun PresetStatCell(
    value: String,
    label: String,
    palette: FrequencyPalette,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        AutoResizeText(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FrequencyDisplayFontFamily
            ),
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Start,
            maxFontSize = 14.sp,
            minFontSize = 11.sp,
            maxLines = 1,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = label,
            fontFamily = FrequencyBodyFontFamily,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = palette.mutedMeta,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
