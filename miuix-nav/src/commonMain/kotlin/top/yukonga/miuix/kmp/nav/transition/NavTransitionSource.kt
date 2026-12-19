// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.transition

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsContext
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.ObserverModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.observeReads
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalGraphicsContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.transition.internal.LocalNavExpansionState
import top.yukonga.miuix.kmp.nav.transition.internal.NavExpansionBinding
import top.yukonga.miuix.kmp.nav.transition.internal.NavExpansionState
import top.yukonga.miuix.kmp.nav.transition.internal.NavSquircleShape
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedSourceOutline
import top.yukonga.miuix.kmp.sharedtransition.internal.hasSquircleExtension
import top.yukonga.miuix.kmp.sharedtransition.internal.resolveCornerExtension
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled

internal enum class NavSourceDrawing { InPlace, Handoff, Covered }

/** A retained Compose drawing whose layer can outlive the source node during an exit. */
@OptIn(InternalSharedTransitionApi::class)
@Stable
internal class NavTransitionSource(internal val graphicsContext: GraphicsContext) {
    internal var layer: GraphicsLayer? by mutableStateOf(null)
        private set
    internal var coordinates: LayoutCoordinates? by mutableStateOf(null)
        private set
    internal var shape: Shape by mutableStateOf(DefaultNavTransitionSourceShape)
    private var containerColorBits by mutableLongStateOf(Color.Unspecified.value.toLong())
    internal var containerColor: Color
        get() = Color(containerColorBits.toULong())
        set(value) {
            containerColorBits = value.value.toLong()
        }
    internal var contentTransition by mutableStateOf<SharedContentTransition?>(null)
    internal var squircleEnabled by mutableStateOf(false)
    internal var density: Density by mutableStateOf(Density(1f))
    internal var layoutDirection by mutableStateOf(LayoutDirection.Ltr)
    private val outline by lazy(LazyThreadSafetyMode.NONE) { SharedSourceOutline() }
    private var references = 0
    private var pressed by mutableStateOf(false)
    private var pendingCapture by mutableStateOf(false)
    private val drawingOwners = mutableStateMapOf<Any, State<NavSourceDrawing>>()
    private var windowBounds by mutableStateOf<Rect?>(null)

    internal fun claimDrawing(owner: Any, drawing: State<NavSourceDrawing>) {
        drawingOwners[owner] = drawing
    }

    internal fun releaseDrawing(owner: Any) {
        drawingOwners.remove(owner)
    }

    internal val hasLivePlacement: Boolean
        get() = coordinates?.isAttached == true

    internal val size: Size?
        get() = (coordinates?.size ?: layer?.size)?.let { Size(it.width.toFloat(), it.height.toFloat()) }

    internal val currentBounds: Rect?
        get() = coordinates?.takeIf { it.isAttached }?.boundsInWindow(clipBounds = false)
            ?.takeIf { it.isFinite && !it.isEmpty }

    internal fun placed(coordinates: LayoutCoordinates) {
        this.coordinates = coordinates
        // LayoutCoordinates is mutable in place. Observe geometry changes even when its identity
        // stays the same (for example when a lazy list scrolls).
        if (references != 0) windowBounds = currentBounds
    }

    internal fun observePlacement() {
        windowBounds
    }

    internal fun resolvedShape(): Shape = if (hasSquircleExtension(resolveCornerExtension(shape, squircleEnabled))) {
        NavSquircleShape(shape, true)
    } else {
        shape
    }

    internal fun setPressed(pressed: Boolean) {
        this.pressed = pressed
        releaseIfUnused()
    }

    internal fun draw(scope: ContentDrawScope) {
        var handoff = false
        if (drawingOwners.isNotEmpty()) {
            for (owner in drawingOwners.values) {
                when (owner.value) {
                    NavSourceDrawing.Covered -> return
                    NavSourceDrawing.Handoff -> handoff = true
                    NavSourceDrawing.InPlace -> Unit
                }
            }
        }
        if (pendingCapture || pressed || handoff) {
            val recording = layer ?: graphicsContext.createGraphicsLayer()
            with(scope) { recording.record { scope.drawContent() } }
            layer = recording
            pendingCapture = false
            if (!handoff) scope.drawLayer(recording)
        } else {
            scope.drawContent()
        }
    }

    internal fun containsVisiblePoint(host: LayoutCoordinates, positionInWindow: Offset): Boolean {
        val coordinates = coordinates?.takeIf { it.isAttached } ?: return false
        val visible = host.navVisibleBoundsOf(coordinates) ?: return false
        if (!visible.contains(host.windowToLocal(positionInWindow))) return false
        val position = coordinates.windowToLocal(positionInWindow)
        val size = Size(coordinates.size.width.toFloat(), coordinates.size.height.toFloat())
        return outline.update(resolvedShape(), size, layoutDirection, density) && outline.contains(position)
    }

    internal fun detach() {
        coordinates = null
        windowBounds = null
        pressed = false
        releaseIfUnused()
    }

    internal fun retain() {
        references++
        if (hasLivePlacement && layer == null) pendingCapture = true
    }

