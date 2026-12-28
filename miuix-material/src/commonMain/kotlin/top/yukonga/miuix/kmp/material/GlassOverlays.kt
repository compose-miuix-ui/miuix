// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.material

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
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
import top.yukonga.miuix.kmp.material.internal.drawPerimeterShaderRects
import top.yukonga.miuix.kmp.material.internal.edgeStrokeBandPx
import top.yukonga.miuix.kmp.material.internal.glassEdgeShader
import top.yukonga.miuix.kmp.material.internal.setEdgeStrokeUniforms
import top.yukonga.miuix.kmp.material.internal.sharedShaderCache
import top.yukonga.miuix.kmp.material.internal.squircleCornerSpan
import top.yukonga.miuix.kmp.material.internal.squircleSmoothingForExtension
import top.yukonga.miuix.kmp.material.internal.withSquircleCorner
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.min

/**
 * Single-slot cache for glass overlay draw state: immutable Skiko [ShaderBrush] snapshots from
 * [RuntimeShader.asBrush], resolved [Outline]s for analytic fills, tint [ColorFilter]s, and
 * reusable shadow [Paint] instances. On Android (`!isRuntimeShaderBrushImmutable()`), shader brush
 * caching is skipped because shared shaders mutate in place.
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
    private var outlineWidth = Float.NaN
    private var outlineHeight = Float.NaN
    private var outlineDensity = Float.NaN
    private var outlineDirection: LayoutDirection? = null
    private var outlineShape: GlassShape? = null
    private var cachedOutline: Outline? = null
    private var tintColor = Color.Unspecified
    private var cachedTintFilter: ColorFilter? = null
    internal var shadowSolidPaint: Paint? = null
    internal var shadowShaderPaint: Paint? = null

    internal fun obtainTintFilter(color: Color): ColorFilter {
        val cached = cachedTintFilter
        if (cached != null && tintColor == color) return cached
        return ColorFilter.tint(color).also {
            tintColor = color
            cachedTintFilter = it
        }
    }

    internal fun obtainOutline(scope: DrawScope, shape: GlassShape): Outline {
        val size = scope.size
        val direction = shape.cornerDirection(scope.layoutDirection)
        val cached = cachedOutline
        if (cached != null &&
            outlineWidth == size.width &&
            outlineHeight == size.height &&
            outlineDensity == scope.density &&
            outlineDirection == direction &&
            outlineShape == shape
        ) {
            return cached
        }
        return shape.createOutline(size, scope.layoutDirection, scope).also {
            outlineWidth = size.width
            outlineHeight = size.height
            outlineDensity = scope.density
            outlineDirection = direction
            outlineShape = shape
            cachedOutline = it
        }
    }

    internal inline fun obtain(
        scope: DrawScope,
        shape: CornerBasedShape,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        alpha: Float,
        surface: Color = Color.Unspecified,
        stroke: EdgeStroke? = null,
        style: GlassStyle? = null,
        shadow: GlassShadow? = null,
        fused: Boolean = false,
        build: () -> ShaderBrush,
    ): ShaderBrush {
        val size = scope.size
        if (!isRuntimeShaderBrushImmutable()) {
            return build()
        }
        val direction = shape.effectiveCornerDirection(scope.layoutDirection)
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
        return build().also {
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

    val ts = shape.topStart.toPx(size, this)
    val te = shape.topEnd.toPx(size, this)
    val be = shape.bottomEnd.toPx(size, this)
    val bs = shape.bottomStart.toPx(size, this)
    val edge = rimEdgePx(style)
    // On Skiko, keep shader alpha at 1f so alpha animations reuse the cached immutable ShaderBrush.
    val decoupleAlpha = isRuntimeShaderBrushImmutable() && brushCache != null && alpha <= 1f
    val shaderAlpha = if (decoupleAlpha) 1f else alpha
    val paintAlpha = if (decoupleAlpha) alpha else 1f
    val brush = if (brushCache != null) {
        brushCache.obtain(this, shape, ts, te, be, bs, shaderAlpha, surface = surface, style = style) {
            buildGlassRimBrush(shape, ts, te, be, bs, style, surface, shaderAlpha, edge)
        }
    } else {
        buildGlassRimBrush(shape, ts, te, be, bs, style, surface, shaderAlpha, edge)
    }
    drawPerimeterShaderRects(
        brush = brush,
        blendMode = BlendMode.Plus,
        shape = shape,
        topStart = ts,
        topEnd = te,
        bottomEnd = be,
        bottomStart = bs,
        straightBandPx = rimBandPx(edge),
        alpha = paintAlpha,
    )
}

private fun DrawScope.rimEdgePx(style: GlassStyle): Float = (style.edge.width * density / GlassDefaults.SourceDensity)
    .fastCoerceAtLeast(1f)
    .fastCoerceAtMost(size.minDimension * 0.5f)

private fun rimBandPx(edge: Float): Float = maxOf(edge * 0.33f, 1f) * 0.85f

private fun DrawScope.buildGlassRimBrush(
    shape: GlassShape,
    topStart: Float,
    topEnd: Float,
    bottomEnd: Float,
    bottomStart: Float,
    style: GlassStyle,
    surface: Color,
    alpha: Float,
    edge: Float,
): ShaderBrush {
    val shader = sharedShaderCache.obtainRuntimeShader(GLASS_RIM_SHADER_KEY, GLASS_RIM_SHADER)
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

    val ts = shape.topStart.toPx(size, this)
    val te = shape.topEnd.toPx(size, this)
    val be = shape.bottomEnd.toPx(size, this)
    val bs = shape.bottomStart.toPx(size, this)
    val edge = rimEdgePx(style)
    val brush = if (brushCache != null) {
        brushCache.obtain(this, shape, ts, te, be, bs, alpha, surface = surface, stroke = stroke, style = style, fused = true) {
            buildGlassEdgeBrush(shape, ts, te, be, bs, stroke, style, surface, alpha, edge)
        }
    } else {
        buildGlassEdgeBrush(shape, ts, te, be, bs, stroke, style, surface, alpha, edge)
    }
    drawPerimeterShaderRects(
        brush = brush,
        blendMode = BlendMode.Plus,
        shape = shape,
        topStart = ts,
        topEnd = te,
        bottomEnd = be,
        bottomStart = bs,
        straightBandPx = maxOf(rimBandPx(edge), edgeStrokeBandPx(stroke)),
    )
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
    edge: Float,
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
    val ts = shape.topStart.toPx(size, this)
    val te = shape.topEnd.toPx(size, this)
    val be = shape.bottomEnd.toPx(size, this)
    val bs = shape.bottomStart.toPx(size, this)
    val brush = obtainGlassMaskBrush(shape, ts, te, be, bs, brushCache)
    drawRect(brush = brush, blendMode = BlendMode.DstIn)
}

/** Fills [shape] with [color] using the silhouette shader on Android, or a cached convex outline on Skiko. */
@InternalGraphicsResourceApi
fun DrawScope.drawGlassFill(shape: GlassShape, color: Color, brushCache: ShaderBrushCache) {
    if (color.alpha <= 0f || !(size.width > 0f && size.height > 0f)) return
    if (!isRuntimeShaderSupported() || prefersAnalyticPathRendering() || shape.extension <= 1f) {
        drawOutline(brushCache.obtainOutline(this, shape), color)
        return
    }
    val ts = shape.topStart.toPx(size, this)
    val te = shape.topEnd.toPx(size, this)
    val be = shape.bottomEnd.toPx(size, this)
    val bs = shape.bottomStart.toPx(size, this)
    val continuous = withNormalizedGlassRadii(size, ts, te, be, bs) { r0, r1, r2, r3 ->
        hasExtendedGlassCorners(size, r0, r1, r2, r3)
    }
    if (!continuous) {
        drawOutline(brushCache.obtainOutline(this, shape), color)
        return
    }
    drawRect(
        brush = obtainGlassMaskBrush(shape, ts, te, be, bs, brushCache),
        colorFilter = brushCache.obtainTintFilter(color),
    )
}

