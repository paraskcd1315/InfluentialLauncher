// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentialtv.presentation.dream

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.paraskcd.influentiallauncher.clock.domain.ports.WallClock
import com.paraskcd.influentiallauncher.clock.presentation.ClockHeroContent
import com.paraskcd.influentiallauncher.designsystem.theme.InfluentialTheme
import com.paraskcd.influentiallauncher.tvwallpaper.application.WallpaperRotation
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.BackdropImage
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.WallpaperBackdrop
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.WallpaperCredit
import java.time.ZonedDateTime

@Composable
fun DreamScreen(rotation: WallpaperRotation, wallClock: WallClock) {
    val wallpaper by remember(rotation) { rotation.current() }.collectAsState(initial = null)
    val now by wallClock.now.collectAsState(initial = ZonedDateTime.now())
    InfluentialTheme(darkTheme = true) {
        Box(Modifier.fillMaxSize()) {
            val shown = wallpaper
            WallpaperBackdrop(image = shown?.let { BackdropImage(it.url) }, floor = false)
            ClockHeroContent(now, Modifier.align(Alignment.Center))
            if (shown != null) WallpaperCredit(shown, Modifier.align(Alignment.BottomStart))
        }
    }
}
