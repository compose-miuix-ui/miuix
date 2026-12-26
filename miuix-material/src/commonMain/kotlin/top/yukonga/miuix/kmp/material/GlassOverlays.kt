// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.material

import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.fastCoerceAtLeast
import androidx.compose.ui.util.fastCoerceAtMost
import androidx.compose.ui.util.fastCoerceIn
import top.yukonga.miuix.kmp.material.agsl.MaterialAgsl
import top.yukonga.miuix.kmp.material.internal.GLASS_MASK_SHADER
import top.yukonga.miuix.kmp.material.internal.GLASS_MASK_SHADER_KEY
import top.yukonga.miuix.kmp.material.internal.GLASS_RIM_SHADER
import top.yukonga.miuix.kmp.material.internal.GLASS_RIM_SHADER_KEY
import top.yukonga.miuix.kmp.material.internal.GLASS_SHADOW_SHADER
import top.yukonga.miuix.kmp.material.internal.GLASS_SHADOW_SHADER_KEY
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.material.internal.glassEdgeShader
import top.yukonga.miuix.kmp.material.internal.setEdgeStrokeUniforms
import top.yukonga.miuix.kmp.material.internal.sharedShaderCache
import top.yukonga.miuix.kmp.material.internal.squircleSmoothingForExtension
import top.yukonga.miuix.kmp.material.internal.withSquircleCorner
import kotlin.math.PI
import kotlin.math.min

/**
 * Single-slot cache for an immutable [ShaderBrush] snapshot produced by [RuntimeShader.asBrush]
 * on Skiko. On Android (`!isRuntimeShaderBrushImmutable()`), shaders mutate in place so caching is
 * skipped and the shared brush is reused directly.
 */
class ShaderBrushCache {
    private var width = Float.NaN
    private var height = Float.NaN
    private var density = Float.NaN
    private var layoutDirection: LayoutDirection? = null
    private var r0 = Float.NaN
    private var r1 = Float.NaN
    private var r2 = Float.NaN
    private var r3 = Float.NaN
    private var extension = Float.NaN
    private var alpha = Float.NaN
    private var surface = Color.Unspecified
    private var stroke: EdgeStroke? = null
    private var style: GlassStyle? = null
    private var shadow: GlassShadow? = null
    private var fused = false
    private var brush: ShaderBrush? = null

    internal inline fun obtain(
        scope: DrawScope,
        shape: CornerBasedShape,
        alpha: Float,
        surface: Color = Color.Unspecified,
        stroke: EdgeStroke? = null,
        style: GlassStyle? = null,
        shadow: GlassShadow? = null,
        fused: Boolean = false,
        build: (topStart: Float, topEnd: Float, bottomEnd: Float, bottomStart: Float) -> ShaderBrush,
    ): ShaderBrush {
        val size = scope.size
        val topStart = shape.topStart.toPx(size, scope)
        val topEnd = shape.topEnd.toPx(size, scope)
        val bottomEnd = shape.bottomEnd.toPx(size, scope)
        val bottomStart = shape.bottomStart.toPx(size, scope)
        if (!isRuntimeShaderBrushImmutable()) {
            return build(topStart, topEnd, bottomEnd, bottomStart)
        }
        val direction = when (shape) {
            is GlassShape -> shape.cornerDirection(scope.layoutDirection)
            is AbsoluteRoundedCornerShape -> LayoutDirection.Ltr
            else -> scope.layoutDirection
        }
        val extension = (shape as? GlassShape)?.extension ?: 0f
        val cached = brush
        if (cached != null &&
            width == size.width &&
            height == size.height &&
            density == scope.density &&
            layoutDirection == direction &&
            r0 == topStart &&
            r1 == topEnd &&
            r2 == bottomEnd &&
            r3 == bottomStart &&
            this.extension == extension &&
            this.alpha == alpha &&
            this.surface == surface &&
            this.stroke == stroke &&
            this.style == style &&
            this.shadow == shadow &&
            this.fused == fused
        ) {
            return cached
        }
        return build(topStart, topEnd, bottomEnd, bottomStart).also {
            width = size.width
            height = size.height
            density = scope.density
            layoutDirection = direction
            r0 = topStart
            r1 = topEnd
            r2 = bottomEnd
            r3 = bottomStart
            this.extension = extension
            this.alpha = alpha
            this.surface = surface
            this.stroke = stroke
            this.style = style
            this.shadow = shadow
            this.fused = fused
            brush = it
        }
    }
}

