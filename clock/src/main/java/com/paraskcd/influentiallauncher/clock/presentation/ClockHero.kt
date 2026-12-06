// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.clock.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paraskcd.influentiallauncher.clock.presentation.utils.ClockFormat
import com.paraskcd.influentiallauncher.clock.presentation.utils.ClockMetrics
import com.paraskcd.influentiallauncher.clock.presentation.viewmodels.ClockViewModel
import com.paraskcd.influentiallauncher.designsystem.theme.LocalWallpaperInk
import java.time.ZonedDateTime

@Composable
fun ClockHero(modifier: Modifier = Modifier, viewModel: ClockViewModel = hiltViewModel()) {
    val now by viewModel.now.collectAsStateWithLifecycle()
    ClockHeroContent(now, modifier)
}

@Composable
fun ClockHeroContent(now: ZonedDateTime, modifier: Modifier = Modifier) {
    val locale = LocalConfiguration.current.locales[0]
    val ink = LocalWallpaperInk.current
    val shadow = Shadow(
        color = ink.shadow.copy(alpha = ClockMetrics.shadowAlpha),
        offset = ClockMetrics.shadowOffset,
        blurRadius = ClockMetrics.shadowBlur,
    )
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ClockMetrics.heroDateGap),
    ) {
        Text(
            text = ClockFormat.time(now, locale),
            style = MaterialTheme.typography.displayLarge.copy(fontSize = ClockMetrics.heroTimeSize, lineHeight = ClockMetrics.heroTimeSize, shadow = shadow),
            color = ink.content,
        )
        Text(
            text = ClockFormat.date(now, locale),
            style = MaterialTheme.typography.titleLarge.copy(fontSize = ClockMetrics.heroDateSize, shadow = shadow),
            color = ink.content.copy(alpha = ClockMetrics.dateAlpha),
        )
    }
}
