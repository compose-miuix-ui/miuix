// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.layout

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.squircle.SquircleDefaults
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStyleModifierSet
import top.yukonga.miuix.kmp.style.MiuixStylePartKey
import top.yukonga.miuix.kmp.style.MiuixStyleProperties
import top.yukonga.miuix.kmp.style.MiuixStyleResolver
import top.yukonga.miuix.kmp.style.ProvideMiuixStyleContent
import top.yukonga.miuix.kmp.style.bindMiuixStyleResolver
import top.yukonga.miuix.kmp.style.brushOrNull
import top.yukonga.miuix.kmp.style.contentPaddingValues
import top.yukonga.miuix.kmp.style.rememberMiuixStyle
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStylePartResolver
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixPopupUtils.Companion.DialogLayout
import top.yukonga.miuix.kmp.window.WindowBottomSheet
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.abs

internal interface BottomSheetNestedScrollConnection : NestedScrollConnection {
    fun canConsumePostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Boolean
}

internal val LocalBottomSheetNestedScrollConnection = staticCompositionLocalOf<BottomSheetNestedScrollConnection?> { null }

/**
 * Shared overlay-hosted bottom sheet layout supporting an overlaid header over scrollable content.
 *
 * Styles are merged from [BottomSheetDefaults.DefaultStyle] -> `MiuixTheme.styles.bottomSheet` ->
 * [style]. With [overlayHeader], the header and body take their horizontal and bottom padding from
 * the style's `contentPadding`.
 *
 * @param show Whether the bottom sheet is shown.
 * @param modifier The modifier applied to the sheet panel.
 * @param title Optional title.
 * @param startAction Optional leading header action.
 * @param endAction Optional trailing header action.
 * @param headerBottomContent Content pinned below the title inside the header.
 * @param enableWindowDim Whether to dim the window behind the sheet.
 * @param sheetMaxWidth The maximum width of the sheet.
 * @param onDismissRequest Called on an allowed outside tap, drag dismissal or back gesture.
 * @param onDismissFinished Called after the hide animation completes.
 * @param outsideMargin The margin outside the sheet.
 * @param defaultWindowInsetsPadding Whether to apply default window insets padding.
 * @param allowDismiss Whether the sheet may be dismissed.
 * @param enableNestedScroll Whether child scrolling can transfer motion to the sheet.
 * @param renderInRootScaffold Whether the outermost Scaffold hosts the sheet.
 * @param dimColor The window dim color.
 * @param motion The open, close and settle motion.
 * @param overlayHeader Whether the header overlays the scrolling body.
 * @param surface Optional replacement for the default surface, including the overscroll fill.
 * @param foregroundSurface Optional foreground modifier drawn above the header and body.
 * @param headerBackground Optional content drawn behind the overlaid header.
 * @param bodyModifier Optional modifier applied to the body.
 * @param backgroundModifier Optional modifier applied to the sheet background surface.
 * @param scrollOffset External scroll offset in pixels; `null` tracks nested scroll.
 * @param style The [MiuixStyle] for the sheet: background, top `cornerRadius`, `contentPadding`,
 *   and `BottomSheetDefaults.TitlePart` / `DragHandlePart` colors.
 * @param content The sheet content, receiving the overlaid header's height as top padding.
 */
@Composable
fun BottomSheetOverlayLayout(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    headerBottomContent: @Composable () -> Unit = {},
    enableWindowDim: Boolean = true,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    renderInRootScaffold: Boolean = true,
    dimColor: Color = MiuixTheme.colorScheme.windowDimming,
    motion: SheetMotion = SheetMotion.Default,
    overlayHeader: Boolean = false,
    surface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    foregroundSurface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    headerBackground: (@Composable (scrollOffset: () -> Float, headerHeightPx: () -> Int) -> Unit)? = null,
    bodyModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    backgroundModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    scrollOffset: (() -> Float)? = null,
    style: MiuixStyle = MiuixStyle,
    content: @Composable (PaddingValues) -> Unit,
) {
    BottomSheetOverlayLayoutImpl(
        show = show,
        modifier = modifier,
        title = title,
        startAction = startAction,
        endAction = endAction,
        headerBottomContent = headerBottomContent,
        enableWindowDim = enableWindowDim,
        sheetMaxWidth = sheetMaxWidth,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        renderInRootScaffold = renderInRootScaffold,
        dimColor = dimColor,
        motion = motion,
        overlayHeader = overlayHeader,
        surface = surface,
        foregroundSurface = foregroundSurface,
        headerBackground = headerBackground,
        bodyModifier = bodyModifier,
        backgroundModifier = backgroundModifier,
        scrollOffset = scrollOffset,
        style = style,
        content = content,
    )
}

/**
 * [BottomSheetOverlayLayout] with the [BottomSheetSurfaceScope.cornerRadius] given to custom
 * surfaces, for the deprecated overloads that still take a `cornerRadius`.
 */
@Composable
internal fun BottomSheetOverlayLayoutImpl(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    headerBottomContent: @Composable () -> Unit = {},
    enableWindowDim: Boolean = true,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    renderInRootScaffold: Boolean = true,
    dimColor: Color = MiuixTheme.colorScheme.windowDimming,
    motion: SheetMotion = SheetMotion.Default,
    overlayHeader: Boolean = false,
    surface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    foregroundSurface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    headerBackground: (@Composable (scrollOffset: () -> Float, headerHeightPx: () -> Int) -> Unit)? = null,
    bodyModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    backgroundModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    scrollOffset: (() -> Float)? = null,
    style: MiuixStyle = MiuixStyle,
    cornerRadius: Dp = BottomSheetDefaults.cornerRadius,
    content: @Composable (PaddingValues) -> Unit,
) {
    BottomSheetContentLayout(
        show = show,
        sheetMaxWidth = sheetMaxWidth,
        outsideMargin = outsideMargin,
        popupHost = { visible, hostContent ->
            val visibleState = remember { mutableStateOf(false) }
            SideEffect { visibleState.value = visible }
            DialogLayout(
                visible = visibleState,
                enableWindowDim = false,
                enterTransition = EnterTransition.None,
                exitTransition = ExitTransition.None,
                enableAutoLargeScreen = false,
                renderInRootScaffold = renderInRootScaffold,
            ) {
                hostContent()
            }
        },
        modifier = modifier,
        title = title,
        startAction = startAction,
        endAction = endAction,
        headerBottomContent = headerBottomContent,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        dimColor = dimColor,
        motion = motion,
        surface = surface,
        overlayHeader = overlayHeader,
        foregroundSurface = foregroundSurface,
        headerBackground = headerBackground,
        backgroundModifier = backgroundModifier,
        bodyModifier = bodyModifier,
        scrollOffset = scrollOffset,
        paddedContent = content,
        style = style,
        cornerRadius = cornerRadius,
        content = {},
    )
}