/**
 * Draws rim lighting along the silhouette at full resolution. `surface` stands in for what is
 * beneath the rim, and shared shaders set all of their uniforms immediately before each draw.
 */
fun DrawScope.drawGlassRim(
    shape: GlassShape,
    style: GlassStyle,
    surface: Color,
    alpha: Float,
) = drawGlassRim(shape, style, surface, alpha, brushCache = null)

/** Cached overload of [drawGlassRim] reusing immutable Skiko [ShaderBrush] instances via [brushCache]. */
fun DrawScope.drawGlassRim(
    shape: GlassShape,
    style: GlassStyle,
    surface: Color,
    alpha: Float,
    brushCache: ShaderBrushCache?,
) {
    if (alpha <= 0f || !(size.width > 0f && size.height > 0f)) return
    if (style.background.unShade >= 0.999f) return
    if (!isRuntimeShaderSupported()) return

    val brush = if (brushCache != null) {
        brushCache.obtain(this, shape, alpha, surface = surface, style = style) { ts, te, be, bs ->
            buildGlassRimBrush(shape, ts, te, be, bs, style, surface, alpha)
        }
    } else {
        buildGlassRimBrush(
            shape,
            shape.topStart.toPx(size, this),
            shape.topEnd.toPx(size, this),
            shape.bottomEnd.toPx(size, this),
            shape.bottomStart.toPx(size, this),
            style,
            surface,
            alpha,
        )
    }
    drawRect(brush = brush, blendMode = BlendMode.Plus)
}

private fun DrawScope.buildGlassRimBrush(
    shape: GlassShape,
    topStart: Float,
    topEnd: Float,
    bottomEnd: Float,
    bottomStart: Float,
    style: GlassStyle,
    surface: Color,
    alpha: Float,
): ShaderBrush {
    val shader = sharedShaderCache.obtainRuntimeShader(GLASS_RIM_SHADER_KEY, GLASS_RIM_SHADER)
    // Tiny surfaces take precedence over the nominal minimum band width.
    val edge = (style.edge.width * density / GlassDefaults.SourceDensity)
        .fastCoerceAtLeast(1f)
        .fastCoerceAtMost(size.minDimension * 0.5f)

    shader.setGlassSilhouetteRadiiUniforms(shape.cornerDirection(layoutDirection), size, topStart, topEnd, bottomEnd, bottomStart, shape.extension)
    shader.setRimUniforms(style, surface, alpha, edge)
    return shader.asBrush()
}

/**
 * Draws the rim light and the edge stroke in one pass, replacing [drawEdgeStroke] + [drawGlassRim]:
 * both are additive light along the silhouette.
 */
fun DrawScope.drawGlassEdge(
    shape: GlassShape,
    stroke: EdgeStroke,
    style: GlassStyle,
    surface: Color,
    alpha: Float,
) = drawGlassEdge(shape, stroke, style, surface, alpha, brushCache = null)

