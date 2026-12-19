// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalScrollBarApi::class)

package sharedtransition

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import component.BackNavigationIcon
import kotlinx.coroutines.launch
import navigation.Route
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.sharedtransition.SharedAnimatedContent
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsResizeMode
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsTransform
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedElementScaleMode
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec
import top.yukonga.miuix.kmp.sharedtransition.rememberSharedAnimatedContentState
import top.yukonga.miuix.kmp.sharedtransition.sharedBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedClipBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedElement
import top.yukonga.miuix.kmp.theme.MiuixTheme
import utils.AdaptiveTopAppBar
import utils.BlurredBar
import utils.isNativeBackdropBlurSupported
import utils.pageContentPadding
import utils.pageScrollModifiers
import utils.rememberBlurBackdrop
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class GeometryScenarioKind {
    HeroAndText,
    ContainerTransform,
    CurvedArc,
}

@Immutable
private data class GeometryScenarioItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val description: String,
    val accent: Color,
    val kind: GeometryScenarioKind,
)

private val GeometryScenarioItems = listOf(
    GeometryScenarioItem(
        id = 1,
        title = "Hero image & text",
        subtitle = "sharedElement + sharedBounds",
        description = "The circular badge morphs into a wide 16:9 banner via sharedElement " +
            "while the title and subtitle independently animate via sharedBounds.",
        accent = Color(0xFF3B82F6),
        kind = GeometryScenarioKind.HeroAndText,
    ),
    GeometryScenarioItem(
        id = 2,
        title = "Container transform",
        subtitle = "scaleToBounds + staggered fade",
        description = "Expands the list card boundary into the detail card with zero remeasurement " +
            "and staggered fade-through blending while nested badge, title, and subtitle fly above " +
            "it automatically at the same default zIndex.",
        accent = Color(0xFFF59E0B),
        kind = GeometryScenarioKind.ContainerTransform,
    ),
    GeometryScenarioItem(
        id = 3,
        title = "Curved arc motion",
        subtitle = "arcBias trajectory + 1:1 predictive back",
        description = "Uses a pronounced arcBias center-lead trajectory for the hero badge while " +
            "keeping 1:1 finger tracking and velocity continuity during predictive back.",
        accent = Color(0xFF10B981),
        kind = GeometryScenarioKind.CurvedArc,
    ),
)

@Immutable
private data class GeometryScenarioKey(
    val id: Int,
    val part: String,
)

private val GeometryTextBoundsSpec = SharedBoundsSpec(
    resizeMode = SharedBoundsResizeMode.scaleToBounds(
        contentScale = ContentScale.FillWidth,
        alignment = Alignment.CenterStart,
    ),
    contentTransition = SharedContentTransition.fade(
        exitStart = 0f,
        exitEnd = 0.4f,
        enterStart = 0.2f,
        enterEnd = 0.9f,
    ),
)

private val GeometryCurvedTextBoundsSpec = GeometryTextBoundsSpec.copy(
    boundsTransform = SharedBoundsTransform(arcBias = 0.75f),
)

private val GeometryDefaultMediaSpec = SharedElementSpec(
    scaleMode = SharedElementScaleMode.Crop,
)

private val GeometryCurvedMediaSpec = SharedElementSpec(
    scaleMode = SharedElementScaleMode.Crop,
    boundsTransform = SharedBoundsTransform(arcBias = 0.85f),
)

private val GeometryBadgeLabelBoundsSpec = SharedBoundsSpec(
    resizeMode = SharedBoundsResizeMode.scaleToBounds(
        contentScale = ContentScale.Fit,
        alignment = Alignment.Center,
    ),
    contentTransition = SharedContentTransition.fade(
        exitStart = 0f,
        exitEnd = 0.4f,
        enterStart = 0.2f,
        enterEnd = 0.9f,
    ),
)

private val GeometryCurvedBadgeLabelBoundsSpec = GeometryBadgeLabelBoundsSpec.copy(
    boundsTransform = GeometryCurvedMediaSpec.boundsTransform,
)

