// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.paraskcd.influentiallauncher.designsystem.theme.InfTheme
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.TvHomeMetrics

@Composable
fun PinBadge(modifier: Modifier = Modifier) {
    Box(
        modifier
            .padding(TvHomeMetrics.pinBadgeInset)
            .size(TvHomeMetrics.pinBadgeSize)
            .background(InfTheme.colors.brand, CircleShape),
    )
}