private fun DrawScope.obtainGlassMaskBrush(
    shape: GlassShape,
    topStart: Float,
    topEnd: Float,
    bottomEnd: Float,
    bottomStart: Float,
    brushCache: ShaderBrushCache?,
): ShaderBrush = if (brushCache != null) {
    brushCache.obtain(this, shape, topStart, topEnd, bottomEnd, bottomStart, 1f) {
        buildGlassMaskBrush(shape, topStart, topEnd, bottomEnd, bottomStart)
    }
} else {
    buildGlassMaskBrush(shape, topStart, topEnd, bottomEnd, bottomStart)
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
) = drawGlassShadowImpl(
    componentSize = size,
    shape = shape,
    shadow = shadow,
    alpha = alpha,
    brushCache = brushCache,
    shader = null,
)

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
) = drawGlassShadowImpl(
    componentSize = componentSize,
    shape = shape,
    shadow = shadow,
    alpha = alpha,
    brushCache = null,
    shader = shader,
)

/**
 * Splits a shadow into its constant-color interior (`d <= 0`, drawn as a plain solid rect) and
 * four non-overlapping outer shader strips, avoiding per-pixel SDF + pow() inside the silhouette.
 * Draws with `isAntiAlias = false` so shared interior boundaries stay seam-free under fractional
 * offsets, scroll translations, or scales; outer edges already reach `alpha == 0` in the shader.
 */
