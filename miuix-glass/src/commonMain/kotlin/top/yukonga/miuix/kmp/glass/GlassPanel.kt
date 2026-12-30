// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassShadow
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.GlassStyle
import top.yukonga.miuix.kmp.material.edgeStroke
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun glassBarFallback(backdrop: Backdrop?, fill: Color? = null): Modifier? = if (backdrop == null || !isRuntimeShaderSupported()) {
    Modifier.background(fill ?: MiuixTheme.colorScheme.surfaceContainer)
} else {
    null
}

/**
 * Applies a glass surface and shadow over [backdrop].
 *
 * If runtime shaders are unavailable or [backdrop] is `null`, [fallback] defines the surface.
 *
 * @param backdrop Backdrop behind the glass. `null` uses [fallback].
 * @param shape Surface silhouette used for the shadow, clip, and rendering geometry.
 * @param style Glass appearance.
 * @param alpha Opacity multiplier for the surface and shadow.
 * @param material Surface body. `null` uses the blurred backdrop as the body.
 * @param stroke Optional bloom stroke along the silhouette.
 * @param shadow Shadow configuration. `null` disables the shadow.
 * @param shading Whether to refract and shade the backdrop. Use `false` for bars and menus.
 * @param fallback Additional surface modifier used when backdrop effects are unavailable.
 */
fun Modifier.glassPanel(
    backdrop: Backdrop?,
    shape: GlassShape,
    style: GlassStyle = GlassDefaults.Style,
    alpha: Float = 1f,
    material: GlassMaterial? = null,
    stroke: EdgeStroke? = null,
    shadow: GlassShadow? = GlassShadows.Regular,
    shading: Boolean = true,
    fallback: Modifier? = null,
): Modifier = withGlassCorners(
    shape,
    "top.yukonga.miuix.kmp.glass.glassPanel",
    backdrop,
    style,
    alpha,
    material,
    stroke,
    shadow,
    shading,
    fallback,
) { resolvedShape ->
    if (backdrop == null || !isRuntimeShaderSupported()) {
        val panel = graphicsLayer { this.alpha = alpha }
            .glassShadow(resolvedShape, shadow, 1f)
            .then(
                if (isRuntimeShaderSupported() && requiresStrokeIsolation(stroke)) {
                    Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                } else {
                    Modifier
                },
            )
            .clip(resolvedShape)
            .then(fallback ?: Modifier)
        if (stroke == null) panel else panel.edgeStroke(resolvedShape, stroke, 1f)
    } else {
        glassShadow(resolvedShape, shadow, alpha)
            .glassImpl(
                backdrop = backdrop,
                shape = resolvedShape,
                style = style,
                alpha = alpha,
                material = material,
                stroke = stroke,
                shading = shading,
            )
    }
}

/**
 * Applies a glass surface and shadow over [backdrop], reading [stroke] during the draw phase so
 * animated or sensor-driven strokes do not trigger recomposition or rebuild backdrop blur effects.
 */
fun Modifier.glassPanel(
    backdrop: Backdrop?,
    shape: GlassShape,
    style: GlassStyle = GlassDefaults.Style,
    alpha: Float = 1f,
    material: GlassMaterial? = null,
    stroke: () -> EdgeStroke?,
    shadow: GlassShadow? = GlassShadows.Regular,
    shading: Boolean = true,
    fallback: Modifier? = null,
): Modifier = withGlassCorners(
    shape,
    "top.yukonga.miuix.kmp.glass.glassPanelDeferredStroke",
    backdrop,
    style,
    alpha,
    material,
    stroke,
    shadow,
    shading,
    fallback,
) { resolvedShape ->
    if (backdrop == null || !isRuntimeShaderSupported()) {
        graphicsLayer { this.alpha = alpha }
            .glassShadow(resolvedShape, shadow, 1f)
            .graphicsLayer {
                if (isRuntimeShaderSupported() && requiresStrokeIsolation(stroke())) {
                    compositingStrategy = CompositingStrategy.Offscreen
                }
            }
            .clip(resolvedShape)
            .then(fallback ?: Modifier)
            .edgeStroke(resolvedShape, stroke)
    } else {
        glassShadow(resolvedShape, shadow, alpha)
            .glassImpl(
                backdrop = backdrop,
                shape = resolvedShape,
                style = style,
                alpha = alpha,
                material = material,
                stroke = null,
                strokeProvider = stroke,
                shading = shading,
            )
    }
}