/**
 * Internal shared layout logic for [OverlayBottomSheet] and [WindowBottomSheet].
 *
 * @param show Whether the bottom sheet is currently shown.
 * @param sheetMaxWidth The maximum width of the bottom sheet.
 * @param outsideMargin The margin outside the bottom sheet.
 * @param popupHost A composable that provides the container (e.g., DialogLayout or Dialog).
 *   It receives the visibility state and the inner content composable.
 * @param modifier The modifier to be applied to the bottom sheet content.
 * @param title Optional title to display at the top of the bottom sheet.
 * @param startAction Optional [Composable] to display on the start side of the title.
 * @param endAction Optional [Composable] to display on the end side of the title.
 * @param headerBottomContent Optional content pinned below the title inside the header.
 * @param enableWindowDim Whether to dim the window behind the bottom sheet.
 * @param cornerRadius Corner radius passed into [BottomSheetSurfaceScope] when [surface] is set.
 * @param onDismissRequest The callback when the user tries to dismiss the bottom sheet.
 * @param onDismissFinished Invoked when the hide animation completes; not invoked if the hide
 *   is canceled mid-flight (e.g., by [show] toggling back to true).
 * @param defaultWindowInsetsPadding Whether to apply default window insets padding.
 * @param allowDismiss Whether to allow dismissing the sheet via drag or back gesture.
 * @param enableNestedScroll Whether to enable nested scrolling for the content.
 * @param topInset Optional top inset override. If null, calculated from window insets.
 * @param dimColor The unanimated dimming color.
 * @param motion The enter, exit and settle motion.
 * @param surface Optional replacement for the default surface, including the overscroll fill.
 * @param overlayHeader Whether the header overlays [paddedContent] instead of stacking above it.
 * @param foregroundSurface Optional foreground modifier drawn above the header and body (e.g. edge stroke).
 * @param headerBackground Optional background drawn behind the overlaid header.
 * @param backgroundModifier Optional modifier applied to the sheet background surface.
 * @param scrollOffset Optional external scroll offset in pixels; `null` tracks nested scroll automatically.
 * @param bodyModifier Optional modifier applied to the scrollable body container.
 * @param paddedContent Optional content receiving the measured top header padding as [PaddingValues].
 * @param style [MiuixStyle] overrides applied on top of [BottomSheetDefaults.DefaultStyle] and
 *   `MiuixTheme.styles.bottomSheet`.
 * @param content The content of the bottom sheet.
 */
