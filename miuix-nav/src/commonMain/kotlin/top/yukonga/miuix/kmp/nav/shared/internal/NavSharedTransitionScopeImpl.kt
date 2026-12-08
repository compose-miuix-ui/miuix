// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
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

internal class ResolvedSharedPair(
    val lower: NavSharedElementNode,
    val upper: NavSharedElementNode,
    val lowerBounds: Rect,
    val upperBounds: Rect,
    val currentBounds: Rect,
    val progress: Float,
) {
    fun inPlaceAlphaFor(node: NavSharedElementNode): Float {
        if (!upper.isBounds && !lower.isBounds) {
            return if (node === upper) 1f else 0f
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
) : NavSharedTransitionScope,
    LookaheadScope by lookaheadScope {

    private val nodesByKey = LinkedHashMap<Any, MutableList<NavSharedElementNode>>()
    private val overlayRenderNodes = ArrayList<NavOverlayRenderNode>()
    private val shapeMorphByKey = HashMap<Any, NavShapeMorph>()
    private val matchedKeysCount = mutableIntStateOf(0)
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
        scopeImpl = this@NavSharedTransitionScopeImpl,
        userState = sharedContentState,
        explicitNavScope = navTransitionScope,
        isBounds = false,
        enter = NavSharedEnterTransition.None,
        exit = NavSharedExitTransition.None,
        boundsTransform = boundsTransform,
        resizeMode = NavSharedDefaults.ScaleToBounds,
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
        scopeImpl = this@NavSharedTransitionScopeImpl,
        userState = sharedContentState,
        explicitNavScope = null,
        isBounds = false,
        enter = NavSharedEnterTransition.None,
        exit = NavSharedExitTransition.None,
        boundsTransform = boundsTransform,
        resizeMode = NavSharedDefaults.ScaleToBounds,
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
        scopeImpl = this@NavSharedTransitionScopeImpl,
        userState = sharedContentState,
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
        scopeImpl = this@NavSharedTransitionScopeImpl,
        userState = sharedContentState,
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
        scopeImpl = this@NavSharedTransitionScopeImpl,
        zIndexInOverlay = zIndexInOverlay,
        renderInOverlay = renderInOverlay,
    )

    override fun Modifier.skipToLookaheadSize(
        enabled: () -> Boolean,
    ): Modifier = this then NavSkipToLookaheadElement(
        scopeImpl = this@NavSharedTransitionScopeImpl,
        enabled = enabled,
    )

    internal fun registerSharedNode(node: NavSharedElementNode) {
        val key = node.sharedKey
        val bucket = nodesByKey.getOrPut(key) { ArrayList(2) }
        if (node !in bucket) {
            bucket.add(node)
        }
        syncMatchStatesForKey(key, bucket)
        invalidateBucketDraws(bucket)
        invalidateOverlayDraw()
    }

    internal fun unregisterSharedNode(node: NavSharedElementNode) {
        val key = node.sharedKey
        node.userState.matchFoundState = false
        val bucket = nodesByKey[key] ?: return
        bucket.remove(node)
        if (bucket.isEmpty()) {
            nodesByKey.remove(key)
            shapeMorphByKey.remove(key)
            recountMatchedKeys()
        } else {
            syncMatchStatesForKey(key, bucket)
            invalidateBucketDraws(bucket)
        }
        invalidateOverlayDraw()
    }

    internal fun onNodeUpdated(node: NavSharedElementNode) {
        val key = node.sharedKey
        val bucket = nodesByKey[key] ?: return
        syncMatchStatesForKey(key, bucket)
        invalidateBucketDraws(bucket)
        invalidateOverlayDraw()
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

    private fun syncMatchStatesForKey(key: Any, bucket: List<NavSharedElementNode>) {
        var firstEntryKey: Any? = null
        var hasDistinctPair = false
        for (i in bucket.indices) {
            val candidate = bucket[i]
            if (!candidate.isAttached) continue
            val ek = candidate.entryContentKey ?: continue
            if (firstEntryKey == null) {
                firstEntryKey = ek
            } else if (ek != firstEntryKey) {
                hasDistinctPair = true
                break
            }
        }
        for (i in bucket.indices) {
            val candidate = bucket[i]
            if (candidate.userState.key == key && candidate.userState.matchFoundState != hasDistinctPair) {
                candidate.userState.matchFoundState = hasDistinctPair
            }
        }
        recountMatchedKeys()
    }

    private fun recountMatchedKeys() {
        var count = 0
        for (bucket in nodesByKey.values) {
            var firstEntryKey: Any? = null
            for (i in bucket.indices) {
                val candidate = bucket[i]
                if (!candidate.isAttached) continue
                val ek = candidate.entryContentKey ?: continue
                if (firstEntryKey == null) {
                    firstEntryKey = ek
                } else if (ek != firstEntryKey) {
                    count++
                    break
                }
            }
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

    internal fun resolveMatchForNodeDraw(
        node: NavSharedElementNode,
        observeProgress: Boolean,
    ): ResolvedSharedPair? {
        val pair = resolvePairForKey(node.sharedKey, observeContinuousProgress = observeProgress) ?: return null
        return if (pair.lower === node || pair.upper === node) pair else null
    }

    /**
     * Picks the highest two stack-ordered entries hosting [key] and computes their live interpolated
     * bounds when a transition across that boundary is currently running.
     */
    private fun resolvePairForKey(
        key: Any,
        observeContinuousProgress: Boolean,
    ): ResolvedSharedPair? {
        if (!isTransitionRunningState) return null
        val bucket = nodesByKey[key] ?: return null
        if (bucket.size < 2) return null

        var upperNode: NavSharedElementNode? = null
        var upperIdx = Int.MIN_VALUE
        var lowerNode: NavSharedElementNode? = null
        var lowerIdx = Int.MIN_VALUE

        for (i in bucket.indices) {
            val candidate = bucket[i]
            if (!candidate.isAttached) continue
            val contentKey = candidate.entryContentKey ?: continue
            val idx = Snapshot.withoutReadObservation { indexByContentKey[contentKey] } ?: continue
            if (idx > upperIdx) {
                if (upperNode != null && upperNode.entryContentKey != contentKey) {
                    lowerNode = upperNode
                    lowerIdx = upperIdx
                }
                upperNode = candidate
                upperIdx = idx
            } else if (idx == upperIdx) {
                if (upperNode?.entryContentKey == contentKey) {
                    // Prefer the latest attached node in the same entry.
                    upperNode = candidate
                }
            } else if (idx > lowerIdx && contentKey != upperNode?.entryContentKey) {
                lowerNode = candidate
                lowerIdx = idx
            } else if (idx == lowerIdx && lowerNode?.entryContentKey == contentKey) {
                lowerNode = candidate
            }
        }

        val lower = lowerNode ?: return null
        val upper = upperNode ?: return null
        val top = if (observeContinuousProgress) {
            presentation.animatedTop.value
        } else {
            Snapshot.withoutReadObservation { presentation.animatedTop.value }
        }

        val upperRelativeDepth = top - upperIdx
        // Only match while the upper entry is actively crossing its front boundary (-1 < d <= 0).
        if (upperRelativeDepth <= -1f || upperRelativeDepth > 0f) return null

        if (lower.renderOnlyWhenVisible && !lower.isVisibleInEntryViewport()) return null
        if (upper.renderOnlyWhenVisible && !upper.isVisibleInEntryViewport()) return null

        val lowerBounds = lower.resolveSettledBoundsInHost() ?: return null
        val upperBounds = upper.resolveSettledBoundsInHost() ?: return null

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

    internal fun drawOverlay(drawScope: ContentDrawScope) {
        isDrawingOverlay = true
        try {
            drawScope.drawContent()
            if (!isTransitionRunningState) return

            // Subscribe overlay drawing to per-frame animatedTop changes while running.
            presentation.animatedTop.value

            drawItemsScratch.clear()
            var orderCounter = 0

            for ((key, _) in nodesByKey) {
                val pair = resolvePairForKey(key, observeContinuousProgress = true) ?: continue
                if (!pair.lower.renderInOverlayDuringTransition && !pair.upper.renderInOverlayDuringTransition) {
                    continue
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

            for (i in overlayRenderNodes.indices) {
                val chrome = overlayRenderNodes[i]
                if (!chrome.isAttached || !chrome.activeInOverlayThisFrame) continue
                if (chrome.recordedLayer == null || chrome.recordedLayer?.isReleased == true) continue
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
        val bounds = pair.currentBounds
        val progress = pair.progress

        val parentClipPath = upper.parentSharedNode?.currentOverlayClipPath
            ?: lower.parentSharedNode?.currentOverlayClipPath
        val ownClipPath = resolveOwnOverlayClipPath(pair)
        val effectiveClipForChildren = ownClipPath ?: parentClipPath
        lower.currentOverlayClipPath = effectiveClipForChildren
        upper.currentOverlayClipPath = effectiveClipForChildren
        lower.userState.activeOverlayClipPath = effectiveClipForChildren
        upper.userState.activeOverlayClipPath = effectiveClipForChildren

        withOptionalClips(parentClipPath, ownClipPath) {
            val isSharedBounds = lower.isBounds || upper.isBounds
            if (!isSharedBounds) {
                // Hero sharedElement: render a single crisp representation scaled to currentBounds.
                val primaryNode = choosePrimaryHeroNode(lower, upper)
                val layer = primaryNode?.recordedLayer
                val layerSize = primaryNode?.recordedLayerSize ?: Size.Zero
                if (layer != null && !layer.isReleased && layerSize.width > 0f && layerSize.height > 0f) {
                    drawLayerFitted(
                        layer = layer,
                        layerSize = layerSize,
                        targetBounds = bounds,
                        alpha = 1f,
                        resizeMode = null,
                    )
                }
            } else {
                // SharedBounds (container transform / distinct content): optional interpolated
                // container surface color + exit/enter content blend with ResizeMode fitting.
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
                val lowerLayer = lower.recordedLayer
                if (lower.renderInOverlayDuringTransition &&
                    exitAlpha > 0.001f &&
                    lowerLayer != null &&
                    !lowerLayer.isReleased &&
                    lower.recordedLayerSize.width > 0f &&
                    lower.recordedLayerSize.height > 0f
                ) {
                    // Lower content always stays at its settled size, so fit via ScaleToBounds
                    // (or FillBounds if upper chose RemeasureToBounds).
                    val lowerResize = upper.resizeMode as? ScaleToBoundsMode ?: NavSharedDefaults.ScaleToBounds
                    drawLayerFitted(
                        layer = lowerLayer,
                        layerSize = lower.recordedLayerSize,
                        targetBounds = bounds,
                        alpha = exitAlpha,
                        resizeMode = lowerResize,
                    )
                }

                val upperLayer = upper.recordedLayer
                if (upper.renderInOverlayDuringTransition &&
                    enterAlpha > 0.001f &&
                    upperLayer != null &&
                    !upperLayer.isReleased &&
                    upper.recordedLayerSize.width > 0f &&
                    upper.recordedLayerSize.height > 0f
                ) {
                    drawLayerFitted(
                        layer = upperLayer,
                        layerSize = upper.recordedLayerSize,
                        targetBounds = bounds,
                        alpha = enterAlpha,
                        resizeMode = upper.resizeMode,
                    )
                }
            }
        }
    }

    private fun choosePrimaryHeroNode(
        lower: NavSharedElementNode,
        upper: NavSharedElementNode,
    ): NavSharedElementNode? {
        val upperReady = upper.renderInOverlayDuringTransition &&
            upper.recordedLayer != null &&
            upper.recordedLayer?.isReleased == false &&
            upper.recordedLayerSize.width > 0f &&
            upper.recordedLayerSize.height > 0f
        val lowerReady = lower.renderInOverlayDuringTransition &&
            lower.recordedLayer != null &&
            lower.recordedLayer?.isReleased == false &&
            lower.recordedLayerSize.width > 0f &&
            lower.recordedLayerSize.height > 0f
        return when {
            upperReady && lowerReady -> {
                val upperArea = upper.recordedLayerSize.width * upper.recordedLayerSize.height
                val lowerArea = lower.recordedLayerSize.width * lower.recordedLayerSize.height
                if (upperArea >= lowerArea) upper else lower
            }

            upperReady -> upper

            lowerReady -> lower

            else -> null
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

        return upperClip.getClipPath(upper.userState, bounds, layoutDirection, this)
            ?: lowerClip.getClipPath(lower.userState, bounds, layoutDirection, this)
    }

    private fun DrawScope.drawLayerFitted(
        layer: GraphicsLayer,
        layerSize: Size,
        targetBounds: Rect,
        alpha: Float,
        resizeMode: NavSharedTransitionScope.ResizeMode?,
    ) {
        if (layerSize.width <= 0f || layerSize.height <= 0f || targetBounds.width <= 0f || targetBounds.height <= 0f) {
            return
        }
        val prevAlpha = layer.alpha
        layer.alpha = alpha
        try {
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
                withTransform({
                    translate(targetBounds.left + alignOffset.x, targetBounds.top + alignOffset.y)
                    scale(sx, sy, Offset.Zero)
                }) {
                    drawLayer(layer)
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
        } finally {
            layer.alpha = prevAlpha
        }
    }

    private fun DrawScope.drawElevatedChrome(node: NavOverlayRenderNode) {
        val layer = node.recordedLayer ?: return
        if (layer.isReleased) return
        val offset = node.resolveLiveOffsetInHost() ?: return
        val entryScope = node.resolvedEntryScope
        // Fade elevated chrome along with an outgoing/entering entry when its entry fades, or draw
        // at full opacity when it belongs to a covered/top screen.
        val entryAlpha = if (entryScope != null) {
            val d = entryScope.relativeDepth
            if (d < 0f) (1f + d).coerceIn(0f, 1f) else 1f
        } else {
            1f
        }
        if (entryAlpha <= 0.001f) return
        val prevAlpha = layer.alpha
        layer.alpha = entryAlpha
        try {
            withTransform({
                translate(offset.x, offset.y)
            }) {
                drawLayer(layer)
            }
        } finally {
            layer.alpha = prevAlpha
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
