// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.blur

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.material.isOffscreenLayerCached
import androidx.compose.ui.graphics.BlendMode as ComposeBlendMode

/**
 * Applies background blur to the content behind this composable.
 *
 * Blend colors support both standard SkBlendMode (0-29, GPU hardware) and
 * custom modes (100-121, 200-203, runtime shader). See [BlurBlendMode].
 *
 * @param backdrop The [Backdrop] providing the background content to blur.
 * @param shape The shape provider for the blur region clipping.
 * @param blurRadius The blur radius in dp. Internally converted to pixels using display density.
 *   Clamped to [0, [BlurDefaults.MaxBlurRadius]].
 * @param noiseCoefficient Noise dithering coefficient for anti-banding. 0 disables noise.
 * @param colors Color adjustments and blend layers applied after blur.
 * @param contentBlendMode Optional [ComposeBlendMode] for compositing content over the blur.
 *   Use [ComposeBlendMode.DstIn] for foreground blur (content alpha masks the blur).
 *   null means content draws normally on top.
 * @param enabled Whether blur is active. When false, the effect is skipped and content draws normally.
 */
fun Modifier.textureBlur(
    backdrop: Backdrop,
    shape: Shape,
    blurRadius: Float = BlurDefaults.BlurRadius,
    noiseCoefficient: Float = BlurDefaults.NoiseCoefficient,
    colors: BlurColors = BlurColors(),
    contentBlendMode: ComposeBlendMode = ComposeBlendMode.SrcOver,
    enabled: Boolean = true,
): Modifier = textureEffect(
    backdrop = backdrop,
    shape = shape,
    blurRadius = blurRadius,
    noiseCoefficient = noiseCoefficient,
    colors = colors,
    contentBlendMode = contentBlendMode,
    enabled = enabled,
)

/**
 * Applies background blur with independent horizontal and vertical radii.
 *
 * @param backdrop The [Backdrop] providing the background content to blur.
 * @param shape The shape provider for the blur region clipping.
 * @param blurRadiusX The horizontal blur radius in dp. Internally converted to pixels using display density.
 *   Clamped to [0, [BlurDefaults.MaxBlurRadius]].
 * @param blurRadiusY The vertical blur radius in dp. Internally converted to pixels using display density.
 *   Clamped to [0, [BlurDefaults.MaxBlurRadius]].
 * @param noiseCoefficient Noise dithering coefficient for anti-banding. 0 disables noise.
 * @param colors Color adjustments and blend layers applied after blur.
 * @param contentBlendMode Optional [ComposeBlendMode] for compositing content over the blur.
 *   Use [ComposeBlendMode.DstIn] for foreground blur (content alpha masks the blur).
 *   null means content draws normally on top.
 * @param enabled Whether blur is active. When false, the effect is skipped and content draws normally.
 */
fun Modifier.textureBlur(
    backdrop: Backdrop,
    shape: Shape,
    blurRadiusX: Float,
    blurRadiusY: Float,
    noiseCoefficient: Float = BlurDefaults.NoiseCoefficient,
    colors: BlurColors = BlurColors(),
    contentBlendMode: ComposeBlendMode = ComposeBlendMode.SrcOver,
    enabled: Boolean = true,
): Modifier = textureEffect(
    backdrop = backdrop,
    shape = shape,
    blurRadiusX = blurRadiusX,
    blurRadiusY = blurRadiusY,
    noiseCoefficient = noiseCoefficient,
    colors = colors,
    contentBlendMode = contentBlendMode,
    enabled = enabled,
)

/**
 * Applies the complete texture effect: backdrop blur + color blending
 * (with all custom blend modes).
 *
 * @param backdrop The [Backdrop] providing the background content to blur.
 * @param shape Shape provider for the blur region clipping.
 * @param blurRadius The blur radius in dp. Internally converted to pixels using display density.
 *   Clamped to [0, [BlurDefaults.MaxBlurRadius]].
 * @param noiseCoefficient Noise dithering coefficient for anti-banding.
 * @param colors Color adjustments and blend layers applied after blur.
 * @param contentBlendMode Optional [ComposeBlendMode] for compositing content over the blur.
 *   Use [ComposeBlendMode.DstIn] for foreground blur (content alpha masks the blur).
 *   null means content draws normally on top.
 * @param enabled Whether the effect is active. When false, the effect is skipped and content draws normally.
 */
