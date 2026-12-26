package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath
import androidx.core.graphics.ColorUtils
import com.example.ui.HabitIconMapping
import com.example.ui.HabitMaterialIcons

object WidgetBitmapUtils {

    private fun drawImageVector(
        canvas: Canvas,
        imageVector: ImageVector,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        tintColor: Int
    ) {
        val vw = imageVector.viewportWidth.takeIf { it > 0f } ?: 24f
        val vh = imageVector.viewportHeight.takeIf { it > 0f } ?: 24f
        val sx = (right - left) / vw
        val sy = (bottom - top) / vh
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }

        fun drawGroup(group: VectorGroup) {
            canvas.save()
            if (group.translationX != 0f || group.translationY != 0f) {
                canvas.translate(group.translationX, group.translationY)
            }
            if (group.rotation != 0f || group.scaleX != 1f || group.scaleY != 1f) {
                canvas.translate(group.pivotX, group.pivotY)
                if (group.rotation != 0f) canvas.rotate(group.rotation)
                if (group.scaleX != 1f || group.scaleY != 1f) canvas.scale(group.scaleX, group.scaleY)
                canvas.translate(-group.pivotX, -group.pivotY)
            }
            for (node in group) {
                when (node) {
                    is VectorGroup -> drawGroup(node)
                    is VectorPath -> {
                        val composePath = node.pathData.toPath()
                        val androidPath = composePath.asAndroidPath()
                        androidPath.fillType = if (node.pathFillType == PathFillType.EvenOdd) {
                            Path.FillType.EVEN_ODD
                        } else {
                            Path.FillType.WINDING
                        }
                        if (node.fill != null && node.fillAlpha > 0f) {
                            paint.style = Paint.Style.FILL
                            val alpha = (Color.alpha(tintColor) * node.fillAlpha).toInt().coerceIn(0, 255)
                            paint.color = ColorUtils.setAlphaComponent(tintColor, alpha)
                            canvas.drawPath(androidPath, paint)
                        }
                        if (node.stroke != null && node.strokeAlpha > 0f && node.strokeLineWidth > 0f) {
                            paint.style = Paint.Style.STROKE
                            paint.strokeWidth = node.strokeLineWidth
                            val alpha = (Color.alpha(tintColor) * node.strokeAlpha).toInt().coerceIn(0, 255)
                            paint.color = ColorUtils.setAlphaComponent(tintColor, alpha)
                            canvas.drawPath(androidPath, paint)
                        }
                    }
                }
            }
            canvas.restore()
        }

