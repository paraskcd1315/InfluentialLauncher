// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.domain.model

sealed interface LibraryRead {
    data object Pending : LibraryRead

    data object Failed : LibraryRead

    data class Answered(val library: PcLibrarySnapshot) : LibraryRead
}
