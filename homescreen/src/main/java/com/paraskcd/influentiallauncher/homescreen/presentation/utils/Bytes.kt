// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.homescreen.presentation.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.paraskcd.influentiallauncher.homescreen.R

object Bytes {
    private const val Kb = 1024.0
    private const val Mb = Kb * 1024
    private const val Gb = Mb * 1024

    @Composable
    fun format(value: Long): String = when {
        value >= Gb -> stringResource(R.string.homescreen_bytes_gb, value / Gb)
        value >= Mb -> stringResource(R.string.homescreen_bytes_mb, value / Mb)
        value >= Kb -> stringResource(R.string.homescreen_bytes_kb, value / Kb)
        else -> stringResource(R.string.homescreen_bytes_b, value)
    }
}
