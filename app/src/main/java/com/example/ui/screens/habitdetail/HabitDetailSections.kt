package com.example.ui.screens.habitdetail
import com.frequent.habits.R
import androidx.compose.ui.res.painterResource
import androidx.compose.animation.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.tr
import com.example.ui.HabitDetailStatsEngine
import com.example.ui.components.InfoIconButton
import com.example.ui.components.TimeframeSelectorPills
import com.example.ui.components.rememberChartViewportVisibility
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun WeekdayFrequencySection(
    weekdayStats: List<Triple<Int, Int, Int>>,
    gridData: List<List<Pair<java.time.LocalDate, String>>>,
    weeksWithMonthLabels: List<String>,
    language: String,
    isPeriodicHabit: Boolean = false,
    accentColor: Color = PrimaryViolet,
    onInfoClick: (String, String) -> Unit,
    habit: Habit? = null,
    habitLogs: List<HabitLog> = emptyList(),
    pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    var selectedRangeIndex by rememberSaveable(habit?.id) { mutableIntStateOf(3) }
    val displayedWeekdayStats = remember(habit, habitLogs, pendingWindowDays, selectedRangeIndex, weekdayStats) {
        if (selectedRangeIndex == 3 || habit == null) {
            weekdayStats
        } else {
            HabitDetailStatsEngine.calculateWeekdayStats(
                habit = habit,
                logs = habitLogs,
                pendingWindowDays = pendingWindowDays,
                timeframeIndex = selectedRangeIndex
            )
        }
    }
    val daysAbbr = when (language) {
        "de" -> listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So")
        "fr" -> listOf("Lu", "Ma", "Me", "Je", "Ve", "Sa", "Di")
        "ka" -> listOf("ორ", "სა", "ოთ", "ხუ", "პა", "შა", "კვ")
        "zh" -> listOf("一", "二", "三", "四", "五", "六", "日")
        "ru" -> listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
        else -> listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(effectiveAccent.copy(alpha = if (isEInk) 0.12f else 0.16f), CircleShape)
                        .border(
                            1.dp,
                            effectiveAccent.copy(alpha = if (isEInk) 0.65f else 0.30f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_bar_chart),
                        contentDescription = "Frequency",
                        tint = effectiveAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = tr(language, "WOCHENTAGS-FREQUENZ", "კვირის სიხშირე", "星期频率统计", "WEEKDAY FREQUENCY", "FRÉQUENCE PAR JOUR"),
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 0.85.sp,
                    color = palette.mutedMeta,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                InfoIconButton(
                    title = tr(language, "Wochentags-Frequenz", "სამუშაო დღეების სიხშირე", "星期频率统计", "Weekday Frequency", "Fréquence par jour"),
                    explanation = tr(
                        language,
                        "Zeigt oben deine Erfolgsquote je Wochentag und darunter die letzten 15 Wochen als Punktraster.\n\nIm Punktraster werden nur erreichte Tage farbig hervorgehoben – alle übrigen Tage erscheinen bewusst als dezente neutrale Punkte, damit dein Fokus auf deinen aktiven Erfolgen bleibt. Ruhetage (Mond), pausierte und noch offene Tage fließen nicht in die Prozentwerte oben ein.",
                        "ზემოთ ნაჩვენებია კვირის დღეების მიხედვით შესრულების პროცენტი, ხოლო ქვემოთ — ბოლო 15 კვირის აქტივობის ბადე.\n\nწერტილების ბადეში ფერით მხოლოდ შესრულებული დღეები გამოიყოფა — ყველა დანარჩენი დღე ნეიტრალურ წერტილად ჩანს. დასვენების (მთვარის), დაპაუზებული და ღია დღეები ზედა პროცენტებში არ ითვლება.",
                        "上方展示按星期统计的历史完成率，下方为最近 15 周的点阵视图。\n\n点阵中仅以主题色突出显示已完成的日期，其余日期均以低调的中性小点呈现，让您专注于达成规律。休息日（月亮）、暂停日与待补录日不计入上方百分比。",
                        "Shows your completion rate per weekday above and a 15-week dot matrix below.\n\nIn the dot matrix, only completed days are highlighted in your accent color — all other days appear as subtle neutral dots so the focus stays on your active completion patterns. Rest (Moon), paused, and still-pending days are excluded from the percentages above.",
                        "Affiche en haut votre taux de réussite par jour de la semaine et en dessous la grille des 15 dernières semaines.\n\nDans la grille, seuls les jours accomplis sont mis en couleur — tous les autres jours apparaissent comme de discrets points neutres afin de garder le focus sur vos réussites. Les jours de repos (Lune), en pause et encore ouverts sont exclus des pourcentages ci-dessus."
                    ),
                    onClick = onInfoClick
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (habit != null) {
                val rangeLabels = remember(language) {
                    when (language) {
                        "de" -> listOf("Monat", "3 Mon.", "Jahr", "Gesamt")
                        "fr" -> listOf("Mois", "3 mois", "An", "Total")
                        "ka" -> listOf("თვე", "3 თვე", "წელი", "სულ")
                        "zh" -> listOf("本月", "3个月", "今年", "总计")
                        "ru" -> listOf("Месяц", "3 мес.", "Год", "Всего")
                        else -> listOf("Month", "3 Mos.", "Year", "Total")
                    }
                }
                TimeframeSelectorPills(
                    selectedTimeframeIndex = selectedRangeIndex,
                    onTimeframeSelected = { selectedRangeIndex = it },
                    language = language,
                    customLabels = rangeLabels,
                    accentColor = effectiveAccent
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            // 1. Horizontal circles for each of the 7 weekdays
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                displayedWeekdayStats.forEach { (index, _, pct) ->
                    val dayName = daysAbbr[index]
                    val circleBgColor = when {
                        pct == 0 -> palette.elevatedBg
                        pct <= 25 -> effectiveAccent.copy(alpha = if (isEInk) 0.18f else 0.16f)
                        pct <= 50 -> effectiveAccent.copy(alpha = if (isEInk) 0.44f else 0.42f)
                        pct <= 75 -> effectiveAccent.copy(alpha = if (isEInk) 0.74f else 0.72f)
                        else -> effectiveAccent
                    }
                    val textColor = when {
                        pct > 50 -> if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
                        else -> TextPrimary
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(circleBgColor)
                                .border(
                                    width = if (isEInk) 1.2.dp else 1.dp,
                                    color = if (pct == 0) palette.border else effectiveAccent.copy(alpha = if (isEInk) 0.80f else 0.55f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayName.take(2),
                                fontFamily = FrequencyDisplayFontFamily,
                                color = textColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            )
                        }
                        Text(
                            text = "$pct%",
                            fontFamily = FrequencyDisplayFontFamily,
                            color = palette.mutedMeta,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
            // 2. Git-style Weekly Heatmap (Last 15 Weeks)
            Text(
                text = tr(language, "AKTIVITÄT (LETZTE 15 WOCHEN)", "აქტივობა (ბოლო 15 კვირა)", "近期活动（最近 15 周）", "ACTIVITY (LAST 15 WEEKS)", "ACTIVITÉ (15 DERNIÈRES SEMAINES)"),
                fontFamily = FrequencyDisplayFontFamily,
                color = palette.mutedMeta,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.7.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                val neutralDotColor = if (isEInk) Color(0xFFD4D4D8) else palette.elevatedBg
                val neutralDotBorder = if (isEInk) Color(0xFF111115).copy(alpha = 0.4f) else palette.border
                // 7 weekday rows with background line and evenly spaced circles
                for (dayIndex in 0 until 7) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            // Subtle background line for track
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(if (isEInk) Color(0xFF111115).copy(alpha = 0.2f) else palette.borderSubtle)
                            )

                            // Row of circles for each week
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                gridData.forEach { weekDays ->
                                    val cell = weekDays[dayIndex]
                                    val status = cell.second
                                    val isSuccess = status == "SUCCESS"

                                    Box(
                                        modifier = Modifier.size(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSuccess) {
                                            if (!isEInk) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .background(effectiveAccent.copy(alpha = 0.22f), CircleShape)
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .background(effectiveAccent, CircleShape)
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .background(neutralDotColor, CircleShape)
                                                    .border(0.6.dp, neutralDotBorder, CircleShape)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Weekday label on the right side
                        Box(
                            modifier = Modifier.width(28.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Text(
                                text = daysAbbr[dayIndex].take(2),
                                fontFamily = FrequencyDisplayFontFamily,
                                color = palette.mutedMeta,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3. Month labels row aligned beautifully with the week columns above
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        gridData.forEachIndexed { index, _ ->
                            val label = weeksWithMonthLabels[index]
                            Box(
                                modifier = Modifier.width(16.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (label.isNotEmpty()) {
                                    Text(
                                        text = label,
                                        fontFamily = FrequencyDisplayFontFamily,
                                        color = palette.mutedMeta,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.wrapContentWidth(unbounded = true, align = Alignment.Start)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(40.dp)) // Matches 12.dp spacer + 28.dp label
                }
                Spacer(modifier = Modifier.height(10.dp))
                // 4. Compact activity dot legend (only completed days highlighted)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(effectiveAccent, CircleShape)
                        )
                        Text(
                            text = tr(language, "Erreicht", "შესრულებული", "已完成", "Completed", "Terminé"),
                            fontFamily = FrequencyBodyFontFamily,
                            color = palette.mutedMeta,
                            fontSize = 10.5.sp
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .background(neutralDotColor, CircleShape)
                                .border(0.6.dp, neutralDotBorder, CircleShape)
                        )
                        Text(
                            text = tr(language, "Sonstige Tage", "სხვა დღეები", "其他日期", "Other days", "Autres jours"),
                            fontFamily = FrequencyBodyFontFamily,
                            color = palette.mutedMeta,
                            fontSize = 10.5.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HabitTargetSection(
    state: HabitDetailUiState?,
    language: String,
    accentColor: Color = PrimaryViolet,
    onInfoClick: (String, String) -> Unit = { _, _ -> }
) {
    val stats = state?.targetStats ?: return
    val habit = state.habit

    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape
            )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            val effectiveAccent = accentColor
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(effectiveAccent.copy(alpha = if (isEInk) 0.12f else 0.16f), CircleShape)
                        .border(
                            1.dp,
                            effectiveAccent.copy(alpha = if (isEInk) 0.65f else 0.30f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_target),
                        contentDescription = "Target",
                        tint = effectiveAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = tr(language, "ZIELERFÜLLUNG (ZIEL)", "მიზნობრივი შესრულება", "目标达成表现", "TARGET PERFORMANCE", "OBJECTIF ATTEINT"),
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 0.85.sp,
                    color = palette.mutedMeta,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                InfoIconButton(
                    title = tr(language, "Zielerfüllung", "მიზნობრივი შესრულება", "目标达成表现", "Target Performance", "Objectif atteint"),
                    explanation = tr(language, "Zeigt deinen Fortschritt im Verhältnis zum festgelegten Zielwert für heute, diese Woche, diesen Monat und dieses Jahr.", "აჩვენებს შენს პროგრესს დასახულ მიზანთან შედარებით დღეს, ამ კვირაში, ამ თვესა და ამ წელს.", "显示今天、本周、本月和本年相对于设置目标值的进度。", "Shows your progress relative to your set target value for today, this week, this month, and this year.", "Affiche votre progression par rapport à l'objectif fixé pour aujourd'hui, cette semaine, ce mois-ci et cette année."),
                    onClick = { t, e -> onInfoClick(t, e) }
                )
            }

            val periodLabels = listOf(
                tr(language, "Heute", "დღეს", "今天", "Today", "Aujourd'hui"),
                tr(language, "Woche", "კვირა", "本周", "Week", "Semaine"),
                tr(language, "Monat", "თვე", "本月", "Month", "Mois"),
                tr(language, "Jahr", "წელი", "本年", "Year", "Année")
            )
            val periodStatsList = listOf(stats.today, stats.week, stats.month, stats.year)

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                periodLabels.zip(periodStatsList).forEach { (label, periodStat) ->
                    TargetProgressRow(
                        label = label,
                        actual = periodStat.actualValue,
                        target = periodStat.targetValue,
                        isNumerical = periodStat.isNumerical,
                        isNegative = habit.isNegative,
                        unit = habit.unit,
                        language = language,
                        accentColor = accentColor
                    )
                }
            }
        }
    }
}

@Composable
fun TargetProgressRow(
    label: String,
    actual: Float,
    target: Float,
    isNumerical: Boolean,
    isNegative: Boolean = false,
    unit: String,
    language: String,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val (hasEnteredViewport, viewportModifier) = rememberChartViewportVisibility(minVisibleFraction = 0.25f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(viewportModifier)
    ) {
        val progressFraction = remember(actual, target) {
            if (target > 0f) (actual / target).coerceIn(0f, 1f) else 0f
        }
        var hasAnimatedTargetRow by rememberSaveable(actual, target) { mutableStateOf(false) }
        val animFraction = remember { androidx.compose.animation.core.Animatable(if (hasAnimatedTargetRow) progressFraction else 0f) }

        LaunchedEffect(progressFraction, isEInk, hasEnteredViewport) {
            if (isEInk) {
                animFraction.snapTo(progressFraction)
                hasAnimatedTargetRow = true
            } else if (!hasAnimatedTargetRow) {
                if (!hasEnteredViewport) {
                    animFraction.snapTo(0f)
                } else {
                    animFraction.snapTo(0f)
                    animFraction.animateTo(
                        targetValue = progressFraction,
                        animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
                    )
                    hasAnimatedTargetRow = true
                }
            } else {
                animFraction.animateTo(
                    targetValue = progressFraction,
                    animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
                )
            }
        }
        val animatedProgressFraction = animFraction.value
        val hasExceeded = remember(actual, target) {
            target > 0f && actual > target
        }

        val formattedActual = remember(actual) {
            if (actual % 1f == 0f) actual.toInt().toString() else String.format(Locale.US, "%.1f", actual)
        }
        val formattedTarget = remember(target) {
            if (target % 1f == 0f) target.toInt().toString() else String.format(Locale.US, "%.1f", target)
        }
        val unitSuffix = remember(isNumerical, unit) {
            if (isNumerical && unit.isNotEmpty()) " $unit" else ""
        }

        // Row 1: Period label and Value text
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Period label (e.g. Heute, Woche, etc.)
            Text(
                text = label,
                fontFamily = FrequencyDisplayFontFamily,
                fontSize = 13.5.sp,
                color = palette.mutedMeta,
                fontWeight = FontWeight.Bold
            )

            // Value text
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$formattedActual$unitSuffix",
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 14.sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                if (target > 0f) {
                    val formattedDiff = remember(actual, target) {
                        val diff = actual - target
                        if (diff % 1f == 0f) diff.toInt().toString() else String.format(Locale.US, "%.1f", diff)
                    }
                    val targetLabel = remember(language, formattedTarget, unitSuffix, isNegative) {
                        if (isNegative) {
                            tr(language, " / Max: $formattedTarget$unitSuffix", " / მაქს: $formattedTarget $unitSuffix", " / 上限：$formattedTarget$unitSuffix", " / Max: $formattedTarget$unitSuffix", " / Max : $formattedTarget$unitSuffix")
                        } else {
                            tr(language, " / Ziel: $formattedTarget$unitSuffix", "/ სამიზნე: $formattedTarget $unitSuffix", " / 目标：$formattedTarget$unitSuffix", " / Target: $formattedTarget$unitSuffix", " / Objectif : $formattedTarget$unitSuffix")
                        }
                    }
                    val diffColor = when {
                        isNegative -> ErrorRed
                        isEInk -> Color(0xFF047857)
                        else -> SuccessGreen
                    }

                    Text(
                        text = buildAnnotatedString {
                            append(targetLabel)
                            if (hasExceeded) {
                                withStyle(style = SpanStyle(color = diffColor, fontWeight = FontWeight.Bold)) {
                                    append(" (+$formattedDiff$unitSuffix)")
                                }
                            }
                        },
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 12.sp,
                        color = palette.mutedMeta,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                } else {
                    Text(
                        text = tr(language, " (Kein Ziel)", "(სამიზნე არ არის)", "（无目标）", " (No Target)", " (Sans objectif)"),
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 12.sp,
                        color = palette.mutedMeta,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Row 2: Progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(palette.elevatedBg)
                .border(0.8.dp, palette.borderSubtle, RoundedCornerShape(5.dp))
        ) {
            val barBrush = when {
                hasExceeded && isNegative -> SolidColor(ErrorRed)
                isEInk && hasExceeded -> SolidColor(SuccessGreen)
                hasExceeded -> Brush.horizontalGradient(colors = listOf(accentColor, SuccessGreen))
                else -> SolidColor(accentColor)
            }
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(if (animatedProgressFraction > 0f) animatedProgressFraction else 0.001f)
                    .clip(RoundedCornerShape(5.dp))
                    .background(barBrush)
            )
        }
    }
}
