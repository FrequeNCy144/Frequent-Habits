package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tr
import com.example.ui.HabitsViewModel
import com.example.ui.components.AppSegmentedButton
import com.example.ui.resetOnboarding
import com.example.ui.screens.today.HabitSymbolLegendDialog
import com.example.ui.screens.today.MissedDayGuideDialog
import com.example.ui.leaveStoryModePermanently
import com.example.ui.theme.*

fun LazyListScope.behaviorSettingsSection(
    language: String,
    isVibrationEnabled: Boolean,
    isInfoCardsEnabled: Boolean,
    accentColor: Color = PrimaryViolet,
    viewModel: HabitsViewModel
) {
    // 1. Tagesbeginn (Nachteulen-Modus 0..16 Uhr)
    item {
        DayStartSettingsCard(
            language = language,
            accentColor = accentColor,
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 1b. Gleitendes Nachtrage-Zeitfenster (1..30 Tage, Standard 7)
    item {
        PendingWindowSettingsCard(
            language = language,
            accentColor = accentColor,
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 1c. Frequency-Presets (Harmonic / Focused / Locked-In + Custom)
    item {
        BehaviorFrequencyPresetCard(
            language = language,
            accentColor = accentColor,
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 1d. Pause-System (Frei vs Verdient)
    item {
        BehaviorPauseSystemCard(
            language = language,
            accentColor = accentColor,
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 2. App-Spielmodus (Story-Modus vs Freies Spiel)
    item {
        BehaviorGameModeCard(
            language = language,
            accentColor = accentColor,
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 3. Vibration & Infokarten
    item {
        BehaviorTogglesSection(
            isInfoCardsEnabled = isInfoCardsEnabled,
            isVibrationEnabled = isVibrationEnabled,
            language = language,
            accentColor = accentColor,
            viewModel = viewModel
        )
    }

    item { Spacer(modifier = Modifier.height(10.dp)) }

    // 4. Einführung & Onboarding
    item {
        BehaviorOnboardingRestartCard(
            language = language,
            accentColor = accentColor,
            viewModel = viewModel
        )
    }
}

@Composable
fun BehaviorGameModeCard(
    language: String,
    accentColor: Color = PrimaryViolet,
    viewModel: HabitsViewModel
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val iconTint = palette.accentLuminous

    val storyProgress by viewModel.storyModeProgress.collectAsStateWithLifecycle()
    val storySelected = storyProgress.isStoryActive
    val isCompleted = storyProgress.isCompleted
    var showLeaveConfirm by remember { mutableStateOf(false) }

    if (showLeaveConfirm) {
        AlertDialog(
            onDismissRequest = { showLeaveConfirm = false },
            containerColor = palette.cardBg,
            title = {
                Text(
                    text = tr(
                        language,
                        "Story-Modus wirklich beenden?",
                        "დავასრულოთ Story რეჟიმი?",
                        "确定退出故事模式？",
                        "Leave Story Mode permanently?",
                        "Quitter le Mode Histoire ?"
                    ),
                    fontFamily = FrequencyDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = tr(
                        language,
                        "Du wechselst damit dauerhaft ins Freie Spiel mit unbegrenzten Gewohnheiten.\n\nDer Story-Modus lässt sich danach nicht mehr nachträglich einschalten.",
                        "გადახვალ თავისუფალ თამაშზე ულიმიტო ჩვევებით. Story რეჟიმში დაბრუნება ვეღარ მოხდება.",
                        "你将永久切换为无槽位限制的自由模式。\n\n切换后将无法再重新开启故事模式。",
                        "You will permanently switch to Free Play with unlimited habits.\n\nStory Mode cannot be re-enabled afterwards.",
                        "Vous passerez définitivement en Jeu libre sans limite.\n\nLe Mode Histoire ne pourra plus être réactivé."
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    color = palette.mutedMeta
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLeaveConfirm = false
                        viewModel.leaveStoryModePermanently()
                    },
                    modifier = Modifier.testTag("settings_leave_story_confirm_button")
                ) {
                    Text(
                        text = tr(language, "Ins Freie Spiel wechseln", "თავისუფალზე გადასვლა", "切换至自由模式", "Switch to Free Play", "Passer en Jeu libre"),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (isEInk) TextPrimary else HabitOrange
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveConfirm = false }) {
                    Text(
                        text = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                        fontFamily = FrequencyDisplayFontFamily,
                        color = palette.mutedMeta
                    )
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.VideogameAsset,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = tr(language, "App-Spielmodus", "თამაშის რეჟიმი", "游戏模式", "Game Mode", "Mode de jeu"),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            when {
                storySelected -> {
                    Surface(
                        color = palette.elevatedBg,
                        shape = FrequencyShapes.ControlShape,
                        border = BorderStroke(
                            if (isEInk) 1.25.dp else 1.dp,
                            palette.accent.copy(alpha = if (isEInk) 0.7f else 0.45f)
                        ),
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
                                    text = tr(
                                        language,
                                        "🎮 Story-Modus · Kapitel ${storyProgress.currentChapter}/3",
                                        "🎮 Story რეჟიმი · თავი ${storyProgress.currentChapter}/3",
                                        "🎮 故事模式 · 第 ${storyProgress.currentChapter}/3 章",
                                        "🎮 Story Mode · Chapter ${storyProgress.currentChapter}/3",
                                        "🎮 Mode Histoire · Chapitre ${storyProgress.currentChapter}/3"
                                    ),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = iconTint,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${storyProgress.totalXpDays}/90 " + tr(language, "Tage", "დღე", "天", "days", "j"),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = tr(
                                    language,
                                    "Slots: ${storyProgress.activeHabitCount}/${storyProgress.unlockedSlots} · Zyklus: ${storyProgress.cycleDaysElapsed}/30 Tage · Quote: ${storyProgress.roundedSuccessRate}% (Ziel ≥ ${storyProgress.targetSuccessRate}%)",
                                    "სლოტები: ${storyProgress.activeHabitCount}/${storyProgress.unlockedSlots} · ციკლი: ${storyProgress.cycleDaysElapsed}/30 დღე · ${storyProgress.roundedSuccessRate}% (მიზანი ≥ ${storyProgress.targetSuccessRate}%)",
                                    "槽位：${storyProgress.activeHabitCount}/${storyProgress.unlockedSlots} · 周期：${storyProgress.cycleDaysElapsed}/30 天 · 成功率：${storyProgress.roundedSuccessRate}%（目标 ≥ ${storyProgress.targetSuccessRate}%）",
                                    "Slots: ${storyProgress.activeHabitCount}/${storyProgress.unlockedSlots} · Cycle: ${storyProgress.cycleDaysElapsed}/30 days · Score: ${storyProgress.roundedSuccessRate}% (Target ≥ ${storyProgress.targetSuccessRate}%)",
                                    "Slots : ${storyProgress.activeHabitCount}/${storyProgress.unlockedSlots} · Cycle : ${storyProgress.cycleDaysElapsed}/30 j · Score : ${storyProgress.roundedSuccessRate} % (cible ≥ ${storyProgress.targetSuccessRate} %)"
                                ),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedMeta,
                                lineHeight = 16.sp
                            )
                            Text(
                                text = tr(
                                    language,
                                    "Nach Abschluss von Kapitel 3 (90 Tage) schaltet sich das Freie Spiel automatisch frei.",
                                    "მე-3 თავის დასრულების შემდეგ თავისუფალი თამაში ავტომატურად იხსნება.",
                                    "完成第 3 章（共 90 天）后，自由模式将自动解锁。",
                                    "Completing Chapter 3 (90 days) automatically unlocks Free Play.",
                                    "Terminer le chapitre 3 (90 jours) débloque automatiquement le Jeu libre."
                                ),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedMeta,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { showLeaveConfirm = true },
                        border = BorderStroke(1.dp, palette.border),
                        shape = FrequencyShapes.ControlShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("settings_leave_story_mode_button")
                    ) {
                        Text(
                            text = tr(
                                language,
                                "Vorzeitig ins Freie Spiel wechseln",
                                "თავისუფალ თამაშზე გადასვლა",
                                "提前切换至自由模式",
                                "Switch to Free Play early",
                                "Passer en Jeu libre maintenant"
                            ),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                }

                isCompleted -> {
                    Surface(
                        color = palette.elevatedBg,
                        shape = FrequencyShapes.ControlShape,
                        border = BorderStroke(
                            if (isEInk) 1.25.dp else 1.dp,
                            if (isEInk) palette.border else SuccessGreen.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = tr(
                                    language,
                                    "🏆 Story-Modus gemeistert · Freies Spiel aktiv",
                                    "🏆 Story რეჟიმი დასრულებულია · თავისუფალი თამაში",
                                    "🏆 故事模式已通关 · 自由模式已开启",
                                    "🏆 Story Mode Mastered · Free Play Active",
                                    "🏆 Mode Histoire réussi · Jeu libre actif"
                                ),
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isEInk) TextPrimary else SuccessGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tr(
                                    language,
                                    "Du hast alle 3 Story-Kapitel (90/90 Tage) erfolgreich abgeschlossen und kannst nun unbegrenzt Gewohnheiten aufbauen.",
                                    "3-ვე თავი წარმატებით დასრულდა — ახლა ულიმიტოდ შეგიძლია ჩვევების შექმნა.",
                                    "你已完成全部 3 个故事章节（90 天），现在可以无限制创建习惯。",
                                    "You completed all 3 Story chapters (90/90 days) and can now build unlimited habits.",
                                    "Vous avez terminé les 3 chapitres (90/90 jours) et pouvez créer des habitudes sans limite."
                                ),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedMeta,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                else -> {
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
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = tr(
                                    language,
                                    "🔓 Freies Spiel aktiv",
                                    "🔓 თავისუფალი თამაში აქტიურია",
                                    "🔓 自由模式运行中",
                                    "🔓 Free Play Active",
                                    "🔓 Jeu libre actif"
                                ),
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                color = iconTint,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tr(
                                    language,
                                    "Unbegrenzte Gewohnheiten ohne Slot-Limit. Der Story-Modus lässt sich nur zu Beginn im Onboarding wählen und nicht nachträglich aktivieren.",
                                    "ულიმიტო ჩვევები. Story რეჟიმი ირჩევა მხოლოდ თავიდან, Onboarding-ში.",
                                    "可无限制创建习惯。故事模式仅在初次引导时选择，无法在之后重新开启。",
                                    "Unlimited habits with no slot cap. Story Mode can only be chosen during initial onboarding and cannot be re-enabled later.",
                                    "Habitudes illimitées. Le Mode Histoire se choisit uniquement lors de l'accueil initial."
                                ),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedMeta,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BehaviorOnboardingRestartCard(
    language: String,
    accentColor: Color = PrimaryViolet,
    viewModel: HabitsViewModel
) {
    val palette = rememberFrequencyPalette(accentColor)
    val iconTint = palette.accentLuminous
    val pendingWindowDays by viewModel.pendingWindowDays.collectAsStateWithLifecycle()
    var showSymbolLegend by remember { mutableStateOf(false) }
    var showMissedDayGuide by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.HelpOutline,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = tr(
                        language,
                        "Einführung & Symbol-Legende",
                        "შესავალი და სიმბოლოების ლეგენდა",
                        "新手引导与符号说明",
                        "Introduction & Symbol Legend",
                        "Introduction et légende"
                    ),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tr(
                    language,
                    "Starte die Einführung erneut oder schaue dir jederzeit die Bedeutung aller Status-Symbole sowie der hohlen Flammen an.",
                    "ხელახლა გაუშვით გაცნობა ან ნებისმიერ დროს ნახეთ სტატუსის სიმბოლოებისა და ალების მნიშვნელობა.",
                    "重新查看应用引导，或随时查阅状态符号与空心火焰补录机制的说明。",
                    "Restart the introduction or review every status symbol and how hollow flames & catch-up work anytime.",
                    "Relancez la présentation ou consultez à tout moment les symboles d'état et le guide des flammes."
                ),
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedMeta,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FrequencySecondaryButton(
                    text = tr(
                        language,
                        "Einführung neu starten",
                        "გაცნობის ხელახლა გაშვება",
                        "重新开始新手引导",
                        "Restart Introduction",
                        "Relancer l'introduction"
                    ),
                    onClick = { viewModel.resetOnboarding() },
                    accentColor = accentColor,
                    iconVector = Icons.Default.RestartAlt,
                    iconTint = iconTint,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "btn_restart_onboarding"
                )

                FrequencySecondaryButton(
                    text = tr(
                        language,
                        "Symbol-Legende anzeigen",
                        "სიმბოლოების ლეგენდის ნახვა",
                        "查看符号说明",
                        "Show Symbol Legend",
                        "Afficher la légende"
                    ),
                    onClick = { showSymbolLegend = true },
                    accentColor = accentColor,
                    iconVector = Icons.Default.HelpOutline,
                    iconTint = iconTint,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "btn_open_symbol_legend_settings"
                )

                FrequencySecondaryButton(
                    text = tr(
                        language,
                        "Nachhol- & Flammen-Guide",
                        "შევსების და ალის გზამკვლევი",
                        "补录与火焰说明",
                        "Catch-Up & Flame Guide",
                        "Guide rattrapage & flammes"
                    ),
                    onClick = { showMissedDayGuide = true },
                    accentColor = accentColor,
                    iconVector = Icons.Default.History,
                    iconTint = iconTint,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "btn_open_missed_day_guide_settings"
                )
            }
        }
    }

    if (showSymbolLegend) {
        HabitSymbolLegendDialog(
            language = language,
            isFirstHabitIntro = false,
            accentColor = accentColor,
            onDismiss = { showSymbolLegend = false }
        )
    }

    if (showMissedDayGuide) {
        MissedDayGuideDialog(
            language = language,
            pendingWindowDays = pendingWindowDays,
            isFirstMissedIntro = false,
            accentColor = accentColor,
            onDismiss = { showMissedDayGuide = false }
        )
    }
}
