// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.layout

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.captionBarPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStylePartKey
import top.yukonga.miuix.kmp.style.ProvideMiuixStyleContent
import top.yukonga.miuix.kmp.style.bindMiuixStyleResolver
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStylePartResolver
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.getRoundedCorner
import top.yukonga.miuix.kmp.window.WindowDialog

/**
 * Internal shared layout logic for [OverlayDialog] and [WindowDialog].
 *
 * @param show Whether the dialog is currently shown.
 * @param outsideMargin The margin outside the dialog.
 * @param popupHost A composable that provides the dialog container (e.g., DialogLayout or Dialog).
 *   It receives the visibility state and the inner content composable.
 * @param modifier The modifier to be applied to the dialog content.
 * @param title The title of the dialog.
 * @param summary The summary of the dialog.
 * @param enableWindowDim Whether to enable window dimming.
 * @param onDismissRequest The callback when the dialog is dismissed.
 * @param onDismissFinished Invoked when the hide animation completes; not invoked if the hide
 *   is cancelled mid-flight (e.g., by [show] toggling back to true).
 * @param defaultWindowInsetsPadding Whether to apply default window insets padding.
 * @param maxWidth The maximum width of the dialog.
 * @param largeScreen Optional override for the large-screen presentation (centered scale/fade
 *   instead of bottom slide-in). If null, detected from the window size.
 * @param cornerRadius Optional corner radius override for [DialogSurfaceScope]. If null,
 *   [DialogDefaults.CornerRadius] for the centered presentation, or derived from the screen corner
 *   radius (clamped to 32dp..48dp) when bottom-attached.
 * @param dimColor The unanimated dimming color.
 * @param motion The enter and exit motion.
 * @param surface Optional replacement for the default surface.
 * @param style [MiuixStyle] overrides applied on top of [DialogDefaults.DefaultStyle] and
 *   `MiuixTheme.styles.dialog`.
 * @param content The content of the dialog.
 */
