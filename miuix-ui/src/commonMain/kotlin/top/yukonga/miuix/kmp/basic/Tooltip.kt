// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BasicTooltipDefaults
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.MutatorMutex
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventTimeoutCancellationException
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.node.Ref
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.style.MiuixStyleModifierSet
import top.yukonga.miuix.kmp.style.MiuixStylePartKey
import top.yukonga.miuix.kmp.style.MiuixStyleProperties
import top.yukonga.miuix.kmp.style.MiuixStyleResolver
import top.yukonga.miuix.kmp.style.ProvideMiuixStyleContent
import top.yukonga.miuix.kmp.style.rememberMiuixStyleModifiers
import top.yukonga.miuix.kmp.style.rememberMiuixStyleNodeModifier
import top.yukonga.miuix.kmp.style.rememberMiuixStylePartResolver
import top.yukonga.miuix.kmp.style.rememberMiuixStyleResolver
import top.yukonga.miuix.kmp.style.then
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.LocalWindowComponentFrame
import top.yukonga.miuix.kmp.window.windowInsetsBounds
import kotlin.jvm.JvmInline
import kotlin.math.max
import kotlin.time.Duration.Companion.milliseconds

/**
 * The preferred position of a tooltip relative to its anchor. The tooltip flips to the opposite
 * side when there is not enough room on the preferred side. [Start] / [End] resolve to [Left] /
 * [Right] following the layout direction.
 */
@JvmInline
value class TooltipAnchorPosition private constructor(private val value: Int) {
    override fun toString(): String = when (this) {
        Above -> "Above"
        Below -> "Below"
        Left -> "Left"
        Right -> "Right"
        Start -> "Start"
        End -> "End"
        else -> "Invalid"
    }

    companion object {
        val Above = TooltipAnchorPosition(0)
        val Below = TooltipAnchorPosition(1)
        val Left = TooltipAnchorPosition(2)
        val Right = TooltipAnchorPosition(3)
        val Start = TooltipAnchorPosition(4)
        val End = TooltipAnchorPosition(5)
    }
}

/**
 * Receiver scope for the [TooltipBox] tooltip content ([PlainTooltip] / [RichTooltip]). It exposes
 * the resolved anchor position and the anchor bounds so a caret can be drawn pointing at the anchor.
 */
@Stable
sealed interface TooltipScope {
    /** The preferred [TooltipAnchorPosition] of the tooltip relative to its anchor. */
    val positioning: TooltipAnchorPosition

    /** The anchor bounds in window coordinates, or null before the anchor is placed. */
    fun obtainAnchorBounds(): LayoutCoordinates?
}

private class TooltipScopeImpl(
    override val positioning: TooltipAnchorPosition,
    private val anchorBounds: () -> LayoutCoordinates?,
) : TooltipScope {
    override fun obtainAnchorBounds(): LayoutCoordinates? = anchorBounds()
}

/**
 * The state that controls the visibility of a [TooltipBox].
 *
 * Created via [rememberTooltipState]. When [isPersistent] is false the tooltip is dismissed
 * automatically after a short timeout; when true it stays visible until [dismiss] is called or the
 * user taps outside. A global [MutatorMutex] keeps only one tooltip visible at a time.
 */
@Stable
interface TooltipState {
    /** The transition driving the tooltip's enter / exit animation. */
    val transition: MutableTransitionState<Boolean>

    /** Whether the tooltip is currently visible (including while animating out). */
    val isVisible: Boolean

    /** Whether the tooltip stays visible until explicitly dismissed. */
    val isPersistent: Boolean

    /** Shows the tooltip, suspending until it is dismissed or superseded by another tooltip. */
    suspend fun show(mutatePriority: MutatePriority = MutatePriority.Default)

    /** Dismisses the tooltip. */
    fun dismiss()

    /** Cleans up the coroutine backing [show] when the tooltip leaves the composition. */
    fun onDispose()
}

