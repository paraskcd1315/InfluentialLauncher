// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvwallpaper.presentation.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver

internal object BackdropShade {
    fun of(base: Color, floor: Boolean): List<Pair<Float, Color>> {
        val dim = Color.Black.copy(alpha = BackdropMetrics.DIM_ALPHA)
        val end = if (floor) base.copy(alpha = BackdropMetrics.FLOOR_ALPHA).compositeOver(dim) else dim
        return listOf(0f to dim, BackdropMetrics.FLOOR_START to dim, 1f to end)
    }
}
