// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package component

import LocalAppState
import LocalIsWideScreen
import LocalNavigator
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import navigation.Route
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.nav.shared.LocalNavSharedTransitionScope
import top.yukonga.miuix.kmp.nav.shared.NavArcMode
import top.yukonga.miuix.kmp.nav.shared.NavBoundsTransform
import top.yukonga.miuix.kmp.nav.shared.NavSharedDefaults
import top.yukonga.miuix.kmp.nav.shared.NavSharedTransitionScope
import top.yukonga.miuix.kmp.theme.MiuixTheme
import utils.AdaptiveTopAppBar
import utils.pageContentPadding

private data class SharedDemoItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val description: String,
    val accent: Color,
    val isContainerTransform: Boolean,
)

private val SharedDemoItems = listOf(
    SharedDemoItem(
        id = 1,
        title = "Hero image & text",
        subtitle = "sharedElement + sharedBounds",
        description = "The circular badge morphs into a wide banner via sharedElement while the " +
            "title and subtitle independently animate via sharedBounds.",
        accent = Color(0xFF3B82F6),
        isContainerTransform = false,
    ),
    SharedDemoItem(
        id = 2,
        title = "Curved arc motion",
        subtitle = "NavBoundsTransform.arc",
        description = "Uses a curved quadratic arc trajectory for the hero badge while keeping " +
            "1:1 finger tracking and velocity continuity during predictive back.",
        accent = Color(0xFF10B981),
        isContainerTransform = false,
    ),
    SharedDemoItem(
        id = 3,
        title = "Container transform",
        subtitle = "Card sharedBounds + nested badge",
        description = "Expands the list card boundary into the detail card with Material 3 " +
            "fade-through content blending while the nested badge flies inside the parent clip.",
        accent = Color(0xFFF59E0B),
        isContainerTransform = true,
    ),
)

private data class SharedDemoKey(
    val origin: String,
    val id: Int,
    val part: String,
)

fun LazyListScope.navigationSharedElementSection(origin: String) {
    item(key = "nav_shared_elements") {
        val navigator = LocalNavigator.current
        val sharedScope = LocalNavSharedTransitionScope.current
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SmallTitle(text = "Shared elements")
            SharedDemoItems.forEach { item ->
                val destination = Route.SharedElementDetail(origin = origin, id = item.id)
                SharedDemoListCard(
                    origin = origin,
                    item = item,
                    sharedScope = sharedScope,
                    onClick = { navigator.push(destination) },
                )
            }
            Spacer(modifier = Modifier.height(0.dp))
        }
    }
}

