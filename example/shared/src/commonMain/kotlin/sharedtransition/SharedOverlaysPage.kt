// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalScrollBarApi::class)

package sharedtransition

import LocalAppState
import LocalIsWideScreen
import LocalNavigator
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import component.BackNavigationIcon
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.sharedtransition.SharedAnimatedContent
import top.yukonga.miuix.kmp.sharedtransition.SharedAnimatedContentFade
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedOverlayBox
import top.yukonga.miuix.kmp.sharedtransition.hideDuringSharedFlight
import top.yukonga.miuix.kmp.sharedtransition.rememberSharedAnimatedContentState
import top.yukonga.miuix.kmp.sharedtransition.rememberSharedOverlayBoxState
import top.yukonga.miuix.kmp.sharedtransition.sharedBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedElement
import top.yukonga.miuix.kmp.sharedtransition.withBlur
import top.yukonga.miuix.kmp.sharedtransition.withEasing
import top.yukonga.miuix.kmp.sharedtransition.withRotate
import top.yukonga.miuix.kmp.theme.MiuixTheme
import utils.AdaptiveTopAppBar
import utils.BlurredBar
import utils.pageContentPadding
import utils.pageScrollModifiers
import utils.rememberBlurBackdrop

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

private val AnimatedContentFadeOptions: List<Pair<String, SharedAnimatedContentFade>> = listOf(
    "Crossfade" to SharedAnimatedContentFade.Crossfade,
    "Sequential" to SharedAnimatedContentFade.Sequential,
    "Overlap" to SharedAnimatedContentFade.Overlap,
    "None" to SharedAnimatedContentFade.None,
)

/**
 * Category 4: Overlays & In-Page Containers — built-in `OverlayDialog`, `OverlayBottomSheet`
 * 1:1 drag scrubbing, `SharedOverlayBox`, and `SharedAnimatedContentFade` non-shared fade curves.
 */
@Composable
fun SharedOverlaysPage(padding: PaddingValues) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val navigator = LocalNavigator.current
    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()

    var dialogTransitionIndex by rememberSaveable { mutableIntStateOf(0) }
    var activeDialogItemId by rememberSaveable { mutableStateOf<Int?>(null) }
    var displayedDialogItemId by rememberSaveable { mutableStateOf<Int?>(null) }
    var activeSheetItemId by rememberSaveable { mutableStateOf<Int?>(null) }
    var displayedSheetItemId by rememberSaveable { mutableStateOf<Int?>(null) }
    if (activeDialogItemId != null) displayedDialogItemId = activeDialogItemId
    if (activeSheetItemId != null) displayedSheetItemId = activeSheetItemId

    Scaffold(
        topBar = {
            BlurredBar(backdrop, blurActive) {
                AdaptiveTopAppBar(
                    title = "4. Overlays & In-Page",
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
                item(key = "overlays-dialog") {
                    OverlayDialogSharedSection(
                        transitionIndex = dialogTransitionIndex,
                        onTransitionIndexChange = { dialogTransitionIndex = it },
                        onOpenItem = { activeDialogItemId = it },
                    )
                }
                item(key = "overlays-sheet") {
                    OverlayBottomSheetSharedSection(
                        onOpenItem = { activeSheetItemId = it },
                    )
                }
                item(key = "overlays-box") {
                    InPageSharedOverlayBoxSection()
                }
                item(key = "overlays-animated-fade") {
                    AnimatedContentFadeSection()
                }
            }
            VerticalScrollBar(
                adapter = rememberScrollBarAdapter(listState),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight(),
                trackPadding = contentPadding,
                topAppBarScrollBehavior = topAppBarScrollBehavior.takeIf { appState.showTopAppBar },
            )
        }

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

@Composable
private fun OverlayDialogSharedSection(
    transitionIndex: Int,
    onTransitionIndexChange: (Int) -> Unit,
    onOpenItem: (Int) -> Unit,
) {
    val spec = remember(transitionIndex) {
        SharedElementSpec(contentTransition = dialogContentTransitionAt(transitionIndex))
    }
    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "OverlayDialog Shared Transition")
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

@Composable
private fun OverlayBottomSheetSharedSection(
    onOpenItem: (Int) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "OverlayBottomSheet (1:1 Drag Scrub)")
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

@Composable
private fun InPageSharedOverlayBoxSection() {
    val overlayState = rememberSharedOverlayBoxState()
    val scope = rememberCoroutineScope()
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    var alignBottom by rememberSaveable { mutableStateOf(false) }
    var enableOverlayFade by rememberSaveable { mutableStateOf(false) }
    val items = remember { listOf(SharedTransitionDemoItems[2], SharedTransitionDemoItems[3]) }
    val selectedItem = items[selectedIndex]

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "In-Page SharedOverlayBox")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Tap either Mini Card to expand its bounds & cover together, or scrub the slider.",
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

                ScrubControlRow(
                    progress = overlayState.progress,
                    toggleLabel = if (overlayState.progress > 0.5f) "Collapse" else "Expand",
                    onToggle = { scope.launch { overlayState.animateTo(overlayState.progress <= 0.5f) } },
                    onSeek = { value -> scope.launch { overlayState.seekTo(value) } },
                )
            }
        }
    }
}

/** Contrasts `SharedAnimatedContentFade` presets (`Crossfade`, `Sequential`, `Overlap`, `None`). */
@Composable
private fun AnimatedContentFadeSection() {
    val contentState = rememberSharedAnimatedContentState(initialState = false)
    val scope = rememberCoroutineScope()
    val expandedProgress = contentState.progressFor(true)
    var fadeIndex by rememberSaveable { mutableIntStateOf(0) }
    val (fadeLabel, selectedFade) = AnimatedContentFadeOptions[fadeIndex]
    val item = SharedTransitionDemoItems[0]

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "SharedAnimatedContentFade (Non-Shared Content Curve)")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AnimatedContentFadeOptions.forEachIndexed { idx, (label, _) ->
                        val selected = idx == fadeIndex
                        Button(
                            onClick = { fadeIndex = idx },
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
                SharedAnimatedContent(
                    state = contentState,
                    contentFade = selectedFade,
                    isolateHost = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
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
                                .padding(14.dp),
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
                                        key = "st-fade-preset-cover",
                                        shape = RoundedCornerShape(12.dp),
                                    ),
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "State A · Non-Shared Chrome",
                                    style = MiuixTheme.textStyles.body1,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Scrub to 35%–50% to observe $fadeLabel on this text.",
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "State B · Entering Chrome ($fadeLabel)",
                                    style = MiuixTheme.textStyles.body1,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MiuixTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "Sequential clears State A before State B fades in; None keeps both fully opaque.",
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                            }
                            DemoCoverArtwork(
                                item = item,
                                cornerRadius = 18.dp,
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .sharedElement(
                                        key = "st-fade-preset-cover",
                                        shape = RoundedCornerShape(18.dp),
                                    ),
                            )
                        }
                    }
                }
                ScrubControlRow(
                    progress = expandedProgress,
                    toggleLabel = if (expandedProgress > 0.5f) "State A" else "State B",
                    onToggle = { scope.launch { contentState.animateTo(expandedProgress <= 0.5f) } },
                    onSeek = { value -> scope.launch { contentState.seekBetween(false, true, value) } },
                )
            }
        }
    }
}
