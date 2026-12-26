// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.node.TraversableNode
import androidx.compose.ui.node.traverseAncestors
import androidx.compose.ui.platform.LocalGraphicsContext
import androidx.compose.ui.unit.IntSize

/**
 * Shared traversal key implemented by both `sharedElement` and `sharedBounds` active nodes so
 * nested shared nodes automatically sort above enclosing shared containers and locate their nearest
 * enclosing `sharedBounds` for `clipToParentBounds`.
 */
internal const val SHARED_NODE_TRAVERSAL_KEY: String = "top.yukonga.miuix.kmp.sharedtransition.node"

/**
 * Traversal key implemented by `Modifier.sharedClipBounds` nodes so descendant shared elements and
 * shared bounds automatically discover enclosing viewport clip regions without key pairing.
 */
internal const val SHARED_CLIP_TRAVERSAL_KEY: String = "top.yukonga.miuix.kmp.sharedtransition.clip"

@OptIn(InternalSharedTransitionApi::class)
internal interface SharedParentProvider : TraversableNode {
    val ownerCoordinator: SharedTransitionCoordinator<GraphicsLayer>
    val sharedHandle: SharedElementHandle<GraphicsLayer>

    /** Refreshes cached `sharedClipBounds` ancestors when an enclosing clip modifier attaches or detaches. */
    fun refreshClipAncestors(excluding: SharedClipBoundsHandle? = null)
}

@OptIn(InternalSharedTransitionApi::class)
internal interface SharedClipProvider : TraversableNode {
    val ownerCoordinator: SharedTransitionCoordinator<GraphicsLayer>
    val clipHandle: SharedClipBoundsHandle
}

internal data class SharedAncestry(
    val nestingDepth: Int,
    val parentBoundsSharedKey: Any?,
)

@OptIn(InternalSharedTransitionApi::class)
internal fun TraversableNode.computeSharedAncestry(
    ownerCoordinator: SharedTransitionCoordinator<GraphicsLayer>,
): SharedAncestry {
    var depth = 0
    var parentBoundsKey: Any? = null
    traverseAncestors(SHARED_NODE_TRAVERSAL_KEY) { ancestor ->
        if (ancestor !== this && ancestor is SharedParentProvider && ancestor.ownerCoordinator === ownerCoordinator) {
            depth++
            if (parentBoundsKey == null) {
                val handle = ancestor.sharedHandle
                if (handle.boundsConfig != null) {
                    parentBoundsKey = handle.sharedKey
                }
            }
        }
        true
    }
    return SharedAncestry(nestingDepth = depth, parentBoundsSharedKey = parentBoundsKey)
}

@OptIn(InternalSharedTransitionApi::class)
internal fun TraversableNode.collectSharedClipAncestors(
    ownerCoordinator: SharedTransitionCoordinator<GraphicsLayer>,
    excluding: SharedClipBoundsHandle? = null,
): List<SharedClipBoundsHandle> {
    var collected: MutableList<SharedClipBoundsHandle>? = null
    traverseAncestors(SHARED_CLIP_TRAVERSAL_KEY) { ancestor ->
        if (
            ancestor !== this &&
            ancestor is SharedClipProvider &&
            ancestor.ownerCoordinator === ownerCoordinator &&
            ancestor.clipHandle !== excluding
        ) {
            (collected ?: ArrayList<SharedClipBoundsHandle>(2).also { collected = it }).add(ancestor.clipHandle)
        }
        true
    }
    return collected ?: emptyList()
}

/**
 * Per-scope static coordinate channel placed inside a transitioning container (such as a
 * `NavEntryHost`, `OverlayDialog`, `OverlayBottomSheet`, or custom panel).
 *
 * Dual-coordinate projection:
 * - [contentRootCoords] sits INSIDE any animated `graphicsLayer` or `Modifier.layout` slide
 *   transform, yielding a child's untransformed bounds relative to the panel's local `(0, 0)`.
 * - [outerRestingCoords] optionally sits OUTSIDE that transform at the panel's resting placement;
 *   when present, its static offset inside [parentScope] (or [hostCoordinates]) is added so panels
 *   that do not start at host `(0, 0)` (dialogs, sheets, nested panes) report exact resting
 *   host-local coordinates from Frame 0.
 */
