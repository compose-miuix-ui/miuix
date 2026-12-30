// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(InternalGraphicsResourceApi::class)

package top.yukonga.miuix.kmp.squircle

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.invalidatePlacement
import androidx.compose.ui.node.updateLayerBlock
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.material.LocalRuntimeShaderCache
import top.yukonga.miuix.kmp.material.RuntimeShader
import top.yukonga.miuix.kmp.material.RuntimeShaderCache
import top.yukonga.miuix.kmp.material.asBrush
import top.yukonga.miuix.kmp.material.forGraphicsResources
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.material.internal.SquircleCorner
import top.yukonga.miuix.kmp.material.internal.SquircleGeometry
import top.yukonga.miuix.kmp.material.internal.awaitGraphicsResourceRefresh
import top.yukonga.miuix.kmp.material.internal.graphicsResourceGeneration
import top.yukonga.miuix.kmp.material.internal.graphicsResourceLifecycle
import top.yukonga.miuix.kmp.material.internal.observeGraphicsResourceResets
import top.yukonga.miuix.kmp.material.isOffscreenLayerCached
import top.yukonga.miuix.kmp.material.prefersAnalyticPathRendering
import kotlin.math.ceil
import kotlin.math.floor

/**
 * Squircle solid background — fill-only, descendants are NOT clipped.
 *
 * Falls back to `Modifier.background(color, RoundedCornerShape(cornerRadius))`
 * when runtime shaders are unavailable (Android < API 33).
 *
 * @param color The fill [Color] of the squircle background.
 * @param cornerRadius The radius applied uniformly to all four corners.
 * @param extension The corner size multiplier. Use 1 for circular arcs and larger values for
 *   continuous corners. Clamped to [SquircleDefaults.ExtensionMin]..[SquircleDefaults.ExtensionMax].
 */
