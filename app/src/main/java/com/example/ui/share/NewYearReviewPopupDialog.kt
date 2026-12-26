package com.example.ui.share

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.tr
import com.example.ui.theme.*

@Composable
fun NewYearReviewPopupDialog(
    reviewYear: Int,
    language: String,
    onStartReview: () -> Unit,
    onDismiss: () -> Unit,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val textColor = if (isEInk) TextPrimary else Color.White
    val secondaryColor = if (isEInk) TextSecondary else Color.White.copy(alpha = 0.85f)
    val accent = if (isEInk) palette.accentLuminous else accentColor

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = if (isEInk) AppCard else Color.Transparent,
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .widthIn(max = 460.dp)
                .clip(RoundedCornerShape(28.dp))
                .then(
                    if (isEInk) {
                        Modifier
                            .background(AppBg)
                            .border(2.dp, accent, RoundedCornerShape(28.dp))
                    } else {
                        Modifier
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF4C1D95),
                                        Color(0xFF1E1B4B),
                                        Color(0xFF0F172A)
                                    )
                                )
                            )
                            .border(2.dp, accent, RoundedCornerShape(28.dp))
                    }
                )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(
                            if (isEInk) Color(0xFFFEF3C7) else Color.White.copy(alpha = 0.15f),
                            CircleShape
                        )
                        .border(2.dp, if (isEInk) Color(0xFFD97706) else Color(0xFFF59E0B), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🎆", fontSize = 34.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = tr(
                        language,
                        "Dein $reviewYear Rückblick ist da! 🎉",
                        "თქვენი $reviewYear მიმოხილვა მზად არის! 🎉",
                        "你的 $reviewYear 年度回顾已就绪！🎉",
                        "Your $reviewYear Review is Ready! 🎉",
                        "Ton bilan $reviewYear est prêt ! 🎉"
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = textColor,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = tr(
                        language,
                        "Entdecke deine beeindruckenden Erfolge, Streaks und Top-Gewohnheiten des vergangenen Jahres in deiner persönlichen Story!",
                        "აღმოაჩინეთ გასული წლის თქვენი მაჩვენებლები, სერიები და მთავარი ჩვევები თქვენს პირად ისტორიაში!",
                        "在个性化互动回顾中，重温你过去一年的高光时刻、坚持连续与最佳习惯！",
                        "Discover your highlights, streaks and top habits from the past year in your personal interactive story!",
                        "Découvre tes temps forts, tes séries et tes meilleures habitudes de l'année écoulée dans ta rétrospective personnelle !"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryColor,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                FrequencyPrimaryButton(
                    text = tr(
                        language,
                        "Rückblick jetzt ansehen",
                        "იხილეთ ამბავი ახლა",
                        "立即查看回顾",
                        "View Story Now",
                        "Voir la rétrospective"
                    ),
                    onClick = {
                        onDismiss()
                        onStartReview()
                    },
                    accentColor = accentColor,
                    containerColor = accentColor,
                    iconVector = Icons.Default.AutoAwesome,
                    minHeight = 52.dp,
                    fontSize = 15.sp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "ny_popup_start_btn"
                )

                Spacer(modifier = Modifier.height(8.dp))

                FrequencyTextButton(
                    text = tr(language, "Später", "მოგვიანებით", "稍后", "Later", "Plus tard"),
                    onClick = onDismiss,
                    accentColor = accentColor,
                    color = if (isEInk) TextSecondary else Color.White.copy(alpha = 0.78f),
                    minHeight = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "ny_popup_later_btn"
                )
            }
        }
    }
}
