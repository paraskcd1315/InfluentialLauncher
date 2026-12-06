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
import androidx.compose.runtime.setValue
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
import com.paraskcd.couchremote.remote.domain.TvInputs
import com.paraskcd.influentiallauncher.clock.presentation.ClockHero
import com.paraskcd.influentiallauncher.designsystem.theme.InfTheme
import com.paraskcd.influentiallauncher.designsystem.theme.InfluentialTheme
import com.paraskcd.influentiallauncher.designsystem.tv.InfTenFootScaffold
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvTileRow
import com.paraskcd.influentiallauncher.tvhome.R
import com.paraskcd.influentiallauncher.tvhome.application.Pins
import com.paraskcd.influentiallauncher.tvhome.presentation.components.AppTile
import com.paraskcd.influentiallauncher.tvhome.presentation.components.LabelTile
import com.paraskcd.influentiallauncher.tvhome.presentation.components.LocalTvAppIcons
import com.paraskcd.influentiallauncher.tvhome.presentation.components.PinnedTile
import com.paraskcd.influentiallauncher.tvhome.presentation.components.TvAppIcons
import com.paraskcd.influentiallauncher.tvhome.presentation.components.pcSectionRows
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.TvHomeMetrics
import com.paraskcd.influentiallauncher.tvhome.presentation.viewmodels.TvHomeViewModel
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.BackdropImage
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.WallpaperBackdrop
import com.paraskcd.influentiallauncher.tvwallpaper.presentation.WallpaperCredit

@Composable
fun TvHomeScreen(viewModel: TvHomeViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val wallpaper by viewModel.wallpaper.collectAsStateWithLifecycle()
    val firstTile = remember { FocusRequester() }
    var focusPlaced by remember { mutableStateOf(false) }
    var focusArt by remember { mutableStateOf<String?>(null) }
    val appsLoaded = state.apps.isNotEmpty()
    val clearArt = Modifier.onFocusChanged { if (it.isFocused) focusArt = null }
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
            val art = focusArt
            InfTenFootScaffold(
                backdrop = {
                    WallpaperBackdrop(
                        image = if (art != null) BackdropImage(art, viewModel.images) else wallpaper?.let { BackdropImage(it.url) },
                    )
                },
                hero = {
                    ClockHero(Modifier.align(Alignment.Center))
                    val shown = wallpaper
                    if (art == null && shown != null) WallpaperCredit(shown, Modifier.align(Alignment.BottomStart))
                },
            ) {
                if (appsLoaded && state.pinned.isNotEmpty()) {
                    item(key = ROW_PINNED) {
                        InfTvTileRow(title = stringResource(R.string.tvhome_row_pinned)) {
                            itemsIndexed(state.pinned, key = { _, item -> item.pin }) { index, item ->
                                PinnedTile(
                                    item = item,
                                    onOpenApp = viewModel::openApp,
                                    onOpenInput = viewModel::openInput,
                                    onUnpin = viewModel::togglePin,
                                    modifier = clearArt.then(if (index == 0) Modifier.focusRequester(firstTile) else Modifier),
                                )
                            }
                        }
                    }
                }
                item(key = ROW_TV) {
                    InfTvTileRow(title = stringResource(R.string.tvhome_row_tv)) {
                        items(state.inputs, key = { it.port }) { input ->
                            LabelTile(
                                label = input.label,
                                onClick = { viewModel.openInput(input.inputId) },
                                onLongClick = { viewModel.togglePin(Pins.input(input.port)) },
                                pinned = Pins.input(input.port) in state.pins,
                                modifier = clearArt.then(
                                    if (state.pinned.isEmpty() && input == state.inputs.first()) Modifier.focusRequester(firstTile) else Modifier,
                                ),
                            )
                        }
                        item(key = TvInputs.TUNER_INPUT_ID) {
                            LabelTile(
                                label = stringResource(R.string.tvhome_live_tv),
                                onClick = { viewModel.openInput(TvInputs.TUNER_INPUT_ID) },
                                onLongClick = { viewModel.togglePin(Pins.LIVE_TV) },
                                pinned = Pins.LIVE_TV in state.pins,
                                modifier = clearArt,
                            )
                        }
                        item(key = R.string.tvhome_settings) {
                            LabelTile(label = stringResource(R.string.tvhome_settings), onClick = viewModel::openSettings, modifier = clearArt)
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
                                    modifier = clearArt,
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
                    onFocusArt = { focusArt = it },
                )
            }
        }
    }
}

private const val ROW_PINNED = "row-pinned"
private const val ROW_TV = "row-tv"
private const val ROW_APPS = "row-apps"
