// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.layout

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.ListPopupContentImpl
import top.yukonga.miuix.kmp.basic.ListPopupDefaults
import top.yukonga.miuix.kmp.basic.PopupLayoutPosition
import top.yukonga.miuix.kmp.basic.PopupPlacementHolder
import top.yukonga.miuix.kmp.basic.PopupPositionProvider
import top.yukonga.miuix.kmp.basic.resolveLocalTransformOrigin
import top.yukonga.miuix.kmp.basic.resolvePopupLayoutPosition
import top.yukonga.miuix.kmp.internal.InternalPopupApi
import top.yukonga.miuix.kmp.internal.ProvidePopupContentInteractive
import top.yukonga.miuix.kmp.internal.rememberInertPopupModifier
import top.yukonga.miuix.kmp.overlay.OverlayListPopup
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.LocalWindowComponentFrame
import top.yukonga.miuix.kmp.window.WindowListPopup
import top.yukonga.miuix.kmp.window.intersectIntRect
import top.yukonga.miuix.kmp.window.windowInsetsBounds

/**
 * Internal shared layout logic for [OverlayListPopup] and [WindowListPopup].
 *
 * @param show Whether the popup is currently shown.
 * @param popupHost A composable that provides the popup container (e.g., PopupLayout or Dialog).
 *   It receives an internal "mounted" state (true from the moment the enter animation starts
 *   until the exit animation finishes) and the inner content composable. Hosts that
 *   conditionally render their container (e.g., a `Dialog`) should respect this flag and
 *   should NOT animate enter/exit themselves — entry/exit transitions are driven internally.
 * @param popupModifier The modifier to be applied to the popup content area.
 * @param popupPositionProvider The [PopupPositionProvider] for positioning.
 * @param alignment The alignment of the popup.
 * @param enableWindowDim Whether to render and animate the window-dim layer. The outside-tap
 *   dismiss gesture is preserved regardless of this flag.
 * @param onDismissRequest The callback when the popup is dismissed.
 * @param onDismissFinished Invoked when the hide animation completes; not invoked if the hide
 *   is cancelled mid-flight (e.g., by [show] toggling back to true).
 * @param maxHeight The maximum height of the popup.
 * @param minWidth The minimum width of the popup.
 * @param content The content of the popup.
 */
