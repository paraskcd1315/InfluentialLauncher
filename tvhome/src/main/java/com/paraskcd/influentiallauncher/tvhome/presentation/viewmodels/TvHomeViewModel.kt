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
import com.paraskcd.influentiallauncher.tvhome.application.InputLabels
import com.paraskcd.influentiallauncher.tvhome.application.PcSections
import com.paraskcd.influentiallauncher.tvhome.application.Pins
import com.paraskcd.influentiallauncher.tvhome.domain.model.HdmiInput
import com.paraskcd.influentiallauncher.tvhome.domain.model.LibraryRead
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcAccount
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcTile
import com.paraskcd.influentiallauncher.tvhome.domain.model.TvApp
import com.paraskcd.influentiallauncher.tvhome.domain.ports.HdmiInputs
import com.paraskcd.influentiallauncher.tvhome.domain.ports.PcLibrary
import com.paraskcd.influentiallauncher.tvhome.domain.ports.TvApps
import com.paraskcd.influentiallauncher.tvhome.domain.ports.TvInputSwitcher
import com.paraskcd.influentiallauncher.tvhome.infrastructure.FeedUrls
import com.paraskcd.influentiallauncher.tvhome.presentation.model.TvHomeState
import com.paraskcd.influentiallauncher.tvwallpaper.application.WallpaperRotation
import com.paraskcd.influentiallauncher.tvwallpaper.domain.model.Wallpaper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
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
    private val allInputs = MutableStateFlow<List<HdmiInput>>(emptyList())
    private val tuner = MutableStateFlow<String?>(null)
    private val read = MutableStateFlow<LibraryRead>(LibraryRead.Pending)

    val state: StateFlow<TvHomeState> = combine(installed, allInputs, read, store.settings, tuner) { tvApps, everyInput, library, settings, tunerId ->
        val hdmiInputs = everyInput.filter { it.shown }
        val pc = settings.paired
        val pins = settings.pins ?: Pins.defaults(settings.pcInput)
        val snapshot = (library as? LibraryRead.Answered)?.library
        val pcTiles = snapshot?.rows.orEmpty().flatMap { it.tiles }.distinctBy { it.id }
        TvHomeState(
            apps = tvApps,
            inputs = hdmiInputs,
            pins = pins,
            pinned = Pins.resolve(pins, tvApps, hdmiInputs, pcTiles, settings.pcInput.takeIf { snapshot == null }),
            pc = PcSections.of(pc != null, settings.pcInput != null, library),
            pcHost = pc?.host,
            pcInputId = everyInput.firstOrNull { InputLabels.samePort(it.port, settings.pcInput) }?.inputId,
            tunerId = tunerId,
            pcWallpaper = pc?.host?.let { host -> snapshot?.wallpaper?.let { FeedUrls.wallpaper(host, it) } },
            pcTiles = pcTiles,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), TvHomeState())

    private val askingAccount = MutableStateFlow<PcTile?>(null)

    /** The game that waits for the person to choose an account. */
    val asking: StateFlow<PcTile?> = askingAccount.asStateFlow()

    init {
        link.start(DeviceName.of(application))
        viewModelScope.launch { link.reachable.collect { online -> if (online) refreshLibrary() else forgetLibrary() } }
    }

    fun refresh() {
        viewModelScope.launch {
            installed.value = withContext(Dispatchers.IO) { apps.installed() }
            val all = withContext(Dispatchers.IO) { hdmi.all() }
            allInputs.value = all
            tuner.value = withContext(Dispatchers.IO) { hdmi.tuner() }
            learnPcInput(all)
            learnPs5Input(all)
            refreshLibrary()
        }
    }

    fun openInput(inputId: String) = inputs.switchTo(inputId)

    fun openApp(app: TvApp) = apps.open(app)

    fun openSettings() = apps.openSettings()

    fun togglePin(pin: String) {
        viewModelScope.launch {
            val settings = store.settings.first()
            store.savePins(Pins.toggled(settings.pins ?: Pins.defaults(settings.pcInput), pin))
        }
    }

    fun openPcTile(tile: PcTile) {
        if (tile.asksAccount) askingAccount.value = tile else open(tile)
    }

    fun chooseAccount(account: PcAccount) {
        askingAccount.value?.let { open(it.openedWith(account)) }
        askingAccount.value = null
    }

    fun cancelAccount() {
        askingAccount.value = null
    }

    private fun open(tile: PcTile) {
        viewModelScope.launch {
            val settings = store.settings.first()
            val port = if (tile.onPs5) settings.ps5Input else settings.pcInput
            val input = allInputs.value.firstOrNull { InputLabels.samePort(it.port, port) }?.inputId
            if (input == null && !tile.onPs5) return@launch
            link.openTile(tile.id)
            input?.let(inputs::switchTo)
        }
    }

    suspend fun icon(app: TvApp, sizePx: Int, tint: Int, background: Int): Bitmap? =
        icons.icon(app.id(), sizePx, tint, background)

    suspend fun iconLayers(app: TvApp, sizePx: Int, tint: Int, background: Int): Pair<Bitmap, Bitmap>? =
        icons.iconLayers(app.id(), sizePx, tint, background)?.let { it.plate to it.glyph }

    private suspend fun learnPcInput(inputs: List<HdmiInput>) {
        if (store.settings.first().pcInput != null || !link.reachable.value) return
        val live = inputs.filter { it.connected }
        if (live.size == 1) store.savePcInput(live.single().port)
    }

    private suspend fun learnPs5Input(inputs: List<HdmiInput>) {
        if (store.settings.first().ps5Input != null) return
        val port = inputs.firstOrNull { it.name?.let(TvInputs::isPs5) == true }?.port ?: return
        TvInputs.labelOf(port)?.let { store.savePs5Input(it) }
    }

    private fun TvApp.id() = AppId(packageName, activityName)

    private suspend fun refreshLibrary() {
        val host = store.settings.first().paired?.host ?: return
        val answer = library.read(host)
        when {
            answer != null -> read.value = LibraryRead.Answered(answer)
            read.value !is LibraryRead.Answered -> read.value = LibraryRead.Failed
        }
    }

    private fun forgetLibrary() {
        if (read.value is LibraryRead.Answered) {
            read.value = LibraryRead.Failed
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5000L
    }
}
