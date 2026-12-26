package com.example.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FrequencyDisciplineSettings
import com.example.data.PauseCreditState
import com.example.data.StoryModeEngine
import com.example.data.StoryModeProgress
import com.example.tr
import com.example.ui.theme.*

/**
 * Unified Modus & Regeln slide-up sheet opened from the top-left button on the
 * Achievements screen or by tapping the Story Mode progress capsule.
 * Displays a calm, low-clutter summary of the active mode, 3-chapter journey,
 * active preset, and Skip / Pause credits.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryModeProgressDialog(
    storyProgress: StoryModeProgress,
    language: String,
    accentColor: Color,
    disciplineSettings: FrequencyDisciplineSettings? = null,
    pauseCreditState: PauseCreditState? = null,
    onRestartCycle: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val isCompleted = storyProgress.isCompleted
    val isStory = storyProgress.isStoryActive
    val goldColor = if (isEInk) TextPrimary else if (palette.isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    val skipColor = if (isEInk) Color(0xFFB45309) else HabitOrange
    val headerAccent = when {
        isCompleted -> goldColor
        isStory && !storyProgress.isOnTrack -> HabitOrange
        else -> palette.accentLuminous
    }
    val presetName = disciplineSettings?.displayPresetName(
        tr(language, "Custom", "Custom", "自定义", "Custom", "Perso")
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.cardBg,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .testTag("story_mode_progress_dialog")
        ) {
            // Clean pinned header matching UniverseOverviewSheet
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr(
                        language,
                        "Modus & Regeln",
                        "რეჟიმი და წესები",
                        "模式与规则",
                        "Mode & Rules",
                        "Mode & Règles"
                    ),
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("mode_sheet_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = tr(language, "Schließen", "დახურვა", "关闭", "Close", "Fermer"),
                        tint = palette.mutedMeta,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = if (onOpenSettings != null) 14.dp else 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Story Journey OR Free Play summary
                if (isStory || isCompleted) {
                    Surface(
                        color = palette.elevatedBg,
                        shape = FrequencyShapes.CardShape,
                        border = BorderStroke(
                            1.dp,
                            if (isEInk) palette.border else palette.borderSubtle
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            StoryChapterJourneyStepper(
                                storyProgress = storyProgress,
                                isCompleted = isCompleted,
                                headerAccent = headerAccent,
                                goldColor = goldColor,
                                palette = palette,
                                language = language
                            )

                            if (!isCompleted) {
                                HorizontalDivider(color = palette.borderSubtle)

                                val cycleFrac = (
                                    storyProgress.cycleDaysElapsed.toFloat() /
                                        storyProgress.cycleTargetDays.coerceAtLeast(1).toFloat()
                                    ).coerceIn(0f, 1f)
                                val cycleRingColor = if (isEInk) TextPrimary
                                else if (storyProgress.isOnTrack) palette.accentLuminous
                                else HabitOrange

                                val chapterName = when (storyProgress.currentChapter) {
                                    1 -> tr(language, "Kapitel 1 · Fundament", "თავი 1 · ფუნდამენტი", "第 1 章 · 基石", "Chapter 1 · Foundation", "Chapitre 1 · Fondation")
                                    2 -> tr(language, "Kapitel 2 · Momentum", "თავი 2 · იმპულსი", "第 2 章 · 势能", "Chapter 2 · Momentum", "Chapitre 2 · Élan")
                                    else -> tr(language, "Kapitel 3 · Meisterschaft", "თავი 3 · ოსტატობა", "第 3 章 · 精通", "Chapter 3 · Mastery", "Chapitre 3 · Maîtrise")
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.size(66.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val strokePx = 5.5.dp.toPx()
                                            drawArc(
                                                color = palette.borderSubtle.copy(alpha = 0.8f),
                                                startAngle = -90f,
                                                sweepAngle = 360f,
                                                useCenter = false,
                                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                            )
                                            if (cycleFrac > 0f) {
                                                drawArc(
                                                    color = cycleRingColor,
                                                    startAngle = -90f,
                                                    sweepAngle = 360f * cycleFrac,
                                                    useCenter = false,
                                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${storyProgress.cycleDaysElapsed}/${storyProgress.cycleTargetDays}",
                                            fontFamily = FrequencyDisplayFontFamily,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TextPrimary,
                                            maxLines = 1
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = chapterName,
                                            fontFamily = FrequencyDisplayFontFamily,
                                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        val rateColor = if (isEInk) TextPrimary else if (storyProgress.isOnTrack) SuccessGreen else HabitOrange
                                        Text(
                                            text = "${storyProgress.roundedSuccessRate}% · " + tr(
                                                language,
                                                "Ziel ≥ ${storyProgress.targetSuccessRate}%",
                                                "მიზანი ≥ ${storyProgress.targetSuccessRate}%",
                                                "目标 ≥ ${storyProgress.targetSuccessRate}%",
                                                "Target ≥ ${storyProgress.targetSuccessRate}%",
                                                "Cible ≥ ${storyProgress.targetSuccessRate}%"
                                            ),
                                            fontFamily = FrequencyDisplayFontFamily,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                            fontWeight = FontWeight.SemiBold,
                                            color = rateColor
                                        )

                                        Text(
                                            text = tr(
                                                language,
                                                "Slots ${storyProgress.activeHabitCount}/${storyProgress.unlockedSlots} · Noch ${storyProgress.daysRemainingInCycle} Tage",
                                                "სლოტები ${storyProgress.activeHabitCount}/${storyProgress.unlockedSlots} · დარჩა ${storyProgress.daysRemainingInCycle} დღე",
                                                "槽位 ${storyProgress.activeHabitCount}/${storyProgress.unlockedSlots} · 剩余 ${storyProgress.daysRemainingInCycle} 天",
                                                "Slots ${storyProgress.activeHabitCount}/${storyProgress.unlockedSlots} · ${storyProgress.daysRemainingInCycle}d left",
                                                "Slots ${storyProgress.activeHabitCount}/${storyProgress.unlockedSlots} · ${storyProgress.daysRemainingInCycle} j restants"
                                            ),
                                            fontFamily = FrequencyBodyFontFamily,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                            color = palette.mutedMeta
                                        )
                                    }
                                }

                                HorizontalDivider(color = palette.borderSubtle)

                                // Flat typographic counters with subtle vertical hairlines (no nested bordered boxes)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StoryStatColumn(
                                        label = tr(language, "Erledigt", "შესრულებული", "已完成", "Done", "Réussi"),
                                        value = "${storyProgress.completedCount}",
                                        valueColor = if (isEInk) TextPrimary else SuccessGreen,
                                        mutedColor = palette.mutedMeta,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(28.dp)
                                            .background(palette.borderSubtle)
                                    )
                                    StoryStatColumn(
                                        label = tr(language, "Offen", "ღია", "待完成", "Pending", "En cours"),
                                        value = "${storyProgress.pendingCount}",
                                        valueColor = if (isEInk) TextPrimary else palette.accentLuminous,
                                        mutedColor = palette.mutedMeta,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(28.dp)
                                            .background(palette.borderSubtle)
                                    )
                                    StoryStatColumn(
                                        label = tr(language, "Verpasst", "გამოტოვებული", "已错过", "Missed", "Manqué"),
                                        value = "${storyProgress.missedCount}",
                                        valueColor = if (isEInk) TextPrimary else FailedRed,
                                        mutedColor = palette.mutedMeta,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                if (storyProgress.sickOrPausedDayCount > 0) {
                                    Text(
                                        text = tr(
                                            language,
                                            "${storyProgress.sickOrPausedDayCount} Pause-/Krankheitstag(e) neutral pausiert.",
                                            "${storyProgress.sickOrPausedDayCount} პაუზა/ავადმყოფობა ნეიტრალურად დაპაუზდა.",
                                            "已中性暂停 ${storyProgress.sickOrPausedDayCount} 天病假/休息。",
                                            "${storyProgress.sickOrPausedDayCount} sick/paused day(s) neutrally frozen.",
                                            "${storyProgress.sickOrPausedDayCount} jour(s) maladie/pause gelés."
                                        ),
                                        fontFamily = FrequencyBodyFontFamily,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                        color = palette.mutedMeta
                                    )
                                }

                                if (storyProgress.needsRetry && onRestartCycle != null) {
                                    FrequencyPrimaryButton(
                                        text = tr(
                                            language,
                                            "30-Tage-Zyklus neu starten",
                                            "ციკლის თავიდან დაწყება",
                                            "重新开始 30 天周期",
                                            "Restart 30-Day Cycle",
                                            "Recommencer le cycle"
                                        ),
                                        onClick = {
                                            onRestartCycle()
                                            onDismiss()
                                        },
                                        accentColor = accentColor,
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "story_dialog_restart_cycle_button"
                                    )
                                }
                            } else {
                                HorizontalDivider(color = palette.borderSubtle)
                                Text(
                                    text = tr(
                                        language,
                                        "Alle 3 Kapitel (90 Tage) erfolgreich gemeistert. Das Freie Spiel steht dir jetzt dauerhaft ohne Slot-Limits offen.",
                                        "ყველა 3 თავი (90 დღე) წარმატებით დასრულდა! თავისუფალი თამაში გახსნილია.",
                                        "已成功通关全部 3 个章节（90 天）。自由模式现已永久解锁。",
                                        "All 3 chapters (90 days) mastered. Free Play is now permanently unlocked.",
                                        "Les 3 chapitres (90 jours) sont réussis. Le Jeu libre est débloqué."
                                    ),
                                    fontFamily = FrequencyBodyFontFamily,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.mutedMeta,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        color = palette.elevatedBg,
                        shape = FrequencyShapes.CardShape,
                        border = BorderStroke(
                            1.dp,
                            if (isEInk) palette.border else palette.borderSubtle
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = tr(
                                    language,
                                    "Freies Spiel",
                                    "თავისუფალი თამაში",
                                    "自由模式",
                                    "Free Play",
                                    "Jeu libre"
                                ),
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = tr(
                                    language,
                                    "Alle Gewohnheits-Slots sind jederzeit offen. Die Leiste unten zeigt deinen Gesamtfortschritt im Erfolgs-Universum.",
                                    "ყველა სლოტი ღიაა. ქვედა ზოლი გაჩვენებს მთლიან პროგრესს.",
                                    "所有习惯槽位随时可用。底部的胶囊进度条展示你的成就总进度。",
                                    "All habit slots are open anytime. The bar below tracks your overall achievement progress.",
                                    "Tous les slots sont libres. La barre en bas affiche votre progression globale."
                                ),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedMeta,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                // 2. Active Preset Card (trailing preset name vertically centered in outer Row)
                if (disciplineSettings != null && presetName != null) {
                    val challengeRuleLabel = if (disciplineSettings.defaultChallengeModeEnabled) {
                        tr(
                            language,
                            "Challenge an (≥ ${disciplineSettings.defaultChallengeSuccessRate}%)",
                            "Challenge ჩართ. (≥ ${disciplineSettings.defaultChallengeSuccessRate}%)",
                            "挑战开启（≥ ${disciplineSettings.defaultChallengeSuccessRate}%）",
                            "Challenge on (≥ ${disciplineSettings.defaultChallengeSuccessRate}%)",
                            "Défi actif (≥ ${disciplineSettings.defaultChallengeSuccessRate} %)"
                        )
                    } else {
                        tr(
                            language,
                            "Challenge aus · Ziel ${disciplineSettings.defaultChallengeSuccessRate}%",
                            "Challenge გამორთ. · ${disciplineSettings.defaultChallengeSuccessRate}%",
                            "挑战关闭 · 目标 ${disciplineSettings.defaultChallengeSuccessRate}%",
                            "Challenge off · Target ${disciplineSettings.defaultChallengeSuccessRate}%",
                            "Défi inactif · Cible ${disciplineSettings.defaultChallengeSuccessRate} %"
                        )
                    }

                    Surface(
                        color = palette.elevatedBg,
                        shape = FrequencyShapes.CardShape,
                        border = BorderStroke(
                            1.dp,
                            if (isEInk) palette.border else palette.borderSubtle
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mode_dialog_preset_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(
                                        if (isEInk) palette.cardBg else palette.accent.copy(alpha = 0.14f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = if (isEInk) TextPrimary else palette.accentLuminous,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = tr(
                                        language,
                                        "Aktives Preset",
                                        "აქტიური პრესეტი",
                                        "当前预设",
                                        "Active Preset",
                                        "Préréglage actif"
                                    ),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$challengeRuleLabel · " +
                                        tr(
                                            language,
                                            "Fokus-Schutz ab ${disciplineSettings.tooManyHabitsThreshold}",
                                            "ლიმიტი ${disciplineSettings.tooManyHabitsThreshold}",
                                            "上限提示 ${disciplineSettings.tooManyHabitsThreshold}",
                                            "Overload alert at ${disciplineSettings.tooManyHabitsThreshold}",
                                            "Alerte à ${disciplineSettings.tooManyHabitsThreshold}"
                                        ),
                                    fontFamily = FrequencyBodyFontFamily,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = palette.mutedMeta,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = presetName,
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                                fontWeight = FontWeight.Bold,
                                color = if (isEInk) TextPrimary else palette.accentLuminous,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // 3. Skips / Pause Credits Section
                if (pauseCreditState != null) {
                    Surface(
                        color = palette.elevatedBg,
                        shape = FrequencyShapes.CardShape,
                        border = BorderStroke(
                            1.dp,
                            if (isEInk) palette.border else palette.borderSubtle
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mode_dialog_skips_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(
                                            skipColor.copy(alpha = if (isEInk) 0.12f else 0.16f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Pause,
                                        contentDescription = null,
                                        tint = skipColor,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Text(
                                    text = tr(
                                        language,
                                        "Pause-Gutscheine (Skips)",
                                        "პაუზის კრედიტები (Skips)",
                                        "暂停额度 (Skips)",
                                        "Pause Credits (Skips)",
                                        "Crédits de pause (Skips)"
                                    ),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (!pauseCreditState.isUnlimited) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            repeat(pauseCreditState.maxCredits.coerceAtMost(8)) { idx ->
                                                val filled = idx < pauseCreditState.availableCredits
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (filled) skipColor else palette.border.copy(alpha = 0.6f)
                                                        )
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = pauseCreditState.badgeText,
                                        fontFamily = FrequencyDisplayFontFamily,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isEInk) TextPrimary else skipColor
                                    )
                                }
                            }

                            if (pauseCreditState.isUnlimited) {
                                Text(
                                    text = tr(
                                        language,
                                        "Unbegrenzte Pausen aktiv — einzelne Gewohnheiten lassen sich jederzeit ohne Skip-Limit pausieren.",
                                        "უსაზღვრო პაუზები ჩართულია — შეგიძლია ნებისმიერ დროს დააპაუზო ლიმიტის გარეშე.",
                                        "已开启无限暂停模式 — 可随时暂停单个习惯。",
                                        "Unlimited pauses enabled — pause any habit anytime without credit limits.",
                                        "Pauses illimitées activées — suspendez une habitude sans limite."
                                    ),
                                    fontFamily = FrequencyBodyFontFamily,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.mutedMeta,
                                    lineHeight = 18.sp
                                )
                            } else {
                                val skipFrac = (
                                    pauseCreditState.progressDaysInCycle.toFloat() /
                                        pauseCreditState.daysPerCredit.coerceAtLeast(1).toFloat()
                                    ).coerceIn(0f, 1f)
                                LinearProgressIndicator(
                                    progress = { skipFrac },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(CircleShape),
                                    color = if (isEInk) TextPrimary else skipColor,
                                    trackColor = palette.borderSubtle
                                )
                                val isMaxed = pauseCreditState.availableCredits >= pauseCreditState.maxCredits
                                Text(
                                    text = if (isMaxed) {
                                        tr(
                                            language,
                                            "Maximum gespeichert (${pauseCreditState.maxCredits}/${pauseCreditState.maxCredits}) · Schützt Serie beim Pausieren.",
                                            "მაქსიმუმი შენახულია (${pauseCreditState.maxCredits}/${pauseCreditState.maxCredits}).",
                                            "已存满上限（${pauseCreditState.maxCredits}/${pauseCreditState.maxCredits}）。",
                                            "Max banked (${pauseCreditState.maxCredits}/${pauseCreditState.maxCredits}) · Protects streak on pause.",
                                            "Maximum stocké (${pauseCreditState.maxCredits}/${pauseCreditState.maxCredits})."
                                        )
                                    } else {
                                        val left = pauseCreditState.daysUntilNextCredit
                                        tr(
                                            language,
                                            "${pauseCreditState.progressDaysInCycle}/${pauseCreditState.daysPerCredit} Perfect Days (noch $left bis zum nächsten Skip).",
                                            "${pauseCreditState.progressDaysInCycle}/${pauseCreditState.daysPerCredit} Perfect Day (დარჩა $left).",
                                            "${pauseCreditState.progressDaysInCycle}/${pauseCreditState.daysPerCredit} 个完美日（还差 $left 天）。",
                                            "${pauseCreditState.progressDaysInCycle}/${pauseCreditState.daysPerCredit} Perfect Days ($left left to next Skip).",
                                            "${pauseCreditState.progressDaysInCycle}/${pauseCreditState.daysPerCredit} Perfect Days (encore $left)."
                                        )
                                    },
                                    fontFamily = FrequencyBodyFontFamily,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.mutedMeta
                                )
                            }
                        }
                    }
                }
            }

            if (onOpenSettings != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 18.dp)
                ) {
                    FrequencySecondaryButton(
                        text = tr(
                            language,
                            "Einstellungen",
                            "პარამეტრები",
                            "设置",
                            "Settings",
                            "Paramètres"
                        ),
                        onClick = onOpenSettings,
                        accentColor = accentColor,
                        iconVector = Icons.Default.Tune,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "mode_dialog_open_settings_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryChapterJourneyStepper(
    storyProgress: StoryModeProgress,
    isCompleted: Boolean,
    headerAccent: Color,
    goldColor: Color,
    palette: FrequencyPalette,
    language: String
) {
    val isEInk = palette.isEInk
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (chapter in 1..StoryModeEngine.TOTAL_CHAPTERS) {
            val done = isCompleted || chapter < storyProgress.currentChapter
            val active = !isCompleted && chapter == storyProgress.currentChapter
            val nodeColor = when {
                isEInk -> TextPrimary
                done && isCompleted -> goldColor
                done -> SuccessGreen
                active -> headerAccent
                else -> palette.mutedMeta
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                done -> nodeColor.copy(alpha = if (isEInk) 0.14f else 0.22f)
                                active -> nodeColor.copy(alpha = if (isEInk) 0.12f else 0.18f)
                                else -> palette.cardBg
                            }
                        )
                        .border(
                            width = if (active || done) 1.6.dp else 1.dp,
                            color = if (active || done) nodeColor else palette.border,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        done -> Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = nodeColor,
                            modifier = Modifier.size(16.dp)
                        )
                        active -> Text(
                            text = "$chapter",
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = nodeColor
                        )
                        else -> Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = palette.mutedMeta,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Text(
                    text = if (chapter == 1) {
                        tr(language, "1 Slot", "1 სლოტი", "1 槽位", "1 Slot", "1 Slot")
                    } else {
                        tr(language, "$chapter Slots", "$chapter სლოტი", "$chapter 槽位", "$chapter Slots", "$chapter Slots")
                    },
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 10.5.sp,
                    fontWeight = if (active || done) FontWeight.Bold else FontWeight.Medium,
                    color = if (active || done) TextPrimary else palette.mutedMeta
                )
            }

            if (chapter < StoryModeEngine.TOTAL_CHAPTERS) {
                val connectorDone = isCompleted || chapter < storyProgress.currentChapter
                val connectorFrac = when {
                    connectorDone -> 1f
                    chapter == storyProgress.currentChapter -> storyProgress.chapterProgressFraction(chapter)
                    else -> 0f
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                        .offset(y = (-8).dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(palette.borderSubtle)
                ) {
                    if (connectorFrac > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(connectorFrac.coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(
                                    if (isEInk) {
                                        Brush.horizontalGradient(listOf(TextPrimary, TextPrimary))
                                    } else if (connectorDone) {
                                        Brush.horizontalGradient(listOf(SuccessGreen, if (isCompleted) goldColor else headerAccent))
                                    } else {
                                        Brush.horizontalGradient(listOf(headerAccent, palette.accentLuminous))
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryStatColumn(
    label: String,
    value: String,
    valueColor: Color,
    mutedColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontFamily = FrequencyDisplayFontFamily,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor
        )
        Text(
            text = label,
            fontFamily = FrequencyBodyFontFamily,
            fontSize = 11.sp,
            color = mutedColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