@Suppress("ktlint:compose:modifier-not-used-at-root")
@Composable
internal fun BottomSheetContentLayout(
    show: Boolean,
    sheetMaxWidth: Dp,
    outsideMargin: DpSize,
    popupHost: @Composable (visible: Boolean, content: @Composable () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    headerBottomContent: @Composable () -> Unit = {},
    enableWindowDim: Boolean = true,
    cornerRadius: Dp = BottomSheetDefaults.cornerRadius,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    defaultWindowInsetsPadding: Boolean = true,
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    topInset: Dp? = null,
    dimColor: Color = MiuixTheme.colorScheme.windowDimming,
    motion: SheetMotion = SheetMotion.Default,
    surface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    overlayHeader: Boolean = false,
    foregroundSurface: (@Composable BottomSheetSurfaceScope.() -> Modifier)? = null,
    headerBackground: (@Composable (scrollOffset: () -> Float, headerHeightPx: () -> Int) -> Unit)? = null,
    backgroundModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    scrollOffset: (() -> Float)? = null,
    bodyModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    paddedContent: (@Composable (PaddingValues) -> Unit)? = null,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
) {
    val animationProgress = remember { Animatable(0f, visibilityThreshold = SHEET_PROGRESS_THRESHOLD) }
    // The scrim fades on its own timing, independent of the slide spring.
    val dimProgress = remember { Animatable(0f) }
    val dragOffsetY = remember { Animatable(0f) }
    val dimAlpha = remember { mutableFloatStateOf(1f) }
    val currentOnDismissFinished by rememberUpdatedState(onDismissFinished)
    val currentMotion by rememberUpdatedState(motion)
    val internalVisible = remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val windowInfo = LocalWindowInfo.current
    val sheetHeightPx = remember { mutableIntStateOf(0) }

    LaunchedEffect(show) {
        val motionAtStart = currentMotion
        if (show) {
            internalVisible.value = true
            dragOffsetY.snapTo(0f)
            dimAlpha.floatValue = 1f
            launch { dimProgress.animateTo(1f, SheetDimEnterSpec) }
            animationProgress.animateTo(
                targetValue = 1f,
                animationSpec = SheetSlideSpec,
            )
        } else {
            if (!internalVisible.value) return@LaunchedEffect
            val sheetHeight = sheetHeightPx.intValue.toFloat()
            val containerHeight = with(density) { windowInfo.containerDpSize.height.toPx() }
            val oneDpPx = with(density) { 1.dp.toPx() }
            // The settle spring can cross zero while the sheet is still visible.
            val offScreenThreshold = if (sheetHeight > 0f) sheetHeight else containerHeight
            val draggedOffScreen = offScreenThreshold > 0f && dragOffsetY.value >= offScreenThreshold
            if (!draggedOffScreen && dragOffsetY.value > 0f) {
                dragOffsetY.stop()
            }
            val offScreenTarget = if (sheetHeight > 0f && containerHeight > 0f) {
                val distance = if (motionAtStart.isGlass) sheetHeight else containerHeight
                val remainingTravel = (sheetHeight - dragOffsetY.value.coerceAtLeast(0f) - oneDpPx).coerceAtLeast(0f)
                ((distance - remainingTravel) / distance).coerceIn(0f, 1f)
            } else {
                null
            }
            val exitMs = if (draggedOffScreen) {
                0
            } else if (offScreenTarget != null) {
                findExitThresholdMillis(
                    animationSpec = SheetSlideSpec,
                    initialValue = animationProgress.value,
                    targetThreshold = offScreenTarget,
                    initialVelocity = animationProgress.velocity,
                )
            } else {
                null
            }
            val dimJob = launch { dimProgress.animateTo(0f, motionAtStart.dimExitSpec(exitMs)) }
            if (draggedOffScreen) {
                animationProgress.snapTo(0f)
            } else if (offScreenTarget != null) {
                val slideJob = launch {
                    animationProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = SheetSlideSpec,
                    )
                }
                snapshotFlow { animationProgress.value <= offScreenTarget }.first { it }
                slideJob.cancel()
                animationProgress.snapTo(0f)
            } else {
                // Sheet was never measured — animate normally
                animationProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = SheetSlideSpec,
                )
            }
            dimJob.cancel()
            dimProgress.snapTo(0f)
            dimAlpha.floatValue = 1f
            internalVisible.value = false
            currentOnDismissFinished?.invoke()
        }
    }

    if (!show && !internalVisible.value) return

    val coroutineScope = rememberCoroutineScope()
    // Read during layout and drawing only, so the per-frame slide never recomposes the sheet.
    val slideOffsetPx: () -> Float = remember(density, windowInfo) {
        {
            currentMotion.slideOffset(
                progress = animationProgress.value,
                sheetHeightPx = sheetHeightPx.intValue.toFloat(),
                containerHeightPx = with(density) { windowInfo.containerDpSize.height.toPx() },
            )
        }
    }
    val scrimColor = remember(dimColor, enableWindowDim, dimAlpha, dimProgress) {
        computedStateOf {
            if (enableWindowDim) {
                dimColor.copy(alpha = (dimColor.alpha * dimAlpha.floatValue * dimProgress.value).coerceIn(0f, 1f))
            } else {
                Color.Transparent
            }
        }
    }
    val surfaceScope = remember(cornerRadius, scrimColor) {
        BottomSheetSurfaceScope(cornerRadius, scrimColor, isOverscroll = false)
    }
    val dragSnapChannel = remember { Channel<Float>(capacity = Channel.CONFLATED) }
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)

    val requestDismiss: () -> Unit = remember {
        { currentOnDismissRequest?.invoke() }
    }

    val resetGesture: suspend () -> Unit = remember {
        {
            dragOffsetY.animateTo(0f, animationSpec = tween(durationMillis = 150))
            animate(dimAlpha.floatValue, 1f, animationSpec = tween(durationMillis = 150)) { value, _ ->
                dimAlpha.floatValue = value
            }
        }
    }

    LaunchedEffect(dragOffsetY) {
        for (target in dragSnapChannel) dragOffsetY.snapTo(target)
    }

    popupHost(internalVisible.value) {
        val navigationEventState = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
        NavigationBackHandler(
            state = navigationEventState,
            isBackEnabled = show,
            onBackCancelled = { coroutineScope.launch { resetGesture() } },
            onBackCompleted = {
                if (allowDismiss) {
                    coroutineScope.launch {
                        val windowHeightPx = with(density) { windowInfo.containerDpSize.height.toPx() }
                        animateDismissOffScreen(
                            dragOffsetY = dragOffsetY,
                            sheetHeightPx = sheetHeightPx.intValue,
                            windowHeightPx = windowHeightPx,
                            dimAlpha = dimAlpha,
                            animationSpec = currentMotion.dragDismissSpec(),
                        ) {
                            requestDismiss()
                        }
                    }
                } else {
                    coroutineScope.launch { resetGesture() }
                }
            },
        )

        LaunchedEffect(allowDismiss) {
            // Collect inside a single coroutine so the per-frame `transitionState` ticks during a
            // back gesture do not cancel/relaunch the LaunchedEffect on every progress update.
            snapshotFlow { navigationEventState.transitionState }
                .collect { transitionState ->
                    if (
                        transitionState is NavigationEventTransitionState.InProgress &&
                        transitionState.direction == NavigationEventTransitionState.TRANSITIONING_BACK
                    ) {
                        val maxOffset = if (sheetHeightPx.intValue > 0) sheetHeightPx.intValue.toFloat() else 500f
                        val offset = transitionState.latestEvent.progress * maxOffset
                        val finalOffset = if (!allowDismiss) offset * 0.1f else offset
                        dragSnapChannel.trySend(finalOffset)
                        if (allowDismiss) dimAlpha.floatValue = 1f - transitionState.latestEvent.progress
                    }
                }
        }

        if (enableWindowDim) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(scrimColor.value)
                    },
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                // Key on `allowDismiss` so the gesture coroutine restarts with the latest closure
                // when the consumer toggles it; otherwise the in-flight detector keeps the stale value.
                .pointerInput(allowDismiss) {
                    detectTapGestures(
                        onTap = {
                            if (allowDismiss) {
                                requestDismiss()
                            }
                        },
                    )
                }
                .semantics {
                    if (allowDismiss) {
                        onClick(label = "Dismiss") {
                            requestDismiss()
                            true
                        }
                    }
                },
            contentAlignment = Alignment.BottomCenter,
        ) {
            // Must precede the user modifier: draw modifiers before a graphicsLayer don't follow its transform (issue #373).
            val sheetModifier = Modifier
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    layout(placeable.width, placeable.height) {
                        val offsetY = (slideOffsetPx() + dragOffsetY.value).fastRoundToInt().coerceAtLeast(0)
                        placeable.placeRelative(0, offsetY)
                    }
                }
                .then(modifier)

            BottomSheetContent(
                title = title,
                sheetMaxWidth = sheetMaxWidth,
                outsideMargin = outsideMargin,
                defaultWindowInsetsPadding = defaultWindowInsetsPadding,
                allowDismiss = allowDismiss,
                sheetHeightPx = sheetHeightPx,
                dragOffsetY = dragOffsetY,
                dimAlpha = dimAlpha,
                dragSnapChannel = dragSnapChannel,
                motion = motion,
                slideOffsetPx = slideOffsetPx,
                onDismissRequest = {
                    if (allowDismiss) {
                        requestDismiss()
                    }
                },
                modifier = sheetModifier,
                topInset = topInset,
                enableNestedScroll = enableNestedScroll,
                surface = surface?.let { sheetSurface -> { sheetSurface(rememberStyledSurfaceScope(surfaceScope)) } },
                overlayHeader = overlayHeader,
                foregroundSurface = foregroundSurface?.let { sheetForeground ->
                    { sheetForeground(rememberStyledSurfaceScope(surfaceScope)) }
                },
                headerBackground = headerBackground,
                backgroundModifier = backgroundModifier,
                bodyModifier = bodyModifier,
                paddedContent = paddedContent?.let { body ->
                    { innerPadding ->
                        CompositionLocalProvider(LocalDismissState provides requestDismiss) {
                            body(innerPadding)
                        }
                    }
                },
                headerBottomContent = headerBottomContent,
                startAction = startAction?.let { action ->
                    { CompositionLocalProvider(LocalDismissState provides requestDismiss) { action() } }
                },
                endAction = endAction?.let { action ->
                    { CompositionLocalProvider(LocalDismissState provides requestDismiss) { action() } }
                },
                style = style,
                content = {
                    CompositionLocalProvider(LocalDismissState provides requestDismiss) {
                        content()
                    }
                },
                scrollOffset = scrollOffset,
            )
        }
    }
}

