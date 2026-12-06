// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.domain.ports

import com.paraskcd.influentiallauncher.tvhome.domain.model.PcLibrarySnapshot

interface PcLibrary {
    suspend fun read(host: String): PcLibrarySnapshot?
}
