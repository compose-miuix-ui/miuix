// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared.internal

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
import top.yukonga.miuix.kmp.nav.shared.NavBoundsTransform
import top.yukonga.miuix.kmp.nav.shared.NavSharedEnterTransition
import top.yukonga.miuix.kmp.nav.shared.NavSharedExitTransition
import top.yukonga.miuix.kmp.nav.shared.NavSharedTransitionScope
import top.yukonga.miuix.kmp.nav.transition.NavTransitionScope
import kotlin.math.roundToInt

private const val NAV_SHARED_TRAVERSE_KEY = "top.yukonga.miuix.kmp.nav.shared.traverseKey"

internal data class NavSharedElementModifierElement(
    val scopeImpl: NavSharedTransitionScopeImpl,
    val userState: NavSharedTransitionScope.SharedContentState,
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
        scopeImpl = scopeImpl,
        userState = userState,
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
        name = if (isBounds) "sharedBounds" else "sharedElement"
        properties["key"] = userState.key
        properties["zIndexInOverlay"] = zIndexInOverlay
        properties["renderInOverlayDuringTransition"] = renderInOverlayDuringTransition
    }
}

internal class NavSharedElementNode(
    var scopeImpl: NavSharedTransitionScopeImpl,
    var userState: NavSharedTransitionScope.SharedContentState,
    var explicitNavScope: NavTransitionScope?,
    var isBounds: Boolean,
    var enter: NavSharedEnterTransition,
    var exit: NavSharedExitTransition,
    var boundsTransform: NavBoundsTransform,
    var resizeMode: NavSharedTransitionScope.ResizeMode,
    var placeholderSize: NavSharedTransitionScope.PlaceholderSize,
    var renderOnlyWhenVisible: Boolean,
    var zIndexInOverlay: Float,
    var clipInOverlayDuringTransition: NavSharedTransitionScope.OverlayClip,
    var renderInOverlayDuringTransition: Boolean,
    var containerColor: Color,
) : Modifier.Node(),
    ApproachLayoutModifierNode,
    GlobalPositionAwareModifierNode,
    DrawModifierNode,
    TraversableNode,
    CompositionLocalConsumerModifierNode,
    ObserverModifierNode {

    override val traverseKey: Any
        get() = NAV_SHARED_TRAVERSE_KEY

    internal var resolvedEntryScope: LiveNavTransitionScope? = null
        private set

    internal val entryContentKey: Any?
        get() = resolvedEntryScope?.entryContentKey

    internal val sharedKey: Any
        get() = userState.key

    internal var parentSharedNode: NavSharedElementNode? = null
        private set

    internal var treeDepth: Int = 0
        private set

    internal var settledSize: IntSize = IntSize.Zero
        private set

    internal var approachCoordinates: LayoutCoordinates? = null
        private set

    internal var recordedLayer: GraphicsLayer? = null
        private set

    internal var recordedLayerSize: Size = Size.Zero
        private set

    internal var currentOverlayClipPath: Path? = null

    internal var lastKnownBoundsInHost: Rect? = null

    private var graphicsContext: GraphicsContext? = null
    internal var density: Density = Density(1f)
        private set
    internal var layoutDirection: LayoutDirection = LayoutDirection.Ltr
        private set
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
            scopeImpl.unregisterSharedNode(this)
            registered = false
        }
        releaseLayer()
        if (userState.attachedNode === this) {
            userState.attachedNode = null
        }
        resolvedEntryScope = null
        parentSharedNode = null
        treeDepth = 0
        approachCoordinates = null
        currentOverlayClipPath = null
        userState.activeOverlayClipPath = null
    }

    fun update(element: NavSharedElementModifierElement) {
        val registrationChanged =
            scopeImpl !== element.scopeImpl ||
                userState.key != element.userState.key ||
                explicitNavScope !== element.explicitNavScope
        val oldState = userState
        val measureConfigChanged =
            isBounds != element.isBounds ||
                resizeMode != element.resizeMode ||
                placeholderSize != element.placeholderSize

        if (registrationChanged && registered) {
            scopeImpl.unregisterSharedNode(this)
            registered = false
        }

        if (oldState !== element.userState && oldState.attachedNode === this) {
            oldState.attachedNode = null
        }
        scopeImpl = element.scopeImpl
        userState = element.userState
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

        if (registrationChanged) {
            refreshReads()
        } else {
            if (oldState !== userState) {
                userState.matchFoundState = oldState.matchFoundState
            }
            refreshParentRelation()
            scopeImpl.onNodeUpdated(this)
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
            val entryScope = (explicitNavScope ?: currentValueOf(LocalNavTransitionScope)) as? LiveNavTransitionScope
            val newGraphicsContext = currentValueOf(LocalGraphicsContext)
            if (graphicsContext !== newGraphicsContext) {
                releaseLayer()
                graphicsContext = newGraphicsContext
            }
            density = currentValueOf(LocalDensity)
            layoutDirection = currentValueOf(LocalLayoutDirection)
            if (entryScope !== resolvedEntryScope) {
                if (registered) {
                    scopeImpl.unregisterSharedNode(this)
                    registered = false
                }
                resolvedEntryScope = entryScope
                if (entryScope != null && entryScope.entryContentKey != null) {
                    scopeImpl.registerSharedNode(this)
                    registered = true
                }
            } else if (entryScope != null && entryScope.entryContentKey != null && !registered) {
                scopeImpl.registerSharedNode(this)
                registered = true
            }
        }
        refreshParentRelation()
    }

    internal fun resolveParentSharedNode(): NavSharedElementNode? {
        if (!isAttached) return null
        val ancestor = (findNearestAncestor(NAV_SHARED_TRAVERSE_KEY) as? NavSharedElementNode)
            ?.takeIf {
                it.scopeImpl === scopeImpl &&
                    (it.entryContentKey == null || entryContentKey == null || it.entryContentKey == entryContentKey)
            }
        parentSharedNode = ancestor
        treeDepth = if (ancestor != null) ancestor.resolveTreeDepth() + 1 else 0
        return ancestor
    }

    private fun resolveTreeDepth(): Int {
        val p = (findNearestAncestor(NAV_SHARED_TRAVERSE_KEY) as? NavSharedElementNode)
            ?.takeIf { it.scopeImpl === scopeImpl }
        return if (p != null) p.resolveTreeDepth() + 1 else 0
    }

    internal fun refreshParentRelation() {
        resolveParentSharedNode()
    }

    private val needsApproachMeasurement: Boolean
        get() = (isBounds && resizeMode == NavSharedTransitionScope.ResizeMode.RemeasureToBounds) ||
            placeholderSize !== NavSharedTransitionScope.PlaceholderSize.ContentSize

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        if (isLookingAhead || settledSize == IntSize.Zero) {
            settledSize = IntSize(placeable.width, placeable.height)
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
        return scopeImpl.isNodeActivelyTransitioning(this, observeContinuousProgress = true)
    }

    override fun ApproachMeasureScope.approachMeasure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        settledSize = lookaheadSize
        refreshParentRelation()
        val animatedBounds = if (needsApproachMeasurement) {
            scopeImpl.computeCurrentAnimatedBoundsForNode(this@NavSharedElementNode)
        } else {
            null
        }
        if (animatedBounds == null) {
            val placeable = measurable.measure(constraints)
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
        if (updated != previous && scopeImpl.isTransitionRunningState) {
            scopeImpl.invalidateOverlayDraw()
        }
    }

    /**
     * Computes this element's settled target bounds in the enclosing [NavDisplay] host space,
     * stripping page-level transition `graphicsLayer` transforms while preserving in-page scroll
     * offsets.
     */
    internal fun resolveSettledBoundsInHost(): Rect? {
        val coords = approachCoordinates?.takeIf { it.isAttached } ?: return lastKnownBoundsInHost
        val entryScope = resolvedEntryScope ?: return lastKnownBoundsInHost
        val entryRoot = entryScope.entryRootCoordinates?.takeIf { it.isAttached } ?: return lastKnownBoundsInHost
        val hostRoot = scopeImpl.hostCoordinates?.takeIf { it.isAttached } ?: return lastKnownBoundsInHost

        return try {
            val lookaheadCoords = with(scopeImpl) { coords.toLookaheadCoordinates() }
            val lookaheadEntryRoot = with(scopeImpl) { entryRoot.toLookaheadCoordinates() }
            val lookaheadHostRoot = with(scopeImpl) { hostRoot.toLookaheadCoordinates() }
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
        }
    }

    override fun ContentDrawScope.draw() {
        // Subscribe to coarse running boundary so start/end transitions automatically re-run draw()
        // once to engage/release the graphics layer without invalidating intermediate static frames.
        val transitionRunning = scopeImpl.isTransitionRunningState
        if (!transitionRunning || size.width <= 0f || size.height <= 0f) {
            releaseLayer()
            currentOverlayClipPath = null
            userState.activeOverlayClipPath = null
            drawContent()
            return
        }

        val match = scopeImpl.resolveMatchForNodeDraw(
            node = this@NavSharedElementNode,
            observeProgress = !renderInOverlayDuringTransition,
        )
        if (match == null) {
            releaseLayer()
            currentOverlayClipPath = null
            userState.activeOverlayClipPath = null
            drawContent()
            return
        }

        val layer = obtainLayer()
        if (layer == null) {
            drawContent()
            return
        }

        val intW = size.width.roundToInt().coerceAtLeast(1)
        val intH = size.height.roundToInt().coerceAtLeast(1)
        layer.record(IntSize(intW, intH)) {
            this@draw.drawContent()
        }
        recordedLayerSize = Size(size.width, size.height)

        if (renderInOverlayDuringTransition) {
            // Handoff to top-level NavSharedOverlay (drawn later in this same frame).
            scopeImpl.invalidateOverlayDraw()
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
                    layer.alpha = 1f
                }
            } else {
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

    internal fun releaseLayer() {
        val existing = recordedLayer ?: return
        recordedLayer = null
        recordedLayerSize = Size.Zero
        if (!existing.isReleased) {
            graphicsContext?.releaseGraphicsLayer(existing)
        }
    }

    internal fun triggerDrawInvalidation() {
        if (isAttached) invalidateDraw()
    }
}

