// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.paraskcd.influentiallauncher.tvhome.domain.model.TvApp

@Composable
fun AppTile(
    app: TvApp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    pinned: Boolean = false,
) {
    val icons = LocalTvAppIcons.current
    if (icons == null) {
        LabelTile(label = app.label, onClick = onClick, onLongClick = onLongClick, pinned = pinned, modifier = modifier)
        return
    }
    AppIconTile(app = app, icons = icons, onClick = onClick, onLongClick = onLongClick, pinned = pinned, modifier = modifier)
}
