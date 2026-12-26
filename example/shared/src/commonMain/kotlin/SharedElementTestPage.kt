// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import component.BackNavigationIcon
import component.REFLOW_ACCENT
import component.REFLOW_CONTAINER_ENTER
import component.REFLOW_CONTAINER_EXIT
import component.REFLOW_PARAGRAPH
import component.REFLOW_TEXT_EXIT
import component.SharedDemoKey
import component.SharedGalleryItems
import component.unboundedHeightForReflow
import navigation.Route
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope
import top.yukonga.miuix.kmp.nav.shared.NavSharedDefaults
import top.yukonga.miuix.kmp.nav.shared.NavSharedEnterTransition
import top.yukonga.miuix.kmp.nav.shared.NavSharedTransitionScope
import top.yukonga.miuix.kmp.nav.shared.navSharedBounds
import top.yukonga.miuix.kmp.nav.shared.navSharedElement
import top.yukonga.miuix.kmp.nav.shared.navSharedOverlay
import top.yukonga.miuix.kmp.nav.transition.RedirectNavExpansionReturn
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import utils.AdaptiveTopAppBar
import utils.BlurredBar
import utils.pageContentPadding
import utils.pageScrollModifiers
import kotlin.random.Random

@Composable
fun SharedElementDetailPage(
    route: Route.SharedElementDetail,
    padding: PaddingValues,
) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val navigator = LocalNavigator.current
    val navScope = LocalNavTransitionScope.current
    val blurSupported = isRuntimeShaderSupported()
    val backdrop = if (blurSupported) {
        rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
    } else {
        null
    }
    val blurActive = appState.enableBlur && blurSupported
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
    val topAppBarScrollBehavior = MiuixScrollBehavior()

    var activeId by rememberSaveable(route) { mutableIntStateOf(route.id) }
    val activeIndex = SharedGalleryItems.indexOfFirst { it.id == activeId }.coerceAtLeast(0)
    val item = SharedGalleryItems[activeIndex]
    val bannerShape = RoundedCornerShape(20.dp)

    // Redirect #486 Expansion return target alongside the shared cover/title key when switching items.
    RedirectNavExpansionReturn(sourceKey = "gallery-${item.id}")

    Scaffold(
        topBar = {
            BlurredBar(backdrop, blurActive) {
                AdaptiveTopAppBar(
                    title = "${item.title} (${activeIndex + 1}/${SharedGalleryItems.size})",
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
                contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "detail_hero") {
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(bannerShape)
                                        .navSharedElement(
                                            key = SharedDemoKey(route.origin, item.id, "cover"),
                                            zIndexInOverlay = 1f,
                                            clipInOverlayDuringTransition = NavSharedDefaults.overlayClip(bannerShape),
                                        )
                                        .background(item.accent),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = item.badge,
                                        color = Color.White,
                                        style = MiuixTheme.textStyles.title1,
                                        modifier = Modifier.navSharedElement(
                                            key = SharedDemoKey(route.origin, item.id, "badge"),
                                            contentScale = ContentScale.Fit,
                                            alignment = Alignment.Center,
                                            zIndexInOverlay = 2f,
                                        ),
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(12.dp)
                                        .navSharedOverlay(zIndexInOverlay = 3f)
                                        .clip(CircleShape)
                                        .background(MiuixTheme.colorScheme.surface.copy(alpha = 0.88f))
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    Text(
                                        text = "${activeIndex + 1} / ${SharedGalleryItems.size}",
                                        style = MiuixTheme.textStyles.footnote1,
                                        color = MiuixTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                            Text(
                                text = item.title,
                                style = MiuixTheme.textStyles.title2,
                                color = MiuixTheme.colorScheme.onSurface,
                                modifier = Modifier.navSharedElement(
                                    key = SharedDemoKey(route.origin, item.id, "title"),
                                    contentScale = ContentScale.Fit,
                                    alignment = Alignment.CenterStart,
                                    zIndexInOverlay = 2f,
                                ),
                            )
                            Text(
                                text = item.subtitle,
                                style = MiuixTheme.textStyles.body1,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                            Text(
                                text = item.description,
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                TextButton(
                                    text = "Previous",
                                    onClick = {
                                        val prev = (activeIndex - 1 + SharedGalleryItems.size) % SharedGalleryItems.size
                                        activeId = SharedGalleryItems[prev].id
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(
                                    text = "Next",
                                    onClick = {
                                        val next = (activeIndex + 1) % SharedGalleryItems.size
                                        activeId = SharedGalleryItems[next].id
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
                item(key = "detail_stack_retention") {
                    Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                        ArrowPreference(
                            title = "Push another Navigation page",
                            summary = "Verify retained shared target and expansion reconnection across deeper stacks",
                            onClick = {
                                if (navigator.current() == route && navScope.relativeDepth > -0.35f) {
                                    navigator.push(Route.Navigation(Random.nextLong().toString()))
                                }
                            },
                        )
                        BasicComponent(
                            title = "Return redirect & predictive back",
                            summary = "Switch items above, then swipe back or use system predictive back to watch " +
                                "both the Miuix page container and the shared cover land on the active card.",
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SharedBoundsDetailPage(
    route: Route.SharedBoundsDetail,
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
    val cardColor = MiuixTheme.colorScheme.surfaceContainer
    val cardShape = RoundedCornerShape(CardDefaults.CornerRadius)

    Scaffold(
        topBar = {
            BlurredBar(backdrop, blurActive) {
                AdaptiveTopAppBar(
                    title = "Live reflow",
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
                contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "reflow_detail_card") {
                    val bannerShape = RoundedCornerShape(16.dp)
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .fillMaxWidth()
                            .navSharedBounds(
                                key = SharedDemoKey(route.origin, route.id, "container"),
                                enter = REFLOW_CONTAINER_ENTER,
                                exit = REFLOW_CONTAINER_EXIT,
                                resizeMode = NavSharedTransitionScope.ResizeMode.scaleToBounds(
                                    contentScale = ContentScale.FillBounds,
                                    alignment = Alignment.TopStart,
                                ),
                                placeholderSize = NavSharedTransitionScope.PlaceholderSize.ContentSize,
                                clipInOverlayDuringTransition = NavSharedDefaults.overlayClip(cardShape),
                                containerColor = cardColor,
                            ),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(bannerShape)
                                    .navSharedElement(
                                        key = SharedDemoKey(route.origin, route.id, "badge-bg"),
                                        zIndexInOverlay = 1f,
                                        clipInOverlayDuringTransition = NavSharedDefaults.overlayClip(bannerShape),
                                    )
                                    .background(REFLOW_ACCENT),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "#4",
                                    color = Color.White,
                                    style = MiuixTheme.textStyles.title1,
                                    modifier = Modifier.navSharedElement(
                                        key = SharedDemoKey(route.origin, route.id, "badge-text"),
                                        contentScale = ContentScale.Fit,
                                        alignment = Alignment.Center,
                                        zIndexInOverlay = 2f,
                                    ),
                                )
                            }
                            Text(
                                text = "Live reflow",
                                style = MiuixTheme.textStyles.title2,
                                color = MiuixTheme.colorScheme.onSurface,
                                maxLines = 1,
                                modifier = Modifier.navSharedElement(
                                    key = SharedDemoKey(route.origin, route.id, "title"),
                                    contentScale = ContentScale.Fit,
                                    alignment = Alignment.CenterStart,
                                    zIndexInOverlay = 2f,
                                ),
                            )
                            Text(
                                text = REFLOW_PARAGRAPH,
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navSharedBounds(
                                        key = SharedDemoKey(route.origin, route.id, "paragraph"),
                                        enter = NavSharedEnterTransition.None,
                                        exit = REFLOW_TEXT_EXIT,
                                        resizeMode = NavSharedTransitionScope.ResizeMode.RemeasureToBounds,
                                        placeholderSize = NavSharedTransitionScope.PlaceholderSize.ContentSize,
                                        zIndexInOverlay = 2f,
                                    )
                                    .unboundedHeightForReflow(),
                            )
                        }
                    }
                }
                item(key = "reflow_detail_note") {
                    Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                        BasicComponent(
                            title = "RemeasureToBounds + ContentSize",
                            summary = "The shared container and paragraph above remeasure at live width " +
                                "without scaling text, riding MiuixDefault slide and 1:1 predictive back.",
                        )
                    }
                }
            }
        }
    }
}
