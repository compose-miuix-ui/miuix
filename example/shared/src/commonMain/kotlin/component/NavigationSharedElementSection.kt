// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package component

import LocalNavigator
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import navigation.Route
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope
import top.yukonga.miuix.kmp.nav.shared.NavSharedDefaults
import top.yukonga.miuix.kmp.nav.shared.NavSharedEnterTransition
import top.yukonga.miuix.kmp.nav.shared.NavSharedExitTransition
import top.yukonga.miuix.kmp.nav.shared.NavSharedTransitionScope
import top.yukonga.miuix.kmp.nav.shared.navSharedBounds
import top.yukonga.miuix.kmp.nav.shared.navSharedElement
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource
import top.yukonga.miuix.kmp.theme.MiuixTheme

internal data class SharedGalleryItem(
    val id: Int,
    val badge: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val accent: Color,
    val useCircleSource: Boolean,
)

internal val SharedGalleryItems = listOf(
    SharedGalleryItem(
        id = 1,
        badge = "01",
        title = "Surface",
        subtitle = "Expansion + cover cutout",
        description = "Expands the Miuix card container while cutting out the shared cover so the " +
            "card and media animate together on the same continuous depth without doubling.",
        accent = Color(0xFF3B82F6),
        useCircleSource = false,
    ),
    SharedGalleryItem(
        id = 2,
        badge = "02",
        title = "Squircle",
        subtitle = "Circle morph + cutout",
        description = "Circular source morphs cleanly into a rounded detail banner while the outer " +
            "Miuix page expands from the card silhouette.",
        accent = Color(0xFF10B981),
        useCircleSource = true,
    ),
    SharedGalleryItem(
        id = 3,
        badge = "03",
        title = "Redirect",
        subtitle = "Switch item on return",
        description = "Switch items inside the detail page and swipe back to watch both the " +
            "expanding Miuix container and the shared cover redirect cleanly to the active card.",
        accent = Color(0xFFF59E0B),
        useCircleSource = false,
    ),
    SharedGalleryItem(
        id = 4,
        badge = "04",
        title = "Depth",
        subtitle = "Retained across deep stack",
        description = "Push deeper routes from inside this detail page; the origin anchor and shared " +
            "snapshot remain warm across depth culling and reconnect automatically on return.",
        accent = Color(0xFFEC4899),
        useCircleSource = true,
    ),
)

internal data class SharedDemoKey(
    val origin: String,
    val id: Int,
    val part: String,
)

internal const val REFLOW_DEMO_ID = 100
internal val REFLOW_ACCENT = Color(0xFF8B5CF6)
internal val REFLOW_CONTAINER_ENTER = NavSharedEnterTransition.fadeIn(startProgress = 1f, endProgress = 1f)
internal val REFLOW_CONTAINER_EXIT = NavSharedExitTransition.fadeOut(startProgress = 0f, endProgress = 0f)
internal val REFLOW_TEXT_EXIT = NavSharedExitTransition.fadeOut(startProgress = 0f, endProgress = 0f)
internal const val REFLOW_PARAGRAPH =
    "Drag back slowly to watch this paragraph wrap live as the container width changes from " +
        "56% to 100% without scaling the font, while adjacent sibling cards stay completely stationary."

