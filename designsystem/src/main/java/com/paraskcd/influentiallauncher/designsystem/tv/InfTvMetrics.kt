// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.designsystem.tv

import androidx.compose.ui.unit.dp
import com.paraskcd.influentiallauncher.designsystem.theme.InfRadii

object InfTvMetrics {
    val gutter = 48.dp
    val bottomInset = 24.dp
    val headerHeight = 88.dp
    val headerGap = 16.dp
    val tileWidth = 156.dp
    val tileHeight = 88.dp
    val tileRadius = InfRadii.md
    val tileGap = 15.dp
    val tileBleed = 10.dp
    val rowTitleGap = 4.dp
    val rowGap = 14.dp
    val rowTitleLine = 26.dp
    val focusRing = 3.dp
    val rowsWindow = rowTitleLine + rowTitleGap + tileHeight + tileBleed * 2
    const val FOCUS_SCALE = 1.08f
    const val SKELETON_ALPHA = 0.6f
    const val TILE_SHADE_ALPHA = 0.35f
}
