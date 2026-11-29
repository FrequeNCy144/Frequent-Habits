package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import com.example.ui.HabitIconMapping

object WidgetBitmapUtils {

    fun getColorInt(colorName: String): Int {
        return com.example.ui.HabitIconMapping.getColorInt(colorName)
    }

    fun drawProgressBarBitmap(
        progressPercent: Int,
        isCompleted: Boolean,
        accentColorInt: Int,
        isDark: Boolean,
        isEInk: Boolean = false
    ): Bitmap {
        val width = 400
        val height = 24
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cornerRadius = 12f
        val rect = RectF(0f, 0f, width.toFloat(), height.toFloat())

        // 1. Background Track
        val trackPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.FILL
            color = when {
                isEInk -> Color.WHITE
                isDark -> Color.parseColor("#20FFFFFF")
                else -> Color.parseColor("#EAEAEF")
            }
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, trackPaint)

        // 2. Progress Fill
        if (progressPercent > 0) {
            val fillColor = when {
                isEInk -> Color.parseColor("#111115")
                isCompleted -> Color.parseColor("#10B981")
                else -> accentColorInt
            }
            val fillPaint = Paint().apply {
                isAntiAlias = true
                style = Paint.Style.FILL
                color = fillColor
            }
            val fillWidth = width.toFloat() * (progressPercent.coerceIn(0, 100) / 100f)

            val clipPath = Path().apply {
                addRoundRect(rect, cornerRadius, cornerRadius, Path.Direction.CW)
            }
            canvas.save()
            canvas.clipPath(clipPath)
            canvas.drawRect(0f, 0f, fillWidth, height.toFloat(), fillPaint)
            canvas.restore()
        }

        // 3. Subtle / High-contrast Border
        val borderPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = if (isEInk) 3f else 2f
            color = when {
                isEInk -> Color.parseColor("#111115")
                isDark -> Color.parseColor("#2C2C38")
                else -> Color.parseColor("#E5E5ED")
            }
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, borderPaint)

        return bitmap
    }

    fun drawIconToBitmap(context: Context, iconName: String, colorInt: Int): Bitmap {
        val size = 48
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val resId = HabitIconMapping.getIconDrawableId(iconName)
        val drawable = ContextCompat.getDrawable(context, resId)
        if (drawable != null) {
            val wrapped = DrawableCompat.wrap(drawable.mutate())
            DrawableCompat.setTint(wrapped, colorInt)
            wrapped.setBounds(4, 4, size - 4, size - 4)
            wrapped.draw(canvas)
        }
        return bitmap
    }

    fun drawWidgetBackgroundBitmapStatic(
        isDark: Boolean,
        opacity: Float,
        isEInk: Boolean = false,
        targetWidthPx: Int = 400,
        targetHeightPx: Int = 400
    ): Bitmap {
        val width = targetWidthPx.coerceIn(80, 2400)
        val height = targetHeightPx.coerceIn(50, 2400)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val minDim = width.coerceAtMost(height)
        val cornerRadius = (28f * (minDim / 400f).coerceIn(0.45f, 1.15f)).coerceIn(12f, 32f)
        val strokeWidth = if (isEInk) 4f else 3f
        val halfStroke = strokeWidth / 2f
        val rect = RectF(halfStroke, halfStroke, width.toFloat() - halfStroke, height.toFloat() - halfStroke)

        if (isEInk) {
            // Pure white opaque background with crisp e-ink outline
            val fillPaint = Paint().apply {
                isAntiAlias = true
                style = Paint.Style.FILL
                color = Color.WHITE
            }
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, fillPaint)

            val borderPaint = Paint().apply {
                isAntiAlias = true
                style = Paint.Style.STROKE
                this.strokeWidth = strokeWidth
                color = Color.parseColor("#111115")
            }
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, borderPaint)
            return bitmap
        }

        val alphaInt = (opacity.coerceIn(0f, 1f) * 255).toInt()

        if (alphaInt > 0) {
            val r = if (isDark) 22 else 255
            val g = if (isDark) 22 else 255
            val b = if (isDark) 30 else 255
            val fillColor = Color.argb(alphaInt, r, g, b)

            val fillPaint = Paint().apply {
                isAntiAlias = true
                style = Paint.Style.FILL
                color = fillColor
            }
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, fillPaint)

            if (opacity > 0.1f) {
                val sr = if (isDark) 44 else 229
                val sg = if (isDark) 44 else 229
                val sb = if (isDark) 56 else 237
                val strokeAlpha = (alphaInt * 0.85f).toInt().coerceIn(0, 255)
                val strokeColor = Color.argb(strokeAlpha, sr, sg, sb)

                val borderPaint = Paint().apply {
                    isAntiAlias = true
                    style = Paint.Style.STROKE
                    this.strokeWidth = strokeWidth
                    color = strokeColor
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

        val strokeWidth = (if (isEInk) 2.0f else 1.5f) * density
        val halfStroke = strokeWidth / 2f
        val cornerRadius = (12f * density).coerceAtMost(height / 2f)
        val rect = RectF(halfStroke, halfStroke, width.toFloat() - halfStroke, height.toFloat() - halfStroke)

        val fillPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.FILL
            color = when {
                isEInk -> Color.WHITE
                isDark -> Color.parseColor("#1D1D26")
                else -> Color.parseColor("#F9F9FB")
            }
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, fillPaint)

        val borderPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            color = folderColorInt
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, borderPaint)

        return bitmap
    }
}
