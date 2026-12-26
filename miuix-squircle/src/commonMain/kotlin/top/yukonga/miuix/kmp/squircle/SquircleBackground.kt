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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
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
import top.yukonga.miuix.kmp.material.internal.awaitGraphicsResourceRefresh
import top.yukonga.miuix.kmp.material.internal.graphicsResourceGeneration
import top.yukonga.miuix.kmp.material.internal.graphicsResourceLifecycle
import top.yukonga.miuix.kmp.material.internal.observeGraphicsResourceResets
import top.yukonga.miuix.kmp.material.isRuntimeShaderBrushImmutable
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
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

private val DefaultExtensionProvider: () -> Float = { SquircleDefaults.Extension }
private val AlwaysClipProvider: () -> Boolean = { true }

/**
 * Deferred-read variant of [squircleSurface]. All visual parameters are sampled during placement
 * and draw phases, so animating colors, brushes, or corner radii (for example via Styles) updates
 * rendering without recomposing the composable or its subtree.
 *
 * When [clip] returns `false`, only the background fill is drawn with the squircle silhouette and
 * descendants are not clipped. When [brush] returns a non-null [Brush], it takes precedence over
 * [color]. Falls back to rounded rectangles whenever [LocalSquircleEnabled] is `false` or runtime
 * shaders are unavailable.
 *
 * @param color Lambda returning the solid fill [Color], read during the draw phase.
 * @param cornerRadius Lambda returning the uniform corner radius, read during placement/draw.
 * @param extension Lambda returning the corner-tile extension multiplier, clamped to
 *   [SquircleDefaults.ExtensionMin]..[SquircleDefaults.ExtensionMax].
 * @param clip Lambda returning whether descendants should be clipped to the squircle outline.
 * @param brush Optional lambda returning a fill [Brush]; when non-null, overrides [color].
 */
fun Modifier.squircleSurface(
    color: () -> Color,
    cornerRadius: () -> Dp,
    extension: () -> Float = DefaultExtensionProvider,
    clip: () -> Boolean = AlwaysClipProvider,
    brush: (() -> Brush?)? = null,
): Modifier = squircleSurface(
    color = color,
    topStart = cornerRadius,
    topEnd = cornerRadius,
    bottomEnd = cornerRadius,
    bottomStart = cornerRadius,
    extension = extension,
    clip = clip,
    brush = brush,
)

/**
 * Per-corner deferred-read variant of [squircleSurface]. Corner ordering matches
 * [RoundedCornerShape] and respects `LocalLayoutDirection`.
 *
 * @param color Lambda returning the solid fill [Color], read during the draw phase.
 * @param topStart Lambda returning the top-start corner radius.
 * @param topEnd Lambda returning the top-end corner radius.
 * @param bottomEnd Lambda returning the bottom-end corner radius.
 * @param bottomStart Lambda returning the bottom-start corner radius.
 * @param extension Lambda returning the corner-tile extension multiplier, clamped to
 *   [SquircleDefaults.ExtensionMin]..[SquircleDefaults.ExtensionMax].
 * @param clip Lambda returning whether descendants should be clipped to the squircle outline.
 * @param brush Optional lambda returning a fill [Brush]; when non-null, overrides [color].
 */
fun Modifier.squircleSurface(
    color: () -> Color,
    topStart: () -> Dp,
    topEnd: () -> Dp,
    bottomEnd: () -> Dp,
    bottomStart: () -> Dp,
    extension: () -> Float = DefaultExtensionProvider,
    clip: () -> Boolean = AlwaysClipProvider,
    brush: (() -> Brush?)? = null,
): Modifier = this then DeferredSquircleLayerElement(
    topStart = topStart,
    topEnd = topEnd,
    bottomEnd = bottomEnd,
    bottomStart = bottomStart,
    extension = extension,
    clip = clip,
) then DeferredSquircleSurfaceElement(
    color = color,
    brush = brush,
    topStart = topStart,
    topEnd = topEnd,
    bottomEnd = bottomEnd,
    bottomStart = bottomStart,
    extension = extension,
    clip = clip,
)

private val OffscreenLayerBlock: GraphicsLayerScope.() -> Unit = {
    compositingStrategy = CompositingStrategy.Offscreen
}

private val CapsuleLayerBlock: GraphicsLayerScope.() -> Unit = {
    shape = CircleShape
    clip = true
    compositingStrategy = CompositingStrategy.Auto
}

