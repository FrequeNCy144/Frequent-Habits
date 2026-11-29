package com.example.ui.screens.today

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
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
    onDismiss: () -> Unit
) {
    val isEInk = LocalEInkMode.current
    val entries = remember(language) { buildLegendEntries(language) }
    val pagerState = rememberPagerState(pageCount = { entries.size })
    val coroutineScope = rememberCoroutineScope()
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder
    val effectiveAccent = if (isEInk) Color(0xFF111115) else PrimaryViolet

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .widthIn(max = 420.dp)
                .testTag("habit_symbol_legend_popup"),
            shape = RoundedCornerShape(24.dp),
            color = AppBg,
            border = BorderStroke(if (isEInk) 1.5.dp else 1.dp, borderColor),
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Clean Onboarding-style header (neutral background, accent only on button/dots)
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
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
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
                        isEInk = isEInk,
                        borderColor = borderColor
                    )
                }

                // Onboarding-style dot indicator row with accessible prev/next arrows
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = {
                            if (pagerState.currentPage > 0) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            }
                        },
                        enabled = pagerState.currentPage > 0,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_legend_prev")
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
                            tint = if (pagerState.currentPage > 0) TextPrimary else TextSecondary.copy(alpha = 0.3f)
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
                                else -> TextSecondary.copy(alpha = 0.25f)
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

                    IconButton(
                        onClick = {
                            if (pagerState.currentPage < entries.lastIndex) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        enabled = pagerState.currentPage < entries.lastIndex,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_legend_next")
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
                            tint = if (pagerState.currentPage < entries.lastIndex) TextPrimary else TextSecondary.copy(alpha = 0.3f)
                        )
                    }
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = effectiveAccent
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .heightIn(min = 48.dp)
                        .testTag("btn_close_symbol_legend")
                ) {
                    Text(
                        text = tr(language, "Verstanden", "გასაგებია", "我知道了", "Got it", "Compris"),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
