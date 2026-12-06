// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvwallpaper.application

import com.paraskcd.influentiallauncher.tvwallpaper.domain.model.Wallpaper
import org.json.JSONArray
import org.json.JSONObject

object BingFeed {
    const val HOST = "https://www.bing.com"
    const val PAGE_SIZE = 8
    val PAGE_STARTS = listOf(0, PAGE_SIZE)
    private const val ARCHIVE_PATH = "/HPImageArchive.aspx?format=js&idx=%d&n=%d&mkt=%s"
    private const val UHD_SUFFIX = "_UHD.jpg"
    private const val IMAGES = "images"
    private const val URL_BASE = "urlbase"
    private const val COPYRIGHT = "copyright"

    fun page(start: Int, market: String): String = HOST + ARCHIVE_PATH.format(start, PAGE_SIZE, market)

    fun merge(pages: List<String>): String? {
        if (pages.isEmpty()) return null
        val images = JSONArray()
        pages.forEach { page ->
            val part = runCatching { JSONObject(page).optJSONArray(IMAGES) }.getOrNull() ?: return@forEach
            for (index in 0 until part.length()) images.put(part.get(index))
        }
        return JSONObject().put(IMAGES, images).toString()
    }

    fun parse(json: String): List<Wallpaper> {
        val images = JSONObject(json).optJSONArray(IMAGES) ?: return emptyList()
        return (0 until images.length()).mapNotNull { index ->
            val image = images.optJSONObject(index) ?: return@mapNotNull null
            val base = image.optString(URL_BASE).takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val (caption, credit) = BingCaption.split(image.optString(COPYRIGHT))
            Wallpaper(HOST + base + UHD_SUFFIX, caption, credit)
        }
    }
}
