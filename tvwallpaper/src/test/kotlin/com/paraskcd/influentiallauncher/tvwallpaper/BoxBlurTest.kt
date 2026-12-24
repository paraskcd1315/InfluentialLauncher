// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvwallpaper

import com.paraskcd.influentiallauncher.tvwallpaper.application.BoxBlur
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class BoxBlurTest {
    private val black = 0xFF000000.toInt()
    private val white = 0xFFFFFFFF.toInt()

    @Test
    fun aFlatPictureStaysTheSame() {
        val flat = IntArray(12) { 0xFF336699.toInt() }

        assertArrayEquals(flat, BoxBlur.blur(flat, 4, 3, passes = 2))
    }

    @Test
    fun aBrightPointSpreadsEvenlyToItsNeighbours() {
        val pixels = IntArray(25) { black }.also { it[12] = white }

        val blurred = BoxBlur.blur(pixels, 5, 5, passes = 1)

        val spread = 0xFF1C1C1C.toInt()
        listOf(6, 7, 8, 11, 12, 13, 16, 17, 18).forEach { assertEquals(spread, blurred[it]) }
        listOf(0, 4, 5, 9, 20, 24).forEach { assertEquals(black, blurred[it]) }
    }
}
