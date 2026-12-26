// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalScrollBarApi::class)

package sharedtransition

import LocalAppState
import LocalIsWideScreen
import LocalNavigator
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedElementScaleMode
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec
import top.yukonga.miuix.kmp.sharedtransition.rememberSharedAnimatedContentState
import top.yukonga.miuix.kmp.sharedtransition.sharedBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedClipBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedElement
import top.yukonga.miuix.kmp.theme.MiuixTheme
import utils.isNativeBackdropBlurSupported
import utils.pageContentPadding
import utils.pageScrollModifiers
import utils.rememberBlurBackdrop

private val DemoContentScaleOptions: List<Pair<String, ContentScale>> = listOf(
    "FillWidth" to ContentScale.FillWidth,
    "FillHeight" to ContentScale.FillHeight,
    "Crop" to ContentScale.Crop,
    "Fit" to ContentScale.Fit,
    "None" to ContentScale.None,
)

private val DemoAlignmentOptions: List<Pair<String, Alignment>> = listOf(
    "TopStart" to Alignment.TopStart,
    "CenterStart" to Alignment.CenterStart,
    "Center" to Alignment.Center,
)

private val ScaleModeOptions: List<Pair<String, SharedElementScaleMode>> = listOf(
    "Crop" to SharedElementScaleMode.Crop,
    "Fit" to SharedElementScaleMode.Fit,
    "Warp" to SharedElementScaleMode.Warp,
)

private val SharedDemoTitleSpec = SharedBoundsSpec(
    resizeMode = SharedBoundsResizeMode.scaleToBounds(
        contentScale = ContentScale.FillWidth,
        alignment = Alignment.Center,
    ),
    contentTransition = SharedContentTransition.fade(
        exitStart = 0.25f,
        exitEnd = 1f,
        enterStart = 0f,
        enterEnd = 0.75f,
    ),
)

private val SharedDemoBodySpec = SharedBoundsSpec(
    resizeMode = SharedBoundsResizeMode.RemeasureToBounds,
    contentTransition = SharedContentTransition.fade(
        exitStart = 0.25f,
        exitEnd = 1f,
        enterStart = 0f,
        enterEnd = 0.75f,
    ),
)

/** Keeps the reflowing target visible across most of the flight so live text wrapping is clear. */
private val CrossPageLiveReflowBoundsSpec = SharedBoundsSpec(
    resizeMode = SharedBoundsResizeMode.RemeasureToBounds,
    contentTransition = SharedContentTransition.fade(
        exitStart = 0f,
        exitEnd = 0.3f,
        enterStart = 0.1f,
        enterEnd = 0.45f,
    ),
)

private const val LIVE_REFLOW_KEY = "st-resize-live-reflow-container"
private const val LIVE_REFLOW_MEDIA_KEY = "st-resize-live-reflow-media"
private const val LIVE_REFLOW_DESCRIPTION =
    "Drag back slowly to watch this paragraph wrap live as the container width changes from 50% " +
        "to 100% without scaling the font, while adjacent sibling cards stay completely stationary."

/**
 * Category 2: Resize & Scale — `scaleToBounds` ContentScale × Alignment matrix,
 * `SharedElementScaleMode` (`Crop` / `Fit` / `Warp`), in-page `SharedAnimatedContent` typography
 * comparison, and cross-page `RemeasureToBounds` live reflow.
 */
