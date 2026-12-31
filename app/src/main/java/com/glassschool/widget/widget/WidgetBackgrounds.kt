package com.glassschool.widget.widget

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import com.glassschool.widget.data.BackgroundSettings
import com.glassschool.widget.data.WidgetBackgroundMode
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

/** Renders the user photo into a blurred, dimmed, rounded bitmap for RemoteViews. */
object WidgetBackgrounds {
    private const val WIDTH = 480
    private const val HEIGHT = 256
    private const val CORNER_RADIUS = 34f

    fun render(settings: BackgroundSettings): Bitmap? {
        if (settings.widgetMode != WidgetBackgroundMode.IMAGE || !settings.hasImage) return null
        val file = File(settings.imagePath)
        if (!file.exists()) return null
        val source = runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull() ?: return null
        val scaled = centerCrop(source, WIDTH, HEIGHT)
        if (scaled !== source) source.recycle()

        val pixels = IntArray(WIDTH * HEIGHT)
        scaled.getPixels(pixels, 0, WIDTH, 0, 0, WIDTH, HEIGHT)
        scaled.recycle()

        val radius = (settings.widgetBlur * 0.55f).roundToInt().coerceIn(0, 16)
        if (radius > 0) boxBlur(pixels, WIDTH, HEIGHT, radius)

        val dim = settings.widgetDim.coerceIn(0f, 0.8f)
        if (dim > 0f) {
            val keep = 1f - dim
            for (i in pixels.indices) {
                val color = pixels[i]
                val a = (color ushr 24) and 0xFF
                val r = (((color shr 16) and 0xFF) * keep).roundToInt()
                val g = (((color shr 8) and 0xFF) * keep).roundToInt()
                val b = ((color and 0xFF) * keep).roundToInt()
                pixels[i] = (a shl 24) or (r shl 16) or (g shl 8) or b
            }
        }

        val sharp = Bitmap.createBitmap(pixels, WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val rounded = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(rounded)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = BitmapShader(sharp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        }
        canvas.drawRoundRect(
            RectF(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat()),
            CORNER_RADIUS,
            CORNER_RADIUS,
            paint,
        )
        sharp.recycle()
        return rounded
    }

    private fun centerCrop(source: Bitmap, targetW: Int, targetH: Int): Bitmap {
        val scale = max(targetW / source.width.toFloat(), targetH / source.height.toFloat())
        val cropW = (targetW / scale).roundToInt().coerceIn(1, source.width)
        val cropH = (targetH / scale).roundToInt().coerceIn(1, source.height)
        val x = ((source.width - cropW) / 2).coerceAtLeast(0)
        val y = ((source.height - cropH) / 2).coerceAtLeast(0)
        val cropped = Bitmap.createBitmap(source, x, y, cropW, cropH)
        val scaled = Bitmap.createScaledBitmap(cropped, targetW, targetH, true)
        if (cropped !== source && cropped !== scaled) cropped.recycle()
        return scaled
    }

    private fun boxBlur(pixels: IntArray, width: Int, height: Int, radius: Int) {
        val horizontal = IntArray(pixels.size)
        val window = radius * 2 + 1

        for (y in 0 until height) {
            val row = y * width
            var a = 0
            var r = 0
            var g = 0
            var b = 0
            fun add(x: Int, sign: Int) {
                val c = pixels[row + x.coerceIn(0, width - 1)]
                a += sign * ((c ushr 24) and 0xFF)
                r += sign * ((c shr 16) and 0xFF)
                g += sign * ((c shr 8) and 0xFF)
                b += sign * (c and 0xFF)
            }
            for (i in -radius..radius) add(i, 1)
            for (x in 0 until width) {
                horizontal[row + x] = ((a / window) shl 24) or ((r / window) shl 16) or
                    ((g / window) shl 8) or (b / window)
                add(x - radius, -1)
                add(x + radius + 1, 1)
            }
        }

        for (x in 0 until width) {
            var a = 0
            var r = 0
            var g = 0
            var b = 0
            fun add(y: Int, sign: Int) {
                val c = horizontal[y.coerceIn(0, height - 1) * width + x]
                a += sign * ((c ushr 24) and 0xFF)
                r += sign * ((c shr 16) and 0xFF)
                g += sign * ((c shr 8) and 0xFF)
                b += sign * (c and 0xFF)
            }
            for (i in -radius..radius) add(i, 1)
            for (y in 0 until height) {
                pixels[y * width + x] = ((a / window) shl 24) or ((r / window) shl 16) or
                    ((g / window) shl 8) or (b / window)
                add(y - radius, -1)
                add(y + radius + 1, 1)
            }
        }
    }
}
