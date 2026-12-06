// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.components

import android.graphics.Bitmap
import androidx.compose.runtime.staticCompositionLocalOf
import com.paraskcd.influentiallauncher.tvhome.domain.model.TvApp

class TvAppIcons(
    val icon: suspend (TvApp, Int) -> Bitmap?,
    val layers: suspend (TvApp, Int) -> Pair<Bitmap, Bitmap>?,
)

val LocalTvAppIcons = staticCompositionLocalOf<TvAppIcons?> { null }
