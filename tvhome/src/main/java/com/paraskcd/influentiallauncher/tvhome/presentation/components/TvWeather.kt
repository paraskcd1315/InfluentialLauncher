// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.components

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paraskcd.influentiallauncher.glance.presentation.components.WeatherGlance
import com.paraskcd.influentiallauncher.glance.presentation.model.GlanceCard
import com.paraskcd.influentiallauncher.glance.presentation.viewmodels.GlanceViewModel

@Composable
fun TvWeather(modifier: Modifier = Modifier, viewModel: GlanceViewModel = hiltViewModel()) {
    val cards by viewModel.cards.collectAsStateWithLifecycle()
    val forecast = cards.filterIsInstance<GlanceCard.Forecast>().firstOrNull() ?: return
    WeatherGlance(
        weather = forecast.weather,
        onOpen = { },
        modifier = modifier.focusProperties { canFocus = false }.width(IntrinsicSize.Max),
    )
}
