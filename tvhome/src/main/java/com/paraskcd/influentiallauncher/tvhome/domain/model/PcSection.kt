// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.domain.model

sealed interface PcSection {
    data object Loading : PcSection

    data object NotPaired : PcSection

    data object NoInput : PcSection

    data object Unreachable : PcSection

    data class Ready(val rows: List<PcRow>) : PcSection
}
