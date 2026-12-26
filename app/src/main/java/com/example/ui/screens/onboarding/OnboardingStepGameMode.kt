package com.example.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tr
import com.example.ui.*
import com.example.ui.components.InfoIconButton
import com.example.ui.theme.*
import com.frequent.habits.R

@Composable
fun OnboardingStepGameMode(
    language: String,
    viewModel: HabitsViewModel,
    isActivePage: Boolean = true
) {
    val gameMode by viewModel.gameMode.collectAsStateWithLifecycle()
    val storyModeCompleted by viewModel.storyModeCompleted.collectAsStateWithLifecycle()
    val storyModeExited by viewModel.storyModeExited.collectAsStateWithLifecycle()
    val hasCompletedInitialOnboarding by viewModel.hasCompletedInitialOnboarding.collectAsStateWithLifecycle()
    val allHabits by viewModel.allHabits.collectAsStateWithLifecycle()
    val archivedHabits by viewModel.archivedHabits.collectAsStateWithLifecycle()
    val disciplineSettings by viewModel.disciplineSettings.collectAsStateWithLifecycle()
    val storyTargetRate = disciplineSettings.defaultChallengeSuccessRate
    val accentColorName by viewModel.accentColorName.collectAsStateWithLifecycle()
    val accentColor = remember(accentColorName) { HabitIconMapping.getColor(accentColorName) }
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = if (isEInk) palette.accentLuminous else accentColor
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White

    var showInfoDialog by remember { mutableStateOf(false) }
    var showConfirmExitStory by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    val hasExistingHabits = allHabits.isNotEmpty() || archivedHabits.isNotEmpty()
    val isStorySelected = gameMode == "STORY"
    val isFreeLocked = hasExistingHabits && isStorySelected
    val isStoryLocked = storyModeCompleted || storyModeExited ||
        (hasCompletedInitialOnboarding && !isStorySelected) ||
        (hasExistingHabits && !isStorySelected)

    var revealed by remember(isEInk) { mutableStateOf(isEInk) }
    LaunchedEffect(isActivePage, isEInk) {
        if (isActivePage || isEInk) revealed = true
    }

    val section1Progress by animateFloatAsState(
        targetValue = if (revealed || isEInk) 1f else 0f,
        animationSpec = if (isEInk) tween(0) else tween(420, delayMillis = 50, easing = FastOutSlowInEasing),
        label = "gamemode_section1"
    )
    val section2Progress by animateFloatAsState(
        targetValue = if (revealed || isEInk) 1f else 0f,
        animationSpec = if (isEInk) tween(0) else tween(460, delayMillis = 150, easing = FastOutSlowInEasing),
        label = "gamemode_section2"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 18.dp)
    ) {
        OnboardingPageHeader(
            title = tr(
                language,
                "Dein Modus & Tempo",
                "შენი რეჟიმი და ტემპი",
                "选择模式与节奏",
                "Your Mode & Pace",
                "Votre mode & rythme"
            ),
            subtitle = tr(
                language,
                "Wie startest du und wie streng darf das System sein?",
                "როგორ იწყებ და რამდენად მკაცრი გსურს იყოს სისტემა?",
                "定制你的开局方式与日常规则强度",
                "Set how you begin and how strict your rules feel",
                "Définissez votre départ et l'intensité de vos règles"
            ),
            palette = palette,
            trailingAction = {
                InfoIconButton(
                    title = tr(
                        language,
                        "Informationen zum Spielmodus",
                        "ინფორმაცია თამაშის რეჟიმზე",
                        "关于游戏模式",
                        "Game mode info",
                        "Infos sur le mode de jeu"
                    ),
                    explanation = "",
                    onClick = { _, _ -> showInfoDialog = true },
                    accentColor = accentColor,
                    modifier = Modifier.testTag("game_mode_info_icon")
                )
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // SECTION 1: Sleek Segmented Switch + Dynamic Mode Spotlight Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    if (!isEInk) {
                        alpha = section1Progress
                        translationY = (1f - section1Progress) * 14.dp.toPx()
                    }
                },
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Segmented capsule switch
            Surface(
                shape = FrequencyShapes.PillShape,
                color = if (isEInk) palette.cardBg else palette.elevatedBg,
                border = BorderStroke(
                    width = if (isEInk) 1.5.dp else 1.dp,
                    color = palette.border
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ModeSegmentTab(
                        title = tr(language, "Freies Spiel", "თავისუფალი", "自由模式", "Free Play", "Jeu libre"),
                        iconRes = R.drawable.ic_all_inclusive,
                        selected = !isStorySelected,
                        locked = isFreeLocked,
                        accentColor = accentColor,
                        effectiveAccent = effectiveAccent,
                        onAccent = onAccent,
                        palette = palette,
                        isEInk = isEInk,
                        onClick = {
                            if (!isFreeLocked) {
                                if (hasCompletedInitialOnboarding && gameMode == "STORY") {
                                    showConfirmExitStory = true
                                } else {
                                    viewModel.setGameMode("FREE", allowFromOnboarding = true)
                                }
                            }
                        },
                        testTag = "onboarding_mode_free",
                        modifier = Modifier.weight(1f)
                    )
                    ModeSegmentTab(
                        title = tr(language, "Story-Modus", "Story რეჟიმი", "故事模式", "Story Mode", "Mode Histoire"),
                        iconRes = R.drawable.ic_gamepad,
                        selected = isStorySelected,
                        locked = isStoryLocked,
                        accentColor = accentColor,
                        effectiveAccent = effectiveAccent,
                        onAccent = onAccent,
                        palette = palette,
                        isEInk = isEInk,
                        onClick = {
                            if (!isStoryLocked) {
                                viewModel.setGameMode("STORY", allowFromOnboarding = true)
                            }
                        },
                        testTag = "onboarding_mode_story",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Dynamic Spotlight Card explaining the active mode cleanly
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .frequencyCardSurface(
                        palette = palette,
                        shape = FrequencyShapes.HeroCardShape,
                        accentTint = accentColor,
                        tintStrength = if (isEInk) 0.04f else 0.065f
                    )
            ) {
                val content = @Composable { story: Boolean ->
                    if (!story) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = tr(
                                        language,
                                        "Volle Kontrolle ab Tag 1",
                                        "სრული თავისუფლება პირველივე დღიდან",
                                        "从第一天起完全掌控",
                                        "Full control from day one",
                                        "Liberté totale dès le 1er jour"
                                    ),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = FrequencyShapes.PillShape,
                                    color = accentColor.copy(alpha = if (isEInk) 0.10f else 0.15f),
                                    border = BorderStroke(
                                        1.dp,
                                        effectiveAccent.copy(alpha = if (isEInk) 0.5f else 0.35f)
                                    )
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AllInclusive,
                                            contentDescription = null,
                                            tint = effectiveAccent,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = tr(language, "Ohne Limit", "ულიმიტო", "无上限", "No limit", "Sans limite"),
                                            fontFamily = FrequencyDisplayFontFamily,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = effectiveAccent
                                        )
                                    }
                                }
                            }
                            Text(
                                text = tr(
                                    language,
                                    "Erstelle direkt so viele Gewohnheiten, Ordner und Routinen wie du möchtest — ohne Freischalt-Schritte.",
                                    "შექმენი რამდენი ჩვევა და საქაღალდეც გსურს შეზღუდვის გარეშე.",
                                    "自由创建任意数量的习惯、文件夹与日常安排，无需逐步解锁。",
                                    "Create as many habits, folders, and routines as you like right away — no unlock gates.",
                                    "Créez autant d'habitudes et de dossiers que vous le souhaitez dès maintenant."
                                ),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                color = palette.mutedMeta,
                                lineHeight = 18.sp
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = tr(
                                        language,
                                        "Schrittweise zur Routine",
                                        "ნაბიჯ-ნაბიჯ სტაბილურ რუტინამდე",
                                        "循序渐进养成稳固习惯",
                                        "Step-by-step mastery",
                                        "Progression pas à pas"
                                    ),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "≥ $storyTargetRate%",
                                    fontFamily = FrequencySerifFontFamily,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    color = effectiveAccent
                                )
                            }

                            // Visual 3-Slot Progression Strip
                            StoryProgressionTrack(
                                language = language,
                                effectiveAccent = effectiveAccent,
                                palette = palette,
                                isEInk = isEInk
                            )

                            Text(
                                text = tr(
                                    language,
                                    "Starte mit 1 Fokus-Gewohnheit und schalte bei ≥ {rate}% Erfolgsquote bis zu 3 Slots frei.",
                                    "დაიწყე 1 მთავარი ჩვევით და გახსენი 3-მდე სლოტი ≥ {rate}% შედეგით.",
                                    "从 1 个核心习惯起步，达成 ≥ {rate}% 即可逐步解锁至 3 个槽位。",
                                    "Begin with 1 keystone habit and unlock up to 3 slots by holding a ≥ {rate}% rate.",
                                    "Commencez avec 1 habitude clé et débloquez jusqu'à 3 emplacements à ≥ {rate}%."
                                ).replace("{rate}", storyTargetRate.toString()),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                color = palette.mutedMeta,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                if (isEInk) {
                    content(isStorySelected)
                } else {
                    AnimatedContent(
                        targetState = isStorySelected,
                        transitionSpec = {
                            (fadeIn(tween(240, delayMillis = 40)) +
                                slideInVertically(tween(260, easing = FastOutSlowInEasing)) { it / 8 })
                                .togetherWith(
                                    fadeOut(tween(150)) +
                                        slideOutVertically(tween(180)) { -it / 10 }
                                )
                        },
                        label = "game_mode_spotlight"
                    ) { story ->
                        content(story)
                    }
                }
            }

            if (hasExistingHabits && (isFreeLocked || isStoryLocked)) {
                Text(
                    text = tr(
                        language,
                        "Hinweis: Der Modus kann nicht mehr gewechselt werden, da du bereits Gewohnheiten angelegt hast.",
                        "შენიშვნა: რეჟიმის შეცვლა შეუძლებელია, რადგან უკვე გაქვს შექმნილი ჩვევები.",
                        "提示：你已创建了习惯，无法在此更改模式。",
                        "Note: The mode cannot be switched because you already have habits.",
                        "Note : le mode ne peut plus être changé car vous avez déjà des habitudes."
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = palette.mutedMeta,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else if (isStoryLocked) {
                Text(
                    text = tr(
                        language,
                        "Hinweis: Der Story-Modus ist nur beim ersten App-Start wählbar.",
                        "შენიშვნა: Story რეჟიმი ხელმისაწვდომია მხოლოდ პირველი დაწყებისას.",
                        "提示：故事模式仅可在首次初始设置时选择。",
                        "Note: Story Mode is available during initial setup only.",
                        "Note : le Mode Histoire est disponible uniquement au premier lancement."
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = palette.mutedMeta,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // SECTION 2: Interactive Frequency Spectrum Preset Picker
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    if (!isEInk) {
                        alpha = section2Progress
                        translationY = (1f - section2Progress) * 18.dp.toPx()
                    }
                }
        ) {
            OnboardingFrequencyPresetSection(
                language = language,
                accentColor = accentColor,
                viewModel = viewModel
            )
        }
    }

    if (showConfirmExitStory) {
        Dialog(onDismissRequest = { showConfirmExitStory = false }) {
            FrequencyDialogSurface(
                accentColor = accentColor,
                modifier = Modifier.fillMaxWidth()
            ) { _ ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = tr(
                            language,
                            "Ins Freie Spiel wechseln?",
                            "თავისუფალ თამაშზე გადასვლა?",
                            "切换至自由模式？",
                            "Switch to Free Play?",
                            "Passer en Jeu libre ?"
                        ),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = tr(
                            language,
                            "Dieser Wechsel ist dauerhaft. Du kannst danach alle Gewohnheiten ohne Slot-Limit anlegen, aber nicht mehr in den Story-Modus zurückkehren.",
                            "ეს ცვლილება სამუდამოა — Story რეჟიმში დაბრუნება შეუძლებელი იქნება.",
                            "此操作不可撤销。切换后将解除槽位限制，但无法再返回故事模式。",
                            "This switch is permanent. You will unlock unlimited habits, but you cannot return to Story Mode.",
                            "Ce changement est définitif. Vous ne pourrez plus revenir au Mode Histoire."
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedMeta,
                        lineHeight = 18.sp
                    )
                    FrequencyDialogButtons(
                        dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                        confirmText = tr(language, "Dauerhaft wechseln", "გადართვა", "确认切换", "Switch permanently", "Confirmer"),
                        onDismiss = { showConfirmExitStory = false },
                        onConfirm = {
                            viewModel.leaveStoryModePermanently()
                            showConfirmExitStory = false
                        },
                        accentColor = accentColor
                    )
                }
            }
        }
    }

    if (showInfoDialog) {
        GameModeWhyDialog(
            language = language,
            accentColor = accentColor,
            palette = palette,
            onDismiss = { showInfoDialog = false }
        )
    }
}

@Composable
private fun ModeSegmentTab(
    title: String,
    iconRes: Int,
    selected: Boolean,
    locked: Boolean,
    accentColor: Color,
    effectiveAccent: Color,
    onAccent: Color,
    palette: FrequencyPalette,
    isEInk: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        selected && isEInk -> effectiveAccent
        selected -> accentColor.copy(alpha = 0.20f)
        else -> Color.Transparent
    }
    val contentColor = when {
        locked -> palette.mutedMeta.copy(alpha = 0.6f)
        selected && isEInk -> onAccent
        selected -> TextPrimary
        else -> palette.mutedMeta
    }
    val iconTint = when {
        locked -> palette.mutedMeta.copy(alpha = 0.6f)
        selected && isEInk -> onAccent
        selected -> palette.accentLuminous
        else -> palette.mutedMeta
    }

    Surface(
        shape = FrequencyShapes.PillShape,
        color = bgColor,
        border = if (selected && !isEInk) {
            BorderStroke(1.2.dp, effectiveAccent.copy(alpha = 0.65f))
        } else null,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(FrequencyShapes.PillShape)
            .clickable(enabled = !locked, onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (locked) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
private fun StoryProgressionTrack(
    language: String,
    effectiveAccent: Color,
    palette: FrequencyPalette,
    isEInk: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        StorySlotChip(
            number = "1",
            label = tr(language, "Start", "სტარტი", "起步", "Start", "Départ"),
            active = true,
            effectiveAccent = effectiveAccent,
            palette = palette,
            isEInk = isEInk
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.5.dp)
                .background(effectiveAccent.copy(alpha = if (isEInk) 0.5f else 0.45f))
        )
        StorySlotChip(
            number = "2",
            label = tr(language, "Slot 2", "სლოტი 2", "槽位 2", "Slot 2", "Niv. 2"),
            active = false,
            effectiveAccent = effectiveAccent,
            palette = palette,
            isEInk = isEInk
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.5.dp)
                .background(palette.border)
        )
        StorySlotChip(
            number = "3",
            label = tr(language, "Slot 3", "სლოტი 3", "槽位 3", "Slot 3", "Niv. 3"),
            active = false,
            effectiveAccent = effectiveAccent,
            palette = palette,
            isEInk = isEInk
        )
    }
}

