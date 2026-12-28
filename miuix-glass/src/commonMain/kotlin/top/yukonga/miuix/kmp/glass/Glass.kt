// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.requireGraphicsContext
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.fastCoerceAtLeast
import androidx.compose.ui.util.fastCoerceIn
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.BackdropEffectScope
import top.yukonga.miuix.kmp.blur.BackdropPipeline
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.blurBackdrop
import top.yukonga.miuix.kmp.blur.drawBackdrop
import top.yukonga.miuix.kmp.blur.effectShaderCache
import top.yukonga.miuix.kmp.blur.inlineStackDitherCoeff
import top.yukonga.miuix.kmp.blur.noiseDither
import top.yukonga.miuix.kmp.blur.pointwiseEffect
import top.yukonga.miuix.kmp.glass.internal.buildColorBlendEffect
import top.yukonga.miuix.kmp.glass.internal.glassEffect
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassColorBlendMode
import top.yukonga.miuix.kmp.material.GlassColorLayer
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassInner
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassShadow
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.GlassStyle
import top.yukonga.miuix.kmp.material.GlassStyles
import top.yukonga.miuix.kmp.material.RuntimeShader
import top.yukonga.miuix.kmp.material.RuntimeShaderCache
import top.yukonga.miuix.kmp.material.ShaderBrushCache
import top.yukonga.miuix.kmp.material.createGlassShadowShader
import top.yukonga.miuix.kmp.material.drawEdgeStroke
import top.yukonga.miuix.kmp.material.drawGlassEdge
import top.yukonga.miuix.kmp.material.drawGlassRim
import top.yukonga.miuix.kmp.material.drawGlassShadow
import top.yukonga.miuix.kmp.material.drawGlassShadowForSize
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.material.internal.awaitGraphicsResourceRefresh
import top.yukonga.miuix.kmp.material.internal.graphicsResourceGeneration
import top.yukonga.miuix.kmp.material.internal.graphicsResourceLifecycle
import top.yukonga.miuix.kmp.material.internal.observeGraphicsResourceResets
import top.yukonga.miuix.kmp.material.isOffscreenLayerCached
import top.yukonga.miuix.kmp.material.isRuntimeShaderBrushImmutable
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import top.yukonga.miuix.kmp.squircle.rememberSquircleShape
import top.yukonga.miuix.kmp.squircle.withSquircleCorners
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.ceil
import androidx.compose.ui.graphics.layer.CompositingStrategy as LayerCompositingStrategy

/**
 * Applies a glass surface over [backdrop].
 *
 * Glass isolates the shaded rim and non-[BlendMode.SrcOver] content and stroke blends. To confine
 * a child blend such as [BlendMode.Clear] to the surface explicitly, place an offscreen graphics
 * layer before this modifier.
 *
 * @param backdrop Content behind the glass. This modifier must be outside the subtree recorded by
 *   the backdrop; placing it inside creates a sampling cycle.
 * @param shape Surface silhouette used for clipping, [stroke], and rendering geometry. Its
 *   corners follow the current squircle setting.
 * @param style Glass appearance. Use a predefined style from [GlassStyles] or [GlassDefaults.Style].
 * @param alpha Opacity multiplier for colour layers, shading, and stroke.
 * @param tint Overrides [GlassInner.tint]. Its alpha replaces the style tint strength.
 *   [Color.Unspecified] retains the style tint.
 * @param material Surface body: blur radius and colour layers. Its blur radius overrides [style].
 *   `null` uses the blurred backdrop as the body.
 * @param noiseCoefficient Noise dithering coefficient for backdrop blur. 0 disables dithering.
 * @param stroke Optional bloom stroke along the silhouette. `null` disables it.
 * @param contentBlendMode Blend mode for content drawn over the glass.
 * @param enabled Whether the glass effect is active. When false, content draws without it.
 * @param shading Whether to refract and shade the backdrop. Use `false` for bars and menus whose
 *   body is supplied by [material].
 */