@Composable
@ReadOnlyComposable
fun Modifier.squircleBackground(
    color: Color,
    cornerRadius: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier = squircleBackground(color, cornerRadius, cornerRadius, cornerRadius, cornerRadius, extension)

/**
 * Per-corner variant of [squircleBackground]. Ordering matches [RoundedCornerShape].
 *
 * @param color The fill [Color] of the squircle background.
 * @param topStart The corner radius of the top-start corner (flipped by `LocalLayoutDirection`).
 * @param topEnd The corner radius of the top-end corner (flipped by `LocalLayoutDirection`).
 * @param bottomEnd The corner radius of the bottom-end corner (flipped by `LocalLayoutDirection`).
 * @param bottomStart The corner radius of the bottom-start corner (flipped by `LocalLayoutDirection`).
 * @param extension The corner-tile size as a multiple of each corner radius, clamped to
 *   [SquircleDefaults.ExtensionMin]..[SquircleDefaults.ExtensionMax].
 */
@Composable
@ReadOnlyComposable
fun Modifier.squircleBackground(
    color: Color,
    topStart: Dp,
    topEnd: Dp,
    bottomEnd: Dp,
    bottomStart: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier {
    if (!color.isSpecified || color.alpha <= 0f) return this
    val ts = sanitizePositiveDp(topStart)
    val te = sanitizePositiveDp(topEnd)
    val be = sanitizePositiveDp(bottomEnd)
    val bs = sanitizePositiveDp(bottomStart)
    if (ts.value == 0f && te.value == 0f && be.value == 0f && bs.value == 0f) {
        return this.background(color)
    }
    if (!isSquircleEnabled()) {
        return this.background(
            color = color,
            shape = RoundedCornerShape(ts, te, be, bs),
        )
    }
    return this then SquircleBackgroundElement(
        color = color,
        corners = SquircleCorners(ts, te, be, bs, sanitizeExtension(extension), layoutDirectionAware = true),
    )
}

/**
 * Clips the subtree to the squircle silhouette.
 *
 * Falls back to `Modifier.clip(RoundedCornerShape(cornerRadius))` when
 * runtime shaders are unavailable.
 *
 * @param cornerRadius The radius applied uniformly to all four corners.
 * @param extension The corner-tile size as a multiple of [cornerRadius], clamped to
 *   [SquircleDefaults.ExtensionMin]..[SquircleDefaults.ExtensionMax].
 */
@Composable
@ReadOnlyComposable
fun Modifier.squircleClip(
    cornerRadius: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier = squircleClip(cornerRadius, cornerRadius, cornerRadius, cornerRadius, extension)

/**
 * Per-corner variant of [squircleClip].
 *
 * @param topStart The corner radius of the top-start corner (flipped by `LocalLayoutDirection`).
 * @param topEnd The corner radius of the top-end corner (flipped by `LocalLayoutDirection`).
 * @param bottomEnd The corner radius of the bottom-end corner (flipped by `LocalLayoutDirection`).
 * @param bottomStart The corner radius of the bottom-start corner (flipped by `LocalLayoutDirection`).
 * @param extension The corner-tile size as a multiple of each corner radius, clamped to
 *   [SquircleDefaults.ExtensionMin]..[SquircleDefaults.ExtensionMax].
 */
@Composable
@ReadOnlyComposable
fun Modifier.squircleClip(
    topStart: Dp,
    topEnd: Dp,
    bottomEnd: Dp,
    bottomStart: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier = squircleSurface(Color.Unspecified, topStart, topEnd, bottomEnd, bottomStart, extension)

/**
 * Fill + clip behind a squircle silhouette — drop-in replacement for
 * `.clip(RoundedCornerShape(r)).background(color)` with a squircle outline.
 *
 * @param color The fill [Color] drawn behind the clipped content.
 * @param cornerRadius The radius applied uniformly to all four corners.
 * @param extension The corner-tile size as a multiple of [cornerRadius], clamped to
 *   [SquircleDefaults.ExtensionMin]..[SquircleDefaults.ExtensionMax].
 */
@Composable
@ReadOnlyComposable
fun Modifier.squircleSurface(
    color: Color,
    cornerRadius: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier = squircleSurface(color, cornerRadius, cornerRadius, cornerRadius, cornerRadius, extension)

/**
 * Per-corner variant of [squircleSurface].
 *
 * @param color The fill [Color] drawn behind the clipped content.
 * @param topStart The corner radius of the top-start corner (flipped by `LocalLayoutDirection`).
 * @param topEnd The corner radius of the top-end corner (flipped by `LocalLayoutDirection`).
 * @param bottomEnd The corner radius of the bottom-end corner (flipped by `LocalLayoutDirection`).
 * @param bottomStart The corner radius of the bottom-start corner (flipped by `LocalLayoutDirection`).
 * @param extension The corner-tile size as a multiple of each corner radius, clamped to
 *   [SquircleDefaults.ExtensionMin]..[SquircleDefaults.ExtensionMax].
 */
@Composable
@ReadOnlyComposable
fun Modifier.squircleSurface(
    color: Color,
    topStart: Dp,
    topEnd: Dp,
    bottomEnd: Dp,
    bottomStart: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier {
    val effectiveFillColor = color.takeIf { it.isSpecified && it.alpha > 0f }
    val ts = sanitizePositiveDp(topStart)
    val te = sanitizePositiveDp(topEnd)
    val be = sanitizePositiveDp(bottomEnd)
    val bs = sanitizePositiveDp(bottomStart)
    if (ts.value == 0f && te.value == 0f && be.value == 0f && bs.value == 0f) {
        return if (effectiveFillColor != null) this.background(effectiveFillColor) else this
    }
    if (!isSquircleEnabled()) {
        return this
            .clip(RoundedCornerShape(ts, te, be, bs))
            .then(if (effectiveFillColor != null) Modifier.background(effectiveFillColor) else Modifier)
    }
    return this.squircleShaderMask(
        fillColor = effectiveFillColor,
        corners = SquircleCorners(ts, te, be, bs, sanitizeExtension(extension), layoutDirectionAware = true),
    )
}

/**
 * Absolute-positioning variant of [squircleBackground]. Corner parameters are physical
 * (clockwise from top-left) and are NOT flipped by `LocalLayoutDirection` — mirrors
 * `AbsoluteRoundedCornerShape`. Reach for this when corners are anchored to physical sides
 * regardless of layout direction (e.g. transition reveals tied to a swipe edge).
 *
 * @param color The fill [Color] of the squircle background.
 * @param topLeft The physical top-left corner radius, never flipped by `LocalLayoutDirection`.
 * @param topRight The physical top-right corner radius, never flipped by `LocalLayoutDirection`.
 * @param bottomRight The physical bottom-right corner radius, never flipped by `LocalLayoutDirection`.
 * @param bottomLeft The physical bottom-left corner radius, never flipped by `LocalLayoutDirection`.
 * @param extension The corner-tile size as a multiple of each corner radius, clamped to
 *   [SquircleDefaults.ExtensionMin]..[SquircleDefaults.ExtensionMax].
 */
@Composable
@ReadOnlyComposable
fun Modifier.absoluteSquircleBackground(
    color: Color,
    topLeft: Dp,
    topRight: Dp,
    bottomRight: Dp,
    bottomLeft: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier {
    if (!color.isSpecified || color.alpha <= 0f) return this
    val tl = sanitizePositiveDp(topLeft)
    val tr = sanitizePositiveDp(topRight)
    val br = sanitizePositiveDp(bottomRight)
    val bl = sanitizePositiveDp(bottomLeft)
    if (tl.value == 0f && tr.value == 0f && br.value == 0f && bl.value == 0f) {
        return this.background(color)
    }
    if (!isSquircleEnabled()) {
        return this.background(
            color = color,
            shape = AbsoluteRoundedCornerShape(tl, tr, br, bl),
        )
    }
    return this then SquircleBackgroundElement(
        color = color,
        corners = SquircleCorners(tl, tr, br, bl, sanitizeExtension(extension), layoutDirectionAware = false),
    )
}

/**
 * Absolute-positioning variant of [squircleClip]. See [absoluteSquircleBackground] for semantics.
 *
 * @param topLeft The physical top-left corner radius, never flipped by `LocalLayoutDirection`.
 * @param topRight The physical top-right corner radius, never flipped by `LocalLayoutDirection`.
 * @param bottomRight The physical bottom-right corner radius, never flipped by `LocalLayoutDirection`.
 * @param bottomLeft The physical bottom-left corner radius, never flipped by `LocalLayoutDirection`.
 * @param extension The corner-tile size as a multiple of each corner radius, clamped to
 *   [SquircleDefaults.ExtensionMin]..[SquircleDefaults.ExtensionMax].
 */
@Composable
@ReadOnlyComposable
fun Modifier.absoluteSquircleClip(
    topLeft: Dp,
    topRight: Dp,
    bottomRight: Dp,
    bottomLeft: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier = absoluteSquircleSurface(Color.Unspecified, topLeft, topRight, bottomRight, bottomLeft, extension)

/**
 * Absolute-positioning variant of [squircleSurface]. See [absoluteSquircleBackground] for semantics.
 *
 * @param color The fill [Color] drawn behind the clipped content.
 * @param topLeft The physical top-left corner radius, never flipped by `LocalLayoutDirection`.
 * @param topRight The physical top-right corner radius, never flipped by `LocalLayoutDirection`.
 * @param bottomRight The physical bottom-right corner radius, never flipped by `LocalLayoutDirection`.
 * @param bottomLeft The physical bottom-left corner radius, never flipped by `LocalLayoutDirection`.
 * @param extension The corner-tile size as a multiple of each corner radius, clamped to
 *   [SquircleDefaults.ExtensionMin]..[SquircleDefaults.ExtensionMax].
 */
@Composable
@ReadOnlyComposable
fun Modifier.absoluteSquircleSurface(
    color: Color,
    topLeft: Dp,
    topRight: Dp,
    bottomRight: Dp,
    bottomLeft: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier {
    val effectiveFillColor = color.takeIf { it.isSpecified && it.alpha > 0f }
    val tl = sanitizePositiveDp(topLeft)
    val tr = sanitizePositiveDp(topRight)
    val br = sanitizePositiveDp(bottomRight)
    val bl = sanitizePositiveDp(bottomLeft)
    if (tl.value == 0f && tr.value == 0f && br.value == 0f && bl.value == 0f) {
        return if (effectiveFillColor != null) this.background(effectiveFillColor) else this
    }
    if (!isSquircleEnabled()) {
        return this
            .clip(AbsoluteRoundedCornerShape(tl, tr, br, bl))
            .then(if (effectiveFillColor != null) Modifier.background(effectiveFillColor) else Modifier)
    }
    return this.squircleShaderMask(
        fillColor = effectiveFillColor,
        corners = SquircleCorners(tl, tr, br, bl, sanitizeExtension(extension), layoutDirectionAware = false),
    )
}

private val OffscreenLayerBlock: GraphicsLayerScope.() -> Unit = {
    compositingStrategy = CompositingStrategy.Offscreen
}

private val CapsuleLayerBlock: GraphicsLayerScope.() -> Unit = {
    shape = CircleShape
    clip = true
    compositingStrategy = CompositingStrategy.Auto
}

// Android isolates the DstIn corner mask in a cached Offscreen layer; Skiko clips the convex Path directly
// without attaching a LayoutModifierNode or GraphicsLayer.
private fun Modifier.squircleShaderMask(
    fillColor: Color?,
    corners: SquircleCorners,
): Modifier = if (isOffscreenLayerCached()) {
    this then SquircleLayerElement(corners) then SquircleShaderMaskElement(fillColor, corners)
} else {
    this then SquircleShaderMaskElement(fillColor, corners)
}

/*@VisibleForTesting*/
internal fun fitsInOffscreenLayer(width: Float, height: Float): Boolean {
    if (!(width > 0f && height > 0f) || !width.isFinite() || !height.isFinite()) return false
    // Android HWUI rounds hardware RenderNode layers up to LAYER_SIZE (64 px) in
    // SkiaGpuPipeline::createOrUpdateLayer; check the actual backing-store footprint.
    val alignedW = ceil(width / HWUI_LAYER_GRANULARITY_PX) * HWUI_LAYER_GRANULARITY_PX
    val alignedH = ceil(height / HWUI_LAYER_GRANULARITY_PX) * HWUI_LAYER_GRANULARITY_PX
    return maxOf(alignedW, alignedH) <= MAX_OFFSCREEN_PX &&
        alignedW * alignedH <= MAX_OFFSCREEN_AREA_PX
}

private data class SquircleCorners(
    val topStart: Dp,
    val topEnd: Dp,
    val bottomEnd: Dp,
    val bottomStart: Dp,
    val extension: Float,
    val layoutDirectionAware: Boolean,
) {
    private val smallestRadius = minOf(minOf(topStart.value, topEnd.value), minOf(bottomEnd.value, bottomStart.value))

    fun capsuleRadius(width: Float, height: Float, density: Float): Float {
        if (extension != 1f && width != height) return 0f
        val halfMin = minOf(width, height) * 0.5f
        return if (smallestRadius * density >= halfMin) halfMin else 0f
    }

    fun resolve(size: Size, density: Float, flip: Boolean): SquircleGeometry {
        val ts = topStart.value * density
        val te = topEnd.value * density
        val be = bottomEnd.value * density
        val bs = bottomStart.value * density
        return SquircleGeometry(
            width = size.width,
            height = size.height,
            topLeftRadius = if (flip) te else ts,
            topRightRadius = if (flip) ts else te,
            bottomRightRadius = if (flip) bs else be,
            bottomLeftRadius = if (flip) be else bs,
            extension = extension,
        )
    }

    fun inspect(info: InspectorInfo) {
        info.properties["topStart"] = topStart
        info.properties["topEnd"] = topEnd
        info.properties["bottomEnd"] = bottomEnd
        info.properties["bottomStart"] = bottomStart
        info.properties["extension"] = extension
    }
}

private class SquircleGeometryCache {
    private var corners: SquircleCorners? = null
    private var size = Size.Unspecified
    private var density = Float.NaN
    private var flip = false
    private var geometry: SquircleGeometry? = null
    private var path: Path? = null
    private var pathDirty = true

    fun resolve(corners: SquircleCorners, size: Size, density: Float, layoutDirection: LayoutDirection): SquircleGeometry {
        val flip = corners.layoutDirectionAware && layoutDirection == LayoutDirection.Rtl
        val cached = geometry
        if (cached != null && this.corners == corners && this.size == size && this.density == density && this.flip == flip) {
            return cached
        }
        this.corners = corners
        this.size = size
        this.density = density
        this.flip = flip
        pathDirty = true
        return corners.resolve(size, density, flip).also { geometry = it }
    }

    fun pathFor(geometry: SquircleGeometry): Path {
        val path = path ?: Path().also { path = it }
        if (pathDirty) {
            path.rewind()
            geometry.addPath(path)
            pathDirty = false
        }
        return path
    }
}

private data class SquircleBackgroundElement(
    val color: Color,
    val corners: SquircleCorners,
) : ModifierNodeElement<SquircleBackgroundNode>() {
    override fun create(): SquircleBackgroundNode = SquircleBackgroundNode(color, corners)

    override fun update(node: SquircleBackgroundNode) {
        node.updateParams(color, corners)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "squircleBackground"
        properties["color"] = color
        corners.inspect(this)
    }
}

private abstract class SquircleGraphicsNode :
    Modifier.Node(),
    CompositionLocalConsumerModifierNode {
    private var stopObservingResets: (() -> Unit)? = null
    private var resumeJob: Job? = null

    override fun onAttach() {
        val lifecycle = graphicsResourceLifecycle() ?: return
        stopObservingResets = observeGraphicsResourceResets(lifecycle) { generation ->
            resumeJob?.cancel()
            resetGraphicsResources()
            resumeJob = coroutineScope.launch {
                if (awaitGraphicsResourceRefresh(lifecycle, generation) != null) resetGraphicsResources()
            }
        }
    }

    override fun onDetach() {
        resumeJob?.cancel()
        resumeJob = null
        stopObservingResets?.invoke()
        stopObservingResets = null
    }

    protected abstract fun resetGraphicsResources()
}

private class SquircleBackgroundNode(
    private var color: Color,
    private var corners: SquircleCorners,
) : SquircleGraphicsNode(),
    DrawModifierNode {

    override val shouldAutoInvalidate: Boolean = false

    private val geometryCache = SquircleGeometryCache()
    private var shaderHolder: SquircleShaderHolder? = null

    fun updateParams(color: Color, corners: SquircleCorners) {
        if (this.color != color || this.corners != corners) {
            this.color = color
            this.corners = corners
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        val width = size.width
        val height = size.height
        if (width > 0f && height > 0f) {
            val capsule = corners.capsuleRadius(width, height, density)
            if (capsule > 0f) {
                drawRoundRect(color = color, cornerRadius = CornerRadius(capsule))
            } else {
                val geometry = geometryCache.resolve(corners, size, density, layoutDirection)
                when {
                    geometry.isEmpty -> drawRect(color = color)

                    prefersAnalyticPathRendering() || !fitsInOffscreenLayer(width, height) -> drawPath(geometryCache.pathFor(geometry), color)

                    else -> {
                        val cache = currentValueOf(LocalRuntimeShaderCache)
                        val holder = shaderHolder ?: SquircleShaderHolder().also { shaderHolder = it }
                        drawRect(brush = holder.obtainBrush(geometry, color, cache))
                    }
                }
            }
        }
        drawContent()
    }

    override fun onDetach() {
        super.onDetach()
        shaderHolder?.releaseCache()
        shaderHolder = null
    }

    override fun resetGraphicsResources() {
        shaderHolder?.invalidateCache()
        invalidateDraw()
    }
}

/*@VisibleForTesting*/
internal fun Modifier.squircleLayerForTest(
    cornerRadius: Dp,
    offscreenCached: Boolean = isOffscreenLayerCached(),
): Modifier = this then SquircleLayerElement(
    corners = SquircleCorners(cornerRadius, cornerRadius, cornerRadius, cornerRadius, SquircleDefaults.Extension, layoutDirectionAware = true),
    offscreenCached = offscreenCached,
)

private data class SquircleLayerElement(
    val corners: SquircleCorners,
    val offscreenCached: Boolean = isOffscreenLayerCached(),
) : ModifierNodeElement<SquircleLayerNode>() {
    override fun create(): SquircleLayerNode = SquircleLayerNode(corners, offscreenCached)

    override fun update(node: SquircleLayerNode) {
        node.updateParams(corners, offscreenCached)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "squircleLayer"
    }
}

private class SquircleLayerNode(
    private var corners: SquircleCorners,
    private var offscreenCached: Boolean,
) : SquircleGraphicsNode(),
    LayoutModifierNode {

    override val shouldAutoInvalidate: Boolean = false

    private var lastWidth = Float.NaN
    private var lastHeight = Float.NaN
    private var lastDensity = Float.NaN
    private var lastFitsOffscreen = false
    private var lastLayerMode = LAYER_MODE_UNSET

    override fun onDetach() {
        super.onDetach()
        lastLayerMode = LAYER_MODE_UNSET
    }

    override fun resetGraphicsResources() {
        lastLayerMode = LAYER_MODE_UNSET
        updateLayerBlock(null)
        invalidatePlacement()
    }

    fun updateParams(corners: SquircleCorners, offscreenCached: Boolean) {
        if (this.corners != corners || this.offscreenCached != offscreenCached) {
            this.corners = corners
            this.offscreenCached = offscreenCached
            if (lastLayerMode == LAYER_MODE_UNSET ||
                resolveLayerMode(corners, lastWidth, lastHeight, lastDensity, lastFitsOffscreen, offscreenCached) != lastLayerMode
            ) {
                invalidatePlacement()
            }
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        val width = placeable.width.toFloat()
        val height = placeable.height.toFloat()
        val densityPx = density
        val fitsOffscreen = fitsInOffscreenLayer(width, height)
        val lookingAhead = isLookingAhead
        if (!lookingAhead) {
            lastWidth = width
            lastHeight = height
            lastDensity = densityPx
            lastFitsOffscreen = fitsOffscreen
        }
        return layout(placeable.width, placeable.height) {
            val mode = resolveLayerMode(corners, width, height, densityPx, fitsOffscreen, offscreenCached)
            if (!lookingAhead) {
                lastLayerMode = mode
            }
            when (mode) {
                LAYER_MODE_CAPSULE -> placeable.placeWithLayer(0, 0, layerBlock = CapsuleLayerBlock)
                LAYER_MODE_OFFSCREEN -> placeable.placeWithLayer(0, 0, layerBlock = OffscreenLayerBlock)
                else -> placeable.place(0, 0)
            }
        }
    }
}

private fun resolveLayerMode(
    corners: SquircleCorners,
    width: Float,
    height: Float,
    density: Float,
    fitsOffscreen: Boolean,
    offscreenCached: Boolean,
): Int = when {
    !fitsOffscreen -> LAYER_MODE_NONE
    corners.capsuleRadius(width, height, density) > 0f -> LAYER_MODE_CAPSULE
    offscreenCached -> LAYER_MODE_OFFSCREEN
    else -> LAYER_MODE_NONE
}

private const val LAYER_MODE_UNSET = -1
private const val LAYER_MODE_NONE = 0
private const val LAYER_MODE_CAPSULE = 1
private const val LAYER_MODE_OFFSCREEN = 2

private data class SquircleShaderMaskElement(
    val fillColor: Color?,
    val corners: SquircleCorners,
) : ModifierNodeElement<SquircleShaderMaskNode>() {
    override fun create(): SquircleShaderMaskNode = SquircleShaderMaskNode(fillColor, corners)

    override fun update(node: SquircleShaderMaskNode) {
        node.updateParams(fillColor, corners)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "squircleShaderMask"
        properties["fillColor"] = fillColor
        corners.inspect(this)
    }
}

private class SquircleShaderMaskNode(
    private var fillColor: Color?,
    private var corners: SquircleCorners,
) : SquircleGraphicsNode(),
    DrawModifierNode {

    override val shouldAutoInvalidate: Boolean = false

    private val geometryCache = SquircleGeometryCache()
    private var shaderHolder: SquircleShaderHolder? = null

    fun updateParams(fillColor: Color?, corners: SquircleCorners) {
        if (this.fillColor != fillColor || this.corners != corners) {
            this.fillColor = fillColor
            this.corners = corners
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        val width = size.width
        val height = size.height
        if (!(width > 0f && height > 0f)) {
            drawContent()
            return
        }
        val useCachedOffscreen = isOffscreenLayerCached() && fitsInOffscreenLayer(width, height)
        if (useCachedOffscreen && corners.capsuleRadius(width, height, density) > 0f) {
            drawSurfaceContent()
            return
        }
        val geometry = geometryCache.resolve(corners, size, density, layoutDirection)
        when {
            geometry.isEmpty -> drawSurfaceContent()

            useCachedOffscreen -> {
                drawSurfaceContent()
                val cache = currentValueOf(LocalRuntimeShaderCache)
                val holder = shaderHolder ?: SquircleShaderHolder().also { shaderHolder = it }
                maskSquircleCorners(geometry, holder.obtainBrush(geometry, Color.White, cache))
            }

            else -> clipPath(geometryCache.pathFor(geometry)) { this@draw.drawSurfaceContent() }
        }
    }

    private fun ContentDrawScope.drawSurfaceContent() {
        fillColor?.let { drawRect(it) }
        drawContent()
    }

    override fun onDetach() {
        super.onDetach()
        shaderHolder?.releaseCache()
        shaderHolder = null
    }

    override fun resetGraphicsResources() {
        shaderHolder?.invalidateCache()
        invalidateDraw()
    }
}

private fun ContentDrawScope.maskSquircleCorners(geometry: SquircleGeometry, brush: ShaderBrush) {
    val width = geometry.width
    val height = geometry.height
    val tl = geometry.topLeft
    val tr = geometry.topRight
    val br = geometry.bottomRight
    val bl = geometry.bottomLeft

    // At odd dimensions, the middle pixel's center belongs to the right or bottom shader quadrant.
    val splitX = floor(width * 0.5f)
    val splitY = floor(height * 0.5f)
    val tlRight = ceil(tl.width).coerceAtMost(splitX)
    val blRight = ceil(bl.width).coerceAtMost(splitX)
    val trLeft = floor(width - tr.width)
    val brLeft = floor(width - br.width)
    val tlBottom = ceil(tl.height).coerceAtMost(splitY)
    val trBottom = ceil(tr.height).coerceAtMost(splitY)
    val blTop = floor(height - bl.height)
    val brTop = floor(height - br.height)

    // Merge touching tiles with matching bounds to mask long horizontal or vertical caps in one pass each.
    if (tlRight == blRight && trLeft == brLeft && tlBottom == blTop && trBottom == brTop) {
        if (tlRight == trLeft) {
            drawRect(brush = brush, blendMode = BlendMode.DstIn)
        } else {
            drawCornerMask(brush, 0f, 0f, tlRight, height)
            drawCornerMask(brush, trLeft, 0f, width, height)
        }
        return
    }
    if (tlRight == trLeft && tlBottom == trBottom) {
        drawCornerMask(brush, 0f, 0f, width, tlBottom)
    } else {
        drawCornerMask(brush, 0f, 0f, tlRight, tlBottom)
        drawCornerMask(brush, trLeft, 0f, width, trBottom)
    }
    if (blRight == brLeft && blTop == brTop) {
        drawCornerMask(brush, 0f, blTop, width, height)
    } else {
        drawCornerMask(brush, 0f, blTop, blRight, height)
        drawCornerMask(brush, brLeft, brTop, width, height)
    }
}

private fun ContentDrawScope.drawCornerMask(brush: ShaderBrush, left: Float, top: Float, right: Float, bottom: Float) {
    if (left < right && top < bottom) {
        drawRect(brush = brush, topLeft = Offset(left, top), size = Size(right - left, bottom - top), blendMode = BlendMode.DstIn)
    }
}

internal expect fun RuntimeShader.squircleUniforms(): SquircleUniforms?

internal class SquircleUniforms {
    var geometry: SquircleGeometry? = null
    var color: Color = Color.Unspecified
}

private class SquircleShaderHolder {
    private var boundCache: RuntimeShaderCache? = null
    private var graphicsShaderCache: RuntimeShaderCache? = null
    private var boundGeneration = 0L
    private var boundShader: RuntimeShader? = null
    private var boundUniforms: SquircleUniforms? = null

    fun invalidateCache() {
        boundShader = null
        boundUniforms = null
    }

    fun releaseCache() {
        invalidateCache()
        boundCache = null
        graphicsShaderCache = null
    }

    fun obtainBrush(geometry: SquircleGeometry, color: Color, shaderCache: RuntimeShaderCache): ShaderBrush {
        val generation = graphicsResourceGeneration
        if (boundGeneration != generation) {
            invalidateCache()
            boundGeneration = generation
        }
        val effectiveCache = graphicsShaderCache?.takeIf { boundCache === shaderCache } ?: shaderCache.forGraphicsResources().also {
            invalidateCache()
            boundCache = shaderCache
            graphicsShaderCache = it
        }
        val shader = boundShader ?: effectiveCache.obtainRuntimeShader(SQUIRCLE_SHADER_KEY, SQUIRCLE_SHADER).also {
            boundShader = it
            boundUniforms = it.squircleUniforms()
        }
        shader.updateUniforms(geometry, color, boundUniforms)
        return shader.asBrush()
    }
}

private fun RuntimeShader.updateUniforms(geometry: SquircleGeometry, color: Color, uniforms: SquircleUniforms?) {
    val previous = uniforms?.geometry
    if (uniforms?.color != color) {
        // Platforms disagree on premultiplying color uniforms, so apply the alpha in the shader.
        setColorUniform("color", color.copy(alpha = 1f))
        setFloatUniform("alpha", color.alpha)
        uniforms?.color = color
    }
    if (previous === geometry) return
    if (previous?.width != geometry.width || previous.height != geometry.height) {
        setFloatUniform("size", geometry.width, geometry.height)
    }
    if (previous?.topLeft != geometry.topLeft) setCorner("topLeft", geometry.topLeft)
    if (previous?.topRight != geometry.topRight) setCorner("topRight", geometry.topRight)
    if (previous?.bottomRight != geometry.bottomRight) setCorner("bottomRight", geometry.bottomRight)
    if (previous?.bottomLeft != geometry.bottomLeft) setCorner("bottomLeft", geometry.bottomLeft)
    uniforms?.geometry = geometry
}

private fun RuntimeShader.setCorner(name: String, corner: SquircleCorner) {
    setFloatUniform(name, corner.width, corner.height, corner.smoothingX, corner.smoothingY)
}

private const val SQUIRCLE_SHADER_KEY = "SquircleBackground"

// Limit cacheable offscreen surfaces to typical cards and up to 4K screens.
// Android HWUI rounds hardware RenderNode layers up to 64 px (Properties.h: LAYER_SIZE).
private const val HWUI_LAYER_GRANULARITY_PX = 64f
private const val MAX_OFFSCREEN_PX = 4096f
private const val MAX_OFFSCREEN_AREA_PX = 4096f * 2160f

private const val SQUIRCLE_CORNER_DISTANCE = """
float squircleCornerDistance(float2 edgeDistance, float4 corner) {
    float2 q = 1.0 - edgeDistance / corner.xy;
    float2 excess = corner.zw;
    float2 power = pow(max(q, float2(1e-10)), excess);
    float field = dot(q * q, power) - 1.0;
    float2 gradient = ((2.0 + excess) * q * power) / max(corner.xy, float2(0.000001));
    return field / max(length(gradient), 0.000001);
}
"""

private const val SQUIRCLE_DISTANCE = """
uniform float2 size;
uniform float4 topLeft;
uniform float4 topRight;
uniform float4 bottomRight;
uniform float4 bottomLeft;
$SQUIRCLE_CORNER_DISTANCE
float squircleDistance(float2 coord) {
    float2 opposite = size - coord;
    bool left = coord.x < opposite.x;
    bool top = coord.y < opposite.y;
    float2 edgeDistance = min(coord, opposite);
    float4 corner = top ? (left ? topLeft : topRight) : (left ? bottomLeft : bottomRight);
    if (edgeDistance.x >= corner.x || edgeDistance.y >= corner.y) {
        return -0.5;
    }
    return squircleCornerDistance(edgeDistance, corner);
}
"""

private const val SQUIRCLE_SHADER = """
$SQUIRCLE_DISTANCE
layout(color) uniform half4 color;
uniform float alpha;

half4 main(float2 coord) {
    return color * half(alpha * clamp(0.5 - squircleDistance(coord), 0.0, 1.0));
}
"""