@OptIn(ExperimentalFoundationApi::class)
@Stable
private class TooltipStateImpl(
    initialIsVisible: Boolean,
    override val isPersistent: Boolean,
    private val mutatorMutex: MutatorMutex,
) : TooltipState {
    override val transition: MutableTransitionState<Boolean> =
        MutableTransitionState(initialIsVisible)

    override val isVisible: Boolean
        // Keep the popup composed while shown or still animating. Gating on currentState would
        // hard-cut the exit when a dismiss interrupts an unfinished enter, since currentState only
        // flips to true once the enter has settled; !isIdle keeps it through the reversal so the
        // exit can animate out.
        get() = transition.targetState || !transition.isIdle

    /** continuation used to clean up */
    private var job: (CancellableContinuation<Unit>)? = null

    /**
     * Show the tooltip associated with the current [TooltipState]. When this method is called, all
     * of the other tooltips associated with [mutatorMutex] will be dismissed.
     *
     * @param mutatePriority [MutatePriority] to be used with [mutatorMutex].
     */
    override suspend fun show(mutatePriority: MutatePriority) {
        val cancellableShow: suspend () -> Unit = {
            suspendCancellableCoroutine { continuation ->
                transition.targetState = true
                job = continuation
            }
        }

        // Show associated tooltip for [TooltipDuration] amount of time
        // or until tooltip is explicitly dismissed depending on [isPersistent].
        mutatorMutex.mutate(mutatePriority) {
            try {
                if (isPersistent || mutatePriority == MutatePriority.UserInput) {
                    cancellableShow()
                } else {
                    withTimeout(BasicTooltipDefaults.TooltipDuration.milliseconds) { cancellableShow() }
                }
            } finally {
                if (mutatePriority != MutatePriority.PreventUserInput) {
                    // timeout or cancellation has occurred and we close out the current tooltip.
                    dismiss()
                }
            }
        }
    }

    /** Dismiss the tooltip associated with this [TooltipState] if it's currently being shown. */
    override fun dismiss() {
        transition.targetState = false
        if (isPersistent) {
            job?.cancel()
        }
    }

    /** Cleans up [mutatorMutex] when the tooltip associated with this state leaves Composition. */
    override fun onDispose() {
        job?.cancel()
    }
}

/**
 * Creates and remembers a [TooltipState].
 *
 * @param initialIsVisible whether the tooltip is initially visible.
 * @param isPersistent whether the tooltip stays visible until explicitly dismissed.
 * @param mutatorMutex the [MutatorMutex] used to ensure only one tooltip is shown at a time.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun rememberTooltipState(
    initialIsVisible: Boolean = false,
    isPersistent: Boolean = false,
    mutatorMutex: MutatorMutex = BasicTooltipDefaults.GlobalMutatorMutex,
): TooltipState = remember(isPersistent, mutatorMutex) {
    TooltipStateImpl(initialIsVisible, isPersistent, mutatorMutex)
}

/**
 * Spring driving the tooltip's exit scale. A spring (not a tween) honors the inbound velocity left
 * by the enter spring when a dismiss interrupts an unsettled enter, so the reversal stays smooth; a
 * tween would discard that velocity and produce a stall-and-reverse hitch.
 */
private val TooltipExitScaleSpec: FiniteAnimationSpec<Float> =
    spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium, visibilityThreshold = 0.001f)

/**
 * A tooltip box that anchors a [tooltip] (a [PlainTooltip] or [RichTooltip]) to its [content].
 *
 * The tooltip is shown on hover (desktop / web) or long press (touch), or programmatically via
 * [TooltipState.show]. It is built on the foundation tooltip primitives, so triggering, the global
 * single-tooltip behavior, and the auto-dismiss timeout match the platform behavior.
 *
 * @param positionProvider the [PopupPositionProvider] positioning the tooltip, usually from
 *   [TooltipDefaults.rememberTooltipPositionProvider].
 * @param tooltip the tooltip content.
 * @param state the [TooltipState] controlling visibility.
 * @param modifier the modifier applied to the anchor wrapper.
 * @param focusable whether the tooltip is focusable; true for interactive rich tooltips so an
 *   outside tap dismisses them and their actions are reachable.
 * @param enableUserInput whether hover / long press on the anchor shows the tooltip.
 * @param content the anchor content.
 */
@Composable
fun TooltipBox(
    positionProvider: PopupPositionProvider,
    tooltip: @Composable TooltipScope.() -> Unit,
    state: TooltipState,
    modifier: Modifier = Modifier,
    focusable: Boolean = false,
    enableUserInput: Boolean = true,
    content: @Composable () -> Unit,
) {
    val anchorBoundsRef = remember { Ref<LayoutCoordinates>() }
    val positioning = (positionProvider as? TooltipPopupPositionProvider)?.positioning ?: TooltipAnchorPosition.Below
    val scope = remember(positioning) { TooltipScopeImpl(positioning) { anchorBoundsRef.value } }

    TooltipBoxImpl(
        positionProvider = positionProvider,
        tooltip = {
            AnimatedVisibility(
                visibleState = state.transition,
                enter = fadeIn(ListPopupDefaults.AlphaEnterAnimationSpec) +
                    scaleIn(initialScale = 0.9f, animationSpec = ListPopupDefaults.FractionAnimationSpec),
                exit = fadeOut(ListPopupDefaults.AlphaExitAnimationSpec) +
                    scaleOut(targetScale = 0.9f, animationSpec = TooltipExitScaleSpec),
            ) {
                scope.tooltip()
            }
        },
        state = state,
        modifier = modifier.onGloballyPositioned { anchorBoundsRef.value = it },
        focusable = focusable,
        enableUserInput = enableUserInput,
        content = content,
    )
}