fun Modifier.textureEffect(
    backdrop: Backdrop,
    shape: Shape,
    blurRadius: Float = BlurDefaults.BlurRadius,
    noiseCoefficient: Float = BlurDefaults.NoiseCoefficient,
    colors: BlurColors = BlurColors(),
    contentBlendMode: ComposeBlendMode = ComposeBlendMode.SrcOver,
    enabled: Boolean = true,
): Modifier = textureEffect(
    backdrop = backdrop,
    shape = shape,
    blurRadiusX = blurRadius,
    blurRadiusY = blurRadius,
    noiseCoefficient = noiseCoefficient,
    colors = colors,
    contentBlendMode = contentBlendMode,
    enabled = enabled,
)

/**
 * Applies the complete texture effect with independent horizontal and vertical
 * blur radii: backdrop blur + color blending (with all custom blend modes).
 *
 * @param backdrop The [Backdrop] providing the background content to blur.
 * @param shape Shape provider for the blur region clipping.
 * @param blurRadiusX The horizontal blur radius in dp. Internally converted to pixels using display density.
 *   Clamped to [0, [BlurDefaults.MaxBlurRadius]].
 * @param blurRadiusY The vertical blur radius in dp. Internally converted to pixels using display density.
 *   Clamped to [0, [BlurDefaults.MaxBlurRadius]].
 * @param noiseCoefficient Noise dithering coefficient for anti-banding.
 * @param colors Color adjustments and blend layers applied after blur.
 * @param contentBlendMode Optional [ComposeBlendMode] for compositing content over the blur.
 *   Use [ComposeBlendMode.DstIn] for foreground blur (content alpha masks the blur).
 *   null means content draws normally on top.
 * @param enabled Whether the effect is active. When false, the effect is skipped and content draws normally.
 */
fun Modifier.textureEffect(
    backdrop: Backdrop,
    shape: Shape,
    blurRadiusX: Float,
    blurRadiusY: Float,
    noiseCoefficient: Float = BlurDefaults.NoiseCoefficient,
    colors: BlurColors = BlurColors(),
    contentBlendMode: ComposeBlendMode = ComposeBlendMode.SrcOver,
    enabled: Boolean = true,
): Modifier = this.drawBackdrop(
    backdrop = backdrop,
    pipeline = TextureBlurPipeline(
        shape = shape,
        blurRadiusX = blurRadiusX,
        blurRadiusY = blurRadiusY,
        noiseCoefficient = noiseCoefficient,
        colors = colors,
    ),
    contentBlendMode = contentBlendMode,
    enabled = enabled,
)

private data class TextureBlurPipeline(
    override val shape: Shape,
    val blurRadiusX: Float,
    val blurRadiusY: Float,
    val noiseCoefficient: Float,
    val colors: BlurColors,
) : BackdropPipeline {
    override fun configureEffects(scope: BackdropEffectScope) {
        scope.textureBlurEffect(
            blurRadiusX = blurRadiusX,
            blurRadiusY = blurRadiusY,
            noiseCoefficient = noiseCoefficient,
            colors = colors,
        )
    }
}

/**
 * Applies a **progressive (gradient) backdrop blur**: the blur strength ramps from full to zero
 * along [gradient]'s direction — a genuine medium blur in the middle of the ramp, a pixel-sharp
 * full-resolution clear end. Ideal for navigation bars and edge fades. Same color / blend / noise
 * pipeline as [textureBlur], applied so the effects fade out with the blur.
 * Costs more than [textureBlur]: on top of the downscaled level stack, the pixel-sharp clear end
 * adds a full-resolution overlay pass per frame. Prefer it for bars and edge bands over large
 * fills.
 *
 * @param backdrop The [Backdrop] providing the background content to blur.
 * @param shape The shape provider for the blur region clipping.
 * @param blurRadius The blur radius in dp at full strength. Internally converted to pixels using
 *   display density. Clamped to [0, [BlurDefaults.MaxBlurRadius]].
 * @param gradient Direction and band controlling where the blur is full vs zero. Defaults to
 *   [ProgressiveBlur.Top].
 * @param noiseCoefficient Noise dithering coefficient for anti-banding. 0 (the default) disables noise.
 * @param colors Color adjustments and blend layers applied after blur.
 * @param contentBlendMode Optional [ComposeBlendMode] for compositing content over the blur.
 * @param enabled Whether blur is active. When false, the effect is skipped and content draws normally.
 */