    internal fun release() {
        check(references > 0)
        references--
        releaseIfUnused()
    }

    private fun releaseIfUnused() {
        if (references != 0 || pressed) return
        pendingCapture = false
        val unused = layer
        layer = null
        windowBounds = null
        if (unused != null) graphicsContext.releaseGraphicsLayer(unused)
    }

    /** Validate geometry before retaining any drawing resources. */
    internal fun capture(): NavTransitionAnchor? {
        val coordinates = coordinates?.takeIf { it.isAttached } ?: return null
        val bounds = currentBounds ?: return null
        val size = Size(coordinates.size.width.toFloat(), coordinates.size.height.toFloat())
        val sourceShape = resolvedShape()
        if (!outline.update(sourceShape, size, layoutDirection, density)) return null
        return NavTransitionAnchor(bounds, shape, containerColor, contentTransition).also {
            it.openingShape = sourceShape
            it.source = this
            it.retain()
        }
    }
}

/** Bounds left after ancestor clipping and intersection with the navigation viewport. */
internal fun LayoutCoordinates.navVisibleBoundsOf(source: LayoutCoordinates): Rect? {
    if (!isAttached || !source.isAttached) return null
    val clipped = localBoundingBoxOf(source, clipBounds = true)
    if (!clipped.isFinite || clipped.isEmpty) return null
    val viewport = Rect(0f, 0f, size.width.toFloat(), size.height.toFloat())
    return clipped.intersect(viewport).takeUnless { it.isEmpty }
}

/**
 * Redirects the current entry's [NavTransitions.Expansion] return target to another
 * [Modifier.navTransitionSource] on the origin entry matching [sourceKey] and/or [route].
 *
 * Call inside a destination that lets the user switch items (such as a `HorizontalPager`) so
 * returning collapses into the currently active card instead of the card that originally opened
 * the destination. Passing both arguments as `null` leaves the active anchor unchanged.
 */
@Composable
fun NavExpansionReturnSource(
    sourceKey: String? = null,
    route: NavKey? = null,
) {
    val state = LocalNavExpansionState.current ?: return
    val entryKey = LocalNavTransitionScope.current.entryKey ?: return
    if (sourceKey == null && route == null) return
    SideEffect {
        state.redirectAnchor(entryKey = entryKey, sourceKey = sourceKey, route = route)
    }
}

/**
 * Binds this component to [route] for [NavTransitions.Expansion]. Navigate using the application's
 * normal click callback. Attach after outer padding and before the component's surface/clip.
 * Supply its background via [containerColor] (pass [Color.Transparent] for transparent/frameless
 * sources such as top-bar icon buttons so expansion does not paint an opaque fallback backdrop
 * behind them; leave [Color.Unspecified] to inherit the destination/host backdrop color) and
 * [shape] (defaulting to `RoundedCornerShape(16.dp)`; custom shapes must be convex or star-shaped
 * without holes). When several components bind the same route, the pressed component wins.
 *
 * [sourceKey] can reconnect this source after it is composed again. Keep it stable and unique
 * among sources for the same destination in the same origin entry.
 * [contentTransition] optionally overrides the destination's [NavTransitions.expansion] content
 * handoff strategy for this specific source (and follows [NavExpansionReturnSource] redirection).
 */
fun Modifier.navTransitionSource(
    route: NavKey,
    shape: Shape = NavTransitionDefaults.SourceShape,
    containerColor: Color = Color.Unspecified,
    sourceKey: String? = null,
    contentTransition: SharedContentTransition? = null,
): Modifier = this then NavTransitionSourceElement(route, shape, containerColor, sourceKey, contentTransition)

/**
 * Legacy overload configuring the source outline via `cornerRadius` or [NavTransitionCorners].
 */
@Suppress("DEPRECATION")
@Deprecated(
    message = "Pass shape = RoundedCornerShape(cornerRadius) or AbsoluteRoundedCornerShape(...) directly instead of cornerRadius/corners.",
)
fun Modifier.navTransitionSource(
    route: NavKey,
    cornerRadius: Dp,
    containerColor: Color = Color.Unspecified,
    corners: NavTransitionCorners = NavTransitionCorners(cornerRadius),
    shape: Shape? = null,
    sourceKey: String? = null,
    contentTransition: SharedContentTransition? = null,
): Modifier = navTransitionSource(
    route = route,
    shape = shape ?: corners.toComposeShape(),
    containerColor = containerColor,
    sourceKey = sourceKey,
    contentTransition = contentTransition,
)

/**
 * Legacy overload configuring physical source corners via the named `corners` parameter.
 */
