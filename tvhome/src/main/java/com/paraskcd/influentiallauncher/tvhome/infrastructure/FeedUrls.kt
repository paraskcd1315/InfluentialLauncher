// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.infrastructure

import android.net.Uri
import com.paraskcd.couchremote.protocol.domain.ProtocolConstants

object FeedUrls {
    private const val SCHEME = "http://"

    fun library(host: String): String = "$SCHEME$host:${ProtocolConstants.FEED_PORT}${ProtocolConstants.FEED_LIBRARY_PATH}"

    fun wallpaper(host: String, stamp: String): String =
        "$SCHEME$host:${ProtocolConstants.FEED_PORT}/${ProtocolConstants.FEED_WALLPAPER_SEGMENT}/${Uri.encode(stamp)}"

    fun art(host: String, slot: String, tileId: String): String =
        "$SCHEME$host:${ProtocolConstants.FEED_PORT}/${ProtocolConstants.FEED_ART_SEGMENT}/$slot/${Uri.encode(tileId)}"
}
