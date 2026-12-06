// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.apps.infrastructure

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.core.graphics.scale
import kotlin.math.abs
import kotlin.math.roundToInt

internal object ThemedIconRenderer {
    private const val PlainIconScale = 0.65f
    private const val GradientInnerAlpha = 0x30000000
    private const val GradientOuterAlpha = 0x60000000
    private const val RgbMask = 0x00FFFFFF
    private const val OpaqueAlpha = 200
    private const val VisibleAlpha = 24
    private const val ContrastGain = 3f
    private const val ChannelMax = 255
    private const val DominantShare = 0.3f
    private const val QuantizeMask = 0x00F0F0F0
    private const val LogoCoverage = 0.01f
    private const val LogoMaxShare = 0.6f
    private const val MinContrast = 96
    private const val LuminanceThreshold = 0.3f
    private const val LuminanceSoft = 0.15f
    private const val RedWeight = 0.299f
    private const val GreenWeight = 0.587f
    private const val BlueWeight = 0.114f
    private const val RingFraction = 0.02f
    private const val RingColor = 0x1FFFFFFF

    /** The plate and the glyph flattened into one bitmap, for drags and sheets. */
    fun render(icon: Drawable, tint: Int, background: Int?, sizePx: Int): Bitmap {
        val (shape, shapeSize) = shapeOf(icon, sizePx)
        val bitmap = createBitmap(sizePx, sizePx)
        val canvas = Canvas(bitmap)
        drawPlate(canvas, tint, background, sizePx)
        drawGlyph(canvas, shape, tint, sizePx, shapeSize)
        return bitmap
    }

    /** The plate and the glyph as two bitmaps of the same size, so each can sit at its own parallax depth. */
    fun renderLayers(icon: Drawable, tint: Int, background: Int?, sizePx: Int): Pair<Bitmap, Bitmap> {
        val (shape, shapeSize) = shapeOf(icon, sizePx)
        val plate = createBitmap(sizePx, sizePx).also { drawPlate(Canvas(it), tint, background, sizePx) }
        val glyph = createBitmap(sizePx, sizePx).also { drawGlyph(Canvas(it), shape, tint, sizePx, shapeSize) }
        return plate to glyph
    }

    private fun shapeOf(icon: Drawable, sizePx: Int): Pair<Bitmap, Int> {
        val adaptive = icon as? AdaptiveIconDrawable
        val layer = adaptive?.monochromeLayer ?: adaptive?.foreground
        return if (layer != null) {
            val source = layer.mutate().toBitmap(sizePx, sizePx)
            val shape = silhouette(source)
            if (shape == null && adaptive?.monochromeLayer == null) {
                val iconSize = (sizePx * PlainIconScale).roundToInt()
                val composite = silhouette(icon.toBitmap(iconSize, iconSize))
                (composite ?: source) to (if (composite != null) iconSize else sizePx)
            } else {
                (shape ?: source) to sizePx
            }
        } else {
            val iconSize = (sizePx * PlainIconScale).roundToInt()
            val source = icon.toBitmap().scale(iconSize, iconSize)
            val inner = withoutPlate(source)?.let { plateless ->
                silhouette(plateless)?.takeUnless { it === plateless } ?: enclosed(plateless)
            }
            (inner ?: silhouette(source) ?: source) to iconSize
        }
    }

    private fun drawPlate(canvas: Canvas, tint: Int, background: Int?, sizePx: Int) {
        val radius = sizePx / 2f
        if (background != null) {
            canvas.drawCircle(radius, radius, radius, Paint().apply {
                isAntiAlias = true
                color = background
            })
            val ring = sizePx * RingFraction
            canvas.drawCircle(radius, radius, radius - ring / 2f, Paint().apply {
                isAntiAlias = true
                style = Paint.Style.STROKE
                strokeWidth = ring
                color = RingColor
            })
        } else {
            canvas.drawCircle(radius, radius, radius, Paint().apply {
                isAntiAlias = true
                shader = RadialGradient(
                    radius, radius, radius,
                    intArrayOf(tint and RgbMask or GradientInnerAlpha, tint and RgbMask or GradientOuterAlpha),
                    floatArrayOf(0f, 1f),
                    Shader.TileMode.CLAMP
                )
            })
        }
    }

    private fun drawGlyph(canvas: Canvas, shape: Bitmap, tint: Int, sizePx: Int, shapeSize: Int) {
        val offset = (sizePx - shapeSize) / 2f
        val tinted = Paint().apply {
            isAntiAlias = true
            colorFilter = PorterDuffColorFilter(tint, PorterDuff.Mode.SRC_IN)
        }
        canvas.drawBitmap(shape, offset, offset, tinted)
    }

