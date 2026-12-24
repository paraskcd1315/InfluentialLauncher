// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.ImageLoader
import coil3.compose.AsyncImage
import com.paraskcd.influentiallauncher.tvhome.infrastructure.FeedUrls
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.TvHomeMetrics
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun TileFaces(
    host: String,
    tileId: String,
    slots: List<String>,
    title: String,
    images: ImageLoader,
    opacity: Float,
    onShown: (String) -> Unit = { },
) {
    val current by produceState(slots.first(), slots) {
        var index = 0
        while (slots.size > 1) {
            delay(TvHomeMetrics.FACE_LEAD_MS + Random.nextLong(TvHomeMetrics.FACE_EVERY_MS))
            index = (index + 1) % slots.size
            value = slots[index]
        }
    }
    LaunchedEffect(current) { onShown(current) }
    Crossfade(targetState = current, animationSpec = tween(TvHomeMetrics.FACE_FADE_MS), label = "tileFace") { slot ->
        AsyncImage(
            model = FeedUrls.art(host, slot, tileId),
            imageLoader = images,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            alpha = opacity,
            colorFilter = TvHomeMetrics.tileShade,
        )
    }
}
