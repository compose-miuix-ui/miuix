// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass.internal

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.isSpecified
import top.yukonga.miuix.kmp.blur.BackdropEffectScope
import top.yukonga.miuix.kmp.blur.backdropInputTextureSize
import top.yukonga.miuix.kmp.blur.backdropTextureOrigin
import top.yukonga.miuix.kmp.blur.buildRuntimeShaderEffect
import top.yukonga.miuix.kmp.blur.inlineStackDitherCoeff
import top.yukonga.miuix.kmp.blur.markInlineStackDitherApplied
import top.yukonga.miuix.kmp.blur.runtimeShaderEffect
import top.yukonga.miuix.kmp.material.GlassColorBlendMode
import top.yukonga.miuix.kmp.material.GlassColorLayer
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.GlassStyle
import top.yukonga.miuix.kmp.material.RuntimeShader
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
        setFloatUniform("in_maxCoord", textureWidth - 0.5f, textureHeight - 0.5f)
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

private val BLEND_UNIFORM_NAMES = arrayOf(
    "in_blend0",
    "in_blend1",
    "in_blend2",
    "in_blend3",
    "in_blend4",
    "in_blend5",
)

/**
 * Builds a standalone colour-blend [RenderEffect] independent of layout size so [GlassPipeline]
 * can cache it across resize/morph frames. Optionally merges [underlayMaterial] before [material]
 * and folds [ditherCoeff] into the same pass to eliminate intermediate FBO switches.
 */
internal fun BackdropEffectScope.buildColorBlendEffect(
    material: GlassMaterial?,
    alpha: Float,
    underlayMaterial: GlassMaterial? = null,
    ditherCoeff: Float = 0f,
): RenderEffect? {
    val useDither = ditherCoeff > 0f
    material?.presetBlendShader(underlayMaterial, useDither)?.let { shader ->
        val matAlpha = alpha.coerceIn(0f, 1f)
        return buildRuntimeShaderEffect(shader.key, shader.source, "child") {
            setLayerUniform(0, material.first, matAlpha)
            setLayerUniform(1, material.second, matAlpha)
            setLayerUniform(2, material.third, matAlpha)
            if (shader.preset == GlassBlendPreset.Dark) {
                setFloatUniform("in_isSoftLight", if (material.third?.mode == GlassColorBlendMode.SoftLight) 1f else 0f)
            } else if (shader.preset?.foldedMask == false) {
                setLayerUniform(3, underlayMaterial?.first, 1f)
                setLayerUniform(4, underlayMaterial?.second, 1f)
            }
            setFloatUniform("in_hasUnderlay", if (underlayMaterial != null) 1f else 0f)
            if (useDither) setFloatUniform("noise_coeff", ditherCoeff)
        }
    }

    var l0: GlassColorLayer? = null
    var l1: GlassColorLayer? = null
    var l2: GlassColorLayer? = null
    var l3: GlassColorLayer? = null
    var l4: GlassColorLayer? = null
    var l5: GlassColorLayer? = null
    var a0 = 0f
    var a1 = 0f
    var a2 = 0f
    var a3 = 0f
    var a4 = 0f
    var a5 = 0f
    var count = 0

    fun push(layer: GlassColorLayer?, layerAlpha: Float) {
        if (layer == null) return
        when (count++) {
            0 -> {
                l0 = layer
                a0 = layerAlpha
            }

            1 -> {
                l1 = layer
                a1 = layerAlpha
            }

            2 -> {
                l2 = layer
                a2 = layerAlpha
            }

            3 -> {
                l3 = layer
                a3 = layerAlpha
            }

            4 -> {
                l4 = layer
                a4 = layerAlpha
            }

            5 -> {
                l5 = layer
                a5 = layerAlpha
            }
        }
    }

    if (underlayMaterial != null) {
        push(underlayMaterial.first, 1f)
        push(underlayMaterial.second, 1f)
        push(underlayMaterial.third, 1f)
    }
    if (material != null) {
        val matAlpha = alpha.coerceIn(0f, 1f)
        push(material.first, matAlpha)
        push(material.second, matAlpha)
        push(material.third, matAlpha)
    }
    if (count == 0) return null

    val sixLayers = count > 3
    val shader = glassColorBlendShader(sixLayers = sixLayers, inlineNoise = useDither)
    return buildRuntimeShaderEffect(shader.key, shader.source, "child") {
        setLayerGroup(0, l0, a0, l1, a1, l2, a2, "in_blendMode", count.toFloat())
        if (sixLayers) {
            setLayerGroup(3, l3, a3, l4, a4, l5, a5, "in_blendMode2", 0f)
        }
        if (useDither) setFloatUniform("noise_coeff", ditherCoeff)
    }
}

private fun RuntimeShader.setLayerGroup(
    baseIndex: Int,
    first: GlassColorLayer?,
    firstAlpha: Float,
    second: GlassColorLayer?,
    secondAlpha: Float,
    third: GlassColorLayer?,
    thirdAlpha: Float,
    modeUniformName: String,
    modeW: Float,
) {
    setLayerUniform(baseIndex, first, firstAlpha)
    setLayerUniform(baseIndex + 1, second, secondAlpha)
    setLayerUniform(baseIndex + 2, third, thirdAlpha)
    setFloatUniform(
        modeUniformName,
        first?.mode?.id ?: 0f,
        second?.mode?.id ?: 0f,
        third?.mode?.id ?: 0f,
        modeW,
    )
}

/** Writes one optional colour layer, or clears the slot when [layer] is absent. */
private fun RuntimeShader.setLayerUniform(index: Int, layer: GlassColorLayer?, surfaceAlpha: Float) {
    val name = BLEND_UNIFORM_NAMES[index]
    if (layer == null) {
        setFloatUniform(name, 0f, 0f, 0f, 0f)
    } else {
        setFloatUniform(name, layer.color.red, layer.color.green, layer.color.blue, layer.color.alpha * surfaceAlpha)
    }
}

/** Blend-mode ID used by blendLayer in the colour shader. */
internal val GlassColorBlendMode.id: Float
    get() = when (this) {
        GlassColorBlendMode.SrcOver -> 0f
        GlassColorBlendMode.PlusDarker -> 1f
        GlassColorBlendMode.PlusLighter -> 2f
        GlassColorBlendMode.SoftLight -> 3f
        GlassColorBlendMode.HardLight -> 4f
        GlassColorBlendMode.Overlay -> 5f
        GlassColorBlendMode.Luminosity -> 6f
        GlassColorBlendMode.ColorDodge -> 7f
        GlassColorBlendMode.ColorBurn -> 8f
    }