fun Modifier.progressiveTextureBlur(
    backdrop: Backdrop,
    shape: Shape,
    blurRadius: Float = BlurDefaults.BlurRadius,
    gradient: ProgressiveBlur = ProgressiveBlur.Top,
    noiseCoefficient: Float = BlurDefaults.ProgressiveNoiseCoefficient,
    colors: BlurColors = BlurColors(),
    contentBlendMode: ComposeBlendMode = ComposeBlendMode.SrcOver,
    enabled: Boolean = true,
): Modifier = progressiveTextureBlur(
    backdrop = backdrop,
    shape = shape,
    blurRadiusX = blurRadius,
    blurRadiusY = blurRadius,
    gradient = gradient,
    noiseCoefficient = noiseCoefficient,
    colors = colors,
    contentBlendMode = contentBlendMode,
    enabled = enabled,
)

/**
 * Applies a progressive (gradient) backdrop blur with independent horizontal and vertical radii.
 *
 * @param backdrop The [Backdrop] providing the background content to blur.
 * @param shape The shape provider for the blur region clipping.
 * @param blurRadiusX The horizontal blur radius in dp at full strength. Clamped to
 *   [0, [BlurDefaults.MaxBlurRadius]].
 * @param blurRadiusY The vertical blur radius in dp at full strength. Clamped to
 *   [0, [BlurDefaults.MaxBlurRadius]].
 * @param gradient Direction and band controlling where the blur is full vs zero.
 * @param noiseCoefficient Noise dithering coefficient for anti-banding. 0 (the default) disables noise.
 * @param colors Color adjustments and blend layers applied after blur.
 * @param contentBlendMode Optional [ComposeBlendMode] for compositing content over the blur.
 * @param enabled Whether blur is active. When false, the effect is skipped and content draws normally.
 */
fun Modifier.progressiveTextureBlur(
    backdrop: Backdrop,
    shape: Shape,
    blurRadiusX: Float,
    blurRadiusY: Float,
    gradient: ProgressiveBlur = ProgressiveBlur.Top,
    noiseCoefficient: Float = BlurDefaults.ProgressiveNoiseCoefficient,
    colors: BlurColors = BlurColors(),
    contentBlendMode: ComposeBlendMode = ComposeBlendMode.SrcOver,
    enabled: Boolean = true,
): Modifier = this.drawBackdrop(
    backdrop = backdrop,
    pipeline = ProgressiveTextureBlurPipeline(
        shape = shape,
        blurRadiusX = blurRadiusX,
        blurRadiusY = blurRadiusY,
        progressiveGradient = gradient,
        noiseCoefficient = noiseCoefficient,
        colors = colors,
    ),
    contentBlendMode = contentBlendMode,
    enabled = enabled,
)

/**
 * Leaf-band variant of [progressiveTextureBlur] for bar scrims whose children do not use
 * destination-modifying blend modes. Skips the host Offscreen layer on Skiko (where Offscreen does
 * not cache an FBO and adds a per-frame `saveLayer` copy), while keeping it on Android HWUI where
 * persistent Offscreen caching outperforms unisolated multi-tier progressive overlays.
 */
@InternalGraphicsResourceApi
fun Modifier.progressiveTextureBlurBand(
    backdrop: Backdrop,
    shape: Shape,
    blurRadius: Float = BlurDefaults.BlurRadius,
    gradient: ProgressiveBlur = ProgressiveBlur.Top,
    noiseCoefficient: Float = BlurDefaults.ProgressiveNoiseCoefficient,
    colors: BlurColors = BlurColors(),
    enabled: Boolean = true,
): Modifier = this.drawBackdrop(
    backdrop = backdrop,
    pipeline = ProgressiveTextureBlurPipeline(
        shape = shape,
        blurRadiusX = blurRadius,
        blurRadiusY = blurRadius,
        progressiveGradient = gradient,
        noiseCoefficient = noiseCoefficient,
        colors = colors,
        requiresOffscreenCompositing = isOffscreenLayerCached(),
    ),
    contentBlendMode = ComposeBlendMode.SrcOver,
    enabled = enabled,
)

private data class ProgressiveTextureBlurPipeline(
    override val shape: Shape,
    val blurRadiusX: Float,
    val blurRadiusY: Float,
    override val progressiveGradient: ProgressiveBlur,
    val noiseCoefficient: Float,
    val colors: BlurColors,
    override val requiresOffscreenCompositing: Boolean = true,
) : BackdropPipeline {
    override fun configureEffects(scope: BackdropEffectScope) {
        scope.progressiveTextureBlurEffect(
            blurRadiusX = blurRadiusX,
            blurRadiusY = blurRadiusY,
            gradient = progressiveGradient,
            noiseCoefficient = noiseCoefficient,
            colors = colors,
        )
    }
}