fun Modifier.glass(
    backdrop: Backdrop,
    shape: GlassShape,
    style: GlassStyle = GlassDefaults.Style,
    alpha: Float = 1f,
    tint: Color = Color.Unspecified,
    material: GlassMaterial? = null,
    noiseCoefficient: Float = GlassDefaults.NoiseCoefficient,
    stroke: EdgeStroke? = null,
    contentBlendMode: BlendMode = BlendMode.SrcOver,
    enabled: Boolean = true,
    shading: Boolean = true,
): Modifier = withGlassCorners(
    shape,
    "top.yukonga.miuix.kmp.glass.glass",
    backdrop,
    style,
    alpha,
    tint,
    material,
    noiseCoefficient,
    stroke,
    contentBlendMode,
    enabled,
    shading,
) { resolvedShape ->
    glassImpl(
        backdrop = backdrop,
        shape = resolvedShape,
        style = style,
        alpha = alpha,
        tint = tint,
        material = material,
        underlayMaterial = null,
        noiseCoefficient = noiseCoefficient,
        stroke = stroke,
        contentBlendMode = contentBlendMode,
        enabled = enabled,
        shading = shading,
    )
}

/**
 * Applies a glass surface over [backdrop], reading [stroke] during the draw phase so animated or
 * sensor-driven strokes do not trigger recomposition or rebuild backdrop blur effects.
 */
fun Modifier.glass(
    backdrop: Backdrop,
    shape: GlassShape,
    style: GlassStyle = GlassDefaults.Style,
    alpha: Float = 1f,
    tint: Color = Color.Unspecified,
    material: GlassMaterial? = null,
    noiseCoefficient: Float = GlassDefaults.NoiseCoefficient,
    stroke: () -> EdgeStroke?,
    contentBlendMode: BlendMode = BlendMode.SrcOver,
    enabled: Boolean = true,
    shading: Boolean = true,
): Modifier = withGlassCorners(
    shape,
    "top.yukonga.miuix.kmp.glass.glassDeferredStroke",
    backdrop,
    style,
    alpha,
    tint,
    material,
    noiseCoefficient,
    stroke,
    contentBlendMode,
    enabled,
    shading,
) { resolvedShape ->
    glassImpl(
        backdrop = backdrop,
        shape = resolvedShape,
        style = style,
        alpha = alpha,
        tint = tint,
        material = material,
        underlayMaterial = null,
        noiseCoefficient = noiseCoefficient,
        stroke = null,
        strokeProvider = stroke,
        contentBlendMode = contentBlendMode,
        enabled = enabled,
        shading = shading,
    )
}

/** Applies a child material over an action bar's blurred and colour-treated surface. */
internal fun Modifier.glassOnActionBar(
    backdrop: Backdrop,
    shape: GlassShape,
    style: GlassStyle,
    alpha: Float,
    material: GlassMaterial?,
    underlayMaterial: GlassMaterial,
    stroke: EdgeStroke?,
    enabled: Boolean = true,
): Modifier = withGlassCorners(
    shape,
    "top.yukonga.miuix.kmp.glass.glassOnActionBar",
    backdrop,
    style,
    alpha,
    material,
    underlayMaterial,
    stroke,
    enabled,
) { resolvedShape ->
    glassImpl(
        backdrop = backdrop,
        shape = resolvedShape,
        style = style,
        alpha = alpha,
        tint = Color.Unspecified,
        material = material,
        underlayMaterial = underlayMaterial,
        noiseCoefficient = GlassDefaults.NoiseCoefficient,
        stroke = stroke,
        contentBlendMode = BlendMode.SrcOver,
        enabled = enabled,
        shading = false,
    )
}

// Resolve the CompositionLocal at the target layout without making modifier factories composable.
// [keys] must list every value [build] captures, so equal inputs keep the modifier equal.
@Suppress("ktlint:compose:modifier-composed-check")
internal fun Modifier.withGlassCorners(
    shape: GlassShape,
    name: String,
    vararg keys: Any?,
    build: Modifier.(GlassShape) -> Modifier,
): Modifier = if (shape.extension == 1f) {
    then(Modifier.build(shape))
} else {
    composed(name, shape, *keys) { build(rememberSquircleShape(shape)) }
}

