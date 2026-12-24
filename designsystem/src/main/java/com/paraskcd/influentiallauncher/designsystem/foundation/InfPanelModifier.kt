// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.designsystem.foundation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import dev.chrisbanes.haze.HazeInput
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import com.paraskcd.influentiallauncher.designsystem.theme.InfGlass
import com.paraskcd.influentiallauncher.designsystem.theme.InfTheme

@Composable
fun Modifier.infPanelSurface(shape: Shape, blurred: Boolean): Modifier {
    LocalInfFrost.current?.let { return infFrostSurface(shape, it) }
    LocalInfHaze.current?.let { return infHazeSurface(shape, it) }
    val alpha = if (blurred) InfGlass.panelAlphaBlurred else InfGlass.panelAlphaSolid
    return this
        .clip(shape)
        .background(panelBase().copy(alpha = alpha))
        .infPanelEdge(shape)
}

@Composable
fun Modifier.infHazeSurface(shape: Shape, area: InfHazeArea, alpha: Float = 1f, cutsSource: Boolean = true): Modifier =
    this.infHazeBlur(area, alpha, rounded = true, shape = shape, cutsSource = cutsSource).infPanelEdge(shape)

@Composable
fun Modifier.infHazeBar(area: InfHazeArea, alpha: Float = 1f, cutsSource: Boolean = true): Modifier =
    this.infHazeBlur(area, alpha, rounded = false, shape = null, cutsSource = cutsSource)

@Composable
fun Modifier.infFrostSurface(shape: Shape, frost: InfFrost): Modifier =
    this.then(InfFrostElement(frost, shape, panelBase().copy(alpha = InfGlass.hazeTintAlpha))).infPanelEdge(shape)

@Composable
fun Modifier.infFrostBar(frost: InfFrost): Modifier =
    this.then(InfFrostElement(frost, RectangleShape, panelBase().copy(alpha = InfGlass.hazeTintAlpha)))

@Composable
private fun Modifier.infHazeBlur(area: InfHazeArea, alpha: Float, rounded: Boolean, shape: Shape?, cutsSource: Boolean = true): Modifier {
    val tint = panelBase().copy(alpha = InfGlass.hazeTintAlpha)
    val key = remember { Any() }
    DisposableEffect(area, key) { onDispose { area.holes.remove(key) } }
    if (!cutsSource) SideEffect { area.holes.remove(key) }
    return this
        .then(if (cutsSource) Modifier.infHazeHole(area, key, rounded) else Modifier)
        .then(if (shape != null) Modifier.clip(shape) else Modifier)
        .hazeBlur(
            input = HazeInput.Backdrop(area.state),
            style = HazeBlurStyle {
                backgroundColor(Color.Transparent)
                colorEffects(listOf(HazeColorEffect.tint(tint)))
                blurRadius(InfGlass.hazeBlur)
                noiseFactor(0f)
                alpha(alpha)
            }
        )
}

@Composable
private fun panelBase(): Color {
    val colors = InfTheme.colors
    return if (LocalPanelTint.current) lerp(colors.bgBase, colors.brand, InfGlass.panelTint) else colors.bgBase
}

@Composable
private fun Modifier.infPanelEdge(shape: Shape): Modifier =
    this.border(InfGlass.borderWidth, InfTheme.colors.glassBorder, shape).infSpecularEdge(shape)
