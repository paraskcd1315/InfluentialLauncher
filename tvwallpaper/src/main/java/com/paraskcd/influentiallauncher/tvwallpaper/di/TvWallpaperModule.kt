// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvwallpaper.di

import com.paraskcd.influentiallauncher.tvwallpaper.domain.ports.WallpaperSource
import com.paraskcd.influentiallauncher.tvwallpaper.infrastructure.BingWallpaperSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class TvWallpaperModule {
    @Binds
    abstract fun source(source: BingWallpaperSource): WallpaperSource
}
