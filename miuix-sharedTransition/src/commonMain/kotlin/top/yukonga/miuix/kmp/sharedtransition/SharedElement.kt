// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.LocalSharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.LocalSharedTransitionScope
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedActiveNodeBase
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedElementHandle
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedHostDelegatingNode
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionScope

/**
 * Marks this composable as a shared element for cross-scope flight inside `NavDisplay`, `Scaffold`
 * overlays, or `SharedTransitionHost`.
 *
 * Recording layers are allocated lazily on press or flight (zero idle offscreen-layer cost).
 * Endpoint merge rule: non-default [zIndex] and [spec] on the upper (target) endpoint win,
 * otherwise the lower (source) endpoint's non-default value is used.
 *
 * @param key Stable identifier pairing both endpoints across scopes.
 * @param shape Endpoint clip shape; supports [RectangleShape], `RoundedCornerShape`, `CircleShape`,
 *   and single-contour convex/star [Shape] morphing.
 * @param enabled When `false`, excludes this endpoint from pairing.
 * @param captureLayer When `true` (default), records this node for overlay flight; set `false` on
 *   a placeholder target to supply destination bounds without covering the source layer.
 * @param clipToParentBounds When `true`, clips this flight inside the nearest enclosing
 *   `Modifier.sharedBounds` silhouette.
 * @param zIndex Overlay draw order (higher draws on top).
 * @param spec Scale mode, content handoff, and path curve specification.
 */
fun Modifier.sharedElement(
    key: Any,
    shape: Shape = RectangleShape,
    enabled: Boolean = true,
    captureLayer: Boolean = true,
    clipToParentBounds: Boolean = false,
    zIndex: Float = 0f,
    spec: SharedElementSpec = SharedElementSpec.Default,
): Modifier {
    require(zIndex.isFinite()) { "zIndex must be finite, got $zIndex" }
    return this then SharedElementElement(
        sharedKey = key,
        shape = shape,
        enabled = enabled,
        captureLayer = captureLayer,
        clipToParentBounds = clipToParentBounds,
        zIndex = zIndex,
        spec = spec,
    )
}

/**
 * Hides this node while a shared element or shared bounds matching [key] is flying in the overlay
 * (useful for external borders, shadows, or badges).
 */
fun Modifier.hideDuringSharedFlight(key: Any): Modifier = this then HideDuringSharedFlightElement(key)

private data class SharedElementElement(
    val sharedKey: Any,
    val shape: Shape,
    val enabled: Boolean,
    val captureLayer: Boolean,
    val clipToParentBounds: Boolean,
    val zIndex: Float,
    val spec: SharedElementSpec,
) : ModifierNodeElement<SharedElementNode>() {
    override fun create(): SharedElementNode = SharedElementNode(this)

    override fun update(node: SharedElementNode) = node.update(this)

    override fun InspectorInfo.inspectableProperties() {
        name = "sharedElement"
        properties["key"] = sharedKey
        properties["shape"] = shape
        properties["enabled"] = enabled
        properties["captureLayer"] = captureLayer
        properties["clipToParentBounds"] = clipToParentBounds
        properties["zIndex"] = zIndex
    }
}

@OptIn(InternalSharedTransitionApi::class)
private class SharedElementNode(
    element: SharedElementElement,
) : SharedHostDelegatingNode<SharedElementElement, SharedElementActiveNode>(element) {
    override fun sharedKeyOf(element: SharedElementElement): Any = element.sharedKey

    override fun createActiveChild(
        coordinator: SharedTransitionCoordinator<GraphicsLayer>,
        scope: SharedTransitionScope,
        element: SharedElementElement,
    ): SharedElementActiveNode = SharedElementActiveNode(coordinator, scope, element)
}

@OptIn(InternalSharedTransitionApi::class)
private class SharedElementActiveNode(
    coordinator: SharedTransitionCoordinator<GraphicsLayer>,
    scope: SharedTransitionScope,
    element: SharedElementElement,
) : SharedActiveNodeBase<SharedElementElement>(
    coordinator = coordinator,
    scope = scope,
    handle = SharedElementHandle(
        token = Any(),
        scopeKey = scope.scopeKey,
        sharedKey = element.sharedKey,
        enabled = element.enabled,
        captureLayer = element.captureLayer,
        clipToParentBounds = element.clipToParentBounds,
        zIndex = element.zIndex,
        spec = element.spec,
        shape = element.shape,
        squircleEnabled = scope.squircleEnabled,
    ),
) {
    override fun updateElement(element: SharedElementElement) {
        val changed = handle.enabled != element.enabled ||
            handle.captureLayer != element.captureLayer ||
            handle.clipToParentBounds != element.clipToParentBounds ||
            handle.zIndex != element.zIndex ||
            handle.spec != element.spec ||
            handle.shape != element.shape
        handle.enabled = element.enabled
        handle.captureLayer = element.captureLayer
        handle.clipToParentBounds = element.clipToParentBounds
        handle.zIndex = element.zIndex
        handle.spec = element.spec
        handle.shape = element.shape
        if (changed) {
            coordinator.updateConfig(handle)
            invalidateDraw()
        }
    }
}

private data class HideDuringSharedFlightElement(
    val sharedKey: Any,
) : ModifierNodeElement<HideDuringSharedFlightNode>() {
    override fun create(): HideDuringSharedFlightNode = HideDuringSharedFlightNode(sharedKey)

    override fun update(node: HideDuringSharedFlightNode) {
        node.sharedKey = sharedKey
        node.invalidateDraw()
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "hideDuringSharedFlight"
        properties["key"] = sharedKey
    }
}

@OptIn(InternalSharedTransitionApi::class)
private class HideDuringSharedFlightNode(
    var sharedKey: Any,
) : Modifier.Node(),
    CompositionLocalConsumerModifierNode,
    DrawModifierNode {
    override fun ContentDrawScope.draw() {
        val coordinator = currentValueOf(LocalSharedTransitionCoordinator)
        val scope = currentValueOf(LocalSharedTransitionScope)
        val hidden = coordinator != null &&
            scope != null &&
            coordinator.isKeyHiddenInScope(sharedKey, scope.scopeKey, scope.hostSize)
        if (!hidden) {
            drawContent()
        }
    }
}
