// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.paraskcd.influentiallauncher.tvhome.presentation.screens.TvHomeScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TvHomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TvHomeScreen() }
    }
}
