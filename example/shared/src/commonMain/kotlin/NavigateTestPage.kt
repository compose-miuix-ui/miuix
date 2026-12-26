// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalScrollBarApi::class)

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import component.BackNavigationIcon
import component.navigationExpansionSection
import component.navigationSharedElementSection
import navigation.Route
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope
import top.yukonga.miuix.kmp.nav.transition.NavTransitionCorners
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource
import top.yukonga.miuix.kmp.nav.transition.navTransitionSourceContent
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import utils.AdaptiveTopAppBar
import utils.BlurredBar
import utils.pageContentPadding
import utils.pageScrollModifiers
import kotlin.random.Random

@Composable
fun NavTestPage(
    index: Int,
    padding: PaddingValues,
    route: Route,
) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val blurSupported = isRuntimeShaderSupported()
    val backdrop = if (blurSupported) {
        rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
    } else {
        null
    }
    val blurActive = appState.enableBlur && blurSupported
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    val navigator = LocalNavigator.current
    val glassExpansion = LocalNavGlassExpansion.current
    val pageNavScope = LocalNavTransitionScope.current
    val nextRouteId = rememberSaveable(route) { Random.nextLong().toString() }
    val nextRoute = remember(nextRouteId) { Route.Navigation(nextRouteId) }
    val topActionRoute = remember(route) { Route.ControlExpansion(origin = route.toString(), depth = 1) }
    val fabRoute = remember(route) { Route.FabExpansion(origin = route.toString()) }
    DisposableEffect(glassExpansion, route, backdrop, topAppBarScrollBehavior) {
        if (glassExpansion != null && backdrop != null) {
            glassExpansion.registerBackdrop(route, backdrop) {
                topAppBarScrollBehavior.state.contentOffset < -1f || topAppBarScrollBehavior.state.overscrollOffset < -1f
            }
        }
        onDispose {
            if (glassExpansion != null && backdrop != null) {
                glassExpansion.unregisterBackdrop(route, backdrop)
            }
        }
    }

    Scaffold(
        topBar = {
            BlurredBar(backdrop, blurActive) {
                AdaptiveTopAppBar(
                    title = "Navigate Test $index",
                    showTopAppBar = appState.showTopAppBar,
                    isWideScreen = isWideScreen,
                    scrollBehavior = topAppBarScrollBehavior,
                    color = barColor,
                    navigationIcon = {
                        BackNavigationIcon(
                            onClick = { if (navigator.current() == route) navigator.pop() },
                        )
                    },
                    actions = {
                        val glassStyle = appState.topAppBarStyle == 1
                        val actionSourceColor = if (glassStyle) {
                            GlassTopAppBarDefaults.buttonFill()
                        } else {
                            MiuixTheme.colorScheme.surfaceContainerHigh
                        }
                        val actionModifier = Modifier
                            .navTransitionSource(
                                route = topActionRoute,
                                cornerRadius = 22.dp,
                                containerColor = actionSourceColor,
                                shape = CircleShape,
                                sourceKey = "top-add",
                            )
                        val onTopActionClick: () -> Unit = {
                            if (navigator.current() == route && pageNavScope.relativeDepth > -0.35f) {
                                navigator.push(topActionRoute)
                            }
                        }
                        if (glassStyle) {
                            GlassIconButton(
                                onClick = onTopActionClick,
                                modifier = actionModifier,
                            ) {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
                                    contentDescription = "Expand from top action",
                                    tint = MiuixTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .navTransitionSourceContent(),
                                )
                            }
                        } else {
                            IconButton(
                                modifier = actionModifier,
                                onClick = onTopActionClick,
                            ) {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
                                    contentDescription = "Expand from top action",
                                    tint = MiuixTheme.colorScheme.onBackground,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .navTransitionSourceContent(),
                                )
                            }
                        }
                    },
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (navigator.current() == route && pageNavScope.relativeDepth > -0.35f) {
                        navigator.push(fabRoute)
                    }
                },
                modifier = Modifier
                    .padding(bottom = padding.calculateBottomPadding())
                    .navTransitionSource(
                        route = fabRoute,
                        cornerRadius = 30.dp,
                        containerColor = MiuixTheme.colorScheme.primary,
                        shape = CircleShape,
                        sourceKey = "fab-add",
                    ),
            ) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
                    contentDescription = "Expand from FAB",
                    tint = MiuixTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .size(26.dp)
                        .navTransitionSourceContent(),
                )
            }
        },
    ) { innerPadding ->
        val lazyListState = rememberLazyListState()
        val contentPadding = pageContentPadding(
            innerPadding,
            padding,
            extraBottom = 88.dp,
        )
        Box(modifier = Modifier.fillMaxSize().then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)) {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier.pageScrollModifiers(
                    appState.enableScrollEndHaptic,
                    appState.showTopAppBar,
                    topAppBarScrollBehavior,
                ),
                overscrollEffect = null,
                contentPadding = contentPadding,
            ) {
                item(key = "nav_continuous") {
                    val navigator = LocalNavigator.current
                    val navScope = LocalNavTransitionScope.current
                    Column {
                        SmallTitle(text = "Continuous depth")
                        Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                            ArrowPreference(
                                title = "Push another Navigation page",
                                summary = "Single push (animatedTop N -> N+1)",
                                modifier = Modifier.navTransitionSource(nextRoute, containerColor = MiuixTheme.colorScheme.surfaceContainer, corners = NavTransitionCorners(16.dp, 16.dp, 0.dp, 0.dp), sourceKey = "pushNavigation"),
                                onClick = {
                                    if (navigator.current() == route && navScope.relativeDepth > -0.35f) {
                                        navigator.push(nextRoute)
                                    }
                                },
                            )
                            ArrowPreference(
                                title = "Push three pages at once",
                                summary = "Continuous multi-push (N -> N+3, one shared spring)",
                                onClick = {
                                    if (navigator.current() == route && navScope.relativeDepth > -0.35f) {
                                        navigator.push(Route.Navigation(Random.nextLong().toString()))
                                        navigator.push(Route.Navigation(Random.nextLong().toString()))
                                        navigator.push(Route.Navigation(Random.nextLong().toString()))
                                    }
                                },
                            )
                            ArrowPreference(
                                title = "Pop all Navigation pages",
                                summary = "Continuous multi-pop back to the entry",
                                onClick = {
                                    navigator.popUntil {
                                        it !is Route.Navigation &&
                                            it !is Route.ExpansionDetail &&
                                            it !is Route.ControlExpansion &&
                                            it !is Route.FabExpansion &&
                                            it !is Route.SharedElementDetail &&
                                            it !is Route.SharedBoundsDetail
                                    }
                                },
                            )
                        }
                    }
                }
                navigationExpansionSection(originRoute = route)
                navigationSharedElementSection(originRoute = route)
                item(key = "nav_gesture") {
                    Column {
                        SmallTitle(text = "Gesture back")
                        Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                            BasicComponent(
                                title = "Swipe to go back",
                                summary = "Turn on \"Enable Swipe Back\" in Settings, then swipe a pushed page to " +
                                    "pop it. Stack several pages with continuous push above and drag back through " +
                                    "them; the gesture drives the same animatedTop spring.",
                            )
                        }
                    }
                }
                item(key = "nav_layout") {
                    SmallTitle(text = "Layout test")
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 12.dp),
                    ) {
                        ArrowPreference(
                            title = "Long Long Long Long Long Title",
                            summary = "Summary",
                            startAction = {
                                Text(text = "Start")
                            },
                            endActions = {
                                Text(text = "End1", textAlign = TextAlign.End)
                                Spacer(Modifier.width(8.dp))
                                Text(text = "End2", textAlign = TextAlign.End)
                            },
                            onClick = { /* Do nothing */ },
                            enabled = true,
                        )
                        ArrowPreference(
                            title = "Title",
                            summary = "Long Long Long Long Long Summary",
                            startAction = {
                                Text(text = "Start")
                            },
                            endActions = {
                                Text(text = "End1", textAlign = TextAlign.End)
                                Spacer(Modifier.width(8.dp))
                                Text(text = "End2", textAlign = TextAlign.End)
                            },
                            onClick = { /* Do nothing */ },
                            enabled = true,
                        )
                        ArrowPreference(
                            title = "Title",
                            summary = "Summary",
                            startAction = {
                                Text(text = "Start")
                            },
                            endActions = {
                                Text(
                                    text = "Long Long Long Long Long End",
                                    textAlign = TextAlign.End,
                                )
                            },
                            onClick = { /* Do nothing */ },
                            enabled = true,
                        )
                        ArrowPreference(
                            title = "Long Long Long Long Long Title",
                            summary = "Summary",
                            startAction = {
                                Text(text = "Start")
                            },
                            endActions = {
                                Text(
                                    text = "Long Long Long Long Long End",
                                    textAlign = TextAlign.End,
                                )
                            },
                            onClick = { /* Do nothing */ },
                            enabled = true,
                        )
                        ArrowPreference(
                            title = "Title",
                            summary = "Long Long Long Long Long Summary",
                            endActions = {
                                Text(
                                    text = "Long Long Long Long Long End",
                                    textAlign = TextAlign.End,
                                )
                            },
                            onClick = { /* Do nothing */ },
                            enabled = true,
                        )
                        ArrowPreference(
                            title = "Long Long Long Long Long Title",
                            summary = "Summary",
                            endActions = {
                                Text(text = "Long Long Long Long Long End", textAlign = TextAlign.End)
                            },
                            onClick = { /* Do nothing */ },
                            enabled = true,
                        )
                        ArrowPreference(
                            title = "Title",
                            summary = "Long Long Long Long Long Summary",
                            endActions = {
                                Text(text = "Long Long Long Long Long End", textAlign = TextAlign.End)
                            },
                            onClick = { /* Do nothing */ },
                            enabled = true,
                        )
                    }
                }
            }
            VerticalScrollBar(
                adapter = rememberScrollBarAdapter(lazyListState),
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                trackPadding = contentPadding,
                topAppBarScrollBehavior = topAppBarScrollBehavior.takeIf { appState.showTopAppBar },
            )
        }
    }
}
