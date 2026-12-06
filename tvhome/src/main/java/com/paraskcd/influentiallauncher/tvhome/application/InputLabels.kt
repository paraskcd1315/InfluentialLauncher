// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.application

import java.net.URLDecoder

object InputLabels {
    private const val ENTRY_SEPARATOR = ":"
    private const val FIELD_SEPARATOR = ","
    private const val PLUS = "+"
    private const val ENCODED_PLUS = "%2B"

    fun parse(raw: String?): Map<String, String> = raw.orEmpty()
        .split(ENTRY_SEPARATOR)
        .mapNotNull { entry ->
            val id = entry.substringBefore(FIELD_SEPARATOR, missingDelimiterValue = "")
            val label = entry.substringAfter(FIELD_SEPARATOR, missingDelimiterValue = "")
            if (id.isBlank() || label.isBlank()) null else decode(id) to decode(label)
        }
        .toMap()

    private fun decode(value: String): String = URLDecoder.decode(value.replace(PLUS, ENCODED_PLUS), Charsets.UTF_8)
}
