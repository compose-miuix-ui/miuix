// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import component.BackNavigationIcon
import navigation.Route
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource
import top.yukonga.miuix.kmp.nav.transition.navTransitionSourceContent
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import utils.AdaptiveTopAppBar
import utils.BlurredBar
import utils.pageContentPadding
import utils.pageScrollModifiers

@Composable
fun ControlExpansionPage(
    route: Route.ControlExpansion,
    padding: PaddingValues,
) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val navigator = LocalNavigator.current
    val glassExpansion = LocalNavGlassExpansion.current
    val pageNavScope = LocalNavTransitionScope.current
    val blurSupported = isRuntimeShaderSupported()
    val backdrop = if (blurSupported) {
        rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
    } else {
        null
    }
    val blurActive = appState.enableBlur && blurSupported
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    val nextLoopRoute = remember(route) {
        Route.ControlExpansion(origin = route.origin, depth = route.depth + 1)
    }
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

    val isGlassMode = glassExpansion?.enabled == true && blurActive
    val title = "Loop #${route.depth}"
    val subtitle = if (isGlassMode) "Glass Expansion" else "Control Expansion"

    Scaffold(
        topBar = {
            BlurredBar(backdrop, blurActive) {
                AdaptiveTopAppBar(
                    title = title,
                    subtitle = subtitle,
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
                        val actionModifier = Modifier.navTransitionSource(
                            route = nextLoopRoute,
                            cornerRadius = 22.dp,
                            containerColor = actionSourceColor,
                            shape = CircleShape,
                            sourceKey = "loop-add-${route.depth}",
                        )
                        val onNextClick: () -> Unit = {
                            if (navigator.current() == route && pageNavScope.relativeDepth > -0.35f) {
                                navigator.push(nextLoopRoute)
                            }
                        }
                        if (glassStyle) {
                            GlassIconButton(onClick = onNextClick, modifier = actionModifier) {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
                                    contentDescription = "Push next loop layer",
                                    tint = MiuixTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .navTransitionSourceContent(),
                                )
                            }
                        } else {
                            IconButton(onClick = onNextClick, modifier = actionModifier) {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
                                    contentDescription = "Push next loop layer",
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
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .pageScrollModifiers(
                        appState.enableScrollEndHaptic,
                        appState.showTopAppBar,
                        topAppBarScrollBehavior,
                    ),
                overscrollEffect = null,
                contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "control_expansion_info") {
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MiuixTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "#${route.depth}",
                                    color = MiuixTheme.colorScheme.onPrimary,
                                    style = MiuixTheme.textStyles.headline2,
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Control · Layer ${route.depth}",
                                    style = MiuixTheme.textStyles.headline1,
                                    color = MiuixTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = if (isGlassMode) {
                                        "Entered via real-time glass expansion"
                                    } else {
                                        "Entered via compact Miuix expansion"
                                    },
                                    style = MiuixTheme.textStyles.body2,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                            }
                        }
                    }
                }
                if (glassExpansion != null) {
                    item(key = "control_expansion_toggle") {
                        Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                            SwitchPreference(
                                title = "Glass transition",
                                summary = "Real-time glass morph expansion across control loop pages",
                                checked = glassExpansion.enabled,
                                onCheckedChange = { glassExpansion.enabled = it },
                            )
                        }
                    }
                }
                item(key = "control_expansion_exit") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TextButton(
                            text = "Exit Loop",
                            colors = ButtonDefaults.textButtonColorsPrimary(),
                            onClick = {
                                navigator.popUntil { it !is Route.ControlExpansion }
                            },
                            modifier = Modifier.width(180.dp),
                        )
                        Text(
                            text = "Pop all ${route.depth} layer(s) back to Navigation Test",
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FabExpansionPage(
    route: Route.FabExpansion,
    padding: PaddingValues,
) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val navigator = LocalNavigator.current
    val blurSupported = isRuntimeShaderSupported()
    val backdrop = if (blurSupported) {
        rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
    } else {
        null
    }
    val blurActive = appState.enableBlur && blurSupported
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
    val topAppBarScrollBehavior = MiuixScrollBehavior()

    Scaffold(
        topBar = {
            BlurredBar(backdrop, blurActive) {
                AdaptiveTopAppBar(
                    title = "FAB Expansion",
                    subtitle = "Control Expansion",
                    showTopAppBar = appState.showTopAppBar,
                    isWideScreen = isWideScreen,
                    scrollBehavior = topAppBarScrollBehavior,
                    color = barColor,
                    navigationIcon = {
                        BackNavigationIcon(
                            onClick = { if (navigator.current() == route) navigator.pop() },
                        )
                    },
                )
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .pageScrollModifiers(
                        appState.enableScrollEndHaptic,
                        appState.showTopAppBar,
                        topAppBarScrollBehavior,
                    ),
                overscrollEffect = null,
                contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "fab_expansion_info") {
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .fillMaxWidth(),
                    ) {
                        BasicComponent(
                            title = "Expanded from FloatingActionButton",
                            summary = "Morphs from the primary circular FAB with separated icon cross-blur and 1:1 predictive back.",
                        )
                    }
                }
            }
        }
    }
}