private fun DrawScope.drawGlassShadowImpl(
    componentSize: Size,
    shape: GlassShape,
    shadow: GlassShadow,
    alpha: Float,
    brushCache: ShaderBrushCache?,
    shader: RuntimeShader?,
) {
    val w = componentSize.width
    val h = componentSize.height
    if (alpha <= 0f || !(w > 0f && h > 0f)) return
    if (!isRuntimeShaderSupported()) return

    val sourceScale = density / GlassDefaults.SourceDensity
    val reach = (shadow.radius * sourceScale).fastCoerceAtLeast(1f)
    val offsetX = shadow.offsetX * sourceScale
    val offsetY = shadow.offsetY * sourceScale
    val ts = shape.topStart.toPx(componentSize, this)
    val te = shape.topEnd.toPx(componentSize, this)
    val be = shape.bottomEnd.toPx(componentSize, this)
    val bs = shape.bottomStart.toPx(componentSize, this)
    // On Skiko, bake alpha = 1f into the immutable ShaderBrush and modulate via Paint.alpha so
    // fade animations reuse the cached shader without reallocating.
    val decoupleAlpha = isRuntimeShaderBrushImmutable() && brushCache != null
    val clampedAlpha = alpha.fastCoerceIn(0f, 1f)
    val shaderAlpha = if (decoupleAlpha) 1f else clampedAlpha
    val paintAlpha = if (decoupleAlpha) clampedAlpha else 1f
    val brush = if (brushCache != null) {
        brushCache.obtain(this, shape, ts, te, be, bs, shaderAlpha, shadow = shadow) {
            buildGlassShadowBrush(shape, ts, te, be, bs, shadow, shaderAlpha, reach, offsetX, offsetY, componentSize, shader)
        }
    } else {
        buildGlassShadowBrush(shape, ts, te, be, bs, shadow, shaderAlpha, reach, offsetX, offsetY, componentSize, shader)
    }

    val left = -reach + offsetX
    val top = -reach + offsetY
    val right = w + reach + offsetX
    val bottom = h + reach + offsetY

    val halfW = w * 0.5f
    val halfH = h * 0.5f
    var tl = 0f
    var tr = 0f
    var br = 0f
    var bl = 0f
    withPhysicalGlassRadii(componentSize, shape.cornerDirection(layoutDirection), ts, te, be, bs) { r0, r1, r2, r3 ->
        tl = r0
        tr = r1
        br = r2
        bl = r3
    }
    val ext = shape.extension
    fun cornerSpan(radius: Float, halfAxis: Float): Float {
        if (radius <= 0f) return 0f
        return ceil(squircleCornerSpan(radius, halfAxis, ext)).fastCoerceAtMost(halfAxis)
    }
    val leftInset = maxOf(cornerSpan(tl, halfW), cornerSpan(bl, halfW))
    val rightInset = maxOf(cornerSpan(tr, halfW), cornerSpan(br, halfW))
    val topInset = maxOf(cornerSpan(tl, halfH), cornerSpan(tr, halfH))
    val botInset = maxOf(cornerSpan(bl, halfH), cornerSpan(br, halfH))

    val hSpanW = (w - leftInset - rightInset).fastCoerceAtLeast(0f)
    val vSpanH = (h - topInset - botInset).fastCoerceAtLeast(0f)
    val hArea = hSpanW * h
    val vArea = w * vSpanH
    val solidL: Float
    val solidT: Float
    val solidR: Float
    val solidB: Float
    if (hArea >= vArea && hArea > 0f) {
        solidL = offsetX + leftInset
        solidT = offsetY
        solidR = offsetX + w - rightInset
        solidB = offsetY + h
    } else if (vArea > 0f) {
        solidL = offsetX
        solidT = offsetY + topInset
        solidR = offsetX + w
        solidB = offsetY + h - botInset
    } else {
        drawRect(
            brush = brush,
            topLeft = Offset(left, top),
            size = Size(right - left, bottom - top),
            alpha = paintAlpha,
        )
        return
    }

    val solidColor = shadow.color.copy(alpha = shadow.color.alpha * clampedAlpha)
    val brushSize = Size(right - left, bottom - top)
    drawIntoCanvas { canvas ->
        if (brushCache != null) {
            val solidPaint = (brushCache.shadowSolidPaint ?: Paint().apply { isAntiAlias = false }.also { brushCache.shadowSolidPaint = it }).apply {
                color = solidColor
            }
            val shaderPaint = brushCache.shadowShaderPaint ?: Paint().apply { isAntiAlias = false }.also { brushCache.shadowShaderPaint = it }
            brush.applyTo(brushSize, shaderPaint, paintAlpha)
            canvas.drawRect(solidL, solidT, solidR, solidB, solidPaint)
            canvas.drawRect(left, top, right, solidT, shaderPaint)
            canvas.drawRect(left, solidB, right, bottom, shaderPaint)
            canvas.drawRect(left, solidT, solidL, solidB, shaderPaint)
            canvas.drawRect(solidR, solidT, right, solidB, shaderPaint)
        } else {
            val paint = Paint().apply {
                isAntiAlias = false
                color = solidColor
            }
            canvas.drawRect(solidL, solidT, solidR, solidB, paint)
            brush.applyTo(brushSize, paint, paintAlpha)
            canvas.drawRect(left, top, right, solidT, paint)
            canvas.drawRect(left, solidB, right, bottom, paint)
            canvas.drawRect(left, solidT, solidL, solidB, paint)
            canvas.drawRect(solidR, solidT, right, solidB, paint)
        }
    }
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
    withPhysicalGlassRadii(safeSize, layoutDirection, start, end, bottomEnd, bottomStart) { topLeft, topRight, bottomRight, bottomLeft ->
        setFloatUniform("in_size", safeSize.width / safeScale, safeSize.height / safeScale)
        // Stroke culling and bevel normals read these radii even for smooth corners.
        setFloatUniform("in_radii", topLeft / safeScale, topRight / safeScale, bottomRight / safeScale, bottomLeft / safeScale)
        if (extension <= 1f || !hasExtendedGlassCorners(safeSize, topLeft, topRight, bottomRight, bottomLeft)) {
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
