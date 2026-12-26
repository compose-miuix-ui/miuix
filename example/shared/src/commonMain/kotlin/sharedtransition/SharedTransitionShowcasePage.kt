// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalScrollBarApi::class)

package sharedtransition

import LocalAppState
import LocalIsWideScreen
import LocalNavigator
import LocalUpdateAppState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import component.BackNavigationIcon
import navigation.Route
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import utils.AdaptiveTopAppBar
import utils.BlurredBar
import utils.pageContentPadding
import utils.pageScrollModifiers
import utils.rememberBlurBackdrop

@Immutable
private data class ShowcaseCategory(
    val key: String,
    val title: String,
    val summary: String,
    val route: Route,
)

private val ShowcaseCategories = listOf(
    ShowcaseCategory(
        key = "st-cat-geometry",
        title = "1. Geometry & Morph",
        summary = "Hero+Text, ContainerTransform, arcBias, staggered ranges, Star/Cut/Asymmetric shapes",
        route = Route.SharedGeometryMorph,
    ),
    ShowcaseCategory(
        key = "st-cat-resize",
        title = "2. Resize & Scale",
        summary = "scaleToBounds 5×3 matrix, RemeasureToBounds live reflow, Crop / Fit / Warp compare",
        route = Route.SharedResizeScale,
    ),
    ShowcaseCategory(
        key = "st-cat-handoff",
        title = "3. Content Handoff & Decorators",
        summary = "8 strategies (incl. Skip), Pager redirect, Shuffle, Flip pivot/oblique, Rotate, Blur, RenderEffect",
        route = Route.SharedContentHandoff,
    ),
    ShowcaseCategory(
        key = "st-cat-overlays",
        title = "4. Overlays & In-Page Containers",
        summary = "OverlayDialog, OverlayBottomSheet drag scrub, SharedOverlayBox & SharedAnimatedContentFade",
        route = Route.SharedOverlays,
    ),
    ShowcaseCategory(
        key = "st-cat-nav",
        title = "5. Navigation & Occlusion",
        summary = "Nested NavDisplay, MultiPush/MultiPop, sharedClipBounds, renderInSharedOverlay, zIndex & captureLayer",
        route = Route.SharedNavigationOcclusion,
    ),
    ShowcaseCategory(
        key = "st-cat-glass",
        title = "6. Glass & Expansion",
        summary = "Warp simulated glass (in-page + Nav loop) & live-refracting liquid glass (Host + NavDisplay)",
        route = Route.SharedGlassExpansion,
    ),
)

/**
 * Unified index page for `:miuix-sharedTransition` showcases, providing the global debug overlay
 * switch and dedicated category sub-pages.
 */
@Composable
fun SharedTransitionShowcasePage(padding: PaddingValues) {
    val appState = LocalAppState.current
    val updateAppState = LocalUpdateAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val navigator = LocalNavigator.current
    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()

    Scaffold(
        topBar = {
            BlurredBar(backdrop, blurActive) {
                AdaptiveTopAppBar(
                    title = "Shared Transition",
                    showTopAppBar = appState.showTopAppBar,
                    isWideScreen = isWideScreen,
                    scrollBehavior = scrollBehavior,
                    color = barColor,
                    navigationIcon = {
                        BackNavigationIcon(onClick = { navigator.pop() })
                    },
                )
            }
        },
    ) { innerPadding ->
        val contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 24.dp)
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)
                    .pageScrollModifiers(
                        appState.enableScrollEndHaptic,
                        appState.showTopAppBar,
                        scrollBehavior,
                    ),
            ) {
                item(key = "st-debug-card") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                    ) {
                        SwitchPreference(
                            title = "Debug Overlay",
                            summary = "Applies to all sub-pages: paired/unpaired frames, resting bounds, clip regions & keys",
                            checked = appState.enableSharedTransitionDebug,
                            onCheckedChange = { checked ->
                                updateAppState { it.copy(enableSharedTransitionDebug = checked) }
                            },
                        )
                    }
                }
                item(key = "st-categories-title") {
                    SmallTitle(text = "Categories")
                }
                item(key = "st-categories-card") {
                    val surfaceContainer = MiuixTheme.colorScheme.surfaceContainer
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                    ) {
                        ShowcaseCategories.forEachIndexed { index, category ->
                            val itemShape = when (index) {
                                0 -> RoundedCornerShape(
                                    topStart = CardDefaults.CornerRadius,
                                    topEnd = CardDefaults.CornerRadius,
                                )

                                ShowcaseCategories.lastIndex -> RoundedCornerShape(
                                    bottomStart = CardDefaults.CornerRadius,
                                    bottomEnd = CardDefaults.CornerRadius,
                                )

                                else -> RectangleShape
                            }
                            ArrowPreference(
                                title = category.title,
                                summary = category.summary,
                                modifier = Modifier.navTransitionSource(
                                    route = category.route,
                                    shape = itemShape,
                                    containerColor = surfaceContainer,
                                    sourceKey = category.key,
                                ),
                                onClick = { navigator.push(category.route) },
                            )
                        }
                    }
                }
            }
            VerticalScrollBar(
                adapter = rememberScrollBarAdapter(listState),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight(),
                trackPadding = contentPadding,
                topAppBarScrollBehavior = scrollBehavior.takeIf { appState.showTopAppBar },
            )
        }
    }
}
