// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsContext
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.IntSize
import top.yukonga.miuix.kmp.sharedtransition.RemeasureToBoundsImpl
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedOverlayPinTransition
import top.yukonga.miuix.kmp.sharedtransition.skipsTargetCapture

/**
 * Minimal layer lifecycle abstraction over [GraphicsContext] so layer pooling and release
 * invariants can be verified directly in common unit tests.
 */
@InternalSharedTransitionApi
interface SharedLayerAllocator<L : Any> {
    fun createLayer(): L?

    fun releaseLayer(layer: L)

    fun isUsable(layer: L): Boolean

    /**
     * Returns whether [layer] is still unreleased (including newly created 0x0 layers) to avoid
     * overwriting and leaking pooled layers before their first record.
     */
    fun isAlive(layer: L): Boolean = isUsable(layer)
}

/** Default [SharedLayerAllocator] backed by Compose [GraphicsContext]. */
@InternalSharedTransitionApi
class ComposeSharedLayerAllocator(
    private val graphicsContext: GraphicsContext,
) : SharedLayerAllocator<GraphicsLayer> {
    override fun createLayer(): GraphicsLayer? = runCatching { graphicsContext.createGraphicsLayer() }.getOrNull()

    override fun releaseLayer(layer: GraphicsLayer) {
        if (!layer.isReleased) {
            graphicsContext.releaseGraphicsLayer(layer)
        }
    }

    override fun isUsable(layer: GraphicsLayer): Boolean = !layer.isReleased && layer.size.width > 0 && layer.size.height > 0

    override fun isAlive(layer: GraphicsLayer): Boolean = !layer.isReleased
}

/** Per-endpoint configuration attached only to `Modifier.sharedBounds` handles. */
@Stable
@InternalSharedTransitionApi
data class SharedBoundsConfig(
    val containerColor: Color = Color.Unspecified,
    val spec: SharedBoundsSpec = SharedBoundsSpec.Default,
)

/**
 * Live handle representing one `Modifier.sharedClipBounds` viewport container inside a scope.
 */
@Stable
@InternalSharedTransitionApi
class SharedClipBoundsHandle(
    val scopeKey: Any,
    var enabled: Boolean = true,
    var shape: Shape = RectangleShape,
    var squircleEnabled: Boolean = false,
) {
    /** Static host-local bounds of this clip viewport. */
    var boundsInHost: Rect? = null

    /** Optional hook invoked before freeze/draw so clip bounds stay fresh even without relayout. */
    var refreshBounds: (() -> Unit)? = null
}

/** Immutable resolved viewport clip region (intersected across nested clip ancestors). */
@Immutable
@InternalSharedTransitionApi
data class SharedClipRegion(
    val bounds: Rect,
    val shape: Shape = RectangleShape,
    val squircleEnabled: Boolean = false,
)

/**
 * Live handle representing one `Modifier.renderInSharedOverlay` node inside a scope.
 *
 * Pins are intentionally excluded from `hasAnyParticipants()` so screens without active shared
 * flights pay zero overlay or offscreen-layer cost.
 */
@Stable
@InternalSharedTransitionApi
class SharedOverlayPinHandle<L : Any>(
    val token: Any,
    val scopeKey: Any,
    var zIndex: Float = 1f,
    var enabled: Boolean = true,
    var transition: SharedOverlayPinTransition = SharedOverlayPinTransition.None,
) {
    /** Live placed coordinates used to query the current frame's real transform matrix. */
    var coordinates: LayoutCoordinates? = null

    /** Host root coordinates provider used by `hostCoords.transformFrom(pinCoords, matrix)`. */
    var hostCoordinatesProvider: (() -> LayoutCoordinates?)? = null

    /** Deferred opacity reader for the owning scope so elevated chrome fades with its page/panel. */
    var entryAlphaProvider: (() -> Float)? = null

    /** Hook invoked to trigger lazy recording or clear in-place fallback after overlay draw. */
    var invalidateDraw: (() -> Unit)? = null

    /** Lazily allocated recording layer; remains `null` unless a flight is active on this boundary. */
    var layer: L? = null

    /** True once [layer] has recorded at least one frame of this pin's content. */
    var hasRecorded: Boolean = false

    /** True while a shared element in the same scope is pressed so this pin pre-records for Frame 0. */
    var pressed: Boolean = false

    fun usableLayer(allocator: SharedLayerAllocator<L>): L? = layer?.takeIf { enabled && hasRecorded && allocator.isUsable(it) }
}

/**
 * Live handle representing one attached `Modifier.sharedElement` or `Modifier.sharedBounds` node
 * inside a scope.
 *
 * Geometry and layer references stay in plain fields so passive scrolling causes zero recomposition.
 */