private const val TOOLTIP_LONG_PRESS_LABEL = "Show tooltip"
private const val TOOLTIP_PANE_TITLE = "Tooltip"

/**
 * Miuix's tooltip primitive. Forked from the experimental foundation `BasicTooltipBox` so the mouse
 * hover gesture keeps a persistent tooltip open: when the cursor leaves the anchor the tooltip is
 * dismissed only if it is not persistent. This lets the cursor travel onto a persistent [RichTooltip]
 * to reach its action, matching the Material 3 tooltip behavior.
 */
@Composable
private fun TooltipBoxImpl(
    positionProvider: PopupPositionProvider,
    tooltip: @Composable () -> Unit,
    state: TooltipState,
    modifier: Modifier = Modifier,
    focusable: Boolean = false,
    enableUserInput: Boolean = true,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    Box(
        modifier = modifier
            .tooltipGestures(enableUserInput, state)
            .tooltipAnchorSemantics(enableUserInput, state, scope),
    ) {
        if (state.isVisible) {
            TooltipPopup(
                positionProvider = positionProvider,
                state = state,
                focusable = focusable,
                content = tooltip,
            )
        }
        content()
    }

    DisposableEffect(state) { onDispose { state.onDispose() } }
}

@Composable
private fun TooltipPopup(
    positionProvider: PopupPositionProvider,
    state: TooltipState,
    focusable: Boolean,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val windowInfo = LocalWindowInfo.current
    val systemBars = WindowInsets.systemBars
    val displayCutout = WindowInsets.displayCutout
    val frameInsets = LocalWindowComponentFrame.current?.insets
    val safeInsets = remember(systemBars, displayCutout, frameInsets) {
        val base = systemBars.union(displayCutout)
        if (frameInsets != null) base.union(frameInsets) else base
    }
    val boundedPositionProvider = remember(positionProvider, safeInsets, windowInfo, density) {
        constrainTooltipPosition(positionProvider, safeInsets, windowInfo, density)
    }
    Popup(
        popupPositionProvider = boundedPositionProvider,
        onDismissRequest = { if (state.isVisible) state.dismiss() },
        properties = PopupProperties(focusable = focusable),
    ) {
        Box(
            modifier = Modifier
                .layout { measurable, constraints ->
                    val containerSize = windowInfo.containerSize
                    val safeBounds = windowInsetsBounds(safeInsets, containerSize, this, layoutDirection)
                    val hasSafeInsets = safeBounds.left > 0 ||
                        safeBounds.top > 0 ||
                        safeBounds.right < containerSize.width ||
                        safeBounds.bottom < containerSize.height
                    val constrained = if (hasSafeInsets) {
                        constraints.copy(
                            maxWidth = constraints.maxWidth.coerceAtMost(safeBounds.width),
                            maxHeight = constraints.maxHeight.coerceAtMost(safeBounds.height),
                            minWidth = constraints.minWidth.coerceAtMost(safeBounds.width),
                            minHeight = constraints.minHeight.coerceAtMost(safeBounds.height),
                        )
                    } else {
                        constraints
                    }
                    val placeable = measurable.measure(constrained)
                    layout(placeable.width, placeable.height) {
                        placeable.placeRelative(0, 0)
                    }
                }
                .semantics {
                    liveRegion = LiveRegionMode.Assertive
                    paneTitle = TOOLTIP_PANE_TITLE
                },
        ) {
            content()
        }
    }
}

