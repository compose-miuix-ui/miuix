// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsContext
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.IntSize
import top.yukonga.miuix.kmp.nav.runtime.NavPresentation
import top.yukonga.miuix.kmp.nav.shared.NavBoundsTransform
import top.yukonga.miuix.kmp.nav.shared.NavSharedDefaults
import top.yukonga.miuix.kmp.nav.shared.NavSharedEnterTransition
import top.yukonga.miuix.kmp.nav.shared.NavSharedExitTransition
import top.yukonga.miuix.kmp.nav.shared.NavSharedTransitionScope
import top.yukonga.miuix.kmp.nav.shared.ParentOverlayClip
import top.yukonga.miuix.kmp.nav.shared.ScaleToBoundsMode
import top.yukonga.miuix.kmp.nav.transition.NavTransitionScope
import kotlin.math.roundToInt

private val HeroCropResizeMode = ScaleToBoundsMode(
    contentScale = ContentScale.Crop,
    alignment = Alignment.Center,
)

internal class RetainedSharedSnapshot(
    override val sharedKey: Any,
    override val entryContentKey: Any,
    val boundsInHost: Rect,
    override val isBounds: Boolean,
    override val enter: NavSharedEnterTransition,
    override val exit: NavSharedExitTransition,
    override val boundsTransform: NavBoundsTransform,
    override val resizeMode: NavSharedTransitionScope.ResizeMode,
    override val renderOnlyWhenVisible: Boolean,
    override val zIndexInOverlay: Float,
    override val clipInOverlayDuringTransition: NavSharedTransitionScope.OverlayClip,
    override val renderInOverlayDuringTransition: Boolean,
    override val containerColor: Color,
    override val treeDepth: Int,
    var layer: GraphicsLayer?,
    val layerSize: Size,
    val graphicsContext: GraphicsContext?,
) : SharedEndpoint {
    private var currentClipPath: Path? = null

    override val activeLayer: GraphicsLayer?
        get() = layer

    override val activeLayerSize: Size
        get() = layerSize

    override val userStateOrNull: NavSharedTransitionScope.SharedContentState?
        get() = null

    override val parentOverlayClipPath: Path?
        get() = null

    override fun publishOverlayClipPath(path: Path?) {
        currentClipPath = path
    }

    fun release() {
        val existing = layer ?: return
        layer = null
        if (!existing.isReleased) {
            graphicsContext?.releaseGraphicsLayer(existing)
        }
    }
}

internal class ResolvedSharedPair(
    val lower: SharedEndpoint,
    val upper: SharedEndpoint,
    val lowerBounds: Rect,
    val upperBounds: Rect,
    val currentBounds: Rect,
    val progress: Float,
) {
    fun inPlaceAlphaFor(node: NavSharedElementNode): Float {
        if (!upper.isBounds && !lower.isBounds) {
            return if (node === upper) {
                (progress / 0.65f).coerceIn(0f, 1f)
            } else {
                ((1f - progress) / 0.65f).coerceIn(0f, 1f)
            }
        }
        return if (node === upper) {
            upper.enter.alphaAt(progress)
        } else {
            upper.exit.alphaAt(progress)
        }
    }
}

private sealed interface OverlayDrawItem {
    val zIndex: Float
    val treeDepth: Int
    val orderIndex: Int
}

private class SharedPairDrawItem(
    val pair: ResolvedSharedPair,
    override val zIndex: Float,
    override val treeDepth: Int,
    override val orderIndex: Int,
) : OverlayDrawItem

private class ElevatedChromeDrawItem(
    val node: NavOverlayRenderNode,
    override val zIndex: Float,
    override val orderIndex: Int,
) : OverlayDrawItem {
    override val treeDepth: Int get() = Int.MAX_VALUE
}

