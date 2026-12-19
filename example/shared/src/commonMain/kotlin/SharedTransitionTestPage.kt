// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalScrollBarApi::class)

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import component.BackNavigationIcon
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import navigation.Route
import navigation.glassNavBackdropHost
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.rememberNavBackStack
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.sharedtransition.SharedAnimatedContent
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsResizeMode
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsTransform
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedOverlayBox
import top.yukonga.miuix.kmp.sharedtransition.hideDuringSharedFlight
import top.yukonga.miuix.kmp.sharedtransition.rememberSharedAnimatedContentState
import top.yukonga.miuix.kmp.sharedtransition.rememberSharedOverlayBoxState
import top.yukonga.miuix.kmp.sharedtransition.sharedBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedClipBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedElement
import top.yukonga.miuix.kmp.sharedtransition.withBlur
import top.yukonga.miuix.kmp.sharedtransition.withEasing
import top.yukonga.miuix.kmp.sharedtransition.withRotate
import top.yukonga.miuix.kmp.theme.MiuixTheme
import utils.AdaptiveTopAppBar
import utils.BlurredBar
import utils.pageContentPadding
import utils.pageScrollModifiers
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Immutable
private data class SharedTransitionDemoItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val tag: String,
    val startColor: Color,
    val endColor: Color,
)

private val SharedTransitionDemoItems = listOf(
    SharedTransitionDemoItem(
        id = 0,
        title = "Aurora Horizon",
        subtitle = "Shared cover + container bounds",
        tag = "HERO",
        startColor = Color(0xFF1F7AE0),
        endColor = Color(0xFF64D2FF),
    ),
    SharedTransitionDemoItem(
        id = 1,
        title = "Amber Canyon",
        subtitle = "1:1 reversible drag & gesture",
        tag = "SHEET",
        startColor = Color(0xFFE05A2B),
        endColor = Color(0xFFFFB347),
    ),
    SharedTransitionDemoItem(
        id = 2,
        title = "Emerald Mist",
        subtitle = "Nested NavDisplay cross-layer",
        tag = "NESTED",
        startColor = Color(0xFF148A5E),
        endColor = Color(0xFF6BE3A4),
    ),
    SharedTransitionDemoItem(
        id = 3,
        title = "Violet Nebula",
        subtitle = "MultiPush / MultiPop span flight",
        tag = "SPAN",
        startColor = Color(0xFF6B42D8),
        endColor = Color(0xFFC084FC),
    ),
)

private val DialogContentTransitionLabels = listOf(
    "Crossfade",
    "Skip",
    "ScaleDissolve",
    "Dissolve",
    "Flip (Y)",
    "Flip 45° (Oblique)",
    "Rotate +90°",
    "Flip + Rotate -90°",
    "Rotate 180° + Easing",
    "Crossfade + Blur",
)

private fun dialogContentTransitionAt(index: Int): SharedContentTransition = when (index) {
    1 -> SharedContentTransition.Skip

    2 -> SharedContentTransition.scaleDissolve()

    3 -> SharedContentTransition.dissolve()

    4 -> SharedContentTransition.flip(axis = SharedContentTransition.FlipAxis.Horizontal)

    5 -> SharedContentTransition.flip(axisAngleDegrees = 45f)

    6 -> SharedContentTransition.Crossfade.withRotate(
        direction = SharedContentTransition.RotateDirection.Clockwise,
    )

    7 -> SharedContentTransition.flip().withRotate(
        direction = SharedContentTransition.RotateDirection.CounterClockwise,
    )

    8 -> SharedContentTransition.Crossfade.withRotate(
        direction = SharedContentTransition.RotateDirection.Clockwise,
        quarterTurns = 2,
    ).withEasing(FastOutSlowInEasing)

    9 -> SharedContentTransition.crossfade(startFraction = 0.25f, endFraction = 0.75f).withBlur(maxRadius = 14.dp)

    else -> SharedContentTransition.Crossfade
}

private val CoverStaggerSpec = SharedElementSpec(
    boundsTransform = SharedBoundsTransform(
        easing = FastOutSlowInEasing,
        startFraction = 0f,
        endFraction = 0.85f,
    ),
)

private val TitleStaggerSpec = SharedBoundsSpec(
    boundsTransform = SharedBoundsTransform(
        easing = FastOutSlowInEasing,
        startFraction = 0.12f,
        endFraction = 0.96f,
    ),
)

private val TagStaggerSpec = SharedBoundsSpec(
    boundsTransform = SharedBoundsTransform(
        easing = FastOutSlowInEasing,
        startFraction = 0.24f,
        endFraction = 1f,
    ),
)

