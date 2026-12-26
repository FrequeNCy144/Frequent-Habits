package com.example.ui.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.YearlyReviewData
import com.example.tr
import com.example.ui.components.StandardSheetDragHandle
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YearlyReviewShareDialog(
    year: Int,
    reviewData: YearlyReviewData,
    language: String,
    onDismiss: () -> Unit,
    accentColor: Color = PrimaryViolet
) {
    val context = LocalContext.current
    val palette = rememberFrequencyPalette(accentColor)
    val effectiveAccent = accentColor

    val bitmap = remember(year, reviewData, effectiveAccent, language) {
        renderYearlyReviewShareBitmap(
            context = context,
            year = year,
            reviewData = reviewData,
            language = language,
            accentColor = effectiveAccent
        )
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.cardBg,
        contentColor = TextPrimary,
        shape = FrequencyShapes.SheetShape,
        dragHandle = { StandardSheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    tint = palette.accentLuminous,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = tr(
                        language,
                        "Jahresrückblick teilen",
                        "წლიური მიმოხილვის გაზიარება",
                        "分享年度回顾",
                        "Share Yearly Review",
                        "Partager le bilan annuel"
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = FrequencyDisplayFontFamily,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .aspectRatio(1080f / 1350f)
                    .clip(FrequencyShapes.CardShape)
                    .border(1.dp, palette.border, FrequencyShapes.CardShape)
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Yearly Review Card Preview",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            FrequencyPrimaryButton(
                text = tr(
                    language,
                    "Rückblick jetzt teilen",
                    "მიმოხილვის გაზიარება",
                    "立即分享回顾",
                    "Share Review Now",
                    "Partager maintenant"
                ),
                onClick = {
                    val title = tr(
                        language,
                        "Jahresrückblick $year",
                        "$year მიმოხილვა",
                        "${year}年度回顾",
                        "$year Review",
                        "Bilan $year"
                    )
                    val summaryText = getSocialShareText(language)
                    shareBitmapImage(context, bitmap, title, summaryText)
                    onDismiss()
                },
                accentColor = accentColor,
                iconVector = Icons.Default.Share,
                minHeight = 52.dp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "btn_confirm_share_yearly"
            )
        }
    }
}

fun renderYearlyReviewShareBitmap(
    context: Context,
    year: Int,
    reviewData: YearlyReviewData,
    language: String,
    accentColor: Color
): Bitmap {
    val width = 1080
    val height = 1350
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val primaryInt = accentColor.toArgb()
    val bgStart = mixColorWithBlack(primaryInt, 0.18f)
    val bgEnd = mixColorWithBlack(primaryInt, 0.05f)

    val bgPaint = Paint().apply {
        isAntiAlias = true
        shader = android.graphics.LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            bgStart,
            bgEnd,
            android.graphics.Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    val borderPaint = Paint().apply {
        isAntiAlias = true
        color = primaryInt
        style = Paint.Style.STROKE
        strokeWidth = 12f
    }
    val cardRect = RectF(60f, 60f, width - 60f, height - 60f)
    canvas.drawRoundRect(cardRect, 48f, 48f, borderPaint)

    var currentY = 155f

    val headerPaint = Paint().apply {
        isAntiAlias = true
        color = if (primaryInt == android.graphics.Color.BLACK || primaryInt == 0xFF111115.toInt()) {
            android.graphics.Color.WHITE
        } else primaryInt
        textSize = 42f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        letterSpacing = 0.15f
    }
    canvas.drawText(
        tr(language, "JAHRESRÜCKBLICK", "წლიური მიმოხილვა", "年度回顾", "YEAR IN REVIEW", "BILAN ANNUEL"),
        width / 2f,
        currentY,
        headerPaint
    )
    currentY += 135f

    val datePaint = Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.WHITE
        textSize = 82f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("✨ $year ✨", width / 2f, currentY, datePaint)
    currentY += 110f

    val sepPaint = Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.argb(64, 255, 255, 255)
        strokeWidth = 3f
    }
    canvas.drawLine(140f, currentY, width - 140f, currentY, sepPaint)
    currentY += 105f

    val statPaint = TextPaint().apply {
        isAntiAlias = true
        color = android.graphics.Color.WHITE
        textSize = 44f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    val maxTextWidth = (width - 200).toFloat()

    fun drawStatLine(rawText: String) {
        val clipped = TextUtils.ellipsize(rawText, statPaint, maxTextWidth, TextUtils.TruncateAt.END).toString()
        canvas.drawText(clipped, width / 2f, currentY, statPaint)
        currentY += 86f
    }

    drawStatLine("🏆  ${reviewData.totalCompletions}  ${tr(language, "Abschlüsse", "დასრულება", "完成次数", "Completions", "Accomplis")}")
    drawStatLine("🎯  ${reviewData.successRate}%  ${tr(language, "Erfolgsquote", "წარმატების წილი", "成功率", "Success Rate", "Taux de réussite")}")
    drawStatLine("📅  ${reviewData.activeDaysCount} (${reviewData.activeDaysPercentage}%)  ${tr(language, "Aktive Tage", "აქტიური დღე", "活跃天数", "Active Days", "Jours actifs")}")

    if (reviewData.topHabit != null) {
        drawStatLine("👑  ${tr(language, "Top", "ტოპ", "最佳", "Top", "Top")}: ${reviewData.topHabit.name}")
    }

    drawStatLine("🗓️  ${tr(language, "Bester Monat", "საუკეთესო თვე", "最佳月份", "Best Month", "Meilleur mois")}: ${reviewData.bestMonthName}")
    drawStatLine("🔥  ${reviewData.longestStreak}  ${tr(language, "Beste Serie", "საუკეთესო სერია", "最高连胜", "Best Streak", "Meilleure série")}")

    drawFooterBranding(canvas, context, width, height)

    return bitmap
}
