// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.LayerOutsets
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt
import top.yukonga.miuix.kmp.basic.verticalScrollBar
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassShadow
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.GlassStyle
import top.yukonga.miuix.kmp.material.drawEdgeStroke
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.squircle.rememberSquircleShape
import top.yukonga.miuix.kmp.window.LocalWindowComponentFrame

/**
 * Size limits and window margin for a glass popup.
 *
 * @property minWidth Minimum panel width.
 * @property maxWidth Maximum panel width.
 * @property maxHeight Maximum panel height before content scrolls; also bounded by the window safe area, host, and [safeMargin].
 * @property safeMargin Minimum margin from the window's safe area and the popup host edges.
 */
@Immutable
data class GlassPopupSizing(
    val minWidth: Dp = GlassPopupDefaults.MinWidth,
    val maxWidth: Dp = GlassPopupDefaults.MaxWidth,
    val maxHeight: Dp = GlassPopupDefaults.MaxHeight,
    val safeMargin: Dp = GlassPopupDefaults.SafeMargin,
)

/**
 * Surface appearance of a glass popup.
 *
 * @property style Glass style supplying blur and rim geometry; glass shading is disabled.
 * @property alpha Material opacity multiplier.
 * @property stroke Optional bloom stroke.
 * @property shadow Optional panel shadow.
 * @property material Panel material.
 * @property containerColor Opaque fill used without a backdrop; stroke and shadow remain.
 */
@Immutable
data class GlassPopupVisuals(
    val style: GlassStyle,
    val alpha: Float,
    val stroke: EdgeStroke?,
    val shadow: GlassShadow?,
    val material: GlassMaterial?,
    val containerColor: Color,
)

/** Panel bounds and corner radius for an animation frame. */
@Immutable
data class GlassPopupFrame(
    val rect: Rect,
    val cornerRadius: Dp,
)

/** Final popup bounds and vertical anchor alignment. */
@Immutable
class GlassPopupPlacement internal constructor(
    val rect: Rect,
    /** Whether the panel aligns to the anchor's top rather than its bottom. */
    val alignTop: Boolean,
)

/**
 * Aligns the popup to the anchor's end edge and clamps it to the window's safe margins.
 * Opens upward when there is insufficient space below and more space above.
 * A top-edge anchor may use the margin space, but never cross the safe-area boundary.
 * All bounds, sizes and margins use window coordinates and pixel units.
 */
internal fun alignPopupLeft(
    anchorLeft: Float,
    anchorRight: Float,
    width: Float,
    direction: LayoutDirection,
    horizontalAlignment: Alignment.Horizontal,
): Float = when (horizontalAlignment) {
    Alignment.Start -> if (direction == LayoutDirection.Ltr) anchorLeft else anchorRight - width
    Alignment.CenterHorizontally -> (anchorLeft + anchorRight - width) * 0.5f
    else -> if (direction == LayoutDirection.Ltr) anchorRight - width else anchorLeft
}

internal fun placeGlassPopup(
    anchor: Rect,
    size: Size,
    margin: Float,
    window: Rect,
    direction: LayoutDirection,
    horizontalAlignment: Alignment.Horizontal = Alignment.End,
): GlassPopupPlacement {
    val alignedLeft = alignPopupLeft(anchor.left, anchor.right, size.width, direction, horizontalAlignment)
    val minLeft = window.left + margin
    val left = alignedLeft
        .coerceIn(minLeft, (window.right - size.width - margin).coerceAtLeast(minLeft))
    val minTop = minOf(window.top + margin, anchor.top).coerceAtLeast(window.top)
    val below = window.bottom - margin - anchor.top
    val above = anchor.bottom - minTop
    val alignTop = size.height <= below || below >= above
    val wanted = if (alignTop) anchor.top else anchor.bottom - size.height
    val top = wanted.coerceIn(minTop, (window.bottom - size.height - margin).coerceAtLeast(minTop))
    return GlassPopupPlacement(Rect(left, top, left + size.width, top + size.height), alignTop)
}

/** Whether [GlassPopupItem] rows inside [GlassPopupSurface] should attach pointer/selection handlers. */
internal val LocalGlassPopupInteractive = compositionLocalOf { true }

private val ConsumeInitialPointerInput: Modifier = Modifier.pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
        }
    }
}

private fun Modifier.frozenVerticalScroll(scrollState: ScrollState): Modifier = clipToBounds().layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(maxHeight = Constraints.Infinity))
    val height = placeable.height.coerceIn(constraints.minHeight, constraints.maxHeight)
    val offset = scrollState.value.coerceIn(0, (placeable.height - height).coerceAtLeast(0))
    layout(placeable.width, height) {
        placeable.place(0, -offset)
    }
}