/** Cached overload of [drawGlassEdge] reusing immutable Skiko [ShaderBrush] instances via [brushCache]. */
fun DrawScope.drawGlassEdge(
    shape: GlassShape,
    stroke: EdgeStroke,
    style: GlassStyle,
    surface: Color,
    alpha: Float,
    brushCache: ShaderBrushCache?,
) {
    if (alpha <= 0f || !(size.width > 0f && size.height > 0f)) return
    if (!isRuntimeShaderSupported()) return

    val brush = if (brushCache != null) {
        brushCache.obtain(this, shape, alpha, surface = surface, stroke = stroke, style = style, fused = true) { ts, te, be, bs ->
            buildGlassEdgeBrush(shape, ts, te, be, bs, stroke, style, surface, alpha)
        }
    } else {
        buildGlassEdgeBrush(
            shape,
            shape.topStart.toPx(size, this),
            shape.topEnd.toPx(size, this),
            shape.bottomEnd.toPx(size, this),
            shape.bottomStart.toPx(size, this),
            stroke,
            style,
            surface,
            alpha,
        )
    }
    drawRect(brush = brush, blendMode = BlendMode.Plus)
}

private fun DrawScope.buildGlassEdgeBrush(
    shape: GlassShape,
    topStart: Float,
    topEnd: Float,
    bottomEnd: Float,
    bottomStart: Float,
    stroke: EdgeStroke,
    style: GlassStyle,
    surface: Color,
    alpha: Float,
): ShaderBrush {
    val source = glassEdgeShader(stroke.peak)
    val shader = sharedShaderCache.obtainRuntimeShader(source.key, source.source)

    shader.setGlassSilhouetteRadiiUniforms(shape.cornerDirection(layoutDirection), size, topStart, topEnd, bottomEnd, bottomStart, shape.extension)
    shader.setEdgeStrokeUniforms(
        stroke = stroke,
        alpha = alpha,
        density = this,
        widthPx = size.width,
        heightPx = size.height,
    )
    // Tiny surfaces take precedence over the nominal minimum band width.
    val edge = (style.edge.width * density / GlassDefaults.SourceDensity)
        .fastCoerceAtLeast(1f)
        .fastCoerceAtMost(size.minDimension * 0.5f)
    shader.setRimUniforms(style, surface, alpha, edge)
    return shader.asBrush()
}

/** Sets the rim-light uniforms the glass rim programs read. */
private fun RuntimeShader.setRimUniforms(
    style: GlassStyle,
    surface: Color,
    alpha: Float,
    edge: Float,
) {
    // A fully unshaded style renders no rim; zero the light instead of dropping the whole pass, so
    // the stroke still draws.
    val rimAlpha = if (style.background.unShade >= 0.999f) 0f else alpha
    setFloatUniform("in_rimEdge", edge, style.edge.pow.fastCoerceAtLeast(0.01f), rimAlpha, 0f)
    setFloatUniform(
        "in_lightDir",
        style.light.directionX,
        style.light.directionY,
        style.light.directionZ,
        style.light.angleRange * PI.toFloat(),
    )
    setFloatUniform("in_lightAmt", style.light.intensity, style.light.oppositeIntensity, 0f, 0f)
    setFloatUniform("in_surface", surface.red, surface.green, surface.blue, 1f)
}

/**
 * Masks existing pixels to [shape] with [BlendMode.DstIn].
 * Draw into an isolated layer to keep parent pixels intact.
 */
fun DrawScope.drawGlassMask(shape: GlassShape) = drawGlassMask(shape, brushCache = null)

/** Cached overload of [drawGlassMask] reusing immutable Skiko [ShaderBrush] instances via [brushCache]. */
fun DrawScope.drawGlassMask(shape: GlassShape, brushCache: ShaderBrushCache?) {
    if (!(size.width > 0f && size.height > 0f)) return
    if (!isRuntimeShaderSupported()) return
    val brush = obtainGlassMaskBrush(shape, brushCache)
    drawRect(brush = brush, blendMode = BlendMode.DstIn)
}

