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
import com.example.data.MonthlyReviewData
import com.example.tr
import com.example.ui.components.StandardSheetDragHandle
import com.example.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyReviewShareDialog(
    year: Int,
    reviewData: MonthlyReviewData,
    language: String,
    onDismiss: () -> Unit,
    accentColor: Color = PrimaryViolet
) {
    val context = LocalContext.current
    val palette = rememberFrequencyPalette(accentColor)
    val effectiveAccent = accentColor

    val bitmap = remember(year, reviewData, effectiveAccent, language) {
        renderMonthlyReviewShareBitmap(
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
                        "Monatsrückblick teilen",
                        "ყოველთვიური მიმოხილვის გაზიარება",
                        "分享月度回顾",
                        "Share Monthly Review",
                        "Partager le bilan mensuel"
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
                    contentDescription = "Monthly Review Card Preview",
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
                        "Monatsrückblick ${reviewData.monthName} $year",
                        "${reviewData.monthName} $year მიმოხილვა",
                        "${year}年${reviewData.monthName}月度回顾",
                        "${reviewData.monthName} $year Review",
                        "Bilan ${reviewData.monthName} $year"
                    )
                    val summaryText = getSocialShareText(language)
                    shareBitmapImage(context, bitmap, title, summaryText)
                    onDismiss()
                },
                accentColor = accentColor,
                iconVector = Icons.Default.Share,
                minHeight = 52.dp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "btn_confirm_share_monthly"
            )
        }
    }
}

fun renderMonthlyReviewShareBitmap(
    context: Context,
    year: Int,
    reviewData: MonthlyReviewData,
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
        tr(language, "MONATSRÜCKBLICK", "ყოველთვიური მიმოხილვა", "月度回顾", "MONTHLY REVIEW", "BILAN MENSUEL"),
        width / 2f,
        currentY,
        headerPaint
    )
    currentY += 135f

    val loc = when (language) {
        "de" -> Locale.GERMANY
        "fr" -> Locale.FRANCE
        "ka" -> Locale.forLanguageTag("ka")
        "zh" -> Locale.SIMPLIFIED_CHINESE
        "ru" -> Locale.forLanguageTag("ru")
        else -> Locale.US
    }
    val datePaint = Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.WHITE
        textSize = 76f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("✨ ${reviewData.monthName.uppercase(loc)} $year ✨", width / 2f, currentY, datePaint)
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
    drawStatLine("⭐  ${reviewData.perfectDaysCount}  ${tr(language, "Perfekte Tage", "იდეალური დღე", "完美天数", "Perfect Days", "Jours parfaits")}")
    drawStatLine("📈  Score: ${reviewData.endScore} (${if (reviewData.scoreDelta >= 0) "+" else ""}${reviewData.scoreDelta})")

    if (reviewData.mvpHabit != null) {
        drawStatLine("👑  ${tr(language, "MVP", "MVP", "最佳", "MVP", "MVP")}: ${reviewData.mvpHabit.name}")
    }

    drawStatLine("⚡  ${tr(language, "Top-Tag", "ტოპ დღე", "最佳日", "Power Day", "Meilleur jour")}: ${reviewData.bestDayOfWeekName}")

    drawFooterBranding(canvas, context, width, height)

    return bitmap
}
