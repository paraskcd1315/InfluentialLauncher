// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentialtv

import android.app.Application
import com.paraskcd.influentiallauncher.tvhome.application.WeatherRelay
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Inject

@HiltAndroidApp
class InfluentialTvApplication : Application() {
    @Inject lateinit var relay: WeatherRelay

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        relay.start(scope)
    }
}
