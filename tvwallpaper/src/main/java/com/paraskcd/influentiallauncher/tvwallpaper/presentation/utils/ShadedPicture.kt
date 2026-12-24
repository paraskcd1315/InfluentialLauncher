// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvwallpaper.presentation.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

internal object ShadedPicture {
    fun of(picture: Bitmap, width: Int, height: Int, shade: List<Pair<Float, Color>>): Bitmap {
        val shaded = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(shaded)
        val scale = maxOf(width.toFloat() / picture.width, height.toFloat() / picture.height)
        val left = (width - picture.width * scale) / 2f
        val top = (height - picture.height * scale) / 2f
        val target = RectF(left, top, left + picture.width * scale, top + picture.height * scale)
        canvas.drawBitmap(picture, null, target, Paint(Paint.FILTER_BITMAP_FLAG))
        val stops = FloatArray(shade.size) { shade[it].first }
        val colors = IntArray(shade.size) { shade[it].second.toArgb() }
        canvas.drawPaint(
            Paint().apply { shader = LinearGradient(0f, 0f, 0f, height.toFloat(), colors, stops, Shader.TileMode.CLAMP) },
        )
        return shaded
    }
}
