// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.designsystem.tv

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.platform.LocalDensity
import com.paraskcd.influentiallauncher.designsystem.theme.InfTheme

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
fun InfTvTileRow(title: String, modifier: Modifier = Modifier, content: LazyListScope.() -> Unit) {
    val gutter = with(LocalDensity.current) { InfTvMetrics.gutter.toPx() }
    val edge = remember(gutter) { InfTvGutterBringIntoView(gutter) }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(InfTvMetrics.rowTitleGap)) {
        Text(
            text = title,
            style = InfTvType.rowTitle,
            color = InfTheme.colors.textSecondary,
            modifier = Modifier.padding(horizontal = InfTvMetrics.gutter),
        )
        CompositionLocalProvider(LocalBringIntoViewSpec provides edge) {
            LazyRow(
                modifier = Modifier.fillMaxWidth().focusRestorer(),
                horizontalArrangement = Arrangement.spacedBy(InfTvMetrics.tileGap),
                contentPadding = PaddingValues(horizontal = InfTvMetrics.gutter, vertical = InfTvMetrics.tileBleed),
                content = content,
            )
        }
    }
}
