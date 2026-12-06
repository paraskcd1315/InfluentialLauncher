// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.application

import com.paraskcd.influentiallauncher.tvhome.domain.model.LibraryRead
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcSection

object PcSections {
    fun of(paired: Boolean, hasInput: Boolean, read: LibraryRead): PcSection = when {
        !paired -> PcSection.NotPaired
        !hasInput -> PcSection.NoInput
        else -> when (read) {
            LibraryRead.Pending -> PcSection.Loading
            LibraryRead.Failed -> PcSection.Unreachable
            is LibraryRead.Answered -> PcSection.Ready(read.library.rows)
        }
    }
}
