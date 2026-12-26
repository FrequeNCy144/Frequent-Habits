package com.example.ui.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.res.ResourcesCompat
import com.example.tr
import com.frequent.habits.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

fun renderProfileShareBitmap(
    context: Context,
    userName: String,
    profileImageUri: String,
    totalCompletions: Int,
    totalCheckIns: Int,
    activeHabits: Int,
    longestStreak: Int,
    accentColor: Color,
    language: String,
    overallStrength: Int = -1,
    perfectDaysTotal: Int = -1,
    cardStyleIndex: Int = 0
): Bitmap {
    val width = 1080
    val height = 1350
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val jakartaFont = loadSafeTypeface(context, R.font.plus_jakarta_sans, Typeface.BOLD)
    val jakartaRegular = loadSafeTypeface(context, R.font.plus_jakarta_sans, Typeface.NORMAL)
    val loraItalic = loadSafeTypeface(context, R.font.lora, Typeface.ITALIC)

    val rawAccentInt = accentColor.toArgb()
    val isDarkAccent = accentColor.luminance() < 0.22f
    val isLightCard = cardStyleIndex == 1
    val highlightInt = when {
        isLightCard && accentColor.luminance() > 0.72f -> 0xFF4F46E5.toInt()
        !isLightCard && isDarkAccent -> 0xFFA78BFA.toInt()
        else -> rawAccentInt
    }

    val canvasTop: Int
    val canvasBottom: Int
    val cardFill: Int
    val tileFill: Int
    val tileBorder: Int
    val textPrimaryInt: Int
    val textMutedInt: Int
    val ringColorInt: Int
    val auraAlpha: Int

    when (cardStyleIndex) {
        1 -> { // Frequency Light
            canvasTop = 0xFFFAF8FB.toInt()
            canvasBottom = 0xFFEDEAF6.toInt()
            cardFill = 0xCCFFFFFF.toInt()
            tileFill = 0xFFF7F6FB.toInt()
            tileBorder = withAlpha(0xFF181822.toInt(), 28)
            textPrimaryInt = 0xFF111118.toInt()
            textMutedInt = 0xFF5D5E70.toInt()
            ringColorInt = withAlpha(highlightInt, 42)
            auraAlpha = 36
        }
        2 -> { // Resonance Glow
            canvasTop = mixColorWithBlack(highlightInt, 0.24f)
            canvasBottom = 0xFF07070C.toInt()
            cardFill = 0xA60E0F18.toInt()
            tileFill = 0xCC161826.toInt()
            tileBorder = withAlpha(highlightInt, 78)
            textPrimaryInt = 0xFFF8FAFC.toInt()
            textMutedInt = 0xFFB2B4C8.toInt()
            ringColorInt = withAlpha(highlightInt, 56)
            auraAlpha = 88
        }
        else -> { // Frequency Obsidian (Default Dark)
            canvasTop = 0xFF06060A.toInt()
            canvasBottom = 0xFF10101A.toInt()
            cardFill = 0xFF0E0E15.toInt()
            tileFill = 0xFF161621.toInt()
            tileBorder = withAlpha(0xFFFFFFFF.toInt(), 30)
            textPrimaryInt = 0xFFF8FAFC.toInt()
            textMutedInt = 0xFF9CA0B5.toInt()
            ringColorInt = withAlpha(highlightInt, 46)
            auraAlpha = 64
        }
    }

    // 1. Background gradient
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            canvasTop, canvasBottom, Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    // 2. Radial Frequency aura behind hero focal point
    val centerX = width / 2f
    val heroCenterY = 305f
    val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            centerX, heroCenterY, 520f,
            intArrayOf(withAlpha(highlightInt, auraAlpha), withAlpha(highlightInt, 0)),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawCircle(centerX, heroCenterY, 520f, auraPaint)

    // 3. Outer Floating Frequency Glass Shell
    val shellRect = RectF(48f, 48f, width - 48f, height - 48f)
    val shellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cardFill
    }
    canvas.drawRoundRect(shellRect, 48f, 48f, shellPaint)

    val shellBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
        shader = LinearGradient(
            shellRect.left, shellRect.top, shellRect.right, shellRect.bottom,
            withAlpha(highlightInt, if (isLightCard) 95 else 135),
            withAlpha(if (isLightCard) 0xFF111118.toInt() else 0xFFFFFFFF.toInt(), 28),
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRoundRect(shellRect, 48f, 48f, shellBorderPaint)

    // 4. Harmonic Orbit Rings behind Avatar
    val orbitRadii = floatArrayOf(128f, 185f, 250f)
    orbitRadii.forEachIndexed { idx, r ->
        val orbitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = if (idx == 0) 2.2f else 1.4f
            color = withAlpha(ringColorInt, (68 - idx * 18).coerceAtLeast(18))
            if (idx == 1) {
                pathEffect = DashPathEffect(floatArrayOf(10f, 12f), 0f)
            }
        }
        canvas.drawCircle(centerX, heroCenterY, r, orbitPaint)
    }

    // 5. Top Brand Strip (Frequency Pill + Date Stamp)
    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = highlightInt }
    canvas.drawCircle(104f, 114f, 7f, dotPaint)

    val brandTagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textMutedInt
        textSize = 24f
        typeface = jakartaFont
        isFakeBoldText = true
        letterSpacing = 0.22f
        textAlign = Paint.Align.LEFT
    }
    canvas.drawText(
        tr(language, "MEINE FREQUENZ", "ჩემი სიხშირე", "我的频率", "MY FREQUENCY", "MA FRÉQUENCE"),
        126f,
        122f,
        brandTagPaint
    )

    val dateLabel = formatShareMonthYear(language)
    val dateTagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = highlightInt
        textSize = 24f
        typeface = jakartaFont
        isFakeBoldText = true
        textAlign = Paint.Align.RIGHT
    }
    canvas.drawText(dateLabel, width - 98f, 122f, dateTagPaint)

    // 6. Avatar with luminous halo
    val displayName = userName.ifBlank {
        tr(language, "Gewohnheiten Held", "ჩვევების გმირი", "习惯达人", "Habit Hero", "Héros des habitudes")
    }
    val avatarRadius = 86f
    val avatarBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = highlightInt
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }
    val avatarBitmap = loadBitmapFromUri(context, profileImageUri)
    if (avatarBitmap != null) {
        drawCircularAvatar(canvas, avatarBitmap, centerX, heroCenterY, avatarRadius, avatarBorderPaint)
    } else {
        val monogramFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                centerX - avatarRadius, heroCenterY - avatarRadius,
                centerX + avatarRadius, heroCenterY + avatarRadius,
                highlightInt, mixColorWithBlack(highlightInt, 0.55f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(centerX, heroCenterY, avatarRadius, monogramFill)
        canvas.drawCircle(centerX, heroCenterY, avatarRadius, avatarBorderPaint)

        val monogramTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 78f
            typeface = jakartaFont
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val letter = displayName.firstOrNull()?.uppercase() ?: "F"
        val bounds = Rect()
        monogramTextPaint.getTextBounds(letter, 0, 1, bounds)
        canvas.drawText(letter, centerX, heroCenterY + bounds.height() / 2f - bounds.bottom, monogramTextPaint)
    }

    // 7. Display Name & Serif Tagline
    val maxTitleWidth = width - 190f
    val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textPrimaryInt
        textSize = 56f
        typeface = jakartaFont
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
    }
    drawFittedText(canvas, displayName, centerX, 466f, namePaint, maxTitleWidth, 30f)

    val subtitleText = tr(
        language,
        "Frequenz & Fortschritts-Bilanz",
        "სიხშირისა და პროგრესის შეჯამება",
        "频率与习惯进度报告",
        "Frequency & Progress Summary",
        "Bilan de fréquence et progrès"
    )
    val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textMutedInt
        textSize = 27f
        typeface = loraItalic
        textAlign = Paint.Align.CENTER
    }
    drawFittedText(canvas, subtitleText, centerX, 512f, subtitlePaint, maxTitleWidth, 18f)

    // 8. Strength Progress Strip (if available) or crisp divider
    var gridTop = 580f
    if (overallStrength >= 0) {
        val clampedStrength = overallStrength.coerceIn(0, 100)
        val stripLeft = 98f
        val stripRight = width - 98f
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMutedInt
            textSize = 21f
            typeface = jakartaFont
            isFakeBoldText = true
            letterSpacing = 0.14f
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText(
            tr(language, "GESAMT-STÄRKE", "საერთო სიძლიერე", "综合稳固度", "OVERALL STRENGTH", "FORCE GLOBALE"),
            stripLeft,
            568f,
            labelPaint
        )
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = highlightInt
            textSize = 26f
            typeface = jakartaFont
            isFakeBoldText = true
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("$clampedStrength / 100", stripRight, 568f, valPaint)

        val barTop = 584f
        val barBottom = 598f
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tileFill }
        canvas.drawRoundRect(RectF(stripLeft, barTop, stripRight, barBottom), 7f, 7f, trackPaint)

        val fillWidth = ((stripRight - stripLeft) * (clampedStrength / 100f)).coerceAtLeast(18f)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                stripLeft, barTop, stripLeft + fillWidth, barTop,
                highlightInt, 0xFF34D399.toInt(), Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(RectF(stripLeft, barTop, stripLeft + fillWidth, barBottom), 7f, 7f, fillPaint)
        gridTop = 636f
    }

    // 9. Bento 2x2 Stat Cards
    val gridLeft = 96f
    val gridRight = width - 96f
    val colGap = 24f
    val rowGap = 24f
    val cardW = (gridRight - gridLeft - colGap) / 2f
    val cardH = 204f

    val fourthVal = if (perfectDaysTotal >= 0) perfectDaysTotal else totalCheckIns
    val fourthLabel = if (perfectDaysTotal >= 0) {
        tr(language, "Perfekte Tage", "იდეალური დღეები", "完美天数", "Perfect Days", "Jours parfaits")
    } else {
        tr(language, "Check-ins", "შემოწმებები", "打卡次数", "Check-ins", "Enregistrements")
    }

    drawBentoStatCard(
        canvas = canvas,
        rect = RectF(gridLeft, gridTop, gridLeft + cardW, gridTop + cardH),
        value = "$totalCompletions",
        label = tr(language, "Abschlüsse", "შესრულებები", "累计完成", "Completions", "Accomplis"),
        badgeColor = highlightInt,
        iconType = BentoIconType.CHECK,
        tileFill = tileFill,
        tileBorder = tileBorder,
        textPrimary = textPrimaryInt,
        textMuted = textMutedInt,
        boldFont = jakartaFont,
        regularFont = jakartaRegular
    )

    drawBentoStatCard(
        canvas = canvas,
        rect = RectF(gridLeft + cardW + colGap, gridTop, gridRight, gridTop + cardH),
        value = "$longestStreak",
        label = tr(language, "Beste Serie (Tage)", "საუკეთესო სერია", "最长连续天数", "Best Streak (Days)", "Meilleure série"),
        badgeColor = if (isLightCard) 0xFFD97706.toInt() else 0xFFFB923C.toInt(),
        iconType = BentoIconType.FLAME,
        tileFill = tileFill,
        tileBorder = tileBorder,
        textPrimary = textPrimaryInt,
        textMuted = textMutedInt,
        boldFont = jakartaFont,
        regularFont = jakartaRegular
    )

    val row2Top = gridTop + cardH + rowGap
    drawBentoStatCard(
        canvas = canvas,
        rect = RectF(gridLeft, row2Top, gridLeft + cardW, row2Top + cardH),
        value = "$activeHabits",
        label = tr(language, "Aktive Habits", "აქტიური ჩვევები", "进行中习惯", "Active Habits", "Habitudes actives"),
        badgeColor = if (isLightCard) 0xFF0284C7.toInt() else 0xFF38BDF8.toInt(),
        iconType = BentoIconType.PULSE,
        tileFill = tileFill,
        tileBorder = tileBorder,
        textPrimary = textPrimaryInt,
        textMuted = textMutedInt,
        boldFont = jakartaFont,
        regularFont = jakartaRegular
    )

    drawBentoStatCard(
        canvas = canvas,
        rect = RectF(gridLeft + cardW + colGap, row2Top, gridRight, row2Top + cardH),
        value = "$fourthVal",
        label = fourthLabel,
        badgeColor = if (isLightCard) 0xFF047857.toInt() else 0xFF34D399.toInt(),
        iconType = BentoIconType.SPARKLE,
        tileFill = tileFill,
        tileBorder = tileBorder,
        textPrimary = textPrimaryInt,
        textMuted = textMutedInt,
        boldFont = jakartaFont,
        regularFont = jakartaRegular
    )

    // 10. Harmonic Frequency Wave Divider above footer
    val waveY = 1142f
    val wavePath = Path()
    val waveStart = 120f
    val waveEnd = width - 120f
    val steps = 80
    for (s in 0..steps) {
        val t = s.toFloat() / steps.toFloat()
        val x = waveStart + (waveEnd - waveStart) * t
        val env = sin(t * PI).toFloat()
        val y = waveY + sin(t * PI * 6.0).toFloat() * 14f * env
        if (s == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
    }
    val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        strokeCap = Paint.Cap.ROUND
        shader = LinearGradient(
            waveStart, waveY, waveEnd, waveY,
            intArrayOf(
                withAlpha(highlightInt, 0),
                withAlpha(highlightInt, 170),
                withAlpha(highlightInt, 0)
            ),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawPath(wavePath, wavePaint)

    // 11. Modern Footer Branding
    drawFooterBranding(
        canvas = canvas,
        context = context,
        width = width,
        height = height,
        textColor = textPrimaryInt,
        brandTypeface = jakartaFont
    )

    return bitmap
}

private enum class BentoIconType { CHECK, FLAME, PULSE, SPARKLE }

private fun drawBentoStatCard(
    canvas: Canvas,
    rect: RectF,
    value: String,
    label: String,
    badgeColor: Int,
    iconType: BentoIconType,
    tileFill: Int,
    tileBorder: Int,
    textPrimary: Int,
    textMuted: Int,
    boldFont: Typeface,
    regularFont: Typeface
) {
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tileFill }
    canvas.drawRoundRect(rect, 30f, 30f, bgPaint)

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.8f
        color = tileBorder
    }
    canvas.drawRoundRect(rect, 30f, 30f, borderPaint)

    // Top-left geometric badge
    val badgeCx = rect.left + 44f
    val badgeCy = rect.top + 44f
    val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(badgeColor, 38) }
    canvas.drawCircle(badgeCx, badgeCy, 22f, badgeBgPaint)
    val badgeRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.6f
        color = withAlpha(badgeColor, 110)
    }
    canvas.drawCircle(badgeCx, badgeCy, 22f, badgeRingPaint)

    drawBentoVectorGlyph(canvas, badgeCx, badgeCy, badgeColor, iconType)

    // Value
    val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textPrimary
        textSize = 58f
        typeface = boldFont
        isFakeBoldText = true
        textAlign = Paint.Align.LEFT
    }
    drawFittedText(canvas, value, rect.left + 26f, rect.top + 128f, valPaint, rect.width() - 52f, 34f)

    // Label
    val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textMuted
        textSize = 23f
        typeface = regularFont
        textAlign = Paint.Align.LEFT
    }
    drawFittedText(canvas, label, rect.left + 26f, rect.top + 168f, lblPaint, rect.width() - 52f, 16f)
}