@Composable
fun SharedResizeScalePage(padding: PaddingValues) {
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
                title = "2. Resize & Scale",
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
                item(key = "resize-scale-mode") {
                    SharedElementScaleModeCompareSection()
                }
                item(key = "resize-scale-to-bounds") {
                    ScaleToBoundsMatrixSection()
                }
                item(key = "resize-text-bounds") {
                    SharedTextBoundsSection()
                }
                item(key = "resize-cross-page-reflow") {
                    CrossPageLiveReflowSection(
                        onOpenDetail = { navigator.push(Route.SharedLiveReflowDetail) },
                    )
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

/** Interactive 1:1 scrub comparison of `SharedElementScaleMode.Crop`, `Fit`, and `Warp`. */
@Composable
private fun SharedElementScaleModeCompareSection() {
    val contentState = rememberSharedAnimatedContentState(initialState = false)
    val scope = rememberCoroutineScope()
    val expandedProgress = contentState.progressFor(true)
    var modeIndex by rememberSaveable { mutableIntStateOf(2) }
    val (modeLabel, selectedMode) = ScaleModeOptions[modeIndex]
    val spec = remember(selectedMode) {
        SharedElementSpec(
            scaleMode = selectedMode,
            contentTransition = SharedContentTransition.crossfade(startFraction = 0.45f, endFraction = 0.85f),
        )
    }

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "SharedElementScaleMode (Crop vs Fit vs Warp)")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ScaleModeOptions.forEachIndexed { idx, (label, _) ->
                        val selected = idx == modeIndex
                        Button(
                            onClick = { modeIndex = idx },
                            colors = if (selected) ButtonDefaults.buttonColorsPrimary() else ButtonDefaults.buttonColors(),
                            insideMargin = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = label,
                                style = MiuixTheme.textStyles.footnote1,
                                color = if (selected) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onSecondaryVariant,
                            )
                        }
                    }
                }
                Text(
                    text = when (selectedMode) {
                        SharedElementScaleMode.Crop -> "Crop: uniformly fills destRect and crops vertical/horizontal overflow."
                        SharedElementScaleMode.Fit -> "Fit: keeps the entire source circle visible with letterbox gaps."
                        SharedElementScaleMode.Warp -> "Warp: radial UV warp keeps the center intact while stretching the rim cleanly into the wide banner."
                    },
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )

                SharedAnimatedContent(
                    state = contentState,
                    isolateHost = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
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
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .sharedElement(
                                            key = "st-scale-mode-circle",
                                            shape = CircleShape,
                                            spec = spec,
                                        )
                                        .background(
                                            Brush.radialGradient(
                                                listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8), Color(0xFF0F172A)),
                                            ),
                                        )
                                        .border(3.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = modeLabel.uppercase(),
                                        style = MiuixTheme.textStyles.footnote2,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Circle (1:1) -> Wide Banner",
                                        style = MiuixTheme.textStyles.body1,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "Scrub between 20% and 65% to inspect how the white rim behaves under $modeLabel.",
                                        style = MiuixTheme.textStyles.footnote1,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(18.dp))
                                    .sharedElement(
                                        key = "st-scale-mode-circle",
                                        shape = RoundedCornerShape(18.dp),
                                        spec = spec,
                                    )
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF0284C7), Color(0xFF6366F1)),
                                        ),
                                    )
                                    .padding(16.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Expanded Banner ($modeLabel)",
                                        style = MiuixTheme.textStyles.headline1,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = "Notice Warp preserves the central badge while wrapping the ring border to the rounded corners.",
                                        style = MiuixTheme.textStyles.footnote1,
                                        color = Color.White.copy(alpha = 0.88f),
                                    )
                                }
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

