// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.tv.material3.Text
import coil3.ImageLoader
import com.paraskcd.couchremote.protocol.domain.ProtocolConstants
import com.paraskcd.influentiallauncher.designsystem.theme.InfTheme
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvMetrics
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvTileRow
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvTileSkeleton
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvType
import com.paraskcd.influentiallauncher.tvhome.R
import com.paraskcd.influentiallauncher.tvhome.application.Pins
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcRowKind
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcSection
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcTile
import com.paraskcd.influentiallauncher.tvhome.infrastructure.FeedUrls
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.TvHomeMetrics

fun LazyListScope.pcSectionRows(
    section: PcSection,
    host: String?,
    images: ImageLoader,
    onOpen: (PcTile) -> Unit,
    onFocusArt: (String?) -> Unit,
    pins: List<String> = emptyList(),
    onTogglePin: (String) -> Unit = { },
) {
    when (section) {
        PcSection.Loading -> item(key = PC_LOADING_KEY) {
            InfTvTileRow(title = stringResource(R.string.tvhome_row_watch)) {
                items(TvHomeMetrics.SKELETON_TILES) { InfTvTileSkeleton() }
            }
        }
        PcSection.NotPaired -> item(key = PC_MESSAGE_KEY) { PcMessage(R.string.tvhome_pc_not_paired) }
        PcSection.NoInput -> item(key = PC_MESSAGE_KEY) { PcMessage(R.string.tvhome_pc_no_input) }
        PcSection.Unreachable -> item(key = PC_MESSAGE_KEY) { PcMessage(R.string.tvhome_pc_unreachable) }
        is PcSection.Ready -> if (host != null) {
            section.rows.forEach { row ->
                item(key = PC_ROW_KEY + row.kind.name) {
                    InfTvTileRow(title = stringResource(row.kind.title())) {
                        items(row.tiles, key = { it.id }) { tile ->
                            PcTileCard(
                                tile = tile,
                                host = host,
                                images = images,
                                onClick = { onOpen(tile) },
                                onLongClick = { onTogglePin(Pins.pc(tile.id)) },
                                pinned = Pins.pc(tile.id) in pins,
                                modifier = Modifier.onFocusChanged { state ->
                                    if (state.isFocused) onFocusArt(backdropOf(host, tile))
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun backdropOf(host: String, tile: PcTile): String? =
    if (ProtocolConstants.FEED_BACKDROP_SLOT in tile.art) FeedUrls.art(host, ProtocolConstants.FEED_BACKDROP_SLOT, tile.id) else null

@Composable
private fun PcMessage(@StringRes message: Int) {
    Text(
        text = stringResource(message),
        style = InfTvType.body,
        color = InfTheme.colors.textSecondary,
        modifier = Modifier.padding(horizontal = InfTvMetrics.gutter),
    )
}

@StringRes
private fun PcRowKind.title(): Int = when (this) {
    PcRowKind.Watch -> R.string.tvhome_row_watch
    PcRowKind.Subscriptions -> R.string.tvhome_row_subscriptions
    PcRowKind.Games -> R.string.tvhome_row_games
    PcRowKind.Library -> R.string.tvhome_row_library
}

private const val PC_LOADING_KEY = "pc-loading"
private const val PC_MESSAGE_KEY = "pc-message"
private const val PC_ROW_KEY = "pc-row-"
