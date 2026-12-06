// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvwallpaper.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.paraskcd.influentiallauncher.tvwallpaper.R
import com.paraskcd.influentiallauncher.tvwallpaper.domain.model.Wallpaper
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.utils.BackdropMetrics

@Composable
fun WallpaperCredit(wallpaper: Wallpaper, modifier: Modifier = Modifier) {
    val shadow = Shadow(Color.Black.copy(alpha = BackdropMetrics.TEXT_SHADOW_ALPHA), blurRadius = BackdropMetrics.TEXT_SHADOW_BLUR)
    Column(modifier.padding(BackdropMetrics.creditInset)) {
        Text(
            text = wallpaper.caption,
            style = MaterialTheme.typography.titleMedium.copy(shadow = shadow),
            color = Color.White.copy(alpha = BackdropMetrics.CAPTION_ALPHA),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val credit = wallpaper.credit
        if (credit != null) {
            Text(
                text = stringResource(R.string.wallpaper_credit, credit),
                style = MaterialTheme.typography.labelMedium.copy(shadow = shadow),
                color = Color.White.copy(alpha = BackdropMetrics.CREDIT_ALPHA),
                maxLines = 1,
            )
        }
    }
}
