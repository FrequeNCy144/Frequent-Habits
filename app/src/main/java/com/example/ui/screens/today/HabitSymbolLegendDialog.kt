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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HabitSymbolLegendDialog(
    language: String,
    isFirstHabitIntro: Boolean = false,
    accentColor: Color = PrimaryViolet,
    onDismiss: () -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val entries = remember(language) { buildLegendEntries(language) }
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
                .testTag("habit_symbol_legend_popup")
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
                        text = if (isFirstHabitIntro) {
                            tr(
                                language,
                                "So sehen deine Gewohnheiten aus",
                                "როგორ გამოიყურება შენი ჩვევები",
                                "了解你的习惯图标",
                                "How Your Habits Look",
                                "Comprendre les symboles"
                            )
                        } else {
                            tr(
                                language,
                                "Symbol-Legende",
                                "სიმბოლოების ლეგენდა",
                                "符号说明",
                                "Symbol Legend",
                                "Légende des symboles"
                            )
                        },
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    if (isFirstHabitIntro) {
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
                        .testTag("legend_card_pager")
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
                            .testTag("btn_legend_prev"),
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
                            .testTag("btn_legend_next"),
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

                FrequencyPrimaryButton(
                    text = tr(language, "Verstanden", "გასაგებია", "我知道了", "Got it", "Compris"),
                    onClick = onDismiss,
                    accentColor = accentColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    testTag = "btn_close_symbol_legend"
                )
            }
        }
    }
}
