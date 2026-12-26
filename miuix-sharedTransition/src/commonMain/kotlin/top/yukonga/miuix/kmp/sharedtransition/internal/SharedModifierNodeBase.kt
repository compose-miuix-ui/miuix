// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.ObserverModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.observeReads
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import top.yukonga.miuix.kmp.sharedtransition.LocalSharedTransitionDebug

/**
 * Common outer delegating shell shared by all four shared-transition modifiers
 * (`sharedElement`, `sharedBounds`, `sharedClipBounds`, `renderInSharedOverlay`).
 *
 * Lazily observes host `CompositionLocal`s and delegates to an active child node only while
 * attached inside a shared-transition host, degenerating to a zero-cost no-op outside.
 */
@OptIn(InternalSharedTransitionApi::class)
internal abstract class SharedHostObserverNode<E, N : Modifier.Node>(
    protected var element: E,
) : DelegatingNode(),
    CompositionLocalConsumerModifierNode,
    ObserverModifierNode {
    private var activeChild: N? = null
    private var orphanDebugChild: SharedOrphanDebugNode? = null

    protected open fun requiresRebuild(oldElement: E, newElement: E): Boolean = false

    protected abstract fun matchesChild(
        child: N,
        coordinator: SharedTransitionCoordinator<GraphicsLayer>,
        scope: SharedTransitionScope,
        element: E,
    ): Boolean

    protected abstract fun createActiveChild(
        coordinator: SharedTransitionCoordinator<GraphicsLayer>,
        scope: SharedTransitionScope,
        element: E,
    ): N

    protected open fun updateEnvironment(
        child: N,
        density: Density,
        layoutDirection: LayoutDirection,
        squircleEnabled: Boolean,
    ) = Unit

    protected abstract fun updateChildElement(child: N, element: E)

    protected abstract fun unregisterChild(child: N)

    override fun onAttach() = refresh()

    override fun onObservedReadsChanged() = refresh()

    override fun onReset() {
        clearChild()
        clearOrphanDebugChild()
    }

    override fun onDetach() {
        clearChild()
        clearOrphanDebugChild()
    }

    fun update(newElement: E) {
        val rebuild = requiresRebuild(element, newElement)
        element = newElement
        if (rebuild) {
            refresh()
        } else {
            activeChild?.let { updateChildElement(it, newElement) }
        }
    }

    private fun refresh() {
        if (!isAttached) return
        observeReads {
            val coordinator = currentValueOf(LocalSharedTransitionCoordinator)
            val scope = currentValueOf(LocalSharedTransitionScope)
            if (coordinator == null || scope == null) {
                clearChild()
                // Only read the debug toggle when no host/scope is present so idle nodes stay zero-cost.
                if (currentValueOf(LocalSharedTransitionDebug)) {
                    ensureOrphanDebugChild()
                } else {
                    clearOrphanDebugChild()
                }
                return@observeReads
            }
            clearOrphanDebugChild()
            val density = currentValueOf(LocalDensity)
            val layoutDirection = currentValueOf(LocalLayoutDirection)
            val squircleEnabled = scope.squircleEnabled
            val current = activeChild
            val child = if (current != null && matchesChild(current, coordinator, scope, element)) {
                current
            } else {
                clearChild()
                delegate(createActiveChild(coordinator, scope, element)).also { activeChild = it }
            }
            updateEnvironment(child, density, layoutDirection, squircleEnabled)
            updateChildElement(child, element)
        }
    }

    private fun ensureOrphanDebugChild() {
        if (orphanDebugChild == null) {
            orphanDebugChild = delegate(SharedOrphanDebugNode())
        }
    }

    private fun clearOrphanDebugChild() {
        orphanDebugChild?.let { undelegate(it) }
        orphanDebugChild = null
    }

    private fun clearChild() {
        activeChild?.let {
            unregisterChild(it)
            undelegate(it)
        }
        activeChild = null
    }
}

private class SharedOrphanDebugNode :
    Modifier.Node(),
    DrawModifierNode {
    override fun ContentDrawScope.draw() {
        drawContent()
        drawOrphanSharedDebugOutline()
    }
}

/** Specialized outer delegating node for keyed shared nodes (`sharedElement` and `sharedBounds`). */
@OptIn(InternalSharedTransitionApi::class)
internal abstract class SharedHostDelegatingNode<E, N : SharedActiveNodeBase<E>>(
    element: E,
) : SharedHostObserverNode<E, N>(element) {
    protected abstract fun sharedKeyOf(element: E): Any

    override fun requiresRebuild(oldElement: E, newElement: E): Boolean = sharedKeyOf(oldElement) != sharedKeyOf(newElement)

    override fun matchesChild(
        child: N,
        coordinator: SharedTransitionCoordinator<GraphicsLayer>,
        scope: SharedTransitionScope,
        element: E,
    ): Boolean = child.matches(coordinator, scope, sharedKeyOf(element))

    override fun updateEnvironment(
        child: N,
        density: Density,
        layoutDirection: LayoutDirection,
        squircleEnabled: Boolean,
    ) {
        child.updateEnvironment(squircleEnabled)
    }

    override fun updateChildElement(child: N, element: E) = child.updateElement(element)

    override fun unregisterChild(child: N) = child.unregister()
}

/**
 * Shared active modifier node managing coordinator registration, modifier-tree nesting depth,
 * untransformed host-local bounds tracking, lazy layer recording, and in-place flight hiding.
 */
