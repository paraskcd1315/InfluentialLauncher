// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.designsystem.tv

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import com.paraskcd.influentiallauncher.designsystem.foundation.InfFrost
import com.paraskcd.influentiallauncher.designsystem.foundation.LocalInfFrost
import com.paraskcd.influentiallauncher.designsystem.foundation.infFrostBar
import com.paraskcd.influentiallauncher.designsystem.theme.InfGlass
import com.paraskcd.influentiallauncher.designsystem.theme.InfTheme

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun InfTenFootScaffold(
    backdrop: @Composable BoxScope.() -> Unit,
    hero: @Composable BoxScope.() -> Unit,
    leading: @Composable RowScope.() -> Unit,
    trailing: @Composable RowScope.(headerShown: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    list: LazyListState = rememberLazyListState(),
    content: LazyListScope.() -> Unit,
) {
    val frost = remember { InfFrost() }
    val density = LocalDensity.current
    BoxWithConstraints(modifier.fillMaxSize()) {
        val heroHeight = maxHeight - InfTvMetrics.rowsWindow - InfTvMetrics.bottomInset - InfTvMetrics.rowGap
        val heroPx = with(density) { heroHeight.toPx() }
        val shown = remember(heroPx) {
            derivedStateOf {
                if (list.firstVisibleItemIndex > 0) 1f else (list.firstVisibleItemScrollOffset / heroPx * HEADER_RAMP).coerceIn(0f, 1f)
            }
        }
        val headerShown by remember(shown) { derivedStateOf { shown.value > 0f } }
        val headerPx = with(density) { InfTvMetrics.headerHeight.toPx() }
        Box(Modifier.fillMaxSize()) {
            CompositionLocalProvider(LocalInfFrost provides frost) {
                Box(Modifier.fillMaxSize(), content = backdrop)
            }
            val edges = remember(density) {
                with(density) { InfTvPageBringIntoView(InfTvMetrics.headerHeight.toPx(), InfTvMetrics.bottomInset.toPx()) }
            }
            CompositionLocalProvider(LocalInfFrost provides frost, LocalBringIntoViewSpec provides edges) {
                LazyColumn(
                    state = list,
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithContent {
                            if (headerShown) clipRect(top = headerPx) { this@drawWithContent.drawContent() } else drawContent()
                        },
                    verticalArrangement = Arrangement.spacedBy(InfTvMetrics.rowGap),
                    contentPadding = PaddingValues(bottom = InfTvMetrics.bottomInset),
                ) {
                    item(key = HERO_KEY) {
                        Box(Modifier.fillMaxWidth().height(heroHeight), contentAlignment = Alignment.Center, content = hero)
                    }
                    content()
                }
            }
        }
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(InfTvMetrics.headerHeight)
                .graphicsLayer { alpha = shown.value }
                .infFrostBar(frost),
        ) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(InfGlass.borderWidth)
                    .background(InfTheme.colors.glassBorder),
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(InfTvMetrics.headerHeight)
                .padding(horizontal = InfTvMetrics.gutter),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.graphicsLayer { alpha = shown.value },
                horizontalArrangement = Arrangement.spacedBy(InfTvMetrics.headerGap),
                verticalAlignment = Alignment.CenterVertically,
                content = leading,
            )
            Spacer(Modifier.weight(1f))
            CompositionLocalProvider(LocalInfFrost provides frost) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(InfTvMetrics.headerGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    trailing(headerShown)
                }
            }
        }
    }
}

private const val HERO_KEY = "inf-tv-hero"
private const val HEADER_RAMP = 1.6f
