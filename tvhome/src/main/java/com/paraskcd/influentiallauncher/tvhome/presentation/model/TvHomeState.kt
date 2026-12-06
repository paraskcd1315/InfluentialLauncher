// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.model

import com.paraskcd.influentiallauncher.tvhome.domain.model.HdmiInput
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcSection
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcTile
import com.paraskcd.influentiallauncher.tvhome.domain.model.PinnedItem
import com.paraskcd.influentiallauncher.tvhome.domain.model.TvApp

data class TvHomeState(
    val apps: List<TvApp> = emptyList(),
    val inputs: List<HdmiInput> = emptyList(),
    val pins: List<String> = emptyList(),
    val pinned: List<PinnedItem> = emptyList(),
    val pc: PcSection = PcSection.Loading,
    val pcHost: String? = null,
    val pcInputId: String? = null,
    val tunerId: String? = null,
    val pcWallpaper: String? = null,
    val pcTiles: List<PcTile> = emptyList(),
)
