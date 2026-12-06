// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvwallpaper.domain.ports

import com.paraskcd.influentiallauncher.tvwallpaper.domain.model.Wallpaper

interface WallpaperSource {
    suspend fun wallpapers(): List<Wallpaper>
}