/** Fills [shape] with [color] using the silhouette shader, without a path or a clip. */
@InternalGraphicsResourceApi
fun DrawScope.drawGlassFill(shape: GlassShape, color: Color, brushCache: ShaderBrushCache) {
    if (color.alpha <= 0f || !(size.width > 0f && size.height > 0f)) return
    if (!isRuntimeShaderSupported() || !shape.requiresContinuousMask(size, this)) {
        drawOutline(shape.createOutline(size, layoutDirection, this), color)
        return
    }
    drawRect(brush = obtainGlassMaskBrush(shape, brushCache), colorFilter = ColorFilter.tint(color))
}

private fun DrawScope.obtainGlassMaskBrush(shape: GlassShape, brushCache: ShaderBrushCache?): ShaderBrush = if (brushCache != null) {
    brushCache.obtain(this, shape, 1f) { ts, te, be, bs ->
        buildGlassMaskBrush(shape, ts, te, be, bs)
    }
} else {
    buildGlassMaskBrush(
        shape,
        shape.topStart.toPx(size, this),
        shape.topEnd.toPx(size, this),
        shape.bottomEnd.toPx(size, this),
        shape.bottomStart.toPx(size, this),
    )
}

private fun DrawScope.buildGlassMaskBrush(
    shape: GlassShape,
    topStart: Float,
    topEnd: Float,
    bottomEnd: Float,
    bottomStart: Float,
): ShaderBrush {
    val shader = sharedShaderCache.obtainRuntimeShader(GLASS_MASK_SHADER_KEY, GLASS_MASK_SHADER)
    shader.setGlassSilhouetteRadiiUniforms(shape.cornerDirection(layoutDirection), size, topStart, topEnd, bottomEnd, bottomStart, shape.extension)
    return shader.asBrush()
}

/** Draws [shadow] beyond the bounds of [shape]. */
fun DrawScope.drawGlassShadow(
    shape: GlassShape,
    shadow: GlassShadow,
    alpha: Float,
) = drawGlassShadow(shape, shadow, alpha, brushCache = null)

/** Cached overload of [drawGlassShadow] reusing immutable Skiko [ShaderBrush] instances via [brushCache]. */
fun DrawScope.drawGlassShadow(
    shape: GlassShape,
    shadow: GlassShadow,
    alpha: Float,
    brushCache: ShaderBrushCache?,
) {
    if (alpha <= 0f || !(size.width > 0f && size.height > 0f)) return
    if (!isRuntimeShaderSupported()) return

    val sourceScale = density / GlassDefaults.SourceDensity
    val reach = (shadow.radius * sourceScale).fastCoerceAtLeast(1f)
    val offsetX = shadow.offsetX * sourceScale
    val offsetY = shadow.offsetY * sourceScale
    val brush = if (brushCache != null) {
        brushCache.obtain(this, shape, alpha, shadow = shadow) { ts, te, be, bs ->
            buildGlassShadowBrush(shape, ts, te, be, bs, shadow, alpha, reach, offsetX, offsetY)
        }
    } else {
        buildGlassShadowBrush(
            shape,
            shape.topStart.toPx(size, this),
            shape.topEnd.toPx(size, this),
            shape.bottomEnd.toPx(size, this),
            shape.bottomStart.toPx(size, this),
            shadow,
            alpha,
            reach,
            offsetX,
            offsetY,
        )
    }

    drawRect(
        brush = brush,
        topLeft = Offset(-reach + offsetX, -reach + offsetY),
        size = Size(size.width + reach * 2f, size.height + reach * 2f),
    )
}

/**
 * Creates an unshared [RuntimeShader] for [drawGlassShadowForSize] so an offscreen cached
 * [androidx.compose.ui.graphics.layer.GraphicsLayer] owns its own uniform state on platforms with
 * mutable [RuntimeShader] instances (Android).
 */
fun createGlassShadowShader(): RuntimeShader = RuntimeShader(GLASS_SHADOW_SHADER)

/**
 * Draws [shadow] for a surface of [componentSize] at [alpha] without reading [DrawScope.size],
 * enabling callers to record the shadow into an expanded offscreen layer.
 */