@Serializable
private sealed interface SharedInnerRoute : NavKey {
    @Serializable
    data class Depth(val level: Int) : SharedInnerRoute
}

/**
 * Standalone showcase page for `:miuix-sharedTransition`, covering built-in OverlayDialog,
 * OverlayBottomSheet, standalone SharedTransitionHost, nested NavDisplay cross-layer flight,
 * MultiPush / MultiPop spans, and staggered boundsTransform sub-ranges.
 */
@Composable
fun SharedTransitionTestPage(padding: PaddingValues) {
    val appState = LocalAppState.current
    val updateAppState = LocalUpdateAppState.current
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
    val listState = rememberLazyListState()

    var dialogTransitionIndex by rememberSaveable { mutableIntStateOf(0) }
    var activeDialogItemId by rememberSaveable { mutableStateOf<Int?>(null) }
    var displayedDialogItemId by rememberSaveable { mutableStateOf<Int?>(null) }
    var activeSheetItemId by rememberSaveable { mutableStateOf<Int?>(null) }
    var displayedSheetItemId by rememberSaveable { mutableStateOf<Int?>(null) }
    if (activeDialogItemId != null) displayedDialogItemId = activeDialogItemId
    if (activeSheetItemId != null) displayedSheetItemId = activeSheetItemId

    Scaffold(
        modifier = Modifier.glassNavBackdropHost(Route.SharedTransition),
        topBar = {
            BlurredBar(backdrop, blurActive) {
                AdaptiveTopAppBar(
                    title = "Shared Transition",
                    showTopAppBar = appState.showTopAppBar,
                    isWideScreen = isWideScreen,
                    scrollBehavior = topAppBarScrollBehavior,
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
                        topAppBarScrollBehavior,
                    ),
            ) {
                item(key = "branch-debug-toggle") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                    ) {
                        SwitchPreference(
                            title = "Debug Overlay",
                            summary = "Draw paired/unpaired frames, resting bounds, clip regions & keys",
                            checked = appState.enableSharedTransitionDebug,
                            onCheckedChange = { checked ->
                                updateAppState { it.copy(enableSharedTransitionDebug = checked) }
                            },
                        )
                    }
                }
                item(key = "branch-dialog") {
                    OverlayDialogSharedBranch(
                        transitionIndex = dialogTransitionIndex,
                        onTransitionIndexChange = { dialogTransitionIndex = it },
                        onOpenItem = { activeDialogItemId = it },
                    )
                }
                item(key = "branch-sheet") {
                    OverlayBottomSheetSharedBranch(
                        onOpenItem = { activeSheetItemId = it },
                    )
                }
                item(key = "branch-host") {
                    StandaloneHostSharedBranch()
                }
                item(key = "branch-nested-multi") {
                    NestedAndMultiStepSharedBranch()
                }
                item(key = "branch-text") {
                    SharedTextBoundsBranch()
                }
                item(key = "branch-glass") {
                    GlassSharedTransitionBranch()
                }
                item(key = "branch-shape-morph") {
                    SharedShapeMorphBranch()
                }
                item(key = "branch-content-scale") {
                    SharedScaleToBoundsBranch()
                }
            }
            VerticalScrollBar(
                adapter = rememberScrollBarAdapter(listState),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .padding(top = contentPadding.calculateTopPadding(), bottom = contentPadding.calculateBottomPadding()),
            )
        }

        // OverlayDialog with built-in shared transition support (card 0 = bottom slide, card 1 = large-screen scale).
        // Keep the displayed item alive until onDismissFinished so exit flights have live target nodes.
        val dialogItem = displayedDialogItemId?.let { SharedTransitionDemoItems[it] }
        val isLargeScreenDialog = displayedDialogItemId == 1
        val dialogModeLabel = if (isLargeScreenDialog) "LARGE" else "SLIDE"
        val dialogSpec = remember(dialogTransitionIndex) {
            SharedElementSpec(contentTransition = dialogContentTransitionAt(dialogTransitionIndex))
        }
        OverlayDialog(
            show = activeDialogItemId != null,
            title = dialogItem?.title ?: "",
            summary = if (isLargeScreenDialog) "Centered scale dialog · tap outside to fly back" else "Bottom slide dialog · tap outside to fly back",
            largeScreen = isLargeScreenDialog,
            onDismissRequest = { activeDialogItemId = null },
            onDismissFinished = {
                if (activeDialogItemId == null) displayedDialogItemId = null
            },
        ) {
            val item = dialogItem ?: return@OverlayDialog
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DemoCoverArtwork(
                    item = item,
                    cornerRadius = 18.dp,
                    label = dialogModeLabel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.6f)
                        .clip(RoundedCornerShape(18.dp))
                        .sharedElement(
                            key = "st-dialog-cover-${item.id}",
                            shape = RoundedCornerShape(18.dp),
                            spec = dialogSpec,
                        ),
                )
                DemoTagPill(
                    text = if (isLargeScreenDialog) "Large Screen" else "Bottom Slide",
                    containerColor = MiuixTheme.colorScheme.primaryVariant,
                    contentColor = MiuixTheme.colorScheme.onPrimaryVariant,
                    modifier = Modifier.sharedBounds(
                        key = "st-dialog-tag-${item.id}",
                        shape = RoundedCornerShape(10.dp),
                        containerColor = MiuixTheme.colorScheme.primaryVariant,
                    ),
                )
                Text(
                    text = "OverlayDialog projects untransformed resting bounds via dual coordinates before Frame 0.",
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                Button(
                    onClick = { activeDialogItemId = null },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text("Dismiss", color = MiuixTheme.colorScheme.onPrimary)
                }
            }
        }

        // OverlayBottomSheet with built-in shared transition + 1:1 drag-to-dismiss scrubbing.
        // Keep the displayed item alive until onDismissFinished so exit flights have live target nodes.
        val sheetItem = displayedSheetItemId?.let { SharedTransitionDemoItems[it] }
        OverlayBottomSheet(
            show = activeSheetItemId != null,
            title = sheetItem?.title ?: "",
            onDismissRequest = { activeSheetItemId = null },
            onDismissFinished = {
                if (activeSheetItemId == null) displayedSheetItemId = null
            },
        ) {
            val item = sheetItem ?: return@OverlayBottomSheet
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DemoCoverArtwork(
                        item = item,
                        cornerRadius = 20.dp,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .sharedElement(
                                key = "st-sheet-cover-${item.id}",
                                shape = RoundedCornerShape(20.dp),
                            ),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        DemoTagPill(
                            text = "${item.tag} · Drag me down",
                            containerColor = MiuixTheme.colorScheme.secondaryVariant,
                            contentColor = MiuixTheme.colorScheme.onSecondaryVariant,
                            modifier = Modifier.sharedBounds(
                                key = "st-sheet-tag-${item.id}",
                                shape = RoundedCornerShape(10.dp),
                                containerColor = MiuixTheme.colorScheme.secondaryVariant,
                            ),
                        )
                        Text(
                            text = "Pull the sheet handle downward slowly to scrub the shared cover back 1:1.",
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                }
                Button(
                    onClick = { activeSheetItemId = null },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Close Sheet")
                }
            }
        }
    }
}

