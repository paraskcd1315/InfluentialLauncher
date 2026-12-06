// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.utils

import androidx.compose.ui.graphics.Color

import com.paraskcd.influentiallauncher.tvhome.domain.model.PcTile
import com.paraskcd.couchremote.protocol.domain.ProtocolConstants

object TilePlates {
    val inkOnLight = Color(0xFF121316)
    private const val RED_WEIGHT = 0.299
    private const val GREEN_WEIGHT = 0.587
    private const val BLUE_WEIGHT = 0.114
    private const val LIGHT_THRESHOLD = 160.0
    private const val RGB_DIGITS = 6
    private const val HEX_RADIX = 16
    private const val BYTE_MASK = 0xFF
    private const val RED_SHIFT = 16
    private const val GREEN_SHIFT = 8

    fun rgb(hex: String?): Int? = hex?.removePrefix("#")?.takeLast(RGB_DIGITS)?.takeIf { it.length == RGB_DIGITS }?.toIntOrNull(HEX_RADIX)

    fun isLight(rgb: Int?): Boolean {
        if (rgb == null) return false
        val red = (rgb shr RED_SHIFT) and BYTE_MASK
        val green = (rgb shr GREEN_SHIFT) and BYTE_MASK
        val blue = rgb and BYTE_MASK
        return RED_WEIGHT * red + GREEN_WEIGHT * green + BLUE_WEIGHT * blue > LIGHT_THRESHOLD
    }

    fun faceSlots(tile: PcTile): List<String> =
        listOfNotNull(ProtocolConstants.FEED_BACKDROP_SLOT.takeIf { it in tile.art }) +
            List(tile.faces) { ProtocolConstants.FEED_FACE_SLOT + it }

    fun logoSlot(tile: PcTile): String? {
        val onArt = faceSlots(tile).isNotEmpty()
        val wantsLight = onArt || !isLight(rgb(tile.background))
        return when {
            wantsLight && ProtocolConstants.FEED_LIGHT_LOGO_SLOT in tile.art -> ProtocolConstants.FEED_LIGHT_LOGO_SLOT
            ProtocolConstants.FEED_LOGO_SLOT in tile.art -> ProtocolConstants.FEED_LOGO_SLOT
            else -> null
        }
    }
}
