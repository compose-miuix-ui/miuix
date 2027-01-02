// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LayerOutsets
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassShadow
import top.yukonga.miuix.kmp.material.GlassStyle

/**
 * Anchor geometry and appearance for a [GlassTransformPopup] or [GlassDropdownPopup].
 *
 * Create with [rememberGlassPopupAnchor], attach [glassPopupAnchor] to the control and optionally
 * use [glassPopupAnchorContent] to identify the content copied during the transition.
 */
@Stable
class GlassPopupAnchor {

    internal var cascadingState: GlassCascadingPopupState? by mutableStateOf(null)

    internal var secondaryBackProgressState: State<Float>? by mutableStateOf(null)

    /** Predictive-back progress published by an attached [GlassDropdownPopup]. */
    internal var dropdownBackProgressState: State<Float>? by mutableStateOf(null)

    /** Keeps the restored value visible while its fade outlives the dropdown's popup host. */
    internal var dropdownRetainedValueAlpha: Float by mutableFloatStateOf(0f)

    /**
     * Secondary predictive-back progress, including cancellation recovery and the retained exit
     * fraction. Read inside a draw/layer callback to make custom arrows follow the menu:
     * `arrowRotation = { rotation * (1f - anchor.secondaryBackProgress) }`.
     */
    val secondaryBackProgress: Float get() = secondaryBackProgressState?.value ?: 0f

    /** Material supplied by an attached glass button, including its resolved backdrop. */
    internal var surface: GlassAnchorSurface? by mutableStateOf(null)

    /** Expanded menu appearance shared with a secondary popup. */
    internal var popupVisuals: GlassPopupVisuals? by mutableStateOf(null)

    /** Button surface progress, separate from shadow opacity. */
    internal var surfaceProgress: State<Float>? by mutableStateOf(null)
    internal var surfaceMaterialAlpha: Float by mutableFloatStateOf(1f)
    internal val surfaceVisibility: Float get() = surfaceProgress?.value ?: 1f
    internal var surfaceFloating: Boolean by mutableStateOf(false)

    internal var containerCoordinates: LayoutCoordinates? = null
    internal var cachedContainerBounds: Rect? = null
    private var containerBoundsTick by mutableIntStateOf(0)

    /** The control's outer bounds in window coordinates. */
    internal val containerBounds: Rect
        get() {
            if (contentHidden) {
                @Suppress("UNUSED_EXPRESSION")
                containerBoundsTick
            }
            val cached = cachedContainerBounds
            if (cached != null) return cached
            val coordinates = containerCoordinates?.takeIf { it.isAttached } ?: return Rect.Zero
            return coordinates.boundsInWindow().also { cachedContainerBounds = it }
        }

    internal var contentCoordinates: LayoutCoordinates? = null
    internal var cachedContentBounds: Rect? = null
    private var contentBoundsTick by mutableIntStateOf(0)

    /** Control content bounds in window coordinates. */
    internal val contentBounds: Rect
        get() {
            if (contentHidden) {
                @Suppress("UNUSED_EXPRESSION")
                contentBoundsTick
            }
            val cached = cachedContentBounds
            if (cached != null) return cached
            val coordinates = contentCoordinates?.takeIf { it.isAttached } ?: return Rect.Zero
            return coordinates.boundsInWindow().also { cachedContentBounds = it }
        }

    internal var dropdownValueCoordinates: LayoutCoordinates? = null
    internal var cachedDropdownValueBounds: Rect? = null
    private var dropdownValueTick by mutableIntStateOf(0)

    /** The dropdown's value and chevron bounds in window coordinates. */
    internal var dropdownValueBounds: Rect?
        get() {
            @Suppress("UNUSED_EXPRESSION")
            dropdownValueTick
            val cached = cachedDropdownValueBounds
            if (cached != null) return cached
            val coordinates = dropdownValueCoordinates?.takeIf { it.isAttached } ?: return null
            return coordinates.boundsInWindow().also { cachedDropdownValueBounds = it }
        }
        set(value) {
            dropdownValueCoordinates = null
            cachedDropdownValueBounds = value
            dropdownValueTick++
        }

    /** Control corner radius used at the collapsed endpoint. */
    internal var cornerRadius: Dp = 0.dp

    /** Whether to keep the panel opaque during the transition instead of fading with the icon. */
    internal var floating: Boolean = false

    /** Hides the whole transform anchor, or only the dropdown value, while the popup is open. */
    internal var contentHidden: Boolean by mutableStateOf(false)

    /** Dropdown value opacity; a [State] so the fade only invalidates draw. */
    internal var valueAlphaState: State<Float>? by mutableStateOf(null)