// The layer isolates the mask's DstIn from the surrounding surface.
private fun Modifier.squircleShaderMask(
    fillColor: Color?,
    corners: SquircleCorners,
): Modifier = this then SquircleLayerElement(corners) then SquircleShaderMaskElement(fillColor, corners)

private fun fitsInOffscreenLayer(width: Float, height: Float): Boolean = width > 0f &&
    height > 0f &&
    maxOf(width, height) <= MAX_OFFSCREEN_PX &&
    width * height <= MAX_OFFSCREEN_AREA_PX

private data class SquircleCorners(
    val topStart: Dp,
    val topEnd: Dp,
    val bottomEnd: Dp,
    val bottomStart: Dp,
    val extension: Float,
    val layoutDirectionAware: Boolean,
) {
    private val smallestRadius = minOf(minOf(topStart.value, topEnd.value), minOf(bottomEnd.value, bottomStart.value))

    val hasNonZeroCorner: Boolean
        get() = topStart.value > 0f || topEnd.value > 0f || bottomEnd.value > 0f || bottomStart.value > 0f

    fun capsuleRadius(width: Float, height: Float, density: Float): Float {
        if (extension != 1f) return 0f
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

    fun addFallbackRoundedRect(path: Path, size: Size, density: Float, layoutDirection: LayoutDirection) {
        val flip = layoutDirectionAware && layoutDirection == LayoutDirection.Rtl
        val ts = topStart.value * density
        val te = topEnd.value * density
        val be = bottomEnd.value * density
        val bs = bottomStart.value * density
        path.addSquircleRect(
            width = size.width,
            height = size.height,
            topLeft = if (flip) te else ts,
            topRight = if (flip) ts else te,
            bottomRight = if (flip) bs else be,
            bottomLeft = if (flip) be else bs,
            extension = extension,
            squircleEnabled = false,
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
    private var fallbackCorners: SquircleCorners? = null
    private var fallbackSize = Size.Unspecified
    private var fallbackDensity = Float.NaN
    private var fallbackDirection: LayoutDirection? = null
    private var fallbackPath: Path? = null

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

    fun fallbackRoundedRectPath(
        corners: SquircleCorners,
        size: Size,
        density: Float,
        layoutDirection: LayoutDirection,
    ): Path {
        val existing = fallbackPath
        if (existing != null &&
            fallbackCorners == corners &&
            fallbackSize == size &&
            fallbackDensity == density &&
            fallbackDirection == layoutDirection
        ) {
            return existing
        }
        val target = (existing ?: Path().also { fallbackPath = it }).apply {
            rewind()
            corners.addFallbackRoundedRect(this, size, density, layoutDirection)
        }
        fallbackCorners = corners
        fallbackSize = size
        fallbackDensity = density
        fallbackDirection = layoutDirection
        return target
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

    private val geometryCache = SquircleGeometryCache()
    private val shaderHolder = SquircleShaderHolder()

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

                    !fitsInOffscreenLayer(width, height) -> drawPath(geometryCache.pathFor(geometry), color)

                    else -> {
                        val cache = currentValueOf(LocalRuntimeShaderCache)
                        drawRect(brush = shaderHolder.obtainBrush(geometry, color, cache))
                    }
                }
            }
        }
        drawContent()
    }

    override fun onDetach() {
        super.onDetach()
        shaderHolder.releaseCache()
    }

    override fun resetGraphicsResources() {
        shaderHolder.invalidateCache()
        invalidateDraw()
    }
}

private data class SquircleLayerElement(
    val corners: SquircleCorners,
) : ModifierNodeElement<SquircleLayerNode>() {
    override fun create(): SquircleLayerNode = SquircleLayerNode(corners)

    override fun update(node: SquircleLayerNode) {
        node.updateParams(corners)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "squircleLayer"
    }
}