/** Branch 1: OverlayDialog built-in shared-element transition. */
@Composable
private fun OverlayDialogSharedBranch(
    transitionIndex: Int,
    onTransitionIndexChange: (Int) -> Unit,
    onOpenItem: (Int) -> Unit,
) {
    val spec = remember(transitionIndex) {
        SharedElementSpec(contentTransition = dialogContentTransitionAt(transitionIndex))
    }
    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "1. OverlayDialog Shared Transition")
        Card(modifier = Modifier.fillMaxWidth()) {
            OverlayDropdownPreference(
                title = "Content transition",
                items = DialogContentTransitionLabels,
                selectedIndex = transitionIndex,
                onSelectedIndexChange = onTransitionIndexChange,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SharedTransitionDemoItems.take(2).forEach { item ->
                    val isLargeCard = item.id == 1
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MiuixTheme.colorScheme.surface)
                            .clickable { onOpenItem(item.id) }
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box {
                            DemoCoverArtwork(
                                item = item,
                                cornerRadius = 12.dp,
                                label = if (isLargeCard) "LARGE" else "SLIDE",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.5f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .sharedElement(
                                        key = "st-dialog-cover-${item.id}",
                                        shape = RoundedCornerShape(12.dp),
                                        spec = spec,
                                    ),
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .hideDuringSharedFlight("st-dialog-cover-${item.id}")
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.85f)),
                            )
                        }
                        Text(
                            text = item.title,
                            style = MiuixTheme.textStyles.body2,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        DemoTagPill(
                            text = if (isLargeCard) "Large Screen" else "Bottom Slide",
                            containerColor = MiuixTheme.colorScheme.secondaryContainer,
                            contentColor = MiuixTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.sharedBounds(
                                key = "st-dialog-tag-${item.id}",
                                shape = RoundedCornerShape(8.dp),
                                containerColor = MiuixTheme.colorScheme.secondaryContainer,
                            ),
                        )
                    }
                }
            }
        }
    }
}