@Stable
@InternalSharedTransitionApi
class SharedTransitionScope(
    val scopeKey: Any,
    private val readHostSize: () -> IntSize,
    private val readSquircleEnabled: () -> Boolean = { true },
    private val readHostCoordinates: () -> LayoutCoordinates? = { null },
    private val readEntryAlpha: () -> Float = { 1f },
    val parentScope: SharedTransitionScope? = null,
) {
    /** Inner coordinate origin placed beneath transition `graphicsLayer` / placement transforms. */
    var contentRootCoords: LayoutCoordinates? = null

    /**
     * Optional outer coordinate node placed outside the container's transition transform so
     * non-origin panels (centered dialogs, bottom sheets, offset nested displays) project cleanly
     * into host-local coordinates without including live slide or scale transforms.
     */
    var outerRestingCoords: LayoutCoordinates? = null

    val hostSize: IntSize
        get() = readHostSize()

    val squircleEnabled: Boolean
        get() = readSquircleEnabled()

    val hostCoordinates: LayoutCoordinates?
        get() = readHostCoordinates()

    val entryAlpha: Float
        get() = readEntryAlpha()

    /**
     * Resolves this scope's untransformed resting origin in host-local pixels.
     * Walks [parentScope] first so nested displays inside a translating parent entry stay immune
     * to the parent entry's transition `graphicsLayer`.
     */
    fun resolveRestingOriginInHost(): Offset {
        val outer = outerRestingCoords?.takeIf { it.isAttached } ?: return Offset.Zero
        val parent = parentScope
        if (parent != null) {
            val parentRoot = parent.contentRootCoords?.takeIf { it.isAttached }
            if (parentRoot != null) {
                return parent.resolveRestingOriginInHost() + parentRoot.localPositionOf(outer, Offset.Zero)
            }
        }
        val host = hostCoordinates?.takeIf { it.isAttached } ?: return Offset.Zero
        return host.localPositionOf(outer, Offset.Zero)
    }

    /**
     * Resolves [coordinates] into untransformed host-local bounds, or `null` when detached or
     * non-positive.
     */
    fun resolveStaticBoundsInHost(coordinates: LayoutCoordinates): Rect? {
        if (!coordinates.isAttached || coordinates.size.width <= 0 || coordinates.size.height <= 0) {
            return null
        }
        val root = contentRootCoords?.takeIf { it.isAttached } ?: return null
        val localBounds = root.localBoundingBoxOf(coordinates, clipBounds = false).takeIf(::isValidRect) ?: return null
        val restingOrigin = resolveRestingOriginInHost()
        return if (restingOrigin == Offset.Zero) {
            localBounds
        } else {
            localBounds.translate(restingOrigin)
        }
    }
}

@InternalSharedTransitionApi
val LocalSharedTransitionCoordinator: ProvidableCompositionLocal<SharedTransitionCoordinator<GraphicsLayer>?> =
    staticCompositionLocalOf { null }

@InternalSharedTransitionApi
val LocalSharedTransitionScope: ProvidableCompositionLocal<SharedTransitionScope?> =
    staticCompositionLocalOf { null }

/**
 * Remembers a [SharedTransitionCoordinator] owned by the current host composable and disposes its
 * pooled graphics layers when [key], [LocalGraphicsContext], or the composition leaves.
 */
@InternalSharedTransitionApi
@Composable
fun rememberOwnedSharedTransitionCoordinator(
    key: Any = Unit,
): SharedTransitionCoordinator<GraphicsLayer> {
    val graphicsContext = LocalGraphicsContext.current
    val coordinator = remember(key, graphicsContext) {
        SharedTransitionCoordinator(
            allocator = ComposeSharedLayerAllocator(graphicsContext),
            requireMountedOverlayForHide = true,
        )
    }
    DisposableEffect(coordinator) {
        onDispose { coordinator.dispose() }
    }
    return coordinator
}