private fun constrainTooltipPosition(
    provider: PopupPositionProvider,
    safeInsets: WindowInsets,
    windowInfo: WindowInfo,
    density: Density,
): PopupPositionProvider = object : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val containerSize = windowInfo.containerSize
        val bounds = windowInsetsBounds(safeInsets, containerSize, density, layoutDirection)
        val hasSafeInsets = bounds.left > 0 ||
            bounds.top > 0 ||
            bounds.right < containerSize.width ||
            bounds.bottom < containerSize.height
        if (!hasSafeInsets) {
            return provider.calculatePosition(anchorBounds, windowSize, layoutDirection, popupContentSize)
        }
        val origin = bounds.topLeft
        val position = if (provider is TooltipPopupPositionProvider) {
            origin + provider.calculatePosition(anchorBounds.translate(-origin), bounds.size, layoutDirection, popupContentSize)
        } else {
            provider.calculatePosition(anchorBounds, windowSize, layoutDirection, popupContentSize)
        }
        return IntOffset(
            x = position.x.coerceIn(bounds.left, (bounds.right - popupContentSize.width).coerceAtLeast(bounds.left)),
            y = position.y.coerceIn(bounds.top, (bounds.bottom - popupContentSize.height).coerceAtLeast(bounds.top)),
        )
    }
}

/**
 * Shows the tooltip on long press (touch / stylus) and on mouse hover. The mouse
 * [PointerEventType.Exit] branch dismisses only non-persistent tooltips, so a persistent tooltip
 * stays open while the cursor moves from the anchor onto the tooltip to reach its action.
 */
private fun Modifier.tooltipGestures(enabled: Boolean, state: TooltipState): Modifier = if (enabled) {
    this
        .pointerInput(state) {
            coroutineScope {
                awaitEachGesture {
                    val pass = PointerEventPass.Initial
                    val inputType = awaitFirstDown(pass = pass).type
                    if (inputType == PointerType.Touch || inputType == PointerType.Stylus) {
                        try {
                            withTimeout(viewConfiguration.longPressTimeoutMillis) {
                                waitForUpOrCancellation(pass = pass)
                            }
                        } catch (_: PointerEventTimeoutCancellationException) {
                            // Long press detected: show the tooltip and consume the following up
                            // event so the anchor's own click handling does not also fire.
                            launch { state.show(MutatePriority.UserInput) }
                            val changes = awaitPointerEvent(pass = pass).changes
                            for (i in changes.indices) {
                                changes[i].consume()
                            }
                        }
                    }
                }
            }
        }
        .pointerInput(state) {
            coroutineScope {
                awaitPointerEventScope {
                    val pass = PointerEventPass.Main
                    while (true) {
                        val event = awaitPointerEvent(pass)
                        if (event.changes[0].type == PointerType.Mouse) {
                            when (event.type) {
                                PointerEventType.Enter ->
                                    launch { state.show(MutatePriority.UserInput) }

                                PointerEventType.Exit ->
                                    if (!state.isPersistent) state.dismiss()
                            }
                        }
                    }
                }
            }
        }
} else {
    this
}

private fun Modifier.tooltipAnchorSemantics(
    enabled: Boolean,
    state: TooltipState,
    scope: CoroutineScope,
): Modifier = if (enabled) {
    this.semantics(mergeDescendants = true) {
        onLongClick(
            label = TOOLTIP_LONG_PRESS_LABEL,
            action = {
                scope.launch { state.show() }
                true
            },
        )
    }
} else {
    this
}