/** Branch 2: OverlayBottomSheet built-in shared-element transition. */
@Composable
private fun OverlayBottomSheetSharedBranch(
    onOpenItem: (Int) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "2. OverlayBottomSheet Shared Transition")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SharedTransitionDemoItems.take(2).forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MiuixTheme.colorScheme.surface)
                            .clickable { onOpenItem(item.id) }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DemoCoverArtwork(
                            item = item,
                            cornerRadius = 12.dp,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .sharedElement(
                                    key = "st-sheet-cover-${item.id}",
                                    shape = RoundedCornerShape(12.dp),
                                ),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = item.title,
                                style = MiuixTheme.textStyles.body1,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = item.subtitle,
                                style = MiuixTheme.textStyles.footnote1,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                        DemoTagPill(
                            text = item.tag,
                            containerColor = MiuixTheme.colorScheme.secondaryContainer,
                            contentColor = MiuixTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.sharedBounds(
                                key = "st-sheet-tag-${item.id}",
                                shape = RoundedCornerShape(8.dp),
                                containerColor = MiuixTheme.colorScheme.secondaryContainer,
                            ),
                        )
                    }
                }
            }
        }
    }
}

/** Branch 3: In-page SharedOverlayBox expansion with interactive progress scrub. */
@Composable
private fun StandaloneHostSharedBranch() {
    val overlayState = rememberSharedOverlayBoxState()
    val scope = rememberCoroutineScope()
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    var alignBottom by rememberSaveable { mutableStateOf(false) }
    var enableOverlayFade by rememberSaveable { mutableStateOf(false) }
    val items = remember { listOf(SharedTransitionDemoItems[2], SharedTransitionDemoItems[3]) }
    val selectedItem = items[selectedIndex]

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "3. In-Page SharedOverlayBox")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Tap either Mini Card to expand its bounds & cover together, or drag the slider.",
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { alignBottom = !alignBottom },
                        colors = if (alignBottom) ButtonDefaults.buttonColorsPrimary() else ButtonDefaults.buttonColors(),
                        insideMargin = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = if (alignBottom) "Align: Bottom" else "Align: Center",
                            style = MiuixTheme.textStyles.footnote1,
                            color = if (alignBottom) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onSecondaryVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Button(
                        onClick = { enableOverlayFade = !enableOverlayFade },
                        colors = if (enableOverlayFade) ButtonDefaults.buttonColorsPrimary() else ButtonDefaults.buttonColors(),
                        insideMargin = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = if (enableOverlayFade) "Overlay Fade: On" else "Overlay Fade: Off",
                            style = MiuixTheme.textStyles.footnote1,
                            color = if (enableOverlayFade) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onSecondaryVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                SharedOverlayBox(
                    state = overlayState,
                    onDismissRequest = { scope.launch { overlayState.collapse() } },
                    overlayAlignment = if (alignBottom) Alignment.BottomCenter else Alignment.Center,
                    overlayFade = enableOverlayFade,
                    isolateHost = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(236.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MiuixTheme.colorScheme.surface),
                    overlay = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(0.84f)
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .sharedBounds(
                                        key = "st-standalone-card-${selectedItem.id}",
                                        containerColor = MiuixTheme.colorScheme.surfaceContainerHigh,
                                        shape = RoundedCornerShape(18.dp),
                                        spec = SharedBoundsSpec.ContainerTransform,
                                    )
                                    .background(MiuixTheme.colorScheme.surfaceContainerHigh)
                                    .clickable { scope.launch { overlayState.collapse() } }
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                DemoCoverArtwork(
                                    item = selectedItem,
                                    cornerRadius = 14.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(104.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .sharedElement(
                                            key = "st-standalone-cover-${selectedItem.id}",
                                            shape = RoundedCornerShape(14.dp),
                                            clipToParentBounds = true,
                                        ),
                                )
                                Text(
                                    text = "${selectedItem.title} · Tap to close",
                                    style = MiuixTheme.textStyles.body2,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            // Non-shared caption outside the sharedBounds card to make overlayFade visible.
                            Text(
                                text = if (enableOverlayFade) "Non-shared chrome fades with progress" else "Tap outside to dismiss",
                                style = MiuixTheme.textStyles.footnote2,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                ) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items.forEachIndexed { index, cardItem ->
                            val isSelected = index == selectedIndex
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .sharedBounds(
                                        key = "st-standalone-card-${cardItem.id}",
                                        containerColor = MiuixTheme.colorScheme.surfaceContainer,
                                        shape = RoundedCornerShape(14.dp),
                                        spec = SharedBoundsSpec.ContainerTransform,
                                    )
                                    .background(MiuixTheme.colorScheme.surfaceContainer)
                                    .clickable {
                                        selectedIndex = index
                                        scope.launch {
                                            overlayState.animateTo(
                                                expanded = !(isSelected && overlayState.progress > 0.5f),
                                            )
                                        }
                                    }
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                DemoCoverArtwork(
                                    item = cardItem,
                                    cornerRadius = 10.dp,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .sharedElement(
                                            key = "st-standalone-cover-${cardItem.id}",
                                            shape = RoundedCornerShape(10.dp),
                                            clipToParentBounds = true,
                                        ),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cardItem.title,
                                        style = MiuixTheme.textStyles.body2,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Mini Card ${index + 1}",
                                        style = MiuixTheme.textStyles.footnote1,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = { scope.launch { overlayState.animateTo(overlayState.progress <= 0.5f) } },
                    ) {
                        Text(if (overlayState.progress > 0.5f) "Collapse" else "Expand")
                    }
                    Text(
                        text = "${(overlayState.progress * 100f).roundToInt()}%",
                        style = MiuixTheme.textStyles.footnote1,
                        modifier = Modifier.width(38.dp),
                    )
                    Slider(
                        value = overlayState.progress,
                        onValueChange = { value -> scope.launch { overlayState.seekTo(value) } },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/** Branch 4: Cross-nested NavDisplay, MultiPush/MultiPop, and staggered boundsTransform demos. */
@Composable
private fun NestedAndMultiStepSharedBranch() {
    val outerNavigator = LocalNavigator.current
    val innerBackStack = rememberNavBackStack<SharedInnerRoute>(SharedInnerRoute.Depth(1))

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "4. Nested NavDisplay, MultiPop & Staggered Sub-Pages")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "A. Cross-Nested NavDisplay (inner pane -> outer full-screen detail)",
                    style = MiuixTheme.textStyles.body2,
                    fontWeight = FontWeight.Medium,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, MiuixTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
                ) {
                    NavDisplay(
                        backStack = innerBackStack,
                        modifier = Modifier.fillMaxSize(),
                        onBack = {
                            if (innerBackStack.size > 1) {
                                innerBackStack.removeLastOrNull()
                            }
                        },
                    ) {
                        entry<SharedInnerRoute.Depth> { route ->
                            val item = SharedTransitionDemoItems[(route.level + 1) % SharedTransitionDemoItems.size]
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MiuixTheme.colorScheme.surface)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Inner Stack Level ${route.level}",
                                        style = MiuixTheme.textStyles.body2,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (route.level > 1) {
                                            Button(
                                                onClick = { innerBackStack.removeLastOrNull() },
                                                insideMargin = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            ) {
                                                Text("Inner Pop", style = MiuixTheme.textStyles.footnote1)
                                            }
                                        }
                                        Button(
                                            onClick = { innerBackStack.add(SharedInnerRoute.Depth(route.level + 1)) },
                                            insideMargin = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        ) {
                                            Text("Inner Push", style = MiuixTheme.textStyles.footnote1)
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MiuixTheme.colorScheme.surfaceContainer)
                                        .clickable {
                                            outerNavigator.push(
                                                Route.SharedTransitionDetail(
                                                    index = item.id,
                                                    fromNested = true,
                                                ),
                                            )
                                        }
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    DemoCoverArtwork(
                                        item = item,
                                        cornerRadius = 12.dp,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .sharedElement(
                                                key = "st-nested-cover-${item.id}",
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
                                                key = "st-nested-title-${item.id}",
                                                shape = RoundedCornerShape(8.dp),
                                                containerColor = MiuixTheme.colorScheme.surface,
                                                spec = TitleStaggerSpec,
                                            ),
                                        )
                                        Text(
                                            text = "Tap to fly out of nested NavDisplay to full-screen sub-page",
                                            style = MiuixTheme.textStyles.footnote1,
                                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "B. MultiPush ×3 / MultiPop Span & Staggered Sub-Range",
                    style = MiuixTheme.textStyles.body2,
                    fontWeight = FontWeight.Medium,
                )

                val multiItem = SharedTransitionDemoItems[3]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MiuixTheme.colorScheme.surface)
                        .clickable {
                            // Push 3 layers at once to exercise MultiPush and one-tap MultiPop back to root.
                            val stack = outerNavigator.backStack
                            val step1 = Route.SharedTransitionMultiStep(step = 1, itemId = multiItem.id)
                            val step2 = Route.SharedTransitionMultiStep(step = 2, itemId = multiItem.id)
                            val step3 = Route.SharedTransitionMultiStep(step = 3, itemId = multiItem.id)
                            if (step1 !in stack) stack.add(step1)
                            if (step2 !in stack) stack.add(step2)
                            if (step3 !in stack) stack.add(step3)
                        }
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DemoCoverArtwork(
                        item = multiItem,
                        cornerRadius = 12.dp,
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .sharedElement(
                                key = "st-multi-cover-${multiItem.id}",
                                shape = RoundedCornerShape(12.dp),
                                spec = CoverStaggerSpec,
                            ),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "MultiPush ×3 -> Step 3",
                            style = MiuixTheme.textStyles.body1,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = "Flies directly across 3 stack depths; pop all 3 back at once",
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                    DemoTagPill(
                        text = multiItem.tag,
                        containerColor = MiuixTheme.colorScheme.secondaryContainer,
                        contentColor = MiuixTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.sharedBounds(
                            key = "st-multi-tag-${multiItem.id}",
                            shape = RoundedCornerShape(8.dp),
                            containerColor = MiuixTheme.colorScheme.secondaryContainer,
                            spec = TagStaggerSpec,
                        ),
                    )
                }

                val staggerItem = SharedTransitionDemoItems[0]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MiuixTheme.colorScheme.surface)
                        .clickable {
                            outerNavigator.push(
                                Route.SharedTransitionDetail(
                                    index = staggerItem.id,
                                    fromNested = false,
                                ),
                            )
                        }
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DemoCoverArtwork(
                        item = staggerItem,
                        cornerRadius = 12.dp,
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .sharedElement(
                                key = "st-stagger-cover-${staggerItem.id}",
                                shape = RoundedCornerShape(12.dp),
                                spec = CoverStaggerSpec,
                            ),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        DemoTagPill(
                            text = staggerItem.title,
                            containerColor = MiuixTheme.colorScheme.surfaceContainer,
                            contentColor = MiuixTheme.colorScheme.onSurface,
                            modifier = Modifier.sharedBounds(
                                key = "st-stagger-title-${staggerItem.id}",
                                shape = RoundedCornerShape(8.dp),
                                containerColor = MiuixTheme.colorScheme.surfaceContainer,
                                spec = TitleStaggerSpec,
                            ),
                        )
                        DemoTagPill(
                            text = "boundsTransform · 0.24..1.00",
                            containerColor = MiuixTheme.colorScheme.secondaryContainer,
                            contentColor = MiuixTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.sharedBounds(
                                key = "st-stagger-tag-${staggerItem.id}",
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
}

/** Detail sub-page for nested NavDisplay and staggered boundsTransform flights. */
@Composable
fun SharedTransitionDetailPage(
    index: Int,
    fromNested: Boolean,
    padding: PaddingValues,
) {
    val appState = LocalAppState.current
    val updateAppState = LocalUpdateAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val navigator = LocalNavigator.current
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val item = SharedTransitionDemoItems[index.coerceIn(0, SharedTransitionDemoItems.lastIndex)]
    val prefix = if (fromNested) "st-nested" else "st-stagger"

    Scaffold(
        topBar = {
            AdaptiveTopAppBar(
                title = if (fromNested) "Nested Detail" else "Staggered Detail",
                showTopAppBar = appState.showTopAppBar,
                isWideScreen = isWideScreen,
                scrollBehavior = topAppBarScrollBehavior,
                navigationIcon = {
                    BackNavigationIcon(onClick = { navigator.pop() })
                },
            )
        },
    ) { innerPadding ->
        val contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 24.dp)
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .sharedClipBounds(clipPadding = innerPadding)
                    .pageScrollModifiers(
                        appState.enableScrollEndHaptic,
                        appState.showTopAppBar,
                        topAppBarScrollBehavior,
                    ),
                overscrollEffect = null,
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "detail_hero") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        DemoCoverArtwork(
                            item = item,
                            cornerRadius = 24.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.45f)
                                .clip(RoundedCornerShape(24.dp))
                                .sharedElement(
                                    key = "$prefix-cover-${item.id}",
                                    shape = RoundedCornerShape(24.dp),
                                    spec = CoverStaggerSpec,
                                ),
                        )
                        DemoTagPill(
                            text = item.title,
                            containerColor = MiuixTheme.colorScheme.surfaceContainer,
                            contentColor = MiuixTheme.colorScheme.onSurface,
                            modifier = Modifier.sharedBounds(
                                key = "$prefix-title-${item.id}",
                                shape = RoundedCornerShape(12.dp),
                                containerColor = MiuixTheme.colorScheme.surfaceContainer,
                                spec = TitleStaggerSpec,
                            ),
                        )
                        if (!fromNested) {
                            DemoTagPill(
                                text = "boundsTransform · 0.24..1.00",
                                containerColor = MiuixTheme.colorScheme.primaryVariant,
                                contentColor = MiuixTheme.colorScheme.onPrimaryVariant,
                                modifier = Modifier.sharedBounds(
                                    key = "$prefix-tag-${item.id}",
                                    shape = RoundedCornerShape(12.dp),
                                    containerColor = MiuixTheme.colorScheme.primaryVariant,
                                    spec = TagStaggerSpec,
                                ),
                            )
                        }
                    }
                }
                item(key = "detail_summary") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = if (fromNested) {
                                    "Flew across a nested NavDisplay boundary."
                                } else {
                                    "Cover (0.00..0.85), Title (0.12..0.96), and Tag (0.24..1.00) fly with staggered sub-ranges."
                                },
                                style = MiuixTheme.textStyles.body1,
                            )
                            Text(
                                text = "Swipe back or tap the back button to verify 1:1 reverse flight.",
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                }
                items(6, key = { "detail_extra_$it" }) { extraIndex ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Scrollable Section ${extraIndex + 1}",
                                style = MiuixTheme.textStyles.headline1,
                            )
                            Text(
                                text = "Scroll the cover partially or fully off-screen behind the top bar, then swipe back to inspect clipping and fallback.",
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                }
            }
            VerticalScrollBar(
                adapter = rememberScrollBarAdapter(listState),
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                trackPadding = contentPadding,
                topAppBarScrollBehavior = topAppBarScrollBehavior.takeIf { appState.showTopAppBar },
            )
        }
    }
}

