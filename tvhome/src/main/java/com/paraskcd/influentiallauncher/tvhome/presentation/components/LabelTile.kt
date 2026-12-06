// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.tv.material3.Text
import com.paraskcd.influentiallauncher.designsystem.atoms.InfIconPlate
import com.paraskcd.influentiallauncher.designsystem.theme.InfTheme
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvTile
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvType
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.TvHomeMetrics

@Composable
fun LabelTile(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onLongClick: (() -> Unit)? = null,
    pinned: Boolean = false,
) {
    InfTvTile(onClick = onClick, onLongClick = onLongClick, modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(TvHomeMetrics.iconLabelGap),
            modifier = Modifier.padding(TvHomeMetrics.titlePadding),
        ) {
            if (icon != null) {
                InfIconPlate(
                    icon = icon,
                    tint = InfTheme.colors.brandText,
                    size = TvHomeMetrics.appIconSize,
                    glyphSize = TvHomeMetrics.labelIconSize,
                )
            }
            Text(
                text = label,
                style = if (icon != null) InfTvType.tileCaption else InfTvType.tileTitle,
                color = InfTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = if (icon != null) 1 else TvHomeMetrics.TITLE_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (pinned) PinBadge(Modifier.align(Alignment.TopEnd))
    }
}