@Stable
@InternalSharedTransitionApi
class SharedElementHandle<L : Any>(
    val token: Any,
    val scopeKey: Any,
    val sharedKey: Any,
    var enabled: Boolean = true,
    var captureLayer: Boolean = true,
    var clipToParentBounds: Boolean = false,
    var zIndex: Float = 0f,
    var nestingDepth: Int = 0,
    var spec: SharedElementSpec = SharedElementSpec.Default,
    var boundsConfig: SharedBoundsConfig? = null,
    var shape: Shape = RectangleShape,
    var squircleEnabled: Boolean = false,
) {
    /** Static host-local bounds unaffected by transition transforms or live remeasurement. */
    var boundsInHost: Rect? = null

    /** Nearest enclosing `sharedBounds` shared key in the modifier tree, if any (for ParentClip). */
    var parentBoundsSharedKey: Any? = null

    /** Enclosing `sharedClipBounds` ancestors ordered nearest-first. */
    var clipAncestors: List<SharedClipBoundsHandle> = emptyList()

    /** Optional hook invoked right before a push freeze so scrolled-without-relayout bounds stay fresh. */
    var refreshBounds: (() -> Unit)? = null

    /** Optional hook invoked by the host press observer to trigger lazy pre-recording on press. */
    var invalidateDraw: (() -> Unit)? = null

    /** Lazily allocated recording layer; remains `null` while idle. */
    var layer: L? = null

    /** True once [layer] has recorded at least one frame of this node's content. */
    var hasRecorded: Boolean = false

    /** True while a pointer is currently pressed down on this node. */
    var pressed: Boolean = false

    /** Monotonic sequence stamp updated on press so duplicate keys in a list pick the tapped item. */
    var lastActivatedSeq: Long = 0L

    /** Returns [layer] only when capturing is enabled, recorded, and still valid in [allocator]. */
    fun usableLayer(allocator: SharedLayerAllocator<L>): L? = layer?.takeIf { captureLayer && hasRecorded && allocator.isUsable(it) }

    /** Computes the effective intersected clip region across all active enclosing clip ancestors. */
    fun resolveClipRegion(): SharedClipRegion? = intersectClipAncestors(clipAncestors)
}

/**
 * Snapshot frozen when a source node participates in a transition so a source that disposes
 * mid-flight keeps its geometry, config, and layer until exit.
 */
@Stable
@InternalSharedTransitionApi
data class FrozenSharedElement<L : Any>(
    val scopeKey: Any,
    val sharedKey: Any,
    val sourceToken: Any,
    val boundsInHost: Rect,
    val shape: Shape,
    val squircleEnabled: Boolean,
    val zIndex: Float = 0f,
    val spec: SharedElementSpec = SharedElementSpec.Default,
    val boundsConfig: SharedBoundsConfig? = null,
    val clipRegion: SharedClipRegion? = null,
    val clipToParentBounds: Boolean = false,
    val parentBoundsSharedKey: Any? = null,
    val layer: L?,
) {
    fun usableLayer(allocator: SharedLayerAllocator<L>): L? = layer?.takeIf(allocator::isUsable)
}

/**
 * Active shared-element or shared-bounds flight pairing between a lower (origin) scope and an
 * upper (destination) scope across a transition boundary.
 */
@Stable
@InternalSharedTransitionApi
data class SharedElementFlight<L : Any>(
    val sharedKey: Any,
    val lowerScopeKey: Any,
    val upperScopeKey: Any,
    val lowerHandle: SharedElementHandle<L>?,
    val frozenLower: FrozenSharedElement<L>?,
    val upperHandle: SharedElementHandle<L>,
    val zIndex: Float,
    val nestingDepth: Int = 0,
    val spec: SharedElementSpec,
    val boundsConfig: SharedBoundsConfig? = null,
    val clipToParentBounds: Boolean = false,
    val parentBoundsSharedKey: Any? = null,
) {
    val isSharedBounds: Boolean
        get() = boundsConfig != null

    val isRemeasureToBounds: Boolean
        get() = boundsConfig?.spec?.resizeMode is RemeasureToBoundsImpl

    private val hasCapturableSource: Boolean
        get() = lowerHandle?.captureLayer == true || frozenLower?.layer != null

    /** Skips target recording for non-bounds shared elements using `SharedContentTransition.Skip` when source capture is enabled. */
    val skipsUpperCapture: Boolean
        get() = boundsConfig == null && spec.contentTransition.skipsTargetCapture && hasCapturableSource

    fun resolveStartBounds(): Rect? = lowerHandle?.boundsInHost?.takeIf(::isValidRect) ?: frozenLower?.boundsInHost?.takeIf(::isValidRect)

    fun resolveStartShape(): Shape = lowerHandle?.shape ?: frozenLower?.shape ?: upperHandle.shape

    fun resolveStartSquircleEnabled(): Boolean = lowerHandle?.squircleEnabled ?: frozenLower?.squircleEnabled ?: upperHandle.squircleEnabled

    fun resolveStartClipRegion(): SharedClipRegion? = lowerHandle?.resolveClipRegion() ?: frozenLower?.clipRegion

    fun resolveEndClipRegion(): SharedClipRegion? = upperHandle.resolveClipRegion()

    fun resolveStartContainerColor(): Color = lowerHandle?.boundsConfig?.containerColor
        ?: frozenLower?.boundsConfig?.containerColor
        ?: Color.Unspecified

    fun resolveEndContainerColor(): Color = upperHandle.boundsConfig?.containerColor ?: Color.Unspecified

    fun resolveSourceLayer(allocator: SharedLayerAllocator<L>): L? = lowerHandle?.usableLayer(allocator) ?: frozenLower?.usableLayer(allocator)

    fun resolveTargetLayer(allocator: SharedLayerAllocator<L>): L? = if (skipsUpperCapture) null else upperHandle.usableLayer(allocator)
}

