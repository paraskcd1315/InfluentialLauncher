// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.utils

import android.content.ComponentName
import android.content.Context
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import com.paraskcd.influentiallauncher.tvhome.domain.model.TvApp

object AppBanners {
    fun load(context: Context, app: TvApp): ImageBitmap? = runCatching {
        val manager = context.packageManager
        val banner = manager.getActivityBanner(ComponentName(app.packageName, app.activityName))
            ?: manager.getApplicationBanner(app.packageName)
        banner?.toBitmap(TvHomeMetrics.BANNER_WIDTH_PX, TvHomeMetrics.BANNER_HEIGHT_PX)?.asImageBitmap()
    }.getOrNull()
}
