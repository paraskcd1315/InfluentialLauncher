// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.domain.model

import com.paraskcd.couchremote.protocol.domain.ProtocolConstants

data class PcTile(
    val id: String,
    val title: String,
    val subtitle: String?,
    val installed: Boolean,
    val background: String?,
    val art: Set<String>,
    val faces: Int = 0,
) {
    val onPs5: Boolean get() = id.startsWith(ProtocolConstants.PS5_TILE_PREFIX)
}