/**
 * Cutout region in host-local coordinates for an actively flying child shared element, consumed by
 * container renderers (`ClipOp.Difference`) to avoid ghosting inside an expanding container.
 */
@Immutable
@InternalSharedTransitionApi
data class SharedElementCutout(
    val boundsInHost: Rect,
    val shape: Shape,
    val squircleEnabled: Boolean,
)

/** Active transition boundary between two scopes (`lower` origin and `upper` destination). */
@Immutable
@InternalSharedTransitionApi
data class SharedTransitionBoundary(
    val lowerScopeKey: Any,
    val upperScopeKey: Any,
)

/**
 * Active shared-transition session registered by a host adapter (such as `NavDisplay`,
 * `OverlayDialog`, or `OverlayBottomSheet`).
 */
@Stable
@InternalSharedTransitionApi
data class SharedTransitionSession(
    val sessionId: Any,
    val boundary: SharedTransitionBoundary,
    val progressProvider: () -> Float,
    val allowFrozenFallback: Boolean = true,
) {
    val lowerScopeKey: Any get() = boundary.lowerScopeKey
    val upperScopeKey: Any get() = boundary.upperScopeKey
}

/** Bit flags returned by `resolveDrawParticipation` to avoid duplicate flight lookups per draw. */
internal const val DRAW_PARTICIPATION_RECORD: Int = 1 shl 0
internal const val DRAW_PARTICIPATION_HIDE: Int = 1 shl 1

internal fun isValidRect(rect: Rect?): Boolean = rect != null && rect.isFinite && rect.width > 0f && rect.height > 0f

internal fun isRectIntersectingHost(rect: Rect, hostSize: IntSize): Boolean {
    if (!isValidRect(rect)) return false
    if (hostSize.width <= 0 || hostSize.height <= 0) return true
    return rect.right > 0f &&
        rect.left < hostSize.width.toFloat() &&
        rect.bottom > 0f &&
        rect.top < hostSize.height.toFloat()
}

/**
 * Intersects all enabled ancestor [SharedClipBoundsHandle] rects (ordered nearest-first).
 * Corner radii and custom shape are inherited from the nearest enabled ancestor with valid bounds.
 */
@OptIn(InternalSharedTransitionApi::class)
internal fun intersectClipAncestors(ancestors: List<SharedClipBoundsHandle>): SharedClipRegion? {
    if (ancestors.isEmpty()) return null
    var intersected: Rect? = null
    var primary: SharedClipBoundsHandle? = null
    for (i in ancestors.indices) {
        val ancestor = ancestors[i]
        if (!ancestor.enabled) continue
        val bounds = ancestor.boundsInHost?.takeIf(::isValidRect) ?: continue
        if (primary == null) {
            primary = ancestor
            intersected = bounds
        } else {
            intersected = intersected!!.intersect(bounds)
        }
    }
    val rect = intersected ?: return null
    val owner = primary ?: return null
    val safeRect = if (rect.width > 0f && rect.height > 0f) rect else Rect.Zero
    return SharedClipRegion(
        bounds = safeRect,
        shape = owner.shape,
        squircleEnabled = owner.squircleEnabled,
    )
}

/** Returns true when [rect] intersects both the host viewport and any active enclosing [clipRegion]. */
@OptIn(InternalSharedTransitionApi::class)
internal fun isRectVisibleInClip(
    rect: Rect,
    clipRegion: SharedClipRegion?,
    hostSize: IntSize,
): Boolean {
    if (!isRectIntersectingHost(rect, hostSize)) return false
    if (clipRegion == null) return true
    return isValidRect(clipRegion.bounds) && rect.overlaps(clipRegion.bounds)
}
