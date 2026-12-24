// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Text
import com.paraskcd.influentiallauncher.designsystem.theme.InfTheme
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvTile
import com.paraskcd.influentiallauncher.designsystem.tv.InfTvType
import com.paraskcd.influentiallauncher.tvhome.R
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcAccount
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcTile
import com.paraskcd.influentiallauncher.tvhome.presentation.utils.TvHomeMetrics

@Composable
fun AccountPicker(tile: PcTile, onChoose: (PcAccount) -> Unit, onCancel: () -> Unit) {
    val first = remember { FocusRequester() }
    Dialog(onDismissRequest = onCancel, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        LaunchedEffect(tile.id) {
            repeat(TvHomeMetrics.FOCUS_SETTLE_FRAMES) { withFrameNanos { } }
            runCatching { first.requestFocus() }
        }
        Box(
            modifier = Modifier.fillMaxSize().background(InfTheme.colors.bgBase.copy(alpha = TvHomeMetrics.PICKER_SCRIM_ALPHA)),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(TvHomeMetrics.pickerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(TvHomeMetrics.pickerGap),
            ) {
                Text(
                    text = tile.title,
                    style = InfTvType.rowTitle,
                    color = InfTheme.colors.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = TvHomeMetrics.pickerWidth),
                )
                Text(text = stringResource(R.string.tvhome_choose_account), style = InfTvType.body, color = InfTheme.colors.textSecondary)
                tile.accounts.forEachIndexed { index, account ->
                    InfTvTile(
                        onClick = { onChoose(account) },
                        modifier = if (index == 0) Modifier.focusRequester(first) else Modifier,
                        width = TvHomeMetrics.pickerWidth,
                        height = TvHomeMetrics.pickerRowHeight,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = account.name, style = InfTvType.tileTitle, color = InfTheme.colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            account.detail?.let {
                                Text(text = it, style = InfTvType.tileCaption, color = InfTheme.colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}
