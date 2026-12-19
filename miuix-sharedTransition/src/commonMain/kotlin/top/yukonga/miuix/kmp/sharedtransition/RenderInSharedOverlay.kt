// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedHostObserverNode
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedOverlayPinHandle
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionScope

/**
 * Temporarily elevates this non-shared composable into the host shared-transition overlay whenever
 * an active transition on this scope has flying shared elements or shared bounds, sorting alongside
 * active flights by ascending [zIndex] (higher draws on top).
 *
 * Follows both the owning scope's live transform matrix and real-time opacity by default. Supply
 * [transition] to layer an independent, 1:1 reversible enter/exit animation (such as fading and
 * sliding a bottom bar out while a shared element flies above it). The [transition] only runs
 * during an active shared transition; once settled, the node resumes drawing normally in place.
 *
 * @param zIndex draw ordering relative to shared flights (which default to `0f`). Defaults to `1f`.
 * @param enabled when `false`, keeps this node drawing normally in place.
 * @param transition optional progress-driven enter/exit animation applied while elevated in the
 *   shared overlay. Defaults to [SharedOverlayPinTransition.None].
 */
fun Modifier.renderInSharedOverlay(
    zIndex: Float = 1f,
    enabled: Boolean = true,
    transition: SharedOverlayPinTransition = SharedOverlayPinTransition.None,
): Modifier {
    require(zIndex.isFinite()) { "zIndex must be finite, got $zIndex" }
    return this then RenderInSharedOverlayElement(
        zIndex = zIndex,
        enabled = enabled,
        transition = transition,
    )
}

private data class RenderInSharedOverlayElement(
    val zIndex: Float,
    val enabled: Boolean,
    val transition: SharedOverlayPinTransition,
) : ModifierNodeElement<RenderInSharedOverlayNode>() {
    override fun create(): RenderInSharedOverlayNode = RenderInSharedOverlayNode(this)

    override fun update(node: RenderInSharedOverlayNode) = node.update(this)

    override fun InspectorInfo.inspectableProperties() {
        name = "renderInSharedOverlay"
        properties["zIndex"] = zIndex
        properties["enabled"] = enabled
        properties["transition"] = transition
    }
}

@OptIn(InternalSharedTransitionApi::class)
private class RenderInSharedOverlayNode(
    element: RenderInSharedOverlayElement,
) : SharedHostObserverNode<RenderInSharedOverlayElement, OverlayPinActiveNode>(element) {
    override fun matchesChild(
        child: OverlayPinActiveNode,
        coordinator: SharedTransitionCoordinator<GraphicsLayer>,
        scope: SharedTransitionScope,
        element: RenderInSharedOverlayElement,
    ): Boolean = child.matches(coordinator, scope)

    override fun createActiveChild(
        coordinator: SharedTransitionCoordinator<GraphicsLayer>,
        scope: SharedTransitionScope,
        element: RenderInSharedOverlayElement,
    ): OverlayPinActiveNode = OverlayPinActiveNode(coordinator, scope, element)

    override fun updateChildElement(child: OverlayPinActiveNode, element: RenderInSharedOverlayElement) {
        child.updateElement(element)
    }

    override fun unregisterChild(child: OverlayPinActiveNode) {
        child.unregister()
    }
}

@OptIn(InternalSharedTransitionApi::class)
private class OverlayPinActiveNode(
    private val coordinator: SharedTransitionCoordinator<GraphicsLayer>,
    private val scope: SharedTransitionScope,
    element: RenderInSharedOverlayElement,
) : Modifier.Node(),
    LayoutAwareModifierNode,
    DrawModifierNode {
    private val handle = SharedOverlayPinHandle<GraphicsLayer>(
        token = Any(),
        scopeKey = scope.scopeKey,
        zIndex = element.zIndex,
        enabled = element.enabled,
        transition = element.transition,
    )

    init {
        handle.hostCoordinatesProvider = { scope.hostCoordinates }
        handle.entryAlphaProvider = { scope.entryAlpha }
        handle.invalidateDraw = ::invalidateDraw
        coordinator.registerPin(handle)
    }

    fun matches(
        coordinator: SharedTransitionCoordinator<GraphicsLayer>,
        scope: SharedTransitionScope,
    ): Boolean = this.coordinator === coordinator && this.scope === scope

    fun updateElement(element: RenderInSharedOverlayElement) {
        val changed = handle.zIndex != element.zIndex ||
            handle.enabled != element.enabled ||
            handle.transition != element.transition
        handle.zIndex = element.zIndex
        handle.enabled = element.enabled
        handle.transition = element.transition
        if (changed) {
            coordinator.updatePinConfig(handle)
            invalidateDraw()
        }
    }

    override fun onPlaced(coordinates: LayoutCoordinates) {
        handle.coordinates = coordinates
    }

    override fun ContentDrawScope.draw() {
        val hostSize = scope.hostSize
        val record = coordinator.shouldRecordPinLayer(handle, hostSize)
        val layer = if (record && size.width > 0f && size.height > 0f) {
            coordinator.acquirePinLayer(handle)?.takeIf { !it.isReleased }
        } else {
            null
        }
        if (layer != null) {
            layer.record { this@draw.drawContent() }
            coordinator.markPinLayerRecorded(handle)
        }
        if (!coordinator.shouldHidePinInPlace(handle, hostSize)) {
            if (layer != null) drawLayer(layer) else drawContent()
        }
    }

    fun unregister() {
        handle.coordinates = null
        handle.hostCoordinatesProvider = null
        handle.entryAlphaProvider = null
        handle.invalidateDraw = null
        coordinator.unregisterPin(handle)
    }
}