fun LazyListScope.navigationSharedElementSection(originRoute: Route) {
    val origin = originRoute.toString()
    item(key = "nav_shared_elements") {
        val navigator = LocalNavigator.current
        val navScope = LocalNavTransitionScope.current
        val cardColor = MiuixTheme.colorScheme.surfaceContainer
        val cardShape = RoundedCornerShape(CardDefaults.CornerRadius)
        Column {
            SmallTitle(text = "Shared elements (Miuix expansion)")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SharedGalleryItems.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowItems.forEach { item ->
                            val destination = Route.SharedElementDetail(origin = origin, id = item.id)
                            SharedGalleryCard(
                                origin = origin,
                                item = item,
                                destination = destination,
                                cardColor = cardColor,
                                onClick = {
                                    if (navigator.current() == originRoute && navScope.relativeDepth > -0.35f) {
                                        navigator.push(destination)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            SmallTitle(text = "Shared bounds (Miuix slide & live reflow)")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val reflowDestination = Route.SharedBoundsDetail(origin = origin, id = REFLOW_DEMO_ID)
                Card(
                    modifier = Modifier
                        .weight(1.28f)
                        .fillMaxHeight()
                        .navSharedBounds(
                            key = SharedDemoKey(origin, REFLOW_DEMO_ID, "container"),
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
                    onClick = {
                        if (navigator.current() == originRoute && navScope.relativeDepth > -0.35f) {
                            navigator.push(reflowDestination)
                        }
                    },
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .navSharedElement(
                                    key = SharedDemoKey(origin, REFLOW_DEMO_ID, "badge-bg"),
                                    zIndexInOverlay = 1f,
                                    clipInOverlayDuringTransition = NavSharedDefaults.overlayClip(CircleShape),
                                )
                                .background(REFLOW_ACCENT),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "#4",
                                color = Color.White,
                                style = MiuixTheme.textStyles.headline2,
                                modifier = Modifier.navSharedElement(
                                    key = SharedDemoKey(origin, REFLOW_DEMO_ID, "badge-text"),
                                    contentScale = ContentScale.Fit,
                                    alignment = Alignment.Center,
                                    zIndexInOverlay = 2f,
                                ),
                            )
                        }
                        Text(
                            text = "Live reflow",
                            style = MiuixTheme.textStyles.headline1,
                            color = MiuixTheme.colorScheme.onSurface,
                            maxLines = 1,
                            modifier = Modifier.navSharedElement(
                                key = SharedDemoKey(origin, REFLOW_DEMO_ID, "title"),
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
                                    key = SharedDemoKey(origin, REFLOW_DEMO_ID, "paragraph"),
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
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Fixed sibling",
                            style = MiuixTheme.textStyles.headline1,
                            color = MiuixTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Stays locked in place while #4 remeasures live from 56% to 100% width.",
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SharedGalleryCard(
    origin: String,
    item: SharedGalleryItem,
    destination: Route.SharedElementDetail,
    cardColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val coverShape = RoundedCornerShape(12.dp)
    val heroShape = if (item.useCircleSource) CircleShape else coverShape

    Card(
        modifier = modifier.navTransitionSource(
            route = destination,
            cornerRadius = CardDefaults.CornerRadius,
            containerColor = cardColor,
            sourceKey = "gallery-${item.id}",
        ),
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp),
                contentAlignment = Alignment.Center,
            ) {
                val heroSizeModifier = if (item.useCircleSource) {
                    Modifier.size(84.dp)
                } else {
                    Modifier.fillMaxSize()
                }
                Box(
                    modifier = Modifier
                        .then(heroSizeModifier)
                        .clip(heroShape)
                        .navSharedElement(
                            key = SharedDemoKey(origin, item.id, "cover"),
                            zIndexInOverlay = 1f,
                            clipInOverlayDuringTransition = NavSharedDefaults.overlayClip(heroShape),
                        )
                        .background(item.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = item.badge,
                        color = Color.White,
                        style = MiuixTheme.textStyles.title2,
                        modifier = Modifier.navSharedElement(
                            key = SharedDemoKey(origin, item.id, "badge"),
                            contentScale = ContentScale.Fit,
                            alignment = Alignment.Center,
                            zIndexInOverlay = 2f,
                        ),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.title,
                    style = MiuixTheme.textStyles.headline1,
                    color = MiuixTheme.colorScheme.onSurface,
                    maxLines = 1,
                    modifier = Modifier.navSharedElement(
                        key = SharedDemoKey(origin, item.id, "title"),
                        contentScale = ContentScale.Fit,
                        alignment = Alignment.CenterStart,
                        zIndexInOverlay = 2f,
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

internal fun Modifier.unboundedHeightForReflow(): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(
        Constraints(
            minWidth = constraints.minWidth,
            maxWidth = constraints.maxWidth,
            minHeight = 0,
            maxHeight = Constraints.Infinity,
        ),
    )
    layout(placeable.width, placeable.height) {
        placeable.place(0, 0)
    }
}