    private fun silhouette(source: Bitmap): Bitmap? {
        val width = source.width
        val height = source.height
        val pixels = IntArray(width * height)
        source.getPixels(pixels, 0, width, 0, 0, width, height)
        val opaque = pixels.filter { Color.alpha(it) >= OpaqueAlpha }
        if (opaque.isEmpty()) return source
        val colours = opaque.groupingBy { it and QuantizeMask }.eachCount()
        val (base, baseCount) = colours.maxBy { it.value }
        if (baseCount < opaque.size * DominantShare) return byLuminance(source, pixels, opaque)
        val backgroundRed = Color.red(base)
        val backgroundGreen = Color.green(base)
        val backgroundBlue = Color.blue(base)
        val contrasting = opaque.count { pixel ->
            abs(Color.red(pixel) - backgroundRed) + abs(Color.green(pixel) - backgroundGreen) + abs(Color.blue(pixel) - backgroundBlue) >= MinContrast
        }
        if (contrasting < opaque.size * LogoCoverage) return source
        var visible = 0
        for (index in pixels.indices) {
            val pixel = pixels[index]
            val distance = abs(Color.red(pixel) - backgroundRed) + abs(Color.green(pixel) - backgroundGreen) + abs(Color.blue(pixel) - backgroundBlue)
            val alpha = (distance * ContrastGain).roundToInt().coerceAtMost(ChannelMax) * Color.alpha(pixel) / ChannelMax
            if (alpha >= VisibleAlpha) visible++
            pixels[index] = if (alpha < VisibleAlpha) Color.TRANSPARENT else Color.argb(alpha, ChannelMax, ChannelMax, ChannelMax)
        }
        if (visible < pixels.size * LogoCoverage) return null
        return createBitmap(width, height).apply { setPixels(pixels, 0, width, 0, 0, width, height) }
    }

    private fun withoutPlate(source: Bitmap): Bitmap? {
        val width = source.width
        val height = source.height
        val corners = listOf(source.getPixel(0, 0), source.getPixel(width - 1, 0), source.getPixel(0, height - 1), source.getPixel(width - 1, height - 1))
        if (corners.any { Color.alpha(it) < OpaqueAlpha }) return null
        val plate = corners.groupingBy { it and QuantizeMask }.eachCount().maxBy { it.value }.key
        val plateRed = Color.red(plate)
        val plateGreen = Color.green(plate)
        val plateBlue = Color.blue(plate)
        val pixels = IntArray(width * height)
        source.getPixels(pixels, 0, width, 0, 0, width, height)
        var kept = 0
        for (index in pixels.indices) {
            val pixel = pixels[index]
            val distance = abs(Color.red(pixel) - plateRed) + abs(Color.green(pixel) - plateGreen) + abs(Color.blue(pixel) - plateBlue)
            if (distance < MinContrast) pixels[index] = Color.TRANSPARENT else kept++
        }
        if (kept < pixels.size * LogoCoverage) return null
        return createBitmap(width, height).apply { setPixels(pixels, 0, width, 0, 0, width, height) }
    }

    private fun enclosed(plateless: Bitmap): Bitmap? {
        val width = plateless.width
        val height = plateless.height
        val pixels = IntArray(width * height)
        plateless.getPixels(pixels, 0, width, 0, 0, width, height)
        val outside = BooleanArray(pixels.size)
        val queue = ArrayDeque<Int>()
        for (x in 0 until width) {
            queue.add(x)
            queue.add((height - 1) * width + x)
        }
        for (y in 0 until height) {
            queue.add(y * width)
            queue.add(y * width + width - 1)
        }
        while (queue.isNotEmpty()) {
            val index = queue.removeFirst()
            if (outside[index] || Color.alpha(pixels[index]) >= VisibleAlpha) continue
            outside[index] = true
            val x = index % width
            val y = index / width
            if (x > 0) queue.add(index - 1)
            if (x < width - 1) queue.add(index + 1)
            if (y > 0) queue.add(index - width)
            if (y < height - 1) queue.add(index + width)
        }
        var holes = 0
        val glyph = IntArray(pixels.size) { index ->
            if (!outside[index] && Color.alpha(pixels[index]) < VisibleAlpha) {
                holes++
                Color.WHITE
            } else {
                Color.TRANSPARENT
            }
        }
        if (holes < pixels.size * LogoCoverage) return null
        return createBitmap(width, height).apply { setPixels(glyph, 0, width, 0, 0, width, height) }
    }

    private fun byLuminance(source: Bitmap, pixels: IntArray, opaque: List<Int>): Bitmap? {
        val median = opaque.map(::luminance).sorted()[opaque.size / 2]
        val contrasting = opaque.count { abs(luminance(it) - median) >= LuminanceThreshold }
        if (contrasting < opaque.size * LogoCoverage || contrasting > opaque.size * LogoMaxShare) return source
        var visible = 0
        for (index in pixels.indices) {
            val pixel = pixels[index]
            val difference = abs(luminance(pixel) - median)
            val strength = ((difference - LuminanceSoft) / (LuminanceThreshold - LuminanceSoft)).coerceIn(0f, 1f)
            val alpha = (strength * Color.alpha(pixel)).roundToInt()
            if (alpha >= VisibleAlpha) visible++
            pixels[index] = if (alpha < VisibleAlpha) Color.TRANSPARENT else Color.argb(alpha, ChannelMax, ChannelMax, ChannelMax)
        }
        if (visible < pixels.size * LogoCoverage) return null
        return createBitmap(source.width, source.height).apply { setPixels(pixels, 0, source.width, 0, 0, source.width, source.height) }
    }

    private fun luminance(pixel: Int): Float =
        (RedWeight * Color.red(pixel) + GreenWeight * Color.green(pixel) + BlueWeight * Color.blue(pixel)) / ChannelMax
}

private val AdaptiveIconDrawable.monochromeLayer: Drawable?
    get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) monochrome else null
