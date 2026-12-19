// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.transition

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.node.TraversableNode
import androidx.compose.ui.node.TraversableNode.Companion.TraverseDescendantsAction
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.findNearestAncestor
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.observeReads
import androidx.compose.ui.node.traverseDescendants
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalGraphicsContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.transition.internal.LocalNavExpansionState
import top.yukonga.miuix.kmp.nav.transition.internal.NavCornerShape
import top.yukonga.miuix.kmp.nav.transition.internal.NavExpansionBinding
import top.yukonga.miuix.kmp.nav.transition.internal.NavExpansionState
import top.yukonga.miuix.kmp.nav.transition.internal.NavSourceOutline
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import kotlin.math.roundToInt

internal enum class NavSourceDrawing { InPlace, Handoff, Covered }

internal const val NAV_EXPANSION_SOURCE_TRAVERSE_KEY = "top.yukonga.miuix.kmp.nav.expansion.sourceTraverseKey"
private const val NAV_EXPANSION_SOURCE_CONTENT_TRAVERSE_KEY = "top.yukonga.miuix.kmp.nav.expansion.sourceContentTraverseKey"

internal interface NavExpansionSourceHost {
    val transitionSource: NavTransitionSource?
    fun invalidateRecording()
}

private val DefaultSourceCorners = NavTransitionCorners()

/** A retained Compose drawing whose layer can outlive the source node during an exit. */
@Stable
internal class NavTransitionSource(internal val graphicsContext: GraphicsContext) {
    internal var layer: GraphicsLayer? by mutableStateOf(null)
        private set
    internal var contentLayer: GraphicsLayer? by mutableStateOf(null)
        private set
    internal var contentLayerSize: Size = Size.Zero
        private set
    internal var hasContentRecorder: Boolean = false
        private set
    private var contentRecorderCount: Int = 0
    internal var coordinates: LayoutCoordinates? by mutableStateOf(null)
        private set
    internal var shape: Shape? by mutableStateOf(null)
    private var containerColorBits by mutableLongStateOf(Color.Unspecified.value.toLong())
    internal var containerColor: Color
        get() = Color(containerColorBits.toULong())
        set(value) {
            containerColorBits = value.value.toLong()
        }
    private var cornerRadiusDp by mutableFloatStateOf(16f)
    internal var cornerRadius: Dp
        get() = cornerRadiusDp.dp
        set(value) {
            cornerRadiusDp = value.value
        }
    internal var corners by mutableStateOf(DefaultSourceCorners)
    internal var squircleEnabled by mutableStateOf(false)
    internal var density: Density by mutableStateOf(Density(1f))
    internal var layoutDirection by mutableStateOf(LayoutDirection.Ltr)
    private val outline by lazy(LazyThreadSafetyMode.NONE) { NavSourceOutline() }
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

    internal fun sourceShape(corners: NavTransitionCorners): Shape = shape ?: NavCornerShape(corners, squircleEnabled)

    internal fun setPressed(pressed: Boolean) {
        this.pressed = pressed
        releaseIfUnused()
    }

    internal val shouldRecordContent: Boolean
        get() = pendingCapture || pressed || references > 0 || drawingOwners.isNotEmpty()

    internal fun attachContentRecorder() {
        contentRecorderCount++
        hasContentRecorder = contentRecorderCount > 0
    }

    internal fun detachContentRecorder() {
        contentRecorderCount = (contentRecorderCount - 1).coerceAtLeast(0)
        hasContentRecorder = contentRecorderCount > 0
        if (!hasContentRecorder) {
            releaseContentLayer()
        }
    }

    internal fun drawSeparatedContent(scope: ContentDrawScope) {
        val width = scope.size.width
        val height = scope.size.height
        val validSize = width.isFinite() && height.isFinite() && width > 0f && height > 0f
        if (!shouldRecordContent || !validSize) {
            scope.drawContent()
            return
        }
        val recording = contentLayer?.takeIf { !it.isReleased } ?: graphicsContext.createGraphicsLayer()
        val intW = width.roundToInt().coerceAtLeast(1)
        val intH = height.roundToInt().coerceAtLeast(1)
        with(scope) {
            recording.record(IntSize(intW, intH)) {
                scope.drawContent()
            }
        }
        contentLayer = recording
        contentLayerSize = Size(width, height)
        recording.renderEffect = null
        scope.drawLayer(recording)
    }

