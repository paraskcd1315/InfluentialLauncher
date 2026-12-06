// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.application

import com.paraskcd.couchremote.protocol.domain.ProtocolConstants
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcTile
import com.paraskcd.influentiallauncher.tvhome.domain.model.TvApp

/** The PC tile whose pictures stand in for a TV app: same name, and it has pictures to show. */
object ArtTwins {
    fun of(app: TvApp, tiles: List<PcTile>): PcTile? =
        tiles.firstOrNull { it.title.trim().equals(app.label.trim(), ignoreCase = true) && it.hasPictures() }

    private fun PcTile.hasPictures(): Boolean = faces > 0 || ProtocolConstants.FEED_BACKDROP_SLOT in art
}
