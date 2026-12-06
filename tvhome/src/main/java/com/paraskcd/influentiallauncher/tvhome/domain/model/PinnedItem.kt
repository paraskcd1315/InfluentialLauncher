// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.domain.model

sealed interface PinnedItem {
    val pin: String

    data class App(override val pin: String, val app: TvApp) : PinnedItem

    data class Input(override val pin: String, val input: HdmiInput) : PinnedItem

    data class LiveTv(override val pin: String) : PinnedItem

    data class Pc(override val pin: String, val tile: PcTile) : PinnedItem
}
