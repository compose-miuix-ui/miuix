// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.apple.symbol

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.theme.LocalContentColor

/**
 * Draws an SF Symbols icon by [name], for example `"house.fill"` or `"chevron.right"`.
 *
 * On iOS, iPadOS and macOS the symbol is rendered by the operating system, so it is the real SF
 * Symbol and no Apple artwork is shipped with this library. On other platforms the name is resolved
 * by [LocalSymbolProvider] (Phosphor by default). If neither knows the name, an empty box of
 * [size] is drawn so layouts stay stable.
 *
 * @param name SF Symbols name.
 * @param contentDescription Accessibility description, or null for decorative icons.
 * @param modifier Modifier applied to the icon box.
 * @param size Width and height of the icon box.
 * @param weight Stroke weight.
 * @param scale Size of the glyph relative to the box.
 * @param tint Color of the glyph. Defaults to the current content color.
 */
@Composable
fun AppleSymbol(
    name: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    weight: SymbolWeight = SymbolWeight.Regular,
    scale: SymbolScale = SymbolScale.Medium,
    tint: Color = LocalContentColor.current,
) {
    val provider = LocalSymbolProvider.current
    val native = rememberNativeSymbolPainter(name, weight, scale, size)
    val vector = if (native == null) {
        remember(provider, name, weight) { provider.imageVector(name, weight) }
    } else {
        null
    }
    val painter: Painter? = native ?: vector?.let { rememberVectorPainter(it) }
    val boxModifier = modifier.size(size)

    if (painter == null) {
        Box(modifier = boxModifier)
    } else {
        val fallbackScale = if (native == null) scale.fallbackFactor() else 1f
        Image(
            painter = painter,
            contentDescription = contentDescription,
            modifier = boxModifier.graphicsLayer {
                scaleX = fallbackScale
                scaleY = fallbackScale
            },
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(tint),
        )
    }
}

private fun SymbolScale.fallbackFactor(): Float = when (this) {
    SymbolScale.Small -> 0.88f
    SymbolScale.Medium -> 1f
    SymbolScale.Large -> 1.12f
}