/**
 * A plain tooltip that briefly describes an anchor with a short text label, using the Miuix inverse
 * surface style.
 *
 * Styles are merged from [TooltipDefaults.PlainDefaultStyle] -> `MiuixTheme.styles.plainTooltip`
 * -> [style].
 *
 * @param modifier the modifier applied to the tooltip.
 * @param caretShape when non-null, draws a caret pointing at the anchor; null (default) keeps the
 *   Miuix caret-less style.
 * @param maxWidth the maximum width of the tooltip.
 * @param style [MiuixStyle] overrides applied on top of default and theme plain tooltip styles.
 * @param content the tooltip content, usually a short [Text].
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun TooltipScope.PlainTooltip(
    modifier: Modifier = Modifier,
    caretShape: Shape? = null,
    maxWidth: Dp = TooltipDefaults.PlainTooltipMaxWidth,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
) {
    val themeStyle = MiuixTheme.styles.plainTooltip
    val mergedStyle = remember(themeStyle, style) {
        TooltipDefaults.PlainDefaultStyle then themeStyle then style
    }
    val styleState = remember { MutableStyleState(null) }
    val resolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val modifiers = rememberMiuixStyleModifiers(resolver)

    TooltipSurface(
        caretShape = caretShape,
        maxWidth = maxWidth,
        resolver = resolver,
        modifiers = modifiers,
        modifier = modifier.semantics(mergeDescendants = false) {
            isTraversalGroup = true
            liveRegion = LiveRegionMode.Polite
        },
    ) {
        CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.secondaryVariant) {
            ProvideMiuixStyleContent(resolver) {
                content()
            }
        }
    }
}

/**
 * A rich tooltip that explains an anchor with an optional [title], body [text], and an optional
 * [action], using the Miuix surface-container card style.
 *
 * Styles are merged from [TooltipDefaults.RichDefaultStyle] -> `MiuixTheme.styles.richTooltip` ->
 * [style]. Root `contentColor` styles body [text], [TooltipDefaults.TitlePart] styles [title], and
 * [TooltipDefaults.ActionPart] styles [action].
 *
 * @param modifier the modifier applied to the tooltip.
 * @param title the optional title shown above the body.
 * @param action the optional action shown below the body.
 * @param caretShape when non-null, draws a caret pointing at the anchor; null (default) keeps the
 *   Miuix caret-less style.
 * @param maxWidth the maximum width of the tooltip.
 * @param style [MiuixStyle] overrides applied on top of default and theme rich tooltip styles.
 * @param text the body content of the tooltip.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun TooltipScope.RichTooltip(
    modifier: Modifier = Modifier,
    title: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    caretShape: Shape? = null,
    maxWidth: Dp = TooltipDefaults.RichTooltipMaxWidth,
    style: MiuixStyle = MiuixStyle,
    text: @Composable () -> Unit,
) {
    val themeStyle = MiuixTheme.styles.richTooltip
    val mergedStyle = remember(themeStyle, style) {
        TooltipDefaults.RichDefaultStyle then themeStyle then style
    }
    val styleState = remember { MutableStyleState(null) }
    val rootResolver = rememberMiuixStyleResolver(mergedStyle, styleState)
    val rootModifiers = rememberMiuixStyleModifiers(rootResolver)

    TooltipSurface(
        caretShape = caretShape,
        maxWidth = maxWidth,
        resolver = rootResolver,
        modifiers = rootModifiers,
        modifier = modifier.semantics(mergeDescendants = false) {
            isTraversalGroup = true
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (title != null) {
                val titleResolver = rememberMiuixStylePartResolver(
                    style = mergedStyle,
                    partKey = TooltipDefaults.TitlePart,
                    styleState = styleState,
                )
                val titleModifier = rememberMiuixStyleNodeModifier(titleResolver)
                Box(modifier = titleModifier) {
                    CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurfaceContainer) {
                        ProvideMiuixStyleContent(titleResolver) {
                            title()
                        }
                    }
                }
            }
            CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurfaceContainerVariant) {
                ProvideMiuixStyleContent(rootResolver) {
                    text()
                }
            }
            if (action != null) {
                val actionResolver = rememberMiuixStylePartResolver(
                    style = mergedStyle,
                    partKey = TooltipDefaults.ActionPart,
                    styleState = styleState,
                )
                val actionModifier = rememberMiuixStyleNodeModifier(actionResolver)
                Box(modifier = Modifier.align(Alignment.End).then(actionModifier)) {
                    CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.primary) {
                        ProvideMiuixStyleContent(actionResolver) {
                            action()
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
private fun TooltipScope.TooltipSurface(
    caretShape: Shape?,
    maxWidth: Dp,
    resolver: MiuixStyleResolver,
    modifiers: MiuixStyleModifierSet,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val drawCaret = caretShape != null &&
        (positioning == TooltipAnchorPosition.Above || positioning == TooltipAnchorPosition.Below)
    val caretOnTop = positioning == TooltipAnchorPosition.Below
    val caretSize = TooltipDefaults.caretSize
    val selfBoundsRef = remember(drawCaret) { if (drawCaret) Ref<LayoutCoordinates>() else null }

    Box(
        modifier = modifier
            .widthIn(max = maxWidth)
            .then(
                if (drawCaret) {
                    Modifier
                        .onGloballyPositioned { selfBoundsRef?.value = it }
                        .drawWithCache {
                            val path = Path()
                            var lastBg = Color.Transparent
                            var lastCorner = TooltipDefaults.PlainTooltipCornerRadius
                            onDrawBehind {
                                val anchor = obtainAnchorBounds() ?: return@onDrawBehind
                                val self = selfBoundsRef?.value ?: return@onDrawBehind
                                if (!anchor.isAttached || !self.isAttached) return@onDrawBehind
                                val bgColor = resolver.resolve(lastBg) {
                                    MiuixStyleProperties.Background.value.asColor()
                                }.also { lastBg = it }.takeOrElse { Color.Transparent }
                                val cr = resolver.resolve(lastCorner) {
                                    MiuixStyleProperties.CornerTopStart.value
                                }.also { lastCorner = it }.toPx()
                                val anchorCenterX = anchor.positionInWindow().x + anchor.size.width / 2f
                                val selfX = self.positionInWindow().x
                                val caretHalf = caretSize.width.toPx() / 2f
                                val minCenter = cr + caretHalf
                                if (size.width < 2 * minCenter) return@onDrawBehind
                                val centerX = (anchorCenterX - selfX).coerceIn(minCenter, size.width - minCenter)
                                val caretHeight = caretSize.height.toPx()
                                path.rewind()
                                if (caretOnTop) {
                                    path.moveTo(centerX, 0f)
                                    path.lineTo(centerX - caretHalf, caretHeight)
                                    path.lineTo(centerX + caretHalf, caretHeight)
                                } else {
                                    path.moveTo(centerX, size.height)
                                    path.lineTo(centerX - caretHalf, size.height - caretHeight)
                                    path.lineTo(centerX + caretHalf, size.height - caretHeight)
                                }
                                path.close()
                                drawPath(path, color = bgColor)
                            }
                        }
                } else {
                    Modifier
                },
            ),
    ) {
        Box(
            modifier = Modifier
                .padding(
                    top = if (drawCaret && caretOnTop) caretSize.height else 0.dp,
                    bottom = if (drawCaret && !caretOnTop) caretSize.height else 0.dp,
                )
                .then(modifiers.outer)
                .then(modifiers.overlay)
                .then(modifiers.contentPadding),
        ) {
            content()
        }
    }
}

/**
 * A plain tooltip convenience that wraps [TooltipBox] + [PlainTooltip] for a short text label.
 *
 * @param text the text label of the tooltip.
 * @param modifier the modifier applied to the anchor wrapper.
 * @param state the [TooltipState] controlling visibility.
 * @param enabled whether hover / long press on the anchor shows the tooltip.
 * @param positioning the preferred [TooltipAnchorPosition] of the tooltip.
 * @param style [MiuixStyle] overrides forwarded to [PlainTooltip].
 * @param content the anchor content.
 */
