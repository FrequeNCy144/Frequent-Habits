package com.example.ui.screens.onboarding

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.theme.FrequencyDisplayFontFamily
import com.example.ui.theme.FrequencySerifFontFamily
import com.example.ui.theme.HabitBlue
import com.example.ui.theme.HabitOrange
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.rememberFrequencyPalette
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun OnboardingStepAndMuchMore(
    language: String,
    accentColor: Color = PrimaryViolet,
    isActivePage: Boolean = true
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk

    var revealed by remember(isEInk) { mutableStateOf(isEInk) }
    LaunchedEffect(isActivePage, isEInk) {
        if (isActivePage || isEInk) revealed = true
    }

    val features = remember(language, accentColor) {
        listOf(
            BentoFeatureSpec(
                icon = Icons.Default.CalendarMonth,
                title = tr(language, "In deiner Frequenz", "შენს სიხშირეზე", "按你的频率追踪", "Track at Your Frequency", "À votre fréquence"),
                subtitle = tr(language, "Täglich, Intervalle, Roll-Fenster, Ruhetage & variabler Tagstart.", "ყოველდღიური, ინტერვალები, დასვენება და დღის ცვლადი დასაწყისი.", "每日、间隔、滚动窗口、休息日与自定义日切换。", "Daily, intervals, rolling windows, rest days & variable day start.", "Quotidien, intervalles, fenêtres glissantes et début flexible."),
                accent = HabitBlue,
                kind = FeatureVisualKind.FREQUENCY
            ),
            BentoFeatureSpec(
                icon = Icons.Default.BarChart,
                title = tr(language, "Starke Statistiken", "ძლიერი სტატისტიკა", "极致数据统计", "Unrivaled Statistics", "Statistiques avancées"),
                subtitle = tr(language, "Heatmaps, Scores, Trends & jede Metrik für deinen Alltag.", "სითბური რუკები, ქულები, ტენდენციები და ყველა მეტრიკა.", "热力图、得分、趋势与每一项实用指标。", "Heatmaps, scores, trends & every metric you could need.", "Cartes thermiques, scores et toutes vos métriques."),
                accent = Color(0xFF10B981),
                kind = FeatureVisualKind.STATISTICS
            ),
            BentoFeatureSpec(
                icon = Icons.Default.Psychology,
                title = tr(language, "Wissenschaftlich fundiert", "მეცნიერული მიდგომები", "科学策略", "Science-Based Strategies", "Stratégies scientifiques"),
                subtitle = tr(language, "Bewährte Methoden direkt eingebaut, damit Dranbleiben leichter fällt.", "მეცნიერული მეთოდები, რომლებიც ჩვევებს მდგრადს ხდის.", "将经过验证的方法化为实用功能，让坚持更轻松。", "Proven strategies built right in so showing up feels easier.", "Des méthodes éprouvées intégrées pour tenir dans la durée."),
                accent = PrimaryViolet,
                kind = FeatureVisualKind.STRATEGIES
            ),
            BentoFeatureSpec(
                icon = Icons.Default.MenuBook,
                title = tr(language, "Reise reflektieren", "გზის რეფლექსია", "回顾你的旅程", "Reflect Your Journey", "Reflétez votre parcours"),
                subtitle = tr(language, "Monats- & Jahresrückblicke, Tagesnotizen und Zeitkapseln.", "თვის და წლის მიმოხილვა, დღიური ჩანაწერები და კაფსულა.", "月度与年度回顾、每日笔记以及时间胶囊。", "Monthly & yearly reviews, daily notes & time capsules.", "Bilans mensuels et annuels, notes et capsules temporelles."),
                accent = HabitOrange,
                kind = FeatureVisualKind.REFLECTION
            ),
            BentoFeatureSpec(
                icon = Icons.Default.Lightbulb,
                title = tr(language, "Algorithmische Smart Insights", "ალგორითმული ინსაიტები", "算法智能洞察", "Algorithmic Smart Insights", "Insights intelligents"),
                subtitle = tr(language, "Lokale Trenderkennung & proaktive Catch-up-Impulse.", "ლოკალური ტენდენციები და დროული შეხსენებები.", "纯本地趋势检测与主动补录提示。", "Pure on-device trend detection and proactive catch-up prompts.", "Détection locale des tendances et rappels proactifs."),
                accent = Color(0xFFF59E0B),
                kind = FeatureVisualKind.INSIGHTS
            ),
            BentoFeatureSpec(
                icon = Icons.Default.Widgets,
                title = tr(language, "Homescreen-Widgets", "მთავარი ეკრანის ვიჯეტები", "桌面小组件", "Homescreen Widgets", "Widgets d'écran d'accueil"),
                subtitle = tr(language, "Gewohnheiten abhaken, Fortschritt & Ordner direkt auf dem Homescreen.", "ჩვევების მონიშვნა, პროგრესი და საქაღალდეები ვიჯეტში.", "直接在主屏幕完成打卡、查看进度并切换文件夹。", "Check off habits, track progress & navigate folders right away.", "Cochez vos habitudes et parcourez vos dossiers directement."),
                accent = Color(0xFF14B8A6),
                kind = FeatureVisualKind.WIDGETS
            ),
            BentoFeatureSpec(
                icon = Icons.Default.Headphones,
                title = tr(language, "In-App Fokus-Timer", "ფოკუს ტაიმერი", "专注计时器", "In-App Focus Timer", "Minuteur focus intégré"),
                subtitle = tr(language, "Für Meditation & zeitbasierte Habits mit Ambient-Sounds und eigenem Audio.", "მედიტაციისა და დროზე დაფუძნებული ჩვევებისთვის.", "适用于冥想或计时习惯，支持环境音与自定义音频。", "For meditation or time-based habits with ambient & custom audio.", "Pour la méditation et les habitudes chronométrées."),
                accent = Color(0xFFEC4899),
                kind = FeatureVisualKind.TIMER
            )
        )
    }

    val headerProgress by animateFloatAsState(
        targetValue = if (revealed || isEInk) 1f else 0f,
        animationSpec = if (isEInk) tween(0) else tween(360, easing = FastOutSlowInEasing),
        label = "features_header_reveal"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 22.dp)
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                if (!isEInk) {
                    alpha = headerProgress.coerceIn(0f, 1f)
                    translationY = (1f - headerProgress) * 18.dp.toPx()
                }
            }
        ) {
            OnboardingPageHeader(
                title = tr(
                    language,
                    "Highlights im Überblick",
                    "მთავარი შესაძლებლობები",
                    "核心亮点功能",
                    "Feature Highlights",
                    "Fonctionnalités clés"
                ),
                subtitle = tr(
                    language,
                    "Ein ruhiger Blick auf die wichtigsten Werkzeuge für deinen Alltag.",
                    "მთავარი ინსტრუმენტების მშვიდი მიმოხილვა შენი ყოველდღიურობისთვის.",
                    "静静浏览专为你的日常打造的精选核心工具。",
                    "A calm look at the key tools crafted for your daily routine.",
                    "Un aperçu serein des outils essentiels de votre quotidien."
                ),
                palette = palette
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 520.dp
            if (!isWide) {
                // Mobile portrait: Staggered zig-zag Bento layout (left / right offset), sliding in from each side
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    features.forEachIndexed { index, spec ->
                        val fromLeft = index % 2 == 0
                        val itemProgress by animateFloatAsState(
                            targetValue = if (revealed || isEInk) 1f else 0f,
                            animationSpec = if (isEInk) tween(0) else tween(
                                durationMillis = 440,
                                delayMillis = 60 + index * 65,
                                easing = FastOutSlowInEasing
                            ),
                            label = "bento_card_slide_$index"
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = if (fromLeft) 0.dp else 24.dp,
                                    end = if (fromLeft) 24.dp else 0.dp
                                )
                                .graphicsLayer {
                                    if (!isEInk) {
                                        alpha = itemProgress.coerceIn(0f, 1f)
                                        val offsetPx = 42.dp.toPx() * (1f - itemProgress)
                                        translationX = if (fromLeft) -offsetPx else offsetPx
                                    }
                                }
                        ) {
                            BentoFeatureCard(
                                spec = spec,
                                language = language,
                                palette = palette,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                // Wide / Tablet: Asymmetric staggered Bento rows matching website layout
                val rowPairs = remember(features) { features.chunked(2) }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowPairs.forEachIndexed { rowIdx, pair ->
                        val leftProgress by animateFloatAsState(
                            targetValue = if (revealed || isEInk) 1f else 0f,
                            animationSpec = if (isEInk) tween(0) else tween(440, delayMillis = 60 + rowIdx * 90, easing = FastOutSlowInEasing),
                            label = "wide_bento_l_$rowIdx"
                        )
                        val rightProgress by animateFloatAsState(
                            targetValue = if (revealed || isEInk) 1f else 0f,
                            animationSpec = if (isEInk) tween(0) else tween(440, delayMillis = 100 + rowIdx * 90, easing = FastOutSlowInEasing),
                            label = "wide_bento_r_$rowIdx"
                        )
                        if (pair.size == 2) {
                            val leftWeight = if (rowIdx % 2 == 0) 0.92f else 1.18f
                            val rightWeight = if (rowIdx % 2 == 0) 1.18f else 0.92f
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BentoFeatureCard(
                                    spec = pair[0],
                                    language = language,
                                    palette = palette,
                                    modifier = Modifier
                                        .weight(leftWeight)
                                        .graphicsLayer {
                                            if (!isEInk) {
                                                alpha = leftProgress.coerceIn(0f, 1f)
                                                translationX = -36.dp.toPx() * (1f - leftProgress)
                                            }
                                        }
                                )
                                BentoFeatureCard(
                                    spec = pair[1],
                                    language = language,
                                    palette = palette,
                                    modifier = Modifier
                                        .weight(rightWeight)
                                        .graphicsLayer {
                                            if (!isEInk) {
                                                alpha = rightProgress.coerceIn(0f, 1f)
                                                translationX = 36.dp.toPx() * (1f - rightProgress)
                                            }
                                        }
                                )
                            }
                        } else {
                            BentoFeatureCard(
                                spec = pair[0],
                                language = language,
                                palette = palette,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        if (!isEInk) {
                                            alpha = leftProgress.coerceIn(0f, 1f)
                                            translationX = -36.dp.toPx() * (1f - leftProgress)
                                        }
                                    }
                            )
                        }
                    }
                }
            }
        }

        val moreProgress by animateFloatAsState(
            targetValue = if (revealed || isEInk) 1f else 0f,
            animationSpec = if (isEInk) tween(0) else tween(
                durationMillis = 420,
                delayMillis = 480,
                easing = FastOutSlowInEasing
            ),
            label = "features_and_much_more"
        )

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = tr(
                language,
                "und noch vieles mehr...",
                "და კიდევ ბევრი რამ...",
                "以及更多...",
                "and much more...",
                "et bien plus encore..."
            ),
            fontFamily = FrequencySerifFontFamily,
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Medium,
            fontSize = 17.sp,
            letterSpacing = 0.2.sp,
            color = palette.mutedMeta,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .graphicsLayer {
                    if (!isEInk) {
                        alpha = moreProgress.coerceIn(0f, 1f)
                        translationY = (1f - moreProgress) * 14.dp.toPx()
                    }
                }
        )
    }
}

