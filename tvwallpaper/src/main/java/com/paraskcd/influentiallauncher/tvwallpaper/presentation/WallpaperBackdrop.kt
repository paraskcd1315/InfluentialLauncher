// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvwallpaper.presentation

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.transformations
import com.paraskcd.influentiallauncher.designsystem.foundation.LocalInfFrost
import com.paraskcd.influentiallauncher.designsystem.theme.InfMotion
import com.paraskcd.influentiallauncher.designsystem.theme.InfTheme
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.utils.BackdropMetrics
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.utils.BackdropShade
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.utils.FrostPicture
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.utils.ShadeTransformation

@Composable
fun WallpaperBackdrop(
    image: BackdropImage?,
    modifier: Modifier = Modifier,
    floor: Boolean = true,
) {
    val fallback = SingletonImageLoader.get(LocalContext.current)
    val context = LocalContext.current
    val base = InfTheme.colors.bgBase
    val frost = LocalInfFrost.current
    val shade = remember(base, floor) { BackdropShade.of(base, floor) }
    val newest by rememberUpdatedState(image)
    var loaded by remember { mutableStateOf<BackdropImage?>(null) }
    LaunchedEffect(loaded, frost, shade) {
        val picture = loaded ?: return@LaunchedEffect
        val target = frost ?: return@LaunchedEffect
        FrostPicture.of(context, picture.loader ?: fallback, picture.url, shade)?.let { target.image = it }
    }
    Box(modifier.fillMaxSize().background(base)) {
        Crossfade(
            targetState = image,
            animationSpec = tween(BackdropMetrics.FADE_MS, easing = InfMotion.easeIos),
            label = "wallpaper",
        ) { target ->
            if (target != null) {
                val request = remember(target, shade) {
                    ImageRequest.Builder(context).data(target.url).transformations(ShadeTransformation(shade)).build()
                }
                AsyncImage(
                    model = request,
                    imageLoader = target.loader ?: fallback,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    onSuccess = { if (target == newest) loaded = target },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
