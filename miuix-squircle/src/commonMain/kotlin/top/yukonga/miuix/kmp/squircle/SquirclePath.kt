// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.squircle

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.material.internal.DEFAULT_SQUIRCLE_EXTENSION
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.material.internal.MAX_SQUIRCLE_EXTENSION
import top.yukonga.miuix.kmp.material.internal.MIN_SQUIRCLE_EXTENSION
import top.yukonga.miuix.kmp.material.internal.SquircleGeometry
import top.yukonga.miuix.kmp.material.internal.sanitizeSquircleExtension

/** Shared default constants for every squircle API in this module. */
@OptIn(InternalGraphicsResourceApi::class)
object SquircleDefaults {

    /** Maximum corner span relative to `cornerRadius`. 1.0 = circular arc, 1.1 = continuous corner. */
    val Extension = DEFAULT_SQUIRCLE_EXTENSION

    /** Inclusive lower bound for [Extension]. */
    val ExtensionMin = MIN_SQUIRCLE_EXTENSION

    /** Inclusive upper bound for [Extension]. */
    val ExtensionMax = MAX_SQUIRCLE_EXTENSION
}

// Finite cap for Dp.Infinity so RoundedCornerShape fallback never computes Inf / Inf = NaN.
private const val MAX_SAFE_CORNER_DP = 1_048_576f

/**
 * Appends the same continuous-corner silhouette used by the squircle modifiers.
 * Use this for custom drawing, outlines, and path-based effects.
 *
 * Pass `squircleEnabled = false` (typically forwarded from [isSquircleEnabled]) to append a
 * plain rounded rectangle of the same dimensions.
 *
 * @param width The width of the rectangle in pixels; nothing is appended when not positive.
 * @param height The height of the rectangle in pixels; nothing is appended when not positive.
 * @param cornerRadius The corner radius in pixels, clamped to half the smaller side.
 * @param extension The corner-tile size as a multiple of [cornerRadius], clamped to
 *   [SquircleDefaults.ExtensionMin]..[SquircleDefaults.ExtensionMax].
 * @param squircleEnabled When `false`, appends a plain rounded rectangle instead of the squircle
 *   silhouette; typically forwarded from [isSquircleEnabled].
 */
fun Path.addSquircleRect(
    width: Float,
    height: Float,
    cornerRadius: Float,
    extension: Float = SquircleDefaults.Extension,
    squircleEnabled: Boolean = true,
) = addSquircleRect(width, height, cornerRadius, cornerRadius, cornerRadius, cornerRadius, extension, squircleEnabled)

/** Physical-corner variant of [addSquircleRect], for grouped surfaces with square joining edges. */
@OptIn(InternalGraphicsResourceApi::class)
fun Path.addSquircleRect(
    width: Float,
    height: Float,
    topLeft: Float,
    topRight: Float,
    bottomRight: Float,
    bottomLeft: Float,
    extension: Float = SquircleDefaults.Extension,
    squircleEnabled: Boolean = true,
) {
    if (!(width > 0f && height > 0f)) return
    if (!squircleEnabled) {
        val halfMin = minOf(width, height) * 0.5f
        addRoundRect(
            RoundRect(
                left = 0f,
                top = 0f,
                right = width,
                bottom = height,
                topLeftCornerRadius = CornerRadius(sanitizeCornerPx(topLeft, halfMin)),
                topRightCornerRadius = CornerRadius(sanitizeCornerPx(topRight, halfMin)),
                bottomRightCornerRadius = CornerRadius(sanitizeCornerPx(bottomRight, halfMin)),
                bottomLeftCornerRadius = CornerRadius(sanitizeCornerPx(bottomLeft, halfMin)),
            ),
        )
        return
    }
    SquircleGeometry(width, height, topLeft, topRight, bottomRight, bottomLeft, sanitizeExtension(extension)).addPath(this)
}

@InternalGraphicsResourceApi
fun sanitizeSquircleCornerDp(value: Dp): Dp {
    val raw = value.value
    if (!(raw > 0f)) return 0.dp
    return if (raw <= MAX_SAFE_CORNER_DP) value else MAX_SAFE_CORNER_DP.dp
}

@OptIn(InternalGraphicsResourceApi::class)
internal fun sanitizePositiveDp(value: Dp): Dp = sanitizeSquircleCornerDp(value)

@OptIn(InternalGraphicsResourceApi::class)
internal fun sanitizeExtension(extension: Float): Float = sanitizeSquircleExtension(extension)

private fun sanitizeCornerPx(px: Float, limit: Float): Float = if (px > 0f) px.coerceAtMost(limit) else 0f