@Composable
fun TooltipBox(
    text: String,
    modifier: Modifier = Modifier,
    state: TooltipState = rememberTooltipState(isPersistent = false),
    enabled: Boolean = true,
    positioning: TooltipAnchorPosition = TooltipAnchorPosition.Below,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(positioning),
        tooltip = {
            PlainTooltip(style = style) {
                Text(
                    text = text,
                    style = MiuixTheme.textStyles.body2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        state = state,
        modifier = modifier,
        focusable = false,
        enableUserInput = enabled,
        content = content,
    )
}

/**
 * A rich tooltip convenience that wraps [TooltipBox] + [RichTooltip] with an optional title and a
 * single text action. The action invokes [onActionClick] then dismisses the tooltip.
 *
 * The tooltip is persistent: trigger it via long press / hover, or hoist [state] and call
 * [TooltipState.show] from the anchor's own click. It is dismissed by an outside tap, a back press,
 * or the action.
 *
 * @param text the body text of the tooltip.
 * @param modifier the modifier applied to the anchor wrapper.
 * @param state the [TooltipState] controlling visibility.
 * @param title the optional title shown above the body.
 * @param actionText the optional action label.
 * @param onActionClick called when the action is clicked, before the tooltip is dismissed.
 * @param enabled whether hover / long press on the anchor shows the tooltip.
 * @param positioning the preferred [TooltipAnchorPosition] of the tooltip.
 * @param style [MiuixStyle] overrides forwarded to [RichTooltip].
 * @param content the anchor content.
 */
@Composable
fun RichTooltipBox(
    text: String,
    modifier: Modifier = Modifier,
    state: TooltipState = rememberTooltipState(isPersistent = true),
    title: String? = null,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    positioning: TooltipAnchorPosition = TooltipAnchorPosition.Below,
    style: MiuixStyle = MiuixStyle,
    content: @Composable () -> Unit,
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(positioning),
        tooltip = {
            RichTooltip(
                title = title?.let {
                    {
                        Text(
                            text = it,
                            style = MiuixTheme.textStyles.subtitle,
                        )
                    }
                },
                action = actionText?.let {
                    {
                        TextButton(
                            text = it,
                            onClick = {
                                onActionClick?.invoke()
                                state.dismiss()
                            },
                            style = RichTooltipActionButtonStyle,
                        )
                    }
                },
                style = style,
            ) {
                Text(
                    text = text,
                    style = MiuixTheme.textStyles.body2,
                )
            }
        },
        state = state,
        modifier = modifier,
        focusable = true,
        enableUserInput = enabled,
        content = content,
    )
}

private val RichTooltipActionButtonStyle: MiuixStyle = MiuixStyle {
    background(Color.Transparent)
    contentColor(colors.primary)
    cornerRadius(TooltipDefaults.RichTooltipActionCornerRadius)
    minSize(width = 0.dp, height = 0.dp)
    contentPadding(TooltipDefaults.RichTooltipActionInsideMargin)
}

/**
 * Colors for [RichTooltip].
 *
 * @param containerColor container color of the rich tooltip.
 * @param contentColor color of the rich tooltip body text.
 * @param titleContentColor color of the rich tooltip title.
 * @param actionContentColor color of the rich tooltip action label.
 */
@Deprecated(
    message = "Use MiuixStyle with RichTooltip / RichTooltipBox instead.",
    level = DeprecationLevel.WARNING,
)
@Immutable
data class RichTooltipColors(
    val containerColor: Color,
    val contentColor: Color,
    val titleContentColor: Color,
    val actionContentColor: Color,
)

/**
 * Positions a tooltip on the preferred side of its anchor, centered on the cross axis, flipping to
 * the opposite side when there is no room and clamped to the window bounds.
 */
@Immutable
private class TooltipPopupPositionProvider(
    val positioning: TooltipAnchorPosition,
    private val spacing: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val resolved = positioning.resolve(layoutDirection)
        val centerX = anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
        val centerY = anchorBounds.top + (anchorBounds.height - popupContentSize.height) / 2

        var x = centerX
        var y = centerY
        when (resolved) {
            TooltipAnchorPosition.Below -> {
                val below = anchorBounds.bottom + spacing
                val above = anchorBounds.top - popupContentSize.height - spacing
                y = if (below + popupContentSize.height <= windowSize.height || above < 0) below else above
            }

            TooltipAnchorPosition.Above -> {
                val above = anchorBounds.top - popupContentSize.height - spacing
                val below = anchorBounds.bottom + spacing
                y = if (above >= 0 || below + popupContentSize.height > windowSize.height) above else below
            }

            TooltipAnchorPosition.Left -> {
                val left = anchorBounds.left - popupContentSize.width - spacing
                val right = anchorBounds.right + spacing
                x = if (left >= 0 || right + popupContentSize.width > windowSize.width) left else right
            }

            TooltipAnchorPosition.Right -> {
                val right = anchorBounds.right + spacing
                val left = anchorBounds.left - popupContentSize.width - spacing
                x = if (right + popupContentSize.width <= windowSize.width || left < 0) right else left
            }

            else -> {
                y = anchorBounds.bottom + spacing
            }
        }

        x = x.coerceIn(0, max(0, windowSize.width - popupContentSize.width))
        y = y.coerceIn(0, max(0, windowSize.height - popupContentSize.height))
        return IntOffset(x, y)
    }
}

