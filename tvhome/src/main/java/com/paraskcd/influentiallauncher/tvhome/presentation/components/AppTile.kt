// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvTile
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvTileSkeleton
import com.paraskcd.influentiallauncher.tvhome.domain.model.TvApp
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.AppBanners
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.TvHomeMetrics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private sealed interface AppFace {
    data object Loading : AppFace
    data class Banner(val image: ImageBitmap) : AppFace
    data object Icon : AppFace
    data object Label : AppFace
}

@Composable
fun AppTile(
    app: TvApp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    pinned: Boolean = false,
) {
    val context = LocalContext.current
    val icons = LocalTvAppIcons.current
    val iconPx = with(LocalDensity.current) { TvHomeMetrics.appIconSize.roundToPx() }
    val face by produceState<AppFace>(AppFace.Loading, app, icons) {
        val banner = withContext(Dispatchers.IO) { AppBanners.load(context, app) }
        value = when {
            banner != null -> AppFace.Banner(banner)
            icons?.icon?.invoke(app, iconPx) != null -> AppFace.Icon
            else -> AppFace.Label
        }
    }
    when (val current = face) {
        AppFace.Loading -> InfTvTileSkeleton(modifier)
        is AppFace.Banner -> InfTvTile(onClick = onClick, onLongClick = onLongClick, modifier = modifier) {
            Image(bitmap = current.image, contentDescription = app.label, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            if (pinned) PinBadge(Modifier.align(Alignment.TopEnd))
        }
        AppFace.Icon -> icons?.let { AppIconTile(app = app, icons = it, onClick = onClick, onLongClick = onLongClick, pinned = pinned, modifier = modifier) }
        AppFace.Label -> LabelTile(label = app.label, onClick = onClick, onLongClick = onLongClick, pinned = pinned, modifier = modifier)
    }
}
