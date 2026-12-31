// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.blur

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import top.yukonga.miuix.kmp.blur.internal.COLOR_CONTROLS_SHADER
import top.yukonga.miuix.kmp.blur.internal.MAX_BLUR_TAPS
import top.yukonga.miuix.kmp.blur.internal.backdropCoveredTexels
import top.yukonga.miuix.kmp.blur.internal.backdropPaddedExtent
import top.yukonga.miuix.kmp.blur.internal.backdropTextureSize
import top.yukonga.miuix.kmp.blur.internal.chain
import top.yukonga.miuix.kmp.material.DefaultRuntimeShaderCache
import top.yukonga.miuix.kmp.material.RuntimeShader
import top.yukonga.miuix.kmp.material.RuntimeShaderCache
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.blur.internal.runtimeShaderEffect as createRuntimeShaderEffect

/** Scope for chaining effects onto a backdrop layer via [renderEffect]. */
sealed interface BackdropEffectScope :
    Density,
    RuntimeShaderCache {

    val size: Size
    val layoutDirection: LayoutDirection
    val shape: Shape

    /**
     * Extra padding for blur overflow; effects may only raise it. Raise it before the effect that
     * reads it — a raise after [blur] works but re-runs the block once.
     */
    var padding: Float

    /** The accumulated render effect chain. */
    var renderEffect: RenderEffect?

    /**
     * Downscale level for the backdrop layer recording: 1 = full resolution, 4 = 1/16 area.
     * Fractional, snapped to a 1/4-octave grid.
     */
    var downscaleFactor: Float

    /**
     * Noise dithering coefficient. While at or below the grain threshold, anti-banding dither is
     * folded into the downscaled pass and the full-resolution round-trip is skipped; above it,
     * noise runs at full resolution after upscaling so visible grain stays per screen pixel.
     */
    var noiseCoefficient: Float
}

/** Content origin in texels of the clipped, single-layer backdrop input. */
@InternalGraphicsResourceApi
val BackdropEffectScope.backdropTextureOrigin: Offset
    get() = Offset(impl.clippedPadLeft / downscaleFactor, impl.clippedPadTop / downscaleFactor)

/** Recorded dimensions of the clipped backdrop when the effect uses a single input layer. */
@InternalGraphicsResourceApi
val BackdropEffectScope.backdropInputTextureSize: IntSize
    get() = backdropTextureSize(impl.paddedWidth, impl.paddedHeight, downscaleFactor)

/** Maximum safe sample coordinate (in texels) inside the recorded backdrop input. */
@InternalGraphicsResourceApi
val BackdropEffectScope.backdropInputMaxSampleCoord: Offset
    get() {
        val texSize = backdropInputTextureSize
        return Offset(
            backdropCoveredTexels(impl.paddedWidth, downscaleFactor, texSize.width) - 0.5f,
            backdropCoveredTexels(impl.paddedHeight, downscaleFactor, texSize.height) - 0.5f,
        )
    }

/** Effective shader cache used by this scope. Compare by identity when caching shader effects. */
@InternalGraphicsResourceApi
val BackdropEffectScope.effectShaderCache: RuntimeShaderCache
    get() = impl.runtimeShaderCache

/**
 * Applies brightness, contrast and saturation. Brightness works in approximate linear (gamma 2.0)
 * space via a runtime shader — a linear `ColorMatrix` offset would shift hue.
 *
 * @param brightness Brightness in linear space; 0 leaves it unchanged.
 * @param contrast Contrast multiplier; 1 leaves it unchanged.
 * @param saturation Saturation multiplier; 1 leaves it unchanged.
 */
fun BackdropEffectScope.colorControls(
    brightness: Float = 0f,
    contrast: Float = 1f,
    saturation: Float = 1f,
) {
    if (brightness == 0f && contrast == 1f && saturation == 1f) return
    if (!isRuntimeShaderSupported()) return
    val scope = impl

    // Reuse the cached effect while the three values are unchanged.
    val cached = scope.cachedColorResult
    val effect = if (cached != null &&
        scope.cachedColorBrightness == brightness &&
        scope.cachedColorContrast == contrast &&
        scope.cachedColorSaturation == saturation
    ) {
        cached
    } else {
        val shader = obtainRuntimeShader("ColorControls", COLOR_CONTROLS_SHADER).apply {
            setFloatUniform("in_brightness", brightness)
            setFloatUniform("in_contrast", contrast)
            setFloatUniform("in_saturation", saturation)
        }
        createRuntimeShaderEffect(shader, "child").also {
            scope.cachedColorBrightness = brightness
            scope.cachedColorContrast = contrast
            scope.cachedColorSaturation = saturation
            scope.cachedColorResult = it
        }
    }

    renderEffect = renderEffect.chain(effect)
}

