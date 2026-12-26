package com.example.ui.screens.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PauseCreditState
import com.example.tr
import com.example.ui.components.StandardSheetDragHandle
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayOverviewBottomSheet(
    language: String,
    selectedDate: String,
    allArePaused: Boolean,
    hasMinimalViableHabits: Boolean,
    allAreMinimalViable: Boolean,
    onTogglePauseAll: () -> Unit,
    onToggleMinimalViableDay: () -> Unit,
    onStartReorder: () -> Unit,
    activeExceptionsCountOnDay: Int = 0,
    onOpenScheduleExceptions: (() -> Unit)? = null,
    pendingCatchUpCount: Int = 0,
    pendingCatchUpDaysCount: Int = 0,
    onOpenCatchUp: (() -> Unit)? = null,
    pauseCreditState: PauseCreditState = PauseCreditState(),
    hasAnyPausedHabitOnSelectedDate: Boolean = false,
    unpausedHabitIdsForSelectedDate: List<Int> = emptyList(),
    allAreSick: Boolean = false,
    onToggleSickDay: (() -> Unit)? = null,
    accentColor: Color = PrimaryViolet,
    onDismiss: () -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val isLightMode = !isEInk && !palette.isDark
    val effectivePrimary = palette.accentLuminous
    val effectiveGreen = if (isEInk) Color(0xFF047857) else SuccessGreen
    val effectiveOrange = HabitOrange
    val effectiveTeal = if (isEInk) Color(0xFF0F766E) else HabitTeal
    val effectiveAmber = if (isLightMode || isEInk) Color(0xFFD97706) else Color(0xFFFACC15)
    val cardBorder = BorderStroke(if (isEInk) 1.5.dp else 1.dp, palette.border)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = palette.cardBg,
        shape = FrequencyShapes.SheetShape,
        dragHandle = { StandardSheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(palette.accent.copy(alpha = if (isEInk) 0.12f else 0.16f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = tr(language, "Tagesoptionen", "დღის პარამეტრები", "当日选项", "Day Options", "Options du jour"),
                        tint = effectivePrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = tr(language, "Tagesübersicht & Aktionen", "დღის მიმოხილვა და მოქმედებები", "当日概览与操作", "Day Overview & Actions", "Aperçu du jour et actions"),
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = FrequencyDisplayFontFamily,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = selectedDate,
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FrequencyDisplayFontFamily,
                        color = palette.mutedMeta
                    )
                }
            }

            HorizontalDivider(color = palette.borderSubtle)

            if (onOpenCatchUp != null) {
                val hasPending = pendingCatchUpCount > 0
                Surface(
                    onClick = onOpenCatchUp,
                    shape = FrequencyShapes.CardShape,
                    border = if (hasPending) {
                        BorderStroke(if (isEInk) 1.5.dp else 1.dp, effectiveAmber.copy(alpha = if (isEInk) 0.85f else 0.55f))
                    } else cardBorder,
                    color = when {
                        hasPending -> effectiveAmber.copy(alpha = if (isEInk) 0.10f else if (isLightMode) 0.14f else 0.16f)
                        isEInk -> palette.cardBg
                        else -> palette.elevatedBg
                    },
                    modifier = Modifier.fillMaxWidth().testTag("btn_open_pending_catch_up")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    when {
                                        hasPending -> effectiveAmber.copy(alpha = if (isEInk) 0.16f else 0.24f)
                                        isEInk -> palette.elevatedBg
                                        else -> TextSecondary.copy(alpha = 0.12f)
                                    },
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = if (hasPending) effectiveAmber else TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(
                                    language,
                                    "Offene Tage nachtragen",
                                    "ღია დღეების შევსება",
                                    "补录待完成天数",
                                    "Catch Up Open Days",
                                    "Rattraper les jours ouverts"
                                ),
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (hasPending) {
                                    if (pendingCatchUpDaysCount == 1) {
                                        tr(
                                            language,
                                            "$pendingCatchUpCount offen an 1 vergangenem Tag",
                                            "$pendingCatchUpCount ღია ბოლო 1 დღეში",
                                            "1 个过去日期有 $pendingCatchUpCount 项待补录",
                                            "$pendingCatchUpCount open on 1 past day",
                                            "$pendingCatchUpCount ouvert(s) sur 1 jour passé"
                                        )
                                    } else {
                                        tr(
                                            language,
                                            "$pendingCatchUpCount offen an $pendingCatchUpDaysCount Tagen",
                                            "$pendingCatchUpCount ღია $pendingCatchUpDaysCount გასულ დღეში",
                                            "$pendingCatchUpDaysCount 个过去日期共 $pendingCatchUpCount 项待补录",
                                            "$pendingCatchUpCount open across $pendingCatchUpDaysCount past days",
                                            "$pendingCatchUpCount ouvert(s) sur $pendingCatchUpDaysCount jours passés"
                                        )
                                    }
                                } else {
                                    tr(
                                        language,
                                        "Alles erledigt – keine offenen Tage im Fenster",
                                        "ყველაფერი შევსებულია – ღია დღეები არ არის",
                                        "已全部完成 – 当前窗口内无待补录天数",
                                        "All caught up – no open past days",
                                        "Tout est à jour – aucun jour passé ouvert"
                                    )
                                },
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        if (hasPending) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = FrequencyShapes.ChipShape,
                                color = effectiveAmber.copy(alpha = if (isEInk) 0.14f else 0.22f)
                            ) {
                                Text(
                                    text = "$pendingCatchUpCount",
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = effectiveAmber,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = TextPrimary.copy(alpha = 0.65f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Surface(
                onClick = onToggleMinimalViableDay,
                enabled = hasMinimalViableHabits,
                shape = FrequencyShapes.CardShape,
                border = cardBorder,
                color = when {
                    !hasMinimalViableHabits -> palette.elevatedBg.copy(alpha = if (isEInk) 1f else 0.6f)
                    allAreMinimalViable -> palette.accent.copy(alpha = if (isEInk) 0.14f else 0.2f)
                    else -> palette.accent.copy(alpha = if (isEInk) 0.08f else 0.1f)
                },
                modifier = Modifier.fillMaxWidth().testTag("btn_toggle_minimal_viable_day")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                when {
                                    !hasMinimalViableHabits -> TextSecondary.copy(alpha = 0.1f)
                                    allAreMinimalViable -> palette.accent.copy(alpha = if (isEInk) 0.22f else 0.28f)
                                    else -> palette.accent.copy(alpha = if (isEInk) 0.14f else 0.18f)
                                },
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = if (!hasMinimalViableHabits) TextSecondary.copy(alpha = 0.5f) else effectivePrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (!hasMinimalViableHabits) {
                                tr(language, "Minimal Viable Day", "მინიმალური დღე", "最小可行日", "Minimal Viable Day", "Journée minimale viable")
                            } else if (allAreMinimalViable) {
                                tr(language, "Minimal Viable Day deaktivieren", "მინიმალური დღის გაუქმება", "停用最小可行日", "Deactivate Minimal Viable Day", "Désactiver la journée minimale")
                            } else {
                                tr(language, "Minimal Viable Day aktivieren", "მინიმალური დღის გააქტიურება", "启用最小可行日", "Activate Minimal Viable Day", "Activer la journée minimale")
                            },
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (!hasMinimalViableHabits) TextSecondary.copy(alpha = 0.6f) else TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (!hasMinimalViableHabits) {
                                tr(language, "Keine Gewohnheiten mit Minimal Viable Version hinterlegt", "მინიმალური ვერსია არ არის კონფიგურირებული", "暂无可用的最小可行版本习惯", "No habits with a minimal viable version configured", "Aucune habitude avec version minimale configurée")
                            } else if (allAreMinimalViable) {
                                tr(language, "Zurück zu vollen Zielwerten für alle Gewohnheiten", "სრულ მიზნებზე დაბრუნება", "恢复为所有习惯的完整目标", "Return to full target values for all habits", "Revenir aux objectifs complets pour toutes les habitudes")
                            } else {
                                tr(language, "Aktiviert die Minimal Viable Version für alle hinterlegten Gewohnheiten", "ააქტიურებს მინიმალურ ვერსიას ყველა კონფიგურირებული ჩვევისთვის", "为所有已配置的习惯启用最小可行版本", "Activates minimal viable version for all configured habits", "Active la version minimale pour toutes les habitudes configurées")
                            },
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            val isEarnedMode = pauseCreditState.isEarnedMode
            val neededCredits = if (allAreSick) {
                0
            } else if (unpausedHabitIdsForSelectedDate.isNotEmpty()) {
                pauseCreditState.creditsNeededForHabits(selectedDate, unpausedHabitIdsForSelectedDate)
            } else if (isEarnedMode && !hasAnyPausedHabitOnSelectedDate && selectedDate !in pauseCreditState.spentDates) {
                1
            } else {
                0
            }
            val canPauseAllNow = !allAreSick && (
                allArePaused ||
                    pauseCreditState.isUnlimited ||
                    if (unpausedHabitIdsForSelectedDate.isNotEmpty()) {
                        pauseCreditState.canPauseHabits(selectedDate, unpausedHabitIdsForSelectedDate)
                    } else {
                        pauseCreditState.canPauseDate(selectedDate, hasAnyPausedHabitOnSelectedDate)
                    }
                )
            val pauseAllAccent = when {
                allArePaused -> SuccessGreen
                !canPauseAllNow -> TextSecondary
                else -> HabitOrange
            }
            val pauseAllIconTint = when {
                allArePaused -> effectiveGreen
                !canPauseAllNow -> palette.mutedMeta
                else -> effectiveOrange
            }
            val pauseAllSubtitle = when {
                allAreSick -> tr(
                    language,
                    "Krankheitstag aktiv — hebe ihn unten auf, um einzelne Pausen zu nutzen",
                    "ავადმყოფობის დღე აქტიურია — ქვემოთ გააუქმეთ პაუზებისთვის",
                    "病假模式已开启 — 请先在下方取消后再单独暂停",
                    "Sick Day active — end it below to use individual pauses",
                    "Jour maladie actif — désactivez-le ci-dessous pour pauser"
                )
                allArePaused -> tr(language, "Pausierung für diesen Tag aufheben (Credits zurück)", "ამ დღისთვის პაუზის გაუქმება", "解除今日的暂停状态（退回额度）", "Unpause habits for this day (refund credits)", "Annuler la pause pour ce jour")
                isEarnedMode && !canPauseAllNow -> {
                    val daysLeft = pauseCreditState.daysUntilNextCredit
                    tr(
                        language,
                        "Benötigt $neededCredits Gutschein(e) (${pauseCreditState.availableCredits}/${pauseCreditState.maxCredits}) — noch $daysLeft Perfect Days",
                        "საჭიროა $neededCredits კრედიტი (${pauseCreditState.availableCredits}/${pauseCreditState.maxCredits}) — დარჩა $daysLeft დღე",
                        "需要 $neededCredits 次额度（当前 ${pauseCreditState.availableCredits}/${pauseCreditState.maxCredits}）— 还需 $daysLeft 个完美日",
                        "Needs $neededCredits credit(s) (${pauseCreditState.availableCredits}/${pauseCreditState.maxCredits}) — $daysLeft Perfect Days left",
                        "$neededCredits crédit(s) requis (${pauseCreditState.availableCredits}/${pauseCreditState.maxCredits}) — encore $daysLeft jours"
                    )
                }
                isEarnedMode && neededCredits == 0 -> tr(
                    language,
                    "Bereits freigeschaltet (kein weiterer Gutschein nötig)",
                    "კრედიტი უკვე გამოყენებულია",
                    "今日已解锁（不再重复扣除）",
                    "Already unlocked (no extra credit)",
                    "Déjà débloqué (sans crédit sup.)"
                )
                isEarnedMode -> tr(
                    language,
                    "Kostet $neededCredits Gutschein(e) — 1 pro Gewohnheit (${pauseCreditState.availableCredits}/${pauseCreditState.maxCredits})",
                    "ღირს $neededCredits კრედიტი — 1 თითო ჩვევაზე (${pauseCreditState.availableCredits}/${pauseCreditState.maxCredits})",
                    "消耗 $neededCredits 次额度（每习惯 1 次，当前 ${pauseCreditState.availableCredits}/${pauseCreditState.maxCredits}）",
                    "Costs $neededCredits credit(s) — 1 per habit (${pauseCreditState.availableCredits}/${pauseCreditState.maxCredits})",
                    "Coûte $neededCredits crédit(s) — 1 par habitude (${pauseCreditState.availableCredits}/${pauseCreditState.maxCredits})"
                )
                else -> tr(
                    language,
                    "Unbegrenzte Pausen (∞) · für alle aktiven Gewohnheiten",
                    "უსაზღვრო პაუზები (∞)",
                    "无限暂停 (∞) · 适用于所有进行中的习惯",
                    "Unlimited pauses (∞) · skips all active habits",
                    "Pauses illimitées (∞)"
                )
            }

            Surface(
                onClick = onTogglePauseAll,
                enabled = canPauseAllNow,
                shape = FrequencyShapes.CardShape,
                border = cardBorder,
                color = if (canPauseAllNow) {
                    pauseAllAccent.copy(alpha = if (isEInk) 0.09f else 0.12f)
                } else {
                    palette.elevatedBg.copy(alpha = if (isEInk) 1f else 0.6f)
                },
                modifier = Modifier.fillMaxWidth().testTag("btn_toggle_pause_all")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                pauseAllAccent.copy(alpha = if (isEInk) 0.15f else 0.2f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                allArePaused -> Icons.Default.PlayArrow
                                allAreSick -> Icons.Default.Pause
                                !canPauseAllNow -> Icons.Default.Lock
                                else -> Icons.Default.Pause
                            },
                            contentDescription = null,
                            tint = pauseAllIconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (allArePaused) {
                                tr(language, "Alle Gewohnheiten fortsetzen", "ყველა ჩვევის გაგრძელება", "恢复所有习惯", "Resume all habits", "Reprendre toutes les habitudes")
                            } else {
                                tr(language, "Alle Gewohnheiten pausieren", "ყველა ჩვევის დაპაუზება", "暂停所有习惯", "Pause all habits", "Mettre en pause toutes les habitudes")
                            },
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (canPauseAllNow) TextPrimary else TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = pauseAllSubtitle,
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    if (!allArePaused && !allAreSick) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = FrequencyShapes.ChipShape,
                            color = pauseAllAccent.copy(alpha = if (isEInk) 0.14f else 0.2f)
                        ) {
                            Text(
                                text = pauseCreditState.badgeText,
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = FrequencyDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = pauseAllIconTint,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            if (onToggleSickDay != null) {
                Surface(
                    onClick = onToggleSickDay,
                    shape = FrequencyShapes.CardShape,
                    border = cardBorder,
                    color = effectiveTeal.copy(alpha = if (isEInk) 0.09f else if (allAreSick) 0.2f else 0.12f),
                    modifier = Modifier.fillMaxWidth().testTag("btn_toggle_sick_day")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    effectiveTeal.copy(alpha = if (isEInk) 0.15f else 0.2f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (allAreSick) Icons.Default.PlayArrow else Icons.Default.Healing,
                                contentDescription = null,
                                tint = effectiveTeal,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (allAreSick) {
                                    tr(language, "Krankheitstag aufheben", "ავადმყოფობის დღის გაუქმება", "取消病假模式", "End Sick Day", "Terminer le jour maladie")
                                } else {
                                    tr(language, "Krankheitstag aktivieren", "ავადმყოფობის დღე", "开启病假模式", "Sick Day (All Habits)", "Jour maladie (toutes)")
                                },
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (allAreSick) {
                                    tr(language, "Alle Gewohnheiten für diesen Tag wieder aktiv setzen", "ყველა ჩვევის გააქტიურება", "恢复今日所有习惯", "Set all habits back to active for this day", "Réactiver toutes les habitudes")
                                } else {
                                    tr(language, "Kostenlos für tägliche & periodische Gewohnheiten (0 Gutscheine)", "უფასოა ყველა ჩვევისთვის (0 კრედიტი)", "对每日和周期习惯均免费（0 额度）", "Always free for daily & periodic habits (0 credits)", "Toujours gratuit (0 crédit)")
                                },
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            if (isEarnedMode) {
                Text(
                    text = tr(
                        language,
                        "Krankheitstag = immer kostenlos (alle Gewohnheiten). Skip / Pause = 1 Gutschein pro Gewohnheit. Mond = automatischer Ruhetag nur bei periodischen Gewohnheiten.",
                        "ავადმყოფობის დღე = ყოველთვის უფასო. პაუზა = 1 კრედიტი თითო ჩვევაზე.",
                        "病假 = 永远免费（全部习惯）；暂停 = 每习惯 1 次额度；月亮 = 仅周期习惯达标后的自动休息日。",
                        "Sick Day = always free (all habits). Skip / Pause = 1 credit per habit. Moon = automatic rest only on periodic habits.",
                        "Maladie = toujours gratuit. Pause = 1 crédit par habitude. Lune = repos auto (périodiques)."
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mutedMeta,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            if (onOpenScheduleExceptions != null) {
                Surface(
                    onClick = onOpenScheduleExceptions,
                    shape = FrequencyShapes.CardShape,
                    border = cardBorder,
                    color = HabitTeal.copy(alpha = if (isEInk) 0.09f else 0.12f),
                    modifier = Modifier.fillMaxWidth().testTag("btn_schedule_exceptions")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(HabitTeal.copy(alpha = if (isEInk) 0.15f else 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = null,
                                tint = effectiveTeal,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(
                                    language,
                                    "Tag tauschen / Bonus-Tag",
                                    "დღის გაცვლა / ბონუსი",
                                    "调换日期 / 奖励日",
                                    "Swap Day / Bonus Day",
                                    "Échanger / Jour bonus"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = FrequencyDisplayFontFamily,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (activeExceptionsCountOnDay > 0) {
                                    tr(
                                        language,
                                        "$activeExceptionsCountOnDay aktive Ausnahme(n) an diesem Tag",
                                        "$activeExceptionsCountOnDay აქტიური გამონაკლისი",
                                        "今日有 $activeExceptionsCountOnDay 项例外设置",
                                        "$activeExceptionsCountOnDay active exception(s) on this day",
                                        "$activeExceptionsCountOnDay exception(s) active(s) ce jour"
                                    )
                                } else {
                                    tr(
                                        language,
                                        "Gewohnheit außerplanmäßig für diesen Tag einplanen",
                                        "ჩვევის დაგეგმვა თავისუფალ დღეს",
                                        "将未安排的习惯移至或添加到今天",
                                        "Schedule an unscheduled habit for this day",
                                        "Planifier une habitude non prévue ce jour"
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FrequencyBodyFontFamily,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = TextPrimary.copy(alpha = 0.65f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Surface(
                onClick = onStartReorder,
                shape = FrequencyShapes.CardShape,
                border = cardBorder,
                color = if (isEInk) palette.cardBg else palette.elevatedBg,
                modifier = Modifier.fillMaxWidth().testTag("btn_reorder_habits")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(if (isEInk) Color(0xFFE4E4E7) else TextSecondary.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(language, "Reihenfolge anpassen", "თანმიმდევრობის შეცვლა", "调整排序", "Reorder Habits", "Réorganiser les habitudes"),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FrequencyDisplayFontFamily,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = tr(language, "Gewohnheiten nach oben oder unten verschieben", "ჩვევების ზემოთ ან ქვემოთ გადაადგილება", "上下移动自定义习惯展示顺序", "Move habits up or down", "Déplacer les habitudes vers le haut ou le bas"),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FrequencyBodyFontFamily,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = TextPrimary.copy(alpha = 0.65f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