private fun drawBentoVectorGlyph(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    color: Int,
    type: BentoIconType
) {
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.STROKE
        strokeWidth = 3.2f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.FILL
    }
    when (type) {
        BentoIconType.CHECK -> {
            val p = Path().apply {
                moveTo(cx - 8f, cy + 1f)
                lineTo(cx - 2f, cy + 7f)
                lineTo(cx + 9f, cy - 6f)
            }
            canvas.drawPath(p, strokePaint)
        }
        BentoIconType.FLAME -> {
            val p = Path().apply {
                moveTo(cx, cy - 11f)
                cubicTo(cx + 8f, cy - 4f, cx + 10f, cy + 4f, cx + 5f, cy + 9f)
                cubicTo(cx + 2f, cy + 12f, cx - 2f, cy + 12f, cx - 5f, cy + 9f)
                cubicTo(cx - 10f, cy + 4f, cx - 7f, cy - 3f, cx - 2f, cy - 6f)
                cubicTo(cx - 2f, cy - 1f, cx + 1f, cy - 4f, cx, cy - 11f)
                close()
            }
            canvas.drawPath(p, fillPaint)
        }
        BentoIconType.PULSE -> {
            canvas.drawCircle(cx, cy, 9.5f, strokePaint)
            canvas.drawCircle(cx, cy, 4f, fillPaint)
        }
        BentoIconType.SPARKLE -> {
            val p = Path().apply {
                moveTo(cx, cy - 10f)
                lineTo(cx + 2.8f, cy - 2.8f)
                lineTo(cx + 10f, cy)
                lineTo(cx + 2.8f, cy + 2.8f)
                lineTo(cx, cy + 10f)
                lineTo(cx - 2.8f, cy + 2.8f)
                lineTo(cx - 10f, cy)
                lineTo(cx - 2.8f, cy - 2.8f)
                close()
            }
            canvas.drawPath(p, fillPaint)
        }
    }
}