/** Chains an arbitrary [RenderEffect] onto [BackdropEffectScope.renderEffect]. */
fun BackdropEffectScope.effect(effect: RenderEffect) {
    impl.needsInputBoundsPreservation = true
    renderEffect = renderEffect.chain(effect)
}

/**
 * Returns the dither coefficient to fold directly into the caller's final runtime shader pass, or
 * `0f` when no noise is active, inline dither was already applied, or visible grain
 * (`> NOISE_GRAIN_THRESHOLD`) must run at full resolution after upscaling.
 *
 * Callers that fold a positive coefficient into their shader must mark completion via
 * [markInlineStackDitherApplied] or `pointwiseEffect(..., inlineDitherApplied = true)` once the
 * effect is chained.
 */
@InternalGraphicsResourceApi
fun BackdropEffectScope.inlineStackDitherCoeff(): Float {
    val scope = impl
    if (scope.inlineNoiseApplied) return 0f
    return scope.effectiveStackDitherCoeff()
}

/** Marks that stack dithering has been folded into an already-chained runtime shader pass. */
@InternalGraphicsResourceApi
fun BackdropEffectScope.markInlineStackDitherApplied() {
    impl.inlineNoiseApplied = true
}

/**
 * Chains a pointwise [RenderEffect] (zero sample radius, reading only `coord`) without flagging
 * [BackdropEffectScopeImpl.needsInputBoundsPreservation], avoiding an unnecessary Skiko tile wrapper
 * when no spatial filter precedes it.
 */
@InternalGraphicsResourceApi
fun BackdropEffectScope.pointwiseEffect(
    effect: RenderEffect,
    inlineDitherApplied: Boolean = false,
) {
    renderEffect = renderEffect.chain(effect)
    if (inlineDitherApplied) impl.inlineNoiseApplied = true
}

/** Chains [other] after this [RenderEffect] so this effect runs first and [other] consumes its output. */
@InternalGraphicsResourceApi
fun RenderEffect.chainWith(other: RenderEffect): RenderEffect = chain(other)

/**
 * Applies a custom runtime shader effect.
 *
 * **Pixel-space uniforms must be divided by [BackdropEffectScope.downscaleFactor].** After [blur]
 * (or any effect raising it) the layer is recorded at `1 / downscaleFactor`, and the shader gets
 * `coord` in that downscaled space — size, padding, corner radii, band widths etc. must follow,
 * or the geometry lands outside the layer and samples transparent black.
 *
 * @param key Cache key for the compiled shader.
 * @param shaderString The AGSL/SkSL shader source code.
 * @param uniformShaderName The uniform that receives the input image.
 * @param block Sets uniforms on the shader before rendering.
 */
fun BackdropEffectScope.runtimeShaderEffect(
    key: String,
    shaderString: String,
    uniformShaderName: String,
    block: RuntimeShader.() -> Unit,
) {
    if (!isRuntimeShaderSupported()) return
    impl.needsInputBoundsPreservation = true
    val effect = createRuntimeShaderEffect(
        runtimeShader = obtainRuntimeShader(key, shaderString).apply(block),
        uniformShaderName = uniformShaderName,
    )
    renderEffect = renderEffect.chain(effect)
}

/**
 * Builds a standalone [RenderEffect] from [key] / [shaderString] without chaining it onto
 * [BackdropEffectScope.renderEffect], or returns `null` when runtime shaders are unsupported.
 */
fun BackdropEffectScope.buildRuntimeShaderEffect(
    key: String,
    shaderString: String,
    uniformShaderName: String,
    block: RuntimeShader.() -> Unit,
): RenderEffect? {
    if (!isRuntimeShaderSupported()) return null
    return createRuntimeShaderEffect(
        runtimeShader = obtainRuntimeShader(key, shaderString).apply(block),
        uniformShaderName = uniformShaderName,
    )
}

