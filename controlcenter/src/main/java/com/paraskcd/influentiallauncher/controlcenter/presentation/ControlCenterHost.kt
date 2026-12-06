// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.controlcenter.presentation

import android.view.Gravity
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paraskcd.influentiallauncher.controlcenter.presentation.components.ControlCenterPanel
import com.paraskcd.influentiallauncher.controlcenter.presentation.components.ControlOptionsSheet
import com.paraskcd.influentiallauncher.controlcenter.presentation.utils.ControlCenterMetrics
import com.paraskcd.influentiallauncher.controlcenter.presentation.viewmodels.ControlCenterViewModel
import com.paraskcd.influentiallauncher.designsystem.foundation.infPanelSurface
import com.paraskcd.influentiallauncher.designsystem.foundation.infParallaxLayer
import com.paraskcd.influentiallauncher.designsystem.theme.InfMotion
import com.paraskcd.influentiallauncher.windowing.presentation.InfWindow
import com.paraskcd.influentiallauncher.windowing.presentation.LocalWindowBlurred

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ControlCenterHost(
    open: Boolean,
    offsetX: Dp,
    offsetY: Dp,
    widthFraction: Float,
    onClose: () -> Unit,
    fromTop: Boolean = false,
    onReadyChange: (Boolean) -> Unit = {},
    viewModel: ControlCenterViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val options by viewModel.optionsTarget.collectAsStateWithLifecycle()
    val ready = state?.ready == true
    LaunchedEffect(ready) { onReadyChange(ready) }
    val shown = open && ready
    val configuration = LocalConfiguration.current
    val width = min(configuration.screenWidthDp.dp, configuration.screenHeightDp.dp) * widthFraction
    val density = LocalDensity.current
    val screenHeight = with(density) { LocalWindowInfo.current.containerSize.height.toDp() }
    val farEdge = with(density) {
        if (fromTop) WindowInsets.navigationBarsIgnoringVisibility.getBottom(density).toDp() else WindowInsets.statusBarsIgnoringVisibility.getTop(density).toDp()
    }
    val maxHeight = screenHeight - offsetY - farEdge - ControlCenterMetrics.screenMargin
    InfWindow(
        cornerRadius = ControlCenterMetrics.cornerRadius,
        onDismissRequest = onClose,
        gravity = if (fromTop) Gravity.TOP or Gravity.START else Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL,
        offsetX = if (fromTop) offsetX else 0.dp,
        offsetY = offsetY,
        widthFraction = if (fromTop) null else widthFraction,
        visible = shown,
        focusable = true
    ) {
        val progress by animateFloatAsState(
            targetValue = if (shown) 1f else 0f,
            animationSpec = tween(InfMotion.durPushMs, easing = InfMotion.easeIos),
            label = "controlCenterRise"
        )
        Box(
            modifier = Modifier
                .then(if (fromTop) Modifier.width(width) else Modifier.fillMaxWidth())
                .heightIn(max = maxHeight)
                .graphicsLayer {
                    val rise = (1f - progress) * size.height * ControlCenterMetrics.riseFraction
                    translationY = if (fromTop) -rise else rise
                    alpha = progress
                }
                .infPanelSurface(RoundedCornerShape(ControlCenterMetrics.cornerRadius), blurred = LocalWindowBlurred.current)
        ) {
            val current = state
            if (current != null) {
                Box(modifier = Modifier.infParallaxLayer()) {
                    ControlCenterPanel(state = current, viewModel = viewModel, onClose = onClose)
                }
            } else {
                Box(modifier = Modifier.height(ControlCenterMetrics.cornerRadius * 2))
            }
        }
    }
    ControlOptionsSheet(
        toggle = options,
        onOn = { viewModel.setOption(it, true); viewModel.closeOptions() },
        onOff = { viewModel.setOption(it, false); viewModel.closeOptions() },
        onOpenSettings = {
            viewModel.openDetails(it)
            viewModel.closeOptions()
            onClose()
        },
        onDismiss = { viewModel.closeOptions() }
    )
}
