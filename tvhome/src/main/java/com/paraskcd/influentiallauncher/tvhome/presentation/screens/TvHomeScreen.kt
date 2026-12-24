// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.lazy.rememberLazyListState
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paraskcd.influentiallauncher.clock.presentation.ClockHero
import com.paraskcd.influentiallauncher.clock.presentation.ClockHeader
import com.paraskcd.influentiallauncher.clock.presentation.utils.ClockMetrics
import com.paraskcd.influentiallauncher.tvhome.presentation.components.TvWeather
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.unit.dp
import com.paraskcd.influentiallauncher.designsystem.theme.InfTheme
import com.paraskcd.influentiallauncher.statusbar.presentation.components.StatusPill
import com.paraskcd.influentiallauncher.statusbar.presentation.viewmodels.StatusBarViewModel
import com.paraskcd.influentiallauncher.designsystem.theme.InfluentialTheme
import com.paraskcd.influentiallauncher.designsystem.tv.InfTenFootScaffold
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvTileRow
import com.paraskcd.influentiallauncher.tvhome.R
import com.paraskcd.influentiallauncher.tvhome.application.Pins
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcTile
import com.paraskcd.influentiallauncher.tvhome.domain.model.PinnedItem
import com.paraskcd.influentiallauncher.tvhome.domain.model.TvApp
import com.paraskcd.influentiallauncher.tvhome.application.ArtTwins
import com.paraskcd.influentiallauncher.tvhome.infrastructure.FeedUrls
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.TilePlates
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import com.paraskcd.influentiallauncher.tvhome.presentation.components.AccountPicker
import com.paraskcd.influentiallauncher.tvhome.presentation.components.AppTile
import com.paraskcd.influentiallauncher.tvhome.presentation.components.LabelTile
import com.paraskcd.influentiallauncher.tvhome.presentation.components.LocalTvAppIcons
import com.paraskcd.influentiallauncher.tvhome.presentation.components.PinnedTile
import com.paraskcd.influentiallauncher.tvhome.presentation.components.TvAppIcons
import com.paraskcd.influentiallauncher.tvhome.presentation.components.pcSectionRows
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.TileIcons
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.TvHomeMetrics
import com.paraskcd.influentiallauncher.tvhome.presentation.viewmodels.TvHomeViewModel
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.BackdropImage
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.WallpaperBackdrop
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.WallpaperCredit

