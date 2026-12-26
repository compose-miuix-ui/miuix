// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.IntSize
import top.yukonga.miuix.kmp.material.RuntimeShader
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Wraps a platform [RuntimeShader] as a Compose [RenderEffect] sampling the layer via [uniformShaderName]. */
internal expect fun createRuntimeShaderRenderEffect(
    shader: RuntimeShader,
    uniformShaderName: String,
): RenderEffect

/**
 * Center-preserving radial UV warp shader that stretches a rounded/circular source layer to fill
 * an expanding rounded-rectangle silhouette seamlessly without exposing corner or bottom gaps.
 */
@InternalSharedTransitionApi
class SharedSourceWarpEffect {
    private var shader: RuntimeShader? = null

    fun createEffect(
        destWidth: Float,
        destHeight: Float,
        srcWidth: Float,
        srcHeight: Float,
        srcRadiusPx: Float,
        dstRadiusPx: Float,
    ): RenderEffect? {
        if (!isRuntimeShaderSupported()) return null
        if (destWidth <= 1f || destHeight <= 1f || srcWidth <= 1f || srcHeight <= 1f) return null
        val rt = shader ?: RuntimeShader(SOURCE_WARP_AGSL).also { shader = it }
        val inset = min(1.0f, min(srcWidth, srcHeight) * 0.02f)
        rt.setFloatUniform("uDestSize", destWidth, destHeight)
        rt.setFloatUniform("uSrcSize", srcWidth, srcHeight)
        rt.setFloatUniform("uSrcRadius", srcRadiusPx.coerceAtLeast(0f))
        rt.setFloatUniform("uDstRadius", dstRadiusPx.coerceAtLeast(0f))
        rt.setFloatUniform("uSrcInset", inset)
        return createRuntimeShaderRenderEffect(rt, "child")
    }
}

/**
 * Records [layer] into [warpLayer] capped at [WARP_LAYER_MAX_SIDE] px on the long edge, applies
 * [warpEffect], and draws it into [destRect] with optional [alpha], [offset], [extraScale],
 * [sourceClipPath], and [cutoutPath]. Returns `false` if runtime shaders are unavailable or inputs
 * are degenerate so callers can fall back to standard scaling.
 */
@InternalSharedTransitionApi
fun DrawScope.drawWarpedLayer(
    layer: GraphicsLayer,
    warpLayer: GraphicsLayer?,
    warpEffect: SharedSourceWarpEffect,
    destRect: Rect,
    srcRadiusPx: Float,
    dstRadiusPx: Float,
    alpha: Float = 1f,
    offset: Offset = Offset.Zero,
    extraScale: Float = 1f,
    sourceClipPath: Path? = null,
    cutoutPath: Path? = null,
): Boolean {
    if (warpLayer == null || warpLayer.isReleased || layer.isReleased) return false
    if (alpha <= 0.001f || extraScale <= 0f) return true
    val srcW = layer.size.width.toFloat()
    val srcH = layer.size.height.toFloat()
    val maxDest = max(destRect.width, destRect.height)
    if (srcW <= 1f || srcH <= 1f || maxDest <= 1f || destRect.width <= 0.5f || destRect.height <= 0.5f) return false

    // Cap offscreen warp texture to 256px on the long edge (<=256KB); outer clip stays full-res.
    val downsample = if (maxDest > WARP_LAYER_MAX_SIDE) WARP_LAYER_MAX_SIDE / maxDest else 1f
    val wPx = (destRect.width * downsample).roundToInt().coerceAtLeast(1)
    val hPx = (destRect.height * downsample).roundToInt().coerceAtLeast(1)
    val clampedDstR = dstRadiusPx.coerceIn(0f, min(destRect.width, destRect.height) * 0.5f) * downsample
    val effect = warpEffect.createEffect(
        destWidth = wPx.toFloat(),
        destHeight = hPx.toFloat(),
        srcWidth = srcW,
        srcHeight = srcH,
        srcRadiusPx = srcRadiusPx,
        dstRadiusPx = clampedDstR,
    ) ?: return false

    warpLayer.record(density = this, layoutDirection = layoutDirection, size = IntSize(wPx, hPx)) {
        withTransform({
            scale(wPx.toFloat() / srcW, hPx.toFloat() / srcH, pivot = Offset.Zero)
        }) {
            val drawContent: DrawScope.() -> Unit = {
                if (cutoutPath != null) {
                    clipPath(cutoutPath, clipOp = ClipOp.Difference) { drawLayer(layer) }
                } else {
                    drawLayer(layer)
                }
            }
            if (sourceClipPath != null) {
                clipPath(sourceClipPath) { drawContent() }
            } else {
                drawContent()
            }
        }
    }
    warpLayer.renderEffect = effect
    // Bound the unbounded RuntimeShader effect to the warp layer rect so shifted/scaled draws
    // (offset != Zero or extraScale < 1f) do not bleed clamped edge pixels across destRect.
    warpLayer.clip = true
    // Reuse the offscreen pass already forced by renderEffect; must overwrite every draw and
    // must not be restored in a finally block because RenderNode playback reads alpha later.
    warpLayer.alpha = alpha.coerceIn(0f, 1f)

    withTransform({
        if (offset != Offset.Zero) translate(offset.x, offset.y)
        if (extraScale != 1f) scale(extraScale, extraScale, pivot = destRect.center)
        translate(destRect.left, destRect.top)
        scale(destRect.width / wPx.toFloat(), destRect.height / hPx.toFloat(), pivot = Offset.Zero)
    }) {
        drawLayer(warpLayer)
    }
    return true
}

