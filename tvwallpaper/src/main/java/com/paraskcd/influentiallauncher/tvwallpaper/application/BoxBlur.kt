// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvwallpaper.application

object BoxBlur {
    private const val CHANNEL = 0xFF
    private const val OPAQUE = 0xFF shl 24
    private const val WINDOW = 3

    fun blur(pixels: IntArray, width: Int, height: Int, passes: Int): IntArray {
        var current = pixels
        repeat(passes) {
            current = pass(current, width, height, step = 1)
            current = pass(current, width, height, step = width)
        }
        return current
    }

    private fun pass(source: IntArray, width: Int, height: Int, step: Int): IntArray = IntArray(source.size) { index ->
        val horizontal = step == 1
        val place = if (horizontal) index % width else index / width
        val last = if (horizontal) width - 1 else height - 1
        val before = source[if (place > 0) index - step else index]
        val here = source[index]
        val after = source[if (place < last) index + step else index]
        OPAQUE or mean(before, here, after, 16) or mean(before, here, after, 8) or mean(before, here, after, 0)
    }

    private fun mean(first: Int, second: Int, third: Int, shift: Int): Int =
        (((first ushr shift and CHANNEL) + (second ushr shift and CHANNEL) + (third ushr shift and CHANNEL)) / WINDOW) shl shift
}
