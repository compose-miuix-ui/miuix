// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared.internal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsContext
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.ApproachLayoutModifierNode
import androidx.compose.ui.layout.ApproachMeasureScope
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.ObserverModifierNode
import androidx.compose.ui.node.TraversableNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.findNearestAncestor
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.invalidateMeasurement
import androidx.compose.ui.node.observeReads
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalGraphicsContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import top.yukonga.miuix.kmp.nav.core.LiveNavTransitionScope
import top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope
import top.yukonga.miuix.kmp.nav.shared.LocalNavSharedTransitionScopeOrNull
import top.yukonga.miuix.kmp.nav.shared.NavBoundsTransform
import top.yukonga.miuix.kmp.nav.shared.NavSharedEnterTransition
import top.yukonga.miuix.kmp.nav.shared.NavSharedExitTransition
import top.yukonga.miuix.kmp.nav.shared.NavSharedTransitionScope
import top.yukonga.miuix.kmp.nav.transition.NAV_EXPANSION_SOURCE_TRAVERSE_KEY
import top.yukonga.miuix.kmp.nav.transition.NavExpansionSourceHost
import top.yukonga.miuix.kmp.nav.transition.NavTransitionScope
import kotlin.math.roundToInt

private const val NAV_SHARED_TRAVERSE_KEY = "top.yukonga.miuix.kmp.nav.shared.traverseKey"

internal interface SharedEndpoint {
    val sharedKey: Any
    val entryContentKey: Any?
    val isBounds: Boolean
    val enter: NavSharedEnterTransition
    val exit: NavSharedExitTransition
    val boundsTransform: NavBoundsTransform
    val resizeMode: NavSharedTransitionScope.ResizeMode
    val renderOnlyWhenVisible: Boolean
    val zIndexInOverlay: Float
    val clipInOverlayDuringTransition: NavSharedTransitionScope.OverlayClip
    val renderInOverlayDuringTransition: Boolean
    val containerColor: Color
    val treeDepth: Int
    val activeLayer: GraphicsLayer?
    val activeLayerSize: Size
    val userStateOrNull: NavSharedTransitionScope.SharedContentState?
    val parentOverlayClipPath: Path?
    fun publishOverlayClipPath(path: Path?)
}

internal data class NavSharedElementModifierElement(
    val explicitScopeImpl: NavSharedTransitionScopeImpl?,
    val sharedKey: Any,
    val explicitUserState: NavSharedTransitionScope.SharedContentState?,
    val explicitNavScope: NavTransitionScope?,
    val isBounds: Boolean,
    val enter: NavSharedEnterTransition,
    val exit: NavSharedExitTransition,
    val boundsTransform: NavBoundsTransform,
    val resizeMode: NavSharedTransitionScope.ResizeMode,
    val placeholderSize: NavSharedTransitionScope.PlaceholderSize,
    val renderOnlyWhenVisible: Boolean,
    val zIndexInOverlay: Float,
    val clipInOverlayDuringTransition: NavSharedTransitionScope.OverlayClip,
    val renderInOverlayDuringTransition: Boolean,
    val containerColor: Color,
) : ModifierNodeElement<NavSharedElementNode>() {
    override fun create(): NavSharedElementNode = NavSharedElementNode(
        explicitScopeImpl = explicitScopeImpl,
        explicitKey = sharedKey,
        explicitUserState = explicitUserState,
        explicitNavScope = explicitNavScope,
        isBounds = isBounds,
        enter = enter,
        exit = exit,
        boundsTransform = boundsTransform,
        resizeMode = resizeMode,
        placeholderSize = placeholderSize,
        renderOnlyWhenVisible = renderOnlyWhenVisible,
        zIndexInOverlay = zIndexInOverlay,
        clipInOverlayDuringTransition = clipInOverlayDuringTransition,
        renderInOverlayDuringTransition = renderInOverlayDuringTransition,
        containerColor = containerColor,
    )

    override fun update(node: NavSharedElementNode) {
        node.update(this)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = if (isBounds) "navSharedBounds" else "navSharedElement"
        properties["key"] = sharedKey
        properties["zIndexInOverlay"] = zIndexInOverlay
        properties["renderInOverlayDuringTransition"] = renderInOverlayDuringTransition
    }
}

