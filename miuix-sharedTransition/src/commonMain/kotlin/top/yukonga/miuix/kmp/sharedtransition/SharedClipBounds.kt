// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.TraversableNode.Companion.TraverseDescendantsAction
import androidx.compose.ui.node.traverseDescendants
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.SHARED_CLIP_TRAVERSAL_KEY
import top.yukonga.miuix.kmp.sharedtransition.internal.SHARED_NODE_TRAVERSAL_KEY
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedClipBoundsHandle
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedClipProvider
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedHostObserverNode
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedParentProvider
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionScope

/**
 * Declares a viewport clip region for all descendant [Modifier.sharedElement] and
 * [Modifier.sharedBounds] nodes in the current scope (no key pairing required).
 * Nested `sharedClipBounds` intersect automatically.
 *
 * @param clipPadding Inset from this node's bounds (e.g. `Scaffold` inner padding for lists scrolling behind translucent bars).
 * @param shape Viewport clip shape; defaults to [RectangleShape].
 * @param enabled Temporarily disables this clip region when `false` without detaching the node.
 */
fun Modifier.sharedClipBounds(
    clipPadding: PaddingValues = ZeroClipPadding,
    shape: Shape = RectangleShape,
    enabled: Boolean = true,
): Modifier = this then SharedClipBoundsElement(
    clipPadding = clipPadding,
    shape = shape,
    enabled = enabled,
)

private val ZeroClipPadding = PaddingValues(0.dp)

private data class SharedClipBoundsElement(
    val clipPadding: PaddingValues,
    val shape: Shape,
    val enabled: Boolean,
) : ModifierNodeElement<SharedClipBoundsNode>() {
    override fun create(): SharedClipBoundsNode = SharedClipBoundsNode(this)

    override fun update(node: SharedClipBoundsNode) = node.update(this)

    override fun InspectorInfo.inspectableProperties() {
        name = "sharedClipBounds"
        properties["clipPadding"] = clipPadding
        properties["shape"] = shape
        properties["enabled"] = enabled
    }
}

@OptIn(InternalSharedTransitionApi::class)
private class SharedClipBoundsNode(
    element: SharedClipBoundsElement,
) : SharedHostObserverNode<SharedClipBoundsElement, SharedClipBoundsActiveNode>(element) {
    override fun matchesChild(
        child: SharedClipBoundsActiveNode,
        coordinator: SharedTransitionCoordinator<GraphicsLayer>,
        scope: SharedTransitionScope,
        element: SharedClipBoundsElement,
    ): Boolean = child.matches(coordinator, scope)

    override fun createActiveChild(
        coordinator: SharedTransitionCoordinator<GraphicsLayer>,
        scope: SharedTransitionScope,
        element: SharedClipBoundsElement,
    ): SharedClipBoundsActiveNode = SharedClipBoundsActiveNode(coordinator, scope, element)

    override fun updateEnvironment(
        child: SharedClipBoundsActiveNode,
        density: Density,
        layoutDirection: LayoutDirection,
        squircleEnabled: Boolean,
    ) {
        child.updateEnvironment(density, layoutDirection, squircleEnabled)
    }

    override fun updateChildElement(child: SharedClipBoundsActiveNode, element: SharedClipBoundsElement) {
        child.updateElement(element)
    }

    override fun unregisterChild(child: SharedClipBoundsActiveNode) {
        child.unregister()
    }
}