@Composable
internal fun BottomSheetContent(
    title: String?,
    sheetMaxWidth: Dp,
    outsideMargin: DpSize,
    defaultWindowInsetsPadding: Boolean,
    allowDismiss: Boolean,
    sheetHeightPx: MutableIntState,
    dragOffsetY: Animatable<Float, *>,
    dimAlpha: MutableFloatState,
    dragSnapChannel: Channel<Float>,
    onDismissRequest: (() -> Unit)?,
    modifier: Modifier = Modifier,
    motion: SheetMotion = SheetMotion.Default,
    slideOffsetPx: () -> Float = { 0f },
    headerBottomContent: @Composable () -> Unit = {},
    topInset: Dp? = null,
    enableNestedScroll: Boolean = true,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    surface: (@Composable () -> Modifier)? = null,
    scrollOffset: (() -> Float)? = null,
    overlayHeader: Boolean = false,
    foregroundSurface: (@Composable () -> Modifier)? = null,
    headerBackground: (@Composable (scrollOffset: () -> Float, headerHeightPx: () -> Int) -> Unit)? = null,
    backgroundModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    bodyModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    paddedContent: (@Composable (PaddingValues) -> Unit)? = null,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val windowInfo = LocalWindowInfo.current
    val windowHeight = windowInfo.containerDpSize.height
    // Do NOT use windowHeight as a remember key — IME resize would recreate handlers and trigger dismiss.
    val currentWindowHeight by rememberUpdatedState(windowHeight)
    val coroutineScope = rememberCoroutineScope()
    val currentMotion by rememberUpdatedState(motion)

    val settlingJob = remember { mutableStateOf<Job?>(null) }
    val isSettling = remember { mutableStateOf(false) }
    val calculatedTopInset = topInset ?: with(density) {
        maxOf(
            WindowInsets.statusBars.getTop(this),
            WindowInsets.captionBar.getTop(this),
            WindowInsets.displayCutout.getTop(this),
        ).toDp()
    }

    val calculateNewOffset = remember(allowDismiss) {
        { current: Float, delta: Float ->
            val newOffset = current + delta
            if (newOffset < 0) {
                val dampingFactor = 0.1f
                (current + delta * dampingFactor).coerceAtMost(0f)
            } else if (newOffset >= 0 && !allowDismiss) {
                val dampingFactor = 0.1f
                val dampedAmount = if (delta > 0) delta * dampingFactor else delta
                (current + dampedAmount).coerceAtLeast(0f)
            } else {
                newOffset
            }
        }
    }

    val updateDimAlpha = remember(allowDismiss) {
        { offset: Float ->
            val thresholdPx = if (sheetHeightPx.intValue > 0) sheetHeightPx.intValue.toFloat() else 500f
            val alpha = if (offset >= 0 && allowDismiss) {
                1f - (offset / thresholdPx).coerceIn(0f, 1f)
            } else {
                1f
            }
            dimAlpha.floatValue = alpha
        }
    }

    // Settlement logic
    val performSettle: (Float) -> Unit = remember(allowDismiss, density) {
        { velocity ->
            settlingJob.value?.cancel()
            isSettling.value = true
            settlingJob.value = coroutineScope.launch {
                val currentOffset = dragOffsetY.value
                val dismissThresholdPx = with(density) { 150.dp.toPx() }
                // Convert the density-independent threshold to gesture velocity units (px/s).
                val velocityThresholdPx = with(density) { 800.dp.toPx() }
                val windowHeightPx = with(density) { currentWindowHeight.toPx() }

                val shouldDismiss = allowDismiss && (
                    (velocity > velocityThresholdPx) ||
                        (currentOffset > dismissThresholdPx && velocity > -velocityThresholdPx)
                    )

                try {
                    if (shouldDismiss) {
                        if (currentOffset >= windowHeightPx) {
                            onDismissRequest?.invoke()
                        } else {
                            animateDismissOffScreen(
                                dragOffsetY = dragOffsetY,
                                sheetHeightPx = sheetHeightPx.intValue,
                                windowHeightPx = windowHeightPx,
                                dimAlpha = dimAlpha,
                                animationSpec = currentMotion.dragDismissSpec(),
                                velocity = velocity,
                            ) {
                                onDismissRequest?.invoke()
                            }
                        }
                    } else {
                        val effectiveVelocity = if (!allowDismiss && velocity > 0) 0f else velocity
                        dragOffsetY.animateTo(
                            targetValue = 0f,
                            animationSpec = currentMotion.settleSpec(),
                            initialVelocity = effectiveVelocity,
                        ) {
                            updateDimAlpha(value)
                        }
                        dimAlpha.floatValue = 1f
                    }
                } catch (_: CancellationException) {
                    // Animation is interrupted
                } finally {
                    // Reset state after animation completes
                    isSettling.value = false
                }
            }
        }
    }

    val isNestedScrollGestureStarted = remember { mutableStateOf(false) }
    val canDragSheetFromNestedScroll = remember { mutableStateOf(false) }
    val contentScrollOffset = remember { mutableFloatStateOf(0f) }
    val scrollOffsetProvider: () -> Float = remember { { contentScrollOffset.floatValue } }

    fun resetNestedScrollGesture() {
        isNestedScrollGestureStarted.value = false
        canDragSheetFromNestedScroll.value = false
    }

    // Nested scroll logic
    val nestedScrollConnection = remember(enableNestedScroll, allowDismiss, density, overlayHeader) {
        object : BottomSheetNestedScrollConnection {
            override fun canConsumePostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Boolean = enableNestedScroll && allowDismiss && source == NestedScrollSource.UserInput && available.y > 0f &&
                if (isNestedScrollGestureStarted.value) canDragSheetFromNestedScroll.value else abs(consumed.y) < 0.5f

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!enableNestedScroll || source != NestedScrollSource.UserInput) return Offset.Zero

                // Allow interruption whenever settling
                if (isSettling.value) {
                    settlingJob.value?.cancel()
                    isSettling.value = false
                }

                val delta = available.y
                // If the sheet is offset, prioritize restoring its position
                if (delta < 0 && dragOffsetY.value > 0) {
                    val newOffset = calculateNewOffset(dragOffsetY.value, delta).coerceAtLeast(0f)
                    val consumedY = dragOffsetY.value - newOffset
                    if (consumedY != 0f) {
                        dragSnapChannel.trySend(newOffset)
                        updateDimAlpha(newOffset)
                        return Offset(0f, consumedY * -1f)
                    }
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (overlayHeader && scrollOffset == null && consumed.y != 0f && (source == NestedScrollSource.UserInput || source == NestedScrollSource.SideEffect)) {
                    contentScrollOffset.floatValue = (contentScrollOffset.floatValue - consumed.y).coerceAtLeast(0f)
                }
                if (!enableNestedScroll || source != NestedScrollSource.UserInput) return Offset.Zero

                val delta = available.y
                if (!isNestedScrollGestureStarted.value) {
                    isNestedScrollGestureStarted.value = true
                    canDragSheetFromNestedScroll.value = delta > 0 && abs(consumed.y) < 0.5f
                }

                if (canConsumePostScroll(consumed, available, source)) {
                    if (isSettling.value) {
                        settlingJob.value?.cancel()
                        isSettling.value = false
                    }

                    val newOffset = calculateNewOffset(dragOffsetY.value, delta)
                    dragSnapChannel.trySend(newOffset)
                    updateDimAlpha(newOffset)

                    // Dismiss immediately if dragged beyond window height
                    val windowHeightPx = with(density) { currentWindowHeight.toPx() }
                    if (newOffset > windowHeightPx) {
                        performSettle(0f)
                        return available
                    }

                    return available
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                try {
                    if (!enableNestedScroll || isSettling.value) return Velocity.Zero

                    // Take over fling if the sheet is offset.
                    if (dragOffsetY.value > 0) {
                        performSettle(available.y)
                        return available
                    }
                    return Velocity.Zero
                } finally {
                    resetNestedScrollGesture()
                }
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                try {
                    if (!enableNestedScroll || isSettling.value) return Velocity.Zero

                    if (dragOffsetY.value > 0) {
                        performSettle(available.y)
                        return available
                    }
                    return super.onPostFling(consumed, available)
                } finally {
                    resetNestedScrollGesture()
                }
            }
        }
    }

    BottomSheetColumn(
        title = title,
        startAction = startAction,
        endAction = endAction,
        sheetMaxWidth = sheetMaxWidth,
        outsideMargin = outsideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        allowDismiss = allowDismiss,
        windowHeight = windowHeight,
        topInset = calculatedTopInset,
        enableNestedScroll = enableNestedScroll,
        sheetHeightPx = sheetHeightPx,
        slideOffsetPx = slideOffsetPx,
        dragOffsetY = dragOffsetY,
        nestedScrollConnection = nestedScrollConnection,
        coroutineScope = coroutineScope,
        dragSnapChannel = dragSnapChannel,
        headerBottomContent = headerBottomContent,
        onSettle = performSettle,
        onUpdateAlpha = updateDimAlpha,
        modifier = modifier,
        surface = surface,
        overlayHeader = overlayHeader,
        foregroundSurface = foregroundSurface,
        headerBackground = headerBackground,
        backgroundModifier = backgroundModifier,
        bodyModifier = bodyModifier,
        scrollOffset = scrollOffset ?: scrollOffsetProvider,
        style = style,
        content = { innerPadding ->
            CompositionLocalProvider(LocalBottomSheetNestedScrollConnection provides nestedScrollConnection) {
                if (paddedContent != null) {
                    paddedContent(innerPadding)
                } else {
                    content()
                }
            }
        },
    )
}

