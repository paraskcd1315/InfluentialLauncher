// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.application

import com.paraskcd.couchremote.link.application.LinkClient
import com.paraskcd.couchremote.protocol.domain.WeatherSky
import com.paraskcd.influentiallauncher.weather.domain.model.Weather
import com.paraskcd.influentiallauncher.weather.domain.model.WeatherCondition
import com.paraskcd.influentiallauncher.weather.domain.ports.WeatherSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/** Sends the TV's weather to the paired PC when it becomes reachable and when the reading changes. */
@Singleton
class WeatherRelay @Inject constructor(private val link: LinkClient, private val weather: WeatherSource) {
    private var job: Job? = null

    @Synchronized
    fun start(scope: CoroutineScope) {
        if (job?.isActive == true) return
        job = scope.launch {
            combine(link.reachable, readings()) { reachable, now -> now.takeIf { reachable } }
                .distinctUntilChanged()
                .filterNotNull()
                .collect { link.sendWeather(it.temperatureC, skyOf(it.condition), it.isDay, it.place.orEmpty()) }
        }
    }

    private fun readings(): Flow<Weather?> = flow {
        while (true) {
            emit(runCatching { weather.forecast()?.now }.getOrNull())
            delay(POLL_MS)
        }
    }

    companion object {
        private const val POLL_MS = 30 * 60 * 1000L

        fun skyOf(condition: WeatherCondition): WeatherSky = when (condition) {
            WeatherCondition.Clear -> WeatherSky.Clear
            WeatherCondition.PartlyCloudy -> WeatherSky.PartlyCloudy
            WeatherCondition.Cloudy -> WeatherSky.Cloudy
            WeatherCondition.Fog -> WeatherSky.Fog
            WeatherCondition.Drizzle -> WeatherSky.Drizzle
            WeatherCondition.Rain -> WeatherSky.Rain
            WeatherCondition.Snow -> WeatherSky.Snow
            WeatherCondition.Thunder -> WeatherSky.Thunder
        }
    }
}