@OptIn(InternalSharedTransitionApi::class)
private class SharedClipBoundsActiveNode(
    private val coordinator: SharedTransitionCoordinator<GraphicsLayer>,
    private val scope: SharedTransitionScope,
    element: SharedClipBoundsElement,
) : Modifier.Node(),
    LayoutAwareModifierNode,
    SharedClipProvider {
    override val traverseKey: Any = SHARED_CLIP_TRAVERSAL_KEY
    override val ownerCoordinator: SharedTransitionCoordinator<GraphicsLayer> get() = coordinator

    override val clipHandle: SharedClipBoundsHandle = SharedClipBoundsHandle(
        scopeKey = scope.scopeKey,
        enabled = element.enabled,
        shape = element.shape,
        squircleEnabled = scope.squircleEnabled,
    )

    private var clipPadding: PaddingValues = element.clipPadding
    private var density: Density = Density(1f)
    private var layoutDirection: LayoutDirection = LayoutDirection.Ltr
    private var lastCoordinates: LayoutCoordinates? = null
    private var lastRawBounds: Rect? = null

    init {
        clipHandle.refreshBounds = ::syncStaticBounds
    }

    fun matches(
        coordinator: SharedTransitionCoordinator<GraphicsLayer>,
        scope: SharedTransitionScope,
    ): Boolean = this.coordinator === coordinator && this.scope === scope

    fun updateEnvironment(
        density: Density,
        layoutDirection: LayoutDirection,
        squircleEnabled: Boolean,
    ) {
        val envChanged = this.density != density || this.layoutDirection != layoutDirection
        val squircleChanged = clipHandle.squircleEnabled != squircleEnabled
        this.density = density
        this.layoutDirection = layoutDirection
        clipHandle.squircleEnabled = squircleEnabled
        val notified = if (envChanged) recomputeClipBounds() else false
        if (!notified && squircleChanged) {
            coordinator.notifyClipBoundsChanged(clipHandle.scopeKey)
        }
    }

    fun updateElement(element: SharedClipBoundsElement) {
        val paddingChanged = clipPadding != element.clipPadding
        val nonPaddingChanged = clipHandle.enabled != element.enabled ||
            clipHandle.shape != element.shape
        clipPadding = element.clipPadding
        clipHandle.enabled = element.enabled
        clipHandle.shape = element.shape
        val notified = if (paddingChanged) recomputeClipBounds() else false
        if (!notified && nonPaddingChanged) {
            coordinator.notifyClipBoundsChanged(clipHandle.scopeKey)
        }
    }

    override fun onAttach() {
        notifyDescendantSharedNodes(excluding = null)
    }

    override fun onPlaced(coordinates: LayoutCoordinates) {
        lastCoordinates = coordinates
        syncStaticBounds()
    }

    fun unregister() {
        val hadActiveClip = clipHandle.enabled && clipHandle.boundsInHost != null
        clipHandle.enabled = false
        clipHandle.boundsInHost = null
        clipHandle.refreshBounds = null
        lastCoordinates = null
        lastRawBounds = null
        notifyDescendantSharedNodes(excluding = clipHandle)
        if (hadActiveClip) {
            coordinator.notifyClipBoundsChanged(clipHandle.scopeKey)
        }
    }

    /** Recomputes static host-local clip bounds from the latest attached [lastCoordinates]. */
    private fun syncStaticBounds() {
        val coords = lastCoordinates?.takeIf { it.isAttached } ?: return
        lastRawBounds = scope.resolveStaticBoundsInHost(coords)
        recomputeClipBounds()
    }

    /**
     * Broadcasts clip-chain attachment/detachment to already-mounted descendant shared nodes so
     * dynamically toggling `Modifier.sharedClipBounds` takes effect without waiting for a child
     * relayout.
     */
    private fun notifyDescendantSharedNodes(excluding: SharedClipBoundsHandle?) {
        if (!isAttached) return
        traverseDescendants(SHARED_NODE_TRAVERSAL_KEY) { descendant ->
            if (descendant is SharedParentProvider && descendant.ownerCoordinator === coordinator) {
                descendant.refreshClipAncestors(excluding)
            }
            TraverseDescendantsAction.ContinueTraversal
        }
    }

    private fun recomputeClipBounds(): Boolean {
        val insetBounds = lastRawBounds?.let { raw ->
            insetRectByPadding(raw, clipPadding, density, layoutDirection)
        }
        if (clipHandle.boundsInHost != insetBounds) {
            clipHandle.boundsInHost = insetBounds
            coordinator.notifyClipBoundsChanged(clipHandle.scopeKey)
            return true
        }
        return false
    }
}

private fun insetRectByPadding(
    rect: Rect,
    padding: PaddingValues,
    density: Density,
    layoutDirection: LayoutDirection,
): Rect {
    val startDp = padding.calculateStartPadding(layoutDirection)
    val endDp = padding.calculateEndPadding(layoutDirection)
    val topDp = padding.calculateTopPadding()
    val bottomDp = padding.calculateBottomPadding()
    if (startDp == 0.dp && endDp == 0.dp && topDp == 0.dp && bottomDp == 0.dp) {
        return rect
    }
    val leftInset: Float
    val rightInset: Float
    val topInset: Float
    val bottomInset: Float
    with(density) {
        val startPx = startDp.toPx().coerceAtLeast(0f)
        val endPx = endDp.toPx().coerceAtLeast(0f)
        leftInset = if (layoutDirection == LayoutDirection.Ltr) startPx else endPx
        rightInset = if (layoutDirection == LayoutDirection.Ltr) endPx else startPx
        topInset = topDp.toPx().coerceAtLeast(0f)
        bottomInset = bottomDp.toPx().coerceAtLeast(0f)
    }
    val left = rect.left + leftInset
    val top = rect.top + topInset
    val right = rect.right - rightInset
    val bottom = rect.bottom - bottomInset
    return if (right > left && bottom > top) Rect(left, top, right, bottom) else Rect.Zero
}