@Composable
private fun SharedDemoListCard(
    origin: String,
    item: SharedDemoItem,
    sharedScope: NavSharedTransitionScope,
    onClick: () -> Unit,
) {
    val surfaceColor = MiuixTheme.colorScheme.surfaceContainer
    val cardShape = RoundedCornerShape(CardDefaults.CornerRadius)
    with(sharedScope) {
        val containerModifier = if (item.isContainerTransform) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(SharedDemoKey(origin, item.id, "container")),
                enter = NavSharedDefaults.FadeThroughEnter,
                exit = NavSharedDefaults.FadeThroughExit,
                clipInOverlayDuringTransition = OverlayClip(cardShape),
                containerColor = surfaceColor,
            )
        } else {
            Modifier
        }

        Card(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .fillMaxWidth()
                .then(containerModifier),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val badgeTransform = if (item.id == 2) {
                    NavBoundsTransform.arc(NavArcMode.ArcBelow)
                } else {
                    NavSharedDefaults.BoundsTransform
                }
                Box(
                    modifier = Modifier
                        .sharedElement(
                            sharedContentState = rememberSharedContentState(SharedDemoKey(origin, item.id, "media")),
                            boundsTransform = badgeTransform,
                            zIndexInOverlay = 1f,
                            clipInOverlayDuringTransition = OverlayClip(CircleShape),
                        )
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(item.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "#${item.id}",
                        color = Color.White,
                        style = MiuixTheme.textStyles.title4,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = item.title,
                        style = MiuixTheme.textStyles.headline1,
                        color = MiuixTheme.colorScheme.onSurface,
                        modifier = Modifier.sharedBounds(
                            sharedContentState = rememberSharedContentState(SharedDemoKey(origin, item.id, "title")),
                            zIndexInOverlay = 1f,
                        ),
                    )
                    Text(
                        text = item.subtitle,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.sharedBounds(
                            sharedContentState = rememberSharedContentState(SharedDemoKey(origin, item.id, "subtitle")),
                            zIndexInOverlay = 1f,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
fun SharedElementDetailPage(
    route: Route.SharedElementDetail,
    padding: PaddingValues,
) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val navigator = LocalNavigator.current
    val sharedScope = LocalNavSharedTransitionScope.current
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    val item = SharedDemoItems.firstOrNull { it.id == route.id } ?: SharedDemoItems.first()
    val surfaceColor = MiuixTheme.colorScheme.surfaceContainer
    val bannerShape = RoundedCornerShape(20.dp)
    val cardShape = RoundedCornerShape(CardDefaults.CornerRadius)
    val badgeTransform = if (item.id == 2) {
        NavBoundsTransform.arc(NavArcMode.ArcBelow)
    } else {
        NavSharedDefaults.BoundsTransform
    }

    with(sharedScope) {
        Scaffold(
            topBar = {
                Box(
                    modifier = Modifier.renderInSharedTransitionScopeOverlay(zIndexInOverlay = 2f),
                ) {
                    AdaptiveTopAppBar(
                        title = item.title,
                        showTopAppBar = appState.showTopAppBar,
                        isWideScreen = isWideScreen,
                        scrollBehavior = topAppBarScrollBehavior,
                        color = MiuixTheme.colorScheme.surface,
                        navigationIcon = {
                            BackNavigationIcon(
                                onClick = { if (navigator.current() == route) navigator.pop() },
                            )
                        },
                    )
                }
            },
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "detail_hero") {
                    val containerModifier = if (item.isContainerTransform) {
                        Modifier.sharedBounds(
                            sharedContentState = rememberSharedContentState(SharedDemoKey(route.origin, item.id, "container")),
                            enter = NavSharedDefaults.FadeThroughEnter,
                            exit = NavSharedDefaults.FadeThroughExit,
                            clipInOverlayDuringTransition = OverlayClip(cardShape),
                            containerColor = surfaceColor,
                        )
                    } else {
                        Modifier
                    }

                    Card(
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .fillMaxWidth()
                            .then(containerModifier),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .sharedElement(
                                        sharedContentState = rememberSharedContentState(SharedDemoKey(route.origin, item.id, "media")),
                                        boundsTransform = badgeTransform,
                                        zIndexInOverlay = 1f,
                                        clipInOverlayDuringTransition = OverlayClip(bannerShape),
                                    )
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(bannerShape)
                                    .background(item.accent),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "#${item.id}",
                                    color = Color.White,
                                    style = MiuixTheme.textStyles.title1,
                                )
                            }
                            Text(
                                text = item.title,
                                style = MiuixTheme.textStyles.title2,
                                color = MiuixTheme.colorScheme.onSurface,
                                modifier = Modifier.sharedBounds(
                                    sharedContentState = rememberSharedContentState(SharedDemoKey(route.origin, item.id, "title")),
                                    zIndexInOverlay = 1f,
                                ),
                            )
                            Text(
                                text = item.subtitle,
                                style = MiuixTheme.textStyles.body1,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier.sharedBounds(
                                    sharedContentState = rememberSharedContentState(SharedDemoKey(route.origin, item.id, "subtitle")),
                                    zIndexInOverlay = 1f,
                                ),
                            )
                            Text(
                                text = item.description,
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                }
                item(key = "detail_notes") {
                    Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                        BasicComponent(
                            title = "Predictive back & swipe back",
                            summary = "Swipe back or trigger system predictive back to scrub the shared " +
                                "elements 1:1 with the finger and release with spring velocity continuity.",
                        )
                    }
                }
            }
        }
    }
}
