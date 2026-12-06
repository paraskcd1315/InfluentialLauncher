// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.designsystem.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.paraskcd.influentiallauncher.designsystem.theme.InfTheme

@Composable
fun InfTvTileSkeleton(modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(InfTvMetrics.tileWidth, InfTvMetrics.tileHeight)
            .background(
                InfTheme.colors.glassStrongBg.copy(alpha = InfTvMetrics.SKELETON_ALPHA),
                RoundedCornerShape(InfTvMetrics.tileRadius),
            ),
    )
}
