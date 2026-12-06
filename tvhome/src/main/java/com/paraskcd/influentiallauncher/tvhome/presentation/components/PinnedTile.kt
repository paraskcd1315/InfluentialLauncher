// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.paraskcd.influentiallauncher.tvhome.R
import com.paraskcd.influentiallauncher.tvhome.domain.model.PinnedItem
import com.paraskcd.influentiallauncher.tvhome.domain.model.TvApp
import com.paraskcd.couchremote.remote.domain.TvInputs

@Composable
fun PinnedTile(
    item: PinnedItem,
    onOpenApp: (TvApp) -> Unit,
    onOpenInput: (String) -> Unit,
    onUnpin: (String) -> Unit,
    modifier: Modifier = Modifier,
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
            onClick = { onOpenInput(item.input.inputId) },
            onLongClick = unpin,
            modifier = modifier,
        )
        is PinnedItem.LiveTv -> LabelTile(
            label = stringResource(R.string.tvhome_live_tv),
            onClick = { onOpenInput(TvInputs.TUNER_INPUT_ID) },
            onLongClick = unpin,
            modifier = modifier,
        )
    }
}