private enum class BottomSheetOverlaySlot {
    Background,
    Body,
    HeaderBackground,
    Header,
}

@OptIn(ExperimentalFoundationStyleApi::class)
@Suppress("ktlint:compose:modifier-not-used-at-root")
@Composable
private fun BottomSheetColumn(
    title: String?,
    startAction: (@Composable () -> Unit)?,
    endAction: (@Composable () -> Unit)?,
    sheetMaxWidth: Dp,
    outsideMargin: DpSize,
    defaultWindowInsetsPadding: Boolean,
    allowDismiss: Boolean,
    windowHeight: Dp,
    topInset: Dp,
    enableNestedScroll: Boolean,
    sheetHeightPx: MutableIntState,
    slideOffsetPx: () -> Float,
    dragOffsetY: Animatable<Float, *>,
    nestedScrollConnection: NestedScrollConnection,
    coroutineScope: CoroutineScope,
    dragSnapChannel: Channel<Float>,
    onSettle: (velocity: Float) -> Unit,
    onUpdateAlpha: (Float) -> Unit,
    modifier: Modifier = Modifier,
    headerBottomContent: @Composable () -> Unit = {},
    surface: (@Composable () -> Modifier)? = null,
    overlayHeader: Boolean = false,
    foregroundSurface: (@Composable () -> Modifier)? = null,
    headerBackground: (@Composable (scrollOffset: () -> Float, headerHeightPx: () -> Int) -> Unit)? = null,
    backgroundModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    bodyModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    scrollOffset: () -> Float = { 0f },
    style: MiuixStyle = MiuixStyle,
    content: @Composable (PaddingValues) -> Unit,
) {
    val density = LocalDensity.current
    val imeInsets = WindowInsets.ime
    val themeStyle = MiuixTheme.styles.bottomSheet
    val mergedStyle = remember(themeStyle, style) {
        BottomSheetDefaults.DefaultStyle then themeStyle then style
    }
    val styleState = remember { MutableStyleState(null) }
    val rootResolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val rootModifiers = rememberMiuixStyleModifiers(rootResolver)
    val titleResolver = rememberMiuixStylePartResolver(
        style = mergedStyle,
        partKey = BottomSheetDefaults.TitlePart,
        styleState = styleState,
    )
    val dragHandleResolver = rememberMiuixStylePartResolver(
        style = mergedStyle,
        partKey = BottomSheetDefaults.DragHandlePart,
        styleState = styleState,
    )

    CompositionLocalProvider(LocalBottomSheetStyleResolver provides rootResolver) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            val sheetBaseModifier = modifier
                .pointerInput(Unit) { detectTapGestures { /* Consume click */ } }
                .then(if (enableNestedScroll || overlayHeader) Modifier.nestedScroll(nestedScrollConnection) else Modifier)
                .widthIn(max = sheetMaxWidth)
                .fillMaxWidth()
                .wrapContentHeight()
                .onSizeChanged { size ->
                    // Only capture the natural sheet height while the IME is closed and not overscrolling;
                    // otherwise imePadding or overscroll extension would inflate sheetHeightPx.
                    if (imeInsets.getBottom(density) == 0 && dragOffsetY.value >= 0f && slideOffsetPx() >= 0f) {
                        sheetHeightPx.intValue = size.height
                    }
                }
                .then(if (defaultWindowInsetsPadding) Modifier.imePadding() else Modifier)
                .padding(horizontal = outsideMargin.width)

            if (overlayHeader) {
                BottomSheetOverlayColumn(
                    title = title,
                    startAction = startAction,
                    endAction = endAction,
                    headerBottomContent = headerBottomContent,
                    rootResolver = rootResolver,
                    titleResolver = titleResolver,
                    dragHandleResolver = dragHandleResolver,
                    allowDismiss = allowDismiss,
                    windowHeight = windowHeight,
                    topInset = topInset,
                    slideOffsetPx = slideOffsetPx,
                    dragOffsetY = dragOffsetY,
                    coroutineScope = coroutineScope,
                    dragSnapChannel = dragSnapChannel,
                    onSettle = onSettle,
                    onUpdateAlpha = onUpdateAlpha,
                    modifier = sheetBaseModifier,
                    surface = surface,
                    foregroundSurface = foregroundSurface,
                    headerBackground = headerBackground,
                    backgroundModifier = backgroundModifier,
                    bodyModifier = bodyModifier,
                    scrollOffset = scrollOffset,
                    content = content,
                )
            } else {
                BottomSheetStandardColumn(
                    title = title,
                    startAction = startAction,
                    endAction = endAction,
                    headerBottomContent = headerBottomContent,
                    rootResolver = rootResolver,
                    rootModifiers = rootModifiers,
                    titleResolver = titleResolver,
                    dragHandleResolver = dragHandleResolver,
                    allowDismiss = allowDismiss,
                    windowHeight = windowHeight,
                    topInset = topInset,
                    slideOffsetPx = slideOffsetPx,
                    dragOffsetY = dragOffsetY,
                    coroutineScope = coroutineScope,
                    dragSnapChannel = dragSnapChannel,
                    onSettle = onSettle,
                    onUpdateAlpha = onUpdateAlpha,
                    modifier = sheetBaseModifier,
                    surface = surface,
                    content = { content(PaddingValues(0.dp)) },
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
private fun BottomSheetOverlayColumn(
    title: String?,
    startAction: (@Composable () -> Unit)?,
    endAction: (@Composable () -> Unit)?,
    rootResolver: MiuixStyleResolver,
    titleResolver: MiuixStyleResolver,
    dragHandleResolver: MiuixStyleResolver,
    allowDismiss: Boolean,
    windowHeight: Dp,
    topInset: Dp,
    slideOffsetPx: () -> Float,
    dragOffsetY: Animatable<Float, *>,
    coroutineScope: CoroutineScope,
    dragSnapChannel: Channel<Float>,
    onSettle: (velocity: Float) -> Unit,
    onUpdateAlpha: (Float) -> Unit,
    modifier: Modifier = Modifier,
    headerBottomContent: @Composable () -> Unit = {},
    surface: (@Composable () -> Modifier)? = null,
    foregroundSurface: (@Composable () -> Modifier)? = null,
    headerBackground: (@Composable (scrollOffset: () -> Float, headerHeightPx: () -> Int) -> Unit)? = null,
    backgroundModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    bodyModifier: (@Composable (scrollOffset: () -> Float) -> Modifier)? = null,
    scrollOffset: () -> Float = { 0f },
    content: @Composable (PaddingValues) -> Unit,
) {
    val headerHeightPx = remember { mutableIntStateOf(0) }
    val headerHeightProvider: () -> Int = remember { { headerHeightPx.intValue } }
    val contentPadding = remember {
        object : PaddingValues {
            var paddingHolder by mutableStateOf(PaddingValues(0.dp))
            override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp = paddingHolder.calculateLeftPadding(layoutDirection)
            override fun calculateTopPadding(): Dp = paddingHolder.calculateTopPadding()
            override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp = paddingHolder.calculateRightPadding(layoutDirection)
            override fun calculateBottomPadding(): Dp = paddingHolder.calculateBottomPadding()
        }
    }
    val fallbackBgModifier = remember(rootResolver) {
        var lastBg = Color.Transparent
        var lastBrush: Brush? = null
        var lastTopStart = BottomSheetDefaults.cornerRadius
        var lastTopEnd = BottomSheetDefaults.cornerRadius
        var lastExtension = SquircleDefaults.Extension
        Modifier.squircleSurface(
            color = {
                rootResolver.resolve(lastBg) { MiuixStyleProperties.Background.value.asColor() }
                    .also { lastBg = it }
            },
            topStart = {
                rootResolver.resolve(lastTopStart) { MiuixStyleProperties.CornerTopStart.value }
                    .also { lastTopStart = it }
            },
            topEnd = {
                rootResolver.resolve(lastTopEnd) { MiuixStyleProperties.CornerTopEnd.value }
                    .also { lastTopEnd = it }
            },
            bottomEnd = { 0.dp },
            bottomStart = { 0.dp },
            extension = {
                rootResolver.resolve(lastExtension) { MiuixStyleProperties.SquircleExtension.value }
                    .also { lastExtension = it }
            },
            clip = { true },
            brush = {
                rootResolver.resolve(lastBrush) { MiuixStyleProperties.Background.value.brushOrNull() }
                    .also { lastBrush = it }
            },
        )
    }
    // Header and body padding follow the sheet style's contentPadding during layout.
    val headerPadding = remember(rootResolver) { rootResolver.contentPaddingValues(top = false, bottom = false) }
    val bodyPadding = remember(rootResolver) { rootResolver.contentPaddingValues(top = false) }
    val headerContent: @Composable () -> Unit = remember(
        title,
        startAction,
        endAction,
        headerPadding,
        titleResolver,
        dragHandleResolver,
        allowDismiss,
        dragOffsetY,
        coroutineScope,
        dragSnapChannel,
        onSettle,
        onUpdateAlpha,
        headerBottomContent,
    ) {
        {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(headerPadding),
            ) {
                DragHandleArea(
                    dragHandleResolver = dragHandleResolver,
                    allowDismiss = allowDismiss,
                    dragOffsetY = dragOffsetY,
                    coroutineScope = coroutineScope,
                    dragSnapChannel = dragSnapChannel,
                    onSettle = onSettle,
                    onUpdateAlpha = onUpdateAlpha,
                )
                TitleAndActionsRow(
                    title = title,
                    titleResolver = titleResolver,
                    startAction = startAction,
                    endAction = endAction,
                )
                headerBottomContent()
            }
        }
    }
    val bodyContent: @Composable () -> Unit = remember(
        content,
        contentPadding,
        bodyModifier,
        scrollOffset,
        bodyPadding,
    ) {
        {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(bodyModifier?.invoke(scrollOffset) ?: Modifier)
                    .padding(bodyPadding),
            ) {
                content(contentPadding)
            }
        }
    }
    val backgroundContent: @Composable () -> Unit = remember(surface, backgroundModifier, scrollOffset, fallbackBgModifier) {
        {
            Box(
                modifier = Modifier
                    .then(backgroundModifier?.invoke(scrollOffset) ?: Modifier)
                    .then(surface?.invoke() ?: fallbackBgModifier),
            )
        }
    }
    val headerBackgroundContent: @Composable () -> Unit = remember(headerBackground, scrollOffset, headerHeightProvider) {
        {
            headerBackground?.invoke(scrollOffset, headerHeightProvider)
        }
    }
    SubcomposeLayout(
        modifier = modifier
            .bindMiuixStyleResolver(rootResolver)
            .bindMiuixStyleResolver(titleResolver)
            .bindMiuixStyleResolver(dragHandleResolver)
            .then(foregroundSurface?.invoke() ?: Modifier),
    ) { constraints ->
        val contentMaxH = (windowHeight - topInset).roundToPx().coerceAtLeast(0)
        val maxSheetHeight = minOf(constraints.maxHeight, contentMaxH)
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0, maxHeight = maxSheetHeight)

        val headerPlaceable = subcompose(BottomSheetOverlaySlot.Header, headerContent)
            .first()
            .measure(looseConstraints)
        val measuredHeaderHeight = headerPlaceable.height
        if (headerHeightPx.intValue != measuredHeaderHeight) {
            headerHeightPx.intValue = measuredHeaderHeight
        }
        val topPaddingDp = measuredHeaderHeight.toDp()
        if (contentPadding.paddingHolder.calculateTopPadding() != topPaddingDp) {
            contentPadding.paddingHolder = PaddingValues(top = topPaddingDp)
        }

        val bodyPlaceable = subcompose(BottomSheetOverlaySlot.Body, bodyContent)
            .first()
            .measure(looseConstraints)

        val sheetWidth = constraints.constrainWidth(maxOf(headerPlaceable.width, bodyPlaceable.width))
        val bodyHeight = maxOf(measuredHeaderHeight, bodyPlaceable.height).coerceAtMost(maxSheetHeight)
        val extraBottom = (-(slideOffsetPx() + dragOffsetY.value)).fastRoundToInt().coerceAtLeast(0)
        val totalHeight = (bodyHeight + extraBottom).coerceAtMost(constraints.maxHeight)

        val bgPlaceables = subcompose(BottomSheetOverlaySlot.Background, backgroundContent).map {
            it.measure(Constraints.fixed(sheetWidth, totalHeight))
        }
        val headerBgPlaceables = subcompose(BottomSheetOverlaySlot.HeaderBackground, headerBackgroundContent).map {
            it.measure(Constraints(minWidth = sheetWidth, maxWidth = sheetWidth, minHeight = 0, maxHeight = bodyHeight))
        }

        layout(sheetWidth, totalHeight) {
            bgPlaceables.forEach { it.placeRelative(0, 0) }
            bodyPlaceable.placeRelative(0, 0)
            headerBgPlaceables.forEach { it.placeRelative(0, 0) }
            headerPlaceable.placeRelative(0, 0)
        }
    }
}

