// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvwallpaper

import com.paraskcd.influentiallauncher.tvwallpaper.application.BingCaption
import com.paraskcd.influentiallauncher.tvwallpaper.application.BingFeed
import com.paraskcd.influentiallauncher.tvwallpaper.application.WallpaperRotation
import com.paraskcd.influentiallauncher.tvwallpaper.domain.model.Wallpaper
import com.paraskcd.influentiallauncher.tvwallpaper.domain.ports.WallpaperSource
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BingFeedTest {
    private val page = """{"images":[{"urlbase":"/th?id=OHR.BlueDanube_EN-US7561156212","copyright":"Fisherman's Bastion overlooking the Danube, Budapest, Hungary (© ZoltanGabor/Getty Images)"},{"urlbase":"","copyright":"x"}]}"""

    @Test
    fun aBingImageBecomesAUhdWallpaperWithCaptionAndCredit() {
        val wallpapers = BingFeed.parse(page)

        assertEquals(1, wallpapers.size)
        assertEquals("https://www.bing.com/th?id=OHR.BlueDanube_EN-US7561156212_UHD.jpg", wallpapers[0].url)
        assertEquals("Fisherman's Bastion overlooking the Danube, Budapest, Hungary", wallpapers[0].caption)
        assertEquals("ZoltanGabor/Getty Images", wallpapers[0].credit)
    }

    @Test
    fun aCopyrightWithoutCreditKeepsTheCaption() {
        assertEquals("Somewhere" to null, BingCaption.split("Somewhere"))
    }

    @Test
    fun twoPagesMergeIntoOneList() {
        val merged = BingFeed.merge(listOf(page, page))

        assertEquals(2, BingFeed.parse(merged!!).size)
        assertNull(BingFeed.merge(emptyList()))
    }

    @Test
    fun theRotationWalksTheListAndWraps() = runTest {
        val a = Wallpaper("a", "A", null)
        val b = Wallpaper("b", "B", null)
        val rotation = WallpaperRotation(object : WallpaperSource {
            override suspend fun wallpapers() = listOf(a, b)
        })

        assertEquals(listOf(a, b, a), rotation.current(everyMs = 1, retryMs = 1).take(3).toList())
    }
}