@Suppress("DEPRECATION")
@Deprecated(
    message = "Pass shape = AbsoluteRoundedCornerShape(...) directly instead of corners.",
    replaceWith = ReplaceWith(
        "navTransitionSource(route = route, shape = shape ?: AbsoluteRoundedCornerShape(corners.topLeft, corners.topRight, corners.bottomRight, corners.bottomLeft), containerColor = containerColor, sourceKey = sourceKey, contentTransition = contentTransition)",
        "androidx.compose.foundation.shape.AbsoluteRoundedCornerShape",
    ),
)
fun Modifier.navTransitionSource(
    route: NavKey,
    containerColor: Color = Color.Unspecified,
    corners: NavTransitionCorners,
    shape: Shape? = null,
    sourceKey: String? = null,
    contentTransition: SharedContentTransition? = null,
): Modifier = navTransitionSource(
    route = route,
    shape = shape ?: corners.toComposeShape(),
    containerColor = containerColor,
    sourceKey = sourceKey,
    contentTransition = contentTransition,
)

@Suppress("DEPRECATION")
private fun NavTransitionCorners.toComposeShape(): Shape = if (topLeft == topRight && topLeft == bottomRight && topLeft == bottomLeft) {
    if (topLeft == 16.dp) DefaultNavTransitionSourceShape else RoundedCornerShape(topLeft)
} else {
    AbsoluteRoundedCornerShape(
        topLeft = topLeft,
        topRight = topRight,
        bottomRight = bottomRight,
        bottomLeft = bottomLeft,
    )
}

private data class NavTransitionSourceElement(
    val route: NavKey,
    val shape: Shape,
    val containerColor: Color,
    val sourceKey: String?,
    val contentTransition: SharedContentTransition?,
) : ModifierNodeElement<NavTransitionSourceNode>() {
    override fun create() = NavTransitionSourceNode(this)

    override fun update(node: NavTransitionSourceNode) = node.update(this)

    override fun InspectorInfo.inspectableProperties() {
        name = "navTransitionSource"
        properties["route"] = route
    }
}

private class NavTransitionSourceNode(var element: NavTransitionSourceElement) :
    DelegatingNode(),
    CompositionLocalConsumerModifierNode,
    ObserverModifierNode {
    private var recording: NavSourceRecordingNode? = null

    override fun onAttach() = refresh()

    override fun onObservedReadsChanged() = refresh()

    override fun onReset() = clearRecording()

    override fun onDetach() = clearRecording()

    fun update(newElement: NavTransitionSourceElement) {
        val bindingChanged = element.route != newElement.route || element.sourceKey != newElement.sourceKey
        element = newElement
        if (bindingChanged) {
            refresh()
        } else {
            recording?.update(newElement)
        }
    }

    fun refresh() {
        if (!isAttached) return
        observeReads {
            val state = checkNotNull(currentValueOf(LocalNavExpansionState)) { "Route-bound navigation sources require a NavDisplay" }
            if (!state.usesExpansion(element.route)) {
                clearRecording()
                return@observeReads
            }
            val origin = checkNotNull(currentValueOf(LocalNavTransitionScope).entryKey) { "Navigation sources must belong to a destination entry" }
            val context = currentValueOf(LocalGraphicsContext)
            val old = recording
            val node = if (old != null && old.matches(state, origin, element.route, element.sourceKey, context)) {
                old
            } else {
                clearRecording()
                val source = NavTransitionSource(context)
                delegate(NavSourceRecordingNode(state, origin, element.route, element.sourceKey, source)).also { recording = it }
            }
            node.update(element)
            node.source.density = currentValueOf(LocalDensity)
            node.source.layoutDirection = currentValueOf(LocalLayoutDirection)
            node.source.squircleEnabled = currentValueOf(LocalSquircleEnabled) && isRuntimeShaderSupported()
        }
    }

    private fun clearRecording() {
        recording?.let {
            it.release()
            undelegate(it)
        }
        recording = null
    }
}

private class NavSourceRecordingNode(
    private val state: NavExpansionState,
    private val origin: NavKey,
    private val route: NavKey,
    private val sourceKey: String?,
    val source: NavTransitionSource,
) : DelegatingNode(),
    GlobalPositionAwareModifierNode,
    DrawModifierNode {
    private lateinit var binding: NavExpansionBinding

    init {
        delegate(
            SuspendingPointerInputModifierNode {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val pressedBinding = binding
                    state.activate(pressedBinding)
                    source.setPressed(true)
                    try {
                        if (waitForUpOrCancellation(pass = PointerEventPass.Initial) != null) {
                            awaitPointerEvent(PointerEventPass.Final)
                        }
                    } finally {
                        state.deactivate(pressedBinding)
                        source.setPressed(false)
                    }
                }
            },
        )
    }

    fun matches(state: NavExpansionState, origin: NavKey, route: NavKey, sourceKey: String?, context: GraphicsContext): Boolean = this.state === state && this.origin == origin && this.route == route && this.sourceKey == sourceKey && source.graphicsContext === context

    fun update(element: NavTransitionSourceElement) {
        source.shape = element.shape
        source.containerColor = element.containerColor
        source.contentTransition = element.contentTransition
        if (!::binding.isInitialized) {
            binding = NavExpansionBinding(origin, route, source, sourceKey)
            state.bind(binding)
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        source.placed(coordinates)
        state.reconnectPlacedSource(binding)
    }

    override fun ContentDrawScope.draw() = source.draw(this)

    fun release() {
        if (::binding.isInitialized) state.unbind(binding)
        source.detach()
    }
}
