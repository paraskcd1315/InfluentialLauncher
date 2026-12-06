// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.designsystem.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.paraskcd.influentiallauncher.designsystem.theme.InfTheme

@Composable
fun InfTenFootScaffold(
    backdrop: @Composable BoxScope.() -> Unit,
    hero: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    heroShare: Float = InfTvMetrics.HERO_SHARE,
    content: LazyListScope.() -> Unit,
) {
    Box(modifier.fillMaxSize().background(InfTheme.colors.bgBase)) {
        backdrop()
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(InfTvMetrics.rowGap),
            contentPadding = PaddingValues(bottom = InfTvMetrics.gutter),
        ) {
            item(key = HERO_KEY) {
                Box(Modifier.fillMaxWidth().fillParentMaxHeight(heroShare), content = hero)
            }
            content()
        }
    }
}

private const val HERO_KEY = "inf-tv-hero"