@OptIn(InternalSharedTransitionApi::class)
internal abstract class SharedActiveNodeBase<E>(
    protected val coordinator: SharedTransitionCoordinator<GraphicsLayer>,
    protected val scope: SharedTransitionScope,
    protected val handle: SharedElementHandle<GraphicsLayer>,
) : Modifier.Node(),
    LayoutAwareModifierNode,
    DrawModifierNode,
    SharedParentProvider {
    override val traverseKey: Any = SHARED_NODE_TRAVERSAL_KEY
    override val ownerCoordinator: SharedTransitionCoordinator<GraphicsLayer> get() = coordinator
    override val sharedHandle: SharedElementHandle<GraphicsLayer> get() = handle

    private var lastCoordinates: LayoutCoordinates? = null

    init {
        handle.refreshBounds = ::syncStaticBounds
        handle.invalidateDraw = ::invalidateDraw
        coordinator.register(handle)
    }

    override fun onAttach() {
        syncAncestry()
    }

    fun matches(
        coordinator: SharedTransitionCoordinator<GraphicsLayer>,
        scope: SharedTransitionScope,
        sharedKey: Any,
    ): Boolean = this.coordinator === coordinator &&
        this.scope === scope &&
        handle.sharedKey == sharedKey

    fun updateEnvironment(squircleEnabled: Boolean) {
        if (handle.squircleEnabled != squircleEnabled) {
            handle.squircleEnabled = squircleEnabled
            coordinator.updateConfig(handle)
        }
    }

    abstract fun updateElement(element: E)

    /** Optional explicit layer recording size (used by `RemeasureToBounds` live remeasurement). */
    protected open fun resolveRecordSize(): IntSize? = null

    override fun onPlaced(coordinates: LayoutCoordinates) {
        lastCoordinates = coordinates
        syncAncestry()
        coordinator.updateBounds(handle, scope.resolveStaticBoundsInHost(coordinates))
    }

    override fun ContentDrawScope.draw() {
        if (handle.pressed || coordinator.activeSessions.isNotEmpty() || coordinator.isDebugActive || handle.boundsInHost == null) {
            syncStaticBounds()
        }
        val hostSize = scope.hostSize
        val participation = coordinator.resolveDrawParticipation(handle, hostSize)
        val record = (participation and DRAW_PARTICIPATION_RECORD) != 0
        val recordSize = resolveRecordSize()
        val hasPositiveSize = if (recordSize != null) {
            recordSize.width > 0 && recordSize.height > 0
        } else {
            size.width > 0f && size.height > 0f
        }
        val layer = if (record && hasPositiveSize) {
            coordinator.acquireRecordingLayer(handle)?.takeIf { !it.isReleased }
        } else {
            null
        }
        if (layer != null) {
            if (recordSize != null) {
                layer.record(size = recordSize) { this@draw.drawContent() }
            } else {
                layer.record { this@draw.drawContent() }
            }
            coordinator.markLayerRecorded(handle)
        }
        val hideInPlace = (participation and DRAW_PARTICIPATION_HIDE) != 0
        if (!hideInPlace) {
            if (layer != null) drawLayer(layer) else drawContent()
        }
    }

    open fun unregister() {
        handle.refreshBounds = null
        handle.invalidateDraw = null
        handle.parentBoundsSharedKey = null
        handle.clipAncestors = emptyList()
        lastCoordinates = null
        coordinator.unregister(handle)
    }

    override fun refreshClipAncestors(excluding: SharedClipBoundsHandle?) {
        if (!isAttached) return
        val clipAncestors = collectSharedClipAncestors(coordinator, excluding)
        if (!sameClipAncestors(handle.clipAncestors, clipAncestors)) {
            handle.clipAncestors = clipAncestors
            coordinator.updateConfig(handle)
        }
    }

    private fun syncAncestry() {
        if (!isAttached) return
        val ancestry = computeSharedAncestry(coordinator)
        val clipAncestors = collectSharedClipAncestors(coordinator)
        val ancestryChanged = handle.nestingDepth != ancestry.nestingDepth ||
            handle.parentBoundsSharedKey != ancestry.parentBoundsSharedKey ||
            !sameClipAncestors(handle.clipAncestors, clipAncestors)
        if (ancestryChanged) {
            handle.nestingDepth = ancestry.nestingDepth
            handle.parentBoundsSharedKey = ancestry.parentBoundsSharedKey
            handle.clipAncestors = clipAncestors
            coordinator.updateConfig(handle)
        }
    }

    private fun sameClipAncestors(
        previous: List<SharedClipBoundsHandle>,
        current: List<SharedClipBoundsHandle>,
    ): Boolean {
        if (previous.size != current.size) return false
        for (i in previous.indices) {
            if (previous[i] !== current[i]) return false
        }
        return true
    }

    private fun syncStaticBounds() {
        val coords = lastCoordinates?.takeIf { it.isAttached } ?: return
        // Refresh enclosing clip handles first so static clip bounds stay fresh on Frame 0 and
        // after ancestor shifts that do not relayout the clip container.
        val clipAncestors = handle.clipAncestors
        for (i in clipAncestors.indices) {
            clipAncestors[i].refreshBounds?.invoke()
        }
        coordinator.updateBounds(handle, scope.resolveStaticBoundsInHost(coords))
    }
}
