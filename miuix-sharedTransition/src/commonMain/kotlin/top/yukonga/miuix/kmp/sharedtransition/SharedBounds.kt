// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.invalidateMeasurement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedActiveNodeBase
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedBoundsConfig
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedElementHandle
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedHostDelegatingNode
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionScope

/**
 * Marks this composable as a shared-bounds container whose silhouette, [containerColor], and inner
 * content transition across scopes.
 *
 * Endpoint merge rule: non-default [zIndex] and [spec] on the upper (target) endpoint win,
 * otherwise the lower (source) endpoint's non-default value is used. [containerColor] always
 * interpolates between both endpoints.
 *
 * @param key Stable identifier pairing both endpoints across scopes.
 * @param containerColor Background painted behind the content inside the flying silhouette.
 * @param shape Endpoint clip shape; supports [RectangleShape], `RoundedCornerShape`, `CircleShape`,
 *   and single-contour convex/star [Shape] morphing.
 * @param enabled When `false`, excludes this endpoint from pairing.
 * @param clipToParentBounds When `true`, clips this flight inside the nearest enclosing
 *   `Modifier.sharedBounds` silhouette.
 * @param zIndex Overlay draw order (higher draws on top).
 * @param spec Resize mode, content handoff, and path curve specification.
 */
fun Modifier.sharedBounds(
    key: Any,
    containerColor: Color = Color.Unspecified,
    shape: Shape = RectangleShape,
    enabled: Boolean = true,
    clipToParentBounds: Boolean = false,
    zIndex: Float = 0f,
    spec: SharedBoundsSpec = SharedBoundsSpec.Default,
): Modifier {
    require(zIndex.isFinite()) { "zIndex must be finite, got $zIndex" }
    return this then SharedBoundsElement(
        sharedKey = key,
        containerColor = containerColor,
        shape = shape,
        enabled = enabled,
        clipToParentBounds = clipToParentBounds,
        zIndex = zIndex,
        spec = spec,
    )
}

private data class SharedBoundsElement(
    val sharedKey: Any,
    val containerColor: Color,
    val shape: Shape,
    val enabled: Boolean,
    val clipToParentBounds: Boolean,
    val zIndex: Float,
    val spec: SharedBoundsSpec,
) : ModifierNodeElement<SharedBoundsNode>() {
    override fun create(): SharedBoundsNode = SharedBoundsNode(this)

    override fun update(node: SharedBoundsNode) = node.update(this)

    override fun InspectorInfo.inspectableProperties() {
        name = "sharedBounds"
        properties["key"] = sharedKey
        properties["containerColor"] = containerColor
        properties["shape"] = shape
        properties["enabled"] = enabled
        properties["clipToParentBounds"] = clipToParentBounds
        properties["zIndex"] = zIndex
        properties["resizeMode"] = spec.resizeMode
    }
}

@OptIn(InternalSharedTransitionApi::class)
private class SharedBoundsNode(
    element: SharedBoundsElement,
) : SharedHostDelegatingNode<SharedBoundsElement, SharedBoundsActiveNode>(element) {
    override fun sharedKeyOf(element: SharedBoundsElement): Any = element.sharedKey

    override fun createActiveChild(
        coordinator: SharedTransitionCoordinator<GraphicsLayer>,
        scope: SharedTransitionScope,
        element: SharedBoundsElement,
    ): SharedBoundsActiveNode = SharedBoundsActiveNode(coordinator, scope, element)
}

@OptIn(InternalSharedTransitionApi::class)
private class SharedBoundsActiveNode(
    coordinator: SharedTransitionCoordinator<GraphicsLayer>,
    scope: SharedTransitionScope,
    element: SharedBoundsElement,
) : SharedActiveNodeBase<SharedBoundsElement>(
    coordinator = coordinator,
    scope = scope,
    handle = SharedElementHandle(
        token = Any(),
        scopeKey = scope.scopeKey,
        sharedKey = element.sharedKey,
        enabled = element.enabled,
        captureLayer = true,
        clipToParentBounds = element.clipToParentBounds,
        zIndex = element.zIndex,
        boundsConfig = SharedBoundsConfig(
            containerColor = element.containerColor,
            spec = element.spec,
        ),
        shape = element.shape,
        squircleEnabled = scope.squircleEnabled,
    ),
),
    LayoutModifierNode {
    private var restingSize: IntSize? = null
    private var liveRecordedSize: IntSize? = null

    override fun updateElement(element: SharedBoundsElement) {
        val newBoundsConfig = SharedBoundsConfig(
            containerColor = element.containerColor,
            spec = element.spec,
        )
        val resizeModeChanged = handle.boundsConfig?.spec?.resizeMode != element.spec.resizeMode
        val changed = handle.enabled != element.enabled ||
            handle.clipToParentBounds != element.clipToParentBounds ||
            handle.zIndex != element.zIndex ||
            handle.boundsConfig != newBoundsConfig ||
            handle.shape != element.shape
        handle.enabled = element.enabled
        handle.clipToParentBounds = element.clipToParentBounds
        handle.zIndex = element.zIndex
        handle.boundsConfig = newBoundsConfig
        handle.shape = element.shape
        if (changed) {
            coordinator.updateConfig(handle)
            if (resizeModeChanged) {
                invalidateMeasurement()
            }
            invalidateDraw()
        }
    }

    override fun resolveRecordSize(): IntSize? = liveRecordedSize

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val previousRecordedSize = liveRecordedSize
        // Query merged remeasure size from the coordinator so single-endpoint RemeasureToBounds
        // still coordinates both ends; non-remeasure flights skip progressProvider reads.
        val animatedSize = coordinator.evaluateActiveRemeasureSize(handle, scope.hostSize)
        val slot = restingSize
        if (animatedSize == null || slot == null) {
            liveRecordedSize = null
            if (previousRecordedSize != null) {
                invalidateDraw()
            }
            val placeable = measurable.measure(constraints)
            restingSize = IntSize(placeable.width, placeable.height)
            return layout(placeable.width, placeable.height) {
                placeable.place(0, 0)
            }
        }

        val placeable = measurable.measure(Constraints.fixed(animatedSize.width, animatedSize.height))
        liveRecordedSize = animatedSize
        if (previousRecordedSize != animatedSize) {
            invalidateDraw()
        }
        // Clamp only this frame's layout slot when parent constraints shrink mid-flight (e.g.
        // rotation/IME) without overwriting restingSize so it recovers once constraints relax.
        val constrainedSlot = IntSize(
            width = constraints.constrainWidth(slot.width),
            height = constraints.constrainHeight(slot.height),
        )
        return layout(constrainedSlot.width, constrainedSlot.height) {
            placeable.place(0, 0)
        }
    }

    override fun unregister() {
        restingSize = null
        liveRecordedSize = null
        super.unregister()
    }
}
