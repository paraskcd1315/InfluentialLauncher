// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.viewmodels

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import coil3.ImageLoader
import com.paraskcd.couchremote.link.application.LinkClient
import com.paraskcd.couchremote.link.domain.ports.SettingsStore
import com.paraskcd.couchremote.remote.domain.TvInputs
import com.paraskcd.couchremote.remote.infrastructure.DeviceName
import com.paraskcd.influentiallauncher.apps.domain.model.AppId
import com.paraskcd.influentiallauncher.apps.domain.ports.InstalledApps
import com.paraskcd.influentiallauncher.tvhome.application.PcSections
import com.paraskcd.influentiallauncher.tvhome.application.Pins
import com.paraskcd.influentiallauncher.tvhome.domain.model.HdmiInput
import com.paraskcd.influentiallauncher.tvhome.domain.model.LibraryRead
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcTile
import com.paraskcd.influentiallauncher.tvhome.domain.model.TvApp
import com.paraskcd.influentiallauncher.tvhome.domain.ports.HdmiInputs
import com.paraskcd.influentiallauncher.tvhome.domain.ports.PcLibrary
import com.paraskcd.influentiallauncher.tvhome.domain.ports.TvApps
import com.paraskcd.influentiallauncher.tvhome.domain.ports.TvInputSwitcher
import com.paraskcd.influentiallauncher.tvhome.presentation.model.TvHomeState
import com.paraskcd.influentiallauncher.tvwallpaper.application.WallpaperRotation
import com.paraskcd.influentiallauncher.tvwallpaper.domain.model.Wallpaper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class TvHomeViewModel @Inject constructor(
    application: Application,
    private val link: LinkClient,
    private val store: SettingsStore,
    private val apps: TvApps,
    private val hdmi: HdmiInputs,
    private val inputs: TvInputSwitcher,
    private val library: PcLibrary,
    private val icons: InstalledApps,
    rotation: WallpaperRotation,
    val images: ImageLoader,
) : AndroidViewModel(application) {
    val wallpaper: StateFlow<Wallpaper?> = rotation.current()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    private val installed = MutableStateFlow<List<TvApp>>(emptyList())
    private val shownInputs = MutableStateFlow<List<HdmiInput>>(emptyList())
    private val read = MutableStateFlow<LibraryRead>(LibraryRead.Pending)

    val state: StateFlow<TvHomeState> = combine(installed, shownInputs, read, store.settings) { tvApps, hdmiInputs, library, settings ->
        val pc = settings.paired
        val pins = settings.pins ?: Pins.DEFAULTS
        TvHomeState(
            apps = tvApps,
            inputs = hdmiInputs,
            pins = pins,
            pinned = Pins.resolve(pins, tvApps, hdmiInputs),
            pc = PcSections.of(pc != null, settings.pcInput?.let(TvInputs::hdmiInputId) != null, library),
            pcHost = pc?.host,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), TvHomeState())

    init {
        link.start(DeviceName.of(application))
        viewModelScope.launch { link.reachable.filter { it }.collect { refreshLibrary() } }
    }

    fun refresh() {
        viewModelScope.launch {
            installed.value = withContext(Dispatchers.IO) { apps.installed() }
            shownInputs.value = withContext(Dispatchers.IO) { hdmi.all().filter { it.shown } }
            refreshLibrary()
        }
    }

    fun openInput(inputId: String) = inputs.switchTo(inputId)

    fun openApp(app: TvApp) = apps.open(app)

    fun openSettings() = apps.openSettings()

    fun togglePin(pin: String) {
        viewModelScope.launch {
            store.savePins(Pins.toggled(store.settings.first().pins ?: Pins.DEFAULTS, pin))
        }
    }

    fun openPcTile(tile: PcTile) {
        viewModelScope.launch {
            val input = store.settings.first().pcInput?.let(TvInputs::hdmiInputId) ?: return@launch
            link.openTile(tile.id)
            inputs.switchTo(input)
        }
    }

    suspend fun icon(app: TvApp, sizePx: Int, tint: Int, background: Int): Bitmap? =
        icons.icon(app.id(), sizePx, tint, background)

    suspend fun iconLayers(app: TvApp, sizePx: Int, tint: Int, background: Int): Pair<Bitmap, Bitmap>? =
        icons.iconLayers(app.id(), sizePx, tint, background)?.let { it.plate to it.glyph }

    private fun TvApp.id() = AppId(packageName, activityName)

    private suspend fun refreshLibrary() {
        val host = store.settings.first().paired?.host ?: return
        val answer = library.read(host)
        when {
            answer != null -> read.value = LibraryRead.Answered(answer)
            read.value !is LibraryRead.Answered -> read.value = LibraryRead.Failed
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5000L
    }
}
