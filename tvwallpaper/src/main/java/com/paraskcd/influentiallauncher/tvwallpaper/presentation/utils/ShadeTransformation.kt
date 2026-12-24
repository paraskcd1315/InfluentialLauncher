// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvwallpaper.presentation.utils

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import coil3.size.Size
import coil3.size.pxOrElse
import coil3.transform.Transformation

/** Paints the shade into the picture once, so the screen draws one layer instead of two on every frame. */
internal class ShadeTransformation(private val shade: List<Pair<Float, Color>>) : Transformation() {
    override val cacheKey = "shade-$shade"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        val width = size.width.pxOrElse { input.width }
        val height = size.height.pxOrElse { input.height }
        val shaded = ShadedPicture.of(input, width, height, shade)
        return shaded.copy(Bitmap.Config.HARDWARE, false) ?: shaded
    }
}