        canvas.save()
        canvas.translate(left, top)
        canvas.scale(sx, sy)
        drawGroup(imageVector.root)
        canvas.restore()
    }

    fun getColorInt(colorName: String): Int {
        return HabitIconMapping.getColorInt(colorName)
    }

    fun ensureEInkContrast(colorInt: Int): Int {
        return if (ColorUtils.calculateLuminance(colorInt) > 0.42) {
            ColorUtils.blendARGB(colorInt, 0xFF0F172A.toInt(), 0.32f)
        } else {
            colorInt
        }
    }

    fun resolveCardOpacityFraction(
        widgetOpacity: Float,
        isDark: Boolean,
        isEInk: Boolean
    ): Float {
        if (isEInk) return 1f
        val clamped = widgetOpacity.coerceIn(0f, 1f)
        val floor = if (isDark) 0.28f else 0.40f
        return (floor + (1f - floor) * clamped).coerceIn(floor, 1f)
    }

    fun resolveCardAlphaInt(
        widgetOpacity: Float,
        isDark: Boolean,
        isEInk: Boolean
    ): Int {
        return (resolveCardOpacityFraction(widgetOpacity, isDark, isEInk) * 255f)
            .toInt()
            .coerceIn(0, 255)
    }

    fun resolveLayerListAlphaInt(targetFraction: Float): Int {
        val clamped = targetFraction.coerceIn(0f, 1f)
        if (clamped >= 0.999f) return 255
        if (clamped <= 0.001f) return 0
        val singleLayerFraction = 1f - kotlin.math.sqrt((1f - clamped).toDouble()).toFloat()
        return (singleLayerFraction * 255f).toInt().coerceIn(0, 255)
    }

    fun drawProgressBarBitmap(
        progressPercent: Int,
        completedCount: Int,
        totalCount: Int,
        isCompleted: Boolean,
        accentColorInt: Int,
        isDark: Boolean,
        isEInk: Boolean = false,
        targetWidthPx: Int = 520,
        targetHeightPx: Int = 48,
        density: Float = 2f,
        densityDpi: Int = 0,
        opacity: Float = 1f
    ): Bitmap {
        val width = targetWidthPx.coerceIn(120, 1400)
        val height = targetHeightPx.coerceIn(24, 160)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            if (densityDpi > 0) this.density = densityDpi
        }
        val canvas = Canvas(bitmap)

        val clampedPercent = progressPercent.coerceIn(0, 100)
        val strokeWidth = ((if (isEInk) 1.5f else 1.0f) * density).coerceIn(1.5f, 6f)
        val halfStroke = strokeWidth / 2f
        val cornerRadius = (height / 2f) - halfStroke
        val rect = RectF(halfStroke, halfStroke, width.toFloat() - halfStroke, height.toFloat() - halfStroke)

        val effectiveAccent = if (isEInk) ensureEInkContrast(accentColorInt) else accentColorInt
        val cardFraction = resolveCardOpacityFraction(opacity, isDark, isEInk)
        val trackAlpha = if (isEInk) 255 else (cardFraction * 255f).toInt().coerceIn(0, 255)
        val trackBase = when {
            isEInk -> 0xFFF3F4F6.toInt()
            isDark -> ColorUtils.blendARGB(0xFF1B2030.toInt(), effectiveAccent, 0.12f)
            else -> ColorUtils.blendARGB(0xFFE6EBF5.toInt(), effectiveAccent, 0.08f)
        }
        val trackColor = ColorUtils.setAlphaComponent(trackBase, trackAlpha)

        // 1. Background Pill Track
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = trackColor
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, trackPaint)

        // 2. Progress Fill
        val fillColor = when {
            isCompleted && isEInk -> 0xFF047857.toInt()
            isCompleted -> 0xFF10B981.toInt()
            else -> effectiveAccent
        }
        val fillWidth = (rect.width() * (clampedPercent / 100f)).coerceIn(0f, rect.width())
        val clipPath = Path().apply {
            addRoundRect(rect, cornerRadius, cornerRadius, Path.Direction.CW)
        }

        if (clampedPercent > 0 && fillWidth > 0f) {
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = fillColor
            }
            canvas.save()
            canvas.clipPath(clipPath)
            canvas.drawRect(rect.left, rect.top, rect.left + fillWidth, rect.bottom, fillPaint)
            canvas.restore()
        }

        // 3. Pill Border
        val borderBase = when {
            isEInk -> 0xFF111115.toInt()
            isCompleted -> 0xFF10B981.toInt()
            isDark -> ColorUtils.blendARGB(0xFF394566.toInt(), effectiveAccent, 0.28f)
            else -> ColorUtils.blendARGB(0xFFC1CBE0.toInt(), effectiveAccent, 0.26f)
        }
        val borderAlpha = if (isEInk) 255 else (cardFraction * 255f).toInt().coerceIn(0, 255)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            color = ColorUtils.setAlphaComponent(borderBase, borderAlpha)
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, borderPaint)

        return bitmap
    }

    fun drawFrequencyIconBadgeBitmap(
        context: Context,
        iconName: String,
        colorInt: Int,
        isDark: Boolean,
        isEInk: Boolean = false
    ): Bitmap {
        val size = 72
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val effectiveColor = when {
            isEInk -> ensureEInkContrast(colorInt)
            isDark -> ColorUtils.blendARGB(colorInt, Color.WHITE, 0.14f)
            else -> colorInt
        }
        val radius = (size / 2f) - 2f

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = ColorUtils.setAlphaComponent(
                effectiveColor,
                if (isEInk) 34 else if (isDark) 44 else 30
            )
        }
        canvas.drawCircle(size / 2f, size / 2f, radius, bgPaint)

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = if (isEInk) 3f else 2.2f
            color = ColorUtils.setAlphaComponent(effectiveColor, if (isEInk) 185 else 115)
        }
        canvas.drawCircle(size / 2f, size / 2f, radius - 1f, ringPaint)

        val inset = 17f
        val vector = HabitMaterialIcons.get(iconName)
        drawImageVector(canvas, vector, inset, inset, size - inset, size - inset, effectiveColor)
        return bitmap
    }

    fun drawIconToBitmap(context: Context, iconName: String, colorInt: Int): Bitmap {
        val size = 48
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val inset = 4f
        val vector = HabitMaterialIcons.get(iconName)
        drawImageVector(canvas, vector, inset, inset, size - inset, size - inset, colorInt)
        return bitmap
    }

    fun drawWidgetBackgroundBitmapStatic(
        isDark: Boolean,
        opacity: Float,
        isEInk: Boolean = false,
        targetWidthPx: Int = 400,
        targetHeightPx: Int = 400,
        accentColorInt: Int = 0xFF783CFA.toInt()
    ): Bitmap {
        val width = targetWidthPx.coerceIn(80, 2400)
        val height = targetHeightPx.coerceIn(50, 2400)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val minDim = width.coerceAtMost(height)
        val cornerRadius = (26f * (minDim / 400f).coerceIn(0.45f, 1.15f)).coerceIn(12f, 30f)
        val strokeWidth = if (isEInk) 4f else 2.5f
        val halfStroke = strokeWidth / 2f
        val rect = RectF(halfStroke, halfStroke, width.toFloat() - halfStroke, height.toFloat() - halfStroke)

        if (isEInk) {
            // Pure white opaque paper background with crisp E-Ink outline (zero glow/blur)
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = Color.WHITE
            }
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, fillPaint)

            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                this.strokeWidth = strokeWidth
                color = 0xFF111115.toInt()
            }
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, borderPaint)
            return bitmap
        }

        val clampedOpacity = opacity.coerceIn(0f, 1f)
        val alphaInt = (clampedOpacity * 255).toInt()

        if (alphaInt > 0) {
            val baseColor = if (isDark) {
                ColorUtils.blendARGB(0xFF05060C.toInt(), accentColorInt, 0.055f)
            } else {
                ColorUtils.blendARGB(0xFFEBEEF6.toInt(), accentColorInt, 0.03f)
            }
            val fillColor = ColorUtils.setAlphaComponent(baseColor, alphaInt)

            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = fillColor
            }
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, fillPaint)

            // Delicate Frequency top ambient radial glow
            val clipPath = Path().apply {
                addRoundRect(rect, cornerRadius, cornerRadius, Path.Direction.CW)
            }
            val glowAlpha = ((if (isDark) 24 else 16) * clampedOpacity).toInt().coerceIn(0, 255)
            if (glowAlpha > 0) {
                val glowRadius = width.coerceAtLeast(120).toFloat() * 0.9f
                val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        width * 0.5f,
                        -height * 0.08f,
                        glowRadius,
                        ColorUtils.setAlphaComponent(accentColorInt, glowAlpha),
                        Color.TRANSPARENT,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.save()
                canvas.clipPath(clipPath)
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glowPaint)
                canvas.restore()
            }

            if (clampedOpacity > 0.1f) {
                val borderBase = if (isDark) {
                    ColorUtils.blendARGB(0xFF2B3554.toInt(), accentColorInt, 0.26f)
                } else {
                    ColorUtils.blendARGB(0xFFC1CBE0.toInt(), accentColorInt, 0.24f)
                }
                val strokeAlpha = (alphaInt * 0.9f).toInt().coerceIn(0, 255)
                val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    this.strokeWidth = strokeWidth
                    color = ColorUtils.setAlphaComponent(borderBase, strokeAlpha)
                }
                canvas.drawRoundRect(rect, cornerRadius, cornerRadius, borderPaint)
            }
        }

        return bitmap
    }

    fun drawFolderCardBgBitmap(
        folderColorInt: Int,
        isDark: Boolean,
        isEInk: Boolean = false,
        targetWidthPx: Int = 600,
        targetHeightPx: Int = 96,
        density: Float = 2f
    ): Bitmap {
        val width = targetWidthPx.coerceIn(160, 1200)
        val height = targetHeightPx.coerceIn(48, 400)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val effectiveFolderColor = if (isEInk) ensureEInkContrast(folderColorInt) else folderColorInt
        val strokeWidth = (if (isEInk) 1.6f else 1.25f) * density
        val halfStroke = strokeWidth / 2f
        val cornerRadius = (16f * density).coerceAtMost(height / 2f)
        val rect = RectF(halfStroke, halfStroke, width.toFloat() - halfStroke, height.toFloat() - halfStroke)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = when {
                isEInk -> Color.WHITE
                isDark -> ColorUtils.blendARGB(0xFF0D1120.toInt(), effectiveFolderColor, 0.09f)
                else -> ColorUtils.blendARGB(0xFFFFFFFF.toInt(), effectiveFolderColor, 0.045f)
            }
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, fillPaint)

        val borderColor = when {
            isEInk -> effectiveFolderColor
            isDark -> ColorUtils.blendARGB(0xFF2B3554.toInt(), effectiveFolderColor, 0.48f)
            else -> ColorUtils.blendARGB(0xFFC1CBE0.toInt(), effectiveFolderColor, 0.42f)
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            color = borderColor
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, borderPaint)

        return bitmap
    }
}
