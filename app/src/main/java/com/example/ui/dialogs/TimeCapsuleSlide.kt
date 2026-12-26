package com.example.ui.dialogs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.LocalDarkMode
import com.example.data.getMonthNameLocalized
import com.example.tr
import com.example.ui.*
import com.example.ui.components.AppTextField
import com.example.ui.dialogs.review.FrequencyReviewWaveRibbons
import com.example.ui.dialogs.review.reviewCardBg
import com.example.ui.dialogs.review.reviewCardBorder
import com.example.ui.dialogs.review.reviewTextPrimary
import com.example.ui.dialogs.review.reviewTextSecondary
import com.example.ui.theme.*
import com.frequent.habits.R
import kotlinx.coroutines.delay

@Composable
fun TimeCapsuleSlide(
    type: String, // "MONTHLY" or "YEARLY"
    year: Int,
    month: Int = 1, // Only used for Monthly
    language: String,
    viewModel: HabitsViewModel,
    isActive: Boolean = true
) {
    val isEInk = LocalEInkMode.current
    val isDark = LocalDarkMode.current
    val isLight = !isDark && !isEInk
    val textPrimary = reviewTextPrimary()
    val textSecondary = reviewTextSecondary()
    val pastAccent = when {
        isEInk -> Color(0xFF1D4ED8)
        isLight -> Color(0xFF2563EB)
        else -> Color(0xFF60A5FA)
    }
    val futureAccent = when {
        isEInk -> Color(0xFFB45309)
        isLight -> Color(0xFFD97706)
        else -> Color(0xFFF59E0B)
    }
    val kickerAccent = if (isEInk || isLight) Color(0xFF4338CA) else Color(0xFF818CF8)

    val currentPeriod = if (type == "MONTHLY") {
        "$year-%02d".format(month)
    } else "$year"

    val upcomingPeriod = if (type == "MONTHLY") {
        java.time.YearMonth.of(year, month).plusMonths(1).toString()
    } else "${year + 1}"

    val pastNoteFlow = remember(type, currentPeriod) { viewModel.getTimeCapsuleNote(type, currentPeriod) }
    val pastNote by pastNoteFlow.collectAsStateWithLifecycle(initialValue = null)

    val futureNoteFlow = remember(type, upcomingPeriod) { viewModel.getTimeCapsuleNote(type, upcomingPeriod) }
    val futureNote by futureNoteFlow.collectAsStateWithLifecycle(initialValue = null)

    var futureText by remember(type, upcomingPeriod) { mutableStateOf("") }
    var hasUserEdited by remember(type, upcomingPeriod) { mutableStateOf(false) }

    LaunchedEffect(futureNote, upcomingPeriod) {
        if (futureNote != null && !hasUserEdited) {
            futureText = futureNote!!.content
        }
    }

    // One-shot staggered entrance triggered when arriving on this slide
    var hasTriggered by remember { mutableStateOf(isEInk) }
    var stepShown by remember { mutableIntStateOf(if (isEInk) 4 else 0) }
    LaunchedEffect(isActive, isEInk) {
        if (isEInk) {
            hasTriggered = true
            stepShown = 4
        } else if (isActive && !hasTriggered) {
            hasTriggered = true
            for (step in 1..4) {
                stepShown = step
                delay(85L)
            }
        }
    }

    val pastPeriodLabel = if (type == "MONTHLY") {
        "${getMonthNameLocalized(month, language)} $year"
    } else "$year"

    val futurePeriodLabel = if (type == "MONTHLY") {
        val nextYm = java.time.YearMonth.of(year, month).plusMonths(1)
        "${getMonthNameLocalized(nextYm.monthValue, language)} ${nextYm.year}"
    } else "${year + 1}"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 6.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Kicker Pill
        CapsuleEntrance(visible = stepShown >= 1, isEInk = isEInk) {
            Surface(
                color = if (isEInk) AppCard else kickerAccent.copy(alpha = if (isDark) 0.18f else 0.12f),
                shape = FrequencyShapes.PillShape,
                border = BorderStroke(1.dp, if (isEInk) Color(0xFF111115) else kickerAccent.copy(alpha = 0.42f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_hourglass),
                        contentDescription = null,
                        tint = if (isEInk) TextPrimary else kickerAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (type == "MONTHLY") {
                            tr(language, "ZEITKAPSEL", "დროის კაფსულა", "时间胶囊", "TIME CAPSULE", "CAPSULE TEMPORELLE")
                        } else {
                            tr(language, "JAHRES-ZEITKAPSEL", "წლიური კაფსულა", "年度时间胶囊", "YEARLY CAPSULE", "CAPSULE ANNUELLE")
                        },
                        fontFamily = FrequencySerifFontFamily,
                        fontSize = 11.5.sp,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isEInk) TextPrimary else kickerAccent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Display Headline
        CapsuleEntrance(visible = stepShown >= 2, isEInk = isEInk) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (type == "MONTHLY") {
                        tr(
                            language,
                            "Briefe durch\ndie Zeit",
                            "წერილები\nდროში",
                            "写给时光的\n跨期信件",
                            "Notes Across\nTime",
                            "Lettres à travers\nle temps"
                        )
                    } else {
                        tr(
                            language,
                            "Stimmen an\ndein Morgen",
                            "წერილები\nმომავალს",
                            "留给来年的\n温暖回声",
                            "Voices for\nTomorrow",
                            "Échos pour\ndemain"
                        )
                    },
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 30.sp,
                    lineHeight = 34.sp,
                    letterSpacing = (-0.8).sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (type == "MONTHLY") {
                        tr(
                            language,
                            "Botschaften zwischen deinem vergangenen und zukünftigen Ich.",
                            "შეტყობინებები თქვენს წარსულსა და მომავალს შორის.",
                            "过去与未来的你之间的跨时空对话。",
                            "Messages between your past and future self.",
                            "Messages entre ton toi du passé et celui du futur."
                        )
                    } else {
                        tr(
                            language,
                            "Wirf einen Blick zurück und hinterlasse Wünsche für das nächste Jahr.",
                            "გადახედეთ მიზნებს და დატოვეთ შეტყობინება მომავალი წლისთვის.",
                            "回顾你当下的目标，并为来年留下期许寄语。",
                            "Look back and leave wishes for the year ahead.",
                            "Regarde en arrière et laisse tes souhaits pour l'an prochain."
                        )
                    },
                    fontFamily = FrequencyBodyFontFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    color = textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
            }
        }

        FrequencyReviewWaveRibbons(
            accentColor = kickerAccent,
            modifier = Modifier.padding(vertical = 12.dp),
            height = 22.dp,
            alpha = 0.40f
        )

        // PAST MESSAGE CARD
        CapsuleEntrance(visible = stepShown >= 3, isEInk = isEInk, modifier = Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = reviewCardBg(),
                shape = RoundedCornerShape(22.dp),
                border = reviewCardBorder(pastAccent)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(
                                    pastAccent.copy(alpha = if (isEInk) 0.10f else if (isDark) 0.22f else 0.12f),
                                    CircleShape
                                )
                                .border(
                                    1.2.dp,
                                    pastAccent.copy(alpha = if (isEInk) 0.85f else 0.45f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_description),
                                contentDescription = null,
                                tint = pastAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(
                                    language,
                                    "AUS DER VERGANGENHEIT",
                                    "წარსულიდან",
                                    "来自过去的信",
                                    "FROM THE PAST",
                                    "DU PASSÉ"
                                ),
                                fontFamily = FrequencySerifFontFamily,
                                fontSize = 10.5.sp,
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold,
                                color = pastAccent
                            )
                            Text(
                                text = pastPeriodLabel,
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                        }
                    }

                    if (pastNote != null && pastNote!!.content.isNotBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = pastAccent.copy(alpha = if (isEInk) 0.05f else if (isDark) 0.10f else 0.07f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "„${pastNote!!.content}“",
                                fontFamily = FrequencySerifFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 15.5.sp,
                                lineHeight = 22.sp,
                                color = textPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    } else {
                        Text(
                            text = tr(
                                language,
                                "Für diesen Zeitraum wurde keine Nachricht hinterlegt.",
                                "ამ პერიოდისთვის შეტყობინება არ დარჩენილა.",
                                "此阶段未留下时间胶囊寄语。",
                                "No message was left for this period.",
                                "Aucun message n'a été laissé pour cette période."
                            ),
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 13.5.sp,
                            color = textSecondary,
                            lineHeight = 19.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // FUTURE MESSAGE CARD (Input)
        CapsuleEntrance(visible = stepShown >= 4, isEInk = isEInk, modifier = Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = reviewCardBg(),
                shape = RoundedCornerShape(22.dp),
                border = reviewCardBorder(futureAccent)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(
                                    futureAccent.copy(alpha = if (isEInk) 0.10f else if (isDark) 0.22f else 0.12f),
                                    CircleShape
                                )
                                .border(
                                    1.2.dp,
                                    futureAccent.copy(alpha = if (isEInk) 0.85f else 0.45f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_pencil),
                                contentDescription = null,
                                tint = futureAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(
                                    language,
                                    "AN DEIN ZUKÜNFTIGES ICH",
                                    "მომავალს",
                                    "写给未来的自己",
                                    "TO YOUR FUTURE SELF",
                                    "À TON FUTUR TOI"
                                ),
                                fontFamily = FrequencySerifFontFamily,
                                fontSize = 10.5.sp,
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold,
                                color = futureAccent
                            )
                            Text(
                                text = futurePeriodLabel,
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                        }
                    }

                    Text(
                        text = if (type == "MONTHLY") {
                            tr(
                                language,
                                "Was möchtest du im nächsten Monat erreichen? Welche Gewohnheit willst du meistern?",
                                "რისი მიღწევა გსურთ შემდეგ თვეში?",
                                "下个月你想达成什么目标？想养成哪些好习惯？",
                                "What do you want to achieve next month? Which habit will you master?",
                                "Que veux-tu accomplir le mois prochain ?"
                            )
                        } else {
                            tr(
                                language,
                                "Hinterlasse einen Wunsch oder ein großes Ziel für das kommende Jahr.",
                                "დატოვეთ სურვილი ან მთავარი მიზანი მომავალი წლისთვის.",
                                "为来年写下一句寄语或核心目标。",
                                "Leave a wish or big goal for the upcoming year.",
                                "Laisse un souhait ou un grand objectif pour l'année à venir."
                            )
                        },
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = textSecondary
                    )

                    AppTextField(
                        value = futureText,
                        onValueChange = { newValue ->
                            hasUserEdited = true
                            futureText = newValue
                            viewModel.saveTimeCapsuleNote(type, upcomingPeriod, newValue)
                        },
                        placeholderText = tr(
                            language,
                            "Liebes zukünftiges Ich...",
                            "ძვირფასო მომავალო...",
                            "亲爱的未来的我...",
                            "Dear future self...",
                            "Cher futur moi..."
                        ),
                        modifier = Modifier.height(126.dp),
                        containerColor = when {
                            isEInk -> AppBg
                            isLight -> Color(0xFFF1F5F9)
                            else -> Color.Black.copy(alpha = 0.24f)
                        },
                        accentColor = futureAccent,
                        unfocusedBorderColor = when {
                            isEInk -> Color(0xFF111115)
                            isLight -> Color(0xFFCBD5E1)
                            else -> Color.White.copy(alpha = 0.22f)
                        },
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,
                        singleLine = false,
                        maxLines = 5,
                        testTag = "time_capsule_future_input"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (isEInk) AppCard else futureAccent.copy(alpha = if (isDark) 0.14f else 0.10f),
                            shape = FrequencyShapes.PillShape,
                            border = BorderStroke(
                                0.8.dp,
                                if (isEInk) Color(0xFF111115) else futureAccent.copy(alpha = 0.34f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Lock",
                                    tint = futureAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = tr(
                                        language,
                                        "Versiegelt bis $futurePeriodLabel",
                                        "დალუქულია $futurePeriodLabel-მდე",
                                        "密封至 $futurePeriodLabel",
                                        "Sealed until $futurePeriodLabel",
                                        "Scellée jusqu'à $futurePeriodLabel"
                                    ),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textPrimary
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = futureText.isNotBlank(),
                            enter = fadeIn() + scaleIn(initialScale = 0.85f)
                        ) {
                            val savedColor = if (isEInk || isLight) Color(0xFF047857) else SuccessGreen
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = savedColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = tr(language, "Gespeichert", "შენახულია", "已保存", "Saved", "Enregistré"),
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontSize = 11.5.sp,
                                    color = savedColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CapsuleEntrance(
    visible: Boolean,
    isEInk: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    if (isEInk) {
        Box(modifier = modifier) { content() }
        return
    }
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.80f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "capsuleEntrance"
    )
    Box(
        modifier = modifier.graphicsLayer {
            alpha = progress.coerceIn(0f, 1f)
            translationY = (1f - progress) * 24.dp.toPx()
            val s = 0.96f + 0.04f * progress
            scaleX = s
            scaleY = s
        }
    ) {
        content()
    }
}