fun DrawScope.drawGlassShadowForSize(
    componentSize: Size,
    shape: GlassShape,
    shadow: GlassShadow,
    alpha: Float = 1f,
    shader: RuntimeShader? = null,
) {
    if (alpha <= 0f || !(componentSize.width > 0f && componentSize.height > 0f)) return
    if (!isRuntimeShaderSupported()) return

    val sourceScale = density / GlassDefaults.SourceDensity
    val reach = (shadow.radius * sourceScale).fastCoerceAtLeast(1f)
    val offsetX = shadow.offsetX * sourceScale
    val offsetY = shadow.offsetY * sourceScale
    val brush = buildGlassShadowBrush(
        shape = shape,
        componentSize = componentSize,
        topStart = shape.topStart.toPx(componentSize, this),
        topEnd = shape.topEnd.toPx(componentSize, this),
        bottomEnd = shape.bottomEnd.toPx(componentSize, this),
        bottomStart = shape.bottomStart.toPx(componentSize, this),
        shadow = shadow,
        alpha = alpha,
        reach = reach,
        offsetX = offsetX,
        offsetY = offsetY,
        shader = shader,
    )
    drawRect(
        brush = brush,
        topLeft = Offset(-reach + offsetX, -reach + offsetY),
        size = Size(componentSize.width + reach * 2f, componentSize.height + reach * 2f),
    )
}

private fun DrawScope.buildGlassShadowBrush(
    shape: GlassShape,
    topStart: Float,
    topEnd: Float,
    bottomEnd: Float,
    bottomStart: Float,
    shadow: GlassShadow,
    alpha: Float,
    reach: Float,
    offsetX: Float,
    offsetY: Float,
    componentSize: Size = size,
    shader: RuntimeShader? = null,
): ShaderBrush {
    val targetShader = shader ?: sharedShaderCache.obtainRuntimeShader(GLASS_SHADOW_SHADER_KEY, GLASS_SHADOW_SHADER)
    targetShader.setGlassSilhouetteRadiiUniforms(shape.cornerDirection(layoutDirection), componentSize, topStart, topEnd, bottomEnd, bottomStart, shape.extension)
    targetShader.setFloatUniform("in_shadowOffset", offsetX, offsetY)
    targetShader.setFloatUniform("in_shadowShape", reach, shadow.dispersion)
    val color = shadow.color
    targetShader.setFloatUniform(
        "in_shadowColor",
        color.red,
        color.green,
        color.blue,
        color.alpha * alpha,
    )
    return targetShader.asBrush()
}

/**
 * Sets the uniforms for [MaterialAgsl.SilhouetteSdf] at [scale].
 * The blend reaches its maximum at [GlassDefaults.Extension].
 */
fun RuntimeShader.setSilhouetteUniforms(
    shape: GlassShape,
    layoutDirection: LayoutDirection,
    size: Size,
    density: Density,
    scale: Float = 1f,
) = setSilhouetteRadiiUniforms(
    shape.cornerDirection(layoutDirection),
    size,
    shape.topStart.toPx(size, density),
    shape.topEnd.toPx(size, density),
    shape.bottomEnd.toPx(size, density),
    shape.bottomStart.toPx(size, density),
    smoothing = (shape.extension - 1f) / (GlassDefaults.Extension - 1f),
    scale = scale,
)

/**
 * Sets the uniforms for [MaterialAgsl.GlassSilhouetteSdf] using the resolved corners of [shape].
 * Pass the component's unscaled pixel [size]. A positive [scale] specifies the number of source
 * pixels per shader unit, so coordinates and distances use the same units as `size / scale`.
 */