@Composable
fun OnboardingStepFinalLaunch(
    language: String,
    accentColor: Color = PrimaryViolet,
    isActivePage: Boolean = true
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val isLight = !isEInk && !palette.isDark

    var revealed by remember(isEInk) { mutableStateOf(isEInk) }
    LaunchedEffect(isActivePage, isEInk) {
        if (isActivePage || isEInk) revealed = true
    }

    val line1Progress by animateFloatAsState(
        targetValue = if (revealed || isEInk) 1f else 0f,
        animationSpec = if (isEInk) tween(0) else tween(480, easing = FastOutSlowInEasing),
        label = "launch_line1_reveal"
    )
    val line2Progress by animateFloatAsState(
        targetValue = if (revealed || isEInk) 1f else 0f,
        animationSpec = if (isEInk) tween(0) else tween(560, delayMillis = 130, easing = FastOutSlowInEasing),
        label = "launch_line2_reveal"
    )
    val dividerProgress by animateFloatAsState(
        targetValue = if (revealed || isEInk) 1f else 0f,
        animationSpec = if (isEInk) tween(0) else tween(460, delayMillis = 270, easing = FastOutSlowInEasing),
        label = "launch_divider_reveal"
    )

    val wavePhase = if (!isEInk) {
        val infiniteTransition = rememberInfiniteTransition(label = "launch_frequency_wave")
        val phase by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "launch_wave_phase"
        )
        phase
    } else 0f

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (!isEInk) {
            val baseAlpha = if (isLight) 0.08f else 0.12f
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = line1Progress.coerceIn(0f, 1f) }
            ) {
                val centerY = size.height * 0.5f
                val waveConfigs = listOf(
                    Triple(1.1f, 0.048f, baseAlpha),
                    Triple(1.65f, 0.032f, baseAlpha * 0.65f),
                    Triple(0.75f, 0.068f, baseAlpha * 0.42f)
                )
                val step = (size.width / 80f).coerceAtLeast(6f)
                waveConfigs.forEachIndexed { idx, (cycles, ampRatio, alphaVal) ->
                    val path = Path()
                    val amplitude = size.height * ampRatio
                    val phaseShift = wavePhase * (if (idx % 2 == 0) 1f else -1f) + idx * 1.15f
                    var x = 0f
                    while (x <= size.width + step) {
                        val normX = (x / size.width).coerceIn(0f, 1f)
                        val envelope = sin(normX * PI).toFloat()
                        val y = centerY + sin(normX * cycles * 2.0 * PI + phaseShift).toFloat() * amplitude * envelope
                        if (x == 0f) path.moveTo(x, y) else path.lineTo(x, y)
                        x += step
                    }
                    drawPath(
                        path = path,
                        color = palette.accentLuminous.copy(alpha = alphaVal),
                        style = Stroke(width = if (idx == 0) 1.5.dp.toPx() else 1.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
        ) {
            Text(
                text = tr(
                    language,
                    "Bereit für",
                    "მზად ხარ",
                    "准备好",
                    "Ready to start",
                    "Prêt à commencer"
                ),
                fontFamily = FrequencyDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 33.sp,
                lineHeight = 40.sp,
                letterSpacing = (-0.5).sp,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    if (!isEInk) {
                        alpha = line1Progress.coerceIn(0f, 1f)
                        translationY = (1f - line1Progress) * 18.dp.toPx()
                    }
                }
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = tr(
                    language,
                    "deine Reise?",
                    "შენი გზისთვის?",
                    "开启你的旅程吗？",
                    "your journey?",
                    "votre parcours ?"
                ),
                fontFamily = FrequencySerifFontFamily,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.SemiBold,
                fontSize = 48.sp,
                lineHeight = 56.sp,
                letterSpacing = (-0.4).sp,
                color = palette.accentLuminous,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    if (!isEInk) {
                        alpha = line2Progress.coerceIn(0f, 1f)
                        translationY = (1f - line2Progress) * 24.dp.toPx()
                    }
                }
            )

            Spacer(modifier = Modifier.height(26.dp))

            Box(
                modifier = Modifier
                    .width(64.dp)
                    .height(1.5.dp)
                    .graphicsLayer {
                        if (!isEInk) {
                            scaleX = dividerProgress
                            alpha = dividerProgress.coerceIn(0f, 1f)
                        }
                    }
                    .background(
                        if (isEInk) {
                            Brush.horizontalGradient(listOf(palette.accentLuminous, palette.accentLuminous))
                        } else {
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    palette.accentLuminous.copy(alpha = 0.78f),
                                    Color.Transparent
                                )
                            )
                        }
                    )
            )
        }
    }
}
