// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.squircle

import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported

/**
 * Enables continuous corners in the current subtree. Miuix components and squircle modifiers
 * use circular arcs when this is false or runtime shaders are unavailable.
 */
val LocalSquircleEnabled = staticCompositionLocalOf { true }

/**
 * Whether shader-backed squircle silhouettes are active in the current composition — combines
 * [LocalSquircleEnabled] with the platform's [isRuntimeShaderSupported] check. Forward the result
 * to [Path.addSquircleRect] when mixing the path builder with the modifier APIs.
 */
@Composable
@ReadOnlyComposable
fun isSquircleEnabled(): Boolean = LocalSquircleEnabled.current && isRuntimeShaderSupported()

/**
 * Resolves a rounded shape for the current corner setting. Other shapes are returned as supplied.
 *
 * When squircles are enabled, each corner radius is limited to half the shorter side.
 */
@OptIn(InternalGraphicsResourceApi::class)
@Composable
fun rememberSquircleShape(shape: Shape): Shape {
    val enabled = isSquircleEnabled()
    return remember(shape, enabled) { shape.withSquircleCorners(enabled) }
}

/** Resolves the glass silhouette while retaining the supplied corner sizes. */
@OptIn(InternalGraphicsResourceApi::class)
@Composable
fun rememberSquircleShape(shape: GlassShape): GlassShape {
    val enabled = isSquircleEnabled()
    return remember(shape, enabled) { shape.withSquircleCorners(enabled) }
}

@InternalGraphicsResourceApi
fun Shape.withSquircleCorners(enabled: Boolean): Shape = when {
    this is GlassShape -> withSquircleCorners(enabled)
    this is RoundedCornerShape && enabled -> GlassShape(topStart, topEnd, bottomEnd, bottomStart)
    this is AbsoluteRoundedCornerShape && enabled -> GlassShape(topStart, topEnd, bottomEnd, bottomStart).withAbsoluteCorners()
    else -> this
}

@OptIn(InternalGraphicsResourceApi::class)
private fun GlassShape.withSquircleCorners(enabled: Boolean): GlassShape = if (enabled || extension == 1f) {
    this
} else {
    withCircularCorners()
}
