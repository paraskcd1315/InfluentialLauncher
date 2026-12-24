// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.domain.model

enum class PcRowKind(val wire: String) {
    Watch("watch"),
    Subscriptions("subscriptions"),
    Games("games"),
    Library("library"),
    Ps5("ps5"),
    Ps5Library("ps5library");

    companion object {
        fun of(wire: String): PcRowKind? = entries.firstOrNull { it.wire == wire }
    }
}
