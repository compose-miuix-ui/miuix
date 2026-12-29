// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.blur.internal

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.RenderEffect
import top.yukonga.miuix.kmp.material.RuntimeShader

internal expect fun Canvas.rejectsTile(bounds: Rect): Boolean

/** Runs the effect in full-surface coordinates with tile-local input and output. */
internal expect fun RenderEffect.withTileOrigin(x: Float, y: Float): RenderEffect

/**
 * Chains [other] after this [RenderEffect]. If this is null, returns [other] directly.
 */
internal expect fun RenderEffect?.chain(other: RenderEffect): RenderEffect

/** Creates a [RenderEffect] whose [RuntimeShader] reads its input from [uniformShaderName]. */
internal expect fun runtimeShaderEffect(
    runtimeShader: RuntimeShader,
    uniformShaderName: String,
): RenderEffect

/**
 * Preserves the full `[0, 0, width, height]` filter input bounds on Skia/Skiko, where
 * `ImageFilter.makeRuntimeShader` reports a zero sample radius and ancestor clips would
 * otherwise truncate spatial shader kernels (blur, downsample, refraction). No-op on Android,
 * where `android.graphics.RenderEffect` lacks a tile wrapper and `DrawBackdropNode` instead bakes
 * spatial primary layers into a downscaled `Offscreen` hardware layer.
 *
 * Replace with per-shader `sampleRadius` / `maxSampleRadius` once Skiko exposes those overloads.
 */
internal expect fun RenderEffect.preserveInputBounds(width: Float, height: Float): RenderEffect