@Composable
private fun BottomSheetStandardColumn(
    title: String?,
    startAction: (@Composable () -> Unit)?,
    endAction: (@Composable () -> Unit)?,
    rootResolver: MiuixStyleResolver,
    rootModifiers: MiuixStyleModifierSet,
    titleResolver: MiuixStyleResolver,
    dragHandleResolver: MiuixStyleResolver,
    allowDismiss: Boolean,
    windowHeight: Dp,
    topInset: Dp,
    slideOffsetPx: () -> Float,
    dragOffsetY: Animatable<Float, *>,
    coroutineScope: CoroutineScope,
    dragSnapChannel: Channel<Float>,
    onSettle: (velocity: Float) -> Unit,
    onUpdateAlpha: (Float) -> Unit,
    modifier: Modifier = Modifier,
    headerBottomContent: @Composable () -> Unit = {},
    surface: (@Composable () -> Modifier)? = null,
    content: @Composable () -> Unit,
) {
    val surfaceModifier = if (surface != null) {
        Modifier
            .bindMiuixStyleResolver(rootResolver)
            .then(surface.invoke())
    } else {
        Modifier
            .then(rootModifiers.outer)
            .then(rootModifiers.overlay)
    }
    Column(
        modifier = modifier
            .then(surfaceModifier)
            .bindMiuixStyleResolver(titleResolver)
            .bindMiuixStyleResolver(dragHandleResolver)
            .layout { measurable, constraints ->
                val contentMaxH = (windowHeight - topInset).roundToPx().coerceAtLeast(0)
                val contentConstraints = constraints.copy(
                    maxHeight = minOf(constraints.maxHeight, contentMaxH),
                )
                val placeable = measurable.measure(contentConstraints)
                val extraBottom = (-(slideOffsetPx() + dragOffsetY.value)).fastRoundToInt().coerceAtLeast(0)
                layout(placeable.width, (placeable.height + extraBottom).coerceAtMost(constraints.maxHeight)) {
                    placeable.placeRelative(0, 0)
                }
            }
            .then(rootModifiers.contentPadding),
    ) {
        DragHandleArea(
            dragHandleResolver = dragHandleResolver,
            allowDismiss = allowDismiss,
            dragOffsetY = dragOffsetY,
            coroutineScope = coroutineScope,
            dragSnapChannel = dragSnapChannel,
            onSettle = onSettle,
            onUpdateAlpha = onUpdateAlpha,
        )

        TitleAndActionsRow(
            title = title,
            titleResolver = titleResolver,
            startAction = startAction,
            endAction = endAction,
        )
        headerBottomContent()

        content()
    }
}