@Composable
private fun StorySlotChip(
    number: String,
    label: String,
    active: Boolean,
    effectiveAccent: Color,
    palette: FrequencyPalette,
    isEInk: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(
                    if (active) effectiveAccent.copy(alpha = if (isEInk) 0.16f else 0.22f)
                    else palette.elevatedBg,
                    CircleShape
                )
                .border(
                    width = 1.2.dp,
                    color = if (active) effectiveAccent else palette.border,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (active) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = effectiveAccent,
                    modifier = Modifier.size(12.dp)
                )
            } else {
                Text(
                    text = number,
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.mutedMeta
                )
            }
        }
        Text(
            text = label,
            fontFamily = FrequencyBodyFontFamily,
            fontSize = 11.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
            color = if (active) TextPrimary else palette.mutedMeta
        )
    }
}

@Composable
private fun GameModeWhyDialog(
    language: String,
    accentColor: Color,
    palette: FrequencyPalette,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            modifier = Modifier.fillMaxWidth()
        ) { _ ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_brain),
                    contentDescription = null,
                    tint = palette.accentLuminous,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    text = tr(
                        language,
                        "Warum mit 1 Gewohnheit starten?",
                        "რატომ 1 ჩვევა?",
                        "为什么从1个习惯开始？",
                        "Why Start with 1 Habit?",
                        "Pourquoi commencer avec 1 habitude ?"
                    ),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = tr(
                            language,
                            "Studien der Verhaltenspsychologie belegen: Wer mit nur einer Gewohnheit beginnt, hat eine 3-mal höhere Erfolgsquote. Zu viele Routinen gleichzeitig überfordern das Gehirn und führen schnell zum Abbruch.",
                            "კვლევები ადასტურებს: მხოლოდ 1 ჩვევით დაწყება 3-ჯერ ზრდის წარმატებას. ერთდროულად ბევრი რუტინა იწვევს გადაღლას.",
                            "行为心理学研究表明：从仅仅一个习惯开始的人，成功率高出3倍。一次尝试建立过多习惯容易导致大脑认知超载并迅速放弃。",
                            "Studies in behavioral psychology show: People who start with just one habit are 3x more likely to succeed. Attempting too many changes at once quickly leads to cognitive overload and quitting.",
                            "Les études de psychologie comportementale montrent que commencer avec une seule habitude multiplie par 3 les chances de succès. Trop de routines simultanées surchargent le cerveau."
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 21.sp,
                        color = palette.mutedMeta
                    )
                    Text(
                        text = tr(
                            language,
                            "• Willenskraft ist endlich: Jede Entscheidung verbraucht mentale Energie. Wer 5 neue Gewohnheiten gleichzeitig erzwingen will, erleidet rasch Decision Fatigue und bricht ab.\n\n• Neuronale Bahnen: Das menschliche Gehirn benötigt 30 bis 66 Tage fokussierte Wiederholung, um neue Verhaltensmuster tief im Unterbewusstsein zu verankern.\n\n• Der Domino-Effekt: Wenn du eine Schlüsselgewohnheit (z.B. Sport, Meditation oder Lesen) gemeistert hast, stärkt dieser Erfolg deine Selbstwirksamkeit – nachfolgende Gewohnheiten fallen danach um ein Vielfaches leichter.\n\n• Story-Modus: Genau deshalb führt dich der Story-Modus Schritt für Schritt von 1 Gewohnheit zu stabilen, lebenslangen Routinen!",
                            "• ნებისყოფა სასრულია: ერთდროულად 5 ახალი ჩვევა იწვევს ენერგიის ამოწურვას.\n\n• ნეირონული გზები: ტვინს სჭირდება 30-დან 66 დღემდე ფოკუსირებული გამეორება ავტომატიზაციისთვის.\n\n• დომინოს ეფექტი: ერთი ჩვევის დაუფლების შემდეგ, შემდეგი ბევრად მარტივი ხდება!\n\n• Story Mode ზუსტად ამ პრინციპით მიგიყვანთ წარმატებამდე!",
                            "• 意志力是有限资源：试图同时建立5个新习惯通常会在2周内因决策疲劳而放弃。\n\n• 神经回路建立：大脑需要平均30至66天的专注重复，才能将新习惯内化为无意识的自动行为。\n\n• 多米诺骨牌效应：当你攻克了一个核心习惯，后续的新习惯建立将变得容易数倍。\n\n• Story 模式正是基于该科学原理，带你稳步迈向持久成功！",
                            "• Willpower is finite: Trying to force 5 new habits at once quickly results in mental exhaustion and abandonment.\n\n• Neural pathways: The brain requires 30 to 66 days of continuous repetition to wire a new behavior into the subconscious.\n\n• The Domino Effect: Mastering one keystone habit drastically boosts self-efficacy, making subsequent habits much easier to build.\n\n• Story Mode: This is why Story Mode guides you step by step from 1 habit to sustainable routines!",
                            "• La volonté est limitée : forcer 5 nouvelles habitudes en même temps entraîne rapidement une fatigue décisionnelle.\n\n• Circuits neuronaux : le cerveau a besoin de 30 à 66 jours de répétition ciblée pour ancrer un nouveau comportement.\n\n• L'effet domino : maîtriser une habitude clé renforce la confiance en soi et facilite toutes les suivantes.\n\n• Mode Histoire : c'est pourquoi le Mode Histoire vous guide pas à pas d'une seule habitude vers des routines durables !"
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 20.sp,
                        color = palette.mutedMeta
                    )
                }
                FrequencyPrimaryButton(
                    text = tr(language, "Verstanden", "გასაგებია", "明白了", "Got it", "Compris"),
                    onClick = onDismiss,
                    accentColor = accentColor,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