private fun TooltipAnchorPosition.resolve(layoutDirection: LayoutDirection): TooltipAnchorPosition = when (this) {
    TooltipAnchorPosition.Start ->
        if (layoutDirection == LayoutDirection.Ltr) TooltipAnchorPosition.Left else TooltipAnchorPosition.Right

    TooltipAnchorPosition.End ->
        if (layoutDirection == LayoutDirection.Ltr) TooltipAnchorPosition.Right else TooltipAnchorPosition.Left

    else -> this
}

/**
 * Defaults for [TooltipBox], [PlainTooltip] and [RichTooltip].
 */
object TooltipDefaults {
    /** Sub-part key targeting the optional title inside [RichTooltip]. */
    val TitlePart = MiuixStylePartKey("Tooltip.Title")

    /** Sub-part key targeting the optional action inside [RichTooltip]. */
    val ActionPart = MiuixStylePartKey("Tooltip.Action")

    /** The default spacing between a tooltip and its anchor. */
    val SpacingBetweenTooltipAndAnchor = 8.dp

    /** The default size of the caret. */
    val caretSize = DpSize(16.dp, 8.dp)

    /** The default maximum width of a plain tooltip. */
    val PlainTooltipMaxWidth = 200.dp

    /** The default corner radius of a plain tooltip. */
    val PlainTooltipCornerRadius = 12.dp