    /** Value opacity during predictive-back collapse. */
    internal val dropdownValueAlpha: Float
        get() = (dropdownBackProgressState?.value ?: dropdownRetainedValueAlpha).coerceIn(0f, 1f)

    internal val reboundBounds = Animatable(0f)
    internal val reboundCenter = Animatable(0f)
    internal var reboundScaleXFactor: Float by mutableFloatStateOf(0f)
    internal var reboundScaleYFactor: Float by mutableFloatStateOf(0f)
    internal var reboundOffsetX: Float by mutableFloatStateOf(0f)
    internal var reboundOffsetY: Float by mutableFloatStateOf(0f)
    internal var coroutineScope: CoroutineScope? = null

    internal fun startCloseRebound(
        boundsValue: Float,
        boundsVelocity: Float,
        centerValue: Float,
        centerVelocity: Float,
        scaleXFactor: Float,
        scaleYFactor: Float,
        offsetX: Float,
        offsetY: Float,
    ) {
        val hasBoundsRebound = (boundsValue < 0f || boundsVelocity < 0f) && (scaleXFactor > 0f || scaleYFactor > 0f)
        val hasCenterRebound = (centerValue < 0f || centerVelocity < 0f) && (offsetX != 0f || offsetY != 0f)
        if (!hasBoundsRebound && !hasCenterRebound) return
        reboundScaleXFactor = scaleXFactor
        reboundScaleYFactor = scaleYFactor
        reboundOffsetX = offsetX
        reboundOffsetY = offsetY
        val scope = coroutineScope ?: return
        if (hasBoundsRebound) {
            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                reboundBounds.snapTo(boundsValue)
                reboundBounds.animateTo(
                    targetValue = 0f,
                    animationSpec = GlassMotion.transformBounds(false),
                    initialVelocity = boundsVelocity,
                )
            }
        }
        if (hasCenterRebound) {
            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                reboundCenter.snapTo(centerValue)
                reboundCenter.animateTo(
                    targetValue = 0f,
                    animationSpec = GlassMotion.transformCenter(false),
                    initialVelocity = centerVelocity,
                )
            }
        }
    }

    internal fun cancelCloseRebound() {
        val scope = coroutineScope ?: return
        if (reboundBounds.isRunning || reboundBounds.value != 0f) {
            scope.launch(start = CoroutineStart.UNDISPATCHED) { reboundBounds.snapTo(0f) }
        }
        if (reboundCenter.isRunning || reboundCenter.value != 0f) {
            scope.launch(start = CoroutineStart.UNDISPATCHED) { reboundCenter.snapTo(0f) }
        }
    }

    internal fun updateContainerCoordinates(coordinates: LayoutCoordinates) {
        containerCoordinates = coordinates
        cachedContainerBounds = null
        if (contentHidden) containerBoundsTick++
    }

    internal fun clearContainerCoordinates(coordinates: LayoutCoordinates?) {
        if (containerCoordinates === coordinates) {
            containerCoordinates = null
            cachedContainerBounds = null
        }
    }

    internal fun updateContentCoordinates(coordinates: LayoutCoordinates) {
        contentCoordinates = coordinates
        cachedContentBounds = null
        if (contentHidden) contentBoundsTick++
    }

    internal fun clearContentCoordinates(coordinates: LayoutCoordinates?) {
        if (contentCoordinates === coordinates) {
            contentCoordinates = null
            cachedContentBounds = null
        }
    }

    internal fun updateDropdownValueCoordinates(coordinates: LayoutCoordinates) {
        val wasNull = dropdownValueCoordinates == null
        dropdownValueCoordinates = coordinates
        cachedDropdownValueBounds = null
        if (wasNull || contentHidden) dropdownValueTick++
    }

    internal fun freezeDropdownValueBounds() {
        if (dropdownValueCoordinates != null) {
            cachedDropdownValueBounds = dropdownValueBounds
            dropdownValueCoordinates = null
        }
    }

    internal fun clearDropdownValueCoordinates(coordinates: LayoutCoordinates?) {
        if (dropdownValueCoordinates === coordinates) {
            dropdownValueCoordinates = null
            cachedDropdownValueBounds = null
        }
    }
}

/** The button's sampling and colour treatment at the collapsed endpoint of its menu. */
internal data class GlassAnchorSurface(
    val backdrop: Backdrop?,
    val style: GlassStyle,
    val material: GlassMaterial,
    val underlayMaterial: GlassMaterial?,
    val stroke: EdgeStroke?,
    val fill: Color,
    val shadow: GlassShadow?,
)

