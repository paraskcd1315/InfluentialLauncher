// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.domain.model

data class PcTile(
    val id: String,
    val title: String,
    val subtitle: String?,
    val installed: Boolean,
    val background: String?,
    val art: Set<String>,
    val faces: Int = 0,
)