/**
 * The dismiss layer and the panel are siblings so that only the panel follows the transition.
 *
 * @param onDismissRequest Called when a tap outside should close the menu.
 * @param backdrop The [Backdrop] behind the glass. `null` uses [GlassPopupVisuals.containerColor]
 *   while retaining the configured bloom stroke and shadow.
 * @param modifier The modifier applied to the panel.
 * @param sizing Panel size limits and window margin.
 * @param visuals Panel surface appearance.
 * @param surface Optional background layers, drawn behind the rows inside the panel silhouette.
 * @param contentPadding Padding around the rows.
 * @param panelLayer Layer properties applied to the whole panel.
 * @param overlay Drawn over the panel and its rows, inside the silhouette.
 * @param frame Current panel bounds and corner radius, given the final panel size and the window
 *   safe area. Bounds use window coordinates; the surface maps them into its own host.
 * @param contentLayer Row layer properties, given the final panel size and current window bounds.
 * @param reveal Optional opening clip, such as [popupClipReveal].
 * @param onMeasured Called with the final panel size on each measurement.
 * @param interactive Whether the panel's rows can receive input and accessibility actions.
 * @param dismissible Whether the popup is open and intercepts outside touches for dismissal. When
 *   `false` (closing exit animation), both the outside dismiss layer and panel pointer handlers
 *   detach so touches pass straight through to the anchor and underlying content.
 * @param scrollable Whether rows scroll within the safe-area-constrained viewport.
 * @param content The rows.
 */