internal fun Modifier.glassImpl(
    backdrop: Backdrop,
    shape: GlassShape,
    style: GlassStyle = GlassDefaults.Style,
    alpha: Float = 1f,
    tint: Color = Color.Unspecified,
    material: GlassMaterial? = null,
    underlayMaterial: GlassMaterial? = null,
    noiseCoefficient: Float = GlassDefaults.NoiseCoefficient,
    stroke: EdgeStroke? = null,
    strokeProvider: (() -> EdgeStroke?)? = null,
    contentBlendMode: BlendMode = BlendMode.SrcOver,
    enabled: Boolean = true,
    shading: Boolean = true,
): Modifier = drawBackdrop(
    backdrop = backdrop,
    pipeline = GlassPipeline(
        glassShape = shape,
        style = style,
        alpha = alpha,
        tint = tint,
        material = material,
        underlayMaterial = underlayMaterial,
        noiseCoefficient = noiseCoefficient,
        stroke = stroke,
        strokeProvider = strokeProvider,
        shading = shading,
    ),
    contentBlendMode = contentBlendMode,
    enabled = enabled,
)

/**
 * Glass pipeline as a value: equal inputs keep the backdrop node, so a recomposition no longer
 * rebuilds the blur, colour and shading passes.
 */
private class GlassPipeline(
    private val glassShape: GlassShape,
    private val style: GlassStyle,
    private val alpha: Float,
    private val tint: Color,
    private val material: GlassMaterial?,
    private val underlayMaterial: GlassMaterial?,
    private val noiseCoefficient: Float,
    private val stroke: EdgeStroke?,
    private val strokeProvider: (() -> EdgeStroke?)?,
    private val shading: Boolean,
) : BackdropPipeline {

    private var cachedBlendEffect: RenderEffect? = null
    private var cachedBlendDitherCoeff = Float.NaN
    private var cachedBlendEffectGeneration = 0L
    private var cachedBlendShaderCache: RuntimeShaderCache? = null
    private var edgeBrushCache: ShaderBrushCache? = null
    private var rimBrushCache: ShaderBrushCache? = null

    private fun obtainEdgeBrushCache(): ShaderBrushCache? = if (isRuntimeShaderBrushImmutable()) {
        edgeBrushCache ?: ShaderBrushCache().also { edgeBrushCache = it }
    } else {
        null
    }

    private fun obtainRimBrushCache(): ShaderBrushCache? = if (isRuntimeShaderBrushImmutable()) {
        rimBrushCache ?: ShaderBrushCache().also { rimBrushCache = it }
    } else {
        null
    }

    override val shape: Shape get() = glassShape

    @OptIn(InternalGraphicsResourceApi::class)
    override fun configureEffects(scope: BackdropEffectScope) {
        val generation = graphicsResourceGeneration
        val shaderCache = scope.effectShaderCache
        if (cachedBlendEffectGeneration != generation || cachedBlendShaderCache !== shaderCache) {
            cachedBlendEffect = null
            cachedBlendDitherCoeff = Float.NaN
            cachedBlendEffectGeneration = generation
            cachedBlendShaderCache = shaderCache
        }
        with(scope) {
            noiseDither(this@GlassPipeline.noiseCoefficient)
            val radiusDp = material?.blurRadius?.value ?: (style.blur.small / GlassDefaults.SourceDensity)
            val radius = radiusDp.fastCoerceIn(0f, BlurDefaults.MaxBlurRadius) * density
            val hasColorBlend = underlayMaterial != null || material != null
            // Refraction and wide tint taps must see the entire backdrop.
            blurBackdrop(
                radius = radius,
                fitFullBackdrop = shading,
                foldStackDither = !shading && !hasColorBlend,
            )
            if (hasColorBlend) {
                val blendDither = if (!shading) inlineStackDitherCoeff() else 0f
                val blend = if (cachedBlendEffect != null && cachedBlendDitherCoeff == blendDither) {
                    cachedBlendEffect
                } else {
                    buildColorBlendEffect(
                        material = material,
                        alpha = alpha,
                        underlayMaterial = underlayMaterial,
                        ditherCoeff = blendDither,
                    ).also {
                        cachedBlendEffect = it
                        cachedBlendDitherCoeff = blendDither
                    }
                }
                if (blend != null) pointwiseEffect(blend, inlineDitherApplied = blendDither > 0f)
            }
            if (shading) {
                glassEffect(style, glassShape, alpha, tint, foldStackDither = true)
            }
        }
    }

    private val drawsRim = shading && alpha > 0f && style.background.unShade < 0.999f

    override val requiresOffscreenCompositing: Boolean
        get() = drawsRim || requiresStrokeIsolation(strokeProvider?.invoke() ?: stroke)

    override fun drawFront(scope: DrawScope) {
        with(scope) {
            val current = strokeProvider?.invoke() ?: stroke
            if (current != null && shading && current.width.value > 0f && current.blendMode == BlendMode.Plus) {
                drawGlassEdge(
                    shape = glassShape,
                    stroke = current,
                    style = style,
                    surface = if (tint.isSpecified) tint else style.inner.tint,
                    alpha = alpha,
                    brushCache = obtainEdgeBrushCache(),
                )
            } else {
                if (current != null) drawEdgeStroke(glassShape, current, alpha, brushCache = obtainEdgeBrushCache())
                if (drawsRim) {
                    drawGlassRim(glassShape, style, if (tint.isSpecified) tint else style.inner.tint, alpha, brushCache = obtainRimBrushCache())
                }
            }
        }
    }

    override fun hasSameBackdropEffects(other: BackdropPipeline): Boolean = other is GlassPipeline &&
        other.glassShape == glassShape &&
        other.style == style &&
        other.alpha == alpha &&
        other.tint == tint &&
        other.material == material &&
        other.underlayMaterial == underlayMaterial &&
        other.noiseCoefficient == noiseCoefficient &&
        other.shading == shading

    override fun equals(other: Any?): Boolean = other is GlassPipeline &&
        other.glassShape == glassShape &&
        other.style == style &&
        other.alpha == alpha &&
        other.tint == tint &&
        other.material == material &&
        other.underlayMaterial == underlayMaterial &&
        other.noiseCoefficient == noiseCoefficient &&
        other.stroke == stroke &&
        other.strokeProvider === strokeProvider &&
        other.shading == shading

    override fun hashCode(): Int {
        var result = glassShape.hashCode()
        result = 31 * result + style.hashCode()
        result = 31 * result + alpha.hashCode()
        result = 31 * result + tint.hashCode()
        result = 31 * result + material.hashCode()
        result = 31 * result + underlayMaterial.hashCode()
        result = 31 * result + noiseCoefficient.hashCode()
        result = 31 * result + stroke.hashCode()
        result = 31 * result + (strokeProvider?.hashCode() ?: 0)
        result = 31 * result + shading.hashCode()
        return result
    }
}