@Composable
fun TvHomeScreen(homePresses: Int = 0, viewModel: TvHomeViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val wallpaper by viewModel.wallpaper.collectAsStateWithLifecycle()
    val statusModel: StatusBarViewModel = hiltViewModel()
    val status by statusModel.status.collectAsStateWithLifecycle()
    val asking by viewModel.asking.collectAsStateWithLifecycle()
    val firstTile = remember { FocusRequester() }
    var focusPlaced by remember { mutableStateOf(false) }
    var focusArt by remember { mutableStateOf<String?>(null) }
    var settledArt by remember { mutableStateOf<String?>(null) }
    var artTwin by remember { mutableStateOf<PcTile?>(null) }
    val appsLoaded = state.apps.isNotEmpty()
    val clearArt = Modifier.onFocusChanged {
        if (it.isFocused) {
            artTwin = null
            focusArt = null
        }
    }
    val pcArt = { url: String? ->
        artTwin = null
        focusArt = url
    }
    val twinArt = { app: TvApp ->
        val twin = ArtTwins.of(app, state.pcTiles)
        if (twin == null) clearArt else Modifier.onFocusChanged { if (it.isFocused) artTwin = twin }
    }
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val toTop = Modifier.onFocusChanged { focus ->
        if (focus.hasFocus) {
            scope.launch {
                repeat(TvHomeMetrics.FOCUS_SETTLE_FRAMES) { withFrameNanos { } }
                list.animateScrollToItem(0)
            }
        }
    }
    val pinnedOnTop = appsLoaded && state.pinned.isNotEmpty()
    val inputArt = { port: String ->
        Modifier.onFocusChanged {
            if (it.isFocused) {
                artTwin = null
                focusArt = if (port == state.pcInputId) state.pcWallpaper else null
            }
        }
    }
    LaunchedEffect(state.pcHost) {
        val host = state.pcHost ?: return@LaunchedEffect
        snapshotFlow { artTwin }.collectLatest { twin ->
            val slots = twin?.let(TilePlates::faceSlots).orEmpty()
            var index = 0
            while (twin != null && slots.isNotEmpty()) {
                focusArt = FeedUrls.art(host, slots[index], twin.id)
                delay(TvHomeMetrics.FACE_EVERY_MS)
                index = (index + 1) % slots.size
            }
        }
    }
    LaunchedEffect(Unit) {
        snapshotFlow { focusArt }.collectLatest { wanted ->
            delay(TvHomeMetrics.ART_SETTLE_MS)
            settledArt = wanted
        }
    }
    BackHandler { }
    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }
    LaunchedEffect(appsLoaded) {
        if (appsLoaded && !focusPlaced) {
            repeat(TvHomeMetrics.FOCUS_SETTLE_FRAMES) { withFrameNanos { } }
            focusPlaced = runCatching { firstTile.requestFocus() }.isSuccess
        }
    }
    LaunchedEffect(homePresses) {
        if (homePresses > 0) {
            viewModel.cancelAccount()
            list.scrollToItem(0)
            repeat(TvHomeMetrics.FOCUS_SETTLE_FRAMES) { withFrameNanos { } }
            runCatching { firstTile.requestFocus() }
        }
    }
    InfluentialTheme(darkTheme = true) {
        val tint = InfTheme.colors.brandText.toArgb()
        val plate = InfTheme.colors.glassStrongBg.toArgb()
        val icons = remember(viewModel, tint, plate) {
            TvAppIcons(
                icon = { app, px -> viewModel.icon(app, px, tint, plate) },
                layers = { app, px -> viewModel.iconLayers(app, px, tint, plate) },
            )
        }
        CompositionLocalProvider(LocalTvAppIcons provides icons) {
            InfTenFootScaffold(
                backdrop = {
                    val art = settledArt
                    WallpaperBackdrop(
                        image = if (art != null) BackdropImage(art, viewModel.images) else wallpaper?.let { BackdropImage(it.url) },
                    )
                    val shown = wallpaper
                    if (art == null && shown != null) WallpaperCredit(shown, Modifier.align(Alignment.TopStart))
                },
                hero = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(TvHomeMetrics.heroWeatherGap),
                    ) {
                        ClockHero()
                        TvWeather()
                    }
                },
                leading = {
                    ClockHeader(sideInset = 0.dp, topGap = 0.dp, timeSize = ClockMetrics.headerTimeSize)
                    TvWeather()
                },
                trailing = { headerShown -> status?.let { StatusPill(it, onClick = null, glass = !headerShown) } },
                list = list,
            ) {
                if (appsLoaded && state.pinned.isNotEmpty()) {
                    item(key = ROW_PINNED) {
                        InfTvTileRow(title = stringResource(R.string.tvhome_row_pinned), modifier = toTop) {
                            itemsIndexed(state.pinned, key = { _, item -> item.pin }) { index, item ->
                                PinnedTile(
                                    item = item,
                                    onOpenApp = viewModel::openApp,
                                    onOpenInput = viewModel::openInput,
                                    onUnpin = viewModel::togglePin,
                                    pcInputId = state.pcInputId,
                                    tunerId = state.tunerId,
                                    pcHost = state.pcHost,
                                    images = viewModel.images,
                                    onOpenPc = viewModel::openPcTile,
                                    onPcArt = pcArt,
                                    modifier = when (item) {
                                        is PinnedItem.Input -> inputArt(item.input.inputId)
                                        is PinnedItem.App -> twinArt(item.app)
                                        is PinnedItem.Pc -> Modifier
                                        is PinnedItem.LiveTv -> clearArt
                                    }.then(if (index == 0) Modifier.focusRequester(firstTile) else Modifier),
                                )
                            }
                        }
                    }
                }
                item(key = ROW_TV) {
                    InfTvTileRow(title = stringResource(R.string.tvhome_row_tv), modifier = if (pinnedOnTop) Modifier else toTop) {
                        items(state.inputs, key = { it.port }) { input ->
                            LabelTile(
                                label = input.label,
                                icon = TileIcons.of(input, state.pcInputId),
                                onClick = { viewModel.openInput(input.inputId) },
                                onLongClick = { viewModel.togglePin(Pins.input(input.port)) },
                                pinned = Pins.input(input.port) in state.pins,
                                modifier = inputArt(input.inputId).then(
                                    if (state.pinned.isEmpty() && input == state.inputs.first()) Modifier.focusRequester(firstTile) else Modifier,
                                ),
                            )
                        }
                        val tunerId = state.tunerId
                        if (tunerId != null) item(key = tunerId) {
                            LabelTile(
                                label = stringResource(R.string.tvhome_live_tv),
                                icon = TileIcons.liveTv,
                                onClick = { viewModel.openInput(tunerId) },
                                onLongClick = { viewModel.togglePin(Pins.LIVE_TV) },
                                pinned = Pins.LIVE_TV in state.pins,
                                modifier = clearArt,
                            )
                        }
                        item(key = R.string.tvhome_settings) {
                            LabelTile(label = stringResource(R.string.tvhome_settings), icon = TileIcons.settings, onClick = viewModel::openSettings, modifier = clearArt)
                        }
                    }
                }
                if (appsLoaded) {
                    item(key = ROW_APPS) {
                        InfTvTileRow(title = stringResource(R.string.tvhome_row_apps)) {
                            items(state.apps, key = { it.packageName + it.activityName }) { app ->
                                AppTile(
                                    app = app,
                                    onClick = { viewModel.openApp(app) },
                                    onLongClick = { viewModel.togglePin(Pins.app(app.packageName)) },
                                    pinned = Pins.app(app.packageName) in state.pins,
                                    modifier = twinArt(app),
                                )
                            }
                        }
                    }
                }
                pcSectionRows(
                    section = state.pc,
                    host = state.pcHost,
                    images = viewModel.images,
                    onOpen = viewModel::openPcTile,
                    onFocusArt = pcArt,
                    pins = state.pins,
                    onTogglePin = viewModel::togglePin,
                )
            }
        }
        asking?.let { AccountPicker(it, onChoose = viewModel::chooseAccount, onCancel = viewModel::cancelAccount) }
    }
}

private const val ROW_PINNED = "row-pinned"
private const val ROW_TV = "row-tv"
private const val ROW_APPS = "row-apps"