private fun formatShareMonthYear(language: String): String {
    val today = LocalDate.now()
    val locale = when (language) {
        "de" -> Locale.GERMANY
        "fr" -> Locale.FRANCE
        "zh" -> Locale.SIMPLIFIED_CHINESE
        "ka" -> Locale.forLanguageTag("ka")
        "ru" -> Locale.forLanguageTag("ru")
        else -> Locale.US
    }
    return try {
        today.format(DateTimeFormatter.ofPattern("MMM yyyy", locale)).uppercase(locale)
    } catch (_: Exception) {
        "${today.year}"
    }
}

private fun loadSafeTypeface(context: Context, fontRes: Int, style: Int): Typeface {
    return try {
        ResourcesCompat.getFont(context, fontRes) ?: Typeface.create(Typeface.DEFAULT, style)
    } catch (_: Throwable) {
        Typeface.create(Typeface.DEFAULT, style)
    }
}

private fun withAlpha(color: Int, alpha: Int): Int {
    return android.graphics.Color.argb(
        alpha.coerceIn(0, 255),
        android.graphics.Color.red(color),
        android.graphics.Color.green(color),
        android.graphics.Color.blue(color)
    )
}

internal fun drawFittedText(
    canvas: Canvas,
    text: String,
    anchorX: Float,
    y: Float,
    paint: Paint,
    maxWidth: Float,
    minSize: Float
) {
    var currentSize = paint.textSize
    while (currentSize > minSize && paint.measureText(text) > maxWidth) {
        currentSize -= 2f
        paint.textSize = currentSize
    }
    var drawnText = text
    if (paint.measureText(drawnText) > maxWidth && drawnText.length > 3) {
        val ellipsis = "…"
        var end = drawnText.length - 1
        while (end > 1 && paint.measureText(drawnText.substring(0, end) + ellipsis) > maxWidth) {
            end--
        }
        drawnText = drawnText.substring(0, end) + ellipsis
    }
    canvas.drawText(drawnText, anchorX, y, paint)
}
