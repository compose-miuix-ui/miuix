// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass.internal

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import top.yukonga.miuix.kmp.blur.BackdropEffectScope
import top.yukonga.miuix.kmp.blur.backdropInputMaxSampleCoord
import top.yukonga.miuix.kmp.blur.backdropInputTextureSize
import top.yukonga.miuix.kmp.blur.backdropTextureOrigin
import top.yukonga.miuix.kmp.blur.inlineStackDitherCoeff
import top.yukonga.miuix.kmp.blur.markInlineStackDitherApplied
import top.yukonga.miuix.kmp.blur.runtimeShaderEffect
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.GlassStyle
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.material.setGlassSilhouetteUniforms
import kotlin.math.max
import kotlin.math.min

/**
 * Adds the glass material to the backdrop effect pipeline.
 *
 * @param style Glass style.
 * @param shape Surface shape.
 * @param alpha Material opacity multiplier.
 * @param tint Optional tint override; its alpha replaces the style's tint strength.
 */
@OptIn(InternalGraphicsResourceApi::class)
internal fun BackdropEffectScope.glassEffect(
    style: GlassStyle,
    shape: GlassShape,
    alpha: Float,
    tint: Color,
    foldStackDither: Boolean = false,
) {
    val width = size.width
    val height = size.height
    if (width <= 0f || height <= 0f) return

    val scale = downscaleFactor
    val textureOrigin = backdropTextureOrigin
    val (textureWidth, textureHeight) = backdropInputTextureSize
    val maxSampleCoord = backdropInputMaxSampleCoord

    val sourceScale = density / GlassDefaults.SourceDensity
    val edgeFullPx = (style.edge.width * sourceScale).coerceAtLeast(1f)
    val tintColor = if (tint.isSpecified) tint else style.inner.tint
    val tintStrength = if (tint.isSpecified) tint.alpha else style.inner.tintStrength

    val wideReach = style.blur.big * sourceScale / scale
    val wideRadiusX = min(wideReach, textureWidth * 0.5f)
    val wideRadiusY = min(wideReach, textureHeight * 0.5f)
    val wideCollapse = (wideReach / (max(width, height) * 0.5f / scale).coerceAtLeast(1f))
        .coerceIn(0f, 1f)

    val ditherCoeff = if (foldStackDither) inlineStackDitherCoeff() else 0f
    val useDither = ditherCoeff > 0f
    val shaderKey = if (useDither) GLASS_SHADER_DITHER_KEY else GLASS_SHADER_KEY
    val shaderSource = if (useDither) GLASS_SHADER_DITHER else GLASS_SHADER
    runtimeShaderEffect(shaderKey, shaderSource, "child") {
        setGlassSilhouetteUniforms(shape, layoutDirection, size, this@glassEffect, scale)
        setFloatUniform("in_pad", textureOrigin.x, textureOrigin.y)
        setFloatUniform("in_maxCoord", maxSampleCoord.x, maxSampleCoord.y)
        setFloatUniform(
            "in_alphaEdge",
            (style.inner.alpha * alpha).coerceIn(0f, 1f),
            edgeFullPx / scale,
            style.edge.thickness * sourceScale / scale,
            style.edge.reflectOffset * sourceScale / scale,
        )
        setFloatUniform(
            "in_iorRefl",
            style.refract.ior,
            style.reflect.strength,
            style.reflect.lighten,
            style.inner.colorPow,
        )
        setFloatUniform("in_tint", tintColor.red, tintColor.green, tintColor.blue, tintStrength)
        setFloatUniform(
            "in_whiteMixBg",
            style.inner.colorWhite,
            style.inner.colorMix,
            style.background.saturation,
            style.background.brightness,
        )
        setFloatUniform(
            "in_darker",
            style.blend.darkerStart,
            style.blend.darkerEnd,
            style.blend.darker,
            style.inner.bottom,
        )
        setFloatUniform(
            "in_lightAmt",
            style.blend.amount,
            GlassDefaults.Overspill * density / scale,
        )
        setFloatUniform(
            "in_lumCurve",
            style.blend.curveA,
            style.blend.curveB,
            style.blend.curveC,
            style.blend.curveD,
        )
        setFloatUniform(
            "in_satBri",
            style.blend.saturation,
            style.blend.brightness,
            style.background.burn,
            style.background.unShade.coerceIn(0f, 1f),
        )
        setFloatUniform(
            "in_edgePow",
            style.edge.pow.coerceAtLeast(0.01f),
            wideRadiusX,
            wideRadiusY,
            wideCollapse,
        )
        if (useDither) setFloatUniform("noise_coeff", ditherCoeff)
    }
    if (useDither) markInlineStackDitherApplied()
}
