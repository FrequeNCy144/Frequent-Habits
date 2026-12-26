package com.example.ui.screens.today

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.tr
import com.example.ui.theme.*
import kotlinx.coroutines.launch

internal fun buildMissedDayGuideEntries(
    language: String,
    pendingWindowDays: Int
): List<LegendEntry> {
    return listOf(
        // Seite 1: Gelber Ring & Nachholfenster
        LegendEntry(
            type = LegendSymbolType.PAST_PENDING,
            category = LegendCategory.EMPTY_ACTIONABLE,
            badge = tr(
                language,
                "Nachholfenster · $pendingWindowDays Tage",
                "შევსების ფანჯარა · $pendingWindowDays დღე",
                "补录窗口 · $pendingWindowDays 天",
                "Catch-Up · $pendingWindowDays Days",
                "Fenêtre · $pendingWindowDays jours"
            ),
            title = tr(
                language,
                "1. Gestern verpasst? Nicht verloren!",
                "1. გუშინ გამოგრჩათ? ჯერ არ დაკარგულა!",
                "1. 昨天遗漏？还有挽回机会！",
                "1. Missed Yesterday? Not Lost!",
                "1. Un oubli hier ? Rien n'est perdu !"
            ),
            description = tr(
                language,
                "Hast du gestern eine Gewohnheit vergessen, wird sie nicht sofort rot gewertet. Sie bleibt bis zu $pendingWindowDays Tage gelb und nachholbar. Erst nach Ablauf dieser Frist zählt sie als verpasst.",
                "თუ გუშინ ჩვევა არ მონიშნეთ, ის მაშინვე წითლად არ ითვლება. ის $pendingWindowDays დღემდე ყვითლად რჩება — მხოლოდ ამ ვადის გასვლის შემდეგ ჩაითვლება გამოტოვებულად.",
                "昨天漏记的习惯不会立刻变红失败，而是保持黄色并保留 $pendingWindowDays 天补录期。只有超过此期限仍未处理，才会计为未达成。",
                "Missed logging yesterday? It won't turn red right away. It stays amber and catchable for up to $pendingWindowDays days — only after this window expires does it count as missed.",
                "Un oubli hier ? L'habitude ne passe pas au rouge tout de suite : elle reste ambre pendant $pendingWindowDays jours avant d'être comptée comme manquée."
            ),
            hint = tr(
                language,
                "Fenster anpassbar in Einstellungen → Tracking (1–30 Tage)",
                "ვადის შეცვლა: პარამეტრები → ტრეკინგი (1–30 დღე)",
                "可在「设置 → 追踪」调整窗口天数（1–30 天）",
                "Window adjustable in Settings → Tracking (1–30 days)",
                "Réglable dans Paramètres → Suivi (1–30 j)"
            )
        ),

        // Seite 2: Vier Optionen bei Gelb
        LegendEntry(
            type = LegendSymbolType.COMPLETED_TODAY,
            category = LegendCategory.LOGGED_STATE,
            badge = tr(
                language,
                "Tippen zum Klären",
                "შეეხეთ ასარჩევად",
                "点击自选",
                "Tap to Settle",
                "Toucher pour choisir"
            ),
            title = tr(
                language,
                "2. Vier Optionen für gelbe Tage",
                "2. ოთხი არჩევანი ყვითელი დღისთვის",
                "2. 黄色待办日的四种选项",
                "2. Four Choices for Amber Days",
                "2. Quatre options pour les jours ambre"
            ),
            description = tr(
                language,
                "Tippe auf den gelben Kreis oder die Gewohnheit, um den Tag festzulegen: Erledigt (✓), Ruhetag (🌙 bei erfülltem Wochen-/Monatsziel), Pause (⏸️ neutral bei Krankheit oder Urlaub) oder Verpasst (✕).",
                "შეეხეთ ყვითელ რგოლს ან ჩვევას დღის დასაზუსტებლად: შესრულებული (✓), დასვენების მთვარე (🌙 პერიოდული მიზნის შესრულებისას), პაუზა (⏸️ ნეიტრალური ავადმყოფობისას) ან გამოტოვებული (✕).",
                "点击黄色圆环或习惯条目以设定状态：已完成（✓）、休息日月亮（🌙 周期目标已满时可选）、暂停（⏸️ 生病或出差选中性跳过）或未达成（✕）。",
                "Tap the amber ring or habit to set the day: Done (✓), Rest Day (🌙 for periodic goals once completed), Pause (⏸️ neutral skip when sick), or Missed (✕).",
                "Touchez l'anneau ambre ou l'habitude : Fait (✓), Repos (🌙 pour objectifs périodiques atteints), Pause (⏸️ neutre si malade) ou Manqué (✕)."
            ),
            tapSteps = listOf(
                LegendTapStep(
                    LegendSymbolType.COMPLETED_TODAY,
                    tr(language, "Erledigt (✓)", "შესრულ. (✓)", "完成 (✓)", "Done (✓)", "Fait (✓)")
                ),
                LegendTapStep(
                    LegendSymbolType.PERIOD_REST_DAY,
                    tr(language, "Ruhetag (🌙)", "დასვენება (🌙)", "休息 (🌙)", "Rest (🌙)", "Repos (🌙)")
                ),
                LegendTapStep(
                    LegendSymbolType.PAUSED,
                    tr(language, "Pause (⏸️)", "პაუზა (⏸️)", "暂停 (⏸️)", "Pause (⏸️)", "Pause (⏸️)")
                ),
                LegendTapStep(
                    LegendSymbolType.FAILED_TODAY,
                    tr(language, "Verpasst (✕)", "გამოტოვ. (✕)", "未达 (✕)", "Missed (✕)", "Manqué (✕)")
                )
            ),
            showStepArrows = false
        ),

        // Seite 3: Gewohnheits-Serie (Voll -> Hohl)
        LegendEntry(
            type = LegendSymbolType.STREAK_HABIT,
            category = LegendCategory.STREAK_STATE,
            badge = tr(
                language,
                "Gewohnheits-Serie",
                "ჩვევის სერია",
                "单习惯连胜",
                "Habit Streak",
                "Série d'habitude"
            ),
            title = tr(
                language,
                "3. Voll ➔ Hohl: Serie pausiert",
                "3. სრული ➔ ღია: სერია პაუზაშია",
                "3. 实心 ➔ 空心：连胜安全暂停",
                "3. Solid ➔ Hollow: Streak Paused",
                "3. Pleine ➔ Creuse : série en pause"
            ),
            description = tr(
                language,
                "Die orange Flamme zeigt deine Serie. Ist ein früherer Tag noch gelb offen, wird die Flamme hohl und gestrichelt: Deine Serie reißt NICHT ab, sondern pausiert nur sicher! Trägst du den Tag nach, brennt sie sofort wieder voll ausgefüllt.",
                "ნარინჯისფერი ალი თქვენს სერიას აჩვენებს. თუ წინა დღე ყვითელია, ის ღია და წყვეტილი ხდება: სერია არ წყდება, მხოლოდ უსაფრთხოდ პაუზდება! შევსებისთანავე ისევ სრულად აინთება.",
                "橙色火焰代表你的习惯连胜。只要前序天数处于黄色待办，火焰即变为空心虚线：连胜并未中断，只是安全暂停！补录后立刻恢复实心。",
                "The orange flame shows your streak. If a past day is still amber, it turns hollow and dashed: your streak is NOT broken, only safely paused! Once settled, it turns solid again.",
                "La flamme orange indique votre série. Si un jour reste ambre, elle devient creuse : votre série n'est PAS rompue, seulement en pause sécurisée ! Elle redevient pleine dès que c'est réglé."
            ),
            tapSteps = listOf(
                LegendTapStep(
                    LegendSymbolType.STREAK_HABIT,
                    tr(language, "Voll (Aktiv)", "სრული (აქტ.)", "实心(活跃)", "Solid (Active)", "Pleine (Active)")
                ),
                LegendTapStep(
                    LegendSymbolType.STREAK_HABIT_PENDING,
                    tr(language, "Hohl (Pausiert)", "ღია (პაუზა)", "空心(暂停)", "Hollow (Paused)", "Creuse (Pause)")
                )
            ),
            showStepArrows = true
        ),

        // Seite 4: Perfekte Tage Dreifach-Flamme & Schnell-Sprung
        LegendEntry(
            type = LegendSymbolType.STREAK_PERFECT,
            category = LegendCategory.STREAK_STATE,
            badge = tr(
                language,
                "100 % Perfekte Tage",
                "100% სრულყოფილი",
                "100% 完美日",
                "100% Perfect Days",
                "100 % Jours parfaits"
            ),
            title = tr(
                language,
                "4. Dreifach-Flamme & Schnell-Sprung",
                "4. სამმაგი ალი და სწრაფი შევსება",
                "4. 三束火焰与快捷补录",
                "4. Triple Flame & Quick Catch-Up",
                "4. Triple flamme & saut rapide"
            ),
            description = tr(
                language,
                "Die dreifache orange Flamme ganz oben zählt deine perfekten 100%-Tage. Wartet irgendwo ein gelber Tag, wird auch sie hohl. Tippe einfach direkt auf die hohle Flamme, um sofort alle offenen Tage auf einen Blick nachzuholen!",
                "ზედა სამმაგი ნარინჯისფერი ალი 100%-იან დღეებს ითვლის. თუ სადმე ყვითელი დღეა, ისიც ღია ხდება. შეეხეთ ღია ალს ყველა ღია დღის ერთდროულად შესავსებად!",
                "顶部三束橙色火焰统计连续 100% 完美日。若有黄色待办天数，它也会变为空心。直接点击空心火焰即可一览并补录全部遗留天数！",
                "The triple orange flame at the top counts consecutive 100% days. If any amber day remains, it also turns hollow. Just tap any hollow flame to quickly catch up on all open days at once!",
                "La triple flamme orange en haut compte vos jours à 100 %. Si un jour ambre subsiste, elle devient creuse. Touchez-la pour rattraper tous les jours ouverts d'un coup !"
            ),
            tapSteps = listOf(
                LegendTapStep(
                    LegendSymbolType.STREAK_PERFECT,
                    tr(language, "100 % Aktiv", "100% აქტიური", "100% 活跃", "100% Active", "100 % Active")
                ),
                LegendTapStep(
                    LegendSymbolType.STREAK_PERFECT_PENDING,
                    tr(language, "Hohl (Tippen!)", "ღია (შეეხეთ)", "空心(轻触)", "Hollow (Tap!)", "Creuse (Toucher)")
                )
            ),
            showStepArrows = true
        )
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MissedDayGuideDialog(
    language: String,
    pendingWindowDays: Int,
    isFirstMissedIntro: Boolean = false,
    accentColor: Color = PrimaryViolet,
    onOpenCatchUp: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val entries = remember(language, pendingWindowDays) {
        buildMissedDayGuideEntries(language, pendingWindowDays)
    }
    val pagerState = rememberPagerState(pageCount = { entries.size })
    val coroutineScope = rememberCoroutineScope()
    val effectiveAccent = palette.accent

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            shape = FrequencyShapes.DialogShape,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .widthIn(max = 420.dp)
                .testTag("missed_day_guide_popup")
        ) { _ ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isFirstMissedIntro) {
                            tr(
                                language,
                                "Gestern etwas vergessen?",
                                "გუშინ რამე გამოგრჩათ?",
                                "昨天漏记了习惯？",
                                "Missed a Day Yesterday?",
                                "Un oubli hier ?"
                            )
                        } else {
                            tr(
                                language,
                                "Nachhol- & Flammen-Guide",
                                "შევსების და ალის გზამკვლევი",
                                "补录与火焰说明",
                                "Catch-Up & Flame Guide",
                                "Guide rattrapage & flammes"
                            )
                        },
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    if (isFirstMissedIntro) {
                        Text(
                            text = tr(
                                language,
                                "Später jederzeit unter Einstellungen → Tracking.",
                                "მოგვიანებით იხილეთ: პარამეტრები → ტრეკინგი.",
                                "日后可在「设置 → 追踪」中随时查看。",
                                "Reopen anytime in Settings → Tracking.",
                                "Retrouvez ce guide dans Paramètres → Suivi."
                            ),
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedMeta,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    pageSpacing = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("missed_guide_card_pager")
                ) { page ->
                    LegendSwipeCard(
                        entry = entries[page],
                        palette = palette
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val canGoPrev = pagerState.currentPage > 0
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(FrequencyShapes.ControlShape)
                            .background(
                                when {
                                    isEInk && canGoPrev -> palette.cardBg
                                    canGoPrev -> palette.elevatedBg
                                    else -> palette.elevatedBg.copy(alpha = 0.45f)
                                },
                                FrequencyShapes.ControlShape
                            )
                            .border(
                                width = if (isEInk) 1.5.dp else 1.dp,
                                color = if (canGoPrev) palette.border else palette.borderSubtle,
                                shape = FrequencyShapes.ControlShape
                            )
                            .clickable(enabled = canGoPrev) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            }
                            .testTag("btn_missed_guide_prev"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = tr(
                                language,
                                "Vorherige Karte",
                                "წინა ბარათი",
                                "上一张卡片",
                                "Previous card",
                                "Carte précédente"
                            ),
                            tint = if (canGoPrev) TextPrimary else palette.mutedMeta.copy(alpha = 0.38f)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        entries.forEachIndexed { index, _ ->
                            val isSelected = pagerState.currentPage == index
                            val isPassed = index < pagerState.currentPage
                            val dotColor = when {
                                isSelected -> effectiveAccent
                                isPassed -> effectiveAccent.copy(alpha = 0.45f)
                                else -> palette.mutedMeta.copy(alpha = 0.25f)
                            }
                            Box(
                                modifier = Modifier
                                    .width(if (isSelected) 20.dp else 7.dp)
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                                    .animateContentSize()
                                    .clickable {
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(index)
                                        }
                                    }
                            )
                        }
                    }

                    val canGoNext = pagerState.currentPage < entries.lastIndex
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(FrequencyShapes.ControlShape)
                            .background(
                                when {
                                    isEInk && canGoNext -> palette.cardBg
                                    canGoNext -> palette.elevatedBg
                                    else -> palette.elevatedBg.copy(alpha = 0.45f)
                                },
                                FrequencyShapes.ControlShape
                            )
                            .border(
                                width = if (isEInk) 1.5.dp else 1.dp,
                                color = if (canGoNext) palette.border else palette.borderSubtle,
                                shape = FrequencyShapes.ControlShape
                            )
                            .clickable(enabled = canGoNext) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                            .testTag("btn_missed_guide_next"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = tr(
                                language,
                                "Nächste Karte",
                                "შემდეგი ბარათი",
                                "下一张卡片",
                                "Next card",
                                "Carte suivante"
                            ),
                            tint = if (canGoNext) TextPrimary else palette.mutedMeta.copy(alpha = 0.38f)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onOpenCatchUp != null) {
                        FrequencySecondaryButton(
                            text = tr(
                                language,
                                "Offene Tage ansehen",
                                "ღია დღეების ნახვა",
                                "查看待补录天数",
                                "View Open Days",
                                "Voir les jours ouverts"
                            ),
                            onClick = onOpenCatchUp,
                            accentColor = accentColor,
                            iconVector = Icons.Default.History,
                            iconTint = palette.accentLuminous,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "btn_open_catch_up_from_missed_guide"
                        )
                    }

                    FrequencyPrimaryButton(
                        text = tr(language, "Verstanden", "გასაგებია", "我知道了", "Got it", "Compris"),
                        onClick = onDismiss,
                        accentColor = accentColor,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "btn_close_missed_day_guide"
                    )
                }
            }
        }
    }
}
