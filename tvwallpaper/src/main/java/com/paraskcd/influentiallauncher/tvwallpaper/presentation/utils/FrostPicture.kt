// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvwallpaper.presentation.utils

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import coil3.ImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.size.Scale
import coil3.toBitmap
import com.paraskcd.influentiallauncher.tvwallpaper.application.BoxBlur
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal object FrostPicture {
    private const val WIDTH = 160
    private const val HEIGHT = 90
    private const val BLUR_PASSES = 2

    suspend fun of(context: Context, loader: ImageLoader, url: String, overlay: List<Pair<Float, Color>>): ImageBitmap? {
        val request = ImageRequest.Builder(context)
            .data(url)
            .size(WIDTH, HEIGHT)
            .scale(Scale.FILL)
            .allowHardware(false)
            .memoryCachePolicy(CachePolicy.DISABLED)
            .build()
        val picture = (loader.execute(request) as? SuccessResult)?.image?.toBitmap() ?: return null
        return withContext(Dispatchers.Default) { frosted(picture, overlay).asImageBitmap() }
    }

    private fun frosted(picture: Bitmap, overlay: List<Pair<Float, Color>>): Bitmap {
        val small = ShadedPicture.of(picture, WIDTH, HEIGHT, overlay)
        val pixels = IntArray(WIDTH * HEIGHT)
        small.getPixels(pixels, 0, WIDTH, 0, 0, WIDTH, HEIGHT)
        small.setPixels(BoxBlur.blur(pixels, WIDTH, HEIGHT, BLUR_PASSES), 0, WIDTH, 0, 0, WIDTH, HEIGHT)
        return small
    }
}
