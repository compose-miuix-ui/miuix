// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass.internal

import androidx.compose.ui.graphics.RenderEffect
import top.yukonga.miuix.kmp.blur.BackdropEffectScope
import top.yukonga.miuix.kmp.blur.buildRuntimeShaderEffect
import top.yukonga.miuix.kmp.material.GlassColorBlendMode
import top.yukonga.miuix.kmp.material.GlassColorLayer
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassMaterials
import top.yukonga.miuix.kmp.material.RuntimeShader
import top.yukonga.miuix.kmp.material.agsl.MaterialAgsl
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi

private const val LUMINANCE = """
const float3 kLumWeights = float3(0.3, 0.59, 0.11);

float lumOf(float3 c) {
    return dot(c, kLumWeights);
}

// Pulls a colour back inside the unit cube without moving its luminance, which is what keeps a
// non-separable blend from clipping to a different tone than it computed.
float3 clipColor(float3 c) {
    float l = lumOf(c);
    float n = min(min(c.r, c.g), c.b);
    float x = max(max(c.r, c.g), c.b);
    if (n < 0.0) c = l + (c - l) * l / max(l - n, 0.0001);
    if (x > 1.0) c = l + (c - l) * (1.0 - l) / max(x - l, 0.0001);
    return c;
}

float3 setLum(float3 c, float l) {
    return clipColor(c + (l - lumOf(c)));
}

"""

private const val BLEND_HELPERS = LUMINANCE + """
float softLightChannel(float d, float s) {
    float dd = (d <= 0.25) ? ((16.0 * d - 12.0) * d + 4.0) * d : sqrt(d);
    return (s <= 0.5)
        ? d - (1.0 - 2.0 * s) * d * (1.0 - d)
        : d + (2.0 * s - 1.0) * (dd - d);
}

float3 blendLayer(float3 d, float4 layer, float mode) {
    float3 s = layer.rgb;
    float a = layer.a;
    int m = int(mode + 0.5);
    float3 b;
    if (m == 1) {
        // plus darker: subtractive, so it floors the backdrop instead of greying it
        return clamp(d - a * (1.0 - s), 0.0, 1.0);
    } else if (m == 2) {
        // plus lighter
        return clamp(d + a * s, 0.0, 1.0);
    } else if (m == 3) {
        b = float3(
            softLightChannel(d.r, s.r),
            softLightChannel(d.g, s.g),
            softLightChannel(d.b, s.b)
        );
    } else if (m == 4) {
        // hard light: the layer decides
        b = mix(1.0 - 2.0 * (1.0 - s) * (1.0 - d), 2.0 * s * d, step(s, float3(0.5)));
    } else if (m == 5) {
        // overlay: the backdrop decides
        b = mix(1.0 - 2.0 * (1.0 - d) * (1.0 - s), 2.0 * d * s, step(d, float3(0.5)));
    } else if (m == 6) {
        b = setLum(d, lumOf(s));
    } else if (m == 7) {
        b = min(float3(1.0), d / max(1.0 - s, float3(0.0001)));
    } else if (m == 8) {
        b = 1.0 - min(float3(1.0), (1.0 - d) / max(s, float3(0.0001)));
    } else {
        b = s;
    }
    return clamp(mix(d, b, a), 0.0, 1.0);
}
"""

// The same program serves masked and unmasked surfaces. Only dither changes its source.
internal enum class BlendProgram(val key: String) {
    Light("MiuixGlassColorBlendLight"),
    Dark("MiuixGlassColorBlendDark"),
    CustomLight("MiuixGlassColorBlendCustomLight"),
    CustomDark("MiuixGlassColorBlendCustomDark"),
    Three("MiuixGlassColorBlend"),
    Six("MiuixGlassColorBlend6"),
    ;

    val ditherKey = "${key}Dither"
    val plain by lazy { source(dither = false) }
    val dithered by lazy { source(dither = true) }
}

private fun GlassMaterial.hasSameModes(other: GlassMaterial): Boolean = first.mode == other.first.mode &&
    second?.mode == other.second?.mode && third?.mode == other.third?.mode