internal abstract class BackdropEffectScopeImpl :
    BackdropEffectScope,
    RuntimeShaderCache {

    override var density: Float = 1f
    override var fontScale: Float = 1f
    override var size: Size = Size.Unspecified
    override var layoutDirection: LayoutDirection = LayoutDirection.Ltr
    override var padding: Float = 0f
    override var renderEffect: RenderEffect? = null
    override var downscaleFactor: Float = 1f
    override var noiseCoefficient: Float = 0f

    var runtimeShaderCache: RuntimeShaderCache = DefaultRuntimeShaderCache()

    abstract fun isCapturedByAncestor(backdrop: LayerBackdrop): Boolean

    // Scratch reused across updateEffects(); X / Y axes are sequential and share buffers.
    internal val blurRawWeights: DoubleArray = DoubleArray(14)
    internal val blurParamOffsets: FloatArray = FloatArray(MAX_BLUR_TAPS)
    internal val blurParamWeights: FloatArray = FloatArray(MAX_BLUR_TAPS)

    // Per-tapCount uniform buffers — uniform array length must match the shader declaration.
    private val shaderOffsetsByTaps: Array<FloatArray?> = arrayOfNulls(MAX_BLUR_TAPS + 1)
    private val shaderWeightsByTaps: Array<FloatArray?> = arrayOfNulls(MAX_BLUR_TAPS + 1)

    internal fun obtainShaderOffsetsBuffer(tapCount: Int): FloatArray = shaderOffsetsByTaps[tapCount]
        ?: FloatArray(tapCount).also { shaderOffsetsByTaps[tapCount] = it }

    internal fun obtainShaderWeightsBuffer(tapCount: Int): FloatArray = shaderWeightsByTaps[tapCount]
        ?: FloatArray(tapCount).also { shaderWeightsByTaps[tapCount] = it }

    internal val blendModesBuffer: FloatArray = FloatArray(MAX_BLEND_LAYERS)
    internal val blendColorsBuffer: FloatArray = FloatArray(MAX_BLEND_LAYERS * 4)

    // Padded size blur() built its sampling clamp from in the current apply(); NaN = no blur ran.
    internal var blurBuiltPaddedW: Float = Float.NaN
    internal var blurBuiltPaddedH: Float = Float.NaN

    // chain() allocates a native RenderEffect — cache last result keyed on inputs (incl. level).
    internal var cachedBlurRadiusX: Float = Float.NaN
    internal var cachedBlurRadiusY: Float = Float.NaN
    internal var cachedBlurSizeW: Float = Float.NaN
    internal var cachedBlurSizeH: Float = Float.NaN
    internal var cachedBlurScale: Float = -1f
    internal var cachedBlurTintColor: Color = Color.Unspecified
    internal var cachedBlurDitherCoeff: Float = Float.NaN
    internal var cachedBlurResult: RenderEffect? = null

    // blendColors()/colorControls() don't depend on the animating radius, so cache them: a fixed
    // tint rebuilds once. A built effect captured its uniforms, so sharing the RuntimeShader is safe.
    internal var cachedBlendColors: BlurColors? = null
    internal var cachedBlendResult: RenderEffect? = null
    internal var cachedColorBrightness: Float = Float.NaN
    internal var cachedColorContrast: Float = Float.NaN
    internal var cachedColorSaturation: Float = Float.NaN
    internal var cachedColorResult: RenderEffect? = null
    internal var cachedRampBlendColors: BlurColors? = null
    internal var cachedRampBlendGradVecX: Float = Float.NaN
    internal var cachedRampBlendGradVecY: Float = Float.NaN
    internal var cachedRampBlendGradOffset: Float = Float.NaN
    internal var cachedRampBlendCurve: Float = Float.NaN
    internal var cachedRampBlendResult: RenderEffect? = null

    // progressiveBlur() builds a gradient-scaled variant; cache it on the same inputs.
    internal var cachedProgRadiusX: Float = Float.NaN
    internal var cachedProgRadiusY: Float = Float.NaN
    internal var cachedProgSizeW: Float = Float.NaN
    internal var cachedProgSizeH: Float = Float.NaN
    internal var cachedProgPadLeft: Float = Float.NaN
    internal var cachedProgPadTop: Float = Float.NaN
    internal var cachedProgCompW: Float = Float.NaN
    internal var cachedProgCompH: Float = Float.NaN
    internal var cachedProgExp: Int = -1
    internal var cachedProgAngle: Float = Float.NaN
    internal var cachedProgStart: Float = Float.NaN
    internal var cachedProgEnd: Float = Float.NaN
    internal var cachedProgCurve: Float = Float.NaN
    internal var cachedProgDitherCoeff: Float = Float.NaN
    internal var cachedProgTintColor: Color = Color.Unspecified
    internal var cachedProgResult: RenderEffect? = null

    /** True when the accumulated [renderEffect] includes a spatial shader that samples neighbours. */
    internal var needsInputBoundsPreservation: Boolean = false

    /** True when the final shader pass already folded stack dither inline. */
    internal var inlineNoiseApplied: Boolean = false

    /** True while the draw path runs the single-layer progressive ramp with folded post blend/fade. */
    internal var progressiveRampActive: Boolean = false

    /** Recorded progressive inputs for [progressiveRampActive], cleared before each [apply]. */
    internal var progRecordedRadiusX: Float = Float.NaN
    internal var progRecordedRadiusY: Float = Float.NaN
    internal var progRecordedExp: Int = -1
    internal val progEdgePadding: FloatArray = FloatArray(4)

    /** Normalized gradient uniforms computed for the current progressive pass. */
    internal var progGradVecX: Float = 0f
    internal var progGradVecY: Float = 0f
    internal var progGradOffset: Float = 0f
    internal var progClampedCurve: Float = 1f

    /** Effects chained before [progressiveBlur] in ramp mode; later ones stay post-blur. */
    internal var progressivePreEffect: RenderEffect? = null

    /**
     * A [blendColors] call directly after [progressiveBlur] in ramp mode, recorded instead of
     * built so the ramp pass blends and fades clear pixels in one pass.
     */
    internal var progressivePostBlend: BlurColors? = null

    // Full-res noise pass cache, keyed on chain input identity + coefficient: keeps the chained
    // result stable across updateEffects() runs so the composite's post-chain identity check hits.
    internal var cachedNoiseChainInput: RenderEffect? = null
    internal var cachedNoiseChainCoeff: Float = Float.NaN
    internal var cachedNoiseChainResult: RenderEffect? = null

    internal var maxPadLeft: Float = Float.POSITIVE_INFINITY
    internal var maxPadTop: Float = Float.POSITIVE_INFINITY
    internal var maxPadRight: Float = Float.POSITIVE_INFINITY
    internal var maxPadBottom: Float = Float.POSITIVE_INFINITY

    internal val clippedPadLeft: Float get() = minOf(padding, maxPadLeft)
    internal val clippedPadTop: Float get() = minOf(padding, maxPadTop)
    internal val clippedPadRight: Float get() = minOf(padding, maxPadRight)
    internal val clippedPadBottom: Float get() = minOf(padding, maxPadBottom)
    internal val paddedWidth: Float get() = backdropPaddedExtent(size.width, clippedPadLeft, clippedPadRight)
    internal val paddedHeight: Float get() = backdropPaddedExtent(size.height, clippedPadTop, clippedPadBottom)

    override fun obtainRuntimeShader(key: String, string: String): RuntimeShader = runtimeShaderCache.obtainRuntimeShader(key, string)

    fun update(scope: DrawScope): Boolean {
        val newDensity = scope.density
        val newFontScale = scope.fontScale
        val newSize = scope.size
        val newLayoutDirection = scope.layoutDirection

        val changed = newDensity != density ||
            newFontScale != fontScale ||
            newSize != size ||
            newLayoutDirection != layoutDirection

        if (changed) {
            density = newDensity
            fontScale = newFontScale
            size = newSize
            layoutDirection = newLayoutDirection
        }

        return changed
    }

    internal fun effectiveStackDitherCoeff(): Float {
        val coeff = noiseCoefficient
        if (coeff <= 0f) return 0f
        // Only apply dither inside the stack at full resolution (1 texel == 1 screen pixel), or
        // as a budget fallback when a full-resolution noise layer would exceed MAX_OFFSCREEN_PX.
        // Injecting dither into a downscaled buffer (2x..16x) magnifies every noisy texel into
        // visible multi-pixel blotches on bilinear upscale.
        if (downscaleFactor <= 1f) return coeff
        if (coeff > NOISE_GRAIN_THRESHOLD && maxOf(size.width, size.height) > MAX_OFFSCREEN_PX) return coeff
        return 0f
    }

    private fun resetPassState(initialPadding: Float = 0f) {
        padding = initialPadding
        renderEffect = null
        downscaleFactor = 1f
        noiseCoefficient = 0f
        needsInputBoundsPreservation = false
        inlineNoiseApplied = false
        blurBuiltPaddedW = Float.NaN
        blurBuiltPaddedH = Float.NaN
        // Stale pre-blur stash must not survive an effects block that stops calling progressiveBlur.
        progressivePreEffect = null
        progressivePostBlend = null
        progRecordedRadiusX = Float.NaN
        progRecordedRadiusY = Float.NaN
        progRecordedExp = -1
    }

    fun apply(effects: BackdropEffectScope.() -> Unit) {
        resetPassState()
        effects()
        // blur() bakes its sampling clamp from the padding at its call site. If a later effect
        // raised the padding, re-run once (padding only grows, so one pass converges) — otherwise
        // the clamp sits inside the recording and the bottom/right edge smears.
        val expectedPaddedW = paddedWidth
        val expectedPaddedH = paddedHeight
        if (!blurBuiltPaddedW.isNaN() &&
            (blurBuiltPaddedW != expectedPaddedW || blurBuiltPaddedH != expectedPaddedH)
        ) {
            val finalPadding = padding
            resetPassState(initialPadding = finalPadding)
            effects()
        }
    }

    fun reset() {
        density = 1f
        fontScale = 1f
        size = Size.Unspecified
        layoutDirection = LayoutDirection.Ltr
        resetPassState()
        cachedBlurRadiusX = Float.NaN
        cachedBlurRadiusY = Float.NaN
        cachedBlurSizeW = Float.NaN
        cachedBlurSizeH = Float.NaN
        cachedBlurScale = -1f
        cachedBlurTintColor = Color.Unspecified
        cachedBlurDitherCoeff = Float.NaN
        cachedBlurResult = null
        cachedBlendColors = null
        cachedBlendResult = null
        cachedColorBrightness = Float.NaN
        cachedColorContrast = Float.NaN
        cachedColorSaturation = Float.NaN
        cachedColorResult = null
        cachedRampBlendColors = null
        cachedRampBlendGradVecX = Float.NaN
        cachedRampBlendGradVecY = Float.NaN
        cachedRampBlendGradOffset = Float.NaN
        cachedRampBlendCurve = Float.NaN
        cachedRampBlendResult = null
        cachedProgRadiusX = Float.NaN
        cachedProgRadiusY = Float.NaN
        cachedProgSizeW = Float.NaN
        cachedProgSizeH = Float.NaN
        cachedProgPadLeft = Float.NaN
        cachedProgPadTop = Float.NaN
        cachedProgCompW = Float.NaN
        cachedProgCompH = Float.NaN
        cachedProgExp = -1
        cachedProgAngle = Float.NaN
        cachedProgStart = Float.NaN
        cachedProgEnd = Float.NaN
        cachedProgCurve = Float.NaN
        cachedProgDitherCoeff = Float.NaN
        cachedProgTintColor = Color.Unspecified
        cachedProgResult = null
        progressiveRampActive = false
        progGradVecX = 0f
        progGradVecY = 0f
        progGradOffset = 0f
        progClampedCurve = 1f
        cachedNoiseChainInput = null
        cachedNoiseChainResult = null
        maxPadLeft = Float.POSITIVE_INFINITY
        maxPadTop = Float.POSITIVE_INFINITY
        maxPadRight = Float.POSITIVE_INFINITY
        maxPadBottom = Float.POSITIVE_INFINITY
    }
}

/** [BackdropEffectScope] is sealed with only [BackdropEffectScopeImpl], so this cast is safe. */
internal val BackdropEffectScope.impl: BackdropEffectScopeImpl
    get() = this as BackdropEffectScopeImpl
