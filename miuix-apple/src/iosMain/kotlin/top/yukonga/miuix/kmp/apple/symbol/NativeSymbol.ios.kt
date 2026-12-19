// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalForeignApi::class)

package top.yukonga.miuix.kmp.apple.symbol

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.UIKit.UIGraphicsImageRenderer
import platform.UIKit.UIGraphicsImageRendererFormat
import platform.UIKit.UIImage
import platform.UIKit.UIImagePNGRepresentation
import platform.UIKit.UIImageSymbolConfiguration
import platform.UIKit.UIImageSymbolScaleLarge
import platform.UIKit.UIImageSymbolScaleMedium
import platform.UIKit.UIImageSymbolScaleSmall
import platform.UIKit.UIImageSymbolWeightBlack
import platform.UIKit.UIImageSymbolWeightBold
import platform.UIKit.UIImageSymbolWeightHeavy
import platform.UIKit.UIImageSymbolWeightLight
import platform.UIKit.UIImageSymbolWeightMedium
import platform.UIKit.UIImageSymbolWeightRegular
import platform.UIKit.UIImageSymbolWeightSemibold
import platform.UIKit.UIImageSymbolWeightThin
import platform.UIKit.UIImageSymbolWeightUltraLight
import kotlin.math.min

@Composable
internal actual fun rememberNativeSymbolPainter(
    name: String,
    weight: SymbolWeight,
    scale: SymbolScale,
    size: Dp,
): Painter? {
    val density = LocalDensity.current.density
    return remember(name, weight, scale, size, density) {
        renderSystemSymbol(name, weight, scale, size.value.toDouble(), density.toDouble())
            ?.let { BitmapPainter(it) }
    }
}

/** Draws the system SF Symbol into a square, transparent bitmap of [boxPt] points at [density]. */
private fun renderSystemSymbol(
    name: String,
    weight: SymbolWeight,
    scale: SymbolScale,
    boxPt: Double,
    density: Double,
): ImageBitmap? {
    val configuration = UIImageSymbolConfiguration.configurationWithPointSize(
        pointSize = boxPt * SYMBOL_POINT_SIZE_FRACTION,
        weight = weight.toUiWeight(),
        scale = scale.toUiScale(),
    )
    val symbol = UIImage.systemImageNamed(name, withConfiguration = configuration) ?: return null

    val format = UIGraphicsImageRendererFormat.preferredFormat().apply {
        this.scale = density
        opaque = false
    }
    val renderer = UIGraphicsImageRenderer(size = CGSizeMake(boxPt, boxPt), format = format)
    val rendered = renderer.imageWithActions { _ ->
        val (width, height) = symbol.size.useContents { width to height }
        val fit = min(1.0, min(boxPt / width, boxPt / height))
        val drawWidth = width * fit
        val drawHeight = height * fit
        symbol.drawInRect(
            CGRectMake((boxPt - drawWidth) / 2, (boxPt - drawHeight) / 2, drawWidth, drawHeight),
        )
    }
    return UIImagePNGRepresentation(rendered)?.toImageBitmap()
}

private fun SymbolWeight.toUiWeight() = when (this) {
    SymbolWeight.UltraLight -> UIImageSymbolWeightUltraLight
    SymbolWeight.Thin -> UIImageSymbolWeightThin
    SymbolWeight.Light -> UIImageSymbolWeightLight
    SymbolWeight.Regular -> UIImageSymbolWeightRegular
    SymbolWeight.Medium -> UIImageSymbolWeightMedium
    SymbolWeight.Semibold -> UIImageSymbolWeightSemibold
    SymbolWeight.Bold -> UIImageSymbolWeightBold
    SymbolWeight.Heavy -> UIImageSymbolWeightHeavy
    SymbolWeight.Black -> UIImageSymbolWeightBlack
}

private fun SymbolScale.toUiScale() = when (this) {
    SymbolScale.Small -> UIImageSymbolScaleSmall
    SymbolScale.Medium -> UIImageSymbolScaleMedium
    SymbolScale.Large -> UIImageSymbolScaleLarge
}