/** Marks the button's modifier so its renderer can publish the actual surface to this anchor. */
internal data class GlassPopupAnchorElement(
    val anchor: GlassPopupAnchor,
    val cornerRadius: Dp,
    val floating: Boolean,
) : ModifierNodeElement<GlassPopupAnchorNode>() {
    override fun create(): GlassPopupAnchorNode = GlassPopupAnchorNode(anchor, cornerRadius, floating)

    override fun update(node: GlassPopupAnchorNode) {
        node.update(anchor, cornerRadius, floating)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "glassPopupAnchor"
        properties["cornerRadius"] = cornerRadius
        properties["floating"] = floating
    }
}

internal class GlassPopupAnchorNode(
    private var anchor: GlassPopupAnchor,
    private var cornerRadius: Dp,
    private var floating: Boolean,
) : Modifier.Node(),
    LayoutModifierNode,
    GlobalPositionAwareModifierNode {
    private var lastCoordinates: LayoutCoordinates? = null

    override fun onAttach() {
        anchor.cornerRadius = cornerRadius
        anchor.floating = floating
    }

    fun update(anchor: GlassPopupAnchor, cornerRadius: Dp, floating: Boolean) {
        if (this.anchor !== anchor) {
            this.anchor.clearContainerCoordinates(lastCoordinates)
            this.anchor = anchor
            lastCoordinates?.takeIf { it.isAttached }?.let { anchor.updateContainerCoordinates(it) }
        }
        this.cornerRadius = cornerRadius
        this.floating = floating
        anchor.cornerRadius = cornerRadius
        anchor.floating = floating
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        lastCoordinates = coordinates
        anchor.updateContainerCoordinates(coordinates)
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                val hidden = anchor.contentHidden
                alpha = if (hidden) 0f else 1f
                if (!hidden) {
                    val boundsVal = anchor.reboundBounds.value
                    val centerVal = anchor.reboundCenter.value
                    scaleX = (1f + anchor.reboundScaleXFactor * boundsVal).coerceAtLeast(0.5f)
                    scaleY = (1f + anchor.reboundScaleYFactor * boundsVal).coerceAtLeast(0.5f)
                    translationX = anchor.reboundOffsetX * centerVal
                    translationY = anchor.reboundOffsetY * centerVal
                }
            }
        }
    }

    override fun onDetach() {
        anchor.clearContainerCoordinates(lastCoordinates)
        lastCoordinates = null
    }
}

private data class GlassPopupAnchorContentElement(
    val anchor: GlassPopupAnchor,
) : ModifierNodeElement<GlassPopupAnchorContentNode>() {
    override fun create(): GlassPopupAnchorContentNode = GlassPopupAnchorContentNode(anchor)

    override fun update(node: GlassPopupAnchorContentNode) {
        node.update(anchor)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "glassPopupAnchorContent"
    }
}