private fun CoroutineScope.animateHandlePressDown(
    pressScale: Animatable<Float, *>,
    pressWidth: Animatable<Float, *>,
) {
    launch { pressScale.animateTo(targetValue = 1.15f, animationSpec = tween(durationMillis = 100)) }
    launch { pressWidth.animateTo(targetValue = 55f, animationSpec = tween(durationMillis = 100)) }
}

private fun CoroutineScope.animateHandlePressRelease(
    pressScale: Animatable<Float, *>,
    pressWidth: Animatable<Float, *>,
) {
    launch { pressScale.animateTo(targetValue = 1f, animationSpec = tween(durationMillis = 150)) }
    launch { pressWidth.animateTo(targetValue = 45f, animationSpec = tween(durationMillis = 150)) }
}

/**
 * Drag handle strip at the top of the sheet. Animates a press scale/width when the user
 * touches or drags the handle, and forwards drag amounts into [dragSnapChannel].
 *
 * Press/release scaling is delegated to [animateHandlePressDown] / [animateHandlePressRelease]
 * so the same launch-pair is not rewritten in each of the four entry points
 * (tap-press, tap-release, drag-start, drag-stop).
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
private fun DragHandleArea(
    dragHandleResolver: MiuixStyleResolver,
    allowDismiss: Boolean,
    dragOffsetY: Animatable<Float, *>,
    coroutineScope: CoroutineScope,
    dragSnapChannel: Channel<Float>,
    onSettle: (velocity: Float) -> Unit,
    onUpdateAlpha: (Float) -> Unit,
) {
    val isPressing = remember { mutableFloatStateOf(0f) }
    val pressScale = remember { Animatable(1f) }
    val pressWidth = remember { Animatable(45f) }
    val handleShape = remember { RoundedCornerShape(2.dp) }
    val handleDrawModifier = remember(dragHandleResolver, isPressing) {
        var lastColor = Color.Transparent
        Modifier.drawBehind {
            val baseColor = dragHandleResolver.resolve(lastColor) {
                MiuixStyleProperties.ContentColor.value
            }.also { lastColor = it }.takeOrElse { Color.Transparent }
            val pressedAlpha = (baseColor.alpha * 1.75f).coerceAtMost(1f)
            val handleAlpha = lerp(baseColor.alpha, pressedAlpha, isPressing.floatValue)
            drawRect(baseColor.copy(alpha = handleAlpha))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .pointerHoverIcon(PointerIcon.Hand)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressing.floatValue = 1f
                        coroutineScope.animateHandlePressDown(pressScale, pressWidth)
                        val released = tryAwaitRelease()
                        if (released) {
                            isPressing.floatValue = 0f
                            coroutineScope.animateHandlePressRelease(pressScale, pressWidth)
                        }
                    },
                )
            }
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { dragAmount ->
                    val newOffset = dragOffsetY.value + dragAmount
                    val finalOffset = if (newOffset < 0) {
                        // Damping up
                        (dragOffsetY.value + dragAmount * 0.1f).coerceAtMost(0f)
                    } else if (newOffset >= 0 && !allowDismiss) {
                        // Damping down if not dismissible
                        val dampedAmount = if (dragAmount > 0) dragAmount * 0.1f else dragAmount
                        (dragOffsetY.value + dampedAmount).coerceAtLeast(0f)
                    } else {
                        newOffset
                    }

                    dragSnapChannel.trySend(finalOffset)
                    onUpdateAlpha(finalOffset)
                },
                onDragStarted = {
                    isPressing.floatValue = 1f
                    coroutineScope.animateHandlePressDown(pressScale, pressWidth)
                },
                onDragStopped = { velocity ->
                    isPressing.floatValue = 0f
                    coroutineScope.animateHandlePressRelease(pressScale, pressWidth)
                    // Delegate the settle logic to the shared function
                    onSettle(velocity)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .layout { measurable, constraints ->
                    val widthPx = constraints.constrainWidth(pressWidth.value.dp.roundToPx())
                    val heightPx = constraints.constrainHeight(4.dp.roundToPx())
                    val placeable = measurable.measure(Constraints.fixed(widthPx, heightPx))
                    layout(placeable.width, placeable.height) {
                        placeable.placeRelative(0, 0)
                    }
                }
                .graphicsLayer {
                    scaleY = pressScale.value
                }
                .clip(handleShape)
                .then(handleDrawModifier),
        )
    }
}

@Composable
private fun TitleAndActionsRow(
    title: String?,
    titleResolver: MiuixStyleResolver,
    startAction: (@Composable () -> Unit)?,
    endAction: (@Composable () -> Unit)?,
) {
    if (title == null && startAction == null && endAction == null) return

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 12.dp),
    ) {
        // Start action (e.g. close button)
        Box(modifier = Modifier.align(Alignment.CenterStart)) {
            startAction?.invoke()
        }

        // Title text
        title?.let {
            Box(modifier = Modifier.align(Alignment.Center)) {
                CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurface) {
                    ProvideMiuixStyleContent(titleResolver) {
                        Text(
                            text = it,
                            fontSize = MiuixTheme.textStyles.title4.fontSize,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        // End action (e.g. submit button)
        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
            endAction?.invoke()
        }
    }
}

/**
 * Animate the sheet off-screen, updating dim alpha along the way.
 * Dismisses as soon as the sheet leaves the viewport (offset >= sheetHeight).
 */