    /** The default margin inside a plain tooltip. */
    val PlainTooltipInsideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp)

    /** Built-in default [MiuixStyle] for [PlainTooltip]. */
    val PlainDefaultStyle: MiuixStyle = MiuixStyle {
        background(colors.onSecondaryVariant)
        contentColor(colors.secondaryVariant)
        cornerRadius(PlainTooltipCornerRadius)
        clip(true)
        contentPadding(PlainTooltipInsideMargin)
        dropShadow(TooltipShadow)
    }

    /** The default container color of a plain tooltip (inverse surface). */
    @Deprecated(
        message = "Use TooltipDefaults.PlainDefaultStyle or MiuixTheme.colorScheme.onSecondaryVariant instead.",
        level = DeprecationLevel.WARNING,
    )
    val plainTooltipContainerColor: Color
        @Composable @ReadOnlyComposable
        get() = MiuixTheme.colorScheme.onSecondaryVariant

    /** The default content color of a plain tooltip. */
    @Deprecated(
        message = "Use TooltipDefaults.PlainDefaultStyle or MiuixTheme.colorScheme.secondaryVariant instead.",
        level = DeprecationLevel.WARNING,
    )
    val plainTooltipContentColor: Color
        @Composable @ReadOnlyComposable
        get() = MiuixTheme.colorScheme.secondaryVariant

    /** The default maximum width of a rich tooltip. */
    val RichTooltipMaxWidth = 320.dp

    /** The default corner radius of a rich tooltip. */
    val RichTooltipCornerRadius = 16.dp

    /** The default margin inside a rich tooltip. */
    val RichTooltipInsideMargin = PaddingValues(all = 16.dp)

    /** The default corner radius of a rich tooltip action button. */
    val RichTooltipActionCornerRadius = 8.dp

    /** The default margin inside a rich tooltip action button. */
    val RichTooltipActionInsideMargin = PaddingValues(horizontal = 12.dp, vertical = 6.dp)

    /** Built-in default [MiuixStyle] for [RichTooltip]. */
    val RichDefaultStyle: MiuixStyle = MiuixStyle {
        background(colors.surfaceContainer)
        contentColor(colors.onSurfaceContainerVariant)
        cornerRadius(RichTooltipCornerRadius)
        clip(true)
        contentPadding(RichTooltipInsideMargin)
        dropShadow(TooltipShadow)
        part(TitlePart) {
            contentColor(colors.onSurfaceContainer)
        }
        part(ActionPart) {
            contentColor(colors.primary)
        }
    }

    /** Returns a [Shape] that, when passed as `caretShape`, enables the Miuix tooltip caret. */
    fun caretShape(): Shape = TooltipCaretShape

    @Deprecated(
        message = "Use MiuixStyle with RichTooltip / RichTooltipBox instead.",
        level = DeprecationLevel.WARNING,
    )
    @Suppress("DEPRECATION")
    @Composable
    fun richTooltipColors(
        containerColor: Color = MiuixTheme.colorScheme.surfaceContainer,
        contentColor: Color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
        titleContentColor: Color = MiuixTheme.colorScheme.onSurfaceContainer,
        actionContentColor: Color = MiuixTheme.colorScheme.primary,
    ): RichTooltipColors = remember(containerColor, contentColor, titleContentColor, actionContentColor) {
        RichTooltipColors(
            containerColor = containerColor,
            contentColor = contentColor,
            titleContentColor = titleContentColor,
            actionContentColor = actionContentColor,
        )
    }

    /**
     * Returns a [PopupPositionProvider] that positions a tooltip on the [positioning] side of its
     * anchor.
     *
     * @param positioning the preferred [TooltipAnchorPosition].
     * @param spacingBetweenTooltipAndAnchor the spacing between the tooltip and the anchor.
     */
    @Composable
    fun rememberTooltipPositionProvider(
        positioning: TooltipAnchorPosition = TooltipAnchorPosition.Below,
        spacingBetweenTooltipAndAnchor: Dp = SpacingBetweenTooltipAndAnchor,
    ): PopupPositionProvider {
        val spacingPx = with(LocalDensity.current) { spacingBetweenTooltipAndAnchor.roundToPx() }
        return remember(positioning, spacingPx) {
            TooltipPopupPositionProvider(positioning, spacingPx)
        }
    }
}

private val TooltipShadow = Shadow(
    radius = 10.dp,
    color = Color.Black,
    alpha = 0.1f,
)

private object TooltipCaretShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val path = Path().apply {
            moveTo(size.width / 2f, 0f)
            lineTo(0f, size.height)
            lineTo(size.width, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}