private class SquircleLayerNode(
    private var corners: SquircleCorners,
) : SquircleGraphicsNode(),
    LayoutModifierNode {

    override fun resetGraphicsResources() {
        updateLayerBlock(null)
        invalidatePlacement()
    }

    fun updateParams(corners: SquircleCorners) {
        if (this.corners != corners) {
            this.corners = corners
            invalidatePlacement()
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
        return layout(placeable.width, placeable.height) {
            when {
                !fitsInOffscreenLayer(width, height) -> placeable.place(0, 0)
                corners.capsuleRadius(width, height, densityPx) > 0f -> placeable.placeWithLayer(0, 0, layerBlock = CapsuleLayerBlock)
                else -> placeable.placeWithLayer(0, 0, layerBlock = OffscreenLayerBlock)
            }
        }
    }
}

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

    private val geometryCache = SquircleGeometryCache()
    private val shaderHolder = SquircleShaderHolder()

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
        val offscreen = fitsInOffscreenLayer(width, height)
        if (offscreen && corners.capsuleRadius(width, height, density) > 0f) {
            drawSurfaceContent()
            return
        }
        val geometry = geometryCache.resolve(corners, size, density, layoutDirection)
        when {
            geometry.isEmpty -> drawSurfaceContent()

            offscreen -> {
                drawSurfaceContent()
                val cache = currentValueOf(LocalRuntimeShaderCache)
                val brush = shaderHolder.obtainBrush(geometry, Color.White, cache)
                maskSquircleCorners(geometry, brush)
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
        shaderHolder.releaseCache()
    }

    override fun resetGraphicsResources() {
        shaderHolder.invalidateCache()
        invalidateDraw()
    }
}

private data class DeferredSquircleLayerElement(
    val topStart: () -> Dp,
    val topEnd: () -> Dp,
    val bottomEnd: () -> Dp,
    val bottomStart: () -> Dp,
    val extension: () -> Float,
    val clip: () -> Boolean,
) : ModifierNodeElement<DeferredSquircleLayerNode>() {
    override fun create(): DeferredSquircleLayerNode = DeferredSquircleLayerNode(
        topStart = topStart,
        topEnd = topEnd,
        bottomEnd = bottomEnd,
        bottomStart = bottomStart,
        extension = extension,
        clip = clip,
    )

    override fun update(node: DeferredSquircleLayerNode) {
        node.updateParams(topStart, topEnd, bottomEnd, bottomStart, extension, clip)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "deferredSquircleLayer"
    }
}

private class DeferredSquircleLayerNode(
    private var topStart: () -> Dp,
    private var topEnd: () -> Dp,
    private var bottomEnd: () -> Dp,
    private var bottomStart: () -> Dp,
    private var extension: () -> Float,
    private var clip: () -> Boolean,
) : SquircleGraphicsNode(),
    LayoutModifierNode {

    override fun resetGraphicsResources() {
        updateLayerBlock(null)
        invalidatePlacement()
    }

    fun updateParams(
        topStart: () -> Dp,
        topEnd: () -> Dp,
        bottomEnd: () -> Dp,
        bottomStart: () -> Dp,
        extension: () -> Float,
        clip: () -> Boolean,
    ) {
        if (this.topStart != topStart ||
            this.topEnd != topEnd ||
            this.bottomEnd != bottomEnd ||
            this.bottomStart != bottomStart ||
            this.extension != extension ||
            this.clip != clip
        ) {
            this.topStart = topStart
            this.topEnd = topEnd
            this.bottomEnd = bottomEnd
            this.bottomStart = bottomStart
            this.extension = extension
            this.clip = clip
            invalidatePlacement()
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
        return layout(placeable.width, placeable.height) {
            val shouldClip = clip()
            val squircleEnabled = shouldClip && currentValueOf(LocalSquircleEnabled) && isRuntimeShaderSupported()
            if (!squircleEnabled || !fitsInOffscreenLayer(width, height)) {
                placeable.place(0, 0)
                return@layout
            }
            val corners = SquircleCorners(
                topStart = sanitizePositiveDp(topStart()),
                topEnd = sanitizePositiveDp(topEnd()),
                bottomEnd = sanitizePositiveDp(bottomEnd()),
                bottomStart = sanitizePositiveDp(bottomStart()),
                extension = sanitizeExtension(extension()),
                layoutDirectionAware = true,
            )
            when {
                !corners.hasNonZeroCorner -> placeable.place(0, 0)
                corners.capsuleRadius(width, height, densityPx) > 0f -> placeable.placeWithLayer(0, 0, layerBlock = CapsuleLayerBlock)
                else -> placeable.placeWithLayer(0, 0, layerBlock = OffscreenLayerBlock)
            }
        }
    }
}

private data class DeferredSquircleSurfaceElement(
    val color: () -> Color,
    val brush: (() -> Brush?)?,
    val topStart: () -> Dp,
    val topEnd: () -> Dp,
    val bottomEnd: () -> Dp,
    val bottomStart: () -> Dp,
    val extension: () -> Float,
    val clip: () -> Boolean,
) : ModifierNodeElement<DeferredSquircleSurfaceNode>() {
    override fun create(): DeferredSquircleSurfaceNode = DeferredSquircleSurfaceNode(
        color = color,
        brush = brush,
        topStart = topStart,
        topEnd = topEnd,
        bottomEnd = bottomEnd,
        bottomStart = bottomStart,
        extension = extension,
        clip = clip,
    )

    override fun update(node: DeferredSquircleSurfaceNode) {
        node.updateParams(color, brush, topStart, topEnd, bottomEnd, bottomStart, extension, clip)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "deferredSquircleSurface"
    }
}

private class DeferredSquircleSurfaceNode(
    private var color: () -> Color,
    private var brush: (() -> Brush?)?,
    private var topStart: () -> Dp,
    private var topEnd: () -> Dp,
    private var bottomEnd: () -> Dp,
    private var bottomStart: () -> Dp,
    private var extension: () -> Float,
    private var clip: () -> Boolean,
) : SquircleGraphicsNode(),
    DrawModifierNode {

    private val geometryCache = SquircleGeometryCache()
    private val shaderHolder = SquircleShaderHolder()

    fun updateParams(
        color: () -> Color,
        brush: (() -> Brush?)?,
        topStart: () -> Dp,
        topEnd: () -> Dp,
        bottomEnd: () -> Dp,
        bottomStart: () -> Dp,
        extension: () -> Float,
        clip: () -> Boolean,
    ) {
        if (this.color != color ||
            this.brush != brush ||
            this.topStart != topStart ||
            this.topEnd != topEnd ||
            this.bottomEnd != bottomEnd ||
            this.bottomStart != bottomStart ||
            this.extension != extension ||
            this.clip != clip
        ) {
            this.color = color
            this.brush = brush
            this.topStart = topStart
            this.topEnd = topEnd
            this.bottomEnd = bottomEnd
            this.bottomStart = bottomStart
            this.extension = extension
            this.clip = clip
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

        val fillBrush = brush?.invoke()
        val fillColor = if (fillBrush == null) color().takeIf { it.isSpecified && it.alpha > 0f } else null
        val shouldClip = clip()
        val squircleEnabled = currentValueOf(LocalSquircleEnabled) && isRuntimeShaderSupported()
        val corners = SquircleCorners(
            topStart = sanitizePositiveDp(topStart()),
            topEnd = sanitizePositiveDp(topEnd()),
            bottomEnd = sanitizePositiveDp(bottomEnd()),
            bottomStart = sanitizePositiveDp(bottomStart()),
            extension = sanitizeExtension(extension()),
            layoutDirectionAware = true,
        )

        if (!shouldClip) {
            drawUnclippedFill(fillBrush, fillColor, corners, squircleEnabled)
            drawContent()
            return
        }

        if (!corners.hasNonZeroCorner) {
            clipRect {
                drawFillRect(fillBrush, fillColor)
                this@draw.drawContent()
            }
            return
        }

        if (!squircleEnabled) {
            val roundedPath = geometryCache.fallbackRoundedRectPath(corners, size, density, layoutDirection)
            clipPath(roundedPath) {
                drawFillRect(fillBrush, fillColor)
                this@draw.drawContent()
            }
            return
        }

        val offscreen = fitsInOffscreenLayer(width, height)
        if (offscreen && corners.capsuleRadius(width, height, density) > 0f) {
            drawFillRect(fillBrush, fillColor)
            drawContent()
            return
        }

        val geometry = geometryCache.resolve(corners, size, density, layoutDirection)
        when {
            geometry.isEmpty -> clipRect {
                drawFillRect(fillBrush, fillColor)
                this@draw.drawContent()
            }

            offscreen -> {
                drawFillRect(fillBrush, fillColor)
                drawContent()
                val cache = currentValueOf(LocalRuntimeShaderCache)
                val maskBrush = shaderHolder.obtainBrush(geometry, Color.White, cache)
                maskSquircleCorners(geometry, maskBrush)
            }

            else -> clipPath(geometryCache.pathFor(geometry)) {
                drawFillRect(fillBrush, fillColor)
                this@draw.drawContent()
            }
        }
    }

    private fun ContentDrawScope.drawUnclippedFill(
        fillBrush: Brush?,
        fillColor: Color?,
        corners: SquircleCorners,
        squircleEnabled: Boolean,
    ) {
        if (fillBrush == null && fillColor == null) return
        if (!corners.hasNonZeroCorner) {
            drawFillRect(fillBrush, fillColor)
            return
        }
        if (!squircleEnabled) {
            val roundedPath = geometryCache.fallbackRoundedRectPath(corners, size, density, layoutDirection)
            if (fillBrush != null) {
                drawPath(roundedPath, brush = fillBrush)
            } else if (fillColor != null) {
                drawPath(roundedPath, color = fillColor)
            }
            return
        }
        val capsule = corners.capsuleRadius(size.width, size.height, density)
        if (capsule > 0f && fillBrush == null && fillColor != null) {
            drawRoundRect(color = fillColor, cornerRadius = CornerRadius(capsule))
            return
        }
        val geometry = geometryCache.resolve(corners, size, density, layoutDirection)
        when {
            geometry.isEmpty -> drawFillRect(fillBrush, fillColor)

            fillBrush != null -> drawPath(geometryCache.pathFor(geometry), brush = fillBrush)

            fillColor != null && !fitsInOffscreenLayer(size.width, size.height) -> {
                drawPath(geometryCache.pathFor(geometry), color = fillColor)
            }

            fillColor != null -> {
                val cache = currentValueOf(LocalRuntimeShaderCache)
                drawRect(brush = shaderHolder.obtainBrush(geometry, fillColor, cache))
            }
        }
    }

    private fun DrawScope.drawFillRect(fillBrush: Brush?, fillColor: Color?) {
        if (fillBrush != null) {
            drawRect(brush = fillBrush)
        } else if (fillColor != null) {
            drawRect(color = fillColor)
        }
    }

    override fun onDetach() {
        super.onDetach()
        shaderHolder.releaseCache()
    }

    override fun resetGraphicsResources() {
        shaderHolder.invalidateCache()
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
    private var cachedBrush: ShaderBrush? = null
    private var cachedGeometry: SquircleGeometry? = null
    private var cachedColor: Color = Color.Unspecified

    fun invalidateCache() {
        cachedBrush = null
        cachedGeometry = null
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
        val cached = cachedBrush
        if (cached != null && cachedGeometry === geometry && cachedColor == color) return cached

        val shader = boundShader ?: effectiveCache.obtainRuntimeShader(SQUIRCLE_SHADER_KEY, SQUIRCLE_SHADER).also {
            boundShader = it
            boundUniforms = it.squircleUniforms()
        }
        shader.updateUniforms(geometry, color, boundUniforms)
        val brush = shader.asBrush()
        if (isRuntimeShaderBrushImmutable()) {
            cachedBrush = brush
            cachedGeometry = geometry
            cachedColor = color
        }
        return brush
    }
}

private fun RuntimeShader.updateUniforms(geometry: SquircleGeometry, color: Color, uniforms: SquircleUniforms?) {
    val previous = uniforms?.geometry
    if (uniforms?.color != color) {
        setColorUniform("color", color)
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
private const val MAX_OFFSCREEN_PX = 4096f
private const val MAX_OFFSCREEN_AREA_PX = 4096f * 2160f

private const val SQUIRCLE_SHADER = """
uniform float2 size;
uniform float4 topLeft;
uniform float4 topRight;
uniform float4 bottomRight;
uniform float4 bottomLeft;
layout(color) uniform half4 color;

half4 main(float2 coord) {
    float2 opposite = size - coord;
    bool left = coord.x < opposite.x;
    bool top = coord.y < opposite.y;
    float2 edgeDistance = min(coord, opposite);
    float4 corner = top ? (left ? topLeft : topRight) : (left ? bottomLeft : bottomRight);
    if (edgeDistance.x >= corner.x || edgeDistance.y >= corner.y) {
        return color;
    }
    float2 q = 1.0 - edgeDistance / corner.xy;
    float2 excess = corner.zw;
    float2 power = pow(max(q, float2(1e-10)), excess);
    float field = dot(q * q, power) - 1.0;
    float2 gradient = ((2.0 + excess) * q * power) / max(corner.xy, float2(0.000001));
    float distance = field / max(length(gradient), 0.000001);
    return color * half(clamp(0.5 - distance, 0.0, 1.0));
}
"""
