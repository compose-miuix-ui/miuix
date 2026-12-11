// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.internal

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import top.yukonga.miuix.kmp.squircle.addSquircleRect
import top.yukonga.miuix.kmp.squircle.isSquircleEnabled
import kotlin.math.ceil

@Composable
internal fun Modifier.squircleDropShadow(
    cornerRadius: Dp,
    shadow: Shadow,
): Modifier {
    val smoothCorners = isSquircleEnabled()
    val shape = if (smoothCorners) {
        remember(cornerRadius, shadow.radius, shadow.spread) {
            SquircleShadowShape(cornerRadius, shadow.radius, shadow.spread)
        }
    } else {
        remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    }
    return dropShadow(shape, shadow)
}

private class SquircleShadowShape(
    private val cornerRadius: Dp,
    private val blurRadius: Dp,
    private val spread: Dp,
) : Shape {
    private val roundedShape = RoundedCornerShape(cornerRadius)

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline = with(density) {
        // Bound the smooth-path bitmap; larger surfaces retain the original rounded shadow.
        val outset = 2f * blurRadius.toPx() + 2f * spread.toPx()
        val width = ceil(size.width + outset)
        val height = ceil(size.height + outset)
        if (maxOf(width, height) <= MAX_SHADOW_DIMENSION && width * height <= MAX_SHADOW_AREA) {
            Outline.Generic(Path().apply { addSquircleRect(size.width, size.height, cornerRadius.toPx()) })
        } else {
            roundedShape.createOutline(size, layoutDirection, density)
        }
    }
}

private const val MAX_SHADOW_DIMENSION = 4096f
private const val MAX_SHADOW_AREA = MAX_SHADOW_DIMENSION * 2160f
