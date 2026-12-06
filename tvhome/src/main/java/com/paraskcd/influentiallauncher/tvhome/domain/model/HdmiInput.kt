// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.domain.model

data class HdmiInput(
    val port: String,
    val inputId: String,
    val name: String?,
    val connected: Boolean,
    val deviceType: Int? = null,
) {
    val label: String get() = name ?: port

    val shown: Boolean get() = name != null || connected
}