private const val WARP_LAYER_MAX_SIDE = 256f

private const val SOURCE_WARP_AGSL = """
uniform shader child;
uniform float2 uDestSize;
uniform float2 uSrcSize;
uniform float uSrcRadius;
uniform float uDstRadius;
uniform float uSrcInset;

float roundedBoxRay(float2 d, float2 halfSize, float radius) {
    float2 inner = max(halfSize - float2(radius), float2(0.0));
    float2 safeD = max(d, float2(1e-5));
    float tBox = min(halfSize.x / safeD.x, halfSize.y / safeD.y);
    float2 hit = d * tBox;
    if (hit.x <= inner.x || hit.y <= inner.y || radius <= 1e-4) {
        return tBox;
    }
    float b = dot(d, inner);
    float disc = max(b * b - dot(inner, inner) + radius * radius, 0.0);
    return b + sqrt(disc);
}

half4 main(float2 fragCoord) {
    float2 dstHalf = max(uDestSize * 0.5, float2(0.5));
    float2 srcHalf = max(uSrcSize * 0.5 - float2(uSrcInset), float2(0.5));
    float srcR = min(uSrcRadius, min(srcHalf.x, srcHalf.y));
    float dstR = min(uDstRadius, min(dstHalf.x, dstHalf.y));

    float2 p = fragCoord - dstHalf;
    float len = length(p);
    if (len <= 1e-4) {
        return child.eval(dstHalf);
    }
    float2 dir = p / len;
    float2 absDir = abs(dir);

    float rDst = roundedBoxRay(absDir, dstHalf, dstR);
    float rSrc = roundedBoxRay(absDir, srcHalf, srcR);
    float rho = clamp(len / max(rDst, 1e-4), 0.0, 1.0);

    // Keep 1:1 proportions near the center while monotonically stretching the outer rim to the
    // destination rounded-rectangle boundary.
    float isoScale = min(dstHalf.x / srcHalf.x, dstHalf.y / srcHalf.y);
    float k = clamp((rDst / max(isoScale, 1e-4)) / max(rSrc, 1e-4), 0.5, 2.6);
    float s = 1.0 - pow(max(1.0 - rho, 0.0), k);

    float2 srcOffset = dir * (s * rSrc);
    float2 srcUv = srcOffset / uSrcSize + 0.5;
    float2 samplePos = clamp(srcUv * uDestSize, float2(0.5), uDestSize - float2(0.5));
    return child.eval(samplePos);
}
"""