/** MultiPush / MultiPop sub-page. */
@Composable
fun SharedTransitionMultiStepPage(
    step: Int,
    itemId: Int,
    padding: PaddingValues,
) {
    val appState = LocalAppState.current
    val updateAppState = LocalUpdateAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val navigator = LocalNavigator.current
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val item = SharedTransitionDemoItems[itemId.coerceIn(0, SharedTransitionDemoItems.lastIndex)]

    Scaffold(
        topBar = {
            AdaptiveTopAppBar(
                title = "Multi-Step · Step $step",
                showTopAppBar = appState.showTopAppBar,
                isWideScreen = isWideScreen,
                scrollBehavior = topAppBarScrollBehavior,
                navigationIcon = {
                    BackNavigationIcon(onClick = { navigator.pop() })
                },
            )
        },
    ) { innerPadding ->
        val contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 24.dp)
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .sharedClipBounds(clipPadding = innerPadding)
                    .pageScrollModifiers(
                        appState.enableScrollEndHaptic,
                        appState.showTopAppBar,
                        topAppBarScrollBehavior,
                    ),
                overscrollEffect = null,
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "multi_step_hero") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        DemoCoverArtwork(
                            item = item,
                            cornerRadius = 24.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.5f)
                                .clip(RoundedCornerShape(24.dp))
                                .sharedElement(
                                    key = "st-multi-cover-${item.id}",
                                    shape = RoundedCornerShape(24.dp),
                                    spec = CoverStaggerSpec,
                                ),
                        )
                        DemoTagPill(
                            text = "${item.tag} · Depth $step",
                            containerColor = MiuixTheme.colorScheme.primaryVariant,
                            contentColor = MiuixTheme.colorScheme.onPrimaryVariant,
                            modifier = Modifier.sharedBounds(
                                key = "st-multi-tag-${item.id}",
                                shape = RoundedCornerShape(12.dp),
                                containerColor = MiuixTheme.colorScheme.primaryVariant,
                                spec = TagStaggerSpec,
                            ),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Button(
                                onClick = { navigator.pop() },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Single Pop")
                            }
                            Button(
                                onClick = { navigator.popUntil { it is Route.SharedTransition } },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColorsPrimary(),
                            ) {
                                Text("MultiPop to Root", color = MiuixTheme.colorScheme.onPrimary)
                            }
                        }
                    }
                }
                items(6, key = { "multi_step_extra_$it" }) { extraIndex ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Step $step · Section ${extraIndex + 1}",
                                style = MiuixTheme.textStyles.headline1,
                            )
                            Text(
                                text = "Scroll freely on any screen height and trigger Single Pop or MultiPop back to root.",
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                }
            }
            VerticalScrollBar(
                adapter = rememberScrollBarAdapter(listState),
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                trackPadding = contentPadding,
                topAppBarScrollBehavior = topAppBarScrollBehavior.takeIf { appState.showTopAppBar },
            )
        }
    }
}

