// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.tv.material3.Text
import com.paraskcd.influentiallauncher.designsystem.atoms.InfAsyncIcon
import com.paraskcd.influentiallauncher.designsystem.theme.InfTheme
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvTile
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvType
import com.paraskcd.influentiallauncher.tvhome.domain.model.TvApp
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.TvHomeMetrics

@Composable
fun AppIconTile(
    app: TvApp,
    icons: TvAppIcons,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    pinned: Boolean = false,
) {
    InfTvTile(onClick = onClick, onLongClick = onLongClick, modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(TvHomeMetrics.iconLabelGap),
            modifier = Modifier.padding(TvHomeMetrics.titlePadding),
        ) {
            InfAsyncIcon(
                key = app.packageName + app.activityName,
                size = TvHomeMetrics.appIconSize,
                load = { px -> icons.icon(app, px) },
                layers = { px -> icons.layers(app, px) },
            )
            Text(
                text = app.label,
                style = InfTvType.tileCaption,
                color = InfTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (pinned) PinBadge(Modifier.align(Alignment.TopEnd))
    }
}
