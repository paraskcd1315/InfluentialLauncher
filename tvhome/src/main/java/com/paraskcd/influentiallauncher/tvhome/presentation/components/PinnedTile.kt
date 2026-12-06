// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.paraskcd.influentiallauncher.tvhome.R
import coil3.ImageLoader
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcTile
import com.paraskcd.influentiallauncher.tvhome.domain.model.PinnedItem
import com.paraskcd.influentiallauncher.tvhome.domain.model.TvApp
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.TileIcons

@Composable
fun PinnedTile(
    item: PinnedItem,
    onOpenApp: (TvApp) -> Unit,
    onOpenInput: (String) -> Unit,
    onUnpin: (String) -> Unit,
    pcInputId: String?,
    tunerId: String?,
    pcHost: String?,
    images: ImageLoader,
    onOpenPc: (PcTile) -> Unit,
    modifier: Modifier = Modifier,
    onPcArt: (String?) -> Unit = { },
) {
    val unpin = { onUnpin(item.pin) }
    when (item) {
        is PinnedItem.App -> AppTile(
            app = item.app,
            onClick = { onOpenApp(item.app) },
            onLongClick = unpin,
            modifier = modifier,
        )
        is PinnedItem.Input -> LabelTile(
            label = item.input.label,
            icon = TileIcons.of(item.input, pcInputId),
            onClick = { onOpenInput(item.input.inputId) },
            onLongClick = unpin,
            modifier = modifier,
        )
        is PinnedItem.Pc -> if (pcHost != null) PcTileCard(
            tile = item.tile,
            host = pcHost,
            images = images,
            onClick = { onOpenPc(item.tile) },
            onLongClick = unpin,
            modifier = modifier,
            onArt = onPcArt,
        )
        is PinnedItem.LiveTv -> LabelTile(
            label = stringResource(R.string.tvhome_live_tv),
            icon = TileIcons.liveTv,
            onClick = { tunerId?.let(onOpenInput) },
            onLongClick = unpin,
            modifier = modifier,
        )
    }
}
