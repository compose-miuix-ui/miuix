// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.squircle.rememberSquircleShape

/**
 * A sheet of glass, in the form the library's own components ask for their surface in.
 *
 * Hand it to an overlay component's `surface` slot to make that component glass — there is no
 * second implementation.
 *
 * ```
 * OverlayIconCascadingDropdownMenu(
 *     entries = entries,
 *     surface = glassSurface(backdrop, GlassPopupDefaults.visuals()),
 * ) { Icon(…) }
 * ```
 *
 * @param backdrop The [Backdrop] supplying the content behind the glass. `null` falls back to the
 *   flat fill in [visuals], which is what a device without runtime shaders gets.
 * @param visuals What the surface is made of.
 * @param cornerRadius Corner radius used when the host supplies a [Shape] that cannot be safely
 *   converted to a [GlassShape]. Rounded corner shapes retain all four of their supplied corners.
 */
fun glassSurface(
    backdrop: Backdrop?,
    visuals: GlassPopupVisuals,
    cornerRadius: Dp = GlassPopupDefaults.CornerRadius,
): @Composable (Shape) -> Modifier = { providedShape ->
    val direction = LocalLayoutDirection.current
    val shape = rememberSquircleShape(
        remember(providedShape, cornerRadius, direction) {
            resolveGlassSurfaceShape(providedShape, cornerRadius, direction)
        },
    )
    val useFallback = backdrop == null || !isRuntimeShaderSupported()
    if (useFallback && providedShape !is GlassShape && providedShape !is RoundedCornerShape && providedShape !is AbsoluteRoundedCornerShape) {
        val shadow = visuals.shadow
        val stroke = visuals.stroke?.takeIf { it.width.value > 0f }
        val surface = Modifier
            .graphicsLayer { alpha = visuals.alpha }
            .then(if (shadow != null) Modifier.fallbackGlassShadow(providedShape, shadow) { 1f } else Modifier)
            .then(
                if (requiresStrokeIsolation(stroke)) {
                    Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                } else {
                    Modifier
                },
            )
            .clip(providedShape)
            .background(visuals.containerColor)
        if (stroke == null) {
            surface
        } else {
            surface.drawWithCache {
                val outline = providedShape.createOutline(size, layoutDirection, this)
                // The surface clip keeps the inner half of the centered stroke.
                val style = Stroke(width = 2f * stroke.width.toPx())
                onDrawWithContent {
                    drawContent()
                    drawOutline(outline, stroke.color, style = style, blendMode = stroke.blendMode)
                }
            }
        }
    } else {
        Modifier.glassPanel(
            backdrop = backdrop,
            shape = shape,
            style = visuals.style,
            alpha = visuals.alpha,
            material = visuals.material,
            stroke = visuals.stroke,
            shadow = visuals.shadow,
            shading = false,
            fallback = if (useFallback) Modifier.background(visuals.containerColor) else null,
        )
    }
}

/** Reuses a glass shape or copies the host's corner sizes into a glass shape. */
internal fun resolveGlassSurfaceShape(
    providedShape: Shape,
    fallbackCornerRadius: Dp,
    layoutDirection: LayoutDirection = LayoutDirection.Ltr,
): GlassShape = when (providedShape) {
    is GlassShape -> providedShape

    is RoundedCornerShape -> GlassShape(
        topStart = providedShape.topStart,
        topEnd = providedShape.topEnd,
        bottomEnd = providedShape.bottomEnd,
        bottomStart = providedShape.bottomStart,
    )

    is AbsoluteRoundedCornerShape -> if (layoutDirection == LayoutDirection.Ltr) {
        GlassShape(providedShape.topStart, providedShape.topEnd, providedShape.bottomEnd, providedShape.bottomStart)
    } else {
        GlassShape(providedShape.topEnd, providedShape.topStart, providedShape.bottomStart, providedShape.bottomEnd)
    }

    else -> GlassShape(fallbackCornerRadius)
}
