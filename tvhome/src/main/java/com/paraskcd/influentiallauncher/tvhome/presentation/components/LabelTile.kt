// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.tv.material3.Text
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvTile
import com.paraskcd.influentiallauncher.designsystem.theme.InfTheme
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvType
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.TvHomeMetrics

@Composable
fun LabelTile(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    pinned: Boolean = false,
) {
    InfTvTile(onClick = onClick, onLongClick = onLongClick, modifier = modifier) {
        Text(
            text = label,
            style = InfTvType.tileTitle,
            color = InfTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = TvHomeMetrics.TITLE_MAX_LINES,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(TvHomeMetrics.titlePadding),
        )
        if (pinned) PinBadge(Modifier.align(Alignment.TopEnd))
    }
}
