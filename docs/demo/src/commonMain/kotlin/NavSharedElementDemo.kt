// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.navBackStackOf
import top.yukonga.miuix.kmp.nav.shared.LocalNavSharedTransitionScope
import top.yukonga.miuix.kmp.nav.shared.NavSharedDefaults
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import top.yukonga.miuix.kmp.theme.MiuixTheme

private data object SharedDemoHome : NavKey

private data class SharedDemoDetail(val id: Int) : NavKey

private data class DemoSharedItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val color: Color,
    val containerTransform: Boolean,
)

private val DemoSharedItems = listOf(
    DemoSharedItem(1, "Hero transition", "sharedElement + sharedBounds", Color(0xFF3B82F6), false),
    DemoSharedItem(2, "Container transform", "Card sharedBounds + nested media", Color(0xFF10B981), true),
)

@Composable
fun NavSharedElementDemo() {
    val stack = remember { navBackStackOf(SharedDemoHome) }
    NavDisplay(
        backStack = stack,
        modifier = Modifier.fillMaxSize(),
        transition = NavTransitions.Fade,
    ) {
        entry<SharedDemoHome> {
            val sharedScope = LocalNavSharedTransitionScope.current
            val navScope = LocalNavTransitionScope.current
            val surfaceColor = MiuixTheme.colorScheme.surfaceContainer
            val cardShape = RoundedCornerShape(CardDefaults.CornerRadius)
            Scaffold { padding ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BasicComponent(
                        title = "Shared element navigation",
                        summary = "Tap an item, then swipe right or press Back.",
                    )
                    with(sharedScope) {
                        DemoSharedItems.forEach { item ->
                            val destination = SharedDemoDetail(item.id)
                            val cardMod = if (item.containerTransform) {
                                Modifier.sharedBounds(
                                    sharedContentState = rememberSharedContentState("card-${item.id}"),
                                    navTransitionScope = navScope,
                                    enter = NavSharedDefaults.FadeThroughEnter,
                                    exit = NavSharedDefaults.FadeThroughExit,
                                    clipInOverlayDuringTransition = OverlayClip(cardShape),
                                    containerColor = surfaceColor,
                                )
                            } else {
                                Modifier
                            }
                            Card(modifier = Modifier.fillMaxWidth().then(cardMod)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { if (destination !in stack) stack.add(destination) }
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .sharedElement(
                                                sharedContentState = rememberSharedContentState("media-${item.id}"),
                                                navTransitionScope = navScope,
                                                zIndexInOverlay = 1f,
                                                clipInOverlayDuringTransition = OverlayClip(CircleShape),
                                            )
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(item.color),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("#${item.id}", color = Color.White)
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = item.title,
                                            style = MiuixTheme.textStyles.headline1,
                                            modifier = Modifier.sharedBounds(
                                                sharedContentState = rememberSharedContentState("title-${item.id}"),
                                                navTransitionScope = navScope,
                                                zIndexInOverlay = 1f,
                                            ),
                                        )
                                        Text(
                                            text = item.subtitle,
                                            style = MiuixTheme.textStyles.body2,
                                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        entry<SharedDemoDetail>(swipeDismiss = NavSwipeDirection.LeftToRight) { route ->
            val sharedScope = LocalNavSharedTransitionScope.current
            val navScope = LocalNavTransitionScope.current
            val item = DemoSharedItems.first { it.id == route.id }
            val surfaceColor = MiuixTheme.colorScheme.surfaceContainer
            val cardShape = RoundedCornerShape(CardDefaults.CornerRadius)
            val bannerShape = RoundedCornerShape(18.dp)
            with(sharedScope) {
                Scaffold { padding ->
                    Column(
                        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(modifier = Modifier.renderInSharedTransitionScopeOverlay(zIndexInOverlay = 2f)) {
                            TextButton(
                                text = "Back",
                                onClick = { if (stack.lastOrNull() == route) stack.removeLastOrNull() },
                            )
                        }
                        val cardMod = if (item.containerTransform) {
                            Modifier.sharedBounds(
                                sharedContentState = rememberSharedContentState("card-${item.id}"),
                                navTransitionScope = navScope,
                                enter = NavSharedDefaults.FadeThroughEnter,
                                exit = NavSharedDefaults.FadeThroughExit,
                                clipInOverlayDuringTransition = OverlayClip(cardShape),
                                containerColor = surfaceColor,
                            )
                        } else {
                            Modifier
                        }
                        Card(modifier = Modifier.fillMaxWidth().then(cardMod)) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .sharedElement(
                                            sharedContentState = rememberSharedContentState("media-${item.id}"),
                                            navTransitionScope = navScope,
                                            zIndexInOverlay = 1f,
                                            clipInOverlayDuringTransition = OverlayClip(bannerShape),
                                        )
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 7f)
                                        .clip(bannerShape)
                                        .background(item.color),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("#${item.id}", color = Color.White, style = MiuixTheme.textStyles.title2)
                                }
                                Text(
                                    text = item.title,
                                    style = MiuixTheme.textStyles.title3,
                                    modifier = Modifier.sharedBounds(
                                        sharedContentState = rememberSharedContentState("title-${item.id}"),
                                        navTransitionScope = navScope,
                                        zIndexInOverlay = 1f,
                                    ),
                                )
                                Text(
                                    text = item.subtitle,
                                    style = MiuixTheme.textStyles.body2,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
