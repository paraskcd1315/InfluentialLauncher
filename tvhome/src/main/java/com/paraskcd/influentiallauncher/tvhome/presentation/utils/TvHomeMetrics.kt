// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.utils

import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvMetrics

object TvHomeMetrics {
    val pickerWidth = 420.dp
    val pickerRowHeight = 64.dp
    val pickerGap = 14.dp
    val pickerPadding = 32.dp
    const val PICKER_SCRIM_ALPHA = 0.86f
    val titlePadding = 8.dp
    val logoTitleGap = 6.dp
    val logoMaxWidth = 170.dp
    val logoMaxHeight = 48.dp
    val titleMaxWidth = 170.dp
    val avatarSize = 24.dp
    val bylineGap = 6.dp
    val pinBadgeSize = 10.dp
    val pinBadgeInset = 8.dp
    val appIconSize = 40.dp
    val heroWeatherGap = 20.dp
    val labelIconSize = 20.dp
    val iconLabelGap = 6.dp
    val tileShade = ColorFilter.tint(Color.Black.copy(alpha = InfTvMetrics.TILE_SHADE_ALPHA), BlendMode.SrcAtop)
    const val NOT_INSTALLED_OPACITY = 0.55f
    const val TITLE_MAX_LINES = 2
    const val FOCUS_SETTLE_FRAMES = 2
    const val SKELETON_TILES = 5
    const val FACE_EVERY_MS = 8_000L
    const val FACE_LEAD_MS = 1_000L
    const val FACE_FADE_MS = 600
    const val ART_SETTLE_MS = 350L
}