@Stable
internal class NavSharedTransitionScopeImpl(
    private val lookaheadScope: LookaheadScope,
    private val presentation: NavPresentation,
    private val indexByContentKey: Map<Any, Int>,
    private val hostCoordinatesProvider: () -> LayoutCoordinates?,
    private val isEntryMountedProvider: (Any) -> Boolean = { false },
) : NavSharedTransitionScope,
    LookaheadScope by lookaheadScope {

    private val nodesByKey = LinkedHashMap<Any, MutableList<NavSharedElementNode>>()
    private val retainedByKey = LinkedHashMap<Any, MutableList<RetainedSharedSnapshot>>()
    private val overlayRenderNodes = ArrayList<NavOverlayRenderNode>()
    private val shapeMorphByKey = HashMap<Any, NavShapeMorph>()
    private val boundaryActiveByKey = HashMap<Any, State<Boolean>>()
    private val matchedKeysCount = mutableIntStateOf(0)
    private val registrationVersion = mutableIntStateOf(0)
    private val drawItemsScratch = ArrayList<OverlayDrawItem>()

    internal var overlayDrawNode: NavSharedOverlayDrawNode? = null
    private var isDrawingOverlay: Boolean = false

    internal val hostCoordinates: LayoutCoordinates?
        get() = hostCoordinatesProvider()

    /**
     * Coarse transition boundary signal: flips only at gesture/settle/animatable start and end,
     * never on intermediate frames.
     */
    internal val isTransitionRunningState: Boolean by derivedStateOf {
        presentation.gestureActive || presentation.settle != null || presentation.animatedTop.isRunning
    }

    override val isTransitionActive: Boolean by derivedStateOf {
        matchedKeysCount.intValue > 0 && isTransitionRunningState
    }

    @Composable
    override fun rememberSharedContentState(key: Any): NavSharedTransitionScope.SharedContentState = remember(key) {
        NavSharedTransitionScope.SharedContentState(key)
    }

    override fun OverlayClip(clipShape: Shape): NavSharedTransitionScope.OverlayClip = ShapeOverlayClip(clipShape)

    override fun Modifier.sharedElement(
        sharedContentState: NavSharedTransitionScope.SharedContentState,
        navTransitionScope: NavTransitionScope,
        boundsTransform: NavBoundsTransform,
        placeholderSize: NavSharedTransitionScope.PlaceholderSize,
        renderOnlyWhenVisible: Boolean,
        zIndexInOverlay: Float,
        clipInOverlayDuringTransition: NavSharedTransitionScope.OverlayClip,
        renderInOverlayDuringTransition: Boolean,
    ): Modifier = this then NavSharedElementModifierElement(
        explicitScopeImpl = this@NavSharedTransitionScopeImpl,
        sharedKey = sharedContentState.key,
        explicitUserState = sharedContentState,
        explicitNavScope = navTransitionScope,
        isBounds = false,
        enter = NavSharedEnterTransition.None,
        exit = NavSharedExitTransition.None,
        boundsTransform = boundsTransform,
        resizeMode = HeroCropResizeMode,
        placeholderSize = placeholderSize,
        renderOnlyWhenVisible = renderOnlyWhenVisible,
        zIndexInOverlay = zIndexInOverlay,
        clipInOverlayDuringTransition = clipInOverlayDuringTransition,
        renderInOverlayDuringTransition = renderInOverlayDuringTransition,
        containerColor = Color.Unspecified,
    )

    override fun Modifier.sharedElement(
        sharedContentState: NavSharedTransitionScope.SharedContentState,
        boundsTransform: NavBoundsTransform,
        placeholderSize: NavSharedTransitionScope.PlaceholderSize,
        renderOnlyWhenVisible: Boolean,
        zIndexInOverlay: Float,
        clipInOverlayDuringTransition: NavSharedTransitionScope.OverlayClip,
        renderInOverlayDuringTransition: Boolean,
    ): Modifier = this then NavSharedElementModifierElement(
        explicitScopeImpl = this@NavSharedTransitionScopeImpl,
        sharedKey = sharedContentState.key,
        explicitUserState = sharedContentState,
        explicitNavScope = null,
        isBounds = false,
        enter = NavSharedEnterTransition.None,
        exit = NavSharedExitTransition.None,
        boundsTransform = boundsTransform,
        resizeMode = HeroCropResizeMode,
        placeholderSize = placeholderSize,
        renderOnlyWhenVisible = renderOnlyWhenVisible,
        zIndexInOverlay = zIndexInOverlay,
        clipInOverlayDuringTransition = clipInOverlayDuringTransition,
        renderInOverlayDuringTransition = renderInOverlayDuringTransition,
        containerColor = Color.Unspecified,
    )

    override fun Modifier.sharedBounds(
        sharedContentState: NavSharedTransitionScope.SharedContentState,
        navTransitionScope: NavTransitionScope,
        enter: NavSharedEnterTransition,
        exit: NavSharedExitTransition,
        boundsTransform: NavBoundsTransform,
        resizeMode: NavSharedTransitionScope.ResizeMode,
        placeholderSize: NavSharedTransitionScope.PlaceholderSize,
        renderOnlyWhenVisible: Boolean,
        zIndexInOverlay: Float,
        clipInOverlayDuringTransition: NavSharedTransitionScope.OverlayClip,
        renderInOverlayDuringTransition: Boolean,
        containerColor: Color,
    ): Modifier = this then NavSharedElementModifierElement(
        explicitScopeImpl = this@NavSharedTransitionScopeImpl,
        sharedKey = sharedContentState.key,
        explicitUserState = sharedContentState,
        explicitNavScope = navTransitionScope,
        isBounds = true,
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

    override fun Modifier.sharedBounds(
        sharedContentState: NavSharedTransitionScope.SharedContentState,
        enter: NavSharedEnterTransition,
        exit: NavSharedExitTransition,
        boundsTransform: NavBoundsTransform,
        resizeMode: NavSharedTransitionScope.ResizeMode,
        placeholderSize: NavSharedTransitionScope.PlaceholderSize,
        renderOnlyWhenVisible: Boolean,
        zIndexInOverlay: Float,
        clipInOverlayDuringTransition: NavSharedTransitionScope.OverlayClip,
        renderInOverlayDuringTransition: Boolean,
        containerColor: Color,
    ): Modifier = this then NavSharedElementModifierElement(
        explicitScopeImpl = this@NavSharedTransitionScopeImpl,
        sharedKey = sharedContentState.key,
        explicitUserState = sharedContentState,
        explicitNavScope = null,
        isBounds = true,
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

    override fun Modifier.renderInSharedTransitionScopeOverlay(
        zIndexInOverlay: Float,
        renderInOverlay: () -> Boolean,
    ): Modifier = this then NavOverlayRenderElement(
        explicitScopeImpl = this@NavSharedTransitionScopeImpl,
        zIndexInOverlay = zIndexInOverlay,
        renderInOverlay = renderInOverlay,
    )

    override fun Modifier.skipToLookaheadSize(
        enabled: () -> Boolean,
    ): Modifier = this then NavSkipToLookaheadElement(
        explicitScopeImpl = this@NavSharedTransitionScopeImpl,
        enabled = enabled,
    )

    internal fun registerSharedNode(node: NavSharedElementNode) {
        val key = node.sharedKey
        val entryKey = node.entryContentKey
        if (entryKey != null) {
            reclaimRetainedSnapshot(key, entryKey, node)
        }
        val bucket = nodesByKey.getOrPut(key) { ArrayList(2) }
        if (node !in bucket) {
            bucket.add(node)
        }
        registrationVersion.intValue++
        syncMatchStatesForKey(key)
        invalidateBucketDraws(bucket)
        invalidateBucketMeasurements(key)
        invalidateOverlayDraw()
    }

    internal fun unregisterSharedNode(
        node: NavSharedElementNode,
        allowRetention: Boolean = true,
    ) {
        val key = node.sharedKey
        val entryKey = node.entryContentKey
        node.userState.matchFoundState = false
        val bucket = nodesByKey[key]
        bucket?.remove(node)
        if (bucket != null && bucket.isEmpty()) {
            nodesByKey.remove(key)
        }

        // If the owning entry is still active on the back stack (depth-culled at d > opaqueDepth
        // or temporarily recycled), retain a lightweight bounds snapshot (and GraphicsLayer only if
        // one was already warm for a matched key) so delayed remounts or rapid multi-push sibling
        // navigations never lose their shared origin bounds. drawOverlay() short-circuits in O(1)
        // when matchedKeysCount == 0, and onEntryUnloaded() prunes snapshots on pop.
        if (allowRetention && entryKey != null && isEntryActiveOnStack(entryKey)) {
            val bounds = node.lastKnownBoundsInHost
            if (bounds != null && bounds.isFinite && !bounds.isEmpty) {
                val (detachedLayer, detachedSize) = node.detachLayerForRetention()
                storeRetainedSnapshot(
                    RetainedSharedSnapshot(
                        sharedKey = key,
                        entryContentKey = entryKey,
                        boundsInHost = bounds,
                        isBounds = node.isBounds,
                        enter = node.enter,
                        exit = node.exit,
                        boundsTransform = node.boundsTransform,
                        resizeMode = node.resizeMode,
                        renderOnlyWhenVisible = node.renderOnlyWhenVisible,
                        zIndexInOverlay = node.zIndexInOverlay,
                        clipInOverlayDuringTransition = node.clipInOverlayDuringTransition,
                        renderInOverlayDuringTransition = node.renderInOverlayDuringTransition,
                        containerColor = node.containerColor,
                        treeDepth = node.treeDepth,
                        layer = detachedLayer,
                        layerSize = detachedSize,
                        graphicsContext = node.graphicsContext,
                    ),
                )
            }
        }

        registrationVersion.intValue++
        if (nodesByKey[key] == null && retainedByKey[key] == null) {
            shapeMorphByKey.remove(key)
            boundaryActiveByKey.remove(key)
            recountMatchedKeys()
        } else {
            syncMatchStatesForKey(key)
            nodesByKey[key]?.let(::invalidateBucketDraws)
            invalidateBucketMeasurements(key)
        }
        invalidateOverlayDraw()
    }

    internal fun onNodeUpdated(node: NavSharedElementNode) {
        val key = node.sharedKey
        syncMatchStatesForKey(key)
        nodesByKey[key]?.let(::invalidateBucketDraws)
        invalidateBucketMeasurements(key)
        invalidateOverlayDraw()
    }

    internal fun onEntryUnloaded(entryContentKey: Any) {
        var changed = false
        val affectedKeys = ArrayList<Any>(4)
        val iter = retainedByKey.entries.iterator()
        while (iter.hasNext()) {
            val (key, list) = iter.next()
            var removedAny = false
            for (i in list.lastIndex downTo 0) {
                if (list[i].entryContentKey == entryContentKey) {
                    list.removeAt(i).release()
                    removedAny = true
                }
            }
            if (removedAny) {
                changed = true
                affectedKeys.add(key)
                if (list.isEmpty()) {
                    iter.remove()
                }
            }
        }
        if (changed) {
            registrationVersion.intValue++
            for (i in affectedKeys.indices) {
                val key = affectedKeys[i]
                if (nodesByKey[key] == null && retainedByKey[key] == null) {
                    shapeMorphByKey.remove(key)
                    boundaryActiveByKey.remove(key)
                } else {
                    syncMatchStatesForKey(key)
                    nodesByKey[key]?.let(::invalidateBucketDraws)
                }
            }
            recountMatchedKeys()
            invalidateOverlayDraw()
        }
    }

    internal fun onEntryRootPositioned(entryContentKey: Any) {
        var invalidatedAny = false
        for (bucket in nodesByKey.values) {
            for (i in bucket.indices) {
                val node = bucket[i]
                if (node.isAttached && node.entryContentKey == entryContentKey) {
                    node.resolveSettledBoundsInHost()
                    node.triggerDrawInvalidation()
                    invalidateBucketMeasurements(node.sharedKey)
                    invalidatedAny = true
                }
            }
        }
        if (invalidatedAny && isTransitionRunningState) {
            invalidateOverlayDraw()
        }
    }

    internal fun dispose() {
        for (list in retainedByKey.values) {
            for (i in list.indices) {
                list[i].release()
            }
        }
        retainedByKey.clear()
        shapeMorphByKey.clear()
        boundaryActiveByKey.clear()
    }

    internal fun registerOverlayRenderNode(node: NavOverlayRenderNode) {
        if (node !in overlayRenderNodes) {
            overlayRenderNodes.add(node)
            invalidateOverlayDraw()
        }
    }

    internal fun unregisterOverlayRenderNode(node: NavOverlayRenderNode) {
        if (overlayRenderNodes.remove(node)) {
            invalidateOverlayDraw()
        }
    }

    internal fun invalidateOverlayDraw() {
        if (!isDrawingOverlay) {
            overlayDrawNode?.triggerInvalidate()
        }
    }

    private fun isEntryActiveOnStack(entryContentKey: Any): Boolean = Snapshot.withoutReadObservation { indexByContentKey.containsKey(entryContentKey) }

    private fun storeRetainedSnapshot(snapshot: RetainedSharedSnapshot) {
        val list = retainedByKey.getOrPut(snapshot.sharedKey) { ArrayList(2) }
        for (i in list.lastIndex downTo 0) {
            if (list[i].entryContentKey == snapshot.entryContentKey) {
                list.removeAt(i).release()
            }
        }
        list.add(snapshot)
    }

    private fun reclaimRetainedSnapshot(key: Any, entryContentKey: Any, target: NavSharedElementNode) {
        val list = retainedByKey[key] ?: return
        for (i in list.lastIndex downTo 0) {
            if (list[i].entryContentKey == entryContentKey) {
                val retained = list.removeAt(i)
                if (target.lastKnownBoundsInHost == null) {
                    target.lastKnownBoundsInHost = retained.boundsInHost
                }
                val layer = retained.layer
                retained.layer = null
                if (layer != null && !layer.isReleased) {
                    if (retained.graphicsContext === target.graphicsContext) {
                        target.adoptRetainedLayer(layer, retained.layerSize)
                    } else {
                        retained.graphicsContext?.releaseGraphicsLayer(layer)
                    }
                }
            }
        }
        if (list.isEmpty()) {
            retainedByKey.remove(key)
        }
    }

    private fun hasDistinctEntriesForKey(key: Any): Boolean {
        var firstEntryKey: Any? = null
        val live = nodesByKey[key]
        if (live != null) {
            for (i in live.indices) {
                val candidate = live[i]
                if (!candidate.isAttached) continue
                val ek = candidate.entryContentKey ?: continue
                if (firstEntryKey == null) {
                    firstEntryKey = ek
                } else if (ek != firstEntryKey) {
                    return true
                }
            }
        }
        val retained = retainedByKey[key]
        if (retained != null) {
            for (i in retained.indices) {
                val snap = retained[i]
                if (!isEntryActiveOnStack(snap.entryContentKey)) continue
                if (snap.renderOnlyWhenVisible && isEntryMountedProvider(snap.entryContentKey)) continue
                if (firstEntryKey == null) {
                    firstEntryKey = snap.entryContentKey
                } else if (snap.entryContentKey != firstEntryKey) {
                    return true
                }
            }
        }
        return false
    }

    private fun syncMatchStatesForKey(key: Any) {
        val hasDistinctPair = hasDistinctEntriesForKey(key)
        val live = nodesByKey[key]
        if (live != null) {
            for (i in live.indices) {
                val candidate = live[i]
                if (candidate.userState.key == key && candidate.userState.matchFoundState != hasDistinctPair) {
                    candidate.userState.matchFoundState = hasDistinctPair
                }
            }
        }
        recountMatchedKeys()
    }

    private fun recountMatchedKeys() {
        var count = 0
        for (key in nodesByKey.keys) {
            if (hasDistinctEntriesForKey(key)) count++
        }
        for (key in retainedByKey.keys) {
            if (key !in nodesByKey && hasDistinctEntriesForKey(key)) count++
        }
        if (matchedKeysCount.intValue != count) {
            matchedKeysCount.intValue = count
        }
    }

    private fun invalidateBucketDraws(bucket: List<NavSharedElementNode>) {
        for (i in bucket.indices) {
            bucket[i].triggerDrawInvalidation()
        }
    }

    internal fun invalidateBucketMeasurements(key: Any) {
        val bucket = nodesByKey[key] ?: return
        for (i in bucket.indices) {
            bucket[i].triggerMeasurementInvalidation()
        }
    }

    internal fun isNodeActivelyTransitioning(
        node: NavSharedElementNode,
        observeContinuousProgress: Boolean,
    ): Boolean {
        val pair = resolvePairForKey(node.sharedKey, observeContinuousProgress) ?: return false
        return pair.lower === node || pair.upper === node
    }

    internal fun computeCurrentAnimatedBoundsForNode(node: NavSharedElementNode): Rect? {
        val pair = resolvePairForKey(node.sharedKey, observeContinuousProgress = true) ?: return null
        if (pair.lower !== node && pair.upper !== node) return null
        return pair.currentBounds
    }

    /**
     * Coarse boundary signal for a specific shared [key]: flips only on the exact frames when
     * `animatedTop` enters or leaves the key's active boundary `(-1 < d <= 0]`, never per frame.
     * Subscribing overlay-handed-off nodes to this prevents missed handoffs when
     * [isTransitionRunningState] remains continuously `true` across rapid push/pop/revival cycles.
     */
    internal fun isKeyCrossingBoundary(key: Any): Boolean {
        val state = boundaryActiveByKey.getOrPut(key) {
            derivedStateOf {
                if (!isTransitionRunningState) return@derivedStateOf false
                // Subscribe to structural membership changes and stack-index updates.
                registrationVersion.intValue
                val upperIdx = highestMatchedUpperIndexForKey(key)
                if (upperIdx == Int.MIN_VALUE) return@derivedStateOf false
                val d = presentation.animatedTop.value - upperIdx
                d > -1f && d <= 0f
            }
        }
        return state.value
    }

    private fun highestMatchedUpperIndexForKey(key: Any): Int {
        var upperIdx = Int.MIN_VALUE
        var upperEntryKey: Any? = null
        var distinctCount = 0

        fun consider(entryContentKey: Any?) {
            if (entryContentKey == null) return
            val idx = indexByContentKey[entryContentKey] ?: return
            if (idx > upperIdx) {
                if (upperEntryKey != null && upperEntryKey != entryContentKey) {
                    distinctCount = 2
                } else if (upperEntryKey == null) {
                    distinctCount = 1
                }
                upperIdx = idx
                upperEntryKey = entryContentKey
            } else if (entryContentKey != upperEntryKey) {
                distinctCount = 2
            }
        }

        val retained = retainedByKey[key]
        if (retained != null) {
            for (i in retained.indices) {
                val snap = retained[i]
                if (snap.renderOnlyWhenVisible && isEntryMountedProvider(snap.entryContentKey)) continue
                consider(snap.entryContentKey)
            }
        }
        val live = nodesByKey[key]
        if (live != null) {
            for (i in live.indices) {
                val node = live[i]
                if (!node.isAttached) continue
                consider(node.entryContentKey)
            }
        }
        return if (distinctCount >= 2) upperIdx else Int.MIN_VALUE
    }

    internal fun resolveMatchForNodeDraw(
        node: NavSharedElementNode,
        observeProgress: Boolean,
    ): ResolvedSharedPair? {
        val pair = resolvePairForKey(node.sharedKey, observeContinuousProgress = observeProgress) ?: return null
        return if (pair.lower === node || pair.upper === node) pair else null
    }

    /**
     * Picks the highest two stack-ordered entries hosting [key] (combining live nodes with
     * depth-culled retained snapshots) and computes their live interpolated bounds when a
     * transition across that boundary is currently running.
     */
    private fun resolvePairForKey(
        key: Any,
        observeContinuousProgress: Boolean,
    ): ResolvedSharedPair? {
        if (!isTransitionRunningState) return null
        val liveBucket = nodesByKey[key]
        val retainedBucket = retainedByKey[key]
        if (liveBucket == null && retainedBucket == null) return null

        var upperEndpoint: SharedEndpoint? = null
        var upperIdx = Int.MIN_VALUE
        var lowerEndpoint: SharedEndpoint? = null
        var lowerIdx = Int.MIN_VALUE

        fun consider(candidate: SharedEndpoint, preferOnTie: Boolean) {
            val contentKey = candidate.entryContentKey ?: return
            val idx = Snapshot.withoutReadObservation { indexByContentKey[contentKey] } ?: return
            if (idx > upperIdx) {
                if (upperEndpoint != null && upperEndpoint?.entryContentKey != contentKey) {
                    lowerEndpoint = upperEndpoint
                    lowerIdx = upperIdx
                }
                upperEndpoint = candidate
                upperIdx = idx
            } else if (idx == upperIdx) {
                if (upperEndpoint?.entryContentKey == contentKey && preferOnTie) {
                    upperEndpoint = candidate
                }
            } else if (idx > lowerIdx && contentKey != upperEndpoint?.entryContentKey) {
                lowerEndpoint = candidate
                lowerIdx = idx
            } else if (idx == lowerIdx && lowerEndpoint?.entryContentKey == contentKey && preferOnTie) {
                lowerEndpoint = candidate
            }
        }

        // Consider retained snapshots first so live attached nodes always take precedence for the
        // same entryContentKey.
        if (retainedBucket != null) {
            for (i in retainedBucket.indices) {
                val snap = retainedBucket[i]
                // If the owning entry IS mounted and positioned on screen, a missing live node
                // means the item was genuinely scrolled offscreen/recycled inside a LazyColumn.
                if (snap.renderOnlyWhenVisible && isEntryMountedProvider(snap.entryContentKey)) {
                    continue
                }
                consider(snap, preferOnTie = false)
            }
        }
        if (liveBucket != null) {
            for (i in liveBucket.indices) {
                val node = liveBucket[i]
                if (!node.isAttached) continue
                consider(node, preferOnTie = true)
            }
        }

        val lower = lowerEndpoint ?: return null
        val upper = upperEndpoint ?: return null
        val top = if (observeContinuousProgress) {
            presentation.animatedTop.value
        } else {
            Snapshot.withoutReadObservation { presentation.animatedTop.value }
        }

        val upperRelativeDepth = top - upperIdx
        // Only match while the upper entry is actively crossing its front boundary (-1 < d <= 0).
        if (upperRelativeDepth <= -1f || upperRelativeDepth > 0f) return null

        if (lower is NavSharedElementNode && lower.renderOnlyWhenVisible && !lower.isVisibleInEntryViewport()) {
            return null
        }
        if (upper is NavSharedElementNode && upper.renderOnlyWhenVisible && !upper.isVisibleInEntryViewport()) {
            return null
        }

        val lowerBounds = resolveEndpointBounds(lower) ?: return null
        val upperBounds = resolveEndpointBounds(upper) ?: return null

        val progress = (1f + upperRelativeDepth).coerceIn(0f, 1f)
        val currentBounds = upper.boundsTransform.transform(lowerBounds, upperBounds, progress)
        if (!currentBounds.isFinite || currentBounds.isEmpty) return null

        return ResolvedSharedPair(
            lower = lower,
            upper = upper,
            lowerBounds = lowerBounds,
            upperBounds = upperBounds,
            currentBounds = currentBounds,
            progress = progress,
        )
    }

    private fun resolveEndpointBounds(endpoint: SharedEndpoint): Rect? = when (endpoint) {
        is NavSharedElementNode -> endpoint.resolveSettledBoundsInHost()
        is RetainedSharedSnapshot -> endpoint.boundsInHost
        else -> null
    }

    internal fun drawOverlay(drawScope: ContentDrawScope) {
        isDrawingOverlay = true
        try {
            drawScope.drawContent()
            if (!isTransitionRunningState) return
            if (matchedKeysCount.intValue == 0 && overlayRenderNodes.isEmpty()) return

            // Subscribe overlay drawing to per-frame animatedTop changes while running.
            presentation.animatedTop.value

            drawItemsScratch.clear()
            var orderCounter = 0

            fun appendPairForKey(key: Any) {
                val pair = resolvePairForKey(key, observeContinuousProgress = true) ?: return
                if (!pair.lower.renderInOverlayDuringTransition && !pair.upper.renderInOverlayDuringTransition) {
                    return
                }
                val zIndex = maxOf(pair.lower.zIndexInOverlay, pair.upper.zIndexInOverlay)
                val depth = maxOf(pair.lower.treeDepth, pair.upper.treeDepth)
                drawItemsScratch.add(
                    SharedPairDrawItem(
                        pair = pair,
                        zIndex = zIndex,
                        treeDepth = depth,
                        orderIndex = orderCounter++,
                    ),
                )
            }

            for (key in nodesByKey.keys) {
                appendPairForKey(key)
            }
            for (key in retainedByKey.keys) {
                if (key !in nodesByKey) {
                    appendPairForKey(key)
                }
            }

            for (i in overlayRenderNodes.indices) {
                val chrome = overlayRenderNodes[i]
                if (!chrome.isAttached || !chrome.activeInOverlayThisFrame) continue
                val chromeLayer = chrome.recordedLayer
                if (chromeLayer == null || chromeLayer.isReleased) continue
                drawItemsScratch.add(
                    ElevatedChromeDrawItem(
                        node = chrome,
                        zIndex = chrome.zIndexInOverlay,
                        orderIndex = orderCounter++,
                    ),
                )
            }

            if (drawItemsScratch.isEmpty()) return

            // Insertion sort (typically 1..8 items, zero iterator/comparator allocations):
            // lower zIndex first; on equal zIndex, shallower treeDepth (ancestors) first so parent
            // sharedBounds populate clipPathInOverlay before nested children read ParentClip.
            for (i in 1 until drawItemsScratch.size) {
                val item = drawItemsScratch[i]
                var j = i - 1
                while (j >= 0 && compareDrawItems(drawItemsScratch[j], item) > 0) {
                    drawItemsScratch[j + 1] = drawItemsScratch[j]
                    j--
                }
                drawItemsScratch[j + 1] = item
            }

            for (i in drawItemsScratch.indices) {
                when (val item = drawItemsScratch[i]) {
                    is SharedPairDrawItem -> drawScope.drawSharedPair(item.pair)
                    is ElevatedChromeDrawItem -> drawScope.drawElevatedChrome(item.node)
                }
            }
        } finally {
            isDrawingOverlay = false
        }
    }

    private fun compareDrawItems(a: OverlayDrawItem, b: OverlayDrawItem): Int {
        val zCmp = a.zIndex.compareTo(b.zIndex)
        if (zCmp != 0) return zCmp
        val depthCmp = a.treeDepth.compareTo(b.treeDepth)
        if (depthCmp != 0) return depthCmp
        return a.orderIndex.compareTo(b.orderIndex)
    }

    private fun DrawScope.drawSharedPair(pair: ResolvedSharedPair) {
        val lower = pair.lower
        val upper = pair.upper

        val parentClipPath = upper.parentOverlayClipPath ?: lower.parentOverlayClipPath
        val ownClipPath = resolveOwnOverlayClipPath(pair)
        val effectiveClipForChildren = ownClipPath ?: parentClipPath
        lower.publishOverlayClipPath(effectiveClipForChildren)
        upper.publishOverlayClipPath(effectiveClipForChildren)

        withOptionalClips(parentClipPath, ownClipPath) {
            drawSharedPairBody(pair, ownClipPath, parentClipPath)
        }
    }

    private fun DrawScope.drawSharedPairBody(
        pair: ResolvedSharedPair,
        ownClipPath: Path?,
        parentClipPath: Path?,
    ) {
        val lower = pair.lower
        val upper = pair.upper
        val bounds = pair.currentBounds
        val progress = pair.progress
        run {
            val isSharedBounds = lower.isBounds || upper.isBounds
            if (!isSharedBounds) {
                // Hero sharedElement: render a single continuous layer at full opacity (preferring
                // the upper/higher-resolution endpoint, falling back to the lower endpoint before
                // the upper layer has recorded its first frame) — never double-layer crossfade.
                val lowerLayer = lower.activeLayer
                val upperLayer = upper.activeLayer
                val lowerReady = lower.renderInOverlayDuringTransition &&
                    lowerLayer != null &&
                    !lowerLayer.isReleased &&
                    lower.activeLayerSize.width > 0f &&
                    lower.activeLayerSize.height > 0f
                val upperReady = upper.renderInOverlayDuringTransition &&
                    upperLayer != null &&
                    !upperLayer.isReleased &&
                    upper.activeLayerSize.width > 0f &&
                    upper.activeLayerSize.height > 0f

                when {
                    upperReady -> {
                        drawLayerFitted(
                            layer = upperLayer,
                            layerSize = upper.activeLayerSize,
                            targetBounds = bounds,
                            alpha = 1f,
                            resizeMode = upper.resizeMode,
                            alreadyClippedToBounds = ownClipPath != null,
                        )
                    }

                    lowerReady -> {
                        drawLayerFitted(
                            layer = lowerLayer,
                            layerSize = lower.activeLayerSize,
                            targetBounds = bounds,
                            alpha = 1f,
                            resizeMode = lower.resizeMode,
                            alreadyClippedToBounds = ownClipPath != null,
                        )
                    }
                }
            } else {
                // SharedBounds: optional interpolated container surface color + exit/enter blend
                // with ResizeMode fitting.
                val bgColor = resolveContainerColor(lower.containerColor, upper.containerColor, progress)
                if (bgColor.isSpecified && bgColor.alpha > 0f) {
                    drawRect(
                        color = bgColor,
                        topLeft = bounds.topLeft,
                        size = bounds.size,
                    )
                }

                val exitAlpha = upper.exit.alphaAt(progress)
                val enterAlpha = upper.enter.alphaAt(progress)
                val upperLayer = upper.activeLayer
                val upperReady = upper.renderInOverlayDuringTransition &&
                    upperLayer != null &&
                    !upperLayer.isReleased &&
                    upper.activeLayerSize.width > 0f &&
                    upper.activeLayerSize.height > 0f
                val effectiveExitAlpha = if (!upperReady && enterAlpha > 0.001f) 1f else exitAlpha
                val lowerLayer = lower.activeLayer
                if (lower.renderInOverlayDuringTransition &&
                    effectiveExitAlpha > 0.001f &&
                    lowerLayer != null &&
                    !lowerLayer.isReleased &&
                    lower.activeLayerSize.width > 0f &&
                    lower.activeLayerSize.height > 0f
                ) {
                    drawLayerFitted(
                        layer = lowerLayer,
                        layerSize = lower.activeLayerSize,
                        targetBounds = bounds,
                        alpha = effectiveExitAlpha,
                        resizeMode = lower.resizeMode,
                        alreadyClippedToBounds = ownClipPath != null ||
                            (lower.resizeMode == NavSharedTransitionScope.ResizeMode.RemeasureToBounds && parentClipPath != null),
                    )
                }

                if (upperReady && enterAlpha > 0.001f) {
                    drawLayerFitted(
                        layer = upperLayer,
                        layerSize = upper.activeLayerSize,
                        targetBounds = bounds,
                        alpha = enterAlpha,
                        resizeMode = upper.resizeMode,
                        alreadyClippedToBounds = ownClipPath != null ||
                            (upper.resizeMode == NavSharedTransitionScope.ResizeMode.RemeasureToBounds && parentClipPath != null),
                    )
                }
            }
        }
    }

    private fun resolveContainerColor(lowerColor: Color, upperColor: Color, progress: Float): Color = when {
        lowerColor.isSpecified && upperColor.isSpecified -> lerp(lowerColor, upperColor, progress)
        upperColor.isSpecified -> upperColor
        lowerColor.isSpecified -> lowerColor
        else -> Color.Unspecified
    }

    private fun DrawScope.resolveOwnOverlayClipPath(pair: ResolvedSharedPair): Path? {
        val lower = pair.lower
        val upper = pair.upper
        val lowerClip = lower.clipInOverlayDuringTransition
        val upperClip = upper.clipInOverlayDuringTransition
        val bounds = pair.currentBounds

        if (lowerClip === ParentOverlayClip && upperClip === ParentOverlayClip) {
            return null
        }

        val lowerShape = (lowerClip as? ShapeOverlayClip)?.shape
        val upperShape = (upperClip as? ShapeOverlayClip)?.shape
        if (lowerShape != null || upperShape != null) {
            val morpher = shapeMorphByKey.getOrPut(upper.sharedKey) { NavShapeMorph() }
            return morpher.morphClipPath(
                lowerShape = lowerShape ?: RectangleShape,
                lowerSize = pair.lowerBounds.size,
                upperShape = upperShape ?: RectangleShape,
                upperSize = pair.upperBounds.size,
                currentBounds = bounds,
                progress = pair.progress,
                layoutDirection = layoutDirection,
                density = this,
            )
        }

        val upperState = upper.userStateOrNull
        if (upperState != null) {
            upperClip.getClipPath(upperState, bounds, layoutDirection, this)?.let { return it }
        }
        val lowerState = lower.userStateOrNull
        if (lowerState != null) {
            lowerClip.getClipPath(lowerState, bounds, layoutDirection, this)?.let { return it }
        }
        return null
    }

    private fun DrawScope.drawLayerFitted(
        layer: GraphicsLayer,
        layerSize: Size,
        targetBounds: Rect,
        alpha: Float,
        resizeMode: NavSharedTransitionScope.ResizeMode?,
        alreadyClippedToBounds: Boolean,
    ) {
        if (layerSize.width <= 0f || layerSize.height <= 0f || targetBounds.width <= 0f || targetBounds.height <= 0f) {
            return
        }
        // Do NOT reset `layer.alpha` in a finally block after `drawLayer(layer)`: on Android HWUI,
        // `drawLayer` records a RenderNode reference into the DisplayList, so mutating `layer.alpha`
        // back to 1f before RenderThread runs would defeat cross-fading and force alpha=1f.
        // In-place drawing resets `layer.alpha = 1f` when the transition settles.
        layer.alpha = alpha
        if (resizeMode is ScaleToBoundsMode) {
            val scaleFactor = resizeMode.contentScale.computeScaleFactor(layerSize, targetBounds.size)
            val sx = if (scaleFactor.scaleX.isFinite() && scaleFactor.scaleX > 0f) scaleFactor.scaleX else 1f
            val sy = if (scaleFactor.scaleY.isFinite() && scaleFactor.scaleY > 0f) scaleFactor.scaleY else 1f
            val scaledIntSize = IntSize(
                width = (layerSize.width * sx).roundToInt().coerceAtLeast(0),
                height = (layerSize.height * sy).roundToInt().coerceAtLeast(0),
            )
            val dstIntSize = IntSize(
                width = targetBounds.width.roundToInt().coerceAtLeast(0),
                height = targetBounds.height.roundToInt().coerceAtLeast(0),
            )
            val alignOffset = resizeMode.alignment.align(scaledIntSize, dstIntSize, layoutDirection)
            val needsClip = !alreadyClippedToBounds &&
                (scaledIntSize.width > dstIntSize.width + 1 || scaledIntSize.height > dstIntSize.height + 1)
            if (needsClip) {
                clipRect(
                    left = targetBounds.left,
                    top = targetBounds.top,
                    right = targetBounds.right,
                    bottom = targetBounds.bottom,
                ) {
                    withTransform({
                        translate(targetBounds.left + alignOffset.x, targetBounds.top + alignOffset.y)
                        scale(sx, sy, Offset.Zero)
                    }) {
                        drawLayer(layer)
                    }
                }
            } else {
                withTransform({
                    translate(targetBounds.left + alignOffset.x, targetBounds.top + alignOffset.y)
                    scale(sx, sy, Offset.Zero)
                }) {
                    drawLayer(layer)
                }
            }
        } else if (resizeMode == NavSharedTransitionScope.ResizeMode.RemeasureToBounds) {
            // Child was remeasured to animated bounds; draw 1:1 without font stretching.
            val needsClip = !alreadyClippedToBounds &&
                (layerSize.width > targetBounds.width + 1f || layerSize.height > targetBounds.height + 1f)
            if (needsClip) {
                clipRect(
                    left = targetBounds.left,
                    top = targetBounds.top,
                    right = targetBounds.right,
                    bottom = targetBounds.bottom,
                ) {
                    withTransform({
                        translate(targetBounds.left, targetBounds.top)
                    }) {
                        drawLayer(layer)
                    }
                }
            } else {
                withTransform({
                    translate(targetBounds.left, targetBounds.top)
                }) {
                    drawLayer(layer)
                }
            }
        } else {
            val sx = targetBounds.width / layerSize.width
            val sy = targetBounds.height / layerSize.height
            withTransform({
                translate(targetBounds.left, targetBounds.top)
                scale(sx, sy, Offset.Zero)
            }) {
                drawLayer(layer)
            }
        }
    }

    private fun DrawScope.drawElevatedChrome(node: NavOverlayRenderNode) {
        val layer = node.recordedLayer ?: return
        if (layer.isReleased) return
        val offset = node.resolveLiveOffsetInHost() ?: return
        val entryScope = node.resolvedEntryScope
        val entryAlpha = if (entryScope != null) {
            val d = entryScope.relativeDepth
            if (d < 0f) ((1f + d - 0.32f) / 0.68f).coerceIn(0f, 1f) else 1f
        } else {
            1f
        }
        if (entryAlpha <= 0.001f) return
        layer.alpha = entryAlpha
        withTransform({
            translate(offset.x, offset.y)
        }) {
            drawLayer(layer)
        }
    }

    private inline fun DrawScope.withOptionalClips(
        firstClip: Path?,
        secondClip: Path?,
        block: DrawScope.() -> Unit,
    ) {
        if (firstClip != null && secondClip != null && firstClip !== secondClip) {
            clipPath(firstClip) {
                clipPath(secondClip) {
                    block()
                }
            }
        } else {
            val single = secondClip ?: firstClip
            if (single != null) {
                clipPath(single) {
                    block()
                }
            } else {
                block()
            }
        }
    }
}

internal data class NavSharedOverlayElement(
    val scopeImpl: NavSharedTransitionScopeImpl,
) : ModifierNodeElement<NavSharedOverlayDrawNode>() {
    override fun create(): NavSharedOverlayDrawNode = NavSharedOverlayDrawNode(scopeImpl)

    override fun update(node: NavSharedOverlayDrawNode) {
        if (node.scopeImpl !== scopeImpl) {
            if (node.scopeImpl.overlayDrawNode === node) {
                node.scopeImpl.overlayDrawNode = null
            }
            node.scopeImpl = scopeImpl
            scopeImpl.overlayDrawNode = node
        }
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "navSharedOverlay"
    }
}

internal class NavSharedOverlayDrawNode(
    var scopeImpl: NavSharedTransitionScopeImpl,
) : Modifier.Node(),
    DrawModifierNode {

    override fun onAttach() {
        scopeImpl.overlayDrawNode = this
    }

    override fun onDetach() {
        if (scopeImpl.overlayDrawNode === this) {
            scopeImpl.overlayDrawNode = null
        }
    }

    fun triggerInvalidate() {
        if (isAttached) invalidateDraw()
    }

    override fun ContentDrawScope.draw() {
        scopeImpl.drawOverlay(this)
    }
}