/**
 * Draws [shadow] beneath this composable using [shape].
 *
 * @param shape Shadow silhouette. Use the same shape as the corresponding [glass] surface.
 * @param shadow Shadow configuration. Use a value from [GlassShadows], or `null` to disable it.
 * @param alpha Opacity multiplier for the shadow.
 */
@OptIn(InternalGraphicsResourceApi::class)
fun Modifier.glassShadow(
    shape: GlassShape,
    shadow: GlassShadow? = GlassShadows.Regular,
    alpha: Float = 1f,
): Modifier = when {
    shadow == null -> this
    isRuntimeShaderSupported() -> this then GlassShadowElement(shape, shadow, alpha)
    else -> fallbackGlassShadow(shape.withCircularCorners(), shadow) { alpha }
}

@OptIn(InternalGraphicsResourceApi::class)
internal fun Modifier.glassShadow(
    shape: GlassShape,
    shadow: GlassShadow?,
    alpha: () -> Float,
): Modifier = when {
    shadow == null -> this
    isRuntimeShaderSupported() -> this then DeferredGlassShadowElement(shape, shadow, alpha)
    else -> fallbackGlassShadow(shape.withCircularCorners(), shadow, alpha)
}

private class GlassShadowElement(
    val shape: GlassShape,
    val shadow: GlassShadow,
    val alpha: Float,
) : ModifierNodeElement<GlassShadowNode>() {
    override fun create(): GlassShadowNode = GlassShadowNode(shape, shadow, alpha)

    override fun update(node: GlassShadowNode) {
        node.shape = shape
        node.shadow = shadow
        node.alpha = alpha
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "glassShadow"
        properties["shape"] = shape
        properties["shadow"] = shadow
        properties["alpha"] = alpha
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GlassShadowElement) return false
        return shape == other.shape && shadow == other.shadow && alpha == other.alpha
    }

    override fun hashCode(): Int {
        var result = shape.hashCode()
        result = 31 * result + shadow.hashCode()
        result = 31 * result + alpha.hashCode()
        return result
    }
}

