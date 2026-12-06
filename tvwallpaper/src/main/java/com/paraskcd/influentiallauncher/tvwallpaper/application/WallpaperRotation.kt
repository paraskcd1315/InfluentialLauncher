// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvwallpaper.application

import com.paraskcd.influentiallauncher.tvwallpaper.domain.model.Wallpaper
import com.paraskcd.influentiallauncher.tvwallpaper.domain.ports.WallpaperSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WallpaperRotation @Inject constructor(private val source: WallpaperSource) {
    private var index = 0

    fun current(everyMs: Long = EVERY_MS, retryMs: Long = RETRY_MS): Flow<Wallpaper> = flow {
        while (true) {
            val wallpapers = source.wallpapers()
            if (wallpapers.isEmpty()) {
                delay(retryMs)
                continue
            }
            emit(wallpapers[index % wallpapers.size])
            index++
            delay(everyMs)
        }
    }

    companion object {
        const val EVERY_MS = 5 * 60 * 1000L
        const val RETRY_MS = 60 * 1000L
    }
}
