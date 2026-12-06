// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvwallpaper.presentation

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import com.paraskcd.influentiallauncher.designsystem.theme.InfMotion
import com.paraskcd.influentiallauncher.designsystem.theme.InfTheme
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.utils.BackdropMetrics

@Composable
fun WallpaperBackdrop(
    image: BackdropImage?,
    modifier: Modifier = Modifier,
    floor: Boolean = true,
) {
    val fallback = SingletonImageLoader.get(LocalContext.current)
    val base = InfTheme.colors.bgBase
    Box(modifier.fillMaxSize().background(base)) {
        Crossfade(
            targetState = image,
            animationSpec = tween(BackdropMetrics.FADE_MS, easing = InfMotion.easeIos),
            label = "wallpaper",
        ) { target ->
            if (target != null) {
                AsyncImage(
                    model = target.url,
                    imageLoader = target.loader ?: fallback,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = BackdropMetrics.DIM_ALPHA)))
        if (floor) {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        BackdropMetrics.FLOOR_START to Color.Transparent,
                        1f to base.copy(alpha = BackdropMetrics.FLOOR_ALPHA),
                    ),
                ),
            )
        }
    }
}
