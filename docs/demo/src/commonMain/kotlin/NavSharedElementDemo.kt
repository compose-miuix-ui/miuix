// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.navBackStackOf
import top.yukonga.miuix.kmp.nav.shared.NavSharedDefaults
import top.yukonga.miuix.kmp.nav.shared.navSharedElement
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import top.yukonga.miuix.kmp.nav.transition.RedirectNavExpansionReturn
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource
import top.yukonga.miuix.kmp.theme.MiuixTheme

private data object SharedDemoHome : NavKey

private data class SharedDemoDetail(val id: Int) : NavKey

private data class DemoSharedItem(
    val id: Int,
    val badge: String,
    val title: String,
    val subtitle: String,
    val color: Color,
    val useCircleSource: Boolean,
)

private val DemoSharedItems = listOf(
    DemoSharedItem(
        id = 1,
        badge = "01",
        title = "Surface",
        subtitle = "Expansion + cutout",
        color = Color(0xFF3B82F6),
        useCircleSource = false,
    ),
    DemoSharedItem(
        id = 2,
        badge = "02",
        title = "Squircle",
        subtitle = "Circle morph + redirect",
        color = Color(0xFF10B981),
        useCircleSource = true,
    ),
)

@Composable
fun NavSharedElementDemo() {
    val stack = remember { navBackStackOf(SharedDemoHome) }
    val surfaceColor = MiuixTheme.colorScheme.surface
    val cardColor = MiuixTheme.colorScheme.surfaceContainer
    NavDisplay(
        backStack = stack,
        modifier = Modifier.fillMaxSize(),
        transition = NavTransitions.expansion(containerColor = surfaceColor),
    ) {
        entry<SharedDemoHome> {
            val coverShape = RoundedCornerShape(12.dp)
            Scaffold { padding ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BasicComponent(
                        title = "Shared elements with Expansion",
                        summary = "Tap a card, switch items in detail, then swipe right or press Back.",
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DemoSharedItems.forEach { item ->
                            val destination = SharedDemoDetail(item.id)
                            val heroShape = if (item.useCircleSource) CircleShape else coverShape
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .navTransitionSource(
                                        route = destination,
                                        cornerRadius = CardDefaults.CornerRadius,
                                        containerColor = cardColor,
                                        sourceKey = "demo-${item.id}",
                                    ),
                                onClick = { if (stack.lastOrNull() == SharedDemoHome) stack.add(destination) },
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().height(92.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .then(
                                                    if (item.useCircleSource) Modifier.size(76.dp) else Modifier.fillMaxSize(),
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(heroShape)
                                                    .navSharedElement(
                                                        key = "media-${item.id}",
                                                        zIndexInOverlay = 1f,
                                                        clipInOverlayDuringTransition = NavSharedDefaults.overlayClip(heroShape),
                                                    )
                                                    .background(item.color),
                                            )
                                            Text(
                                                text = item.badge,
                                                color = Color.White,
                                                style = MiuixTheme.textStyles.title3,
                                                modifier = Modifier.navSharedElement(
                                                    key = "badge-${item.id}",
                                                    contentScale = ContentScale.Fit,
                                                    alignment = Alignment.Center,
                                                    zIndexInOverlay = 1.5f,
                                                ),
                                            )
                                        }
                                    }
                                    Text(
                                        text = item.title,
                                        style = MiuixTheme.textStyles.headline1,
                                        maxLines = 1,
                                        modifier = Modifier.navSharedElement(
                                            key = "title-${item.id}",
                                            contentScale = ContentScale.Fit,
                                            alignment = Alignment.CenterStart,
                                            zIndexInOverlay = 1.5f,
                                        ),
                                    )
                                    Text(
                                        text = item.subtitle,
                                        style = MiuixTheme.textStyles.body2,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        entry<SharedDemoDetail>(swipeDismiss = NavSwipeDirection.LeftToRight) { route ->
            var activeId by remember(route) { mutableIntStateOf(route.id) }
            val activeIndex = DemoSharedItems.indexOfFirst { it.id == activeId }.coerceAtLeast(0)
            val item = DemoSharedItems[activeIndex]
            val bannerShape = RoundedCornerShape(18.dp)
            RedirectNavExpansionReturn(sourceKey = "demo-${item.id}")
            Scaffold { padding ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            text = "Back",
                            onClick = { if (stack.lastOrNull() == route) stack.removeLastOrNull() },
                        )
                        TextButton(
                            text = "Switch item",
                            onClick = {
                                val next = (activeIndex + 1) % DemoSharedItems.size
                                activeId = DemoSharedItems[next].id
                            },
                        )
                    }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 7f),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(bannerShape)
                                        .navSharedElement(
                                            key = "media-${item.id}",
                                            zIndexInOverlay = 1f,
                                            clipInOverlayDuringTransition = NavSharedDefaults.overlayClip(bannerShape),
                                        )
                                        .background(item.color),
                                )
                                Text(
                                    text = item.badge,
                                    color = Color.White,
                                    style = MiuixTheme.textStyles.title2,
                                    modifier = Modifier.navSharedElement(
                                        key = "badge-${item.id}",
                                        contentScale = ContentScale.Fit,
                                        alignment = Alignment.Center,
                                        zIndexInOverlay = 1.5f,
                                    ),
                                )
                            }
                            Text(
                                text = item.title,
                                style = MiuixTheme.textStyles.title3,
                                modifier = Modifier.navSharedElement(
                                    key = "title-${item.id}",
                                    contentScale = ContentScale.Fit,
                                    alignment = Alignment.CenterStart,
                                    zIndexInOverlay = 1.5f,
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
