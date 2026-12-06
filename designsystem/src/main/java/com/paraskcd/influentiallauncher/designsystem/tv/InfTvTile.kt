// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.designsystem.tv

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Surface
import com.paraskcd.influentiallauncher.designsystem.foundation.LocalInfHaze
import com.paraskcd.influentiallauncher.designsystem.foundation.infHazeSurface
import com.paraskcd.influentiallauncher.designsystem.foundation.infSpecularEdge
import com.paraskcd.influentiallauncher.designsystem.theme.InfTheme

@Composable
fun InfTvTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    width: Dp = InfTvMetrics.tileWidth,
    height: Dp = InfTvMetrics.tileHeight,
    shape: Shape = RoundedCornerShape(InfTvMetrics.tileRadius),
    background: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = InfTheme.colors
    val area = LocalInfHaze.current.takeIf { background == null }
    val fill = background ?: if (area != null) Color.Transparent else colors.glassStrongBg
    Surface(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier.size(width, height),
        shape = ClickableSurfaceDefaults.shape(shape = shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = fill,
            contentColor = colors.textPrimary,
            focusedContainerColor = fill,
            focusedContentColor = colors.textPrimary,
            pressedContainerColor = fill,
            pressedContentColor = colors.textPrimary,
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(InfTvMetrics.focusRing, Color.Transparent), shape = shape),
            focusedBorder = Border(BorderStroke(InfTvMetrics.focusRing, colors.brand), shape = shape),
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = InfTvMetrics.FOCUS_SCALE),
    ) {
        val glass = if (area != null) Modifier.infHazeSurface(shape, area, cutsSource = false) else Modifier.infSpecularEdge(shape)
        Box(modifier = Modifier.fillMaxSize().then(glass), contentAlignment = Alignment.Center, content = content)
    }
}
