package com.example.ui.screens.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.data.PauseCreditState
import com.example.tr
import com.example.getLocalizedUnit
import com.example.ui.HabitIconMapping
import com.example.ui.components.StandardSheetDragHandle
import com.example.ui.screens.settings.formatHabitMetaSubtitle
import com.example.ui.theme.*
import com.frequent.habits.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitActionBottomSheet(
    habit: Habit,
    language: String,
    isPausedOnSelectedDate: Boolean,
    isMinimalViableOnSelectedDate: Boolean,
    onTogglePause: () -> Unit,
    onToggleMinimalViable: () -> Unit,
    onEditHabit: () -> Unit,
    onArchiveHabit: () -> Unit,
    onDeleteHabit: () -> Unit,
    onStartReorder: (() -> Unit)? = null,
    allFolders: List<HabitFolder> = emptyList(),
    onMoveToFolder: ((folderId: Int?) -> Unit)? = null,
    onCreateFolderAndMove: (() -> Unit)? = null,
    isExceptionOnSelectedDate: Boolean = false,
    isBonusExceptionOnSelectedDate: Boolean = false,
    isSwappedOutOnSelectedDate: Boolean = false,
    onRemoveExceptionForDate: (() -> Unit)? = null,
    onOpenScheduleException: (() -> Unit)? = null,
    pauseCreditState: PauseCreditState = PauseCreditState(),
    selectedDateStr: String = "",
    hasAnyPausedHabitOnSelectedDate: Boolean = false,
    isSickOnSelectedDate: Boolean = false,
    accentColor: Color = PrimaryViolet,
    onDismiss: () -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val rawHabitColor = HabitIconMapping.getColor(habit.color)
    val habitColor = if (isEInk && rawHabitColor.red * 0.3f + rawHabitColor.green * 0.59f + rawHabitColor.blue * 0.11f > 0.62f) {
        androidx.compose.ui.graphics.lerp(rawHabitColor, Color.Black, 0.32f)
    } else rawHabitColor
    val effectivePrimary = palette.accentLuminous
    val effectiveGreen = if (isEInk) Color(0xFF047857) else SuccessGreen
    val effectiveOrange = HabitOrange
    val effectiveRed = FailedRed
    val effectiveTeal = if (isEInk) Color(0xFF0F766E) else HabitTeal
    val cardBorder = BorderStroke(if (isEInk) 1.5.dp else 1.dp, palette.border)
    val hasMinimalViableConfig = (habit.minimalViableValue != null && habit.minimalViableValue > 0f) || habit.minimalViableText.isNotBlank()
    val supportsScheduleException = com.example.data.HabitScheduleExceptionHelper.supportsScheduleException(habit)
    var showFolderPicker by remember { mutableStateOf(false) }
    val currentFolder = remember(allFolders, habit.folderId) {
        allFolders.find { it.id == habit.folderId }
    }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(rawHabitColor.copy(alpha = if (isEInk) 0.14f else 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = HabitIconMapping.getIcon(habit.icon),
                        contentDescription = habit.name,
                        tint = habitColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = habit.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = FrequencyDisplayFontFamily,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = formatHabitMetaSubtitle(habit, language),
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FrequencyBodyFontFamily,
                        color = habitColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            HorizontalDivider(color = palette.borderSubtle)
            if (isExceptionOnSelectedDate && onRemoveExceptionForDate != null) {
                com.example.ui.components.HabitActionExceptionButton(
                    language = language,
                    isBonusDay = isBonusExceptionOnSelectedDate,
                    isSwappedOutDay = isSwappedOutOnSelectedDate,
                    onRemoveException = onRemoveExceptionForDate
                )
            }
            if (supportsScheduleException && onOpenScheduleException != null) {
                Surface(
                    onClick = onOpenScheduleException,
                    shape = FrequencyShapes.CardShape,
                    border = cardBorder,
                    color = if (isEInk) palette.cardBg else palette.elevatedBg,
                    modifier = Modifier.fillMaxWidth().testTag("btn_habit_schedule_exception_action")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(40.dp).background(HabitTeal.copy(alpha = if (isEInk) 0.14f else 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.SwapHoriz, contentDescription = null, tint = effectiveTeal, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(language, "Tag verschieben / Bonus-Tag", "დღის გადატანა / ბონუსი", "调换日期 / 奖励日", "Move Day / Bonus Day", "Déplacer / Jour bonus"),
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = FrequencyDisplayFontFamily,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = tr(
                                    language,
                                    "Termin auf einen anderen Tag legen oder Bonus-Tag setzen",
                                    "დღის გადატანა ან ბონუს დღის დამატება",
                                    "将原定日期移至其他天或添加奖励日",
                                    "Move scheduled day or add an extra bonus day",
                                    "Déplacer un jour prévu ou ajouter un jour bonus"
                                ),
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
            if (hasMinimalViableConfig && !isSwappedOutOnSelectedDate) {
                Surface(
                    onClick = onToggleMinimalViable,
                    shape = FrequencyShapes.CardShape,
                    border = cardBorder,
                    color = when {
                        isMinimalViableOnSelectedDate -> palette.accent.copy(alpha = if (isEInk) 0.14f else 0.2f)
                        else -> palette.accent.copy(alpha = if (isEInk) 0.08f else 0.1f)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("btn_toggle_minimal_viable_habit")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(40.dp).background(
                                when {
                                    isMinimalViableOnSelectedDate -> palette.accent.copy(alpha = if (isEInk) 0.22f else 0.35f)
                                    else -> palette.accent.copy(alpha = if (isEInk) 0.14f else 0.2f)
                                },
                                CircleShape
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Bolt, contentDescription = null, tint = effectivePrimary, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isMinimalViableOnSelectedDate) {
                                    tr(language, "Minimal Viable Version deaktivieren", "მინიმალური ვერსიის გაუქმება", "停用最小可行版本", "Deactivate Minimal Viable Version", "Désactiver la version minimale")
                                } else {
                                    tr(language, "Minimal Viable Version aktivieren", "მინიმალური ვერსიის გააქტიურება", "启用最小可行版本", "Activate Minimal Viable Version", "Activer la version minimale")
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = FrequencyDisplayFontFamily,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isMinimalViableOnSelectedDate) {
                                    tr(language, "Vollen Zielwert für heute wiederherstellen", "სრული მიზნის აღდგენა დღეს", "今日恢复完整目标值", "Restore full target value for today", "Rétablir l'objectif complet aujourd'hui")
                                } else {
                                    if (habit.type == "NUMBER" && habit.minimalViableValue != null) {
                                        val minValStr = if (habit.minimalViableValue % 1f == 0f) habit.minimalViableValue.toInt().toString() else habit.minimalViableValue.toString()
                                        val unitStr = if (habit.unit.isNotEmpty()) " ${getLocalizedUnit(habit.unit, language)}" else ""
                                        tr(language, "Zielwert für heute auf $minValStr$unitStr reduzieren", "მიზნის შემცირება: $minValStr$unitStr", "今日目标降低为 $minValStr$unitStr", "Reduce target for today to $minValStr$unitStr", "Réduire l'objectif d'aujourd'hui à $minValStr$unitStr")
                                    } else if (habit.minimalViableText.isNotBlank()) {
                                        habit.minimalViableText
                                    } else {
                                        tr(language, "Einstiegshürde für heute auf das Minimum senken", "მინიმალური ვერსიის გამოყენება დღეს", "今日降低至最小可行版本", "Lower effort to minimum viable version for today", "Réduire l'effort à la version minimale aujourd'hui")
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FrequencyBodyFontFamily,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            if (!isSwappedOutOnSelectedDate) {
                val isNormalPaused = isPausedOnSelectedDate && !isSickOnSelectedDate
                val isEarnedMode = pauseCreditState.isEarnedMode
                val isHabitAlreadyCharged = pauseCreditState.isHabitCharged(selectedDateStr, habit.id)
                val canPauseNow = !isSickOnSelectedDate && (isNormalPaused || pauseCreditState.canPauseHabit(selectedDateStr, habit.id))
                val pauseAccent = when {
                    isNormalPaused -> SuccessGreen
                    !canPauseNow -> TextSecondary
                    else -> HabitOrange
                }
                val pauseIconTint = when {
                    isNormalPaused -> effectiveGreen
                    !canPauseNow -> palette.mutedMeta
                    else -> effectiveOrange
                }
                val pauseSubtitle = when {
                    isSickOnSelectedDate -> tr(
                        language,
                        "Krankheitstag aktiv — beende ihn über den Tagesfortschrittsbalken",
                        "ავადმყოფობის დღე აქტიურია",
                        "病假模式已开启 — 请在今日进度条中取消",
                        "Sick Day active — end it from the day progress bar",
                        "Jour maladie actif — terminez-le depuis la barre du jour"
                    )
                    isNormalPaused -> tr(language, "Gewohnheit wieder aktiv setzen (Gutschein zurück)", "ჩვევის ხელახლა გააქტიურება დღეს", "恢复为正常打卡状态（退回额度）", "Mark habit active again (refund credit)", "Réactiver l'habitude (crédit remboursé)")
                    isEarnedMode && !canPauseNow -> {
                        val daysLeft = pauseCreditState.daysUntilNextCredit
                        tr(
                            language,
                            "Kein Gutschein verfügbar — noch $daysLeft Perfect Days",
                            "პაუზა არ არის — დარჩა $daysLeft Perfect Day",
                            "暂无可用暂停额度 — 还需 $daysLeft 个完美日",
                            "No credit available — $daysLeft Perfect Days left",
                            "Aucun crédit dispo — encore $daysLeft Perfect Days"
                        )
                    }
                    isEarnedMode && isHabitAlreadyCharged -> tr(
                        language,
                        "Bereits freigeschaltet (kein weiterer Gutschein nötig)",
                        "ამ დღეს კრედიტი უკვე გამოყენებულია",
                        "已解锁（不再重复扣除）",
                        "Already unlocked (no extra credit)",
                        "Déjà débloqué (sans crédit sup.)"
                    )
                    isEarnedMode -> tr(
                        language,
                        "Skip: Kostet 1 Gutschein (${pauseCreditState.availableCredits}/${pauseCreditState.maxCredits}) · Krankheitstag im Tagesfortschritt",
                        "ღირს 1 პაუზის კრედიტი (${pauseCreditState.availableCredits}/${pauseCreditState.maxCredits})",
                        "跳过：消耗 1 次额度（当前 ${pauseCreditState.availableCredits}/${pauseCreditState.maxCredits}）· 病假在今日进度条开启",
                        "Skip: costs 1 credit (${pauseCreditState.availableCredits}/${pauseCreditState.maxCredits}) · Sick Day in day progress bar",
                        "Coûte 1 crédit (${pauseCreditState.availableCredits}/${pauseCreditState.maxCredits} dispo)"
                    )
                    else -> tr(
                        language,
                        "Skip mit unbegrenzten Pausen (∞) · Krankheitstag im Tagesfortschritt",
                        "ჩვევის გამოტოვება დღეს (∞)",
                        "无限暂停跳过 (∞) · 病假在今日进度条开启",
                        "Skip with unlimited pauses (∞) · Sick Day in day progress bar",
                        "Passer avec pauses illimitées (∞)"
                    )
                }

                Surface(
                    onClick = onTogglePause,
                    enabled = canPauseNow,
                    shape = FrequencyShapes.CardShape,
                    border = cardBorder,
                    color = if (canPauseNow) {
                        pauseAccent.copy(alpha = if (isEInk) 0.09f else 0.12f)
                    } else {
                        palette.elevatedBg.copy(alpha = if (isEInk) 1f else 0.6f)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("btn_toggle_pause_habit")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(40.dp).background(
                                pauseAccent.copy(alpha = if (isEInk) 0.15f else 0.2f),
                                CircleShape
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when {
                                    isNormalPaused -> Icons.Default.PlayArrow
                                    !canPauseNow -> Icons.Default.Lock
                                    else -> Icons.Default.Pause
                                },
                                contentDescription = null,
                                tint = pauseIconTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isNormalPaused) {
                                    tr(language, "Fortsetzen (Heute)", "გაგრძელება (დღეს)", "恢复（今日）", "Resume (Today)", "Reprendre (aujourd'hui)")
                                } else {
                                    tr(language, "Pausieren / Skip (Heute)", "დაპაუზება (დღეს)", "暂停 / 跳过（今日）", "Pause / Skip (Today)", "Mettre en pause (aujourd'hui)")
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = FrequencyDisplayFontFamily,
                                color = if (canPauseNow) TextPrimary else TextSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = pauseSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FrequencyBodyFontFamily,
                                color = TextSecondary
                            )
                        }
                        if (!isNormalPaused) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = FrequencyShapes.ChipShape,
                                color = pauseAccent.copy(alpha = if (isEInk) 0.14f else 0.2f)
                            ) {
                                Text(
                                    text = pauseCreditState.badgeText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = pauseIconTint,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                onClick = onEditHabit,
                shape = FrequencyShapes.CardShape,
                border = cardBorder,
                color = if (isEInk) palette.cardBg else palette.elevatedBg,
                modifier = Modifier.fillMaxWidth().testTag("btn_edit_habit")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(40.dp).background(palette.accent.copy(alpha = if (isEInk) 0.14f else 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = effectivePrimary, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(language, "Bearbeiten", "რედაქტირება", "编辑", "Edit", "Modifier"),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FrequencyDisplayFontFamily,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = tr(language, "Name, Zielwert, Farbe oder Rhythmus anpassen", "სახელის, მიზნის, ფერის შეცვლა", "调整名称、目标值、颜色或执行周期", "Edit name, target value, color or schedule", "Modifier le nom, l'objectif, la couleur ou le rythme"),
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

            if (onMoveToFolder != null) {
                Surface(
                    onClick = { showFolderPicker = !showFolderPicker },
                    shape = FrequencyShapes.CardShape,
                    border = cardBorder,
                    color = if (isEInk) palette.cardBg else palette.elevatedBg,
                    modifier = Modifier.fillMaxWidth().testTag("btn_assign_folder")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp).background(palette.accent.copy(alpha = if (isEInk) 0.14f else 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(painter = painterResource(id = R.drawable.ic_folder), contentDescription = "Folder", tint = effectivePrimary, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr(language, "In Ordner verschieben", "საქაღალდეში გადატანა", "移至文件夹", "Move to Folder", "Déplacer dans un dossier"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (currentFolder != null) {
                                        tr(language, "Aktuell: ${currentFolder.name}", "მიმდინარე: ${currentFolder.name}", "当前: ${currentFolder.name}", "Current: ${currentFolder.name}", "Actuel : ${currentFolder.name}")
                                    } else {
                                        tr(language, "Keinem Ordner zugeordnet", "არ არის საქაღალდეში", "未分配文件夹", "No folder assigned", "Aucun dossier attribué")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FrequencyBodyFontFamily,
                                    color = TextSecondary
                                )
                            }
                            Icon(
                                imageVector = if (showFolderPicker) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = TextPrimary.copy(alpha = 0.78f),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        if (showFolderPicker) {
                            HorizontalDivider(color = palette.borderSubtle, thickness = 1.dp)
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    onClick = { onMoveToFolder(null); onDismiss() },
                                    shape = FrequencyShapes.ControlShape,
                                    color = if (habit.folderId == null) (if (isEInk) palette.elevatedBg else palette.accent.copy(alpha = 0.15f)) else Color.Transparent,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Icon(imageVector = Icons.Default.Close, contentDescription = null, tint = if (habit.folderId == null) effectivePrimary else TextSecondary, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = tr(language, "Kein Ordner (Herausnehmen)", "საქაღალდის გარეშე", "无文件夹（移出）", "No Folder (Remove from folder)", "Aucun dossier (retirer)"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontFamily = FrequencyDisplayFontFamily,
                                            color = if (habit.folderId == null) effectivePrimary else TextPrimary,
                                            fontWeight = if (habit.folderId == null) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }

                                allFolders.forEach { folder ->
                                    val rawFolderColor = HabitIconMapping.getColor(folder.color)
                                    val fColor = if (isEInk && rawFolderColor.red * 0.3f + rawFolderColor.green * 0.59f + rawFolderColor.blue * 0.11f > 0.62f) {
                                        androidx.compose.ui.graphics.lerp(rawFolderColor, Color.Black, 0.32f)
                                    } else rawFolderColor
                                    val isCurrent = folder.id == habit.folderId
                                    Surface(
                                        onClick = { onMoveToFolder(folder.id); onDismiss() },
                                        shape = FrequencyShapes.ControlShape,
                                        color = if (isCurrent) rawFolderColor.copy(alpha = if (isEInk) 0.12f else 0.15f) else Color.Transparent,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(rawFolderColor.copy(alpha = if (isEInk) 0.14f else 0.2f)), contentAlignment = Alignment.Center) {
                                                Icon(imageVector = HabitIconMapping.getIcon(folder.icon), contentDescription = null, tint = fColor, modifier = Modifier.size(16.dp))
                                            }
                                            Text(
                                                text = folder.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontFamily = FrequencyDisplayFontFamily,
                                                color = if (isCurrent) fColor else TextPrimary,
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (isCurrent) {
                                                Icon(imageVector = Icons.Default.Check, contentDescription = "Selected", tint = fColor, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }

                                if (onCreateFolderAndMove != null) {
                                    Surface(
                                        onClick = { onDismiss(); onCreateFolderAndMove() },
                                        shape = FrequencyShapes.ControlShape,
                                        color = Color.Transparent,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = effectivePrimary, modifier = Modifier.size(18.dp))
                                            Text(
                                                text = tr(language, "+ Neuen Ordner erstellen...", "+ ახალი საქაღალდე...", "+ 创建新文件夹...", "+ Create new folder...", "+ Créer un nouveau dossier..."),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontFamily = FrequencyDisplayFontFamily,
                                                color = effectivePrimary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (onStartReorder != null) {
                Surface(
                    onClick = { onDismiss(); onStartReorder() },
                    shape = FrequencyShapes.CardShape,
                    border = cardBorder,
                    color = if (isEInk) palette.cardBg else palette.elevatedBg,
                    modifier = Modifier.fillMaxWidth().testTag("btn_reorder_habits_action")
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(40.dp).background(if (isEInk) palette.elevatedBg else TextSecondary.copy(alpha = 0.15f), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(imageVector = Icons.Default.SwapVert, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(22.dp))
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

            Surface(
                onClick = onArchiveHabit,
                shape = FrequencyShapes.CardShape,
                border = cardBorder,
                color = if (isEInk) palette.cardBg else palette.elevatedBg,
                modifier = Modifier.fillMaxWidth().testTag("btn_archive_habit")
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).background(if (isEInk) palette.elevatedBg else TextSecondary.copy(alpha = 0.15f), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(imageVector = Icons.Default.Archive, contentDescription = "Archive", tint = TextPrimary, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(language, "Archivieren", "არქივაცია", "归档", "Archive", "Archiver"),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FrequencyDisplayFontFamily,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = tr(language, "Ausblenden, aber Historie und Logs behalten", "დამალვა ისტორიის შენარჩუნებით", "从主界面隐藏，但完整保留所有历史记录", "Hide from active list, preserve all logs", "Masquer de la liste active tout en conservant l'historique"),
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

            Surface(
                onClick = onDeleteHabit,
                shape = FrequencyShapes.CardShape,
                border = cardBorder,
                color = FailedRed.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth().testTag("btn_delete_habit")
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).background(FailedRed.copy(alpha = 0.15f), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = effectiveRed, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(language, "Löschen", "წაშლა", "删除", "Delete", "Supprimer"),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FrequencyDisplayFontFamily,
                            color = effectiveRed,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = tr(language, "Gewohnheit und alle Logs unwiderruflich entfernen", "სამუდამოდ წაშლა", "永久删除该习惯及其所有历史打卡数据", "Permanently remove habit and all its history", "Supprimer définitivement l'habitude et tout son historique"),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FrequencyBodyFontFamily,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = effectiveRed.copy(alpha = 0.78f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