private val DemoStarShape: Shape = GenericShape { size, _ ->
    repeat(10) { i ->
        val angle = -PI / 2.0 + i * PI / 5.0
        val radius = if (i % 2 == 0) 0.5f else 0.25f
        val x = size.width * (0.5f + radius * cos(angle).toFloat())
        val y = size.height * (0.5f + radius * sin(angle).toFloat())
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private val DemoRoundedStarShape: Shape = GenericShape { size, _ ->
    val pts = List(10) { i ->
        val angle = -PI / 2.0 + i * PI / 5.0
        val radius = if (i % 2 == 0) 0.5f else 0.25f
        Offset(
            x = size.width * (0.5f + radius * cos(angle).toFloat()),
            y = size.height * (0.5f + radius * sin(angle).toFloat()),
        )
    }
    for (i in pts.indices) {
        val prev = pts[(i + pts.size - 1) % pts.size]
        val curr = pts[i]
        val next = pts[(i + 1) % pts.size]
        val pIn = curr + (prev - curr) * 0.22f
        val pOut = curr + (next - curr) * 0.22f
        if (i == 0) moveTo(pIn.x, pIn.y) else lineTo(pIn.x, pIn.y)
        quadraticTo(curr.x, curr.y, pOut.x, pOut.y)
    }
    close()
}

private val DemoShapeMorphOptions = listOf(
    "Star" to DemoStarShape,
    "Curved Star" to DemoRoundedStarShape,
    "Cut Corner" to CutCornerShape(18.dp),
)

/**
 * Category 1: Geometry & Morph — Hero+Text, ContainerTransform, arcBias, staggered
 * `SharedBoundsTransform`, single-contour custom Shape morphing, and asymmetric corner radii.
 */
@Composable
fun SharedGeometryMorphPage(padding: PaddingValues) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val navigator = LocalNavigator.current
    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val contentUnderTopBar by remember(listState, scrollBehavior) {
        derivedStateOf {
            listState.canScrollBackward || scrollBehavior.state.overscrollOffset < -1f
        }
    }
    val occlusionMode = sharedTopBarOcclusionMode
    val useNativeBackdropBar = isNativeBackdropBlurSupported() && appState.enableBlur

    Scaffold(
        topBar = {
            SharedDemoTopBar(
                title = "1. Geometry & Morph",
                showTopAppBar = appState.showTopAppBar,
                isWideScreen = isWideScreen,
                scrollBehavior = scrollBehavior,
                backdrop = backdrop,
                blurActive = blurActive,
                barColor = barColor,
                useNativeBackdropBlur = useNativeBackdropBar,
                occlusionMode = occlusionMode,
                isContentScrolled = contentUnderTopBar,
                navigationIcon = {
                    BackNavigationIcon(onClick = { navigator.pop() })
                },
            )
        },
    ) { innerPadding ->
        val contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 24.dp)
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            LazyColumn(
                state = listState,
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .sharedClipBounds(
                        clipPadding = innerPadding,
                        enabled = occlusionMode == TopBarOcclusionMode.Clip,
                    )
                    .pageScrollModifiers(
                        appState.enableScrollEndHaptic,
                        appState.showTopAppBar,
                        scrollBehavior,
                    ),
            ) {
                item(key = "geo-base-title") {
                    SmallTitle(text = "Hero, ContainerTransform & Curved Arc")
                }
                item(key = "geo-base-cards") {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            GeometryScenarioCard(
                                item = GeometryScenarioItems[0],
                                onClick = { navigator.push(Route.SharedGeometryDetail(GeometryScenarioItems[0].id)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(198.dp),
                            )
                            GeometryScenarioCard(
                                item = GeometryScenarioItems[1],
                                onClick = { navigator.push(Route.SharedGeometryDetail(GeometryScenarioItems[1].id)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(198.dp),
                            )
                        }
                        GeometryScenarioCard(
                            item = GeometryScenarioItems[2],
                            onClick = { navigator.push(Route.SharedGeometryDetail(GeometryScenarioItems[2].id)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(164.dp),
                        )
                    }
                }
                item(key = "geo-stagger") {
                    StaggeredBoundsTransformSection()
                }
                item(key = "geo-shape-morph") {
                    ShapeMorphSection()
                }
                item(key = "geo-asymmetric-corners") {
                    AsymmetricCornersSection()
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

@Composable
private fun GeometryScenarioCard(
    item: GeometryScenarioItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val surfaceColor = MiuixTheme.colorScheme.surfaceContainer
    val isCurved = item.kind == GeometryScenarioKind.CurvedArc
    val mediaSpec = if (isCurved) GeometryCurvedMediaSpec else GeometryDefaultMediaSpec
    val labelSpec = if (isCurved) GeometryCurvedBadgeLabelBoundsSpec else GeometryBadgeLabelBoundsSpec
    val textSpec = if (isCurved) GeometryCurvedTextBoundsSpec else GeometryTextBoundsSpec
    val containerModifier = if (item.kind == GeometryScenarioKind.ContainerTransform) {
        Modifier.sharedBounds(
            key = GeometryScenarioKey(item.id, "container"),
            containerColor = surfaceColor,
            shape = RoundedCornerShape(CardDefaults.CornerRadius),
            spec = SharedBoundsSpec.ContainerTransform,
        )
    } else {
        Modifier
    }

    Card(modifier = modifier.then(containerModifier)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = onClick)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .sharedElement(
                        key = GeometryScenarioKey(item.id, "media"),
                        shape = CircleShape,
                        spec = mediaSpec,
                    )
                    .background(item.accent),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "#${item.id}",
                    color = Color.White,
                    style = MiuixTheme.textStyles.title4,
                    modifier = Modifier.sharedBounds(
                        key = GeometryScenarioKey(item.id, "badge-label"),
                        spec = labelSpec,
                    ),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = item.title,
                    style = MiuixTheme.textStyles.headline1,
                    color = MiuixTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.sharedBounds(
                        key = GeometryScenarioKey(item.id, "title"),
                        spec = textSpec,
                    ),
                )
                Text(
                    text = item.subtitle,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.sharedBounds(
                        key = GeometryScenarioKey(item.id, "subtitle"),
                        spec = textSpec,
                    ),
                )
            }
        }
    }
}

/** Detail page for Hero+Text, ContainerTransform, and Curved Arc scenarios. */
@Composable
fun SharedGeometryDetailPage(
    scenarioId: Int,
    padding: PaddingValues,
) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val navigator = LocalNavigator.current
    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val contentUnderTopBar by remember(listState, scrollBehavior) {
        derivedStateOf {
            listState.canScrollBackward || scrollBehavior.state.overscrollOffset < -1f
        }
    }
    val item = GeometryScenarioItems.firstOrNull { it.id == scenarioId } ?: GeometryScenarioItems.first()
    val isCurved = item.kind == GeometryScenarioKind.CurvedArc
    val mediaSpec = if (isCurved) GeometryCurvedMediaSpec else GeometryDefaultMediaSpec
    val labelSpec = if (isCurved) GeometryCurvedBadgeLabelBoundsSpec else GeometryBadgeLabelBoundsSpec
    val textSpec = if (isCurved) GeometryCurvedTextBoundsSpec else GeometryTextBoundsSpec
    val bannerShape = RoundedCornerShape(20.dp)
    val surfaceColor = MiuixTheme.colorScheme.surfaceContainer
    val occlusionMode = sharedTopBarOcclusionMode
    val useNativeBackdropBar = isNativeBackdropBlurSupported() && appState.enableBlur

    Scaffold(
        topBar = {
            SharedDemoTopBar(
                title = item.title,
                showTopAppBar = appState.showTopAppBar,
                isWideScreen = isWideScreen,
                scrollBehavior = scrollBehavior,
                backdrop = backdrop,
                blurActive = blurActive,
                barColor = barColor,
                useNativeBackdropBlur = useNativeBackdropBar,
                occlusionMode = occlusionMode,
                isContentScrolled = contentUnderTopBar,
                navigationIcon = {
                    BackNavigationIcon(onClick = { navigator.pop() })
                },
            )
        },
    ) { innerPadding ->
        val contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 24.dp)
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            LazyColumn(
                state = listState,
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .sharedClipBounds(
                        clipPadding = innerPadding,
                        enabled = occlusionMode == TopBarOcclusionMode.Clip,
                    )
                    .pageScrollModifiers(
                        appState.enableScrollEndHaptic,
                        appState.showTopAppBar,
                        scrollBehavior,
                    ),
            ) {
                item(key = "geo-detail-hero") {
                    val containerModifier = if (item.kind == GeometryScenarioKind.ContainerTransform) {
                        Modifier.sharedBounds(
                            key = GeometryScenarioKey(item.id, "container"),
                            containerColor = surfaceColor,
                            shape = RoundedCornerShape(CardDefaults.CornerRadius),
                            spec = SharedBoundsSpec.ContainerTransform,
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
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(bannerShape)
                                    .sharedElement(
                                        key = GeometryScenarioKey(item.id, "media"),
                                        shape = bannerShape,
                                        spec = mediaSpec,
                                    )
                                    .background(item.accent),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "#${item.id}",
                                    color = Color.White,
                                    style = MiuixTheme.textStyles.title1,
                                    modifier = Modifier.sharedBounds(
                                        key = GeometryScenarioKey(item.id, "badge-label"),
                                        spec = labelSpec,
                                    ),
                                )
                            }
                            Text(
                                text = item.title,
                                style = MiuixTheme.textStyles.title2,
                                color = MiuixTheme.colorScheme.onSurface,
                                modifier = Modifier.sharedBounds(
                                    key = GeometryScenarioKey(item.id, "title"),
                                    spec = textSpec,
                                ),
                            )
                            Text(
                                text = item.subtitle,
                                style = MiuixTheme.textStyles.body1,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier.sharedBounds(
                                    key = GeometryScenarioKey(item.id, "subtitle"),
                                    spec = textSpec,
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
                item(key = "geo-detail-note") {
                    Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                        BasicComponent(
                            title = "Predictive back & swipe back",
                            summary = "Swipe back slowly to scrub the shared geometry 1:1 and verify spring velocity continuity.",
                        )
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

@Composable
private fun StaggeredBoundsTransformSection() {
    val navigator = LocalNavigator.current
    val item = SharedTransitionDemoItems[0]

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "Staggered SharedBoundsTransform Sub-Ranges")
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navigator.push(Route.SharedStaggerDetail(item.id)) }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DemoCoverArtwork(
                    item = item,
                    cornerRadius = 12.dp,
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .sharedElement(
                            key = "st-stagger-cover-${item.id}",
                            shape = RoundedCornerShape(12.dp),
                            spec = CoverStaggerSpec,
                        ),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DemoTagPill(
                        text = item.title,
                        containerColor = MiuixTheme.colorScheme.surface,
                        contentColor = MiuixTheme.colorScheme.onSurface,
                        modifier = Modifier.sharedBounds(
                            key = "st-stagger-title-${item.id}",
                            shape = RoundedCornerShape(8.dp),
                            containerColor = MiuixTheme.colorScheme.surface,
                            spec = TitleStaggerSpec,
                        ),
                    )
                    DemoTagPill(
                        text = "Cover 0..0.85 · Title 0.12..0.96 · Tag 0.24..1.00",
                        containerColor = MiuixTheme.colorScheme.secondaryContainer,
                        contentColor = MiuixTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.sharedBounds(
                            key = "st-stagger-tag-${item.id}",
                            shape = RoundedCornerShape(8.dp),
                            containerColor = MiuixTheme.colorScheme.secondaryContainer,
                            spec = TagStaggerSpec,
                        ),
                    )
                }
            }
        }
    }
}

/** Detail page for staggered `SharedBoundsTransform` ranges. */
@Composable
fun SharedStaggerDetailPage(
    index: Int,
    padding: PaddingValues,
) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val navigator = LocalNavigator.current
    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val item = SharedTransitionDemoItems[index.coerceIn(0, SharedTransitionDemoItems.lastIndex)]

    Scaffold(
        topBar = {
            BlurredBar(backdrop, blurActive) {
                AdaptiveTopAppBar(
                    title = "Staggered Detail",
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
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)
                    .sharedClipBounds(clipPadding = innerPadding)
                    .pageScrollModifiers(
                        appState.enableScrollEndHaptic,
                        appState.showTopAppBar,
                        scrollBehavior,
                    ),
            ) {
                item(key = "stagger-detail-hero") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        DemoCoverArtwork(
                            item = item,
                            cornerRadius = 24.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.45f)
                                .clip(RoundedCornerShape(24.dp))
                                .sharedElement(
                                    key = "st-stagger-cover-${item.id}",
                                    shape = RoundedCornerShape(24.dp),
                                    spec = CoverStaggerSpec,
                                ),
                        )
                        DemoTagPill(
                            text = item.title,
                            containerColor = MiuixTheme.colorScheme.surfaceContainer,
                            contentColor = MiuixTheme.colorScheme.onSurface,
                            modifier = Modifier.sharedBounds(
                                key = "st-stagger-title-${item.id}",
                                shape = RoundedCornerShape(12.dp),
                                containerColor = MiuixTheme.colorScheme.surfaceContainer,
                                spec = TitleStaggerSpec,
                            ),
                        )
                        DemoTagPill(
                            text = "Cover 0..0.85 · Title 0.12..0.96 · Tag 0.24..1.00",
                            containerColor = MiuixTheme.colorScheme.primaryVariant,
                            contentColor = MiuixTheme.colorScheme.onPrimaryVariant,
                            modifier = Modifier.sharedBounds(
                                key = "st-stagger-tag-${item.id}",
                                shape = RoundedCornerShape(12.dp),
                                containerColor = MiuixTheme.colorScheme.primaryVariant,
                                spec = TagStaggerSpec,
                            ),
                        )
                    }
                }
                item(key = "stagger-detail-card") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        BasicComponent(
                            title = "Per-element progress sub-ranges",
                            summary = "Cover leads (0.00..0.85), Title follows (0.12..0.96), and Tag settles last (0.24..1.00), all 1:1 reversible on swipe back.",
                        )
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

@Composable
private fun ShapeMorphSection() {
    val contentState = rememberSharedAnimatedContentState(initialState = false)
    val scope = rememberCoroutineScope()
    var shapeIndex by rememberSaveable { mutableIntStateOf(0) }
    val (shapeLabel, selectedShape) = DemoShapeMorphOptions[shapeIndex]
    val expandedProgress = contentState.progressFor(true)
    val accent = MiuixTheme.colorScheme.primary
    val expandedColor = MiuixTheme.colorScheme.primaryVariant

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "Shape Morph (Star / Curved / Cut <-> Rounded)")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DemoShapeMorphOptions.forEachIndexed { idx, (label, _) ->
                        val selected = idx == shapeIndex
                        Button(
                            onClick = { shapeIndex = idx },
                            colors = if (selected) ButtonDefaults.buttonColorsPrimary() else ButtonDefaults.buttonColors(),
                            insideMargin = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = label,
                                style = MiuixTheme.textStyles.footnote1,
                                color = if (selected) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onSecondaryVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                SharedAnimatedContent(
                    state = contentState,
                    isolateHost = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(164.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MiuixTheme.colorScheme.surface)
                        .clickable {
                            scope.launch { contentState.animateTo(expandedProgress <= 0.5f) }
                        },
                ) { expanded ->
                    if (!expanded) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(88.dp)
                                    .sharedBounds(
                                        key = "st-shape-morph",
                                        containerColor = accent,
                                        shape = selectedShape,
                                        spec = SharedBoundsSpec.ContainerTransform,
                                    )
                                    .clip(selectedShape)
                                    .background(accent),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Tap",
                                    style = MiuixTheme.textStyles.footnote1,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MiuixTheme.colorScheme.onPrimary,
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "$shapeLabel -> Rounded",
                                    style = MiuixTheme.textStyles.body1,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Scrub 1:1 to inspect concave kernel fill and 64-plane support morphing.",
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp)
                                .sharedBounds(
                                    key = "st-shape-morph",
                                    containerColor = expandedColor,
                                    shape = RoundedCornerShape(18.dp),
                                    spec = SharedBoundsSpec.ContainerTransform,
                                )
                                .clip(RoundedCornerShape(18.dp))
                                .background(expandedColor)
                                .padding(16.dp),
                        ) {
                            Column(
                                modifier = Modifier.align(Alignment.CenterStart),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "$shapeLabel Expanded",
                                    style = MiuixTheme.textStyles.headline2,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MiuixTheme.colorScheme.onPrimaryVariant,
                                )
                                Text(
                                    text = "Smoothly morphed from $shapeLabel into an 18.dp rounded card.",
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onPrimaryVariant.copy(alpha = 0.85f),
                                )
                            }
                        }
                    }
                }

                ScrubControlRow(
                    progress = expandedProgress,
                    toggleLabel = if (expandedProgress > 0.5f) "Compact" else "Expand",
                    onToggle = { scope.launch { contentState.animateTo(expandedProgress <= 0.5f) } },
                    onSeek = { value -> scope.launch { contentState.seekBetween(false, true, value) } },
                )
            }
        }
    }
}