private class CachedGlassShadowDrawer {
    private var brushCache: ShaderBrushCache? = null
    private var layer: GraphicsLayer? = null
    private var ownedShader: RuntimeShader? = null
    private var cachedSize = Size.Unspecified
    private var cachedDensity = Float.NaN
    private var cachedLayoutDirection: LayoutDirection? = null
    private var cachedShape: GlassShape? = null
    private var cachedShadow: GlassShadow? = null
    private var topLeftX = 0f
    private var topLeftY = 0f
    private var recordTranslateX = 0f
    private var recordTranslateY = 0f

    // GraphicsLayer retains this lambda and may re-invoke it to recreate a discarded DisplayList
    // (e.g. after alpha == 0 or memory trim), so it must read durable cached fields, not transient ones.
    private val recordBlock: DrawScope.() -> Unit = {
        val shape = cachedShape
        val shadow = cachedShadow
        val size = cachedSize
        if (shape != null && shadow != null && size != Size.Unspecified) {
            val shader = ownedShader ?: createGlassShadowShader().also { ownedShader = it }
            translate(recordTranslateX, recordTranslateY) {
                drawGlassShadowForSize(
                    componentSize = size,
                    shape = shape,
                    shadow = shadow,
                    alpha = 1f,
                    shader = shader,
                )
            }
        }
    }

    fun draw(
        node: DelegatableNode,
        scope: DrawScope,
        shape: GlassShape,
        shadow: GlassShadow,
        alpha: Float,
    ) {
        val clampedAlpha = alpha.fastCoerceIn(0f, 1f)
        val size = scope.size
        if (clampedAlpha <= 0f || size.width <= 0f || size.height <= 0f) return
        // Skiko replays Offscreen layers via saveLayer without FBO caching; draw the cached brush directly.
        @OptIn(InternalGraphicsResourceApi::class)
        if (!isOffscreenLayerCached()) {
            val cache = brushCache ?: ShaderBrushCache().also { brushCache = it }
            scope.drawGlassShadow(shape, shadow, clampedAlpha, cache)
            return
        }

        val needsRecord = layer == null ||
            cachedSize != size ||
            cachedDensity != scope.density ||
            cachedLayoutDirection != scope.layoutDirection ||
            cachedShape != shape ||
            cachedShadow != shadow

        val target = layer ?: node.requireGraphicsContext().createGraphicsLayer().apply {
            compositingStrategy = LayerCompositingStrategy.Offscreen
        }.also { layer = it }
        if (needsRecord) {
            val sourceScale = scope.density / GlassDefaults.SourceDensity
            val reach = (shadow.radius * sourceScale).fastCoerceAtLeast(1f)
            val offsetX = shadow.offsetX * sourceScale
            val offsetY = shadow.offsetY * sourceScale
            topLeftX = -reach + offsetX
            topLeftY = -reach + offsetY
            recordTranslateX = reach - offsetX
            recordTranslateY = reach - offsetY
            val layerSize = IntSize(
                ceil(size.width + reach * 2f).toInt().fastCoerceAtLeast(1),
                ceil(size.height + reach * 2f).toInt().fastCoerceAtLeast(1),
            )
            cachedSize = size
            cachedDensity = scope.density
            cachedLayoutDirection = scope.layoutDirection
            cachedShape = shape
            cachedShadow = shadow
            target.record(scope, scope.layoutDirection, layerSize, recordBlock)
        }
        target.alpha = clampedAlpha
        scope.translate(topLeftX, topLeftY) {
            drawLayer(target)
        }
    }

    fun release(node: DelegatableNode) {
        brushCache = null
        layer?.let { node.requireGraphicsContext().releaseGraphicsLayer(it) }
        layer = null
        ownedShader = null
        cachedSize = Size.Unspecified
        cachedDensity = Float.NaN
        cachedLayoutDirection = null
        cachedShape = null
        cachedShadow = null
    }
}

private class GlassShadowNode(
    var shape: GlassShape,
    var shadow: GlassShadow,
    var alpha: Float,
) : BaseGlassShadowNode() {
    override fun DrawScope.drawShadow() = shadowDrawer.draw(this@GlassShadowNode, this, resolveShape(shape), shadow, alpha)
}