fun RuntimeShader.setGlassSilhouetteUniforms(
    shape: GlassShape,
    layoutDirection: LayoutDirection,
    size: Size,
    density: Density,
    scale: Float = 1f,
) = setGlassSilhouetteRadiiUniforms(
    shape.cornerDirection(layoutDirection),
    size,
    shape.topStart.toPx(size, density),
    shape.topEnd.toPx(size, density),
    shape.bottomEnd.toPx(size, density),
    shape.bottomStart.toPx(size, density),
    shape.extension,
    scale,
)

internal fun RuntimeShader.setSilhouetteRadiiUniforms(
    layoutDirection: LayoutDirection,
    size: Size,
    start: Float,
    end: Float,
    bottomEnd: Float,
    bottomStart: Float,
    smoothing: Float,
    scale: Float = 1f,
) {
    val halfMin = min(size.width, size.height) * 0.5f
    val isLtr = layoutDirection == LayoutDirection.Ltr
    setFloatUniform("in_size", size.width / scale, size.height / scale)
    setFloatUniform(
        "in_radii",
        (if (isLtr) start else end).fastCoerceIn(0f, halfMin) / scale,
        (if (isLtr) end else start).fastCoerceIn(0f, halfMin) / scale,
        (if (isLtr) bottomEnd else bottomStart).fastCoerceIn(0f, halfMin) / scale,
        (if (isLtr) bottomStart else bottomEnd).fastCoerceIn(0f, halfMin) / scale,
    )
    setFloatUniform("in_smoothing", smoothing.fastCoerceIn(0f, 1f))
}

internal fun RuntimeShader.setGlassSilhouetteRadiiUniforms(
    layoutDirection: LayoutDirection,
    size: Size,
    start: Float,
    end: Float,
    bottomEnd: Float,
    bottomStart: Float,
    extension: Float,
    scale: Float = 1f,
) {
    val safeSize = Size(
        width = if (size.width > 0f) size.width else 0f,
        height = if (size.height > 0f) size.height else 0f,
    )
    val safeScale = if (scale > 0f) scale else 1f
    withNormalizedGlassRadii(safeSize, start, end, bottomEnd, bottomStart) { ts, te, be, bs ->
        val isLtr = layoutDirection == LayoutDirection.Ltr
        val topLeft = if (isLtr) ts else te
        val topRight = if (isLtr) te else ts
        val bottomRight = if (isLtr) be else bs
        val bottomLeft = if (isLtr) bs else be
        setFloatUniform("in_size", safeSize.width / safeScale, safeSize.height / safeScale)
        // Stroke culling and bevel normals read these radii even for smooth corners.
        setFloatUniform("in_radii", topLeft / safeScale, topRight / safeScale, bottomRight / safeScale, bottomLeft / safeScale)
        if (extension <= 1f || !hasExtendedGlassCorners(safeSize, ts, te, be, bs)) {
            setFloatUniform("in_smoothing", 0f)
        } else {
            setFloatUniform("in_smoothing", 1f)
            val halfWidth = safeSize.width * 0.5f
            val halfHeight = safeSize.height * 0.5f
            val fullSmoothing = squircleSmoothingForExtension(extension)
            setGlassCorner("in_topLeft", topLeft, halfWidth, halfHeight, extension, fullSmoothing, safeScale)
            setGlassCorner("in_topRight", topRight, halfWidth, halfHeight, extension, fullSmoothing, safeScale)
            setGlassCorner("in_bottomRight", bottomRight, halfWidth, halfHeight, extension, fullSmoothing, safeScale)
            setGlassCorner("in_bottomLeft", bottomLeft, halfWidth, halfHeight, extension, fullSmoothing, safeScale)
        }
    }
}

private fun RuntimeShader.setGlassCorner(
    name: String,
    radius: Float,
    halfWidth: Float,
    halfHeight: Float,
    extension: Float,
    smoothing: Float,
    scale: Float,
) = withSquircleCorner(halfWidth, halfHeight, radius, extension, smoothing) { width, height, smoothingX, smoothingY ->
    setFloatUniform(name, width / scale, height / scale, smoothingX, smoothingY)
}