    internal fun draw(scope: ContentDrawScope) {
        var handoff = false
        var covered = false
        if (drawingOwners.isNotEmpty()) {
            for (owner in drawingOwners.values) {
                when (owner.value) {
                    NavSourceDrawing.Covered -> covered = true
                    NavSourceDrawing.Handoff -> handoff = true
                    NavSourceDrawing.InPlace -> Unit
                }
            }
        }
        if (covered) return
        if (hasContentRecorder) {
            if (handoff) {
                // Ensure separated icon content is captured even when triggered programmatically
                // or after depth-culling remount without drawing the outer button on screen.
                val existingContent = contentLayer
                if (existingContent == null || existingContent.isReleased) {
                    val recording = layer ?: graphicsContext.createGraphicsLayer()
                    with(scope) { recording.record { scope.drawContent() } }
                    layer = recording
                    pendingCapture = false
                }
                return
            }
            if (pendingCapture) pendingCapture = false
            scope.drawContent()
            return
        }
        if (pendingCapture || pressed || handoff) {
            val recording = layer ?: graphicsContext.createGraphicsLayer()
            with(scope) { recording.record { scope.drawContent() } }
            layer = recording
            pendingCapture = false
            if (!handoff) {
                recording.renderEffect = null
                scope.drawLayer(recording)
            }
        } else {
            scope.drawContent()
        }
    }

    internal fun containsVisiblePoint(host: LayoutCoordinates, positionInWindow: Offset): Boolean {
        val coordinates = coordinates?.takeIf { it.isAttached } ?: return false
        val visible = host.navVisibleBoundsOf(coordinates) ?: return false
        val position = try {
            if (!visible.contains(host.windowToLocal(positionInWindow))) return false
            coordinates.windowToLocal(positionInWindow)
        } catch (_: IllegalStateException) {
            return false
        } catch (_: IllegalArgumentException) {
            return false
        }
        val size = Size(coordinates.size.width.toFloat(), coordinates.size.height.toFloat())
        return outline.update(sourceShape(corners), size, layoutDirection, density) && outline.contains(position)
    }

    internal fun detach() {
        coordinates = null
        windowBounds = null
        pressed = false
        releaseIfUnused()
    }

    internal fun retain() {
        references++
        if (hasLivePlacement && layer == null && contentLayer == null) pendingCapture = true
    }

    internal fun release() {
        check(references > 0)
        references--
        releaseIfUnused()
    }

    private fun releaseContentLayer() {
        val unused = contentLayer
        contentLayer = null
        contentLayerSize = Size.Zero
        if (unused != null && !unused.isReleased) graphicsContext.releaseGraphicsLayer(unused)
    }

    private fun releaseIfUnused() {
        if (references != 0 || pressed) return
        pendingCapture = false
        val unused = layer
        layer = null
        windowBounds = null
        if (unused != null && !unused.isReleased) graphicsContext.releaseGraphicsLayer(unused)
        releaseContentLayer()
    }

    /** Validate geometry before retaining any drawing resources. */
    internal fun capture(): NavTransitionAnchor? {
        val coordinates = coordinates?.takeIf { it.isAttached } ?: return null
        val bounds = currentBounds ?: return null
        val size = Size(coordinates.size.width.toFloat(), coordinates.size.height.toFloat())
        val currentCorners = corners
        val currentRadius = cornerRadius
        val sourceShape = sourceShape(currentCorners)
        if (!outline.update(sourceShape, size, layoutDirection, density)) return null
        return NavTransitionAnchor(bounds, currentRadius, containerColor, currentCorners, sourceShape).also {
            it.source = this
            it.retain()
        }
    }
}

/** Bounds left after ancestor clipping and intersection with the navigation viewport. */
internal fun LayoutCoordinates.navVisibleBoundsOf(source: LayoutCoordinates): Rect? {
    if (!isAttached || !source.isAttached) return null
    val clipped = try {
        localBoundingBoxOf(source, clipBounds = true)
    } catch (_: IllegalStateException) {
        return null
    } catch (_: IllegalArgumentException) {
        return null
    }
    if (!clipped.isFinite || clipped.isEmpty) return null
    val viewport = Rect(0f, 0f, size.width.toFloat(), size.height.toFloat())
    return clipped.intersect(viewport).takeUnless { it.isEmpty }
}

/**
 * Binds this component to [route] for [NavTransitions.Expansion]. Navigate using the application's
 * normal click callback. Attach after outer padding and before the component's surface/clip.
 * Supply its background and outline (convex or star-shaped polygon, without holes). When several
 * components bind the same route, the pressed component wins.
 * [sourceKey] can reconnect this source after it is composed again. Keep it stable and unique
 * among sources for the same destination in the same origin entry.
 */
fun Modifier.navTransitionSource(
    route: NavKey,
    cornerRadius: Dp = 16.dp,
    containerColor: Color = Color.Unspecified,
    corners: NavTransitionCorners = NavTransitionCorners(cornerRadius),
    shape: Shape? = null,
    sourceKey: String? = null,
): Modifier = this then NavTransitionSourceElement(route, cornerRadius, containerColor, corners, shape, sourceKey)