@OptIn(ExperimentalScrollBarApi::class)
@Composable
internal fun BoxScope.GlassPopupSurface(
    onDismissRequest: () -> Unit,
    backdrop: Backdrop?,
    sizing: GlassPopupSizing,
    visuals: GlassPopupVisuals,
    contentPadding: PaddingValues,
    panelLayer: GraphicsLayerScope.() -> Unit,
    overlay: DrawScope.() -> Unit,
    frame: Density.(end: Size, windowBounds: Rect) -> GlassPopupFrame,
    contentLayer: GraphicsLayerScope.(end: Size, rect: Rect) -> Unit,
    modifier: Modifier = Modifier,
    reveal: Modifier = Modifier,
    shadowAlpha: () -> Float = { visuals.alpha },
    surface: (@Composable BoxScope.(GlassShape) -> Unit)? = null,
    onMeasured: ((Size) -> Unit)? = null,
    interactive: Boolean = true,
    dismissible: Boolean = true,
    scrollable: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    val systemBars = WindowInsets.systemBars
    val displayCutout = WindowInsets.displayCutout
    val frameInsets = LocalWindowComponentFrame.current?.insets
    val safeInsets = remember(systemBars, displayCutout, frameInsets) {
        val base = systemBars.union(displayCutout)
        if (frameInsets != null) base.union(frameInsets) else base
    }
    val windowInfo = LocalWindowInfo.current
    val hostOrigin = remember { mutableStateOf(Offset.Zero) }
    if (dismissible) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            // System cancellation is a consumed up event, not an outside release.
                            val released = change.changedToUp()
                            change.consume()
                            if (!change.pressed) {
                                if (released) currentOnDismissRequest()
                                break
                            }
                        }
                    }
                },
        )
    }

    val density = LocalDensity.current
    val shadowOutsets = remember(visuals.shadow, density) {
        with(density) { popupShadowOutsets(visuals.shadow) }
    }
    val measured = remember { MeasuredPanel() }
    // Intrinsic traversals depend only on content, constraints and child count, not on the
    // animated bounds that re-measure the panel each frame.
    val intrinsics = remember { PopupIntrinsicCache() }
    val contentToken = remember(content) { Any() }
    val shape = rememberSquircleShape(
        remember(measured) {
            val corner = MeasuredCorner(measured)
            GlassShape(corner, corner, corner, corner)
        },
    )

    val rowsInteractive = interactive && dismissible

    Layout(
        // Outside the placement modifier so it reports the host origin, not the panel offset.
        modifier = modifier
            .onGloballyPositioned { hostOrigin.value = it.positionInWindow() }
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                layout(constraints.maxWidth, constraints.maxHeight) {
                    placeable.place(
                        (measured.rect.left - hostOrigin.value.x).fastRoundToInt(),
                        (measured.rect.top - hostOrigin.value.y).fastRoundToInt(),
                    )
                }
            }
            .graphicsLayer {
                panelLayer()
                // Include shadow pixels in the offscreen buffer used when alpha is below one.
                outsets = shadowOutsets
            }
            .then(reveal)
            .glassShadow(shape, visuals.shadow, shadowAlpha)
            .clip(shape)
            .drawWithContent {
                drawContent()
                overlay()
            }
            .then(
                when {
                    rowsInteractive -> Modifier
                    dismissible -> Modifier.clearAndSetSemantics { }.then(ConsumeInitialPointerInput)
                    else -> Modifier.clearAndSetSemantics { }
                },
            ),
        content = {
            Box {
                if (surface != null) {
                    surface(shape)
                } else {
                    GlassPopupBackground(backdrop, shape, visuals)
                }
            }
            CompositionLocalProvider(LocalGlassPopupInteractive provides rowsInteractive) {
                val scrollModifier = if (scrollable) {
                    val scrollState = rememberScrollState()
                    if (dismissible) {
                        Modifier
                            .verticalScrollBar(
                                state = scrollState,
                                trackPadding = PaddingValues(vertical = 16.dp),
                                isFadeEnabled = false,
                                interactive = false,
                            )
                            .verticalScroll(scrollState)
                    } else {
                        Modifier.frozenVerticalScroll(scrollState)
                    }
                } else {
                    Modifier
                }
                GlassPopupColumn(
                    modifier = scrollModifier.padding(contentPadding),
                    content = content,
                )
            }
        },
    ) { measurables, constraints ->
        // Measure and place against the same bounds, including hosts offset by inset padding or a rail.
        val containerSize = windowInfo.containerSize
        val windowWidth = containerSize.width.coerceAtLeast(0)
        val windowHeight = containerSize.height.coerceAtLeast(0)
        val safeLeft = safeInsets.getLeft(this, layoutDirection).coerceIn(0, windowWidth)
        val safeTop = safeInsets.getTop(this).coerceIn(0, windowHeight)
        val safeRight = (windowWidth - safeInsets.getRight(this, layoutDirection)).coerceIn(safeLeft, windowWidth)
        val safeBottom = (windowHeight - safeInsets.getBottom(this)).coerceIn(safeTop, windowHeight)
        val origin = hostOrigin.value
        val left = maxOf(safeLeft.toFloat(), origin.x)
        val top = maxOf(safeTop.toFloat(), origin.y)
        val placementBounds = Rect(
            left = left,
            top = top,
            right = minOf(safeRight.toFloat(), origin.x + constraints.maxWidth).coerceAtLeast(left),
            bottom = minOf(safeBottom.toFloat(), origin.y + constraints.maxHeight).coerceAtLeast(top),
        )
        val margins = if (scrollable) sizing.safeMargin.toPx() * 2f else 0f
        val availableWidth = (placementBounds.width - margins).toInt().coerceAtLeast(0)
        val availableHeight = (placementBounds.height - margins).toInt().coerceAtLeast(0)
        val widest = sizing.maxWidth.roundToPx().coerceAtMost(availableWidth)
        val narrowest = sizing.minWidth.roundToPx().coerceAtMost(widest)
        val tallest = sizing.maxHeight.roundToPx().coerceAtMost(availableHeight)
        val width = intrinsics.width(contentToken, widest, tallest, measurables.size) {
            measurables[1].maxIntrinsicWidth(tallest)
        }.coerceIn(narrowest, widest)
        val viewportHeight = if (scrollable) {
            intrinsics.height(contentToken, width, tallest, measurables.size) {
                measurables[1].minIntrinsicHeight(width)
            }.coerceAtMost(tallest)
        } else {
            tallest
        }
        val foreground = measurables[1].measure(
            Constraints(minWidth = width, maxWidth = width, minHeight = 0, maxHeight = viewportHeight),
        )
        measured.end = Size(foreground.width.toFloat(), foreground.height.toFloat())
        onMeasured?.invoke(measured.end)
        val current = frame(measured.end, placementBounds)
        measured.rect = current.rect
        measured.cornerRadius = current.cornerRadius
        val panelWidth = current.rect.width.fastRoundToInt().coerceAtLeast(0)
        val panelHeight = current.rect.height.fastRoundToInt().coerceAtLeast(0)
        val localLeft = current.rect.left - origin.x
        val localTop = current.rect.top - origin.y
        // Material and rim follow the animated silhouette; rows retain their settled size.
        val background = measurables[0].measure(Constraints.fixed(panelWidth, panelHeight))
        layout(panelWidth, panelHeight) {
            background.place(0, 0)
            foreground.placeWithLayer(0, 0) {
                transformOrigin = TransformOrigin(0f, 0f)
                contentLayer(measured.end, measured.rect)
                // Use this frame's bounds, including the scroll viewport, without rounding its motion.
                translationX = localLeft - localLeft.fastRoundToInt()
                translationY = localTop - localTop.fastRoundToInt()
            }
        }
    }
}

