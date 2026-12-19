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
import platform.AppKit.NSBitmapImageFileTypePNG
import platform.AppKit.NSBitmapImageRep
import platform.AppKit.NSDeviceRGBColorSpace
import platform.AppKit.NSFontWeightBlack
import platform.AppKit.NSFontWeightBold
import platform.AppKit.NSFontWeightHeavy
import platform.AppKit.NSFontWeightLight
import platform.AppKit.NSFontWeightMedium
import platform.AppKit.NSFontWeightRegular
import platform.AppKit.NSFontWeightSemibold
import platform.AppKit.NSFontWeightThin
import platform.AppKit.NSFontWeightUltraLight
import platform.AppKit.NSGraphicsContext
import platform.AppKit.NSImage
import platform.AppKit.NSImageSymbolConfiguration
import platform.AppKit.NSImageSymbolScaleLarge
import platform.AppKit.NSImageSymbolScaleMedium
import platform.AppKit.NSImageSymbolScaleSmall
import platform.AppKit.representationUsingType
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import kotlin.math.min
import kotlin.math.roundToInt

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
    val configuration = NSImageSymbolConfiguration.configurationWithPointSize(
        pointSize = boxPt * SYMBOL_POINT_SIZE_FRACTION,
        weight = weight.toNsWeight(),
        scale = scale.toNsScale(),
    )
    val symbol = NSImage.imageWithSystemSymbolName(name, accessibilityDescription = null)
        ?.imageWithSymbolConfiguration(configuration)
        ?: return null

    val pixels = (boxPt * density).roundToInt().coerceAtLeast(1).toLong()
    val bitmap = NSBitmapImageRep(
        bitmapDataPlanes = null,
        pixelsWide = pixels,
        pixelsHigh = pixels,
        bitsPerSample = 8,
        samplesPerPixel = 4,
        hasAlpha = true,
        isPlanar = false,
        colorSpaceName = NSDeviceRGBColorSpace!!,
        bytesPerRow = 0,
        bitsPerPixel = 0,
    )
    bitmap.size = CGSizeMake(boxPt, boxPt)
    val context = NSGraphicsContext.graphicsContextWithBitmapImageRep(bitmap) ?: return null

    NSGraphicsContext.saveGraphicsState()
    NSGraphicsContext.setCurrentContext(context)
    val (width, height) = symbol.size.useContents { width to height }
    val fit = min(1.0, min(boxPt / width, boxPt / height))
    val drawWidth = width * fit
    val drawHeight = height * fit
    symbol.drawInRect(CGRectMake((boxPt - drawWidth) / 2, (boxPt - drawHeight) / 2, drawWidth, drawHeight))
    NSGraphicsContext.restoreGraphicsState()

    return bitmap.representationUsingType(NSBitmapImageFileTypePNG, properties = emptyMap<Any?, Any?>())
        ?.toImageBitmap()
}

private fun SymbolWeight.toNsWeight() = when (this) {
    SymbolWeight.UltraLight -> NSFontWeightUltraLight
    SymbolWeight.Thin -> NSFontWeightThin
    SymbolWeight.Light -> NSFontWeightLight
    SymbolWeight.Regular -> NSFontWeightRegular
    SymbolWeight.Medium -> NSFontWeightMedium
    SymbolWeight.Semibold -> NSFontWeightSemibold
    SymbolWeight.Bold -> NSFontWeightBold
    SymbolWeight.Heavy -> NSFontWeightHeavy
    SymbolWeight.Black -> NSFontWeightBlack
}

private fun SymbolScale.toNsScale() = when (this) {
    SymbolScale.Small -> NSImageSymbolScaleSmall
    SymbolScale.Medium -> NSImageSymbolScaleMedium
    SymbolScale.Large -> NSImageSymbolScaleLarge
}
