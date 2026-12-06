// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.tv.material3.Text
import coil3.ImageLoader
import coil3.compose.AsyncImage
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvTile
import com.paraskcd.influentiallauncher.designsystem.theme.InfTheme
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvType
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcTile
import com.paraskcd.influentiallauncher.tvhome.infrastructure.FeedUrls
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.TvHomeMetrics
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.TilePlates
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvMetrics

private const val OPAQUE = 0xFF000000L

@Composable
fun PcTileCard(
    tile: PcTile,
    host: String,
    images: ImageLoader,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    pinned: Boolean = false,
    onArt: (String?) -> Unit = { },
) {
    val rgb = TilePlates.rgb(tile.background)
    val plate = rgb?.let { Color(it.toLong() or OPAQUE) }
    val faces = TilePlates.faceSlots(tile)
    val onArt = faces.isNotEmpty()
    val lightPlate = !onArt && TilePlates.isLight(rgb)
    val logo = TilePlates.logoSlot(tile)
    val subtitle = tile.subtitle
    val opacity = if (tile.installed) 1f else TvHomeMetrics.NOT_INSTALLED_OPACITY
    var focused by remember { mutableStateOf(false) }
    var shown by remember(tile.id, faces) { mutableStateOf(faces.firstOrNull()) }
    LaunchedEffect(focused, shown) { if (focused) onArt(shown?.let { FeedUrls.art(host, it, tile.id) }) }
    InfTvTile(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier.onFocusChanged { focused = it.isFocused },
        background = plate,
    ) {
        if (pinned) PinBadge(Modifier.align(Alignment.TopEnd))
        if (onArt) {
            TileFaces(host, tile.id, faces, tile.title, images, opacity, onShown = { shown = it })
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = InfTvMetrics.TILE_SHADE_ALPHA)))
        }
        Column(
            modifier = Modifier.padding(TvHomeMetrics.titlePadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(TvHomeMetrics.logoTitleGap),
        ) {
            if (logo != null && subtitle == null) {
                AsyncImage(
                    model = FeedUrls.art(host, logo, tile.id),
                    imageLoader = images,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .sizeIn(maxWidth = TvHomeMetrics.logoMaxWidth, maxHeight = TvHomeMetrics.logoMaxHeight)
                        .alpha(opacity),
                )
            }
            Text(
                text = tile.title,
                style = InfTvType.tileTitle,
                color = if (lightPlate) TilePlates.inkOnLight else InfTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = TvHomeMetrics.TITLE_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = TvHomeMetrics.titleMaxWidth),
            )
            if (subtitle != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(TvHomeMetrics.bylineGap),
                ) {
                    if (logo != null) {
                        AsyncImage(
                            model = FeedUrls.art(host, logo, tile.id),
                            imageLoader = images,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(TvHomeMetrics.avatarSize).clip(CircleShape),
                        )
                    }
                    Text(
                        text = subtitle,
                        style = InfTvType.tileCaption,
                        color = if (lightPlate) TilePlates.inkOnLight else InfTheme.colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