private suspend fun CoroutineScope.animateDismissOffScreen(
    dragOffsetY: Animatable<Float, *>,
    sheetHeightPx: Int,
    windowHeightPx: Float,
    dimAlpha: MutableFloatState,
    animationSpec: AnimationSpec<Float>,
    velocity: Float = 0f,
    onDismiss: () -> Unit,
) {
    val sheetHeight = sheetHeightPx.toFloat()
    val thresholdPx = if (sheetHeight > 0) sheetHeight else 500f
    val settleJob = launch {
        dragOffsetY.animateTo(
            targetValue = windowHeightPx,
            animationSpec = animationSpec,
            initialVelocity = velocity,
        ) {
            dimAlpha.floatValue = (1f - (value / thresholdPx).coerceIn(0f, 1f))
        }
    }
    snapshotFlow { dragOffsetY.value }
        .first { sheetHeight > 0 && it >= sheetHeight }
    settleJob.cancel()
    onDismiss()
}

private fun resolveDefaultBottomSheetBackground(colors: Colors, isDynamicColor: Boolean): Color {
    val background = colors.background
    val isDark = background.luminance() < 0.5f
    if (isDynamicColor) return if (isDark) colors.surfaceVariant else colors.surface
    if (isDark) return background
    return when {
        colors.surface.luminance() < colors.surfaceContainer.luminance() -> colors.surface
        else -> colors.surfaceContainerHigh
    }
}

object BottomSheetDefaults {
    /** Sub-part key targeting the header title text inside [OverlayBottomSheet] and [WindowBottomSheet]. */
    val TitlePart = MiuixStylePartKey("BottomSheet.Title")

    /** Sub-part key targeting the top drag handle bar inside [OverlayBottomSheet] and [WindowBottomSheet]. */
    val DragHandlePart = MiuixStylePartKey("BottomSheet.DragHandle")

    /**
     * The default background color of the bottom sheet.
     */
    @Deprecated(
        message = "Use BottomSheetDefaults.DefaultStyle with OverlayBottomSheet/WindowBottomSheet(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    @Composable
    @ReadOnlyComposable
    fun backgroundColor(): Color = resolveDefaultBottomSheetBackground(MiuixTheme.colorScheme, MiuixTheme.isDynamicColor)

    /**
     * The default color of the drag handle.
     */
    @Deprecated(
        message = "Use BottomSheetDefaults.DefaultStyle and BottomSheetDefaults.DragHandlePart with OverlayBottomSheet/WindowBottomSheet(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    @Composable
    @ReadOnlyComposable
    fun dragHandleColor() = MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.2f)

    /**
     * The default corner radius of the bottom sheet.
     */
    val cornerRadius = 28.dp

    /**
     * The default maximum width of the bottom sheet.
     */
    val maxWidth = 640.dp

    /**
     * The default margin outside the bottom sheet.
     */
    val outsideMargin = DpSize(0.dp, 0.dp)

    /**
     * The default margin inside the bottom sheet.
     */
    val insideMargin = DpSize(24.dp, 0.dp)

    /** Built-in default [MiuixStyle] for bottom sheets. */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        background(resolveDefaultBottomSheetBackground(colors, isDynamicColor))
        cornerRadius(
            topStart = cornerRadius,
            topEnd = cornerRadius,
            bottomEnd = 0.dp,
            bottomStart = 0.dp,
        )
        clip(true)
        contentPadding(
            start = insideMargin.width,
            top = 0.dp,
            end = insideMargin.width,
            bottom = insideMargin.height,
        )
        part(TitlePart) {
            contentColor(colors.onSurface)
        }
        part(DragHandlePart) {
            contentColor(colors.onSurfaceVariantSummary.copy(alpha = 0.2f))
        }
    }
}

/**
 * Adds the enclosing sheet's style resolver to [scope], so the surface's corner sizes follow a
 * `cornerRadius` set through the sheet's `style`.
 */
@Composable
private fun rememberStyledSurfaceScope(scope: BottomSheetSurfaceScope): BottomSheetSurfaceScope {
    val resolver = LocalBottomSheetStyleResolver.current
    return remember(scope, resolver) { scope.withStyleResolver(resolver) }
}