/**
 * Modifier element elevating non-shared chrome (app bars, FABs) into [NavSharedTransitionScope]
 * overlay during active shared transitions.
 */
internal data class NavOverlayRenderElement(
    val scopeImpl: NavSharedTransitionScopeImpl,
    val zIndexInOverlay: Float,
    val renderInOverlay: () -> Boolean,
) : ModifierNodeElement<NavOverlayRenderNode>() {
    override fun create(): NavOverlayRenderNode = NavOverlayRenderNode(scopeImpl, zIndexInOverlay, renderInOverlay)

    override fun update(node: NavOverlayRenderNode) {
        node.update(scopeImpl, zIndexInOverlay, renderInOverlay)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "renderInSharedTransitionScopeOverlay"
        properties["zIndexInOverlay"] = zIndexInOverlay
    }
}

internal class NavOverlayRenderNode(
    var scopeImpl: NavSharedTransitionScopeImpl,
    var zIndexInOverlay: Float,
    var renderInOverlay: () -> Boolean,
) : Modifier.Node(),
    GlobalPositionAwareModifierNode,
    DrawModifierNode,
    CompositionLocalConsumerModifierNode,
    ObserverModifierNode {

    internal var resolvedEntryScope: LiveNavTransitionScope? = null
        private set
    internal var coordinates: LayoutCoordinates? = null
        private set
    internal var recordedLayer: GraphicsLayer? = null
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
            scopeImpl.unregisterOverlayRenderNode(this)
            registered = false
        }
        activeInOverlayThisFrame = false
        coordinates = null
        resolvedEntryScope = null
        releaseLayer()
    }

    fun update(
        newScope: NavSharedTransitionScopeImpl,
        newZIndex: Float,
        newPredicate: () -> Boolean,
    ) {
        if (scopeImpl !== newScope && registered) {
            scopeImpl.unregisterOverlayRenderNode(this)
            registered = false
        }
        scopeImpl = newScope
        zIndexInOverlay = newZIndex
        renderInOverlay = newPredicate
        if (!registered) {
            refreshReads()
        }
        invalidateDraw()
        scopeImpl.invalidateOverlayDraw()
    }

    private fun refreshReads() {
        if (!isAttached) return
        observeReads {
            resolvedEntryScope = currentValueOf(LocalNavTransitionScope) as? LiveNavTransitionScope
            val newCtx = currentValueOf(LocalGraphicsContext)
            if (graphicsContext !== newCtx) {
                releaseLayer()
                graphicsContext = newCtx
            }
            if (!registered) {
                scopeImpl.registerOverlayRenderNode(this)
                registered = true
            }
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        this.coordinates = coordinates
        if (activeInOverlayThisFrame) {
            scopeImpl.invalidateOverlayDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        val running = scopeImpl.isTransitionRunningState
        val shouldElevate = running && renderInOverlay() && size.width > 0f && size.height > 0f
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
        scopeImpl.invalidateOverlayDraw()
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
        val host = scopeImpl.hostCoordinates?.takeIf { it.isAttached } ?: return null
        return try {
            host.localPositionOf(coords, Offset.Zero)
        } catch (_: IllegalStateException) {
            null
        }
    }
}

/**
 * Modifier element laying out a child directly at its settled lookahead size during an ancestor
 * [NavSharedTransitionScope.ResizeMode.RemeasureToBounds] pass.
 */
internal data class NavSkipToLookaheadElement(
    val scopeImpl: NavSharedTransitionScopeImpl,
    val enabled: () -> Boolean,
) : ModifierNodeElement<NavSkipToLookaheadNode>() {
    override fun create(): NavSkipToLookaheadNode = NavSkipToLookaheadNode(scopeImpl, enabled)

    override fun update(node: NavSkipToLookaheadNode) {
        node.scopeImpl = scopeImpl
        node.enabled = enabled
        node.invalidateMeasurement()
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "skipToLookaheadSize"
    }
}

internal class NavSkipToLookaheadNode(
    var scopeImpl: NavSharedTransitionScopeImpl,
    var enabled: () -> Boolean,
) : Modifier.Node(),
    ApproachLayoutModifierNode {

    override fun isMeasurementApproachInProgress(lookaheadSize: IntSize): Boolean = scopeImpl.isTransitionRunningState && enabled()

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