// Match layers, not blur radius: the top bar combines the two radii before blending.
private fun GlassMaterial.preset(underlay: GlassMaterial?): BlendProgram? {
    val light = GlassMaterials.PuredThinGlassLight
    val dark = GlassMaterials.PuredThinGlassDark
    val popup = GlassMaterials.PopupViewGlassDark
    val tint = third?.mode == GlassColorBlendMode.SrcOver
    return when {
        first == light.first && second == light.second &&
            (tint || third == light.third || third == GlassMaterials.PopupViewGlassLight.third) &&
            (underlay == null || underlay == GlassMaterials.ActionBarMaskLight) -> BlendProgram.Light

        first == dark.first && second == dark.second && (tint || third == dark.third) &&
            (underlay == null || underlay == GlassMaterials.ActionBarMaskDark) -> BlendProgram.Dark

        underlay == null && first == popup.first && second == popup.second && (tint || third == popup.third) -> BlendProgram.Dark

        hasSameModes(light) && (underlay == null || underlay.hasSameModes(GlassMaterials.ActionBarMaskLight)) -> BlendProgram.CustomLight

        hasSameModes(dark) && (underlay == null || underlay.hasSameModes(GlassMaterials.ActionBarMaskDark)) -> BlendProgram.CustomDark

        else -> null
    }
}

// The first mask blend clips extended-range input before the second. Both first blends are
// monotone with fixed endpoints, so clipping their input preserves that intermediate clamp.
private const val LIGHT_STEPS = """
    if (in_hasUnderlay > 0.5) {
        d = clamp(d, 0.0, 1.0);
        d = (d + 0.1905882353 * min(d, 1.0 - d)) * (76.0 / 255.0) + (179.0 / 255.0);
    }
    d = clamp(d - in_blend0.a, 0.0, 1.0);
    // With the mask, even black stays above the SoftLight knee after PlusDarker.
    float3 dd = sqrt(d);
    if (in_hasUnderlay < 0.5) {
        dd = mix(dd, ((16.0 * d - 12.0) * d + 4.0) * d, step(d, float3(0.25)));
    }
    // White HardLight is equivalent to a white SrcOver tint.
    d = clamp(mix(mix(d, dd, in_blend1.a), in_blend2.rgb, in_blend2.a), 0.0, 1.0);"""

private const val DARK_STEPS = """
    if (in_hasUnderlay > 0.5) {
        d = clamp(d, 0.0, 1.0);
        float3 burn = 1.0 - min(float3(1.0), (1.0 - d) / 0.0001);
        d = mix(d, burn, 117.0 / 255.0) * (173.0 / 255.0);
    }
    d = clamp(d - in_blend0.a, 0.0, 1.0);
    d = clamp(mix(d, setLum(d, in_blend1.r), in_blend1.a), 0.0, 1.0);
    if (in_finishMode == 0.0) {
        d = clamp(mix(d, in_blend2.rgb, in_blend2.a), 0.0, 1.0);
    } else {
        float3 contrast = in_finishMode == 3.0 ? d * (1.0 - d) : min(d, 1.0 - d);
        d -= in_blend2.a * (1.0 - 2.0 * in_blend2.r) * contrast;
    }"""

private val GlassColorLayer.modeLiteral: String get() = "${mode.id.toInt()}.0"

private fun customSteps(dark: Boolean): String {
    val mask = GlassMaterials.actionBarMask(dark)
    val surface = GlassMaterials.puredThinGlass(dark)
    return """
    if (in_hasUnderlay > 0.5) {
        d = blendLayer(d, in_blend3, ${mask.first.modeLiteral});
        d = blendLayer(d, in_blend4, ${mask.second!!.modeLiteral});
    }
    d = blendLayer(d, in_blend0, ${surface.first.modeLiteral});
    d = blendLayer(d, in_blend1, ${surface.second!!.modeLiteral});
    d = blendLayer(d, in_blend2, ${surface.third!!.modeLiteral});"""
}

private const val THREE_STEPS = """
    d = blendLayer(d, in_blend0, in_blendMode.x);
    if (in_blendMode.w > 1.5) d = blendLayer(d, in_blend1, in_blendMode.y);
    if (in_blendMode.w > 2.5) d = blendLayer(d, in_blend2, in_blendMode.z);"""

private const val SIX_STEPS = THREE_STEPS + """
    if (in_blendMode.w > 3.5) d = blendLayer(d, in_blend3, in_blendMode2.x);
    if (in_blendMode.w > 4.5) d = blendLayer(d, in_blend4, in_blendMode2.y);
    if (in_blendMode.w > 5.5) d = blendLayer(d, in_blend5, in_blendMode2.z);"""