internal class NavSharedElementNode(
    var explicitScopeImpl: NavSharedTransitionScopeImpl?,
    var explicitKey: Any,
    var explicitUserState: NavSharedTransitionScope.SharedContentState?,
    var explicitNavScope: NavTransitionScope?,
    override var isBounds: Boolean,
    override var enter: NavSharedEnterTransition,
    override var exit: NavSharedExitTransition,
    override var boundsTransform: NavBoundsTransform,
    override var resizeMode: NavSharedTransitionScope.ResizeMode,
    var placeholderSize: NavSharedTransitionScope.PlaceholderSize,
    override var renderOnlyWhenVisible: Boolean,
    override var zIndexInOverlay: Float,
    override var clipInOverlayDuringTransition: NavSharedTransitionScope.OverlayClip,
    override var renderInOverlayDuringTransition: Boolean,
    override var containerColor: Color,
) : Modifier.Node(),
    SharedEndpoint,
    ApproachLayoutModifierNode,
    GlobalPositionAwareModifierNode,
    DrawModifierNode,
    TraversableNode,
    CompositionLocalConsumerModifierNode,
    ObserverModifierNode {

    override val traverseKey: Any
        get() = NAV_SHARED_TRAVERSE_KEY

    internal var resolvedScopeImpl: NavSharedTransitionScopeImpl? = explicitScopeImpl
        private set

    internal var userState: NavSharedTransitionScope.SharedContentState =
        explicitUserState ?: NavSharedTransitionScope.SharedContentState(explicitKey)
        private set

    internal var resolvedEntryScope: LiveNavTransitionScope? = null
        private set

    override val entryContentKey: Any?
        get() = resolvedEntryScope?.entryContentKey

    override val sharedKey: Any
        get() = userState.key

    internal var parentSharedNode: NavSharedElementNode? = null
        private set

    override var treeDepth: Int = 0
        private set

    internal var settledSize: IntSize = IntSize.Zero
        private set

    internal var remeasuredContentSize: IntSize = IntSize.Zero
        private set

    internal var approachCoordinates: LayoutCoordinates? = null
        private set

    // Snapshot-backed so NavSharedOverlayDrawNode automatically redraws when Android's
    // dirtyLayers pass records a newly created GraphicsLayer.
    internal var recordedLayer: GraphicsLayer? by mutableStateOf(null)
        private set

    internal var recordedLayerSize: Size = Size.Zero
        private set

    override val activeLayer: GraphicsLayer?
        get() = recordedLayer

    override val activeLayerSize: Size
        get() = recordedLayerSize

    override val userStateOrNull: NavSharedTransitionScope.SharedContentState
        get() = userState

    override val parentOverlayClipPath: Path?
        get() = parentSharedNode?.currentOverlayClipPath

    internal var currentOverlayClipPath: Path? = null

    internal var lastKnownBoundsInHost: Rect? = null

    internal var graphicsContext: GraphicsContext? = null
        private set
    internal var density: Density = Density(1f)
        private set
    internal var layoutDirection: LayoutDirection = LayoutDirection.Ltr
        private set
    private var registered: Boolean = false
    private var lastHandedOffToOverlay: Boolean = false

    override fun publishOverlayClipPath(path: Path?) {
        currentOverlayClipPath = path
        userState.activeOverlayClipPath = path
    }

    internal fun notifyEnclosingExpansionSource() {
        if (!isAttached) return
        val ancestorSource = findNearestAncestor(NAV_EXPANSION_SOURCE_TRAVERSE_KEY) as? NavExpansionSourceHost
        ancestorSource?.invalidateRecording()
    }

    override fun onAttach() {
        refreshReads()
    }

    override fun onObservedReadsChanged() {
        refreshReads()
    }

    override fun onReset() {
        teardown()
    }

    override fun onDetach() {
        teardown()
    }

    private fun teardown() {
        resolveSettledBoundsInHost()
        if (registered) {
            resolvedScopeImpl?.unregisterSharedNode(this)
            registered = false
        }
        if (lastHandedOffToOverlay) {
            lastHandedOffToOverlay = false
            notifyEnclosingExpansionSource()
        }
        lastApproachBoundaryActive = false
        releaseLayer()
        if (userState.attachedNode === this) {
            userState.attachedNode = null
        }
        resolvedScopeImpl = null
        resolvedEntryScope = null
        parentSharedNode = null
        treeDepth = 0
        approachCoordinates = null
        currentOverlayClipPath = null
        userState.activeOverlayClipPath = null
    }

    fun update(element: NavSharedElementModifierElement) {
        val nextUserState = when {
            element.explicitUserState != null -> element.explicitUserState
            explicitUserState == null && userState.key == element.sharedKey -> userState
            else -> NavSharedTransitionScope.SharedContentState(element.sharedKey)
        }
        val registrationChanged =
            explicitScopeImpl !== element.explicitScopeImpl ||
                userState.key != nextUserState.key ||
                explicitNavScope !== element.explicitNavScope
        val oldState = userState
        val measureConfigChanged =
            isBounds != element.isBounds ||
                resizeMode != element.resizeMode ||
                placeholderSize != element.placeholderSize

        if (registrationChanged && registered) {
            resolvedScopeImpl?.unregisterSharedNode(this, allowRetention = false)
            registered = false
        }

        if (oldState !== nextUserState && oldState.attachedNode === this) {
            oldState.attachedNode = null
        }
        explicitScopeImpl = element.explicitScopeImpl
        explicitKey = element.sharedKey
        explicitUserState = element.explicitUserState
        userState = nextUserState
        userState.attachedNode = this
        explicitNavScope = element.explicitNavScope
        isBounds = element.isBounds
        enter = element.enter
        exit = element.exit
        boundsTransform = element.boundsTransform
        resizeMode = element.resizeMode
        placeholderSize = element.placeholderSize
        renderOnlyWhenVisible = element.renderOnlyWhenVisible
        zIndexInOverlay = element.zIndexInOverlay
        clipInOverlayDuringTransition = element.clipInOverlayDuringTransition
        renderInOverlayDuringTransition = element.renderInOverlayDuringTransition
        containerColor = element.containerColor

        if (registrationChanged || !registered) {
            refreshReads()
        } else {
            if (oldState !== userState) {
                userState.matchFoundState = oldState.matchFoundState
            }
            refreshParentRelation()
            resolvedScopeImpl?.onNodeUpdated(this)
        }

        if (measureConfigChanged) {
            invalidateMeasurement()
        }
        invalidateDraw()
    }

    private fun refreshReads() {
        if (!isAttached) return
        userState.attachedNode = this
        observeReads {
            val scope = explicitScopeImpl ?: currentValueOf(LocalNavSharedTransitionScopeOrNull)
            val entryScope = (explicitNavScope ?: currentValueOf(LocalNavTransitionScope)) as? LiveNavTransitionScope
            val newGraphicsContext = currentValueOf(LocalGraphicsContext)
            if (graphicsContext !== newGraphicsContext) {
                releaseLayer()
                graphicsContext = newGraphicsContext
            }
            density = currentValueOf(LocalDensity)
            layoutDirection = currentValueOf(LocalLayoutDirection)
            if (scope !== resolvedScopeImpl || entryScope !== resolvedEntryScope) {
                if (registered) {
                    resolvedScopeImpl?.unregisterSharedNode(this, allowRetention = false)
                    registered = false
                }
                resolvedScopeImpl = scope
                resolvedEntryScope = entryScope
                if (scope != null && entryScope != null && entryScope.entryContentKey != null) {
                    scope.registerSharedNode(this)
                    registered = true
                }
            } else if (scope != null && entryScope != null && entryScope.entryContentKey != null && !registered) {
                scope.registerSharedNode(this)
                registered = true
            }
        }
        refreshParentRelation()
    }

    internal fun resolveParentSharedNode(): NavSharedElementNode? {
        if (!isAttached) return null
        val scope = resolvedScopeImpl ?: return null
        val ancestor = (findNearestAncestor(NAV_SHARED_TRAVERSE_KEY) as? NavSharedElementNode)
            ?.takeIf {
                it.resolvedScopeImpl === scope &&
                    (it.entryContentKey == null || entryContentKey == null || it.entryContentKey == entryContentKey)
            }
        parentSharedNode = ancestor
        treeDepth = if (ancestor != null) ancestor.resolveTreeDepth() + 1 else 0
        return ancestor
    }

    private fun resolveTreeDepth(): Int {
        val scope = resolvedScopeImpl ?: return 0
        val p = (findNearestAncestor(NAV_SHARED_TRAVERSE_KEY) as? NavSharedElementNode)
            ?.takeIf { it.resolvedScopeImpl === scope }
        return if (p != null) p.resolveTreeDepth() + 1 else 0
    }

    internal fun refreshParentRelation() {
        resolveParentSharedNode()
    }

    internal val needsApproachMeasurement: Boolean
        get() = (isBounds && resizeMode == NavSharedTransitionScope.ResizeMode.RemeasureToBounds) ||
            placeholderSize !== NavSharedTransitionScope.PlaceholderSize.ContentSize

    private var lastApproachBoundaryActive: Boolean = false

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        if (isLookingAhead || settledSize == IntSize.Zero) {
            settledSize = IntSize(placeable.width, placeable.height)
        }
        if (!isLookingAhead && resolvedScopeImpl?.isTransitionRunningState != true) {
            remeasuredContentSize = IntSize(placeable.width, placeable.height)
        }
        return layout(placeable.width, placeable.height) {
            coordinates?.let { coords ->
                if (!isLookingAhead) {
                    approachCoordinates = coords
                }
            }
            placeable.place(0, 0)
        }
    }

    override fun isMeasurementApproachInProgress(lookaheadSize: IntSize): Boolean {
        settledSize = lookaheadSize
        if (!needsApproachMeasurement) return false
        val scope = resolvedScopeImpl ?: return false
        if (!scope.isTransitionRunningState || !scope.isKeyCrossingBoundary(sharedKey)) return false
        return true
    }

    override fun ApproachMeasureScope.approachMeasure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        settledSize = lookaheadSize
        refreshParentRelation()
        val animatedBounds = if (needsApproachMeasurement) {
            resolvedScopeImpl?.computeCurrentAnimatedBoundsForNode(this@NavSharedElementNode)
        } else {
            null
        }
        if (animatedBounds == null || !animatedBounds.isFinite) {
            val placeable = measurable.measure(constraints)
            remeasuredContentSize = IntSize(placeable.width, placeable.height)
            return layout(placeable.width, placeable.height) {
                coordinates?.let { approachCoordinates = it }
                placeable.place(0, 0)
            }
        }

        val animWidth = animatedBounds.width.roundToInt().coerceAtLeast(0)
        val animHeight = animatedBounds.height.roundToInt().coerceAtLeast(0)
        val animatedIntSize = IntSize(animWidth, animHeight)

        val childConstraints = if (isBounds && resizeMode == NavSharedTransitionScope.ResizeMode.RemeasureToBounds) {
            Constraints.fixed(animWidth, animHeight)
        } else {
            constraints
        }
        val placeable = measurable.measure(childConstraints)
        val newRemeasuredSize = IntSize(placeable.width, placeable.height)
        val sizeChanged = remeasuredContentSize != newRemeasuredSize
        remeasuredContentSize = newRemeasuredSize
        val needsRedraw = sizeChanged ||
            recordedLayer == null ||
            recordedLayerSize.width.roundToInt() != newRemeasuredSize.width ||
            recordedLayerSize.height.roundToInt() != newRemeasuredSize.height
        if (needsRedraw) {
            invalidateDrawIncludingSharedAncestors()
        }
        val reportedSize = placeholderSize.calculateSize(lookaheadSize, animatedIntSize)
        return layout(reportedSize.width.coerceAtLeast(0), reportedSize.height.coerceAtLeast(0)) {
            coordinates?.let { approachCoordinates = it }
            placeable.place(0, 0)
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        approachCoordinates = coordinates
        refreshParentRelation()
        val previous = lastKnownBoundsInHost
        val updated = resolveSettledBoundsInHost()
        val scope = resolvedScopeImpl ?: return
        if (updated != previous) {
            if (previous == null && updated != null && (scope.isTransitionRunningState || userState.matchFoundState)) {
                invalidateDraw()
                scope.invalidateBucketMeasurements(sharedKey)
            }
            if (scope.isTransitionRunningState) {
                scope.invalidateBucketMeasurements(sharedKey)
                scope.invalidateOverlayDraw()
            }
        }
    }

    /**
     * Computes this element's settled target bounds in the enclosing [NavDisplay] host space,
     * stripping page-level transition `graphicsLayer` transforms while preserving in-page scroll
     * offsets.
     */
    internal fun resolveSettledBoundsInHost(): Rect? {
        val scope = resolvedScopeImpl ?: return lastKnownBoundsInHost
        val coords = approachCoordinates?.takeIf { it.isAttached } ?: return lastKnownBoundsInHost
        val entryScope = resolvedEntryScope ?: return lastKnownBoundsInHost
        val entryRoot = entryScope.entryRootCoordinates?.takeIf { it.isAttached } ?: return lastKnownBoundsInHost
        val hostRoot = scope.hostCoordinates?.takeIf { it.isAttached } ?: return lastKnownBoundsInHost

        return try {
            val lookaheadCoords = with(scope) { coords.toLookaheadCoordinates() }
            val lookaheadEntryRoot = with(scope) { entryRoot.toLookaheadCoordinates() }
            val lookaheadHostRoot = with(scope) { hostRoot.toLookaheadCoordinates() }
            if (!lookaheadCoords.isAttached || !lookaheadEntryRoot.isAttached || !lookaheadHostRoot.isAttached) {
                return lastKnownBoundsInHost
            }
            val entryOffsetInHost = lookaheadHostRoot.localPositionOf(lookaheadEntryRoot, Offset.Zero)
            val offsetInEntry = lookaheadEntryRoot.localPositionOf(lookaheadCoords, Offset.Zero)
            val width = (if (settledSize.width > 0) settledSize.width else lookaheadCoords.size.width).toFloat()
            val height = (if (settledSize.height > 0) settledSize.height else lookaheadCoords.size.height).toFloat()
            if (!width.isFinite() || !height.isFinite() || width <= 0f || height <= 0f) {
                return lastKnownBoundsInHost
            }
            val topLeft = entryOffsetInHost + offsetInEntry
            if (!topLeft.x.isFinite() || !topLeft.y.isFinite()) {
                return lastKnownBoundsInHost
            }
            Rect(topLeft, Size(width, height)).also {
                lastKnownBoundsInHost = it
            }
        } catch (_: IllegalStateException) {
            lastKnownBoundsInHost
        } catch (_: IllegalArgumentException) {
            lastKnownBoundsInHost
        }
    }

    /**
     * Checks whether this element has a non-empty unclipped area inside its own entry's viewport
     * (accounting for scrolling containers such as `LazyColumn`).
     */
    internal fun isVisibleInEntryViewport(): Boolean {
        val coords = approachCoordinates?.takeIf { it.isAttached } ?: return false
        val entryRoot = resolvedEntryScope?.entryRootCoordinates?.takeIf { it.isAttached } ?: return false
        return try {
            val clipped = entryRoot.localBoundingBoxOf(coords, clipBounds = true)
            if (!clipped.isFinite || clipped.isEmpty) return false
            val entryViewport = Rect(0f, 0f, entryRoot.size.width.toFloat(), entryRoot.size.height.toFloat())
            !clipped.intersect(entryViewport).isEmpty
        } catch (_: IllegalStateException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    override fun ContentDrawScope.draw() {
        val scope = resolvedScopeImpl
        if (scope == null) {
            drawContent()
            return
        }
        // Subscribe to coarse running, stack-match, and per-key boundary crossing signals so
        // rapid push/pop/revival cycles engage and release the GraphicsLayer cleanly without
        // invalidating intermediate animation frames.
        val transitionRunning = scope.isTransitionRunningState
        val matchFoundOnStack = userState.matchFoundState
        val validSize = size.width.isFinite() && size.height.isFinite() && size.width > 0f && size.height > 0f
        if ((!transitionRunning && !matchFoundOnStack) || !validSize) {
            if (lastHandedOffToOverlay) {
                lastHandedOffToOverlay = false
                notifyEnclosingExpansionSource()
            }
            releaseLayer()
            publishOverlayClipPath(null)
            drawContent()
            return
        }

        val boundaryActive = if (transitionRunning && renderInOverlayDuringTransition) {
            scope.isKeyCrossingBoundary(sharedKey)
        } else {
            transitionRunning
        }
        if (needsApproachMeasurement && boundaryActive != lastApproachBoundaryActive) {
            lastApproachBoundaryActive = boundaryActive
            invalidateMeasurement()
        }
        val match = if (boundaryActive) {
            scope.resolveMatchForNodeDraw(
                node = this@NavSharedElementNode,
                observeProgress = !renderInOverlayDuringTransition,
            )
        } else {
            null
        }
        if (match == null && !matchFoundOnStack) {
            if (lastHandedOffToOverlay) {
                lastHandedOffToOverlay = false
                notifyEnclosingExpansionSource()
            }
            releaseLayer()
            publishOverlayClipPath(null)
            drawContent()
            return
        }

        val layer = obtainLayer()
        if (layer == null) {
            if (lastHandedOffToOverlay) {
                lastHandedOffToOverlay = false
                notifyEnclosingExpansionSource()
            }
            drawContent()
            return
        }

        // Under RemeasureToBounds with PlaceholderSize.ContentSize, ContentDrawScope.size reflects
        // the stationary reported placeholder size while the child placeable was remeasured to
        // animated bounds. Record at remeasuredContentSize so growing children are never clipped
        // to the narrower placeholder and shrinking children have no empty padding to double-scale.
        val isActivelyRemeasuring = match != null &&
            isBounds &&
            resizeMode == NavSharedTransitionScope.ResizeMode.RemeasureToBounds &&
            remeasuredContentSize.width > 0 &&
            remeasuredContentSize.height > 0
        val recordWidth = if (isActivelyRemeasuring) remeasuredContentSize.width.toFloat() else size.width
        val recordHeight = if (isActivelyRemeasuring) remeasuredContentSize.height.toFloat() else size.height
        val intW = recordWidth.roundToInt().coerceAtLeast(1)
        val intH = recordHeight.roundToInt().coerceAtLeast(1)
        layer.record(IntSize(intW, intH)) {
            this@draw.drawContent()
        }
        recordedLayerSize = Size(recordWidth, recordHeight)

        val handedOffToOverlay = match != null && renderInOverlayDuringTransition
        if (handedOffToOverlay != lastHandedOffToOverlay) {
            lastHandedOffToOverlay = handedOffToOverlay
            notifyEnclosingExpansionSource()
        }

        if (match == null) {
            // Matched partner still sits on the back stack while settled at rest: draw the warm
            // layer in place at full opacity so child `.clip(...)` RenderNodes stay parented to
            // `layer` and are ready immediately on Frame 0 of pop or predictive back.
            publishOverlayClipPath(null)
            layer.alpha = 1f
            drawLayer(layer)
            return
        }

        if (renderInOverlayDuringTransition) {
            // Handoff to top-level NavSharedOverlay (drawn later in this same frame).
            // Skipping in-place drawing here also cuts this element out of any enclosing
            // NavTransitions.Expansion source recording so the cover never doubles.
            scope.invalidateOverlayDraw()
        } else {
            // Render transformed content in place within this entry's own layer.
            val ownBounds = resolveSettledBoundsInHost()
            val currentBounds = match.currentBounds
            if (ownBounds != null && ownBounds.width > 0f && ownBounds.height > 0f) {
                val dx = currentBounds.left - ownBounds.left
                val dy = currentBounds.top - ownBounds.top
                val sx = currentBounds.width / size.width
                val sy = currentBounds.height / size.height
                val alpha = match.inPlaceAlphaFor(this@NavSharedElementNode)
                if (alpha > 0.001f) {
                    layer.alpha = alpha
                    withTransform({
                        translate(dx, dy)
                        scale(sx, sy, Offset.Zero)
                    }) {
                        drawLayer(layer)
                    }
                }
            } else {
                layer.alpha = 1f
                drawLayer(layer)
            }
        }
    }

    private fun obtainLayer(): GraphicsLayer? {
        val existing = recordedLayer
        if (existing != null && !existing.isReleased) return existing
        val ctx = graphicsContext ?: return null
        return ctx.createGraphicsLayer().also { recordedLayer = it }
    }

    internal fun detachLayerForRetention(): Pair<GraphicsLayer?, Size> {
        val existing = recordedLayer
        val size = recordedLayerSize
        recordedLayer = null
        recordedLayerSize = Size.Zero
        return existing to size
    }

    internal fun adoptRetainedLayer(layer: GraphicsLayer, size: Size) {
        if (layer.isReleased) return
        val existing = recordedLayer
        if (existing !== layer) {
            if (existing != null && !existing.isReleased) {
                graphicsContext?.releaseGraphicsLayer(existing)
            }
            recordedLayer = layer
        }
        recordedLayerSize = size
    }

    internal fun releaseLayer() {
        val existing = recordedLayer ?: return
        recordedLayer = null
        recordedLayerSize = Size.Zero
        if (!existing.isReleased) {
            graphicsContext?.releaseGraphicsLayer(existing)
        }
    }

    private fun invalidateDrawIncludingSharedAncestors() {
        if (!isAttached) return
        invalidateDraw()
        var ancestor = parentSharedNode
        while (ancestor != null) {
            if (ancestor.isAttached) ancestor.invalidateDraw()
            ancestor = ancestor.parentSharedNode
        }
    }

    internal fun triggerDrawInvalidation() {
        if (isAttached) {
            invalidateDrawIncludingSharedAncestors()
            notifyEnclosingExpansionSource()
        }
    }

    internal fun triggerMeasurementInvalidation() {
        if (isAttached && needsApproachMeasurement) {
            invalidateMeasurement()
        }
    }
}

/**
 * Modifier element elevating non-shared chrome (floating buttons, badges, pills) into
 * [NavSharedTransitionScope] overlay during active shared transitions.
 */
internal data class NavOverlayRenderElement(
    val explicitScopeImpl: NavSharedTransitionScopeImpl?,
    val zIndexInOverlay: Float,
    val renderInOverlay: (() -> Boolean)?,
) : ModifierNodeElement<NavOverlayRenderNode>() {
    override fun create(): NavOverlayRenderNode = NavOverlayRenderNode(explicitScopeImpl, zIndexInOverlay, renderInOverlay)

    override fun update(node: NavOverlayRenderNode) {
        node.update(explicitScopeImpl, zIndexInOverlay, renderInOverlay)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "navSharedOverlay"
        properties["zIndexInOverlay"] = zIndexInOverlay
    }
}

internal class NavOverlayRenderNode(
    var explicitScopeImpl: NavSharedTransitionScopeImpl?,
    var zIndexInOverlay: Float,
    var renderInOverlay: (() -> Boolean)?,
) : Modifier.Node(),
    GlobalPositionAwareModifierNode,
    DrawModifierNode,
    CompositionLocalConsumerModifierNode,
    ObserverModifierNode {

    internal var resolvedScopeImpl: NavSharedTransitionScopeImpl? = explicitScopeImpl
        private set
    internal var resolvedEntryScope: LiveNavTransitionScope? = null
        private set
    internal var coordinates: LayoutCoordinates? = null
        private set
    internal var recordedLayer: GraphicsLayer? by mutableStateOf(null)
        private set
    internal var recordedSize: Size = Size.Zero
        private set
    internal var activeInOverlayThisFrame: Boolean = false
        private set

    private var graphicsContext: GraphicsContext? = null
    private var registered: Boolean = false

    override fun onAttach() {
        refreshReads()
    }

    override fun onObservedReadsChanged() {
        refreshReads()
    }

    override fun onReset() {
        teardown()
    }

    override fun onDetach() {
        teardown()
    }

    private fun teardown() {
        if (registered) {
            resolvedScopeImpl?.unregisterOverlayRenderNode(this)
            registered = false
        }
        activeInOverlayThisFrame = false
        coordinates = null
        resolvedScopeImpl = null
        resolvedEntryScope = null
        releaseLayer()
    }

    fun update(
        newScope: NavSharedTransitionScopeImpl?,
        newZIndex: Float,
        newPredicate: (() -> Boolean)?,
    ) {
        val scopeChanged = explicitScopeImpl !== newScope
        if (scopeChanged && registered) {
            resolvedScopeImpl?.unregisterOverlayRenderNode(this)
            registered = false
        }
        explicitScopeImpl = newScope
        zIndexInOverlay = newZIndex
        renderInOverlay = newPredicate
        if (scopeChanged || !registered) {
            refreshReads()
        }
        invalidateDraw()
        resolvedScopeImpl?.invalidateOverlayDraw()
    }

    private fun refreshReads() {
        if (!isAttached) return
        observeReads {
            val scope = explicitScopeImpl ?: currentValueOf(LocalNavSharedTransitionScopeOrNull)
            resolvedEntryScope = currentValueOf(LocalNavTransitionScope) as? LiveNavTransitionScope
            val newCtx = currentValueOf(LocalGraphicsContext)
            if (graphicsContext !== newCtx) {
                releaseLayer()
                graphicsContext = newCtx
            }
            if (scope !== resolvedScopeImpl) {
                if (registered) {
                    resolvedScopeImpl?.unregisterOverlayRenderNode(this)
                    registered = false
                }
                resolvedScopeImpl = scope
                if (scope != null) {
                    scope.registerOverlayRenderNode(this)
                    registered = true
                }
            } else if (scope != null && !registered) {
                scope.registerOverlayRenderNode(this)
                registered = true
            }
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        this.coordinates = coordinates
        if (activeInOverlayThisFrame) {
            resolvedScopeImpl?.invalidateOverlayDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        val scope = resolvedScopeImpl
        if (scope == null) {
            activeInOverlayThisFrame = false
            drawContent()
            return
        }
        val running = scope.isTransitionRunningState
        val validSize = size.width.isFinite() && size.height.isFinite() && size.width > 0f && size.height > 0f
        val predicateAllows = renderInOverlay?.invoke() ?: scope.isTransitionActive
        val shouldElevate = running && predicateAllows && validSize
        if (!shouldElevate) {
            activeInOverlayThisFrame = false
            releaseLayer()
            drawContent()
            return
        }
        val layer = recordedLayer?.takeIf { !it.isReleased }
            ?: graphicsContext?.createGraphicsLayer()?.also { recordedLayer = it }
        if (layer == null) {
            activeInOverlayThisFrame = false
            drawContent()
            return
        }
        layer.record(
            IntSize(size.width.roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1)),
        ) {
            this@draw.drawContent()
        }
        recordedSize = size
        activeInOverlayThisFrame = true
        scope.invalidateOverlayDraw()
    }

    internal fun releaseLayer() {
        val existing = recordedLayer ?: return
        recordedLayer = null
        recordedSize = Size.Zero
        if (!existing.isReleased) {
            graphicsContext?.releaseGraphicsLayer(existing)
        }
    }

    internal fun resolveLiveOffsetInHost(): Offset? {
        val coords = coordinates?.takeIf { it.isAttached } ?: return null
        val host = resolvedScopeImpl?.hostCoordinates?.takeIf { it.isAttached } ?: return null
        return try {
            host.localPositionOf(coords, Offset.Zero)
        } catch (_: IllegalStateException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}

/**
 * Modifier element laying out a child directly at its settled lookahead size during an ancestor
 * [NavSharedTransitionScope.ResizeMode.RemeasureToBounds] pass.
 */
internal data class NavSkipToLookaheadElement(
    val explicitScopeImpl: NavSharedTransitionScopeImpl?,
    val enabled: () -> Boolean,
) : ModifierNodeElement<NavSkipToLookaheadNode>() {
    override fun create(): NavSkipToLookaheadNode = NavSkipToLookaheadNode(explicitScopeImpl, enabled)

    override fun update(node: NavSkipToLookaheadNode) {
        val scopeChanged = node.explicitScopeImpl !== explicitScopeImpl
        node.explicitScopeImpl = explicitScopeImpl
        node.enabled = enabled
        if (scopeChanged) {
            node.refreshScope()
        }
        node.invalidateMeasurement()
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "navSkipToLookaheadSize"
    }
}

internal class NavSkipToLookaheadNode(
    var explicitScopeImpl: NavSharedTransitionScopeImpl?,
    var enabled: () -> Boolean,
) : Modifier.Node(),
    ApproachLayoutModifierNode,
    CompositionLocalConsumerModifierNode,
    ObserverModifierNode {

    private var resolvedScopeImpl: NavSharedTransitionScopeImpl? = explicitScopeImpl

    override fun onAttach() {
        refreshScope()
    }

    override fun onObservedReadsChanged() {
        refreshScope()
    }

    override fun onDetach() {
        resolvedScopeImpl = null
    }

    internal fun refreshScope() {
        if (!isAttached) return
        observeReads {
            resolvedScopeImpl = explicitScopeImpl ?: currentValueOf(LocalNavSharedTransitionScopeOrNull)
        }
    }

    override fun isMeasurementApproachInProgress(lookaheadSize: IntSize): Boolean = resolvedScopeImpl?.isTransitionRunningState == true && enabled()

    override fun ApproachMeasureScope.approachMeasure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        if (!enabled()) {
            val placeable = measurable.measure(constraints)
            return layout(placeable.width, placeable.height) {
                placeable.place(0, 0)
            }
        }
        val targetSize = lookaheadSize
        val placeable = measurable.measure(
            Constraints.fixed(
                targetSize.width.coerceAtLeast(0),
                targetSize.height.coerceAtLeast(0),
            ),
        )
        val layoutWidth = constraints.constrainWidth(targetSize.width)
        val layoutHeight = constraints.constrainHeight(targetSize.height)
        return layout(layoutWidth, layoutHeight) {
            placeable.place(0, 0)
        }
    }
}

private fun Constraints.constrainWidth(width: Int): Int = width.coerceIn(minWidth, maxWidth)
private fun Constraints.constrainHeight(height: Int): Int = height.coerceIn(minHeight, maxHeight)