private class GlassPopupAnchorContentNode(
    private var anchor: GlassPopupAnchor,
) : Modifier.Node(),
    GlobalPositionAwareModifierNode {
    private var lastCoordinates: LayoutCoordinates? = null

    fun update(anchor: GlassPopupAnchor) {
        if (this.anchor !== anchor) {
            this.anchor.clearContentCoordinates(lastCoordinates)
            this.anchor = anchor
            lastCoordinates?.takeIf { it.isAttached }?.let { anchor.updateContentCoordinates(it) }
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        lastCoordinates = coordinates
        anchor.updateContentCoordinates(coordinates)
    }

    override fun onDetach() {
        anchor.clearContentCoordinates(lastCoordinates)
        lastCoordinates = null
    }
}

private data class GlassPopupAnchorRowElement(
    val anchor: GlassPopupAnchor,
) : ModifierNodeElement<GlassPopupAnchorRowNode>() {
    override fun create(): GlassPopupAnchorRowNode = GlassPopupAnchorRowNode(anchor)

    override fun update(node: GlassPopupAnchorRowNode) {
        node.update(anchor)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "glassPopupAnchorRow"
    }
}

private class GlassPopupAnchorRowNode(
    private var anchor: GlassPopupAnchor,
) : Modifier.Node(),
    GlobalPositionAwareModifierNode {
    private var lastCoordinates: LayoutCoordinates? = null

    fun update(anchor: GlassPopupAnchor) {
        if (this.anchor !== anchor) {
            this.anchor.clearContainerCoordinates(lastCoordinates)
            this.anchor = anchor
            lastCoordinates?.takeIf { it.isAttached }?.let { anchor.updateContainerCoordinates(it) }
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        lastCoordinates = coordinates
        anchor.updateContainerCoordinates(coordinates)
    }

    override fun onDetach() {
        anchor.clearContainerCoordinates(lastCoordinates)
        lastCoordinates = null
    }
}

private data class GlassPopupAnchorValueElement(
    val anchor: GlassPopupAnchor,
    val trackBounds: Boolean,
) : ModifierNodeElement<GlassPopupAnchorValueNode>() {
    override fun create(): GlassPopupAnchorValueNode = GlassPopupAnchorValueNode(anchor, trackBounds)

    override fun update(node: GlassPopupAnchorValueNode) {
        node.update(anchor, trackBounds)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "glassPopupAnchorValue"
        properties["trackBounds"] = trackBounds
    }
}

private class GlassPopupAnchorValueNode(
    private var anchor: GlassPopupAnchor,
    private var trackBounds: Boolean,
) : Modifier.Node(),
    LayoutModifierNode,
    GlobalPositionAwareModifierNode {
    private var lastCoordinates: LayoutCoordinates? = null

    fun update(anchor: GlassPopupAnchor, trackBounds: Boolean) {
        if (this.anchor !== anchor) {
            this.anchor.clearDropdownValueCoordinates(lastCoordinates)
            this.anchor = anchor
        }
        val wasTracking = this.trackBounds
        this.trackBounds = trackBounds
        if (trackBounds) {
            lastCoordinates?.takeIf { it.isAttached }?.let { anchor.updateDropdownValueCoordinates(it) }
        } else if (wasTracking) {
            anchor.freezeDropdownValueBounds()
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        lastCoordinates = coordinates
        if (trackBounds) {
            anchor.updateDropdownValueCoordinates(coordinates)
        }
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                val currentAlpha = maxOf(anchor.valueAlphaState?.value ?: 1f, anchor.dropdownValueAlpha)
                alpha = currentAlpha
                val blurRadius = AnchorValueBlurRadius.toPx() * (1f - currentAlpha).coerceIn(0f, 1f)
                renderEffect = if (blurRadius > 0.1f) BlurEffect(blurRadius, blurRadius, TileMode.Decal) else null
                outsets = if (currentAlpha < 1f) AnchorValueLayerOutsets else LayerOutsets.Zero
            }
        }
    }

    override fun onDetach() {
        anchor.clearDropdownValueCoordinates(lastCoordinates)
        lastCoordinates = null
    }
}

private val AnchorValueBlurRadius = 4.dp
private val AnchorValueLayerOutsets = LayerOutsets(left = 12.dp, top = 16.dp, right = 12.dp, bottom = 16.dp)

/**
 * Remembers a [GlassPopupAnchor] and its value fade, which must continue after the popup exits.
 */
@Composable
fun rememberGlassPopupAnchor(): GlassPopupAnchor {
    val scope = rememberCoroutineScope()
    val anchor = remember { GlassPopupAnchor() }
    val alpha = animateFloatAsState(
        targetValue = if (anchor.contentHidden) 0f else 1f,
        animationSpec = GlassMotion.default(),
        label = "glassPopupAnchorValue",
    )
    // Publishing the State itself keeps the caller out of the fade's recomposition scope.
    SideEffect { anchor.coroutineScope = scope }
    SideEffect { anchor.valueAlphaState = alpha }
    return anchor
}

/**
 * Reports a control's bounds to [anchor] and hides it while its menu is open.
 *
 * Apply to the control's outermost node, not its icon. On [GlassIconButton], this also supplies
 * the button's backdrop and surface appearance for the popup's collapsed endpoint.
 *
 * @param anchor Popup anchor.
 * @param cornerRadius Control corner radius; half its height for a pill shape.
 * @param floating Whether the control floats above the page.
 */
@Stable
fun Modifier.glassPopupAnchor(
    anchor: GlassPopupAnchor,
    cornerRadius: Dp,
    floating: Boolean = false,
): Modifier = this.then(GlassPopupAnchorElement(anchor, cornerRadius, floating))

/**
 * Identifies the content copied during a popup transition.
 *
 * Apply to the icon when the popup supplies the control's background to avoid duplicating it.
 * Without this modifier, the entire control is copied.
 *
 * @param anchor Popup anchor.
 */
@Stable
fun Modifier.glassPopupAnchorContent(anchor: GlassPopupAnchor): Modifier = this.then(GlassPopupAnchorContentElement(anchor))

/**
 * Reports row bounds for a [GlassDropdownPopup] without hiding the row.
 *
 * @param anchor The anchor to report to.
 */
@Stable
fun Modifier.glassPopupAnchorRow(anchor: GlassPopupAnchor): Modifier = this.then(GlassPopupAnchorRowElement(anchor))

/**
 * Anchors the dropdown to the selected value and fades that value while the popup is open.
 * Apply to the value and chevron, not the whole row.
 *
 * @param anchor The dropdown's anchor.
 */
@Stable
fun Modifier.glassPopupAnchorValue(anchor: GlassPopupAnchor): Modifier = glassPopupAnchorValue(anchor, trackBounds = true)

@Stable
internal fun Modifier.glassPopupAnchorValue(anchor: GlassPopupAnchor, trackBounds: Boolean): Modifier = this.then(GlassPopupAnchorValueElement(anchor, trackBounds))

/**
 * A glass menu that expands from an anchored control with a content crossfade.
 *
 * Place it in the same root [BoxScope] as the anchor and keep it composed through exit.
 * Rows accept input while open unless [stacked]. Predictive Back previews collapse to the anchor
 * and restores on cancellation; a stacked secondary menu handles Back instead.
 *
 * @param show Whether the menu is open.
 * @param onDismissRequest Called when an outside tap or Back requests dismissal.
 * @param anchor Control used as the collapsed endpoint; [glassPopupAnchor] reports its bounds in
 *   window coordinates.
 * @param backdrop Scene sampled by the expanded menu, including bars but excluding the popup.
 *   `null` falls back to the button's backdrop. The collapsed endpoint uses the button's surface.
 * @param anchorContent Copy of the control, or the portion identified by [glassPopupAnchorContent].
 * @param modifier The modifier applied to the panel.
 * @param simplified Whether to omit the anchor content from the opening transition. It still
 *   appears during the closing transition.
 * @param stacked Whether a secondary menu is open. Scales down this panel and applies [maskColor].
 * @param maskColor Overlay color while [stacked].
 * @param sizing Panel size limits and window margin.
 * @param horizontalAlignment Horizontal alignment of the expanded panel relative to [anchor].
 * @param visuals Expanded panel appearance, blended from a [GlassIconButton] anchor's surface.
 * @param anchorAlpha Background opacity for anchors without a shared button surface.
 * @param cornerRadius Expanded panel corner radius.
 * @param gap Gap between the control and the panel.
 * @param contentPadding Padding around the items.
 * @param onMeasured Called with the final panel size. Use its width as the submenu's minimum width.
 * @param content The items.
 */
@Composable
fun BoxScope.GlassTransformPopup(
    show: Boolean,
    onDismissRequest: () -> Unit,
    anchor: GlassPopupAnchor,
    backdrop: Backdrop?,
    anchorContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    simplified: Boolean = false,
    stacked: Boolean = false,
    sizing: GlassPopupSizing = GlassPopupSizing(),
    horizontalAlignment: Alignment.Horizontal = Alignment.End,
    visuals: GlassPopupVisuals = GlassPopupDefaults.visuals(),
    anchorAlpha: Float = 1f,
    maskColor: Color = GlassPopupDefaults.maskColor(),
    cornerRadius: Dp = GlassPopupDefaults.CornerRadius,
    gap: Dp = 0.dp,
    contentPadding: PaddingValues = PaddingValues(vertical = GlassPopupDefaults.ContentPaddingVertical),
    onMeasured: ((Size) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val transition = updateTransition(show, label = "glassTransformPopup")
    val bounds = transition.animateFloat(
        transitionSpec = { GlassMotion.transformBounds(targetState) },
        label = "glassTransformBounds",
    ) { if (it) 1f else 0f }
    val center = transition.animateFloat(
        transitionSpec = { GlassMotion.transformCenter(targetState) },
        label = "glassTransformCenter",
    ) { if (it) 1f else 0f }
    val iconMaterial = transition.animateFloat(
        transitionSpec = { GlassMotion.transformIconMaterial(targetState) },
        label = "glassTransformIcon",
    ) { if (it) 1f else 0f }
    val contentMaterial = transition.animateFloat(
        transitionSpec = { GlassMotion.transformContentMaterial(targetState) },
        label = "glassTransformContent",
    ) { if (it) 1f else 0f }

    val pushedBack = animateFloatAsState(
        targetValue = if (stacked) 1f else 0f,
        animationSpec = GlassMotion.secondaryPopup(stacked),
        label = "glassTransformStacked",
    )
    val maskAlpha = animateFloatAsState(
        targetValue = if (stacked) 1f else 0f,
        animationSpec = GlassMotion.secondaryPopupMask(stacked),
        label = "glassTransformMask",
    )
    val active by remember(show, bounds, center) {
        computedStateOf {
            show ||
                bounds.value > GlassMotion.TRANSFORM_VISIBILITY_THRESHOLD ||
                center.value > GlassMotion.TRANSFORM_VISIBILITY_THRESHOLD
        }
    }
    val backProgress = rememberGlassPopupBackProgress(
        show = show,
        active = active,
        enabled = show && (!stacked || anchor.cascadingState?.dismissAllOnBackOrOutside?.value == true),
        retainWhenInactive = false,
        resetSpec = GlassMotion.transformBounds(true),
        onDismissRequest = onDismissRequest,
    )

    val cascadeState = anchor.cascadingState
    DisposableEffect(cascadeState, backProgress) {
        cascadeState?.primaryBackProgress = backProgress
        onDispose {
            if (cascadeState?.primaryBackProgress === backProgress) cascadeState.primaryBackProgress = null
        }
    }

    fun geometryProgress() = popupFractionWithBack(bounds.value, backProgress.value)
    fun centerProgress() = popupFractionWithBack(center.value, backProgress.value)
    val currentShow by rememberUpdatedState(show)
    val closeVelocity = remember { CloseVelocityTracker() }
    val travel = remember { TransformTravel() }
    LaunchedEffect(active, show) {
        if (!show && active) {
            var prevBounds = bounds.value
            var prevCenter = center.value
            var prevNanos = withFrameNanos { it }
            while (true) {
                val now = withFrameNanos { it }
                val currBounds = bounds.value
                val currCenter = center.value
                val dt = (now - prevNanos) / 1_000_000_000f
                if (dt > 0f) {
                    closeVelocity.boundsVelocity = (currBounds - prevBounds) / dt
                    closeVelocity.centerVelocity = (currCenter - prevCenter) / dt
                }
                prevBounds = currBounds
                prevCenter = currCenter
                prevNanos = now
            }
        } else {
            closeVelocity.boundsVelocity = 0f
            closeVelocity.centerVelocity = 0f
        }
    }
    SideEffect { anchor.popupVisuals = visuals }
    DisposableEffect(anchor) {
        onDispose { anchor.popupVisuals = null }
    }
    DisposableEffect(active, anchor) {
        anchor.contentHidden = active
        if (active) anchor.cancelCloseRebound()
        onDispose {
            anchor.contentHidden = false
            if (!currentShow) {
                val anchorRect = anchor.containerBounds
                val scaleXFactor = if (anchorRect.width > 0f && travel.endWidth > anchorRect.width) {
                    (travel.endWidth / anchorRect.width) - 1f
                } else {
                    0f
                }
                val scaleYFactor = if (anchorRect.height > 0f && travel.endHeight > anchorRect.height) {
                    (travel.endHeight / anchorRect.height) - 1f
                } else {
                    0f
                }
                val offsetX = if (anchorRect.width > 0f) travel.endCenterX - anchorRect.center.x else 0f
                val offsetY = if (anchorRect.height > 0f) travel.endCenterY - anchorRect.center.y else 0f
                // Start from what is on screen; a far predictive back softens the rebound
                // momentum but keeps it until the gesture collapsed the popup fully.
                val momentum = backReboundMomentum(backProgress.value)
                anchor.startCloseRebound(
                    boundsValue = geometryProgress(),
                    boundsVelocity = closeVelocity.boundsVelocity * momentum,
                    centerValue = centerProgress(),
                    centerVelocity = closeVelocity.centerVelocity * momentum,
                    scaleXFactor = scaleXFactor,
                    scaleYFactor = scaleYFactor,
                    offsetX = offsetX,
                    offsetY = offsetY,
                )
            }
        }
    }
    if (!active) return

    val anchorSurface = anchor.surface
    val anchorMaterialAlpha = anchor.surfaceMaterialAlpha
    val anchorVisuals = remember(anchorSurface, visuals, anchorMaterialAlpha) {
        anchorSurface?.let {
            visuals.copy(
                style = it.style,
                material = it.material,
                stroke = it.stroke,
                containerColor = it.fill.copy(alpha = it.fill.alpha * anchorMaterialAlpha),
                alpha = anchorMaterialAlpha,
            )
        }
    }
    val menuBackdrop = backdrop ?: anchorSurface?.backdrop
    val materialProgress = remember(bounds, backProgress) {
        computedStateOf { popupFractionWithBack(bounds.value, backProgress.value).coerceIn(0f, 1f) }
    }
    val drawAnchorSurface by remember(anchorSurface, materialProgress) {
        computedStateOf { anchorSurface != null && materialProgress.value < 1f }
    }
    val drawMenuSurface by remember(anchorSurface, materialProgress) {
        computedStateOf { anchorSurface == null || materialProgress.value > 0f }
    }

    val layoutDirection = LocalLayoutDirection.current
    fun startRect() = anchor.containerBounds
    fun iconRect() = anchor.contentBounds.takeUnless { it.isEmpty } ?: anchor.containerBounds
    fun iconProgress() = popupFractionWithBack(iconMaterial.value, backProgress.value)
    fun contentProgress() = popupFractionWithBack(contentMaterial.value, backProgress.value)
    fun stackedProgress() = popupFractionWithBack(pushedBack.value, anchor.secondaryBackProgress)
    fun panelAlpha() = transformPanelAlpha(
        floating = if (anchorSurface != null) anchor.surfaceFloating || anchor.surfaceVisibility > 0f else anchor.floating,
        anchorAlpha = if (anchorSurface != null) {
            anchor.surfaceVisibility
        } else {
            anchorAlpha
        },
        geometryProgress = geometryProgress(),
        iconMaterial = iconProgress(),
    )

    val hostOrigin = remember { mutableStateOf(Offset.Zero) }
    val shadowAlpha = remember(anchorSurface, visuals.alpha, materialProgress) {
        {
            if (anchorSurface != null && anchorSurface.shadow == null) {
                visuals.alpha * materialProgress.value
            } else {
                visuals.alpha
            }
        }
    }

    GlassPopupSurface(
        onDismissRequest = onDismissRequest,
        backdrop = menuBackdrop,
        sizing = sizing,
        visuals = visuals,
        shadowAlpha = shadowAlpha,
        contentPadding = contentPadding,
        panelLayer = {
            val rect = startRect()
            alpha = panelAlpha()
            transformOrigin = TransformOrigin(
                if (rect.center.x < travel.endCenterX) 0f else 1f,
                if (rect.center.y < travel.endCenterY) 0f else 1f,
            )
            val s = 1f - 0.05f * stackedProgress()
            scaleX = s
            scaleY = s
        },
        overlay = {
            val fraction = popupFractionWithBack(maskAlpha.value, anchor.secondaryBackProgress).coerceIn(0f, 1f)
            if (fraction > GlassMotion.POPUP_MASK_MIN_VISIBLE_CHANGE) {
                drawRect(maskColor.copy(alpha = maskColor.alpha * fraction))
            }
        },
        frame = { end, windowBounds ->
            val rect = startRect()
            val settled = placeGlassPopup(
                rect.translate(0f, gap.toPx()),
                end,
                sizing.safeMargin.toPx(),
                windowBounds,
                layoutDirection,
                horizontalAlignment,
            )
            travel.endCenterX = settled.rect.center.x
            travel.endCenterY = settled.rect.center.y
            travel.endWidth = end.width
            travel.endHeight = end.height
            val frame = transformFrame(
                anchor = rect,
                end = end,
                placement = settled,
                sizeFraction = geometryProgress(),
                positionFraction = centerProgress(),
                startRadius = anchor.cornerRadius,
                endRadius = cornerRadius,
            )
            // Match the corner-origin scale applied by panelLayer when the primary is stacked.
            val scale = 1f - 0.05f * stackedProgress()
            val left = frame.rect.left + if (rect.center.x < travel.endCenterX) 0f else frame.rect.width * (1f - scale)
            val top = frame.rect.top + if (rect.center.y < travel.endCenterY) 0f else frame.rect.height * (1f - scale)
            cascadeState?.primaryBounds = Rect(left, top, left + frame.rect.width * scale, top + frame.rect.height * scale)
            frame
        },
        contentLayer = { end, _ ->
            val rect = startRect()
            val width = rect.width + (end.width - rect.width) * geometryProgress()
            val scale = if (end.width > 0f) (width / end.width).coerceAtLeast(0f) else 1f
            scaleX = scale
            scaleY = scale
            val fraction = contentProgress()
            alpha = fraction
            val blur = GlassMotion.TRANSFORM_BLUR_PX * (1f - fraction)
            renderEffect = if (blur > 0.5f) BlurEffect(blur, blur, TileMode.Decal) else null
        },
        modifier = modifier,
        surface = { shape ->
            if (drawAnchorSurface && anchorSurface != null && anchorVisuals != null) {
                GlassPopupBackground(
                    backdrop = anchorSurface.backdrop,
                    shape = shape,
                    visuals = anchorVisuals,
                    underlayMaterial = anchorSurface.underlayMaterial,
                )
            }
            if (drawMenuSurface) {
                GlassPopupBackground(
                    backdrop = menuBackdrop,
                    shape = shape,
                    visuals = visuals,
                    modifier = Modifier.graphicsLayer {
                        alpha = if (anchorSurface != null) materialProgress.value else 1f
                    },
                )
            }
        },
        onMeasured = onMeasured,
        interactive = isTransformPopupInteractive(show, stacked),
        dismissible = show,
        scrollable = true,
        content = content,
    )

    val renderAnchorContent by remember(simplified, show, iconMaterial, backProgress) {
        computedStateOf {
            shouldRenderAnchorContent(simplified, show && backProgress.value == 0f) &&
                popupFractionWithBack(iconMaterial.value, backProgress.value) < 0.999f
        }
    }
    if (renderAnchorContent) {
        Box(
            modifier = Modifier
                // Outside the placement modifier so it reports the host origin, not the copy offset.
                .onGloballyPositioned { hostOrigin.value = it.positionInWindow() }
                .layout { measurable, constraints ->
                    val rect = iconRect()
                    val placeable = measurable.measure(
                        Constraints.fixed(
                            width = rect.width.fastRoundToInt().coerceAtLeast(0),
                            height = rect.height.fastRoundToInt().coerceAtLeast(0),
                        ),
                    )
                    layout(constraints.maxWidth, constraints.maxHeight) {
                        placeable.place(
                            (rect.left - hostOrigin.value.x).fastRoundToInt(),
                            (rect.top - hostOrigin.value.y).fastRoundToInt(),
                        )
                    }
                }
                .graphicsLayer {
                    val rect = startRect()
                    translationX = (travel.endCenterX - rect.center.x) * centerProgress()
                    translationY = (travel.endCenterY - rect.center.y) * centerProgress()
                    val width = rect.width + (travel.endWidth - rect.width) * geometryProgress()
                    val growth = if (rect.width > 0f) width / rect.width else 1f
                    scaleX = growth
                    scaleY = growth
                    transformOrigin = TransformOrigin(0.5f, 0.5f)
                    val fraction = iconProgress()
                    alpha = 1f - fraction
                    val blur = GlassMotion.TRANSFORM_BLUR_PX * fraction
                    renderEffect = if (blur > 0.5f) BlurEffect(blur, blur, TileMode.Decal) else null
                },
            content = { anchorContent() },
        )
    }
}

/** Simplified anchors omit the opening copy but retain it during exit. */
internal fun shouldRenderAnchorContent(simplified: Boolean, show: Boolean): Boolean = !simplified || !show

/** Retained exit content is visual only, even before the transition starts its first exit frame. */
internal fun isTransformPopupInteractive(show: Boolean, stacked: Boolean): Boolean = show && !stacked

/** Visibility follows the anchor and motion independently of material colour-layer opacity. */
internal fun transformPanelAlpha(
    floating: Boolean,
    anchorAlpha: Float,
    geometryProgress: Float,
    iconMaterial: Float,
): Float = if (floating) {
    lerp(anchorAlpha, 1f, geometryProgress.coerceIn(0f, 1f))
} else {
    iconMaterial
}

/** Interpolates bounds from the anchor to the expanded menu. */
private fun transformFrame(
    anchor: Rect,
    end: Size,
    placement: GlassPopupPlacement,
    sizeFraction: Float,
    positionFraction: Float,
    startRadius: Dp,
    endRadius: Dp,
): GlassPopupFrame {
    val width = anchor.width + (end.width - anchor.width) * sizeFraction
    val height = anchor.height + (end.height - anchor.height) * sizeFraction
    val centerX = anchor.center.x + (placement.rect.center.x - anchor.center.x) * positionFraction
    val centerY = anchor.center.y + (placement.rect.center.y - anchor.center.y) * positionFraction
    return GlassPopupFrame(
        rect = Rect(
            left = centerX - width / 2f,
            top = centerY - height / 2f,
            right = centerX + width / 2f,
            bottom = centerY + height / 2f,
        ),
        cornerRadius = startRadius + (endRadius - startRadius) * sizeFraction,
    )
}

/**
 * Geometry written during measurement and read during drawing to align the anchor content.
 * Not snapshot state: writes during measurement must not invalidate that pass.
 */
private class TransformTravel {
    var endCenterX: Float = 0f
    var endCenterY: Float = 0f
    var endWidth: Float = 0f
    var endHeight: Float = 0f
}

private class CloseVelocityTracker {
    var boundsVelocity: Float = 0f
    var centerVelocity: Float = 0f
}