/** Demonstrates independent per-corner interpolation for RoundedCornerShape and AbsoluteRoundedCornerShape. */
@Composable
private fun AsymmetricCornersSection() {
    val contentState = rememberSharedAnimatedContentState(initialState = false)
    val scope = rememberCoroutineScope()
    var useAbsolute by rememberSaveable { mutableStateOf(false) }
    val expandedProgress = contentState.progressFor(true)
    val startShape = remember(useAbsolute) {
        if (useAbsolute) {
            AbsoluteRoundedCornerShape(topLeft = 32.dp, topRight = 4.dp, bottomRight = 32.dp, bottomLeft = 4.dp)
        } else {
            RoundedCornerShape(topStart = 32.dp, topEnd = 4.dp, bottomEnd = 32.dp, bottomStart = 4.dp)
        }
    }
    val endShape = remember(useAbsolute) {
        if (useAbsolute) {
            AbsoluteRoundedCornerShape(topLeft = 4.dp, topRight = 28.dp, bottomRight = 4.dp, bottomLeft = 28.dp)
        } else {
            RoundedCornerShape(topStart = 4.dp, topEnd = 28.dp, bottomEnd = 4.dp, bottomStart = 28.dp)
        }
    }
    val startColor = Color(0xFF0EA5E9)
    val endColor = Color(0xFF8B5CF6)

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "Asymmetric Per-Corner Radii Interpolation")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (useAbsolute) {
                            "AbsoluteRoundedCornerShape preserves physical L/R corners in RTL."
                        } else {
                            "RoundedCornerShape mirrors start/end corners in RTL automatically."
                        },
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = { useAbsolute = !useAbsolute },
                        colors = if (useAbsolute) ButtonDefaults.buttonColorsPrimary() else ButtonDefaults.buttonColors(),
                        insideMargin = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = if (useAbsolute) "Absolute" else "Logical",
                            style = MiuixTheme.textStyles.footnote1,
                            color = if (useAbsolute) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onSecondaryVariant,
                        )
                    }
                }

                SharedAnimatedContent(
                    state = contentState,
                    isolateHost = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MiuixTheme.colorScheme.surface)
                        .clickable {
                            scope.launch { contentState.animateTo(expandedProgress <= 0.5f) }
                        },
                ) { expanded ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                    ) {
                        if (!expanded) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .size(width = 128.dp, height = 96.dp)
                                    .sharedBounds(
                                        key = "st-asym-corners",
                                        containerColor = startColor,
                                        shape = startShape,
                                        spec = SharedBoundsSpec.ContainerTransform,
                                    )
                                    .clip(startShape)
                                    .background(startColor)
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "32 / 4\n4 / 32",
                                    style = MiuixTheme.textStyles.footnote1,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .fillMaxWidth(0.76f)
                                    .height(116.dp)
                                    .sharedBounds(
                                        key = "st-asym-corners",
                                        containerColor = endColor,
                                        shape = endShape,
                                        spec = SharedBoundsSpec.ContainerTransform,
                                    )
                                    .clip(endShape)
                                    .background(endColor)
                                    .padding(14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "4 / 28  ↔  28 / 4 (per-corner radii)",
                                    style = MiuixTheme.textStyles.body2,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }

                ScrubControlRow(
                    progress = expandedProgress,
                    toggleLabel = if (expandedProgress > 0.5f) "Compact" else "Expand",
                    onToggle = { scope.launch { contentState.animateTo(expandedProgress <= 0.5f) } },
                    onSeek = { value -> scope.launch { contentState.seekBetween(false, true, value) } },
                )
            }
        }
    }
}
