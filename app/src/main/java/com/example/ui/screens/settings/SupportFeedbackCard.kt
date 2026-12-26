package com.example.ui.screens.settings

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.theme.*
import com.frequent.habits.BuildConfig

@Composable
fun SupportFeedbackCard(
    language: String,
    context: Context,
    uriHandler: UriHandler,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val borderStroke = BorderStroke(if (isEInk) 1.5.dp else 1.dp, palette.border)
    val outlinedColors = ButtonDefaults.outlinedButtonColors(
        containerColor = palette.elevatedBg,
        contentColor = TextPrimary
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .frequencyGlowingBorder(
                glowColor = if (isEInk) Color.Black else accentColor,
                cornerRadius = FrequencyShapes.HeroCardRadius,
                borderWidth = if (isEInk) 1.5.dp else 1.75.dp,
                isDark = palette.isDark
            )
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape,
                borderColor = Color.Transparent,
                borderWidth = 0.dp
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = ErrorRed,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = tr(language, "Projekt & Feedback", "Project & Feedback"),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = tr(language, "Frequent Habits ist zu 100% werbefrei, open-source und offline-first. Unterstütze das Projekt gerne oder gib uns Feedback!", "Frequent Habits is 100% ad-free, open-source and offline-first. Support the project or give us feedback!"),
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.mutedMeta,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FrequencySecondaryButton(
                        text = tr(language, "GitHub Repo", "GitHub რეპო", "开源代码", "GitHub Repo"),
                        onClick = { uriHandler.openUri("https://github.com/FrequeNCy144/Frequent-Habits") },
                        accentColor = accentColor,
                        iconVector = Icons.Default.Code,
                        iconTint = palette.accentLuminous,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier.weight(1f)
                    )

                    FrequencySecondaryButton(
                        text = tr(language, "Feedback & Issues", "უკუკავშირი", "反馈与 Issue", "Feedback & Issues"),
                        onClick = { uriHandler.openUri("https://github.com/FrequeNCy144/Frequent-Habits/issues/new/choose") },
                        accentColor = accentColor,
                        iconVector = Icons.Default.BugReport,
                        iconTint = ErrorRed,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FrequencySecondaryButton(
                        text = tr(language, "App teilen", "გაზიარება", "分享应用", "Share App"),
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, tr(language, "Empfehlung: Frequent Habits", "Recommendation: Frequent Habits"))
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Hey! I'm using 'Frequent Habits' to track my daily habits and improve my routine. Fully ad-free, open-source, and offline-first! Check it out: https://github.com/FrequeNCy144/Frequent-Habits"
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, tr(language, "Teilen mit...", "Share with...")))
                        },
                        accentColor = accentColor,
                        iconVector = Icons.Default.Share,
                        iconTint = if (isEInk) Color(0xFF047857) else SuccessGreen,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier.weight(1f)
                    )

                    FrequencySecondaryButton(
                        text = tr(language, "Website", "ვებსაიტი", "官网", "Website"),
                        onClick = { uriHandler.openUri("https://www.frequency-apps.com/") },
                        accentColor = accentColor,
                        iconVector = Icons.Default.Language,
                        iconTint = if (isEInk) Color(0xFFD97706) else HabitOrange,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FrequencyPrimaryButton(
                    text = "Ko-fi",
                    onClick = { uriHandler.openUri("https://ko-fi.com/frequency_144") },
                    accentColor = accentColor,
                    iconVector = Icons.Default.Favorite,
                    containerColor = Color(0xFFFF5E5B),
                    contentColor = Color.White,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
                    modifier = Modifier.weight(1f)
                )

                FrequencyPrimaryButton(
                    text = "Liberapay",
                    onClick = { uriHandler.openUri("https://liberapay.com/FrequeNCy144") },
                    accentColor = accentColor,
                    iconVector = Icons.Default.Favorite,
                    containerColor = Color(0xFFF6C915),
                    contentColor = Color(0xFF1A1A1A),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Frequent Habits v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mutedMeta.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
