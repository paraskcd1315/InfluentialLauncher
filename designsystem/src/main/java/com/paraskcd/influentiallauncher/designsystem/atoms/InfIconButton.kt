// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.designsystem.atoms

import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import com.paraskcd.influentiallauncher.designsystem.foundation.DsMetrics
import com.paraskcd.influentiallauncher.designsystem.foundation.infParallaxLayer

@Composable
fun InfIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = DsMetrics.iconButtonSize,
    glyphSize: Dp = DsMetrics.iconButtonGlyph
) {
    InfIconPlate(
        icon = icon,
        tint = tint,
        contentDescription = contentDescription,
        size = size,
        glyphSize = glyphSize,
        modifier = modifier
            .infParallaxLayer()
            .alpha(if (enabled) 1f else DsMetrics.disabledAlpha)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClickLabel = contentDescription, onClick = onClick)
    )
}