@Composable
internal fun DialogContentLayout(
    show: Boolean,
    outsideMargin: DpSize,
    popupHost: @Composable (visible: Boolean, content: @Composable () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    enableWindowDim: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    defaultWindowInsetsPadding: Boolean = true,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    largeScreen: Boolean? = null,
    cornerRadius: Dp? = null,
    dimColor: Color = MiuixTheme.colorScheme.windowDimming,
    motion: DialogMotion = DialogMotion.Default,
    surface: (@Composable DialogSurfaceScope.() -> Modifier)? = null,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
) {
    // Slide (bottom-attached) or scale (centered) progress, 0 = hidden and 1 = at rest.
    val animationProgress = remember { Animatable(0f, visibilityThreshold = DIALOG_PROGRESS_THRESHOLD) }
    // Opacity of the centered panel; the bottom-attached panel stays opaque.
    val alphaProgress = remember { Animatable(0f, visibilityThreshold = DIALOG_PROGRESS_THRESHOLD) }
    val dimProgress = remember { Animatable(0f) }
    val currentOnDismissFinished by rememberUpdatedState(onDismissFinished)
    val currentMotion by rememberUpdatedState(motion)
    val internalVisible = remember { mutableStateOf(false) }
    // Whether the last opening animation ran to rest; a close before that is an interruption.
    val enterSettled = remember { mutableStateOf(false) }

    val density = LocalDensity.current
    val navBarInsets = WindowInsets.navigationBars
    val captionBarInsets = WindowInsets.captionBar
    val dialogHeightPx = remember { mutableIntStateOf(0) }
    val dialogWidthPx = remember { mutableIntStateOf(0) }
    val backProgress = remember { Animatable(0f) }
    val dimAlpha = remember { mutableFloatStateOf(1f) }
    val imeInsets = WindowInsets.ime
    val keyboardController = LocalSoftwareKeyboardController.current
    val isLargeScreen = largeScreen ?: DialogDefaults.isLargeScreen()

    LaunchedEffect(show) {
        // Snapshot at launch so a window-resize crossing the breakpoint mid-animation does not
        // swap the spec or relaunch the effect.
        val largeAtStart = isLargeScreen
        val motionAtStart = currentMotion
        if (show) {
            internalVisible.value = true
            enterSettled.value = false
            backProgress.snapTo(0f)
            dimAlpha.floatValue = 1f
            if (enableWindowDim) {
                launch { dimProgress.animateTo(1f, motionAtStart.dimEnterSpec()) }
            }
            val enterSpec = motionAtStart.enterSpec(largeAtStart)
            if (largeAtStart) {
                launch { alphaProgress.animateTo(1f, enterSpec) }
            } else {
                alphaProgress.snapTo(1f)
            }
            animationProgress.animateTo(targetValue = 1f, animationSpec = enterSpec)
            enterSettled.value = true
        } else {
            if (!internalVisible.value) return@LaunchedEffect
            if (imeInsets.getBottom(density) > 0) {
                keyboardController?.hide()
            }
            val exitSpec = motionAtStart.exitSpec(largeScreen = largeAtStart, interrupted = !enterSettled.value)
            val offScreenTarget = if (!largeAtStart && dialogHeightPx.intValue > 0) {
                val insetBottom = if (defaultWindowInsetsPadding) {
                    maxOf(
                        imeInsets.getBottom(density),
                        navBarInsets.getBottom(density) + captionBarInsets.getBottom(density),
                    )
                } else {
                    0
                }
                val offScreen = dialogHeightPx.intValue + with(density) { outsideMargin.height.toPx() } + insetBottom
                val oneDpPx = with(density) { 1.dp.toPx() }
                if (offScreen > 0f) (backProgress.value + oneDpPx / offScreen).coerceIn(0f, 1f) else null
            } else {
                null
            }
            val exitMs = if (offScreenTarget != null) {
                findExitThresholdMillis(
                    animationSpec = exitSpec,
                    initialValue = animationProgress.value,
                    targetThreshold = offScreenTarget,
                    initialVelocity = animationProgress.velocity,
                )
            } else {
                null
            }
            val dimJob = if (enableWindowDim) {
                launch { dimProgress.animateTo(0f, motionAtStart.dimExitSpec(exitMs)) }
            } else {
                null
            }
            coroutineScope {
                when {
                    largeAtStart -> {
                        launch { alphaProgress.animateTo(0f, exitSpec) }
                        animationProgress.animateTo(0f, exitSpec)
                    }

                    offScreenTarget != null -> {
                        val slideJob = launch { animationProgress.animateTo(0f, exitSpec) }
                        snapshotFlow { animationProgress.value <= offScreenTarget }.first { it }
                        slideJob.cancel()
                    }

                    else -> animationProgress.animateTo(0f, exitSpec)
                }
            }
            dimJob?.cancel()
            dimProgress.snapTo(0f)
            animationProgress.snapTo(0f)
            alphaProgress.snapTo(0f)
            backProgress.snapTo(0f)
            dimAlpha.floatValue = 1f
            internalVisible.value = false
            currentOnDismissFinished?.invoke()
        }
    }

    if (!show && !internalVisible.value) return

    val coroutineScope = rememberCoroutineScope()
    val scrimColor = remember(dimColor, enableWindowDim, dimAlpha, dimProgress) {
        computedStateOf {
            if (enableWindowDim) {
                dimColor.copy(alpha = (dimColor.alpha * dimAlpha.floatValue * dimProgress.value).coerceIn(0f, 1f))
            } else {
                Color.Transparent
            }
        }
    }
    val surfaceScale = remember(isLargeScreen, animationProgress, backProgress) {
        computedStateOf {
            if (isLargeScreen) {
                val start = centeredDialogStartScale(dialogWidthPx.intValue, dialogHeightPx.intValue)
                val enterScale = start + (1f - start) * animationProgress.value
                enterScale * (1f - 0.2f * backProgress.value)
            } else {
                1f
            }
        }
    }
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)

    val requestDismiss: () -> Unit = remember {
        { currentOnDismissRequest?.invoke() }
    }

    val resetGesture: suspend () -> Unit = remember {
        {
            backProgress.animateTo(0f, animationSpec = tween(durationMillis = 150))
            animate(dimAlpha.floatValue, 1f, animationSpec = tween(durationMillis = 150)) { value, _ ->
                dimAlpha.floatValue = value
            }
        }
    }

    popupHost(internalVisible.value) {
        val navigationEventState = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
        NavigationBackHandler(
            state = navigationEventState,
            isBackEnabled = show,
            onBackCancelled = {
                coroutineScope.launch { resetGesture() }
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
                        val progress = transitionState.latestEvent.progress
                        backProgress.snapTo(progress)
                        dimAlpha.floatValue = 1f - progress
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

        val resolvedCornerRadius = cornerRadius ?: if (isLargeScreen) {
            DialogDefaults.CornerRadius
        } else {
            (getRoundedCorner() - outsideMargin.width).coerceIn(32.dp, 48.dp)
        }
        val surfaceScope = remember(resolvedCornerRadius, scrimColor, surfaceScale) {
            DialogSurfaceScope(resolvedCornerRadius, scrimColor, surfaceScale)
        }
        DialogContent(
            title = title,
            summary = summary,
            outsideMargin = outsideMargin,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
            backProgress = backProgress,
            animationProgress = animationProgress,
            alphaProgress = alphaProgress,
            dialogHeightPx = dialogHeightPx,
            dialogWidthPx = dialogWidthPx,
            onDismissRequest = requestDismiss,
            isLargeScreen = isLargeScreen,
            modifier = modifier,
            maxWidth = maxWidth,
            surfaceScope = surfaceScope,
            surface = surface,
            style = style,
            content = {
                CompositionLocalProvider(LocalDismissState provides requestDismiss) {
                    content()
                }
            },
        )
    }
}

// The caller modifier belongs to the panel inside the full-screen dismiss target.
@OptIn(ExperimentalFoundationStyleApi::class)
@Suppress("ktlint:compose:modifier-not-used-at-root")
@Composable
private fun DialogContent(
    title: String?,
    summary: String?,
    outsideMargin: DpSize,
    defaultWindowInsetsPadding: Boolean,
    backProgress: Animatable<Float, *>,
    animationProgress: Animatable<Float, *>,
    alphaProgress: Animatable<Float, *>,
    dialogHeightPx: MutableIntState,
    dialogWidthPx: MutableIntState,
    onDismissRequest: () -> Unit,
    isLargeScreen: Boolean,
    surfaceScope: DialogSurfaceScope,
    modifier: Modifier = Modifier,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    surface: (@Composable DialogSurfaceScope.() -> Modifier)? = null,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val windowInfo = LocalWindowInfo.current
    val windowHeight = windowInfo.containerDpSize.height
    val contentAlignment = if (isLargeScreen) Alignment.Center else Alignment.BottomCenter

    val fallbackCornerRadius = surfaceScope.cornerRadius
    val baseCornerStyle = remember(fallbackCornerRadius) {
        MiuixStyle { cornerRadius(fallbackCornerRadius) }
    }
    val themeStyle = MiuixTheme.styles.dialog
    val mergedStyle = remember(baseCornerStyle, themeStyle, style) {
        baseCornerStyle then DialogDefaults.DefaultStyle then themeStyle then style
    }
    val styleState = remember { MutableStyleState(null) }
    val rootResolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val rootModifiers = rememberMiuixStyleModifiers(rootResolver)
    val titleResolver = rememberMiuixStylePartResolver(
        style = mergedStyle,
        partKey = DialogDefaults.TitlePart,
        styleState = styleState,
    )
    val summaryResolver = rememberMiuixStylePartResolver(
        style = mergedStyle,
        partKey = DialogDefaults.SummaryPart,
        styleState = styleState,
    )
    val surfaceModifier = if (surface != null) {
        val styledSurfaceScope = remember(surfaceScope, rootResolver) {
            DialogSurfaceScope(surfaceScope.cornerRadius, surfaceScope.scrimColor, surfaceScope.scale, rootResolver)
        }
        Modifier
            .bindMiuixStyleResolver(rootResolver)
            .then(surface.invoke(styledSurfaceScope))
    } else {
        Modifier
            .then(rootModifiers.outer)
            .then(rootModifiers.overlay)
    }

    val calculatedTopInset = with(density) {
        maxOf(
            WindowInsets.statusBars.getTop(this),
            WindowInsets.captionBar.getTop(this),
            WindowInsets.displayCutout.getTop(this),
        ).toDp()
    }

    // Slide distance and predictive-back translation pad (small-screen only). Pre-converted to px
    // so the per-frame graphicsLayer block does not call toPx() each invalidation.
    val outsideMarginBottomPx = remember(density, outsideMargin.height, isLargeScreen) {
        if (isLargeScreen) 0f else with(density) { outsideMargin.height.toPx() }
    }

    val imeInsets = WindowInsets.ime
    val navBarInsets = WindowInsets.navigationBars
    val captionBarInsets = WindowInsets.captionBar
    val contentModifier = Modifier
        .then(
            if (isLargeScreen) {
                Modifier.graphicsLayer {
                    val scale = surfaceScope.scale.value
                    scaleX = scale
                    scaleY = scale
                    alpha = alphaProgress.value.coerceIn(0f, 1f)
                }
            } else {
                Modifier.layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    layout(placeable.width, placeable.height) {
                        // Rest the panel just below the screen edge when hidden, as the platform dialog
                        // does: its own height plus the margin and insets beneath it, keyboard included.
                        val anim = animationProgress.value
                        val back = backProgress.value
                        val offsetY = if (anim == 1f && back <= 0f) {
                            0
                        } else {
                            val insetBottom = if (defaultWindowInsetsPadding) {
                                maxOf(
                                    imeInsets.getBottom(density),
                                    navBarInsets.getBottom(density),
                                    captionBarInsets.getBottom(density),
                                )
                            } else {
                                0
                            }
                            val offScreen = placeable.height + outsideMarginBottomPx + insetBottom
                            ((1f - anim) * offScreen + back * offScreen).fastRoundToInt()
                        }
                        placeable.placeRelative(0, offsetY)
                    }
                }
            },
        )
        .then(modifier)
        .widthIn(max = maxWidth)
        .heightIn(max = if (isLargeScreen) windowHeight * (2f / 3f) else Dp.Unspecified)
        .onSizeChanged { size ->
            dialogHeightPx.intValue = size.height
            dialogWidthPx.intValue = size.width
        }
        .pointerInput(Unit) {
            detectTapGestures { /* Consume click */ }
        }
        .then(surfaceModifier)
        .bindMiuixStyleResolver(titleResolver)
        .bindMiuixStyleResolver(summaryResolver)
        .then(rootModifiers.contentPadding)

    Box(
        modifier = Modifier
            .then(
                if (defaultWindowInsetsPadding) {
                    Modifier
                        .imePadding()
                        .navigationBarsPadding()
                        .captionBarPadding()
                } else {
                    Modifier
                },
            )
            .fillMaxSize()
            .pointerInput(onDismissRequest) {
                detectTapGestures(onTap = { onDismissRequest() })
            }
            .semantics {
                onClick(label = "Dismiss") {
                    onDismissRequest()
                    true
                }
            }
            .padding(horizontal = outsideMargin.width)
            .padding(top = calculatedTopInset, bottom = outsideMargin.height),
    ) {
        Column(
            modifier = contentModifier.align(contentAlignment),
        ) {
            title?.let {
                CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onBackground) {
                    ProvideMiuixStyleContent(titleResolver) {
                        Text(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            text = it,
                            fontSize = MiuixTheme.textStyles.title4.fontSize,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            summary?.let {
                CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurfaceSecondary) {
                    ProvideMiuixStyleContent(summaryResolver) {
                        Text(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            text = it,
                            fontSize = MiuixTheme.textStyles.body1.fontSize,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            content()
        }
    }
}

object DialogDefaults {
    /** Sub-part key targeting the title text inside [OverlayDialog] and [WindowDialog]. */
    val TitlePart = MiuixStylePartKey("Dialog.Title")

    /** Sub-part key targeting the summary text inside [OverlayDialog] and [WindowDialog]. */
    val SummaryPart = MiuixStylePartKey("Dialog.Summary")

    /**
     * Window-size threshold above which the dialog is centered (instead of bottom-aligned)
     * and uses scale-in transitions. Roughly aligns with the Window Size Class
     * compact -> expanded boundary (840 dp width / 480 dp height).
     */
    @Composable
    @ReadOnlyComposable
    internal fun isLargeScreen(): Boolean {
        val windowInfo = LocalWindowInfo.current
        val windowWidth = windowInfo.containerDpSize.width
        val windowHeight = windowInfo.containerDpSize.height
        return windowHeight >= 480.dp && windowWidth >= 840.dp
    }

    /**
     * The default color of the title.
     */
    @Deprecated(
        message = "Use DialogDefaults.DefaultStyle and DialogDefaults.TitlePart with OverlayDialog/WindowDialog(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    @Composable
    @ReadOnlyComposable
    fun titleColor() = MiuixTheme.colorScheme.onBackground

    /**
     * The default color of the summary.
     */
    @Deprecated(
        message = "Use DialogDefaults.DefaultStyle and DialogDefaults.SummaryPart with OverlayDialog/WindowDialog(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    @Composable
    @ReadOnlyComposable
    fun summaryColor() = MiuixTheme.colorScheme.onSurfaceSecondary

    /**
     * The default background color of the dialog.
     */
    @Deprecated(
        message = "Use DialogDefaults.DefaultStyle with OverlayDialog/WindowDialog(style = ...) instead.",
        level = DeprecationLevel.WARNING,
    )
    @Composable
    @ReadOnlyComposable
    fun backgroundColor() = MiuixTheme.colorScheme.background

    /**
     * The default upper bound on dialog content width. Keeps dialogs from stretching across
     * tablet / desktop windows.
     */
    val MaxWidth = 420.dp

    /**
     * The default corner radius of the dialog in the centered (large-screen) presentation.
     * The bottom-attached presentation derives its radius from the screen corner radius instead.
     */
    val CornerRadius = 32.dp

    /**
     * The default margin outside the dialog.
     */
    val outsideMargin = DpSize(12.dp, 12.dp)

    /**
     * The default margin inside the dialog.
     */
    val insideMargin = DpSize(24.dp, 24.dp)

    /**
     * Built-in default [MiuixStyle] for dialogs. Corner radius is left unset here so the dialog
     * preserves its presentation-dependent default radius unless overridden by theme or caller style.
     */
    val DefaultStyle: MiuixStyle = MiuixStyle {
        background(colors.background)
        clip(true)
        contentPadding(horizontal = insideMargin.width, vertical = insideMargin.height)
        part(TitlePart) {
            contentColor(colors.onBackground)
        }
        part(SummaryPart) {
            contentColor(colors.onSurfaceSecondary)
        }
    }
}