@OptIn(InternalGraphicsResourceApi::class)
private fun BlendProgram.source(dither: Boolean): String {
    val uniforms = when (this) {
        BlendProgram.Light -> "uniform float in_hasUnderlay;"

        BlendProgram.Dark -> "uniform float in_hasUnderlay;\nuniform float in_finishMode;"

        BlendProgram.CustomLight, BlendProgram.CustomDark -> "uniform float in_hasUnderlay;\nuniform float4 in_blend3;\nuniform float4 in_blend4;"

        BlendProgram.Three -> "uniform float4 in_blendMode;"

        BlendProgram.Six ->
            """
uniform float4 in_blendMode;
uniform float4 in_blend3;
uniform float4 in_blend4;
uniform float4 in_blend5;
uniform float4 in_blendMode2;"""
    }
    val helpers = when (this) {
        BlendProgram.Light -> ""
        BlendProgram.Dark -> LUMINANCE
        else -> BLEND_HELPERS
    }
    val steps = when (this) {
        BlendProgram.Light -> LIGHT_STEPS
        BlendProgram.Dark -> DARK_STEPS
        BlendProgram.CustomLight, BlendProgram.CustomDark -> customSteps(this == BlendProgram.CustomDark)
        BlendProgram.Three -> THREE_STEPS
        BlendProgram.Six -> SIX_STEPS
    }
    val noiseUniform = if (dither) "\nuniform float noise_coeff;" else ""
    val ditherHelper = if (dither) "\n${MaterialAgsl.HashDither}" else ""
    val ditherCall = if (dither) "\n    outColor = applyHashDither(outColor, coord, noise_coeff);" else ""
    return """
uniform shader child;
uniform float4 in_blend0;
uniform float4 in_blend1;
uniform float4 in_blend2;
$uniforms$noiseUniform
$helpers$ditherHelper
half4 main(float2 coord) {
    half4 src = child.eval(coord);
    float a = float(src.a);
    if (a <= 0.0) return src;
    float3 d = float3(src.rgb) / a;$steps
    half4 outColor = half4(half3(d * a), src.a);$ditherCall
    return outColor;
}
"""
}

private val layerNames = Array(6) { "in_blend$it" }

private val GlassMaterial?.layerCount: Int
    get() = when {
        this == null -> 0
        third != null -> 3
        second != null -> 2
        else -> 1
    }

private fun GlassMaterial?.layer(index: Int): GlassColorLayer? = when (index) {
    0 -> this?.first
    1 -> this?.second
    2 -> this?.third
    else -> null
}

private fun RuntimeShader.bindLayer(index: Int, layer: GlassColorLayer?, alpha: Float): Float {
    if (layer == null) {
        setFloatUniform(layerNames[index], 0f, 0f, 0f, 0f)
        return 0f
    }
    val color = layer.color
    setFloatUniform(layerNames[index], color.red, color.green, color.blue, color.alpha * alpha)
    return layer.mode.id
}

/** A size-independent effect. Surface opacity never attenuates the underlay. */
internal fun BackdropEffectScope.buildColorBlendEffect(
    material: GlassMaterial?,
    alpha: Float,
    underlayMaterial: GlassMaterial? = null,
    ditherCoeff: Float = 0f,
): RenderEffect? {
    val offset = underlayMaterial.layerCount
    val count = offset + material.layerCount
    if (count == 0) return null
    val preset = material?.preset(underlayMaterial)
    val program = preset ?: if (count > 3) BlendProgram.Six else BlendProgram.Three
    val noise = ditherCoeff > 0f
    val opacity = alpha.coerceIn(0f, 1f)
    val key = if (noise) program.ditherKey else program.key
    val source = if (noise) program.dithered else program.plain
    return buildRuntimeShaderEffect(key, source, "child") {
        if (preset == null) {
            // Pack the two contiguous stacks directly into the mode vectors, underlay first.
            fun bind(i: Int): Float = if (i < offset) {
                bindLayer(i, underlayMaterial.layer(i), 1f)
            } else {
                bindLayer(i, material.layer(i - offset), opacity)
            }
            setFloatUniform("in_blendMode", bind(0), bind(1), bind(2), count.toFloat())
            if (count > 3) setFloatUniform("in_blendMode2", bind(3), bind(4), bind(5), 0f)
        } else {
            bindLayer(0, material.first, opacity)
            bindLayer(1, material.second, opacity)
            val finish = bindLayer(2, material.third, opacity)
            setFloatUniform("in_hasUnderlay", if (offset > 0) 1f else 0f)
            if (preset == BlendProgram.Dark) setFloatUniform("in_finishMode", finish)
            if (underlayMaterial != null && (preset == BlendProgram.CustomLight || preset == BlendProgram.CustomDark)) {
                bindLayer(3, underlayMaterial.first, 1f)
                bindLayer(4, underlayMaterial.second, 1f)
            }
        }
        if (noise) setFloatUniform("noise_coeff", ditherCoeff)
    }
}

/** Blend-mode ID used by blendLayer in the colour shader. */
private val GlassColorBlendMode.id: Float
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