/**
 * Identifies the inner content (for example a bare icon inside a glass or floating action button)
 * to carry across a compact-control [NavTransitions.Expansion] handoff while the enclosing
 * [navTransitionSource] owns the outer bounds and hides its own pill/background.
 *
 * Prevents duplicating a button's circular background or border stroke inside the expanding
 * transition container.
 */
fun Modifier.navTransitionSourceContent(): Modifier = this then NavTransitionSourceContentElement

/**
 * Redirects the enclosing [NavTransitions.Expansion] destination's return target to another
 * [navTransitionSource] in the origin entry identified by [sourceKey].
 *
 * Call this inside an expanded detail entry whenever its active item changes (for example after
 * swiping to another gallery item) so both the returning page container and any paired shared
 * elements land on the newly active source card.
 */
@Composable
fun RedirectNavExpansionReturn(sourceKey: String?) {
    val state = LocalNavExpansionState.current ?: return
    val destination = LocalNavTransitionScope.current.entryKey ?: return
    if (sourceKey == null) return
    SideEffect {
        state.redirectAnchorSource(destination, sourceKey)
    }
}

private data class NavTransitionSourceElement(
    val route: NavKey,
    val cornerRadius: Dp,
    val containerColor: Color,
    val corners: NavTransitionCorners,
    val shape: Shape?,
    val sourceKey: String?,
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
    ObserverModifierNode,
    TraversableNode,
    NavExpansionSourceHost {
    override val traverseKey: Any
        get() = NAV_EXPANSION_SOURCE_TRAVERSE_KEY

    override val transitionSource: NavTransitionSource?
        get() = recording?.source

    private var recording: NavSourceRecordingNode? = null

    override fun invalidateRecording() {
        recording?.invalidateRecording()
    }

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
            val createdNew = old == null || !old.matches(state, origin, element.route, element.sourceKey, context)
            val node = if (!createdNew) {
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
            if (createdNew) {
                notifyContentDescendants()
            }
        }
    }

    private fun notifyContentDescendants() {
        if (!isAttached) return
        traverseDescendants(NAV_EXPANSION_SOURCE_CONTENT_TRAVERSE_KEY) { descendant ->
            (descendant as? NavTransitionSourceContentNode)?.refreshHost()
            TraverseDescendantsAction.ContinueTraversal
        }
    }

    private fun clearRecording() {
        val hadRecording = recording != null
        recording?.let {
            it.release()
            undelegate(it)
        }
        recording = null
        if (hadRecording) {
            notifyContentDescendants()
        }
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

    fun invalidateRecording() {
        if (isAttached) invalidateDraw()
    }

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
        source.cornerRadius = element.cornerRadius
        source.containerColor = element.containerColor
        source.corners = element.corners
        source.shape = element.shape
        if (!::binding.isInitialized) {
            binding = NavExpansionBinding(origin, route, source, sourceKey)
            state.bind(binding)
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        source.placed(coordinates)
        if (sourceKey != null) state.reconnectPlacedSource(binding)
    }

    override fun ContentDrawScope.draw() = source.draw(this)

    fun release() {
        if (::binding.isInitialized) state.unbind(binding)
        source.detach()
    }
}

private data object NavTransitionSourceContentElement : ModifierNodeElement<NavTransitionSourceContentNode>() {
    override fun create(): NavTransitionSourceContentNode = NavTransitionSourceContentNode()

    override fun update(node: NavTransitionSourceContentNode) {
        node.refreshHost()
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "navTransitionSourceContent"
    }
}

private class NavTransitionSourceContentNode :
    Modifier.Node(),
    DrawModifierNode,
    TraversableNode {
    override val traverseKey: Any
        get() = NAV_EXPANSION_SOURCE_CONTENT_TRAVERSE_KEY

    private var attachedSource: NavTransitionSource? = null

    override fun onAttach() {
        refreshHost()
    }

    override fun onReset() {
        detachFromSource()
    }

    override fun onDetach() {
        detachFromSource()
    }

    fun refreshHost() {
        if (!isAttached) return
        val host = findNearestAncestor(NAV_EXPANSION_SOURCE_TRAVERSE_KEY) as? NavExpansionSourceHost
        val next = host?.transitionSource
        if (next !== attachedSource) {
            detachFromSource()
            if (next != null) {
                next.attachContentRecorder()
                attachedSource = next
            }
        }
    }

    private fun detachFromSource() {
        attachedSource?.detachContentRecorder()
        attachedSource = null
    }

    override fun ContentDrawScope.draw() {
        if (attachedSource == null) {
            refreshHost()
        }
        val source = attachedSource
        if (source != null) {
            source.drawSeparatedContent(this)
        } else {
            drawContent()
        }
    }
}