@OptIn(InternalPopupApi::class)
@Composable
internal fun ListPopupLayout(
    show: Boolean,
    popupHost: @Composable (visible: Boolean, content: @Composable () -> Unit) -> Unit,
    popupModifier: Modifier = Modifier,
    popupPositionProvider: PopupPositionProvider = ListPopupDefaults.DropdownPositionProvider,
    alignment: PopupPositionProvider.Align = PopupPositionProvider.Align.Start,
    enableWindowDim: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    maxHeight: Dp? = null,
    minWidth: Dp = ListPopupDefaults.MinWidth,
    componentBounds: IntRect? = null,
    useWindowComponentBounds: Boolean = false,
    constrainHeightToViewport: Boolean = false,
    content: @Composable () -> Unit,
) {
    val internalVisible = remember { mutableStateOf(false) }
    if (!show && !internalVisible.value) return
    val systemBars = WindowInsets.systemBars
    val displayCutout = WindowInsets.displayCutout
    val frameInsets = if (componentBounds == null && useWindowComponentBounds) {
        LocalWindowComponentFrame.current?.insets
    } else {
        null
    }
    val safeInsets = remember(systemBars, displayCutout, frameInsets) {
        val base = systemBars.union(displayCutout)
        if (frameInsets != null) base.union(frameInsets) else base
    }
    val windowInfo = LocalWindowInfo.current

    val fractionProgress = remember { Animatable(0f) }
    val alphaProgress = remember { Animatable(0f) }
    val dimProgress = remember { Animatable(0f) }
    val backProgress = remember { Animatable(0f) }
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    val currentOnDismissFinished by rememberUpdatedState(onDismissFinished)
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(show) {
        if (show) {
            internalVisible.value = true
            backProgress.snapTo(0f)
            launch { fractionProgress.animateTo(1f, ListPopupDefaults.FractionAnimationSpec) }
            launch { alphaProgress.animateTo(1f, ListPopupDefaults.AlphaEnterAnimationSpec) }
            if (enableWindowDim) {
                launch { dimProgress.animateTo(1f, ListPopupDefaults.DimEnterAnimationSpec) }
            }
        } else {
            if (!internalVisible.value) return@LaunchedEffect
            launch { fractionProgress.animateTo(0f, ListPopupDefaults.FractionAnimationSpec) }
            if (enableWindowDim) {
                launch { dimProgress.animateTo(0f, ListPopupDefaults.DimExitAnimationSpec) }
            }
            // Alpha controls the master timing: once content fades out, unmount immediately.
            alphaProgress.animateTo(0f, ListPopupDefaults.AlphaExitAnimationSpec)
            // Force-settle remaining tracks so the next enter starts from a clean zero baseline.
            fractionProgress.snapTo(0f)
            alphaProgress.snapTo(0f)
            dimProgress.snapTo(0f)
            backProgress.snapTo(0f)
            internalVisible.value = false
            currentOnDismissFinished?.invoke()
        }
    }
    var parentBounds by remember { mutableStateOf(IntRect.Zero) }

    Spacer(
        modifier = Modifier
            .onGloballyPositioned { childCoordinates ->
                childCoordinates.parentLayoutCoordinates?.let { parentLayoutCoordinates ->
                    val positionInWindow = parentLayoutCoordinates.positionInWindow()
                    parentBounds = IntRect(
                        left = positionInWindow.x.toInt(),
                        top = positionInWindow.y.toInt(),
                        right = positionInWindow.x.toInt() + parentLayoutCoordinates.size.width,
                        bottom = positionInWindow.y.toInt() + parentLayoutCoordinates.size.height,
                    )
                }
            },
    )

    if (parentBounds == IntRect.Zero) return

    val placement = remember {
        val initialPosition = PopupLayoutPosition(showBelow = true, showAbove = false, isRightAligned = false)
        PopupPlacementHolder(initialPosition, resolveLocalTransformOrigin(initialPosition))
    }
    val requestDismiss: () -> Unit = remember {
        { currentOnDismiss?.invoke() }
    }

    popupHost(internalVisible.value) {
        val navigationEventState = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
        NavigationBackHandler(
            state = navigationEventState,
            isBackEnabled = show,
            onBackCancelled = {
                coroutineScope.launch {
                    backProgress.animateTo(0f, ListPopupDefaults.ResetAnimationSpec)
                }
            },
            onBackCompleted = { requestDismiss() },
        )

        LaunchedEffect(Unit) {
            // Collect inside a single coroutine so the per-frame `transitionState` ticks during a
            // back gesture do not cancel/relaunch the LaunchedEffect on every progress update.
            snapshotFlow { navigationEventState.transitionState }
                .collect { transitionState ->
                    if (
                        transitionState is NavigationEventTransitionState.InProgress &&
                        transitionState.direction == NavigationEventTransitionState.TRANSITIONING_BACK
                    ) {
                        backProgress.snapTo(transitionState.latestEvent.progress)
                    }
                }
        }

        var hostOrigin by remember { mutableStateOf(Offset.Zero) }

        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            if (enableWindowDim) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = dimProgress.value * (1f - backProgress.value)
                        }
                        .background(MiuixTheme.colorScheme.windowDimming),
                )
            }
            Box(
                modifier = popupModifier
                    .fillMaxSize()
                    .onGloballyPositioned { hostOrigin = it.positionInWindow() }
                    .then(
                        if (show) {
                            Modifier.pointerInput(Unit) {
                                detectTapGestures(
                                    onTap = { requestDismiss() },
                                )
                            }
                        } else {
                            Modifier
                        },
                    )
                    .layout { measurable, constraints ->
                        val systemBounds = windowInsetsBounds(safeInsets, windowInfo.containerSize, this, layoutDirection)
                        val windowBounds = if (componentBounds != null) {
                            intersectIntRect(systemBounds, componentBounds)
                        } else {
                            systemBounds
                        }
                        val margins = popupPositionProvider.getMargins()
                        val popupMargin = IntRect(
                            left = margins.calculateLeftPadding(layoutDirection).roundToPx(),
                            top = margins.calculateTopPadding().roundToPx(),
                            right = margins.calculateRightPadding(layoutDirection).roundToPx(),
                            bottom = margins.calculateBottomPadding().roundToPx(),
                        )
                        val hostX = hostOrigin.x.toInt()
                        val hostY = hostOrigin.y.toInt()
                        val hostBounds = IntRect(
                            left = hostX,
                            top = hostY,
                            right = hostX + constraints.maxWidth,
                            bottom = hostY + constraints.maxHeight,
                        )
                        val placementBounds = intersectIntRect(windowBounds, hostBounds)
                        val minHeightPx = ListPopupDefaults.MinPopupHeight.roundToPx()
                        val requestedMaxHeight = maxHeight?.roundToPx()
                        val resolvedMaxHeight = if (constrainHeightToViewport) {
                            popupHeightLimit(placementBounds.height, popupMargin, constraints.maxHeight, minHeightPx, requestedMaxHeight)
                        } else if (requestedMaxHeight != null) {
                            requestedMaxHeight.coerceAtLeast(minHeightPx).coerceAtMost(placementBounds.height)
                        } else {
                            (placementBounds.height - popupMargin.top - popupMargin.bottom).coerceAtLeast(0)
                        }
                        val maxWidthPx = (placementBounds.width - popupMargin.left - popupMargin.right)
                            .coerceAtLeast(0)
                            .coerceAtMost(constraints.maxWidth)
                        val placeable = measurable.measure(
                            constraints.copy(
                                maxHeight = resolvedMaxHeight,
                                minHeight = minOf(minHeightPx, resolvedMaxHeight),
                                maxWidth = maxWidthPx,
                                minWidth = minWidth.roundToPx().coerceAtMost(maxWidthPx),
                            ),
                        )
                        val measuredSize = IntSize(placeable.width, placeable.height)

                        val calculatedOffset = popupPositionProvider.calculatePosition(
                            parentBounds,
                            placementBounds,
                            layoutDirection,
                            measuredSize,
                            popupMargin,
                            alignment,
                        )

                        val resolvedPos = resolvePopupLayoutPosition(parentBounds, measuredSize, calculatedOffset)
                        val resolvedOrigin = resolveLocalTransformOrigin(resolvedPos)
                        if (placement.popupLayoutPosition != resolvedPos) {
                            placement.popupLayoutPosition = resolvedPos
                        }
                        if (placement.localTransformOrigin != resolvedOrigin) {
                            placement.localTransformOrigin = resolvedOrigin
                        }

                        layout(constraints.maxWidth, constraints.maxHeight) {
                            val hostPos = coordinates?.positionInWindow() ?: hostOrigin
                            val adjustedOffset = IntOffset(
                                x = calculatedOffset.x - hostPos.x.toInt(),
                                y = calculatedOffset.y - hostPos.y.toInt(),
                            )
                            placeable.place(adjustedOffset)
                        }
                    },
            ) {
                ProvidePopupContentInteractive(interactive = show) {
                    ListPopupContentImpl(
                        fractionProgress = { fractionProgress.value * (1f - backProgress.value) },
                        alphaProgress = { alphaProgress.value * (1f - backProgress.value) },
                        popupLayoutPosition = { placement.popupLayoutPosition },
                        localTransformOrigin = { placement.localTransformOrigin },
                        modifier = rememberInertPopupModifier(interactive = show),
                        content = {
                            CompositionLocalProvider(LocalDismissState provides requestDismiss) {
                                content()
                            }
                        },
                    )
                }
            }
        }
    }
}

internal fun popupHeightLimit(
    windowHeight: Int,
    margin: IntRect,
    hostHeight: Int,
    preferredMinHeight: Int,
    requestedMaxHeight: Int?,
): Int {
    val availableHeight = (minOf(windowHeight, hostHeight) - margin.top - margin.bottom).coerceAtLeast(0)
    val preferredHeight = requestedMaxHeight?.coerceAtLeast(preferredMinHeight) ?: availableHeight
    return minOf(availableHeight, preferredHeight)
}