@Composable
private fun DemoCoverArtwork(
    item: SharedTransitionDemoItem,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    label: String = item.tag,
) {
    Box(
        modifier = modifier
            .background(
                brush = Brush.linearGradient(listOf(item.startColor, item.endColor)),
                shape = RoundedCornerShape(cornerRadius),
            ),
        contentAlignment = Alignment.BottomStart,
    ) {
        Text(
            text = label,
            style = MiuixTheme.textStyles.headline2,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.padding(12.dp),
        )
    }
}

@Composable
private fun DemoTagPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = text,
            style = MiuixTheme.textStyles.footnote1,
            fontWeight = FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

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

/** Branch 5: Text shared transitions (scaleToBounds vs. RemeasureToBounds). */
@Composable
private fun SharedTextBoundsBranch() {
    val contentState = rememberSharedAnimatedContentState(initialState = false)
    val scope = rememberCoroutineScope()
    val expandedProgress = contentState.progressFor(true)
    var animateContainerSize by rememberSaveable { mutableStateOf(true) }

    val paragraph = "SharedBounds supports scaleToBounds for crisp style/size scaling without line-wrap jitter, " +
        "and RemeasureToBounds for live multi-line reflow across changing widths."

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "5. SharedAnimatedContent (Scale vs Remeasure)")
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = { scope.launch { contentState.animateTo(expandedProgress <= 0.5f) } },
                    ) {
                        Text(if (expandedProgress > 0.5f) "Compact" else "Expand")
                    }
                    Text(
                        text = "${(expandedProgress * 100f).roundToInt()}%",
                        style = MiuixTheme.textStyles.footnote1,
                        modifier = Modifier.width(38.dp),
                    )
                    Slider(
                        value = expandedProgress,
                        onValueChange = { value ->
                            scope.launch { contentState.seekBetween(false, true, value) }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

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

/** Branch 7: Custom single-contour shape morphing with interactive progress preview. */
@Composable
private fun SharedShapeMorphBranch() {
    val contentState = rememberSharedAnimatedContentState(initialState = false)
    val scope = rememberCoroutineScope()
    var shapeIndex by rememberSaveable { mutableIntStateOf(0) }
    val (shapeLabel, selectedShape) = DemoShapeMorphOptions[shapeIndex]
    val expandedProgress = contentState.progressFor(true)
    val accent = MiuixTheme.colorScheme.primary
    val expandedColor = MiuixTheme.colorScheme.primaryVariant

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "7. Shape Morph (Star / Curved / Cut <-> Rounded)")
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
                                    text = "Drag the slider below to inspect the concave kernel fill and 64-plane support morph 1:1.",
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
                                    text = "Smoothly morphed from $shapeLabel into an 18.dp rounded card. Tap or scrub back to reverse 1:1.",
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onPrimaryVariant.copy(alpha = 0.85f),
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = { scope.launch { contentState.animateTo(expandedProgress <= 0.5f) } },
                    ) {
                        Text(if (expandedProgress > 0.5f) "Compact" else "Expand")
                    }
                    Text(
                        text = "${(expandedProgress * 100f).roundToInt()}%",
                        style = MiuixTheme.textStyles.footnote1,
                        modifier = Modifier.width(38.dp),
                    )
                    Slider(
                        value = expandedProgress,
                        onValueChange = { value ->
                            scope.launch { contentState.seekBetween(false, true, value) }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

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

/** Branch 8: scaleToBounds ContentScale and Alignment comparison. */
@Composable
private fun SharedScaleToBoundsBranch() {
    val contentState = rememberSharedAnimatedContentState(initialState = false)
    val scope = rememberCoroutineScope()
    val expandedProgress = contentState.progressFor(true)
    var scaleIndex by rememberSaveable { mutableIntStateOf(0) }
    var alignmentIndex by rememberSaveable { mutableIntStateOf(0) }

    val (_, selectedScale) = DemoContentScaleOptions[scaleIndex]
    val (_, selectedAlignment) = DemoAlignmentOptions[alignmentIndex]
    val containerColor = MiuixTheme.colorScheme.surfaceContainerHigh
    val boundsSpec = remember(selectedScale, selectedAlignment) {
        // Use wide overlapping fade windows so both endpoints stay visible while scrubbing.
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
        SmallTitle(text = "8. scaleToBounds ContentScale")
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = { scope.launch { contentState.animateTo(expandedProgress <= 0.5f) } },
                    ) {
                        Text(if (expandedProgress > 0.5f) "Compact" else "Expand")
                    }
                    Text(
                        text = "${(expandedProgress * 100f).roundToInt()}%",
                        style = MiuixTheme.textStyles.footnote1,
                        modifier = Modifier.width(38.dp),
                    )
                    Slider(
                        value = expandedProgress,
                        onValueChange = { value ->
                            scope.launch { contentState.seekBetween(false, true, value) }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