@Composable
private fun ScaleToBoundsMatrixSection() {
    val contentState = rememberSharedAnimatedContentState(initialState = false)
    val scope = rememberCoroutineScope()
    val expandedProgress = contentState.progressFor(true)
    var scaleIndex by rememberSaveable { mutableIntStateOf(0) }
    var alignmentIndex by rememberSaveable { mutableIntStateOf(0) }

    val (_, selectedScale) = DemoContentScaleOptions[scaleIndex]
    val (_, selectedAlignment) = DemoAlignmentOptions[alignmentIndex]
    val containerColor = MiuixTheme.colorScheme.surfaceContainerHigh
    val boundsSpec = remember(selectedScale, selectedAlignment) {
        SharedBoundsSpec(
            resizeMode = SharedBoundsResizeMode.scaleToBounds(
                contentScale = selectedScale,
                alignment = selectedAlignment,
            ),
            contentTransition = SharedContentTransition.fade(
                exitStart = 0.2f,
                exitEnd = 0.85f,
                enterStart = 0.15f,
                enterEnd = 0.8f,
            ),
        )
    }

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "scaleToBounds ContentScale × Alignment (5 × 3)")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DemoContentScaleOptions.forEachIndexed { idx, (label, _) ->
                        val selected = idx == scaleIndex
                        Button(
                            onClick = { scaleIndex = idx },
                            colors = if (selected) ButtonDefaults.buttonColorsPrimary() else ButtonDefaults.buttonColors(),
                            insideMargin = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = label,
                                style = MiuixTheme.textStyles.footnote2,
                                color = if (selected) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onSecondaryVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DemoAlignmentOptions.forEachIndexed { idx, (label, _) ->
                        val selected = idx == alignmentIndex
                        Button(
                            onClick = { alignmentIndex = idx },
                            colors = if (selected) ButtonDefaults.buttonColorsPrimary() else ButtonDefaults.buttonColors(),
                            insideMargin = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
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
                        .height(236.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MiuixTheme.colorScheme.surface)
                        .clickable {
                            scope.launch { contentState.animateTo(expandedProgress <= 0.5f) }
                        },
                ) { expanded ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                    ) {
                        if (!expanded) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .sharedBounds(
                                        key = "st-content-scale-card",
                                        containerColor = containerColor,
                                        shape = RoundedCornerShape(14.dp),
                                        spec = boundsSpec,
                                    )
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(containerColor)
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Compact Header Bar · 54dp",
                                    style = MiuixTheme.textStyles.headline2,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "1x",
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .sharedBounds(
                                        key = "st-content-scale-card",
                                        containerColor = containerColor,
                                        shape = RoundedCornerShape(18.dp),
                                        spec = boundsSpec,
                                    )
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(containerColor)
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Expanded Detail Panel · 212dp",
                                    style = MiuixTheme.textStyles.headline1,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Height grows ~4x while width stays nearly constant. Scrub to 30%–60% to compare:",
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                                Text(
                                    text = "• FillWidth: header stays crisp at 1x width without horizontal cropping\n" +
                                        "• Crop: header zooms up ~4x and clips left/right edges\n" +
                                        "• Fit: tall detail panel shrinks down when collapsing",
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onSurface,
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

@Composable
private fun SharedTextBoundsSection() {
    val contentState = rememberSharedAnimatedContentState(initialState = false)
    val scope = rememberCoroutineScope()
    val expandedProgress = contentState.progressFor(true)
    var animateContainerSize by rememberSaveable { mutableStateOf(true) }

    val paragraph = "SharedBounds supports scaleToBounds for crisp style/size scaling without line-wrap jitter, " +
        "and RemeasureToBounds for live multi-line reflow across changing widths."

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "SharedAnimatedContent Typography (Scale vs Remeasure)")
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
                        text = if (animateContainerSize) {
                            "Container height interpolates smoothly between states."
                        } else {
                            "animateSize = false holds max size without per-frame remeasure."
                        },
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = { animateContainerSize = !animateContainerSize },
                        colors = if (animateContainerSize) ButtonDefaults.buttonColorsPrimary() else ButtonDefaults.buttonColors(),
                        insideMargin = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = if (animateContainerSize) "Animate Size: On" else "Animate Size: Off",
                            style = MiuixTheme.textStyles.footnote1,
                            color = if (animateContainerSize) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onSecondaryVariant,
                            maxLines = 1,
                        )
                    }
                }
                SharedAnimatedContent(
                    state = contentState,
                    animateSize = animateContainerSize,
                    isolateHost = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MiuixTheme.colorScheme.surface)
                        .clickable {
                            scope.launch { contentState.animateTo(expandedProgress <= 0.5f) }
                        },
                ) { expanded ->
                    if (!expanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Shared Typography",
                                style = MiuixTheme.textStyles.body1,
                                fontWeight = FontWeight.SemiBold,
                                color = MiuixTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .wrapContentWidth()
                                    .sharedBounds(
                                        key = "st-text-title",
                                        spec = SharedDemoTitleSpec,
                                    ),
                            )
                            Text(
                                text = paragraph,
                                style = MiuixTheme.textStyles.footnote1,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier
                                    .fillMaxWidth(0.58f)
                                    .sharedBounds(
                                        key = "st-text-body",
                                        spec = SharedDemoBodySpec,
                                    ),
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Shared Typography",
                                    style = MiuixTheme.textStyles.title3,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MiuixTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .wrapContentWidth()
                                        .sharedBounds(
                                            key = "st-text-title",
                                            spec = SharedDemoTitleSpec,
                                        ),
                                )
                            }
                            Text(
                                text = paragraph,
                                style = MiuixTheme.textStyles.footnote1,
                                color = MiuixTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .sharedBounds(
                                        key = "st-text-body",
                                        spec = SharedBoundsSpec.Remeasure,
                                    ),
                            )
                            Text(
                                text = "Expanded state is taller so toggling Animate Size contrasts smooth height interpolation vs fixed max height.",
                                style = MiuixTheme.textStyles.footnote2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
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

@Composable
private fun CrossPageLiveReflowSection(
    onOpenDetail: () -> Unit,
) {
    val surfaceColor = MiuixTheme.colorScheme.surfaceContainer

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "Cross-Page RemeasureToBounds (50% -> 100%)")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(212.dp)
                    .sharedBounds(
                        key = LIVE_REFLOW_KEY,
                        containerColor = surfaceColor,
                        shape = RoundedCornerShape(CardDefaults.CornerRadius),
                        spec = CrossPageLiveReflowBoundsSpec,
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(onClick = onOpenDetail)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .sharedElement(
                                key = LIVE_REFLOW_MEDIA_KEY,
                                shape = CircleShape,
                            )
                            .background(Color(0xFF8B5CF6)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "#4",
                            color = Color.White,
                            style = MiuixTheme.textStyles.title4,
                        )
                    }
                    Text(
                        text = "Live reflow",
                        style = MiuixTheme.textStyles.headline1,
                        color = MiuixTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = LIVE_REFLOW_DESCRIPTION,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(212.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Stationary Sibling",
                        style = MiuixTheme.textStyles.headline2,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "RemeasureToBounds locks its outer resting slot so this sibling never jitters during flight.",
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
        }
    }
}

/** Detail page for cross-page `RemeasureToBounds` live reflow. */
@Composable
fun SharedLiveReflowDetailPage(padding: PaddingValues) {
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
    val surfaceColor = MiuixTheme.colorScheme.surfaceContainer

    Scaffold(
        topBar = {
            SharedDemoTopBar(
                title = "Live Reflow Detail",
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
                item(key = "reflow-detail-card") {
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .fillMaxWidth()
                            .sharedBounds(
                                key = LIVE_REFLOW_KEY,
                                containerColor = surfaceColor,
                                shape = RoundedCornerShape(CardDefaults.CornerRadius),
                                spec = CrossPageLiveReflowBoundsSpec,
                            ),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .sharedElement(
                                        key = LIVE_REFLOW_MEDIA_KEY,
                                        shape = RoundedCornerShape(20.dp),
                                    )
                                    .background(Color(0xFF8B5CF6)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "#4",
                                    color = Color.White,
                                    style = MiuixTheme.textStyles.title1,
                                )
                            }
                            Text(
                                text = "Live reflow",
                                style = MiuixTheme.textStyles.title2,
                                color = MiuixTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = LIVE_REFLOW_DESCRIPTION,
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                }
                item(key = "reflow-detail-tip") {
                    Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                        BasicComponent(
                            title = "1:1 swipe back",
                            summary = "Swipe back slowly from the screen edge to watch lines dynamically re-wrap from full width back to half width.",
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
