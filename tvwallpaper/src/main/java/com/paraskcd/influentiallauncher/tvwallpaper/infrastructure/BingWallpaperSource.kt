// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvwallpaper.infrastructure

import android.content.Context
import com.paraskcd.influentiallauncher.tvwallpaper.application.BingFeed
import com.paraskcd.influentiallauncher.tvwallpaper.domain.model.Wallpaper
import com.paraskcd.influentiallauncher.tvwallpaper.domain.ports.WallpaperSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BingWallpaperSource @Inject constructor(@param:ApplicationContext private val context: Context) : WallpaperSource {
    private val client = OkHttpClient()
    private val lock = Mutex()
    private val cacheFile: File get() = File(context.filesDir, CACHE_FILE)
    private var fetchedAt = 0L
    private var cached: List<Wallpaper> = emptyList()

    override suspend fun wallpapers(): List<Wallpaper> = lock.withLock {
        withContext(Dispatchers.IO) {
            if (cached.isEmpty()) cached = runCatching { BingFeed.parse(cacheFile.readText()) }.getOrDefault(emptyList())
            if (System.currentTimeMillis() - fetchedAt > REFRESH_MS) {
                val fresh = fetch()
                if (fresh.isNotEmpty()) {
                    cached = fresh
                    fetchedAt = System.currentTimeMillis()
                }
            }
            cached
        }
    }

    private fun fetch(): List<Wallpaper> {
        val market = Locale.getDefault().toLanguageTag()
        val pages = BingFeed.PAGE_STARTS.mapNotNull { start -> download(BingFeed.page(start, market)) }
        val merged = BingFeed.merge(pages) ?: return emptyList()
        runCatching { cacheFile.writeText(merged) }
        return BingFeed.parse(merged).distinctBy { it.url }
    }

    private fun download(url: String): String? = runCatching {
        client.newCall(Request.Builder().url(url).build()).execute().use { response ->
            if (response.isSuccessful) response.body.string() else null
        }
    }.getOrNull()

    private companion object {
        const val CACHE_FILE = "bing-wallpapers.json"
        const val REFRESH_MS = 6 * 60 * 60 * 1000L
    }
}
