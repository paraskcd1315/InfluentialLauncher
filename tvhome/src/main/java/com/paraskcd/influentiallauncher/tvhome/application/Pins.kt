// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.application

import com.paraskcd.influentiallauncher.tvhome.domain.model.HdmiInput
import com.paraskcd.influentiallauncher.tvhome.domain.model.PinnedItem
import com.paraskcd.influentiallauncher.tvhome.domain.model.TvApp

object Pins {
    const val LIVE_TV = "livetv"
    private const val APP_PREFIX = "app:"
    private const val INPUT_PREFIX = "input:"
    private const val YOUTUBE = "com.google.android.youtube.tv"
    private const val YOUTUBE_MUSIC = "com.google.android.youtube.tvmusic"
    private const val PC_INPUT = "HDMI 2"

    val DEFAULTS = listOf(app(YOUTUBE), app(YOUTUBE_MUSIC), input(PC_INPUT))

    fun app(packageName: String): String = APP_PREFIX + packageName

    fun input(port: String): String = INPUT_PREFIX + port

    fun toggled(pins: List<String>, pin: String): List<String> = if (pin in pins) pins - pin else pins + pin

    fun resolve(pins: List<String>, apps: List<TvApp>, inputs: List<HdmiInput>): List<PinnedItem> = pins.mapNotNull { pin ->
        when {
            pin == LIVE_TV -> PinnedItem.LiveTv(pin)
            pin.startsWith(APP_PREFIX) -> apps
                .firstOrNull { it.packageName == pin.removePrefix(APP_PREFIX) }
                ?.let { PinnedItem.App(pin, it) }
            pin.startsWith(INPUT_PREFIX) -> inputs
                .firstOrNull { it.port == pin.removePrefix(INPUT_PREFIX) && it.shown }
                ?.let { PinnedItem.Input(pin, it) }
            else -> null
        }
    }
}