/** A background layer that follows the panel without transforming its foreground content. */
@Composable
internal fun BoxScope.GlassPopupBackground(
    backdrop: Backdrop?,
    shape: GlassShape,
    visuals: GlassPopupVisuals,
    modifier: Modifier = Modifier,
    underlayMaterial: GlassMaterial? = null,
) {
    Box(
        modifier = Modifier.matchParentSize().then(modifier).then(
            if (backdrop == null || !isRuntimeShaderSupported()) {
                Modifier.background(visuals.containerColor).drawWithContent {
                    drawContent()
                    visuals.stroke?.let { drawEdgeStroke(shape, it, visuals.alpha) }
                }
            } else if (underlayMaterial != null) {
                Modifier.glassOnActionBar(
                    backdrop = backdrop,
                    shape = shape,
                    style = visuals.style,
                    alpha = visuals.alpha,
                    material = visuals.material,
                    underlayMaterial = underlayMaterial,
                    stroke = visuals.stroke,
                )
            } else {
                Modifier.glass(
                    backdrop = backdrop,
                    shape = shape,
                    style = visuals.style,
                    alpha = visuals.alpha,
                    material = visuals.material,
                    stroke = visuals.stroke,
                    shading = false,
                )
            },
        ),
    )
}

/** Reserve space for self-blur even when the surface has no shadow. */
internal fun Density.barTransitionOutsets(shadow: GlassShadow?): LayerOutsets {
    val bounds = popupShadowOutsets(shadow)
    val blur = GlassMotion.NAV_HIDE_BLUR_DP.dp
    return LayerOutsets(
        left = bounds.left + blur,
        top = bounds.top + blur,
        right = bounds.right + blur,
        bottom = bounds.bottom + blur,
    )
}

/** Match drawGlassShadow's bounds, including its density conversion and offset. */
internal fun Density.popupShadowOutsets(shadow: GlassShadow?): LayerOutsets {
    if (shadow == null) return LayerOutsets.Zero
    val sourceScale = density / GlassDefaults.SourceDensity
    val reach = (shadow.radius * sourceScale).coerceAtLeast(1f)
    val x = shadow.offsetX * sourceScale
    val y = shadow.offsetY * sourceScale
    return LayerOutsets(
        left = (reach - x).coerceAtLeast(0f).toDp(),
        top = (reach - y).coerceAtLeast(0f).toDp(),
        right = (reach + x).coerceAtLeast(0f).toDp(),
        bottom = (reach + y).coerceAtLeast(0f).toDp(),
    )
}

/** Panel intrinsic sizing reused across the frames of one popup transition. */
private class PopupIntrinsicCache {
    private var token: Any? = null
    private var widest = -1
    private var tallest = -1
    private var children = -1
    private var intrinsicWidth = 0
    private var heightWidth = -1
    private var intrinsicHeight = 0

    fun width(token: Any?, widest: Int, tallest: Int, children: Int, compute: () -> Int): Int {
        if (token === this.token && widest == this.widest && tallest == this.tallest && children == this.children) {
            return intrinsicWidth
        }
        this.token = token
        this.widest = widest
        this.tallest = tallest
        this.children = children
        intrinsicWidth = compute()
        heightWidth = -1
        return intrinsicWidth
    }

    fun height(token: Any?, width: Int, tallest: Int, children: Int, compute: () -> Int): Int {
        if (token === this.token && width == heightWidth && tallest == this.tallest && children == this.children) {
            return intrinsicHeight
        }
        heightWidth = width
        intrinsicHeight = compute()
        return intrinsicHeight
    }
}

/**
 * Geometry shared within the measurement pass. Not snapshot state: writes during measurement
 * must not invalidate that pass or defer geometry updates to the next frame.
 */
private class MeasuredPanel {
    var end: Size = Size.Zero
    var rect: Rect = Rect.Zero
    var cornerRadius: Dp = 0.dp
}

/** Resolves the animated radius at draw time to avoid a one-frame delay. */
private class MeasuredCorner(private val measured: MeasuredPanel) : CornerSize {
    override fun toPx(shapeSize: Size, density: Density): Float = with(density) { measured.cornerRadius.toPx() }

    override fun toString(): String = "MeasuredCorner"
}
