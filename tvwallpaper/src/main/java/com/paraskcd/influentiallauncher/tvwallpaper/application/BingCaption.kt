// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvwallpaper.application

object BingCaption {
    private const val CREDIT_OPEN = " (©"
    private const val CREDIT_CLOSE = ")"

    fun split(copyright: String): Pair<String, String?> {
        val open = copyright.lastIndexOf(CREDIT_OPEN)
        if (open < 0 || !copyright.endsWith(CREDIT_CLOSE)) return copyright.trim() to null
        val caption = copyright.substring(0, open).trim()
        val credit = copyright.substring(open + CREDIT_OPEN.length, copyright.length - CREDIT_CLOSE.length).trim()
        return caption to credit.ifEmpty { null }
    }
}
