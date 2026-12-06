// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.domain.ports

import com.paraskcd.influentiallauncher.tvhome.domain.model.HdmiInput

interface HdmiInputs {
    fun all(): List<HdmiInput>

    fun tuner(): String?
}