private class DeferredGlassShadowElement(
    val shape: GlassShape,
    val shadow: GlassShadow,
    val alpha: () -> Float,
) : ModifierNodeElement<DeferredGlassShadowNode>() {
    override fun create(): DeferredGlassShadowNode = DeferredGlassShadowNode(shape, shadow, alpha)

    override fun update(node: DeferredGlassShadowNode) {
        node.shape = shape
        node.shadow = shadow
        node.alpha = alpha
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "glassShadow"
        properties["shape"] = shape
        properties["shadow"] = shadow
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DeferredGlassShadowElement) return false
        return shape == other.shape && shadow == other.shadow && alpha === other.alpha
    }

    override fun hashCode(): Int {
        var result = shape.hashCode()
        result = 31 * result + shadow.hashCode()
        result = 31 * result + alpha.hashCode()
        return result
    }
}

private class DeferredGlassShadowNode(
    var shape: GlassShape,
    var shadow: GlassShadow,
    var alpha: () -> Float,
) : BaseGlassShadowNode() {
    override fun DrawScope.drawShadow() = shadowDrawer.draw(this@DeferredGlassShadowNode, this, resolveShape(shape), shadow, alpha())
}

@OptIn(InternalGraphicsResourceApi::class)
private abstract class BaseGlassShadowNode :
    Modifier.Node(),
    DrawModifierNode,
    CompositionLocalConsumerModifierNode {
    protected val shadowDrawer = CachedGlassShadowDrawer()
    private var drawVersion by mutableIntStateOf(0)
    private var stopObservingResets: (() -> Unit)? = null
    private var resumeJob: Job? = null

    override fun onAttach() {
        val lifecycle = graphicsResourceLifecycle() ?: return
        stopObservingResets = observeGraphicsResourceResets(lifecycle) { generation ->
            resumeJob?.cancel()
            invalidateShadow()
            resumeJob = coroutineScope.launch {
                if (awaitGraphicsResourceRefresh(lifecycle, generation) != null) invalidateShadow()
            }
        }
    }

    override fun onDetach() {
        resumeJob?.cancel()
        resumeJob = null
        stopObservingResets?.invoke()
        stopObservingResets = null
        shadowDrawer.release(this)
    }

    private fun invalidateShadow() {
        shadowDrawer.release(this)
        Snapshot.withoutReadObservation { drawVersion++ }
        invalidateDraw()
    }

    protected fun resolveShape(shape: GlassShape): GlassShape = shape.withSquircleCorners(currentValueOf(LocalSquircleEnabled)) as GlassShape

    protected abstract fun DrawScope.drawShadow()

    override fun ContentDrawScope.draw() {
        // An enclosing GraphicsLayer also needs to re-record its shadow commands.
        @Suppress("UNUSED_EXPRESSION")
        drawVersion
        drawShadow()
        drawContent()
    }
}

/** Draw-based fallback; the blur kernel differs from the shader's dispersion curve. */
internal fun Modifier.fallbackGlassShadow(
    shape: Shape,
    shadow: GlassShadow,
    alpha: () -> Float,
): Modifier = dropShadow(shape) {
    val sourceScale = density / GlassDefaults.SourceDensity
    radius = (shadow.radius * sourceScale).fastCoerceAtLeast(1f)
    offset = Offset(shadow.offsetX * sourceScale, shadow.offsetY * sourceScale)
    color = shadow.color
    this.alpha = alpha().fastCoerceIn(0f, 1f)
}

internal fun requiresStrokeIsolation(stroke: EdgeStroke?): Boolean = stroke != null &&
    stroke.width.value > 0f &&
    stroke.blendMode != BlendMode.SrcOver

/** Tints the glass material with a container surface when appropriate. */
@Composable
internal fun dynamicGlassMaterial(
    base: GlassMaterial,
    tint: Color = MiuixTheme.colorScheme.surfaceContainerHigh,
    alpha: Float = 0.6f,
): GlassMaterial = if (MiuixTheme.isDynamicColor) {
    remember(base, tint, alpha) {
        base.copy(third = GlassColorLayer(tint.copy(alpha = alpha), GlassColorBlendMode.SrcOver))
    }
} else {
    base
}
