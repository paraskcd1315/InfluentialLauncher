// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentialtv.presentation.dream

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.paraskcd.influentiallauncher.clock.domain.ports.WallClock
import com.paraskcd.influentiallauncher.clock.presentation.ClockHeroContent
import com.paraskcd.influentiallauncher.designsystem.theme.InfluentialTheme
import com.paraskcd.influentiallauncher.glance.presentation.components.WeatherGlance
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.TvHomeMetrics
import com.paraskcd.influentiallauncher.tvwallpaper.application.WallpaperRotation
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.BackdropImage
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.WallpaperBackdrop
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.WallpaperCredit
import com.paraskcd.influentiallauncher.weather.domain.model.Weather
import com.paraskcd.influentiallauncher.weather.domain.ports.WeatherSource
import java.time.ZonedDateTime

@Composable
fun DreamScreen(rotation: WallpaperRotation, wallClock: WallClock, weather: WeatherSource) {
    val wallpaper by remember(rotation) { rotation.current() }.collectAsState(initial = null)
    val now by wallClock.now.collectAsState(initial = ZonedDateTime.now())
    val reading by produceState<Weather?>(null, weather) { value = runCatching { weather.forecast()?.now }.getOrNull() }
    InfluentialTheme(darkTheme = true) {
        Box(Modifier.fillMaxSize()) {
            val shown = wallpaper
            WallpaperBackdrop(image = shown?.let { BackdropImage(it.url) }, floor = false)
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(TvHomeMetrics.heroWeatherGap),
            ) {
                ClockHeroContent(now)
                reading?.let { WeatherGlance(weather = it, onOpen = { }, modifier = Modifier.width(IntrinsicSize.Max)) }
            }
            if (shown != null) WallpaperCredit(shown, Modifier.align(Alignment.BottomStart))
        }
    }
}
