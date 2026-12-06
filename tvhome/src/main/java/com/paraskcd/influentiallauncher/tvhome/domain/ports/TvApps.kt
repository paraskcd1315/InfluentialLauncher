// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.domain.ports

import com.paraskcd.influentiallauncher.tvhome.domain.model.TvApp

interface TvApps {
    fun installed(): List<TvApp>

    fun open(app: TvApp)

    fun openSettings()
}
