// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.devicestatus.domain.model

data class BatteryStatus(
    val percent: Int,
    val charging: Boolean,
    val present: Boolean = true
)
